package dev.zekepari.geoquiz

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dev.zekepari.geoquiz.databinding.ActivityCheatBinding

class CheatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheatBinding

    private var answerIsTrue = false
    private var answerShown = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        answerIsTrue = intent.getBooleanExtra(EXTRA_ANSWER_IS_TRUE, false)
        
        // Restore state after rotation
        answerShown = savedInstanceState?.getBoolean(KEY_ANSWER_SHOWN, false) ?: false
        
        if (answerShown) {
            showAnswer()
        }

        binding.showAnswerButton.setOnClickListener {
            answerShown = true
            showAnswer()
            setAnswerShownResult(true)
        }
    }
    
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_ANSWER_SHOWN, answerShown)
    }
    
    private fun showAnswer() {
        val answerTextResId = when {
            answerIsTrue -> R.string.answer_true
            else -> R.string.answer_false
        }
        binding.answerTextView.setText(answerTextResId)
    }

    private fun setAnswerShownResult(isAnswerShown: Boolean) {
        val data = Intent().apply {
            putExtra(EXTRA_ANSWER_SHOWN, isAnswerShown)
        }
        setResult(Activity.RESULT_OK, data)
    }
    
    override fun onBackPressed() {
        // Only return EXTRA_ANSWER_SHOWN=true if answer was actually shown
        val data = Intent().apply {
            putExtra(EXTRA_ANSWER_SHOWN, answerShown)
        }
        setResult(Activity.RESULT_OK, data)
        super.onBackPressed()
    }

    companion object {
        private const val EXTRA_ANSWER_IS_TRUE = "dev.zekepari.geoquiz.answer_is_true"
        private const val KEY_ANSWER_SHOWN = "answer_shown"
        const val EXTRA_ANSWER_SHOWN = "dev.zekepari.geoquiz.answer_shown"

        fun newIntent(packageContext: Context, answerIsTrue: Boolean): Intent {
            return Intent(packageContext, CheatActivity::class.java).apply {
                putExtra(EXTRA_ANSWER_IS_TRUE, answerIsTrue)
            }
        }
    }
}
