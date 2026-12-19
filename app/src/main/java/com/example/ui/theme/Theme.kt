package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KdsDarkColorScheme = darkColorScheme(
  primary = KdsGold,
  onPrimary = KdsOnGold,
  primaryContainer = KdsGoldContainer,
  onPrimaryContainer = KdsGold,
  secondary = KdsInfo,
  onSecondary = KdsText,
  secondaryContainer = KdsInfoContainer,
  onSecondaryContainer = KdsInfo,
  tertiary = KdsSuccess,
  onTertiary = KdsOnGold,
  tertiaryContainer = KdsSuccessContainer,
  onTertiaryContainer = KdsSuccess,
  background = KdsBg,
  onBackground = KdsText,
  surface = KdsSurface,
  onSurface = KdsText,
  surfaceVariant = KdsSurfaceHigh,
  onSurfaceVariant = KdsMuted,
  surfaceContainerLowest = KdsHeaderDark,
  surfaceContainerLow = KdsBg,
  surfaceContainer = KdsSurface,
  surfaceContainerHigh = KdsSurfaceHigh,
  surfaceContainerHighest = KdsSurfaceHighest,
  outline = KdsBorder,
  outlineVariant = KdsBorderSubtle,
  error = KdsDanger,
  onError = KdsText,
  errorContainer = KdsDangerContainer,
  onErrorContainer = KdsDanger,
)

private val KdsShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun KdsAccountTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = KdsDarkColorScheme,
    typography = Typography,
    shapes = KdsShapes,
    content = content,
  )
}
