package com.arrowpuzzle.offline

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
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
        enableEdgeToEdge()

        soundEngine = SoundEngine(applicationContext)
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
                onUpdateKeepScreenOn = { keepOn ->
                    if (keepOn) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                },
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
        super.onDestroy()
        if (isFinishing) {
            soundEngine.release()
        }
    }
}
