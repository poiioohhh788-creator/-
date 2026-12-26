package com.example.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CargoType
import com.example.data.CraneIssue
import com.example.data.Governorate
import com.example.data.IraqLocations
import com.example.data.MapPickTarget
import com.example.data.MapPoint
import com.example.data.PricingEngine
import com.example.data.VehicleType
import com.example.ui.components.FareCalculatorDialog
import com.example.ui.components.IraqInteractiveMap
import com.example.ui.components.PromoCodesHubDialog
import com.example.ui.components.PromoSavingsBanner
import com.example.ui.components.VehicleSelectorCard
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
import com.example.ui.theme.WazeBlue
import com.example.ui.theme.WazeBlueBg
import com.example.util.PlatformIntents
import com.example.viewmodel.SikkaUiState
import java.util.Locale

@Composable
fun HomeBookingScreen(
    state: SikkaUiState,
    onSelectVehicle: (VehicleType) -> Unit,
    onSetPickup: (MapPoint) -> Unit,
    onSetDropoff: (MapPoint) -> Unit,
    onSetStop: (MapPoint?) -> Unit,
    onToggleExtraStop: () -> Unit,
    onStartMapPick: (MapPickTarget) -> Unit,
    onMapTap: (Double, Double) -> Unit,
    onGpsLocate: (MapPickTarget) -> Unit,
    onApplyWazeLink: (MapPickTarget, String) -> Boolean,
    onLandmarkChange: (String) -> Unit,
    onSelectCargo: (CargoType) -> Unit,
    onCustomCargoNoteChange: (String) -> Unit,
    onCargoImagePicked: (String?) -> Unit,
    onToggleHelper: (Boolean) -> Unit,
    onSelectCraneIssue: (CraneIssue) -> Unit,
    onPromoInputChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onApplySpecificPromo: (String) -> Unit,
    onClearPromo: () -> Unit,
    onAddCustomPromo: (String, Boolean, Int, String, Boolean) -> String?,
    onDeleteCustomPromo: (String) -> Unit,
    onAdjustNegotiation: (Int) -> Unit,
    onResetNegotiation: () -> Unit,
    onPlaceOrder: () -> Unit,
    onGovernorateJump: (Governorate) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingGpsTarget by remember { mutableStateOf(MapPickTarget.PICKUP) }
    var wazeDialogTarget by remember { mutableStateOf<MapPickTarget?>(null) }
    var presetDialogTarget by remember { mutableStateOf<MapPickTarget?>(null) }
    var showPromoHubDialog by remember { mutableStateOf(false) }
    var showFareCalculator by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Always update location cleanly using real GPS when available or Baghdad default
        onGpsLocate(pendingGpsTarget)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        onCargoImagePicked(uri?.toString())
    }

    fun requestGps(target: MapPickTarget) {
        pendingGpsTarget = target
        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val fare = state.fare

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgLight)
    ) {
        // Upper Half: Full-Iraq Interactive Map (Live OSM + Offline Vector Fallback)
        IraqInteractiveMap(
            pickup = state.pickup,
            dropoff = state.dropoff,
            extraStop = state.extraStop,
            pickTarget = state.mapPickTarget,
            onMapTap = onMapTap,
            onCancelPick = { onStartMapPick(MapPickTarget.NONE) },
            onGpsClick = { requestGps(MapPickTarget.PICKUP) },
            focusTarget = state.mapFocusTarget,
            focusZoom = state.mapFocusZoom,
            onGovernorateJump = onGovernorateJump,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.42f)
        )

        // Lower Half: Rounded Bottom Sheet Booking Card
        Surface(
            color = CardWhite,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.58f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sheet drag handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BorderSoft)
                )

                // Promotional savings badge
                PromoSavingsBanner()

                // 4 Vehicle cards row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VehicleType.entries.forEach { vehicle ->
                        VehicleSelectorCard(
                            vehicle = vehicle,
                            selected = state.selectedVehicle == vehicle,
                            onClick = { onSelectVehicle(vehicle) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Pickup Location Card
                LocationActionField(
                    label = "نقطة الانطلاق",
                    point = state.pickup,
                    accentColor = AmberBright,
                    isPickup = true,
                    onPickPreset = { presetDialogTarget = MapPickTarget.PICKUP },
                    onGpsClick = { requestGps(MapPickTarget.PICKUP) },
                    onMapPickClick = { onStartMapPick(MapPickTarget.PICKUP) },
                    onPasteWazeClick = { wazeDialogTarget = MapPickTarget.PICKUP },
                    onPreviewWazeClick = {
                        PlatformIntents.openWaze(context, state.pickup.lat, state.pickup.lng)
                    }
                )

                // Optional Extra Stop Card
                AnimatedVisibility(visible = state.showExtraStopRow) {
                    LocationActionField(
                        label = "نقطة توقف إضافية",
                        point = state.extraStop ?: MapPoint("اضغط لاختيار نقطة التوقف", "بغداد", 33.3270, 44.4079),
                        accentColor = SuccessGreen,
                        isPickup = false,
                        onPickPreset = { presetDialogTarget = MapPickTarget.STOP },
                        onGpsClick = { requestGps(MapPickTarget.STOP) },
                        onMapPickClick = { onStartMapPick(MapPickTarget.STOP) },
                        onPasteWazeClick = { wazeDialogTarget = MapPickTarget.STOP },
                        onPreviewWazeClick = {
                            val pt = state.extraStop ?: IraqLocations.presets[2]
                            PlatformIntents.openWaze(context, pt.lat, pt.lng)
                        },
                        onRemove = onToggleExtraStop
                    )
                }

                // Dropoff Location Card
                LocationActionField(
                    label = "نقطة الوصول",
                    point = state.dropoff,
                    accentColor = SlateInk,
                    isPickup = false,
                    onPickPreset = { presetDialogTarget = MapPickTarget.DROPOFF },
                    onGpsClick = { requestGps(MapPickTarget.DROPOFF) },
                    onMapPickClick = { onStartMapPick(MapPickTarget.DROPOFF) },
                    onPasteWazeClick = { wazeDialogTarget = MapPickTarget.DROPOFF },
                    onPreviewWazeClick = {
                        PlatformIntents.openWaze(context, state.dropoff.lat, state.dropoff.lng)
                    }
                )

                // Add stop button + Fare Calculator button + Distance summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onToggleExtraStop,
                        modifier = Modifier.testTag("toggle_extra_stop_button")
                    ) {
                        Icon(
                            imageVector = if (state.showExtraStopRow) Icons.Default.Close else Icons.Default.AddLocationAlt,
                            contentDescription = "نقطة توقف إضافية",
                            tint = AmberDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (state.showExtraStopRow) "إزالة التوقف" else "توقف إضافي",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberDark
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { showFareCalculator = true },
                            color = AmberSoft,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("open_fare_calculator_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = "حاسبة الكروة",
                                    tint = AmberDark,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "حاسبة الكروة",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AmberDark
                                )
                            }
                        }

                        Surface(
                            color = BgSubtle,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%.1f", fare.distanceKm)} كم",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateInk,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Landmark input field
                OutlinedTextField(
                    value = state.landmark,
                    onValueChange = onLandmarkChange,
                    label = { Text("نقطة دالة (اختياري)") },
                    placeholder = { Text("مثال: قرب صيدلية أو جامع") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "نقطة دالة",
                            tint = AmberGold
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberBright,
                        unfocusedBorderColor = BorderSoft
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("landmark_input")
                )

                // Conditional Crane Issue Selector
                AnimatedVisibility(visible = state.selectedVehicle.isCrane) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmergencyRedBg.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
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
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "حالة السيارة",
                                    tint = EmergencyRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "تحديد حالة السيارة للكرين:",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmergencyRed
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CraneIssue.entries.forEach { issue ->
                                    val selected = state.craneIssue == issue
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectCraneIssue(issue) },
                                        label = {
                                            Text(
                                                text = issue.arabicName,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmergencyRed,
                                            selectedLabelColor = CardWhite,
                                            containerColor = CardWhite
                                        ),
                                        modifier = Modifier.testTag("crane_issue_${issue.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Conditional Helper Toggle for Stutta & Kia
                AnimatedVisibility(visible = state.selectedVehicle.supportsHelper) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AmberContainer,
                        border = BorderStroke(
                            1.dp,
                            if (state.needsHelper) AmberBright else BorderSoft
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = AmberSoft,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.SupportAgent,
                                            contentDescription = "مساعدة تحميل",
                                            tint = AmberDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "أحتاج مساعدة في التحميل/التفريغ",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SlateInk
                                    )
                                    Text(
                                        text = "+4,500 د.ع صافي (عامل مساعد مع الكابتن)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberDark
                                    )
                                }
                            }
                            Switch(
                                checked = state.needsHelper,
                                onCheckedChange = onToggleHelper,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CardWhite,
                                    checkedTrackColor = AmberBright
                                ),
                                modifier = Modifier.testTag("helper_toggle_switch")
                            )
                        }
                    }
                }

                // Cargo Quick Chips (Optional + Other) + Optional Cargo Photo Picker
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نوع الحمولة (اختياري):",
                            style = MaterialTheme.typography.titleSmall,
                            color = SlateInk
                        )
                        if (state.selectedCargo != null) {
                            Text(
                                text = "اضغط مجدداً للإلغاء",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CargoType.entries.forEach { cargo ->
                            val selected = state.selectedCargo == cargo
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCargo(cargo) },
                                label = {
                                    Text(
                                        text = cargo.arabicName,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SlateInk,
                                    selectedLabelColor = AmberBright,
                                    containerColor = BgSubtle
                                ),
                                modifier = Modifier.testTag("cargo_chip_${cargo.name.lowercase()}")
                            )
                        }
                    }

                    AnimatedVisibility(visible = state.selectedCargo == CargoType.OTHER) {
                        OutlinedTextField(
                            value = state.customCargoNote,
                            onValueChange = onCustomCargoNoteChange,
                            label = { Text("اكتب نوع الحمولة (اختياري)") },
                            placeholder = { Text("مثال: أغراض منزلية أو كراتين") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AmberBright,
                                unfocusedBorderColor = BorderSoft
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_cargo_note_input")
                        )
                    }

                    // Cargo Photo Picker row (zero-permission Android Photo Picker)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderSoft),
                            modifier = Modifier.testTag("attach_cargo_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "إرفاق صورة الحمولة",
                                tint = AmberDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.cargoImageUri == null) "إرفاق صورة الحمولة (اختياري)" else "تغيير الصورة",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateInk
                            )
                        }

                        if (state.cargoImageUri != null) {
                            Box(modifier = Modifier.size(48.dp)) {
                                AsyncImage(
                                    model = state.cargoImageUri,
                                    contentDescription = "صورة الحمولة المرفقة",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = EmergencyRed,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                        .clickable { onCargoImagePicked(null) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "إزالة الصورة",
                                            tint = CardWhite,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Promo code row + Prominent Promo Codes Hub button
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "كود الخصم / البروموكود",
                            style = MaterialTheme.typography.titleSmall,
                            color = SlateInk
                        )
                        Surface(
                            onClick = { showPromoHubDialog = true },
                            shape = RoundedCornerShape(50),
                            color = AmberSoft,
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("open_promo_hub_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalOffer,
                                    contentDescription = "عرض البروموكودات",
                                    tint = AmberDark,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "العروض وإضافة كود (${state.allPromos.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AmberDark
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = state.promoInput,
                            onValueChange = onPromoInputChange,
                            placeholder = { Text("كود الخصم: SIKKA20 أو FIRST") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.LocalOffer,
                                    contentDescription = "كود خصم",
                                    tint = AmberGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AmberBright,
                                unfocusedBorderColor = BorderSoft
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("promo_input")
                        )

                        Button(
                            onClick = {
                                if (state.appliedPromo != null) onClearPromo() else onApplyPromo()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.appliedPromo != null) BgSubtle else SlateInk,
                                contentColor = if (state.appliedPromo != null) SlateInk else AmberBright
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("apply_promo_button")
                        ) {
                            Text(
                                text = if (state.appliedPromo != null) "إلغاء" else "تطبيق",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    state.promoMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.promoIsError) EmergencyRed else SuccessGreen,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                // Negotiation & Cash Payment Summary Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BgSubtle,
                    border = BorderStroke(1.dp, BorderSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "اقتراح السعر / مفاوضة سريعة",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateInk
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = CardWhite,
                                    border = BorderStroke(1.dp, BorderSoft)
                                ) {
                                    IconButton(
                                        onClick = { onAdjustNegotiation(-500) },
                                        modifier = Modifier.testTag("negotiate_minus_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Remove,
                                            contentDescription = "تخفيض 500 د.ع",
                                            tint = SlateInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (state.negotiationDelta == 0) "ثابت"
                                    else if (state.negotiationDelta > 0) "+${PricingEngine.formatNumber(state.negotiationDelta)}"
                                    else PricingEngine.formatNumber(state.negotiationDelta),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (state.negotiationDelta == 0) SlateMuted else AmberDark,
                                    modifier = Modifier.clickable { onResetNegotiation() }
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = CardWhite,
                                    border = BorderStroke(1.dp, BorderSoft)
                                ) {
                                    IconButton(
                                        onClick = { onAdjustNegotiation(500) },
                                        modifier = Modifier.testTag("negotiate_plus_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "زيادة 500 د.ع",
                                            tint = SlateInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = BorderSoft)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = "الدفع نقدي",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "نقدي (كاش) — بدون كسور",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SlateInk
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = PricingEngine.formatIqd(fare.marketPrice),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            textDecoration = TextDecoration.LineThrough
                                        ),
                                        color = SlateMuted
                                    )
                                    Text(
                                        text = PricingEngine.formatIqd(fare.finalPrice),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = SlateInk
                                    )
                                }
                                if (fare.savingsVsMarket > 0) {
                                    Text(
                                        text = "توفير ${PricingEngine.formatIqd(fare.savingsVsMarket)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SuccessGreen
                                    )
                                }
                            }
                        }
                    }
                }

                // Wide Golden Primary Order Button
                Button(
                    onClick = onPlaceOrder,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberBright,
                        contentColor = SlateInk
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("order_now_button")
                ) {
                    Text(
                        text = "اطلب الآن - ${state.selectedVehicle.arabicName} (${PricingEngine.formatIqd(fare.finalPrice)})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Waze Link Paste Dialog
    wazeDialogTarget?.let { target ->
        WazePasteDialog(
            onDismiss = { wazeDialogTarget = null },
            onConfirm = { link ->
                val ok = onApplyWazeLink(target, link)
                if (ok) wazeDialogTarget = null
                ok
            }
        )
    }

    // Promo Codes Hub Dialog (Browse + Add Custom + Apply)
    if (showPromoHubDialog) {
        PromoCodesHubDialog(
            promos = state.allPromos,
            activePromoCode = state.appliedPromo?.code,
            onDismiss = { showPromoHubDialog = false },
            onApplyPromo = onApplySpecificPromo,
            onDeleteCustomPromo = onDeleteCustomPromo,
            onCreateCustomPromo = onAddCustomPromo
        )
    }

    // Fare Calculator Dialog (Compare all 4 vehicles from any place in Iraq to another)
    if (showFareCalculator) {
        FareCalculatorDialog(
            initialPickup = state.pickup,
            initialDropoff = state.dropoff,
            appliedPromo = state.appliedPromo,
            onDismiss = { showFareCalculator = false },
            onApplyRouteAndVehicle = { pickup, dropoff, vehicle, helper ->
                onSetPickup(pickup)
                onSetDropoff(dropoff)
                onSelectVehicle(vehicle)
                onToggleHelper(helper)
            }
        )
    }

    // All-Iraq Governorate & District Picker Dialog
    presetDialogTarget?.let { target ->
        DistrictPickerDialog(
            onDismiss = { presetDialogTarget = null },
            onSelect = { point ->
                when (target) {
                    MapPickTarget.PICKUP -> onSetPickup(point)
                    MapPickTarget.DROPOFF -> onSetDropoff(point)
                    MapPickTarget.STOP -> onSetStop(point)
                    MapPickTarget.NONE -> Unit
                }
                presetDialogTarget = null
            }
        )
    }
}

@Composable
private fun LocationActionField(
    label: String,
    point: MapPoint,
    accentColor: Color,
    isPickup: Boolean,
    onPickPreset: () -> Unit,
    onGpsClick: () -> Unit,
    onMapPickClick: () -> Unit,
    onPasteWazeClick: () -> Unit,
    onPreviewWazeClick: () -> Unit,
    onRemove: (() -> Unit)? = null
) {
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
                    .clickable(onClick = onPickPreset),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isPickup) Icons.Default.TripOrigin else Icons.Default.LocationOn,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                    Text(
                        text = point.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = SlateInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (onRemove != null) {
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "حذف التوقف",
                            tint = EmergencyRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3 Practical Options + Waze preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniActionPill(
                    label = "موقعي GPS",
                    icon = Icons.Default.MyLocation,
                    bgColor = CardWhite,
                    tint = AmberDark,
                    onClick = onGpsClick
                )
                MiniActionPill(
                    label = "من الخريطة",
                    icon = Icons.Default.Map,
                    bgColor = CardWhite,
                    tint = SlateInk,
                    onClick = onMapPickClick
                )
                MiniActionPill(
                    label = "رابط Waze",
                    icon = Icons.Default.ContentPaste,
                    bgColor = CardWhite,
                    tint = WazeBlue,
                    onClick = onPasteWazeClick
                )
                MiniActionPill(
                    label = "معاينة في Waze",
                    icon = Icons.Default.Navigation,
                    bgColor = WazeBlueBg,
                    tint = WazeBlue,
                    onClick = onPreviewWazeClick
                )
            }
        }
    }
}

@Composable
private fun MiniActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(0.8.dp, BorderSoft)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WazePasteDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Boolean
) {
    var input by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "لصق رابط موقع من Waze",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "الصق رابط Waze أو Google Maps أو الإحداثيات مثل: 33.315, 44.366",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        showError = false
                    },
                    placeholder = { Text("https://waze.com/ul?ll=33.315,44.366") },
                    isError = showError,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showError) {
                    Text(
                        text = "لم نتمكن من قراءة الإحداثيات. تأكد من صحة الرابط.",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmergencyRed
                    )
                }
                TextButton(
                    onClick = { input = "https://waze.com/ul?ll=33.3270,44.4079&navigate=yes" }
                ) {
                    Text("استخدام رابط تجريبي (ساحة التحرير)")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!onConfirm(input)) showError = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBright, contentColor = SlateInk)
            ) {
                Text("استخراج الموقع")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun DistrictPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (MapPoint) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGov by remember { mutableStateOf<String?>(null) }

    val filteredPoints = remember(searchQuery, selectedGov) {
        IraqLocations.presets.filter { point ->
            val matchesGov = selectedGov == null || point.district == selectedGov
            val matchesQuery = searchQuery.isBlank() ||
                point.name.contains(searchQuery.trim(), ignoreCase = true) ||
                point.district.contains(searchQuery.trim(), ignoreCase = true)
            matchesGov && matchesQuery
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "اختر محافظة أو منطقة في العراق",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث: البصرة، أربيل، الموصل، النجف...") },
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
                        selected = selectedGov == null,
                        onClick = { selectedGov = null },
                        label = { Text("كل العراق", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SlateInk,
                            selectedLabelColor = AmberBright
                        )
                    )
                    IraqLocations.governorates.forEach { gov ->
                        FilterChip(
                            selected = selectedGov == gov.name,
                            onClick = {
                                selectedGov = if (selectedGov == gov.name) null else gov.name
                            },
                            label = { Text(gov.name, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberBright,
                                selectedLabelColor = SlateInk
                            )
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .height(290.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (filteredPoints.isEmpty()) {
                        Text(
                            text = "لا توجد نتائج مطابقة للبحث",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        filteredPoints.forEach { point ->
                            Surface(
                                onClick = { onSelect(point) },
                                shape = RoundedCornerShape(12.dp),
                                color = BgLight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = point.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = SlateInk
                                        )
                                        Text(
                                            text = "محافظة ${point.district}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
