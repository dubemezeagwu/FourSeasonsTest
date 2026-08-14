package com.example.fourseasonstest

class NewsRepository {
    private val api = RetrofitInstance.api

    suspend fun getArticles(
        query: String = "four seasons",
        from: String,
        sortBy: String = "publishedAt",
        apiKey: String = "8e3c83225c9e4d1daa12a490ccad7780",
        pageSize: Int = 4
    ): NewsResponse {
        return api.getArticles(query, from, sortBy, apiKey, pageSize)
    }
}
