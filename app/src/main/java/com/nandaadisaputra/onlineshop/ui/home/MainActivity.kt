package com.nandaadisaputra.onlineshop.ui.home

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.nandaadisaputra.onlineshop.R
import com.nandaadisaputra.onlineshop.data.helper.loadFragment
import com.nandaadisaputra.onlineshop.databinding.ActivityMainBinding
import com.nandaadisaputra.onlineshop.ui.fragment.CartFragment
import com.nandaadisaputra.onlineshop.ui.fragment.HomeFragment
import com.nandaadisaputra.onlineshop.ui.fragment.ProfileFragment

/**
 * MainActivity adalah halaman utama berbasis Activity yang bertindak sebagai "Host" (wadah)
 * bagi beberapa halaman berbentuk Fragment (HomeFragment, CartFragment, dan ProfileFragment).
 *
 * Activity ini dilengkapi dengan komponen Bottom Navigation (navigasi bawah) agar pengguna
 * dapat dengan mudah berpindah antar menu utama di dalam satu layar tanpa harus membuat Activity baru.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TARGET_TAB = "extra_target_tab"
    }

    // Deklarasi ViewBinding untuk mengakses komponen layout (activity_main.xml)
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Bar navigasi asli selalu terlihat
        binding.bottomNavigation.visibility = View.VISIBLE

        // Pengecekan target tab dari Intent
        val targetTab = intent.getIntExtra(EXTRA_TARGET_TAB, R.id.nav_home)

        if (savedInstanceState == null) {
            when (targetTab) {
                R.id.nav_profile -> {
                    binding.bottomNavigation.selectedItemId = R.id.nav_profile
                    loadFragment(R.id.fragment_container, ProfileFragment())
                }
                R.id.nav_cart -> {
                    binding.bottomNavigation.selectedItemId = R.id.nav_cart
                    loadFragment(R.id.fragment_container, CartFragment())
                }
                else -> {
                    binding.bottomNavigation.selectedItemId = R.id.nav_home
                    loadFragment(R.id.fragment_container, HomeFragment())
                }
            }
        }

        // Listener Bottom Navigation
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(R.id.fragment_container, HomeFragment())
                    true
                }
                R.id.nav_cart -> {
                    loadFragment(R.id.fragment_container, CartFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(R.id.fragment_container, ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Fungsi publik yang dapat dipanggil dari Fragment untuk berpindah ke tab tertentu.
     */
    fun navigateToTab(tabId: Int) {
        binding.bottomNavigation.selectedItemId = tabId
    }
}
