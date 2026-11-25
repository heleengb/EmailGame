<p align="center"><img src="branding/logo.svg" width="128" alt="Logo de Nexo"></p>

# Nexo

## Autores

- Cristian Tomás Vega Appelqvist
- Helen González Báez

## Introducción

**Nexo** es una aplicación móvil para Android, desarrollada en Kotlin, que combina una red social con minijuegos. *Pequeños juegos. Grandes piques.*

El usuario juega a distintos minijuegos y obtiene una puntuación en cada partida. Después compara sus resultados con los de sus amigos en un ranking por día, mes o de siempre.

### Minijuegos

- **EmailG@me**: crear un email que cumpla reglas cada vez más difíciles (adivinar un país, un acertijo, la palabra del día…). Cada día salen 10 retos al azar, distintos para cada jugador (para que no se copien), repartidos como una baraja para que se repitan lo menos posible (`model/emailgame/DailyChallenges.kt`). Cada reto tiene 100 s desde que aparece y, al conseguirlo, da 1 punto por cada segundo que sobraba. Si se acaba el tiempo hay que cumplirlo igual, pero ese reto da 0 puntos (`model/emailgame/Scoring.kt`).
- **Trivial**: preguntas sobre el correo electrónico.
- **Buscaminas**: tablero de 8×10 con 12 minas. El primer toque nunca es mina. Mantener pulsado (o el modo Bandera) marca una mina. Puntos: 5 por casilla descubierta y, si ganas, 500 más 2 por cada segundo por debajo de 300.
- **Snake**: se controla deslizando el dedo por el tablero o con las flechas. Cada comida da 10 puntos y la serpiente va cada vez más rápido.

### Pantallas

- **Acceso**: inicio de sesión y registro.
- **Jugar**: el minijuego seleccionado, la racha de días seguidos jugando y el reto del día.
- **Modo Arcade**: catálogo de minijuegos con filtros por categoría; al tocar uno se selecciona (y se recuerda al cerrar la app).
- **Amigos**: ranking con tus amigos o global, y el panel *Gestionar amigos* (añadir por ID, solicitudes).
- **Ajustes**: nombre de usuario, idioma, sonidos, invitar amigos, feedback, términos y cerrar sesión.

> El proyecto, la carpeta y el paquete de Android se siguen llamando `EmailGame` / `com.ulpgc.EmailGame` porque así se creó (cambiar el paquete obligaría a registrar la app de nuevo en Firebase). El nombre que ve el usuario es **Nexo** (`app_name` en `res/values/strings.xml`).

## Arquitectura

La app sigue la arquitectura **MVVM (Model, View, ViewModel)**. Todo el código está en un único módulo (`app`), organizado en una carpeta por capa.

### Stack tecnológico

| Elemento | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Estado | `ViewModel` + `StateFlow` |
| Navegación | Navigation Compose |
| Idiomas | Recursos de Android (`strings.xml`) + AndroidX AppCompat (`AppCompatDelegate`) |
| Preferencias del móvil | Jetpack DataStore (Preferences) |
| Backend | Firebase (Authentication + Cloud Firestore) |
| Build | Gradle (Kotlin DSL) + *version catalog* (`gradle/libs.versions.toml`) |
| SDK | `minSdk 26`, `targetSdk 37` |

### Versiones

Todas las versiones están centralizadas en `gradle/libs.versions.toml` (y la de Gradle en `gradle/wrapper/gradle-wrapper.properties`).

| Componente | Versión |
|---|---|
| Gradle | 9.9.2 |
| Android Gradle Plugin | 9.5.1 |
| Kotlin | 2.4.21 |
| Android SDK | `compileSdk 37.1`, `targetSdk 37`, `minSdk 26` (Android 8.0) |
| Jetpack Compose (BOM) | 2026.11.01 (Compose 1.13.0) |
| Navigation Compose | 2.10.2 |
| Lifecycle (ViewModel) | 2.11.1 |
| Activity Compose | 1.13.0 |
| Core KTX | 1.19.1 |
| AppCompat | 1.8.0 |
| DataStore (Preferences) | 1.3.0 |
| Material Icons | 1.7.8 |
| Firebase (BoM) | 35.2.0 |
| Google Services (plugin) | 4.6.0 |
| Coroutines Play Services | 1.11.0 |
| Coil (imágenes de Internet) | 3.3.0 |
| OkHttp (descargar páginas web) | 4.12.0 |
| SonarQube Scanner (Gradle) / Kover (cobertura) | 7.5.0.8588 / 0.9.11 |
| JUnit / AndroidX Test JUnit / Espresso | 4.13.2 / 1.3.0 / 3.7.0 |

> Compose 1.13 requiere compilar contra el **Android SDK 37.1**: hay que tenerlo instalado (*Android Studio → SDK Manager → Android SDK Platform 37.1*).

### Calidad del código (CI y SonarQube)

En cada *push*, **GitHub Actions** (`.github/workflows/android.yml`, pestaña *Actions* del repositorio) ejecuta los tests unitarios, lint, la compilación *debug* (y *release* en las *pull requests* y en `master`) y el análisis de **SonarQube Cloud**.

- **SonarQube Cloud** (sonarcloud.io) muestra bugs probables, *code smells*, problemas de seguridad, código duplicado y cobertura de tests, con notas de la A a la E. La configuración está en `build.gradle.kts` (bloque `sonar { }`).
- **Cobertura:** la mide **Kover** (`./gradlew koverXmlReportDebug`, informe en `app/build/reports/kover/`).
- El token de Sonar se guarda como secreto `SONAR_TOKEN` en GitHub (*Settings → Secrets and variables → Actions*). Sin él, el paso de Sonar se salta.
- En Android Studio, el plugin **SonarQube for IDE** muestra los mismos problemas mientras se escribe (se puede conectar al proyecto de SonarQube Cloud para usar sus mismas reglas).

### Estructura

```
app/src/main/java/com/ulpgc/EmailGame/
├── MainActivity.kt            → Punto de entrada: aplica el tema y carga la navegación
│
├── model/                     → M: datos y lógica de negocio
│   ├── User.kt
│   ├── Streak.kt                → Racha de días seguidos jugando
│   ├── DailyChallenge.kt        → Reto del día
│   ├── GameStats.kt             → Mejores partidas de un jugador en un juego (hoy, mes, siempre)
│   ├── AudioSettings.kt         → Volumen de música y efectos (0–10)
│   ├── repository/              → Acceso a datos: Firebase (Auth, usuarios, puntuaciones, ranking),
│   │                              preferencias del móvil (DataStore) e idioma
│   ├── audio/                   → Reproductor de la música de fondo
│   ├── emailgame/               → Reglas de EmailG@me
│   ├── minesweeper/             → Tablero y puntos del Buscaminas
│   ├── snake/                   → Serpiente y puntos del Snake
│   └── trivia/                  → Preguntas de la trivia
│
├── viewmodel/                 → VM: estado de cada pantalla y reacción a eventos
│   ├── AuthViewModel.kt
│   ├── HomeViewModel.kt
│   ├── GameSelectionViewModel.kt
│   ├── FriendsViewModel.kt
│   ├── ManageFriendsViewModel.kt
│   ├── SettingsViewModel.kt
│   ├── EmailGameViewModel.kt
│   ├── AudioViewModel.kt         (música de fondo y volumen de efectos)
│   ├── GameResultViewModel.kt    (al terminar una partida: ranking del juego y racha)
│   ├── TriviaViewModel.kt
│   ├── MinesweeperViewModel.kt  (tablero y reloj del Buscaminas)
│   └── SnakeViewModel.kt        (mueve la serpiente cada vez más rápido)
│
└── view/                      → V: pantallas (Composables). Solo pintan
    ├── navigation/              → Rutas (Routes.kt) y mapa de navegación (AppNavHost.kt)
    ├── theme/                   → Colores, tipografía y tema
    ├── components/              → Piezas genéricas que usa cualquier pantalla (botón con degradado,
    │                              pie de pestañas, selector, panel inferior...)
    ├── auth/                    → Inicio de sesión y registro
    ├── home/                    → Pestaña "Jugar"
    ├── arcade/                  → Catálogo "Modo Arcade" (elegir minijuego)
    ├── friends/                 → Pestaña "Amigos" (ranking) y panel "Gestionar amigos"
    ├── settings/                → Pestaña "Ajustes" y sus ventanas (sonidos, idioma...)
    └── minigames/               → Contrato MiniGame, registro y un paquete por minijuego (emailgame/, trivia/, minesweeper/, snake/)
```

### Responsabilidad de cada capa

| Capa | Qué hace | Equivalente en Spring + Angular |
|---|---|---|
| **Model** | Clases de datos, reglas de negocio y repositorios que leen y escriben en Firebase | Entity, DTO, Repository y Service |
| **ViewModel** | Guarda el estado de la pantalla (`UiState`), recibe eventos de la View y llama al Model | `component.ts` |
| **View** | Pinta el estado y avisa al ViewModel de lo que hace el usuario. No tiene lógica | `component.html` |

El flujo es unidireccional: la View envía eventos al ViewModel, el ViewModel actualiza su `StateFlow` y la View se vuelve a pintar automáticamente.

```
View ──evento──▶ ViewModel ──llamada──▶ Model (Repository) ──▶ Firebase
  ▲                  │
  └──── UiState ─────┘
```

### Navegación

Todas las rutas están en `view/navigation/Routes.kt`, y `view/navigation/AppNavHost.kt` indica qué pantalla corresponde a cada una (como `app.routes.ts` en Angular). Sin sesión iniciada, la app muestra `AUTH`; con sesión, `HOME`. Al iniciar o cerrar sesión cambia de pantalla automáticamente.

Para añadir una pantalla: se declara su ruta en `Routes.kt` y su `composable(...)` en `AppNavHost.kt`.

### Idiomas

La app está en **inglés** (por defecto) y **español**. No hace falta una librería tipo i18n: Android ya trae su propio sistema de traducciones.

```
app/src/main/res/
├── values/strings.xml       → inglés (por defecto: se usa si el móvil está en un idioma que no tenemos)
├── values-es/strings.xml    → español
└── xml/locales_config.xml   → idiomas disponibles (los muestra Android 13+ en sus ajustes)
```

- **Al abrir la app por primera vez:** Android elige automáticamente según la lista de idiomas del móvil. Si el español está antes que cualquier otro idioma disponible, la app sale en español; si no, en inglés (p. ej. un móvil en francés la ve en inglés).
- **Por qué el inglés va en `values/`:** Android trata `values/` como "textos para cuando no encaje ningún idioma", no como un idioma concreto. Si el español estuviera ahí, un móvil configurado como *1. Español, 2. Inglés* mostraría la app en inglés, porque solo `values-en/` tendría un idioma que coincide.
- **Cambiarlo desde la app:** en *Ajustes → Idioma*. Usa la librería **AndroidX AppCompat** (`androidx.appcompat:appcompat`), con `AppCompatDelegate.setApplicationLocales()`, que guarda la elección y funciona en todas las versiones de Android. Por eso `MainActivity` hereda de `AppCompatActivity`.
- **En el código:** ningún texto se escribe directamente. Las Views usan `stringResource(R.string.clave)` y los ViewModels devuelven un `UiText` (la clave del texto), que la View traduce con `asString()`.

Para **añadir un idioma** (por ejemplo, francés): crear `values-fr/strings.xml` con las mismas claves, añadir `<locale android:name="fr" />` a `locales_config.xml` y añadir la opción en `AppLanguage` (`model/repository/LanguageRepository.kt`).

### Base de datos (Cloud Firestore)

```
users/{uid}                      → name, email, createdAt, publicId ("EG-XXXXXXXX"),
                                   streakDays, streakLastPlayed                      (racha)
users/{uid}/friends/{friendUid}  → since                              (se escribe en los dos al aceptar)
friendRequests/{fromUid}_{toUid} → from, fromName, fromPublicId,
                                   to, toName, toPublicId, createdAt  (solicitudes de amistad pendientes)
leaderboards/{gameId}/players/{uid} → bestScore, dayKey, dayBest,
                                   monthKey, monthBest, updatedAt      (ranking de cada minijuego)
countryPhotos/{id}               → imageUrl, answers: ["españa", "spain"], is360 (opcional) (reto: adivina el país)
riddles/{id}                     → questionEs, questionEn, answers: ["sombra", "shadow"] (reto: acertijo)
chessPuzzles/{id}                → fen (o imageUrl), side: "white"|"black", answers: ["Qxf7#", "Dxf7#"] (reto: ajedrez)
songLyrics/{id}                  → artist, song, prompt, answer (mín. 5 palabras), language: "es" | "en" (reto: continúa la canción)
series/{id}                      → names: ["The Simpsons", "Los Simpson"], rating: 8.7 (reto: serie con nota ≥ 9 en IMDb)
```

Las **reglas de seguridad** están en `firestore.rules` (raíz del proyecto). Ese archivo es la copia oficial: al cambiarlo, hay que pegarlo también en *Firebase Console → Firestore Database → Reglas* y pulsar *Publicar*.

**Rankings:** cada minijuego tiene el suyo (`leaderboards/{gameId}/players/{uid}`). En cada periodo (día, mes, histórico) cuenta la **mejor partida** de cada jugador, no la suma. La pestaña Amigos muestra el ranking del juego seleccionado en Modo Arcade (`model/repository/LeaderboardRepository.kt`).

**Amigos:** se añaden por ID de jugador y con solicitud. Enviar crea `friendRequests/{yo}_{él}`; al aceptar se escriben los dos `friends` a la vez y se borra la solicitud (`model/repository/FriendRepository.kt`). Las reglas impiden añadirse como amigo sin una solicitud previa.

`countryPhotos`, `riddles`, `chessPuzzles` y `songLyrics` los usa EmailG@me: cada partida coge un documento al azar. `series` se lee entero: para cambiar una nota de IMDb basta con editar su documento (si la colección falla o está vacía, se usa la lista de reserva de `ChallengeData.kt`). En `answers` van todas las respuestas válidas (da igual mayúsculas, tildes o espacios; **en el ajedrez sí importan las mayúsculas**, porque `Bc4` es un alfil y `bc4` un peón). Las reglas de seguridad de Firestore deben permitir **leer** estas colecciones a cualquier usuario con sesión iniciada.

- **Fotos 360º:** pon `is360: true` (tipo *boolean*) en el documento. La foto tiene que ser equirectangular (el doble de ancha que de alta), que es el formato que dan las cámaras 360 y Google Street View.
- **Ajedrez:** la posición se escribe en [FEN](https://es.wikipedia.org/wiki/Notaci%C3%B3n_de_Forsyth-Edwards) y la app dibuja el tablero (no hace falta subir fotos). Si prefieres una foto, deja `fen` vacío y pon `imageUrl`. Pon las respuestas en inglés (`Q`, `R`, `B`, `N`, `K`) y en español (`D`, `T`, `A`, `C`, `R`).
- En `firestore-seed/` hay documentos de ejemplo para copiar en la consola (cada objeto del JSON es un documento; los campos `_comentario` no hace falta copiarlos).
- Para subirlos de golpe (sustituyendo lo que haya): guarda la clave de la cuenta de servicio como `firestore-seed/serviceAccount.json` y ejecuta `npm install` y `node upload.mjs riddles songLyrics` dentro de `firestore-seed/` (sin argumentos sube todas: `riddles`, `songLyrics`, `countryPhotos`, `chessPuzzles` y `series`).

### Preguntas del Trivial

Las preguntas están en **Firestore**, en la colección `triviaQuestions`, para poder cambiarlas desde *Firebase Console* sin sacar una versión nueva de la app. Cada documento es una pregunta:

```
triviaQuestions/{id} → questionEs, questionEn,
                       optionsEs: ["...", "...", "...", "..."],
                       optionsEn: ["...", "...", "...", "..."],   (opcional: si falta, se usan las de español)
                       correct: 2,                                  (la respuesta correcta, empezando en 1)
                       active: true                                 (opcional: false = oculta sin borrarla)
```

- Al empezar una partida, la app descarga las preguntas y elige 10 al azar. Las que estén mal escritas (sin respuesta correcta, con respuestas vacías...) se saltan.
- Si no hay Internet (o tarda más de 5 segundos), se usan las de `model/trivia/TriviaQuestionBank.kt`, que van dentro de la app como **copia de respaldo**.
- Las respuestas se muestran en el orden en que están (no se barajan), así que "Todas las anteriores" puede ir la última.
- **Para subirlas de golpe:** `firestore-seed/triviaQuestions.json` tiene las del banco local. Desde `firestore-seed/`: `npm install` y `node upload.mjs triviaQuestions` (necesita `serviceAccount.json`, ver `upload.mjs`). **Ojo:** sustituye todas las preguntas que haya en la colección.

### Retos de EmailG@me

Están en `model/emailgame/EmailRules.kt`, ordenados de más fácil a más difícil (`ALL_RULES`). Los que necesitan datos de fuera los descarga `model/repository/ChallengeRepository.kt`:

| Reto | De dónde sale el dato |
|---|---|
| Foto de un país (normal o 360º), acertijo, ajedrez, continúa la canción, series de IMDb | Firestore (`countryPhotos`, `riddles`, `chessPuzzles`, `songLyrics`, `series`) |
| Palabra del día de Wordle | `wordle.global/es` o `wordle.global/en`, según el idioma (campo `todays_word` de la página) |
| Palabra del día del diccionario | En español, la RAE (portada de `dle.rae.es`); en inglés, Merriam-Webster (su RSS `merriam-webster.com/wotd/feed/rss2`) |
| Artista con más oyentes / canción más escuchada de Spotify | `kworb.net` (Spotify no tiene API pública sin clave) |
| Duración del vídeo | Página del vídeo en YouTube (`lengthSeconds`) |
| Fase de la luna, números romanos, tabla periódica, captcha, morse, letra griega... | Se calculan en el móvil (`ChallengeData.kt`) |

**Idioma:** los retos se adaptan al idioma de la app al empezar la partida: la palabra del día, el Wordle, las palabras del morse (`MORSE_WORDS` / `MORSE_WORDS_EN`) y la canción (campo `language` de `songLyrics`; si no hay ninguna en ese idioma, sale una de cualquiera). El perro vale con "guau" o "woof", y en el resto de retos (países, acertijos, series, día de la semana, ajedrez) valen las respuestas en los dos idiomas.

Si un dato no se puede conseguir (sin Internet, colección vacía, la web ha cambiado), ese reto se salta y la partida sigue. Los enlaces de YouTube no cuentan para los retos de dígitos y números romanos, pero sí para el de los elementos químicos.

### Música y efectos de sonido

- **Música de fondo** (`model/audio/MusicPlayer.kt` + `viewmodel/AudioViewModel.kt`): suena en bucle una canción en las pestañas (`res/raw/menu_music.m4a`) y otra en cada minijuego que la declare (`musicRes`: `res/raw/email_game_music.m4a` para EmailG@me y `res/raw/trivia_music.mp3` para Trivial, `res/raw/minesweeper_music.mp3` para el Buscaminas y `res/raw/snake_music.mp3` para el Snake). En el login no suena. Se pausa al salir de la app.
- **Efectos** (`view/components/SoundEffects.kt`): `PlaySoundWhenTrue(condition, R.raw.sonido)` suena cuando algo pasa a cumplirse.
- **Volumen**: las barras de *Ajustes → Sonidos* (0–10) se guardan con DataStore y se aplican al momento. `AudioSettings.toPlayerVolume()` convierte ese valor al del reproductor (igual para música y efectos).
- Los nombres de los archivos de `res/raw/` deben ir en minúsculas y sin espacios.

### Añadir un minijuego

1. **Model**: sus datos y reglas en `model/<juego>/`.
2. **ViewModel**: `viewmodel/<Juego>ViewModel.kt`.
3. **View**: su pantalla y un `object` que implemente `MiniGame` en `view/minigames/<juego>/`, con lo que necesita el catálogo de Modo Arcade: `categories` (Clásicos, Ingenio, Partida rápida), `badgeRes` (la etiqueta de su tarjeta) y `CardArt()` (su dibujo). Opcional: `musicRes` para su música.
4. Añadirlo a la lista de `view/minigames/MiniGameRegistry.kt`.

Al terminar, el minijuego llama a `onFinish(score)` y la app guarda la puntuación en Firebase.

### Pendiente

- **Reto del día** dinámico (ahora es fijo).
- Decidir cuántos **puntos** da cada minijuego (ahora son muy pocos para un ranking).
- Decidir si la app funciona **sin conexión** (ahora, guardar sin Internet se queda cargando).
- Antes de publicar: email y web reales de **feedback** y **términos** (ahora son de ejemplo) y no exponer los **emails** de los usuarios a los demás.
