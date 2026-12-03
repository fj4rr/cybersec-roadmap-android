package id.malquest.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Learning progress. Deliberately simple, with no gamification:
 * completed lessons, best quiz scores, bookmarks, and the last lesson opened.
 */
@Serializable
data class Progress(
    /** Lessons marked as completed. */
    val completed: Set<String> = emptySet(),
    /** lessonId -> best quiz score in percent (0..100). */
    val bestScore: Map<String, Int> = emptyMap(),
    /** lessonId -> number of quiz attempts. */
    val attempts: Map<String, Int> = emptyMap(),
    val bookmarks: Set<String> = emptySet(),
    val lastLessonId: String? = null,
    /** Accepted the lab ethics/safety statement on the first screen. */
    val ethicsAccepted: Boolean = false,
) {
    fun toJson(): String = json.encodeToString(serializer(), this)

    fun completionRatio(lessonIds: List<String>): Float =
        if (lessonIds.isEmpty()) 0f else lessonIds.count { it in completed }.toFloat() / lessonIds.size

    companion object {
        /** Quiz pass mark; passing marks the lesson complete automatically. */
        const val PASS_PERCENT = 70

        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        fun fromJson(text: String?): Progress =
            if (text.isNullOrBlank()) Progress() else runCatching { json.decodeFromString(serializer(), text) }.getOrDefault(Progress())
    }
}

/** Pure logic for updating progress (easy to test on the JVM). */
object ProgressRules {
    fun percent(correct: Int, total: Int): Int = if (total <= 0) 0 else (correct * 100) / total

    fun recordQuiz(p: Progress, lessonId: String, correct: Int, total: Int): Progress {
        val score = percent(correct, total)
        val best = maxOf(score, p.bestScore[lessonId] ?: 0)
        val done = if (score >= Progress.PASS_PERCENT) p.completed + lessonId else p.completed
        return p.copy(
            bestScore = p.bestScore + (lessonId to best),
            attempts = p.attempts + (lessonId to (p.attempts[lessonId] ?: 0) + 1),
            completed = done,
        )
    }

    fun toggleComplete(p: Progress, lessonId: String): Progress =
        p.copy(completed = if (lessonId in p.completed) p.completed - lessonId else p.completed + lessonId)

    fun toggleBookmark(p: Progress, lessonId: String): Progress =
        p.copy(bookmarks = if (lessonId in p.bookmarks) p.bookmarks - lessonId else p.bookmarks + lessonId)

    fun open(p: Progress, lessonId: String): Progress = p.copy(lastLessonId = lessonId)
}

/** Storage abstraction so UI & logic don't depend on Android. */
interface ProgressStore {
    val progress: Flow<Progress>
    suspend fun update(transform: (Progress) -> Progress)
}

class InMemoryProgressStore(initial: Progress = Progress()) : ProgressStore {
    private val state = MutableStateFlow(initial)
    override val progress: StateFlow<Progress> = state
    override suspend fun update(transform: (Progress) -> Progress) = state.update(transform)
}
