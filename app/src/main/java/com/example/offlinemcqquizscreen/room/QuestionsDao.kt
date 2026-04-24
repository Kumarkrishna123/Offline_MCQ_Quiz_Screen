package com.example.offlinemcqquizscreen.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionsDao {

    @Query("SELECT * FROM questions ORDER BY id ASC")
    fun getQuestions(): Flow<List<QuestionsEntity>>

    @Insert( onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(items:List<QuestionsEntity>)
}