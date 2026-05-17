package com.apex.trader.util

import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility functions for formatting financial data.
 */
object FormatUtils {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    private val priceFormat = DecimalFormat("#,##0.00")
    private val cryptoPriceFormat = DecimalFormat("#,##0.00")
    private val percentFormat = DecimalFormat("0.00")
    private val quantityFormat = DecimalFormat("#,##0.####")

    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US)
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    /**
     * Format a value as USD currency string.
     * e.g. 124340.20 → "$124,340.20"
     */
    fun formatCurrency(value: Double): String = currencyFormat.format(value)

    /**
     * Format a price with commas and 2 decimal places.
     * e.g. 64230.50 → "64,230.50"
     */
    fun formatPrice(value: Double): String = priceFormat.format(value)

    /**
     * Format a percentage value.
     * e.g. 2.15 → "2.15%"
     */
    fun formatPercent(value: Double): String = "${percentFormat.format(value)}%"

    /**
     * Format PnL with sign and color hint.
     * e.g. 450.00 → "+$450.00", -120.50 → "-$120.50"
     */
    fun formatPnl(value: Double): String {
        val prefix = if (value >= 0) "+" else ""
        return "$prefix${currencyFormat.format(value)}"
    }

    /**
     * Format a quantity.
     */
    fun formatQuantity(value: Double): String = quantityFormat.format(value)

    /**
     * Format a quantity as integer.
     */
    fun formatQuantity(value: Int): String = NumberFormat.getIntegerInstance().format(value)

    /**
     * Format a timestamp as date+time.
     */
    fun formatDateTime(timestamp: Long): String = dateTimeFormat.format(Date(timestamp))

    /**
     * Format a timestamp as date only.
     */
    fun formatDate(timestamp: Long): String = dateFormat.format(Date(timestamp))

    /**
     * Format a timestamp as time only.
     */
    fun formatTime(timestamp: Long): String = timeFormat.format(Date(timestamp))

    /**
     * Format a timestamp as relative time (e.g. "2h ago", "3d ago") or date.
     */
    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        return when {
            diff < 60_000 -> "Just now"
            diff < 3_600_000 -> "${diff / 60_000}m ago"
            diff < 86_400_000 -> "${diff / 3_600_000}h ago"
            diff < 604_800_000 -> "${diff / 86_400_000}d ago"
            else -> formatDate(timestamp)
        }
    }
}
