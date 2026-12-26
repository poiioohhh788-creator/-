package com.example.data

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

enum class MainTab {
    HOME, CRANE, ORDERS, ACCOUNT
}

enum class VehicleType(
    val arabicName: String,
    val badgeText: String?,
    val isEmergencyBadge: Boolean,
    val baseSikkaPrice: Int,
    val baseMarketPrice: Int,
    val perKmPrice: Int,
    val supportsHelper: Boolean,
    val isCrane: Boolean,
    val etaMinutes: Int,
    val shortSpec: String,
    @DrawableRes val imageRes: Int
) {
    TUKTUK(
        arabicName = "تكتك",
        badgeText = "سريع",
        isEmergencyBadge = false,
        baseSikkaPrice = 2000,
        baseMarketPrice = 2500,
        perKmPrice = 500,
        supportsHelper = false,
        isCrane = false,
        etaMinutes = 3,
        shortSpec = "مشاوير خفيفة وسريعة",
        imageRes = R.drawable.img_vehicle_tuktuk
    ),
    STUTTA(
        arabicName = "ستوتة",
        badgeText = null,
        isEmergencyBadge = false,
        baseSikkaPrice = 3500,
        baseMarketPrice = 4000,
        perKmPrice = 500,
        supportsHelper = true,
        isCrane = false,
        etaMinutes = 6,
        shortSpec = "نقل بضائع متوسطة",
        imageRes = R.drawable.img_vehicle_stutta
    ),
    KIA(
        arabicName = "كيا حمل",
        badgeText = null,
        isEmergencyBadge = false,
        baseSikkaPrice = 10500,
        baseMarketPrice = 12000,
        perKmPrice = 1000,
        supportsHelper = true,
        isCrane = false,
        etaMinutes = 10,
        shortSpec = "أثاث ومواد بناء ثقيلة",
        imageRes = R.drawable.img_vehicle_kia
    ),
    CRANE(
        arabicName = "كرين طوارئ",
        badgeText = "24 ساعة",
        isEmergencyBadge = true,
        baseSikkaPrice = 22000,
        baseMarketPrice = 25000,
        perKmPrice = 2000,
        supportsHelper = false,
        isCrane = true,
        etaMinutes = 12,
        shortSpec = "سحب وإنقاذ فوري",
        imageRes = R.drawable.img_vehicle_crane
    )
}

enum class CargoType(val arabicName: String) {
    FURNITURE("أثاث"),
    CONSTRUCTION("مواد بناء"),
    APPLIANCES("أجهزة"),
    EXPRESS("توصيل سريع"),
    BROKEN_CAR("سيارة عاطلة"),
    OTHER("أخرى")
}

enum class CraneIssue(val arabicName: String, val subtitle: String) {
    MECHANICAL("عطل ميكانيكي", "توقف المحرك أو القير"),
    LOCKED_TIRES("إطارات مقفولة", "تحتاج ونش وسحب خاص"),
    ACCIDENT("حادث", "أولوية قصوى للطوارئ")
}

enum class OrderStatus(val arabicName: String, val stepIndex: Int) {
    SEARCHING("جاري البحث عن كابتن", 0),
    ON_THE_WAY("الكابتن في الطريق", 1),
    ARRIVED("تم الوصول", 2),
    COMPLETED("مكتمل", 3)
}

enum class MapPickTarget {
    NONE, PICKUP, DROPOFF, STOP
}

data class MapPoint(
    val name: String,
    val district: String,
    val lat: Double,
    val lng: Double
)

data class PromoCode(
    val code: String,
    val title: String,
    val description: String,
    val percentDiscount: Int = 0,
    val fixedDiscount: Int = 0,
    val onlyCrane: Boolean = false,
    val isCustom: Boolean = false
)

data class FareBreakdown(
    val distanceKm: Double,
    val marketPrice: Int,
    val rawSikkaPrice: Int,
    val helperFee: Int,
    val discountAmount: Int,
    val roundedBaseTotal: Int,
    val finalPrice: Int,
    val savingsVsMarket: Int
)

@Entity(tableName = "orders")
data class SikkaOrderEntity(
    @PrimaryKey val id: String,
    val vehicleType: String,
    val pickupName: String,
    val pickupLat: Double,
    val pickupLng: Double,
    val dropoffName: String,
    val dropoffLat: Double,
    val dropoffLng: Double,
    val stopName: String? = null,
    val landmark: String = "",
    val distanceKm: Double,
    val cargoType: String,
    val cargoImageUri: String? = null,
    val needsHelper: Boolean = false,
    val craneIssue: String? = null,
    val marketPrice: Int,
    val discountAmount: Int = 0,
    val promoCode: String? = null,
    val finalPrice: Int,
    val paymentMethod: String = "نقدي (كاش)",
    val status: String,
    val captainName: String,
    val captainPhone: String,
    val captainPlate: String,
    val captainRating: Double,
    val customerName: String = "علي العراقي",
    val customerPhone: String = "07701234567",
    val userRating: Int = 0,
    val userRatingNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isCaptainIncoming: Boolean = false,
    val acceptedByCaptain: Boolean = false
) {
    fun vehicle(): VehicleType =
        runCatching { VehicleType.valueOf(vehicleType) }.getOrDefault(VehicleType.TUKTUK)

    fun cargo(): CargoType =
        runCatching { CargoType.valueOf(cargoType) }.getOrDefault(CargoType.OTHER)

    fun cargoLabel(): String = when {
        cargoType.isBlank() || cargoType == "NONE" -> "غير محدد"
        cargoType.startsWith("CUSTOM:") -> cargoType.removePrefix("CUSTOM:").ifBlank { "أخرى" }
        else -> runCatching { CargoType.valueOf(cargoType).arabicName }.getOrDefault(cargoType)
    }

    fun issue(): CraneIssue? =
        craneIssue?.let { runCatching { CraneIssue.valueOf(it) }.getOrNull() }

    fun orderStatus(): OrderStatus =
        runCatching { OrderStatus.valueOf(status) }.getOrDefault(OrderStatus.SEARCHING)
}
