package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.IraqLocations
import com.example.data.MapPoint
import com.example.data.PricingEngine
import com.example.data.PromoCode
import com.example.data.VehicleType
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BgLight
import com.example.ui.theme.BgSubtle
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedBg
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import java.util.Locale
import kotlin.math.ceil

@Composable
fun FareCalculatorDialog(
    initialPickup: MapPoint,
    initialDropoff: MapPoint,
    appliedPromo: PromoCode?,
    onDismiss: () -> Unit,
    onApplyRouteAndVehicle: (pickup: MapPoint, dropoff: MapPoint, vehicle: VehicleType, needsHelper: Boolean) -> Unit
) {
    var fromPoint by remember { mutableStateOf(initialPickup) }
    var toPoint by remember { mutableStateOf(initialDropoff) }
    var needsHelper by remember { mutableStateOf(false) }
    var pickingForFrom by remember { mutableStateOf<Boolean?>(null) }

    val distanceKm = remember(fromPoint, toPoint) {
        IraqLocations.calculateDistanceKm(fromPoint.lat, fromPoint.lng, toPoint.lat, toPoint.lng)
    }
    val roundedKm = ceil(distanceKm.coerceAtLeast(1.0)).toInt()
    val estMinutes = remember(distanceKm) {
        if (distanceKm < 25) (distanceKm * 2.8).toInt().coerceAtLeast(6)
        else (distanceKm * 1.1).toInt().coerceAtLeast(35)
    }
    val estTimeText = if (estMinutes >= 60) {
        val h = estMinutes / 60
        val m = estMinutes % 60
        if (m == 0) "$h ساعة تقريباً" else "$h س و $m د"
    } else {
        "$estMinutes دقيقة تقريباً"
    }

    if (pickingForFrom != null) {
        val isFrom = pickingForFrom == true
        CalculatorPlacePickerDialog(
            title = if (isFrom) "اختر مكان الانطلاق" else "اختر مكان الوصول",
            onDismiss = { pickingForFrom = null },
            onSelect = { point ->
                if (isFrom) fromPoint = point else toPoint = point
                pickingForFrom = null
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = CardWhite,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = "حاسبة الكروة",
                        tint = AmberDark
                    )
                    Text(
                        text = "حاسبة الكروة من مكان لآخر",
                        style = MaterialTheme.typography.titleLarge,
                        color = SlateInk
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(430.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // From / To selector with swap button
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BgLight,
                        border = BorderStroke(1.dp, BorderSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { pickingForFrom = true }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.TripOrigin, contentDescription = null, tint = AmberBright, modifier = Modifier.size(18.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("من (الانطلاق)", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                    Text(
                                        text = "${fromPoint.name} (${fromPoint.district})",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = SlateInk
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSoft)
                                Surface(
                                    shape = CircleShape,
                                    color = CardWhite,
                                    border = BorderStroke(1.dp, BorderSoft)
                                ) {
                                    IconButton(
                                        onClick = {
                                            val tmp = fromPoint
                                            fromPoint = toPoint
                                            toPoint = tmp
                                        },
                                        modifier = Modifier.testTag("calc_swap_points_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SwapVert,
                                            contentDescription = "تبديل الانطلاق والوصول",
                                            tint = AmberDark,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSoft)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { pickingForFrom = false }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = SlateInk, modifier = Modifier.size(18.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("إلى (الوصول)", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                    Text(
                                        text = "${toPoint.name} (${toPoint.district})",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = SlateInk
                                    )
                                }
                            }
                        }
                    }

                    // Distance & Time Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SlateInk,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "المسافة: ${String.format(Locale.US, "%.1f", distanceKm)} كم",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = AmberBright
                            )
                            Text(
                                text = estTimeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = CardWhite
                            )
                        }
                    }

                    // Helper toggle
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberContainer,
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "إضافة مساعد تحميل/تفريغ (+4,500 د.ع)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SlateInk
                            )
                            Switch(
                                checked = needsHelper,
                                onCheckedChange = { needsHelper = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = AmberBright)
                            )
                        }
                    }

                    appliedPromo?.let { promo ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SuccessGreenBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "مطبّق كود الخصم: ${promo.code} (${promo.title})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SuccessGreen,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    Text(
                        text = "الكروة الصافية لكل مركبة (بدون كسور):",
                        style = MaterialTheme.typography.titleSmall,
                        color = SlateInk
                    )

                    VehicleType.entries.forEach { vehicle ->
                        val fare = PricingEngine.calculateFare(
                            vehicle = vehicle,
                            distanceKm = distanceKm,
                            needsHelper = needsHelper,
                            appliedPromo = appliedPromo
                        )
                        val kmCost = (roundedKm - 1).coerceAtLeast(0) * vehicle.perKmPrice

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, if (vehicle.isCrane) EmergencyRed.copy(alpha = 0.45f) else BorderSoft),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_vehicle_row_${vehicle.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VehicleDrawableImage(
                                        resId = vehicle.imageRes,
                                        contentDescription = vehicle.arabicName,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BgSubtle)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = vehicle.arabicName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SlateInk
                                        )
                                        Text(
                                            text = "${PricingEngine.formatNumber(vehicle.baseSikkaPrice)} أساسي + ${PricingEngine.formatNumber(kmCost)} مسافة" +
                                                if (fare.helperFee > 0) " + 4,500 مساعد" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = PricingEngine.formatIqd(fare.marketPrice),
                                            style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                            color = SlateMuted
                                        )
                                        Text(
                                            text = PricingEngine.formatIqd(fare.finalPrice),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (vehicle.isCrane) EmergencyRed else AmberDark
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        onApplyRouteAndVehicle(
                                            fromPoint,
                                            toPoint,
                                            vehicle,
                                            vehicle.supportsHelper && needsHelper
                                        )
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AmberSoft,
                                        contentColor = AmberDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(38.dp)
                                ) {
                                    Text(
                                        text = "اعتماد هذا المسار (${vehicle.arabicName})",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("إغلاق", color = SlateInk)
                }
            }
        )
    }
}

@Composable
private fun CalculatorPlacePickerDialog(
    title: String,
    onDismiss: () -> Unit,
    onSelect: (MapPoint) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var govFilter by remember { mutableStateOf<String?>(null) }

    val results = remember(query, govFilter) {
        IraqLocations.presets.filter { pt ->
            val okGov = govFilter == null || pt.district == govFilter
            val okQ = query.isBlank() ||
                pt.name.contains(query.trim(), ignoreCase = true) ||
                pt.district.contains(query.trim(), ignoreCase = true)
            okGov && okQ
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text(title, style = MaterialTheme.typography.titleLarge, color = SlateInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث عن محافظة أو منطقة...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AmberBright),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = govFilter == null,
                        onClick = { govFilter = null },
                        label = { Text("الكل", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SlateInk, selectedLabelColor = AmberBright)
                    )
                    IraqLocations.governorates.forEach { gov ->
                        FilterChip(
                            selected = govFilter == gov.name,
                            onClick = { govFilter = if (govFilter == gov.name) null else gov.name },
                            label = { Text(gov.name, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberBright, selectedLabelColor = SlateInk)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .height(260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    results.forEach { point ->
                        Surface(
                            onClick = { onSelect(point) },
                            shape = RoundedCornerShape(10.dp),
                            color = BgLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                Text(point.name, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = SlateInk)
                                Text("محافظة ${point.district}", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("رجوع", color = SlateMuted) }
        }
    )
}
