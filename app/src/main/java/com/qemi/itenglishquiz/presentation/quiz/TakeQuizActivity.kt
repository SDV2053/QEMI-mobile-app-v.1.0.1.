package com.qemi.itenglishquiz.presentation.quiz

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.qemi.itenglishquiz.R
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.entities.Quiz
import com.qemi.itenglishquiz.data.local.entities.QuizQuestion
import com.qemi.itenglishquiz.databinding.ActivityTakeQuizBinding
import org.json.JSONArray
import com.qemi.itenglishquiz.data.local.DatabaseContract
import java.util.Locale

class TakeQuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTakeQuizBinding
    private lateinit var dbHelper: DatabaseHelper

    private var quizId: Int = 0
    private lateinit var quiz: Quiz
    private var questions: List<QuizQuestion> = emptyList()
    private var currentQuestionIndex = 0
    private val userAnswers = mutableMapOf<Int, String>() // questionId -> answer

    override fun onCreate(savedInstanceState: Bundle?) {
        // Установить русскую локаль
        setRussianLocale()

        super.onCreate(savedInstanceState)
        binding = ActivityTakeQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        // Получаем ID теста из Intent
        quizId = intent.getIntExtra("QUIZ_ID", 0)
        if (quizId == 0) {
            Toast.makeText(this, "Ошибка: тест не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadQuizData()
        setupClickListeners()
        displayQuestion(currentQuestionIndex)
    }

    private fun setRussianLocale() {
        val locale = Locale("ru", "RU")
        Locale.setDefault(locale)

        val config = resources.configuration
        config.setLocale(locale)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            createConfigurationContext(config)
        }
        resources.updateConfiguration(config, resources.displayMetrics)
    }

    private fun loadQuizData() {
        // Загружаем тест
        quiz = dbHelper.getQuizById(quizId) ?: run {
            Toast.makeText(this, "Тест не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Загружаем вопросы
        questions = dbHelper.getQuestionsForQuiz(quizId)

        if (questions.isEmpty()) {
            Toast.makeText(this, "В тесте нет вопросов", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
    }

    private fun setupClickListeners() {
        binding.prevButton.setOnClickListener {
            if (currentQuestionIndex > 0) {
                saveCurrentAnswer()
                currentQuestionIndex--
                displayQuestion(currentQuestionIndex)
            }
        }

        binding.nextButton.setOnClickListener {
            saveCurrentAnswer()
            if (currentQuestionIndex < questions.size - 1) {
                currentQuestionIndex++
                displayQuestion(currentQuestionIndex)
            } else {
                // Последний вопрос - показываем кнопку завершения
                binding.nextButton.visibility = android.view.View.GONE
                binding.finishButton.visibility = android.view.View.VISIBLE
            }
        }

        binding.finishButton.setOnClickListener {
            saveCurrentAnswer()
            finishQuiz()
        }
    }

    private fun displayQuestion(questionIndex: Int) {
        val question = questions[questionIndex]

        // Обновляем счётчик вопросов
        binding.questionCounter.text = "Вопрос ${questionIndex + 1}/${questions.size}"

        // Обновляем прогресс бар
        val progress = ((questionIndex + 1) * 100) / questions.size
        binding.progressBar.progress = progress

        // Устанавливаем текст вопроса
        binding.questionTextView.text = question.text

        // Очищаем контейнер вариантов
        binding.optionsContainer.removeAllViews()

        // Получаем варианты ответов
        val options = question.getOptionsList()

        // Добавляем варианты ответов
        val inflater = LayoutInflater.from(this)
        for ((index, optionText) in options.withIndex()) {
            val optionView = inflater.inflate(R.layout.item_option, binding.optionsContainer, false)

            val optionNumber = optionView.findViewById<TextView>(R.id.optionNumber)
            optionNumber.text = "${index + 1}"

            val optionTextView = optionView.findViewById<TextView>(R.id.optionText)
            optionTextView.text = optionText

            val checkBox = optionView.findViewById<CheckBox>(R.id.optionCheckBox)

            // Восстанавливаем сохранённый ответ
            val savedAnswer = userAnswers[question.id]
            if (savedAnswer != null && savedAnswer == (index + 1).toString()) {
                checkBox.isChecked = true
            }

            // Обработчик выбора варианта
            optionView.setOnClickListener {
                // Для одиночного выбора снимаем выбор с других вариантов
                if (question.type == "single") {
                    for (i in 0 until binding.optionsContainer.childCount) {
                        val child = binding.optionsContainer.getChildAt(i)
                        child.findViewById<CheckBox>(R.id.optionCheckBox).isChecked = false
                    }
                }
                checkBox.isChecked = !checkBox.isChecked
            }

            checkBox.setOnClickListener {
                // Предотвращаем двойное срабатывание
                it.isPressed = false
            }

            binding.optionsContainer.addView(optionView)
        }

        // Управляем видимостью кнопок
        binding.prevButton.visibility = if (questionIndex > 0) android.view.View.VISIBLE else android.view.View.GONE
        binding.nextButton.visibility = if (questionIndex < questions.size - 1) android.view.View.VISIBLE else android.view.View.GONE
        binding.finishButton.visibility = if (questionIndex == questions.size - 1) android.view.View.VISIBLE else android.view.View.GONE

        // Обновляем текст кнопки "Далее"
        binding.nextButton.text = if (questionIndex == questions.size - 1) "Завершить" else "Далее"
    }

    private fun saveCurrentAnswer() {
        val question = questions[currentQuestionIndex]
        var selectedAnswer = ""

        // Получаем выбранные варианты
        for (i in 0 until binding.optionsContainer.childCount) {
            val optionView = binding.optionsContainer.getChildAt(i)
            val checkBox = optionView.findViewById<CheckBox>(R.id.optionCheckBox)

            if (checkBox.isChecked) {
                val optionNumber = optionView.findViewById<TextView>(R.id.optionNumber).text.toString()
                if (selectedAnswer.isNotEmpty()) {
                    selectedAnswer += ","
                }
                selectedAnswer += optionNumber
            }
        }

        if (selectedAnswer.isNotEmpty()) {
            userAnswers[question.id] = selectedAnswer
        }
    }

    private fun finishQuiz() {
        // Подсчитываем результат
        var score = 0
        val results = mutableListOf<QuestionResult>()

        for (question in questions) {
            val userAnswer = userAnswers[question.id] ?: ""
            val isCorrect = userAnswer == question.correctAnswer

            if (isCorrect) {
                score++
            }

            results.add(QuestionResult(
                question = question.text,
                userAnswer = userAnswer,
                correctAnswer = question.correctAnswer,
                explanation = question.explanation,
                isCorrect = isCorrect
            ))
        }

        // Сохраняем результат
        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", 0)

        if (userId > 0) {
            // Преобразуем ответы в JSON
            val answersJson = JSONArray().apply {
                for (result in results) {
                    put(org.json.JSONObject().apply {
                        put("question", result.question)
                        put("userAnswer", result.userAnswer)
                        put("correctAnswer", result.correctAnswer)
                        put("isCorrect", result.isCorrect)
                    })
                }
            }.toString()

            dbHelper.saveQuizResult(userId, quizId, score, questions.size, answersJson)
        }

        // Переходим к результатам
        val intent = Intent(this, QuizResultsActivity::class.java).apply {
            putExtra("QUIZ_ID", quizId)
            putExtra("QUIZ_TITLE", quiz.title)
            putExtra("SCORE", score)
            putExtra("TOTAL_QUESTIONS", questions.size)
            putExtra("RESULTS_JSON", resultsToJson(results))
        }
        startActivity(intent)
        finish()
    }

    private fun resultsToJson(results: List<QuestionResult>): String {
        val jsonArray = JSONArray()
        for (result in results) {
            jsonArray.put(org.json.JSONObject().apply {
                put("question", result.question)
                put("userAnswer", result.userAnswer)
                put("correctAnswer", result.correctAnswer)
                put("explanation", result.explanation ?: "")
                put("isCorrect", result.isCorrect)
            })
        }
        return jsonArray.toString()
    }

    // Добавляем методы в DatabaseHelper
    private fun DatabaseHelper.getQuizById(quizId: Int): Quiz? {
        val db = this.readableDatabase
        val cursor = db.query(
            DatabaseContract.TABLE_QUIZZES,
            null,
            "${DatabaseContract.COLUMN_QUIZ_ID} = ? AND ${DatabaseContract.COLUMN_QUIZ_IS_ACTIVE} = 1",
            arrayOf(quizId.toString()),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            Quiz(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_ID)),
                title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_TITLE)),
                description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_DESCRIPTION)),
                category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_CATEGORY)),
                difficulty = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_DIFFICULTY)),
                questionsJson = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_QUESTIONS_JSON)),
                createdByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_CREATED_BY)),
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_CREATED_AT)),
                isActive = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_IS_ACTIVE)) == 1
            )
        } else {
            null
        }.also { cursor?.close() }
    }

    private fun DatabaseHelper.getQuestionsForQuiz(quizId: Int): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        val db = this.readableDatabase
        val cursor = db.query(
            DatabaseContract.TABLE_QUESTIONS,
            null,
            "${DatabaseContract.COLUMN_QUESTION_QUIZ_ID} = ?",
            arrayOf(quizId.toString()),
            null, null,
            "${DatabaseContract.COLUMN_QUESTION_ORDER} ASC"
        )

        while (cursor.moveToNext()) {
            val question = QuizQuestion(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_ID)),
                text = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_TEXT)),
                type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_TYPE)),
                optionsJson = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_OPTIONS_JSON)),
                correctAnswer = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_CORRECT_ANSWER)),
                explanation = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_EXPLANATION)).takeIf { !it.isNullOrEmpty() },
                quizId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_QUIZ_ID)),
                order = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_ORDER))
            )
            questions.add(question)
        }
        cursor?.close()
        return questions
    }

    private fun DatabaseHelper.saveQuizResult(
        userId: Int,
        quizId: Int,
        score: Int,
        totalQuestions: Int,
        answersJson: String
    ): Long {
        val db = this.writableDatabase
        val values = android.content.ContentValues().apply {
            put(DatabaseContract.COLUMN_RESULT_USER_ID, userId)
            put(DatabaseContract.COLUMN_RESULT_QUIZ_ID, quizId)
            put(DatabaseContract.COLUMN_RESULT_SCORE, score)
            put(DatabaseContract.COLUMN_RESULT_TOTAL_QUESTIONS, totalQuestions)
            put(DatabaseContract.COLUMN_RESULT_ANSWERS_JSON, answersJson)
            put(DatabaseContract.COLUMN_RESULT_COMPLETED_AT, System.currentTimeMillis())
        }
        return db.insert(DatabaseContract.TABLE_RESULTS, null, values)
    }

    data class QuestionResult(
        val question: String,
        val userAnswer: String,
        val correctAnswer: String,
        val explanation: String?,
        val isCorrect: Boolean
    )

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}