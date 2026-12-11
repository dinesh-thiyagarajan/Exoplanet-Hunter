package com.app.exoplanethunter.presentation.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.app.exoplanethunter.R

/**
 * Downloadable Google Fonts for the Matcha Night design.
 *
 * - [HeadlineFamily] (Geist SemiBold) — screen titles, planet names, section titles.
 * - [BodyFamily] (Geist) — interface, body copy and buttons.
 * - [MonoFamily] (Geist Mono) — data values and small caps labels.
 *
 * Fonts are fetched from Google Play Services on first launch and cached; until
 * then Compose falls back to the platform sans and monospace.
 */
private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val geist = GoogleFont("Geist")
private val geistMono = GoogleFont("Geist Mono")

// Headlines only ever use SemiBold; registering just that weight means a title
// with no explicit weight (e.g. the splash) still resolves to it.
val HeadlineFamily = FontFamily(
    Font(googleFont = geist, fontProvider = provider, weight = FontWeight.SemiBold),
)

val BodyFamily = FontFamily(
    Font(googleFont = geist, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = geist, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = geist, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = geist, fontProvider = provider, weight = FontWeight.Bold),
    Font(googleFont = geist, fontProvider = provider, weight = FontWeight.ExtraBold),
)

val MonoFamily = FontFamily(
    Font(googleFont = geistMono, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = geistMono, fontProvider = provider, weight = FontWeight.Medium),
)

// Older names, kept so existing call sites compile.
val SerifFamily = HeadlineFamily
val SansFamily = BodyFamily
