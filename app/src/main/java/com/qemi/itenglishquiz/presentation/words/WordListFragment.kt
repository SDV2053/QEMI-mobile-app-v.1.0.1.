package com.qemi.itenglishquiz.presentation.words

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.databinding.FragmentWordListBinding
import com.qemi.itenglishquiz.presentation.words.detail.WordDetailActivity
import com.qemi.itenglishquiz.presentation.words.edit.EditWordActivity
import com.qemi.itenglishquiz.utils.DialogHelper

class WordListFragment : Fragment() {

    private var _binding: FragmentWordListBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: WordAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWordListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())

        // Проверяем роль пользователя
        val sharedPref = requireContext().getSharedPreferences("user_prefs", 0)
        val isAdmin = sharedPref.getString("user_role", "USER") == "ADMIN"

        // УБИРАЕМ кнопку "Начать викторину"
        binding.startQuizButton?.visibility = View.GONE

        adapter = WordAdapter(
            words = emptyList(),
            isAdmin = isAdmin,
            onItemClick = { word ->
                // Открываем детальную информацию о слове
                val intent = Intent(requireContext(), WordDetailActivity::class.java)
                intent.putExtra("WORD_ID", word.id)
                startActivity(intent)
            },
            onEditClick = { word ->
                // Открываем редактирование слова
                val intent = Intent(requireContext(), EditWordActivity::class.java)
                intent.putExtra("WORD_ID", word.id)
                startActivity(intent)
            },
            onDeleteClick = { word ->
                DialogHelper.showConfirmDialog(
                    context = requireContext(),
                    title = "Удаление слова",
                    message = "Вы уверены, что хотите удалить слово '${word.englishWord}'?",
                    onConfirm = {
                        val result = dbHelper.deleteWord(word.id)
                        if (result > 0) {
                            Toast.makeText(requireContext(), "Слово удалено", Toast.LENGTH_SHORT).show()
                            loadWords()
                        } else {
                            Toast.makeText(requireContext(), "Ошибка при удалении слова", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        )

        binding.wordsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.wordsRecyclerView.adapter = adapter

        // Показываем кнопку добавления только для админа
        binding.addWordButton.visibility = if (isAdmin) View.VISIBLE else View.GONE
        binding.addWordButton.setOnClickListener {
            startActivity(Intent(requireContext(), AddWordActivity::class.java))
        }

        loadWords()
    }

    private fun loadWords() {
        val words = dbHelper.getAllWords()
        adapter.updateWords(words)

        if (words.isEmpty()) {
            binding.emptyTextView.visibility = View.VISIBLE
            binding.wordsRecyclerView.visibility = View.GONE
        } else {
            binding.emptyTextView.visibility = View.GONE
            binding.wordsRecyclerView.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем список при возвращении на экран
        loadWords()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dbHelper.close()
        _binding = null
    }
}