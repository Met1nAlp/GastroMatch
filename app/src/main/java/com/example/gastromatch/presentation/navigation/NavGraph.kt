package com.example.gastromatch.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.gastromatch.presentation.screens.ContextScreen
import com.example.gastromatch.presentation.screens.FoodDetailScreen
import com.example.gastromatch.presentation.screens.ResultScreen
import com.example.gastromatch.presentation.screens.SwipeScreen
import com.example.gastromatch.presentation.screens.TournamentScreen
import com.example.gastromatch.presentation.viewmodel.AppStage
import com.example.gastromatch.presentation.viewmodel.GastroViewModel

/**
 * Main navigation graph.
 * Uses ViewModel stage state to determine which screen to show.
 * Overlays FoodDetailScreen when viewing a recipe.
 */
@Composable
fun GastroNavHost(
    viewModel: GastroViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    // If showing food detail, overlay it
    if (uiState.showFoodDetail) {
        FoodDetailScreen(
            food = uiState.detailFood,
            recommendation = uiState.detailRecommendation,
            onBack = { viewModel.closeFoodDetail() },
            onChatClick = { 
                viewModel.closeFoodDetail()
                viewModel.openChat()
            },
            onCreateCustomFood = {
                viewModel.closeFoodDetail()
                viewModel.openCustomFoodCreator()
            },
            lastGeneratedRecipe = uiState.lastGeneratedRecipe,
            onShowLastRecipe = {
                viewModel.showLastGeneratedRecipe()
            }
        )
        return
    }

    when (uiState.stage) {
        AppStage.WELCOME -> {
            com.example.gastromatch.presentation.screens.WelcomeScreen(
                city = uiState.detectedCity,
                hour = uiState.currentHour,
                minute = uiState.currentMinute,
                weather = uiState.weatherHint,
                temperature = uiState.currentTemperature,
                selectedMood = uiState.selectedMood,
                onMoodSelected = { mood -> viewModel.selectMood(mood) },
                dailyRecommendation = uiState.dailyRecommendation,
                isLoadingRecommendation = uiState.isLoadingRecommendation,
                onRecommendationClick = { viewModel.showRecommendationDetail() },
                onChatClick = { viewModel.openChat() }
            )
        }

        AppStage.CHAT -> {
            com.example.gastromatch.presentation.screens.AIChatScreen(
                messages = uiState.chatMessages,
                isLoading = uiState.isChatLoading,
                onSendMessage = { message -> viewModel.sendChatMessage(message) },
                onBack = { viewModel.closeChat() }
            )
        }

        AppStage.CONTEXT -> {
            ContextScreen(
                city = uiState.detectedCity,
                hour = uiState.currentHour,
                minute = uiState.currentMinute,
                weather = uiState.weatherHint,
                isLoading = uiState.isLoading,
                selectedMood = uiState.selectedMood,
                onMoodSelected = { mood -> viewModel.selectMood(mood) },
                dailyRecommendation = uiState.dailyRecommendation,
                isLoadingRecommendation = uiState.isLoadingRecommendation,
                onRecommendationClick = { viewModel.showRecommendationDetail() },
                locationPermissionGranted = uiState.locationPermissionGranted,
                onBackToHome = {
                    viewModel.goBackToContext()
                }
            )
        }

        AppStage.SUBCATEGORY -> {
            // Safety check: if no mood selected, go back to context
            val mood = uiState.selectedMood
            if (mood == null) {
                viewModel.goBackToContext()
                return
            }

            com.example.gastromatch.presentation.screens.SubCategoryScreen(
                mood = mood,
                subCategories = uiState.subCategories,
                isLoading = uiState.isLoading,
                onSubCategorySelected = { subCat -> viewModel.selectSubCategory(subCat) },
                onSelectAll = { viewModel.selectAllSubCategories() },
                onBack = { viewModel.goBackToContext() }
            )
        }

        AppStage.SWIPE -> {
            SwipeScreen(
                currentFood = viewModel.getCurrentFood(),
                currentIndex = uiState.currentCardIndex,
                totalFoods = uiState.currentFoods.size,
                likedCount = uiState.likedFoods.size,
                backgroundColor = uiState.backgroundColor,
                onSwipeRight = { viewModel.swipeRight() },
                onSwipeLeft = { viewModel.swipeLeft() },
                onBack = {
                    viewModel.selectMood(uiState.selectedMood ?: com.example.gastromatch.data.model.MoodType.KURT_GIBIYIM)
                },
                showTutorial = uiState.showSwipeTutorial,
                tutorialSwipedRight = uiState.tutorialSwipedRight,
                tutorialSwipedLeft = uiState.tutorialSwipedLeft
            )
        }

        AppStage.TOURNAMENT -> {
            TournamentScreen(
                tournamentState = uiState.tournamentState,
                onSelectWinner = { winner -> viewModel.selectTournamentWinner(winner) },
                onBack = {
                    viewModel.selectMood(uiState.selectedMood ?: com.example.gastromatch.data.model.MoodType.KURT_GIBIYIM)
                }
            )
        }

        AppStage.RESULT -> {
            ResultScreen(
                champion = uiState.champion,
                onPlayAgain = { viewModel.resetAll() },
                onBackToSubCategory = {
                    val currentMood = uiState.selectedMood
                        ?: com.example.gastromatch.data.model.MoodType.KURT_GIBIYIM

                    viewModel.selectMood(currentMood)
                }
            )
        }

        AppStage.CUSTOM_FOOD -> {
            com.example.gastromatch.presentation.screens.CreateCustomFoodScreen(
                onBack = { viewModel.closeChat() },
                onGenerateMenus = { request -> viewModel.generateCustomMenus(request) },
                isLoading = uiState.isGeneratingMenus
            )
        }

        AppStage.MENU_SELECTION -> {
            com.example.gastromatch.presentation.screens.MenuSelectionScreen(
                menuSuggestions = uiState.menuSuggestions,
                onMenuSelected = { menuName -> viewModel.selectCustomMenu(menuName) },
                onBack = { viewModel.openCustomFoodCreator() },
                isLoading = uiState.isLoading
            )
        }
    }
}