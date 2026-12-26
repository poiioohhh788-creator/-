package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.widget.Toast
import com.example.data.IraqLocations
import com.example.data.MapPoint
import com.example.data.PricingEngine
import com.example.data.SikkaOrderEntity

object PlatformIntents {

    fun openDialer(context: Context, phone: String) {
        runCatching {
            val clean = phone.filter { it.isDigit() || it == '+' }
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "تعذر فتح تطبيق الاتصال", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsApp(context: Context, phone: String, message: String) {
        val digits = phone.filter { it.isDigit() }
        val intl = when {
            digits.startsWith("964") -> digits
            digits.startsWith("0") -> "964${digits.drop(1)}"
            else -> "964$digits"
        }
        val uri = Uri.parse("https://wa.me/$intl?text=${Uri.encode(message)}")
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure {
            shareText(context, message)
        }
    }

    fun openWaze(context: Context, lat: Double, lng: Double) {
        val uri = Uri.parse("https://waze.com/ul?ll=$lat,$lng&navigate=yes")
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "تعذر فتح Waze", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareTripSafety(context: Context, order: SikkaOrderEntity) {
        val message = buildString {
            append("🛡️ مشاركة رحلة سِكّة للأمان\n")
            append("المركبة: ${order.vehicle().arabicName}\n")
            append("الكابتن: ${order.captainName} (${order.captainPlate})\n")
            append("الهاتف: ${order.captainPhone}\n")
            append("من: ${order.pickupName}\n")
            append("إلى: ${order.dropoffName}\n")
            append("السعر الصافي: ${PricingEngine.formatIqd(order.finalPrice)}\n")
            append("رابط الموقع على Waze: https://waze.com/ul?ll=${order.pickupLat},${order.pickupLng}&navigate=yes")
        }
        val uri = Uri.parse("https://wa.me/?text=${Uri.encode(message)}")
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure {
            shareText(context, message)
        }
    }

    private fun shareText(context: Context, text: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "مشاركة تفاصيل الرحلة"))
        }
    }

    /**
     * Plays a crisp double-beep notification chime on native Android using ToneGenerator
     * (native equivalent of Web Audio API alert) when a new captain order arrives.
     */
    fun playNewOrderChime() {
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
        }
    }

    @SuppressLint("MissingPermission")
    fun getLastKnownBaghdadLocation(context: Context): MapPoint {
        return runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val gps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val net = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val best = gps ?: net
            if (best != null && best.latitude in 28.5..38.0 && best.longitude in 38.0..49.5) {
                val nearest = IraqLocations.nearestLocationName(best.latitude, best.longitude)
                MapPoint("موقعي الحالي (${nearest.district})", nearest.district, best.latitude, best.longitude)
            } else {
                MapPoint("موقعي الحالي (المنصور - بغداد)", "بغداد", 33.3176, 44.3422)
            }
        }.getOrElse {
            MapPoint("موقعي الحالي (المنصور - بغداد)", "بغداد", 33.3176, 44.3422)
        }
    }
}
