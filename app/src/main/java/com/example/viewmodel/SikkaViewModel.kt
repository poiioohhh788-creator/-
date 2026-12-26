package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CargoType
import com.example.data.CraneIssue
import com.example.data.FareBreakdown
import com.example.data.Governorate
import com.example.data.IraqLocations
import com.example.data.MainTab
import com.example.data.MapPickTarget
import com.example.data.MapPoint
import com.example.data.OrderStatus
import com.example.data.PricingEngine
import com.example.data.PromoCode
import com.example.data.SikkaDatabase
import com.example.data.SikkaOrderEntity
import com.example.data.SikkaRepository
import com.example.data.VehicleType
import com.example.util.PlatformIntents
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class SikkaUiState(
    val isLoggedIn: Boolean = false,
    val userName: String = "",
    val userPhone: String = "",
    val activeTab: MainTab = MainTab.HOME,
    // Booking Form State
    val selectedVehicle: VehicleType = VehicleType.TUKTUK,
    val pickup: MapPoint = IraqLocations.defaultPickup,
    val dropoff: MapPoint = IraqLocations.defaultDropoff,
    val extraStop: MapPoint? = null,
    val showExtraStopRow: Boolean = false,
    val landmark: String = "",
    val selectedCargo: CargoType? = null,
    val customCargoNote: String = "",
    val cargoImageUri: String? = null,
    val needsHelper: Boolean = false,
    val craneIssue: CraneIssue = CraneIssue.MECHANICAL,
    val promoInput: String = "",
    val appliedPromo: PromoCode? = null,
    val promoMessage: String? = null,
    val promoIsError: Boolean = false,
    val negotiationDelta: Int = 0,
    val mapPickTarget: MapPickTarget = MapPickTarget.NONE,
    val mapFocusTarget: Pair<Double, Double>? = null,
    val mapFocusZoom: Int? = null,
    // Orders & Tracking State
    val allOrders: List<SikkaOrderEntity> = emptyList(),
    val activeTrackingOrderId: String? = null,
    val showRatingDialogForOrderId: String? = null,
    // Wallet State
    val walletBalance: Int = 15000,
    val cashbackTotal: Int = 3500,
    val customPromos: List<PromoCode> = emptyList(),
    // Transient toast/snackbar feedback
    val feedbackMessage: String? = null
) {
    val allPromos: List<PromoCode>
        get() = PricingEngine.availablePromos + customPromos
    val fare: FareBreakdown
        get() {
            val dist = IraqLocations.totalRouteDistanceKm(pickup, extraStop, dropoff)
            return PricingEngine.calculateFare(
                vehicle = selectedVehicle,
                distanceKm = dist,
                needsHelper = needsHelper,
                appliedPromo = appliedPromo,
                negotiationDelta = negotiationDelta
            )
        }

    val customerOrders: List<SikkaOrderEntity>
        get() = allOrders.filter { !it.isCaptainIncoming }

    val activeTrackingOrder: SikkaOrderEntity?
        get() = activeTrackingOrderId?.let { id -> allOrders.firstOrNull { it.id == id } }
}

class SikkaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SikkaDatabase.getInstance(application)
    private val repository = SikkaRepository(application, database.orderDao())

    private val _uiState = MutableStateFlow(
        SikkaUiState(
            isLoggedIn = repository.isUserLoggedIn(),
            userName = repository.getUserName(),
            userPhone = repository.getUserPhone(),
            walletBalance = repository.getWalletBalance(),
            cashbackTotal = repository.getCashbackTotal(),
            customPromos = repository.getCustomPromos()
        )
    )
    val uiState: StateFlow<SikkaUiState> = _uiState.asStateFlow()

    private var autoTrackJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.allOrders.collect { orders ->
                _uiState.update { it.copy(allOrders = orders) }
            }
        }
    }

    fun loginUser(rawName: String, rawPhone: String): String? {
        val cleanName = rawName.trim()
        val cleanPhone = rawPhone.filter { it.isDigit() }
        if (cleanName.length < 2) {
            return "الرجاء إدخال الاسم الكامل (حرفان على الأقل)"
        }
        if (cleanPhone.length !in 10..11 || !cleanPhone.startsWith("07")) {
            return "الرجاء إدخال رقم هاتف عراقي صحيح يبدأ بـ 07 (11 رقم)"
        }
        repository.saveUserLogin(cleanName, cleanPhone)
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                userName = cleanName,
                userPhone = cleanPhone,
                feedbackMessage = "أهلاً بك يا $cleanName في سِكّة!"
            )
        }
        return null
    }

    fun logoutUser() {
        repository.logoutUser()
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                activeTrackingOrderId = null,
                activeTab = MainTab.HOME
            )
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                activeTrackingOrderId = null,
                mapPickTarget = MapPickTarget.NONE,
                selectedVehicle = if (tab == MainTab.CRANE) VehicleType.CRANE else it.selectedVehicle,
                selectedCargo = if (tab == MainTab.CRANE) CargoType.BROKEN_CAR else it.selectedCargo
            )
        }
    }

    fun selectVehicle(vehicle: VehicleType) {
        _uiState.update { state ->
            val nextCargo = if (vehicle.isCrane) {
                CargoType.BROKEN_CAR
            } else if (state.selectedCargo == CargoType.BROKEN_CAR) {
                CargoType.EXPRESS
            } else {
                state.selectedCargo
            }
            val promoValid = state.appliedPromo?.let { !it.onlyCrane || vehicle.isCrane } ?: true
            state.copy(
                selectedVehicle = vehicle,
                selectedCargo = nextCargo,
                needsHelper = if (vehicle.supportsHelper) state.needsHelper else false,
                negotiationDelta = 0,
                appliedPromo = if (promoValid) state.appliedPromo else null,
                promoMessage = if (promoValid) state.promoMessage else "هذا الكود مخصص للكرين فقط"
            )
        }
    }

    fun setPickup(point: MapPoint) {
        _uiState.update {
            it.copy(
                pickup = point,
                mapPickTarget = MapPickTarget.NONE,
                mapFocusTarget = point.lat to point.lng,
                mapFocusZoom = 12
            )
        }
    }

    fun setDropoff(point: MapPoint) {
        _uiState.update {
            it.copy(
                dropoff = point,
                mapPickTarget = MapPickTarget.NONE,
                mapFocusTarget = point.lat to point.lng,
                mapFocusZoom = 12
            )
        }
    }

    fun jumpToGovernorate(gov: Governorate) {
        val govPresets = IraqLocations.presets.filter { it.district == gov.name }
        val newPickup = govPresets.firstOrNull() ?: MapPoint(gov.name, gov.name, gov.centerLat, gov.centerLng)
        val newDropoff = govPresets.getOrNull(1) ?: newPickup
        _uiState.update {
            it.copy(
                pickup = newPickup,
                dropoff = newDropoff,
                extraStop = null,
                mapFocusTarget = gov.centerLat to gov.centerLng,
                mapFocusZoom = 11,
                feedbackMessage = "تم الانتقال إلى خريطة محافظة ${gov.name}"
            )
        }
    }

    fun setExtraStop(point: MapPoint?) {
        _uiState.update {
            it.copy(
                extraStop = point,
                showExtraStopRow = point != null || it.showExtraStopRow,
                mapPickTarget = MapPickTarget.NONE
            )
        }
    }

    fun toggleExtraStopRow() {
        _uiState.update { state ->
            if (state.showExtraStopRow) {
                state.copy(showExtraStopRow = false, extraStop = null, mapPickTarget = MapPickTarget.NONE)
            } else {
                state.copy(showExtraStopRow = true)
            }
        }
    }

    fun startMapPick(target: MapPickTarget) {
        _uiState.update {
            it.copy(
                mapPickTarget = if (it.mapPickTarget == target) MapPickTarget.NONE else target,
                feedbackMessage = if (target != MapPickTarget.NONE) {
                    "انقر على أي مكان في الخريطة لتحديد الموقع"
                } else {
                    null
                }
            )
        }
    }

    fun handleMapTap(lat: Double, lng: Double) {
        val target = _uiState.value.mapPickTarget
        val point = IraqLocations.nearestLocationName(lat, lng)
        if (target == MapPickTarget.NONE) {
            _uiState.update {
                it.copy(
                    mapFocusTarget = lat to lng,
                    mapFocusZoom = 12,
                    feedbackMessage = "موقع محدد: ${point.name}"
                )
            }
            return
        }
        when (target) {
            MapPickTarget.PICKUP -> setPickup(point)
            MapPickTarget.DROPOFF -> setDropoff(point)
            MapPickTarget.STOP -> setExtraStop(point)
            MapPickTarget.NONE -> Unit
        }
        showFeedback("تم تحديد: ${point.name}")
    }

    fun applyGpsLocation(target: MapPickTarget) {
        val gpsPoint = PlatformIntents.getLastKnownBaghdadLocation(getApplication())
        when (target) {
            MapPickTarget.DROPOFF -> setDropoff(gpsPoint)
            MapPickTarget.STOP -> setExtraStop(gpsPoint)
            else -> setPickup(gpsPoint)
        }
        showFeedback("تم تحديث الموقع عبر GPS: ${gpsPoint.district}")
    }

    fun applyWazeLink(target: MapPickTarget, rawText: String): Boolean {
        val parsed = IraqLocations.parseWazeOrCoords(rawText) ?: return false
        when (target) {
            MapPickTarget.PICKUP -> setPickup(parsed)
            MapPickTarget.DROPOFF -> setDropoff(parsed)
            MapPickTarget.STOP -> setExtraStop(parsed)
            MapPickTarget.NONE -> setPickup(parsed)
        }
        showFeedback("تم استخراج الإحداثيات من Waze: ${parsed.name}")
        return true
    }

    fun updateLandmark(value: String) {
        _uiState.update { it.copy(landmark = value) }
    }

    fun selectCargo(cargo: CargoType) {
        _uiState.update { state ->
            val next = if (state.selectedCargo == cargo) null else cargo
            state.copy(
                selectedCargo = next,
                customCargoNote = if (next == CargoType.OTHER) state.customCargoNote else ""
            )
        }
    }

    fun updateCustomCargoNote(value: String) {
        _uiState.update { it.copy(customCargoNote = value) }
    }

    fun setCargoImageUri(uri: String?) {
        _uiState.update { it.copy(cargoImageUri = uri) }
        if (uri != null) showFeedback("تم إرفاق صورة الحمولة بنجاح")
    }

    fun toggleHelper(enabled: Boolean) {
        _uiState.update { it.copy(needsHelper = enabled) }
    }

    fun selectCraneIssue(issue: CraneIssue) {
        _uiState.update { it.copy(craneIssue = issue) }
    }

    fun updatePromoInput(value: String) {
        _uiState.update { it.copy(promoInput = value.uppercase(), promoMessage = null, promoIsError = false) }
    }

    fun applyPromoCode(explicitCode: String? = null) {
        val codeToCheck = (explicitCode ?: _uiState.value.promoInput).trim()
        if (codeToCheck.isEmpty()) {
            _uiState.update {
                it.copy(promoMessage = "الرجاء إدخال كود الخصم أولاً", promoIsError = true)
            }
            return
        }
        val promo = PricingEngine.findPromo(codeToCheck, _uiState.value.customPromos)
        val currentVehicle = _uiState.value.selectedVehicle
        when {
            promo == null -> {
                _uiState.update {
                    it.copy(
                        appliedPromo = null,
                        promoMessage = "كود غير صحيح. جرّب SIKKA20 أو FIRST أو أضف كوداً جديداً",
                        promoIsError = true
                    )
                }
            }
            promo.onlyCrane && !currentVehicle.isCrane -> {
                _uiState.update {
                    it.copy(
                        appliedPromo = null,
                        promoMessage = "الكود ${promo.code} مخصص لكرين الطوارئ فقط",
                        promoIsError = true
                    )
                }
            }
            else -> {
                _uiState.update {
                    it.copy(
                        promoInput = promo.code,
                        appliedPromo = promo,
                        promoMessage = "تم تطبيق ${promo.code} (${promo.title}) وتقريب السعر لأقرب 500 د.ع",
                        promoIsError = false
                    )
                }
            }
        }
    }

    fun addCustomPromo(
        rawCode: String,
        isPercent: Boolean,
        value: Int,
        rawDescription: String,
        onlyCrane: Boolean
    ): String? {
        val cleanCode = rawCode.trim().uppercase()
        if (cleanCode.length < 3) {
            return "يجب أن يتكون الكود من 3 أحرف أو أرقام على الأقل"
        }
        if (PricingEngine.findPromo(cleanCode, _uiState.value.customPromos) != null) {
            return "هذا الكود موجود مسبقاً"
        }
        if (isPercent && value !in 1..75) {
            return "أدخل نسبة خصم صحيحة بين 1% و 75%"
        }
        if (!isPercent && value < 500) {
            return "أدخل مبلغ خصم 500 د.ع أو أكثر"
        }

        val roundedFixed = if (isPercent) 0 else PricingEngine.roundTo500(value)
        val title = if (isPercent) "خصم $value%" else "خصم ${PricingEngine.formatIqd(roundedFixed)}"
        val desc = rawDescription.trim().ifBlank {
            if (onlyCrane) "كود مخصص لكرين الطوارئ 24 ساعة" else "كود خصم مخصص على جميع المركبات"
        }
        val promo = PromoCode(
            code = cleanCode,
            title = title,
            description = desc,
            percentDiscount = if (isPercent) value else 0,
            fixedDiscount = roundedFixed,
            onlyCrane = onlyCrane,
            isCustom = true
        )
        val updated = _uiState.value.customPromos + promo
        repository.saveCustomPromos(updated)
        _uiState.update {
            it.copy(
                customPromos = updated,
                feedbackMessage = "تمت إضافة البروموكود $cleanCode بنجاح!"
            )
        }
        return null
    }

    fun deleteCustomPromo(code: String) {
        val updated = _uiState.value.customPromos.filterNot { it.code == code }
        repository.saveCustomPromos(updated)
        _uiState.update { state ->
            val clearActive = state.appliedPromo?.code == code
            state.copy(
                customPromos = updated,
                appliedPromo = if (clearActive) null else state.appliedPromo,
                promoInput = if (clearActive) "" else state.promoInput,
                promoMessage = if (clearActive) null else state.promoMessage,
                feedbackMessage = "تم حذف الكود $code"
            )
        }
    }

    fun clearPromo() {
        _uiState.update {
            it.copy(appliedPromo = null, promoInput = "", promoMessage = null, promoIsError = false)
        }
    }

    fun adjustNegotiation(delta: Int) {
        _uiState.update { state ->
            val next = (state.negotiationDelta + delta).coerceIn(-3000, 5000)
            state.copy(negotiationDelta = next)
        }
    }

    fun resetNegotiation() {
        _uiState.update { it.copy(negotiationDelta = 0) }
    }

    fun placeOrder(forceCrane: Boolean = false) {
        val state = _uiState.value
        val vehicle = if (forceCrane) VehicleType.CRANE else state.selectedVehicle
        val dist = IraqLocations.totalRouteDistanceKm(state.pickup, state.extraStop, state.dropoff)
        val fare = PricingEngine.calculateFare(
            vehicle = vehicle,
            distanceKm = dist,
            needsHelper = if (forceCrane) false else state.needsHelper,
            appliedPromo = state.appliedPromo,
            negotiationDelta = if (forceCrane) 0 else state.negotiationDelta
        )
        val captain = IraqLocations.captainForVehicle(vehicle)
        val orderId = "SK-${UUID.randomUUID().toString().take(4).uppercase()}"

        val serializedCargo = when {
            forceCrane -> CargoType.BROKEN_CAR.name
            state.selectedCargo == null -> "NONE"
            state.selectedCargo == CargoType.OTHER -> {
                val note = state.customCargoNote.trim()
                if (note.isNotEmpty()) "CUSTOM:$note" else CargoType.OTHER.name
            }
            else -> state.selectedCargo.name
        }

        val newOrder = SikkaOrderEntity(
            id = orderId,
            vehicleType = vehicle.name,
            pickupName = state.pickup.name,
            pickupLat = state.pickup.lat,
            pickupLng = state.pickup.lng,
            dropoffName = state.dropoff.name,
            dropoffLat = state.dropoff.lat,
            dropoffLng = state.dropoff.lng,
            stopName = state.extraStop?.name,
            landmark = state.landmark.trim(),
            distanceKm = dist,
            cargoType = serializedCargo,
            cargoImageUri = state.cargoImageUri,
            needsHelper = !forceCrane && vehicle.supportsHelper && state.needsHelper,
            craneIssue = if (vehicle.isCrane) state.craneIssue.name else null,
            marketPrice = fare.marketPrice,
            discountAmount = fare.discountAmount,
            promoCode = state.appliedPromo?.code,
            finalPrice = fare.finalPrice,
            status = OrderStatus.SEARCHING.name,
            captainName = captain.name,
            captainPhone = captain.phone,
            captainPlate = captain.plate,
            captainRating = captain.rating,
            customerName = state.userName.ifBlank { "مستخدم سِكّة" },
            customerPhone = state.userPhone.ifBlank { "07700000000" },
            isCaptainIncoming = false
        )

        viewModelScope.launch {
            repository.insertOrder(newOrder)
            _uiState.update {
                it.copy(
                    activeTab = MainTab.HOME,
                    activeTrackingOrderId = orderId,
                    negotiationDelta = 0
                )
            }
            startAutoProgress(orderId)
        }
    }

    private fun startAutoProgress(orderId: String) {
        autoTrackJob?.cancel()
        autoTrackJob = viewModelScope.launch {
            delay(4500L)
            val current = _uiState.value.allOrders.firstOrNull { it.id == orderId }
            if (current?.orderStatus() == OrderStatus.SEARCHING) {
                repository.updateStatus(orderId, OrderStatus.ON_THE_WAY)
            }
        }
    }

    fun advanceOrderStage(orderId: String) {
        val order = _uiState.value.allOrders.firstOrNull { it.id == orderId } ?: return
        viewModelScope.launch {
            when (order.orderStatus()) {
                OrderStatus.SEARCHING -> repository.updateStatus(orderId, OrderStatus.ON_THE_WAY)
                OrderStatus.ON_THE_WAY -> {
                    repository.updateStatus(orderId, OrderStatus.ARRIVED)
                    _uiState.update { it.copy(showRatingDialogForOrderId = orderId) }
                }
                OrderStatus.ARRIVED -> _uiState.update { it.copy(showRatingDialogForOrderId = orderId) }
                OrderStatus.COMPLETED -> Unit
            }
        }
    }

    fun openOrderTracking(orderId: String) {
        _uiState.update {
            it.copy(activeTrackingOrderId = orderId)
        }
    }

    fun closeTracking() {
        autoTrackJob?.cancel()
        _uiState.update { it.copy(activeTrackingOrderId = null) }
    }

    fun cancelActiveOrder(orderId: String) {
        autoTrackJob?.cancel()
        viewModelScope.launch {
            repository.deleteOrder(orderId)
            _uiState.update {
                it.copy(
                    activeTrackingOrderId = null,
                    feedbackMessage = "تم إلغاء الطلب"
                )
            }
        }
    }

    fun openRatingDialog(orderId: String) {
        _uiState.update { it.copy(showRatingDialogForOrderId = orderId) }
    }

    fun dismissRatingDialog() {
        _uiState.update { it.copy(showRatingDialogForOrderId = null) }
    }

    fun submitRating(orderId: String, stars: Int, note: String) {
        viewModelScope.launch {
            repository.saveRating(orderId, stars.coerceIn(1, 5), note.trim())
            // Reward 500 IQD cashback for rating the completed trip
            repository.addCashback(500)
            _uiState.update {
                it.copy(
                    showRatingDialogForOrderId = null,
                    walletBalance = repository.getWalletBalance(),
                    cashbackTotal = repository.getCashbackTotal(),
                    feedbackMessage = "شكراً لتقييمك! تمت إضافة 500 د.ع كاش باك لمحفظتك"
                )
            }
        }
    }

    fun topUpDemoWallet(amount: Int) {
        val next = repository.getWalletBalance() + amount
        repository.setWalletBalance(next)
        _uiState.update {
            it.copy(
                walletBalance = next,
                feedbackMessage = "تم شحن المحفظة بمبلغ ${PricingEngine.formatIqd(amount)} (تجريبي)"
            )
        }
    }

    fun applyPromoFromWallet(code: String) {
        _uiState.update {
            it.copy(
                activeTab = if (code == "CRANE15") MainTab.CRANE else MainTab.HOME
            )
        }
        if (code == "CRANE15") {
            selectVehicle(VehicleType.CRANE)
        }
        applyPromoCode(code)
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private fun showFeedback(message: String) {
        _uiState.update { it.copy(feedbackMessage = message) }
    }
}
