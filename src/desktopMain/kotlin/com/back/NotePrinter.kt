package com.back

import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.print.Printable
import java.awt.print.PrinterJob

fun printNote(content: String, title: String) {
    val job = PrinterJob.getPrinterJob()
    job.jobName = title.ifEmpty { "메모" }
    val lines = wrapLines(content)

    job.setPrintable { graphics, pageFormat, pageIndex ->
        val g2d = graphics as Graphics2D
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        val font = Font("SansSerif", Font.PLAIN, 12)
        g2d.font = font
        val fm = g2d.fontMetrics
        val lineH = fm.height + 2
        val linesPerPage = (pageFormat.imageableHeight / lineH).toInt().coerceAtLeast(1)
        val totalPages = ((lines.size + linesPerPage - 1) / linesPerPage).coerceAtLeast(1)
        if (pageIndex >= totalPages) return@setPrintable Printable.NO_SUCH_PAGE
        g2d.translate(pageFormat.imageableX.toInt(), pageFormat.imageableY.toInt())
        val start = pageIndex * linesPerPage
        val end = minOf(start + linesPerPage, lines.size)
        for (i in start until end) {
            g2d.drawString(lines[i], 0, (i - start) * lineH + fm.ascent)
        }
        Printable.PAGE_EXISTS
    }

    if (job.printDialog()) job.print()
}

private fun wrapLines(text: String, maxChars: Int = 90): List<String> = buildList {
    text.lines().forEach { line ->
        if (line.length <= maxChars) { add(line); return@forEach }
        var rem = line
        while (rem.length > maxChars) {
            val bp = rem.lastIndexOf(' ', maxChars).takeIf { it > 0 } ?: maxChars
            add(rem.substring(0, bp))
            rem = rem.substring(bp).trimStart()
        }
        if (rem.isNotEmpty()) add(rem)
    }
}
