package com.example.offlinemcqquizscreen.repository

import com.example.offlinemcqquizscreen.room.QuestionsDao
import com.example.offlinemcqquizscreen.room.QuestionsEntity
import kotlinx.coroutines.flow.Flow

class QuizRepository(
    private val dao : QuestionsDao
){
    fun getQuestions() : Flow<List<QuestionsEntity>> = dao.getQuestions()
}