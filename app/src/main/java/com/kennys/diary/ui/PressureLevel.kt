package com.kennys.diary.ui

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.kennys.diary.R
import com.kennys.diary.ui.theme.GreenOk
import com.kennys.diary.ui.theme.RedHigh
import com.kennys.diary.ui.theme.YellowWarn

enum class PressureLevel(
    val color: Color,
    val phrase: String,
    @DrawableRes val image: Int
) {
    GOOD(
        GreenOk,
        "Ммм-мф-мф! (Давление в норме — Кенни жив!)",
        R.drawable.kenny_good
    ),
    ELEVATED(
        YellowWarn,
        "Мф-мф! (Чуть повышено, следим по приборам!)",
        R.drawable.kenny_measure
    ),
    HIGH(
        RedHigh,
        "Мф-мф-мфф! (Высоковато, отдохни и запиши!)",
        R.drawable.kenny_measure
    );

    companion object {
        fun from(systolic: Int, diastolic: Int): PressureLevel = when {
            systolic >= 150 || diastolic >= 90 -> HIGH
            systolic >= 130 || diastolic >= 80 -> ELEVATED
            else -> GOOD
        }
    }
}
