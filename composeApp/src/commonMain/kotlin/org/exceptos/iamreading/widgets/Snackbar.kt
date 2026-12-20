package org.exceptos.iamreading.widgets

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Reusable Floating Snackbar Host component.
 */
@Composable
fun FloatingSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.errorContainer,
    contentColor: Color = MaterialTheme.colorScheme.onErrorContainer,
    actionColor: Color = MaterialTheme.colorScheme.error,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(16.dp)
    ) { snackbarData ->
        FloatingSnackbar(
            snackbarData = snackbarData,
            containerColor = containerColor,
            contentColor = contentColor,
            actionColor = actionColor,
            shape = shape
        )
    }
}

/**
 * Reusable Floating Snackbar component configured with SnackbarData.
 */
@Composable
fun FloatingSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.errorContainer,
    contentColor: Color = MaterialTheme.colorScheme.onErrorContainer,
    actionColor: Color = MaterialTheme.colorScheme.error,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    Snackbar(
        snackbarData = snackbarData,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        actionColor = actionColor,
        shape = shape
    )
}

/**
 * Reusable standalone Floating Snackbar component taking message state and isError flag.
 */
@Composable
fun FloatingSnackbar(
    message: String?,
    modifier: Modifier = Modifier,
    isError: Boolean = true,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String = "Dismiss",
    shape: Shape = RoundedCornerShape(12.dp)
) {
    if (!message.isNullOrBlank()) {
        val containerColor = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
        val contentColor = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
        val actionColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

        Snackbar(
            modifier = modifier.padding(16.dp),
            action = onDismiss?.let {
                {
                    TextButton(onClick = it) {
                        TextWidget(
                            text = dismissLabel,
                            color = actionColor
                        )
                    }
                }
            },
            containerColor = containerColor,
            contentColor = contentColor,
            shape = shape
        ) {
            TextWidget(
                text = message,
                color = contentColor
            )
        }
    }
}
