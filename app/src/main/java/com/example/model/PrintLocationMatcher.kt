package com.example.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class MarketplaceFulfillmentMode(
    val id: String,
    val labelHindi: String,
    val shortLabel: String
) {
    SELF_PICKUP(
        id = "pickup",
        labelHindi = "दुकान से खुद उठाएँ (₹0 डिलीवरी)",
        shortLabel = "Self Pickup ₹0"
    ),
    LOCAL_DELIVERY(
        id = "local",
        labelHindi = "लोकल एरिया डिलीवरी (कम खर्च)",
        shortLabel = "Local Delivery"
    );

    companion object {
        fun fromId(id: String?): MarketplaceFulfillmentMode =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: SELF_PICKUP
    }
}

data class GeoPoint(
    val lat: Double,
    val lng: Double
) {
    fun isValid(): Boolean =
        lat in -90.0..90.0 && lng in -180.0..180.0 && !(lat == 0.0 && lng == 0.0)
}

data class OperatorLocationProfile(
    val city: String = "",
    val stateOrRegion: String = "",
    val country: String = "India",
    val postalCode: String = "",
    val geoPoint: GeoPoint? = null,
    val supportsPickup: Boolean = true,
    val supportsLocalDelivery: Boolean = true
)

data class MatchedPrintOperator(
    val operator: PrintOperatorProfile,
    val matchRank: Int,
    val badgeHindi: String,
    val distanceKm: Double? = null,
    val cleanMachineDetails: String = "",
    val supportsPickup: Boolean = true,
    val supportsLocalDelivery: Boolean = true,
    val displayTurnaround: String = ""
)

object PrintLocationMatcher {
    private val GEO_TAG_REGEX = Regex("""\s*\[loc:(-?\d+(?:\.\d+)?),(-?\d+(?:\.\d+)?)\]""")
    private val TURNAROUND_MODE_REGEX = Regex("""^(Pickup\s*\+\s*Local|Pickup\s+Only|Local\s+Only)\s*•\s*""", RegexOption.IGNORE_CASE)

    val supportedCountries: List<String> = listOf(
        "India",
        "USA",
        "UK",
        "Canada",
        "UAE",
        "Australia",
        "Global"
    )

    fun normalizePostalCode(raw: String): String =
        raw.trim().uppercase().replace(Regex("""[^A-Z0-9\-\s]"""), "").take(12)

    fun compactPostal(raw: String): String =
        normalizePostalCode(raw).replace(" ", "").replace("-", "")

    fun encodeStateAndCountry(state: String, country: String): String {
        val cleanState = state.trim().replace(",", " ").take(36)
        val cleanCountry = country.trim().ifBlank { "India" }.take(20)
        return if (cleanState.isBlank()) cleanCountry else "$cleanState, $cleanCountry"
    }

    fun parseStateAndCountry(raw: String): Pair<String, String> {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return "" to "India"
        val lastComma = trimmed.lastIndexOf(',')
        if (lastComma > 0) {
            val left = trimmed.substring(0, lastComma).trim()
            val right = trimmed.substring(lastComma + 1).trim()
            if (supportedCountries.any { it.equals(right, ignoreCase = true) }) {
                return left to right
            }
        }
        return if (supportedCountries.any { it.equals(trimmed, ignoreCase = true) }) {
            "" to trimmed
        } else {
            trimmed to "India"
        }
    }

    fun encodeGeoIntoMachineDetails(details: String, geoPoint: GeoPoint?): String {
        val base = stripGeoTag(details).trim()
        if (geoPoint == null || !geoPoint.isValid()) return base.take(220)
        val tag = String.format(java.util.Locale.US, " [loc:%.4f,%.4f]", geoPoint.lat, geoPoint.lng)
        val maxBase = (220 - tag.length).coerceAtLeast(0)
        return (base.take(maxBase).trimEnd() + tag).trim()
    }

    fun extractGeoTag(rawDetails: String): GeoPoint? {
        val match = GEO_TAG_REGEX.find(rawDetails) ?: return null
        val lat = match.groupValues[1].toDoubleOrNull() ?: return null
        val lng = match.groupValues[2].toDoubleOrNull() ?: return null
        return GeoPoint(lat, lng).takeIf { it.isValid() }
    }

    fun stripGeoTag(rawDetails: String): String =
        rawDetails.replace(GEO_TAG_REGEX, "").trim()

    fun encodeTurnaroundWithModes(
        turnaround: String,
        supportsPickup: Boolean,
        supportsLocalDelivery: Boolean
    ): String {
        val clean = stripTurnaroundModes(turnaround).ifBlank { "24 घंटे" }
        val prefix = when {
            supportsPickup && supportsLocalDelivery -> "Pickup + Local"
            supportsLocalDelivery -> "Local Only"
            else -> "Pickup Only"
        }
        return "$prefix • $clean".take(60)
    }

    fun parseFulfillmentModes(turnaroundText: String): Pair<Boolean, Boolean> {
        val trimmed = turnaroundText.trim()
        return when {
            trimmed.startsWith("Pickup Only", ignoreCase = true) -> true to false
            trimmed.startsWith("Local Only", ignoreCase = true) -> false to true
            else -> true to true
        }
    }

    fun stripTurnaroundModes(turnaroundText: String): String =
        turnaroundText.trim().replace(TURNAROUND_MODE_REGEX, "").trim()

    fun haversineKm(a: GeoPoint, b: GeoPoint): Double {
        val r = 6371.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLng = Math.toRadians(b.lng - a.lng)
        val sinLat = sin(dLat / 2.0)
        val sinLng = sin(dLng / 2.0)
        val h = sinLat * sinLat +
            cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sinLng * sinLng
        val c = 2.0 * atan2(sqrt(h), sqrt((1.0 - h).coerceAtLeast(0.0)))
        return r * c
    }

    fun formatDistanceKm(km: Double): String {
        return when {
            km < 1.0 -> "${(km * 1000).roundToInt().coerceAtLeast(100)} मी. दूर"
            km < 10.0 -> String.format(java.util.Locale.US, "%.1f किमी दूर", km)
            else -> "${km.roundToInt()} किमी दूर"
        }
    }

    /**
     * Ranks approved Print Operators near the user using:
     * 1) Exact Pincode / Postal / ZIP code match (India + Global)
     * 2) Optional live GPS distance (Haversine km, zero external API)
     * 3) Postal prefix match (same nearby zone/district)
     * 4) Same city match
     * 5) Same state / country match
     */
    fun matchAndSortOperators(
        operators: List<PrintOperatorProfile>,
        userCity: String,
        userPostalCode: String,
        userCountry: String,
        userGeo: GeoPoint?,
        selectedCategory: PrintPartnerCategory?,
        query: String
    ): List<MatchedPrintOperator> {
        val cleanCity = userCity.trim().lowercase()
        val cleanPostal = compactPostal(userPostalCode)
        val postalPrefix = cleanPostal.take(3)
        val cleanCountry = userCountry.trim().lowercase()
        val q = query.trim().lowercase()

        return operators
            .filter { op ->
                val matchesCat = selectedCategory == null || selectedCategory.id in op.serviceIds
                val cleanDetails = stripGeoTag(op.machineDetails)
                val matchesQuery = q.isBlank() ||
                    op.city.lowercase().contains(q) ||
                    op.businessName.lowercase().contains(q) ||
                    op.state.lowercase().contains(q) ||
                    compactPostal(op.pincode).lowercase().contains(compactPostal(q).lowercase()) ||
                    op.pincode.lowercase().contains(q) ||
                    cleanDetails.lowercase().contains(q)
                matchesCat && matchesQuery
            }
            .map { op ->
                val opGeo = extractGeoTag(op.machineDetails)
                val distance = if (userGeo != null && userGeo.isValid() && opGeo != null) {
                    haversineKm(userGeo, opGeo)
                } else {
                    null
                }
                val opPostal = compactPostal(op.pincode)
                val opCity = op.city.trim().lowercase()
                val (opState, opCountryRaw) = parseStateAndCountry(op.state)
                val opCountry = opCountryRaw.lowercase()

                val exactPostalMatch = cleanPostal.length >= 3 && opPostal == cleanPostal
                val nearbyPostalMatch = cleanPostal.length >= 3 && opPostal.startsWith(postalPrefix)
                val sameCityMatch = cleanCity.length >= 2 && (opCity == cleanCity || opCity.contains(cleanCity) || cleanCity.contains(opCity))
                val sameCountryMatch = cleanCountry.isNotBlank() && cleanCountry != "global" &&
                    (opCountry == cleanCountry || opState.lowercase().contains(cleanCountry))

                val (rank, badge) = when {
                    exactPostalMatch && distance != null -> 0 to "इसी पिनकोड में • ${formatDistanceKm(distance)}"
                    exactPostalMatch -> 0 to "इसी पिनकोड/ZIP में ✓"
                    distance != null && distance <= 25.0 -> 1 to formatDistanceKm(distance)
                    nearbyPostalMatch && distance != null -> 2 to "आस-पास • ${formatDistanceKm(distance)}"
                    nearbyPostalMatch -> 2 to "आस-पास के एरिया में"
                    sameCityMatch && distance != null -> 3 to "उसी शहर में • ${formatDistanceKm(distance)}"
                    sameCityMatch -> 3 to "उसी शहर में"
                    distance != null -> 4 to formatDistanceKm(distance)
                    sameCountryMatch -> 5 to opCountryRaw
                    else -> 6 to opCountryRaw.ifBlank { "Global" }
                }

                val (pickup, localDel) = parseFulfillmentModes(op.turnaroundText)
                MatchedPrintOperator(
                    operator = op,
                    matchRank = rank,
                    badgeHindi = badge,
                    distanceKm = distance,
                    cleanMachineDetails = stripGeoTag(op.machineDetails),
                    supportsPickup = pickup,
                    supportsLocalDelivery = localDel,
                    displayTurnaround = stripTurnaroundModes(op.turnaroundText).ifBlank { "24 घंटे" }
                )
            }
            .sortedWith(
                compareBy<MatchedPrintOperator> { it.matchRank }
                    .thenBy { it.distanceKm ?: Double.MAX_VALUE }
                    .thenByDescending { it.operator.completedOrders }
            )
    }

    fun formatDeliveryAddressPayload(
        mode: MarketplaceFulfillmentMode,
        rawAddress: String,
        postalCode: String
    ): String {
        val cleanPin = normalizePostalCode(postalCode)
        val cleanAddr = rawAddress.trim()
        val combined = when (mode) {
            MarketplaceFulfillmentMode.SELF_PICKUP -> {
                if (cleanPin.isNotBlank()) "SELF PICKUP • PIN: $cleanPin" else "SELF PICKUP"
            }
            MarketplaceFulfillmentMode.LOCAL_DELIVERY -> {
                buildString {
                    append("LOCAL DELIVERY: ")
                    append(cleanAddr.ifBlank { "लोकल एरिया" })
                    if (cleanPin.isNotBlank()) {
                        append(" • PIN: ")
                        append(cleanPin)
                    }
                }
            }
        }
        return combined.take(220)
    }
}
