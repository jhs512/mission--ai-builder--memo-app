package com.back

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.DataLine
import javax.sound.sampled.TargetDataLine

class AudioRecorder {
    private val format = AudioFormat(44100f, 16, 1, true, true)
    private var line: TargetDataLine? = null
    private var rawBuffer = ByteArrayOutputStream()
    private var captureThread: Thread? = null

    val isActive: Boolean get() = line != null

    fun start(): Boolean {
        val info = DataLine.Info(TargetDataLine::class.java, format)
        if (!AudioSystem.isLineSupported(info)) return false
        val l = (AudioSystem.getLine(info) as TargetDataLine).apply {
            open(format); start()
        }
        line = l
        rawBuffer = ByteArrayOutputStream()
        captureThread = Thread {
            val chunk = ByteArray(4096)
            while (l.isOpen) {
                val n = l.read(chunk, 0, chunk.size)
                if (n > 0) rawBuffer.write(chunk, 0, n)
            }
        }.also { it.isDaemon = true; it.start() }
        return true
    }

    // Returns the saved filename, or "" on failure.
    fun stop(): String {
        val l = line ?: return ""
        l.stop(); l.close()
        line = null
        captureThread?.join(2000)
        captureThread = null

        val raw = rawBuffer.toByteArray()
        if (raw.isEmpty()) return ""

        val dir = File(
            System.getProperty("user.home"),
            "Library/Application Support/Memo/attachments",
        ).also { it.mkdirs() }

        val ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))
        val filename = "rec_$ts.wav"
        val file = File(dir, filename)

        AudioSystem.write(
            AudioInputStream(
                ByteArrayInputStream(raw),
                format,
                (raw.size / format.frameSize).toLong(),
            ),
            javax.sound.sampled.AudioFileFormat.Type.WAVE,
            file,
        )
        return filename
    }
}
