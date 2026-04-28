package com.example.takatracker.data.remote

import com.example.takatracker.data.local.GoalDao
import com.example.takatracker.data.local.GoalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

class GoalRepository @Inject constructor(
    private val dao: GoalDao,
    private val firebase: FirebaseRepository
) {
    private val uid get() = firebase.currentUserId

    val allGoals: Flow<List<GoalEntity>>
        get() = if (uid.isEmpty()) emptyFlow()
        else dao.getAllGoals(uid)

    suspend fun insert(goal: GoalEntity): Long {
        val stamped = goal.copy(userId = uid)
        return dao.insert(stamped)
    }

    suspend fun update(goal: GoalEntity) {
        val stamped = goal.copy(userId = uid)
        dao.update(stamped)
    }

    suspend fun delete(goal: GoalEntity) {
        dao.delete(goal)
    }

    suspend fun clearAllForUser() {
        if (uid.isNotEmpty()) dao.deleteAllForUser(uid)
    }
}