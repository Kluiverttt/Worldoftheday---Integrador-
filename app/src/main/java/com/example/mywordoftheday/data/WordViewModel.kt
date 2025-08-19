package com.example.mywordoftheday.data

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.mywordoftheday.utils.Constants

sealed class WordUiState {
    object Loading : WordUiState()
    data class Success(val word: Word) : WordUiState()
    data class Error(val message: String) : WordUiState()
}

sealed class WordDetailUiState {
    object Loading : WordDetailUiState()
    data class Success(val word: Word) : WordDetailUiState()
    data class Error(val message: String) : WordDetailUiState()
}

class WordViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WordRepository(application)
    
    companion object {
        private const val TAG = Constants.TAG_VIEWMODEL
    }
    
    private val _wordOfTheDayState = MutableStateFlow<WordUiState>(WordUiState.Loading)
    val wordOfTheDayState: StateFlow<WordUiState> = _wordOfTheDayState.asStateFlow()
    
    private val _wordDetailState = MutableStateFlow<WordDetailUiState>(WordDetailUiState.Loading)
    val wordDetailState: StateFlow<WordDetailUiState> = _wordDetailState.asStateFlow()
    
    private var currentWord: Word? = null
    private var learnedWords = mutableSetOf<String>()

    init {
        Log.d(TAG, "WordViewModel inicializado")
        loadWordOfTheDay()
    }

    fun loadWordOfTheDay() {
        Log.d(TAG, "Cargando palabra del día...")
        viewModelScope.launch {
            _wordOfTheDayState.value = WordUiState.Loading
            
            try {
                repository.getWordOfTheDay()
                    .onSuccess { word ->
                        Log.d(TAG, "Respuesta exitosa del repositorio: $word")
                        currentWord = word
                        _wordOfTheDayState.value = WordUiState.Success(word)
                        Log.d(TAG, "Palabra del día cargada exitosamente: ${word.word}")
                    }
                    .onFailure { exception ->
                        Log.e(TAG, "Error al cargar palabra del día", exception)
                        val errorMessage = exception.message ?: "Error al cargar la palabra del día"
                        _wordOfTheDayState.value = WordUiState.Error(errorMessage)
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Excepción inesperada al cargar palabra del día", e)
                _wordOfTheDayState.value = WordUiState.Error(
                    "Error inesperado: ${e.message}"
                )
            }
        }
    }

    fun loadWordDetails(word: String) {
        Log.d(TAG, "Cargando detalles para: $word")
        viewModelScope.launch {
            _wordDetailState.value = WordDetailUiState.Loading
            
            try {
                repository.getWordDefinition(word)
                    .onSuccess { dictionaryResponses ->
                        Log.d(TAG, "Detalles cargados exitosamente para: $word")
                        val enrichedWord = repository.enrichWordWithDictionaryData(
                            currentWord ?: Word(
                                id = word,
                                word = word,
                                pronunciation = "",
                                definition = "",
                                example = "",
                                partOfSpeech = "",
                                translationEs = "",
                                audioUrl = "",
                                isFavorite = false,
                                isLearned = false
                            ),
                            dictionaryResponses
                        )
                        
                        currentWord = enrichedWord
                        _wordDetailState.value = WordDetailUiState.Success(enrichedWord)
                    }
                    .onFailure { exception ->
                        Log.e(TAG, "Error al cargar detalles para: $word", exception)
                        _wordDetailState.value = WordDetailUiState.Error(
                            exception.message ?: "Error al cargar los detalles de la palabra"
                        )
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Excepción inesperada al cargar detalles", e)
                _wordDetailState.value = WordDetailUiState.Error(
                    "Error inesperado: ${e.message}"
                )
            }
        }
    }

    fun markWordAsLearned(word: String) {
        learnedWords.add(word)
        Log.d(TAG, "Palabra marcada como aprendida: $word")
    }

    fun isWordLearned(word: String): Boolean {
        return learnedWords.contains(word)
    }

    fun refreshWordOfTheDay() {
        Log.d(TAG, "Refrescando palabra del día...")
        loadWordOfTheDay()
    }

    fun getCurrentWord(): Word? = currentWord
} 