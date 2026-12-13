package ru.homework.dz6

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import ru.homework.dz6.databinding.FragmentThirdBinding

class ThirdFragment : Fragment() {

    private var _binding: FragmentThirdBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentThirdBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // сообщение зависит от набранных баллов
        val prefs = requireContext().getSharedPreferences("user_data", Context.MODE_PRIVATE)
        binding.resultText.text = if (!prefs.getBoolean("test_done", false)) {
            "Чтобы узнать результат, завершите тест"
        } else {
            val score = prefs.getInt("test_score", 0)
            val max = 11 // сумма баллов всех вопросов
            when {
                score == max -> "Отлично! Набрано $score из $max баллов"
                score >= 9 -> "Хорошо! Набрано $score из $max баллов"
                score >= 6 -> "Неплохо: $score из $max баллов. Стоит повторить материал."
                score >= 3 -> "Удовлетворительно: $score из $max баллов."
                else -> "Плохо: $score из $max баллов. Пройдите тест заново."
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}