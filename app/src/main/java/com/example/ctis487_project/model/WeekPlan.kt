package com.example.ctis487_project.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ctis487_project.util.Constant

@Entity(tableName = Constant.WEEK_TABLE)
data class WeekPlan(
    @PrimaryKey
    var weekStart: Long,
    var label: String
)
