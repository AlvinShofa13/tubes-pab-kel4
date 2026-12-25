package com.example.tubes_app.ui.pesanan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.tubes_app.R
import com.example.tubes_app.data.model.Pesanan_066
import com.example.tubes_app.utils.FormatUtils_066

class PesananAdapter_066(
    private val isAdminMode_066: Boolean,
    private val onWhatsAppClick_066: ((Pesanan_066) -> Unit)? = null,
    private val onItemClick_066: (Pesanan_066) -> Unit
) : RecyclerView.Adapter<PesananAdapter_066.PesananViewHolder_066>() {

    private val items_066 = mutableListOf<Pesanan_066>()

    fun submitList_066(newItems: List<Pesanan_066>) {
        items_066.clear()
        items_066.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PesananViewHolder_066 {
        val view_066 = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pesanan_066, parent, false)
        return PesananViewHolder_066(view_066)
    }

    override fun onBindViewHolder(holder: PesananViewHolder_066, position: Int) {
        holder.bind_066(items_066[position])
    }

    override fun getItemCount(): Int = items_066.size

    inner class PesananViewHolder_066(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardRoot_066: LinearLayout = itemView.findViewById(R.id.cardPesananRoot_066)
        private val tvKode_066: TextView = itemView.findViewById(R.id.tvKodePesanan_066)
        private val tvTanggal_066: TextView = itemView.findViewById(R.id.tvTanggalPesanan_066)
        private val tvStatusBadge_066: TextView = itemView.findViewById(R.id.tvStatusBadge_066)
        private val tvNamaPelanggan_066: TextView = itemView.findViewById(R.id.tvNamaPelangganItem_066)
        private val tvRingkasan_066: TextView = itemView.findViewById(R.id.tvRingkasanItem_066)
        private val tvLampiran_066: TextView = itemView.findViewById(R.id.tvLampiranItem_066)
        private val bannerSiap_066: LinearLayout = itemView.findViewById(R.id.bannerSiapDiambil_066)
        private val tvLabelTotal_066: TextView = itemView.findViewById(R.id.tvLabelTotal_066)
        private val tvTotalHarga_066: TextView = itemView.findViewById(R.id.tvTotalHarga_066)
        private val tvPeriksaDetail_066: TextView = itemView.findViewById(R.id.tvPeriksaDetail_066)
        private val btnWhatsApp_066: TextView = itemView.findViewById(R.id.btnWhatsAppItem_066)

        fun bind_066(order: Pesanan_066) {
            val ctx = itemView.context
            tvKode_066.text = "#${order.kodePesanan}"
            tvTanggal_066.text = FormatUtils_066.formatTanggal_066(order.createdAt)
            tvTotalHarga_066.text = FormatUtils_066.formatRupiah_066(order.totalHarga)

            val summaryText = when {
                !order.ringkasanItem.isNullOrBlank() -> order.ringkasanItem
                !order.catatan.isNullOrBlank() -> order.catatan
                else -> "Pesanan Cetak / ATK"
            }
            tvRingkasan_066.text = summaryText

            if (isAdminMode_066) {
                val docs = order.dokumen.orEmpty()
                when {
                    docs.isNotEmpty() -> {
                        val firstDoc = docs.first()
                        tvLampiran_066.visibility = View.VISIBLE
                        tvLampiran_066.text = if (docs.size > 1) {
                            "Lampiran: ${firstDoc.namaFile} (+${docs.size - 1} lainnya)"
                        } else {
                            "Lampiran: ${firstDoc.namaFile}"
                        }
                    }
                    !order.buktiPembayaran.isNullOrBlank() -> {
                        tvLampiran_066.visibility = View.VISIBLE
                        tvLampiran_066.text = "Lampiran: Bukti pembayaran"
                    }
                    else -> tvLampiran_066.visibility = View.GONE
                }
                tvNamaPelanggan_066.visibility = View.VISIBLE
                tvNamaPelanggan_066.text = order.namaPelanggan ?: "Pelanggan"
                tvLabelTotal_066.visibility = View.GONE
                tvPeriksaDetail_066.visibility = View.VISIBLE
                tvPeriksaDetail_066.text = if (order.statusPesanan == "Selesai") {
                    "Lihat Detail  \u2192"
                } else {
                    "Periksa & Ubah Status  \u2192"
                }
            } else {
                tvLampiran_066.visibility = View.GONE
                tvNamaPelanggan_066.visibility = View.GONE
                tvLabelTotal_066.visibility = View.VISIBLE
                tvPeriksaDetail_066.visibility = View.GONE
            }

            when (order.statusPesanan) {
                "Siap Diambil" -> {
                    tvStatusBadge_066.setBackgroundResource(R.drawable.bg_badge_success_066)
                    tvStatusBadge_066.setTextColor(ContextCompat.getColor(ctx, R.color.on_success_058))
                    tvStatusBadge_066.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_check_circle_058, 0, 0, 0
                    )
                    tvStatusBadge_066.text = if (isAdminMode_066) "Siap Diambil" else "Siap Diambil di Toko"
                    if (!isAdminMode_066) {
                        cardRoot_066.setBackgroundResource(R.drawable.bg_card_success_066)
                        bannerSiap_066.visibility = View.VISIBLE
                    } else {
                        cardRoot_066.setBackgroundResource(R.drawable.bg_card_058)
                        bannerSiap_066.visibility = View.GONE
                    }
                }
                "Diproses" -> {
                    tvStatusBadge_066.setBackgroundResource(R.drawable.bg_badge_warning_066)
                    tvStatusBadge_066.setTextColor(ContextCompat.getColor(ctx, R.color.on_warning_066))
                    tvStatusBadge_066.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_sync_058, 0, 0, 0
                    )
                    tvStatusBadge_066.text = "Sedang Diproses"
                    cardRoot_066.setBackgroundResource(R.drawable.bg_card_058)
                    bannerSiap_066.visibility = View.GONE
                }
                "Menunggu" -> {
                    tvStatusBadge_066.setBackgroundResource(R.drawable.bg_badge_neutral_066)
                    tvStatusBadge_066.setTextColor(ContextCompat.getColor(ctx, R.color.on_surface_variant_058))
                    tvStatusBadge_066.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_schedule_058, 0, 0, 0
                    )
                    tvStatusBadge_066.text = "Menunggu Konfirmasi"
                    cardRoot_066.setBackgroundResource(R.drawable.bg_card_058)
                    bannerSiap_066.visibility = View.GONE
                }
                else -> {
                    tvStatusBadge_066.setBackgroundResource(R.drawable.bg_badge_neutral_066)
                    tvStatusBadge_066.setTextColor(ContextCompat.getColor(ctx, R.color.on_surface_variant_058))
                    tvStatusBadge_066.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
                    tvStatusBadge_066.text = order.statusPesanan
                    cardRoot_066.setBackgroundResource(R.drawable.bg_card_058)
                    bannerSiap_066.visibility = View.GONE
                }
            }

            val waCallback = onWhatsAppClick_066
            if (!isAdminMode_066 && waCallback != null) {
                btnWhatsApp_066.visibility = View.VISIBLE
                btnWhatsApp_066.setOnClickListener { waCallback(order) }
            } else {
                btnWhatsApp_066.visibility = View.GONE
                btnWhatsApp_066.setOnClickListener(null)
            }

            cardRoot_066.setOnClickListener { onItemClick_066(order) }
        }
    }
}
