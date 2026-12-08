package com.shivamsahu.plan

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.notifications.ReminderReceiver
import com.shivamsahu.plan.ui.PlanApp

class MainActivity : ComponentActivity() {

    private lateinit var store: PlanStore
    private var pendingDestination by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        store = PlanStore(applicationContext)
        pendingDestination = intent?.getStringExtra(ReminderReceiver.EXTRA_DESTINATION)

        setContent {
            PlanApp(
                store = store,
                initialDestination = pendingDestination,
                onDestinationHandled = { pendingDestination = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDestination = intent.getStringExtra(ReminderReceiver.EXTRA_DESTINATION)
    }
}
