package org.exceptos.iamreading.widgets

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import org.exceptos.iamreading.themes.getAppFontFamily

@Composable
fun TextWidget(
    text: String? = null,
    modifier: Modifier = Modifier,
    fontSize: TextUnit? = null,
    fontWeight: FontWeight? = null,
    color: Color? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val fontFamily = getAppFontFamily()
    Text(
        text = text ?: "",
        modifier = modifier,
        maxLines = maxLines,
        overflow = overflow,
        style = TextStyle(
            fontFamily = fontFamily,
            fontSize = fontSize ?: 16.sp,
            fontWeight = fontWeight ?: FontWeight.Normal,
            color = color ?: MaterialTheme.colorScheme.onSurface,
            letterSpacing = 0.5.sp
        )
    )
}



