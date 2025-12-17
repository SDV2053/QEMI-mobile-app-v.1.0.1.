package com.qemi.itenglishquiz.presentation.words

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.entities.Word
import com.qemi.itenglishquiz.databinding.ActivityAddWordBinding

class AddWordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddWordBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddWordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupToolbar()
        setupCategorySpinner()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Добавить слово"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupCategorySpinner() {
        // Используем категории из класса Word
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            Word.CATEGORIES
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.categorySpinner.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.saveButton.setOnClickListener {
            addWord()
        }

        binding.cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun addWord() {
        val englishWord = binding.englishWordEditText.text.toString().trim()
        val russianWord = binding.russianWordEditText.text.toString().trim()
        val category = binding.categorySpinner.selectedItem.toString()
        val example = binding.exampleEditText.text.toString().trim()

        // Валидация
        if (englishWord.isEmpty()) {
            binding.englishWordEditText.error = "Введите английское слово"
            return
        }

        if (russianWord.isEmpty()) {
            binding.russianWordEditText.error = "Введите русский перевод"
            return
        }

        // Получаем ID текущего пользователя
        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", 0)

        if (userId == 0) {
            Toast.makeText(this, "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show()
            return
        }

        // Создаем объект слова
        val word = Word(
            englishWord = englishWord,
            russianTranslation = russianWord,
            category = category,
            exampleSentence = if (example.isNotEmpty()) example else null,
            addedByUserId = userId
        )

        // Сохраняем в базу данных
        val result = dbHelper.addWord(word)

        if (result > 0) {
            Toast.makeText(this, "Слово добавлено успешно!", Toast.LENGTH_SHORT).show()
            // Очищаем поля
            binding.englishWordEditText.text.clear()
            binding.russianWordEditText.text.clear()
            binding.exampleEditText.text.clear()

            // Возвращаемся на предыдущий экран
            finish()
        } else {
            Toast.makeText(this, "Ошибка при добавлении слова", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}