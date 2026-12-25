package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand Palette — Royal Academic Navy, Ocean Teal & Compass Gold
val NavyPrimary = Color(0xFF14213D)
val NavyContainer = Color(0xFFDBE4F5)
val OnNavyContainer = Color(0xFF0D1B38)

val TealSecondary = Color(0xFF0D9488)
val TealContainer = Color(0xFFCCFBF1)
val OnTealContainer = Color(0xFF064E49)

val GoldTertiary = Color(0xFFD97706)
val GoldContainer = Color(0xFFFEF3C7)
val OnGoldContainer = Color(0xFF78350F)

// Light Surfaces
val LightBackground = Color(0xFFF8F7F4)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEEF2F6)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFFCBD5E1)

// Dark Surfaces
val DarkPrimary = Color(0xFF8FB4FF)
val DarkPrimaryContainer = Color(0xFF1E325C)
val DarkOnPrimaryContainer = Color(0xFFDBE7FF)

val DarkSecondary = Color(0xFF2DD4BF)
val DarkSecondaryContainer = Color(0xFF11403B)
val DarkOnSecondaryContainer = Color(0xFFCCFBF1)

val DarkTertiary = Color(0xFFFBBF24)
val DarkTertiaryContainer = Color(0xFF4D3208)
val DarkOnTertiaryContainer = Color(0xFFFEF3C7)

val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF131D31)
val DarkSurfaceVariant = Color(0xFF1C2942)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF334155)

// Subject Accent Tokens
val SubjectEnglish = Color(0xFFE11D48)
val SubjectScience = Color(0xFF059669)
val SubjectMaths = Color(0xFF4F46E5)
val SubjectSocial = Color(0xFFD97706)
val SubjectHindi = Color(0xFFEA580C)
val SubjectSanskrit = Color(0xFF7C3AED)

fun subjectAccentColor(subject: String): Color = when {
    subject.contains("English", ignoreCase = true) || subject.contains("Poorvi", ignoreCase = true) -> SubjectEnglish
    subject.contains("Science", ignoreCase = true) && !subject.contains("Social", ignoreCase = true) || subject.contains("Curiosity", ignoreCase = true) -> SubjectScience
    subject.contains("Math", ignoreCase = true) || subject.contains("Ganita", ignoreCase = true) -> SubjectMaths
    subject.contains("Social", ignoreCase = true) || subject.contains("SST", ignoreCase = true) || subject.contains("Society", ignoreCase = true) -> SubjectSocial
    subject.contains("Hindi", ignoreCase = true) || subject.contains("Malhar", ignoreCase = true) -> SubjectHindi
    subject.contains("Sanskrit", ignoreCase = true) || subject.contains("Deepakam", ignoreCase = true) -> SubjectSanskrit
    else -> TealSecondary
}

// Semantic status colors
val StatusSuccess = Color(0xFF10B981)
val StatusWarning = Color(0xFFF59E0B)
val StatusError = Color(0xFFEF4444)
val StatusInfo = Color(0xFF3B82F6)
