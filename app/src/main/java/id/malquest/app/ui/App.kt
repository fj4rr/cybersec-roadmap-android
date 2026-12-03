package id.malquest.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import id.malquest.app.data.ProgressStore
import id.malquest.app.platform.PlatformBackHandler
import id.malquest.app.ui.screens.AboutScreen
import id.malquest.app.ui.screens.EthicsScreen
import id.malquest.app.ui.screens.GlossaryScreen
import id.malquest.app.ui.screens.HomeScreen
import id.malquest.app.ui.screens.LessonScreen
import id.malquest.app.ui.screens.ModuleScreen
import id.malquest.app.ui.screens.QuizScreen
import id.malquest.app.ui.screens.SavedScreen
import id.malquest.app.ui.theme.MQ
import id.malquest.app.ui.theme.MalQuestTheme

/** Simple string-based routes so they fit in rememberSaveable. */
sealed interface Route {
    val key: String
    data object Home : Route { override val key = "home" }
    data object Glossary : Route { override val key = "glossary" }
    data object Saved : Route { override val key = "saved" }
    data object About : Route { override val key = "about" }
    data class ModuleR(val id: String) : Route { override val key = "module/$id" }
    data class LessonR(val id: String) : Route { override val key = "lesson/$id" }
    data class QuizR(val id: String) : Route { override val key = "quiz/$id" }

    companion object {
        fun parse(key: String): Route {
            val arg = key.substringAfter('/', "")
            return when (key.substringBefore('/')) {
                "glossary" -> Glossary
                "saved" -> Saved
                "about" -> About
                "module" -> ModuleR(arg)
                "lesson" -> LessonR(arg)
                "quiz" -> QuizR(arg)
                else -> Home
            }
        }
    }
}

class Navigator(initial: List<String>) {
    var stack by mutableStateOf(initial)
        private set
    var forward by mutableStateOf(true)
        private set
    val current: Route get() = Route.parse(stack.last())

    fun push(r: Route) { forward = true; stack = stack + r.key }
    fun replace(r: Route) { forward = true; stack = stack.dropLast(1) + r.key }
    fun pop(): Boolean { if (stack.size <= 1) return false; forward = false; stack = stack.dropLast(1); return true }
    fun switchTab(r: Route) { forward = true; stack = listOf(r.key) }
}

private data class Tab(val route: Route, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Route.Home, "Learn", Icons.AutoMirrored.Filled.MenuBook),
    Tab(Route.Glossary, "Glossary", Icons.Filled.Search),
    Tab(Route.Saved, "Saved", Icons.Filled.Bookmarks),
    Tab(Route.About, "About", Icons.Filled.Info),
)

@Composable
fun MalQuestApp(store: ProgressStore, startRoute: String? = null) {
    MalQuestTheme {
        val scope = rememberCoroutineScope()
        val controller = remember(store) { AppController(store, scope) }
        val p by controller.progress.collectAsState()

        var savedStack by rememberSaveable {
            mutableStateOf(listOfNotNull(Route.Home.key, startRoute?.takeIf { it.isNotBlank() && it != Route.Home.key }))
        }
        val nav = remember { Navigator(savedStack) }
        LaunchedEffect(nav.stack) { savedStack = nav.stack }
        PlatformBackHandler(enabled = nav.stack.size > 1) { nav.pop() }

        Box(Modifier.fillMaxSize().background(MQ.Bg)) {
            if (!p.ethicsAccepted && startRoute == null) {
                EthicsScreen(onAccept = { controller.acceptEthics() })
            } else {
            val current = nav.current
            val isTab = tabs.any { it.route == current }
            Scaffold(
                containerColor = MQ.Bg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = { if (isTab) BottomBar(current) { nav.switchTab(it) } },
            ) { padding ->
                AnimatedContent(
                    targetState = nav.stack.last(),
                    transitionSpec = {
                        if (nav.forward) {
                            (slideInHorizontally { it / 5 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 8 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 5 } + fadeIn()) togetherWith (slideOutHorizontally { it / 8 } + fadeOut())
                        }
                    },
                    label = "nav",
                    modifier = Modifier.padding(padding),
                ) { key ->
                    when (val r = Route.parse(key)) {
                        Route.Home -> HomeScreen(
                            controller,
                            onOpenModule = { nav.push(Route.ModuleR(it)) },
                            onOpenLesson = { nav.push(Route.LessonR(it)) },
                        )
                        Route.Glossary -> GlossaryScreen(onOpenLesson = { nav.push(Route.LessonR(it)) })
                        Route.Saved -> SavedScreen(controller, onOpenLesson = { nav.push(Route.LessonR(it)) })
                        Route.About -> AboutScreen(controller)
                        is Route.ModuleR -> ModuleScreen(controller, r.id, onBack = { nav.pop() }, onOpenLesson = { nav.push(Route.LessonR(it)) })
                        is Route.LessonR -> LessonScreen(
                            controller, r.id,
                            onBack = { nav.pop() },
                            onStartQuiz = { nav.push(Route.QuizR(r.id)) },
                            onOpenLesson = { nav.replace(Route.LessonR(it)) },
                        )
                        is Route.QuizR -> QuizScreen(
                            controller, r.id,
                            onExit = { nav.pop() },
                            onNextLesson = { next -> nav.pop(); nav.replace(Route.LessonR(next)) },
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun BottomBar(current: Route, onSelect: (Route) -> Unit) {
    NavigationBar(containerColor = MQ.Surface, tonalElevation = 0.dp) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = current == tab.route,
                onClick = { onSelect(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MQ.Bg,
                    indicatorColor = MQ.Accent,
                    selectedTextColor = MQ.Accent,
                    unselectedIconColor = MQ.TextDim,
                    unselectedTextColor = MQ.TextDim,
                ),
            )
        }
    }
}
