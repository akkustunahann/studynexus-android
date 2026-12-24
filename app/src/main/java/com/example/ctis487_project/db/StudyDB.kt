package com.example.ctis487_project.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ctis487_project.model.Course
import com.example.ctis487_project.model.StudyItem
import com.example.ctis487_project.model.WeekPlan
import com.example.ctis487_project.util.Constant

@Database(entities = [Course::class,
                      StudyItem::class,
                      WeekPlan::class], version = 1)
abstract class StudyDB : RoomDatabase() {
    abstract fun studyDAO(): StudyDAO

    companion object {
        var INSTANCE: StudyDB? = null

        fun getInstance(context: Context): StudyDB {
            if (INSTANCE == null) {
                INSTANCE = Room.databaseBuilder(
                    context,
                    StudyDB::class.java,
                    Constant.DbNAME
                )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build()
            }
            return INSTANCE!!
        }
    }
}
