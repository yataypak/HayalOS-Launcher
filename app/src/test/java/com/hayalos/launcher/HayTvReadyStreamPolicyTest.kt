package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayTvReadyStreamPolicyTest {
    @Test fun catalogueRejectsMalformedPrivateAndSessionLinks() {
        val good = "https://radio.example.com/live.m3u8"
        assertEquals(listOf(good), HayTvReadyStreamPolicy.clean(listOf(
            good, good, "file:///etc/passwd", "http://127.0.0.1/live",
            "https://server.internal/live", "https://user:pass@radio.example.com/live",
            "https://radio.example.com/live?token=abc", "https://radio.example.com/live?sid=abc",
            "https://radio.example.com/live?listenerid=abc", "https://radio.example.com/live bad",
            "https://radio.example.com/live?%74oken=x", "https://radio.example.com/live?%20token%20=x",
            "https://radio.example.com:0/live", "https://radio.example.com:65536/live")))
        assertTrue(HayTvReadyStreamPolicy.isUsableUrl("https://radio.example.com/live?label=a%26token%3Db"))
    }
    @Test fun recentFailureDefersEvenPreviouslySuccessfulUrlWithoutRemovingIt() {
        val first = "https://one.example.com/live.m3u8"
        val second = "https://two.example.com/live.m3u8"
        val urls = listOf(first, second)
        val now = 1_000_000_000L
        val success = HayTvReadyStreamPolicy.successRecord(first, now)
        val failed = HayTvReadyStreamPolicy.failureRecord(first, now)
        assertEquals(listOf(second, first), HayTvReadyStreamPolicy.order(urls, success, now, failed))
        assertEquals(urls, HayTvReadyStreamPolicy.order(urls, success, now + HayTvReadyStreamPolicy.FAILURE_TTL_MS + 1, failed))
        assertEquals(listOf(first), HayTvReadyStreamPolicy.order(listOf(first), success, now, failed))
        assertFalse(failed.contains(first))
    }
    @Test fun onlyRecentSuccessfulExistingLinkGetsPriority() {
        val first = "https://one.example.com/live.m3u8"
        val second = "https://two.example.com/live.m3u8"
        val urls = listOf(first, second)
        val now = 1_000_000_000L
        val success = HayTvReadyStreamPolicy.successRecord(second, now)
        assertEquals(listOf(second, first), HayTvReadyStreamPolicy.order(urls, success, now))
        assertEquals(urls, HayTvReadyStreamPolicy.order(urls, success, now + HayTvReadyStreamPolicy.SUCCESS_TTL_MS + 1))
        assertEquals(urls, HayTvReadyStreamPolicy.order(urls, success, now - 1))
        assertEquals(listOf(first), HayTvReadyStreamPolicy.order(listOf(first), success, now))
        assertFalse(success.contains(second))
    }
}
