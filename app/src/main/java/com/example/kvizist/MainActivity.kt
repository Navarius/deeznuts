package com.example.kvizist

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import com.example.kvizist.ui.theme.KviziSTTheme
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kvizist.data.QuestionLoader
import androidx.compose.ui.platform.LocalContext


object Routes {
    const val HOME = "home"
    const val QUIZ = "quiz"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center){
                        Spacer(Modifier.height(30.dp))
                        val navController = rememberNavController()
                        NavHost(navController = navController, startDestination = Routes.HOME) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    onStartQuiz = { navController.navigate(Routes.QUIZ) }
                                )
                            }
                            composable(Routes.QUIZ) {
                                val context = LocalContext.current

                                val allQuestions = remember {
                                    QuestionLoader.loadQuestions(context)
                                }

                                val quizManager = remember {
                                    QuizManager(allQuestions)
                                }

                                QuizScreen(
                                    quizManager = quizManager,
                                    onQuizFinished = {
                                        navController.popBackStack(Routes.HOME, inclusive = false)
                                    }
                                )
                            }


                        }

                    }

                }
            }
        }
    }
}

@Composable
fun HomeScreen(onStartQuiz: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "KviziST",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(onClick = onStartQuiz, modifier = Modifier.fillMaxWidth(0.8f)) {
                Text(text = "Start Quiz")
            }

            Button(onClick = { /* Stats - sprint 2 */ }, modifier = Modifier.fillMaxWidth(0.8f)) {
                Text(text = "Statistics")
            }

            Button(onClick = { /* Settings - sprint 2 */ }, modifier = Modifier.fillMaxWidth(0.8f)) {
                Text(text = "Settings")
            }
        }
    }
}



