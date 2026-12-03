package id.malquest.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.malquest.app.data.Lesson
import id.malquest.app.data.Progress
import id.malquest.app.ui.theme.MQ
import id.malquest.app.ui.theme.Mono

/** Lesson row: number/check, title, summary, duration, best score. */
@Composable
fun LessonRow(lesson: Lesson, number: String, color: Color, p: Progress, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val done = lesson.id in p.completed
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MQ.Surface)
            .border(1.dp, if (done) color.copy(alpha = 0.45f) else MQ.Outline, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(if (done) color else MQ.SurfaceHigh),
            contentAlignment = Alignment.Center,
        ) {
            if (done) Icon(Icons.Filled.Check, "Completed", tint = Color.Black, modifier = Modifier.size(22.dp))
            else Text(number, style = MaterialTheme.typography.labelLarge.copy(fontFamily = Mono), color = MQ.Text)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = MQ.Text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(lesson.summary, style = MaterialTheme.typography.bodySmall, color = MQ.TextDim, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val meta = buildList {
                add("${lesson.minutes} min")
                add("${lesson.challenges.size} questions")
                if (lesson.videos.isNotEmpty()) add("${lesson.videos.size} video")
                p.bestScore[lesson.id]?.let { add("best $it%") }
            }.joinToString(" · ")
            Text(meta, style = MaterialTheme.typography.labelSmall.copy(fontFamily = Mono), color = MQ.TextDim, modifier = Modifier.padding(top = 4.dp))
        }
        if (lesson.id in p.bookmarks) {
            Icon(Icons.Filled.Bookmark, "Saved", tint = MQ.Warn, modifier = Modifier.padding(start = 8.dp).size(20.dp))
        }
    }
}

/** Simple screen header with a back button. */
@Composable
fun BackHeader(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MQ.Text) }
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MQ.Text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        actions()
    }
}

/** Tab screen title (no back button). */
@Composable
fun ScreenTitle(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = MQ.Text)
        subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MQ.TextDim) }
    }
}
