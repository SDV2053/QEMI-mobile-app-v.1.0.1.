package com.qemi.itenglishquiz.presentation.quiz.manage

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.entities.Quiz
import com.qemi.itenglishquiz.databinding.ActivityManageQuizzesBinding
import com.qemi.itenglishquiz.utils.DialogHelper

class ManageQuizzesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageQuizzesBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ManageQuizzesAdapter
    private var quizList = mutableListOf<Quiz>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageQuizzesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupToolbar()
        setupRecyclerView()
        loadQuizzes()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Управление тестами"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = ManageQuizzesAdapter(
            onDeleteClick = { quiz ->
                deleteQuiz(quiz)
            },
            onEditClick = { quiz ->
                // Оставляем пустую лямбду, так как редактирование убрано
                // Можете полностью удалить этот параметр из конструктора
            }
        )

        binding.quizzesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.quizzesRecyclerView.adapter = adapter
    }

    private fun loadQuizzes() {
        quizList = dbHelper.getAllQuizzes().toMutableList()
        adapter.submitList(quizList)

        if (quizList.isEmpty()) {
            binding.emptyTextView.visibility = android.view.View.VISIBLE
            binding.quizzesRecyclerView.visibility = android.view.View.GONE
        } else {
            binding.emptyTextView.visibility = android.view.View.GONE
            binding.quizzesRecyclerView.visibility = android.view.View.VISIBLE
        }
    }

    private fun deleteQuiz(quiz: Quiz) {
        DialogHelper.showConfirmDialog(
            context = this,
            title = "Удаление теста",
            message = "Вы уверены, что хотите удалить тест '${quiz.title}'?",
            onConfirm = {
                val success = dbHelper.deleteQuiz(quiz.id)
                if (success) {
                    Toast.makeText(this, "Тест удален", Toast.LENGTH_SHORT).show()
                    loadQuizzes()
                } else {
                    Toast.makeText(this, "Ошибка при удалении теста", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // УДАЛЯЕМ метод editQuiz полностью, так как функционал редактирования убран
    // private fun editQuiz(quiz: Quiz) {
    //     // Этот метод больше не нужен
    // }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}