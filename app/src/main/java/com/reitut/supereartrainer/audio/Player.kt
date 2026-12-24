package com.reitut.supereartrainer.audio

import com.reitut.supereartrainer.exercises.Note
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

class Player {
    private val samples = ConcurrentHashMap<String, ShortArray>()
    private var clip: Clip? = null

    fun prepare(notes: List<Note>, instrument: Instrument) = render(notes) { midi ->
        samples.getOrPut("${instrument.folder}/$midi.wav") {
            decodeWav(javaClass.getResourceAsStream("/${instrument.folder}/$midi.wav")!!.use { it.readBytes() })
        }
    }

    /** Opens the sound device each time, so a headset plugged in later is used. */
    @Synchronized
    fun play(pcm: ShortArray) {
        stop()
        val bytes = ByteBuffer.allocate(pcm.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        bytes.asShortBuffer().put(pcm)
        clip = AudioSystem.getClip().apply {
            open(AudioFormat(SAMPLE_RATE.toFloat(), 16, 1, true, false), bytes.array(), 0, bytes.capacity())
            start()
        }
    }

    @Synchronized
    fun stop() {
        clip?.close()
        clip = null
    }
}
