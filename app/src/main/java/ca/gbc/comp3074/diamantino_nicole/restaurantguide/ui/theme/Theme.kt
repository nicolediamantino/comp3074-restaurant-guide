package ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Light colour scheme
private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = LightSage,
    onPrimaryContainer = DeepGreen,

    secondary = SageGreen,
    onSecondary = Color.White,
    secondaryContainer = LightSage,
    onSecondaryContainer = DeepGreen,

    tertiary = Gold,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF8E7BF),
    onTertiaryContainer = Color(0xFF513B12),

    background = WarmCream,
    onBackground = Charcoal,

    surface = SoftWhite,
    onSurface = Charcoal,
    surfaceVariant = LightSage,
    onSurfaceVariant = MutedText,

    outline = SageGreen,
    outlineVariant = SoftBorder,

    error = ErrorRed,
    onError = Color.White
)

// Dark colour scheme
private val DarkColorScheme = darkColorScheme(
    primary = MintGreen,
    onPrimary = DeepGreen,
    primaryContainer = ForestGreen,
    onPrimaryContainer = LightText,

    secondary = MintGreen,
    onSecondary = DeepGreen,
    secondaryContainer = DarkBorder,
    onSecondaryContainer = LightText,

    tertiary = LightGold,
    onTertiary = Color(0xFF402D08),
    tertiaryContainer = Color(0xFF594419),
    onTertiaryContainer = LightGold,

    background = DarkBackground,
    onBackground = LightText,

    surface = DarkSurface,
    onSurface = LightText,
    surfaceVariant = DarkBorder,
    onSurfaceVariant = LightText,

    outline = MintGreen,
    outlineVariant = DarkBorder
)

// Reusable component shapes
val RestaurantShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun RestaurantGuideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current

            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = RestaurantShapes,
        content = content
    )
}