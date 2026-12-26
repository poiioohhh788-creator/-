package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class SikkaRepository(
    context: Context,
    private val orderDao: OrderDao
) {
    private val prefs = context.getSharedPreferences("sikka_wallet_prefs", Context.MODE_PRIVATE)

    val allOrders: Flow<List<SikkaOrderEntity>> = orderDao.observeAllOrders()

    suspend fun ensureSeeded() {
        if (orderDao.countOrders() == 0) {
            val now = System.currentTimeMillis()
            val demoOrders = listOf(
                // Past customer completed orders
                SikkaOrderEntity(
                    id = "SK-1041",
                    vehicleType = VehicleType.TUKTUK.name,
                    pickupName = "المنصور - شارع 14 رمضان",
                    pickupLat = 33.3176,
                    pickupLng = 44.3422,
                    dropoffName = "مول بغداد - الحارثية",
                    dropoffLat = 33.3106,
                    dropoffLng = 44.3612,
                    landmark = "قرب صيدلية الأمل",
                    distanceKm = 2.6,
                    cargoType = CargoType.EXPRESS.name,
                    marketPrice = 3500,
                    finalPrice = 3000,
                    status = OrderStatus.COMPLETED.name,
                    captainName = "مصطفى الجبوري",
                    captainPhone = "07714567890",
                    captainPlate = "بغداد 42819 خ",
                    captainRating = 4.9,
                    userRating = 5,
                    userRatingNote = "وصول سريع وأسلوب راقي جداً",
                    createdAt = now - 86_400_000L * 2,
                    isCaptainIncoming = false
                ),
                SikkaOrderEntity(
                    id = "SK-1042",
                    vehicleType = VehicleType.KIA.name,
                    pickupName = "زيونة - شارع الربيعي",
                    pickupLat = 33.3324,
                    pickupLng = 44.4526,
                    dropoffName = "الكرادة داخل - ساحة كهرمانة",
                    dropoffLat = 33.3041,
                    dropoffLng = 44.4265,
                    landmark = "مقابل جامع الربيعي",
                    distanceKm = 5.4,
                    cargoType = CargoType.FURNITURE.name,
                    needsHelper = true,
                    marketPrice = 22500,
                    discountAmount = 4000,
                    promoCode = "SIKKA20",
                    finalPrice = 16000,
                    status = OrderStatus.COMPLETED.name,
                    captainName = "كرار الشمري",
                    captainPhone = "07703322114",
                    captainPlate = "بغداد 77231 ط",
                    captainRating = 4.9,
                    userRating = 5,
                    userRatingNote = "نقل الأثاث بأمان كامل مع المساعد",
                    createdAt = now - 86_400_000L,
                    isCaptainIncoming = false
                )
            )
            orderDao.insertAll(demoOrders)
        }
    }

    suspend fun insertOrder(order: SikkaOrderEntity) = orderDao.insertOrder(order)

    suspend fun updateStatus(orderId: String, status: OrderStatus) =
        orderDao.updateStatus(orderId, status.name)

    suspend fun saveRating(orderId: String, rating: Int, note: String) =
        orderDao.saveRating(orderId, rating, note, OrderStatus.COMPLETED.name)

    suspend fun deleteOrder(orderId: String) = orderDao.deleteOrder(orderId)

    fun getWalletBalance(): Int = prefs.getInt("wallet_balance", 15000)
    fun setWalletBalance(value: Int) {
        prefs.edit().putInt("wallet_balance", value).apply()
    }

    fun getCashbackTotal(): Int = prefs.getInt("wallet_cashback", 3500)
    fun addCashback(amount: Int) {
        val current = getCashbackTotal()
        val balance = getWalletBalance()
        val rounded = PricingEngine.roundTo500(amount)
        prefs.edit()
            .putInt("wallet_cashback", current + rounded)
            .putInt("wallet_balance", balance + rounded)
            .apply()
    }

    // First-Launch Login Persistence (Name & Phone)
    fun isUserLoggedIn(): Boolean = prefs.getBoolean("user_logged_in", false)
    fun getUserName(): String = prefs.getString("user_name", "") ?: ""
    fun getUserPhone(): String = prefs.getString("user_phone", "") ?: ""

    fun saveUserLogin(name: String, phone: String) {
        prefs.edit()
            .putBoolean("user_logged_in", true)
            .putString("user_name", name.trim())
            .putString("user_phone", phone.trim())
            .apply()
    }

    fun logoutUser() {
        prefs.edit()
            .putBoolean("user_logged_in", false)
            .apply()
    }

    fun getCustomPromos(): List<PromoCode> {
        val raw = prefs.getString("custom_promos_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        PromoCode(
                            code = obj.getString("code"),
                            title = obj.getString("title"),
                            description = obj.optString("description", "كود خصم مضاف يدوياً"),
                            percentDiscount = obj.optInt("percentDiscount", 0),
                            fixedDiscount = obj.optInt("fixedDiscount", 0),
                            onlyCrane = obj.optBoolean("onlyCrane", false),
                            isCustom = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomPromos(list: List<PromoCode>) {
        val arr = JSONArray()
        list.forEach { promo ->
            arr.put(
                JSONObject().apply {
                    put("code", promo.code)
                    put("title", promo.title)
                    put("description", promo.description)
                    put("percentDiscount", promo.percentDiscount)
                    put("fixedDiscount", promo.fixedDiscount)
                    put("onlyCrane", promo.onlyCrane)
                }
            )
        }
        prefs.edit().putString("custom_promos_json", arr.toString()).apply()
    }
}
