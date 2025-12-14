package com.example.kvizist

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private const val QUIZ_DEBUG = "QUIZ_DEBUG"

@Composable
fun QuizScreen(
    quizManager: QuizManager,
    onQuizFinished: () -> Unit
) {
    var currentQuestion by remember { mutableStateOf(quizManager.getCurrentQuestion()) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }


    LaunchedEffect(currentQuestion) {
        currentQuestion?.let { q ->
            Log.d(QUIZ_DEBUG, "SHOWING question='${q.questionText}' correct='${q.correctAnswer}' options=${q.options}")
        }
    }

    LaunchedEffect(selectedAnswer) {
        if (selectedAnswer != null) {
            Log.d(QUIZ_DEBUG, "User selected: '$selectedAnswer' (will advance in 3s)")
            delay(3000) // wait 3 seconds
            quizManager.moveToNextQuestion()
            if (quizManager.isQuizFinished()) {
                onQuizFinished()
            } else {
                currentQuestion = quizManager.getCurrentQuestion()
                selectedAnswer = null
            }
        }
    }

    currentQuestion?.let {
        QuizContent(
            question = it,
            selectedAnswer = selectedAnswer,
            onAnswerSelected = { answer ->
                if (selectedAnswer == null) {

                    selectedAnswer = answer.trim().replace("\r", "")
                    Log.d(QUIZ_DEBUG, "selectedAnswer stored='${selectedAnswer}'")
                }
            }
        )
    }
}

@Composable
fun QuizContent(
    question: Question,
    selectedAnswer: String?,
    onAnswerSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = question.questionText,
            fontSize = 22.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )


        LaunchedEffect(question, selectedAnswer) {
            Log.d(QUIZ_DEBUG, "QUESTION debug: correct='${question.correctAnswer}' selected='$selectedAnswer'")
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            question.options.forEach { option ->
                AnswerButton(
                    optionText = option,
                    selectedAnswer = selectedAnswer,
                    correctAnswer = question.correctAnswer,
                    isEnabled = selectedAnswer == null,
                    onClick = { onAnswerSelected(option) }
                )
            }
        }
    }
}

@Composable
fun AnswerButton(
    optionText: String,
    selectedAnswer: String?,
    correctAnswer: String,
    onClick: () -> Unit,
    isEnabled: Boolean
) {

    val opt = optionText.trim().replace("\r", "")
    val corr = correctAnswer.trim().replace("\r", "")
    val sel = selectedAnswer?.trim()?.replace("\r", "")


    LaunchedEffect(opt, corr, sel) {
        Log.d(QUIZ_DEBUG, "OPTION='$opt' | CORRECT='$corr' | SELECTED='$sel' | OPT==CORR=${opt == corr}")
    }

    val backgroundColor = when {

        sel != null && opt == sel && sel == corr ->
            Color(0xFF4CAF50)


        sel != null && opt == sel && sel != corr ->
            Color(0xFFF44336)


        else ->
            MaterialTheme.colors.primary
    }

    Button(
        onClick = onClick,
        enabled = isEnabled,
        colors = ButtonDefaults.buttonColors(
            backgroundColor = backgroundColor,
            disabledBackgroundColor = backgroundColor
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = optionText)
    }

}
