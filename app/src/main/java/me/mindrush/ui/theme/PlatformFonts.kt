package me.mindrush.ui.theme

import android.os.Build
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import me.mindrush.R

@OptIn(ExperimentalTextApi::class)
private fun variableWeightFont(
    variableResId: Int,
    fallbackStaticResId: Int,
    weight: FontWeight
): Font = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    Font(
        resId = variableResId,
        weight = weight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
    )
} else {
    Font(resId = fallbackStaticResId, weight = weight)
}

val DisplayFont = FontFamily(
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_regular, FontWeight.Normal),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_medium, FontWeight.Medium),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_medium, FontWeight.SemiBold),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_bold, FontWeight.Bold),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_bold, FontWeight.ExtraBold),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_bold, FontWeight.Black)
)

val BodyFont = FontFamily(
    variableWeightFont(R.font.inter, R.font.roboto_regular, FontWeight.Normal),
    variableWeightFont(R.font.inter, R.font.roboto_medium, FontWeight.Medium),
    variableWeightFont(R.font.inter, R.font.roboto_medium, FontWeight.SemiBold),
    variableWeightFont(R.font.inter, R.font.roboto_bold, FontWeight.Bold),
    variableWeightFont(R.font.inter, R.font.roboto_bold, FontWeight.ExtraBold),
    variableWeightFont(R.font.inter, R.font.roboto_bold, FontWeight.Black)
)

val TelemetryMonoFont = FontFamily(
    variableWeightFont(R.font.jetbrains_mono, R.font.roboto_mono_medium, FontWeight.Normal),
    variableWeightFont(R.font.jetbrains_mono, R.font.roboto_mono_medium, FontWeight.Medium),
    variableWeightFont(R.font.jetbrains_mono, R.font.roboto_mono_bold, FontWeight.SemiBold),
    variableWeightFont(R.font.jetbrains_mono, R.font.roboto_mono_bold, FontWeight.Bold)
)
