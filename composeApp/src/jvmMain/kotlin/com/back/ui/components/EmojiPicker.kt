package com.back.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup

private val EMOJIS = listOf(
    "😀","😂","🥰","😎","🤔","😢","😡","🥳","😴","🤯",
    "👍","👎","👏","🙏","✌️","🤝","💪","🖐️","👋","🤞",
    "❤️","🧡","💛","💚","💙","💜","🖤","🤍","💔","💯",
    "🔥","⭐","✨","💫","🎉","🎊","🎈","🎁","🏆","🥇",
    "🍎","🍕","☕","🍺","🍰","🌮","🍜","🍣","🥗","🍓",
    "🐶","🐱","🦁","🐻","🦊","🐼","🐨","🐯","🦄","🐸",
    "🌸","🌺","🌻","🌹","🌷","🌿","🍀","🌴","🌈","⛅",
    "💻","📱","🖥️","⌨️","🖱️","📷","🎵","🎮","📚","✏️",
    "🚀","✈️","🚗","🏠","💰","💎","🔑","🔒","📌","🗑️",
    "⏰","📅","📊","📈","💡","🔔","📧","💬","🔍","⚙️",
)

@Composable
fun EmojiPicker(onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    Popup(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.size(280.dp, 240.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(10),
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(EMOJIS) { emoji ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(26.dp).clickable { onSelect(emoji); onDismiss() }
                    ) {
                        Text(emoji, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
