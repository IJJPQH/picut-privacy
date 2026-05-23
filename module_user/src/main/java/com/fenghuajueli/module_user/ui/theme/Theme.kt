package com.fenghuajueli.module_user.ui.theme

import android.app.Activity
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.fenghuajueli.libbasecoreui.BaseApplication

private val DarkColorScheme = darkColorScheme(
    primary = Color.Black,
    secondary = color101010,
    tertiary = color282828,
    background = color666666,
    surface = Color.Black,

    onPrimary = Color.White,
    onSecondary = color666666,
    onTertiary = color999999,
    onSurface = Color.White,
    onBackground = Color.White,
    onSecondaryContainer = colorB5B5B5,
    onTertiaryContainer = color343434,
    tertiaryContainer = color999999,
    onPrimaryContainer = color373737
)

private val LightColorScheme = lightColorScheme(
    primary = Color.White,
    secondary = colorF5F8FA,
    tertiary = Color.White,
    //Surface背景颜色
    surface = Color.White,
    background = colorDDDDDD,

    onPrimary = Color.Black,
    onSecondary = color999999,
    onTertiary = color999999,
    onSurface = color333333,
    onBackground = Color.Black,
    onSecondaryContainer = color666666,
    onTertiaryContainer = colorF4F6F7,
    tertiaryContainer = color666666,
    onPrimaryContainer = colorF2F2F2
)

@Composable
fun ModuleDevTheme(
    darkTheme: Boolean = BaseApplication.getApplication().getDayNightMode() == AppCompatDelegate.MODE_NIGHT_YES,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}