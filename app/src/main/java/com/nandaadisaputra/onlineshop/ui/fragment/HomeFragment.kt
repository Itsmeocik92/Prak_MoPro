package com.nandaadisaputra.onlineshop.ui.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nandaadisaputra.onlineshop.data.helper.showToast
import com.nandaadisaputra.onlineshop.data.remote.ResultState
import com.nandaadisaputra.onlineshop.databinding.FragmentHomeBinding
import com.nandaadisaputra.onlineshop.ui.adapter.HomeHeaderAdapter
import com.nandaadisaputra.onlineshop.ui.adapter.ProductAdapter
import com.nandaadisaputra.onlineshop.ui.detail.DetailUserActivity
import com.nandaadisaputra.onlineshop.ui.viewmodel.HomeViewModel

/**
 * HomeFragment adalah halaman utama (View berbasis Fragment dalam arsitektur MVVM) yang bertanggung jawab
 * untuk menampilkan daftar produk (product list), menangani mekanisme Pagination (Infinite Scrolling),
 * serta menyediakan fitur Pencarian (Search) produk.
 */
class HomeFragment : Fragment() {

    // 1. Deklarasi ViewBinding untuk Fragment.
    // Menggunakan dua variabel (_binding dan binding) karena siklus hidup tampilan (View) Fragment
    // bisa dihancurkan lebih dulu saat pengguna berpindah tab, meskipun objek Fragment-nya masih aktif.
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // 2. Deklarasi HomeViewModel sebagai pengelola data (State Management)
    private lateinit var viewModel: HomeViewModel

    // 3. Deklarasi Adapter: ProductAdapter dan HeaderAdapter (Search Bar)
    private lateinit var productAdapter: ProductAdapter
    private lateinit var headerAdapter: HomeHeaderAdapter

    // Flag penanda (boolean) apakah pengguna sedang dalam mode pencarian atau tidak
    private var isSearching = false

    /**
     * Fungsi wajib 1 di Fragment: Digunakan untuk merakit/mengubah (inflate) file layout XML
     * (`fragment_home.xml`) menjadi objek View agar dapat dirender ke layar.
     */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Fungsi wajib 2 di Fragment: Dipanggil tepat setelah komponen View selesai dibuat.
     * Tempat terbaik untuk menginisialisasi ViewModel, Adapter, Listener RecyclerView,
     * dan memanggil API pertama kali.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Menginisialisasi HomeViewModel menggunakan ViewModelProvider yang terikat pada Lifecycle Fragment ini
        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        // Memanggil fungsi pendukung untuk menyiapkan RecyclerView dan Observer LiveData
        setupRecyclerView()
        observeViewModel()

        // Memuat data produk halaman pertama kali saat fragment dibuka (limit 5 item per halaman)
        viewModel.fetchProducts(page = 1, limit = 5)
    }

    /**
     * Fungsi untuk mengatur konfigurasi RecyclerView, inisialisasi ConcatAdapter, dan ScrollListener (Pagination).
     * Menggunakan ConcatAdapter agar:
     * - Header (Search Bar) berada di paling atas daftar produk.
     * - Footer (Replika Navbar Bawah) berada di paling bawah daftar produk.
     * Sehingga saat dilakukan Tangkapan Layar Panjang (Screenshot Panjang / Scroll capture),
     * Search Bar dan Navbar bawah otomatis ikut tertangkap secara utuh dalam 1 gambar panjang!
     */
    private fun setupRecyclerView() {
        // 1. Inisialisasi HeaderAdapter (Search Bar)
        headerAdapter = HomeHeaderAdapter(
            onSearch = { query ->
                isSearching = true
                viewModel.searchProducts(query)
            },
            onClear = {
                if (isSearching) {
                    isSearching = false
                }
                viewModel.fetchProducts(page = 1, limit = 5)
            }
        )

        // 2. Inisialisasi ProductAdapter (Daftar Produk)
        productAdapter = ProductAdapter { product ->
            val intent = Intent(requireContext(), DetailUserActivity::class.java).apply {
                putExtra("EXTRA_PRODUCT_ID", product.id)
            }
            startActivity(intent)
        }

        // Menggabungkan Header (Search Bar) + List Produk ke dalam ConcatAdapter resmi Google Jetpack
        val concatAdapter = ConcatAdapter(headerAdapter, productAdapter)

        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvProducts.apply {
            this.layoutManager = layoutManager
            adapter = concatAdapter

            // Menambahkan RecyclerView.OnScrollListener untuk mendeteksi posisi guliran layar (Infinite Scroll / Pagination)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    // Jika pengguna telah menggulir sampai ke batas paling bawah daftar
                    if (!recyclerView.canScrollVertically(1) && !isSearching && !viewModel.isLoadingMore && viewModel.currentPage < viewModel.totalPages) {
                        val nextPage = viewModel.currentPage + 1
                        viewModel.fetchProducts(page = nextPage, limit = 5, isLoadMore = true)
                    }
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    // SYARAT MELAKUKAN LOAD MORE (PAGINATION):
                    // 1. Guliran bergerak ke bawah (dy > 0)
                    // 2. Tidak sedang dalam mode pencarian (!isSearching)
                    // 3. Tidak sedang dalam proses memuat data lain (!viewModel.isLoadingMore)
                    // 4. Halaman saat ini belum mencapai halaman terakhir (currentPage < totalPages)
                    if (dy > 0 && !isSearching && !viewModel.isLoadingMore && viewModel.currentPage < viewModel.totalPages) {
                        val totalItemCount = layoutManager.itemCount
                        val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                        // Muat halaman berikutnya secara otomatis ketika scroll mendekati 1-2 item terakhir
                        if (lastVisibleItemPosition >= totalItemCount - 2 && lastVisibleItemPosition >= 0) {
                            val nextPage = viewModel.currentPage + 1
                            viewModel.fetchProducts(page = nextPage, limit = 5, isLoadMore = true)
                        }
                    }
                }
            })
        }
    }

    /**
     * Fungsi untuk mengamati (observe) perubahan state pada LiveData (`productResult`) di dalam HomeViewModel.
     * Setiap kali status jaringan berubah (Loading -> Success / Error), UI akan otomatis diperbarui secara reaktif.
     */
    private fun observeViewModel() {
        // 1. Observer data produk utama
        viewModel.productResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                // 1. KONDISI LOADING: Saat permintaan data ke server sedang berlangsung
                is ResultState.Loading -> {
                    // Tampilkan ProgressBar utama di layar
                    binding.progressBar.visibility = View.VISIBLE
                }

                // 2. KONDISI SUKSES: Saat server berhasil mengembalikan data produk
                is ResultState.Success -> {
                    // Sembunyikan ProgressBar saat data berhasil diterima
                    binding.progressBar.visibility = View.GONE

                    // Mengambil daftar produk dari respons API, berikan list kosong jika null
                    val products = result.data.data?.products.orEmpty()

                    // Memasukkan daftar data produk ke dalam Adapter menggunakan DiffUtil (`submitList`)
                    // Callback dieksekusi setelah DiffUtil selesai menghitung dan merender item ke RecyclerView
                    productAdapter.submitList(products.toList()) {
                        // Otomatis memuat halaman berikutnya bertahap di background (interval 300ms)
                        // agar seluruh produk (12 item) terisi penuh di memori dan fitur
                        // Screenshot Panjang (Gulir / Scroll Capture bawaan HP) dapat menangkap seluruh produk sampai bawah tanpa terhenti di tengah jalan!
                        if (!isSearching && !viewModel.isLoadingMore && viewModel.currentPage < viewModel.totalPages) {
                            binding.rvProducts.postDelayed({
                                if (_binding != null && !isSearching && !viewModel.isLoadingMore && viewModel.currentPage < viewModel.totalPages) {
                                    val nextPage = viewModel.currentPage + 1
                                    viewModel.fetchProducts(page = nextPage, limit = 5, isLoadMore = true)
                                }
                            }, 300)
                        }
                    }
                }

                // 3. KONDISI ERROR: Saat terjadi kendala koneksi atau server bermasalah
                is ResultState.Error -> {
                    // Sembunyikan ProgressBar jika terjadi kesalahan
                    binding.progressBar.visibility = View.GONE

                    // Menampilkan pesan error kepada pengguna menggunakan Toast
                    requireContext().showToast(result.message)
                }
            }
        }

        // 2. Observer untuk indikator loading pagination (Load More) di bagian bawah list
        viewModel.isLoadingMoreLive.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarLoadMore.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    /**
     * Fungsi onDestroyView dipanggil ketika tampilan Fragment dihancurkan (misalnya saat pengguna pindah menu tab).
     * Wajib menetapkan `_binding = null` untuk mencegah terjadinya Memory Leak pada memori RAM.
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}