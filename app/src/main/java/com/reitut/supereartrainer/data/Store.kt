package com.reitut.supereartrainer.data

import com.reitut.supereartrainer.exercises.LEVELS
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val APP_MARK = "SuperEarTrainer"
private const val DATA_VERSION = 1
private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

fun encode(data: AppData): String = json.encodeToString(data.copy(app = APP_MARK, version = DATA_VERSION))

/** Reads saved or imported data. Throws [IllegalArgumentException] with a message for the user. */
fun decode(text: String): AppData {
    val data = try { json.decodeFromString<AppData>(text) } catch (e: IllegalArgumentException) {
        throw IllegalArgumentException("This file is not a Super Ear Trainer backup.", e)
    }
    require(data.app == APP_MARK) { "This file is not a Super Ear Trainer backup." }
    require(data.version <= DATA_VERSION) { "This backup comes from a newer version. Update the app first." }
    require(data.volume in 0f..1f && data.progress.values.all { p ->
        p.level in 1..LEVELS.size && p.streak >= 0 && p.bestStreak >= p.streak &&
            p.byLevel.all { (level, t) -> level in 1..LEVELS.size && t.correct in 0..t.total }
    }) { "This backup is damaged." }
    return data
}

class Store(private val file: File) {
    /** Throws [IOException] when the file exists but cannot be read: starting empty would erase it at the next save. */
    fun load(): AppData = if (!file.exists()) AppData() else try {
        decode(file.readText())
    } catch (_: IllegalArgumentException) {
        file.copyTo(File(file.path + ".damaged"), overwrite = true) // keep it: the next save replaces the original
        AppData()
    }

    @Synchronized
    fun save(data: AppData) {
        file.parentFile.mkdirs()
        val new = File(file.path + ".new")
        new.outputStream().use { it.write(encode(data).encodeToByteArray()); it.fd.sync() }
        Files.move(new.toPath(), file.toPath(), ATOMIC_MOVE, REPLACE_EXISTING) // a power cut leaves the old or the new file, never half
    }
}
