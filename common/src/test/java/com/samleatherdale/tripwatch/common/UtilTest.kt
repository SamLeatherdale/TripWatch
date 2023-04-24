package com.samleatherdale.tripwatch.common

import com.samleatherdale.tripwatch.common.util.getNameParts
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import org.junit.runners.Parameterized.Parameter
import org.junit.runners.Parameterized.Parameters

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(Parameterized::class)
class UtilTest {
    companion object {
        @Parameters
        @JvmStatic
        fun data() = listOf(
            arrayOf("Doonside Station, Platform 1", "Doonside Station", "", "Platform 1"),
            arrayOf("Wynyard Station, Platform 1", "Wynyard Station", "", "Platform 1"),
            arrayOf("M2 Motorway, Oakes Rd", "M2 Motorway", "Oakes Rd", ""),
            arrayOf("Wynyard Station, York St, Stand J", "Wynyard Station", "York St", "Stand J"),
            arrayOf("Circular Quay, Wharf 4, Side B", "Circular Quay", "", "Wharf 4, Side B"),
        )
    }

    @Parameter(0)
    lateinit var name: String

    @Parameter(1)
    lateinit var station: String

    @Parameter(2)
    lateinit var stationDetail: String

    @Parameter(3)
    lateinit var platform: String

    @Test
    fun getNameParts() {
        val result = getNameParts(name)
        assertEquals(station, result.station)
        assertEquals(stationDetail, result.stationDetail)
        assertEquals(platform, result.platformFull)
    }
}