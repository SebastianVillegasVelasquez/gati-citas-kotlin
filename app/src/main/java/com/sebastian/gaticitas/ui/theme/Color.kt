package com.sebastian.gaticitas.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Derived from docs/design tokens.json (renamed to English). Keep both in sync.

internal val PrimaryLight = Color(0xFF8E3B59)
internal val OnPrimaryLight = Color(0xFFFFFFFF)
internal val PrimaryContainerLight = Color(0xFFFFD9E3)
internal val OnPrimaryContainerLight = Color(0xFF3D0A1F)
internal val InversePrimaryLight = Color(0xFFFFB1C8)
internal val SecondaryLight = Color(0xFF7D4E1E)
internal val OnSecondaryLight = Color(0xFFFFFFFF)
internal val SecondaryContainerLight = Color(0xFFFFDDBA)
internal val OnSecondaryContainerLight = Color(0xFF2E1800)
internal val TertiaryLight = Color(0xFF2F6B55)
internal val OnTertiaryLight = Color(0xFFFFFFFF)
internal val TertiaryContainerLight = Color(0xFFC9EEDD)
internal val OnTertiaryContainerLight = Color(0xFF00291C)
internal val ErrorLight = Color(0xFFB3261E)
internal val OnErrorLight = Color(0xFFFFFFFF)
internal val ErrorContainerLight = Color(0xFFFFDAD6)
internal val OnErrorContainerLight = Color(0xFF410E0B)
internal val BackgroundLight = Color(0xFFFFF8F5)
internal val OnBackgroundLight = Color(0xFF2A2022)
internal val SurfaceLight = Color(0xFFFFF8F5)
internal val OnSurfaceLight = Color(0xFF2A2022)
internal val SurfaceVariantLight = Color(0xFFF3E3E4)
internal val OnSurfaceVariantLight = Color(0xFF5B4A4E)
internal val SurfaceTintLight = Color(0xFF8E3B59)
internal val SurfaceBrightLight = Color(0xFFFFF8F5)
internal val SurfaceDimLight = Color(0xFFE8D5D5)
internal val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
internal val SurfaceContainerLowLight = Color(0xFFFFF1EE)
internal val SurfaceContainerLight = Color(0xFFFBEAE8)
internal val SurfaceContainerHighLight = Color(0xFFF6E3E2)
internal val SurfaceContainerHighestLight = Color(0xFFF0DCDC)
internal val InverseSurfaceLight = Color(0xFF3A2F31)
internal val InverseOnSurfaceLight = Color(0xFFFFEDEE)
internal val OutlineLight = Color(0xFF8A7478)
internal val OutlineVariantLight = Color(0xFFDDC9CC)
internal val ScrimLight = Color(0xFF000000)
internal val StatusPendingLight = Color(0xFFFFEDB0)
internal val OnStatusPendingLight = Color(0xFF4A3800)
internal val StatusConfirmedLight = Color(0xFFCFE4FA)
internal val OnStatusConfirmedLight = Color(0xFF143A5C)
internal val StatusCompletedLight = Color(0xFFC9EEDD)
internal val OnStatusCompletedLight = Color(0xFF0B4531)
internal val StatusCancelledLight = Color(0xFFE6DADA)
internal val OnStatusCancelledLight = Color(0xFF54464A)
internal val PrimaryDark = Color(0xFFFFB1C8)
internal val OnPrimaryDark = Color(0xFF561A33)
internal val PrimaryContainerDark = Color(0xFF722C48)
internal val OnPrimaryContainerDark = Color(0xFFFFD9E3)
internal val InversePrimaryDark = Color(0xFF8E3B59)
internal val SecondaryDark = Color(0xFFF6BB86)
internal val OnSecondaryDark = Color(0xFF482900)
internal val SecondaryContainerDark = Color(0xFF633D10)
internal val OnSecondaryContainerDark = Color(0xFFFFDDBA)
internal val TertiaryDark = Color(0xFF9AD3BA)
internal val OnTertiaryDark = Color(0xFF003828)
internal val TertiaryContainerDark = Color(0xFF14503D)
internal val OnTertiaryContainerDark = Color(0xFFC9EEDD)
internal val ErrorDark = Color(0xFFFFB4AB)
internal val OnErrorDark = Color(0xFF690005)
internal val ErrorContainerDark = Color(0xFF8C1D18)
internal val OnErrorContainerDark = Color(0xFFFFDAD6)
internal val BackgroundDark = Color(0xFF1C1517)
internal val OnBackgroundDark = Color(0xFFF3E4E5)
internal val SurfaceDark = Color(0xFF1C1517)
internal val OnSurfaceDark = Color(0xFFF3E4E5)
internal val SurfaceVariantDark = Color(0xFF554649)
internal val OnSurfaceVariantDark = Color(0xFFD9C4C8)
internal val SurfaceTintDark = Color(0xFFFFB1C8)
internal val SurfaceBrightDark = Color(0xFF433A3C)
internal val SurfaceDimDark = Color(0xFF1C1517)
internal val SurfaceContainerLowestDark = Color(0xFF161012)
internal val SurfaceContainerLowDark = Color(0xFF251D1F)
internal val SurfaceContainerDark = Color(0xFF2A2123)
internal val SurfaceContainerHighDark = Color(0xFF352B2D)
internal val SurfaceContainerHighestDark = Color(0xFF403538)
internal val InverseSurfaceDark = Color(0xFFF3E4E5)
internal val InverseOnSurfaceDark = Color(0xFF3A2F31)
internal val OutlineDark = Color(0xFFA58E93)
internal val OutlineVariantDark = Color(0xFF554649)
internal val ScrimDark = Color(0xFF000000)
internal val StatusPendingDark = Color(0xFF4F4216)
internal val OnStatusPendingDark = Color(0xFFFFEDB0)
internal val StatusConfirmedDark = Color(0xFF1F4566)
internal val OnStatusConfirmedDark = Color(0xFFCFE4FA)
internal val StatusCompletedDark = Color(0xFF14503D)
internal val OnStatusCompletedDark = Color(0xFFC9EEDD)
internal val StatusCancelledDark = Color(0xFF403538)
internal val OnStatusCancelledDark = Color(0xFFD9C4C8)

/** Container and content colors of an appointment status. */
@Immutable
data class ColorPair(
    val container: Color,
    val content: Color,
)

/** Material 3 has no roles for these four statuses. */
@Immutable
data class StatusColors(
    val pending: ColorPair,
    val confirmed: ColorPair,
    val completed: ColorPair,
    val cancelled: ColorPair,
)

internal val StatusColorsLight =
    StatusColors(
        pending = ColorPair(StatusPendingLight, OnStatusPendingLight),
        confirmed = ColorPair(StatusConfirmedLight, OnStatusConfirmedLight),
        completed = ColorPair(StatusCompletedLight, OnStatusCompletedLight),
        cancelled = ColorPair(StatusCancelledLight, OnStatusCancelledLight),
    )

internal val StatusColorsDark =
    StatusColors(
        pending = ColorPair(StatusPendingDark, OnStatusPendingDark),
        confirmed = ColorPair(StatusConfirmedDark, OnStatusConfirmedDark),
        completed = ColorPair(StatusCompletedDark, OnStatusCompletedDark),
        cancelled = ColorPair(StatusCancelledDark, OnStatusCancelledDark),
    )

val LocalStatusColors = staticCompositionLocalOf { StatusColorsLight }
