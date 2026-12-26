package com.hayalos.launcher

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.net.InetAddress
import java.net.ServerSocket

@RunWith(AndroidJUnit4::class)
class HayTvSourceConnectionInstrumentationTest {
    @Test fun probesOnlyLoopbackTcpWithoutReadingMediaOrSendingCredentials() = runBlocking {
        ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")).use { listener ->
            listener.soTimeout = 3_000
            val report = probeHayTvSource("http://user:secret@127.0.0.1:${listener.localPort}/media?token=redacted")
            assertTrue(report is SourceProbeResult.Reachable)
            listener.accept().use { peer ->
                peer.soTimeout = 3_000
                // EOF immediately: the checker connects and closes, without any HTTP request.
                assertEquals(-1, peer.getInputStream().read())
            }
        }
        assertEquals(SourceProbeResult.NotApplicable, probeHayTvSource("content://fixture/list"))
    }
}
