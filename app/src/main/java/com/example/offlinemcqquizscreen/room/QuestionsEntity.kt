package com.example.offlinemcqquizscreen.room

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity("questions")
data class QuestionsEntity (
    @PrimaryKey val id : Int,
    val questions  : String ,
    val option1 : String ,
    val option2 : String ,
    val option3 : String ,
    val option4 : String ,
    val correctIndex : Int

    )
