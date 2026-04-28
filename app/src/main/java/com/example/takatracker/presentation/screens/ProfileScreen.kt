package com.example.takatracker.presentation.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.takatracker.notification.NotificationHelper
import com.example.takatracker.presentation.viewmodel.TransactionViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    onLogout: () -> Unit = {},
    transactionViewModel: TransactionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val totalIncome by transactionViewModel.totalIncome.collectAsState()
    val totalExpense by transactionViewModel.totalExpense.collectAsState()
    val allTransactions by transactionViewModel.allTransactions.collectAsState()

    // SharedPreferences for notification settings
    val prefs = context.getSharedPreferences(
        "notification_prefs", android.content.Context.MODE_PRIVATE
    )

    // Dialog states
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    // Notification toggles — loaded from SharedPreferences
    var notifyDaily by remember {
        mutableStateOf(prefs.getBoolean("daily_reminder", true))
    }
    var notifyBudget by remember {
        mutableStateOf(prefs.getBoolean("budget_alert", true))
    }
    var notifyGoals by remember {
        mutableStateOf(prefs.getBoolean("goal_progress", false))
    }
    var notifyWeekly by remember {
        mutableStateOf(prefs.getBoolean("weekly_summary", true))
    }

    // Forgot password state
    var forgotEmail by remember { mutableStateOf(currentUser?.email ?: "") }
    var forgotSent by remember { mutableStateOf(false) }
    var forgotError by remember { mutableStateOf<String?>(null) }

    // Notification permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            NotificationHelper.createNotificationChannel(context)
        }
    }

    // Request permission and create channel on load
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            NotificationHelper.createNotificationChannel(context)
        }
    }

    // ── Logout Dialog ─────────────────────────────────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                Button(
                    onClick = {
                        FirebaseAuth.getInstance().signOut()
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF5252)
                    )
                ) { Text("Logout") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ── Account Info Dialog ───────────────────────────────────────────
    if (showAccountDialog) {
        val createdDate = currentUser?.metadata?.creationTimestamp?.let {
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
        } ?: "Unknown"
        val lastSignIn = currentUser?.metadata?.lastSignInTimestamp?.let {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(Date(it))
        } ?: "Unknown"

        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Person, null, tint = Color(0xFF6C63FF))
                    Text("Account Info", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoRow("📧", "Email", currentUser?.email ?: "Unknown")
                    HorizontalDivider()
                    InfoRow("🆔", "User ID",
                        (currentUser?.uid?.take(14) ?: "Unknown") + "...")
                    HorizontalDivider()
                    InfoRow("📅", "Member Since", createdDate)
                    HorizontalDivider()
                    InfoRow("🕐", "Last Login", lastSignIn)
                    HorizontalDivider()
                    InfoRow(
                        "✅", "Email Verified",
                        if (currentUser?.isEmailVerified == true) "Yes" else "No"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAccountDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6C63FF)
                    )
                ) { Text("Close") }
            }
        )
    }

    // ── Security Dialog ───────────────────────────────────────────────
    if (showSecurityDialog) {
        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Security, null, tint = Color(0xFF2196F3))
                    Text("Security", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF6C63FF).copy(alpha = 0.08f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Email, null,
                                tint = Color(0xFF6C63FF),
                                modifier = Modifier.size(16.dp))
                            Text(currentUser?.email ?: "",
                                fontSize = 13.sp, color = Color(0xFF6C63FF))
                        }
                    }
                    Text(
                        "Forgot or want to change your password?",
                        fontSize = 13.sp, color = Color.Gray
                    )
                    Button(
                        onClick = {
                            showSecurityDialog = false
                            forgotEmail = currentUser?.email ?: ""
                            forgotSent = false
                            forgotError = null
                            showForgotPasswordDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2196F3)
                        )
                    ) {
                        Icon(Icons.Default.LockReset, null,
                            modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send Password Reset Email")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSecurityDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // ── Forgot Password Dialog ────────────────────────────────────────
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showForgotPasswordDialog = false
                forgotSent = false
                forgotError = null
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.LockReset, null, tint = Color(0xFF2196F3))
                    Text("Reset Password", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (forgotSent) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("✅", fontSize = 36.sp)
                            Text("Reset link sent!",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00C853))
                            Text("Check inbox at:\n$forgotEmail",
                                fontSize = 13.sp, color = Color.Gray)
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
                            ) { Text("📧 Open Gmail") }
                        }
                    } else {
                        Text(
                            "We will send a password reset link to your email.",
                            fontSize = 13.sp, color = Color.Gray
                        )
                        OutlinedTextField(
                            value = forgotEmail,
                            onValueChange = {
                                forgotEmail = it
                                forgotError = null
                            },
                            label = { Text("Email Address") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, null,
                                    tint = Color(0xFF6C63FF))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            isError = forgotError != null
                        )
                        if (forgotError != null) {
                            Text(forgotError!!, color = Color.Red, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                if (!forgotSent) {
                    Button(
                        onClick = {
                            if (forgotEmail.isBlank()) {
                                forgotError = "Please enter your email"
                                return@Button
                            }
                            FirebaseAuth.getInstance()
                                .sendPasswordResetEmail(forgotEmail.trim())
                                .addOnSuccessListener {
                                    forgotSent = true
                                    forgotError = null
                                }
                                .addOnFailureListener { e ->
                                    forgotError = when {
                                        e.message?.contains("no user") == true ->
                                            "No account with this email"
                                        else -> "Failed. Check internet."
                                    }
                                }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2196F3)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Send Link") }
                } else {
                    TextButton(onClick = {
                        showForgotPasswordDialog = false
                        forgotSent = false
                    }) { Text("Done") }
                }
            },
            dismissButton = {
                if (!forgotSent) {
                    TextButton(onClick = {
                        showForgotPasswordDialog = false
                        forgotError = null
                    }) { Text("Cancel") }
                }
            }
        )
    }

    // ── Notifications Dialog — FULLY FUNCTIONAL ───────────────────────
    if (showNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Notifications, null, tint = Color(0xFFFF9800))
                    Text("Notifications", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Manage your notification preferences",
                        fontSize = 13.sp, color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    NotifRow(
                        "🌅", "Daily Reminder",
                        "Reminded every day at 8 PM",
                        notifyDaily
                    ) { notifyDaily = it }
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    NotifRow(
                        "⚠️", "Budget Alert",
                        "Alert at 80% of budget",
                        notifyBudget
                    ) { notifyBudget = it }
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    NotifRow(
                        "🎯", "Goal Progress",
                        "When you achieve a goal",
                        notifyGoals
                    ) { notifyGoals = it }
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    NotifRow(
                        "📊", "Weekly Summary",
                        "Every Sunday at 9 AM",
                        notifyWeekly
                    ) { notifyWeekly = it }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // 1. Save to SharedPreferences
                        prefs.edit()
                            .putBoolean("daily_reminder", notifyDaily)
                            .putBoolean("budget_alert", notifyBudget)
                            .putBoolean("goal_progress", notifyGoals)
                            .putBoolean("weekly_summary", notifyWeekly)
                            .apply()

                        // 2. Apply real notification schedules
                        NotificationHelper.scheduleDailyReminder(context, notifyDaily)
                        NotificationHelper.scheduleWeeklySummary(context, notifyWeekly)
                        NotificationHelper.toggleBudgetAlert(context, notifyBudget)
                        NotificationHelper.toggleGoalProgress(context, notifyGoals)

                        showNotificationDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6C63FF)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Save & Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showNotificationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ── About Dialog ──────────────────────────────────────────────────
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Info, null, tint = Color(0xFF009688))
                    Text("About TakaTracker", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF1A1A2E), Color(0xFF6C63FF))
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TT", fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White)
                            Text("TakaTracker v1.0",
                                color = Color.White.copy(0.7f), fontSize = 13.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Personal Finance Manager",
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("TakaTracker is a simple and smart expense tracking app that helps you manage your daily spending, control your budget, and achieve your financial goals. The app focuses on simplicity, clean design, and practical features for everyday use. Track your income, expenses, and savings easily in one place.")


                    Spacer(Modifier.height(4.dp))
                    Text("Made with ❤️ for Bangladesh",
                        color = Color(0xFF6C63FF),
                        fontWeight = FontWeight.Medium)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6C63FF)
                    )
                ) { Text("Close") }
            }
        )
    }

    // ── Main UI ───────────────────────────────────────────────────────
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF1A1A2E), Color(0xFF6C63FF))
                    )
                ).padding(24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            currentUser?.email?.firstOrNull()
                                ?.uppercaseChar()?.toString() ?: "U",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Column {
                        Text("Welcome back!",
                            color = Color.White.copy(0.7f), fontSize = 13.sp)
                        Text(currentUser?.email ?: "User",
                            color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("TakaTracker Member",
                            color = Color.White.copy(0.5f), fontSize = 12.sp)
                    }
                }
            }
        }

        // Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiniStatCard(Modifier.weight(1f), "Transactions",
                allTransactions.size.toString(), Color(0xFF6C63FF))
            MiniStatCard(Modifier.weight(1f), "Income",
                "৳${(totalIncome ?: 0.0).toInt()}", Color(0xFF00C853))
            MiniStatCard(Modifier.weight(1f), "Expense",
                "৳${(totalExpense ?: 0.0).toInt()}", Color(0xFFFF5252))
        }

        // Menu Items
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                ProfileMenuItem(
                    icon = Icons.Default.Person,
                    label = "Account Info",
                    subtitle = currentUser?.email ?: "",
                    color = Color(0xFF6C63FF),
                    onClick = { showAccountDialog = true }
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                ProfileMenuItem(
                    icon = Icons.Default.Security,
                    label = "Security",
                    subtitle = "Password reset & authentication",
                    color = Color(0xFF2196F3),
                    onClick = { showSecurityDialog = true }
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                ProfileMenuItem(
                    icon = Icons.Default.Notifications,
                    label = "Notifications",
                    subtitle = "Daily, weekly & budget alerts",
                    color = Color(0xFFFF9800),
                    onClick = { showNotificationDialog = true }
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                ProfileMenuItem(
                    icon = Icons.Default.Info,
                    label = "About",
                    subtitle = "TakaTracker v1.0",
                    color = Color(0xFF009688),
                    onClick = { showAboutDialog = true }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Logout
        Button(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF5252)
            )
        ) {
            Icon(Icons.Default.Logout, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ── Helper Composables ────────────────────────────────────────────────────────

@Composable
fun InfoRow(emoji: String, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 14.sp)
            Text(label, fontSize = 13.sp, color = Color.Gray)
        }
        Text(value, fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, color = Color(0xFF1A1A2E))
    }
}

@Composable
fun NotifRow(
    emoji: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(emoji, fontSize = 18.sp)
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = Color.Gray, fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF6C63FF)
            )
        )
    }
}

@Composable
fun MiniStatCard(modifier: Modifier, label: String, value: String, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    label: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, color = Color.Transparent) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
        }
    }
}