package com.example.data

import android.content.Context
import android.net.Uri
import com.example.domain.PulsoData
import com.example.domain.PulsoEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class LoadResult(
    val data: PulsoData,
    val hadStorageError: Boolean = false,
    val recoveredFromBackup: Boolean = false,
)

class PulsoRepository(private val context: Context) {
    private val saveMutex = Mutex()

    private val dataFile: File
        get() = File(context.filesDir, FILE_NAME)

    private val backupFile: File
        get() = File(context.filesDir, BACKUP_FILE_NAME)

    private val tempFile: File
        get() = File(context.filesDir, "$FILE_NAME.tmp")

    private val backupTempFile: File
        get() = File(context.filesDir, "$BACKUP_FILE_NAME.tmp")

    private val corruptFile: File
        get() = File(context.filesDir, "$FILE_NAME.corrupt")

    suspend fun load(): LoadResult = saveMutex.withLock {
        withContext(Dispatchers.IO) {
            val file = dataFile
            val backup = backupFile
            if (!file.exists() && !backup.exists()) {
                val initial = PulsoEngine.createInitialData()
                saveInternal(initial)
                return@withContext LoadResult(initial, hadStorageError = false, recoveredFromBackup = false)
            }

            if (file.exists()) {
                try {
                    val raw = file.readText(Charsets.UTF_8)
                    val validated = PulsoJsonCodec.parseAndValidate(raw)
                    return@withContext LoadResult(validated, hadStorageError = false, recoveredFromBackup = false)
                } catch (_: Exception) {
                    // Preserve unreadable primary file before attempting recovery so data is never silently lost.
                    runCatching {
                        file.copyTo(corruptFile, overwrite = true)
                    }
                }
            }

            if (backup.exists()) {
                try {
                    val rawBackup = backup.readText(Charsets.UTF_8)
                    val recovered = PulsoJsonCodec.parseAndValidate(rawBackup)
                    runCatching {
                        val jsonBytes = PulsoJsonCodec.serialize(recovered).toByteArray(Charsets.UTF_8)
                        writeAtomicBytes(file, tempFile, jsonBytes)
                    }
                    return@withContext LoadResult(recovered, hadStorageError = false, recoveredFromBackup = true)
                } catch (_: Exception) {
                    // Fall through to storage error state below.
                }
            }

            // Remove corrupted primary (already copied to .corrupt) so future saves don't rotate corrupt bytes into .bak.
            if (file.exists()) {
                runCatching { file.delete() }
            }
            LoadResult(PulsoEngine.createInitialData(), hadStorageError = true, recoveredFromBackup = false)
        }
    }

    suspend fun save(data: PulsoData): Boolean = saveMutex.withLock {
        withContext(Dispatchers.IO) {
            saveInternal(data)
        }
    }

    private fun saveInternal(data: PulsoData): Boolean = try {
        val jsonBytes = PulsoJsonCodec.serialize(data).toByteArray(Charsets.UTF_8)
        val primary = dataFile
        if (primary.exists() && primary.length() > 0L) {
            runCatching {
                val previousBytes = primary.readBytes()
                writeAtomicBytes(backupFile, backupTempFile, previousBytes)
            }
        }
        writeAtomicBytes(primary, tempFile, jsonBytes)
        true
    } catch (_: Exception) {
        false
    }

    private fun writeAtomicBytes(target: File, tmp: File, bytes: ByteArray) {
        FileOutputStream(tmp).use { fos ->
            fos.write(bytes)
            fos.flush()
            runCatching { fos.fd.sync() }
        }
        if (!tmp.renameTo(target)) {
            FileOutputStream(target).use { fos ->
                fos.write(bytes)
                fos.flush()
                runCatching { fos.fd.sync() }
            }
            tmp.delete()
        }
    }

    suspend fun exportToUri(uri: Uri, data: PulsoData): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = PulsoJsonCodec.serialize(data)
            val output = context.contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("No se pudo abrir el archivo de destino.")
            output.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
                stream.flush()
            }
        }
    }

    suspend fun importFromUri(uri: Uri): Result<PulsoData> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado.")
            val bytes = input.use { stream ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(CHUNK_SIZE)
                var totalRead = 0
                while (true) {
                    val read = stream.read(buffer)
                    if (read == -1) break
                    totalRead += read
                    if (totalRead > MAX_IMPORT_BYTES) {
                        throw IllegalArgumentException("El archivo es demasiado grande (máximo 10 MB).")
                    }
                    out.write(buffer, 0, read)
                }
                out.toByteArray()
            }
            val text = bytes.toString(Charsets.UTF_8)
            PulsoJsonCodec.parseAndValidate(text)
        }
    }

    companion object {
        const val FILE_NAME = "pulso_personal_v2.json"
        const val BACKUP_FILE_NAME = "pulso_personal_v2.bak"
        private const val CHUNK_SIZE = 8192
        private const val MAX_IMPORT_BYTES = 10 * 1024 * 1024
    }
}
