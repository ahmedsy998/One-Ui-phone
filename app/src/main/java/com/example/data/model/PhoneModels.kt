package com.example.data.model

import androidx.annotation.StringRes
import com.example.R

enum class CallRecordType {
    OUTGOING,
    INCOMING,
    MISSED,
    REJECTED
}

enum class CallFilter {
    ALL,
    OUTGOING,
    INCOMING,
    MISSED,
    REJECTED
}

enum class CallSortOrder {
    NEWEST,
    OLDEST,
    NAME
}

enum class CallPreviewState {
    INCOMING,
    DIALING,
    RINGING,
    CONNECTED,
    ENDED
}

data class PhoneNumberEntry(
    val number: String,
    val labelType: String = "MOBILE",
)

data class DeviceContact(
    val id: String,
    val displayName: String,
    val phoneNumbers: List<PhoneNumberEntry>,
    val emails: List<String> = emptyList(),
    val photoUri: String? = null,
    val groupName: String? = null,
    val isStarred: Boolean = false,
) {
    val primaryPhone: String
        get() = phoneNumbers.firstOrNull()?.number.orEmpty()
}

data class SimInfo(
    val slotIndex: Int,
    val displayName: String,
    val carrierName: String,
    val subscriptionId: Int,
)

data class CallerBackgroundTheme(
    val id: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    val isAnimatedDefault: Boolean = true,
    val paletteColors: List<Long>,
)

object CallerBackgroundCatalog {
    const val DEFAULT_ID = "aurora_borealis"
    const val DEFAULT_UNKNOWN_ID = "deep_galaxy"

    val all: List<CallerBackgroundTheme> = listOf(
        CallerBackgroundTheme(
            id = "aurora_borealis",
            titleRes = R.string.bg_aurora_borealis,
            descriptionRes = R.string.bg_desc_aurora_borealis,
            paletteColors = listOf(0xFF061A2B, 0xFF0E7490, 0xFF10B981, 0xFF38BDF8),
        ),
        CallerBackgroundTheme(
            id = "deep_galaxy",
            titleRes = R.string.bg_deep_galaxy,
            descriptionRes = R.string.bg_desc_deep_galaxy,
            paletteColors = listOf(0xFF050614, 0xFF1E1B4B, 0xFF4C1D95, 0xFF38BDF8),
        ),
        CallerBackgroundTheme(
            id = "blue_ocean",
            titleRes = R.string.bg_blue_ocean,
            descriptionRes = R.string.bg_desc_blue_ocean,
            paletteColors = listOf(0xFF041C32, 0xFF064663, 0xFF0284C7, 0xFF7DD3FC),
        ),
        CallerBackgroundTheme(
            id = "purple_dream",
            titleRes = R.string.bg_purple_dream,
            descriptionRes = R.string.bg_desc_purple_dream,
            paletteColors = listOf(0xFF1A0933, 0xFF4C1D95, 0xFF9333EA, 0xFFE879F9),
        ),
        CallerBackgroundTheme(
            id = "dark_luxury",
            titleRes = R.string.bg_dark_luxury,
            descriptionRes = R.string.bg_desc_dark_luxury,
            paletteColors = listOf(0xFF09090B, 0xFF1C1917, 0xFFB45309, 0xFFFACC15),
        ),
        CallerBackgroundTheme(
            id = "neon_cyberpunk",
            titleRes = R.string.bg_neon_cyberpunk,
            descriptionRes = R.string.bg_desc_neon_cyberpunk,
            paletteColors = listOf(0xFF090418, 0xFFDB2777, 0xFF06B6D4, 0xFF8B5CF6),
        ),
        CallerBackgroundTheme(
            id = "abstract_blue_waves",
            titleRes = R.string.bg_abstract_blue_waves,
            descriptionRes = R.string.bg_desc_abstract_blue_waves,
            paletteColors = listOf(0xFF0A1931, 0xFF1D4ED8, 0xFF3B82F6, 0xFF93C5FD),
        ),
        CallerBackgroundTheme(
            id = "soft_pink_motion",
            titleRes = R.string.bg_soft_pink_motion,
            descriptionRes = R.string.bg_desc_soft_pink_motion,
            paletteColors = listOf(0xFF2B0F1F, 0xFF9D174D, 0xFFF472B6, 0xFFFDA4AF),
        ),
        CallerBackgroundTheme(
            id = "forest_nature",
            titleRes = R.string.bg_forest_nature,
            descriptionRes = R.string.bg_desc_forest_nature,
            paletteColors = listOf(0xFF052014, 0xFF065F46, 0xFF16A34A, 0xFF86EFAC),
        ),
        CallerBackgroundTheme(
            id = "golden_sunset",
            titleRes = R.string.bg_golden_sunset,
            descriptionRes = R.string.bg_desc_golden_sunset,
            paletteColors = listOf(0xFF2A0D0E, 0xFF9A3412, 0xFFEA580C, 0xFFFDE047),
        ),
        CallerBackgroundTheme(
            id = "crystal_glass",
            titleRes = R.string.bg_crystal_glass,
            descriptionRes = R.string.bg_desc_crystal_glass,
            paletteColors = listOf(0xFF0F172A, 0xFF334155, 0xFF60A5FA, 0xFFE2E8F0),
        ),
        CallerBackgroundTheme(
            id = "cosmic_particles",
            titleRes = R.string.bg_cosmic_particles,
            descriptionRes = R.string.bg_desc_cosmic_particles,
            paletteColors = listOf(0xFF09081A, 0xFF312E81, 0xFF0284C7, 0xFFA5F3FC),
        ),
        CallerBackgroundTheme(
            id = "midnight_stars",
            titleRes = R.string.bg_midnight_stars,
            descriptionRes = R.string.bg_desc_midnight_stars,
            paletteColors = listOf(0xFF020617, 0xFF0F172A, 0xFF1E3A8A, 0xFFE0F2FE),
        ),
        CallerBackgroundTheme(
            id = "liquid_gradient",
            titleRes = R.string.bg_liquid_gradient,
            descriptionRes = R.string.bg_desc_liquid_gradient,
            paletteColors = listOf(0xFF111827, 0xFF2563EB, 0xFF7C3AED, 0xFF06B6D4),
        ),
        CallerBackgroundTheme(
            id = "elegant_minimal",
            titleRes = R.string.bg_elegant_minimal,
            descriptionRes = R.string.bg_desc_elegant_minimal,
            paletteColors = listOf(0xFF101114, 0xFF1E293B, 0xFF4169E1, 0xFF8AA7FF),
        ),
        CallerBackgroundTheme(
            id = "northern_lights",
            titleRes = R.string.bg_northern_lights,
            descriptionRes = R.string.bg_desc_northern_lights,
            paletteColors = listOf(0xFF04131D, 0xFF0F766E, 0xFF34D399, 0xFFA78BFA),
        ),
    )

    fun findById(id: String?): CallerBackgroundTheme =
        all.firstOrNull { it.id == id } ?: all.first()
}
