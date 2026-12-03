package id.malquest.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import id.malquest.app.ui.components.StaggeredAppear
import id.malquest.app.ui.theme.moduleBrush
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.malquest.app.data.content.Course
import id.malquest.app.ui.AppController
import id.malquest.app.ui.components.Meter
import id.malquest.app.ui.components.SectionLabel
import id.malquest.app.ui.theme.MQ
import id.malquest.app.ui.theme.moduleColor
import id.malquest.app.ui.theme.moduleGradient

@Composable
fun ModuleScreen(controller: AppController, moduleId: String, onBack: () -> Unit, onOpenLesson: (String) -> Unit) {
    val m = Course.module(moduleId) ?: return
    val p by controller.progress.collectAsState()
    val c = moduleColor(m.number)
    val done = m.lessons.count { it.id in p.completed }

    LazyColumn(contentPadding = PaddingValues(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(moduleGradient(m.number)).padding(start = 4.dp, end = 20.dp, top = 4.dp, bottom = 20.dp)) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MQ.Text) }
                Column(Modifier.padding(start = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(60.dp).clip(RoundedCornerShape(18.dp)).background(moduleBrush(m.number)), contentAlignment = Alignment.Center) {
                            Text(m.icon, style = MaterialTheme.typography.headlineMedium)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            SectionLabel("Module ${m.number}", color = c)
                            Text(m.title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), color = MQ.Text)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(m.description, style = MaterialTheme.typography.bodyMedium, color = MQ.Text.copy(alpha = 0.85f))
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Meter(done.toFloat() / m.lessons.size, Modifier.weight(1f), color = c)
                        Spacer(Modifier.width(10.dp))
                        Text("$done/${m.lessons.size} done", style = MaterialTheme.typography.labelLarge, color = MQ.Text)
                    }
                }
            }
        }
        itemsIndexed(m.lessons, key = { _, l -> l.id }) { i, lesson ->
            Column(Modifier.padding(horizontal = 16.dp)) {
                StaggeredAppear(i) { LessonRow(lesson, "${m.number}.${i + 1}", c, p) { onOpenLesson(lesson.id) } }
            }
        }
    }
}
