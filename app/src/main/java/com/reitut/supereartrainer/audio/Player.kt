package com.reitut.supereartrainer.audio

import com.reitut.supereartrainer.exercises.Note
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.FloatControl
import javax.sound.sampled.SourceDataLine
import kotlin.concurrent.thread
import kotlin.math.log10

/** Half the bar sounds about half as loud. A plain multiplication would change little until near the end of the bar. */
internal fun decibels(volume: Float) = (40 * log10(volume)).coerceIn(-80f, 0f)

class Player {
    private val samples = ConcurrentHashMap<String, ShortArray>()
    private var line: SourceDataLine? = null

    fun prepare(notes: List<Note>, instrument: Instrument) = render(notes) { midi ->
        samples.getOrPut("${instrument.folder}/$midi.wav") {
            decodeWav(javaClass.getResourceAsStream("/${instrument.folder}/$midi.wav")!!.use { it.readBytes() })
        }
    }

    /**
     * Opens the sound device each time, so a headset plugged in later is used.
     * Not a Clip: closing one in its last half second takes two seconds, which would delay the next sound.
     */
    @Synchronized
    fun play(pcm: ShortArray, volume: Float) {
        stop()
        val bytes = ByteBuffer.allocate(pcm.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        bytes.asShortBuffer().put(pcm)
        line = AudioSystem.getSourceDataLine(AudioFormat(SAMPLE_RATE.toFloat(), 16, 1, true, false)).apply {
            open()
            loudness(volume)
            start()
            thread(isDaemon = true) { write(bytes.array(), 0, bytes.capacity()); drain(); close() }
        }
    }

    /** Also changes a sound that is already playing. */
    @Synchronized
    fun setVolume(volume: Float) { line?.loudness(volume) }

    private fun SourceDataLine.loudness(volume: Float) { (getControl(FloatControl.Type.MASTER_GAIN) as FloatControl).value = decibels(volume) }

    @Synchronized
    fun stop() {
        line?.close()
        line = null
    }
}
