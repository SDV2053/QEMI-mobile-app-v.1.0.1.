package com.qemi.itenglishquiz.presentation.grammar

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.qemi.itenglishquiz.R

class GrammarRulesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_grammar_rules)

        setupToolbar()
        setupContent()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Правила грамматики"

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupContent() {
        val contentTextView = findViewById<TextView>(R.id.contentText)

        val grammarRules = """
            📚 ОСНОВНЫЕ ПРАВИЛА ГРАММАТИКИ ДЛЯ IT-АНГЛИЙСКОГО
            
            1. PRESENT SIMPLE
            • Используется для регулярных действий и фактов
            • Пример: "I write code every day."
            • Пример: "The program runs automatically."
            
            2. PRESENT CONTINUOUS
            • Действия, происходящие прямо сейчас
            • Пример: "I am debugging the application."
            • Пример: "The system is updating."
            
            3. PRESENT PERFECT
            • Действия, завершенные к настоящему моменту
            • Пример: "I have fixed the bug."
            • Пример: "We have deployed the update."
            
            4. PASSIVE VOICE
            • Часто используется в документации
            • Пример: "The data is processed by the server."
            • Пример: "The application was developed in Kotlin."
            
            5. МОДАЛЬНЫЕ ГЛАГОЛЫ
            • should - рекомендуется
            • must - обязательно
            • can - может/умеет
            • Пример: "You should test the code before deployment."
            
            📖 IT-ТЕРМИНОЛОГИЯ
            
            • Algorithm - алгоритм
            • API - интерфейс программирования
            • Backend - серверная часть
            • Bug - ошибка в программе
            • Cache - кэш
            • Database - база данных
            • Debug - отладка
            • Deploy - развертывание
            • Framework - фреймворк
            • Frontend - клиентская часть
            • Git - система контроля версий
            • Query - запрос
            • Server - сервер
            • Syntax - синтаксис
            
            💡 ПОЛЕЗНЫЕ ВЫРАЖЕНИЯ
            
            • "Could you please review my code?"
            • "I need to debug this issue."
            • "Let me check the documentation."
            • "The build failed due to compilation errors."
            • "We should refactor this code."
        """.trimIndent()

        contentTextView.text = grammarRules
    }
}