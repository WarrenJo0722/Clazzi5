package com.example.clazzi5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.clazzi5.repository.VoteRepository
import com.example.clazzi5.viewmodel.VoteListViewModel

class VoteListViewModelFactory(
    private val repository: VoteRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VoteListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VoteListViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}