package com.example

import com.example.domain.EvalResult
import com.example.domain.LifeCalculators
import com.example.domain.MathEvaluator
import com.example.domain.NumberToWordsConverter
import com.example.domain.WordLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.util.Calendar

class CalculatorDomainTest {

    @Test
    fun numberToWords_matchesPromptExample() {
        val en = NumberToWordsConverter.convert(BigDecimal("12550"), WordLanguage.ENGLISH)
        val bn = NumberToWordsConverter.convert(BigDecimal("12550"), WordLanguage.BENGALI)
        assertEquals("Twelve Thousand Five Hundred Fifty", en)
        assertEquals("বারো হাজার পাঁচশত পঞ্চাশ", bn)
    }

    @Test
    fun numberToWords_handlesZeroNegativesAndDecimals() {
        assertEquals("Zero", NumberToWordsConverter.convert(BigDecimal.ZERO, WordLanguage.ENGLISH))
        assertEquals("শূন্য", NumberToWordsConverter.convert(BigDecimal.ZERO, WordLanguage.BENGALI))
        assertEquals(
            "Minus Forty Two Point Five",
            NumberToWordsConverter.convert(BigDecimal("-42.5"), WordLanguage.ENGLISH)
        )
        assertEquals(
            "এক লক্ষ",
            NumberToWordsConverter.convert(BigDecimal("100000"), WordLanguage.BENGALI)
        )
        assertEquals(
            "এক কোটি",
            NumberToWordsConverter.convert(BigDecimal("10000000"), WordLanguage.BENGALI)
        )
    }

    @Test
    fun mathEvaluator_handlesStandardAndPercentOperations() {
        val sum = MathEvaluator.evaluate("500 + 200") as EvalResult.Success
        assertEquals("700", sum.formatted)

        val precision = MathEvaluator.evaluate("0.1 + 0.2") as EvalResult.Success
        assertEquals("0.3", precision.formatted)

        val pctAdd = MathEvaluator.evaluate("100 + 10%") as EvalResult.Success
        assertEquals("110", pctAdd.formatted)

        val pctMul = MathEvaluator.evaluate("200 × 15%") as EvalResult.Success
        assertEquals("30", pctMul.formatted)

        val divZero = MathEvaluator.evaluate("42 ÷ 0")
        assertTrue(divZero is EvalResult.Error && divZero.type == EvalResult.ErrorType.DIVIDE_BY_ZERO)
    }

    @Test
    fun discountCalculator_computesFinalAndSavings() {
        val result = LifeCalculators.calculateDiscount("1000", "25")
        assertEquals(0, result.savedAmount.compareTo(BigDecimal("250")))
        assertEquals(0, result.finalPrice.compareTo(BigDecimal("750")))
    }

    @Test
    fun splitBillCalculator_computesTipAndPerPerson() {
        val result = LifeCalculators.calculateSplitBill("1000", 4, "10")
        assertEquals(0, result.tipAmount.compareTo(BigDecimal("100")))
        assertEquals(0, result.grandTotal.compareTo(BigDecimal("1100")))
        assertEquals(0, result.perPerson.compareTo(BigDecimal("275")))
    }

    @Test
    fun ageCalculator_computesExactCalendarAge() {
        val asOf = Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.DECEMBER, 24)
        }
        val age = LifeCalculators.calculateAge(2000, Calendar.OCTOBER, 20, asOf)
        assertNotNull(age)
        assertEquals(26, age!!.years)
        assertEquals(2, age.months)
        assertEquals(4, age.days)

        val futureDob = LifeCalculators.calculateAge(2030, Calendar.JANUARY, 1, asOf)
        assertNull(futureDob)
    }
}
