package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FfIndiaColorScheme = darkColorScheme(
  primary = CyanGlow,
  onPrimary = TextOnAccent,
  primaryContainer = CyanTintContainer,
  onPrimaryContainer = CyanGlow,
  secondary = VipGold,
  onSecondary = TextOnAccent,
  secondaryContainer = VipTintContainer,
  onSecondaryContainer = VipGold,
  tertiary = EmeraldAction,
  onTertiary = TextPrimary,
  tertiaryContainer = EmeraldContainer,
  onTertiaryContainer = EmeraldBright,
  background = AbyssNavy,
  onBackground = TextPrimary,
  surface = MidnightCard,
  onSurface = TextPrimary,
  surfaceVariant = SlateSurface,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = AbyssNavy,
  surfaceContainerLow = MidnightCard,
  surfaceContainer = SlateSurface,
  surfaceContainerHigh = ElevatedSlate,
  surfaceContainerHighest = ModeTrackSurface,
  outline = SubtleBorder,
  outlineVariant = CyanBorderSoft,
  error = DangerRose,
  onError = TextPrimary,
  errorContainer = DangerContainer,
  onErrorContainer = DangerRose,
)

private val FfIndiaShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FFIndiaTheme(
  languageCode: String = "hi",
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = FfIndiaColorScheme,
    typography = typographyForLanguage(languageCode),
    shapes = FfIndiaShapes,
    content = content,
  )
}
