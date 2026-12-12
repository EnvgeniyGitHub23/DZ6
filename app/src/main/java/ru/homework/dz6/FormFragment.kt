package ru.homework.dz6

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import ru.homework.dz6.databinding.FragmentFormBinding

class FormFragment : Fragment() {

    companion object {
        private const val PREFS_NAME = "user_data"
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "login"
        private const val KEY_PASSWORD = "password"
    }

    // ViewBinding
    private var _binding: FragmentFormBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // восстановление сохранённых данных из SharedPreferences
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        binding.nameEditText.setText(prefs.getString(KEY_NAME, ""))
        binding.emailEditText.setText(prefs.getString(KEY_EMAIL, ""))
        binding.passwordEditText.setText(prefs.getString(KEY_PASSWORD, ""))

        binding.submitButton.setOnClickListener {
            val name = binding.nameEditText.text?.toString()?.trim().orEmpty()
            val email = binding.emailEditText.text?.toString()?.trim().orEmpty()
            val password = binding.passwordEditText.text?.toString().orEmpty()

            //валидация
            binding.nameLayout.error = if (name.isEmpty()) "Введите имя" else null
            binding.emailLayout.error =
                if (email.isEmpty() || !email.contains("@")) "Введите корректный email" else null
            binding.passwordLayout.error =
                if (password.length < 6) "Пароль минимум 6 символов" else null

            if (binding.nameLayout.error == null &&
                binding.emailLayout.error == null &&
                binding.passwordLayout.error == null
            ) {
                binding.resultText.text = "Привет, $name! Email: $email"

                // сохраняем логин и парль (и имя) в SharedPreferences
                requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_NAME, name)
                    .putString(KEY_EMAIL, email)
                    .putString(KEY_PASSWORD, password)
                    .apply()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}