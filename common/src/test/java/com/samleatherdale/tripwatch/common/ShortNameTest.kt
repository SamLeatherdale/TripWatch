package com.samleatherdale.tripwatch.common

import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.util.formatStationName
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
            arrayOf("Simple Name", "Simple Name", "Simple Name"),
            arrayOf(
                "Kingswood Station, Kingswood (2747)",
                "Kingswood Station, Kingswood (2747)",
                "Kingswood, Kingswood (2747)",
            ),
            arrayOf(
                "Victoria Street, Kingswood, Kingswood (2747)",
                "Victoria Street, Kingswood (2747)",
                "Victoria Street, Kingswood (2747)",
            ),
            arrayOf(
                "Some Road, Kingswood Station, Kingswood",
                "Some Road, Kingswood Station",
                "Some Road, Kingswood",
            ),
            arrayOf(
                "Some Road opp Suburb Station, Suburb, Suburb",
                "Some Road opp Suburb Station",
                "Some Road opp Suburb Station"
            ),
            arrayOf(
                "Strathfield Bus Interchange, Strathfield, Strathfield",
                "Strathfield Bus Interchange",
                "Strathfield"
            ),
            arrayOf(
                "Strathfield Station, Platform 6",
                "Strathfield Station, Platform 6",
                "Strathfield"
            ),
            arrayOf(
                "Wynyard Station, Wynyard, Sydney",
                "Wynyard Station, Sydney",
                "Wynyard"
            ),
            arrayOf(
                "Redfern Station, Platform 5, Eveleigh",
                "Redfern Station, Platform 5, Eveleigh",
                "Redfern, Eveleigh"
            )
        )
    }

    @Parameter(0)
    lateinit var name: String

    @Parameter(1)
    lateinit var shortName: String

    @Parameter(2)
    lateinit var cleanName: String

    @Test
    fun getShortName() {
        val result = GenericStopFinderLocation.shortName(name)
        assertEquals(shortName, result)
    }

    @Test
    fun getCleanedName() {
        val result = formatStationName(name, true)
        assertEquals(cleanName, result)
    }
}