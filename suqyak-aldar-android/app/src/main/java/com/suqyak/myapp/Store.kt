package com.suqyak.myapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class StoreZoneConfig(
    val id: String,
    val name: String,
    val pricePerLiter: Double,
    val commissionPercent: Double
)

data class StoredCustomer(
    val id: String,
    val name: String,
    val phone: String,
    val zoneId: String,
    val balance: Long
)

data class StoredInvoice(
    val id: String,
    val customerId: String,
    val liters: Double,
    val totalAmount: Long,
    val commissionAmount: Long,
    val createdAt: Long
)

object Store {
    private const val PREFS_NAME = "suqyak_aldar_prefs"
    private const val KEY_USER = "logged_in_user"
    private const val KEY_CUSTOMERS = "customers_json"
    private const val KEY_INVOICES = "invoices_json"

    var loggedInUser: String? = null
    var currentUser: String? = null

    fun loadSession(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_USER, null)
        loggedInUser = saved
        currentUser = saved
    }

    fun saveSession(context: Context, username: String?) {
        loggedInUser = username
        currentUser = username
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER, username)
            .apply()
    }

    fun getCustomers(context: Context): List<StoredCustomer> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CUSTOMERS, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<StoredCustomer>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list.add(
                StoredCustomer(
                    id = obj.optString("id"),
                    name = obj.optString("name"),
                    phone = obj.optString("phone"),
                    zoneId = obj.optString("zoneId", "default"),
                    balance = obj.optLong("balance", 0L)
                )
            )
        }
        return list
    }

    fun saveCustomers(context: Context, customers: List<StoredCustomer>) {
        val arr = JSONArray()
        customers.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("phone", c.phone)
                    put("zoneId", c.zoneId)
                    put("balance", c.balance)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOMERS, arr.toString())
            .apply()
    }

    fun addInvoice(context: Context, invoice: StoredInvoice) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val arr = JSONArray(prefs.getString(KEY_INVOICES, "[]") ?: "[]")
        arr.put(
            JSONObject().apply {
                put("id", invoice.id)
                put("customerId", invoice.customerId)
                put("liters", invoice.liters)
                put("totalAmount", invoice.totalAmount)
                put("commissionAmount", invoice.commissionAmount)
                put("createdAt", invoice.createdAt)
            }
        )
        prefs.edit().putString(KEY_INVOICES, arr.toString()).apply()
    }
}

object SuqyakStore {
    val defaultZones: List<StoreZoneConfig> = listOf(
        StoreZoneConfig("zone_sahal", "منطقة السهال", 15.0, 5.0),
        StoreZoneConfig("zone_ithyah", "إثيه", 18.0, 5.0)
    )

    fun ensureSeedCustomer(context: Context) {
        val existing = Store.getCustomers(context)
        if (existing.isEmpty()) {
            Store.saveCustomers(
                context,
                listOf(
                    StoredCustomer(
                        id = "CUST-001",
                        name = "عميل تجريبي - سقياك لدارك",
                        phone = "770000000",
                        zoneId = "zone_sahal",
                        balance = 0L
                    )
                )
            )
        }
    }
}
