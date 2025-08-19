# My Word of the Day - Aplicación Android

## Descripción
My Word of the Day es una aplicación Android que te permite aprender una nueva palabra en inglés cada día. La aplicación utiliza APIs externas para obtener palabras del día y definiciones detalladas.

## Características Principales

### 🎯 Funcionalidades
- **Palabra del Día**: Obtiene automáticamente una nueva palabra cada día
- **Definiciones Detalladas**: Incluye definiciones, ejemplos y pronunciación
- **Sistema de Favoritos**: Marca y guarda tus palabras favoritas
- **Perfil de Usuario**: Mantén un registro de tu progreso
- **Interfaz Moderna**: Diseño Material 3 con Jetpack Compose

### 🔧 Mejoras Implementadas

#### 1. Sistema de APIs de Respaldo
- **API Principal**: `wordoftheday.freeapi.me`
- **API de Respaldo**: `api.quotable.io` (cuando la principal falla)
- **API Local**: Palabras estáticas predefinidas como último recurso

#### 2. Manejo Robusto de Errores
- Verificación de conectividad a internet
- Manejo específico de errores HTTP (404, 500, timeout)
- Mensajes de error informativos para el usuario
- Botón de reintento en caso de fallo

#### 3. Logging y Debugging
- Logs detallados en todas las operaciones de red
- Información de depuración para desarrolladores
- Seguimiento del flujo de datos desde la API hasta la UI

#### 4. Configuración Centralizada
- Constantes para URLs de APIs
- Timeouts configurables
- Mensajes de error estandarizados

## Instalación y Uso

### Requisitos Previos
- Android Studio Arctic Fox o superior
- Android SDK 23+
- Kotlin 1.7.0+

### Pasos de Instalación
1. Clona el repositorio
2. Abre el proyecto en Android Studio
3. Sincroniza las dependencias de Gradle
4. Ejecuta la aplicación en un dispositivo o emulador

### Compilación
```bash
./gradlew assembleDebug
```

## Estructura del Proyecto

```
app/src/main/java/com/example/mywordoftheday/
├── activities/           # Actividades de la aplicación
├── data/                # Capa de datos y modelos
│   ├── ApiModels.kt     # Modelos de respuesta de APIs
│   ├── ApiService.kt    # Interfaces de servicios de API
│   ├── Word.kt          # Modelo de palabra
│   ├── WordRepository.kt # Repositorio de datos
│   └── WordViewModel.kt # ViewModel principal
├── ui/theme/            # Temas y estilos
├── utils/               # Utilidades y constantes
└── MainActivity.kt      # Actividad principal
```

## APIs Utilizadas

### 1. Word of the Day API
- **URL**: `https://wordoftheday.freeapi.me`
- **Endpoint**: `/`
- **Propósito**: Obtener la palabra del día

### 2. Dictionary API
- **URL**: `https://api.dictionaryapi.dev`
- **Endpoint**: `/api/v2/entries/en/{word}`
- **Propósito**: Obtener definiciones detalladas

### 3. API de Respaldo
- **URL**: `https://api.quotable.io`
- **Endpoint**: `/api/v1/words/random`
- **Propósito**: Palabras alternativas cuando la API principal falla

## Solución de Problemas

### La App No Muestra Palabras del Día

#### Síntomas
- Pantalla de carga infinita
- Mensaje de error "Error al cargar la palabra"
- App se queda en estado de carga

#### Soluciones

1. **Verificar Conexión a Internet**
   - Asegúrate de tener conexión a internet estable
   - La app requiere conexión para funcionar

2. **Reintentar Carga**
   - Usa el botón "Reintentar" en la pantalla de error
   - La app intentará automáticamente con APIs alternativas

3. **Reiniciar la Aplicación**
   - Cierra completamente la app
   - Vuelve a abrirla

4. **Verificar Logs (Para Desarrolladores)**
   - Usa Android Studio para ver logs detallados
   - Busca tags: `WordRepository`, `WordViewModel`

### Errores Comunes

#### "API no disponible o endpoint no encontrado"
- La API principal está caída
- La app usará automáticamente la API de respaldo

#### "No hay conexión a internet"
- Verifica tu conexión WiFi o datos móviles
- La app no puede funcionar sin internet

#### "Tiempo de espera agotado"
- La conexión es lenta
- Intenta nuevamente o cambia de red

## Características Técnicas

### Arquitectura
- **MVVM**: Model-View-ViewModel
- **Repository Pattern**: Para acceso a datos
- **Coroutines**: Para operaciones asíncronas
- **StateFlow**: Para manejo de estado reactivo

### Dependencias Principales
- **Jetpack Compose**: UI moderna y declarativa
- **Retrofit**: Cliente HTTP para APIs
- **OkHttp**: Cliente HTTP con logging
- **Gson**: Serialización JSON
- **Coroutines**: Programación asíncrona

### Configuración de Red
- Timeout de conexión: 30 segundos
- Timeout de lectura: 30 segundos
- Timeout de escritura: 30 segundos
- Logging detallado de todas las operaciones HTTP

## Contribución

### Reportar Problemas
1. Verifica que el problema no esté en la lista de problemas conocidos
2. Proporciona información detallada sobre el error
3. Incluye logs si es posible
4. Especifica tu dispositivo y versión de Android

### Mejoras Sugeridas
- Implementar caché local de palabras
- Agregar notificaciones diarias
- Sincronización con servicios en la nube
- Modo offline con palabras predefinidas

## Licencia
Este proyecto está bajo la Licencia MIT. Ver el archivo LICENSE para más detalles.

## Contacto
Para soporte técnico o preguntas, contacta al equipo de desarrollo.

---

**Nota**: Esta aplicación requiere conexión a internet para funcionar correctamente. En caso de problemas con las APIs externas, la aplicación utilizará automáticamente fuentes de respaldo para garantizar una experiencia de usuario consistente. 