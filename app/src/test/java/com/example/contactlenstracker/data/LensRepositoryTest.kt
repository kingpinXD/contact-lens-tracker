package com.example.contactlenstracker.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LensRepositoryTest {

    private lateinit var db: LensDatabase
    private lateinit var dao: LensChangeDao
    private lateinit var repo: LensRepository
    private var refreshes = 0

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            LensDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = db.lensChangeDao()
        repo = LensRepository(dao) { refreshes++ }
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun savedTimes() = dao.observeAll().first().map { it.changedAt }

    // --- DAO ---

    @Test
    fun `observeAll lists newest first`() = runTest {
        dao.insert(LensChange(changedAt = 2_000))
        dao.insert(LensChange(changedAt = 3_000))
        dao.insert(LensChange(changedAt = 1_000))

        assertEquals(listOf(3_000L, 2_000L, 1_000L), savedTimes())
        assertEquals(3_000L, dao.observeLatest().first()?.changedAt)
    }

    @Test
    fun `deleting the newest makes the previous one latest`() = runTest {
        dao.insert(LensChange(changedAt = 1_000))
        dao.insert(LensChange(changedAt = 2_000))

        repo.delete(dao.latest()!!)

        assertEquals(1_000L, dao.latest()?.changedAt)
    }

    @Test
    fun `deleting the only row leaves no latest`() = runTest {
        dao.insert(LensChange(changedAt = 1_000))

        repo.delete(dao.latest()!!)

        assertNull(dao.latest())
        assertNull(dao.observeLatest().first())
    }

    // --- Misclick guard ---

    @Test
    fun `second tap within a minute is ignored`() = runTest {
        assertTrue(repo.logChange(100_000))
        assertFalse(repo.logChange(159_000))
        assertEquals(listOf(100_000L), savedTimes())
    }

    @Test
    fun `second tap after a minute is saved`() = runTest {
        assertTrue(repo.logChange(100_000))
        assertTrue(repo.logChange(160_000))
        assertEquals(listOf(160_000L, 100_000L), savedTimes())
    }

    // --- Widget refresh ---

    @Test
    fun `widget refreshes after insert and delete but not after an ignored tap`() = runTest {
        repo.logChange(100_000)
        assertEquals(1, refreshes)

        repo.logChange(101_000)
        assertEquals(1, refreshes)

        repo.delete(dao.latest()!!)
        assertEquals(2, refreshes)
    }
}
