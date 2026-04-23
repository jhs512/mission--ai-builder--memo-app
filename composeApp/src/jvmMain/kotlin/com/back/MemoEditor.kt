package com.back

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MemoEditor(
    memoTitle: String,
    memoText: String,
    textColor: Color,
    onTitleChange: (String) -> Unit,
    onMemoChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Write Memo",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF223548),
        )

        BasicTextField(
            value = memoTitle,
            onValueChange = onTitleChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFF8FAFD))
                .border(1.dp, Color(0xFFC8D5E6), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            textStyle = TextStyle(
                color = Color(0xFF223548),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            decorationBox = { innerTextField ->
                if (memoTitle.isBlank()) {
                    Text(
                        text = "Write a title...",
                        color = Color(0xFF91A0B3),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                innerTextField()
            },
        )

        BasicTextField(
            value = memoText,
            onValueChange = onMemoChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(1000.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFF8FAFD))
                .border(1.dp, Color(0xFFC8D5E6), RoundedCornerShape(24.dp))
                .padding(16.dp),
            textStyle = TextStyle(
                color = textColor,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
            decorationBox = { innerTextField ->
                if (memoText.isBlank()) {
                    Text(
                        text = "Write anything here...",
                        color = Color(0xFF91A0B3),
                        fontSize = 16.sp,
                    )
                }
                innerTextField()
            },
        )
    }
}
