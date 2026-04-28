package com.example.takatracker.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.takatracker.domain.Categories
import com.example.takatracker.domain.TransactionType
import com.example.takatracker.domain.getCategoryEmoji
import com.example.takatracker.presentation.viewmodel.TransactionViewModel

@Composable
fun AddTransactionScreen(viewModel: TransactionViewModel = hiltViewModel()) {

    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Food & Drink") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var showCalculator by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    val isExpense = selectedType == TransactionType.EXPENSE

    if (showCalculator) {
        CalculatorDialog(
            onResult = { result -> amount = result; showCalculator = false },
            onDismiss = { showCalculator = false }
        )
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { showSuccess = false },
            title = { Text("Saved! ✅", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isExpense) "Expense recorded successfully."
                    else "Income recorded successfully."
                )
            },
            confirmButton = {
                Button(
                    onClick = { showSuccess = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6C63FF)
                    )
                ) { Text("OK") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // ── Type Toggle ───────────────────────────────────────────────
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(TransactionType.EXPENSE, TransactionType.INCOME).forEach { type ->
                    val isSelected = selectedType == type
                    val color = if (type == TransactionType.EXPENSE)
                        Color(0xFFFF5252) else Color(0xFF00C853)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) color else Color.Transparent
                            )
                            .clickable {
                                selectedType = type
                                // Reset form when switching type
                                title = ""
                                amount = ""
                                note = ""
                                selectedCategory = "Food & Drink"
                                titleError = false
                                amountError = false
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                if (type == TransactionType.EXPENSE) "💸" else "💰",
                                fontSize = 16.sp
                            )
                            Text(
                                type,
                                color = if (isSelected) Color.White else Color.Gray,
                                fontWeight = if (isSelected) FontWeight.Bold
                                else FontWeight.Normal,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }

        // ── EXPENSE FORM ──────────────────────────────────────────────
        if (isExpense) {
            ExpenseForm(
                amount = amount,
                onAmountChange = { amount = it; amountError = false },
                title = title,
                onTitleChange = { title = it; titleError = false },
                note = note,
                onNoteChange = { note = it },
                selectedCategory = selectedCategory,
                onCategoryChange = { selectedCategory = it },
                amountError = amountError,
                titleError = titleError,
                onCalculatorClick = { showCalculator = true }
            )
        }

        // ── INCOME FORM ───────────────────────────────────────────────
        if (!isExpense) {
            IncomeForm(
                amount = amount,
                onAmountChange = { amount = it; amountError = false },
                title = title,
                onTitleChange = { title = it; titleError = false },
                note = note,
                onNoteChange = { note = it },
                amountError = amountError,
                titleError = titleError,
                onCalculatorClick = { showCalculator = true }
            )
        }

        Spacer(Modifier.height(4.dp))

        // ── SAVE BUTTON ───────────────────────────────────────────────
        Button(
            onClick = {
                titleError = title.isBlank()
                amountError = amount.toDoubleOrNull() == null ||
                        (amount.toDoubleOrNull() ?: 0.0) <= 0

                if (!titleError && !amountError) {
                    viewModel.addTransaction(
                        title = title.trim(),
                        amount = amount.toDouble(),
                        category = if (isExpense) selectedCategory else "Income",
                        type = selectedType,
                        note = note.trim()
                    )
                    title = ""
                    amount = ""
                    note = ""
                    selectedCategory = "Food & Drink"
                    showSuccess = true
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isExpense) Color(0xFFFF5252)
                else Color(0xFF00C853)
            ),
            elevation = ButtonDefaults.buttonElevation(4.dp)
        ) {
            Text(
                if (isExpense) "💾  Save Expense" else "💾  Save Income",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

// ── Expense Form ──────────────────────────────────────────────────────────────
@Composable
fun ExpenseForm(
    amount: String,
    onAmountChange: (String) -> Unit,
    title: String,
    onTitleChange: (String) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    amountError: Boolean,
    titleError: Boolean,
    onCalculatorClick: () -> Unit
) {
    // Amount
    AmountField(
        amount = amount,
        onAmountChange = onAmountChange,
        amountError = amountError,
        onCalculatorClick = onCalculatorClick,
        color = Color(0xFFFF5252)
    )

    // Title
    TitleField(
        title = title,
        onTitleChange = onTitleChange,
        titleError = titleError,
        placeholder = "e.g. Rice, Bus fare, Coffee"
    )

    // Note
    NoteField(note = note, onNoteChange = onNoteChange)

    // Category — ONLY for expense
    Text(
        "Select Category",
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        modifier = Modifier.padding(horizontal = 4.dp)
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Categories.list.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { category ->
                        val isSelected = selectedCategory == category
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected)
                                        Color(0xFFFF5252).copy(alpha = 0.12f)
                                    else Color(0xFFF8F8F8)
                                )
                                .clickable { onCategoryChange(category) }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(getCategoryEmoji(category), fontSize = 22.sp)
                            Text(
                                category.split(" ").first(),
                                fontSize = 10.sp,
                                color = if (isSelected)
                                    Color(0xFFFF5252) else Color.Gray,
                                fontWeight = if (isSelected)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier.size(5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF5252))
                                )
                            }
                        }
                    }
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ── Income Form ───────────────────────────────────────────────────────────────
@Composable
fun IncomeForm(
    amount: String,
    onAmountChange: (String) -> Unit,
    title: String,
    onTitleChange: (String) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    amountError: Boolean,
    titleError: Boolean,
    onCalculatorClick: () -> Unit
) {
    // Info card
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF00C853).copy(alpha = 0.08f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("💰", fontSize = 28.sp)
            Column {
                Text(
                    "Recording Income",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00C853),
                    fontSize = 15.sp
                )
                Text(
                    "Enter your salary, freelance payment, or any money received.",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }

    // Income source options — quick select
    Text(
        "Income Source",
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        modifier = Modifier.padding(horizontal = 4.dp)
    )

    val incomeSources = listOf(
        "💼" to "Salary",
        "💻" to "Freelance",
        "🏪" to "Business",
        "📈" to "Investment",
        "🎁" to "Gift",
        "💵" to "Other"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            incomeSources.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { (emoji, source) ->
                        val isSelected = title == source
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected)
                                        Color(0xFF00C853).copy(alpha = 0.12f)
                                    else Color(0xFFF8F8F8)
                                )
                                .clickable { onTitleChange(source) }
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(emoji, fontSize = 24.sp)
                            Text(
                                source,
                                fontSize = 11.sp,
                                color = if (isSelected)
                                    Color(0xFF00C853) else Color.Gray,
                                fontWeight = if (isSelected)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier.size(5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF00C853))
                                )
                            }
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    // Or type custom title
    TitleField(
        title = title,
        onTitleChange = onTitleChange,
        titleError = titleError,
        placeholder = "Or type custom source..."
    )

    // Amount
    AmountField(
        amount = amount,
        onAmountChange = onAmountChange,
        amountError = amountError,
        onCalculatorClick = onCalculatorClick,
        color = Color(0xFF00C853)
    )

    // Note
    NoteField(note = note, onNoteChange = onNoteChange)
}

// ── Reusable Fields ───────────────────────────────────────────────────────────

@Composable
fun AmountField(
    amount: String,
    onAmountChange: (String) -> Unit,
    amountError: Boolean,
    onCalculatorClick: () -> Unit,
    color: Color
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "৳",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    modifier = Modifier.padding(end = 8.dp)
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = { Text("Amount") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    isError = amountError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = color,
                        unfocusedBorderColor = Color.Transparent,
                        errorBorderColor = Color.Red
                    ),
                    singleLine = true
                )
                IconButton(onClick = onCalculatorClick) {
                    Icon(
                        Icons.Default.Calculate,
                        contentDescription = "Calculator",
                        tint = color,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            if (amountError) {
                Text(
                    "Please enter a valid amount",
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
fun TitleField(
    title: String,
    onTitleChange: (String) -> Unit,
    titleError: Boolean,
    placeholder: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Title") },
                placeholder = { Text(placeholder) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                isError = titleError,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6C63FF),
                    unfocusedBorderColor = Color.Transparent,
                    errorBorderColor = Color.Red
                ),
                singleLine = true
            )
            if (titleError) {
                Text(
                    "Title cannot be empty",
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
fun NoteField(note: String, onNoteChange: (String) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF6C63FF),
                unfocusedBorderColor = Color.Transparent
            ),
            singleLine = true
        )
    }
}

// ── Calculator ────────────────────────────────────────────────────────────────
@Composable
fun CalculatorDialog(onResult: (String) -> Unit, onDismiss: () -> Unit) {
    var display by remember { mutableStateOf("0") }
    var operator by remember { mutableStateOf("") }
    var firstNum by remember { mutableStateOf(0.0) }
    var newInput by remember { mutableStateOf(true) }

    val buttons = listOf(
        "C", "⌫", "%", "÷",
        "7", "8", "9", "×",
        "4", "5", "6", "-",
        "1", "2", "3", "+",
        "00", "0", ".", "="
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), elevation = CardDefaults.cardElevation(8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Calculator", fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 12.dp))
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .background(Color(0xFF1A1A2E), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(display, color = Color.White, fontSize = 36.sp,
                        fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                buttons.chunked(4).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { btn ->
                            val bgColor = when (btn) {
                                "=" -> Color(0xFF6C63FF)
                                "C" -> Color(0xFFFF5252)
                                "÷", "×", "-", "+" -> Color(0xFF6C63FF).copy(0.15f)
                                else -> Color(0xFFF5F5F5)
                            }
                            val textColor = when (btn) {
                                "=", "C" -> Color.White
                                "÷", "×", "-", "+" -> Color(0xFF6C63FF)
                                else -> Color.Black
                            }
                            Box(
                                modifier = Modifier.weight(1f).aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bgColor)
                                    .clickable {
                                        when (btn) {
                                            "C" -> { display = "0"; operator = ""; firstNum = 0.0; newInput = true }
                                            "⌫" -> { display = if (display.length > 1) display.dropLast(1) else "0" }
                                            "=" -> {
                                                val second = display.toDoubleOrNull() ?: 0.0
                                                val result = when (operator) {
                                                    "+" -> firstNum + second
                                                    "-" -> firstNum - second
                                                    "×" -> firstNum * second
                                                    "÷" -> if (second != 0.0) firstNum / second else 0.0
                                                    "%" -> firstNum % second
                                                    else -> second
                                                }
                                                display = if (result == result.toLong().toDouble())
                                                    result.toLong().toString() else result.toString()
                                                operator = ""; newInput = true
                                            }
                                            "+", "-", "×", "÷", "%" -> {
                                                firstNum = display.toDoubleOrNull() ?: 0.0
                                                operator = btn; newInput = true
                                            }
                                            "." -> { if (!display.contains(".")) display += "." }
                                            else -> {
                                                display = if (newInput || display == "0") btn else display + btn
                                                newInput = false
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(btn, color = textColor,
                                    fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Button(
                    onClick = { onResult(display) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C63FF)),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("✓  Use this amount", fontWeight = FontWeight.Bold) }
            }
        }
    }
}