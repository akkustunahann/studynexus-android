package com.example.ctis487_project.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ctis487_project.model.Course
import com.example.ctis487_project.model.StudyItem
import com.example.ctis487_project.model.WeekPlan
import com.example.ctis487_project.util.Constant

@Dao
interface StudyDAO {
    //----- StudyItems table -----
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertItem(item: StudyItem)

    @Update
    fun updateItem(item: StudyItem): Int

    @Delete
    fun deleteItem(item: StudyItem): Int

    @Query("SELECT * FROM " + Constant.ITEM_TABLE + " WHERE weekStart = :week ORDER BY dayOfWeek, priority DESC")
    fun getWeekItems(week: Long): LiveData<List<StudyItem>>

    @Query("SELECT * FROM " + Constant.ITEM_TABLE + " WHERE id = :id")
    fun getItem(id: Int): StudyItem?

    @Query("SELECT * FROM " + Constant.ITEM_TABLE + " WHERE weekStart = :week")
    fun itemsForImport(week: Long): List<StudyItem>

    //used by the worker: open items of today or items due in the next days
    @Query("SELECT * FROM " + Constant.ITEM_TABLE + " WHERE completed = 0 AND ((dueDate BETWEEN :today AND :soon) OR (weekStart = :week AND dayOfWeek = :day))")
    fun getReminderItems(today: Long, soon: Long, week: Long, day: Int): List<StudyItem>

    //----- Courses table -----
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertCourse(course: Course)

    @Query("SELECT * FROM " + Constant.COURSE_TABLE + " ORDER BY name")
    fun getCourses(): LiveData<List<Course>>

    //----- SavedWeeks table -----
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertWeek(week: WeekPlan)

    @Delete
    fun deleteWeek(week: WeekPlan): Int

    @Query("SELECT * FROM " + Constant.WEEK_TABLE + " ORDER BY weekStart DESC")
    fun getWeeks(): LiveData<List<WeekPlan>>
}
