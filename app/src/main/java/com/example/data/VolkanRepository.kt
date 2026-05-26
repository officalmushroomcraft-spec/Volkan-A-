package com.example.data

import kotlinx.coroutines.flow.Flow

class VolkanRepository(private val dao: VolkanDao) {
    val allLogs: Flow<List<ActivityLog>> = dao.getAllLogs()
    val allRoutines: Flow<List<Routine>> = dao.getAllRoutines()

    suspend fun insertLog(log: ActivityLog) = dao.insertLog(log)
    suspend fun clearLogs() = dao.clearLogs()

    suspend fun insertRoutine(routine: Routine) = dao.insertRoutine(routine)
    suspend fun updateRoutine(routine: Routine) = dao.updateRoutine(routine)
    suspend fun deleteRoutine(routine: Routine) = dao.deleteRoutine(routine)
}
