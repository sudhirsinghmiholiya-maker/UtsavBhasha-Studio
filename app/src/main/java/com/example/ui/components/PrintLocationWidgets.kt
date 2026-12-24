package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.GeoPoint
import com.example.model.PrintLocationMatcher

data class SavedUserLocationPrefs(
    val country: String = "India",
    val city: String = "",
    val postalCode: String = "",
    val geoPoint: GeoPoint? = null
)

object PrintUserLocationStore {
    private const val PREFS_NAME = "utsav_print_location_prefs"
    private const val KEY_COUNTRY = "country"
    private const val KEY_CITY = "city"
    private const val KEY_POSTAL = "postal"
    private const val KEY_LAT = "lat"
    private const val KEY_LNG = "lng"

    fun load(context: Context): SavedUserLocationPrefs {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasCoords = p.contains(KEY_LAT) && p.contains(KEY_LNG)
        val geo = if (hasCoords) {
            GeoPoint(
                lat = p.getString(KEY_LAT, null)?.toDoubleOrNull() ?: 0.0,
                lng = p.getString(KEY_LNG, null)?.toDoubleOrNull() ?: 0.0
            ).takeIf { it.isValid() }
        } else {
            null
        }
        return SavedUserLocationPrefs(
            country = p.getString(KEY_COUNTRY, "India").orEmpty().ifBlank { "India" },
            city = p.getString(KEY_CITY, "").orEmpty(),
            postalCode = p.getString(KEY_POSTAL, "").orEmpty(),
            geoPoint = geo
        )
    }

    fun save(context: Context, prefs: SavedUserLocationPrefs) {
        val edit = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_COUNTRY, prefs.country)
            .putString(KEY_CITY, prefs.city)
            .putString(KEY_POSTAL, prefs.postalCode)
        val geo = prefs.geoPoint
        if (geo != null && geo.isValid()) {
            edit.putString(KEY_LAT, geo.lat.toString())
            edit.putString(KEY_LNG, geo.lng.toString())
        } else {
            edit.remove(KEY_LAT).remove(KEY_LNG)
        }
        edit.apply()
    }
}

@SuppressLint("MissingPermission")
fun readLastKnownCoarseGeoPoint(context: Context): GeoPoint? {
    val hasCoarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasCoarse) return null

    val lm = context.getSystemService(LocationManager::class.java) ?: return null
    val providers = listOf(
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER,
        LocationManager.GPS_PROVIDER
    )
    val best = providers.mapNotNull { provider ->
        runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
    }.maxByOrNull { it.time } ?: return null

    return GeoPoint(best.latitude, best.longitude).takeIf { it.isValid() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserLocationFilterCard(
    country: String,
    city: String,
    postalCode: String,
    geoPoint: GeoPoint?,
    onCountryChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onPostalCodeChange: (String) -> Unit,
    onGeoPointCaptured: (GeoPoint) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val found = readLastKnownCoarseGeoPoint(context)
            if (found != null) {
                onGeoPointCaptured(found)
                onShowMessage("आपकी लोकेशन से नज़दीकी प्रिंटर शॉप्स क्रम में लगी हैं ✓")
            } else {
                onShowMessage("अभी GPS सिग्नल नहीं मिला — कृपया पिनकोड / ZIP कोड और शहर लिखें।")
            }
        } else {
            onShowMessage("लोकेशन अनुमति नहीं मिली — आप शहर व पिनकोड/ZIP से नज़दीकी शॉप खोज सकते हैं।")
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("user_location_filter_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "आपका क्षेत्र (India व Global पिनकोड/ZIP मैच)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PrintLocationMatcher.supportedCountries.forEach { c ->
                    FilterChip(
                        selected = country.equals(c, ignoreCase = true),
                        onClick = { onCountryChange(c) },
                        label = { Text(c) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { onCityChange(it.take(60)) },
                    label = { Text("शहर / एरिया") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("user_location_city_input")
                )
                OutlinedTextField(
                    value = postalCode,
                    onValueChange = { onPostalCodeChange(PrintLocationMatcher.normalizePostalCode(it)) },
                    label = { Text("पिनकोड / ZIP") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("user_location_postal_input")
                )
            }
            OutlinedButton(
                onClick = {
                    val alreadyGranted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (alreadyGranted) {
                        val found = readLastKnownCoarseGeoPoint(context)
                        if (found != null) {
                            onGeoPointCaptured(found)
                            onShowMessage("लाइव लोकेशन अपडेट हुई ✓")
                        } else {
                            onShowMessage("लोकेशन उपलब्ध नहीं है — कृपया पिनकोड / ZIP कोड दर्ज करें।")
                        }
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("user_use_gps_button")
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (geoPoint != null && geoPoint.isValid()) {
                        "लोकेशन सेव है ✓ (दोबारा अपडेट करें)"
                    } else {
                        "मेरी लाइव लोकेशन से पास की दुकानें खोजें"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
