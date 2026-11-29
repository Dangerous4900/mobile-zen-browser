package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ReadingFont
import com.example.data.ReadingTheme

@Composable
fun ZenReaderToolbar(
    readingTheme: ReadingTheme,
    fontSizeSp: Int,
    readingFont: ReadingFont,
    isTtsSpeaking: Boolean,
    onSelectTheme: (ReadingTheme) -> Unit,
    onChangeFontSize: (Int) -> Unit,
    onSelectFont: (ReadingFont) -> Unit,
    onToggleReadAloud: () -> Unit,
    onCloseReader: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF16161D).copy(alpha = 0.94f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        tonalElevation = 8.dp,
        modifier = modifier.testTag("zen_reader_toolbar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ReadingTheme.entries.forEach { theme ->
                val selected = readingTheme == theme
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(android.graphics.Color.parseColor(theme.bgHex)),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier
                        .size(30.dp)
                        .clickable { onSelectTheme(theme) }
                        .testTag("reader_theme_${theme.id}")
                ) {}
            }

            Spacer(modifier = Modifier.width(4.dp))

            val nextFont = when (readingFont) {
                ReadingFont.SERIF -> ReadingFont.SANS
                ReadingFont.SANS -> ReadingFont.MONO
                ReadingFont.MONO -> ReadingFont.SERIF
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.10f),
                modifier = Modifier
                    .clickable { onSelectFont(nextFont) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("reader_font_cycle")
            ) {
                Text(
                    text = readingFont.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFF4F4F6)
                )
            }

            IconButton(
                onClick = { onChangeFontSize((fontSizeSp - 2).coerceIn(14, 28)) },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("reader_font_decrease")
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Smaller text", tint = Color(0xFFF4F4F6), modifier = Modifier.size(16.dp))
            }

            Text(
                text = "${fontSizeSp}px",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD4D4D8)
            )

            IconButton(
                onClick = { onChangeFontSize((fontSizeSp + 2).coerceIn(14, 28)) },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("reader_font_increase")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Larger text", tint = Color(0xFFF4F4F6), modifier = Modifier.size(16.dp))
            }

            IconButton(
                onClick = onToggleReadAloud,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("reader_read_aloud_button")
            ) {
                Icon(
                    imageVector = if (isTtsSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                    contentDescription = if (isTtsSpeaking) "Stop Read Aloud" else "Read Aloud",
                    tint = if (isTtsSpeaking) MaterialTheme.colorScheme.primary else Color(0xFFF4F4F6),
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = onCloseReader,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("reader_close_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = "Exit Reader Mode", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
            }
        }
    }
}
