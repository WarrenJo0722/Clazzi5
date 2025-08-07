package com.example.clazzi5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.clazzi5.ui.screens.CreateVoteScreen
import com.example.clazzi5.ui.screens.VoteListScreen
import com.example.clazzi5.ui.screens.VoteScreen
import com.example.clazzi5.ui.theme.Clazzi5Theme
import com.example.clazzi5.viewmodel.VoteListViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Clazzi5Theme {
                val navController = rememberNavController()
                val voteListViewModel = viewModel<VoteListViewModel>()
                NavHost(
                    navController = navController,
                    startDestination = "voteList"
                ) {
                    composable("voteList") {
                        VoteListScreen(
                            navController = navController,
                            viewModel = voteListViewModel,
                            onVoteClicked = { voteId ->
                                navController.navigate("vote/$voteId")
                            }
                        )
                    }
                    composable("vote/{voteId}") { backStackEntry ->
                        val voteId = backStackEntry.arguments?.getString("voteId") ?: "1"
                        val vote = voteListViewModel.getVoteById(voteId)
                        if (vote != null) {
                            VoteScreen(
                                vote = vote,
                                navController = navController
                            )
                        } else {
                            // 에러 처리: 투표를 찾을 수 없을 경우
                            // 예시로 간단히 빈 화면을 보여주거나, 실제 앱에서는 에러 메시지 표시 가능
                        }
                    }
                    composable("createVote") {
                        CreateVoteScreen(
                            onVoteCreate = { vote ->
                                voteListViewModel.addVote(vote)
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}