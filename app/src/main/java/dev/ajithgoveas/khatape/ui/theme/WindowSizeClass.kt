package dev.ajithgoveas.khatape.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration

enum class WindowWidthSizeClass {
    COMPACT, MEDIUM, EXPANDED
}

enum class WindowHeightSizeClass {
    COMPACT, MEDIUM, EXPANDED
}

data class WindowSizeClass(
    val widthSizeClass: WindowWidthSizeClass,
    val heightSizeClass: WindowHeightSizeClass
)

val LocalWindowSizeClass = staticCompositionLocalOf<WindowSizeClass> {
    error("No WindowSizeClass provided")
}

@Composable
fun calculateWindowSizeClass(): WindowSizeClass {
    val configuration = LocalConfiguration.current
    val widthDp = configuration.screenWidthDp
    val heightDp = configuration.screenHeightDp

    val widthClass = when {
        widthDp < 600 -> WindowWidthSizeClass.COMPACT
        widthDp < 840 -> WindowWidthSizeClass.MEDIUM
        else -> WindowWidthSizeClass.EXPANDED
    }

    val heightClass = when {
        heightDp < 480 -> WindowHeightSizeClass.COMPACT
        heightDp < 900 -> WindowHeightSizeClass.MEDIUM
        else -> WindowHeightSizeClass.EXPANDED
    }

    return WindowSizeClass(widthClass, heightClass)
}
