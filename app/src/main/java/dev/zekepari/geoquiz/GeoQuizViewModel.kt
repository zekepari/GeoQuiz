package dev.zekepari.geoquiz

import androidx.lifecycle.ViewModel

class GeoQuizViewModel : ViewModel() {
    
    private val questionBank = listOf(
        Question(R.string.question_australia, true),
        Question(R.string.question_oceans, true),
        Question(R.string.question_mideast, true),
        Question(R.string.question_africa, false),
        Question(R.string.question_americas, true)
    )
    
    var currentIndex = 0
    
    private val cheatedQuestions = mutableMapOf<Int, Boolean>()
    private val answeredQuestions = mutableMapOf<Int, Boolean>()
    
    val currentQuestionAnswer: Boolean
        get() = questionBank[currentIndex].answer
        
    val currentQuestionText: Int
        get() = questionBank[currentIndex].textResId
        
    fun moveToNext() {
        currentIndex = (currentIndex + 1) % questionBank.size
    }
    
    fun moveToPrev() {
        currentIndex = if (currentIndex == 0) {
            questionBank.size - 1
        } else {
            currentIndex - 1
        }
    }
    
    fun markCheated() {
        cheatedQuestions[currentIndex] = true
    }
    
    fun isCheated(): Boolean {
        return cheatedQuestions[currentIndex] ?: false
    }
    
    fun markAnswered() {
        answeredQuestions[currentIndex] = true
    }
    
    fun isAnswered(): Boolean {
        return answeredQuestions[currentIndex] ?: false
    }
}
