package com.example.takatracker.data.remote

import com.example.takatracker.data.local.CategoryTotal
import com.example.takatracker.data.local.TransactionDao
import com.example.takatracker.data.local.TransactionEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseRepository @Inject constructor() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    val currentUser get() = auth.currentUser
    val currentUserId get() = auth.currentUser?.uid ?: ""

    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun register(email: String, password: String) {
        // Step 1 — Create Firebase Auth account
        val result = auth.createUserWithEmailAndPassword(email, password).await()

        // Step 2 — Save user profile to Firestore immediately
        val uid = result.user?.uid ?: return
        val userProfile = mapOf(
            "email" to email,
            "uid" to uid,
            "createdAt" to System.currentTimeMillis(),
            "displayName" to email.substringBefore("@")
        )
        firestore.collection("users")
            .document(uid)
            .set(userProfile)
            .await()
    }

    fun logout() = auth.signOut()

    suspend fun syncTransaction(transaction: TransactionEntity) {
        val uid = currentUserId.ifEmpty { return }
        val data = mapOf(
            "id" to transaction.id,
            "userId" to uid,
            "title" to transaction.title,
            "amount" to transaction.amount,
            "category" to transaction.category,
            "type" to transaction.type,
            "date" to transaction.date,
            "note" to transaction.note
        )
        try {
            firestore.collection("users")
                .document(uid)
                .collection("transactions")
                .document(transaction.firebaseId.ifEmpty { transaction.id.toString() })
                .set(data)
                .await()
        } catch (e: Exception) {
            // Log silently — local data is safe
        }
    }

    suspend fun deleteTransaction(transactionId: String) {
        val uid = currentUserId.ifEmpty { return }
        try {
            firestore.collection("users")
                .document(uid)
                .collection("transactions")
                .document(transactionId)
                .delete()
                .await()
        } catch (e: Exception) { }
    }
}

class TransactionRepository @Inject constructor(
    private val dao: TransactionDao,
    private val firebase: FirebaseRepository
) {
    private val uid get() = firebase.currentUserId

    val allTransactions: Flow<List<TransactionEntity>>
        get() = if (uid.isEmpty()) emptyFlow()
        else dao.getAllTransactions(uid)

    val expenses: Flow<List<TransactionEntity>>
        get() = if (uid.isEmpty()) emptyFlow()
        else dao.getExpenses(uid)

    val incomes: Flow<List<TransactionEntity>>
        get() = if (uid.isEmpty()) emptyFlow()
        else dao.getIncomes(uid)

    val totalIncome: Flow<Double?>
        get() = if (uid.isEmpty()) emptyFlow()
        else dao.getTotalIncome(uid)

    val totalExpense: Flow<Double?>
        get() = if (uid.isEmpty()) emptyFlow()
        else dao.getTotalExpense(uid)

    val expenseByCategory: Flow<List<CategoryTotal>>
        get() = if (uid.isEmpty()) emptyFlow()
        else dao.getExpenseByCategory(uid)

    suspend fun insert(transaction: TransactionEntity) {
        val stamped = transaction.copy(userId = uid)
        val id = dao.insert(stamped)
        try {
            firebase.syncTransaction(stamped.copy(id = id.toInt()))
        } catch (e: Exception) { }
    }

    suspend fun update(transaction: TransactionEntity) {
        val stamped = transaction.copy(userId = uid)
        dao.update(stamped)
        try { firebase.syncTransaction(stamped) } catch (e: Exception) { }
    }

    suspend fun delete(transaction: TransactionEntity) {
        dao.delete(transaction)
        try {
            firebase.deleteTransaction(transaction.id.toString())
        } catch (e: Exception) { }
    }

    suspend fun clearLocalDataForUser() {
        if (uid.isNotEmpty()) dao.deleteAllForUser(uid)
    }
}