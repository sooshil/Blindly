package com.sukajee.blindly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.sukajee.blindly.data.local.database.BlindlyDatabase
import com.sukajee.blindly.data.repository.BlindlyRepository
import com.sukajee.blindly.ui.navigation.BlindlyNavigation
import com.sukajee.blindly.ui.theme.BlindlyTheme
import com.sukajee.blindly.ui.viewmodel.BlindlyViewModel

class MainActivity : ComponentActivity() {
    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            BlindlyDatabase::class.java,
            "blindly.db"
        )
            .addMigrations(BlindlyDatabase.MIGRATION_1_2)
            .build()
    }

    private val repository by lazy {
        BlindlyRepository(database.blindlyDao())
    }

    private val viewModel by lazy {
        BlindlyViewModel(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlindlyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BlindlyNavigation(viewModel = viewModel)
                }
            }
        }
    }
}
