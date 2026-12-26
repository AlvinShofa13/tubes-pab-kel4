package com.example.tubes_app.ui.katalog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tubes_app.R
import com.example.tubes_app.data.model.KatalogItem_058
import com.example.tubes_app.utils.FormatUtils_066

class KatalogAdapter_058(
    private val onItemClick_058: (KatalogItem_058) -> Unit,
    private val onDetailClick_053: ((KatalogItem_058) -> Unit)? = null
) : RecyclerView.Adapter<KatalogAdapter_058.KatalogViewHolder_058>() {

    private val items_058 = mutableListOf<KatalogItem_058>()

    fun submitList_058(newItems: List<KatalogItem_058>) {
        items_058.clear()
        items_058.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KatalogViewHolder_058 {
        val view_058 = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_katalog_058, parent, false)
        return KatalogViewHolder_058(view_058)
    }

    override fun onBindViewHolder(holder: KatalogViewHolder_058, position: Int) {
        holder.bind_058(items_058[position])
    }

    override fun getItemCount(): Int = items_058.size

    inner class KatalogViewHolder_058(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivGambar_058: ImageView = itemView.findViewById(R.id.ivKatalogGambar_058)
        private val tvNama_058: TextView = itemView.findViewById(R.id.tvKatalogNama_058)
        private val tvSpesifikasi_058: TextView = itemView.findViewById(R.id.tvKatalogSpesifikasi_058)
        private val tvHarga_058: TextView = itemView.findViewById(R.id.tvKatalogHarga_058)
        private val btnTambah_058: ImageView = itemView.findViewById(R.id.btnTambahKatalog_058)

        fun bind_058(item: KatalogItem_058) {
            val ctx_058 = itemView.context
            val outOfStock_058 = item.stok <= 0

            tvNama_058.text = item.namaItem
            val meta_058 = buildString {
                append(item.kategori)
                append(" • ")
                append(item.spesifikasi)
                if (outOfStock_058) append(" • Stok habis")
            }
            tvSpesifikasi_058.text = meta_058
            tvHarga_058.text = FormatUtils_066.formatRupiah_066(item.harga)

            val imageUrl_058 = FormatUtils_066.buildImageUrl_066(item.gambarUrl)
            val padPx_058 = (26 * ctx_058.resources.displayMetrics.density).toInt()
            if (!imageUrl_058.isNullOrBlank()) {
                ivGambar_058.setPadding(0, 0, 0, 0)
                ivGambar_058.scaleType = ImageView.ScaleType.CENTER_CROP
                Glide.with(ctx_058)
                    .load(imageUrl_058)
                    .placeholder(R.drawable.ic_description_058)
                    .error(R.drawable.ic_description_058)
                    .centerCrop()
                    .into(ivGambar_058)
            } else {
                ivGambar_058.setPadding(padPx_058, padPx_058, padPx_058, padPx_058)
                ivGambar_058.scaleType = ImageView.ScaleType.CENTER_INSIDE
                ivGambar_058.setImageResource(R.drawable.ic_description_058)
            }

            btnTambah_058.isEnabled = !outOfStock_058
            btnTambah_058.alpha = if (outOfStock_058) 0.35f else 1f
            btnTambah_058.contentDescription = if (outOfStock_058) {
                "Stok ${item.namaItem} habis"
            } else {
                "Tambah ${item.namaItem} ke pesanan"
            }

            itemView.alpha = if (outOfStock_058) 0.72f else 1f
            itemView.setOnClickListener {
                if (onDetailClick_053 != null) {
                    onDetailClick_053.invoke(item)
                } else if (!outOfStock_058) {
                    onItemClick_058(item)
                }
            }
            btnTambah_058.setOnClickListener {
                if (!outOfStock_058) onItemClick_058(item)
            }
        }
    }
}
