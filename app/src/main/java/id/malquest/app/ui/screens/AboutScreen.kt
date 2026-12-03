package id.malquest.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import id.malquest.app.data.content.Sources
import id.malquest.app.ui.AppController
import id.malquest.app.ui.components.RichText
import id.malquest.app.ui.components.SectionLabel
import id.malquest.app.ui.theme.MQ

@Composable
fun AboutScreen(controller: AppController) {
    val uri = LocalUriHandler.current
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { ScreenTitle("About", "MalQuest · an open-source malware analysis course") }
        item {
            Card {
                SectionLabel("About the course", color = MQ.Accent)
                RichText(
                    "MalQuest is a self-paced malware analysis course: from a safe lab, static & dynamic analysis, reverse engineering, and Android malware, to detection with YARA/Sigma and MITRE ATT&CK-based reporting. Every lesson has **reading material**, **videos**, a **quiz**, and **analyst practice**.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        item {
            Card {
                SectionLabel("Ethics & safety", color = MQ.Warn)
                RichText(
                    "This material is purely educational & defensive and ships no malware samples. Practice only in your own isolated VM, use legal training datasets/PCAPs/memory images, and never access anyone else's systems without written permission.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        item {
            Card {
                SectionLabel("Licenses")
                RichText(
                    "App code: **MIT**. Lesson text: **CC BY-SA 4.0**, written in our own words from the open sources below (no-derivatives sources are only referenced). Videos are embedded from YouTube and belong to their creators. MITRE ATT&CK® is a registered trademark of The MITRE Corporation.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        item { SectionLabel("Open sources (${Sources.all.size})", modifier = Modifier.padding(start = 20.dp, top = 8.dp)) }
        items(Sources.all, key = { it.url }) { s ->
            Column(
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MQ.Surface)
                    .clickable { runCatching { uri.openUri(s.url) } }
                    .padding(12.dp),
            ) {
                Text("↗ ${s.title}", style = MaterialTheme.typography.bodyMedium, color = MQ.Accent)
                Text(s.license, style = MaterialTheme.typography.bodySmall, color = MQ.TextDim)
            }
        }
        item {
            OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).fillMaxWidth()) {
                Text("Reset learning progress", color = MQ.Danger)
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset progress?") },
            text = { Text("All completions, scores, and bookmarks will be deleted. This can't be undone.") },
            confirmButton = { TextButton(onClick = { controller.resetProgress(); confirmReset = false }) { Text("Reset", color = MQ.Danger) } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
            containerColor = MQ.SurfaceHigh,
        )
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MQ.Surface).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}
