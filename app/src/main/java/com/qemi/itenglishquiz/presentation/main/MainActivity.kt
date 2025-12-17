package com.qemi.itenglishquiz.presentation.main

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.qemi.itenglishquiz.R
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.databinding.ActivityMainBinding
import com.qemi.itenglishquiz.presentation.auth.LoginActivity
import com.qemi.itenglishquiz.presentation.grammar.GrammarRulesActivity
import com.qemi.itenglishquiz.presentation.quiz.manage.ManageQuizzesActivity
import com.qemi.itenglishquiz.presentation.profile.ProfileFragment
import com.qemi.itenglishquiz.presentation.quiz.QuizListFragment
import com.qemi.itenglishquiz.presentation.words.AddWordActivity
import com.qemi.itenglishquiz.presentation.words.WordListFragment

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Инициализируем DatabaseHelper
        dbHelper = DatabaseHelper(this)

        // Проверяем, авторизован ли пользователь
        checkUserLogin()

        setupToolbar()
        setupNavigation()
        loadUserInfo()

        // Загружаем первый фрагмент
        if (savedInstanceState == null) {
            loadDefaultFragment()
        }
    }

    /**
     * Проверяет, авторизован ли пользователь
     * Если нет - переходит на экран входа
     */
    private fun checkUserLogin() {
        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("is_logged_in", false)

        if (!isLoggedIn) {
            // Пользователь не авторизован - переходим на экран входа
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }
    }

    private fun setupToolbar() {
        // НЕ используем setSupportActionBar(), чтобы избежать конфликта с темой
        // Вместо этого настраиваем MaterialToolbar напрямую

        // Устанавливаем заголовок
        binding.toolbar.title = "IT English Quiz"

        // Настраиваем кнопку открытия бокового меню
        binding.toolbar.setNavigationOnClickListener {
            if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                binding.drawerLayout.openDrawer(GravityCompat.START)
            }
        }
    }

    private fun setupNavigation() {
        binding.navigationView.setNavigationItemSelectedListener(this)

        // Настраиваем видимость пунктов меню в зависимости от роли
        updateMenuVisibility()
    }

    /**
     * Обновляет видимость пунктов меню в зависимости от роли пользователя
     */
    private fun updateMenuVisibility() {
        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userRole = sharedPref.getString("user_role", "USER") ?: "USER"
        val isAdmin = userRole == "ADMIN"

        val menu = binding.navigationView.menu

        // Используем безопасные вызовы, так как элементы могут отсутствовать
        menu.findItem(R.id.nav_add_word)?.isVisible = isAdmin
        menu.findItem(R.id.nav_manage_tests)?.isVisible = isAdmin
    }

    /**
     * Загружает информацию о пользователе в заголовок бокового меню
     */
    private fun loadUserInfo() {
        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userEmail = sharedPref.getString("user_email", "user@example.com") ?: "user@example.com"
        val userRole = sharedPref.getString("user_role", "USER") ?: "USER"

        // Безопасная загрузка информации в заголовок
        val headerView = binding.navigationView.getHeaderView(0)
        if (headerView != null) {
            // Используем безопасные вызовы
            headerView.findViewById<android.widget.TextView>(R.id.user_email_text)?.text = userEmail
            headerView.findViewById<android.widget.TextView>(R.id.user_role_text)?.text =
                if (userRole == "ADMIN") "Администратор" else "Пользователь"
        }
    }

    /**
     * Загружает фрагмент по умолчанию
     */
    private fun loadDefaultFragment() {
        try {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, WordListFragment())
                .commit()
            binding.toolbar.title = "Словарь IT-лексики"
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка загрузки фрагмента", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Надуваем меню для overflow-меню (три точки)
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                logout()
                true
            }
            R.id.action_grammar -> {
                startActivity(Intent(this, GrammarRulesActivity::class.java))
                true
            }
            R.id.action_settings -> {
                Toast.makeText(this, "Настройки", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_words -> {
                try {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, WordListFragment())
                        .commit()
                    binding.toolbar.title = "Словарь IT-лексики"
                } catch (e: Exception) {
                    Toast.makeText(this, "Ошибка загрузки словаря", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.nav_quiz -> {
                try {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, QuizListFragment())
                        .commit()
                    binding.toolbar.title = "Тесты"
                } catch (e: Exception) {
                    Toast.makeText(this, "Ошибка загрузки тестов", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.nav_grammar -> {
                try {
                    startActivity(Intent(this, GrammarRulesActivity::class.java))
                } catch (e: Exception) {
                    Toast.makeText(this, "Ошибка открытия грамматики", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.nav_profile -> {
                try {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, ProfileFragment())
                        .commit()
                    binding.toolbar.title = "Профиль"
                } catch (e: Exception) {
                    Toast.makeText(this, "Ошибка загрузки профиля", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.nav_add_word -> {
                // Только для админа
                try {
                    startActivity(Intent(this, AddWordActivity::class.java))
                } catch (e: Exception) {
                    Toast.makeText(this, "Ошибка открытия добавления слов", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.nav_manage_tests -> {
                // Только для админа - ВАЖНОЕ ИЗМЕНЕНИЕ: теперь открываем ManageQuizzesActivity
                try {
                    val intent = Intent(this, ManageQuizzesActivity::class.java)
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Ошибка открытия управления тестами", Toast.LENGTH_SHORT).show()
                    e.printStackTrace()
                }
            }
        }

        // Закрываем боковое меню после выбора пункта
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun logout() {
        // Показываем диалог подтверждения
        android.app.AlertDialog.Builder(this)
            .setTitle("Выход")
            .setMessage("Вы уверены, что хотите выйти?")
            .setPositiveButton("Да") { dialog, which ->
                performLogout()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun performLogout() {
        // Очищаем данные сессии
        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        sharedPref.edit().clear().apply()

        // Закрываем все активности и переходим на экран входа
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()

        Toast.makeText(this, "Вы вышли из системы", Toast.LENGTH_SHORT).show()
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}