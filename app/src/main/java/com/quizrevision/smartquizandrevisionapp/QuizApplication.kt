package com.quizrevision.smartquizandrevisionapp

import android.app.Application
import com.quizrevision.smartquizandrevisionapp.data.AppContainer
import com.quizrevision.smartquizandrevisionapp.data.DefaultAppContainer
import com.quizrevision.smartquizandrevisionapp.data.local.DefaultDataSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class QuizApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)

        // Seed database on background thread if empty
        CoroutineScope(Dispatchers.IO).launch {
            DefaultDataSeeder.seedIfEmpty(container.database)
        }
    }
}
