package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.PulsoRepository
import com.example.domain.PulsoEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PulsoRepositoryTest {

    private lateinit var context: Context
    private lateinit var repository: PulsoRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        File(context.filesDir, PulsoRepository.FILE_NAME).delete()
        File(context.filesDir, PulsoRepository.BACKUP_FILE_NAME).delete()
        File(context.filesDir, "${PulsoRepository.FILE_NAME}.tmp").delete()
        File(context.filesDir, "${PulsoRepository.BACKUP_FILE_NAME}.tmp").delete()
        File(context.filesDir, "${PulsoRepository.FILE_NAME}.corrupt").delete()
        repository = PulsoRepository(context)
    }

    @Test
    fun saveRotatesRollingBackupAndRecoversWhenPrimaryIsCorrupted() = runTest {
        val initial = PulsoEngine.createInitialData("2026-10-18")
        val water = initial.habits.first { it.id == "water" }
        val firstSaved = PulsoEngine.toggleCheck(initial, water, 2026, 9, 18)
        val secondSaved = PulsoEngine.toggleCheck(firstSaved, water, 2026, 9, 19)

        assertTrue(repository.save(firstSaved))
        assertTrue(repository.save(secondSaved))

        val primaryFile = File(context.filesDir, PulsoRepository.FILE_NAME)
        val backupFile = File(context.filesDir, PulsoRepository.BACKUP_FILE_NAME)
        assertTrue(primaryFile.exists())
        assertTrue(backupFile.exists())

        // Corrupt the primary file to simulate a sudden crash / bad disk write
        primaryFile.writeText("{corrupted_json", Charsets.UTF_8)

        val recovered = repository.load()
        assertFalse(recovered.hadStorageError)
        assertTrue(recovered.recoveredFromBackup)
        assertEquals(firstSaved, recovered.data)

        // Corrupt bytes were preserved instead of silently discarded
        val corruptCopy = File(context.filesDir, "${PulsoRepository.FILE_NAME}.corrupt")
        assertTrue(corruptCopy.exists())
        assertEquals("{corrupted_json", corruptCopy.readText(Charsets.UTF_8))

        // Primary file was healed from backup so next load succeeds normally
        val healed = repository.load()
        assertFalse(healed.hadStorageError)
        assertFalse(healed.recoveredFromBackup)
        assertEquals(firstSaved, healed.data)
    }

    @Test
    fun corruptPrimaryWithoutValidBackupReportsStorageErrorWithoutPoisoningFutureBackup() = runTest {
        val primaryFile = File(context.filesDir, PulsoRepository.FILE_NAME)
        primaryFile.writeText("not-valid-json", Charsets.UTF_8)

        val result = repository.load()
        assertTrue(result.hadStorageError)
        assertFalse(result.recoveredFromBackup)
        assertTrue(File(context.filesDir, "${PulsoRepository.FILE_NAME}.corrupt").exists())
        assertFalse(primaryFile.exists())
    }
}
