package com.example.clazzi5.model

data class Vote(
    val id: String,
    val title: String,
    val voteOptions: List<VoteOption>
)

data class VoteOption(
    val id: String,
    val optionText: String,
)