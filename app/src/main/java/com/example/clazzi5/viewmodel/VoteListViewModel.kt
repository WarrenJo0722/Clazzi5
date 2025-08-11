package com.example.clazzi5.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clazzi5.model.Vote
import com.example.clazzi5.repository.VoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class VoteListViewModel(
    val voteRepository: VoteRepository
) : ViewModel() {
    private val _voteList = MutableStateFlow<List<Vote>>(emptyList())
    val voteList: StateFlow<List<Vote>> = _voteList

    init {
        viewModelScope.launch {
            voteRepository.observeVotes().collect { votes ->
                _voteList.value = votes
            }
        }
    }

    fun addVote(vote: Vote, context: Context, imageUri: Uri) {
        viewModelScope.launch {
            voteRepository.addVote(vote, context, imageUri)
        }
    }

    // 투표 데이터를 업데이트 하는 함수
    fun setVote(vote: Vote) {
        viewModelScope.launch {
            voteRepository.setVote(vote)
        }
    }
}












