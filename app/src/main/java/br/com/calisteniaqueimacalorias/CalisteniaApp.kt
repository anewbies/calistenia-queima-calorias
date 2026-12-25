package br.com.calisteniaqueimacalorias

import android.app.Application
import br.com.calisteniaqueimacalorias.data.health.HealthConnectManager
import br.com.calisteniaqueimacalorias.data.local.AppDatabase
import br.com.calisteniaqueimacalorias.data.local.UserPreferencesRepository
import br.com.calisteniaqueimacalorias.data.repository.CalisteniaRepository
import br.com.calisteniaqueimacalorias.util.WorkoutFeedbackManager

class CalisteniaApp : Application() {
    lateinit var repository: CalisteniaRepository
        private set

    lateinit var feedbackManager: WorkoutFeedbackManager
        private set

    lateinit var healthConnectManager: HealthConnectManager
        private set

    override fun onCreate() {
        super.onCreate()
        val database = AppDatabase.getInstance(this)
        val prefs = UserPreferencesRepository(this)
        repository = CalisteniaRepository(database, prefs)
        feedbackManager = WorkoutFeedbackManager(this)
        healthConnectManager = HealthConnectManager(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        feedbackManager.release()
    }
}
