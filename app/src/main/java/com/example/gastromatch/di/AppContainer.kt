package com.example.gastromatch.di

import android.content.Context
import com.example.gastromatch.data.local.AppDatabase
import com.example.gastromatch.data.local.PreferencesManager
import com.example.gastromatch.data.remote.GeminiService
import com.example.gastromatch.data.remote.SupabaseService
import com.example.gastromatch.data.remote.WeatherService
import com.example.gastromatch.data.repository.YemekRepository
import com.example.gastromatch.domain.usecase.CalculateTournamentWinnerUseCase
import com.example.gastromatch.domain.usecase.GetRecommendedFoodsUseCase

/**
 * Manual DI container. Provides singleton instances of all dependencies.
 */
class AppContainer(context: Context) {

    private val database = AppDatabase.getDatabase(context)
    private val yemekDao = database.yemekDao()
    private val supabaseService = SupabaseService()
    val geminiService = GeminiService()
    val weatherService = WeatherService()
    val preferencesManager = PreferencesManager(context)
    val repository = YemekRepository(yemekDao, supabaseService, context)

    val getRecommendedFoodsUseCase = GetRecommendedFoodsUseCase(repository)
    val calculateTournamentWinnerUseCase = CalculateTournamentWinnerUseCase()
}
