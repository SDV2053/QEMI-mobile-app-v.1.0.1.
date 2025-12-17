package com.qemi.itenglishquiz.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.qemi.itenglishquiz.R
import com.qemi.itenglishquiz.data.repository.UserRepository
import com.qemi.itenglishquiz.presentation.main.MainActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var userRepository: UserRepository
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var registerTextView: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        userRepository = UserRepository(this)
        setupViews()
        setupClickListeners()
    }

    private fun setupViews() {
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        registerTextView = findViewById(R.id.registerTextView)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupClickListeners() {
        loginButton.setOnClickListener {
            loginUser()
        }

        registerTextView.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }
    }

    private fun loginUser() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = ProgressBar.VISIBLE
        loginButton.isEnabled = false

        Thread {
            try {
                val user = userRepository.loginUser(email, password)

                runOnUiThread {
                    progressBar.visibility = ProgressBar.GONE
                    loginButton.isEnabled = true

                    if (user != null) {
                        // Успешный вход
                        Toast.makeText(this@LoginActivity, "Вход выполнен!", Toast.LENGTH_SHORT).show()

                        // Сохраняем данные пользователя
                        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putInt("user_id", user.id)
                            putString("user_email", email)
                            putString("user_role", user.role ?: "USER")
                            putBoolean("is_logged_in", true)
                            apply()
                        }

                        // Переходим на главный экран
                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "Неверный email или пароль",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    progressBar.visibility = ProgressBar.GONE
                    loginButton.isEnabled = true
                    Toast.makeText(
                        this@LoginActivity,
                        "Ошибка: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    e.printStackTrace()
                }
            }
        }.start()
    }
}