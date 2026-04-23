package com.back

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun EditorToolbar(
    colors: List<MemoColor>,
    selectedColor: MemoColor,
    onColorSelected: (MemoColor) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Text Color",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF223548),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            colors.take(3).forEach { memoColor ->
                ColorChip(
                    memoColor = memoColor,
                    selected = selectedColor == memoColor,
                    onClick = { onColorSelected(memoColor) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            colors.drop(3).forEach { memoColor ->
                ColorChip(
                    memoColor = memoColor,
                    selected = selectedColor == memoColor,
                    onClick = { onColorSelected(memoColor) },
                )
            }
        }
    }
}

@Composable
private fun ColorChip(
    memoColor: MemoColor,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(memoColor.value)
            )
            Text(
                text = memoColor.label,
                color = if (selected) memoColor.value else Color(0xFF61758A),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}
