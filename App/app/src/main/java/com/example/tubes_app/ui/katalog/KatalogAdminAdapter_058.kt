package com.example.tubes_app.ui.katalog

import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tubes_app.R
import com.example.tubes_app.data.model.KatalogItem_058
import com.example.tubes_app.utils.FormatUtils_066

class KatalogAdminAdapter_058(
    private val onEdit_058: (KatalogItem_058) -> Unit,
    private val onDelete_058: (KatalogItem_058) -> Unit
) : RecyclerView.Adapter<KatalogAdminAdapter_058.AdminViewHolder_058>() {

    private val items_058 = mutableListOf<KatalogItem_058>()

    fun submitList_058(newItems: List<KatalogItem_058>) {
        items_058.clear()
        items_058.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminViewHolder_058 {
        val view_058 = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_katalog_admin_058, parent, false)
        return AdminViewHolder_058(view_058)
    }

    override fun onBindViewHolder(holder: AdminViewHolder_058, position: Int) {
        holder.bind_058(items_058[position])
    }

    override fun getItemCount(): Int = items_058.size

    inner class AdminViewHolder_058(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivGambar_058: ImageView = itemView.findViewById(R.id.ivAdminKatalogGambar_058)
        private val tvKategori_058: TextView = itemView.findViewById(R.id.tvAdminKatalogKategori_058)
        private val tvNama_058: TextView = itemView.findViewById(R.id.tvAdminKatalogNama_058)
        private val tvSpesifikasi_058: TextView = itemView.findViewById(R.id.tvAdminKatalogSpesifikasi_058)
        private val tvHargaStok_058: TextView = itemView.findViewById(R.id.tvAdminKatalogHargaStok_058)
        private val btnEdit_058: View = itemView.findViewById(R.id.btnAdminEditKatalog_058)
        private val btnHapus_058: View = itemView.findViewById(R.id.btnAdminHapusKatalog_058)

        fun bind_058(item: KatalogItem_058) {
            val ctx_058 = itemView.context
            val categoryBg_058 = when (item.kategori) {
                "Printing" -> R.drawable.bg_badge_primary_058
                "Penjilidan" -> R.drawable.bg_badge_secondary_058
                else -> R.drawable.bg_badge_neutral_066
            }
            val categoryTextColor_058 = when (item.kategori) {
                "Printing" -> R.color.on_primary_container_058
                "Penjilidan" -> R.color.on_secondary_container_058
                else -> R.color.on_surface_variant_058
            }
            tvKategori_058.setBackgroundResource(categoryBg_058)
            tvKategori_058.setTextColor(ContextCompat.getColor(ctx_058, categoryTextColor_058))
            tvKategori_058.text = item.kategori
            tvNama_058.text = item.namaItem
            tvSpesifikasi_058.text = item.spesifikasi

            val priceText_058 = FormatUtils_066.formatRupiah_066(item.harga)
            val priceStock_058 = SpannableStringBuilder(priceText_058)
            val stockStart_058 = priceStock_058.length
            priceStock_058.append(" \u2022 Stok: ${item.stok}")
            priceStock_058.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(ctx_058, R.color.primary_058)),
                0,
                priceText_058.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            priceStock_058.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(ctx_058, R.color.on_surface_variant_058)),
                stockStart_058,
                priceStock_058.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            tvHargaStok_058.text = priceStock_058

            val imageUrl_058 = FormatUtils_066.buildImageUrl_066(item.gambarUrl)
            val padPx_058 = (14 * ctx_058.resources.displayMetrics.density).toInt()
            if (!imageUrl_058.isNullOrBlank()) {
                ivGambar_058.setPadding(0, 0, 0, 0)
                ivGambar_058.scaleType = ImageView.ScaleType.CENTER_CROP
                Glide.with(ctx_058)
                    .load(imageUrl_058)
                    .placeholder(R.drawable.ic_image_058)
                    .error(R.drawable.ic_image_058)
                    .centerCrop()
                    .into(ivGambar_058)
            } else {
                ivGambar_058.setPadding(padPx_058, padPx_058, padPx_058, padPx_058)
                ivGambar_058.scaleType = ImageView.ScaleType.CENTER_INSIDE
                ivGambar_058.setImageResource(R.drawable.ic_image_058)
            }

            btnEdit_058.setOnClickListener { onEdit_058(item) }
            btnHapus_058.setOnClickListener { onDelete_058(item) }
            itemView.setOnClickListener { onEdit_058(item) }
        }
    }
}
