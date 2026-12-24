package com.example.ctis487_project.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ctis487_project.util.Constant

@Entity(tableName = Constant.ITEM_TABLE)
data class StudyItem(
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,
    var weekStart: Long = 0,      //epoch day of the Monday of the week
    var dayOfWeek: Int = 1,       //1 Monday ... 7 Sunday
    var course: String = "",
    var topic: String = "",
    var type: Int = Constant.TYPE_STUDY,
    var durationMin: Int = 30,
    var priority: Int = Constant.PRIORITY_MEDIUM,
    var dueDate: Long? = null,    //epoch day, null if there is no due date
    var note: String = "",
    var completed: Boolean = false
)
