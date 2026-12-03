package id.malquest.app.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import id.malquest.app.ui.components.ScannerHeader
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.malquest.app.ui.components.RichText
import id.malquest.app.ui.theme.MQ

/** First screen: course purpose and lab safety/ethics rules. */
@Composable
fun EthicsScreen(onAccept: () -> Unit) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(24.dp)).border(1.dp, MQ.Accent.copy(alpha = 0.3f), RoundedCornerShape(24.dp))) {
            ScannerHeader(Modifier.matchParentSize())
            Text(
                "MalQuest",
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Black,
                    brush = Brush.linearGradient(listOf(MQ.Neon, MQ.Accent, MQ.Info)),
                    shadow = Shadow(MQ.Glow.copy(alpha = 0.55f), blurRadius = 18f),
                ),
            )
        }
        Text("Welcome, analyst.", style = MaterialTheme.typography.headlineMedium, color = MQ.Text)
        RichText("This course teaches **malware analysis for defense**: understanding how malware works so you can detect, respond to, and prevent it.")
        Text("Before you start, agree to these lab rules:", style = MaterialTheme.typography.titleMedium, color = MQ.Text)
        listOf(
            "Malware samples are only opened in an **isolated VM** with a snapshot, never on your main device or a work network.",
            "Never create, modify, or spread malware.",
            "Never access other people's systems without written permission. It's illegal.",
            "Never upload internal/sensitive files to public services.",
        ).forEach { RichText("• $it", style = MaterialTheme.typography.bodyMedium) }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onAccept,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MQ.Accent, contentColor = Color.Black),
        ) { Text("I understand, start learning", fontWeight = FontWeight.Bold) }
    }
}
