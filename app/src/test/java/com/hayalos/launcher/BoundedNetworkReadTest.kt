package com.hayalos.launcher

import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import org.junit.Assert.*
import org.junit.Test

class BoundedNetworkReadTest {
    private val error = "Yanıt boyutu sınırı aşıldı."

    @Test fun exactByteLimitKeepsUtf8Intact() {
        val input = "Türkçe".toByteArray(Charsets.UTF_8)
        assertArrayEquals(input, BoundedNetworkRead.bytes(ByteArrayInputStream(input), input.size, error))
        assertArrayEquals(byteArrayOf(), BoundedNetworkRead.bytes(ByteArrayInputStream(byteArrayOf()), 8, error))
    }

    @Test fun oversizedUnknownBodyIsRejectedAfterOnlyOneExtraByte() {
        var read = 0
        val input = object : InputStream() {
            override fun read(): Int { read++; return 65 }
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                repeat(len) { b[off + it] = 65.toByte() }
                read += len
                return len
            }
        }
        try {
            BoundedNetworkRead.bytes(input, 17, error)
            fail("Sınırsız yanıt kabul edildi")
        } catch (e: IOException) {
            assertEquals(error, e.message)
        }
        assertEquals(18, read)
    }

    @Test fun declaredOversizeNeverOpensResponseStream() {
        val connection = FakeConnection(101, byteArrayOf(1))
        assertRejected(connection, 100)
        assertFalse(connection.opened)
    }

    @Test fun inaccurateContentLengthCannotBypassLimitAndStreamCloses() {
        val connection = FakeConnection(1, byteArrayOf(1, 2, 3, 4))
        assertRejected(connection, 3)
        assertTrue(connection.opened)
        assertTrue(connection.closed)
    }

    @Test fun unknownLengthExactLimitSucceedsAndStreamCloses() {
        val connection = FakeConnection(-1, byteArrayOf(1, 2, 3))
        assertArrayEquals(byteArrayOf(1, 2, 3), BoundedNetworkRead.body(connection, 3, error))
        assertTrue(connection.closed)
    }

    @Test fun zeroLengthReadsStillMakeProgress() {
        val input = object : InputStream() {
            private var offset = 0
            override fun read(b: ByteArray, off: Int, len: Int): Int = 0
            override fun read(): Int = if (offset++ < 3) 42 else -1
        }
        assertArrayEquals(byteArrayOf(42, 42, 42), BoundedNetworkRead.bytes(input, 3, error))
    }

    private fun assertRejected(connection: HttpURLConnection, limit: Int) {
        try {
            BoundedNetworkRead.body(connection, limit, error)
            fail("Büyük yanıt kabul edildi")
        } catch (e: IOException) {
            assertEquals(error, e.message)
        }
    }

    private class FakeConnection(private val length: Long, private val data: ByteArray) :
        HttpURLConnection(URL("https://example.invalid/")) {
        var opened = false
        var closed = false
        override fun getContentLengthLong(): Long = length
        override fun getInputStream(): InputStream {
            opened = true
            return object : ByteArrayInputStream(data) {
                override fun close() { closed = true; super.close() }
            }
        }
        override fun connect() = Unit
        override fun disconnect() = Unit
        override fun usingProxy(): Boolean = false
    }
}
