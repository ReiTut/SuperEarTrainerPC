package com.reitut.supereartrainer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.reitut.supereartrainer.audio.Player
import com.reitut.supereartrainer.audio.SAMPLE_RATE
import com.reitut.supereartrainer.data.AppData
import com.reitut.supereartrainer.data.Store
import com.reitut.supereartrainer.data.decode
import com.reitut.supereartrainer.data.encode
import com.reitut.supereartrainer.exercises.Mode
import com.reitut.supereartrainer.exercises.Note
import com.reitut.supereartrainer.exercises.Question
import com.reitut.supereartrainer.exercises.newQuestion
import com.reitut.supereartrainer.updates.UpdateState
import com.reitut.supereartrainer.updates.Updater
import java.io.File
import java.io.IOException
import javax.sound.sampled.LineUnavailableException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** The question on screen and what the user entered so far. */
data class Session(val mode: Mode, val question: Question, val picked: List<String> = emptyList(), val checked: Boolean = false) {
    val correct get() = picked == question.answer
    val complete get() = picked.size == question.answer.size
}

class AppViewModel(folder: File) {
    private val scope = MainScope()
    private val store = Store(File(folder, "data.json"))
    private val saving = Mutex()
    private val player = Player()
    /** One at a time and in order. Opening the sound device can take over a second, and the window must not wait for it. */
    private val sound = Dispatchers.IO.limitedParallelism(1)
    private var playing: Job? = null
    val updater = Updater()

    var data by mutableStateOf(store.load()); private set
    var session by mutableStateOf<Session?>(null); private set
    var showSettings by mutableStateOf(false)
    var offerLevelUp by mutableStateOf(false); private set
    /** One-off message for the user, shown as a snackbar. */
    var message by mutableStateOf<String?>(null)
    /** A backup that was read and waits for confirmation. */
    var pendingImport by mutableStateOf<AppData?>(null)

    init {
        if (data.autoUpdate) checkForUpdate()
    }

    fun checkForUpdate() { scope.launch { updater.check() } }

    fun installUpdate(ready: UpdateState.Ready) { scope.launch { updater.install(ready) } }

    fun change(new: AppData) {
        data = new
        scope.launch {
            // The newest state wins, whatever order the saves run in.
            try { saving.withLock { withContext(Dispatchers.IO) { store.save(data) } } } catch (e: IOException) {
                e.printStackTrace()
                message = "Your progress could not be saved. Check the free storage."
            }
        }
    }

    fun open(mode: Mode) = ask(mode)

    fun close() {
        stopSound()
        session = null
        offerLevelUp = false
    }

    private fun ask(mode: Mode) {
        val question = newQuestion(mode, data.of(mode).level, session?.takeIf { it.mode == mode }?.question)
        session = Session(mode, question)
        replay()
    }

    fun next() { session?.let { ask(it.mode) } }

    fun replay() { session?.let { play(it.question.notes) } }

    /** Leaves out what comes before [from], in seconds. */
    private fun play(notes: List<Note>, from: Double = 0.0) {
        playing?.cancel()
        playing = scope.launch {
            val pcm = withContext(Dispatchers.Default) { player.prepare(notes, data.instrument).let { it.copyOfRange((from * SAMPLE_RATE).toInt(), it.size) } }
            try { withContext(sound) { player.play(pcm, data.volume) } } catch (_: LineUnavailableException) { message = NO_SOUND } catch (_: IllegalArgumentException) { message = NO_SOUND }
        }
    }

    /** Heard at once, but not saved: the bar calls [change] when it is let go, so a drag does not write the file at every step. */
    fun setVolume(volume: Float) {
        data = data.copy(volume = volume)
        scope.launch(sound) { player.setVolume(volume) }
    }

    fun stopSound() {
        playing?.cancel()
        scope.launch(sound) { player.stop() }
    }

    fun pick(option: String) {
        val s = session ?: return
        if (s.checked || s.complete) return
        session = s.copy(picked = s.picked + option)
        s.question.sounds.getOrNull(s.question.options.indexOf(option))?.let {
            // Mixed after its question, because alone it would be about twice as loud as the notes to compare it with.
            val end = s.question.notes.maxOf { note -> note.start + note.length } + 0.1
            play(s.question.notes + Note(it, end, 1.8), from = end)
        }
        if (s.question.answer.size == 1) check()
    }

    fun undo() { session?.let { if (!it.checked) session = it.copy(picked = it.picked.dropLast(1)) } }

    fun check() {
        val s = session ?: return
        if (s.checked || !s.complete) return
        session = s.copy(checked = true)
        val progress = data.of(s.mode).answered(s.correct)
        change(data.copy(progress = data.progress + (s.mode to progress)))
        offerLevelUp = progress.earnedLevelUp
    }

    fun answerLevelUp(accepted: Boolean) {
        offerLevelUp = false
        val mode = session?.mode ?: return
        if (accepted) setLevel(mode, data.of(mode).level + 1)
    }

    fun setLevel(mode: Mode, level: Int) {
        if (level != data.of(mode).level) change(data.copy(progress = data.progress + (mode to data.of(mode).atLevel(level))))
        if (session?.mode == mode) ask(mode)
    }

    fun export(target: File) {
        scope.launch {
            message = try {
                withContext(Dispatchers.IO) { target.writeText(encode(data)) }
                "Backup saved."
            } catch (_: IOException) { "The backup could not be saved." }
        }
    }

    fun readBackup(source: File) {
        scope.launch {
            try {
                pendingImport = withContext(Dispatchers.IO) {
                    require(source.length() <= MAX_BACKUP) { "This file is not a Super Ear Trainer backup." }
                    decode(source.readText())
                }
            } catch (_: IOException) { message = "The file could not be read." } catch (e: IllegalArgumentException) { message = e.message }
        }
    }

    fun confirmImport() {
        // The volume suits this PC's speakers, and a phone's backup has none: importing one would jump to full volume.
        pendingImport?.let { change(it.copy(volume = data.volume)); message = "Backup restored." }
        pendingImport = null
    }

    private companion object {
        const val MAX_BACKUP = 1_000_000
        const val NO_SOUND = "The sound could not be played. Check your speakers or headphones."
    }
}
