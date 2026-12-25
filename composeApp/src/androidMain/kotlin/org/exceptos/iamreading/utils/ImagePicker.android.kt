package org.exceptos.iamreading.utils

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.io.FileOutputStream

actual class ImagePicker(
    private val onGalleryLaunch: () -> Unit,
    private val onCameraLaunch: () -> Unit
) {
    actual fun launchGallery() {
        onGalleryLaunch()
    }

    actual fun launchCamera() {
        onCameraLaunch()
    }
}

@Composable
actual fun rememberImagePicker(
    onImagePicked: (savedPath: String?) -> Unit
): ImagePicker {
    val context = LocalContext.current

    fun saveUriToAppFolder(uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "iamreading/covers")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            val destinationFile = File(dir, "cover_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destinationFile).use { output ->
                    input.copyTo(output)
                }
            }
            destinationFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun saveBitmapToAppFolder(bitmap: Bitmap): String? {
        return try {
            val dir = File(context.filesDir, "iamreading/covers")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            val destinationFile = File(dir, "cover_${System.currentTimeMillis()}.jpg")
            FileOutputStream(destinationFile).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
            }
            destinationFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = saveUriToAppFolder(uri)
            onImagePicked(savedPath)
        } else {
            onImagePicked(null)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val savedPath = saveBitmapToAppFolder(bitmap)
            onImagePicked(savedPath)
        } else {
            onImagePicked(null)
        }
    }

    return remember {
        ImagePicker(
            onGalleryLaunch = { galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            onCameraLaunch = { cameraLauncher.launch() }
        )
    }
}
