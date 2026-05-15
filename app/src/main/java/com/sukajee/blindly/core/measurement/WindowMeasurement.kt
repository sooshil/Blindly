package com.sukajee.blindly.core.measurement

data class WindowMeasurement(
    val topWidth: MeasurementValue? = null,
    val middleWidth: MeasurementValue? = null,
    val bottomWidth: MeasurementValue? = null,

    val leftHeight: MeasurementValue? = null,
    val centerHeight: MeasurementValue? = null,
    val rightHeight: MeasurementValue? = null,

    val depth: MeasurementValue? = null
)