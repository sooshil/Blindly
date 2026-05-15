package com.sukajee.blindly.core.measurement

data class InsideMountSuggestion(
    val suggestedWidth: MeasurementValue?,
    val suggestedHeight: MeasurementValue?
)

object InsideMountCalculator {

    /**
     * For inside mount:
     * - Use the narrowest width.
     * - Use the tallest height.
     *
     * Important:
     * Some vendors want exact opening size and make their own deductions.
     * This is only a helper suggestion.
     */
    fun calculate(measurement: WindowMeasurement): InsideMountSuggestion {
        val widths = listOfNotNull(
            measurement.topWidth,
            measurement.middleWidth,
            measurement.bottomWidth
        )

        val heights = listOfNotNull(
            measurement.leftHeight,
            measurement.centerHeight,
            measurement.rightHeight
        )

        return InsideMountSuggestion(
            suggestedWidth = widths.minByOrNull { it.totalSixteenths },
            suggestedHeight = heights.maxByOrNull { it.totalSixteenths }
        )
    }
}