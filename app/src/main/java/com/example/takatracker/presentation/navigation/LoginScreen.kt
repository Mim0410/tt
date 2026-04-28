package com.example.takatracker.presentation.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.takatracker.presentation.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showForgotPassword by remember { mutableStateOf(false) }

    // Forgot password state
    var resetEmail by remember { mutableStateOf("") }
    var resetSent by remember { mutableStateOf(false) }
    var resetError by remember { mutableStateOf<String?>(null) }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) onLoginSuccess()
    }

    // ── Forgot Password Dialog ────────────────────────────────────────
    if (showForgotPassword) {
        AlertDialog(
            onDismissRequest = {
                showForgotPassword = false
                resetSent = false
                resetError = null
                resetEmail = ""
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.LockReset, null, tint = Color(0xFF1565C0))
                    Text("Reset Password", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (resetSent) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("✅", fontSize = 40.sp)
                            Text(
                                "Reset link sent!",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00C853),
                                fontSize = 16.sp
                            )
                            Text(
                                "Check your inbox at:\n$resetEmail",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        data = Uri.parse("https://mail.google.com")
                                    }
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFEA4335)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("📧 Open Gmail")
                            }
                        }
                    } else {
                        Text(
                            "Enter your registered email. We will send a password reset link.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = {
                                resetEmail = it
                                resetError = null
                            },
                            label = { Text("Email Address") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, null,
                                    tint = Color(0xFF1565C0))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            isError = resetError != null
                        )
                        if (resetError != null) {
                            Text(
                                resetError!!,
                                color = Color.Red,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (!resetSent) {
                    Button(
                        onClick = {
                            if (resetEmail.isBlank()) {
                                resetError = "Please enter your email"
                                return@Button
                            }
                            FirebaseAuth.getInstance()
                                .sendPasswordResetEmail(resetEmail.trim())
                                .addOnSuccessListener {
                                    resetSent = true
                                    resetError = null
                                }
                                .addOnFailureListener { e ->
                                    resetError = when {
                                        e.message?.contains("no user") == true ->
                                            "No account found with this email"
                                        e.message?.contains("invalid") == true ->
                                            "Invalid email address"
                                        else -> "Failed to send. Check internet and try again."
                                    }
                                }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1565C0)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Send Reset Link")
                    }
                } else {
                    TextButton(onClick = {
                        showForgotPassword = false
                        resetSent = false
                        resetEmail = ""
                    }) {
                        Text("Done", color = Color(0xFF1565C0))
                    }
                }
            },
            dismissButton = {
                if (!resetSent) {
                    TextButton(onClick = {
                        showForgotPassword = false
                        resetError = null
                        resetEmail = ""
                    }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    // ── Main Login UI ─────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1565C0), Color(0xFF42A5F5))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Logo
                Text("TT", fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                Text("TakaTracker", fontSize = 22.sp,
                    fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                Text(
                    text = if (isRegisterMode) "Create your account"
                    else "Welcome back!",
                    fontSize = 14.sp, color = Color.Gray
                )

                Spacer(Modifier.height(4.dp))

                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Default.Email, null) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, null) },
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    trailingIcon = {
                        TextButton(
                            onClick = { passwordVisible = !passwordVisible }
                        ) {
                            Text(
                                if (passwordVisible) "Hide" else "Show",
                                fontSize = 12.sp
                            )
                        }
                    }
                )

                // Error message
                if (uiState.error != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Red.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            uiState.error!!,
                            color = Color.Red,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Login / Register Button
                Button(
                    onClick = {
                        if (isRegisterMode) viewModel.register(email, password)
                        else viewModel.login(email, password)
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1565C0)
                    )
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            if (isRegisterMode) "Register" else "Login",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Forgot Password — only shown on login mode
                if (!isRegisterMode) {
                    TextButton(
                        onClick = {
                            resetEmail = email
                            showForgotPassword = true
                        }
                    ) {
                        Text(
                            "Forgot Password?",
                            color = Color(0xFF1565C0),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Toggle Register / Login
                TextButton(
                    onClick = {
                        isRegisterMode = !isRegisterMode
                    }
                ) {
                    Text(
                        if (isRegisterMode)
                            "Already have an account? Login"
                        else
                            "Don't have an account? Register",
                        color = Color(0xFF1565C0),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}