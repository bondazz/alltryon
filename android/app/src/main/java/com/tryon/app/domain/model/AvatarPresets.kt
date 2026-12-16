package com.tryon.app.domain.model

import com.tryon.app.R

object AvatarPresets {
    val presets = listOf(
        R.drawable.avatar_preset_01,
        R.drawable.avatar_preset_02,
        R.drawable.avatar_preset_03,
        R.drawable.avatar_preset_04,
        R.drawable.avatar_preset_05,
        R.drawable.avatar_preset_06,
        R.drawable.avatar_preset_07,
        R.drawable.avatar_preset_08,
        R.drawable.avatar_preset_09,
        R.drawable.avatar_preset_10,
        R.drawable.avatar_preset_11,
        R.drawable.avatar_preset_12
    )

    fun getDrawableForIndex(index: Int): Int {
        val safeIndex = (index - 1).coerceIn(0, presets.size - 1)
        return presets[safeIndex]
    }
}

