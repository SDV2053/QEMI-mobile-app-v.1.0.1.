package com.qemi.itenglishquiz.presentation.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.qemi.itenglishquiz.databinding.FragmentQuizListBinding
import com.qemi.itenglishquiz.R
class QuizListFragment : Fragment() {

    private var _binding: FragmentQuizListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.titleTextView?.text = "Тесты IT-Английского"
        binding.descriptionTextView?.text = "Выберите тест для прохождения"

        // Устанавливаем обработчик клика
        view.findViewById<android.widget.Button>(R.id.startQuizButton)?.setOnClickListener {
            startQuizListActivity()
        }
    }

    private fun startQuizListActivity() {
        // Запускаем QuizListActivity
        val intent = android.content.Intent(requireContext(), QuizListActivity::class.java)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}