package com.example.ctis487_project.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ctis487_project.util.Constant

@Entity(tableName = Constant.COURSE_TABLE)
data class Course(
    @PrimaryKey
    var name: String
)
