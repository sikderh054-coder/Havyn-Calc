package com.example.domain

import java.math.BigDecimal
import java.math.BigInteger

enum class WordLanguage {
    ENGLISH,
    BENGALI
}

object NumberToWordsConverter {

    private val enOnes = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val enTens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    private val enScales = arrayOf("", "Thousand", "Million", "Billion", "Trillion", "Quadrillion")

    private val enDigits = arrayOf(
        "Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine"
    )

    // Standard Bengali words 0..99
    private val bnZeroToNinetyNine = arrayOf(
        "শূন্য", "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়",
        "দশ", "এগারো", "বারো", "তেরো", "চৌদ্দ", "পনেরো", "ষোল", "সতেরো", "আঠারো", "উনিশ",
        "বিশ", "একুশ", "বাইশ", "তেইশ", "চব্বিশ", "পঁচিশ", "ছাব্বিশ", "সাতাশ", "আটাশ", "ঊনত্রিশ",
        "ত্রিশ", "একত্রিশ", "বত্রিশ", "তেত্রিশ", "চৌত্রিশ", "পঁয়ত্রিশ", "ছত্রিশ", "সাঁইত্রিশ", "আটত্রিশ", "ঊনচল্লিশ",
        "চল্লিশ", "একচল্লিশ", "বিয়াল্লিশ", "তেতাল্লিশ", "চুয়াল্লিশ", "পঁয়তাল্লিশ", "ছেচল্লিশ", "সাতচল্লিশ", "আটচল্লিশ", "ঊনপঞ্চাশ",
        "পঞ্চাশ", "একান্ন", "বায়ান্ন", "তিপ্পান্ন", "চুয়ান্ন", "পঞ্চান্ন", "ছাপ্পান্ন", "সাতান্ন", "আটান্ন", "ঊনষাট",
        "ষাট", "একষট্টি", "বাষট্টি", "তেষট্টি", "চৌষট্টি", "পঁয়ষট্টি", "ছেষট্টি", "সাতষট্টি", "আটষট্টি", "ঊনসত্তর",
        "সত্তর", "একাত্তর", "বাহাত্তর", "তিয়াত্তর", "চুয়াত্তর", "পঁচাত্তর", "ছিয়াত্তর", "সাতাত্তর", "আটাত্তর", "ঊনআশি",
        "আশি", "একাশি", "বিরাশি", "তিরাশি", "চুরাশি", "পঁচাশি", "ছিয়াশি", "সাতাশি", "আটাশি", "ঊননব্বই",
        "নব্বই", "একানব্বই", "বিরানব্বই", "তিরানব্বই", "চুরানব্বই", "পঁচানব্বই", "ছিয়ানব্বই", "সাতানব্বই", "আটানব্বই", "নিরানব্বই"
    )

    fun convert(value: BigDecimal, language: WordLanguage): String {
        return when (language) {
            WordLanguage.ENGLISH -> toEnglish(value)
            WordLanguage.BENGALI -> toBengali(value)
        }
    }

    fun convert(rawNumber: String, language: WordLanguage): String {
        val cleaned = rawNumber.replace(",", "").trim()
        if (cleaned.isEmpty() || cleaned == "-" || cleaned == ".") {
            return if (language == WordLanguage.ENGLISH) "Zero" else "শূন্য"
        }
        val decimal = cleaned.toBigDecimalOrNull() ?: return ""
        return convert(decimal, language)
    }

    fun toEnglish(value: BigDecimal): String {
        val normalized = MathEvaluator.normalize(value)
        if (normalized.compareTo(BigDecimal.ZERO) == 0) return "Zero"

        val isNegative = normalized.signum() < 0
        val plain = normalized.abs().toPlainString()
        val parts = plain.split(".")
        val intPart = BigInteger(parts[0])

        val intWords = if (intPart == BigInteger.ZERO) {
            "Zero"
        } else {
            integerToEnglish(intPart)
        }

        val sb = StringBuilder()
        if (isNegative) sb.append("Minus ")
        sb.append(intWords)

        if (parts.size == 2) {
            val frac = parts[1].take(6).trimEnd('0')
            if (frac.isNotEmpty()) {
                sb.append(" Point")
                for (ch in frac) {
                    val digit = ch - '0'
                    if (digit in 0..9) {
                        sb.append(' ').append(enDigits[digit])
                    }
                }
            }
        }
        return sb.toString().trim()
    }

    fun toBengali(value: BigDecimal): String {
        val normalized = MathEvaluator.normalize(value)
        if (normalized.compareTo(BigDecimal.ZERO) == 0) return bnZeroToNinetyNine[0]

        val isNegative = normalized.signum() < 0
        val plain = normalized.abs().toPlainString()
        val parts = plain.split(".")
        val intPart = BigInteger(parts[0])

        val intWords = if (intPart == BigInteger.ZERO) {
            bnZeroToNinetyNine[0]
        } else {
            integerToBengali(intPart)
        }

        val sb = StringBuilder()
        if (isNegative) sb.append("ঋণাত্মক ")
        sb.append(intWords)

        if (parts.size == 2) {
            val frac = parts[1].take(6).trimEnd('0')
            if (frac.isNotEmpty()) {
                sb.append(" দশমিক")
                for (ch in frac) {
                    val digit = ch - '0'
                    if (digit in 0..9) {
                        sb.append(' ').append(bnZeroToNinetyNine[digit])
                    }
                }
            }
        }
        return sb.toString().trim()
    }

    private fun integerToEnglish(number: BigInteger): String {
        if (number == BigInteger.ZERO) return "Zero"
        val thousand = BigInteger.valueOf(1000)
        var n = number
        var scaleIdx = 0
        val chunks = mutableListOf<String>()

        while (n > BigInteger.ZERO) {
            val rem = n.mod(thousand).toInt()
            if (rem > 0) {
                val chunkText = convertUnderThousandEn(rem)
                val scale = if (scaleIdx < enScales.size) enScales[scaleIdx] else ""
                chunks.add(if (scale.isEmpty()) chunkText else "$chunkText $scale")
            }
            n = n.divide(thousand)
            scaleIdx++
        }
        return chunks.asReversed().joinToString(" ")
    }

    private fun convertUnderThousandEn(num: Int): String {
        val parts = mutableListOf<String>()
        val hundreds = num / 100
        val rest = num % 100
        if (hundreds > 0) {
            parts.add("${enOnes[hundreds]} Hundred")
        }
        if (rest >= 20) {
            val tenWord = enTens[rest / 10]
            val oneWord = enOnes[rest % 10]
            if (oneWord.isEmpty()) parts.add(tenWord) else parts.add("$tenWord $oneWord")
        } else if (rest > 0) {
            parts.add(enOnes[rest])
        }
        return parts.joinToString(" ")
    }

    // Standard South Asian grouping: কোটি (10^7), লক্ষ (10^5), হাজার (10^3), শত (10^2)
    private fun integerToBengali(number: BigInteger): String {
        val crore = BigInteger.valueOf(10_000_000L)
        if (number >= crore) {
            val high = number.divide(crore)
            val low = number.mod(crore)
            val highText = "${integerToBengali(high)} কোটি"
            return if (low == BigInteger.ZERO) {
                highText
            } else {
                "$highText ${integerToBengali(low)}"
            }
        }

        var rem = number.toLong()
        val parts = mutableListOf<String>()

        val lakh = rem / 100_000L
        if (lakh > 0) {
            parts.add("${bnZeroToNinetyNine[lakh.toInt()]} লক্ষ")
            rem %= 100_000L
        }

        val thousand = rem / 1_000L
        if (thousand > 0) {
            parts.add("${bnZeroToNinetyNine[thousand.toInt()]} হাজার")
            rem %= 1_000L
        }

        val hundred = rem / 100L
        if (hundred > 0) {
            parts.add("${bnZeroToNinetyNine[hundred.toInt()]}শত")
            rem %= 100L
        }

        if (rem > 0) {
            parts.add(bnZeroToNinetyNine[rem.toInt()])
        }

        return parts.joinToString(" ")
    }
}
