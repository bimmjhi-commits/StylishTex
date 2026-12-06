package com.example.domain

enum class RepeatSeparator(val token: String) {
    ENTER("\n"),
    SPACE(" "),
    DOT(". "),
}

data class WordRepeaterResult(
    val output: String,
    val actualCount: Int,
    val charCount: Int,
)

object WordRepeaterEngine {
    const val MAX_REPEAT_COUNT = 5000

    fun repeat(
        word: String,
        count: Int,
        separator: RepeatSeparator,
        useNumbering: Boolean,
    ): WordRepeaterResult {
        if (word.isEmpty() || count <= 0) {
            return WordRepeaterResult(output = "", actualCount = 0, charCount = 0)
        }
        val clampedCount = count.coerceAtMost(MAX_REPEAT_COUNT)
        val estimatedLength = clampedCount * (word.length + separator.token.length + if (useNumbering) 6 else 0)
        val sb = StringBuilder(estimatedLength.coerceAtMost(250_000))

        for (index in 1..clampedCount) {
            if (index > 1) {
                sb.append(separator.token)
            }
            if (useNumbering) {
                sb.append(index).append(". ")
            }
            sb.append(word)
        }

        val result = sb.toString()
        return WordRepeaterResult(
            output = result,
            actualCount = clampedCount,
            charCount = result.length,
        )
    }
}
