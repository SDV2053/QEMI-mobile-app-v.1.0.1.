package com.qemi.itenglishquiz.presentation.quiz

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.qemi.itenglishquiz.R

class QuizActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        setupToolbar()
        setupQuizContent()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Тест"

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupQuizContent() {
        val questionTextView = findViewById<TextView>(R.id.questionTextView)
        val answer1Button = findViewById<Button>(R.id.answer1Button)
        val answer2Button = findViewById<Button>(R.id.answer2Button)
        val answer3Button = findViewById<Button>(R.id.answer3Button)
        val answer4Button = findViewById<Button>(R.id.answer4Button)

        // Пример вопроса
        questionTextView.text = "Что означает термин 'debug' в программировании?"

        answer1Button.text = "Отладка"
        answer2Button.text = "Сборка"
        answer3Button.text = "Тестирование"
        answer4Button.text = "Компиляция"

        answer1Button.setOnClickListener {
            showResult("Правильно! Debug - это процесс отладки программы.")
        }

        answer2Button.setOnClickListener { showResult("Неверно! Попробуйте еще раз.") }
        answer3Button.setOnClickListener { showResult("Неверно! Попробуйте еще раз.") }
        answer4Button.setOnClickListener { showResult("Неверно! Попробуйте еще раз.") }
    }

    private fun showResult(message: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Результат")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .show()
    }
}