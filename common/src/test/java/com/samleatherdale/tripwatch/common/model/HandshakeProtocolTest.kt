package com.samleatherdale.tripwatch.common.model

import com.samleatherdale.tripwatch.common.model.mocks.mockPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HandshakeProtocolTest {
    @Test
    fun checkHandshakeCompatibility_missingProtocolVersion_returnsWatchOutOfDate() {
        val legacyPayload = mockPayload.copy(
            protocolVersion = null,
            minPhoneProtocolVersion = null,
            wearVersionCode = null,
            wearVersionName = null,
        )

        val result = checkHandshakeCompatibility(
            payload = legacyPayload,
            phoneProtocolVersion = 2,
            minWearProtocolVersion = 2,
        )

        assertEquals(
            HandshakeCompatibility.Incompatible.WatchOutOfDate(
                watchProtocolVersion = null,
                watchVersionName = null,
                watchVersionCode = null,
            ),
            result,
        )
    }

    @Test
    fun checkHandshakeCompatibility_olderWatchProtocol_returnsWatchOutOfDate() {
        val payload = mockPayload.copy(
            protocolVersion = 1,
            minPhoneProtocolVersion = 1,
            wearVersionCode = 111,
            wearVersionName = "1.30.1",
        )

        val result = checkHandshakeCompatibility(
            payload = payload,
            phoneProtocolVersion = 2,
            minWearProtocolVersion = 2,
        )

        assertEquals(
            HandshakeCompatibility.Incompatible.WatchOutOfDate(
                watchProtocolVersion = 1,
                watchVersionName = "1.30.1",
                watchVersionCode = 111,
            ),
            result,
        )
    }

    @Test
    fun checkHandshakeCompatibility_watchRequiresNewerPhone_returnsPhoneOutOfDate() {
        val payload = mockPayload.copy(
            protocolVersion = 3,
            minPhoneProtocolVersion = 3,
            wearVersionCode = 114,
            wearVersionName = "2026.12.1",
        )

        val result = checkHandshakeCompatibility(
            payload = payload,
            phoneProtocolVersion = 2,
            minWearProtocolVersion = 2,
        )

        assertEquals(
            HandshakeCompatibility.Incompatible.PhoneOutOfDate(
                requiredPhoneProtocolVersion = 3,
                watchVersionName = "2026.12.1",
                watchVersionCode = 114,
            ),
            result,
        )
    }

    @Test
    fun checkHandshakeCompatibility_compatibleOrNewerWatch_returnsCompatible() {
        val matching = mockPayload.copy(
            protocolVersion = 2,
            minPhoneProtocolVersion = 2,
            wearVersionCode = 113,
            wearVersionName = "2026.12.0",
        )
        val newerWatchBackwardsCompatible = mockPayload.copy(
            protocolVersion = 3,
            minPhoneProtocolVersion = 2,
            wearVersionCode = 114,
            wearVersionName = "2026.12.1",
        )

        assertEquals(HandshakeCompatibility.Compatible, checkHandshakeCompatibility(matching, 2, 2))
        assertEquals(
            HandshakeCompatibility.Compatible,
            checkHandshakeCompatibility(newerWatchBackwardsCompatible, 2, 2),
        )
    }

    @Test
    fun isWatchVersionLikelyBehind_handlesThousandOffsetAndEdgeCases() {
        assertFalse(isWatchVersionLikelyBehind(phoneVersionCode = 1113, wearVersionCode = null))
        assertFalse(isWatchVersionLikelyBehind(phoneVersionCode = 1113, wearVersionCode = 113))
        assertFalse(isWatchVersionLikelyBehind(phoneVersionCode = 1113, wearVersionCode = 114))
        assertTrue(isWatchVersionLikelyBehind(phoneVersionCode = 1113, wearVersionCode = 112))
        assertTrue(isWatchVersionLikelyBehind(phoneVersionCode = 1113, wearVersionCode = 111))
        assertFalse(isWatchVersionLikelyBehind(phoneVersionCode = 1000, wearVersionCode = 0))
        assertTrue(isWatchVersionLikelyBehind(phoneVersionCode = 113, wearVersionCode = 112))
        assertFalse(isWatchVersionLikelyBehind(phoneVersionCode = 1113, wearVersionCode = 1113))
        assertTrue(isWatchVersionLikelyBehind(phoneVersionCode = 1113, wearVersionCode = 1112))
    }
}
