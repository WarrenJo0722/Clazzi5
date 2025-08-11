package com.example.clazzi5.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.clazzi5.model.Vote
import com.example.clazzi5.util.FirebaseStorageHelper
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseVoteRepository : VoteRepository {
    val db = Firebase.firestore

    override fun observeVotes(): Flow<List<Vote>> = callbackFlow {
        val listener = db.collection("votes")
            .orderBy("createAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else if (snapshot != null) {
                    trySend(snapshot.toObjects(Vote::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun addVote(vote: Vote, context: Context, imageUri: Uri) {
        try {
            val storageHelper = FirebaseStorageHelper()
            val downloadUrl = storageHelper.uploadImageAndGetUrl(context, imageUri)

            val voteMap = hashMapOf(
                "id" to vote.id,
                "title" to vote.title,
                "imageUrl" to downloadUrl,
                "createAt" to FieldValue.serverTimestamp(),
                "voteOptions" to vote.voteOptions.map {
                    hashMapOf(
                        "id" to it.id,
                        "optionText" to it.optionText
                    )
                },
                "deadline" to vote.deadline,
            )

            db.collection("votes")
                .document(vote.id)
                .set(voteMap)
                .await()

            Log.d("Firestore", "Vote 저장 완료")

        } catch (e: Exception) {
            Log.e("Firebase", "에러 발생", e)
        }
    }

    override suspend fun setVote(vote: Vote) {
        try {
            db.collection("votes")
                .document(vote.id)
                .set(vote)
                .await()
            Log.d("Firestore", "투표가 성공적으로 되었습니다.")
        } catch (e: Exception) {
            Log.e("Firestore", "투표 업데이트 중 오류가 발생했습니다.", e)
        }
    }

    override fun observeVoteById(voteId: String): Flow<Vote?> = callbackFlow {
        val listener = db.collection("votes")
            .document(voteId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(snapshot.toObject(Vote::class.java))
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }
}