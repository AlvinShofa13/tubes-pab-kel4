package com.example.tubes_app.ui.pesanan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tubes_app.R
import com.example.tubes_app.data.local.CartItemAtk_066
import com.example.tubes_app.utils.FormatUtils_066

class AtkAdapter_066(
    private val onQtyChanged_066: (katalogId: Int, newQty: Int) -> Unit,
    private val onRemoveItem_066: (katalogId: Int) -> Unit
) : RecyclerView.Adapter<AtkAdapter_066.CartViewHolder_066>() {

    private var cartItems_066: List<CartItemAtk_066> = emptyList()

    fun submitList_066(items: List<CartItemAtk_066>) {
        cartItems_066 = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder_066 {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_atk_066, parent, false)
        return CartViewHolder_066(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder_066, position: Int) {
        holder.bind_066(cartItems_066[position])
    }

    override fun getItemCount(): Int = cartItems_066.size

    inner class CartViewHolder_066(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivThumb_066: ImageView = itemView.findViewById(R.id.ivAtkThumb_066)
        private val tvNama_066: TextView = itemView.findViewById(R.id.tvAtkNama_066)
        private val btnHapus_066: ImageButton = itemView.findViewById(R.id.btnAtkHapus_066)
        private val tvHargaSatuan_066: TextView = itemView.findViewById(R.id.tvAtkHargaSatuan_066)
        private val tvSubtotal_066: TextView = itemView.findViewById(R.id.tvAtkSubtotal_066)
        private val btnMinus_066: TextView = itemView.findViewById(R.id.btnAtkMinus_066)
        private val tvQty_066: TextView = itemView.findViewById(R.id.tvAtkQty_066)
        private val btnPlus_066: TextView = itemView.findViewById(R.id.btnAtkPlus_066)

        fun bind_066(item: CartItemAtk_066) {
            val context = itemView.context
            tvNama_066.text = item.namaItem
            tvHargaSatuan_066.text =
                "${FormatUtils_066.formatRupiah_066(item.harga)} / pcs • Stok: ${item.stok}"
            tvSubtotal_066.text = FormatUtils_066.formatRupiah_066(item.harga * item.jumlah)
            tvQty_066.text = item.jumlah.toString()

            val imageUrl = FormatUtils_066.buildImageUrl_066(item.gambarUrl)
            if (!imageUrl.isNullOrBlank()) {
                ivThumb_066.setPadding(0, 0, 0, 0)
                ivThumb_066.scaleType = ImageView.ScaleType.CENTER_CROP
                Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_shopping_bag_066)
                    .error(R.drawable.ic_shopping_bag_066)
                    .centerCrop()
                    .into(ivThumb_066)
            } else {
                val pad = (14 * context.resources.displayMetrics.density).toInt()
                ivThumb_066.setPadding(pad, pad, pad, pad)
                ivThumb_066.scaleType = ImageView.ScaleType.CENTER_INSIDE
                ivThumb_066.setImageResource(R.drawable.ic_shopping_bag_066)
            }

            btnPlus_066.isEnabled = item.jumlah < item.stok
            btnPlus_066.alpha = if (item.jumlah < item.stok) 1f else 0.4f

            btnHapus_066.setOnClickListener {
                onRemoveItem_066(item.katalogId)
            }

            btnMinus_066.setOnClickListener {
                onQtyChanged_066(item.katalogId, item.jumlah - 1)
            }

            btnPlus_066.setOnClickListener {
                if (item.jumlah < item.stok) {
                    onQtyChanged_066(item.katalogId, item.jumlah + 1)
                }
            }
        }
    }
}
