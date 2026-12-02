package com.nandaadisaputra.onlineshop.ui.profile

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.nandaadisaputra.onlineshop.R
import com.nandaadisaputra.onlineshop.data.helper.navigateToActivity
import com.nandaadisaputra.onlineshop.data.helper.setLoading
import com.nandaadisaputra.onlineshop.data.helper.showToast
import com.nandaadisaputra.onlineshop.data.remote.ResultState
import com.nandaadisaputra.onlineshop.data.session.UserPreference
import com.nandaadisaputra.onlineshop.databinding.ActivityEditProfileBinding
import com.nandaadisaputra.onlineshop.ui.home.MainActivity
import com.nandaadisaputra.onlineshop.ui.viewmodel.ProfileViewModel
import com.nandaadisaputra.onlineshop.ui.viewmodel.ProfileViewModelFactory
import kotlinx.coroutines.launch

/**
 * EditProfileActivity adalah halaman (View dalam arsitektur MVVM) yang bertanggung jawab
 * untuk menampilkan data profil lengkap (Username, Email, Alamat, No. WhatsApp) serta
 * formulir pembaruan Username & Password melalui [ProfileViewModel].
 */
class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var userPreference: UserPreference

    private val viewModel: ProfileViewModel by viewModels {
        ProfileViewModelFactory.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userPreference = UserPreference(this)

        setupInitialData()
        setupListeners()
        observeUpdateProfileState()
    }

    /**
     * Mengisi nilai awal form dari data sesi yang tersimpan di SharedPreferences.
     */
    private fun setupInitialData() {
        binding.apply {
            etUsername.setText(userPreference.getUsername().orEmpty())
            etEmail.setText(userPreference.getEmail()?.ifBlank { "-" } ?: "-")
            etAddress.setText(userPreference.getAlamat()?.ifBlank { "-" } ?: "-")
            etWhatsapp.setText(userPreference.getNoWhatsapp()?.ifBlank { "-" } ?: "-")
        }
    }

    /**
     * Mengatur listener tombol kembali dan tombol simpan perubahan profil.
     */
    private fun setupListeners() {
        binding.apply {
            ivBack.setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }

            btnSimpan.setOnClickListener {
                val username = etUsername.text.toString().trim()
                val oldPassword = etOldPassword.text.toString().trim()
                val newPassword = etNewPassword.text.toString().trim()

                // 1. Username selalu wajib diisi
                if (username.isEmpty()) {
                    etUsername.error = "Username tidak boleh kosong"
                    etUsername.requestFocus()
                    return@setOnClickListener
                }

                // 2. Password bersifat opsional di endpoint update-profile.php;
                //    jika salah satu kolom password diisi, maka keduanya wajib diisi & minimal 6 karakter.
                if (oldPassword.isNotEmpty() || newPassword.isNotEmpty()) {
                    if (oldPassword.isEmpty()) {
                        etOldPassword.error = "Password lama wajib diisi untuk mengganti password"
                        etOldPassword.requestFocus()
                        return@setOnClickListener
                    }
                    if (newPassword.isEmpty()) {
                        etNewPassword.error = "Password baru wajib diisi"
                        etNewPassword.requestFocus()
                        return@setOnClickListener
                    }
                    if (newPassword.length < 6) {
                        etNewPassword.error = "Password baru minimal 6 karakter"
                        etNewPassword.requestFocus()
                        return@setOnClickListener
                    }
                }

                viewModel.updateProfile(username, oldPassword, newPassword)
            }
        }
    }

    /**
     * Mengamati aliran data StateFlow dari ProfileViewModel.
     */
    private fun observeUpdateProfileState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.updateState.collect { state ->
                    when (state) {
                        is ResultState.Loading -> {
                            binding.progressBar.setLoading(
                                true,
                                binding.btnSimpan,
                                binding.etUsername,
                                binding.etOldPassword,
                                binding.etNewPassword
                            )
                        }

                        is ResultState.Success -> {
                            binding.progressBar.setLoading(
                                false,
                                binding.btnSimpan,
                                binding.etUsername,
                                binding.etOldPassword,
                                binding.etNewPassword
                            )

                            val response = state.data
                            val updatedUser = response.data
                            val updatedUsername = updatedUser?.username
                                ?: binding.etUsername.text.toString().trim()

                            // Perbarui data profil lengkap yang tersimpan di SharedPreferences lokal
                            userPreference.updateUserProfile(
                                newUsername = updatedUsername,
                                email = updatedUser?.email,
                                alamat = updatedUser?.alamat,
                                noWhatsapp = updatedUser?.no_whatsapp
                            )

                            showToast(response.message.ifEmpty { "Profil berhasil diperbarui!" })

                            // Kembali ke MainActivity tab Profil agar tampilan langsung ter-update
                            navigateToActivity<MainActivity>(finishCurrent = true) {
                                putExtra(MainActivity.EXTRA_TARGET_TAB, R.id.nav_profile)
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            }
                        }

                        is ResultState.Error -> {
                            binding.progressBar.setLoading(
                                false,
                                binding.btnSimpan,
                                binding.etUsername,
                                binding.etOldPassword,
                                binding.etNewPassword
                            )
                            showToast(state.message)
                        }

                        null -> Unit
                    }
                }
            }
        }
    }
}
