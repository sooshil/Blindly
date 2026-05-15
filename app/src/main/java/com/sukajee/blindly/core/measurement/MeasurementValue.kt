package com.sukajee.blindly.core.measurement

/**
 * Stores inch measurements as total sixteenths.
 *
 * Example:
 * 35 1/4" = 35 * 16 + 4 = 564
 */
data class MeasurementValue(
    val totalSixteenths: Int
) {
    init {
        require(totalSixteenths >= 0) {
            "Measurement cannot be negative."
        }
    }

    val wholeInches: Int
        get() = totalSixteenths / 16

    val fractionSixteenths: Int
        get() = totalSixteenths % 16

    fun displayText(): String {
        if (totalSixteenths == 0) return "0\""

        val whole = wholeInches
        val fraction = formatFraction(fractionSixteenths)

        return when {
            whole > 0 && fraction != null -> "$whole $fraction\""
            whole > 0 -> "$whole\""
            fraction != null -> "$fraction\""
            else -> "0\""
        }
    }

    companion object {
        fun fromWholeAndFraction(
            wholeInches: Int,
            fractionSixteenths: Int
        ): MeasurementValue {
            return MeasurementValue(
                totalSixteenths = wholeInches * 16 + fractionSixteenths
            )
        }

        fun formatFraction(sixteenths: Int): String? {
            return when (sixteenths) {
                0 -> null
                1 -> "1/16"
                2 -> "1/8"
                3 -> "3/16"
                4 -> "1/4"
                5 -> "5/16"
                6 -> "3/8"
                7 -> "7/16"
                8 -> "1/2"
                9 -> "9/16"
                10 -> "5/8"
                11 -> "11/16"
                12 -> "3/4"
                13 -> "13/16"
                14 -> "7/8"
                15 -> "15/16"
                else -> null
            }
        }
    }
}