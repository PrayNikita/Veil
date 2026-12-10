package io.github.praynikita.veil.common.data

data class ExportedTrackerData(
    val type: ExportType,
    val rules: List<TrackerRule>
)