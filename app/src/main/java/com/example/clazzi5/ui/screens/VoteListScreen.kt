package com.example.clazzi5.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.clazzi5.model.Vote
import com.example.clazzi5.model.VoteOption
import com.example.clazzi5.ui.theme.Clazzi5Theme
import com.example.clazzi5.viewmodel.VoteListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoteListScreen(
    navController: NavController,
    viewModel: VoteListViewModel,
//    voteList: List<Vote>,
    onVoteClicked: (String) -> Unit
) {
    val voteList by viewModel.voteList.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("투표 목록") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("createVote")
                },
            ) {
                Icon(Icons.Default.Add, contentDescription = "투표 만들기")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(voteList) { vote ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onVoteClicked(vote.id)
//                            navController.navigate("vote")
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(vote.title)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VoteListScreenPreview() {
    Clazzi5Theme {
        VoteListScreen(
            navController = NavController(LocalContext.current),
            viewModel = viewModel(),
            /*listOf(
                Vote(
                    id = "1", title = "오늘 점심 뭐먹을까요?", voteOptions = listOf(
                        VoteOption(id = "1", optionText = "삼겹살"),
                        VoteOption(id = "2", optionText = "치킨"),
                        VoteOption(id = "3", optionText = "피자"),
                    )
                ),
                Vote(
                    id = "2", title = "우리반에서 제일 잘 생긴 사람은?", voteOptions = listOf(
                        VoteOption(id = "1", optionText = "김한수"),
                        VoteOption(id = "2", optionText = "박명수"),
                        VoteOption(id = "3", optionText = "유재석"),
                    )
                ),
                Vote(
                    id = "3", title = "서핑 같이 가고 싶은 사람은?", voteOptions = listOf(
                        VoteOption(id = "1", optionText = "정준하"),
                        VoteOption(id = "2", optionText = "하하"),
                    )
                ),
            ),*/
            onVoteClicked = {}
        )
    }
}
