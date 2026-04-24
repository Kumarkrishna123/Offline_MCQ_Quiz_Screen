package com.example.offlinemcqquizscreen.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.offlinemcqquizscreen.room.QuestionsEntity
import com.example.offlinemcqquizscreen.viewMdodel.QuizViewModel
import kotlinx.coroutines.delay

@Composable
fun QuizScreen(viewModel: QuizViewModel) {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        delay(1800)
        showSplash = false
    }

    if (showSplash) {
        BubbleThemeBackground {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "OFFLINE QUIZ",
                    color = Color.Black,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    if (uiState.loading) {
        BubbleThemeBackground {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.padding(16.dp), color = Color(0xFF0D3D66))
            }
        }
        return
    }

    val question = uiState.currentQuestion ?: return
    val selected = uiState.selectAnswer[question.id]
    val isLastQuestion = uiState.currentIndex == uiState.questions.lastIndex

    BubbleThemeBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "QUESTION ${uiState.currentIndex + 1} / ${uiState.questions.size}",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF0D3D66),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = uiState.currentIndex,
                transitionSpec = {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 3 } + fadeOut())
                },
                label = "question-change-animation"
            ) { index ->
                val animatedQuestion = uiState.questions[index]
                val options = listOf(
                    animatedQuestion.option1,
                    animatedQuestion.option2,
                    animatedQuestion.option3,
                    animatedQuestion.option4
                )
                val selectedForQuestion = uiState.selectAnswer[animatedQuestion.id]

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = animatedQuestion.questions,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    options.forEachIndexed { optionIndex, option ->
                        OptionCard(
                            text = option,
                            selected = selectedForQuestion == optionIndex,
                            onClick = { viewModel.onOptionsSelected(optionIndex) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.onNextOrSubmit() },
                enabled = selected != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isLastQuestion) "SUBMIT" else "NEXT",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    if (uiState.showResultDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissResultDialog() },
            confirmButton = {
                Button(onClick = { viewModel.restartQuiz() }) {
                    Text("Restart")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissResultDialog() }) { Text("Close") }
            },
            title = { Text("Quiz Result") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF0D3D66), Color(0xFF2A8BEA))
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${uiState.score}/${uiState.questions.size}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Correct Answers",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    uiState.questions.forEachIndexed { index, q ->
                        val selectedIndex = uiState.selectAnswer[q.id]
                        val correctText = optionFromIndex(q, q.correctIndex)
                        val selectedText = selectedIndex?.let { optionFromIndex(q, it) } ?: "Not answered"
                        val isCorrect = selectedIndex == q.correctIndex

                        Text(
                            text = "${index + 1}. ${q.questions}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Correct: $correctText",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF0F7A39)
                        )
                        Text(
                            text = "Your answer: $selectedText",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCorrect) Color(0xFF0F7A39) else Color(0xFFB52020)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        )
    }
}

@Composable
private fun OptionCard(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) Color(0xFF0F2844) else Color(0xFFF6F9FF),
        label = "option-bg-color"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.Black,
        label = "option-text-color"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 250f),
        label = "option-scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color.White,
                    unselectedColor = Color(0xFF2A6AA3)
                )
            )
            Text(
                text = text,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .weight(1f),
                color = textColor
            )
        }
    }
}

@Composable
private fun BubbleThemeBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF0F8FF), Color(0xFFE4F3FF), Color(0xFFD7ECFF))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .offset(x = (-45).dp, y = (-30).dp)
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(Color(0xFF9BD2FF).copy(alpha = 0.45f))
        )
        Box(
            modifier = Modifier
                .size(120.dp)
                .offset(x = 28.dp, y = 40.dp)
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(Color(0xFF73B9F4).copy(alpha = 0.4f))
        )
        Box(
            modifier = Modifier
                .size(190.dp)
                .offset(x = 45.dp, y = 35.dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(Color(0xFF8CC8FF).copy(alpha = 0.5f))
        )
        Box(
            modifier = Modifier
                .size(125.dp)
                .offset(x = (-18).dp, y = (-28).dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(Color(0xFF5EA7EA).copy(alpha = 0.35f))
        )

        content()
    }
}

private fun optionFromIndex(question: QuestionsEntity, index: Int): String {
    return when (index) {
        0 -> question.option1
        1 -> question.option2
        2 -> question.option3
        3 -> question.option4
        else -> "Unknown option"
    }
}
