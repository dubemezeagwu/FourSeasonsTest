package com.example.fourseasonstest

data class NewsResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<Article>
)
