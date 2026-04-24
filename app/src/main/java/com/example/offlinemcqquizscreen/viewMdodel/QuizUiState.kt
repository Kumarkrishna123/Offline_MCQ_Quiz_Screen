package com.example.offlinemcqquizscreen.viewMdodel

import com.example.offlinemcqquizscreen.room.QuestionsEntity

data class QuizUiState (
    val questions : List<QuestionsEntity> = emptyList() ,
    val currentIndex : Int = 0 ,
    val selectAnswer : Map<Int , Int> =  emptyMap(),
    val showResultDialog : Boolean =  false ,
    val score : Int =0 ,
    val loading : Boolean = true,
){
    val currentQuestion : QuestionsEntity?
        get() = questions.getOrNull(currentIndex)
}