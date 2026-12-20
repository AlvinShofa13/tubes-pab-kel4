package com.example.tubes_app.data.local

import android.content.Context
import com.example.tubes_app.data.model.KatalogOpsi_066
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class CartItemAtk_066(
    val katalogId: Int,
    val namaItem: String,
    val spesifikasi: String,
    val harga: Int,
    val stok: Int,
    val gambarUrl: String?,
    val jumlah: Int
)

object KeranjangAtkManager_066 {

    private const val PREFS_NAME_066 = "keranjang_atk_prefs_066"
    private const val KEY_CART_JSON_066 = "cart_items_json_066"
    private val gson_066 = Gson()

    fun getItems_066(context: Context): List<CartItemAtk_066> {
        val prefs = context.getSharedPreferences(PREFS_NAME_066, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CART_JSON_066, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<CartItemAtk_066>>() {}.type
            gson_066.fromJson<List<CartItemAtk_066>>(raw, type).orEmpty()
        }.getOrDefault(emptyList())
    }

    fun tambahItem_066(context: Context, item: KatalogOpsi_066, tambahQty: Int = 1): List<CartItemAtk_066> {
        if (item.stok <= 0 || tambahQty <= 0) return getItems_066(context)
        val list = getItems_066(context).toMutableList()
        val idx = list.indexOfFirst { it.katalogId == item.id }
        if (idx >= 0) {
            val existing = list[idx]
            val newQty = (existing.jumlah + tambahQty).coerceAtMost(item.stok)
            list[idx] = existing.copy(
                namaItem = item.namaItem,
                spesifikasi = item.spesifikasi,
                harga = item.harga,
                stok = item.stok,
                gambarUrl = item.gambarUrl,
                jumlah = newQty
            )
        } else {
            list.add(
                CartItemAtk_066(
                    katalogId = item.id,
                    namaItem = item.namaItem,
                    spesifikasi = item.spesifikasi,
                    harga = item.harga,
                    stok = item.stok,
                    gambarUrl = item.gambarUrl,
                    jumlah = tambahQty.coerceAtMost(item.stok)
                )
            )
        }
        saveItems_066(context, list)
        return list
    }

    fun ubahJumlah_066(context: Context, katalogId: Int, jumlahBaru: Int): List<CartItemAtk_066> {
        val list = getItems_066(context).toMutableList()
        val idx = list.indexOfFirst { it.katalogId == katalogId }
        if (idx >= 0) {
            if (jumlahBaru <= 0) {
                list.removeAt(idx)
            } else {
                val maxStok = list[idx].stok.coerceAtLeast(1)
                list[idx] = list[idx].copy(jumlah = jumlahBaru.coerceAtMost(maxStok))
            }
            saveItems_066(context, list)
        }
        return list
    }

    fun hapusItem_066(context: Context, katalogId: Int): List<CartItemAtk_066> {
        val list = getItems_066(context).filterNot { it.katalogId == katalogId }
        saveItems_066(context, list)
        return list
    }

    fun sinkronkanDariKatalog_066(
        context: Context,
        katalogAtkList: List<KatalogOpsi_066>
    ): List<CartItemAtk_066> {
        val current = getItems_066(context)
        if (current.isEmpty() || katalogAtkList.isEmpty()) return current

        val map = katalogAtkList.associateBy { it.id }
        val synced = current.mapNotNull { cart ->
            val fresh = map[cart.katalogId] ?: return@mapNotNull cart
            if (fresh.stok <= 0) return@mapNotNull null
            cart.copy(
                namaItem = fresh.namaItem,
                spesifikasi = fresh.spesifikasi,
                harga = fresh.harga,
                stok = fresh.stok,
                gambarUrl = fresh.gambarUrl,
                jumlah = cart.jumlah.coerceAtMost(fresh.stok)
            )
        }
        saveItems_066(context, synced)
        return synced
    }

    fun kosongkan_066(context: Context) {
        saveItems_066(context, emptyList())
    }

    private fun saveItems_066(context: Context, list: List<CartItemAtk_066>) {
        val prefs = context.getSharedPreferences(PREFS_NAME_066, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CART_JSON_066, gson_066.toJson(list)).apply()
    }
}
