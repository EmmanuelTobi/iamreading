package org.exceptos.iamreading.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import iamreading.composeapp.generated.resources.Res
import iamreading.composeapp.generated.resources.done
import iamreading.composeapp.generated.resources.reading
import iamreading.composeapp.generated.resources.toread
import org.exceptos.iamreading.widgets.TextWidget
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

@Composable
fun BookItem(
    title: String,
    description: String,
    author: String,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    drawableResource: DrawableResource? = null,
    status: String? = null,
    showDescription: Boolean = true,
    showStatus: Boolean = true,
    showDivider: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth()) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .width(66.dp)
                    .height(78.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = title,
                        modifier = Modifier.fillMaxWidth().height(78.dp),
                        contentScale = ContentScale.Crop
                    )
                } else if (drawableResource != null) {
                    Image(
                        painter = painterResource(drawableResource),
                        contentDescription = null,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Row (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    if (showStatus && !status.isNullOrEmpty()) {
                        val (iconRes, containerColor) = when (status.uppercase()) {
                            "FINISHED" -> Res.drawable.done to MaterialTheme.colorScheme.primary
                            "CURRENTLY_READING" -> Res.drawable.reading to MaterialTheme.colorScheme.tertiary
                            "WANT_TO_READ", "PLAN_TO_READ", "TOREAD" -> Res.drawable.toread to MaterialTheme.colorScheme.secondary
                            else -> Res.drawable.reading to MaterialTheme.colorScheme.primary
                        }

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(containerColor.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(iconRes),
                                contentDescription = status,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextWidget(
                        text = "Title: ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextWidget(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                if (author.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextWidget(
                            text = "Author: ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextWidget(
                            text = author,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (description.isNotEmpty() && showDescription) {
                    TextWidget(
                        text = description,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f),
                thickness = 0.5.dp
            )
        }
    }
}


