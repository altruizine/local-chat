package com.llamacpp.mobile.domain.model

/**
 * Global cap on how many tool-call rounds a single assistant generation may run.
 * A round is one assistant response requesting one or more (possibly parallel) tool
 * calls. When [unlimited] is true, [maxRounds] still remembers the last finite value
 * so turning Unlimited off restores it.
 */
data class ToolCallLimit(
    val unlimited: Boolean = false,
    val maxRounds: Int = DEFAULT_MAX_ROUNDS,
) {
    /** True when another round may start after [roundsStarted] rounds have run. */
    fun allowsAnotherRound(roundsStarted: Int): Boolean =
        unlimited || roundsStarted < maxRounds

    /** User-facing error when the finite cap is exhausted and the final request still produced no answer. */
    fun reachedMessage(): String =
        "Stopped after $maxRounds tool-call rounds without a final answer. " +
            "Increase the limit or enable Unlimited in Settings → Tools."

    companion object {
        const val DEFAULT_MAX_ROUNDS = 12
        const val MIN_ROUNDS = 1
        const val MAX_ROUNDS = 999

        /** True when [rounds] is a valid finite round limit (1–999). */
        fun isValidRounds(rounds: Int): Boolean = rounds in MIN_ROUNDS..MAX_ROUNDS
    }
}

/** Parses a whole-number round limit in 1–999, or returns null for invalid input. */
fun parseToolCallRounds(raw: String): Int? {
    val value = raw.trim()
    if (value.isEmpty() || value.any { it !in '0'..'9' }) return null
    return value.toIntOrNull()?.takeIf { ToolCallLimit.isValidRounds(it) }
}

/** Returns a user-facing error for invalid round-limit input, or null when valid. */
fun toolCallRoundsError(raw: String): String? =
    if (parseToolCallRounds(raw) == null) {
        "Enter a whole number from ${ToolCallLimit.MIN_ROUNDS} to ${ToolCallLimit.MAX_ROUNDS}."
    } else {
        null
    }
