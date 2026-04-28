package com.example.takatracker.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.takatracker.data.local.GoalEntity
import com.example.takatracker.data.remote.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── ViewModel — now uses Room DB ──────────────────────────────────────────────
@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val repository: GoalRepository
) : ViewModel() {

    val goals: StateFlow<List<GoalEntity>> = repository.allGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addGoal(title: String, targetAmount: Double, emoji: String) {
        viewModelScope.launch {
            repository.insert(
                GoalEntity(
                    title = title,
                    targetAmount = targetAmount,
                    emoji = emoji,
                    savedAmount = 0.0,
                    isCompleted = false,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun addSavings(goal: GoalEntity, amount: Double) {
        viewModelScope.launch {
            val newSaved = (goal.savedAmount + amount)
                .coerceAtMost(goal.targetAmount)
            repository.update(
                goal.copy(
                    savedAmount = newSaved,
                    isCompleted = newSaved >= goal.targetAmount
                )
            )
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.delete(goal)
        }
    }
}

// ── Screen ────────────────────────────────────────────────────────────────────
@Composable
fun GoalsScreen(viewModel: GoalsViewModel = hiltViewModel()) {
    val goals by viewModel.goals.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showAddSavingsDialog by remember { mutableStateOf<GoalEntity?>(null) }

    if (showAddDialog) {
        AddGoalDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, amount, emoji ->
                viewModel.addGoal(title, amount, emoji)
                showAddDialog = false
            }
        )
    }

    showAddSavingsDialog?.let { goal ->
        AddSavingsDialog(
            goal = goal,
            onDismiss = { showAddSavingsDialog = null },
            onAdd = { amount ->
                viewModel.addSavings(goal, amount)
                showAddSavingsDialog = null
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        if (goals.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🎯", fontSize = 64.sp)
                    Text("No Goals Yet", fontSize = 20.sp,
                        fontWeight = FontWeight.Bold)
                    Text("Set a savings goal and start saving!",
                        color = Color.Gray, fontSize = 14.sp)
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6C63FF)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Create First Goal") }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp,
                    top = 16.dp, bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Summary header
                item {
                    val completed = goals.count { it.isCompleted }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF1A1A2E), Color(0xFF6C63FF))
                                    )
                                ).padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                GoalSummaryItem("Total Goals",
                                    goals.size.toString(), Color.White)
                                GoalSummaryItem("Completed",
                                    completed.toString(), Color(0xFF00C853))
                                GoalSummaryItem("In Progress",
                                    (goals.size - completed).toString(),
                                    Color(0xFFFFD700))
                            }
                        }
                    }
                }

                items(goals, key = { it.id }) { goal ->
                    GoalCard(
                        goal = goal,
                        onAddSavings = { showAddSavingsDialog = goal },
                        onDelete = { viewModel.deleteGoal(goal) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = Color(0xFF6C63FF),
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Goal",
                tint = Color.White)
        }
    }
}

// ── Goal Summary Item ─────────────────────────────────────────────────────────
@Composable
fun GoalSummaryItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}

// ── Goal Card ─────────────────────────────────────────────────────────────────
@Composable
fun GoalCard(
    goal: GoalEntity,
    onAddSavings: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (goal.targetAmount > 0)
        (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
    else 0f
    val progressPercent = (progress * 100).toInt()
    val remaining = goal.targetAmount - goal.savedAmount

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (goal.isCompleted) Color(0xFFF0FFF4) else Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(goal.emoji, fontSize = 32.sp)
                    Column {
                        Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            if (goal.isCompleted) "✅ Goal Achieved!" else "In Progress",
                            fontSize = 12.sp,
                            color = if (goal.isCompleted) Color(0xFF00C853) else Color.Gray
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, null,
                        tint = Color.LightGray, modifier = Modifier.size(20.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Saved", fontSize = 12.sp, color = Color.Gray)
                    Text("৳${goal.savedAmount.toInt()}",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        color = Color(0xFF6C63FF))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Target", fontSize = 12.sp, color = Color.Gray)
                    Text("৳${goal.targetAmount.toInt()}",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = if (goal.isCompleted) Color(0xFF00C853) else Color(0xFF6C63FF),
                trackColor = Color(0xFFE8E8E8)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$progressPercent% complete",
                    fontSize = 13.sp, color = Color.Gray)
                if (!goal.isCompleted) {
                    Text("৳${remaining.toInt()} left",
                        fontSize = 13.sp, color = Color(0xFFFF9800),
                        fontWeight = FontWeight.SemiBold)
                }
            }

            if (!goal.isCompleted) {
                Button(
                    onClick = onAddSavings,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6C63FF)
                    )
                ) { Text("+ Add Savings") }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF00C853).copy(alpha = 0.1f))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎉 Congratulations! Goal Achieved!",
                        color = Color(0xFF00C853), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── Dialogs ───────────────────────────────────────────────────────────────────
@Composable
fun AddGoalDialog(onDismiss: () -> Unit, onAdd: (String, Double, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🎯") }
    val emojis = listOf("🎯","📱","🚗","🏠","✈️","💍","🎓","💻","👟","🎸")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Goal", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Choose Icon", fontSize = 13.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    emojis.take(5).forEach { emoji ->
                        Surface(
                            onClick = { selectedEmoji = emoji },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedEmoji == emoji)
                                Color(0xFF6C63FF).copy(alpha = 0.15f)
                            else Color(0xFFF5F5F5)
                        ) {
                            Text(emoji, fontSize = 20.sp,
                                modifier = Modifier.padding(8.dp))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    emojis.drop(5).forEach { emoji ->
                        Surface(
                            onClick = { selectedEmoji = emoji },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedEmoji == emoji)
                                Color(0xFF6C63FF).copy(alpha = 0.15f)
                            else Color(0xFFF5F5F5)
                        ) {
                            Text(emoji, fontSize = 20.sp,
                                modifier = Modifier.padding(8.dp))
                        }
                    }
                }
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Goal Title") },
                    placeholder = { Text("e.g. Buy iPhone") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp), singleLine = true
                )
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Target Amount (৳)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp), singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull()
                    if (title.isNotBlank() && amt != null && amt > 0)
                        onAdd(title, amt, selectedEmoji)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6C63FF)
                )
            ) { Text("Create Goal") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddSavingsDialog(
    goal: GoalEntity,
    onDismiss: () -> Unit,
    onAdd: (Double) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Savings to ${goal.emoji} ${goal.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Saved: ৳${goal.savedAmount.toInt()} / Target: ৳${goal.targetAmount.toInt()}",
                    color = Color.Gray, fontSize = 13.sp
                )
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Amount to add (৳)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp), singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull()
                    if (amt != null && amt > 0) onAdd(amt)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6C63FF)
                )
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}