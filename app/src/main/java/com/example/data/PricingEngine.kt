package com.example.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

object PricingEngine {

    const val HELPER_FEE_IQD = 4500

    val availablePromos: List<PromoCode> = listOf(
        PromoCode(
            code = "SIKKA20",
            title = "خصم 20%",
            description = "على جميع الرحلات والمركبات في العراق",
            percentDiscount = 20
        ),
        PromoCode(
            code = "FIRST",
            title = "خصم 2,000 د.ع",
            description = "هدية أول طلب لك مع تطبيق سِكّة",
            fixedDiscount = 2000
        ),
        PromoCode(
            code = "BAGHDAD10",
            title = "خصم 10%",
            description = "خصم إضافي على أسعار سِكّة الرمزية",
            percentDiscount = 10
        ),
        PromoCode(
            code = "CRANE15",
            title = "خصم 15% كرين",
            description = "خاص بخدمات سحب وإنقاذ السيارات 24 ساعة",
            percentDiscount = 15,
            onlyCrane = true
        )
    )

    /**
     * Rounds any Iraqi Dinar figure strictly to the nearest 500 IQD so customers
     * never deal with fractions or awkward small change when paying cash.
     */
    fun roundTo500(amount: Double): Int {
        if (amount <= 0.0) return 0
        return ((amount / 500.0).roundToInt() * 500).coerceAtLeast(500)
    }

    fun roundTo500(amount: Int): Int = roundTo500(amount.toDouble())

    fun findPromo(rawCode: String, extraPromos: List<PromoCode> = emptyList()): PromoCode? {
        val clean = rawCode.trim().uppercase(Locale.ENGLISH)
        return (availablePromos + extraPromos).firstOrNull { it.code.uppercase(Locale.ENGLISH) == clean }
    }

    fun calculateFare(
        vehicle: VehicleType,
        distanceKm: Double,
        needsHelper: Boolean,
        appliedPromo: PromoCode?,
        negotiationDelta: Int = 0
    ): FareBreakdown {
        val roundedKm = ceil(distanceKm.coerceAtLeast(1.0)).toInt()
        val distanceCost = (roundedKm - 1).coerceAtLeast(0) * vehicle.perKmPrice

        val rawMarket = vehicle.baseMarketPrice + (roundedKm - 1).coerceAtLeast(0) *
            roundTo500(vehicle.perKmPrice * 1.12)
        val helper = if (vehicle.supportsHelper && needsHelper) HELPER_FEE_IQD else 0
        val marketWithHelper = roundTo500(rawMarket + helper)

        val rawSikka = vehicle.baseSikkaPrice + distanceCost
        val subtotalBeforeDiscount = rawSikka + helper

        val rawDiscount = if (appliedPromo != null && (!appliedPromo.onlyCrane || vehicle.isCrane)) {
            if (appliedPromo.percentDiscount > 0) {
                (subtotalBeforeDiscount * appliedPromo.percentDiscount) / 100.0
            } else {
                appliedPromo.fixedDiscount.toDouble()
            }
        } else {
            0.0
        }

        val discountedRounded = roundTo500(
            max(vehicle.baseSikkaPrice.toDouble(), subtotalBeforeDiscount - rawDiscount)
        )
        val actualDiscount = (roundTo500(subtotalBeforeDiscount) - discountedRounded).coerceAtLeast(0)

        val minNegotiated = roundTo500(vehicle.baseSikkaPrice * 0.85)
        val finalRounded = roundTo500(
            (discountedRounded + negotiationDelta).coerceAtLeast(minNegotiated)
        )

        return FareBreakdown(
            distanceKm = distanceKm,
            marketPrice = marketWithHelper,
            rawSikkaPrice = roundTo500(rawSikka),
            helperFee = helper,
            discountAmount = actualDiscount,
            roundedBaseTotal = discountedRounded,
            finalPrice = finalRounded,
            savingsVsMarket = (marketWithHelper - finalRounded).coerceAtLeast(0)
        )
    }

    fun formatIqd(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "${formatter.format(roundTo500OrZero(amount))} د.ع"
    }

    fun formatNumber(amount: Int): String {
        return NumberFormat.getNumberInstance(Locale.US).format(amount)
    }

    /**
     * Calculates the company's commission share from the gross fare,
     * rounded to the nearest 500 IQD (minimum 500 IQD when fare >= 1,000 IQD).
     */
    fun calculateCompanyCommission(grossFare: Int, percent: Int): Int {
        if (grossFare <= 0 || percent <= 0) return 0
        val raw = (grossFare * percent) / 100.0
        val rounded = roundTo500(raw)
        return rounded.coerceAtMost(grossFare)
    }

    fun calculateCaptainNet(grossFare: Int, percent: Int): Int {
        return (grossFare - calculateCompanyCommission(grossFare, percent)).coerceAtLeast(0)
    }

    private fun roundTo500OrZero(amount: Int): Int =
        if (amount <= 0) 0 else roundTo500(amount)
}
