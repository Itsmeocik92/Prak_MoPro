package com.nandaadisaputra.onlineshop.ui.fragment

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.nandaadisaputra.onlineshop.R
import com.nandaadisaputra.onlineshop.data.helper.navigateToActivity
import com.nandaadisaputra.onlineshop.data.helper.showToast
import com.nandaadisaputra.onlineshop.data.model.CartItem
import com.nandaadisaputra.onlineshop.data.remote.ResultState
import com.nandaadisaputra.onlineshop.databinding.DialogConfirmDeleteBinding
import com.nandaadisaputra.onlineshop.databinding.FragmentCartBinding
import com.nandaadisaputra.onlineshop.ui.adapter.CartAdapter
import com.nandaadisaputra.onlineshop.ui.detail.DetailUserActivity
import com.nandaadisaputra.onlineshop.ui.home.MainActivity
import com.nandaadisaputra.onlineshop.ui.viewmodel.CartViewModel
import java.text.NumberFormat
import java.util.Locale

/**
 * CartFragment adalah halaman (View berbasis Fragment dalam arsitektur MVVM) yang bertugas
 * untuk menampilkan daftar riwayat pesanan / keranjang belanja pengguna, menghapus item keranjang,
 * serta menampilkan total pembayaran dengan UI yang cantik dan modern.
 */
class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: CartViewModel
    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[CartViewModel::class.java]

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.fetchCartList()
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchCartList()
    }

    /**
     * Konfigurasi RecyclerView dengan CartAdapter yang mendukung klik item dan hapus item.
     */
    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onItemClick = { cartItem ->
                cartItem.product_id?.let { productId ->
                    requireContext().navigateToActivity<DetailUserActivity> {
                        putExtra(DetailUserActivity.EXTRA_PRODUCT_ID, productId)
                    }
                }
            },
            onDeleteClick = { cartItem, position ->
                showDeleteConfirmDialog(cartItem, position)
            }
        )

        binding.rvCart.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cartAdapter
            setHasFixedSize(true)
        }
    }

    /**
     * Mengatur Event Listener untuk tombol-tombol di halaman Cart.
     */
    private fun setupListeners() {
        binding.apply {
            // 1. Tombol 'Mulai Belanja' pada empty state -> Pindah ke tab Beranda
            btnShopNow.setOnClickListener {
                (activity as? MainActivity)?.findViewById<BottomNavigationView>(R.id.bottom_navigation)?.selectedItemId =
                    R.id.nav_home
            }

            // 2. Tombol 'Hapus Semua' di header
            btnClearAllCart.setOnClickListener {
                showClearAllConfirmDialog()
            }

            // 3. Tombol 'Checkout' di summary card
            btnCheckoutCart.setOnClickListener {
                requireContext().showToast("Pesanan Anda sedang diproses!")
            }
        }
    }

    /**
     * Menampilkan dialog konfirmasi hapus 1 produk dari keranjang.
     */
    private fun showDeleteConfirmDialog(item: CartItem, position: Int) {
        val dialogBinding = DialogConfirmDeleteBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogBinding.tvDialogTitle.text = "Hapus dari Keranjang?"
        dialogBinding.tvDialogMessage.text =
            "Apakah Anda yakin ingin menghapus '${item.nama_product ?: "produk ini"}' dari keranjang belanja?"

        dialogBinding.btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnKonfirmasiHapus.setOnClickListener {
            dialog.dismiss()
            cartAdapter.removeItem(position)
            updateCartSummary()
            requireContext().showToast("Produk '${item.nama_product ?: ""}' berhasil dihapus")
        }

        dialog.show()
    }

    /**
     * Menampilkan dialog konfirmasi hapus seluruh isi keranjang.
     */
    private fun showClearAllConfirmDialog() {
        val dialogBinding = DialogConfirmDeleteBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogBinding.tvDialogTitle.text = "Kosongkan Keranjang?"
        dialogBinding.tvDialogMessage.text =
            "Apakah Anda yakin ingin menghapus seluruh produk dari keranjang belanja?"

        dialogBinding.btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnKonfirmasiHapus.setOnClickListener {
            dialog.dismiss()
            cartAdapter.clearAll()
            updateCartSummary()
            requireContext().showToast("Seluruh produk di keranjang telah dihapus")
        }

        dialog.show()
    }

    /**
     * Memperbarui informasi Total Pembayaran dan status tampilan (Empty State vs Ada Isi).
     */
    private fun updateCartSummary() {
        val currentItems = cartAdapter.getItems()
        if (currentItems.isEmpty()) {
            binding.rvCart.visibility = View.GONE
            binding.layoutEmptyCart.visibility = View.VISIBLE
            binding.cardCartSummary.visibility = View.GONE
            binding.btnClearAllCart.visibility = View.GONE
        } else {
            binding.rvCart.visibility = View.VISIBLE
            binding.layoutEmptyCart.visibility = View.GONE
            binding.cardCartSummary.visibility = View.VISIBLE
            binding.btnClearAllCart.visibility = View.VISIBLE

            // Menghitung grand total harga
            val grandTotal = currentItems.sumOf { (it.subtotal ?: it.harga ?: 0L) * (it.quantity ?: 1) }
            val formattedTotal = NumberFormat.getNumberInstance(Locale("id", "ID")).format(grandTotal)
            binding.tvGrandTotal.text = "Rp $formattedTotal"
        }
    }

    /**
     * Mengamati status LiveData dari CartViewModel.
     */
    private fun observeViewModel() {
        viewModel.cartListResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is ResultState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.layoutEmptyCart.visibility = View.GONE
                }

                is ResultState.Success -> {
                    binding.progressBar.visibility = View.GONE

                    val items = result.data.data?.items ?: emptyList()
                    cartAdapter.submitList(items)
                    updateCartSummary()
                }

                is ResultState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    requireContext().showToast(result.message)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
