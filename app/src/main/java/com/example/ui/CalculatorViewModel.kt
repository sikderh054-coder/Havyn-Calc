package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HistoryEntry
import com.example.data.HistoryRepository
import com.example.data.PreferencesRepository
import com.example.data.UserPreferences
import com.example.domain.AgeBreakdown
import com.example.domain.DiscountBreakdown
import com.example.domain.EvalResult
import com.example.domain.LifeCalculators
import com.example.domain.MathEvaluator
import com.example.domain.NumberToWordsConverter
import com.example.domain.SplitBillBreakdown
import com.example.domain.WordLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.Calendar
import java.util.Locale

enum class AppTab {
    CALCULATOR,
    DISCOUNT,
    SPLIT,
    AGE
}

data class StandardCalcState(
    val expression: String = "",
    val previousExpression: String = "",
    val displayValue: String = "0",
    val numericValue: BigDecimal = BigDecimal.ZERO,
    val wordsText: String = "Zero",
    val errorType: EvalResult.ErrorType? = null,
    val justEvaluated: Boolean = false
)

data class DiscountState(
    val originalPriceInput: String = "",
    val discountPercentInput: String = "20",
    val breakdown: DiscountBreakdown = LifeCalculators.calculateDiscount("", "20")
)

data class SplitBillState(
    val totalBillInput: String = "",
    val friendsCount: Int = 2,
    val tipPercentInput: String = "0",
    val breakdown: SplitBillBreakdown = LifeCalculators.calculateSplitBill("", 2, "0")
)

data class AgeState(
    val dobYear: Int,
    val dobMonth0: Int,
    val dobDay: Int,
    val asOfYear: Int,
    val asOfMonth0: Int,
    val asOfDay: Int,
    val breakdown: AgeBreakdown?
)

class CalculatorViewModel(
    private val historyRepository: HistoryRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val historyEntries: StateFlow<List<HistoryEntry>> = historyRepository.entries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedTab = MutableStateFlow(AppTab.CALCULATOR)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _calcState = MutableStateFlow(StandardCalcState())
    val calcState: StateFlow<StandardCalcState> = _calcState.asStateFlow()

    private val _discountState = MutableStateFlow(DiscountState())
    val discountState: StateFlow<DiscountState> = _discountState.asStateFlow()

    private val _splitState = MutableStateFlow(SplitBillState())
    val splitState: StateFlow<SplitBillState> = _splitState.asStateFlow()

    private val _ageState = MutableStateFlow(createInitialAgeState())
    val ageState: StateFlow<AgeState> = _ageState.asStateFlow()

    private val _historySearch = MutableStateFlow("")
    val historySearch: StateFlow<String> = _historySearch.asStateFlow()

    init {
        viewModelScope.launch {
            preferences
                .map { it.wordLanguage }
                .distinctUntilChanged()
                .collect { lang ->
                    _calcState.update { state ->
                        if (state.errorType != null) state
                        else state.copy(
                            wordsText = NumberToWordsConverter.convert(
                                state.numericValue,
                                lang
                            )
                        )
                    }
                }
        }
    }

    fun selectTab(tab: AppTab) {
        if (_selectedTab.value != tab) {
            _selectedTab.value = tab
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            preferencesRepository.setDarkMode(!preferences.value.isDarkMode)
        }
    }

    fun setWordLanguage(language: WordLanguage) {
        viewModelScope.launch {
            preferencesRepository.setWordLanguage(language)
        }
    }

    fun updateHistorySearch(query: String) {
        _historySearch.value = query
    }

    // --- Standard Calculator Actions ---

    fun onDigit(digit: String) {
        _calcState.update { current ->
            val nextExpr = when {
                current.justEvaluated || current.errorType != null -> digit
                current.expression == "0" && digit != "." -> digit
                current.expression.endsWith(")") -> "${current.expression}×$digit"
                else -> current.expression + digit
            }
            evaluatePreview(
                expression = nextExpr,
                previousExpression = if (current.justEvaluated) "" else current.previousExpression,
                justEvaluated = false
            )
        }
    }

    fun onDecimal() {
        _calcState.update { current ->
            if (current.justEvaluated || current.errorType != null) {
                return@update evaluatePreview("0.", "", justEvaluated = false)
            }
            val expr = current.expression
            // Prevent multiple dots inside the current number segment
            val lastSegment = expr.takeLastWhile { it.isDigit() || it == '.' }
            if (lastSegment.contains(".")) return@update current

            val nextExpr = when {
                expr.isEmpty() || isOperatorChar(expr.last()) || expr.last() == '(' -> "${expr}0."
                expr.last() == ')' || expr.last() == '%' -> "${expr}×0."
                else -> "$expr."
            }
            evaluatePreview(nextExpr, current.previousExpression, justEvaluated = false)
        }
    }

    fun onOperator(op: String) {
        _calcState.update { current ->
            val expr = current.expression
            if (current.errorType != null) return@update current

            if (expr.isEmpty()) {
                return@update if (op == "−") {
                    evaluatePreview("−", "", justEvaluated = false)
                } else {
                    current
                }
            }

            val nextExpr = if (isOperatorChar(expr.last())) {
                expr.dropLast(1) + op
            } else {
                expr + op
            }
            evaluatePreview(
                expression = nextExpr,
                previousExpression = if (current.justEvaluated) "" else current.previousExpression,
                justEvaluated = false
            )
        }
    }

    fun onPercent() {
        _calcState.update { current ->
            val expr = current.expression
            if (expr.isEmpty() || current.errorType != null) return@update current
            if (isOperatorChar(expr.last()) || expr.last() == '(' || expr.last() == '%') {
                return@update current
            }
            evaluatePreview(
                expression = "$expr%",
                previousExpression = if (current.justEvaluated) "" else current.previousExpression,
                justEvaluated = false
            )
        }
    }

    fun onToggleSign() {
        _calcState.update { current ->
            if (current.errorType != null) return@update current
            val expr = current.expression
            if (expr.isEmpty() || expr == "0") return@update current

            val nextExpr = if (current.justEvaluated) {
                val negated = current.numericValue.negate()
                MathEvaluator.formatPlainForCopy(negated)
                    .replace("-", "−")
            } else if (expr.startsWith("−") && expr.drop(1).none { isOperatorChar(it) }) {
                expr.drop(1)
            } else if (expr.none { isOperatorChar(it) }) {
                "−$expr"
            } else {
                "−($expr)"
            }
            evaluatePreview(nextExpr, "", justEvaluated = false)
        }
    }

    fun onParentheses() {
        _calcState.update { current ->
            if (current.errorType != null) {
                return@update evaluatePreview("(", "", justEvaluated = false)
            }
            val expr = if (current.justEvaluated) "" else current.expression
            val openCount = expr.count { it == '(' }
            val closeCount = expr.count { it == ')' }
            val last = expr.lastOrNull()

            val nextExpr = if (openCount > closeCount && last != null &&
                (last.isDigit() || last == ')' || last == '%')
            ) {
                "$expr)"
            } else if (last != null && (last.isDigit() || last == ')' || last == '%')) {
                "$expr×("
            } else {
                "$expr("
            }
            evaluatePreview(nextExpr, "", justEvaluated = false)
        }
    }

    fun onBackspace() {
        _calcState.update { current ->
            if (current.errorType != null || current.justEvaluated) {
                return@update StandardCalcState(
                    wordsText = NumberToWordsConverter.convert(
                        BigDecimal.ZERO,
                        preferences.value.wordLanguage
                    )
                )
            }
            val next = current.expression.dropLast(1)
            if (next.isEmpty()) {
                StandardCalcState(
                    wordsText = NumberToWordsConverter.convert(
                        BigDecimal.ZERO,
                        preferences.value.wordLanguage
                    )
                )
            } else {
                evaluatePreview(next, current.previousExpression, justEvaluated = false)
            }
        }
    }

    fun onClear() {
        _calcState.value = StandardCalcState(
            wordsText = NumberToWordsConverter.convert(
                BigDecimal.ZERO,
                preferences.value.wordLanguage
            )
        )
    }

    fun onEquals() {
        val current = _calcState.value
        val rawExpr = current.expression.trim()
        if (rawExpr.isEmpty()) return

        when (val result = MathEvaluator.evaluate(rawExpr)) {
            is EvalResult.Error -> {
                _calcState.update {
                    it.copy(
                        errorType = result.type,
                        wordsText = ""
                    )
                }
            }
            is EvalResult.Success -> {
                val plainResult = MathEvaluator.formatPlainForCopy(result.value)
                val displayExpr = prettifyExpression(rawExpr)
                val words = NumberToWordsConverter.convert(
                    result.value,
                    preferences.value.wordLanguage
                )
                _calcState.value = StandardCalcState(
                    expression = plainResult.replace("-", "−"),
                    previousExpression = "$displayExpr =",
                    displayValue = result.formatted,
                    numericValue = result.value,
                    wordsText = words,
                    errorType = null,
                    justEvaluated = true
                )

                // Save to local Room history when expression contains an operator or %
                val shouldSave = rawExpr.any { isOperatorChar(it) || it == '%' || it == '(' }
                if (shouldSave) {
                    viewModelScope.launch {
                        historyRepository.addEntry(
                            expression = displayExpr,
                            result = result.formatted,
                            rawResult = plainResult,
                            category = HistoryEntry.CATEGORY_STANDARD
                        )
                    }
                }
            }
        }
    }

    fun loadHistoryResult(entry: HistoryEntry) {
        val numeric = entry.rawResult.replace(",", "").toBigDecimalOrNull() ?: return
        val normalized = MathEvaluator.normalize(numeric)
        val formatted = MathEvaluator.formatNumber(normalized)
        val plain = MathEvaluator.formatPlainForCopy(normalized).replace("-", "−")
        _calcState.value = StandardCalcState(
            expression = plain,
            previousExpression = entry.note.ifBlank { entry.expression },
            displayValue = formatted,
            numericValue = normalized,
            wordsText = NumberToWordsConverter.convert(normalized, preferences.value.wordLanguage),
            errorType = null,
            justEvaluated = true
        )
        _selectedTab.value = AppTab.CALCULATOR
    }

    // --- History Actions ---

    fun updateHistoryNote(id: Long, note: String) {
        viewModelScope.launch {
            historyRepository.updateNote(id, note)
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteEntry(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyRepository.clearAll()
        }
    }

    // --- Discount Calculator Actions ---

    fun onDiscountOriginalPriceChanged(value: String) {
        val sanitized = sanitizeDecimalInput(value)
        _discountState.update { current ->
            if (current.originalPriceInput == sanitized) return@update current
            current.copy(
                originalPriceInput = sanitized,
                breakdown = LifeCalculators.calculateDiscount(sanitized, current.discountPercentInput)
            )
        }
    }

    fun onDiscountPercentChanged(value: String) {
        val sanitized = sanitizeDecimalInput(value)
        val clamped = sanitized.toBigDecimalOrNull()?.let {
            if (it > BigDecimal(100)) "100" else sanitized
        } ?: sanitized
        _discountState.update { current ->
            if (current.discountPercentInput == clamped) return@update current
            current.copy(
                discountPercentInput = clamped,
                breakdown = LifeCalculators.calculateDiscount(current.originalPriceInput, clamped)
            )
        }
    }

    fun saveDiscountToHistory() {
        val b = _discountState.value.breakdown
        if (b.originalPrice <= BigDecimal.ZERO) return
        viewModelScope.launch {
            historyRepository.addEntry(
                expression = "${MathEvaluator.formatCurrency(b.originalPrice)} − ${MathEvaluator.formatNumber(b.discountPercent)}%",
                result = MathEvaluator.formatCurrency(b.finalPrice),
                rawResult = MathEvaluator.formatPlainForCopy(b.finalPrice),
                note = "Saved ${MathEvaluator.formatCurrency(b.savedAmount)} (${MathEvaluator.formatNumber(b.discountPercent)}% off)",
                category = HistoryEntry.CATEGORY_DISCOUNT
            )
        }
    }

    // --- Split Bill Actions ---

    fun onSplitTotalChanged(value: String) {
        val sanitized = sanitizeDecimalInput(value)
        _splitState.update { current ->
            if (current.totalBillInput == sanitized) return@update current
            current.copy(
                totalBillInput = sanitized,
                breakdown = LifeCalculators.calculateSplitBill(
                    sanitized,
                    current.friendsCount,
                    current.tipPercentInput
                )
            )
        }
    }

    fun onSplitFriendsChanged(count: Int) {
        val safeCount = count.coerceIn(1, 99)
        _splitState.update { current ->
            if (current.friendsCount == safeCount) return@update current
            current.copy(
                friendsCount = safeCount,
                breakdown = LifeCalculators.calculateSplitBill(
                    current.totalBillInput,
                    safeCount,
                    current.tipPercentInput
                )
            )
        }
    }

    fun onSplitTipChanged(tip: String) {
        val sanitized = sanitizeDecimalInput(tip)
        _splitState.update { current ->
            if (current.tipPercentInput == sanitized) return@update current
            current.copy(
                tipPercentInput = sanitized,
                breakdown = LifeCalculators.calculateSplitBill(
                    current.totalBillInput,
                    current.friendsCount,
                    sanitized
                )
            )
        }
    }

    fun saveSplitToHistory() {
        val b = _splitState.value.breakdown
        if (b.totalBill <= BigDecimal.ZERO) return
        val tipSuffix = if (b.tipPercent > BigDecimal.ZERO) {
            " + ${MathEvaluator.formatNumber(b.tipPercent)}% tip"
        } else {
            ""
        }
        viewModelScope.launch {
            historyRepository.addEntry(
                expression = "${MathEvaluator.formatCurrency(b.totalBill)}$tipSuffix ÷ ${b.friendsCount}",
                result = MathEvaluator.formatCurrency(b.perPerson),
                rawResult = MathEvaluator.formatPlainForCopy(b.perPerson),
                note = "Split bill • ${b.friendsCount} friends",
                category = HistoryEntry.CATEGORY_SPLIT
            )
        }
    }

    // --- Age Calculator Actions ---

    fun onBirthDateSelected(year: Int, month0: Int, day: Int) {
        _ageState.update { current ->
            val asOf = Calendar.getInstance().apply {
                clear()
                set(current.asOfYear, current.asOfMonth0, current.asOfDay)
            }
            current.copy(
                dobYear = year,
                dobMonth0 = month0,
                dobDay = day,
                breakdown = LifeCalculators.calculateAge(year, month0, day, asOf)
            )
        }
    }

    fun onAsOfDateSelected(year: Int, month0: Int, day: Int) {
        _ageState.update { current ->
            val asOf = Calendar.getInstance().apply {
                clear()
                set(year, month0, day)
            }
            current.copy(
                asOfYear = year,
                asOfMonth0 = month0,
                asOfDay = day,
                breakdown = LifeCalculators.calculateAge(current.dobYear, current.dobMonth0, current.dobDay, asOf)
            )
        }
    }

    fun saveAgeToHistory() {
        val s = _ageState.value
        val b = s.breakdown ?: return
        val dobText = String.format(Locale.US, "%04d-%02d-%02d", s.dobYear, s.dobMonth0 + 1, s.dobDay)
        val resultText = "${b.years}y ${b.months}m ${b.days}d"
        viewModelScope.launch {
            historyRepository.addEntry(
                expression = "DOB $dobText",
                result = resultText,
                rawResult = b.years.toString(),
                note = "Age calculation • ${b.birthDayOfWeek}",
                category = HistoryEntry.CATEGORY_AGE
            )
        }
    }

    // --- Helpers ---

    private fun evaluatePreview(
        expression: String,
        previousExpression: String,
        justEvaluated: Boolean
    ): StandardCalcState {
        return when (val result = MathEvaluator.evaluate(expression)) {
            is EvalResult.Success -> StandardCalcState(
                expression = expression,
                previousExpression = previousExpression,
                displayValue = if (expression.isEmpty()) "0" else result.formatted,
                numericValue = result.value,
                wordsText = NumberToWordsConverter.convert(
                    result.value,
                    preferences.value.wordLanguage
                ),
                errorType = null,
                justEvaluated = justEvaluated
            )
            is EvalResult.Error -> StandardCalcState(
                expression = expression,
                previousExpression = previousExpression,
                displayValue = prettifyExpression(expression),
                numericValue = BigDecimal.ZERO,
                wordsText = "",
                errorType = if (result.type == EvalResult.ErrorType.DIVIDE_BY_ZERO) result.type else null,
                justEvaluated = false
            )
        }
    }

    private fun isOperatorChar(ch: Char): Boolean {
        return ch == '+' || ch == '-' || ch == '−' || ch == '×' || ch == '÷'
    }

    private fun prettifyExpression(expr: String): String {
        return expr
            .replace("+", " + ")
            .replace("−", " − ")
            .replace("×", " × ")
            .replace("÷", " ÷ ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun sanitizeDecimalInput(raw: String): String {
        val sb = StringBuilder()
        var dotSeen = false
        for (ch in raw) {
            if (ch.isDigit()) {
                sb.append(ch)
            } else if (ch == '.' && !dotSeen) {
                dotSeen = true
                sb.append(ch)
            }
        }
        return sb.toString().take(12)
    }

    private fun createInitialAgeState(): AgeState {
        val today = Calendar.getInstance()
        val y = today.get(Calendar.YEAR)
        val m = today.get(Calendar.MONTH)
        val d = today.get(Calendar.DAY_OF_MONTH)
        val defaultDobYear = (y - 25).coerceAtLeast(1900)
        val dobCal = Calendar.getInstance().apply {
            clear()
            set(defaultDobYear, m, d)
            if (get(Calendar.MONTH) != m) set(defaultDobYear, m, 28)
        }
        return AgeState(
            dobYear = dobCal.get(Calendar.YEAR),
            dobMonth0 = dobCal.get(Calendar.MONTH),
            dobDay = dobCal.get(Calendar.DAY_OF_MONTH),
            asOfYear = y,
            asOfMonth0 = m,
            asOfDay = d,
            breakdown = LifeCalculators.calculateAge(
                dobCal.get(Calendar.YEAR),
                dobCal.get(Calendar.MONTH),
                dobCal.get(Calendar.DAY_OF_MONTH),
                today
            )
        )
    }

    class Factory(
        private val historyRepository: HistoryRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalculatorViewModel(historyRepository, preferencesRepository) as T
        }
    }
}
