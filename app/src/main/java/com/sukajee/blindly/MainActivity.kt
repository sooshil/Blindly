package com.sukajee.blindly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.room.Room
import com.sukajee.blindly.data.local.database.BlindlyDatabase
import com.sukajee.blindly.ui.BlindlyApp
import com.sukajee.blindly.ui.theme.BlindlyTheme
import com.sukajee.blindly.ui.viewmodel.BlindlyViewModel
import com.sukajee.blindly.data.repository.BlindlyRepository
import kotlin.getValue

class MainActivity : ComponentActivity() {
    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            BlindlyDatabase::class.java,
            "blindly.db"
        ).build()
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
                BlindlyApp(
                    viewModel = viewModel
                )
            }
        }
    }
}