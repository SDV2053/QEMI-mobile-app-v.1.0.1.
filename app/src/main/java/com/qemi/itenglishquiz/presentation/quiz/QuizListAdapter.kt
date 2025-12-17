package com.qemi.itenglishquiz.presentation.quiz

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qemi.itenglishquiz.data.local.entities.Quiz
import com.qemi.itenglishquiz.databinding.ItemQuizBinding

class QuizListAdapter(
    private val onQuizClick: (Quiz) -> Unit
) : RecyclerView.Adapter<QuizListAdapter.QuizViewHolder>() {

    private var quizList = mutableListOf<Quiz>()

    fun submitList(list: List<Quiz>) {
        quizList.clear()
        quizList.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        val binding = ItemQuizBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuizViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        val quiz = quizList[position]
        holder.bind(quiz)
    }

    override fun getItemCount(): Int = quizList.size

    inner class QuizViewHolder(
        private val binding: ItemQuizBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(quiz: Quiz) {
            binding.apply {
                // Основная информация
                textQuizTitle.text = quiz.title
                textQuizDescription.text = quiz.description
                textCategory.text = quiz.category

                // Сложность
                textDifficulty.text = when (quiz.difficulty.uppercase()) {
                    "EASY" -> "Лёгкий"
                    "MEDIUM" -> "Средний"
                    "HARD" -> "Сложный"
                    else -> quiz.difficulty
                }

                // Статистика
                textQuestionCount.text = "Вопросы: ${quiz.questionCount}"
                textAttemptsCount.text = "Попыток: ${quiz.attemptCount}"
                textAverageScore.text = "Средний балл: ${String.format("%.1f", quiz.averageScore)}%"

                // Дата создания
                val date = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault())
                    .format(java.util.Date(quiz.createdAt))
                textCreatedAt.text = "Создан: $date"

                // Обработчик клика
                root.setOnClickListener {
                    onQuizClick(quiz)
                }
            }
        }
    }
}