package dev.hackkeys.core

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

/** Bounded import compatible with Android 8 (InputStream.readNBytes is newer). */
object BackupIO {
    const val MAX_BYTES = 2_000_000

    /** The writer and reader deliberately share the same byte budget. */
    fun encode(text: String, limit: Int = MAX_BYTES): ByteArray {
        require(limit > 0)
        val bytes = text.toByteArray(Charsets.UTF_8)
        require(bytes.size <= limit) { "Backup too large" }
        return bytes
    }

    fun read(input: InputStream, limit: Int = MAX_BYTES): String = decodeText(readBytes(input, limit))

    fun readBytes(input: InputStream, limit: Int = MAX_BYTES): ByteArray {
        require(limit > 0)
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer, 0, minOf(buffer.size, limit - output.size() + 1))
            if (count < 0) break
            require(count <= limit - output.size()) { "Backup too large" }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    fun decodeText(bytes: ByteArray): String = Charsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT)
        .decode(ByteBuffer.wrap(bytes)).toString()
}
