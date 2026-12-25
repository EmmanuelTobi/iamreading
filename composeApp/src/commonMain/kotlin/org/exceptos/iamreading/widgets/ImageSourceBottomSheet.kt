package org.exceptos.iamreading.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageSourceBottomSheet(
    onDismiss: () -> Unit,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    title: String = "Select Cover Image"
) {
    BottomSheets(
        onDismiss = { onDismiss() },
        title = title,
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Option 1: Gallery
                ImageOptionTile(
                    title = "Choose from Gallery",
                    subtitle = "Pick an image from your device photos",
                    backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    onClick = onGalleryClick
                )

                // Option 2: Camera
                ImageOptionTile(
                    title = "Take a Photo",
                    subtitle = "Use camera to capture cover photo",
                    backgroundColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f),
                    contentColor = MaterialTheme.colorScheme.tertiary,
                    onClick = onCameraClick
                )

                // Option 3: Remove (if available)
                if (onRemoveClick != null) {
                    ImageOptionTile(
                        title = "Remove Cover",
                        subtitle = "Clear selected cover image",
                        backgroundColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                        contentColor = MaterialTheme.colorScheme.error,
                        onClick = onRemoveClick
                    )
                }
            }
        }
    )
}

@Composable
private fun ImageOptionTile(
    title: String,
    subtitle: String,
    backgroundColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        color = backgroundColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            TextWidget(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
            TextWidget(
                text = subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
