@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package org.exceptos.iamreading.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSDate
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.writeToFile
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.darwin.NSObject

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
    return remember {
        var delegateHolder: NSObject? = null

        fun saveImageToAppDirectory(image: UIImage): String? {
            return try {
                val data = UIImageJPEGRepresentation(image, 0.9)
                val paths = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true)
                val documentsDir = paths.firstOrNull() as? String ?: return null
                val coversDirPath = "$documentsDir/iamreading/covers"
                val fileManager = NSFileManager.defaultManager
                if (!fileManager.fileExistsAtPath(coversDirPath)) {
                    fileManager.createDirectoryAtPath(coversDirPath, withIntermediateDirectories = true, attributes = null, error = null)
                }
                val timestamp = (NSDate().timeIntervalSinceReferenceDate * 1000).toLong()
                val filePath = "$coversDirPath/cover_$timestamp.jpg"
                data?.writeToFile(filePath, true)
                filePath
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        fun getRootViewController(): UIViewController? {
            val app = UIApplication.sharedApplication
            val keyWindow = (app.windows.firstOrNull { (it as? UIWindow)?.isKeyWindow() == true } as? UIWindow)
                ?: app.keyWindow
            var root = keyWindow?.rootViewController
            while (root?.presentedViewController != null) {
                root = root.presentedViewController
            }
            return root
        }

        fun launchPicker(sourceType: UIImagePickerControllerSourceType) {
            val rootVc = getRootViewController() ?: return
            val picker = UIImagePickerController()
            if (UIImagePickerController.isSourceTypeAvailable(sourceType)) {
                picker.sourceType = sourceType
            } else {
                picker.sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
            }

            val delegate = object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
                override fun imagePickerController(
                    picker: UIImagePickerController,
                    didFinishPickingMediaWithInfo: Map<Any?, *>
                ) {
                    val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
                    val path = image?.let { saveImageToAppDirectory(it) }
                    onImagePicked(path)
                    picker.dismissViewControllerAnimated(true, completion = null)
                    delegateHolder = null
                }

                override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                    onImagePicked(null)
                    picker.dismissViewControllerAnimated(true, completion = null)
                    delegateHolder = null
                }
            }
            delegateHolder = delegate
            picker.delegate = delegate
            rootVc.presentViewController(picker, animated = true, completion = null)
        }

        ImagePicker(
            onGalleryLaunch = {
                launchPicker(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary)
            },
            onCameraLaunch = {
                launchPicker(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)
            }
        )
    }
}
