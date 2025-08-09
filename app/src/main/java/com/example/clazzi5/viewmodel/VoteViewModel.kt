package com.example.clazzi5.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clazzi5.model.Vote
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class VoteViewModel : ViewModel() {
    private val _vote = MutableStateFlow<Vote>(
        Vote(
            id = "",
            title = "",
            createAt = null,
            voteOptions = emptyList()
        )
    )
    val vote: StateFlow<Vote> = _vote

    private val db = Firebase.firestore

    fun setVote(vote: Vote) {
        _vote.value = vote
    }

    fun updateVoteOption(optionId: String, userId: String) {
        val currentVote = _vote.value

        val updatedOptions = currentVote.voteOptions.map { option ->
            if (option.id == optionId && !option.voters.contains(userId)) {
                option.copy(voters = option.voters + userId)
            } else option
        }

        val updatedVote = currentVote.copy(voteOptions = updatedOptions)
        _vote.value = updatedVote

        viewModelScope.launch {
            db.collection("votes")
                .document(updatedVote.id)
                .set(updatedVote)
                /*.addOnSuccessListener {
                    // 성공 처리 필요하면 여기에
                }
                .addOnFailureListener { e ->
                    // 실패 처리 필요하면 여기에
                }*/
        }
    }
}