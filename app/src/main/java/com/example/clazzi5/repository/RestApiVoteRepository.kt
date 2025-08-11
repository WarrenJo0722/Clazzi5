package com.example.clazzi5.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.clazzi5.model.Vote
import com.example.clazzi5.repository.network.VoteApiService
import com.example.clazzi5.util.FirebaseStorageHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.*

class RestApiVoteRepository(
    private val api: VoteApiService,
    private val firebaseStorageHelper: FirebaseStorageHelper
) : VoteRepository {

    override fun observeVotes(): Flow<List<Vote>> = flow {
        try {
            val votesResponse = api.getVotes()
            Log.i("RestApiVoteRepo", "votesResponse: $votesResponse")
            val votes = votesResponse.map { map ->
                Vote(
                    id = map["id"] as? String ?: "",
                    title = map["title"] as? String ?: "",
                    createAt = parseDate(map["created_at"] as? String),
                    imageUrl = map["image_url"] as? String,
                    deadline = parseDate(map["deadline"] as? String),
                    voteOptions = emptyList() // 옵션은 별도 API로 가져와야 함
                )
            }
            Log.i("RestApiVoteRepo", "votes: $votes")
            emit(votes)
        } catch (e: Exception) {
            Log.e("RestApiVoteRepo", "투표 목록 불러오기 실패", e)
            emit(emptyList())
        }
    }

    override suspend fun addVote(vote: Vote, context: Context, imageUri: Uri) {
        try {
            val imageUrl = if (imageUri != null) {
                firebaseStorageHelper.uploadImageAndGetUrl(context, imageUri)
            } else null

            val voteMap = mapOf(
                "title" to vote.title,
                "image_url" to imageUrl,
                "deadline" to vote.deadline?.toIsoString()
            )

            api.addVote(voteMap)
            Log.d("RestApiVoteRepo", "Vote 저장 완료")

            // 투표 옵션 별도 저장 로직 추가 필요
        } catch (e: Exception) {
            Log.e("RestApiVoteRepo", "Vote 저장 실패", e)
        }
    }

    override suspend fun setVote(vote: Vote) {
        try {
            val updateMap = mapOf(
                "title" to vote.title,
                "image_url" to vote.imageUrl,
                "deadline" to vote.deadline?.toIsoString()
            )
            api.updateVote(vote.id, updateMap)
            Log.d("RestApiVoteRepo", "Vote 업데이트 완료")
        } catch (e: Exception) {
            Log.e("RestApiVoteRepo", "Vote 업데이트 실패", e)
        }
    }

    // 문자열 ISO 8601 -> Date 변환 (예: 2025-08-12T15:00:00Z)
    private fun parseDate(dateString: String?): Date? {
        return dateString?.let {
            try {
                Log.i("RestApiVoteRepo", "dateString: $dateString")
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                sdf.parse(it)
            } catch (e: Exception) {
                null
            }
        }
    }

    // Date -> ISO 8601 문자열 변환
    private fun Date.toIsoString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(this)
    }

    override fun observeVoteById(voteId: String): Flow<Vote?> = flow {
        try {
            val filter = "eq.$voteId"  // 필터에 eq. 붙이기
            val response = api.getVoteById(filter)
            if (response.isSuccessful) {
                val list = response.body()
                val map = list?.firstOrNull()
                val vote = if (map != null) {
                    Vote(
                        id = map["id"] as? String ?: "",
                        title = map["title"] as? String ?: "",
                        createAt = parseDate(map["created_at"] as? String),
                        imageUrl = map["image_url"] as? String,
                        deadline = parseDate(map["deadline"] as? String),
                        voteOptions = emptyList()
                    )
                } else {
                    null
                }
                emit(vote)
            } else {
                Log.e("RestApiVoteRepo", "observeVoteById 실패: ${response.errorBody()?.string()}")
                emit(null)
            }
        } catch (e: Exception) {
            Log.e("RestApiVoteRepo", "observeVoteById 예외", e)
            emit(null)
        }
    }
}