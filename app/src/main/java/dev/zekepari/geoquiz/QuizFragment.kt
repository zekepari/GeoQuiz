package dev.zekepari.geoquiz

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import dev.zekepari.geoquiz.databinding.FragmentQuizBinding

class QuizFragment : Fragment() {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!

    private val quizViewModel: GeoQuizViewModel by viewModels()

    private val cheatLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val answerShown = data?.getBooleanExtra(EXTRA_ANSWER_SHOWN, false) ?: false
            if (answerShown) {
                quizViewModel.markCheated()
                updateQuestion() // Re-render after marking cheated
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.trueButton.setOnClickListener {
            checkAnswer(true)
            quizViewModel.markAnswered()
            disableAnswerButtons()
        }

        binding.falseButton.setOnClickListener {
            checkAnswer(false)
            quizViewModel.markAnswered()
            disableAnswerButtons()
        }

        binding.nextButton.setOnClickListener {
            quizViewModel.moveToNext()
            updateQuestion()
            updateButtonStates()
            clearFeedback()
        }

        binding.prevButton.setOnClickListener {
            quizViewModel.moveToPrev()
            updateQuestion()
            updateButtonStates()
            clearFeedback()
        }

        binding.cheatButton.setOnClickListener {
            val answerIsTrue = quizViewModel.currentQuestionAnswer
            val intent = CheatActivity.newIntent(requireContext(), answerIsTrue)
            cheatLauncher.launch(intent)
        }

        updateQuestion()
        updateButtonStates()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun updateQuestion() {
        val questionTextResId = quizViewModel.currentQuestionText
        binding.questionText.setText(questionTextResId)
    }

    private fun enableAnswerButtons() {
        binding.trueButton.isEnabled = true
        binding.falseButton.isEnabled = true
    }

    private fun disableAnswerButtons() {
        binding.trueButton.isEnabled = false
        binding.falseButton.isEnabled = false
    }

    private fun updateButtonStates() {
        if (quizViewModel.isAnswered()) {
            disableAnswerButtons()
        } else {
            enableAnswerButtons()
        }
    }

    private fun checkAnswer(userAnswer: Boolean) {
        val correctAnswer = quizViewModel.currentQuestionAnswer

        val messageResId = when {
            quizViewModel.isCheated() -> R.string.judgment_toast
            userAnswer == correctAnswer -> R.string.correct_toast
            else -> R.string.incorrect_toast
        }

        binding.feedbackText.setText(messageResId)
        binding.feedbackText.visibility = View.VISIBLE
    }

    private fun clearFeedback() {
        binding.feedbackText.visibility = View.GONE
    }

    companion object {
        const val EXTRA_ANSWER_SHOWN = "dev.zekepari.geoquiz.answer_shown"
    }
}
