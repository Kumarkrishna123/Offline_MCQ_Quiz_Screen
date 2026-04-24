package com.example.offlinemcqquizscreen.ui.screen

import android.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.offlinemcqquizscreen.ui.theme.Typography
import com.example.offlinemcqquizscreen.viewMdodel.QuizViewModel

@Composable
fun QuizScreen(viewModel : QuizViewModel) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if(uiState.loading){
        Column(modifier = Modifier.fillMaxSize() , verticalArrangement = Arrangement.Center) {
            CircularProgressIndicator(Modifier.padding(16.dp))
        }
        return
    }

    val question = uiState.currentQuestion ?: return
    val options  = listOf(question.option1 , question.option2 , question.option3 , question.option4)
    val selected = uiState.selectAnswer[question.id]

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
        , verticalArrangement = Arrangement.spacedBy(16.dp)) {

        Text(
            text = "Question${uiState.currentIndex +1} / ${uiState.questions.size}" ,
            style = MaterialTheme.typography.titleMedium
        )
        Text(text = question.questions , style = MaterialTheme.typography.titleLarge)


        options.forEachIndexed { index, option ->
            Row(Modifier
                .fillMaxWidth()
                .clickable { viewModel.onOptionsSelected(index) }
                .padding(vertical = 4.dp)
                ) {

                RadioButton(
                    selected = selected == index,
                    onClick = { viewModel.onOptionsSelected(index) }
                )
                Text(
                    text = option,
                    modifier = Modifier.padding(start =8.dp , top = 12.dp )
                )
            }
        }



        Button(
            onClick = {viewModel.onNextOrSubmit()},
            enabled = selected != null
        ) {
            val isLast =  uiState.currentIndex == uiState.questions.lastIndex
            if (isLast) "Submit" else "Next"
        }
    }


    if(uiState.showResultDialog){
        AlertDialog(
            onDismissRequest = {viewModel.dismissResultDialog()},
            confirmButton = {
                Button(onClick = { viewModel.restartQuiz() }) {
                    Text("Restart")
                }
            },
            dismissButton = {
                TextButton(onClick = {viewModel.dismissResultDialog()}) {Text("Close")}
            },
            title = { Text("Result") },
            text = { Text("Your Scored${uiState.score}/${uiState.questions.size}") }

        )
    }



}