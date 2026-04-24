package com.example.offlinemcqquizscreen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.offlinemcqquizscreen.repository.QuizRepository
import com.example.offlinemcqquizscreen.room.QuizDatabase
import com.example.offlinemcqquizscreen.ui.screen.QuizScreen
import com.example.offlinemcqquizscreen.viewMdodel.QuizViewModel
import com.example.offlinemcqquizscreen.viewMdodel.QuizViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db  = QuizDatabase.getInstance(applicationContext)
        val repository = QuizRepository(db.questionDao())
        val factory = QuizViewModelFactory(repository)

        setContent {
            val vm: QuizViewModel = viewModel(factory = factory)
            MaterialTheme {
                Surface {
                    QuizScreen(vm)
                }
            }
        }
    }
}

