package id.malquest.app.ui.screens

import id.malquest.app.ui.components.ProgressRing
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.malquest.app.data.Challenge
import id.malquest.app.data.Draft
import id.malquest.app.data.Progress
import id.malquest.app.data.ProgressRules
import id.malquest.app.data.Quiz
import id.malquest.app.data.content.Course
import id.malquest.app.ui.AppController
import id.malquest.app.ui.components.CodeBlock
import id.malquest.app.ui.components.Meter
import id.malquest.app.ui.components.RichText
import id.malquest.app.ui.components.SectionLabel
import id.malquest.app.ui.theme.MQ
import id.malquest.app.ui.theme.CodeStyle
import id.malquest.app.ui.theme.Mono
import id.malquest.app.ui.theme.moduleColor
import kotlinx.coroutines.launch

/** One checked answer, for the summary at the end. */
private data class Answered(val challenge: Challenge, val correct: Boolean)

@Composable
fun QuizScreen(controller: AppController, lessonId: String, onExit: () -> Unit, onNextLesson: (String) -> Unit) {
    val (module, lesson) = Course.lesson(lessonId) ?: return
    val color = moduleColor(module.number)
    val items = lesson.challenges
    val scope = rememberCoroutineScope()

    var index by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf(Draft()) }
    var checked by remember { mutableStateOf(false) }
    var lastCorrect by remember { mutableStateOf(false) }
    val answered = remember { mutableStateListOf<Answered>() }
    var finished by remember { mutableStateOf(false) }

    if (finished) {
        val next = Course.nextLesson(lessonId)
        ResultView(
            answered = answered.toList(),
            color = color,
            onRetry = { index = 0; draft = Draft(); checked = false; answered.clear(); finished = false },
            onExit = onExit,
            onNext = next?.let { n -> { onNextLesson(n.id) } },
        )
        return
    }

    val current = items[index]
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onExit) { Icon(Icons.Filled.Close, "Exit", tint = MQ.TextDim) }
            Meter((index + if (checked) 1 else 0).toFloat() / items.size, Modifier.weight(1f), color = color, height = 10.dp)
            Spacer(Modifier.width(12.dp))
            Text("${index + 1}/${items.size}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = Mono), color = MQ.TextDim, modifier = Modifier.padding(end = 8.dp))
        }

        AnimatedContent(
            targetState = index,
            transitionSpec = { (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut()) },
            label = "q",
            modifier = Modifier.weight(1f),
        ) { i ->
            val c = items[i]
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SectionLabel(kindLabel(c), color = color)
                RichText(c.prompt, style = MaterialTheme.typography.titleLarge)
                ChallengeInput(c, if (i == index) draft else Draft(), enabled = !checked, color = color) { draft = it }
            }
        }

        val feedbackColor = if (lastCorrect) MQ.Ok else MQ.Danger
        Column(Modifier.fillMaxWidth().background(if (checked) feedbackColor.copy(alpha = 0.12f) else MQ.Surface).padding(16.dp)) {
            AnimatedVisibility(checked, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                Column(Modifier.padding(bottom = 12.dp)) {
                    Text(if (lastCorrect) "✅ Correct" else "❌ Not quite", style = MaterialTheme.typography.titleLarge, color = feedbackColor)
                    if (!lastCorrect) {
                        Text("Correct answer:", style = MaterialTheme.typography.labelMedium, color = MQ.TextDim, modifier = Modifier.padding(top = 6.dp))
                        Text(Quiz.correctAnswerText(current), style = CodeStyle.copy(color = MQ.Ok))
                    }
                    RichText(current.explanation, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                }
            }
            Button(
                onClick = {
                    when {
                        !checked -> {
                            lastCorrect = Quiz.isCorrect(current, draft)
                            answered += Answered(current, lastCorrect)
                            checked = true
                        }
                        index < items.lastIndex -> { index += 1; draft = Draft(); checked = false }
                        else -> scope.launch {
                            controller.recordQuiz(lessonId, answered.count { it.correct }, items.size)
                            finished = true
                        }
                    }
                },
                enabled = checked || Quiz.isReady(current, draft),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (checked) feedbackColor else color,
                    contentColor = Color.Black,
                    disabledContainerColor = MQ.SurfaceHigh,
                    disabledContentColor = MQ.TextDim,
                ),
            ) {
                Text(
                    when {
                        !checked -> "Check"
                        index < items.lastIndex -> "Next"
                        else -> "See results"
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

private fun kindLabel(c: Challenge): String = when (c) {
    is Challenge.TypeAnswer -> "Practice · short answer"
    is Challenge.FillBlank -> "Practice · fill in the blank"
    is Challenge.Arrange -> "Practice · put in order"
    is Challenge.TrueFalse -> "Theory · true or false"
    is Challenge.MultipleChoice -> if (c.isPractice) "Practice · read the artifact" else "Theory · multiple choice"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChallengeInput(c: Challenge, draft: Draft, enabled: Boolean, color: Color, onChange: (Draft) -> Unit) {
    when (c) {
        is Challenge.MultipleChoice -> {
            c.code?.let { CodeBlock(it, c.lang) }
            c.options.forEachIndexed { i, opt -> OptionCard(opt, draft.choice == i, enabled, color) { onChange(draft.copy(choice = i)) } }
        }
        is Challenge.TrueFalse -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("✔ True", "✘ False").forEachIndexed { i, label ->
                Box(Modifier.weight(1f)) { OptionCard(label, draft.choice == i, enabled, color, center = true) { onChange(draft.copy(choice = i)) } }
            }
        }
        is Challenge.TypeAnswer -> {
            if (c.code.isNotBlank()) CodeBlock(c.code, c.lang)
            OutlinedTextField(
                value = draft.text,
                onValueChange = { onChange(draft.copy(text = it)) },
                enabled = enabled,
                singleLine = true,
                label = { Text("Your answer") },
                textStyle = CodeStyle,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, autoCorrectEnabled = false),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = color, focusedLabelColor = color, cursorColor = color),
            )
        }
        is Challenge.FillBlank -> {
            val chosen = draft.choice?.let { c.options[it] }
            CodeBlock(c.code.replace("___", if (chosen != null) "⟦$chosen⟧" else "⟦ ? ⟧"), c.lang)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                c.options.forEachIndexed { i, opt -> Chip(opt, draft.choice == i, enabled, color) { onChange(draft.copy(choice = i)) } }
            }
        }
        is Challenge.Arrange -> {
            val shuffled = remember(c) {
                var s = c.lines.shuffled(kotlin.random.Random(c.prompt.hashCode()))
                if (s == c.lines) s = c.lines.reversed()
                s
            }
            Text("Tap the steps in order. Tap again to put one back.", style = MaterialTheme.typography.bodySmall, color = MQ.TextDim)
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MQ.CodeBg)
                    .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                draft.arranged.forEachIndexed { n, line ->
                    StepLine("${n + 1}", line, enabled) { onChange(draft.copy(arranged = draft.arranged - line)) }
                }
            }
            SectionLabel("Available steps")
            shuffled.filter { it !in draft.arranged }.forEach { line ->
                StepLine("+", line, enabled) { onChange(draft.copy(arranged = draft.arranged + line)) }
            }
        }
    }
}

@Composable
private fun OptionCard(text: String, selected: Boolean, enabled: Boolean, color: Color, center: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) color.copy(alpha = 0.15f) else MQ.Surface)
            .border(2.dp, if (selected) color else MQ.Outline, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
        contentAlignment = if (center) Alignment.Center else Alignment.CenterStart,
    ) {
        RichText(text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal))
    }
}

@Composable
private fun Chip(text: String, selected: Boolean, enabled: Boolean, color: Color, onClick: () -> Unit) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) color else MQ.SurfaceHigh)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        style = CodeStyle.copy(color = if (selected) Color.Black else MQ.Text, fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun StepLine(prefix: String, line: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MQ.SurfaceHigh)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(prefix, style = CodeStyle.copy(color = MQ.TextDim), modifier = Modifier.width(24.dp))
        Text(line, style = MaterialTheme.typography.bodyMedium, color = MQ.Text)
    }
}

@Composable
private fun ResultView(answered: List<Answered>, color: Color, onRetry: () -> Unit, onExit: () -> Unit, onNext: (() -> Unit)?) {
    val correct = answered.count { it.correct }
    val score = ProgressRules.percent(correct, answered.size)
    val passed = score >= Progress.PASS_PERCENT
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Quiz results", style = MaterialTheme.typography.titleMedium, color = MQ.TextDim)
        ProgressRing(score / 100f, size = 140.dp, color = if (passed) MQ.Ok else MQ.Warn)
        Text(
            if (passed) "✓ PASSED" else "KEEP GOING",
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = Mono, fontWeight = FontWeight.Black, letterSpacing = 2.sp),
            color = if (passed) MQ.Ok else MQ.Warn,
            modifier = Modifier.clip(RoundedCornerShape(50)).background((if (passed) MQ.Ok else MQ.Warn).copy(alpha = 0.14f)).padding(horizontal = 14.dp, vertical = 6.dp),
        )
        Text("$correct of ${answered.size} correct", style = MaterialTheme.typography.bodyLarge, color = MQ.Text)
        Text(
            if (passed) "Lesson marked complete. Review the explanations for any missed questions below."
            else "You need at least ${Progress.PASS_PERCENT}% to complete the lesson automatically. Reread the material and try again.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MQ.TextDim,
        )
        val wrong = answered.filterNot { it.correct }
        if (wrong.isNotEmpty()) {
            SectionLabel("Review missed questions", modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            wrong.forEach { a ->
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MQ.Surface).border(1.dp, MQ.Danger.copy(alpha = 0.35f), RoundedCornerShape(14.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    RichText(a.challenge.prompt, style = MaterialTheme.typography.titleSmall)
                    Text("Correct answer:", style = MaterialTheme.typography.labelMedium, color = MQ.TextDim)
                    Text(Quiz.correctAnswerText(a.challenge), style = CodeStyle.copy(color = MQ.Ok))
                    RichText(a.challenge.explanation, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        if (onNext != null) {
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black)) {
                Text("Next lesson →", fontWeight = FontWeight.Bold)
            }
        }
        OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Retry quiz") }
        OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Back to lesson") }
    }
}
