package id.malquest.app.data

/** An open source the material is based on, with its license. */
data class SourceRef(val title: String, val url: String, val license: String)

/** An embedded YouTube video (not distributed with the app). */
data class Video(val youtubeId: String, val title: String, val channel: String)

enum class CalloutKind { TIP, WARNING, INFO, SAFETY }

/** One block of reading material. */
sealed interface Block {
    data class Heading(val text: String) : Block
    data class Paragraph(val text: String) : Block
    data class Code(val lang: String, val code: String, val caption: String? = null) : Block
    data class Callout(val kind: CalloutKind, val text: String) : Block
    data class Bullets(val items: List<String>) : Block
    /** Simple table: the first row is the header. */
    data class Table(val rows: List<List<String>>) : Block
}

/** One quiz question. */
sealed interface Challenge {
    val prompt: String
    val explanation: String
    /** A practice question (reading code/hex/logs), not just theory. */
    val isPractice: Boolean

    data class MultipleChoice(
        override val prompt: String,
        val options: List<String>,
        val correct: Int,
        override val explanation: String,
        val code: String? = null,
        val lang: String = "text",
    ) : Challenge {
        override val isPractice: Boolean get() = code != null
    }

    data class TrueFalse(
        override val prompt: String,
        val answer: Boolean,
        override val explanation: String,
    ) : Challenge {
        override val isPractice: Boolean get() = false
    }

    /** Type a short answer (e.g. a decoded value, API name, hex value). */
    data class TypeAnswer(
        override val prompt: String,
        val code: String,
        val accepted: List<String>,
        override val explanation: String,
        val lang: String = "text",
    ) : Challenge {
        override val isPractice: Boolean get() = true
    }

    /** Fill the `___` blank in code/a command/a rule. */
    data class FillBlank(
        override val prompt: String,
        val code: String,
        val options: List<String>,
        val correct: Int,
        override val explanation: String,
        val lang: String = "text",
    ) : Challenge {
        override val isPractice: Boolean get() = true
    }

    /** Put steps/lines in the right order. */
    data class Arrange(
        override val prompt: String,
        val lines: List<String>,
        override val explanation: String,
    ) : Challenge {
        override val isPractice: Boolean get() = true
    }
}

/**
 * The "Practice" tab: safe lab exercises (no dangerous samples)
 * and how the material is used for detection/incident response.
 */
data class AnalystNote(
    val labSteps: List<String>,
    val detection: List<String>,
)

data class Lesson(
    val id: String,
    val title: String,
    val summary: String,
    val minutes: Int,
    val blocks: List<Block>,
    val videos: List<Video>,
    val challenges: List<Challenge>,
    val analyst: AnalystNote?,
    val sources: List<SourceRef>,
)

data class Module(
    val id: String,
    val number: Int,
    val title: String,
    val description: String,
    val icon: String,
    val lessons: List<Lesson>,
)

data class GlossaryTerm(val term: String, val definition: String, val lessonId: String? = null)
