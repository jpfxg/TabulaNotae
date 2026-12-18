package com.example.tabulanotae.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import com.example.tabulanotae.R

@OptIn(ExperimentalTextApi::class)
val PlusJakartaSansFamily = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Medium,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.SemiBold,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.ExtraBold,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Black,
        style = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    )
)

private val DarkExpressiveColorScheme = darkColorScheme(
    primary = Color(0xFFB8DA7F),
    onPrimary = Color(0xFF1F3700),
    primaryContainer = Color(0xFF344E0E),
    onPrimaryContainer = Color(0xFFD4F798),
    secondary = Color(0xFFC2CCAA),
    onSecondary = Color(0xFF2B341C),
    secondaryContainer = Color(0xFF424B31),
    onSecondaryContainer = Color(0xFFDEE8C5),
    tertiary = Color(0xFF9CD4CA),
    onTertiary = Color(0xFF003731),
    tertiaryContainer = Color(0xFF194E47),
    onTertiaryContainer = Color(0xFFB8F0E6),
    background = Color(0xFF11140D),
    onBackground = Color(0xFFE3E4D9),
    surface = Color(0xFF11140D),
    onSurface = Color(0xFFE3E4D9),
    surfaceVariant = Color(0xFF43483C),
    onSurfaceVariant = Color(0xFFC4C8B8),
    surfaceContainerLowest = Color(0xFF0C0F09),
    surfaceContainerLow = Color(0xFF191C15),
    surfaceContainer = Color(0xFF1D2119),
    surfaceContainerHigh = Color(0xFF272B23),
    surfaceContainerHighest = Color(0xFF32362D),
    outline = Color(0xFF8E9384),
    outlineVariant = Color(0xFF43483C),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF5C2B29),
    onErrorContainer = Color(0xFFF9DEDC)
)

private val LightExpressiveColorScheme = lightColorScheme(
    primary = Color(0xFF49671D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFF293),
    onPrimaryContainer = Color(0xFF102000),
    secondary = Color(0xFF566246),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDAE7C4),
    onSecondaryContainer = Color(0xFF141E08),
    tertiary = Color(0xFF33675E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB6EDE2),
    onTertiaryContainer = Color(0xFF00201C),
    background = Color(0xFFF7FAF0),
    onBackground = Color(0xFF181D15),
    surface = Color(0xFFF7FAF0),
    onSurface = Color(0xFF181D15),
    surfaceVariant = Color(0xFFDFE5D5),
    onSurfaceVariant = Color(0xFF43483C),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F5EA),
    surfaceContainer = Color(0xFFEBEFE4),
    surfaceContainerHigh = Color(0xFFE5E9DE),
    surfaceContainerHighest = Color(0xFFDFE4D8),
    outline = Color(0xFF73796B),
    outlineVariant = Color(0xFFC4C8B8),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

private val ExpressiveTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Black,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-1.0).sp
    ),
    displayMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Black,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        letterSpacing = (-0.9).sp
    ),
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Black,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.9).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Black,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.7).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.2).sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun TabulaNotaeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useIconColors: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val seedColor = remember(context) { extraerColorSemillaDelIcono(context) }

    val colorScheme = remember(darkTheme, useIconColors, seedColor) {
        when {
            useIconColors && seedColor != null -> generarEsquemaDesdeSemilla(seedColor, darkTheme)
            darkTheme -> DarkExpressiveColorScheme
            else -> LightExpressiveColorScheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = ExpressiveShapes,
        typography = ExpressiveTypography,
        content = content
    )
}

private fun extraerColorSemillaDelIcono(context: Context): Color? {
    return try {
        val drawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher) ?: return null
        val bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)

        val palette = Palette.from(bitmap).generate()
        val swatch = palette.vibrantSwatch
            ?: palette.dominantSwatch
            ?: palette.mutedSwatch
            ?: palette.darkVibrantSwatch
            ?: palette.lightVibrantSwatch

        swatch?.rgb?.let { Color(it) }
    } catch (_: Exception) {
        null
    }
}

private fun generarEsquemaDesdeSemilla(seed: Color, darkTheme: Boolean): ColorScheme {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed.toArgb(), hsl)
    val hue = hsl[0]
    val sat = hsl[1].coerceIn(0.35f, 0.85f)

    fun colorHsl(h: Float, s: Float, l: Float): Color {
        return Color(ColorUtils.HSLToColor(floatArrayOf((h + 360f) % 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))))
    }

    val tertiaryHue = (hue + 45f) % 360f

    return if (darkTheme) {
        val bg = colorHsl(hue, sat * 0.18f, 0.07f)
        darkColorScheme(
            primary = colorHsl(hue, sat * 0.85f, 0.74f),
            onPrimary = colorHsl(hue, sat * 0.90f, 0.14f),
            primaryContainer = colorHsl(hue, sat * 0.75f, 0.24f),
            onPrimaryContainer = colorHsl(hue, sat * 0.90f, 0.90f),

            secondary = colorHsl(hue, sat * 0.35f, 0.76f),
            onSecondary = colorHsl(hue, sat * 0.40f, 0.18f),
            secondaryContainer = colorHsl(hue, sat * 0.35f, 0.26f),
            onSecondaryContainer = colorHsl(hue, sat * 0.45f, 0.88f),

            tertiary = colorHsl(tertiaryHue, sat * 0.70f, 0.74f),
            onTertiary = colorHsl(tertiaryHue, sat * 0.80f, 0.15f),
            tertiaryContainer = colorHsl(tertiaryHue, sat * 0.65f, 0.25f),
            onTertiaryContainer = colorHsl(tertiaryHue, sat * 0.85f, 0.90f),

            background = bg,
            onBackground = colorHsl(hue, 0.10f, 0.90f),
            surface = bg,
            onSurface = colorHsl(hue, 0.10f, 0.90f),
            surfaceVariant = colorHsl(hue, sat * 0.20f, 0.26f),
            onSurfaceVariant = colorHsl(hue, 0.14f, 0.76f),

            surfaceContainerLowest = colorHsl(hue, sat * 0.20f, 0.05f),
            surfaceContainerLow = colorHsl(hue, sat * 0.18f, 0.10f),
            surfaceContainer = colorHsl(hue, sat * 0.18f, 0.12f),
            surfaceContainerHigh = colorHsl(hue, sat * 0.18f, 0.16f),
            surfaceContainerHighest = colorHsl(hue, sat * 0.18f, 0.20f),

            outline = colorHsl(hue, 0.12f, 0.56f),
            outlineVariant = colorHsl(hue, sat * 0.20f, 0.26f),

            error = Color(0xFFF2B8B5),
            onError = Color(0xFF601410),
            errorContainer = Color(0xFF5C2B29),
            onErrorContainer = Color(0xFFF9DEDC)
        )
    } else {
        val bg = colorHsl(hue, sat * 0.25f, 0.97f)
        lightColorScheme(
            primary = colorHsl(hue, sat * 0.85f, 0.34f),
            onPrimary = Color.White,
            primaryContainer = colorHsl(hue, sat * 0.80f, 0.88f),
            onPrimaryContainer = colorHsl(hue, sat * 0.90f, 0.11f),

            secondary = colorHsl(hue, sat * 0.35f, 0.36f),
            onSecondary = Color.White,
            secondaryContainer = colorHsl(hue, sat * 0.40f, 0.88f),
            onSecondaryContainer = colorHsl(hue, sat * 0.45f, 0.12f),

            tertiary = colorHsl(tertiaryHue, sat * 0.75f, 0.34f),
            onTertiary = Color.White,
            tertiaryContainer = colorHsl(tertiaryHue, sat * 0.75f, 0.88f),
            onTertiaryContainer = colorHsl(tertiaryHue, sat * 0.85f, 0.11f),

            background = bg,

            onBackground = colorHsl(hue, 0.15f, 0.11f),
            surface = bg,
            onSurface = colorHsl(hue, 0.15f, 0.11f),
            surfaceVariant = colorHsl(hue, sat * 0.22f, 0.88f),
            onSurfaceVariant = colorHsl(hue, 0.15f, 0.28f),

            surfaceContainerLowest = Color.White,
            surfaceContainerLow = lerp(bg, colorHsl(hue, sat * 0.30f, 0.93f), 0.5f),
            surfaceContainer = colorHsl(hue, sat * 0.28f, 0.92f),
            surfaceContainerHigh = colorHsl(hue, sat * 0.28f, 0.90f),
            surfaceContainerHighest = colorHsl(hue, sat * 0.28f, 0.87f),

            outline = colorHsl(hue, 0.14f, 0.46f),
            outlineVariant = colorHsl(hue, sat * 0.20f, 0.78f),

            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002)
        )
    }
}