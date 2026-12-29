package com.finsight.tracker.ui.theme.colorscheme

import androidx.compose.ui.graphics.Color

internal object GlassScheme : BaseColorScheme() {
    override val lightScheme = TealTurquoiseColorScheme.lightScheme.copy(
        primary = Color(0xFF006251), onPrimary = Color.White,
        background = Color(0xFFF1F5FA), surface = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF102337), onPrimaryContainer = Color(0xFFDAFFF1),
        secondaryContainer = Color(0xFFB6F6DF), onSecondaryContainer = Color(0xFF003F35),
        surfaceContainer = Color(0xFFEDF7F5), surfaceContainerLow = Color(0xFFFFFFFF)
    )
    override val darkScheme = TealTurquoiseColorScheme.darkScheme.copy(
        primary = Color(0xFF76F5BB), background = Color(0xFF071719),
        surface = Color(0xFF0E2022), primaryContainer = Color(0xFF16534D),
        onPrimaryContainer = Color(0xFFC5FFF2)
    )
}

internal object PaperScheme : BaseColorScheme() {
    override val lightScheme = GlassScheme.lightScheme.copy(
        background = Color(0xFFFAF7F2), surface = Color(0xFFFFFCF8),
        surfaceContainer = Color(0xFFF4F0EA), surfaceContainerLow = Color.White,
        primaryContainer = Color(0xFFE3F4E9), onPrimaryContainer = Color(0xFF123D34), secondaryContainer = Color(0xFFE2EEE7)
    )
    override val darkScheme = GlassScheme.darkScheme.copy(
        background = Color(0xFF171613), surface = Color(0xFF211F1C),
        primaryContainer = Color(0xFF253E35), surfaceContainer = Color(0xFF292723)
    )
}
