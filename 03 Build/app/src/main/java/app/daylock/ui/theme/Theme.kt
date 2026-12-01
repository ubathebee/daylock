package app.daylock.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/** Colours from the Daylock design (02 Design/Figma_Design_Steps.md). */
object DL {
    val Bg = Color(0xFF1E1F22)
    val BgLock = Color(0xFF121315)
    val Card = Color(0xFF2A2B2F)
    val Raised = Color(0xFF34353A)
    val Divider = Color(0xFF2E2F34)
    val Border = Color(0xFF3A3B40)
    val Text = Color(0xFFF8F8F8)
    val Muted = Color(0xFFA3A6B4)
    val Disabled = Color(0xFF8F92A1)
    val Cream = Color(0xFFF9EFE5)
    val OnCream = Color(0xFF000000)
}

/**
 * The design uses IBM Plex Sans for headings and Roboto for body text.
 * Until the font files are added to res/font, both use the phone's own font,
 * so nothing is downloaded at run time.
 */
val HeadingFont: FontFamily = FontFamily.Default
val BodyFont: FontFamily = FontFamily.Default

@Composable
fun DaylockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = DL.Bg,
            surface = DL.Card,
            surfaceVariant = DL.Raised,
            primary = DL.Cream,
            onPrimary = DL.OnCream,
            onBackground = DL.Text,
            onSurface = DL.Text,
            onSurfaceVariant = DL.Muted,
            outline = DL.Border,
        ),
        content = content,
    )
}
