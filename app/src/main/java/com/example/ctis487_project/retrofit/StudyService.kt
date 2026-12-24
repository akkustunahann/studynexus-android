package com.example.ctis487_project.retrofit

import retrofit2.Call
import retrofit2.http.GET

interface StudyService {
    //JSON file (week templates + study tips) hosted on GitHub
    @GET("akkustunahann/studynexus-catalog/refs/heads/main/study_catalog.json")
    fun getCatalog(): Call<StudyCatalog>
}
