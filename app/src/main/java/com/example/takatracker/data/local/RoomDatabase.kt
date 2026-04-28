package com.example.takatracker.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ── Transaction Entity ────────────────────────────────────────────────────────
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String = "",
    val title: String,
    val amount: Double,
    val category: String,
    val type: String,
    val date: Long,
    val note: String = "",
    val firebaseId: String = ""
)

// ── Goal Entity ───────────────────────────────────────────────────────────────
@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String = "",
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val emoji: String = "🎯",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ── Transaction DAO ───────────────────────────────────────────────────────────
@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY date DESC")
    fun getAllTransactions(userId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE userId = :userId AND type = 'EXPENSE' ORDER BY date DESC")
    fun getExpenses(userId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE userId = :userId AND type = 'INCOME' ORDER BY date DESC")
    fun getIncomes(userId: String): Flow<List<TransactionEntity>>

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'INCOME'")
    fun getTotalIncome(userId: String): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'EXPENSE'")
    fun getTotalExpense(userId: String): Flow<Double?>

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE userId = :userId AND type = 'EXPENSE' GROUP BY category")
    fun getExpenseByCategory(userId: String): Flow<List<CategoryTotal>>

    @Query("SELECT * FROM transactions WHERE id = :id AND userId = :userId")
    suspend fun getById(id: Int, userId: String): TransactionEntity?

    @Query("DELETE FROM transactions WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

// ── Goal DAO ──────────────────────────────────────────────────────────────────
@Dao
interface GoalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: GoalEntity): Long

    @Update
    suspend fun update(goal: GoalEntity)

    @Delete
    suspend fun delete(goal: GoalEntity)

    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllGoals(userId: String): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE id = :id AND userId = :userId")
    suspend fun getById(id: Int, userId: String): GoalEntity?

    @Query("DELETE FROM goals WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

// ── Helper ────────────────────────────────────────────────────────────────────
data class CategoryTotal(
    val category: String,
    val total: Double
)

// ── Database — version bumped to 3 ───────────────────────────────────────────
@Database(
    entities = [TransactionEntity::class, GoalEntity::class],
    version = 3,
    exportSchema = false
)
abstract class TakaDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun goalDao(): GoalDao
}