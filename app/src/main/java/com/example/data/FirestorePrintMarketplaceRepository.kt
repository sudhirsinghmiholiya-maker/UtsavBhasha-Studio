package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.PrintCommissionPolicy
import com.example.model.PrintOperatorProfile
import com.example.model.PrintOperatorStatus
import com.example.model.PrintOrderRecord
import com.example.model.PrintOrderStatus
import com.example.model.PrintSettlementStatus
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Multi-device cloud repository for the Print Marketplace:
 * - Connects everyday users/businesses with verified Flex Banner, Offset Press,
 *   Card, Sticker, LED Signage & 3D Printer Operators.
 * - Enforces platform commission splits and status tracking in real time across
 *   all devices (phone, tablet, web operator portal).
 */
class FirestorePrintMarketplaceRepository(
    private val db: FirebaseFirestore?
) {
    constructor(context: Context) : this(
        runCatching {
            FirebaseFirestore.getInstance(
                FirestoreUserSyncRepository.resolveFirestoreDatabaseId(context)
            )
        }.getOrNull()
    )

    private val operatorsCol get() = db?.collection("print_operators")
    private val ordersCol get() = db?.collection("print_orders")

    fun observeApprovedOperators(): Flow<List<PrintOperatorProfile>> = flow {
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        val col = operatorsCol
        if (currentUser == null || col == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            col
                .whereEqualTo("status", PrintOperatorStatus.APPROVED.id)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.toOperatorProfile() }
                        .sortedByDescending { it.completedOrders }
                }
                .catch { err ->
                    Log.w(TAG, "observeApprovedOperators failed", err)
                    emit(emptyList())
                }
        )
    }

    fun observeMyOperatorProfile(uid: String): Flow<PrintOperatorProfile?> = flow {
        val col = operatorsCol
        if (uid.isBlank() || col == null) {
            emit(null)
            return@flow
        }
        emitAll(
            col.document(uid)
                .snapshots()
                .map { doc -> if (doc.exists()) doc.toOperatorProfile() else null }
                .catch { err ->
                    Log.w(TAG, "observeMyOperatorProfile failed", err)
                    emit(null)
                }
        )
    }

    fun observeAllOperatorsForAdmin(): Flow<List<PrintOperatorProfile>> = flow {
        val col = operatorsCol
        if (col == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            col
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.toOperatorProfile() }
                        .sortedWith(
                            compareBy<PrintOperatorProfile> {
                                when (it.status) {
                                    PrintOperatorStatus.PENDING -> 0
                                    PrintOperatorStatus.APPROVED -> 1
                                    PrintOperatorStatus.SUSPENDED -> 2
                                }
                            }.thenBy { it.businessName.lowercase() }
                        )
                }
                .catch { err ->
                    Log.w(TAG, "observeAllOperatorsForAdmin failed", err)
                    emit(emptyList())
                }
        )
    }

    suspend fun saveOperatorRegistration(
        businessName: String,
        ownerName: String,
        phone: String,
        city: String,
        state: String,
        pincode: String,
        serviceIds: List<String>,
        startingRateText: String,
        turnaroundText: String,
        machineDetails: String,
        existingStatus: PrintOperatorStatus? = null
    ): Result<Unit> = runCatching {
        val col = operatorsCol ?: error("Firebase डेटाबेस उपलब्ध नहीं है।")
        val user = Firebase.auth.currentUser ?: error("कृपया पहले Google से लॉगिन करें।")
        val now = Timestamp.now()
        val safeServices = serviceIds.filter { it.isNotBlank() }.distinct().take(7)
            .ifEmpty { listOf("flex_banner") }
        val payload = linkedMapOf<String, Any>(
            "operatorId" to user.uid,
            "ownerUid" to user.uid,
            "businessName" to businessName.trim().take(100),
            "ownerName" to ownerName.trim().take(80),
            "phone" to phone.trim().take(24),
            "city" to city.trim().take(60),
            "state" to state.trim().take(60),
            "pincode" to pincode.trim().take(12),
            "serviceIdsCsv" to safeServices.joinToString(",").take(200),
            "startingRateText" to startingRateText.trim().take(80),
            "turnaroundText" to turnaroundText.trim().take(60),
            "machineDetails" to machineDetails.trim().take(220),
            // Operators can never self-approve: keep existing approved status or set pending
            "status" to (if (existingStatus == PrintOperatorStatus.APPROVED) {
                PrintOperatorStatus.APPROVED.id
            } else {
                PrintOperatorStatus.PENDING.id
            }),
            "completedOrders" to 0,
            "ratingTenths" to 50,
            "createdAt" to now,
            "updatedAt" to now
        )
        if (existingStatus == null) {
            col.document(user.uid).set(payload).await()
        } else {
            val updateFields = mapOf(
                "businessName" to payload["businessName"],
                "ownerName" to payload["ownerName"],
                "phone" to payload["phone"],
                "city" to payload["city"],
                "state" to payload["state"],
                "pincode" to payload["pincode"],
                "serviceIdsCsv" to payload["serviceIdsCsv"],
                "startingRateText" to payload["startingRateText"],
                "turnaroundText" to payload["turnaroundText"],
                "machineDetails" to payload["machineDetails"],
                "updatedAt" to now
            )
            col.document(user.uid).set(updateFields, SetOptions.merge()).await()
        }
    }

    suspend fun adminSetOperatorStatus(
        operatorId: String,
        newStatus: PrintOperatorStatus
    ): Result<Unit> = runCatching {
        val col = operatorsCol ?: error("Firebase डेटाबेस उपलब्ध नहीं है।")
        col.document(operatorId)
            .update(
                mapOf(
                    "status" to newStatus.id,
                    "updatedAt" to Timestamp.now()
                )
            )
            .await()
    }

    suspend fun adminUpdateOperatorCommission(
        operatorId: String,
        customPercent: Int?
    ): Result<Unit> = runCatching {
        val col = operatorsCol ?: error("Firebase डेटाबेस उपलब्ध नहीं है।")
        val value = if (customPercent == null || customPercent < 0) {
            -1
        } else {
            PrintCommissionPolicy.clampPercent(customPercent)
        }
        col.document(operatorId)
            .update(
                mapOf(
                    "customCommissionPercent" to value,
                    "updatedAt" to Timestamp.now()
                )
            )
            .await()
    }

    suspend fun adminSetOperatorStudioPlan(
        operatorId: String,
        active: Boolean,
        seats: Int
    ): Result<Unit> = runCatching {
        val col = operatorsCol ?: error("Firebase डेटाबेस उपलब्ध नहीं है।")
        val safeSeats = com.example.model.OperatorPricingPolicy.clampDevices(seats)
        col.document(operatorId)
            .update(
                mapOf(
                    "studioPlanActive" to active,
                    "studioPlanSeats" to safeSeats,
                    "updatedAt" to Timestamp.now()
                )
            )
            .await()
    }

    suspend fun adminSetOrderSettlement(
        orderId: String,
        status: PrintSettlementStatus
    ): Result<Unit> = runCatching {
        val col = ordersCol ?: error("Firebase डेटाबेस उपलब्ध नहीं है।")
        val settledAt = if (status == PrintSettlementStatus.PAID) System.currentTimeMillis() else 0L
        col.document(orderId)
            .update(
                mapOf(
                    "settlementStatus" to status.id,
                    "settledAtMillis" to settledAt,
                    "updatedAt" to Timestamp.now()
                )
            )
            .await()
    }

    fun observeCustomerOrders(uid: String): Flow<List<PrintOrderRecord>> = flow {
        val col = ordersCol
        if (uid.isBlank() || col == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            col
                .whereEqualTo("customerUid", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.toOrderRecord() }
                        .sortedByDescending { it.updatedAtMillis }
                }
                .catch { err ->
                    Log.w(TAG, "observeCustomerOrders failed", err)
                    emit(emptyList())
                }
        )
    }

    fun observeOperatorOrders(operatorUid: String): Flow<List<PrintOrderRecord>> = flow {
        val col = ordersCol
        if (operatorUid.isBlank() || col == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            col
                .whereEqualTo("operatorUid", operatorUid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.toOrderRecord() }
                        .sortedByDescending { it.updatedAtMillis }
                }
                .catch { err ->
                    Log.w(TAG, "observeOperatorOrders failed", err)
                    emit(emptyList())
                }
        )
    }

    fun observeAllOrdersForAdmin(): Flow<List<PrintOrderRecord>> = flow {
        val col = ordersCol
        if (col == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            col
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.toOrderRecord() }
                        .sortedByDescending { it.updatedAtMillis }
                }
                .catch { err ->
                    Log.w(TAG, "observeAllOrdersForAdmin failed", err)
                    emit(emptyList())
                }
        )
    }

    suspend fun placePrintOrder(
        operator: PrintOperatorProfile,
        customerName: String,
        customerPhone: String,
        customerCity: String,
        deliveryAddress: String,
        serviceCategoryId: String,
        designTitle: String,
        sizeSpec: String,
        quantity: Int,
        estimatedTotalInr: Int,
        commissionPercent: Int,
        notes: String
    ): Result<String> = runCatching {
        val col = ordersCol ?: error("Firebase डेटाबेस उपलब्ध नहीं है।")
        val user = Firebase.auth.currentUser ?: error("ऑर्डर लगाने के लिए पहले Google से लॉगिन करें।")
        val orderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val split = PrintCommissionPolicy.calculateOrderSplit(estimatedTotalInr, commissionPercent)
        val now = Timestamp.now()
        val payload = hashMapOf<String, Any>(
            "orderId" to orderId,
            "customerUid" to user.uid,
            "customerName" to customerName.trim().take(80),
            "customerPhone" to customerPhone.trim().take(24),
            "customerCity" to customerCity.trim().take(60),
            "deliveryAddress" to deliveryAddress.trim().take(220),
            "operatorUid" to operator.ownerUid,
            "operatorName" to operator.businessName.trim().take(100),
            "serviceCategoryId" to serviceCategoryId.trim().take(40),
            "designTitle" to designTitle.trim().take(120),
            "sizeSpec" to sizeSpec.trim().take(120),
            "quantity" to quantity.coerceIn(1, 10000),
            "estimatedTotalInr" to split.grossAmountInr,
            "commissionPercent" to split.commissionPercent,
            "commissionAmountInr" to split.commissionAmountInr,
            "operatorPayoutInr" to split.operatorPayoutInr,
            "notes" to notes.trim().take(300),
            "status" to PrintOrderStatus.PENDING.id,
            "createdAt" to now,
            "updatedAt" to now
        )
        col.document(orderId).set(payload).await()
        orderId
    }

    suspend fun updateOrderStatusAndQuote(
        orderId: String,
        newStatus: PrintOrderStatus,
        quotedTotalInr: Int? = null,
        commissionPercent: Int? = null
    ): Result<Unit> = runCatching {
        val col = ordersCol ?: error("Firebase डेटाबेस उपलब्ध नहीं है।")
        val updates = linkedMapOf<String, Any>(
            "status" to newStatus.id,
            "updatedAt" to Timestamp.now()
        )
        if (quotedTotalInr != null && commissionPercent != null) {
            val split = PrintCommissionPolicy.calculateOrderSplit(quotedTotalInr, commissionPercent)
            updates["estimatedTotalInr"] = split.grossAmountInr
            updates["commissionAmountInr"] = split.commissionAmountInr
            updates["operatorPayoutInr"] = split.operatorPayoutInr
        }
        col.document(orderId).update(updates).await()
    }

    private fun DocumentSnapshot.toOperatorProfile(): PrintOperatorProfile? = runCatching {
        val servicesCsv = getString("serviceIdsCsv").orEmpty()
        PrintOperatorProfile(
            operatorId = getString("operatorId").orEmpty().ifBlank { id },
            ownerUid = getString("ownerUid").orEmpty().ifBlank { id },
            businessName = getString("businessName").orEmpty(),
            ownerName = getString("ownerName").orEmpty(),
            phone = getString("phone").orEmpty(),
            city = getString("city").orEmpty(),
            state = getString("state").orEmpty(),
            pincode = getString("pincode").orEmpty(),
            serviceIds = servicesCsv.split(',').map { it.trim() }.filter { it.isNotBlank() },
            startingRateText = getString("startingRateText").orEmpty(),
            turnaroundText = getString("turnaroundText").orEmpty(),
            machineDetails = getString("machineDetails").orEmpty(),
            status = PrintOperatorStatus.fromId(getString("status")),
            completedOrders = (getLong("completedOrders") ?: 0L).toInt(),
            ratingTenths = (getLong("ratingTenths") ?: 50L).toInt(),
            customCommissionPercent = getLong("customCommissionPercent")?.toInt()?.takeIf { it >= 0 },
            studioPlanActive = getBoolean("studioPlanActive") ?: false,
            studioPlanSeats = com.example.model.OperatorPricingPolicy.clampDevices((getLong("studioPlanSeats") ?: 1L).toInt()),
            updatedAtMillis = getTimestamp("updatedAt")?.toDate()?.time ?: 0L
        )
    }.getOrNull()

    private fun DocumentSnapshot.toOrderRecord(): PrintOrderRecord? = runCatching {
        PrintOrderRecord(
            orderId = getString("orderId").orEmpty().ifBlank { id },
            customerUid = getString("customerUid").orEmpty(),
            customerName = getString("customerName").orEmpty(),
            customerPhone = getString("customerPhone").orEmpty(),
            customerCity = getString("customerCity").orEmpty(),
            deliveryAddress = getString("deliveryAddress").orEmpty(),
            operatorUid = getString("operatorUid").orEmpty(),
            operatorName = getString("operatorName").orEmpty(),
            serviceCategoryId = getString("serviceCategoryId").orEmpty(),
            designTitle = getString("designTitle").orEmpty(),
            sizeSpec = getString("sizeSpec").orEmpty(),
            quantity = (getLong("quantity") ?: 1L).toInt(),
            estimatedTotalInr = (getLong("estimatedTotalInr") ?: 0L).toInt(),
            commissionPercent = (getLong("commissionPercent") ?: PrintCommissionPolicy.DEFAULT_COMMISSION_PERCENT.toLong()).toInt(),
            commissionAmountInr = (getLong("commissionAmountInr") ?: 0L).toInt(),
            operatorPayoutInr = (getLong("operatorPayoutInr") ?: 0L).toInt(),
            notes = getString("notes").orEmpty(),
            status = PrintOrderStatus.fromId(getString("status")),
            settlementStatus = PrintSettlementStatus.fromId(getString("settlementStatus")),
            settledAtMillis = getLong("settledAtMillis") ?: 0L,
            createdAtMillis = getTimestamp("createdAt")?.toDate()?.time ?: 0L,
            updatedAtMillis = getTimestamp("updatedAt")?.toDate()?.time ?: 0L
        )
    }.getOrNull()

    companion object {
        private const val TAG = "PrintMarketplaceRepo"
    }
}
