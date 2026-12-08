package dev.glyphsmith.preview.ui.components

import androidx.compose.ui.unit.dp

/**
 * Layout constants for the editor shell, derived from the measured screenshot
 * audit (docs/M0-03-component-inventory.md, values in 720x1610 reference space,
 * converted here to dp assuming roughly x86-dp = refPx / 2).
 *
 * In the reference, with no panel open the canvas runs the full width and is
 * square and vertically centered between the top bar and the navigation/bottom
 * chrome. That behavior is reproduced in EditorScreen via BoxWithConstraints.
 */
object EditorMetrics {
    // Chrome heights (reference px -> dp, divide by ~2 for our dp space)
    val topBarHeight = 44.dp
    val railHeight = 64.dp
    val railIconSize = 26.dp
    val railPitch = 68.dp / 2 // ~34dp
    val statusAccentDot = 3.dp

    // Canvas letterbox color behind the square canvas
    val letterboxDark = 0xFF505050
    val chromeDark = 0xFF121212
    val panelDark = 0xFF3E3E3E
    val surfaceElevated = 0xFF1A1A1A
    val navBlack = 0xFF000000

    // Checkerboard cell for the transparent-canvas indicator
    val checkerCell = 12.dp
    val checkerLight = 0xFF999999
    val checkerDark = 0xFF666666

    // Accent used for active affordances in the reference (single blue). Exact
    // reference hex is unknown; this is our own accent, chosen to read similarly.
    val accentActive = 0xFF59C2FF

    // Empty-state section action highlight (Add Text primary button)
    val primaryAction = 0xFF2D5F8A

    // Typography
    const val RAIL_LABEL_SP = 10f
    const val SECTION_LABEL_SP = 12f
}
