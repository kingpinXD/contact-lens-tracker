package com.example.contactlenstracker.data

import kotlinx.coroutines.flow.Flow

const val MISCLICK_WINDOW_MS = 60_000L

class LensRepository(
    private val dao: LensChangeDao,
    private val refreshWidget: suspend () -> Unit
) {
    val changes: Flow<List<LensChange>> = dao.observeAll()

    /** Saves a change at [now]. Returns false, saving nothing, when the newest change is under a minute old. */
    suspend fun logChange(now: Long): Boolean {
        val newest = dao.latest()
        if (newest != null && now - newest.changedAt in 0 until MISCLICK_WINDOW_MS) return false
        dao.insert(LensChange(changedAt = now))
        refreshWidget()
        return true
    }

    suspend fun delete(change: LensChange) {
        dao.delete(change)
        refreshWidget()
    }
}
