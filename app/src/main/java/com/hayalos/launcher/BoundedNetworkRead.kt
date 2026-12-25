package com.hayalos.launcher

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection

/**
 * Reads catalogue/metadata responses with an actual byte ceiling. Content-Length
 * is only an early rejection hint: chunked, compressed and misreported bodies
 * still have to obey the limit as they are consumed.
 */
internal object BoundedNetworkRead {
    fun body(connection: HttpURLConnection, maxBytes: Int, tooLarge: String): ByteArray {
        require(maxBytes > 0)
        val declared = connection.contentLengthLong
        if (declared > maxBytes.toLong()) throw IOException(tooLarge)
        return connection.inputStream.use { bytes(it, maxBytes, tooLarge) }
    }

    /** The caller owns and closes the stream. At most maxBytes + one byte is read. */
    fun bytes(input: InputStream, maxBytes: Int, tooLarge: String): ByteArray {
        require(maxBytes > 0)
        val buffer = ByteArray(minOf(16 * 1024, maxBytes))
        val out = ByteArrayOutputStream(buffer.size)
        var total = 0
        while (true) {
            val wanted = minOf(buffer.size.toLong(), maxBytes.toLong() - total + 1).toInt()
            val count = input.read(buffer, 0, wanted)
            if (count < 0) break
            // A defensive fallback for a stream that does not make progress.
            if (count == 0) {
                val single = input.read()
                if (single < 0) break
                if (total == maxBytes) throw IOException(tooLarge)
                out.write(single)
                total++
            } else {
                if (count > maxBytes - total) throw IOException(tooLarge)
                out.write(buffer, 0, count)
                total += count
            }
        }
        return out.toByteArray()
    }
}
