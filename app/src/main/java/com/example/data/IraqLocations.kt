package com.example.data

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class Governorate(
    val id: String,
    val name: String,
    val centerLat: Double,
    val centerLng: Double
)

object IraqLocations {

    // Full Iraq bounding box (Zakho/Duhok in North -> Fao/Basra in South, Rutba/Anbar in West -> Halabja/Diyala in East)
    const val MIN_LAT = 29.0
    const val MAX_LAT = 37.5
    const val MIN_LNG = 38.7
    const val MAX_LNG = 48.7

    val governorates: List<Governorate> = listOf(
        Governorate("baghdad", "بغداد", 33.3152, 44.3661),
        Governorate("basra", "البصرة", 30.5085, 47.7804),
        Governorate("nineveh", "نينوى", 36.3489, 43.1577),
        Governorate("erbil", "أربيل", 36.1911, 44.0092),
        Governorate("sulaymaniyah", "السليمانية", 35.5650, 45.4377),
        Governorate("duhok", "دهوك", 36.8671, 42.9884),
        Governorate("kirkuk", "كركوك", 35.4681, 44.3922),
        Governorate("najaf", "النجف", 31.9996, 44.3267),
        Governorate("karbala", "كربلاء", 32.6160, 44.0249),
        Governorate("babil", "بابل", 32.4637, 44.4196),
        Governorate("anbar", "الأنبار", 33.4271, 43.3089),
        Governorate("dhi_qar", "ذي قار", 31.0439, 46.2573),
        Governorate("qadisiyah", "القادسية", 31.9929, 44.9255),
        Governorate("muthanna", "المثنى", 31.3188, 45.2804),
        Governorate("maysan", "ميسان", 31.8356, 47.1448),
        Governorate("wasit", "واسط", 32.5128, 45.8182),
        Governorate("salah_ad_din", "صلاح الدين", 34.6079, 43.6793),
        Governorate("diyala", "ديالى", 33.7495, 44.6400)
    )

    val quickJumpGovernorates: List<Governorate> = listOf(
        governorates[0], // بغداد
        governorates[1], // البصرة
        governorates[3], // أربيل
        governorates[2], // نينوى
        governorates[7], // النجف
        governorates[8], // كربلاء
        governorates[9], // بابل
        governorates[4], // السليمانية
        governorates[6], // كركوك
        governorates[10] // الأنبار
    )

    val presets: List<MapPoint> = listOf(
        // بغداد
        MapPoint("المنصور - شارع 14 رمضان", "بغداد", 33.3176, 44.3422),
        MapPoint("الكرادة داخل - ساحة كهرمانة", "بغداد", 33.3041, 44.4265),
        MapPoint("ساحة التحرير", "بغداد", 33.3270, 44.4079),
        MapPoint("زيونة - شارع الربيعي", "بغداد", 33.3324, 44.4526),
        MapPoint("الأعظمية - ساحة عنتر", "بغداد", 33.3724, 44.3647),
        MapPoint("الكاظمية - قرب الحضرة", "بغداد", 33.3799, 44.3372),
        MapPoint("الجادرية - جامعة بغداد", "بغداد", 33.2747, 44.3820),
        MapPoint("الدورة - شارع أبو طيارة", "بغداد", 33.2610, 44.4150),
        MapPoint("شارع فلسطين - ساحة بيروت", "بغداد", 33.3502, 44.4165),
        MapPoint("بغداد الجديدة", "بغداد", 33.3112, 44.4680),
        MapPoint("مول بغداد - الحارثية", "بغداد", 33.3106, 44.3612),
        MapPoint("باب المعظم", "بغداد", 33.3471, 44.3821),
        MapPoint("حي الجامعة", "بغداد", 33.3310, 44.3245),
        MapPoint("الغدير - ساحة ميسلون", "بغداد", 33.3198, 44.4545),
        MapPoint("السيدية - الشارع التجاري", "بغداد", 33.2555, 44.3550),
        MapPoint("العامرية - شارع العمل الشعبي", "بغداد", 33.2975, 44.3168),

        // البصرة
        MapPoint("البصرة - العشار", "البصرة", 30.5085, 47.8211),
        MapPoint("البصرة - شط العرب / الكورنيش", "البصرة", 30.5174, 47.8482),
        MapPoint("البصرة - الزبير", "البصرة", 30.3910, 47.7010),
        MapPoint("البصرة - الفاو", "البصرة", 29.9742, 48.4730),
        MapPoint("مطار البصرة الدولي", "البصرة", 30.5491, 47.6621),

        // نينوى (الموصل)
        MapPoint("الموصل - الساحل الأيسر", "نينوى", 36.3650, 43.1630),
        MapPoint("الموصل - الساحل الأيمن", "نينوى", 36.3350, 43.1180),
        MapPoint("جامعة الموصل", "نينوى", 36.3788, 43.1469),
        MapPoint("تلعفر - المركز", "نينوى", 36.3742, 42.4488),

        // أربيل
        MapPoint("أربيل - القلعة التاريخية", "أربيل", 36.1911, 44.0092),
        MapPoint("أربيل - عينكاوة", "أربيل", 36.2300, 43.9920),
        MapPoint("أربيل - شارع 100", "أربيل", 36.1780, 44.0120),
        MapPoint("مطار أربيل الدولي", "أربيل", 36.2376, 43.9632),

        // السليمانية
        MapPoint("السليمانية - المركز / مولوية", "السليمانية", 35.5613, 45.4304),
        MapPoint("السليمانية - سرجنار", "السليمانية", 35.5880, 45.3820),
        MapPoint("حلبجة - المركز", "السليمانية", 35.1778, 45.9861),

        // دهوك
        MapPoint("دهوك - المركز", "دهوك", 36.8671, 42.9884),
        MapPoint("زاخو - جسر دلال", "دهوك", 37.1436, 42.6819),
        MapPoint("عقرة - المركز", "دهوك", 36.7420, 43.8930),

        // كركوك
        MapPoint("كركوك - القلعة", "كركوك", 35.4681, 44.3922),
        MapPoint("كركوك - طريق بغداد", "كركوك", 35.4380, 44.3750),
        MapPoint("كركوك - الشورجة", "كركوك", 35.4890, 44.4120),

        // النجف الأشرف
        MapPoint("النجف - المدينة القديمة", "النجف", 31.9958, 44.3148),
        MapPoint("النجف - الكوفة", "النجف", 32.0294, 44.4009),
        MapPoint("مطار النجف الدولي", "النجف", 31.9899, 44.4043),

        // كربلاء المقدسة
        MapPoint("كربلاء - المركز", "كربلاء", 32.6160, 44.0249),
        MapPoint("كربلاء - حي الحسين", "كربلاء", 32.6050, 44.0010),
        MapPoint("كربلاء - قضاء الهندية", "كربلاء", 32.5469, 44.2211),

        // بابل (الحلة)
        MapPoint("الحلة - المركز", "بابل", 32.4637, 44.4196),
        MapPoint("بابل الأثرية", "بابل", 32.5422, 44.4210),
        MapPoint("المسيب - المركز", "بابل", 32.7785, 44.2901),
        MapPoint("الإسكندرية - بابل", "بابل", 32.8886, 44.3458),

        // الأنبار
        MapPoint("الرمادي - المركز", "الأنبار", 33.4271, 43.3089),
        MapPoint("الفلوجة - المركز", "الأنبار", 33.3500, 43.7833),
        MapPoint("هيت - المركز", "الأنبار", 33.6367, 42.8277),
        MapPoint("الرطبة - الطريق الدولي", "الأنبار", 33.0381, 40.2848),
        MapPoint("القائم - المركز", "الأنبار", 34.3910, 41.0725),

        // ذي قار (الناصرية)
        MapPoint("الناصرية - المركز", "ذي قار", 31.0439, 46.2573),
        MapPoint("ذي قار - أور الأثرية", "ذي قار", 30.9628, 46.1031),
        MapPoint("الشطرة - المركز", "ذي قار", 31.4091, 46.1727),
        MapPoint("سوق الشيوخ", "ذي قار", 30.8920, 46.4570),

        // القادسية (الديوانية)
        MapPoint("الديوانية - المركز", "القادسية", 31.9929, 44.9255),
        MapPoint("عفك - القادسية", "القادسية", 32.0630, 45.2490),
        MapPoint("الشامية - القادسية", "القادسية", 31.9626, 44.5994),

        // المثنى (السماوة)
        MapPoint("السماوة - المركز", "المثنى", 31.3188, 45.2804),
        MapPoint("الرميثة - المثنى", "المثنى", 31.5290, 45.2030),

        // ميسان (العمارة)
        MapPoint("العمارة - المركز", "ميسان", 31.8356, 47.1448),
        MapPoint("علي الغربي - ميسان", "ميسان", 32.4610, 46.6870),
        MapPoint("المجر الكبير - ميسان", "ميسان", 31.5840, 47.1630),

        // واسط (الكوت)
        MapPoint("الكوت - المركز / السدة", "واسط", 32.5128, 45.8182),
        MapPoint("الصويرة - واسط", "واسط", 32.9260, 44.7750),
        MapPoint("العزيزية - واسط", "واسط", 32.9090, 45.0640),

        // صلاح الدين
        MapPoint("تكريت - المركز", "صلاح الدين", 34.6079, 43.6793),
        MapPoint("سامراء - المركز", "صلاح الدين", 34.1983, 43.8742),
        MapPoint("بلد - صلاح الدين", "صلاح الدين", 34.0149, 44.1457),
        MapPoint("بيجي - صلاح الدين", "صلاح الدين", 34.9292, 43.4910),

        // ديالى
        MapPoint("بعقوبة - المركز", "ديالى", 33.7495, 44.6400),
        MapPoint("الخالص - ديالى", "ديالى", 33.8380, 44.5250),
        MapPoint("خانقين - ديالى", "ديالى", 34.3480, 45.3900),
        MapPoint("المقدادية - ديالى", "ديالى", 33.9780, 44.9370)
    )

    val defaultPickup = presets[0] // المنصور - بغداد
    val defaultDropoff = presets[1] // الكرادة داخل - بغداد

    data class DemoCaptain(
        val name: String,
        val phone: String,
        val plate: String,
        val rating: Double
    )

    val demoCaptains: List<DemoCaptain> = listOf(
        DemoCaptain("مصطفى الجبوري", "07714567890", "بغداد 42819 خ", 4.9),
        DemoCaptain("حيدر الساعدي", "07809876543", "البصرة 11504 ج", 4.8),
        DemoCaptain("كرار الشمري", "07703322114", "بابل 77231 ط", 4.9),
        DemoCaptain("أحمد الدليمي", "07815544332", "الأنبار 90412 ك", 4.7),
        DemoCaptain("سجاد العبيدي", "07726655889", "النجف 58320 هـ", 5.0)
    )

    fun captainForVehicle(vehicle: VehicleType): DemoCaptain = when (vehicle) {
        VehicleType.TUKTUK -> demoCaptains[0]
        VehicleType.STUTTA -> demoCaptains[1]
        VehicleType.KIA -> demoCaptains[2]
        VehicleType.CRANE -> demoCaptains[3]
    }

    fun calculateDistanceKm(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2).pow(2.0)
        val c = 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
        val straight = r * c
        return (straight * 1.24).coerceAtLeast(1.0)
    }

    fun totalRouteDistanceKm(
        pickup: MapPoint,
        stop: MapPoint?,
        dropoff: MapPoint
    ): Double {
        return if (stop != null) {
            calculateDistanceKm(pickup.lat, pickup.lng, stop.lat, stop.lng) +
                calculateDistanceKm(stop.lat, stop.lng, dropoff.lat, dropoff.lng)
        } else {
            calculateDistanceKm(pickup.lat, pickup.lng, dropoff.lat, dropoff.lng)
        }
    }

    fun nearestLocationName(lat: Double, lng: Double): MapPoint {
        val nearestPreset = presets.minByOrNull {
            val dLat = it.lat - lat
            val dLng = it.lng - lng
            dLat * dLat + dLng * dLng
        }
        val distPreset = nearestPreset?.let { calculateDistanceKm(lat, lng, it.lat, it.lng) } ?: Double.MAX_VALUE
        if (nearestPreset != null && distPreset < 5.0) {
            return MapPoint(nearestPreset.name, nearestPreset.district, lat, lng)
        }

        val nearestGov = governorates.minByOrNull {
            val dLat = it.centerLat - lat
            val dLng = it.centerLng - lng
            dLat * dLat + dLng * dLng
        } ?: governorates[0]

        return MapPoint(
            name = "قرب ${nearestGov.name} (${String.format("%.3f", lat)}, ${String.format("%.3f", lng)})",
            district = nearestGov.name,
            lat = lat,
            lng = lng
        )
    }

    fun parseWazeOrCoords(input: String): MapPoint? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        val regexes = listOf(
            Regex("""ll=(-?\d+\.?\d*)[,%2C\s]+(-?\d+\.?\d*)"""),
            Regex("""q=(-?\d+\.?\d*)[,%2C\s]+(-?\d+\.?\d*)"""),
            Regex("""@(-?\d+\.?\d*),(-?\d+\.?\d*)"""),
            Regex("""(-?\d{2}\.\d+)[,\s]+(-?\d{2}\.\d+)""")
        )

        for (regex in regexes) {
            val match = regex.find(trimmed) ?: continue
            val lat = match.groupValues[1].toDoubleOrNull() ?: continue
            val lng = match.groupValues[2].toDoubleOrNull() ?: continue
            if (lat in 28.5..38.0 && lng in 38.0..49.5) {
                val label = nearestLocationName(lat, lng)
                return MapPoint(
                    name = "موقع Waze (${label.district})",
                    district = label.district,
                    lat = lat,
                    lng = lng
                )
            }
        }
        return null
    }
}
