package com.example.kvizist



data class Question(
    val lesson: Int,
    val type: QuestionType,
    val questionText: String,
    val options: List<String>,
    val correctAnswer: String
)