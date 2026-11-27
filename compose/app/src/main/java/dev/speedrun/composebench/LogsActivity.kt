package dev.speedrun.composebench

import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity

// A second launcher activity (speedrun issue #24), as LeakCanary adds one to an app's debug
// builds: the package's launcher intent resolves to the system's chooser then, and launchApp
// opens the app's own first launcher activity, as Android's getLaunchIntentForPackage does.
class LogsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { text = "Compose Bench logs" })
    }
}
