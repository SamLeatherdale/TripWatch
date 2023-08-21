package com.samleatherdale.tripwatch.common

import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import org.junit.runners.Parameterized.Parameter
import org.junit.runners.Parameterized.Parameters

@RunWith(Parameterized::class)
class ShortNameTest {
    companion object {
        @Parameters
        @JvmStatic
        fun data() = listOf(
            arrayOf(
                "Victoria Street, Kingswood, Kingswood (2747)",
                "Victoria Street, Kingswood (2747)"
            ),
            arrayOf(
                "Kingswood, Kingswood Station, Victoria Station, Victoria",
                "Kingswood Station, Victoria Station"
            ),
            arrayOf(
                "Kingswood Station, Kingswood, Victoria Station, Victoria",
                "Kingswood Station, Victoria Station"
            )
        )
    }

    @Parameter(0)
    lateinit var name: String

    @Parameter(1)
    lateinit var shortName: String

    @Test
    fun getNameParts() {
        val result = GenericStopFinderLocation.shortName(name)
        assertEquals(shortName, result)
    }
}