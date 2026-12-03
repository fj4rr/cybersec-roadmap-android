package id.malquest.app.data

/** The answer a user is building for one question. */
data class Draft(
    val choice: Int? = null,
    val text: String = "",
    val arranged: List<String> = emptyList(),
)

/** Answer-checking logic, kept out of the UI so it can be tested. */
object Quiz {
    fun normalize(s: String): String = s.lowercase().filterNot { it.isWhitespace() }.trimEnd('.')

    fun isCorrect(c: Challenge, d: Draft): Boolean = when (c) {
        is Challenge.MultipleChoice -> d.choice == c.correct
        is Challenge.TrueFalse -> d.choice == (if (c.answer) 0 else 1)
        is Challenge.FillBlank -> d.choice == c.correct
        is Challenge.TypeAnswer -> c.accepted.any { normalize(it) == normalize(d.text) }
        is Challenge.Arrange -> d.arranged == c.lines
    }

    fun isReady(c: Challenge, d: Draft): Boolean = when (c) {
        is Challenge.TypeAnswer -> d.text.isNotBlank()
        is Challenge.Arrange -> d.arranged.size == c.lines.size
        else -> d.choice != null
    }

    fun correctAnswerText(c: Challenge): String = when (c) {
        is Challenge.MultipleChoice -> c.options[c.correct]
        is Challenge.TrueFalse -> if (c.answer) "True" else "False"
        is Challenge.FillBlank -> c.options[c.correct]
        is Challenge.TypeAnswer -> c.accepted.first()
        is Challenge.Arrange -> c.lines.mapIndexed { i, l -> "${i + 1}. $l" }.joinToString("\n")
    }
}
