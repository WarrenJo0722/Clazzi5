package com.example.clazzi5.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clazzi5.model.Vote
import com.example.clazzi5.repository.VoteRepository
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class VoteViewModel(
    val voteRepository: VoteRepository
) : ViewModel() {
    private val _vote = MutableStateFlow<Vote?>(null)
    val vote: StateFlow<Vote?> = _vote

    /*fun loadVote(voteId: String, voteListViewModel: VoteListViewModel) {
        viewModelScope.launch {
            _vote.value = voteListViewModel.getVoteById(voteId)
        }
    }*/

    fun loadVote(voteId: String) {
        viewModelScope.launch {
            voteRepository.observeVoteById(voteId)
                .collect { loadedVote ->
                    _vote.value = loadedVote
                }
        }
    }
}