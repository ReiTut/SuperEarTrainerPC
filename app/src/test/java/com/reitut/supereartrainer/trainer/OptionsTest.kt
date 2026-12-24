package com.reitut.supereartrainer.trainer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OptionsTest {
    @Test fun smallWindowsKeepTwoOrThreeColumns() {
        assertEquals(listOf(2, 3, 2, 2, 3, 3), listOf(2, 3, 4, 8, 9, 21).map { optionColumns(it, large = false) })
    }

    /** 21 is the most any level has. Four rows fit under the question, and no button is alone in the last one. */
    @Test fun largeWindowsNeedFourRowsAtMost() {
        for (count in 2..21) {
            val rows = (1..count).chunked(optionColumns(count, large = true))
            assertTrue("$count", rows.size <= 4 && rows[0].size <= 6 && rows.last().size >= 2)
        }
    }
}
