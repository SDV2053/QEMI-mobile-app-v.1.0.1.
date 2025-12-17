package com.qemi.itenglishquiz.presentation.words.detail

import android.view.View
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.entities.Word
import com.qemi.itenglishquiz.databinding.ActivityWordDetailBinding
import com.qemi.itenglishquiz.utils.DialogHelper

class WordDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWordDetailBinding
    private lateinit var dbHelper: DatabaseHelper
    private var wordId: Int = 0
    private lateinit var word: Word
    private var isAdmin: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWordDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        // Получаем ID слова из Intent
        wordId = intent.getIntExtra("WORD_ID", 0)
        if (wordId == 0) {
            Toast.makeText(this, "Слово не найдено", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Проверяем роль пользователя
        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        isAdmin = sharedPref.getString("user_role", "USER") == "ADMIN"

        setupToolbar()
        loadWordDetails()
        setupButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Информация о слове"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun loadWordDetails() {
        // Загружаем слово из базы данных используя новый метод
        word = dbHelper.getWordById(wordId) ?: run {
            Toast.makeText(this, "Слово не найдено", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Заполняем данные
        binding.englishWordText.text = word.englishWord
        binding.russianTranslationText.text = word.russianTranslation
        binding.categoryText.text = word.category
        binding.difficultyText.text = when (word.difficulty.uppercase()) {
            "EASY" -> "Лёгкий"
            "MEDIUM" -> "Средний"
            "HARD" -> "Сложный"
            else -> word.difficulty
        }

        // Пример использования (если есть)
        word.exampleSentence?.let { example ->
            binding.exampleLabel.visibility = View.VISIBLE
            binding.exampleText.visibility = View.VISIBLE
            binding.exampleText.text = example
        } ?: run {
            binding.exampleLabel.visibility = View.GONE
            binding.exampleText.visibility = View.GONE
        }
    }

    private fun setupButtons() {
        // Показываем кнопки управления только для админа
        if (isAdmin) {
            binding.deleteButtonLayout.visibility = View.VISIBLE

            binding.deleteButton.setOnClickListener {
                showDeleteConfirmation()
            }
        } else {
            binding.deleteButtonLayout.visibility = View.GONE
        }
    }

    private fun showDeleteConfirmation() {
        // Создаем AlertDialog напрямую, если DialogHelper не поддерживает кастомизацию текста кнопок
        android.app.AlertDialog.Builder(this)
            .setTitle("Удаление слова")
            .setMessage("Вы уверены, что хотите удалить слово '${word.englishWord}'?")
            .setPositiveButton("Удалить") { dialog, which ->
                deleteWord()
            }
            .setNegativeButton("Отмена", null)
            .show()

        // ИЛИ, если DialogHelper имеет другой метод, используйте его:
        // DialogHelper.showConfirmDialog(
        //     context = this,
        //     title = "Удаление слова",
        //     message = "Вы уверены, что хотите удалить слово '${word.englishWord}'?",
        //     positiveButtonText = "Удалить",
        //     negativeButtonText = "Отмена",
        //     onPositiveClick = {
        //         deleteWord()
        //     }
        // )
    }

    private fun deleteWord() {
        val result = dbHelper.deleteWord(wordId)
        if (result > 0) {
            Toast.makeText(this, "Слово удалено", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Ошибка при удалении слова", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}