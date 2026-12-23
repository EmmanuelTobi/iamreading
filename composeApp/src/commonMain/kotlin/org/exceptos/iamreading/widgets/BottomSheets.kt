package org.exceptos.iamreading.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import org.jetbrains.compose.resources.painterResource
import iamreading.composeapp.generated.resources.Res
import iamreading.composeapp.generated.resources.ic_close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheets(
    onDismiss: ( isOpen: Boolean) -> Unit,
    content: @Composable () -> Unit,
    title: String?,
    skipPartiallyExpanded: Boolean = false
) {

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = skipPartiallyExpanded
    )
    ModalBottomSheet(
        onDismissRequest = {
            onDismiss(sheetState.isVisible)
        },
        sheetState = sheetState,
        dragHandle = null,
        modifier = Modifier.background(Color.Transparent)
    ) {
        // Sheet content
        Column(modifier = Modifier.padding(16.dp)) {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {

                if (title != null) {
                    TextWidget(text = title)
                }

                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    onDismiss(
                    sheetState.isVisible)
                }) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = "Close"
                    )
                }

            }
            Spacer(modifier = Modifier.height(24.dp))
            content()
        }
    }
}