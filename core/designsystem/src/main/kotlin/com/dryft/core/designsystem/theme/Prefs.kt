package com.dryft.core.designsystem.theme

import androidx.compose.runtime.compositionLocalOf

/**
 * App-wide accessibility / frugality preferences (design-spec §11/§12). Provided by the app (from
 * SettingsRepository) and flippable live in the Design Gallery. Each is OR'd with the matching OS
 * signal by the consumer, so a user can opt in even when the system flag is off.
 *
 * - [LocalReduceMotion] — springs collapse to snap()+haptic.
 * - [LocalReduceTransparency] — glass solidifies to an opaque scrim.
 * - [LocalStaticAccent] — the circadian cycle freezes to the indigo anchor (no drift).
 */
val LocalReduceMotion = compositionLocalOf { false }
val LocalReduceTransparency = compositionLocalOf { false }
val LocalStaticAccent = compositionLocalOf { false }
