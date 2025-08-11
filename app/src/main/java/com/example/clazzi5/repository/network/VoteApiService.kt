package com.example.clazzi5.repository.network


import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface VoteApiService {
    @GET("votes")
    suspend fun getVotes(): List<Map<String, Any?>> // 간단히 Map으로 받음

    // Supabase votes 테이블에 맞는 Map<String, Any?> 타입으로 전송
    @POST("votes")
    suspend fun addVote(@Body vote: Map<String, @JvmSuppressWildcards Any?>)

    @PUT("votes/{id}")
    suspend fun updateVote(@Path("id") id: String, @Body vote: Map<String, @JvmSuppressWildcards Any?>)

    @GET("votes")
    suspend fun getVoteById(@Query("id") id: String): Response<List<Map<String, Any?>>>
}