package com.back.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.awt.Desktop
import java.io.File
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

private val IMAGE_EXTS = setOf("jpg", "jpeg", "png", "gif", "bmp", "webp")
private val PLAYABLE_AUDIO_EXTS = setOf("wav")

private val ATTACHMENTS_DIR = File(
    System.getProperty("user.home"),
    "Library/Application Support/Memo/attachments",
)

@Composable
fun AttachmentCard(filename: String, onRemove: () -> Unit) {
    val file = remember(filename) { File(ATTACHMENTS_DIR, filename) }
    val ext = filename.substringAfterLast('.', "").lowercase()
    val isImage = ext in IMAGE_EXTS
    val isPlayable = ext in PLAYABLE_AUDIO_EXTS

    val bitmap: ImageBitmap? = remember(filename) {
        if (!isImage || !file.exists()) null
        else runCatching { file.inputStream().use { loadImageBitmap(it) } }.getOrNull()
    }

    var clip: Clip? by remember { mutableStateOf(null) }
    var isPlaying by remember { mutableStateOf(false) }

    if (isPlayable) {
        DisposableEffect(filename) {
            val c = if (file.exists()) {
                runCatching {
                    AudioSystem.getClip().also { it.open(AudioSystem.getAudioInputStream(file)) }
                }.getOrNull()
            } else null
            clip = c
            onDispose { c?.stop(); c?.close(); clip = null; isPlaying = false }
        }

        LaunchedEffect(isPlaying) {
            if (isPlaying) {
                while (clip?.isRunning == true) delay(100)
                isPlaying = false
            }
        }
    }

    val cardWidth = when {
        isPlayable && clip != null -> 200.dp
        isImage && bitmap != null -> 140.dp
        else -> 110.dp
    }
    val cardBg = MaterialTheme.colorScheme.surfaceVariant

    Box(
        Modifier
            .width(cardWidth)
            .height(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(cardBg)
            .clickable { if (!isPlayable && file.exists()) runCatching { Desktop.getDesktop().open(file) } },
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = filename,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }

            isPlayable && clip != null -> {
                AudioCardContent(
                    filename = filename,
                    clip = clip!!,
                    isPlaying = isPlaying,
                    onTogglePlay = {
                        if (isPlaying) {
                            clip?.stop()
                            isPlaying = false
                        } else {
                            clip?.setMicrosecondPosition(0)
                            clip?.start()
                            isPlaying = true
                        }
                    },
                )
            }

            else -> {
                FileCardContent(filename = filename, ext = ext)
            }
        }

        // Remove button
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(18.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable { onRemove() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Close, "제거", Modifier.size(11.dp), tint = Color.White)
        }
    }
}

@Composable
private fun AudioCardContent(
    filename: String,
    clip: Clip,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
) {
    val totalSec = clip.microsecondLength / 1_000_000L
    val durationText = "%d:%02d".format(totalSec / 60, totalSec % 60)
    val onSurface = MaterialTheme.colorScheme.onSurfaceVariant
    val muted = onSurface.copy(alpha = 0.6f)
    val displayName = filename.let { if (it.length > 20) it.take(19) + "…" else it }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Filename row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.MusicNote, null, Modifier.size(14.dp), tint = onSurface)
            Spacer(Modifier.width(4.dp))
            Text(displayName, style = MaterialTheme.typography.labelSmall, color = onSurface, maxLines = 1)
        }

        // Duration + play/pause row
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(durationText, style = MaterialTheme.typography.labelSmall, color = muted)
            Box(
                Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { onTogglePlay() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "일시정지" else "재생",
                    modifier = Modifier.size(17.dp),
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
private fun FileCardContent(filename: String, ext: String) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = fileIcon(ext),
            contentDescription = null,
            modifier = Modifier.size(26.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = filename.let { if (it.length > 14) it.take(13) + "…" else it },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

private fun fileIcon(ext: String): ImageVector = when (ext) {
    "pdf" -> Icons.Outlined.Description
    "mp4", "mov", "avi", "mkv", "webm" -> Icons.Outlined.Movie
    "mp3", "m4a", "aac", "flac", "wav" -> Icons.Outlined.AudioFile
    else -> Icons.AutoMirrored.Outlined.InsertDriveFile
}
