package com.arrowpuzzle.offline

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.arrowpuzzle.offline.audio.SoundEngine
import com.arrowpuzzle.offline.data.GameDatabase
import com.arrowpuzzle.offline.data.OfflineGameRepository
import com.arrowpuzzle.offline.data.SettingsStore
import com.arrowpuzzle.offline.ui.AppViewModel
import com.arrowpuzzle.offline.ui.ArrowPuzzleApp

class MainActivity : ComponentActivity() {

    private lateinit var soundEngine: SoundEngine
    private lateinit var viewModel: AppViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Default explicitly to crisp dark status bar icons over light background; ArrowPuzzleApp updates dynamically for Dark theme & blue headers
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        soundEngine = SoundEngine(this).also {
            it.attachHostView(window.decorView)
        }
        val repository = OfflineGameRepository(
            settingsStore = SettingsStore(applicationContext),
            database = GameDatabase(applicationContext)
        )
        viewModel = ViewModelProvider(
            this,
            AppViewModel.Factory(repository, soundEngine)
        )[AppViewModel::class.java]

        setContent {
            ArrowPuzzleApp(
                viewModel = viewModel,
                onExitApp = { finish() }
            )
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppBackgrounded()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppForegrounded()
    }

    override fun onDestroy() {
        soundEngine.detachHostView()
        super.onDestroy()
        if (isFinishing) {
            soundEngine.release()
        }
    }
}
