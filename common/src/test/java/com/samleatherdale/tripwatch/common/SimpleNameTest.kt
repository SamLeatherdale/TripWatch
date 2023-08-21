package com.samleatherdale.tripwatch.common

import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import org.junit.runners.Parameterized.Parameter
import org.junit.runners.Parameterized.Parameters

@RunWith(Parameterized::class)
class SimpleNameTest {
    companion object {
        @Parameters
        @JvmStatic
        fun data() = listOf(
            arrayOf(
                "Simple Name",
                "Simple Name"
            ),
            arrayOf(
                "Kingswood Station, Kingswood (2747)",
                "Kingswood Station, Kingswood (2747)",
            ),
            arrayOf(
                "Victoria Street, Kingswood, Kingswood (2747)",
                "Victoria Street, Kingswood (2747)"
            ),
            arrayOf(
                "Some Road, Kingswood Station, Kingswood",
                "Some Road, Kingswood Station"
            ),
            arrayOf(
                "Some Road opp Suburb Station, Suburb, Suburb",
                "Some Road opp Suburb Station, Suburb"
            ),
            arrayOf(
                "Strathfield Bus Interchange, Strathfield, Strathfield",
                "Strathfield Bus Interchange, Strathfield"
            ),
        )
    }

    @Parameter(0)
    lateinit var name: String

    @Parameter(1)
    lateinit var simpleName: String

    @Test
    fun getNameParts() {
        val result = GenericStopFinderLocation.simplifiedName(name)
        assertEquals(simpleName, result)
    }
}