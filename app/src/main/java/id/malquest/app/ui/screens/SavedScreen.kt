package id.malquest.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.malquest.app.data.content.Course
import id.malquest.app.ui.AppController
import id.malquest.app.ui.components.SectionLabel
import id.malquest.app.ui.theme.MQ
import id.malquest.app.ui.theme.moduleColor

/** Bookmarked lessons + quizzes worth retrying. */
@Composable
fun SavedScreen(controller: AppController, onOpenLesson: (String) -> Unit) {
    val p by controller.progress.collectAsState()
    val saved = Course.lessons.filter { it.id in p.bookmarks }
    val review = Course.lessons.filter { (p.bestScore[it.id] ?: 100) < 100 && it.id !in p.bookmarks }

    LazyColumn(contentPadding = PaddingValues(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { ScreenTitle("Saved", "Lessons you bookmarked and quizzes worth retrying") }
        item { SectionLabel("Bookmarked", modifier = Modifier.padding(start = 20.dp, top = 8.dp)) }
        if (saved.isEmpty()) {
            item {
                Text(
                    "Nothing yet. Tap the 🔖 icon on a lesson to save it here.",
                    style = MaterialTheme.typography.bodyMedium, color = MQ.TextDim, modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }
        items(saved, key = { "s-" + it.id }) { l ->
            val (m, _) = Course.lesson(l.id)!!
            LessonRow(l, "${m.number}", moduleColor(m.number), p, modifier = Modifier.padding(horizontal = 16.dp), onClick = { onOpenLesson(l.id) })
        }
        if (review.isNotEmpty()) {
            item { SectionLabel("Worth retrying (score < 100%)", modifier = Modifier.padding(start = 20.dp, top = 16.dp)) }
            items(review, key = { "r-" + it.id }) { l ->
                val (m, _) = Course.lesson(l.id)!!
                LessonRow(l, "${m.number}", moduleColor(m.number), p, modifier = Modifier.padding(horizontal = 16.dp), onClick = { onOpenLesson(l.id) })
            }
        }
    }
}
