package id.malquest.app

import id.malquest.app.data.Challenge
import id.malquest.app.data.Draft
import id.malquest.app.data.Progress
import id.malquest.app.data.ProgressRules
import id.malquest.app.data.Quiz
import id.malquest.app.data.content.Course
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizAndProgressTest {
    @Test fun typedAnswersAreLenient() {
        val c = Challenge.TypeAnswer("?", "", listOf("0x5A"), "")
        assertTrue(Quiz.isCorrect(c, Draft(text = " 0x5a ")))
        assertTrue(Quiz.isCorrect(c, Draft(text = "0x5A.")))
        assertFalse(Quiz.isCorrect(c, Draft(text = "0x5B")))
    }

    @Test fun everyCorrectAnswerIsAccepted() {
        Course.lessons.flatMap { it.challenges }.forEach { c ->
            val d = when (c) {
                is Challenge.MultipleChoice -> Draft(choice = c.correct)
                is Challenge.TrueFalse -> Draft(choice = if (c.answer) 0 else 1)
                is Challenge.FillBlank -> Draft(choice = c.correct)
                is Challenge.TypeAnswer -> Draft(text = c.accepted.first())
                is Challenge.Arrange -> Draft(arranged = c.lines)
            }
            assertTrue(c.prompt, Quiz.isReady(c, d))
            assertTrue(c.prompt, Quiz.isCorrect(c, d))
        }
    }

    @Test fun passingQuizCompletesLessonAndKeepsBestScore() {
        var p = Progress()
        p = ProgressRules.recordQuiz(p, "ma-intro", 3, 6)
        assertEquals(50, p.bestScore["ma-intro"])
        assertFalse("ma-intro" in p.completed)
        p = ProgressRules.recordQuiz(p, "ma-intro", 6, 6)
        assertEquals(100, p.bestScore["ma-intro"])
        assertTrue("ma-intro" in p.completed)
        p = ProgressRules.recordQuiz(p, "ma-intro", 1, 6)
        assertEquals("best score never drops", 100, p.bestScore["ma-intro"])
        assertTrue("stays completed", "ma-intro" in p.completed)
        assertEquals(3, p.attempts["ma-intro"])
    }

    @Test fun togglesAndJsonRoundTrip() {
        var p = ProgressRules.toggleBookmark(Progress(), "st-pe")
        p = ProgressRules.toggleComplete(p, "st-pe")
        p = ProgressRules.open(p, "st-pe")
        val back = Progress.fromJson(p.toJson())
        assertEquals(p, back)
        assertEquals(Progress(), Progress.fromJson("not json"))
        assertTrue(ProgressRules.toggleBookmark(p, "st-pe").bookmarks.isEmpty())
    }

    @Test fun courseNavigation() {
        val first = Course.lessons.first()
        assertEquals(Course.lessons[1], Course.nextLesson(first.id))
        assertNull(Course.nextLesson(Course.lessons.last().id))
        assertEquals(first, Course.firstUnfinished(emptySet()))
        assertNull(Course.firstUnfinished(Course.lessons.map { it.id }.toSet()))
    }
}
