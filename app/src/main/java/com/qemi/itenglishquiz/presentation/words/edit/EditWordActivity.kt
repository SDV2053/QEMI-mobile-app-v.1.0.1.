package com.qemi.itenglishquiz.presentation.words.edit

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.entities.Word
import com.qemi.itenglishquiz.databinding.ActivityEditWordBinding

class EditWordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditWordBinding
    private lateinit var dbHelper: DatabaseHelper
    private var wordId: Int = 0
    private lateinit var word: Word

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditWordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        // Получаем ID слова
        wordId = intent.getIntExtra("WORD_ID", 0)
        if (wordId == 0) {
            Toast.makeText(this, "Слово не найдено", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        setupCategorySpinner()
        loadWordData()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Редактировать слово"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupCategorySpinner() {
        val adapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            Word.CATEGORIES
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.categorySpinner.adapter = adapter
    }

    private fun loadWordData() {
        // Загружаем слово из базы данных используя новый метод
        word = dbHelper.getWordById(wordId) ?: run {
            Toast.makeText(this, "Слово не найдено", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Заполняем поля
        binding.englishWordEditText.setText(word.englishWord)
        binding.russianWordEditText.setText(word.russianTranslation)

        // Устанавливаем категорию
        val categoryPosition = Word.CATEGORIES.indexOf(word.category)
        if (categoryPosition >= 0) {
            binding.categorySpinner.setSelection(categoryPosition)
        }

        // Устанавливаем пример
        word.exampleSentence?.let {
            binding.exampleEditText.setText(it)
        }
    }

    private fun setupClickListeners() {
        binding.updateButton.setOnClickListener {
            updateWord()
        }

        binding.deleteButton.setOnClickListener {
            deleteWord()
        }

        binding.cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun updateWord() {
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

        // Обновляем объект слова
        val updatedWord = word.copy(
            englishWord = englishWord,
            russianTranslation = russianWord,
            category = category,
            exampleSentence = if (example.isNotEmpty()) example else null
        )

        // Сохраняем в базу данных
        val result = dbHelper.updateWord(updatedWord)

        if (result > 0) {
            Toast.makeText(this, "Слово обновлено успешно!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Ошибка при обновлении слова", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteWord() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Удаление слова")
            .setMessage("Вы уверены, что хотите удалить слово '${word.englishWord}'?")
            .setPositiveButton("Удалить") { dialog, _ ->
                val result = dbHelper.deleteWord(wordId)
                if (result > 0) {
                    Toast.makeText(this, "Слово удалено", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Ошибка при удалении слова", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}