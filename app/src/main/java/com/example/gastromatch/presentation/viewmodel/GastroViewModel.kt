package com.example.gastromatch.presentation.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gastromatch.data.model.MoodType
import com.example.gastromatch.data.model.Yemek
import com.example.gastromatch.data.remote.DailyRecommendation
import com.example.gastromatch.data.remote.GeminiService
import com.example.gastromatch.di.AppContainer
import com.example.gastromatch.domain.usecase.CalculateTournamentWinnerUseCase
import com.example.gastromatch.domain.usecase.GetRecommendedFoodsUseCase
import com.example.gastromatch.ui.theme.GastroDark
import com.example.gastromatch.util.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppStage { WELCOME, CONTEXT, SUBCATEGORY, SWIPE, TOURNAMENT, RESULT, CHAT, CUSTOM_FOOD, MENU_SELECTION }

data class GastroUiState(
    val stage: AppStage = AppStage.WELCOME,
    val isLoading: Boolean = false,
    val selectedMood: MoodType? = null,
    val selectedSubCategory: String? = null,
    val subCategories: List<com.example.gastromatch.data.model.SubCategoryInfo> = emptyList(),

    // Context — empty city means location not available
    val detectedCity: String = "",
    val currentHour: Int = 12,
    val currentMinute: Int = 0,
    val currentTemperature: Int? = null,
    val weatherHint: String = "HEPSI",
    val locationPermissionGranted: Boolean = false,

    // Swipe
    val currentFoods: List<Yemek> = emptyList(),
    val currentCardIndex: Int = 0,
    val likedFoods: List<Yemek> = emptyList(),
    val backgroundColor: Color = GastroDark,

    // Tournament
    val tournamentState: CalculateTournamentWinnerUseCase.TournamentState? = null,

    // Result
    val champion: Yemek? = null,

    // Daily AI Recommendation
    val dailyRecommendation: DailyRecommendation? = null,
    val isLoadingRecommendation: Boolean = false,
    val lastRecommendationMealPeriod: Int = -1,

    // Detail screen
    val showFoodDetail: Boolean = false,
    val detailFood: Yemek? = null,
    val detailRecommendation: DailyRecommendation? = null,
    
    // Chat
    val chatMessages: List<com.example.gastromatch.presentation.screens.ChatMessage> = emptyList(),
    val isChatLoading: Boolean = false,
    
    // Custom Food
    val customFoodRequest: com.example.gastromatch.presentation.screens.CustomFoodRequest? = null,
    val menuSuggestions: List<String> = emptyList(),
    val isGeneratingMenus: Boolean = false,
    val lastGeneratedRecipe: DailyRecommendation? = null,
    
    // Tutorial
    val showSwipeTutorial: Boolean = false,
    val tutorialSwipedRight: Boolean = false,
    val tutorialSwipedLeft: Boolean = false,
    
    // Error handling
    val errorMessage: String? = null,
    val showError: Boolean = false
)

class GastroViewModel(
    private val getRecommendedFoods: GetRecommendedFoodsUseCase,
    private val calculateTournament: CalculateTournamentWinnerUseCase,
    private val geminiService: GeminiService,
    private val weatherService: com.example.gastromatch.data.remote.WeatherService,
    private val preferencesManager: com.example.gastromatch.data.local.PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GastroUiState())
    val uiState: StateFlow<GastroUiState> = _uiState.asStateFlow()
    
    init {
        // Uygulama başlangıcında veriyi bir kez yükle
        viewModelScope.launch {
            try {
                getRecommendedFoods.repository.ensureDataLoaded()
                
                // Kaydedilmiş önerileri yükle
                val (savedRecommendation, savedPeriod) = preferencesManager.getDailyRecommendation()
                val savedCustomRecipe = preferencesManager.getLastGeneratedRecipe()
                val tutorialCompleted = preferencesManager.isTutorialCompleted()
                
                _uiState.update { it.copy(
                    dailyRecommendation = savedRecommendation,
                    lastRecommendationMealPeriod = savedPeriod,
                    lastGeneratedRecipe = savedCustomRecipe,
                    showSwipeTutorial = !tutorialCompleted
                ) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    errorMessage = "Veri yüklenirken hata oluştu",
                    showError = true
                )}
            }
        }
    }

    fun updateContext(city: String, hour: Int, minute: Int, weather: String, temperature: Int? = null) {
        _uiState.update { it.copy(
            detectedCity = city, 
            currentHour = hour, 
            currentMinute = minute, 
            weatherHint = weather,
            currentTemperature = temperature
        ) }
    }

    /**
     * Estimates weather from current month (Fallback)
     */
    fun estimateWeatherFromSeason(): String {
        val month = Calendar.getInstance().get(Calendar.MONTH)
        return when (month) {
            Calendar.DECEMBER, Calendar.JANUARY, Calendar.FEBRUARY -> "SOGUK"
            Calendar.JUNE, Calendar.JULY, Calendar.AUGUST -> "SICAK"
            else -> "HEPSI"
        }
    }

    /**
     * Fetch live GPS location and real weather
     */
    fun fetchLiveLocation(locationHelper: LocationHelper) {
        viewModelScope.launch {
            try {
                val location = locationHelper.getLastLocation()
                val cityName = locationHelper.getCityName()

                if (cityName != null && location != null) {
                    val realWeather = weatherService.getCurrentWeather(location.latitude, location.longitude)
                    val temperature = weatherService.getCurrentTemperature(location.latitude, location.longitude)

                    _uiState.update { it.copy(
                        detectedCity = cityName,
                        weatherHint = realWeather,
                        currentTemperature = temperature,
                        locationPermissionGranted = true
                    ) }
                } else {
                    _uiState.update { it.copy(locationPermissionGranted = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(locationPermissionGranted = false) }
            }
        }
    }

    /**
     * Fetch daily AI recommendation from Gemini
     */
    fun loadDailyRecommendation() {
        val currentHour = _uiState.value.currentHour
        val lastPeriod = _uiState.value.lastRecommendationMealPeriod
        
        val mealPeriod = when (currentHour) {
            in 6..10 -> 1
            in 11..14 -> 2
            in 15..17 -> 3
            in 18..21 -> 4
            else -> 5
        }
        
        if (mealPeriod == lastPeriod && _uiState.value.dailyRecommendation != null) {
            return
        }
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRecommendation = true) }
            try {
                val state = _uiState.value
                val recommendation = geminiService.getDailyRecommendation(
                    hour = state.currentHour,
                    weather = state.weatherHint,
                    city = state.detectedCity
                )
                _uiState.update { it.copy(
                    dailyRecommendation = recommendation,
                    isLoadingRecommendation = false,
                    lastRecommendationMealPeriod = mealPeriod
                ) }
                
                // Kaydedilmiş öneriyi kaydet
                if (recommendation != null) {
                    preferencesManager.saveDailyRecommendation(recommendation, mealPeriod)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoadingRecommendation = false,
                    errorMessage = "AI öneri yüklenemedi",
                    showError = false
                )}
            }
        }
    }

    fun showRecommendationDetail() {
        val rec = _uiState.value.dailyRecommendation ?: return
        _uiState.update { it.copy(
            showFoodDetail = true,
            detailRecommendation = rec,
            detailFood = null
        ) }
    }

    fun showFoodDetail(food: Yemek) {
        _uiState.update { it.copy(
            showFoodDetail = true,
            detailFood = food,
            detailRecommendation = null
        ) }
    }

    fun closeFoodDetail() {
        _uiState.update { it.copy(showFoodDetail = false, detailFood = null, detailRecommendation = null) }
    }

    /**
     * Mood seçildiğinde alt kategori ekranına yönlendir.
     */
    fun selectMood(mood: MoodType) {
        _uiState.update { it.copy(
            selectedMood = mood,
            selectedSubCategory = null,
            stage = AppStage.SUBCATEGORY
        ) }
        loadSubCategories(mood.targetCategory)
    }

    private fun loadSubCategories(category: String) {
        viewModelScope.launch {
            val staticList = com.example.gastromatch.data.model.SubCategories.getForCategory(category)
            val dynamicList = staticList.map { info ->
                val dynamicImage = getRecommendedFoods.repository.getRandomImageForSubCategory(info.id)
                if (!dynamicImage.isNullOrEmpty()) {
                   info.copy(imageUrl = dynamicImage)
                } else {
                    info
                }
            }
            _uiState.update { it.copy(subCategories = dynamicList) }
        }
    }

    /**
     * Alt kategori seçildiğinde yemekleri yükle ve swipe ekranına geç.
     */
    fun selectSubCategory(subCategory: String) {
        _uiState.update { it.copy(selectedSubCategory = subCategory, isLoading = true) }
        loadFoodsAndNavigate(subCategory)
    }

    /**
     * "Tümünü Gör" - alt kategori seçmeden tüm kategoriden devam.
     */
    fun selectAllSubCategories() {
        _uiState.update { it.copy(selectedSubCategory = null, isLoading = true) }
        loadFoodsAndNavigate(null)
    }

    /**
     * Alt kategori ekranından geri dön.
     */
    fun goBackToContext() {
        _uiState.update { it.copy(
            stage = AppStage.WELCOME,
            selectedMood = null,
            selectedSubCategory = null
        ) }
    }

    fun openChat() {
        _uiState.update { it.copy(stage = AppStage.CHAT) }
    }

    fun closeChat() {
        _uiState.update { it.copy(stage = AppStage.WELCOME) }
    }

    fun openCustomFoodCreator() {
        _uiState.update { it.copy(stage = AppStage.CUSTOM_FOOD) }
    }

    fun showLastGeneratedRecipe() {
        val lastRecipe = _uiState.value.lastGeneratedRecipe ?: return
        _uiState.update { it.copy(
            showFoodDetail = true,
            detailRecommendation = lastRecipe,
            detailFood = null
        ) }
    }

    fun generateCustomMenus(request: com.example.gastromatch.presentation.screens.CustomFoodRequest) {
        _uiState.update { it.copy(
            customFoodRequest = request,
            isGeneratingMenus = true
        ) }
        
        viewModelScope.launch {
            try {
                val state = _uiState.value
                val menus = geminiService.generateCustomMenuSuggestions(
                    mainCategory = request.mainCategory,
                    subCategory = request.subCategory,
                    servings = request.servings,
                    dietType = request.dietType,
                    prepTime = request.prepTime,
                    city = state.detectedCity,
                    weather = state.weatherHint
                )
                
                if (menus != null && menus.isNotEmpty()) {
                    _uiState.update { it.copy(
                        menuSuggestions = menus,
                        isGeneratingMenus = false,
                        stage = AppStage.MENU_SELECTION
                    ) }
                } else {
                    _uiState.update { it.copy(
                        isGeneratingMenus = false,
                        errorMessage = "Menü önerileri oluşturulamadı",
                        showError = true
                    ) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isGeneratingMenus = false,
                    errorMessage = "Bir hata oluştu: ${e.message}",
                    showError = true
                ) }
            }
        }
    }

    fun selectCustomMenu(menuName: String) {
        val request = _uiState.value.customFoodRequest ?: return
        
        _uiState.update { it.copy(
            isLoading = true,
            stage = AppStage.MENU_SELECTION
        ) }
        
        viewModelScope.launch {
            try {
                val state = _uiState.value
                val recipe = geminiService.generateDetailedRecipe(
                    menuName = menuName,
                    mainCategory = request.mainCategory,
                    subCategory = request.subCategory,
                    servings = request.servings,
                    dietType = request.dietType,
                    prepTime = request.prepTime,
                    city = state.detectedCity,
                    weather = state.weatherHint
                )
                
                if (recipe != null) {
                    _uiState.update { it.copy(
                        showFoodDetail = true,
                        detailRecommendation = recipe,
                        detailFood = null,
                        lastGeneratedRecipe = recipe,
                        isLoading = false
                    ) }
                    
                    // Custom tarifi kaydet
                    preferencesManager.saveLastGeneratedRecipe(recipe)
                } else {
                    _uiState.update { it.copy(
                        isLoading = false,
                        errorMessage = "Tarif oluşturulamadı",
                        showError = true
                    ) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = "Bir hata oluştu: ${e.message}",
                    showError = true
                ) }
            }
        }
    }

    fun sendChatMessage(message: String) {
        if (message == "__WELCOME__") {
            val welcomeMsg = com.example.gastromatch.presentation.screens.ChatMessage(
                "Merhaba! 👋 Ben GastroMatch AI asistanıyım. Size yemek önerileri ve tarifler konusunda yardımcı olabilirim. Ne yapmak istersiniz?",
                false,
                getCurrentTime()
            )
            _uiState.update { it.copy(chatMessages = it.chatMessages + welcomeMsg) }
            return
        }
        
        val userMessage = com.example.gastromatch.presentation.screens.ChatMessage(message, true, getCurrentTime())
        _uiState.update { it.copy(
            chatMessages = it.chatMessages + userMessage,
            isChatLoading = true
        ) }
        
        viewModelScope.launch {
            try {
                // Sohbet geçmişini hazırla (son 10 mesaj)
                val history = _uiState.value.chatMessages
                    .takeLast(10)
                    .map { it.text to it.isUser }
                
                val response = geminiService.chatWithAI(
                    message, 
                    history,
                    _uiState.value.detectedCity, 
                    _uiState.value.weatherHint
                )
                val aiMessage = com.example.gastromatch.presentation.screens.ChatMessage(response, false, getCurrentTime())
                _uiState.update { it.copy(
                    chatMessages = it.chatMessages + aiMessage,
                    isChatLoading = false
                ) }
            } catch (e: Exception) {
                val errorMsg = com.example.gastromatch.presentation.screens.ChatMessage(
                    "Üzgünüm, şu anda yanıt veremiyorum.", false, getCurrentTime()
                )
                _uiState.update { it.copy(
                    chatMessages = it.chatMessages + errorMsg,
                    isChatLoading = false
                ) }
            }
        }
    }
    
    private fun getCurrentTime(): String {
        val calendar = Calendar.getInstance()
        return String.format("%02d:%02d", calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))
    }

    private fun loadFoodsAndNavigate(subCategory: String?) {
        val mood = _uiState.value.selectedMood ?: return
        viewModelScope.launch {
            try {
                val state = _uiState.value
                val foods = getRecommendedFoods(
                    mood = mood,
                    subCategory = subCategory,
                    hour = state.currentHour,
                    weather = state.weatherHint
                )
                
                // Tutorial aktifse swipe state'ini sıfırla
                val shouldShowTutorial = state.showSwipeTutorial
                
                _uiState.update { it.copy(
                    currentFoods = foods,
                    currentCardIndex = 0,
                    likedFoods = emptyList(),
                    isLoading = false,
                    stage = if (foods.isNotEmpty()) AppStage.SWIPE else AppStage.SUBCATEGORY,
                    backgroundColor = if (foods.isNotEmpty()) Color(foods[0].backgroundColor)
                    else GastroDark,
                    tutorialSwipedRight = if (shouldShowTutorial) false else it.tutorialSwipedRight,
                    tutorialSwipedLeft = if (shouldShowTutorial) false else it.tutorialSwipedLeft
                ) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = "Yemekler yüklenirken hata oluştu",
                    showError = true
                )}
            }
        }
    }

    fun getCurrentFood(): Yemek? {
        val state = _uiState.value
        return state.currentFoods.getOrNull(state.currentCardIndex)
    }

    fun swipeRight() {
        val state = _uiState.value
        
        // Tutorial tracking
        if (state.showSwipeTutorial && !state.tutorialSwipedRight) {
            _uiState.update { it.copy(tutorialSwipedRight = true) }
            checkTutorialComplete()
            return // Tutorial sırasında kart ilerletme
        }
        
        val currentFood = getCurrentFood() ?: return
        _uiState.update { it.copy(likedFoods = it.likedFoods + currentFood) }
        advanceCard()
    }

    fun swipeLeft() {
        val state = _uiState.value
        
        // Tutorial tracking
        if (state.showSwipeTutorial && !state.tutorialSwipedLeft) {
            _uiState.update { it.copy(tutorialSwipedLeft = true) }
            checkTutorialComplete()
            return // Tutorial sırasında kart ilerletme
        }
        
        advanceCard()
    }
    
    private fun checkTutorialComplete() {
        val state = _uiState.value
        if (state.tutorialSwipedRight && state.tutorialSwipedLeft) {
            preferencesManager.saveTutorialCompleted()
            
            // Tutorial bitince ilk karttan başlat
            val firstFood = state.currentFoods.getOrNull(0)
            _uiState.update { it.copy(
                showSwipeTutorial = false,
                currentCardIndex = 0,
                likedFoods = emptyList(),
                backgroundColor = if (firstFood != null) Color(firstFood.backgroundColor) else it.backgroundColor
            ) }
        }
    }

    private fun advanceCard() {
        val state = _uiState.value
        val nextIndex = state.currentCardIndex + 1

        if (nextIndex >= state.currentFoods.size) {
            if (state.likedFoods.size >= 2) {
                startTournament(state.likedFoods.toList())
            } else if (state.likedFoods.size == 1) {
                _uiState.update { it.copy(
                    stage = AppStage.RESULT,
                    champion = state.likedFoods[0]
                ) }
            } else {
                _uiState.update { it.copy(stage = AppStage.WELCOME, selectedMood = null) }
            }
        } else {
            val nextFood = state.currentFoods[nextIndex]
            _uiState.update { it.copy(
                currentCardIndex = nextIndex,
                backgroundColor = Color(nextFood.backgroundColor)
            ) }
        }
    }

    private fun startTournament(foods: List<Yemek>) {
        val tournamentState = calculateTournament.createBracket(foods)
        _uiState.update { it.copy(
            stage = AppStage.TOURNAMENT,
            tournamentState = tournamentState
        ) }
    }

    fun selectTournamentWinner(winner: Yemek) {
        val currentState = _uiState.value.tournamentState ?: return
        val nextState = calculateTournament.selectWinner(currentState, winner)

        if (nextState.champion != null) {
            _uiState.update { it.copy(
                stage = AppStage.RESULT,
                champion = nextState.champion
            ) }
        } else {
            _uiState.update { it.copy(tournamentState = nextState) }
        }
    }

    fun resetAll() {
        _uiState.update {
            GastroUiState(
                stage = AppStage.WELCOME,
                detectedCity = it.detectedCity,
                currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
                currentMinute = Calendar.getInstance().get(Calendar.MINUTE),
                weatherHint = it.weatherHint,
                dailyRecommendation = it.dailyRecommendation,
                chatMessages = it.chatMessages
            )
        }
    }

    companion object {
        fun provideFactory(container: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GastroViewModel(
                        container.getRecommendedFoodsUseCase,
                        container.calculateTournamentWinnerUseCase,
                        container.geminiService,
                        container.weatherService,
                        container.preferencesManager
                    ) as T
                }
            }
        }
    }
}
