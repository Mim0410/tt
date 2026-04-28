package com.example.takatracker.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Home", Icons.Default.Home)
    object Expenses : BottomNavItem("pocket", "Pocket", Icons.Default.Receipt)
    object Add : BottomNavItem("add", "Add", Icons.Default.Add)
    object Statistics : BottomNavItem("statistics", "Stats", Icons.Default.PieChart)
    object Profile : BottomNavItem("profile", "Profile", Icons.Default.Person)
    object Calendar : BottomNavItem("calendar", "Calendar", Icons.Default.CalendarMonth)
    object Goals : BottomNavItem("goals", "Goals", Icons.Default.Flag)
    object Currency : BottomNavItem("currency", "Currency", Icons.Default.CurrencyExchange)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onLogout: () -> Unit = {}) {
    val navController = rememberNavController()
    var showMenu by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    val mainNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Expenses,
        BottomNavItem.Add,
        BottomNavItem.Statistics,
        BottomNavItem.Profile
    )

    val menuItems = listOf(
        Triple("calendar", "Calendar", Icons.Default.CalendarMonth),
        Triple("goals", "Goals", Icons.Default.Flag),
        Triple("currency", "Currency", Icons.Default.CurrencyExchange)
    )

    // More Features Dialog
    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            title = {
                Text("More Features", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    menuItems.forEach { (route, label, icon) ->
                        Surface(
                            onClick = {
                                showMenu = false
                                navController.navigate(route) {
                                    popUpTo(BottomNavItem.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF5F5F5),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF6C63FF).copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, null, tint = Color(0xFF6C63FF),
                                        modifier = Modifier.size(22.dp))
                                }
                                Column {
                                    Text(label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                    Text(
                                        when (route) {
                                            "calendar" -> "View expenses by date"
                                            "goals" -> "Track savings goals"
                                            "currency" -> "Convert currencies live"
                                            else -> ""
                                        },
                                        fontSize = 12.sp, color = Color.Gray
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMenu = false }) {
                    Text("Close", color = Color(0xFF6C63FF))
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    Scaffold(
        // ── Shared TopAppBar with three dot menu ──────────────────────
        topBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            val title = when (currentRoute) {
                "home" -> "TakaTracker"
                "pocket" -> "Pocket"
                "add" -> "Add Transaction"
                "statistics" -> "Statistics"
                "profile" -> "Profile"
                "calendar" -> "Calendar"
                "goals" -> "Goals"
                "currency" -> "Currency"
                else -> "TakaTracker"
            }

            TopAppBar(
                title = {
                    Column {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        if (currentRoute == "home") {
                            Text("Your Finance Summary",
                                fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                },
                actions = {
                    // Three dot menu button in TopAppBar
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "More",
                            tint = Color(0xFF6C63FF)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.height(64.dp)
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                mainNavItems.forEach { item ->
                    if (item.route == "add") {
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(BottomNavItem.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Box(
                                    modifier = Modifier.size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF6C63FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add",
                                        tint = Color.White, modifier = Modifier.size(26.dp))
                                }
                            },
                            label = {},
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color.Transparent
                            )
                        )
                    } else {
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(BottomNavItem.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF6C63FF),
                                selectedTextColor = Color(0xFF6C63FF),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFFF0EEFF)
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(BottomNavItem.Home.route) { HomeScreen() }
            composable(BottomNavItem.Expenses.route) { ExpensesScreen() }
            composable(BottomNavItem.Add.route) { AddTransactionScreen() }
            composable(BottomNavItem.Statistics.route) { StatisticsScreen() }
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(onLogout = onLogout)
            }
            composable(BottomNavItem.Calendar.route) { CalendarScreen() }
            composable(BottomNavItem.Goals.route) { GoalsScreen() }
            composable(BottomNavItem.Currency.route) { CurrencyScreen() }
        }
    }
}