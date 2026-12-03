package id.malquest.app.data.content

import id.malquest.app.data.Lesson
import id.malquest.app.data.Module

/** The whole MalQuest curriculum, ordered from basics to advanced. */
object Course {
    val modules: List<Module> by lazy { listOf(M1Foundations, M2Static, M3Dynamic, M4Reversing, M5Android, M6Detection) }

    val lessons: List<Lesson> get() = modules.flatMap { it.lessons }

    fun module(id: String): Module? = modules.firstOrNull { it.id == id }

    /** A lesson together with its module. */
    fun lesson(id: String): Pair<Module, Lesson>? {
        for (m in modules) m.lessons.firstOrNull { it.id == id }?.let { return m to it }
        return null
    }

    /** The lesson after [id] in curriculum order (across modules), or null if it's the last one. */
    fun nextLesson(id: String): Lesson? {
        val all = lessons
        val i = all.indexOfFirst { it.id == id }
        return if (i < 0) null else all.getOrNull(i + 1)
    }

    /** First unfinished lesson; every lesson is always open (no locking). */
    fun firstUnfinished(completed: Set<String>): Lesson? = lessons.firstOrNull { it.id !in completed }

    val totalMinutes: Int get() = lessons.sumOf { it.minutes }
    val totalQuestions: Int get() = lessons.sumOf { it.challenges.size }
    val totalVideos: Int get() = lessons.sumOf { it.videos.size }
}
