package com.example.ctis487_project.retrofit

import com.google.gson.annotations.SerializedName

//root object of the JSON file
class StudyCatalog(
    @SerializedName("templates")
    val templates: List<StudyTemplate>,
    @SerializedName("tips")
    val tips: List<String>
)

//one ready-made week template
class StudyTemplate(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("tasks")
    val tasks: List<TemplateTask>
)

//one task inside a template
class TemplateTask(
    @SerializedName("day")
    val day: Int,
    @SerializedName("course")
    val course: String,
    @SerializedName("topic")
    val topic: String,
    @SerializedName("type")
    val type: Int,
    @SerializedName("durationMin")
    val durationMin: Int,
    @SerializedName("priority")
    val priority: Int
)
