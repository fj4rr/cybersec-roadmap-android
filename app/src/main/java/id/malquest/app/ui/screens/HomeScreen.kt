package id.malquest.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import id.malquest.app.ui.components.CountUpText
import id.malquest.app.ui.components.ProgressRing
import id.malquest.app.ui.components.ScannerHeader
import id.malquest.app.ui.components.StaggeredAppear
import id.malquest.app.ui.components.rememberPulse
import id.malquest.app.ui.theme.moduleBrush
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.malquest.app.data.Module
import id.malquest.app.data.Progress
import id.malquest.app.data.content.Course
import id.malquest.app.ui.AppController
import id.malquest.app.ui.components.Meter
import id.malquest.app.ui.components.SectionLabel
import id.malquest.app.ui.theme.MQ
import id.malquest.app.ui.theme.Mono
import id.malquest.app.ui.theme.moduleColor

@Composable
fun HomeScreen(controller: AppController, onOpenModule: (String) -> Unit, onOpenLesson: (String) -> Unit) {
    val p by controller.progress.collectAsState()
    val all = Course.lessons
    val done = all.count { it.id in p.completed }

    LazyColumn(contentPadding = PaddingValues(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(196.dp)) {
                ScannerHeader(Modifier.matchParentSize())
                Column(Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = 14.dp)) {
                    Text(
                        "MalQuest",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Black,
                            brush = Brush.linearGradient(listOf(MQ.Neon, MQ.Accent, MQ.Info)),
                            shadow = Shadow(MQ.Glow.copy(alpha = 0.55f), blurRadius = 18f),
                        ),
                    )
                    Text("> malware analysis · zero to analyst_", style = MaterialTheme.typography.labelLarge.copy(fontFamily = Mono), color = MQ.Accent.copy(alpha = 0.9f))
                }
            }
        }
        item {
            Row(
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(MQ.SurfaceHigh, MQ.Surface)))
                    .border(1.dp, MQ.Accent.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProgressRing(done.toFloat() / all.size, size = 78.dp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Course progress", style = MaterialTheme.typography.titleMedium, color = MQ.Text)
                    Row(verticalAlignment = Alignment.Bottom) {
                        CountUpText(done, MaterialTheme.typography.titleLarge.copy(fontFamily = Mono, fontWeight = FontWeight.Black), color = MQ.Accent)
                        Text(" / ${all.size} lessons", style = MaterialTheme.typography.bodySmall.copy(fontFamily = Mono), color = MQ.TextDim, modifier = Modifier.padding(bottom = 3.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Stat("${Course.modules.size}", "modules", Modifier.weight(1f))
                        Stat("${Course.totalQuestions}", "questions", Modifier.weight(1f))
                        Stat("${Course.totalVideos}", "videos", Modifier.weight(1f))
                        Stat("~${(Course.totalMinutes + 30) / 60}h", "reading", Modifier.weight(1f))
                    }
                }
            }
        }
        val continueId = p.lastLessonId?.takeIf { it !in p.completed && Course.lesson(it) != null } ?: Course.firstUnfinished(p.completed)?.id
        continueId?.let { id ->
            val (module, lesson) = Course.lesson(id)!!
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    SectionLabel(if (done == 0) "Start here" else "Continue learning", modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
                    val pulse = rememberPulse()
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(moduleBrush(module.number))
                            .clickable { onOpenLesson(id) }
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("MODULE ${module.number} · ${module.title.uppercase()}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(lesson.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text("${lesson.minutes} min · ${lesson.challenges.size} questions · ${lesson.videos.size} video", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            Modifier.size(54.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }.clip(CircleShape).background(Color.White),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.PlayArrow, "Open", tint = Color.Black, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }
        }
        item { SectionLabel("Curriculum", modifier = Modifier.padding(start = 20.dp, top = 6.dp)) }
        itemsIndexed(Course.modules, key = { _, m -> m.id }) { i, m ->
            StaggeredAppear(i) { ModuleCard(m, p) { onOpenModule(m.id) } }
        }
        item {
            Text(
                "All material is educational & defensive. Practice only in your own isolated lab.",
                style = MaterialTheme.typography.bodySmall,
                color = MQ.TextDim,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(10.dp)).background(MQ.Bg.copy(alpha = 0.6f)).padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontFamily = Mono, fontWeight = FontWeight.Bold), color = MQ.Text, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MQ.TextDim)
    }
}

@Composable
private fun ModuleCard(m: Module, p: Progress, onClick: () -> Unit) {
    val c = moduleColor(m.number)
    val done = m.lessons.count { it.id in p.completed }
    Row(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MQ.Surface)
            .border(1.dp, if (done == m.lessons.size) c.copy(alpha = 0.6f) else c.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(moduleBrush(m.number)), contentAlignment = Alignment.Center) {
            Text(m.icon, style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("MODULE ${m.number}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = c)
            Text(m.title, style = MaterialTheme.typography.titleMedium, color = MQ.Text)
            Text(m.description, style = MaterialTheme.typography.bodySmall, color = MQ.TextDim, maxLines = 2)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Meter(done.toFloat() / m.lessons.size, Modifier.weight(1f), color = c, height = 6.dp)
                Spacer(Modifier.width(8.dp))
                Text("$done/${m.lessons.size}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = Mono), color = MQ.TextDim)
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MQ.TextDim)
    }
}
