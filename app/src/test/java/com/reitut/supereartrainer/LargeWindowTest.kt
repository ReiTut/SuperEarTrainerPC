package com.reitut.supereartrainer

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LargeWindowTest {
    @Test fun onlyRoomToSpareMakesThingsBigger() {
        assertEquals(1f, windowScale(480.dp, 560.dp), 0f)
        assertEquals(1f, windowScale(984.dp, 2000.dp), 0f)
        assertEquals(1.18f, windowScale(1920.dp, 1001.dp), 0.01f)
        assertEquals(1.6f, windowScale(2560.dp, 1361.dp), 0.01f)
        assertEquals(1.6f, windowScale(3440.dp, 1361.dp), 0.01f)
    }

    /** Rounding must not switch the layout back in a window whose content was made bigger. */
    @Test fun everyBiggerWindowGetsTheFullWidthLayout() {
        for (width in 1200..4000 step 7) for (height in 850..2200 step 7) {
            val scale = windowScale(width.dp, height.dp)
            assertTrue("$width x $height", isLarge(width.dp / scale, height.dp / scale))
        }
        assertFalse(isLarge(984.dp, 681.dp))
        assertFalse(isLarge(1900.dp, 700.dp))
    }
}
