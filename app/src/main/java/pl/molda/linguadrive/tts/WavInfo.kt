package pl.molda.linguadrive.tts

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max

/** Odczyt długości pliku WAV z nagłówka (potrzebne do składania karty z fragmentów). */
object WavInfo {

    fun durationMs(file: File): Long = try {
        RandomAccessFile(file, "r").use { raf -> parse(raf) } ?: fallback(file)
    } catch (e: Exception) {
        fallback(file)
    }

    private fun parse(raf: RandomAccessFile): Long? {
        val header = ByteArray(12)
        raf.readFully(header)
        if (String(header, 0, 4, Charsets.US_ASCII) != "RIFF" ||
            String(header, 8, 4, Charsets.US_ASCII) != "WAVE"
        ) return null

        var sampleRate = 0
        var channels = 0
        var bits = 0
        var dataSize = -1L
        val chunk = ByteArray(8)

        while (raf.filePointer + 8 <= raf.length()) {
            raf.readFully(chunk)
            val id = String(chunk, 0, 4, Charsets.US_ASCII)
            val size = ByteBuffer.wrap(chunk, 4, 4).order(ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xFFFFFFFFL
            when (id) {
                "fmt " -> {
                    val fmt = ByteArray(16)
                    raf.readFully(fmt)
                    val bb = ByteBuffer.wrap(fmt).order(ByteOrder.LITTLE_ENDIAN)
                    bb.short                      // format audio
                    channels = bb.short.toInt()
                    sampleRate = bb.int
                    bb.int                        // byte rate
                    bb.short                      // block align
                    bits = bb.short.toInt()
                    raf.seek(raf.filePointer + (size - 16) + (size and 1))
                }
                "data" -> {
                    val remaining = raf.length() - raf.filePointer
                    dataSize = if (size == 0L || size > remaining) remaining else size
                    break
                }
                else -> raf.seek(raf.filePointer + size + (size and 1))
            }
        }
        val bytesPerSecond = sampleRate.toLong() * channels * (bits / 8)
        if (bytesPerSecond <= 0 || dataSize < 0) return null
        return dataSize * 1000 / bytesPerSecond
    }

    /** Założenie: 24 kHz, mono, 16 bit – typowe dla Google TTS. */
    private fun fallback(file: File): Long = max(500L, (file.length() - 44) * 1000 / 48_000)
}
