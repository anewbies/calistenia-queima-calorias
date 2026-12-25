package br.com.calisteniaqueimacalorias.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import br.com.calisteniaqueimacalorias.domain.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = FlameOrangeLight,
    onPrimary = Color(0xFF280B00),
    primaryContainer = Color(0xFF6B2108),
    onPrimaryContainer = Color(0xFFFFDBD0),
    secondary = RestGreenLight,
    onSecondary = Color(0xFF002520),
    secondaryContainer = Color(0xFF004D45),
    onSecondaryContainer = Color(0xFFB2DFDB),
    tertiary = EmberAmber,
    onTertiary = Color(0xFF2B1700),
    background = DeepCharcoal,
    onBackground = OnDarkPrimary,
    surface = SurfaceDark,
    onSurface = OnDarkPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnDarkSecondary,
    outline = Color(0xFF3E4654),
    error = Color(0xFFFF8A80)
)

private val LightColorScheme = lightColorScheme(
    primary = FlameOrangeDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0D6),
    onPrimaryContainer = Color(0xFF4A1303),
    secondary = RestGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD0F0EC),
    onSecondaryContainer = Color(0xFF003731),
    tertiary = EmberAmber,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = OnLightPrimary,
    surface = LightSurface,
    onSurface = OnLightPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = OnLightSecondary,
    outline = Color(0xFFCBD2DC),
    error = Color(0xFFC62828)
)

@Composable
fun CalisteniaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
