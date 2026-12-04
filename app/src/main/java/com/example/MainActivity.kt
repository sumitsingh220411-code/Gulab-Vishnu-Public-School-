package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.GvpsDatabase
import com.example.data.GvpsRepository
import com.example.data.SessionStore
import com.example.notifications.DeadlineNotificationHelper
import com.example.ui.MainPortalScreen
import com.example.viewmodel.SchoolPortalViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DeadlineNotificationHelper.ensureChannel(this)

        val db = GvpsDatabase.getInstance(applicationContext)
        val repository = GvpsRepository(
            dao = db.gvpsDao(),
            sessionStore = SessionStore(applicationContext)
        )
        val viewModel = ViewModelProvider(
            this,
            SchoolPortalViewModel.provideFactory(repository)
        )[SchoolPortalViewModel::class.java]

        setContent {
            MainPortalScreen(viewModel = viewModel)
        }
    }
}
