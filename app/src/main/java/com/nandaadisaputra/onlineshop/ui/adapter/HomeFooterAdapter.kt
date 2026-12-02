package com.nandaadisaputra.onlineshop.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nandaadisaputra.onlineshop.databinding.ItemHomeFooterBinding

/**
 * HomeFooterAdapter adalah Adapter minimal yang hanya menampilkan 1 item:
 * replika Bar Navigasi Bawah (Beranda, Cart, Profil) menggunakan LinearLayout biasa.
 *
 * Tujuan utama: Agar saat pengguna melakukan Screenshot Panjang (Scroll Capture / Gulir),
 * tampilan bar navigasi bawah ikut tertangkap dalam 1 gambar panjang secara utuh.
 *
 * Strategi: Bar asli (BottomNavigationView di activity_main.xml) DISEMBUNYIKAN saat
 * HomeFragment aktif. Hanya footer replika ini yang tampil — jadi bar tidak dobel.
 * Saat user klik tab Cart/Profil di footer ini, bar asli di Activity akan ditampilkan kembali.
 *
 * CATATAN TEKNIS: Adapter ini sengaja TIDAK menggunakan BottomNavigationView Material
 * karena komponen tersebut bergantung pada WindowInsets dan tidak bisa dirender
 * dengan benar di dalam RecyclerView ViewHolder (menyebabkan bar ganda / tinggi 0).
 */
class HomeFooterAdapter(
    private val onCartClick: () -> Unit = {},
    private val onProfilClick: () -> Unit = {}
) : RecyclerView.Adapter<HomeFooterAdapter.FooterViewHolder>() {

    /**
     * ViewHolder untuk item footer.
     * Menggunakan View Binding yang di-generate dari `item_home_footer.xml`.
     */
    inner class FooterViewHolder(val binding: ItemHomeFooterBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * Dipanggil oleh RecyclerView untuk membuat ViewHolder baru.
     * Inflate layout `item_home_footer.xml` menggunakan View Binding.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FooterViewHolder {
        val binding = ItemHomeFooterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FooterViewHolder(binding)
    }

    /**
     * Dipanggil untuk mengisi data ke dalam ViewHolder.
     * Daftarkan listener klik pada tab Cart dan Profil di footer replika.
     */
    override fun onBindViewHolder(holder: FooterViewHolder, position: Int) {
        // Tab Beranda tidak perlu listener (sudah aktif / halaman ini)
        // Tab Cart -> navigasi ke CartFragment via MainActivity
        holder.binding.tabCart.setOnClickListener { onCartClick() }
        // Tab Profil -> navigasi ke ProfileFragment via MainActivity
        holder.binding.tabProfil.setOnClickListener { onProfilClick() }
    }

    /**
     * Hanya 1 item yang perlu ditampilkan oleh adapter ini: replika navbar bawah.
     */
    override fun getItemCount(): Int = 1
}
