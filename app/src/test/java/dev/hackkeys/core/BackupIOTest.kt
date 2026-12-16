package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream

class BackupIOTest {
    @Test fun readsUtf8IncludingTurkishAndEmoji() {
        val text = "ğüşİı 😀"
        assertEquals(text, BackupIO.read(ByteArrayInputStream(text.toByteArray(Charsets.UTF_8))))
    }

    @Test fun acceptsExactByteLimit() {
        assertEquals("12345", BackupIO.read(ByteArrayInputStream("12345".toByteArray()), 5))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOversizedInput() {
        BackupIO.read(ByteArrayInputStream("123456".toByteArray()), 5)
    }

    @Test fun emptyInputIsSafe() {
        assertEquals("", BackupIO.read(ByteArrayInputStream(byteArrayOf())))
    }

    @Test fun writerAndReaderShareByteBudget() {
        val text = "ş😀"
        val bytes = BackupIO.encode(text, 6)
        assertEquals(text, BackupIO.read(ByteArrayInputStream(bytes), 6))
    }

    @Test(expected = IllegalArgumentException::class)
    fun oversizedExportIsRejectedBeforeWriting() {
        BackupIO.encode("ş😀", 5)
    }

    @Test(expected = java.nio.charset.CharacterCodingException::class)
    fun malformedUtf8IsNotSilentlyReplaced() {
        BackupIO.read(ByteArrayInputStream(byteArrayOf(0xC3.toByte(), 0x28)))
    }
}
