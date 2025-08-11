package com.example.clazzi5

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import com.example.clazzi5.repository.FirebaseVoteRepository
import com.example.clazzi5.repository.RestApiVoteRepository
import com.example.clazzi5.repository.network.ApiClient
import com.example.clazzi5.ui.screens.AuthScreen
import com.example.clazzi5.ui.screens.CreateVoteScreen
import com.example.clazzi5.ui.screens.MyPageScreen
import com.example.clazzi5.ui.screens.VoteListScreen
import com.example.clazzi5.ui.screens.VoteScreen
import com.example.clazzi5.ui.theme.Clazzi5Theme
import com.example.clazzi5.util.FirebaseStorageHelper
import com.example.clazzi5.viewmodel.VoteListViewModel
import com.example.clazzi5.viewmodel.VoteListViewModelFactory
import com.example.clazzi5.viewmodel.VoteViewModel
import com.example.clazzi5.viewmodel.VoteViewModelFactory
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Clazzi5Theme {
                val navController = rememberNavController()
//                val repo = FirebaseVoteRepository()
                val repo = RestApiVoteRepository(ApiClient.voteApiService, FirebaseStorageHelper())
                val voteListViewModel: VoteListViewModel = viewModel(
//                    factory = VoteListViewModelFactory(repo)
                    factory = VoteListViewModelFactory(repo)
                )

                val voteViewModel: VoteViewModel = viewModel(
                    factory = VoteViewModelFactory(repo)
                )

                val isLoggedIn = FirebaseAuth.getInstance().currentUser != null
                NavHost(
                    navController = navController,
                    startDestination = if (isLoggedIn) "voteList" else "auth"
                ) {
                    composable("auth") {
                        AuthScreen(
                            navController = navController
                        )
                    }
                    composable("myPage") {
                        MyPageScreen(
                            navController = navController
                        )
                    }
                    composable("voteList") {
                        VoteListScreen(
                            navController = navController,
                            viewModel = voteListViewModel,
                            onVoteClicked = { voteId ->
                                navController.navigate("vote/$voteId")
                            }
                        )
                    }
                    composable(
                        "vote/{voteId}",
                        deepLinks = listOf(
                            navDeepLink { uriPattern = "clazzi5://vote/{voteId}" },
                            navDeepLink { uriPattern = "https://clazzi5.web.app/vote/{voteId}" }
                        )
                    ) { backStackEntry ->
                        val voteId = backStackEntry.arguments?.getString("voteId") ?: "0"
//                        val vote = voteListViewModel.getVoteById(voteId)
                        VoteScreen(
                            voteId = voteId,
                            navController = navController,
                            voteViewModel = voteViewModel,
                            voteListViewModel = voteListViewModel
                        )
                    }
                    /*composable("createVote") {
                        CreateVoteScreen(
                            onVoteCreate = { vote ->
                                navController.popBackStack() // 뒤로가기
                                voteListViewModel.addVote(vote)
                            }
                        )
                    }*/
                    composable("createVote") {
                        CreateVoteScreen(
                            navController = navController,
                            viewModel = voteListViewModel,
                        )
                    }
                }
            }
        }
    }
}

