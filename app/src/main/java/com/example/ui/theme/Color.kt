package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.model.NaadThemePalette

// 0. Royal Purple & Gold (Default — velvety royal purple canvas + crisp white cards + soft gold accents)
val RoyalPurpleCanvas = Color(0xFF4E1F78)
val RoyalPurpleCard = Color(0xFFFFFFFF)
val RoyalPurpleTint = Color(0xFFFAF4E6)
val RoyalPurpleSheet = Color(0xFFFCF9F2)
val RoyalPurpleInk = Color(0xFF2A1244)
val RoyalPurpleSecondaryInk = Color(0xFF65527A)
val RoyalPurplePrimary = Color(0xFF5B2186)
val RoyalPurpleGold = Color(0xFFE5BE5E)
val RoyalPurpleDeepGold = Color(0xFFB5861A)
val RoyalPurpleOnGold = Color(0xFF331154)
val RoyalPurpleChampagne = Color(0xFFF6E7B8)
val RoyalPurpleHairline = Color(0xFFE9DFF3)

// 1. Peacock Teal & White (Teal Background + White Foreground)
val ArchivalCanvas = Color(0xFF0D9488)
val ArchivalCard = Color(0xFFFFFFFF)
val ArchivalInk = Color(0xFF0F2A2E)
val ArchivalSecondaryInk = Color(0xFF476568)
val ArchivalAccent = Color(0xFF0D9488)
val ArchivalTint = Color(0xFFF0FDFA)
val ArchivalOutline = Color(0xFFCCFBF1)
val ArchivalPrimaryContainer = Color(0xFFCCFBF1)
val ArchivalOnPrimaryContainer = Color(0xFF115E59)

// 2. Morning Saffron & Sky
val RagaDawnCanvas = Color(0xFFF8FAFD)
val RagaDawnCard = Color(0xFFFFFFFF)
val RagaDawnInk = Color(0xFF0F172A)
val RagaDawnSecondaryInk = Color(0xFF475569)
val RagaDawnAccent = Color(0xFFF97316)
val RagaDawnTint = Color(0xFFE0F2FE)
val RagaDawnOutline = Color(0xFFDDE7F0)
val RagaDawnPrimaryContainer = Color(0xFFFFEDD5)
val RagaDawnOnPrimaryContainer = Color(0xFF9A3412)

// 3. Royal Blue & Marigold
val IndigoBrassCanvas = Color(0xFFFFFFFF)
val IndigoBrassRows = Color(0xFFF8FAFF)
val IndigoBrassInk = Color(0xFF0F172A)
val IndigoBrassSecondaryInk = Color(0xFF475569)
val IndigoBrassAccent = Color(0xFF2563EB)
val IndigoBrassTint = Color(0xFFEEF4FF)
val IndigoBrassOutline = Color(0xFFDCE6F7)
val IndigoBrassPrimaryContainer = Color(0xFFDBEAFE)
val IndigoBrassOnPrimaryContainer = Color(0xFF1E40AF)

// Semantic Naad Tokens (Bright & Fresh)
val RiyaazSage = Color(0xFF059669)
val RiyaazSageContainer = Color(0xFFDCFCE7)
val RiyaazSaffron = Color(0xFFD97706)
val RiyaazSaffronContainer = Color(0xFFFEF3C7)
val EditorialSlate = Color(0xFF0284C7)
val EditorialSlateContainer = Color(0xFFE0F2FE)

@Immutable
data class NaadExtendedColors(
    val canvas: Color,
    val card: Color,
    val tint: Color,
    val ink: Color,
    val secondaryInk: Color,
    val onCanvas: Color,
    val onCanvasMuted: Color,
    val isDarkCanvas: Boolean,
    val isDarkCardTheme: Boolean,
    val cardBorder: Color,
    val topBarContainer: Color,
    val topBarContent: Color,
    val topBarDivider: Color,
    val navBarContainer: Color,
    val navBarIndicator: Color,
    val navBarSelectedContent: Color,
    val navBarUnselectedContent: Color,
    val sheetBackground: Color,
    val accent: Color,
    val hairline: Color,
    val sageLogged: Color,
    val sageContainer: Color,
    val saffronToday: Color,
    val saffronContainer: Color,
    val slateInfo: Color,
    val slateContainer: Color,
    val activeNoteFill: Color,
    val activeNoteBorder: Color,
    val canvasChipContainer: Color,
    val canvasChipLabel: Color,
    val canvasChipSelectedContainer: Color,
    val canvasChipSelectedLabel: Color,
    val canvasChipBorder: Color,
    val canvasChipSelectedBorder: Color,
    val langToggleContainer: Color,
    val langToggleBorder: Color,
    val langToggleSelectedContainer: Color,
    val langToggleSelectedLabel: Color,
    val langToggleUnselectedLabel: Color
)

fun naadColorSchemeFor(palette: NaadThemePalette): ColorScheme = when (palette) {
    NaadThemePalette.ROYAL_PURPLE_GOLD -> lightColorScheme(
        primary = RoyalPurplePrimary,
        onPrimary = Color.White,
        primaryContainer = RoyalPurpleChampagne,
        onPrimaryContainer = RoyalPurpleOnGold,
        secondary = RiyaazSage,
        onSecondary = Color.White,
        secondaryContainer = RiyaazSageContainer,
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = RoyalPurpleDeepGold,
        onTertiary = Color.White,
        tertiaryContainer = RoyalPurpleTint,
        onTertiaryContainer = Color(0xFF6E4E07),
        background = RoyalPurpleCanvas,
        onBackground = Color.White,
        surface = RoyalPurpleCard,
        onSurface = RoyalPurpleInk,
        surfaceVariant = Color(0xFFF4EFFA),
        onSurfaceVariant = RoyalPurpleSecondaryInk,
        surfaceContainerLowest = RoyalPurpleCard,
        surfaceContainerLow = RoyalPurpleCard,
        surfaceContainer = Color(0xFFF7F2FC),
        surfaceContainerHigh = Color(0xFFF0E8F9),
        outline = RoyalPurpleHairline,
        outlineVariant = RoyalPurpleHairline.copy(alpha = 0.8f)
    )

    NaadThemePalette.ARCHIVAL_SINDOOR -> lightColorScheme(
        primary = ArchivalAccent,
        onPrimary = Color.White,
        primaryContainer = ArchivalPrimaryContainer,
        onPrimaryContainer = ArchivalOnPrimaryContainer,
        secondary = RiyaazSage,
        onSecondary = Color.White,
        secondaryContainer = RiyaazSageContainer,
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = RiyaazSaffron,
        onTertiary = Color.White,
        tertiaryContainer = RiyaazSaffronContainer,
        onTertiaryContainer = Color(0xFF92400E),
        background = ArchivalCanvas,
        onBackground = Color.White,
        surface = ArchivalCard,
        onSurface = ArchivalInk,
        surfaceVariant = Color(0xFFEAF7F5),
        onSurfaceVariant = ArchivalSecondaryInk,
        surfaceContainerLowest = ArchivalCard,
        surfaceContainerLow = ArchivalCard,
        surfaceContainer = Color(0xFFE6F6F3),
        surfaceContainerHigh = Color(0xFFDAF2ED),
        outline = ArchivalOutline,
        outlineVariant = ArchivalOutline.copy(alpha = 0.8f)
    )

    NaadThemePalette.RAGA_DAWN -> lightColorScheme(
        primary = RagaDawnAccent,
        onPrimary = Color.White,
        primaryContainer = RagaDawnPrimaryContainer,
        onPrimaryContainer = RagaDawnOnPrimaryContainer,
        secondary = RiyaazSage,
        onSecondary = Color.White,
        secondaryContainer = RiyaazSageContainer,
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = EditorialSlate,
        onTertiary = Color.White,
        tertiaryContainer = EditorialSlateContainer,
        onTertiaryContainer = Color(0xFF075985),
        background = RagaDawnCanvas,
        onBackground = RagaDawnInk,
        surface = RagaDawnCanvas,
        onSurface = RagaDawnInk,
        surfaceVariant = Color(0xFFEDF5FC),
        onSurfaceVariant = RagaDawnSecondaryInk,
        surfaceContainerLowest = RagaDawnCard,
        surfaceContainerLow = RagaDawnCanvas,
        surfaceContainer = RagaDawnTint,
        surfaceContainerHigh = Color(0xFFD2EBFB),
        outline = RagaDawnOutline,
        outlineVariant = RagaDawnOutline.copy(alpha = 0.8f)
    )

    NaadThemePalette.INDIGO_BRASS -> lightColorScheme(
        primary = IndigoBrassAccent,
        onPrimary = Color.White,
        primaryContainer = IndigoBrassPrimaryContainer,
        onPrimaryContainer = IndigoBrassOnPrimaryContainer,
        secondary = RiyaazSage,
        onSecondary = Color.White,
        secondaryContainer = RiyaazSageContainer,
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = RiyaazSaffron,
        onTertiary = Color.White,
        tertiaryContainer = RiyaazSaffronContainer,
        onTertiaryContainer = Color(0xFF92400E),
        background = IndigoBrassCanvas,
        onBackground = IndigoBrassInk,
        surface = IndigoBrassCanvas,
        onSurface = IndigoBrassInk,
        surfaceVariant = IndigoBrassTint,
        onSurfaceVariant = IndigoBrassSecondaryInk,
        surfaceContainerLowest = IndigoBrassCanvas,
        surfaceContainerLow = IndigoBrassRows,
        surfaceContainer = IndigoBrassTint,
        surfaceContainerHigh = Color(0xFFE0ECFF),
        outline = IndigoBrassOutline,
        outlineVariant = IndigoBrassOutline.copy(alpha = 0.8f)
    )
}

fun naadExtendedColorsFor(palette: NaadThemePalette): NaadExtendedColors = when (palette) {
    NaadThemePalette.ROYAL_PURPLE_GOLD -> NaadExtendedColors(
        canvas = RoyalPurpleCanvas,
        card = RoyalPurpleCard,
        tint = RoyalPurpleTint,
        ink = RoyalPurpleInk,
        secondaryInk = RoyalPurpleSecondaryInk,
        onCanvas = Color.White,
        onCanvasMuted = Color(0xFFEBDFF7),
        isDarkCanvas = true,
        isDarkCardTheme = false,
        cardBorder = Color.White,
        topBarContainer = RoyalPurpleCanvas,
        topBarContent = Color.White,
        topBarDivider = RoyalPurpleGold.copy(alpha = 0.35f),
        navBarContainer = RoyalPurpleCard,
        navBarIndicator = RoyalPurpleChampagne,
        navBarSelectedContent = RoyalPurplePrimary,
        navBarUnselectedContent = RoyalPurpleSecondaryInk,
        sheetBackground = RoyalPurpleSheet,
        accent = RoyalPurpleGold,
        hairline = RoyalPurpleHairline,
        sageLogged = RiyaazSage,
        sageContainer = RiyaazSageContainer,
        saffronToday = RiyaazSaffron,
        saffronContainer = RiyaazSaffronContainer,
        slateInfo = EditorialSlate,
        slateContainer = EditorialSlateContainer,
        activeNoteFill = RoyalPurplePrimary,
        activeNoteBorder = RoyalPurpleGold,
        canvasChipContainer = Color.White.copy(alpha = 0.16f),
        canvasChipLabel = Color.White,
        canvasChipSelectedContainer = RoyalPurpleGold,
        canvasChipSelectedLabel = RoyalPurpleOnGold,
        canvasChipBorder = Color.White.copy(alpha = 0.42f),
        canvasChipSelectedBorder = RoyalPurpleGold,
        langToggleContainer = Color.White.copy(alpha = 0.16f),
        langToggleBorder = RoyalPurpleGold.copy(alpha = 0.55f),
        langToggleSelectedContainer = RoyalPurpleGold,
        langToggleSelectedLabel = RoyalPurpleOnGold,
        langToggleUnselectedLabel = Color.White
    )

    NaadThemePalette.ARCHIVAL_SINDOOR -> NaadExtendedColors(
        canvas = ArchivalCanvas,
        card = ArchivalCard,
        tint = ArchivalTint,
        ink = ArchivalInk,
        secondaryInk = ArchivalSecondaryInk,
        onCanvas = Color.White,
        onCanvasMuted = Color(0xFFCCFBF1),
        isDarkCanvas = true,
        isDarkCardTheme = false,
        cardBorder = Color.White,
        topBarContainer = ArchivalCanvas,
        topBarContent = Color.White,
        topBarDivider = Color.White.copy(alpha = 0.22f),
        navBarContainer = ArchivalCard,
        navBarIndicator = ArchivalPrimaryContainer,
        navBarSelectedContent = ArchivalAccent,
        navBarUnselectedContent = ArchivalSecondaryInk,
        sheetBackground = Color(0xFFF5FBFA),
        accent = ArchivalAccent,
        hairline = ArchivalOutline,
        sageLogged = RiyaazSage,
        sageContainer = RiyaazSageContainer,
        saffronToday = RiyaazSaffron,
        saffronContainer = RiyaazSaffronContainer,
        slateInfo = EditorialSlate,
        slateContainer = EditorialSlateContainer,
        activeNoteFill = ArchivalAccent,
        activeNoteBorder = ArchivalOnPrimaryContainer,
        canvasChipContainer = Color.White.copy(alpha = 0.16f),
        canvasChipLabel = Color.White,
        canvasChipSelectedContainer = Color.White,
        canvasChipSelectedLabel = ArchivalAccent,
        canvasChipBorder = Color.White.copy(alpha = 0.45f),
        canvasChipSelectedBorder = Color.White,
        langToggleContainer = Color.White.copy(alpha = 0.18f),
        langToggleBorder = Color.White.copy(alpha = 0.4f),
        langToggleSelectedContainer = ArchivalCard,
        langToggleSelectedLabel = ArchivalAccent,
        langToggleUnselectedLabel = Color.White
    )

    NaadThemePalette.RAGA_DAWN -> NaadExtendedColors(
        canvas = RagaDawnCanvas,
        card = RagaDawnCard,
        tint = RagaDawnTint,
        ink = RagaDawnInk,
        secondaryInk = RagaDawnSecondaryInk,
        onCanvas = RagaDawnInk,
        onCanvasMuted = RagaDawnSecondaryInk,
        isDarkCanvas = false,
        isDarkCardTheme = false,
        cardBorder = RagaDawnOutline,
        topBarContainer = RagaDawnCard,
        topBarContent = RagaDawnInk,
        topBarDivider = RagaDawnOutline,
        navBarContainer = RagaDawnCard,
        navBarIndicator = RagaDawnPrimaryContainer,
        navBarSelectedContent = RagaDawnAccent,
        navBarUnselectedContent = RagaDawnSecondaryInk,
        sheetBackground = RagaDawnCanvas,
        accent = RagaDawnAccent,
        hairline = RagaDawnOutline,
        sageLogged = RiyaazSage,
        sageContainer = RiyaazSageContainer,
        saffronToday = RiyaazSaffron,
        saffronContainer = RiyaazSaffronContainer,
        slateInfo = EditorialSlate,
        slateContainer = EditorialSlateContainer,
        activeNoteFill = RagaDawnAccent,
        activeNoteBorder = RagaDawnOnPrimaryContainer,
        canvasChipContainer = Color.Transparent,
        canvasChipLabel = RagaDawnInk,
        canvasChipSelectedContainer = RagaDawnPrimaryContainer,
        canvasChipSelectedLabel = RagaDawnOnPrimaryContainer,
        canvasChipBorder = RagaDawnOutline,
        canvasChipSelectedBorder = RagaDawnAccent,
        langToggleContainer = RagaDawnTint,
        langToggleBorder = RagaDawnOutline,
        langToggleSelectedContainer = RagaDawnCard,
        langToggleSelectedLabel = RagaDawnAccent,
        langToggleUnselectedLabel = RagaDawnSecondaryInk
    )

    NaadThemePalette.INDIGO_BRASS -> NaadExtendedColors(
        canvas = IndigoBrassCanvas,
        card = IndigoBrassRows,
        tint = IndigoBrassTint,
        ink = IndigoBrassInk,
        secondaryInk = IndigoBrassSecondaryInk,
        onCanvas = IndigoBrassInk,
        onCanvasMuted = IndigoBrassSecondaryInk,
        isDarkCanvas = false,
        isDarkCardTheme = false,
        cardBorder = IndigoBrassOutline,
        topBarContainer = IndigoBrassCanvas,
        topBarContent = IndigoBrassInk,
        topBarDivider = IndigoBrassOutline,
        navBarContainer = IndigoBrassRows,
        navBarIndicator = IndigoBrassPrimaryContainer,
        navBarSelectedContent = IndigoBrassAccent,
        navBarUnselectedContent = IndigoBrassSecondaryInk,
        sheetBackground = IndigoBrassCanvas,
        accent = IndigoBrassAccent,
        hairline = IndigoBrassOutline,
        sageLogged = RiyaazSage,
        sageContainer = RiyaazSageContainer,
        saffronToday = RiyaazSaffron,
        saffronContainer = RiyaazSaffronContainer,
        slateInfo = EditorialSlate,
        slateContainer = EditorialSlateContainer,
        activeNoteFill = IndigoBrassAccent,
        activeNoteBorder = IndigoBrassOnPrimaryContainer,
        canvasChipContainer = Color.Transparent,
        canvasChipLabel = IndigoBrassInk,
        canvasChipSelectedContainer = IndigoBrassPrimaryContainer,
        canvasChipSelectedLabel = IndigoBrassOnPrimaryContainer,
        canvasChipBorder = IndigoBrassOutline,
        canvasChipSelectedBorder = IndigoBrassAccent,
        langToggleContainer = IndigoBrassTint,
        langToggleBorder = IndigoBrassOutline,
        langToggleSelectedContainer = IndigoBrassRows,
        langToggleSelectedLabel = IndigoBrassAccent,
        langToggleUnselectedLabel = IndigoBrassSecondaryInk
    )
}
