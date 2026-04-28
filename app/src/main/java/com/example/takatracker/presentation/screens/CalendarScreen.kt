package com.example.takatracker.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.takatracker.data.local.TransactionEntity
import com.example.takatracker.domain.getCategoryEmoji
import com.example.takatracker.domain.toBDT
import com.example.takatracker.presentation.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarScreen(viewModel: TransactionViewModel = hiltViewModel()) {
    val allTransactions by viewModel.allTransactions.collectAsState()

    val today = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(today.get(Calendar.DAY_OF_MONTH)) }

    val monthNames = listOf(
        "January","February","March","April","May","June",
        "July","August","September","October","November","December"
    )
    val dayNames = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")

    val daysInMonth = remember(currentYear, currentMonth) {
        val cal = Calendar.getInstance()
        cal.set(currentYear, currentMonth, 1)
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val firstDayOfWeek = remember(currentYear, currentMonth) {
        val cal = Calendar.getInstance()
        cal.set(currentYear, currentMonth, 1)
        (cal.get(Calendar.DAY_OF_WEEK) - 2 + 7) % 7
    }

    val selectedDayTransactions = remember(
        allTransactions, selectedDay, currentMonth, currentYear
    ) {
        allTransactions.filter { transaction ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = transaction.date
            cal.get(Calendar.DAY_OF_MONTH) == selectedDay &&
                    cal.get(Calendar.MONTH) == currentMonth &&
                    cal.get(Calendar.YEAR) == currentYear
        }
    }

    val daysWithTransactions = remember(allTransactions, currentMonth, currentYear) {
        allTransactions.mapNotNull { transaction ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = transaction.date
            if (cal.get(Calendar.MONTH) == currentMonth &&
                cal.get(Calendar.YEAR) == currentYear
            ) cal.get(Calendar.DAY_OF_MONTH) else null
        }.toSet()
    }

    val dayIncome = selectedDayTransactions
        .filter { it.type == "INCOME" }.sumOf { it.amount }
    val dayExpense = selectedDayTransactions
        .filter { it.type == "EXPENSE" }.sumOf { it.amount }

    // NO Scaffold, NO TopAppBar — MainScreen handles the title
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Calendar Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Month navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (currentMonth == 0) { currentMonth = 11; currentYear -= 1 }
                            else currentMonth -= 1
                            selectedDay = 1
                        }) {
                            Icon(Icons.Default.ChevronLeft, null, tint = Color(0xFF6C63FF))
                        }
                        Text(
                            "${monthNames[currentMonth]} $currentYear",
                            fontWeight = FontWeight.Bold, fontSize = 18.sp
                        )
                        IconButton(onClick = {
                            if (currentMonth == 11) { currentMonth = 0; currentYear += 1 }
                            else currentMonth += 1
                            selectedDay = 1
                        }) {
                            Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF6C63FF))
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Day headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        dayNames.forEach { day ->
                            Text(
                                day,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (day == "Sun") Color(0xFFFF5252) else Color.Gray
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Calendar grid
                    val totalCells = firstDayOfWeek + daysInMonth
                    val rows = (totalCells + 6) / 7
                    repeat(rows) { row ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            repeat(7) { col ->
                                val cellIndex = row * 7 + col
                                val day = cellIndex - firstDayOfWeek + 1
                                Box(
                                    modifier = Modifier.weight(1f).aspectRatio(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (day in 1..daysInMonth) {
                                        val isSelected = day == selectedDay
                                        val isToday = day == today.get(Calendar.DAY_OF_MONTH) &&
                                                currentMonth == today.get(Calendar.MONTH) &&
                                                currentYear == today.get(Calendar.YEAR)
                                        val hasTransactions = day in daysWithTransactions
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isSelected -> Color(0xFF6C63FF)
                                                        isToday -> Color(0xFF6C63FF).copy(0.1f)
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .clickable { selectedDay = day }
                                                .padding(6.dp)
                                        ) {
                                            Text(
                                                day.toString(),
                                                fontSize = 14.sp,
                                                fontWeight = if (isSelected || isToday)
                                                    FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isSelected -> Color.White
                                                    isToday -> Color(0xFF6C63FF)
                                                    col == 6 -> Color(0xFFFF5252)
                                                    else -> Color.Black
                                                }
                                            )
                                            Box(
                                                modifier = Modifier.size(5.dp).clip(CircleShape)
                                                    .background(
                                                        when {
                                                            hasTransactions && isSelected -> Color.White
                                                            hasTransactions -> Color(0xFF6C63FF)
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }

        // Selected date summary
        item {
            val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
            val selectedCal = Calendar.getInstance().apply {
                set(currentYear, currentMonth, selectedDay)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF6C63FF))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(sdf.format(selectedCal.time), color = Color.White,
                        fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        CalendarSummaryItem("Income", dayIncome.toBDT(), Color(0xFF00FF7F))
                        CalendarSummaryItem("Expense", dayExpense.toBDT(), Color(0xFFFF6B6B))
                        CalendarSummaryItem("Count",
                            "${selectedDayTransactions.size} items", Color.White)
                    }
                }
            }
        }

        // Transactions for selected day
        if (selectedDayTransactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📅", fontSize = 40.sp)
                            Text("No transactions on this day",
                                color = Color.Gray, fontSize = 15.sp)
                            Text("Tap + to record an expense",
                                color = Color.LightGray, fontSize = 13.sp)
                        }
                    }
                }
            }
        } else {
            item {
                Text("Transactions on this day",
                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            items(selectedDayTransactions) { transaction ->
                CalendarTransactionItem(transaction = transaction)
            }
        }
    }
}

@Composable
fun CalendarSummaryItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.White.copy(0.7f), fontSize = 12.sp)
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun CalendarTransactionItem(transaction: TransactionEntity) {
    val isExpense = transaction.type == "EXPENSE"
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isExpense) Color(0xFFFF5252).copy(0.1f)
                            else Color(0xFF00C853).copy(0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(getCategoryEmoji(transaction.category), fontSize = 20.sp)
                }
                Column {
                    Text(transaction.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text(transaction.category, color = Color.Gray, fontSize = 12.sp)
                    Text(timeFormat.format(Date(transaction.date)),
                        color = Color.LightGray, fontSize = 11.sp)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    if (isExpense) "-${transaction.amount.toBDT()}"
                    else "+${transaction.amount.toBDT()}",
                    color = if (isExpense) Color(0xFFFF5252) else Color(0xFF00C853),
                    fontWeight = FontWeight.Bold, fontSize = 15.sp
                )
                Text(
                    if (isExpense) "Expense" else "Income",
                    color = Color.LightGray, fontSize = 11.sp
                )
            }
        }
    }
}