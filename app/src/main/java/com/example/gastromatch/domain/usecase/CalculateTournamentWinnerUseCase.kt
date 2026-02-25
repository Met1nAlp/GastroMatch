package com.example.gastromatch.domain.usecase

import com.example.gastromatch.data.model.Yemek

/**
 * Manages the tournament bracket logic.
 * Takes liked foods, creates matchup pairs, processes selections.
 */
class CalculateTournamentWinnerUseCase {

    data class TournamentState(
        val rounds: List<List<Pair<Yemek, Yemek>>>,
        val currentRound: Int = 0,
        val currentMatchIndex: Int = 0,
        val winners: MutableList<Yemek> = mutableListOf(),
        val champion: Yemek? = null,
        val isFinished: Boolean = false
    ) {
        val currentMatch: Pair<Yemek, Yemek>?
            get() = rounds.getOrNull(currentRound)?.getOrNull(currentMatchIndex)

        val totalRounds: Int get() = rounds.size
        val matchesInCurrentRound: Int get() = rounds.getOrNull(currentRound)?.size ?: 0
        val progress: String
            get() {
                val roundNames = when (rounds.size - currentRound) {
                    1 -> "🏆 Final"
                    2 -> "Yarı Final"
                    3 -> "Çeyrek Final"
                    else -> "Tur ${currentRound + 1}"
                }
                return roundNames
            }
    }

    /**
     * Create the initial tournament bracket from liked foods.
     * Ensures even number of participants (adds bye if needed).
     */
    fun createBracket(likedFoods: List<Yemek>): TournamentState {
        val participants = likedFoods.toMutableList()

        // Need at least 2 participants
        if (participants.size < 2) {
            return TournamentState(
                rounds = emptyList(),
                champion = participants.firstOrNull(),
                isFinished = true
            )
        }

        // If odd number, the last one gets a bye (auto-advances)
        val firstRoundPairs = mutableListOf<Pair<Yemek, Yemek>>()
        val shuffled = participants.shuffled()

        var i = 0
        val advancedFromBye = mutableListOf<Yemek>()
        while (i < shuffled.size) {
            if (i + 1 < shuffled.size) {
                firstRoundPairs.add(Pair(shuffled[i], shuffled[i + 1]))
                i += 2
            } else {
                // Odd one out - auto advance
                advancedFromBye.add(shuffled[i])
                i++
            }
        }

        return TournamentState(
            rounds = listOf(firstRoundPairs),
            currentRound = 0,
            currentMatchIndex = 0,
            winners = advancedFromBye.toMutableList()
        )
    }

    /**
     * Process a winner selection in the current match.
     * Returns updated tournament state.
     */
    fun selectWinner(state: TournamentState, winner: Yemek): TournamentState {
        val newWinners = state.winners.toMutableList()
        newWinners.add(winner)

        val nextMatchIndex = state.currentMatchIndex + 1
        val currentRoundMatches = state.rounds.getOrNull(state.currentRound)

        return if (currentRoundMatches != null && nextMatchIndex < currentRoundMatches.size) {
            // More matches in this round
            state.copy(
                currentMatchIndex = nextMatchIndex,
                winners = newWinners
            )
        } else {
            // Round complete - check if we have a champion
            if (newWinners.size == 1) {
                // We have a champion!
                state.copy(
                    winners = newWinners,
                    champion = newWinners.first(),
                    isFinished = true
                )
            } else {
                // Create next round
                val nextRoundPairs = mutableListOf<Pair<Yemek, Yemek>>()
                val advancedFromBye = mutableListOf<Yemek>()

                var i = 0
                while (i < newWinners.size) {
                    if (i + 1 < newWinners.size) {
                        nextRoundPairs.add(Pair(newWinners[i], newWinners[i + 1]))
                        i += 2
                    } else {
                        advancedFromBye.add(newWinners[i])
                        i++
                    }
                }

                val updatedRounds = state.rounds.toMutableList()
                updatedRounds.add(nextRoundPairs)

                TournamentState(
                    rounds = updatedRounds,
                    currentRound = state.currentRound + 1,
                    currentMatchIndex = 0,
                    winners = advancedFromBye.toMutableList()
                )
            }
        }
    }
}
