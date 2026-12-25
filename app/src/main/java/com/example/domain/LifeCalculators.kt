package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class DiscountBreakdown(
    val originalPrice: BigDecimal,
    val discountPercent: BigDecimal,
    val savedAmount: BigDecimal,
    val finalPrice: BigDecimal
)

data class SplitBillBreakdown(
    val totalBill: BigDecimal,
    val tipPercent: BigDecimal,
    val tipAmount: BigDecimal,
    val grandTotal: BigDecimal,
    val friendsCount: Int,
    val perPerson: BigDecimal
)

data class AgeBreakdown(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalMonths: Long,
    val totalWeeks: Long,
    val totalDays: Long,
    val nextBirthdayMonths: Int,
    val nextBirthdayDays: Int,
    val birthDayOfWeek: String,
    val nextBirthdayDayOfWeek: String,
    val isBirthdayToday: Boolean
)

object LifeCalculators {

    fun calculateDiscount(originalPriceRaw: String, discountPercentRaw: String): DiscountBreakdown {
        val original = originalPriceRaw.replace(",", "").toBigDecimalOrNull()
            ?.coerceAtLeast(BigDecimal.ZERO) ?: BigDecimal.ZERO
        val percent = discountPercentRaw.replace(",", "").toBigDecimalOrNull()
            ?.coerceIn(BigDecimal.ZERO, BigDecimal(100)) ?: BigDecimal.ZERO

        val saved = original.multiply(percent)
            .divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
        val finalPrice = original.subtract(saved).coerceAtLeast(BigDecimal.ZERO)
            .setScale(2, RoundingMode.HALF_UP)

        return DiscountBreakdown(
            originalPrice = MathEvaluator.normalize(original),
            discountPercent = MathEvaluator.normalize(percent),
            savedAmount = MathEvaluator.normalize(saved),
            finalPrice = MathEvaluator.normalize(finalPrice)
        )
    }

    fun calculateSplitBill(
        totalBillRaw: String,
        friendsCount: Int,
        tipPercentRaw: String
    ): SplitBillBreakdown {
        val bill = totalBillRaw.replace(",", "").toBigDecimalOrNull()
            ?.coerceAtLeast(BigDecimal.ZERO) ?: BigDecimal.ZERO
        val safeFriends = friendsCount.coerceAtLeast(1)
        val tipPct = tipPercentRaw.replace(",", "").toBigDecimalOrNull()
            ?.coerceIn(BigDecimal.ZERO, BigDecimal(100)) ?: BigDecimal.ZERO

        val tipAmount = bill.multiply(tipPct)
            .divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
        val grandTotal = bill.add(tipAmount).setScale(2, RoundingMode.HALF_UP)
        val perPerson = grandTotal.divide(BigDecimal(safeFriends), 2, RoundingMode.HALF_UP)

        return SplitBillBreakdown(
            totalBill = MathEvaluator.normalize(bill),
            tipPercent = MathEvaluator.normalize(tipPct),
            tipAmount = MathEvaluator.normalize(tipAmount),
            grandTotal = MathEvaluator.normalize(grandTotal),
            friendsCount = safeFriends,
            perPerson = MathEvaluator.normalize(perPerson)
        )
    }

    /**
     * Exact calendar age calculation using UTC-normalized midnight dates so DatePicker millis
     * never suffer timezone day-shift bugs.
     */
    fun calculateAge(dobYear: Int, dobMonth0: Int, dobDay: Int, asOfCal: Calendar): AgeBreakdown? {
        val dob = Calendar.getInstance().apply {
            clear()
            set(dobYear, dobMonth0, dobDay, 0, 0, 0)
        }
        val target = Calendar.getInstance().apply {
            clear()
            set(
                asOfCal.get(Calendar.YEAR),
                asOfCal.get(Calendar.MONTH),
                asOfCal.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
        }

        if (dob.after(target)) return null

        var years = target.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
        var months = target.get(Calendar.MONTH) - dob.get(Calendar.MONTH)
        var days = target.get(Calendar.DAY_OF_MONTH) - dob.get(Calendar.DAY_OF_MONTH)

        if (days < 0) {
            months -= 1
            val prevMonth = (target.clone() as Calendar).apply {
                add(Calendar.MONTH, -1)
            }
            days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        if (months < 0) {
            years -= 1
            months += 12
        }

        val diffMillis = target.timeInMillis - dob.timeInMillis
        val totalDays = TimeUnit.MILLISECONDS.toDays(diffMillis).coerceAtLeast(0L)
        val totalWeeks = totalDays / 7L
        val totalMonths = (years.toLong() * 12L) + months.toLong()

        val dayFormatter = SimpleDateFormat("EEEE", Locale.getDefault())
        val birthDayOfWeek = dayFormatter.format(dob.time)

        val isBirthdayToday =
            target.get(Calendar.MONTH) == dob.get(Calendar.MONTH) &&
                target.get(Calendar.DAY_OF_MONTH) == dob.get(Calendar.DAY_OF_MONTH)

        val nextBirthday = Calendar.getInstance().apply {
            clear()
            val candidateYear = target.get(Calendar.YEAR)
            set(candidateYear, dobMonth0, dobDay, 0, 0, 0)
            // Handle Feb 29 on non-leap years safely by clamping to Feb 28
            if (get(Calendar.MONTH) != dobMonth0) {
                set(candidateYear, dobMonth0, 28, 0, 0, 0)
            }
            if (!after(target) && !isBirthdayToday) {
                val nextYr = candidateYear + 1
                clear()
                set(nextYr, dobMonth0, dobDay, 0, 0, 0)
                if (get(Calendar.MONTH) != dobMonth0) {
                    set(nextYr, dobMonth0, 28, 0, 0, 0)
                }
            }
        }

        var nbMonths = 0
        var nbDays = 0
        if (!isBirthdayToday) {
            nbMonths = (nextBirthday.get(Calendar.YEAR) - target.get(Calendar.YEAR)) * 12 +
                (nextBirthday.get(Calendar.MONTH) - target.get(Calendar.MONTH))
            nbDays = nextBirthday.get(Calendar.DAY_OF_MONTH) - target.get(Calendar.DAY_OF_MONTH)
            if (nbDays < 0) {
                nbMonths -= 1
                val prev = (nextBirthday.clone() as Calendar).apply {
                    add(Calendar.MONTH, -1)
                }
                nbDays += prev.getActualMaximum(Calendar.DAY_OF_MONTH)
            }
        }

        return AgeBreakdown(
            years = years,
            months = months,
            days = days,
            totalMonths = totalMonths,
            totalWeeks = totalWeeks,
            totalDays = totalDays,
            nextBirthdayMonths = nbMonths.coerceAtLeast(0),
            nextBirthdayDays = nbDays.coerceAtLeast(0),
            birthDayOfWeek = birthDayOfWeek,
            nextBirthdayDayOfWeek = dayFormatter.format(nextBirthday.time),
            isBirthdayToday = isBirthdayToday
        )
    }
}
