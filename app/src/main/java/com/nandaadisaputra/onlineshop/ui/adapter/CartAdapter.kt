package com.nandaadisaputra.onlineshop.ui.adapter

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.nandaadisaputra.onlineshop.data.model.CartItem
import com.nandaadisaputra.onlineshop.databinding.ItemCartBinding
import java.text.NumberFormat
import java.util.Locale

/**
 * CartAdapter adalah kelas penghubung (Adapter) antara data daftar keranjang ([CartItem])
 * dengan tampilan daftar bergulir ([RecyclerView]) di CartFragment.
 *
 * Dilengkapi dengan fitur:
 * 1. Tombol Hapus item keranjang (Delete Action).
 * 2. Animasi masuk halus (Fade-in + TranslationY) untuk mempercantik UI.
 * 3. Format harga Rupiah rapi (Rp 450.000).
 */
class CartAdapter(
    private val onItemClick: ((CartItem) -> Unit)? = null,
    private val onDeleteClick: ((CartItem, Int) -> Unit)? = null
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    private val cartItems = ArrayList<CartItem>()

    fun submitList(items: List<CartItem>) {
        cartItems.clear()
        cartItems.addAll(items)
        notifyDataSetChanged()
    }

    fun removeItem(position: Int) {
        if (position in 0 until cartItems.size) {
            cartItems.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, cartItems.size - position)
        }
    }

    fun clearAll() {
        val size = cartItems.size
        cartItems.clear()
        notifyItemRangeRemoved(0, size)
    }

    fun getItems(): List<CartItem> = cartItems.toList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartItems[position], position)
    }

    override fun getItemCount(): Int = cartItems.size

    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem, position: Int) {
            binding.apply {
                // Judul Produk
                tvCartTitle.text = item.nama_product ?: "-"

                // Jumlah Pembelian (Qty)
                val qty = item.quantity ?: 1
                tvCartQty.text = "Qty: $qty"

                // Format Harga Rupiah
                val price = item.subtotal ?: item.harga ?: 0L
                val formattedPrice = NumberFormat.getNumberInstance(Locale("id", "ID")).format(price)
                tvCartPrice.text = "Rp $formattedPrice"

                // Loading dan Gambar Produk
                progressBarImage.visibility = View.VISIBLE
                Glide.with(itemView.context)
                    .load(item.gambar)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_close_clear_cancel)
                    .centerCrop()
                    .listener(object : RequestListener<Drawable> {
                        override fun onLoadFailed(
                            e: GlideException?,
                            model: Any?,
                            target: Target<Drawable>,
                            isFirstResource: Boolean
                        ): Boolean {
                            progressBarImage.visibility = View.GONE
                            return false
                        }

                        override fun onResourceReady(
                            resource: Drawable,
                            model: Any,
                            target: Target<Drawable>?,
                            dataSource: DataSource,
                            isFirstResource: Boolean
                        ): Boolean {
                            progressBarImage.visibility = View.GONE
                            return false
                        }
                    })
                    .into(ivCartImage)

                // Aksi Klik Kartu Produk
                root.setOnClickListener {
                    // Animasi scale klik halus
                    root.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).withEndAction {
                        root.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                        onItemClick?.invoke(item)
                    }.start()
                }

                // Aksi Klik Tombol Hapus Produk dari Keranjang
                btnDeleteCart.setOnClickListener {
                    btnDeleteCart.animate().scaleX(0.85f).scaleY(0.85f).setDuration(80).withEndAction {
                        btnDeleteCart.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                        val currentPos = bindingAdapterPosition
                        if (currentPos != RecyclerView.NO_POSITION) {
                            onDeleteClick?.invoke(item, currentPos)
                        }
                    }.start()
                }

                // Animasi Masuk Halus (Fade In + Slide Up)
                itemView.alpha = 0f
                itemView.translationY = 30f
                itemView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(280)
                    .setInterpolator(DecelerateInterpolator())
                    .start()
            }
        }
    }
}
