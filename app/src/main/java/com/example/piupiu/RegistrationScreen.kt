package com.example.piupiu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.piupiu.ui.theme.PIUPIUTheme

/**
 * Anotasi @OptIn diperlukan karena kita menggunakan komponen Material3 yang masih eksperimental (seperti TopAppBar)
 * RegistrationScreen adalah Komponen UI Utama (Screen-level Composable).
 * Di sini kita menghubungkan UI dengan Logic yang ada di ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    modifier: Modifier = Modifier,
    // Menggunakan hiltViewModel() atau viewModel() untuk Dependency Injection
    viewModel: RegistrationViewModel = viewModel()
) {
    /**
     * STATE OBSERVATION:
     * Mengonversi StateFlow dari ViewModel menjadi State Compose yang 'observable'.
     */
    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()
    val confirmPassword by viewModel.confirmPassword.collectAsState()
    val nim by viewModel.nim.collectAsState()
    val namaLengkap by viewModel.namalengkap.collectAsState()
    val jenisKelamin by viewModel.jeniskelamin.collectAsState()
    val kelas by viewModel.kelas.collectAsState()
    val nomorTelepon by viewModel.nomortelepon.collectAsState()


    // Mengambil status error (true/false) dari ViewModel untuk validasi UI
    val emailError by viewModel.emailError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()
    val confirmPasswordError by viewModel.confirmPasswordError.collectAsState()
    val nimError by viewModel.nimError.collectAsState()
    val namaLengkapError by viewModel.namalengkapError.collectAsState()
    val jenisKelaminError by viewModel.jeniskelaminError.collectAsState()
    val kelasError by viewModel.kelasError.collectAsState()
    val nomorTeleponError by viewModel.nomorteleponError.collectAsState()

    /**
     * DERIVED STATE: Mengelola logika kondisional untuk tombol Register.
     */
    val canSubmit by remember {
        derivedStateOf {
            val submit = email.isNotBlank() &&
                    password.isNotEmpty() &&
                    confirmPassword.isNotEmpty() &&
                    nim.isNotEmpty() &&
                    namaLengkap.isNotEmpty() &&
                    jenisKelamin.isNotEmpty() &&
                    kelas.isNotEmpty() &&
                    nomorTelepon.isNotEmpty() &&
                    !emailError &&
                    !passwordError &&
                    !confirmPasswordError &&
                    !nimError &&
                    !namaLengkapError &&
                    !jenisKelaminError &&
                    !kelasError &&
                    !nomorTeleponError
            submit
        }
    }

    /**
     * LOCAL UI STATE: State yang hanya relevan untuk UI (visibility password)
     */
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    // Side Effect: Digunakan untuk debugging/logging setiap kali state input berubah
    LaunchedEffect(email, password, confirmPassword) {
        println("UI State Updated: $email")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registration", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Bagian Header
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Create Account",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("Fill in your details to register", color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Input Email
            item {
                OutlinedTextField(
                    value = email,
                    onValueChange = { viewModel.updateEmail(it) },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = emailError,
                    supportingText = {
                        if (emailError) Text("Invalid email format", color = MaterialTheme.colorScheme.error)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
            }

            // Input Password dengan Indikator Kekuatan (Strength)
            item {
                OutlinedTextField(
                    value = password,
                    onValueChange = { viewModel.updatePassword(it) },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = passwordError,
                    supportingText = {
                        if (passwordError) {
                            Text("Minimum 8 characters", color = MaterialTheme.colorScheme.error)
                        } else if (password.isNotEmpty()) {
                            val strength = viewModel.passwordStrength(password)
                            Text("Strength: $strength", fontWeight = FontWeight.Bold)
                        }
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null
                            )
                        }
                    }
                )
            }

            // Input Konfirmasi Password
            item {
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { viewModel.updateConfirmPassword(it) },
                    label = { Text("Confirm Password") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = confirmPasswordError,
                    supportingText = {
                        if (confirmPasswordError) Text("Passwords do not match", color = MaterialTheme.colorScheme.error)
                    },
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null
                            )
                        }
                    }
                )
            }

            // TOMBOL SUBMIT
            item {
                Button(
                    onClick = {
                        if (canSubmit) {
                            viewModel.submitRegistration()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = canSubmit
                ) {
                    Text("Register", style = MaterialTheme.typography.titleMedium)
                }
            }

            // Security Info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Security Features:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Password not visible", style = MaterialTheme.typography.bodySmall)
                        Text("Real-time validation", style = MaterialTheme.typography.bodySmall)
                        Text("Password strength indicator", style = MaterialTheme.typography.bodySmall)
                        Text("No sensitive data logged", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistrationScreenPreview() {
    RegistrationScreen()
}