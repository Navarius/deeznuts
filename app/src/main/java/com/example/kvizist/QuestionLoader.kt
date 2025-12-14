package com.example.kvizist.data

import android.content.Context
import android.util.Log
import com.example.kvizist.Question
import com.example.kvizist.QuestionType

object QuestionLoader {

    private const val TAG = "QUIZ_LOADER"

    fun loadQuestions(context: Context): List<Question> {
        val inputStream = context.assets.open("questions.txt")
        val text = inputStream.bufferedReader().use { it.readText() }

        val blocks = text
            .replace("\r\n", "\n")   // normalize Windows line endings
            .replace("\r", "\n")
            .split("\n\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val questions = mutableListOf<Question>()

        for ((idx, block) in blocks.withIndex()) {
            val question = parseBlock(block)
            if (question != null) {
                questions.add(question)
            } else {
                Log.w(TAG, "Skipping malformed block #$idx:\n$block")
            }
        }


        for ((i, q) in questions.withIndex()) {
            Log.d(TAG, "Q[$i] lesson=${q.lesson} type=${q.type} question='${q.questionText}' correct='${q.correctAnswer}' options=${q.options}")
        }

        return questions
    }
}

private fun parseBlock(block: String): Question? {
    val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.isEmpty()) return null

    var lesson = 0
    var type: QuestionType? = null
    var questionText = ""
    val options = mutableListOf<String>()
    var correctAnswer = ""

    for (line in lines) {
        when {
            line.startsWith("LESSON:") -> {
                lesson = line.removePrefix("LESSON:").trim().toIntOrNull() ?: 0
            }

            line.startsWith("TYPE:") -> {
                type = when (line.removePrefix("TYPE:").trim().uppercase()) {
                    "MC" -> QuestionType.MC
                    "TF" -> QuestionType.TF
                    else -> null
                }
            }

            line.startsWith("QUESTION:") -> {
                questionText = line.removePrefix("QUESTION:").trim()
            }

            line.startsWith("A:") ||
                    line.startsWith("B:") ||
                    line.startsWith("C:") ||
                    line.startsWith("D:") -> {

                options.add(line.substringAfter(":").trim().replace("\r", ""))
            }

            line.equals("TRUE", ignoreCase = true) || line.equals("FALSE", ignoreCase = true) -> {
                options.add(line.trim().replace("\r", ""))
            }

            line.startsWith("ANSWER:") -> {
                val answerVal = line.removePrefix("ANSWER:").trim().replace("\r", "")
                correctAnswer = when (type) {
                    QuestionType.MC -> {

                        val index = when (answerVal.uppercase()) {
                            "A" -> 0
                            "B" -> 1
                            "C" -> 2
                            "D" -> 3
                            else -> -1
                        }
                        if (index in options.indices) options[index].trim() else ""
                    }
                    QuestionType.TF -> answerVal.uppercase().trim()
                    else -> ""
                }
            }
        }
    }


    val normalizedOptions = options.map { it.trim().replace("\r", "") }
    val normalizedCorrect = correctAnswer.trim().replace("\r", "")

    if (type == null || questionText.isEmpty() || normalizedOptions.isEmpty() || normalizedCorrect.isEmpty()) return null

    return Question(
        lesson = lesson,
        type = type,
        questionText = questionText.trim(),
        options = normalizedOptions,
        correctAnswer = normalizedCorrect
    )
}
