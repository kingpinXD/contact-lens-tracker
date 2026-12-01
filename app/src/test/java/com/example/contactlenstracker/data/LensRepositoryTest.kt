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
        dao.insert(LensChange(changedAt = 2_000, eye = Eye.LEFT))
        dao.insert(LensChange(changedAt = 3_000, eye = Eye.RIGHT))
        dao.insert(LensChange(changedAt = 1_000, eye = Eye.LEFT))

        assertEquals(listOf(3_000L, 2_000L, 1_000L), savedTimes())
    }

    @Test
    fun `eye is saved and read back`() = runTest {
        dao.insert(LensChange(changedAt = 1_000, eye = Eye.RIGHT))

        assertEquals(Eye.RIGHT, dao.observeAll().first().single().eye)
    }

    @Test
    fun `latest picks the newest row of that eye`() = runTest {
        dao.insert(LensChange(changedAt = 1_000, eye = Eye.LEFT))
        dao.insert(LensChange(changedAt = 2_000, eye = Eye.LEFT))
        dao.insert(LensChange(changedAt = 3_000, eye = Eye.RIGHT))

        assertEquals(2_000L, dao.latest(Eye.LEFT)?.changedAt)
        assertEquals(3_000L, dao.latest(Eye.RIGHT)?.changedAt)
    }

    @Test
    fun `deleting the newest makes the previous one latest`() = runTest {
        dao.insert(LensChange(changedAt = 1_000, eye = Eye.LEFT))
        dao.insert(LensChange(changedAt = 2_000, eye = Eye.LEFT))

        repo.delete(dao.latest(Eye.LEFT)!!)

        assertEquals(1_000L, dao.latest(Eye.LEFT)?.changedAt)
    }

    @Test
    fun `deleting the only row leaves no latest`() = runTest {
        dao.insert(LensChange(changedAt = 1_000, eye = Eye.LEFT))

        repo.delete(dao.latest(Eye.LEFT)!!)

        assertNull(dao.latest(Eye.LEFT))
    }

    @Test
    fun `deleting the newest left row leaves right unchanged`() = runTest {
        dao.insert(LensChange(changedAt = 1_000, eye = Eye.RIGHT))
        dao.insert(LensChange(changedAt = 2_000, eye = Eye.LEFT))

        repo.delete(dao.latest(Eye.LEFT)!!)

        assertNull(dao.latest(Eye.LEFT))
        assertEquals(1_000L, dao.latest(Eye.RIGHT)?.changedAt)
    }

    // --- Misclick guard ---

    @Test
    fun `second tap within a minute is ignored`() = runTest {
        assertTrue(repo.logChange(Eye.LEFT, 100_000))
        assertFalse(repo.logChange(Eye.LEFT, 159_000))
        assertEquals(listOf(100_000L), savedTimes())
    }

    @Test
    fun `second tap after a minute is saved`() = runTest {
        assertTrue(repo.logChange(Eye.LEFT, 100_000))
        assertTrue(repo.logChange(Eye.LEFT, 160_000))
        assertEquals(listOf(160_000L, 100_000L), savedTimes())
    }

    @Test
    fun `guard is per eye`() = runTest {
        assertTrue(repo.logChange(Eye.RIGHT, 100_000))
        assertTrue(repo.logChange(Eye.LEFT, 110_000))
        assertFalse(repo.logChange(Eye.LEFT, 169_000))
        assertEquals(listOf(110_000L, 100_000L), savedTimes())
    }

    // --- Widget refresh ---

    @Test
    fun `widget refreshes after insert and delete but not after an ignored tap`() = runTest {
        repo.logChange(Eye.LEFT, 100_000)
        assertEquals(1, refreshes)

        repo.logChange(Eye.LEFT, 101_000)
        assertEquals(1, refreshes)

        repo.delete(dao.latest(Eye.LEFT)!!)
        assertEquals(2, refreshes)
    }
}
