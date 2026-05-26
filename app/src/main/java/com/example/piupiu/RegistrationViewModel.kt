package com.example.piupiu

import android.util.Patterns
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * RegistrationViewModel bertanggung jawab untuk mengelola data (state)
 * dan logika bisnis pada layar pendaftaran.
 * * Sesuai prinsip MVVM (Model - View - ViewModel):
 * 1. UI (Compose) hanya bertugas menampilkan data dan mengirim input user.
 * 2. ViewModel menangani validasi dan pengolahan data.
 * 3. State disimpan di sini agar tidak hilang saat terjadi konfigurasi ulang (seperti rotasi layar).
 */
class RegistrationViewModel : ViewModel() {

    // --- STATE MANAGEMENT ---
    // Kita menggunakan pola "Backing Property":
    // _email (Mutable): Hanya bisa diubah di dalam ViewModel (Private)
    // email (StateFlow): Bisa dibaca oleh UI namun tidak bisa diubah langsung (ReadOnly/Encapsulation)

    // Email state
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    // Password state
    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    // Confirm password state
    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    // Nim state
    private val _nim = MutableStateFlow("")
    val nim: StateFlow<String> = _nim.asStateFlow()

    // Nama Lengkap state
    private val _namalengkap = MutableStateFlow("")
    val namalengkap: StateFlow<String> = _namalengkap.asStateFlow()

    // Jenis Kelamin state
    private val _jeniskelamin = MutableStateFlow("")
    val jeniskelamin: StateFlow<String> = _jeniskelamin.asStateFlow()

    // kelas state
    private val _kelas = MutableStateFlow("")
    val kelas: StateFlow<String> = _kelas.asStateFlow()

    // Nomor Telepon state
    private val _nomortelepon = MutableStateFlow("")
    val nomortelepon: StateFlow<String> = _nomortelepon.asStateFlow()



    // Error States: Digunakan untuk memberikan feedback visual pada TextField di UI
    private val _emailError = MutableStateFlow(false)
    val emailError: StateFlow<Boolean> = _emailError.asStateFlow()

    private val _passwordError = MutableStateFlow(false)
    val passwordError: StateFlow<Boolean> = _passwordError.asStateFlow()

    private val _confirmPasswordError = MutableStateFlow(false)
    val confirmPasswordError: StateFlow<Boolean> = _confirmPasswordError.asStateFlow()

    private val _nimError = MutableStateFlow(false)
    val nimError: StateFlow<Boolean> = _nimError.asStateFlow()

    private val _namalengkapError = MutableStateFlow(false)
    val namalengkapError: StateFlow<Boolean> = _namalengkapError.asStateFlow()

    private val _jeniskelaminError = MutableStateFlow(false)
    val jeniskelaminError: StateFlow<Boolean> = _jeniskelaminError.asStateFlow()

    private val _kelasError = MutableStateFlow(false)
    val kelasError: StateFlow<Boolean> = _kelasError.asStateFlow()
    private val _nomorteleponError = MutableStateFlow(false)
    val nomorteleponError: StateFlow<Boolean> = _nomorteleponError.asStateFlow()

    // --- UPDATE FUNCTIONS ---
    // Fungsi-fungsi ini dipanggil dari UI (onValueChange)

    fun updateEmail(newEmail: String) {
        _email.value = newEmail
        // Validasi dilakukan secara real-time saat user mengetik
        _emailError.value = newEmail.isNotEmpty() && !isValidEmail(newEmail)
    }
    fun updatePassword(newPassword: String) {
        _password.value = newPassword
        _passwordError.value = newPassword.isNotEmpty() && !isValidPassword(newPassword)

        // Validasi ulang konfirmasi password jika password utama berubah
        if (_confirmPassword.value.isNotEmpty()) {
            _confirmPasswordError.value = _confirmPassword.value != _password.value
        }
    }
    fun updateConfirmPassword(newConfirmPassword: String) {
        _confirmPassword.value = newConfirmPassword
        // Error muncul jika field tidak kosong dan tidak cocok dengan password utama
        _confirmPasswordError.value = newConfirmPassword.isNotEmpty() &&
                newConfirmPassword != _password.value
    }

    // --- VALIDATION LOGIC ---

    /**
     * Memvalidasi format email menggunakan helper library Android (Patterns).
     */
    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Memvalidasi panjang password (minimal 8 karakter).
     */
    private fun isValidPassword(password: String): Boolean {
        return password.length >= 8
    }

    /**
     * Menghitung kekuatan password berdasarkan kombinasi karakter.
     * Fungsi ini mengembalikan String yang bisa langsung ditampilkan di UI.
     */
    fun passwordStrength(password: String): String {
        val score = listOf(
            password.length >= 8,
            password.any { it.isDigit() },
            password.any { it.isUpperCase() },
            password.any { it.isLowerCase() },
            password.any { !it.isLetterOrDigit() }
        ).count { it }

        return when (score) {
            0, 1 -> "najis, rausah gawe"
            2 -> "burik temen\uD83E\uDD2E\uD83E\uDD2E\uD83E\uDD2E"
            3 -> "sedengan✌️"
            4 -> "sangar👍👍👍"
            else -> "idaman mertua😘😘😘"
        }
    }

    fun checkSubmit(): Boolean {
        return _email.value.isNotEmpty() &&
                _password.value.isNotEmpty() &&
                _confirmPassword.value.isNotEmpty() &&
                !_emailError.value &&
                !_passwordError.value &&
                !_confirmPasswordError.value
    }

    // --- ACTIONS ---

    /**
     * Menangani proses pendaftaran.
     */
    fun submitRegistration() {
        if (checkSubmit()) {
            // Simulasi pendaftaran berhasil
            println("Registration successful for: ${_email.value}")

            android.util.Log.d("Registration", "Before clear - Password length: ${_password.value.length}")

            // Praktik keamanan: Menghapus data sensitif dari memory setelah digunakan
            clearSensitiveData()

            android.util.Log.d("Registration", "After clear - Password length: ${_password.value.length}")

        }
    }

    private fun clearSensitiveData() {
        _email.value = ""
        _password.value = ""
        _confirmPassword.value = ""
        _emailError.value = false
        _passwordError.value = false
        _confirmPasswordError.value = false
    }
}