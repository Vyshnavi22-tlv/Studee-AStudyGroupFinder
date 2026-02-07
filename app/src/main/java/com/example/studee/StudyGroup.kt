package com.example.studee

data class StudyGroup(
    val id: String,
    val name: String,
    val domain: String,
    val description: String,
    val maxMembers: Int,
    val creatorName: String,
    val members: MutableList<String> = mutableListOf()
)