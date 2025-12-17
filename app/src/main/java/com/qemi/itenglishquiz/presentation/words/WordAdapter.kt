package com.qemi.itenglishquiz.presentation.words

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qemi.itenglishquiz.R
import com.qemi.itenglishquiz.data.local.entities.Word
import com.qemi.itenglishquiz.utils.DialogHelper

class WordAdapter(
    private var words: List<Word> = emptyList(),
    private val isAdmin: Boolean = false,
    private val onItemClick: (Word) -> Unit = {},
    private val onEditClick: (Word) -> Unit = {},
    private val onDeleteClick: (Word) -> Unit = {}
) : RecyclerView.Adapter<WordAdapter.WordViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false)
        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val word = words[position]
        holder.bind(word)
    }

    override fun getItemCount(): Int = words.size

    fun updateWords(newWords: List<Word>) {
        words = newWords
        notifyDataSetChanged()
    }

    inner class WordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val englishWordTextView: TextView = itemView.findViewById(R.id.englishWordTextView)
        private val translationTextView: TextView = itemView.findViewById(R.id.translationTextView)
        private val categoryTextView: TextView = itemView.findViewById(R.id.categoryTextView)
        private val exampleTextView: TextView = itemView.findViewById(R.id.exampleTextView)
        private val editButton: Button = itemView.findViewById(R.id.editButton)
        private val deleteButton: Button = itemView.findViewById(R.id.deleteButton)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(words[position])
                }
            }
        }

        fun bind(word: Word) {
            englishWordTextView.text = word.englishWord
            translationTextView.text = word.russianTranslation
            categoryTextView.text = word.category

            // Показываем пример, если он есть
            word.exampleSentence?.let { example ->
                exampleTextView.visibility = View.VISIBLE
                exampleTextView.text = "Пример: $example"
            } ?: run {
                exampleTextView.visibility = View.GONE
            }

            // Показываем/скрываем кнопки для админа
            if (isAdmin) {
                editButton.visibility = View.VISIBLE
                deleteButton.visibility = View.VISIBLE

                editButton.setOnClickListener {
                    onEditClick(word)
                }

                deleteButton.setOnClickListener {
                    DialogHelper.showConfirmDialog(
                        context = itemView.context,
                        title = "Удаление слова",
                        message = "Вы уверены, что хотите удалить слово '${word.englishWord}'?",
                        onConfirm = {
                            onDeleteClick(word)
                        }
                    )
                }
            } else {
                editButton.visibility = View.GONE
                deleteButton.visibility = View.GONE
            }
        }
    }
}