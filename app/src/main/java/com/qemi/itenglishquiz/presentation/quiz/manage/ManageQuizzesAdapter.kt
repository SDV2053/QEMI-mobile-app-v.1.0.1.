package com.qemi.itenglishquiz.presentation.quiz.manage

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qemi.itenglishquiz.R
import com.qemi.itenglishquiz.data.local.entities.Quiz

class ManageQuizzesAdapter(
    private val onDeleteClick: (Quiz) -> Unit,
    private val onEditClick: (Quiz) -> Unit // Этот параметр можно оставить для будущего, но не использовать
) : RecyclerView.Adapter<ManageQuizzesAdapter.QuizViewHolder>() {

    private var quizList = mutableListOf<Quiz>()

    fun submitList(list: List<Quiz>) {
        quizList.clear()
        quizList.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_manage_quiz, parent, false)
        return QuizViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        val quiz = quizList[position]
        holder.bind(quiz)
    }

    override fun getItemCount(): Int = quizList.size

    inner class QuizViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.titleTextView)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.descriptionTextView)
        private val categoryTextView: TextView = itemView.findViewById(R.id.categoryTextView)

        // УДАЛЯЕМ ссылку на editButton
        private val deleteButton: Button = itemView.findViewById(R.id.deleteButton)

        fun bind(quiz: Quiz) {
            titleTextView.text = quiz.title
            descriptionTextView.text = quiz.description
            categoryTextView.text = "Категория: ${quiz.category}"

            // УДАЛЯЕМ обработчик клика для editButton
            // editButton.setOnClickListener {
            //     onEditClick(quiz)
            // }

            deleteButton.setOnClickListener {
                onDeleteClick(quiz)
            }
        }
    }
}