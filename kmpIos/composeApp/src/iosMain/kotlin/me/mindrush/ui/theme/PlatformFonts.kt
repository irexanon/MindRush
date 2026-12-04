package me.mindrush.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.dataWithContentsOfFile
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
private fun loadBundledTtfBytes(resourceName: String): ByteArray? {
    val path = NSBundle.mainBundle.pathForResource(resourceName, ofType = "ttf") ?: return null
    val data = NSData.dataWithContentsOfFile(path) ?: return null
    val size = data.length.toInt()
    if (size <= 0) return null
    val bytes = ByteArray(size)
    bytes.usePinned { pinned ->
        memcpy(pinned.addressOf(0), data.bytes, data.length)
    }
    return bytes
}

private fun buildBundledFontFamily(
    primaryResource: String,
    fallbackReg: String,
    fallbackMed: String,
    fallbackBold: String,
    defaultFamily: FontFamily
): FontFamily {
    val primaryBytes = loadBundledTtfBytes(primaryResource)
    if (primaryBytes != null) {
        return FontFamily(
            Font(identity = "${primaryResource}_400", data = primaryBytes, weight = FontWeight.Normal),
            Font(identity = "${primaryResource}_500", data = primaryBytes, weight = FontWeight.Medium),
            Font(identity = "${primaryResource}_600", data = primaryBytes, weight = FontWeight.SemiBold),
            Font(identity = "${primaryResource}_700", data = primaryBytes, weight = FontWeight.Bold),
            Font(identity = "${primaryResource}_800", data = primaryBytes, weight = FontWeight.ExtraBold),
            Font(identity = "${primaryResource}_900", data = primaryBytes, weight = FontWeight.Black)
        )
    }
    val regBytes = loadBundledTtfBytes(fallbackReg)
    val medBytes = loadBundledTtfBytes(fallbackMed) ?: regBytes
    val boldBytes = loadBundledTtfBytes(fallbackBold) ?: medBytes
    if (regBytes != null && medBytes != null && boldBytes != null) {
        return FontFamily(
            Font(identity = "${fallbackReg}_400", data = regBytes, weight = FontWeight.Normal),
            Font(identity = "${fallbackMed}_500", data = medBytes, weight = FontWeight.Medium),
            Font(identity = "${fallbackMed}_600", data = medBytes, weight = FontWeight.SemiBold),
            Font(identity = "${fallbackBold}_700", data = boldBytes, weight = FontWeight.Bold),
            Font(identity = "${fallbackBold}_800", data = boldBytes, weight = FontWeight.ExtraBold),
            Font(identity = "${fallbackBold}_900", data = boldBytes, weight = FontWeight.Black)
        )
    }
    return defaultFamily
}

val DisplayFont: FontFamily by lazy {
    buildBundledFontFamily(
        primaryResource = "plus_jakarta_sans",
        fallbackReg = "roboto_regular",
        fallbackMed = "roboto_medium",
        fallbackBold = "roboto_bold",
        defaultFamily = FontFamily.SansSerif
    )
}

val BodyFont: FontFamily by lazy {
    buildBundledFontFamily(
        primaryResource = "inter",
        fallbackReg = "roboto_regular",
        fallbackMed = "roboto_medium",
        fallbackBold = "roboto_bold",
        defaultFamily = FontFamily.SansSerif
    )
}

val TelemetryMonoFont: FontFamily by lazy {
    buildBundledFontFamily(
        primaryResource = "jetbrains_mono",
        fallbackReg = "roboto_mono_medium",
        fallbackMed = "roboto_mono_medium",
        fallbackBold = "roboto_mono_bold",
        defaultFamily = FontFamily.Monospace
    )
}
