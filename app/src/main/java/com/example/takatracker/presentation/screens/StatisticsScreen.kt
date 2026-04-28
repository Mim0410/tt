package com.example.takatracker.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.example.takatracker.domain.toBDT
import com.example.takatracker.presentation.viewmodel.TransactionViewModel

@Composable
fun StatisticsScreen(viewModel: TransactionViewModel = hiltViewModel()) {
    val byCategory by viewModel.expenseByCategory.collectAsState()
    val totalIncome by viewModel.totalIncome.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()

    val chartColors = listOf(
        Color(0xFF6C63FF), Color(0xFFFF5252), Color(0xFF00C853),
        Color(0xFFFF9800), Color(0xFF2196F3), Color(0xFFE91E63),
        Color(0xFF9C27B0), Color(0xFF009688), Color(0xFF607D8B)
    )

    // NO Scaffold, NO TopAppBar
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Summary Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Total Income",
                    value = (totalIncome ?: 0.0).toBDT(),
                    color = Color(0xFF00C853)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Total Expense",
                    value = (totalExpense ?: 0.0).toBDT(),
                    color = Color(0xFFFF5252)
                )
            }
        }

        // Pie Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Expense by Category",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(16.dp))
                    if (byCategory.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("📊", fontSize = 40.sp)
                                Text("No expense data yet", color = Color.Gray)
                            }
                        }
                    } else {
                        val total = byCategory.sumOf { it.total }
                        Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                            var startAngle = -90f
                            byCategory.forEachIndexed { i, cat ->
                                val sweep = ((cat.total / total) * 360f).toFloat()
                                drawArc(
                                    color = chartColors[i % chartColors.size],
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    topLeft = Offset(size.width / 2 - 90.dp.toPx(), 10f),
                                    size = Size(180.dp.toPx(), 180.dp.toPx())
                                )
                                startAngle += sweep
                            }
                        }
                    }
                }
            }
        }

        // Category legend
        if (byCategory.isNotEmpty()) {
            val total = byCategory.sumOf { it.total }
            items(byCategory) { cat ->
                val index = byCategory.indexOf(cat)
                val color = chartColors[index % chartColors.size]
                val percent = ((cat.total / total) * 100).toInt()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(12.dp)
                                    .clip(CircleShape).background(color)
                            )
                            Text(cat.category,
                                fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$percent%", color = Color.Gray, fontSize = 13.sp)
                            Text(cat.total.toBDT(), fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF5252), fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier, label: String, value: String, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}