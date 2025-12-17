package com.qemi.itenglishquiz.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.qemi.itenglishquiz.data.local.entities.User
import com.qemi.itenglishquiz.data.repository.UserRepository
import com.qemi.itenglishquiz.databinding.ActivityRegistrationBinding
import com.qemi.itenglishquiz.presentation.main.MainActivity
import kotlinx.coroutines.launch

class RegistrationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrationBinding
    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userRepository = UserRepository(this)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.registerButton.setOnClickListener {
            registerUser()
        }

        binding.loginTextView.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }

    private fun registerUser() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()
        val confirmPassword = binding.confirmPasswordEditText.text.toString()

        // Валидация
        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Введите корректный email", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Пароль должен быть не менее 6 символов", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show()
            return
        }

        // Показать прогресс
        binding.progressBar.visibility = android.view.View.VISIBLE

        lifecycleScope.launch {
            try {
                // Создаем пользователя
                val user = User(
                    username = email.substringBefore("@"),
                    email = email,
                    password = password // В реальном приложении нужно хэшировать!
                )

                val success = userRepository.registerUser(user)

                runOnUiThread {
                    binding.progressBar.visibility = android.view.View.GONE

                    if (success) {
                        Toast.makeText(
                            this@RegistrationActivity,
                            "Регистрация успешна!",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Сохраняем пользователя в SharedPreferences
                        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putString("user_email", email)
                            putBoolean("is_logged_in", true)
                            apply()
                        }

                        // Переходим на главный экран
                        val intent = Intent(this@RegistrationActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(
                            this@RegistrationActivity,
                            "Пользователь с таким email уже существует",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    binding.progressBar.visibility = android.view.View.GONE
                    Toast.makeText(
                        this@RegistrationActivity,
                        "Ошибка при регистрации",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}