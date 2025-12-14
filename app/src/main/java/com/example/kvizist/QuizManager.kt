package com.example.kvizist

class QuizManager(allQuestions: List<Question>) {

    private val quizQuestions: List<Question>
    private var currentIndex = 0

    init {
        quizQuestions = prepareQuizQuestions(allQuestions)
    }


    private fun prepareQuizQuestions(allQuestions: List<Question>): List<Question> {
        val result = mutableListOf<Question>()

        val questionsByLesson = allQuestions.groupBy { it.lesson }

        for (lesson in 1..5) {
            val lessonQuestions = questionsByLesson[lesson]

            if (!lessonQuestions.isNullOrEmpty()) {
                val randomQuestion = lessonQuestions.random()
                result.add(randomQuestion)
            }
        }

        return result
    }

    fun getCurrentQuestion(): Question? {
        return if (currentIndex < quizQuestions.size) {
            quizQuestions[currentIndex]
        } else {
            null
        }
    }

    fun moveToNextQuestion() {
        currentIndex++
    }

    fun isQuizFinished(): Boolean {
        return currentIndex >= quizQuestions.size
    }

    fun reset() {
        currentIndex = 0
    }
}
