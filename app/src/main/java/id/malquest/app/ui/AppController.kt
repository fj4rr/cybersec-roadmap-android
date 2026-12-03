package id.malquest.app.ui

import id.malquest.app.data.Progress
import id.malquest.app.data.ProgressRules
import id.malquest.app.data.ProgressStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Main app state + actions. No Android dependencies, so it is easy to test. */
class AppController(private val store: ProgressStore, private val scope: CoroutineScope) {
    val progress: StateFlow<Progress> = store.progress.stateIn(scope, SharingStarted.Eagerly, Progress())

    fun openLesson(id: String) = scope.launch { store.update { ProgressRules.open(it, id) } }

    fun toggleComplete(id: String) = scope.launch { store.update { ProgressRules.toggleComplete(it, id) } }

    fun toggleBookmark(id: String) = scope.launch { store.update { ProgressRules.toggleBookmark(it, id) } }

    suspend fun recordQuiz(id: String, correct: Int, total: Int) = store.update { ProgressRules.recordQuiz(it, id, correct, total) }

    fun acceptEthics() = scope.launch { store.update { it.copy(ethicsAccepted = true) } }

    fun resetProgress() = scope.launch { store.update { Progress(ethicsAccepted = it.ethicsAccepted) } }
}
