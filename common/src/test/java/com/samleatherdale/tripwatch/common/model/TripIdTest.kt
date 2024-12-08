package com.samleatherdale.tripwatch.common.model

import junit.framework.TestCase.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import org.junit.runners.Parameterized.Parameter
import org.junit.runners.Parameterized.Parameters

@RunWith(Parameterized::class)
class TripIdTest {
    companion object {
        @Parameters
        @JvmStatic
        fun data() = listOf(
            arrayOf(
                "123J.1171.00000102.124.T.8.0", ParsedTripId(
                    fullTripId = "123J.1171.00000102.124.T.8.0",
                    tripName = "123J",
                    tripNameShared = "123",
                    tripNameSegment = "J",
                    blockId = "1171.00000102.124",
                    setType = SetType.TANGARA,
                    setLetter = "T",
                    countCars = 8
                )
            ),
            arrayOf(
                "ST24.091224.31.X.7.0830", ParsedTripId(
                    fullTripId = "ST24.091224.31.X.7.0830",
                    tripName = "ST24",
                    tripNameShared = "ST2",
                    tripNameSegment = "4",
                    blockId = "091224.31",
                    setType = SetType.XPT,
                    setLetter = "X",
                    countCars = 7
                )
            ),
        )
    }

    @Parameter(0)
    lateinit var tripId: String

    @Parameter(1)
    lateinit var parsed: ParsedTripId

    @Test
    fun testTripId() {
        val parsedTripId = parseTripId(tripId)
        assertEquals(parsed, parsedTripId)
    }
}