package id.malquest.app

import id.malquest.app.data.Block
import id.malquest.app.data.Challenge
import id.malquest.app.data.content.Course
import id.malquest.app.data.content.Glossary
import id.malquest.app.data.content.Sources
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {
    private val lessons = Course.lessons

    @Test fun curriculumHasSubstance() {
        assertTrue("at least 6 modules", Course.modules.size >= 6)
        assertTrue("at least 15 lessons", lessons.size >= 15)
        Course.modules.forEach { assertTrue("${it.title} is empty", it.lessons.isNotEmpty()) }
        assertEquals("module numbers in order", (1..Course.modules.size).toList(), Course.modules.map { it.number })
    }

    @Test fun idsUnique() {
        assertEquals(lessons.size, lessons.map { it.id }.toSet().size)
        assertEquals(Course.modules.size, Course.modules.map { it.id }.toSet().size)
    }

    @Test fun everyLessonIsComplete() {
        lessons.forEach { l ->
            assertTrue("${l.id}: reading material", l.blocks.count { it is Block.Paragraph || it is Block.Code || it is Block.Table } >= 3)
            assertTrue("${l.id}: at least 5 questions", l.challenges.size >= 5)
            assertTrue("${l.id}: has a theory question", l.challenges.any { !it.isPractice })
            assertTrue("${l.id}: has a practice question", l.challenges.any { it.isPractice })
            assertTrue("${l.id}: analyst practice", l.analyst != null && l.analyst!!.labSteps.isNotEmpty() && l.analyst!!.detection.isNotEmpty())
            assertTrue("${l.id}: sources", l.sources.isNotEmpty())
            assertTrue("${l.id}: sensible duration", l.minutes in 5..40)
        }
    }

    @Test fun sourcesAreRegisteredAndLicensed() {
        lessons.flatMap { it.sources }.forEach { s ->
            assertTrue("${s.title} missing from Sources.all", s in Sources.all)
        }
        Sources.all.forEach { s ->
            assertTrue("${s.title}: https URL", s.url.startsWith("https://"))
            assertTrue("${s.title}: empty license", s.license.isNotBlank())
        }
    }

    @Test fun videosLookValid() {
        val videos = lessons.flatMap { it.videos }
        videos.forEach { v ->
            assertTrue("invalid YouTube ID: ${v.youtubeId}", Regex("^[A-Za-z0-9_-]{11}$").matches(v.youtubeId))
            assertTrue("empty channel: ${v.youtubeId}", v.channel.isNotBlank())
        }
        assertEquals("no duplicate videos", videos.size, videos.map { it.youtubeId }.toSet().size)
        Course.modules.forEach { m -> assertTrue("${m.title} needs a video", m.lessons.any { it.videos.isNotEmpty() }) }
    }

    @Test fun challengesWellFormed() {
        lessons.forEach { l ->
            l.challenges.forEach { c ->
                val tag = "${l.id}: ${c.prompt.take(40)}"
                assertTrue("$tag: explanation", c.explanation.isNotBlank())
                when (c) {
                    is Challenge.MultipleChoice -> {
                        assertTrue(tag, c.options.size >= 2 && c.correct in c.options.indices)
                        assertEquals("$tag: duplicate options", c.options.size, c.options.toSet().size)
                    }
                    is Challenge.FillBlank -> assertTrue(tag, c.code.contains("___") && c.correct in c.options.indices)
                    is Challenge.TypeAnswer -> assertTrue(tag, c.accepted.isNotEmpty())
                    is Challenge.Arrange -> assertTrue(tag, c.lines.size >= 3 && c.lines.toSet().size == c.lines.size)
                    is Challenge.TrueFalse -> Unit
                }
            }
        }
    }

    /** Content must be defensive: no clickable malicious-looking URLs in the reading material. */
    @Test fun noLiveIndicators() {
        val text = lessons.flatMap { l ->
            l.blocks.mapNotNull { b ->
                when (b) {
                    is Block.Paragraph -> b.text
                    is Block.Code -> b.code
                    is Block.Bullets -> b.items.joinToString(" ")
                    else -> null
                }
            }
        }.joinToString("\n")
        assertTrue("use hxxp for malicious example URLs", !Regex("https?://[a-z0-9-]+\\.(xyz|biz|top)").containsMatchIn(text))
    }

    @Test fun glossaryLinksResolve() {
        assertTrue(Glossary.terms.size >= 30)
        Glossary.terms.forEach { t ->
            t.lessonId?.let { assertTrue("${t.term} → $it not found", Course.lesson(it) != null) }
        }
        assertTrue(Glossary.search("yara").any { it.term == "YARA" })
    }
}
