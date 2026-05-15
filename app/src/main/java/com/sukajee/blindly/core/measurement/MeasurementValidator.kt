package com.sukajee.blindly.core.measurement

object MeasurementValidator {

    private const val WARNING_DIFFERENCE_SIXTEENTHS = 4
    // 4/16 = 1/4 inch

    fun validateInsideMount(measurement: WindowMeasurement): List<String> {
        val warnings = mutableListOf<String>()

        if (measurement.topWidth == null) warnings += "Top width is missing."
        if (measurement.middleWidth == null) warnings += "Middle width is missing."
        if (measurement.bottomWidth == null) warnings += "Bottom width is missing."

        if (measurement.leftHeight == null) warnings += "Left height is missing."
        if (measurement.centerHeight == null) warnings += "Center height is missing."
        if (measurement.rightHeight == null) warnings += "Right height is missing."

        if (measurement.depth == null) {
            warnings += "Depth is missing. Inside mount may not work without enough depth."
        }

        val widths = listOfNotNull(
            measurement.topWidth,
            measurement.middleWidth,
            measurement.bottomWidth
        )

        if (widths.size >= 2) {
            val min = widths.minOf { it.totalSixteenths }
            val max = widths.maxOf { it.totalSixteenths }

            if (max - min > WARNING_DIFFERENCE_SIXTEENTHS) {
                warnings += "Width varies by more than 1/4 inch. Re-measure before ordering."
            }
        }

        val heights = listOfNotNull(
            measurement.leftHeight,
            measurement.centerHeight,
            measurement.rightHeight
        )

        if (heights.size >= 2) {
            val min = heights.minOf { it.totalSixteenths }
            val max = heights.maxOf { it.totalSixteenths }

            if (max - min > WARNING_DIFFERENCE_SIXTEENTHS) {
                warnings += "Height varies by more than 1/4 inch. Re-measure before ordering."
            }
        }

        return warnings
    }
}