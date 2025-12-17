package com.qemi.itenglishquiz.presentation.quiz

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.qemi.itenglishquiz.R
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.entities.Quiz
import com.qemi.itenglishquiz.data.local.entities.QuizQuestion
import com.qemi.itenglishquiz.databinding.ActivityCreateQuizBinding
import org.json.JSONArray
import java.util.Locale

class CreateQuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateQuizBinding
    private lateinit var dbHelper: DatabaseHelper
    private val questionViews = mutableListOf<View>()
    private var questionCounter = 1
    private var isEditMode = false
    private var editingQuizId = 0

    // Категории и сложности
    private val categories = arrayOf(
        "IT Общие",
        "Программирование",
        "Базы данных",
        "Сети",
        "Безопасность",
        "DevOps",
        "Мобильная разработка",
        "Веб-разработка"
    )

    private val difficulties = arrayOf("Лёгкий", "Средний", "Сложный")
    private val questionTypes = arrayOf("Одиночный выбор")

    override fun onCreate(savedInstanceState: Bundle?) {
        // Установить русскую локаль
        setRussianLocale()

        super.onCreate(savedInstanceState)
        binding = ActivityCreateQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        // Проверяем режим редактирования
        isEditMode = intent.getBooleanExtra("EDIT_MODE", false)
        if (isEditMode) {
            editingQuizId = intent.getIntExtra("QUIZ_ID", 0)
            supportActionBar?.title = "Редактировать тест"
            binding.saveButton.text = "Обновить тест"
        }

        setupToolbar()
        setupSpinners()
        setupClickListeners()

        if (isEditMode && editingQuizId > 0) {
            // Загружаем существующий тест для редактирования
            loadQuizForEditing()
        } else {
            // Добавляем первый вопрос по умолчанию для нового теста
            addQuestionView()
        }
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

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (isEditMode) "Редактировать тест" else "Создать тест"
        binding.toolbar.setNavigationOnClickListener {
            showCancelConfirmation()
        }
    }

    private fun setupSpinners() {
        // Настройка спиннера категорий
        val categoryAdapter = ArrayAdapter(
            this,
            R.layout.spinner_item,
            categories
        )
        categoryAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        binding.categorySpinner.adapter = categoryAdapter

        // Настройка спиннера сложности
        val difficultyAdapter = ArrayAdapter(
            this,
            R.layout.spinner_item,
            difficulties
        )
        difficultyAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        binding.difficultySpinner.adapter = difficultyAdapter
    }

    private fun setupClickListeners() {
        binding.addQuestionButton.setOnClickListener {
            addQuestionView()
        }

        binding.saveButton.setOnClickListener {
            if (isEditMode) {
                updateQuiz()
            } else {
                saveQuiz()
            }
        }

        binding.cancelButton.setOnClickListener {
            showCancelConfirmation()
        }
    }

    private fun loadQuizForEditing() {
        // Загружаем тест из базы данных
        val quiz = dbHelper.getQuizById(editingQuizId)
        if (quiz == null) {
            Toast.makeText(this, "Тест не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Заполняем основные поля
        binding.quizTitleEditText.setText(quiz.title)
        binding.quizDescriptionEditText.setText(quiz.description)

        // Устанавливаем категорию
        val categoryIndex = categories.indexOf(quiz.category)
        if (categoryIndex >= 0) {
            binding.categorySpinner.setSelection(categoryIndex)
        }

        // Устанавливаем сложность
        val difficultyIndex = difficulties.indexOf(quiz.difficulty)
        if (difficultyIndex >= 0) {
            binding.difficultySpinner.setSelection(difficultyIndex)
        }

        // Загружаем вопросы
        val questions = dbHelper.getQuestionsForQuiz(editingQuizId)
        for ((index, question) in questions.withIndex()) {
            addQuestionView(question, index + 1)
        }
    }

    private fun addQuestionView(question: QuizQuestion? = null, questionNumber: Int = -1) {
        val inflater = LayoutInflater.from(this)
        val questionView = inflater.inflate(R.layout.item_question, binding.questionsContainer, false)

        // Настраиваем элементы вопроса
        val questionHeader = questionView.findViewById<TextView>(R.id.questionHeader)
        val actualQuestionNumber = if (questionNumber == -1) questionCounter else questionNumber
        questionHeader.text = "Вопрос #$actualQuestionNumber"

        val questionTypeSpinner = questionView.findViewById<Spinner>(R.id.questionTypeSpinner)
        val typeAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            questionTypes
        )
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        questionTypeSpinner.adapter = typeAdapter

        // Если передали существующий вопрос - заполняем поля
        question?.let { existingQuestion ->
            val questionTextEditText = questionView.findViewById<EditText>(R.id.questionTextEditText)
            val optionsEditText = questionView.findViewById<EditText>(R.id.optionsEditText)
            val correctAnswerEditText = questionView.findViewById<EditText>(R.id.correctAnswerEditText)
            val explanationEditText = questionView.findViewById<EditText>(R.id.explanationEditText)

            questionTextEditText.setText(existingQuestion.text)

            // Заполняем варианты ответов
            val optionsList = existingQuestion.getOptionsList()
            optionsEditText.setText(optionsList.joinToString("\n"))

            correctAnswerEditText.setText(existingQuestion.correctAnswer)
            existingQuestion.explanation?.let { explanationEditText.setText(it) }
        }

        // Кнопка удаления вопроса
        val deleteButton = questionView.findViewById<Button>(R.id.deleteQuestionButton)
        deleteButton.setOnClickListener {
            showDeleteQuestionDialog(questionView)
        }

        // Добавляем вопрос в контейнер
        binding.questionsContainer.addView(questionView)
        questionViews.add(questionView)

        if (questionNumber == -1) {
            questionCounter++
        }
    }

    private fun showDeleteQuestionDialog(questionView: View) {
        AlertDialog.Builder(this)
            .setTitle("Удаление вопроса")
            .setMessage("Вы уверены, что хотите удалить этот вопрос?")
            .setPositiveButton("Удалить") { dialog, _ ->
                binding.questionsContainer.removeView(questionView)
                questionViews.remove(questionView)
                updateQuestionNumbers()
                dialog.dismiss()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun updateQuestionNumbers() {
        for ((index, view) in questionViews.withIndex()) {
            val questionHeader = view.findViewById<TextView>(R.id.questionHeader)
            questionHeader.text = "Вопрос #${index + 1}"
        }
        questionCounter = questionViews.size + 1
    }

    private fun saveQuiz() {
        // Валидация основных полей
        val title = binding.quizTitleEditText.text.toString().trim()
        val description = binding.quizDescriptionEditText.text.toString().trim()

        if (title.isEmpty()) {
            binding.quizTitleEditText.error = "Введите название теста"
            return
        }

        if (questionViews.isEmpty()) {
            Toast.makeText(this, "Добавьте хотя бы один вопрос", Toast.LENGTH_SHORT).show()
            return
        }

        // Валидация всех вопросов
        val questions = mutableListOf<QuizQuestion>()
        for ((index, questionView) in questionViews.withIndex()) {
            val questionText = questionView.findViewById<EditText>(R.id.questionTextEditText).text.toString().trim()
            val optionsText = questionView.findViewById<EditText>(R.id.optionsEditText).text.toString().trim()
            val correctAnswer = questionView.findViewById<EditText>(R.id.correctAnswerEditText).text.toString().trim()

            if (questionText.isEmpty()) {
                Toast.makeText(this, "Введите текст вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            if (optionsText.isEmpty()) {
                Toast.makeText(this, "Введите варианты ответов для вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            if (correctAnswer.isEmpty()) {
                Toast.makeText(this, "Введите правильный ответ для вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            // Разбиваем варианты по строкам
            val optionsArray = optionsText.split("\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            if (optionsArray.size < 2) {
                Toast.makeText(this, "Добавьте минимум 2 варианта для вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            // Проверяем правильный ответ
            val correctAnswerInt = correctAnswer.toIntOrNull()
            if (correctAnswerInt == null || correctAnswerInt < 1 || correctAnswerInt > optionsArray.size) {
                Toast.makeText(this, "Правильный ответ должен быть номером от 1 до ${optionsArray.size} для вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            // Преобразуем варианты в JSON
            val optionsJson = JSONArray(optionsArray).toString()

            val explanation = questionView.findViewById<EditText>(R.id.explanationEditText).text.toString().trim()

            val question = QuizQuestion(
                text = questionText,
                type = "single", // Всегда одиночный выбор
                optionsJson = optionsJson,
                correctAnswer = correctAnswer,
                explanation = if (explanation.isNotEmpty()) explanation else null,
                quizId = 0, // Будет установлено после создания теста
                order = index
            )
            questions.add(question)
        }

        // Получаем ID текущего пользователя
        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", 0)

        if (userId == 0) {
            Toast.makeText(this, "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show()
            return
        }

        // Создаем тест
        val quiz = Quiz(
            title = title,
            description = description,
            category = binding.categorySpinner.selectedItem.toString(),
            difficulty = binding.difficultySpinner.selectedItem.toString(),
            questionsJson = "", // Пока пусто
            createdByUserId = userId
        )

        // Сохраняем тест в базу данных
        val quizId = dbHelper.addQuiz(quiz)
        if (quizId > 0) {
            // Сохраняем вопросы
            var allQuestionsSaved = true
            for (question in questions) {
                val questionWithQuizId = question.copy(quizId = quizId.toInt())
                val questionId = dbHelper.addQuestion(questionWithQuizId)
                if (questionId <= 0) {
                    allQuestionsSaved = false
                    break
                }
            }

            if (allQuestionsSaved) {
                Toast.makeText(this, "Тест успешно создан!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Ошибка при сохранении вопросов", Toast.LENGTH_SHORT).show()
                // Удаляем тест, если вопросы не сохранились
                dbHelper.deleteQuiz(quizId.toInt())
            }
        } else {
            Toast.makeText(this, "Ошибка при создании теста", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateQuiz() {
        // Валидация основных полей
        val title = binding.quizTitleEditText.text.toString().trim()
        val description = binding.quizDescriptionEditText.text.toString().trim()

        if (title.isEmpty()) {
            binding.quizTitleEditText.error = "Введите название теста"
            return
        }

        if (questionViews.isEmpty()) {
            Toast.makeText(this, "Добавьте хотя бы один вопрос", Toast.LENGTH_SHORT).show()
            return
        }

        // Валидация всех вопросов
        val questions = mutableListOf<QuizQuestion>()
        for ((index, questionView) in questionViews.withIndex()) {
            val questionText = questionView.findViewById<EditText>(R.id.questionTextEditText).text.toString().trim()
            val optionsText = questionView.findViewById<EditText>(R.id.optionsEditText).text.toString().trim()
            val correctAnswer = questionView.findViewById<EditText>(R.id.correctAnswerEditText).text.toString().trim()

            if (questionText.isEmpty()) {
                Toast.makeText(this, "Введите текст вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            if (optionsText.isEmpty()) {
                Toast.makeText(this, "Введите варианты ответов для вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            if (correctAnswer.isEmpty()) {
                Toast.makeText(this, "Введите правильный ответ для вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            // Разбиваем варианты по строкам
            val optionsArray = optionsText.split("\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            if (optionsArray.size < 2) {
                Toast.makeText(this, "Добавьте минимум 2 варианта для вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            // Проверяем правильный ответ
            val correctAnswerInt = correctAnswer.toIntOrNull()
            if (correctAnswerInt == null || correctAnswerInt < 1 || correctAnswerInt > optionsArray.size) {
                Toast.makeText(this, "Правильный ответ должен быть номером от 1 до ${optionsArray.size} для вопроса #${index + 1}", Toast.LENGTH_SHORT).show()
                return
            }

            // Преобразуем варианты в JSON
            val optionsJson = JSONArray(optionsArray).toString()

            val explanation = questionView.findViewById<EditText>(R.id.explanationEditText).text.toString().trim()

            val question = QuizQuestion(
                text = questionText,
                type = "single",
                optionsJson = optionsJson,
                correctAnswer = correctAnswer,
                explanation = if (explanation.isNotEmpty()) explanation else null,
                quizId = editingQuizId,
                order = index
            )
            questions.add(question)
        }

        // Обновляем тест
        val updatedQuiz = Quiz(
            id = editingQuizId,
            title = title,
            description = description,
            category = binding.categorySpinner.selectedItem.toString(),
            difficulty = binding.difficultySpinner.selectedItem.toString(),
            questionsJson = "", // Можно оставить пустым, так как вопросы хранятся отдельно
            createdByUserId = 0 // Не изменяем создателя
        )

        // Обновляем тест в базе данных
        val success = dbHelper.updateQuiz(updatedQuiz)
        if (success) {
            // Удаляем старые вопросы
            val oldQuestions = dbHelper.getQuestionsForQuiz(editingQuizId)
            for (oldQuestion in oldQuestions) {
                dbHelper.deleteQuestion(oldQuestion.id)
            }

            // Сохраняем новые вопросы
            var allQuestionsSaved = true
            for (question in questions) {
                val questionId = dbHelper.addQuestion(question)
                if (questionId <= 0) {
                    allQuestionsSaved = false
                    break
                }
            }

            if (allQuestionsSaved) {
                Toast.makeText(this, "Тест успешно обновлен!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Ошибка при сохранении вопросов", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Ошибка при обновлении теста", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showCancelConfirmation() {
        if (hasUnsavedChanges()) {
            AlertDialog.Builder(this)
                .setTitle("Внимание")
                .setMessage("У вас есть несохранённые изменения. Выйти без сохранения?")
                .setPositiveButton("Выйти") { dialog, _ ->
                    dialog.dismiss()
                    finish()
                }
                .setNegativeButton("Остаться", null)
                .show()
        } else {
            finish()
        }
    }

    private fun hasUnsavedChanges(): Boolean {
        return binding.quizTitleEditText.text.isNotEmpty() ||
                binding.quizDescriptionEditText.text.isNotEmpty() ||
                questionViews.isNotEmpty()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}