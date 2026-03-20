package com.example.mathgameapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mathgameapp.ui.theme.MathGameAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MathGameAppTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MathGameApp()
                }
            }
        }
    }
}

@Composable
fun MathGameApp() {

    var currentScreen by rememberSaveable { mutableStateOf("start") }

    var numberOfQuestionsInput by rememberSaveable { mutableStateOf("") }

    var totalQuestions by rememberSaveable { mutableIntStateOf(0) }
    var currentQuestionNumber by rememberSaveable { mutableIntStateOf(1) }
    var correctAnswers by rememberSaveable { mutableIntStateOf(0) }
    var wrongAnswers by rememberSaveable { mutableIntStateOf(0) }

    var firstNumber by rememberSaveable { mutableIntStateOf(0) }
    var secondNumber by rememberSaveable { mutableIntStateOf(0) }

    var answerInput by rememberSaveable { mutableStateOf("") }
    var startScreenError by rememberSaveable { mutableStateOf("") }
    var feedbackMessage by rememberSaveable { mutableStateOf("") }
    var progressValue by rememberSaveable { mutableFloatStateOf(0f) }

    fun generateNewQuestion() {
        firstNumber = (1..20).random()
        secondNumber = (1..20).random()
    }

    fun resetGame() {
        currentScreen = "start"
        numberOfQuestionsInput = ""
        totalQuestions = 0
        currentQuestionNumber = 1
        correctAnswers = 0
        wrongAnswers = 0
        firstNumber = 0
        secondNumber = 0
        answerInput = ""
        startScreenError = ""
        feedbackMessage = ""
        progressValue = 0f
    }

    when (currentScreen) {
        "start" -> {
            StartScreen(
                numberOfQuestionsInput = numberOfQuestionsInput,
                onInputChange = { numberOfQuestionsInput = it },
                errorMessage = startScreenError,
                onStartClick = {
                    val total = numberOfQuestionsInput.toIntOrNull()

                    if (total == null || total <= 0) {
                        startScreenError = "Please enter a number greater than 0."
                    } else {
                        totalQuestions = total
                        currentQuestionNumber = 1
                        correctAnswers = 0
                        wrongAnswers = 0
                        answerInput = ""
                        feedbackMessage = ""
                        startScreenError = ""
                        progressValue = 1f / totalQuestions
                        generateNewQuestion()
                        currentScreen = "question"
                    }
                }
            )
        }

        "question" -> {
            QuestionScreen(
                currentQuestionNumber = currentQuestionNumber,
                totalQuestions = totalQuestions,
                firstNumber = firstNumber,
                secondNumber = secondNumber,
                answerInput = answerInput,
                onAnswerChange = { answerInput = it },
                correctAnswers = correctAnswers,
                wrongAnswers = wrongAnswers,
                feedbackMessage = feedbackMessage,
                progressValue = progressValue,
                onNextClick = {
                    val userAnswer = answerInput.toIntOrNull()
                    val correctAnswer = firstNumber + secondNumber

                    if (userAnswer == correctAnswer) {
                        correctAnswers++
                        feedbackMessage = "Correct!"
                    } else {
                        wrongAnswers++
                        feedbackMessage = "Wrong! Correct answer: $correctAnswer"
                    }

                    if (currentQuestionNumber == totalQuestions) {
                        currentScreen = "result"
                    } else {
                        currentQuestionNumber++
                        answerInput = ""
                        progressValue = currentQuestionNumber.toFloat() / totalQuestions.toFloat()
                        generateNewQuestion()
                    }
                },
                onCancelClick = {
                    resetGame()
                }
            )
        }

        "result" -> {
            ResultScreen(
                totalQuestions = totalQuestions,
                correctAnswers = correctAnswers,
                wrongAnswers = wrongAnswers,
                onPlayAgainClick = {
                    resetGame()
                }
            )
        }
    }
}

@Composable
fun StartScreen(
    numberOfQuestionsInput: String,
    onInputChange: (String) -> Unit,
    errorMessage: String,
    onStartClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Math Game",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Practice addition in a fun\nand simple way!",
                    fontSize = 16.sp,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(28.dp))

                OutlinedTextField(
                    value = numberOfQuestionsInput,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() }) {
                            onInputChange(newValue)
                        }
                    },
                    label = { Text("Number of Questions") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFD32F2F),
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }

                Button(
                    onClick = onStartClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2563EB)
                    )
                ) {
                    Text(
                        text = "Start Game",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun QuestionScreen(
    currentQuestionNumber: Int,
    totalQuestions: Int,
    firstNumber: Int,
    secondNumber: Int,
    answerInput: String,
    onAnswerChange: (String) -> Unit,
    correctAnswers: Int,
    wrongAnswers: Int,
    feedbackMessage: String,
    progressValue: Float,
    onNextClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Question $currentQuestionNumber of $totalQuestions",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF374151)
        )

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { progressValue },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScoreCard(
                title = "Correct",
                value = correctAnswers.toString(),
                modifier = Modifier.weight(1f),
                valueColor = Color(0xFF15803D)
            )

            ScoreCard(
                title = "Wrong",
                value = wrongAnswers.toString(),
                modifier = Modifier.weight(1f),
                valueColor = Color(0xFFDC2626)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Solve this question",
                    fontSize = 16.sp,
                    color = Color(0xFF6B7280)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "$firstNumber + $secondNumber = ?",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = answerInput,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            onAnswerChange(newValue)
                        }
                    },
                    label = { Text("Your Answer") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (feedbackMessage.isNotEmpty()) {
                    Text(
                        text = feedbackMessage,
                        color = if (feedbackMessage.startsWith("Correct")) {
                            Color(0xFF15803D)
                        } else {
                            Color(0xFFDC2626)
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onNextClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB)
                        )
                    ) {
                        Text(
                            text = "Next",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = onCancelClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFEF4444)
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                color = Color(0xFF6B7280)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

@Composable
fun ResultScreen(
    totalQuestions: Int,
    correctAnswers: Int,
    wrongAnswers: Int,
    onPlayAgainClick: () -> Unit
) {
    val scorePercent = if (totalQuestions > 0) {
        (correctAnswers * 100) / totalQuestions
    } else {
        0
    }

    val resultMessage = when {
        scorePercent == 100 -> "Perfect score!"
        scorePercent >= 80 -> "Great job!"
        scorePercent >= 50 -> "Nice work!"
        else -> "Keep practicing!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Game Over",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = resultMessage,
                    fontSize = 17.sp,
                    color = Color(0xFF6B7280)
                )

                Spacer(modifier = Modifier.height(26.dp))

                ResultInfoRow("Total Questions", totalQuestions.toString())
                Spacer(modifier = Modifier.height(10.dp))
                ResultInfoRow("Correct Answers", correctAnswers.toString())
                Spacer(modifier = Modifier.height(10.dp))
                ResultInfoRow("Wrong Answers", wrongAnswers.toString())
                Spacer(modifier = Modifier.height(10.dp))
                ResultInfoRow("Score", "$scorePercent%")

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = onPlayAgainClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2563EB)
                    )
                ) {
                    Text(
                        text = "Play Again",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun ResultInfoRow(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 16.sp,
                color = Color(0xFF374151)
            )

            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
        }
    }
}