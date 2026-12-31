package com.tokodata.analytics.util

import com.tokodata.analytics.data.model.CurrencyOption
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val idSymbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    fun formatMoneyCompact(amountIdr: Double, currency: CurrencyOption = CurrencyOption.IDR): String {
        val converted = amountIdr * currency.rateFromIdr
        val absVal = abs(converted)
        val sign = if (converted < 0) "-" else ""
        return when (currency) {
            CurrencyOption.IDR -> when {
                absVal >= 1_000_000_000_000.0 -> "${sign}Rp${df1(absVal / 1_000_000_000_000.0)} T"
                absVal >= 1_000_000_000.0 -> "${sign}Rp${df1(absVal / 1_000_000_000.0)} M"
                absVal >= 1_000_000.0 -> "${sign}Rp${df1(absVal / 1_000_000.0)} Jt"
                absVal >= 1_000.0 -> "${sign}Rp${df0(absVal / 1_000.0)} Rb"
                else -> "${sign}Rp${df0(absVal)}"
            }
            else -> when {
                absVal >= 1_000_000_000.0 -> "${sign}${currency.symbol}${df1En(absVal / 1_000_000_000.0)}B"
                absVal >= 1_000_000.0 -> "${sign}${currency.symbol}${df1En(absVal / 1_000_000.0)}M"
                absVal >= 1_000.0 -> "${sign}${currency.symbol}${df1En(absVal / 1_000.0)}K"
                else -> "${sign}${currency.symbol}${df0En(absVal)}"
            }
        }
    }

    fun formatMoneyFull(amountIdr: Double, currency: CurrencyOption = CurrencyOption.IDR): String {
        val converted = amountIdr * currency.rateFromIdr
        return when (currency) {
            CurrencyOption.IDR -> "Rp${DecimalFormat("#,##0", idSymbols).format(converted)}"
            else -> "${currency.symbol}${DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US)).format(converted)}"
        }
    }

    fun formatCountCompact(count: Long): String {
        val absVal = abs(count)
        val sign = if (count < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000L -> "${sign}${df1En(absVal / 1_000_000_000.0)}B"
            absVal >= 1_000_000L -> "${sign}${df1En(absVal / 1_000_000.0)}Jt"
            absVal >= 1_000L -> "${sign}${df1En(absVal / 1_000.0)}Rb"
            else -> "$count"
        }
    }

    fun formatGrowth(pct: Double): String {
        val sign = if (pct >= 0) "+" else ""
        return "$sign${df1En(pct)}%"
    }

    fun formatPct(pct: Double): String = "${df1En(pct)}%"

    fun formatDuration(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return if (m > 0) "${m}m ${s}d" else "${s}d"
    }

    fun formatMinutes(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}j ${m}m"
            h > 0 -> "${h}j"
            else -> "${m}m"
        }
    }

    private fun df1(v: Double): String = DecimalFormat("0.0", idSymbols).format(v).removeSuffix(",0")
    private fun df0(v: Double): String = DecimalFormat("0", idSymbols).format(v)
    private fun df1En(v: Double): String = DecimalFormat("0.0", DecimalFormatSymbols(Locale.US)).format(v).removeSuffix(".0")
    private fun df0En(v: Double): String = DecimalFormat("0", DecimalFormatSymbols(Locale.US)).format(v)
}
