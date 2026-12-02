package com.nandaadisaputra.onlineshop.data.session

import android.content.Context
import android.content.SharedPreferences

/**
 * UserPreference adalah kelas pengelola penyimpanan lokal (Local Storage) menggunakan Android [SharedPreferences].
 * Kelas ini berfungsi sebagai tempat penyimpanan data sesi pengguna di dalam memori internal perangkat
 * agar pengguna tetap berada dalam status login (tidak perlu login ulang) meskipun aplikasi ditutup atau dibuka kembali.
 *
 * @property context Konteks aplikasi atau aktivitas yang dibutuhkan untuk mengakses SharedPreferences.
 */
class UserPreference(context: Context) {

    // Inisialisasi SharedPreferences dengan nama file penyimpanan "user_session_pref"
    // dan mode ACCESS_PRIVATE (hanya aplikasi ini sendiri yang bisa membaca data di dalamnya).
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "user_session_pref"
        private const val KEY_TOKEN = "token"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_ALAMAT = "alamat"
        private const val KEY_WHATSAPP = "no_whatsapp"
        private const val KEY_ROLE = "role"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }

    /**
     * Fungsi untuk menyimpan data sesi utama ke SharedPreferences setelah pengguna berhasil Login.
     */
    fun saveSession(
        token: String,
        username: String,
        role: String,
        email: String? = null,
        alamat: String? = null,
        noWhatsapp: String? = null
    ) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putString(KEY_USERNAME, username)
            putString(KEY_ROLE, role)
            putString(KEY_EMAIL, email)
            putString(KEY_ALAMAT, alamat)
            putString(KEY_WHATSAPP, noWhatsapp)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getUsername(): String? = prefs.getString(KEY_USERNAME, null)

    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun getAlamat(): String? = prefs.getString(KEY_ALAMAT, null)

    fun getNoWhatsapp(): String? = prefs.getString(KEY_WHATSAPP, null)

    fun getRole(): String? = prefs.getString(KEY_ROLE, "user")

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    /**
     * Menghapus seluruh data sesi di dalam SharedPreferences (proses Logout).
     */
    fun logout() {
        prefs.edit().clear().apply()
    }

    /**
     * Memperbarui username saja secara parsial di SharedPreferences.
     */
    fun updateUsername(newUsername: String) {
        prefs.edit().putString(KEY_USERNAME, newUsername).apply()
    }

    /**
     * Memperbarui data profil yang tersimpan di SharedPreferences setelah respons update-profile.
     */
    fun updateUserProfile(
        newUsername: String,
        email: String? = null,
        alamat: String? = null,
        noWhatsapp: String? = null
    ) {
        prefs.edit().apply {
            putString(KEY_USERNAME, newUsername)
            if (!email.isNullOrEmpty()) putString(KEY_EMAIL, email)
            if (!alamat.isNullOrEmpty()) putString(KEY_ALAMAT, alamat)
            if (!noWhatsapp.isNullOrEmpty()) putString(KEY_WHATSAPP, noWhatsapp)
            apply()
        }
    }
}
