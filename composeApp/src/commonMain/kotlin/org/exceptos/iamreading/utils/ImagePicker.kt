package org.exceptos.iamreading.utils

import androidx.compose.runtime.Composable

expect class ImagePicker {
    fun launchGallery()
    fun launchCamera()
}

@Composable
expect fun rememberImagePicker(
    onImagePicked: (savedPath: String?) -> Unit
): ImagePicker
