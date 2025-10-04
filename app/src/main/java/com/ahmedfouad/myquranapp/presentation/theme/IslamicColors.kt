package com.ahmedfouad.myquranapp.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * Spiritual Islamic color palette for peaceful Quran reading
 * Minimalist, relaxing colors inspired by traditional manuscripts and nature
 * Designed to reduce eye strain and create a meditative atmosphere
 */
object IslamicColors {
    
    // Main Reading Area Background - Soft Off-White like paper
    val SoftOffWhite = Color(0xFFFDFDF9)
    val ReadingBackground = SoftOffWhite
    val LightCream = Color(0xFFFDFDF9)
    
    // Spiritual Teal Green palette - Calming and traditionally Islamic
    val DeepTealGreen = Color(0xFF00695C)
    val TurquoiseGreen = Color(0xFF00897B)
    val IslamicGreen = DeepTealGreen
    val LightGreen = TurquoiseGreen
    val DarkGreen = Color(0xFF004D40)
    val SoftGreen = Color(0xFFE0F2F1)
    
    // Warm Sand/Calligraphy Brown - Earthy and traditional
    val WarmSand = Color(0xFFA67B5B)
    val IslamicGold = WarmSand
    val LightGold = Color(0xFFBFA08A)
    val DarkGold = Color(0xFF8D6748)
    val SoftGold = Color(0xFFF5F0EB)
    
    // Text colors - High contrast without harshness
    val AlmostBlack = Color(0xFF1A1A1A)
    val DarkGray = Color(0xFF444444)
    val ArabicTextPrimary = AlmostBlack
    val ArabicTextSecondary = DarkGray
    val EnglishTextPrimary = AlmostBlack
    val EnglishTextSecondary = DarkGray
    
    // Background variations - All based on soft off-white
    val VerseBackground = SoftOffWhite
    val TafsirBackground = Color(0xFFFCFCF8)
    val HeaderBackground = Color(0xFFFBFBF7)
    val CardBackground = SoftOffWhite
    val BackgroundGradientEnd = Color(0xFFFBFBF7)
    val SoftCream = SoftOffWhite
    
    // Accent colors - Spiritual and calming
    val AccentBlue = DeepTealGreen
    val IslamicBlue = DeepTealGreen  // Alias for consistency
    val AccentBrown = WarmSand
    val SoftShadow = Color(0x0F000000)
    val DividerColor = Color(0xFFE8E8E4)
    
    // Status colors - Muted and harmonious
    val SuccessGreen = TurquoiseGreen
    val WarningAmber = WarmSand
    val ErrorRed = Color(0xFFD32F2F)
    
    // Overlay and Interactive colors
    val ModalOverlay = Color(0x60000000)
    val SelectionOverlay = Color(0x20A67B5B)
    val ActiveInteractive = TurquoiseGreen
    val DisabledInteractive = Color(0xFFBDBDBD)
    val MutedGray = Color(0xFFBDBDBD)
}
