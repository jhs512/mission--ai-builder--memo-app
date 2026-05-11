package com.memo.app.ui.editor

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import com.memo.app.domain.FrontmatterParser
import com.mikepenz.markdown.m3.Markdown

val LocalWikiLinkHandler = compositionLocalOf<((String) -> Unit)> { {} }

private val wikiLinkRegex = Regex("""\[\[([^\]]+)]]""")

private fun processWikiLinks(content: String): String =
    wikiLinkRegex.replace(content) { "[${it.groupValues[1]}](wiki://${it.groupValues[1]})" }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarkdownPreview(
    content: String,
    scrollState: ScrollState = rememberScrollState(),
    modifier: Modifier = Modifier,
) {
    val tags = remember(content) { FrontmatterParser.extractTags(content) }
    val body = remember(content) { processWikiLinks(FrontmatterParser.stripFrontmatter(content)) }

    val wikiHandler = LocalWikiLinkHandler.current
    val defaultUriHandler = LocalUriHandler.current
    val uriHandler = remember(wikiHandler, defaultUriHandler) {
        object : UriHandler {
            override fun openUri(uri: String) {
                if (uri.startsWith("wiki://")) {
                    wikiHandler(uri.removePrefix("wiki://"))
                } else {
                    try { defaultUriHandler.openUri(uri) } catch (_: Exception) {}
                }
            }
        }
    }

    CompositionLocalProvider(LocalUriHandler provides uriHandler) {
        Column(
            modifier = modifier
                .verticalScroll(scrollState)
                .padding(horizontal = 32.dp, vertical = 24.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Markdown(
                content = body,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
