package com.ceylonexplorer.tourism.core.utils

import androidx.annotation.DrawableRes
import com.ceylonexplorer.tourism.R

/**
 * Maps destination IDs or image references to bundled local high-resolution photographs.
 * Enables 100% offline, zero-latency image display for all 25 tourist destinations.
 */
object DestinationImageResolver {

    /**
     * Resolves a destination ID or image reference key to a bundled local drawable resource.
     * Returns null if no bundled image matches or if the reference is an external URL.
     */
    @DrawableRes
    fun getDrawableForDestination(destinationIdOrRef: String?): Int? {
        if (destinationIdOrRef.isNullOrBlank()) return null

        val trimmed = destinationIdOrRef.trim().lowercase()

        // Skip remote web URLs
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") ||
            trimmed.startsWith("file://") || trimmed.startsWith("content://")
        ) {
            return null
        }

        // Normalize key (strip prefix or file extension if present)
        val normalized = trimmed
            .removePrefix("dest_")
            .removeSuffix(".webp")
            .removeSuffix(".jpg")
            .removeSuffix(".jpeg")
            .removeSuffix(".png")

        return when (normalized) {
            "sigiriya" -> R.drawable.dest_sigiriya
            "temple_tooth", "temple_of_tooth", "dalada_maligawa" -> R.drawable.dest_temple_tooth
            "nine_arch_bridge", "nine_arch", "demodara" -> R.drawable.dest_nine_arch_bridge
            "ella_rock" -> R.drawable.dest_ella_rock
            "little_adams_peak", "little_adam_peak" -> R.drawable.dest_little_adams_peak
            "horton_plains" -> R.drawable.dest_horton_plains
            "worlds_end", "world_end" -> R.drawable.dest_worlds_end
            "yala_national_park", "yala" -> R.drawable.dest_yala_national_park
            "udawalawe_park", "udawalawe" -> R.drawable.dest_udawalawe_park
            "mirissa_beach", "mirissa" -> R.drawable.dest_mirissa_beach
            "unawatuna_beach", "unawatuna" -> R.drawable.dest_unawatuna_beach
            "galle_fort", "galle" -> R.drawable.dest_galle_fort
            "dambulla_cave_temple", "dambulla" -> R.drawable.dest_dambulla_cave_temple
            "polonnaruwa_city", "polonnaruwa" -> R.drawable.dest_polonnaruwa_city
            "anuradhapura_city", "anuradhapura" -> R.drawable.dest_anuradhapura_city
            "nuwara_eliya" -> R.drawable.dest_nuwara_eliya
            "gregory_lake", "lake_gregory" -> R.drawable.dest_gregory_lake
            "ravana_falls", "ravana_ella" -> R.drawable.dest_ravana_falls
            "diyaluma_falls", "diyaluma" -> R.drawable.dest_diyaluma_falls
            "hikkaduwa_beach", "hikkaduwa" -> R.drawable.dest_hikkaduwa_beach
            "arugam_bay" -> R.drawable.dest_arugam_bay
            "pigeon_island" -> R.drawable.dest_pigeon_island
            "sinharaja_forest", "sinharaja" -> R.drawable.dest_sinharaja_forest
            "pinnawala_orphanage", "pinnawala" -> R.drawable.dest_pinnawala_orphanage
            "ambuluwawa_tower", "ambuluwawa" -> R.drawable.dest_ambuluwawa_tower
            else -> null
        }
    }
}

