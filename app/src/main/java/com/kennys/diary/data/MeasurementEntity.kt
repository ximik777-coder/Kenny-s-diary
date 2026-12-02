package com.kennys.diary.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MeasurementPeriod(val label: String) {
    MORNING("Утро"),
    EVENING("Вечер"),
    DAY("День")
}

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val period: String,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val note: String,
    val createdAt: Long
) {
    val periodEnum: MeasurementPeriod
        get() = runCatching { MeasurementPeriod.valueOf(period) }.getOrDefault(MeasurementPeriod.DAY)
}
