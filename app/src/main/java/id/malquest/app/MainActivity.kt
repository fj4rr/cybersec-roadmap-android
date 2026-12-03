package id.malquest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.malquest.app.platform.DataStoreProgressStore
import id.malquest.app.ui.MalQuestApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val store = DataStoreProgressStore(applicationContext)
        // Optional, for testing: adb shell am start -n id.malquest.app/.MainActivity --es route lesson/st-pe
        val route = intent?.getStringExtra("route")
        setContent { MalQuestApp(store, startRoute = route) }
    }
}
