package id.malquest.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import id.malquest.app.data.content.Course
import id.malquest.app.data.content.Glossary
import id.malquest.app.ui.components.RichText
import id.malquest.app.ui.theme.MQ

@Composable
fun GlossaryScreen(onOpenLesson: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = Glossary.search(query)
    Column(Modifier.fillMaxSize()) {
        ScreenTitle("Glossary", "${Glossary.terms.size} malware analysis terms")
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            placeholder = { Text("Search terms, e.g. entropy, YARA, C2") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MQ.Accent, cursorColor = MQ.Accent),
        )
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (results.isEmpty()) item { Text("No matching terms.", color = MQ.TextDim) }
            items(results, key = { it.term }) { t ->
                val lesson = t.lessonId?.let { Course.lesson(it)?.second }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MQ.Surface)
                        .then(if (lesson != null) Modifier.clickable { onOpenLesson(lesson.id) } else Modifier)
                        .padding(14.dp),
                ) {
                    Text(t.term, style = MaterialTheme.typography.titleMedium, color = MQ.Text)
                    RichText(t.definition, style = MaterialTheme.typography.bodyMedium)
                    lesson?.let { Text("Covered in: ${it.title} →", style = MaterialTheme.typography.labelMedium, color = MQ.Accent, modifier = Modifier.padding(top = 6.dp)) }
                }
            }
        }
    }
}
