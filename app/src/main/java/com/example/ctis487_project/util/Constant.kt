package com.example.ctis487_project.util

object Constant {
    //Retrofit: base url must end with /
    const val baseUrl = "https://raw.githubusercontent.com/"

    //Room
    const val DbNAME = "StudyNexusDB"
    const val ITEM_TABLE = "StudyItems"
    const val COURSE_TABLE = "Courses"
    const val WEEK_TABLE = "SavedWeeks"

    //Intent keys
    const val EXTRA_WEEK = "extra_week"
    const val EXTRA_ITEM_ID = "extra_item_id"

    //item types
    const val TYPE_STUDY = 0
    const val TYPE_ASSIGNMENT = 1
    const val TYPE_EXAM = 2

    //priorities
    const val PRIORITY_LOW = 0
    const val PRIORITY_MEDIUM = 1
    const val PRIORITY_HIGH = 2
}
