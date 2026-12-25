package com.example.tubes_app.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Fitur inovasi tombol pintas WhatsApp (deep link) berisi kode pesanan.
 */
object WhatsAppUtils_058 {

    fun bukaChatToko_058(context: Context, kodePesanan: String? = null) {
        val pesan_058 = if (kodePesanan.isNullOrBlank()) {
            "Halo Fotocopy Rangkuti, saya ingin bertanya tentang layanan cetak/ATK."
        } else {
            "Halo Fotocopy Rangkuti, saya ingin menanyakan pesanan #$kodePesanan."
        }
        val url_058 = "https://wa.me/${Constants_058.NOMOR_WA_TOKO_058}?text=${Uri.encode(pesan_058)}"
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url_058)))
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "WhatsApp tidak tersedia. Hubungi toko di ${Constants_058.NOMOR_WA_TOKO_058}.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
