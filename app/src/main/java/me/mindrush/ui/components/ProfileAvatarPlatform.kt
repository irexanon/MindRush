package me.mindrush.ui.components

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

/**
 * Play-Policy compliant zero-permission Android Photo Picker launcher.
 * Resizes and center-crops the selected image into app-internal storage
 * (`filesDir/avatars/`) so the avatar persists offline and across restarts.
 */
@Composable
fun rememberProfilePhotoPickerLauncher(
    onPhotoSaved: (String) -> Unit,
    onError: (String) -> Unit = {}
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val decoded = decodeOrientedBitmap(context, uri) ?: return@runCatching null
                    val square = centerCropAndScale(decoded, targetSize = 512)
                    if (square !== decoded) decoded.recycle()

                    val avatarDir = File(context.filesDir, "avatars").apply { mkdirs() }
                    avatarDir.listFiles()?.forEach { old ->
                        if (old.name.startsWith("profile_avatar_")) {
                            old.delete()
                        }
                    }
                    val outFile = File(avatarDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
                    FileOutputStream(outFile).use { stream ->
                        square.compress(Bitmap.CompressFormat.JPEG, 88, stream)
                    }
                    square.recycle()
                    outFile.absolutePath
                }.getOrNull()
            }
            if (savedPath != null) {
                onPhotoSaved(savedPath)
            } else {
                onError("Could not load that photo. Please try another image.")
            }
        }
    }

    return {
        try {
            launcher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } catch (_: ActivityNotFoundException) {
            onError("No photo picker found on this device.")
        }
    }
}

private fun decodeOrientedBitmap(context: android.content.Context, uri: Uri): Bitmap? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val w = info.size.width
            val h = info.size.height
            val maxDim = maxOf(w, h)
            if (maxDim > 1024) {
                val scale = 1024f / maxDim.toFloat()
                decoder.setTargetSize(
                    (w * scale).toInt().coerceAtLeast(1),
                    (h * scale).toInt().coerceAtLeast(1)
                )
            }
        }
    } else {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (maxDim / sampleSize > 1024) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }
}

private fun centerCropAndScale(source: Bitmap, targetSize: Int): Bitmap {
    val minSide = min(source.width, source.height).coerceAtLeast(1)
    val xOffset = ((source.width - minSide) / 2).coerceAtLeast(0)
    val yOffset = ((source.height - minSide) / 2).coerceAtLeast(0)
    val cropped = if (source.width != source.height) {
        Bitmap.createBitmap(source, xOffset, yOffset, minSide, minSide)
    } else {
        source
    }
    val finalDim = min(minSide, targetSize)
    return if (cropped.width != finalDim || cropped.height != finalDim) {
        val scaled = Bitmap.createScaledBitmap(cropped, finalDim, finalDim, true)
        if (cropped !== source && cropped !== scaled) cropped.recycle()
        scaled
    } else {
        cropped
    }
}

fun deleteProfilePhotoFile(path: String?) {
    if (path.isNullOrBlank()) return
    runCatching {
        val file = File(path)
        if (file.exists()) file.delete()
    }
}

@Composable
fun rememberProfileAvatarImageBitmap(photoPath: String?): ImageBitmap? {
    val state by produceState<ImageBitmap?>(initialValue = null, key1 = photoPath) {
        value = if (photoPath.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(photoPath)
                    if (!file.exists()) null
                    else BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                }.getOrNull()
            }
        }
    }
    return state
}
