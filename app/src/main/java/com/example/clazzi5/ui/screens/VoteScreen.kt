package com.example.clazzi5.ui.screens

import android.R
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.clazzi5.viewmodel.VoteListViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import coil.compose.rememberAsyncImagePainter
import com.example.clazzi5.repository.RestApiVoteRepository
import com.example.clazzi5.repository.network.ApiClient
import com.example.clazzi5.util.FirebaseStorageHelper
import com.example.clazzi5.util.formatDate
import com.example.clazzi5.viewmodel.VoteViewModel
import java.time.LocalDateTime
import java.util.Date
import kotlin.compareTo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoteScreen(
    voteId: String,
    navController: NavController,
    voteViewModel: VoteViewModel,
    voteListViewModel: VoteListViewModel
) {
    val context = LocalContext.current

    // Composable 내에서 ViewModel 생성
//    val voteViewModel: VoteViewModel = viewModel()

    // 초기 데이터 로드
    LaunchedEffect(voteId) {
        voteViewModel.loadVote(voteId)
//        voteViewModel.loadVote(voteId, voteListViewModel)
    }

    // vote 스테이트
    val vote = voteViewModel.vote.collectAsState().value

    // 현재 사용자 ID 가져오기
    val user = FirebaseAuth.getInstance().currentUser
    val currentUserUid = user?.uid ?: "0"

    // hasVoted 상태: 사용자가 투표했는지 판단
    var hasVoted by remember {
        mutableStateOf(false)
    }

    // vote 데이터가 로드된 후 hasVoted 초기화
    LaunchedEffect(vote) {
        if (vote != null) {
            // voteOptions의 voters 리스트에 현재 사용자 ID가 있는지 확인
            hasVoted = vote.voteOptions.any { option ->
                option.voters.contains(currentUserUid)
            }
        }
    }

    // 전체 투표수
    val totalVotes = vote?.voteOptions?.sumOf { it.voters.size }?.takeIf { it > 0 } ?: 1

    var selectOptionIndex by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    // 투표 마감
    var isBeforeDeadline by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("투표") },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (vote != null) {
                            val voteUrl = "https://clazzi5.web.app/vote/${vote.id}"
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, voteUrl)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "투표 공유"))
                        } else {
                            // vote가 null일 때 처리 (예: 토스트 메시지)
                            Toast.makeText(context, "투표 정보를 불러올 수 없습니다.", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "투표 공유")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (vote == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LaunchedEffect(vote.deadline) {
                isBeforeDeadline = vote.deadline?.let { Date().before(it) } ?: false
            }

            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("친구들과 ")
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("서로 투표")
                        }
                        append("하며\n")
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("익명")
                        }
                        append("으로 마음을 전해요")
                    },
                    fontSize = 18.sp,
                )
                Spacer(Modifier.height(40.dp))
                Text(
                    text = vote.title,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(20.dp))
                Image(
                    painter = if (vote.imageUrl != null)
                        rememberAsyncImagePainter(vote.imageUrl)
                    else
                        painterResource(id = android.R.drawable.ic_menu_gallery),
                    contentDescription = "투표 사진",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
                Spacer(Modifier.height(20.dp))

                Text(
                    // 현재 날짜가 deadline 이전이면 vs. 이후이면
                    text = if (isBeforeDeadline) {
                        "투표 마감: ${formatDate(vote.deadline!!)}"
                    } else {
                        "투표 마감"
                    },
                    /*text = "투표 마감${
                        vote.deadline // vote.deadline?. → // deadline이 null이면 바로 뒤 로직 안탐
                            // 조건이 true면 deadline을 반환하고, false면 null을 반환
                            // 현재 날짜가 deadline 전인가?
                            ?.takeIf { Date().before(it) }
                            ?.let { ": ${formatDate(it)}" } // 널 아닐때 포매팅된 날짜 반환
                            .orEmpty() // 널이면 빈값 반환
                    }",*/
//                    text = if (date1.before(date2)) "투표 마감: " else "",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.align(Alignment.End)
                )

                Spacer(Modifier.height(20.dp))

                if (!hasVoted) { // 투표하지 않았을 때
                    vote.voteOptions.forEachIndexed { index, voteOption ->
                        Button(
                            onClick = {
                                selectOptionIndex = index
                            },
                            colors = ButtonDefaults.buttonColors(
                                if (selectOptionIndex == index) Color(0xFF13F8A5)
                                else Color.LightGray.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.width(200.dp)
                        ) {
                            Text(voteOption.optionText)
                        }
                    }
                } else { // 투표 했을 때
                    vote.voteOptions
                        .sortedByDescending { it.voteCount }
                        .forEach { option ->
                            val isMyVote = option.voters.contains(currentUserUid)
                            val percent = option.voters.size.toFloat() / totalVotes

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .background(
                                        if (isMyVote) Color(0xFF13F8A5).copy(0.4f) else Color.LightGray.copy(
                                            alpha = 0.3f
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = option.optionText,
                                        color = Color.White,
                                        fontWeight = if (isMyVote) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${option.voters.size}표",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isMyVote) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "내가 투표한 항목",
                                            tint = Color(0xFF13F8A5),
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { percent },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color(0xFF13F8A5),
                                    trackColor = Color.White.copy(alpha = 0.4f),
                                )
                            }
                        }
                }

                Spacer(modifier = Modifier.height(40.dp))
                Button(
                    onClick = {
                        if (!hasVoted) {
                            coroutineScope.launch {
                                val selectedOption = vote.voteOptions[selectOptionIndex] // 투표 항목 중 하나 : VoteOption

                                // 새로운 투표자를 포함한 업데이트된 투표 옵션 생성
                                val updatedOption = selectedOption.copy( // copy() 메소드는 data class 복사한 객체 반환
                                    voters = selectedOption.voters + currentUserUid // 객체 복사할 때 voters 필드만 바꾸어서 복사
                                )

                                // 업데이트된 투표 옵션 목록 생성 : voteOptions 여러개 중에 바뀐 항목만 바꾸어서
                                // voteOptions 새로 만들어준다.
                                val updatedOptions = vote.voteOptions.mapIndexed { index, option ->
                                    if (index == selectOptionIndex) updatedOption else option
                                }

                                // 투표 객체에 updatedOptions만 바뀌었으니 copy() 메소드를 통해서
                                // voteOptions만 바꾼 새로운 vote 객체를 만든다.
                                val updatedVote = vote.copy(
                                    voteOptions = updatedOptions
                                )

                                voteListViewModel.setVote(updatedVote)
                            }
                        }
                    },
                    // 두 조건 모두 만족해야 true
                    enabled = !hasVoted && isBeforeDeadline,
                    modifier = Modifier.width(200.dp)
                ) {
                    Text(
                        if (!isBeforeDeadline) {
                            "투표마감"
                        } else if (hasVoted) {
                            "투표함"
                        } else {
                            "투표하기"
                        }
                    )
                }
            }
        }
    }
}











