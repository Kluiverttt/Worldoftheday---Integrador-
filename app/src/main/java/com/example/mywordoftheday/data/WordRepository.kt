package com.example.mywordoftheday.data

import android.content.Context
import android.util.Log
import com.example.mywordoftheday.utils.Constants
import com.example.mywordoftheday.utils.NetworkUtils
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class WordRepository(private val context: Context) {
    private val dictionaryApiService: DictionaryApiService

    companion object {
        private const val TAG = Constants.TAG_REPOSITORY
        
        // Lista de palabras comunes para generar aleatoriamente
        private val commonWords = listOf(
            "hello", "world", "beautiful", "courage", "wisdom", "freedom", 
            "happiness", "love", "hope", "dream", "success", "peace", 
            "joy", "faith", "grace", "truth", "light", "serendipity", 
            "ephemeral", "mellifluous", "ubiquitous", "resilient", "serenity",
            "adventure", "creativity", "knowledge", "strength", "kindness",
            "generosity", "patience", "humility", "gratitude", "compassion"
        )
    }

    init {
        // Configurar OkHttp con logging
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(Constants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(Constants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

        // Configurar Retrofit para Dictionary API
        val dictionaryRetrofit = Retrofit.Builder()
            .baseUrl(Constants.DICTIONARY_API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        dictionaryApiService = dictionaryRetrofit.create(DictionaryApiService::class.java)
        
        Log.d(TAG, "WordRepository inicializado")
    }

    // Función para obtener una palabra aleatoria del día
    suspend fun getWordOfTheDay(): Result<Word> {
        return try {
            Log.d(TAG, "Obteniendo palabra del día...")
            
            if (!NetworkUtils.isNetworkAvailable(context)) {
                Log.e(TAG, "No hay conexión a internet")
                return Result.failure(Exception(Constants.ERROR_NO_INTERNET))
            }
            
            // Seleccionar una palabra aleatoria de la lista
            val randomWord = commonWords.random()
            Log.d(TAG, "Palabra seleccionada: $randomWord")
            
            // Obtener los detalles de la palabra
            val dictionaryResponses = dictionaryApiService.getWordDefinition(randomWord)
            
            if (dictionaryResponses.isNotEmpty()) {
                val response = dictionaryResponses[0]
                val word = convertToWord(response)
                Log.d(TAG, "Palabra del día obtenida exitosamente: ${word.word}")
                Result.success(word)
            } else {
                Log.e(TAG, "No se encontraron definiciones para: $randomWord")
                Result.failure(Exception("No se encontraron definiciones para la palabra"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener palabra del día", e)
            val errorMessage = when {
                e is HttpException -> {
                    when (e.code()) {
                        404 -> "Palabra no encontrada en el diccionario"
                        429 -> "Demasiadas solicitudes. Inténtalo de nuevo más tarde."
                        in 500..599 -> Constants.ERROR_SERVER_ERROR
                        else -> "Error HTTP ${e.code()}"
                    }
                }
                e.message?.contains("timeout") == true -> Constants.ERROR_TIMEOUT
                e.message?.contains("Unable to resolve host") == true -> Constants.ERROR_HOST_UNRESOLVED
                else -> NetworkUtils.getErrorMessage(e)
            }
            Result.failure(Exception(errorMessage))
        }
    }

    // Función para obtener definición de una palabra específica
    suspend fun getWordDefinition(word: String): Result<List<DictionaryResponse>> {
        return try {
            Log.d(TAG, "Intentando obtener definición para: $word")
            if (!NetworkUtils.isNetworkAvailable(context)) {
                Log.e(TAG, "No hay conexión a internet")
                return Result.failure(Exception(Constants.ERROR_NO_INTERNET))
            }
            val response = dictionaryApiService.getWordDefinition(word.lowercase().trim())
            Log.d(TAG, "Respuesta exitosa del diccionario: ${response.size} definiciones")
            Result.success(response)
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener definición para: $word", e)
            val errorMessage = when {
                e is HttpException -> {
                    when (e.code()) {
                        404 -> "Palabra no encontrada en el diccionario"
                        429 -> "Demasiadas solicitudes. Inténtalo de nuevo más tarde."
                        in 500..599 -> Constants.ERROR_SERVER_ERROR
                        else -> "Error HTTP ${e.code()}"
                    }
                }
                e.message?.contains("timeout") == true -> Constants.ERROR_TIMEOUT
                e.message?.contains("Unable to resolve host") == true -> Constants.ERROR_HOST_UNRESOLVED
                else -> NetworkUtils.getErrorMessage(e)
            }
            Result.failure(Exception(errorMessage))
        }
    }

    // Función para convertir DictionaryResponse a Word
    fun convertToWord(response: DictionaryResponse): Word {
        val firstMeaning = response.meanings?.firstOrNull()
        val firstDefinition = firstMeaning?.definitions?.firstOrNull()
        
        val pronunciation = response.phonetics?.firstOrNull()?.text ?: ""
        val definition = firstDefinition?.definition ?: "Definición no disponible"
        val example = firstDefinition?.example ?: ""
        val partOfSpeech = firstMeaning?.partOfSpeech ?: ""
        val translationEs = getSpanishTranslationForWord(response.word)
        
        // Buscar la primera URL de audio disponible
        val audioUrl = response.phonetics?.firstOrNull { it.audio?.isNotEmpty() == true }?.audio ?: ""
        
        return Word(
            id = response.word,
            word = response.word,
            pronunciation = pronunciation,
            definition = definition,
            example = example,
            partOfSpeech = partOfSpeech,
            translationEs = translationEs,
            audioUrl = audioUrl,
            isFavorite = false,
            isLearned = false
        )
    }

    // Función para enriquecer un Word con datos del diccionario
    fun enrichWordWithDictionaryData(word: Word, dictionaryResponses: List<DictionaryResponse>): Word {
        Log.d(TAG, "Enriqueciendo palabra con datos del diccionario: ${word.word}")
        if (dictionaryResponses.isNotEmpty()) {
            val firstResponse = dictionaryResponses[0]
            return convertToWord(firstResponse)
        }
        return word
    }

    // Traducción básica al español para palabras comunes
    private fun getSpanishTranslationForWord(word: String): String {
        val translations = mapOf(
            "hello" to "hola",
            "world" to "mundo",
            "beautiful" to "hermoso/hermosa",
            "courage" to "valentía",
            "wisdom" to "sabiduría",
            "freedom" to "libertad",
            "happiness" to "felicidad",
            "love" to "amor",
            "hope" to "esperanza",
            "dream" to "sueño",
            "success" to "éxito",
            "peace" to "paz",
            "joy" to "alegría",
            "faith" to "fe",
            "grace" to "gracia",
            "truth" to "verdad",
            "light" to "luz",
            "serendipity" to "serendipia",
            "ephemeral" to "efímero/efímera",
            "mellifluous" to "melifluo/meliflua",
            "ubiquitous" to "ubicuo/ubicua",
            "resilient" to "resiliente",
            "serenity" to "serenidad",
            "adventure" to "aventura",
            "creativity" to "creatividad",
            "knowledge" to "conocimiento",
            "strength" to "fuerza",
            "kindness" to "amabilidad",
            "generosity" to "generosidad",
            "patience" to "paciencia",
            "humility" to "humildad",
            "gratitude" to "gratitud",
            "compassion" to "compasión"
        )
        return translations[word.lowercase()] ?: "Traducción no disponible"
    }
} 