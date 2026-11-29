package com.universalconverter.core.util

import kotlin.math.pow

object CalculatorEngine {
    fun percentage(value: Double, total: Double) = if (total == 0.0) 0.0 else value * 100.0 / total
    fun gst(amount: Double, rate: Double, add: Boolean): Double = if (add) amount * (1 + rate / 100) else amount / (1 + rate / 100)
    fun discount(price: Double, percent: Double) = price * (1 - percent / 100)
    fun emi(principal: Double, annualRate: Double, months: Int): Double {
        require(principal >= 0 && months > 0)
        val r = annualRate / 1200.0
        return if (r == 0.0) principal / months else principal * r * (1 + r).pow(months) / ((1 + r).pow(months) - 1)
    }
    fun grade(percent: Double): String = when { percent >= 90 -> "A+"; percent >= 80 -> "A"; percent >= 60 -> "B"; percent >= 45 -> "C"; percent >= 25 -> "D"; else -> "Needs improvement" }
}
