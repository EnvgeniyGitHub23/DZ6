package ru.homework.dz6

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ru.homework.dz6.databinding.FragmentSecondBinding
import java.util.concurrent.Executors

class SecondFragment : Fragment() {

    private var _binding: FragmentSecondBinding? = null
    private val binding get() = _binding!!

    private var questions: List<Question> = emptyList()
    private var currentIndex = 0
    private var score = 0 // сумма баллов за правильные ответы
    private val answers = mutableListOf<Int>() // индексы выбранных вариантов (0,1,2)

    // Room работает с БД не из главного потока
    // пул пересоздаётся при каждом входе
    private var executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSecondBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // при входе на второй экран тест начинается сначала
        currentIndex = 0
        score = 0
        answers.clear()
        binding.answerRadioGroup.clearCheck()
        executor = Executors.newSingleThreadExecutor()

        // тест заново -> старый результат больше недействителен,
        // на третьем экране будет надпись про завершение теста
        requireContext().getSharedPreferences("user_data", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("test_done", false)
            .apply()

        // вопросы из Room (в фоновом потоке)
        val appContext = requireContext().applicationContext
        executor.execute {
            val db = AppDatabase.get(appContext)
            db.seedQuestions()
            val loaded = db.questionDao().getQuestions()
            mainHandler.post {
                if (_binding == null) return@post
                questions = loaded
                showQuestion()
            }
        }

        // после выбора варианта: баллы за правильный ответ, затем следующий вопрос
        binding.answerRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == -1) return@setOnCheckedChangeListener
            val selected = when (checkedId) {
                R.id.optionA -> 0
                R.id.optionB -> 1
                R.id.optionC -> 2
                else -> return@setOnCheckedChangeListener
            }
            val q = questions[currentIndex]
            if (selected == q.correctOption) score += q.points // если верный ответ
            answers.add(selected)
            currentIndex++
            showQuestion()
        }
    }

    private fun showQuestion() {
        if (currentIndex >= questions.size) {
            // все вопросы отвечены -> сохраняем результат и переходим на третий экран
            requireContext().getSharedPreferences("user_data", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("test_done", true)
                .putInt("test_score", score)
                .apply()
            findNavController().navigate(R.id.action_second_to_third)
            return
        }
        val q = questions[currentIndex]
        binding.progressText.text = "Вопрос ${currentIndex + 1} из ${questions.size}"
        binding.questionText.text = q.question
        binding.optionA.text = q.optionA
        binding.optionB.text = q.optionB
        binding.optionC.text = q.optionC
        binding.answerRadioGroup.clearCheck()

        // скриншоты кода для 1 и 3 вопроса
        binding.q1Image.visibility = if (q.id == 1) View.VISIBLE else View.GONE
        binding.q3Image1.visibility = if (q.id == 3) View.VISIBLE else View.GONE
        binding.q3Image2.visibility = if (q.id == 3) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        executor.shutdown()
        _binding = null
    }
}
