package com.fuad.rihlam.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import com.fuad.rihlam.R

val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
)

val GeistMono = FontFamily(
    Font(R.font.geist_mono_regular, FontWeight.Normal),
    Font(R.font.geist_mono_medium, FontWeight.Medium),
)

val InstrumentSerif = FontFamily(
    Font(R.font.instrument_serif_italic, FontWeight.Bold, FontStyle.Italic),
)

private val Default = Typography()

val RihlamTypography = Default.copy(
    displayLarge = Default.displayLarge.copy(
        fontFamily = InstrumentSerif,
        fontStyle = FontStyle.Italic,
        letterSpacing = (-0.02).em,
    ),
    displayMedium = Default.displayMedium.copy(
        fontFamily = InstrumentSerif,
        fontStyle = FontStyle.Italic,
        letterSpacing = (-0.02).em,
    ),
    displaySmall = Default.displaySmall.copy(
        fontFamily = InstrumentSerif,
        fontStyle = FontStyle.Italic,
        letterSpacing = (-0.02).em,
    ),
    titleLarge = Default.titleLarge.copy(fontFamily = Geist),
    titleMedium = Default.titleMedium.copy(fontFamily = Geist),
    titleSmall = Default.titleSmall.copy(fontFamily = Geist),
    bodyLarge = Default.bodyLarge.copy(fontFamily = Geist),
    bodyMedium = Default.bodyMedium.copy(fontFamily = Geist),
    bodySmall = Default.bodySmall.copy(fontFamily = Geist),
    labelLarge = Default.labelLarge.copy(fontFamily = Geist),
    labelMedium = Default.labelMedium.copy(fontFamily = Geist),
    labelSmall = Default.labelSmall.copy(fontFamily = Geist),
)

/**
 * Base style for metadata — times, week numbers, day counters, labels.
 * Every mono usage starts here and copies with its own size/spacing:
 *
 *   Mono.copy(fontSize = 11.sp, letterSpacing = 0.11.em)
 */
val Mono = TextStyle(
    fontFamily = GeistMono,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum",
)
