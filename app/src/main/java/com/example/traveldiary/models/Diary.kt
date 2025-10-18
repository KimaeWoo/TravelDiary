package com.example.traveldiary.models

data class Diary(
    val id: Int = 0,
    val region: String,
    val subRegion: String,
    val date: String,
    val mood: String,
    val weather: String,
    val content: String,
    val images: List<String>
)
