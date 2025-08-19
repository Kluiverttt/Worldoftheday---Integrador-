package com.example.mywordoftheday.utils

object Constants {
    // URLs de las APIs
    const val DICTIONARY_API_BASE_URL = "https://api.dictionaryapi.dev"
    
    // Timeouts de red
    const val CONNECT_TIMEOUT_SECONDS = 30L
    const val READ_TIMEOUT_SECONDS = 30L
    const val WRITE_TIMEOUT_SECONDS = 30L
    
    // Tags para logging
    const val TAG_REPOSITORY = "WordRepository"
    const val TAG_VIEWMODEL = "WordViewModel"
    const val TAG_MAIN_ACTIVITY = "MainActivity"
    
    // Mensajes de error
    const val ERROR_NO_INTERNET = "No hay conexión a internet"
    const val ERROR_API_UNAVAILABLE = "API no disponible o endpoint no encontrado"
    const val ERROR_SERVER_ERROR = "Error interno del servidor"
    const val ERROR_TIMEOUT = "Tiempo de espera agotado"
    const val ERROR_HOST_UNRESOLVED = "No se puede conectar al servidor"
    const val ERROR_ALL_APIS_FAILED = "Error con todas las fuentes de datos"
    
    // Navegación
    const val SPLASH_DELAY = 2000L // 2 segundos
} 