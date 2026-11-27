package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.domain.model.AiItinerary
import com.ceylonexplorer.tourism.domain.model.AiItineraryDay
import com.google.gson.Gson
import com.google.mlkit.genai.prompt.Generation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AiAssistantState {
    data object Idle : AiAssistantState()
    data object Generating : AiAssistantState()
    data class Success(val itinerary: AiItinerary) : AiAssistantState()
    data class Error(val message: String) : AiAssistantState()
}

class AiTravelAssistantViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<AiAssistantState>(AiAssistantState.Idle)
    val uiState: StateFlow<AiAssistantState> = _uiState.asStateFlow()

    private val generativeModel = Generation.getClient()
    private val gson = Gson()

    fun resetState() {
        _uiState.value = AiAssistantState.Idle
    }

    fun generateItinerary(prompt: String) {
        _uiState.value = AiAssistantState.Generating
        viewModelScope.launch {
            try {
                val fullPrompt = """
                    You are a travel assistant specializing in Sri Lanka tourism. 
                    Based on the following request, generate a travel itinerary: "$prompt"
                    
                    Return ONLY a valid JSON object matching exactly this structure (no markdown blocks or other text):
                    {
                      "title": "A catchy title for the whole trip",
                      "summary": "A short summary of the itinerary",
                      "days": [
                        {
                          "dayNumber": 1,
                          "title": "Catchy title for the day",
                          "morningActivity": "Morning description",
                          "afternoonActivity": "Afternoon description",
                          "eveningActivity": "Evening description",
                          "placesToVisit": ["Place 1", "Place 2"]
                        }
                      ],
                      "packingList": ["Item 1", "Item 2"]
                    }
                """.trimIndent()

                val response = generativeModel.generateContent(fullPrompt)
                var responseText = response.candidates.firstOrNull()?.text ?: throw Exception("Empty response from AI.")

                responseText = responseText.replace("```json", "").replace("```", "").trim()

                val aiItinerary = gson.fromJson(responseText, AiItinerary::class.java)
                _uiState.value = AiAssistantState.Success(aiItinerary)
            } catch (e: Exception) {
                _uiState.value = AiAssistantState.Error("Error generating itinerary: ${e.message}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        generativeModel.close()
    }
}
