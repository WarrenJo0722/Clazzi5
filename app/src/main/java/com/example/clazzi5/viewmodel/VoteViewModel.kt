package com.example.clazzi5.viewmodel

import android.util.Log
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
    private val _vote = MutableStateFlow<Vote?>(null)
    val vote: StateFlow<Vote?> = _vote

    /*fun loadVote(voteId: String, voteListViewModel: VoteListViewModel) {
        viewModelScope.launch {
            _vote.value = voteListViewModel.getVoteById(voteId)
        }
    }*/

    fun loadVote(voteId: String) {
        // Firestore 실시간 리스너 설정
        Firebase.firestore.collection("votes").document(voteId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Firestore", "Error getting vote", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    _vote.value = snapshot.toObject(Vote::class.java)
                }
            }
    }
}