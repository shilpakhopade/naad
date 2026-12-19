package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.model.NaadThemePalette

val LocalNaadColors = staticCompositionLocalOf {
    naadExtendedColorsFor(NaadThemePalette.ROYAL_PURPLE_GOLD)
}

val NaadShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object NaadTheme {
    val colors: NaadExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNaadColors.current
}

@Composable
fun NaadTheme(
    palette: NaadThemePalette = NaadThemePalette.ROYAL_PURPLE_GOLD,
    content: @Composable () -> Unit
) {
    val colorScheme = naadColorSchemeFor(palette)
    val extendedColors = naadExtendedColorsFor(palette)

    CompositionLocalProvider(LocalNaadColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NaadTypography,
            shapes = NaadShapes,
            content = content
        )
    }
}
