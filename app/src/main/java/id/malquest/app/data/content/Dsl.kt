package id.malquest.app.data.content

import id.malquest.app.data.AnalystNote
import id.malquest.app.data.Block
import id.malquest.app.data.CalloutKind
import id.malquest.app.data.Challenge
import id.malquest.app.data.Lesson
import id.malquest.app.data.Module
import id.malquest.app.data.SourceRef
import id.malquest.app.data.Video

/**
 * A small DSL so lessons are easy to write and checked by the compiler.
 * ```
 * lesson("ma-intro", "What Is Malware?", "Definitions & types", 12) {
 *     h("Heading"); p("Paragraph with **bold** and `code`")
 *     code("bash", "sha256sum sample.bin")
 *     video("qjZuI0FT9Z8", "Malware Overview", "Computerphile")
 *     mcq("Question?", listOf("A", "B"), correct = 1, why = "Because ...")
 *     analyst { lab("Safe step ..."); detect("Detection idea ...") }
 *     source(Sources.WIKI_MALWARE)
 * }
 * ```
 */
@DslMarker
annotation class ContentDsl

@ContentDsl
class LessonBuilder(private val id: String, private val title: String, private val summary: String, private val minutes: Int) {
    private val blocks = mutableListOf<Block>()
    private val videos = mutableListOf<Video>()
    private val challenges = mutableListOf<Challenge>()
    private val sources = mutableListOf<SourceRef>()
    private var analyst: AnalystNote? = null

    fun h(text: String) { blocks += Block.Heading(text) }
    fun p(text: String) { blocks += Block.Paragraph(text.trimIndent().replace("\n", " ")) }
    fun code(lang: String, code: String, caption: String? = null) { blocks += Block.Code(lang, code.trimIndent(), caption) }
    fun tip(text: String) { blocks += Block.Callout(CalloutKind.TIP, text) }
    fun warn(text: String) { blocks += Block.Callout(CalloutKind.WARNING, text) }
    fun info(text: String) { blocks += Block.Callout(CalloutKind.INFO, text) }
    fun safety(text: String) { blocks += Block.Callout(CalloutKind.SAFETY, text) }
    fun bullets(vararg items: String) { blocks += Block.Bullets(items.toList()) }
    fun table(vararg rows: List<String>) { blocks += Block.Table(rows.toList()) }

    fun video(id: String, title: String, channel: String) { videos += Video(id, title, channel) }
    fun source(vararg src: SourceRef) { sources += src }

    fun mcq(prompt: String, options: List<String>, correct: Int, why: String, code: String? = null, lang: String = "text") {
        challenges += Challenge.MultipleChoice(prompt, options, correct, why, code?.trimIndent(), lang)
    }
    fun tf(prompt: String, answer: Boolean, why: String) { challenges += Challenge.TrueFalse(prompt, answer, why) }
    fun answer(prompt: String, code: String, vararg accepted: String, why: String, lang: String = "text") {
        challenges += Challenge.TypeAnswer(prompt, code.trimIndent(), accepted.toList(), why, lang)
    }
    fun fill(prompt: String, code: String, options: List<String>, correct: Int, why: String, lang: String = "text") {
        challenges += Challenge.FillBlank(prompt, code.trimIndent(), options, correct, why, lang)
    }
    fun arrange(prompt: String, vararg lines: String, why: String) {
        challenges += Challenge.Arrange(prompt, lines.toList(), why)
    }

    fun analyst(block: AnalystBuilder.() -> Unit) {
        val b = AnalystBuilder().apply(block)
        analyst = AnalystNote(b.lab.toList(), b.detect.toList())
    }

    fun build(): Lesson {
        require(challenges.isNotEmpty()) { "Lesson $id needs at least 1 question" }
        challenges.forEach { c ->
            when (c) {
                is Challenge.MultipleChoice -> require(c.correct in c.options.indices) { "$id: bad answer index" }
                is Challenge.FillBlank -> require(c.correct in c.options.indices && "___" in c.code) { "$id: bad fill-in-the-blank" }
                is Challenge.Arrange -> require(c.lines.size >= 2 && c.lines.toSet().size == c.lines.size) { "$id: arrange lines must be unique" }
                is Challenge.TypeAnswer -> require(c.accepted.isNotEmpty()) { "$id: empty answer list" }
                is Challenge.TrueFalse -> Unit
            }
        }
        return Lesson(id, title, summary, minutes, blocks.toList(), videos.toList(), challenges.toList(), analyst, sources.toList())
    }
}

@ContentDsl
class AnalystBuilder {
    val lab = mutableListOf<String>()
    val detect = mutableListOf<String>()
    fun lab(text: String) { lab += text }
    fun detect(text: String) { detect += text }
}

@ContentDsl
class ModuleBuilder(private val id: String, private val number: Int, private val title: String, private val description: String, private val icon: String) {
    private val lessons = mutableListOf<Lesson>()
    fun lesson(id: String, title: String, summary: String, minutes: Int, block: LessonBuilder.() -> Unit) {
        lessons += LessonBuilder(id, title, summary, minutes).apply(block).build()
    }
    fun build() = Module(id, number, title, description, icon, lessons.toList())
}

fun module(id: String, number: Int, title: String, description: String, icon: String, block: ModuleBuilder.() -> Unit): Module =
    ModuleBuilder(id, number, title, description, icon).apply(block).build()
