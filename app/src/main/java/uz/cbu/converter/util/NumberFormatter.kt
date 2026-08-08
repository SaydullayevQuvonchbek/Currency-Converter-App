package uz.cbu.converter.util

import java.text.DecimalFormat

object NumberFormatter {
    fun formatRate(rate: String): String {
        return try {
            val amount = rate.toDouble()
            val formatter = DecimalFormat("#,##0.00")
            formatter.format(amount)
        } catch (e: Exception) {
            rate
        }
    }

    fun formatDiff(diff: String): String {
        return try {
            val value = diff.toDouble()
            when {
                value > 0 -> "+$diff ↑"
                value < 0 -> "$diff ↓"
                else -> diff
            }
        } catch (e: Exception) {
            diff
        }
    }
}
