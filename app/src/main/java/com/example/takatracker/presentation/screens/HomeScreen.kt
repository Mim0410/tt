package com.example.takatracker.presentation.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.takatracker.data.local.TransactionEntity
import com.example.takatracker.domain.getCategoryEmoji
import com.example.takatracker.domain.toBDT
import com.example.takatracker.domain.toShortDate
import com.example.takatracker.presentation.viewmodel.TransactionViewModel
import java.util.*
import kotlin.math.roundToInt

@Composable
fun HomeScreen(viewModel: TransactionViewModel = hiltViewModel()) {
    val totalBalance by viewModel.totalBalance.collectAsState()
    val totalIncome by viewModel.totalIncome.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()
    val recentTransactions by viewModel.recentTransactions.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()

    var selectedPeriod by remember { mutableStateOf("Weekly") }
    val periods = listOf("Daily", "Weekly", "Monthly")

    val chartData = remember(allTransactions, selectedPeriod) {
        buildChartData(allTransactions, selectedPeriod)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // ── Balance Card ──────────────────────────────────────────────
        item {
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
                    ).padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Total Balance",
                                color = Color.White.copy(0.7f), fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(totalBalance.toBDT(),
                                color = Color.White, fontSize = 32.sp,
                                fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("TakaTracker • Personal Finance",
                                color = Color.White.copy(0.4f), fontSize = 11.sp)
                        }
                        // Balance trend icon
                        Box(
                            modifier = Modifier.size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (totalBalance >= 0) Icons.Default.TrendingUp
                                else Icons.Default.TrendingDown,
                                null,
                                tint = if (totalBalance >= 0)
                                    Color(0xFF00C853) else Color(0xFFFF5252),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // ── Income & Expense Row ──────────────────────────────────────
        item {
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(Modifier.weight(1f), "Income",
                    (totalIncome ?: 0.0).toBDT(), Color(0xFF00C853), true)
                SummaryCard(Modifier.weight(1f), "Expense",
                    (totalExpense ?: 0.0).toBDT(), Color(0xFFFF5252), false)
            }
        }

        // ── Chart Card ────────────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Spending Overview",
                                fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Income vs Expense",
                                color = Color.Gray, fontSize = 11.sp)
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot(Color(0xFF00C853), "Income")
                            LegendDot(Color(0xFFFF5252), "Expense")
                        }
                    }

                    // Period selector - compact pill style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF0F0F0), RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        periods.forEach { period ->
                            val isSelected = selectedPeriod == period
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) Color(0xFF6C63FF)
                                        else Color.Transparent
                                    )
                                    .clickable { selectedPeriod = period }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(period, fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold
                                    else FontWeight.Normal,
                                    color = if (isSelected) Color.White
                                    else Color.Gray)
                            }
                        }
                    }

                    // Chart with Y-axis
                    if (chartData.isEmpty() || chartData.all {
                            it.income == 0.0 && it.expense == 0.0
                        }) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(130.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("📊", fontSize = 28.sp)
                                Text("No data for this period",
                                    color = Color.Gray, fontSize = 13.sp)
                                Text("Add transactions to see chart",
                                    color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    } else {
                        // Chart + Y-axis together
                        val maxVal = chartData.maxOf {
                            maxOf(it.income, it.expense)
                        }.coerceAtLeast(1.0)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // Y-axis labels
                            Column(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(150.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                val steps = 5
                                (steps downTo 0).forEach { i ->
                                    val value = (maxVal * i / steps)
                                    Text(
                                        formatYAxisValue(value),
                                        fontSize = 9.sp,
                                        color = Color.Gray,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Chart
                            Column(modifier = Modifier.weight(1f)) {
                                SpendingBarChart(
                                    data = chartData,
                                    maxValue = maxVal,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                )

                                // X-axis labels
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    chartData.forEachIndexed { index, point ->
                                        val show = when {
                                            chartData.size <= 7 -> true
                                            index == 0 -> true
                                            index == chartData.size - 1 -> true
                                            index == chartData.size / 2 -> true
                                            chartData.size <= 10 &&
                                                    index % 2 == 0 -> true
                                            else -> false
                                        }
                                        if (show) {
                                            Text(point.label,
                                                fontSize = 9.sp,
                                                color = Color.Gray)
                                        } else {
                                            Spacer(Modifier.width(1.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Summary row at bottom
                    if (chartData.isNotEmpty()) {
                        val totalIn = chartData.sumOf { it.income }
                        val totalOut = chartData.sumOf { it.expense }
                        val net = totalIn - totalOut

                        HorizontalDivider(color = Color(0xFFF0F0F0))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PeriodSummaryItem(
                                label = "In",
                                value = formatShortAmount(totalIn),
                                color = Color(0xFF00C853),
                                emoji = "📈"
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(36.dp)
                                    .background(Color(0xFFEEEEEE))
                            )
                            PeriodSummaryItem(
                                label = "Out",
                                value = formatShortAmount(totalOut),
                                color = Color(0xFFFF5252),
                                emoji = "📉"
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(36.dp)
                                    .background(Color(0xFFEEEEEE))
                            )
                            PeriodSummaryItem(
                                label = "Net",
                                value = formatShortAmount(net),
                                color = if (net >= 0) Color(0xFF00C853)
                                else Color(0xFFFF5252),
                                emoji = if (net >= 0) "✅" else "⚠️"
                            )
                        }
                    }
                }
            }
        }

        // ── Recent Transactions ───────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Transactions",
                    fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("See all", color = Color(0xFF6C63FF), fontSize = 13.sp)
            }
        }

        if (recentTransactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("💰", fontSize = 36.sp)
                            Text("No transactions yet",
                                color = Color.Gray, fontSize = 15.sp)
                            Text("Tap + to record your first expense",
                                color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            items(recentTransactions) { transaction ->
                TransactionItemCard(transaction = transaction)
            }
        }
    }
}

// ── Y-axis value formatter ────────────────────────────────────────────────────
fun formatYAxisValue(value: Double): String {
    return when {
        value >= 100000 -> "৳${(value / 1000).roundToInt()}k"
        value >= 10000 -> "৳${(value / 1000).roundToInt()}k"
        value >= 1000 -> "৳${(value / 1000.0).let {
            if (it == it.roundToInt().toDouble())
                "${it.roundToInt()}k"
            else String.format("%.1fk", it)
        }}"
        value > 0 -> "৳${value.roundToInt()}"
        else -> "৳0"
    }
}

// ── Short amount formatter ────────────────────────────────────────────────────
fun formatShortAmount(value: Double): String {
    return when {
        value >= 100000 -> "৳${(value / 1000).roundToInt()}k"
        value >= 1000 -> "৳${String.format("%.1f", value / 1000)}k"
        else -> "৳${value.roundToInt()}"
    }
}

// ── Bar Chart with proper Y-axis alignment ────────────────────────────────────
@Composable
fun SpendingBarChart(
    data: List<ChartPoint>,
    maxValue: Double,
    modifier: Modifier = Modifier
) {
    val incomeColor = Color(0xFF00C853)
    val expenseColor = Color(0xFFFF5252)
    val gridColor = Color(0xFFF0F0F0)

    var animationPlayed by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "bar_anim"
    )

    LaunchedEffect(data) {
        animationPlayed = false
        animationPlayed = true
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val chartHeight = height - 4.dp.toPx()

        // Grid lines - 5 lines
        val gridSteps = 5
        repeat(gridSteps + 1) { i ->
            val y = chartHeight * (1f - i.toFloat() / gridSteps)
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        if (data.isEmpty()) return@Canvas

        val groupWidth = width / data.size
        val barW = (groupWidth * 0.28f).coerceAtMost(18.dp.toPx())
        val gap = barW * 0.25f

        val incomePoints = mutableListOf<Offset>()
        val expensePoints = mutableListOf<Offset>()

        data.forEachIndexed { index, point ->
            val centerX = index * groupWidth + groupWidth / 2f

            // Income bar
            val incomeH = ((point.income / maxValue) *
                    chartHeight * animatedProgress).toFloat()
            val incomeLeft = centerX - barW - gap / 2f
            if (incomeH > 1f) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            incomeColor,
                            incomeColor.copy(alpha = 0.6f)
                        ),
                        startY = chartHeight - incomeH,
                        endY = chartHeight
                    ),
                    topLeft = Offset(incomeLeft, chartHeight - incomeH),
                    size = Size(barW, incomeH),
                    cornerRadius = CornerRadius(5.dp.toPx())
                )
            }
            incomePoints.add(Offset(centerX - gap / 2f - barW / 2f,
                chartHeight - incomeH))

            // Expense bar
            val expenseH = ((point.expense / maxValue) *
                    chartHeight * animatedProgress).toFloat()
            val expenseLeft = centerX + gap / 2f
            if (expenseH > 1f) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            expenseColor,
                            expenseColor.copy(alpha = 0.6f)
                        ),
                        startY = chartHeight - expenseH,
                        endY = chartHeight
                    ),
                    topLeft = Offset(expenseLeft, chartHeight - expenseH),
                    size = Size(barW, expenseH),
                    cornerRadius = CornerRadius(5.dp.toPx())
                )
            }
            expensePoints.add(Offset(centerX + gap / 2f + barW / 2f,
                chartHeight - expenseH))
        }

        // Income trend line
        if (incomePoints.size > 1 && animatedProgress > 0.6f) {
            val path = Path()
            path.moveTo(incomePoints.first().x, incomePoints.first().y)
            for (i in 1 until incomePoints.size) {
                val prev = incomePoints[i - 1]
                val curr = incomePoints[i]
                val midX = (prev.x + curr.x) / 2f
                path.cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
            drawPath(path, incomeColor.copy(alpha = 0.35f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

            // Dots
            incomePoints.forEach { pt ->
                if (pt.y < chartHeight - 2f) {
                    drawCircle(incomeColor, 4.dp.toPx(), pt)
                    drawCircle(Color.White, 2.dp.toPx(), pt)
                }
            }
        }

        // Expense trend line
        if (expensePoints.size > 1 && animatedProgress > 0.6f) {
            val path = Path()
            path.moveTo(expensePoints.first().x, expensePoints.first().y)
            for (i in 1 until expensePoints.size) {
                val prev = expensePoints[i - 1]
                val curr = expensePoints[i]
                val midX = (prev.x + curr.x) / 2f
                path.cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
            drawPath(path, expenseColor.copy(alpha = 0.35f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

            // Dots
            expensePoints.forEach { pt ->
                if (pt.y < chartHeight - 2f) {
                    drawCircle(expenseColor, 4.dp.toPx(), pt)
                    drawCircle(Color.White, 2.dp.toPx(), pt)
                }
            }
        }
    }
}

// ── Legend dot ────────────────────────────────────────────────────────────────
@Composable
fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.size(8.dp).clip(CircleShape).background(color)
        )
        Text(label, fontSize = 11.sp, color = Color.Gray)
    }
}

// ── Period summary item ───────────────────────────────────────────────────────
@Composable
fun PeriodSummaryItem(label: String, value: String, color: Color, emoji: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(emoji, fontSize = 14.sp)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 10.sp, color = Color.Gray)
    }
}

// ── Chart Data Model ──────────────────────────────────────────────────────────
data class ChartPoint(
    val label: String,
    val income: Double,
    val expense: Double
)

// ── Build Chart Data ──────────────────────────────────────────────────────────
fun buildChartData(
    transactions: List<TransactionEntity>,
    period: String
): List<ChartPoint> {
    return when (period) {
        "Daily" -> {
            (6 downTo 0).map { daysAgo ->
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
                val dayName = when (cal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> "Mon"
                    Calendar.TUESDAY -> "Tue"
                    Calendar.WEDNESDAY -> "Wed"
                    Calendar.THURSDAY -> "Thu"
                    Calendar.FRIDAY -> "Fri"
                    Calendar.SATURDAY -> "Sat"
                    else -> "Sun"
                }
                val start = cal.clone() as Calendar
                start.set(Calendar.HOUR_OF_DAY, 0)
                start.set(Calendar.MINUTE, 0)
                start.set(Calendar.SECOND, 0)
                start.set(Calendar.MILLISECOND, 0)
                val end = cal.clone() as Calendar
                end.set(Calendar.HOUR_OF_DAY, 23)
                end.set(Calendar.MINUTE, 59)
                end.set(Calendar.SECOND, 59)

                val tx = transactions.filter {
                    it.date >= start.timeInMillis && it.date <= end.timeInMillis
                }
                ChartPoint(dayName,
                    tx.filter { it.type == "INCOME" }.sumOf { it.amount },
                    tx.filter { it.type == "EXPENSE" }.sumOf { it.amount })
            }
        }
        "Weekly" -> {
            (5 downTo 0).map { weeksAgo ->
                val cal = Calendar.getInstance()
                cal.add(Calendar.WEEK_OF_YEAR, -weeksAgo)
                val wk = cal.get(Calendar.WEEK_OF_YEAR)
                val start = cal.clone() as Calendar
                start.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                start.set(Calendar.HOUR_OF_DAY, 0)
                start.set(Calendar.MINUTE, 0)
                start.set(Calendar.SECOND, 0)
                start.set(Calendar.MILLISECOND, 0)
                val end = start.clone() as Calendar
                end.add(Calendar.DAY_OF_YEAR, 6)
                end.set(Calendar.HOUR_OF_DAY, 23)
                end.set(Calendar.MINUTE, 59)

                val tx = transactions.filter {
                    it.date >= start.timeInMillis && it.date <= end.timeInMillis
                }
                ChartPoint("W$wk",
                    tx.filter { it.type == "INCOME" }.sumOf { it.amount },
                    tx.filter { it.type == "EXPENSE" }.sumOf { it.amount })
            }
        }
        "Monthly" -> {
            val monthNames = listOf("Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec")
            (5 downTo 0).map { monthsAgo ->
                val cal = Calendar.getInstance()
                cal.add(Calendar.MONTH, -monthsAgo)
                val month = cal.get(Calendar.MONTH)
                val year = cal.get(Calendar.YEAR)
                val start = Calendar.getInstance()
                start.set(year, month, 1, 0, 0, 0)
                start.set(Calendar.MILLISECOND, 0)
                val end = Calendar.getInstance()
                end.set(year, month,
                    cal.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59)

                val tx = transactions.filter {
                    it.date >= start.timeInMillis && it.date <= end.timeInMillis
                }
                ChartPoint(monthNames[month],
                    tx.filter { it.type == "INCOME" }.sumOf { it.amount },
                    tx.filter { it.type == "EXPENSE" }.sumOf { it.amount })
            }
        }
        else -> emptyList()
    }
}

// ── Summary Card ──────────────────────────────────────────────────────────────
@Composable
fun SummaryCard(
    modifier: Modifier,
    label: String,
    amount: String,
    color: Color,
    isIncome: Boolean
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isIncome) Icons.Default.ArrowDownward
                    else Icons.Default.ArrowUpward,
                    null, tint = color, modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(label, fontSize = 11.sp, color = Color.Gray)
                Text(amount, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

// ── Transaction Item Card ─────────────────────────────────────────────────────
@Composable
fun TransactionItemCard(transaction: TransactionEntity) {
    val isExpense = transaction.type == "EXPENSE"
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isExpense) Color(0xFFFF5252).copy(0.1f)
                            else Color(0xFF00C853).copy(0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(getCategoryEmoji(transaction.category), fontSize = 20.sp)
                }
                Column {
                    Text(transaction.title,
                        fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(transaction.date.toShortDate(),
                        color = Color.Gray, fontSize = 11.sp)
                }
            }
            Text(
                if (isExpense) "-${transaction.amount.toBDT()}"
                else "+${transaction.amount.toBDT()}",
                color = if (isExpense) Color(0xFFFF5252) else Color(0xFF00C853),
                fontWeight = FontWeight.Bold, fontSize = 14.sp
            )
        }
    }
}