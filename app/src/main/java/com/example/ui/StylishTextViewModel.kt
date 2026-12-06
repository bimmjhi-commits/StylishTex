package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ThemePreferencesRepository
import com.example.domain.FontStyleItem
import com.example.domain.RepeatSeparator
import com.example.domain.UnicodeFontConverter
import com.example.domain.WordRepeaterEngine
import com.example.domain.WordRepeaterResult
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class StyleFontUiState(
    val inputText: String = "",
    val isPreviewSample: Boolean = true,
    val styles: List<FontStyleItem> = emptyList(),
)

data class WordRepeaterUiState(
    val wordInput: String = "",
    val countInput: String = "5",
    val separator: RepeatSeparator = RepeatSeparator.ENTER,
    val useNumbering: Boolean = false,
    val result: WordRepeaterResult = WordRepeaterResult("", 0, 0),
    val isClampedToMax: Boolean = false,
)

class StylishTextViewModel(application: Application) : AndroidViewModel(application) {

    private val themeRepository = ThemePreferencesRepository(application.applicationContext)
    private val sampleText = application.getString(R.string.style_font_sample_text)

    val themeMode: StateFlow<AppThemeMode> = themeRepository.themeModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppThemeMode.LIGHT_SOFT,
        )

    private val _styleInput = MutableStateFlow("")
    private val _styleFontState = MutableStateFlow(
        StyleFontUiState(
            inputText = "",
            isPreviewSample = true,
            styles = UnicodeFontConverter.generateAllStyles(sampleText),
        ),
    )
    val styleFontState: StateFlow<StyleFontUiState> = _styleFontState.asStateFlow()

    private val _wordInput = MutableStateFlow("")
    private val _countInput = MutableStateFlow("5")
    private val _separator = MutableStateFlow(RepeatSeparator.ENTER)
    private val _useNumbering = MutableStateFlow(false)
    private val _repeaterResult = MutableStateFlow(WordRepeaterResult("", 0, 0))

    val wordRepeaterState: StateFlow<WordRepeaterUiState> = combine(
        _wordInput,
        _countInput,
        _separator,
        _useNumbering,
        _repeaterResult,
    ) { word, countStr, sep, numbering, result ->
        val rawCount = countStr.toIntOrNull() ?: 0
        WordRepeaterUiState(
            wordInput = word,
            countInput = countStr,
            separator = sep,
            useNumbering = numbering,
            result = result,
            isClampedToMax = rawCount > WordRepeaterEngine.MAX_REPEAT_COUNT,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WordRepeaterUiState(),
    )

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()
    private var toastJob: Job? = null
    private var repeatJob: Job? = null

    fun onStyleInputChange(newText: String) {
        _styleInput.value = newText
        val isSample = newText.isEmpty()
        val effectiveText = if (isSample) sampleText else newText
        _styleFontState.value = StyleFontUiState(
            inputText = newText,
            isPreviewSample = isSample,
            styles = UnicodeFontConverter.generateAllStyles(effectiveText),
        )
    }

    fun clearStyleInput() {
        onStyleInputChange("")
    }

    fun onRepeaterWordChange(newWord: String) {
        _wordInput.value = newWord
        recomputeRepeatedOutput()
    }

    fun onRepeaterCountChange(newCountRaw: String) {
        val digitsOnly = newCountRaw.filter { it.isDigit() }.take(5)
        _countInput.value = digitsOnly
        recomputeRepeatedOutput()
    }

    fun adjustRepeaterCount(delta: Int) {
        val current = _countInput.value.toIntOrNull() ?: 0
        val next = (current + delta).coerceIn(1, WordRepeaterEngine.MAX_REPEAT_COUNT)
        _countInput.value = next.toString()
        recomputeRepeatedOutput()
    }

    fun onSeparatorSelected(separator: RepeatSeparator) {
        _separator.value = separator
        recomputeRepeatedOutput()
    }

    fun onUseNumberingChanged(enabled: Boolean) {
        _useNumbering.value = enabled
        recomputeRepeatedOutput()
    }

    fun clearWordRepeater() {
        _wordInput.value = ""
        _countInput.value = "5"
        _separator.value = RepeatSeparator.ENTER
        _useNumbering.value = false
        _repeaterResult.value = WordRepeaterResult("", 0, 0)
    }

    private fun recomputeRepeatedOutput() {
        val word = _wordInput.value
        val count = _countInput.value.toIntOrNull() ?: 0
        val sep = _separator.value
        val numbering = _useNumbering.value

        repeatJob?.cancel()
        repeatJob = viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                WordRepeaterEngine.repeat(word, count, sep, numbering)
            }
            _repeaterResult.value = result
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            themeRepository.setThemeMode(mode)
        }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _toastMessage.update { message }
        toastJob = viewModelScope.launch {
            delay(1800L)
            _toastMessage.update { null }
        }
    }
}
