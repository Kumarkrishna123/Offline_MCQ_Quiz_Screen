package com.example.offlinemcqquizscreen.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


@Database(
    entities = [QuestionsEntity::class],
    version = 1,
    exportSchema = false
)
abstract  class QuizDatabase : RoomDatabase(){
    abstract fun questionDao() : QuestionsDao

    companion object{
        @Volatile
        private var INSTANCE : QuizDatabase ?= null

        fun getInstance(context: Context) : QuizDatabase {
            return INSTANCE ?: synchronized(this){
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuizDatabase::class.java,
                    "quiz_db"
                ).addCallback(
                    object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).questionDao().insertAll(seedQuestions())
                            }
                        }
                    }).build().also { INSTANCE = it }
            }
        }


        private fun seedQuestions() : List<QuestionsEntity> =  listOf(
            QuestionsEntity(1, "Choose the correct sentence:", "She go to school.", "She goes to school.", "She going to school.", "She gone to school.", 1),
            QuestionsEntity(2, "Fill in the blank: I ___ a book now.", "read", "reads", "am reading", "reading", 2),
            QuestionsEntity(3, "Select the correct form:", "He don't like tea.", "He doesn't likes tea.", "He doesn't like tea.", "He not like tea.", 2),
            QuestionsEntity(4, "Choose the correct article: ___ apple a day keeps the doctor away.", "A", "An", "The", "No article", 1),
            QuestionsEntity(5, "Pick the correct punctuation:", "Lets eat, Grandma!", "Let's eat Grandma!", "Let's eat, Grandma!", "Lets eat Grandma!", 2)
        )

    }

}