package ru.homework.dz6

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
    private val answers = mutableListOf<Int>() // индексы выбранных вариантов (0,1,2)

    // Room  работает с БД не из главного потока
    private val executor = Executors.newSingleThreadExecutor()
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

        // вопросы из Room (в фоновом потоке)
        val appContext = requireContext().applicationContext
        executor.execute {
            val db = AppDatabase.get(appContext)
            db.seedStubs()
            val loaded = db.questionDao().getQuestions()
            mainHandler.post {
                if (_binding == null) return@post
                questions = loaded
                showQuestion()
            }
        }

        // после выбора варианта  показываем следующий вопрос
        binding.answerRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == -1) return@setOnCheckedChangeListener
            val selected = when (checkedId) {
                R.id.optionA -> 0
                R.id.optionB -> 1
                R.id.optionC -> 2
                else -> return@setOnCheckedChangeListener
            }
            answers.add(selected)
            currentIndex++
            showQuestion()
        }
    }

    private fun showQuestion() {
        if (currentIndex >= questions.size) {
            // когда все вопросы отвечены -> переходиим на третий экран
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
    }

    override fun onDestroyView() {
        super.onDestroyView()
        executor.shutdown()
        _binding = null
    }
}
