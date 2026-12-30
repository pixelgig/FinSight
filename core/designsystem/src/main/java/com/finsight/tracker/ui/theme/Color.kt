package com.finsight.tracker.ui.theme

import androidx.compose.ui.graphics.Color

// FinSight light fallback palette: navy ink, mint accent, soft cool neutrals.
val md_theme_light_primary = Color(0xFF0B6B58)
val md_theme_light_onPrimary = Color(0xFFFFFFFF)
val md_theme_light_primaryContainer = Color(0xFFCDEFE3)
val md_theme_light_onPrimaryContainer = Color(0xFF063B30)
val md_theme_light_secondary = Color(0xFF157A66)
val md_theme_light_onSecondary = Color(0xFFFFFFFF)
val md_theme_light_secondaryContainer = Color(0xFFC9F3E4)
val md_theme_light_onSecondaryContainer = Color(0xFF043B2F)
val md_theme_light_tertiary = Color(0xFF2C6E9B)
val md_theme_light_onTertiary = Color(0xFFFFFFFF)
val md_theme_light_tertiaryContainer = Color(0xFFD3E8FB)
val md_theme_light_onTertiaryContainer = Color(0xFF062B42)
val md_theme_light_error = Color(0xFFBA1A1A)
val md_theme_light_onError = Color(0xFFFFFFFF)
val md_theme_light_errorContainer = Color(0xFFFFDAD6)
val md_theme_light_onErrorContainer = Color(0xFF410002)
val md_theme_light_outline = Color(0xFF6C8195)
val md_theme_light_background = Color(0xFFF1F5FA)
val md_theme_light_onBackground = Color(0xFF0B1B2B)
val md_theme_light_surface = Color(0xFFFFFFFF)
val md_theme_light_onSurface = Color(0xFF0B1B2B)
val md_theme_light_surfaceVariant = Color(0xFFE6EFF6)
val md_theme_light_onSurfaceVariant = Color(0xFF44576A)
val md_theme_light_inverseSurface = Color(0xFF102337)
val md_theme_light_inverseOnSurface = Color(0xFFEAF4FB)
val md_theme_light_inversePrimary = Color(0xFF6FEBC2)
val md_theme_light_surfaceTint = Color(0xFF0B6B58)
val md_theme_light_outlineVariant = Color(0xFFC4D3E0)
val md_theme_light_scrim = Color(0xFF000000)

// FinSight dark fallback palette: deep navy surfaces with mint ink.
val md_theme_dark_primary = Color(0xFF6FEBC2)
val md_theme_dark_onPrimary = Color(0xFF00382A)
val md_theme_dark_primaryContainer = Color(0xFF12374F)
val md_theme_dark_onPrimaryContainer = Color(0xFFD6F4FF)
val md_theme_dark_secondary = Color(0xFF5AD8B1)
val md_theme_dark_onSecondary = Color(0xFF00382A)
val md_theme_dark_secondaryContainer = Color(0xFF143F3A)
val md_theme_dark_onSecondaryContainer = Color(0xFFB8FAE5)
val md_theme_dark_tertiary = Color(0xFF8CC9F0)
val md_theme_dark_onTertiary = Color(0xFF00344F)
val md_theme_dark_tertiaryContainer = Color(0xFF143A52)
val md_theme_dark_onTertiaryContainer = Color(0xFFD6EEFF)
val md_theme_dark_error = Color(0xFFFFB4AB)
val md_theme_dark_onError = Color(0xFF690005)
val md_theme_dark_errorContainer = Color(0xFF93000A)
val md_theme_dark_onErrorContainer = Color(0xFFFFDAD6)
val md_theme_dark_outline = Color(0xFF7F97AB)
val md_theme_dark_background = Color(0xFF06111D)
val md_theme_dark_onBackground = Color(0xFFE2EDF5)
val md_theme_dark_surface = Color(0xFF0B1A29)
val md_theme_dark_onSurface = Color(0xFFE2EDF5)
val md_theme_dark_surfaceVariant = Color(0xFF122638)
val md_theme_dark_onSurfaceVariant = Color(0xFFA8BCCD)
val md_theme_dark_inverseSurface = Color(0xFFE2EDF5)
val md_theme_dark_inverseOnSurface = Color(0xFF0A1826)
val md_theme_dark_inversePrimary = Color(0xFF0B6B58)
val md_theme_dark_surfaceTint = Color(0xFF6FEBC2)
val md_theme_dark_outlineVariant = Color(0xFF2A4257)
val md_theme_dark_scrim = Color(0xFF000000)

// Semantic colours (status + transaction kinds). Bases are tuned to clear 4.6:1 on the
// default and Rosé Pine surfaces; ColorScheme.income & co. (Theme.kt) nudge them further
// toward black/white on palettes that need it. Use those getters, never these constants,
// except where no ColorScheme exists (Glance widgets).
val success_light = Color(0xFF286F2C)
val success_dark = Color(0xFF81C784)
val warning_light = Color(0xFFAD3B00)
val warning_dark = Color(0xFFFFB74D)

val income_light = Color(0xFF006E61)
val income_dark = Color(0xFF80CBC4)
val expense_light = Color(0xFFBB2525)
val expense_dark = Color(0xFFF1A19E)
val credit_light = Color(0xFFA14600)
val credit_dark = Color(0xFFFFD54F)
val transfer_light = Color(0xFF303F9F)
val transfer_dark = Color(0xFFABB4DF)
val investment_light = Color(0xFF37474F)
val investment_dark = Color(0xFFA9B8C0)

// Loan Colors (Amber / Warm)
val loan_light = Color(0xFF935000)
val loan_dark = Color(0xFFFFCA28)

// Rose Pine Dawn (Light) - accent palettes
val Dawn_Rose = Color(0xFFD7827E)
val Dawn_Rose_secondary = Color(0xFFD4A373)
val Dawn_Rose_tertiary = Color(0xFFC49B9B)

val Dawn_Iris = Color(0xFF907AA9)
val Dawn_Iris_secondary = Color(0xFF7E9CB9)
val Dawn_Iris_tertiary = Color(0xFFB4637A)

val Dawn_Pine = Color(0xFF286983)
val Dawn_Pine_secondary = Color(0xFF56949F)
val Dawn_Pine_tertiary = Color(0xFF3B8686)

val Dawn_Gold = Color(0xFFEA9D34)
val Dawn_Gold_secondary = Color(0xFFD7827E)
val Dawn_Gold_tertiary = Color(0xFFC4956A)

val Dawn_Love = Color(0xFFB4637A)
val Dawn_Love_secondary = Color(0xFFD7827E)
val Dawn_Love_tertiary = Color(0xFF907AA9)

val Dawn_Foam = Color(0xFF56949F)
val Dawn_Foam_secondary = Color(0xFF286983)
val Dawn_Foam_tertiary = Color(0xFF6E9A6E)

val Dawn_Muted = Color(0xFF797593)
val Dawn_Muted_secondary = Color(0xFF9893A5)
val Dawn_Muted_tertiary = Color(0xFF6E6A86)

val Dawn_Subtle = Color(0xFF908CAA)
val Dawn_Subtle_secondary = Color(0xFF797593)
val Dawn_Subtle_tertiary = Color(0xFFA39FBF)

val Dawn_Text = Color(0xFF575279)
val Dawn_Text_secondary = Color(0xFF6E6A86)
val Dawn_Text_tertiary = Color(0xFF4A4568)

val Dawn_Highlight = Color(0xFFC4A7E7)
val Dawn_Highlight_secondary = Color(0xFF907AA9)
val Dawn_Highlight_tertiary = Color(0xFFB4A0D1)

val Dawn_Surface = Color(0xFF6E6A86)
val Dawn_Surface_secondary = Color(0xFF797593)
val Dawn_Surface_tertiary = Color(0xFF575279)

val Dawn_Overlay = Color(0xFF9893A5)
val Dawn_Overlay_secondary = Color(0xFF908CAA)
val Dawn_Overlay_tertiary = Color(0xFF7E7A96)

// Rose Pine Main (Dark) - accent palettes
val RosePine_Rose = Color(0xFFEBBCBA)
val RosePine_Rose_secondary = Color(0xFFF6C177)
val RosePine_Rose_tertiary = Color(0xFFE0AFA0)

val RosePine_Iris = Color(0xFFC4A7E7)
val RosePine_Iris_secondary = Color(0xFF9CCFD8)
val RosePine_Iris_tertiary = Color(0xFFEB6F92)

val RosePine_Pine = Color(0xFF31748F)
val RosePine_Pine_secondary = Color(0xFF9CCFD8)
val RosePine_Pine_tertiary = Color(0xFF569F9F)

val RosePine_Gold = Color(0xFFF6C177)
val RosePine_Gold_secondary = Color(0xFFEBBCBA)
val RosePine_Gold_tertiary = Color(0xFFE0B08A)

val RosePine_Love = Color(0xFFEB6F92)
val RosePine_Love_secondary = Color(0xFFEBBCBA)
val RosePine_Love_tertiary = Color(0xFFC4A7E7)

val RosePine_Foam = Color(0xFF9CCFD8)
val RosePine_Foam_secondary = Color(0xFF31748F)
val RosePine_Foam_tertiary = Color(0xFF8EC9A0)

val RosePine_Muted = Color(0xFF6E6A86)
val RosePine_Muted_secondary = Color(0xFF908CAA)
val RosePine_Muted_tertiary = Color(0xFF56526E)

val RosePine_Subtle = Color(0xFF908CAA)
val RosePine_Subtle_secondary = Color(0xFF6E6A86)
val RosePine_Subtle_tertiary = Color(0xFFABA6C4)

val RosePine_Text = Color(0xFFE0DEF4)
val RosePine_Text_secondary = Color(0xFF908CAA)
val RosePine_Text_tertiary = Color(0xFFC8C6DD)

val RosePine_Highlight = Color(0xFFC4A7E7)
val RosePine_Highlight_secondary = Color(0xFFEB6F92)
val RosePine_Highlight_tertiary = Color(0xFFB4A0D1)

val RosePine_Surface = Color(0xFF403D52)
val RosePine_Surface_secondary = Color(0xFF524F67)
val RosePine_Surface_tertiary = Color(0xFF2A2837)

val RosePine_Overlay = Color(0xFF524F67)
val RosePine_Overlay_secondary = Color(0xFF6E6A86)
val RosePine_Overlay_tertiary = Color(0xFF403D52)

// Settings Icon Background Colors
val yellow_light = Color(0xFFFFF8E1)
val yellow_dark = Color(0xFFF57F17)
/** Body text on a [yellow_light] surface — readable in both themes since the surface never darkens. */
val yellow_on_light = Color(0xFF3A2B00)
/** Pro tonal card in dark theme: a deep gold surface so it sits with the other cards. */
val yellow_surface_dark = Color(0xFF2E2614)
/** Text on [yellow_surface_dark]. */
val yellow_on_dark = Color(0xFFFFE6A8)
/** Accent (icon, action) on [yellow_surface_dark]. */
val yellow_accent_dark = Color(0xFFFFC24A)

// AMOLED Dark Mode Colors
val amoled_background = Color(0xFF000000)
val amoled_surface = Color(0xFF1A1A1A)
val amoled_surfaceVariant = Color(0xFF242424)
val amoled_surfaceContainerLowest = Color(0xFF000000)
val amoled_surfaceContainerLow = Color(0xFF141414)
val amoled_surfaceContainer = Color(0xFF1C1C1C)
val amoled_surfaceContainerHigh = Color(0xFF272727)
val amoled_surfaceContainerHighest = Color(0xFF323232)
val amoled_surfaceBright = Color(0xFF2A2A2A)
val amoled_surfaceDim = Color(0xFF0A0A0A)
