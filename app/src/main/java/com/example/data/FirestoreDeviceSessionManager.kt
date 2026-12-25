package com.example.data

import android.content.Context
import android.os.Build
import android.util.Log
import com.example.model.ActiveDeviceSession
import com.example.model.OperatorPricingPolicy
import com.example.model.UserAccountRole
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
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
 * Manages user account role (Customer vs Print Operator), selected device seat count (1..5),
 * and active multi-device login sessions inside Firestore (`users/{uid}/devices/{deviceId}`).
 */
class FirestoreDeviceSessionManager(
    private val db: FirebaseFirestore?
) {
    constructor(context: Context) : this(
        runCatching {
            FirebaseFirestore.getInstance(
                FirestoreUserSyncRepository.resolveFirestoreDatabaseId(context)
            )
        }.getOrNull()
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getOrCreateDeviceId(context: Context): String {
        val p = prefs(context)
        val existing = p.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val fresh = "dev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        p.edit().putString(KEY_DEVICE_ID, fresh).commit()
        return fresh
    }

    fun getLocalRole(context: Context): UserAccountRole =
        UserAccountRole.fromId(prefs(context).getString(KEY_ROLE, UserAccountRole.CUSTOMER.id))

    fun setLocalRole(context: Context, role: UserAccountRole, markConfirmed: Boolean = true) {
        saveExplicitAuthRoleSync(context, role, getLocalDeviceSeats(context), markConfirmed)
    }

    fun hasConfirmedRole(context: Context): Boolean =
        readHasConfirmedRole(context)

    fun clearRoleConfirmation(context: Context) {
        clearRoleConfirmationSync(context)
    }

    fun getLocalDeviceSeats(context: Context): Int =
        OperatorPricingPolicy.clampDevices(prefs(context).getInt(KEY_SEATS, 1))

    fun setLocalDeviceSeats(context: Context, seats: Int) {
        prefs(context).edit().putInt(KEY_SEATS, OperatorPricingPolicy.clampDevices(seats)).apply()
    }

    fun observeActiveDevices(uid: String): Flow<List<ActiveDeviceSession>> = flow {
        val activeDb = db
        if (uid.isBlank() || activeDb == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            activeDb.collection("users").document(uid).collection("devices")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        val id = doc.getString("deviceId").orEmpty().ifBlank { doc.id }
                        ActiveDeviceSession(
                            deviceId = id,
                            deviceModel = doc.getString("deviceModel").orEmpty().ifBlank { "Android Device" },
                            roleId = doc.getString("roleId").orEmpty().ifBlank { UserAccountRole.CUSTOMER.id },
                            lastActiveMillis = doc.getTimestamp("lastActiveAt")?.toDate()?.time ?: 0L
                        )
                    }.sortedByDescending { it.lastActiveMillis }
                }
                .catch { err ->
                    Log.w(TAG, "observeActiveDevices failed", err)
                    emit(emptyList())
                }
        )
    }

    /**
     * Checks device limit against `maxAllowedDevices`. Registers current device if within limit
     * or already registered; otherwise returns failure explaining which device to remove.
     */
    suspend fun registerCurrentDevice(
        context: Context,
        role: UserAccountRole,
        maxAllowedDevices: Int
    ): Result<Unit> = runCatching {
        val activeDb = db ?: error("Firebase डेटाबेस अभी उपलब्ध नहीं है।")
        val user = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
            ?: error("कृपया पहले Google से लॉगिन करें।")
        val deviceId = getOrCreateDeviceId(context)
        val col = activeDb.collection("users").document(user.uid).collection("devices")
        val existingSnap = col.get().await()
        val safeMax = OperatorPricingPolicy.clampDevices(maxAllowedDevices)
        val alreadyRegistered = existingSnap.documents.any { it.id == deviceId }
        if (!alreadyRegistered && existingSnap.size() >= safeMax) {
            error("आपके प्लान में अधिकतम $safeMax डिवाइस की सीमा है। पहले कोई पुराना डिवाइस हटाएँ या Multi-Device प्लान बढ़ाएँ।")
        }
        val payload = hashMapOf<String, Any>(
            "deviceId" to deviceId,
            "deviceModel" to "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(60),
            "roleId" to role.id,
            "lastActiveAt" to Timestamp.now()
        )
        col.document(deviceId).set(payload, SetOptions.merge()).await()
        setLocalRole(context, role)
        setLocalDeviceSeats(context, safeMax)
    }

    suspend fun removeDevice(uid: String, deviceId: String): Result<Unit> = runCatching {
        val activeDb = db ?: return@runCatching
        if (uid.isBlank() || deviceId.isBlank()) return@runCatching
        activeDb.collection("users").document(uid).collection("devices").document(deviceId).delete().await()
    }

    companion object {
        private const val TAG = "DeviceSessionMgr"
        private const val PREFS_NAME = "utsav_device_role_prefs"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_ROLE = "account_role"
        private const val KEY_ROLE_CONFIRMED = "account_role_confirmed"
        private const val KEY_SEATS = "operator_device_seats"

        fun readLocalRole(context: Context): UserAccountRole {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return UserAccountRole.fromId(prefs.getString(KEY_ROLE, UserAccountRole.CUSTOMER.id))
        }

        fun readHasConfirmedRole(context: Context): Boolean {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getBoolean(KEY_ROLE_CONFIRMED, false)
        }

        fun readLocalDeviceSeats(context: Context): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return OperatorPricingPolicy.clampDevices(prefs.getInt(KEY_SEATS, 1))
        }

        fun saveExplicitAuthRoleSync(
            context: Context,
            role: UserAccountRole,
            seats: Int,
            markConfirmed: Boolean = true
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString(KEY_ROLE, role.id)
                .putInt(KEY_SEATS, OperatorPricingPolicy.clampDevices(seats))
                .putBoolean(KEY_ROLE_CONFIRMED, markConfirmed)
                .commit()
        }

        fun clearRoleConfirmationSync(context: Context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_ROLE_CONFIRMED, false).commit()
        }
    }
}
