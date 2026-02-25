package com.example.gastromatch.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gastromatch.data.model.Yemek
import com.example.gastromatch.domain.usecase.CalculateTournamentWinnerUseCase
import com.example.gastromatch.presentation.components.GradientBackground
import com.example.gastromatch.presentation.components.TournamentBracket
import com.example.gastromatch.ui.theme.GastroDark

/**
 * Stage 3: Tournament Screen
 * Sequential bracket matchups to determine the champion food
 */
@Composable
fun TournamentScreen(
    tournamentState: CalculateTournamentWinnerUseCase.TournamentState?,
    onSelectWinner: (Yemek) -> Unit,
    onBack: () -> Unit
) {

    BackHandler {
        onBack()
    }

    GradientBackground(targetColor = GastroDark) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 40.dp, start = 8.dp, end = 8.dp, bottom = 8.dp)
        ) {
            tournamentState?.currentMatch?.let { (food1, food2) ->
                TournamentBracket(
                    food1 = food1,
                    food2 = food2,
                    roundName = tournamentState.progress,
                    onSelectFood = onSelectWinner
                )
            }
        }
    }
}
