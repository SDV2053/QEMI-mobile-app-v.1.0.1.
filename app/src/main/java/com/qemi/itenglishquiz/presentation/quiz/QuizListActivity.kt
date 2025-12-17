package com.qemi.itenglishquiz.presentation.quiz

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.qemi.itenglishquiz.R
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.entities.Quiz
import com.qemi.itenglishquiz.utils.DialogHelper
import java.util.Locale

class QuizListActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var adapter: QuizListAdapter

    // Список тестов
    private var quizList = mutableListOf<Quiz>()
    private var filteredQuizList = mutableListOf<Quiz>()

    // Основные View элементы
    private lateinit var progressBar: ProgressBar
    private lateinit var recyclerViewQuizzes: RecyclerView
    private lateinit var fabCreateQuiz: FloatingActionButton
    private lateinit var searchView: SearchView
    private lateinit var toolbar: Toolbar
    private lateinit var chipAll: Chip
    private lateinit var chipIt: Chip
    private lateinit var chipProgramming: Chip
    private lateinit var chipDatabase: Chip

    override fun onCreate(savedInstanceState: Bundle?) {
        // Установить русскую локаль ПЕРЕД super.onCreate
        setRussianLocale()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_list)

        // Инициализация всех View
        initializeViews()

        // Инициализация DatabaseHelper
        databaseHelper = DatabaseHelper(this)

        setupToolbar()
        setupRecyclerView()
        setupListeners()
        loadQuizzes()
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

    private fun initializeViews() {
        // Основные View
        progressBar = findViewById(R.id.progressBar)
        recyclerViewQuizzes = findViewById(R.id.recyclerViewQuizzes)
        fabCreateQuiz = findViewById(R.id.fabCreateQuiz)
        searchView = findViewById(R.id.searchView)
        toolbar = findViewById(R.id.toolbar)
        chipAll = findViewById(R.id.chipAll)
        chipIt = findViewById(R.id.chipIt)
        chipProgramming = findViewById(R.id.chipProgramming)
        chipDatabase = findViewById(R.id.chipDatabase)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "Тесты"
        }

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        adapter = QuizListAdapter(
            onQuizClick = { quiz ->
                openQuizDetails(quiz)
            }
        )

        recyclerViewQuizzes.apply {
            layoutManager = LinearLayoutManager(this@QuizListActivity)
            setHasFixedSize(true)
            adapter = this@QuizListActivity.adapter
        }
    }

    private fun setupListeners() {
        // Кнопка создания нового теста
        fabCreateQuiz.setOnClickListener {
            try {
                val intent = Intent(this, CreateQuizActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                DialogHelper.showError(this, "Активность CreateQuizActivity не найдена")
            }
        }

        // Кнопка создания теста в empty state (если есть)
        val emptyStateButton = findViewById<View>(R.id.buttonCreateQuiz)
        emptyStateButton?.setOnClickListener {
            try {
                val intent = Intent(this, CreateQuizActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                DialogHelper.showError(this, "Активность CreateQuizActivity не найдена")
            }
        }

        // Поиск
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { filterQuizzes(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    showAllQuizzes()
                } else {
                    filterQuizzes(newText)
                }
                return true
            }
        })

        // Фильтры по категориям
        chipAll.setOnClickListener {
            showAllQuizzes()
            updateChipSelection(chipAll)
        }

        chipIt.setOnClickListener {
            filterByCategory("IT")
            updateChipSelection(chipIt)
        }

        chipProgramming.setOnClickListener {
            filterByCategory("Programming")
            updateChipSelection(chipProgramming)
        }

        chipDatabase.setOnClickListener {
            filterByCategory("Database")
            updateChipSelection(chipDatabase)
        }
    }

    private fun updateChipSelection(selectedChip: Chip) {
        val chips = listOf(chipAll, chipIt, chipProgramming, chipDatabase)
        chips.forEach { chip ->
            chip.isChecked = chip == selectedChip
        }
    }

    private fun loadQuizzes() {
        try {
            progressBar.visibility = View.VISIBLE
            // Скрываем empty state layout через findViewById
            findViewById<View>(R.id.emptyStateLayout).visibility = View.GONE

            // Загружаем тесты из базы данных
            quizList = databaseHelper.getAllQuizzesWithStats().toMutableList()

            filteredQuizList.clear()
            filteredQuizList.addAll(quizList)

            adapter.submitList(filteredQuizList)
            updateEmptyState()

        } catch (e: Exception) {
            e.printStackTrace()
            DialogHelper.showError(this, "Ошибка загрузки тестов: ${e.message}")
        } finally {
            progressBar.visibility = View.GONE
        }
    }

    private fun showAllQuizzes() {
        filteredQuizList.clear()
        filteredQuizList.addAll(quizList)
        adapter.submitList(filteredQuizList)
        updateEmptyState()
    }

    private fun filterQuizzes(query: String) {
        val filtered = quizList.filter { quiz ->
            quiz.title.contains(query, ignoreCase = true) ||
                    quiz.description.contains(query, ignoreCase = true) ||
                    quiz.category.contains(query, ignoreCase = true)
        }

        filteredQuizList.clear()
        filteredQuizList.addAll(filtered)
        adapter.submitList(filteredQuizList)
        updateEmptyState()
    }

    private fun filterByCategory(category: String) {
        val filtered = quizList.filter { quiz ->
            quiz.category.equals(category, ignoreCase = true)
        }

        filteredQuizList.clear()
        filteredQuizList.addAll(filtered)
        adapter.submitList(filteredQuizList)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (filteredQuizList.isEmpty()) {
            // Показываем empty state layout через findViewById
            findViewById<View>(R.id.emptyStateLayout).visibility = View.VISIBLE
            recyclerViewQuizzes.visibility = View.GONE
        } else {
            // Скрываем empty state layout через findViewById
            findViewById<View>(R.id.emptyStateLayout).visibility = View.GONE
            recyclerViewQuizzes.visibility = View.VISIBLE
        }
    }

    private fun openQuizDetails(quiz: Quiz) {
        try {
            val intent = Intent(this, TakeQuizActivity::class.java).apply {
                putExtra("QUIZ_ID", quiz.id)
            }
            startActivity(intent)
        } catch (e: Exception) {
            DialogHelper.showError(this, "Экран для прохождения теста не найден")
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем список при возвращении на экран
        loadQuizzes()
    }

    override fun onDestroy() {
        super.onDestroy()
        databaseHelper.close()
    }
}