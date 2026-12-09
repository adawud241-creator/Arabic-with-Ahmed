package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = OnEmeraldPrimary,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = OnEmeraldContainer,
  secondary = AntiqueGoldSecondary,
  onSecondary = OnAntiqueGoldSecondary,
  secondaryContainer = AntiqueGoldContainer,
  onSecondaryContainer = OnAntiqueGoldContainer,
  tertiary = TerracottaTertiary,
  onTertiary = OnTerracottaTertiary,
  tertiaryContainer = TerracottaContainer,
  onTertiaryContainer = OnTerracottaContainer,
  background = ParchmentBackground,
  onBackground = OnParchment,
  surface = CreamSurface,
  onSurface = OnParchment,
  surfaceVariant = CreamSurfaceVariant,
  onSurfaceVariant = OnCreamSurfaceVariant,
  outline = WarmOutline,
  outlineVariant = WarmOutline,
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkEmeraldPrimary,
  onPrimary = OnDarkEmeraldPrimary,
  primaryContainer = DarkEmeraldContainer,
  onPrimaryContainer = OnDarkEmeraldContainer,
  secondary = DarkGoldSecondary,
  onSecondary = OnDarkGoldSecondary,
  secondaryContainer = DarkGoldContainer,
  onSecondaryContainer = OnDarkGoldContainer,
  tertiary = DarkTerracottaTertiary,
  onTertiary = OnDarkTerracottaTertiary,
  tertiaryContainer = DarkTerracottaContainer,
  onTertiaryContainer = OnDarkTerracottaContainer,
  background = ObsidianBackground,
  onBackground = OnObsidian,
  surface = SlateTealSurface,
  onSurface = OnObsidian,
  surfaceVariant = SlateTealVariant,
  onSurfaceVariant = OnSlateTealVariant,
  outline = DarkOutline,
  outlineVariant = DarkOutline,
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
)

@Composable
fun ArabicWithAhmedTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}
