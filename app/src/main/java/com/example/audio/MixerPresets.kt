package com.example.audio

import com.example.data.MixerStateEntity

object MixerPresets {
    val ALL_NAMES = listOf("JAZZ", "POP", "ROCK", "COUNTRY", "MORLAM", "LIVE", "CONCERT")

    fun forName(name: String, base: MixerStateEntity = MixerStateEntity()): MixerStateEntity {
        return when (name.uppercase()) {
            "JAZZ" -> base.copy(
                presetName = "JAZZ",
                bass = 0.56f, mid = 0.58f, treble = 0.54f,
                echo = 0.22f, reverb = 0.45f, delay = 0.16f
            )
            "POP" -> base.copy(
                presetName = "POP",
                bass = 0.62f, mid = 0.54f, treble = 0.68f,
                echo = 0.30f, reverb = 0.36f, delay = 0.20f
            )
            "ROCK" -> base.copy(
                presetName = "ROCK",
                bass = 0.78f, mid = 0.48f, treble = 0.74f,
                echo = 0.24f, reverb = 0.32f, delay = 0.18f
            )
            "COUNTRY" -> base.copy(
                presetName = "COUNTRY",
                bass = 0.54f, mid = 0.66f, treble = 0.62f,
                echo = 0.38f, reverb = 0.34f, delay = 0.28f
            )
            "MORLAM" -> base.copy(
                presetName = "MORLAM",
                bass = 0.84f, mid = 0.62f, treble = 0.76f,
                echo = 0.48f, reverb = 0.44f, delay = 0.38f
            )
            "LIVE" -> base.copy(
                presetName = "LIVE",
                bass = 0.64f, mid = 0.58f, treble = 0.64f,
                echo = 0.42f, reverb = 0.52f, delay = 0.30f
            )
            "CONCERT" -> base.copy(
                presetName = "CONCERT",
                bass = 0.82f, mid = 0.56f, treble = 0.72f,
                echo = 0.58f, reverb = 0.78f, delay = 0.46f
            )
            else -> base
        }
    }
}
