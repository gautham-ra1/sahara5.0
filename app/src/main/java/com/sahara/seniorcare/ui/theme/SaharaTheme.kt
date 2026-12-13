package com.sahara.seniorcare.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sahara.seniorcare.model.AppLanguage
import com.sahara.seniorcare.model.AppThemeOption
import com.sahara.seniorcare.model.SaharaStrings
import com.sahara.seniorcare.model.TextScaleOption
import com.sahara.seniorcare.model.strings

data class SaharaPalette(
    val option: AppThemeOption,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isLight: Boolean,
    val highContrastBorders: Boolean,
    val textScale: Float
)

val LocalSaharaPalette = staticCompositionLocalOf {
    SaharaPalette(
        option = AppThemeOption.ROYAL_TWILIGHT,
        bgTop = AppThemeOption.ROYAL_TWILIGHT.bgTop,
        bgMid = AppThemeOption.ROYAL_TWILIGHT.bgMid,
        bgBottom = AppThemeOption.ROYAL_TWILIGHT.bgBottom,
        cardSurface = AppThemeOption.ROYAL_TWILIGHT.cardSurface,
        cardBorder = AppThemeOption.ROYAL_TWILIGHT.cardBorder,
        primaryAccent = AppThemeOption.ROYAL_TWILIGHT.primaryAccent,
        secondaryAccent = AppThemeOption.ROYAL_TWILIGHT.secondaryAccent,
        textPrimary = AppThemeOption.ROYAL_TWILIGHT.textPrimary,
        textSecondary = AppThemeOption.ROYAL_TWILIGHT.textSecondary,
        isLight = false,
        highContrastBorders = false,
        textScale = 1.0f
    )
}

val LocalSaharaStrings = staticCompositionLocalOf<SaharaStrings> {
    AppLanguage.ENGLISH.strings()
}

@Composable
fun SaharaTheme(
    themeOption: AppThemeOption = AppThemeOption.ROYAL_TWILIGHT,
    textScaleOption: TextScaleOption = TextScaleOption.NORMAL,
    highContrastBorders: Boolean = false,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val animSpec = tween<Color>(durationMillis = 450)
    val bgTop by animateColorAsState(themeOption.bgTop, animSpec, label = "bgTop")
    val bgMid by animateColorAsState(themeOption.bgMid, animSpec, label = "bgMid")
    val bgBottom by animateColorAsState(themeOption.bgBottom, animSpec, label = "bgBottom")
    val cardSurface by animateColorAsState(themeOption.cardSurface, animSpec, label = "cardSurface")
    val cardBorder by animateColorAsState(
        if (highContrastBorders) Color(0xFFFFD166) else themeOption.cardBorder,
        animSpec,
        label = "cardBorder"
    )
    val primaryAccent by animateColorAsState(themeOption.primaryAccent, animSpec, label = "primary")
    val secondaryAccent by animateColorAsState(themeOption.secondaryAccent, animSpec, label = "secondary")
    val textPrimary by animateColorAsState(themeOption.textPrimary, animSpec, label = "textPrimary")
    val textSecondary by animateColorAsState(themeOption.textSecondary, animSpec, label = "textSecondary")

    val scale = textScaleOption.multiplier

    val palette = SaharaPalette(
        option = themeOption,
        bgTop = bgTop,
        bgMid = bgMid,
        bgBottom = bgBottom,
        cardSurface = cardSurface,
        cardBorder = cardBorder,
        primaryAccent = primaryAccent,
        secondaryAccent = secondaryAccent,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        isLight = themeOption.isLight,
        highContrastBorders = highContrastBorders,
        textScale = scale
    )

    val typography = Typography(
        headlineLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (28 * scale).sp,
            lineHeight = (34 * scale).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = (22 * scale).sp,
            lineHeight = (28 * scale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = (18 * scale).sp,
            lineHeight = (24 * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (15 * scale).sp,
            lineHeight = (22 * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (13 * scale).sp,
            lineHeight = (19 * scale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14 * scale).sp,
            lineHeight = (20 * scale).sp
        )
    )

    val colorScheme = if (themeOption.isLight) {
        lightColorScheme(
            primary = primaryAccent,
            secondary = secondaryAccent,
            background = bgTop,
            surface = cardSurface,
            onPrimary = Color.White,
            onBackground = textPrimary,
            onSurface = textPrimary
        )
    } else {
        darkColorScheme(
            primary = primaryAccent,
            secondary = secondaryAccent,
            background = bgTop,
            surface = cardSurface,
            onPrimary = Color.White,
            onBackground = textPrimary,
            onSurface = textPrimary
        )
    }

    CompositionLocalProvider(
        LocalSaharaPalette provides palette,
        LocalSaharaStrings provides language.strings()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}

