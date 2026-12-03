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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.malquest.app.data.AnalystNote
import id.malquest.app.data.Block
import id.malquest.app.data.CalloutKind
import id.malquest.app.data.Lesson
import id.malquest.app.data.SourceRef
import id.malquest.app.data.Video
import id.malquest.app.data.content.Course
import id.malquest.app.platform.YouTubePlayer
import id.malquest.app.platform.rememberOpenYouTube
import id.malquest.app.ui.AppController
import id.malquest.app.ui.components.CodeBlock
import id.malquest.app.ui.components.RichText
import id.malquest.app.ui.components.SectionLabel
import id.malquest.app.ui.components.SimpleTable
import id.malquest.app.ui.theme.MQ
import id.malquest.app.ui.theme.moduleColor
import id.malquest.app.ui.theme.moduleGradient

private enum class LessonTab(val label: String) { READ("📖 Read"), VIDEO("🎬 Video"), LAB("🔎 Practice") }

@Composable
fun LessonScreen(
    controller: AppController,
    lessonId: String,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
    onOpenLesson: (String) -> Unit,
) {
    val (module, lesson) = Course.lesson(lessonId) ?: return
    val p by controller.progress.collectAsState()
    val color = moduleColor(module.number)
    LaunchedEffect(lessonId) { controller.openLesson(lessonId) }
    val tabs = buildList {
        add(LessonTab.READ)
        if (lesson.videos.isNotEmpty()) add(LessonTab.VIDEO)
        if (lesson.analyst != null) add(LessonTab.LAB)
    }
    var tab by rememberSaveable(lessonId) { mutableIntStateOf(0) }
    val done = lessonId in p.completed
    val bookmarked = lessonId in p.bookmarks

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(moduleGradient(module.number)).padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MQ.Text) }
                Text("Module ${module.number} · ${module.title}", style = MaterialTheme.typography.labelLarge, color = MQ.Text.copy(alpha = 0.85f), modifier = Modifier.weight(1f), maxLines = 1)
                IconButton(onClick = { controller.toggleBookmark(lessonId) }) {
                    Icon(if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, if (bookmarked) "Remove bookmark" else "Bookmark", tint = if (bookmarked) MQ.Warn else MQ.Text)
                }
            }
            Column(Modifier.padding(start = 12.dp, end = 8.dp)) {
                Text(lesson.title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), color = MQ.Text)
                val meta = buildList {
                    add(lesson.summary)
                    add("${lesson.minutes} min")
                    p.bestScore[lessonId]?.let { add("best score $it%") }
                }.joinToString(" · ")
                Text(meta, style = MaterialTheme.typography.bodyMedium, color = MQ.Text.copy(alpha = 0.8f))
            }
        }
        if (tabs.size > 1) {
            TabRow(
                selectedTabIndex = tab,
                containerColor = MQ.Surface,
                contentColor = color,
                indicator = { positions -> TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(positions[tab]), color = color, height = 3.dp) },
            ) {
                tabs.forEachIndexed { i, t ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t.label, color = if (tab == i) MQ.Text else MQ.TextDim) })
                }
            }
        }
        Box(Modifier.weight(1f)) {
            when (tabs[tab.coerceIn(tabs.indices)]) {
                LessonTab.READ -> ReadingTab(lesson, done, color, onToggleDone = { controller.toggleComplete(lessonId) }, onNext = Course.nextLesson(lessonId)?.let { n -> { onOpenLesson(n.id) } })
                LessonTab.VIDEO -> VideoTab(lesson.videos)
                LessonTab.LAB -> AnalystTab(lesson.analyst!!)
            }
        }
        Box(Modifier.fillMaxWidth().background(MQ.Surface).padding(horizontal = 16.dp, vertical = 12.dp)) {
            Button(
                onClick = onStartQuiz,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black),
            ) {
                val theory = lesson.challenges.count { !it.isPractice }
                val practice = lesson.challenges.size - theory
                Text("Start Quiz · $theory theory + $practice practice", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ReadingTab(lesson: Lesson, done: Boolean, color: Color, onToggleDone: () -> Unit, onNext: (() -> Unit)?) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        items(lesson.blocks) { block -> BlockView(block) }
        item {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onToggleDone, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Icon(if (done) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle, null, tint = if (done) color else MQ.TextDim, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (done) "Completed" else "Mark complete", color = MQ.Text)
                }
                if (onNext != null) {
                    OutlinedButton(onClick = onNext, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text("Next lesson →", color = MQ.Text)
                    }
                }
            }
        }
        item { SourcesFooter(lesson.sources) }
    }
}

@Composable
fun BlockView(block: Block) {
    when (block) {
        is Block.Heading -> Text(block.text, style = MaterialTheme.typography.titleLarge, color = MQ.Text, modifier = Modifier.padding(top = 8.dp))
        is Block.Paragraph -> RichText(block.text)
        is Block.Code -> CodeBlock(block.code, block.lang, caption = block.caption)
        is Block.Table -> SimpleTable(block.rows)
        is Block.Bullets -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            block.items.forEach { item ->
                Row {
                    Box(Modifier.padding(top = 10.dp, end = 10.dp).size(6.dp).clip(CircleShape).background(MQ.Accent))
                    RichText(item, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is Block.Callout -> {
            val (emoji, label, c) = when (block.kind) {
                CalloutKind.TIP -> Triple("💡", "Tip", MQ.Ok)
                CalloutKind.WARNING -> Triple("⚠️", "Careful", MQ.Warn)
                CalloutKind.INFO -> Triple("🧠", "Info", MQ.Info)
                CalloutKind.SAFETY -> Triple("🧯", "Lab safety", MQ.Danger)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.copy(alpha = 0.1f))
                    .border(1.dp, c.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
            ) {
                Text(emoji, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = c)
                    RichText(block.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun SourcesFooter(sources: List<SourceRef>) {
    if (sources.isEmpty()) return
    val uri = LocalUriHandler.current
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(14.dp)).background(MQ.Surface).padding(14.dp),
    ) {
        SectionLabel("Sources & licenses")
        Spacer(Modifier.height(6.dp))
        Text("This lesson is written in our own words based on the following open sources:", style = MaterialTheme.typography.bodySmall, color = MQ.TextDim)
        sources.forEach { s ->
            Text(
                "↗ ${s.title} · ${s.license}",
                style = MaterialTheme.typography.bodySmall,
                color = MQ.Accent,
                modifier = Modifier.padding(top = 6.dp).clickable { runCatching { uri.openUri(s.url) } },
            )
        }
    }
}

@Composable
private fun VideoTab(videos: List<Video>) {
    val openYouTube = rememberOpenYouTube()
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        items(videos, key = { it.youtubeId }) { v ->
            var playing by remember { mutableStateOf(false) }
            var failed by remember { mutableStateOf(false) }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MQ.Surface)) {
                Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                    when {
                        failed -> Column(
                            Modifier.fillMaxSize().background(Color(0xFF14101C)).padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("This video can't play inside the app.", style = MaterialTheme.typography.bodyMedium, color = MQ.Text)
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { openYouTube(v.youtubeId) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0033), contentColor = Color.White),
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open in YouTube")
                            }
                        }
                        playing -> YouTubePlayer(v.youtubeId, Modifier.fillMaxSize(), onFailed = { failed = true })
                        else -> Box(
                            Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(Color(0xFF3A0B0B), MQ.SurfaceHigh)))
                                .clickable { playing = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFFF0033)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(38.dp))
                            }
                        }
                    }
                }
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(v.title, style = MaterialTheme.typography.titleSmall, color = MQ.Text)
                        Text(v.channel, style = MaterialTheme.typography.bodySmall, color = MQ.TextDim)
                    }
                    IconButton(onClick = { openYouTube(v.youtubeId) }) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, "Open in YouTube", tint = MQ.TextDim)
                    }
                }
            }
        }
        item {
            Text(
                "Videos are embedded from YouTube and belong to their creators. If the player doesn't work, tap ↗ to open the video in the YouTube app.",
                style = MaterialTheme.typography.bodySmall,
                color = MQ.TextDim,
            )
        }
    }
}

@Composable
private fun AnalystTab(note: AnalystNote) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Safe exercises to try, and how security teams use this material day to day.", style = MaterialTheme.typography.bodyMedium, color = MQ.TextDim)
        }
        item { SectionLabel("🧪 Lab exercises", color = MQ.Accent, modifier = Modifier.padding(top = 4.dp)) }
        items(note.labSteps.withIndex().toList()) { (i, text) -> NoteCard("${i + 1}", text, MQ.Accent) }
        item { SectionLabel("🛡️ Detection & response", color = MQ.Info, modifier = Modifier.padding(top = 8.dp)) }
        items(note.detection) { text -> NoteCard("•", text, MQ.Info) }
        item {
            Text(
                "⚖️ Ethics: never run or spread malware outside your own isolated lab. Accessing other people's systems without permission is illegal.",
                style = MaterialTheme.typography.bodySmall,
                color = MQ.Warn,
                modifier = Modifier.padding(top = 8.dp).clip(RoundedCornerShape(12.dp)).background(MQ.Warn.copy(alpha = 0.08f)).padding(12.dp),
            )
        }
    }
}

@Composable
private fun NoteCard(bullet: String, text: String, accent: Color) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.07f))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        Text(bullet, style = MaterialTheme.typography.titleSmall, color = accent, modifier = Modifier.width(22.dp))
        RichText(text, style = MaterialTheme.typography.bodyMedium)
    }
}
