package id.malquest.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.malquest.app.ui.theme.MQ
import id.malquest.app.ui.theme.CodeStyle
import id.malquest.app.ui.theme.Mono

/** Turns **bold** and `code` into an AnnotatedString. */
fun inlineMarkup(text: String, codeColor: Color = MQ.Accent): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end < 0) { append(text.substring(i)); i = text.length } else {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MQ.Text)) { append(text.substring(i + 2, end)) }
                    i = end + 2
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end < 0) { append(text.substring(i)); i = text.length } else {
                    withStyle(SpanStyle(fontFamily = Mono, color = codeColor, background = MQ.CodeBg, fontSize = TextUnit(0.92f, TextUnitType.Em))) {
                        append(text.substring(i + 1, end))
                    }
                    i = end + 1
                }
            }
            else -> { append(text[i]); i++ }
        }
    }
}

@Composable
fun RichText(text: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyLarge, color: Color = MQ.Text.copy(alpha = 0.92f)) {
    val annotated = remember(text) { inlineMarkup(text) }
    Text(annotated, modifier = modifier, style = style, color = color)
}

private val keywords = mapOf(
    "python" to setOf("def", "return", "if", "elif", "else", "for", "while", "in", "import", "from", "as", "with", "try", "except", "class", "lambda", "True", "False", "None", "and", "or", "not", "is"),
    "asm" to setOf("mov", "add", "sub", "imul", "xor", "and", "or", "not", "cmp", "test", "jmp", "je", "jz", "jne", "jnz", "jl", "jle", "jg", "jge", "push", "pop", "call", "ret", "lea", "inc", "dec", "nop", "qword", "dword", "byte", "rel"),
    "bash" to setOf("strings", "floss", "file", "sha256sum", "upx", "yara", "vol", "unzip", "apktool", "jadx-gui", "aapt", "capa", "less"),
    "yara" to setOf("rule", "meta", "strings", "condition", "import", "and", "or", "not", "all", "any", "of", "them", "ascii", "wide", "nocase", "fullword", "at", "filesize"),
    "yaml" to setOf("title", "status", "logsource", "detection", "selection", "condition", "level", "tags", "category", "product"),
    "xml" to setOf("uses-permission", "service", "receiver", "intent-filter", "action", "manifest", "application", "activity"),
)
private val types = setOf(
    "rax", "rbx", "rcx", "rdx", "rsi", "rdi", "rbp", "rsp", "rip", "eax", "ebx", "ecx", "edx", "edi", "esi", "al", "r8", "r9", "r8d", "edx",
    "print", "bytes", "len", "sum", "pefile", "math", "Counter", "uint16", "pe",
)

private fun tokenRegex(lang: String): Regex {
    val comment = when (lang) {
        "yara" -> "//.*"
        "python", "bash", "yaml" -> "#.*"
        "asm" -> ";.*"
        else -> "(?!x)x"
    }
    return Regex("($comment)|(\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')|(\\b0x[0-9A-Fa-f]+\\b|\\b\\d+(?:\\.\\d+)?\\b)|([A-Za-z_][A-Za-z0-9_-]*)")
}

fun highlight(code: String, lang: String): AnnotatedString = buildAnnotatedString {
    if (lang == "text") { append(code); return@buildAnnotatedString }
    val kw = keywords[lang] ?: emptySet()
    val regex = tokenRegex(lang)
    code.lines().forEachIndexed { idx, line ->
        if (idx > 0) append('\n')
        var last = 0
        for (m in regex.findAll(line)) {
            val (comment, str, num, word) = m.destructured
            val style: SpanStyle? = when {
                comment.isNotEmpty() -> SpanStyle(color = MQ.CodeComment)
                str.isNotEmpty() -> SpanStyle(color = MQ.CodeString)
                num.isNotEmpty() -> SpanStyle(color = MQ.CodeNumber)
                word in kw -> SpanStyle(color = MQ.CodeKeyword, fontWeight = FontWeight.SemiBold)
                word in types -> SpanStyle(color = MQ.CodeType)
                else -> null
            }
            if (style == null) continue
            append(line.substring(last, m.range.first))
            withStyle(style) { append(m.value) }
            last = m.range.last + 1
        }
        if (last < line.length) append(line.substring(last))
    }
}

private val langLabel = mapOf(
    "python" to "Python", "asm" to "x86-64 asm", "bash" to "Terminal", "yara" to "YARA",
    "yaml" to "Sigma / YAML", "xml" to "AndroidManifest.xml", "text" to "Text",
)

@Composable
fun CodeBlock(code: String, lang: String, modifier: Modifier = Modifier, caption: String? = null) {
    val annotated = remember(code, lang) { highlight(code, lang) }
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MQ.CodeBg)
            .border(1.dp, MQ.Outline, RoundedCornerShape(12.dp)),
    ) {
        Text(
            caption ?: (langLabel[lang] ?: lang),
            modifier = Modifier.fillMaxWidth().background(MQ.SurfaceHigh.copy(alpha = 0.6f)).padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = Mono),
            color = MQ.TextDim,
        )
        Text(
            annotated,
            style = CodeStyle,
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(14.dp),
            softWrap = false,
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, color: Color = MQ.TextDim) {
    Text(
        text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
        color = color,
    )
}

/** Simple progress bar. */
@Composable
fun Meter(fraction: Float, modifier: Modifier = Modifier, color: Color = MQ.Accent, height: Dp = 8.dp, track: Color = MQ.SurfaceHigh) =
    ShimmerMeter(fraction, modifier, color, height, track)

/** Simple table for lessons (first row = header). */
@Composable
fun SimpleTable(rows: List<List<String>>, modifier: Modifier = Modifier) {
    val cols = rows.maxOfOrNull { it.size } ?: 0
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MQ.Outline, RoundedCornerShape(12.dp)),
    ) {
        rows.forEachIndexed { r, row ->
            Row(Modifier.fillMaxWidth().background(if (r == 0) MQ.SurfaceHigh else if (r % 2 == 0) MQ.Surface else MQ.Bg)) {
                for (c in 0 until cols) {
                    val cell = row.getOrElse(c) { "" }
                    val annotated = remember(cell) { inlineMarkup(cell) }
                    Text(
                        annotated,
                        modifier = Modifier.weight(if (c == 0) 1f else 1.4f).padding(horizontal = 10.dp, vertical = 8.dp),
                        style = if (r == 0) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodySmall,
                        color = if (r == 0) MQ.Text else MQ.Text.copy(alpha = 0.88f),
                    )
                }
            }
        }
    }
}
