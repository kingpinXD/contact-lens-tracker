package com.example.contactlenstracker.data

import kotlinx.coroutines.flow.Flow

const val MISCLICK_WINDOW_MS = 60_000L

class LensRepository(
    private val dao: LensChangeDao,
    private val refreshWidget: suspend () -> Unit
) {
    val changes: Flow<List<LensChange>> = dao.observeAll()

    /** Saves a change of [eye] at [now]. Returns false, saving nothing, when that eye's newest change is under a minute old. */
    suspend fun logChange(eye: Eye, now: Long): Boolean {
        val newest = dao.latest(eye)
        if (newest != null && now - newest.changedAt in 0 until MISCLICK_WINDOW_MS) return false
        dao.insert(LensChange(changedAt = now, eye = eye))
        refreshWidget()
        return true
    }

    suspend fun delete(change: LensChange) {
        dao.delete(change)
        refreshWidget()
    }
}
