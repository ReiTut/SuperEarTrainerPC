package com.reitut.supereartrainer.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerTest {
    @Test fun volumeBarInDecibels() {
        assertEquals(0f, decibels(1f), 0f) // full volume leaves the sound as it is
        assertEquals(-12f, decibels(0.5f), 0.1f)
        assertEquals(-80f, decibels(0f), 0f) // silent, not minus infinity, which Java Sound refuses
    }
}
