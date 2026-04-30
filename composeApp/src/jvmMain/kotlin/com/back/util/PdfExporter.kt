package com.back.util

import com.back.model.Memo
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.font.Standard14Fonts
import java.io.File

object PdfExporter {

    fun export(memo: Memo, outputFile: File) {
        PDDocument().use { doc ->
            val bold = PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD)
            val regular = PDType1Font(Standard14Fonts.FontName.HELVETICA)
            val italic = PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE)

            val margin = 60f
            val pageWidth = PDRectangle.A4.width
            val pageHeight = PDRectangle.A4.height
            val contentWidth = pageWidth - margin * 2

            var page = PDPage(PDRectangle.A4)
            doc.addPage(page)
            var cs = PDPageContentStream(doc, page)
            var y = pageHeight - margin

            fun newPage() {
                cs.close()
                page = PDPage(PDRectangle.A4)
                doc.addPage(page)
                cs = PDPageContentStream(doc, page)
                y = pageHeight - margin
            }

            fun checkSpace(needed: Float) { if (y - needed < margin) newPage() }

            fun writeLine(text: String, font: PDType1Font, size: Float, indent: Float = 0f) {
                checkSpace(size + 4f)
                cs.beginText()
                cs.setFont(font, size)
                cs.newLineAtOffset(margin + indent, y)
                val safe = text.map { c -> if (c.code > 127) '?' else c }.joinToString("")
                try { cs.showText(safe) } catch (_: Exception) {}
                cs.endText()
                y -= (size + 6f)
            }

            fun writeWrapped(text: String, font: PDType1Font, size: Float, indent: Float = 0f) {
                val words = text.split(" ")
                var line = ""
                val maxW = contentWidth - indent
                for (word in words) {
                    val test = if (line.isEmpty()) word else "$line $word"
                    val testWidth = try {
                        font.getStringWidth(test.map { c -> if (c.code > 127) '?' else c }.joinToString("")) / 1000f * size
                    } catch (_: Exception) { maxW }
                    if (testWidth > maxW && line.isNotEmpty()) {
                        writeLine(line, font, size, indent)
                        line = word
                    } else {
                        line = test
                    }
                }
                if (line.isNotEmpty()) writeLine(line, font, size, indent)
            }

            // Title
            writeLine(memo.title.ifEmpty { "제목 없음" }, bold, 22f)
            y -= 4f

            // Tags
            if (memo.tags.isNotEmpty()) {
                writeLine("태그: ${memo.tags.joinToString(", ") { "#$it" }}", italic, 10f)
            }

            // Separator
            cs.moveTo(margin, y); cs.lineTo(pageWidth - margin, y); cs.stroke()
            y -= 12f

            // Content - parse basic markdown
            val lines = memo.content.lines()
            for (line in lines) {
                when {
                    line.startsWith("# ") -> {
                        y -= 4f
                        writeWrapped(line.removePrefix("# "), bold, 18f)
                        y -= 2f
                    }
                    line.startsWith("## ") -> {
                        y -= 2f
                        writeWrapped(line.removePrefix("## "), bold, 15f)
                    }
                    line.startsWith("### ") -> {
                        writeWrapped(line.removePrefix("### "), bold, 13f)
                    }
                    line.startsWith("- ") || line.startsWith("* ") -> {
                        writeWrapped("• ${line.drop(2)}", regular, 11f, 10f)
                    }
                    line.startsWith("> ") -> {
                        writeWrapped("| ${line.removePrefix("> ")}", italic, 11f, 10f)
                    }
                    line.isBlank() -> { y -= 6f }
                    else -> writeWrapped(stripInlineMarkdown(line), regular, 11f)
                }
            }

            cs.close()
            doc.save(outputFile)
        }
    }

    private fun stripInlineMarkdown(text: String): String =
        text.replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
            .replace(Regex("~~(.*?)~~"), "$1")
            .replace(Regex("\\*(.*?)\\*"), "$1")
            .replace(Regex("`(.*?)`"), "$1")
}
