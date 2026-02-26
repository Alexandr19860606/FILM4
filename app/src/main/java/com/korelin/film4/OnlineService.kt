package com.korelin.film4

data class OnlineService(
    val name: String,
    val icon: Int,
    val url: String,
    val description: String = "Перейти к просмотру"
)