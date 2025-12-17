package com.qemi.itenglishquiz.presentation.quiz

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.qemi.itenglishquiz.R
import com.qemi.itenglishquiz.databinding.ActivityQuizResultsBinding
import com.qemi.itenglishquiz.presentation.main.MainActivity
import org.json.JSONArray

class QuizResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizResultsBinding
    private var quizId: Int = 0
    private var quizTitle: String = ""
    private var score: Int = 0
    private var totalQuestions: Int = 0
    private lateinit var resultsJson: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Получаем данные из Intent
        quizId = intent.getIntExtra("QUIZ_ID", 0)
        quizTitle = intent.getStringExtra("QUIZ_TITLE") ?: "Тест"
        score = intent.getIntExtra("SCORE", 0)
        totalQuestions = intent.getIntExtra("TOTAL_QUESTIONS", 0)
        resultsJson = intent.getStringExtra("RESULTS_JSON") ?: "[]"

        setupToolbar()
        displayResults()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Результаты теста"
        binding.toolbar.setNavigationOnClickListener {
            goToHome()
        }
    }

    private fun displayResults() {
        // Устанавливаем название теста
        binding.quizTitle.text = quizTitle

        // Рассчитываем проценты
        val percentage = if (totalQuestions > 0) {
            (score * 100) / totalQuestions
        } else {
            0
        }

        // Устанавливаем процент
        binding.scorePercentage.text = "$percentage%"

        // Устанавливаем прогресс бар
        binding.scoreProgressBar.progress = percentage

        // Устанавливаем текст результата
        val resultText = when {
            percentage >= 90 -> "Отлично!"
            percentage >= 70 -> "Хорошо!"
            percentage >= 50 -> "Удовлетворительно"
            else -> "Попробуйте ещё раз"
        }
        binding.scoreText.text = resultText

        // Устанавливаем детальную статистику
        val correct = score
        val incorrect = totalQuestions - score
        binding.correctAnswers.text = "$correct/$totalQuestions"
        binding.incorrectAnswers.text = "$incorrect/$totalQuestions"

        // Отображаем детальные результаты
        displayDetailedResults()
    }

    private fun displayDetailedResults() {
        try {
            val jsonArray = JSONArray(resultsJson)

            for (i in 0 until jsonArray.length()) {
                val resultObj = jsonArray.getJSONObject(i)
                val question = resultObj.getString("question")
                val userAnswer = resultObj.getString("userAnswer")
                val correctAnswer = resultObj.getString("correctAnswer")
                val explanation = resultObj.optString("explanation", "")
                val isCorrect = resultObj.getBoolean("isCorrect")

                addQuestionResultView(
                    questionNumber = i + 1,
                    question = question,
                    userAnswer = userAnswer,
                    correctAnswer = correctAnswer,
                    explanation = explanation,
                    isCorrect = isCorrect
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun addQuestionResultView(
        questionNumber: Int,
        question: String,
        userAnswer: String,
        correctAnswer: String,
        explanation: String,
        isCorrect: Boolean
    ) {
        val inflater = LayoutInflater.from(this)
        val resultView = inflater.inflate(R.layout.item_question_result, binding.resultsContainer, false)

        // Настраиваем элементы
        val statusIcon = resultView.findViewById<ImageView>(R.id.statusIcon)
        val questionNumberText = resultView.findViewById<TextView>(R.id.questionNumber)
        val questionText = resultView.findViewById<TextView>(R.id.questionText)
        val userAnswerText = resultView.findViewById<TextView>(R.id.userAnswerText)
        val correctAnswerText = resultView.findViewById<TextView>(R.id.correctAnswerText)
        val explanationLabel = resultView.findViewById<TextView>(R.id.explanationLabel)
        val explanationText = resultView.findViewById<TextView>(R.id.explanationText)

        // Устанавливаем статус
        val (iconRes, iconTint) = if (isCorrect) {
            Pair(
                android.R.drawable.checkbox_on_background,
                ContextCompat.getColor(this, R.color.success_green)
            )
        } else {
            Pair(
                android.R.drawable.ic_delete,
                ContextCompat.getColor(this, R.color.error_red)
            )
        }

        statusIcon.setImageResource(iconRes)
        statusIcon.setColorFilter(iconTint)

        // Устанавливаем номер вопроса
        questionNumberText.text = "Вопрос #$questionNumber"

        // Устанавливаем текст вопроса
        questionText.text = question

        // Устанавливаем ответ пользователя
        userAnswerText.text = formatAnswer(userAnswer, correctAnswer)
        userAnswerText.setTextColor(
            ContextCompat.getColor(
                this,
                if (isCorrect) R.color.success_green else R.color.error_red
            )
        )

        // Устанавливаем правильный ответ
        correctAnswerText.text = formatCorrectAnswer(correctAnswer)

        // Устанавливаем объяснение, если есть
        if (explanation.isNotEmpty()) {
            explanationLabel.visibility = android.view.View.VISIBLE
            explanationText.visibility = android.view.View.VISIBLE
            explanationText.text = explanation
        }

        binding.resultsContainer.addView(resultView)
    }

    private fun formatAnswer(userAnswer: String, correctAnswer: String): String {
        return if (userAnswer.isEmpty()) {
            "Не отвечено"
        } else {
            // Преобразуем "1,2" в "Варианты 1, 2"
            val answers = userAnswer.split(",")
            if (answers.size > 1) {
                "Варианты: ${answers.joinToString(", ")}"
            } else {
                "Вариант: $userAnswer"
            }
        }
    }

    private fun formatCorrectAnswer(correctAnswer: String): String {
        val answers = correctAnswer.split(",")
        return if (answers.size > 1) {
            "Варианты: ${answers.joinToString(", ")}"
        } else {
            "Вариант: $correctAnswer"
        }
    }

    private fun setupClickListeners() {
        binding.retryButton.setOnClickListener {
            retryQuiz()
        }

        binding.homeButton.setOnClickListener {
            goToHome()
        }
    }

    private fun retryQuiz() {
        val intent = Intent(this, TakeQuizActivity::class.java).apply {
            putExtra("QUIZ_ID", quizId)
        }
        startActivity(intent)
        finish()
    }

    private fun goToHome() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}