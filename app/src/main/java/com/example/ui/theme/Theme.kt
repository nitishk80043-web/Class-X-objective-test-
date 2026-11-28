package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ExtendedColors(
  val correct: Color,
  val correctContainer: Color,
  val onCorrectContainer: Color,
  val wrong: Color,
  val wrongContainer: Color,
  val onWrongContainer: Color,
  val pyqAccent: Color,
  val pyqContainer: Color,
  val onPyqContainer: Color,
)

private val LightExtendedColors =
  ExtendedColors(
    correct = CorrectEmerald,
    correctContainer = CorrectEmeraldLight,
    onCorrectContainer = Color(0xFF065F46),
    wrong = WrongRed,
    wrongContainer = WrongRedLight,
    onWrongContainer = Color(0xFF991B1B),
    pyqAccent = GoldAccent,
    pyqContainer = GoldAccentContainer,
    onPyqContainer = OnGoldAccentContainer,
  )

private val DarkExtendedColors =
  ExtendedColors(
    correct = CorrectEmeraldTextDark,
    correctContainer = CorrectEmeraldDark,
    onCorrectContainer = CorrectEmeraldTextDark,
    wrong = WrongRedTextDark,
    wrongContainer = WrongRedDark,
    onWrongContainer = WrongRedTextDark,
    pyqAccent = DarkGoldAccent,
    pyqContainer = DarkGoldAccentContainer,
    onPyqContainer = DarkOnGoldAccentContainer,
  )

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme =
  lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    primaryContainer = BluePrimaryContainer,
    onPrimaryContainer = OnBluePrimaryContainer,
    secondary = BlueSecondary,
    onSecondary = Color.White,
    secondaryContainer = BlueSecondaryContainer,
    onSecondaryContainer = OnBlueSecondaryContainer,
    tertiary = GoldAccent,
    onTertiary = Color.White,
    tertiaryContainer = GoldAccentContainer,
    onTertiaryContainer = OnGoldAccentContainer,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = Color(0xFFE2E8F0),
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkBluePrimary,
    onPrimary = DarkOnBluePrimary,
    primaryContainer = DarkBluePrimaryContainer,
    onPrimaryContainer = DarkOnBluePrimaryContainer,
    secondary = DarkBlueSecondary,
    onSecondary = DarkOnBluePrimary,
    secondaryContainer = DarkBlueSecondaryContainer,
    onSecondaryContainer = DarkOnBlueSecondaryContainer,
    tertiary = DarkGoldAccent,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = DarkGoldAccentContainer,
    onTertiaryContainer = DarkOnGoldAccentContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1E293B),
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
  )

@Composable
fun BsebMasterTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

  CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = AppShapes,
      content = content,
    )
  }
}

object BsebTheme {
  val extended: ExtendedColors
    @Composable get() = LocalExtendedColors.current
}
