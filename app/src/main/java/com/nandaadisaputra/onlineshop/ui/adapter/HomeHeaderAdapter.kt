package com.nandaadisaputra.onlineshop.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.nandaadisaputra.onlineshop.databinding.ItemHomeHeaderBinding

/**
 * HomeHeaderAdapter adalah adapter khusus untuk menampilkan Search Bar sebagai item paling atas (Header)
 * di dalam RecyclerView utama HomeFragment.
 *
 * Dengan menjadi bagian dari RecyclerView, Search Bar akan otomatis ikut tertangkap saat sistem Android
 * melakukan Scrolling Screenshot (Tangkapan Layar Panjang / Scroll capture).
 */
class HomeHeaderAdapter(
    private val onSearch: (String) -> Unit,
    private val onClear: () -> Unit
) : RecyclerView.Adapter<HomeHeaderAdapter.HeaderViewHolder>() {

    private var currentQuery: String = ""

    inner class HeaderViewHolder(val binding: ItemHomeHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind() {
            binding.etSearchProduct.apply {
                if (text.toString() != currentQuery) {
                    setText(currentQuery)
                    setSelection(currentQuery.length)
                }

                // 1. Aksi ketika tombol 'Search / Enter' pada keyboard virtual ditekan
                setOnEditorActionListener { _, actionId, _ ->
                    if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                        val query = text.toString().trim()
                        currentQuery = query
                        hideKeyboard()
                        if (query.isNotEmpty()) {
                            onSearch(query)
                        } else {
                            onClear()
                        }
                        true
                    } else {
                        false
                    }
                }

                // 2. Aksi ketika teks diubah/dihapus secara real-time
                addTextChangedListener { editable ->
                    val query = editable?.toString()?.trim().orEmpty()
                    if (query != currentQuery) {
                        currentQuery = query
                        if (query.isEmpty()) {
                            onClear()
                        }
                    }
                }
            }
        }

        private fun hideKeyboard() {
            val imm = itemView.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.hideSoftInputFromWindow(binding.etSearchProduct.windowToken, 0)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeaderViewHolder {
        val binding = ItemHomeHeaderBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HeaderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HeaderViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int = 1
}
