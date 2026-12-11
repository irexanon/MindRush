package me.mindrush.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

@Composable
fun rememberProfilePhotoPickerLauncher(
    onPhotoSaved: (String) -> Unit,
    onError: (String) -> Unit = {}
): () -> Unit {
    return {
        onError("Custom photo selection is supported on Android devices.")
    }
}

fun deleteProfilePhotoFile(path: String?) = Unit

@Composable
fun rememberProfileAvatarImageBitmap(photoPath: String?): ImageBitmap? = null
