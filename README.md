<p align="center"><img src="branding/logo.svg" width="128" alt="Logo de Nexo"></p>

# Nexo

## Autores

- Cristian Tomás Vega Appelqvist
- Helen González Báez

## Índice

- [Introducción y objetivos](#introducción-y-objetivos)
- [Capturas de pantalla](#capturas-de-pantalla)
- [Instalar la app (APK)](#instalar-la-app-apk)
- [Abrir, compilar y ejecutar el proyecto](#abrir-compilar-y-ejecutar-el-proyecto)
- [Arquitectura](#arquitectura)
- [Pruebas](#pruebas)
- [Organización del trabajo](#organización-del-trabajo)
- [Uso de IA generativa](#uso-de-ia-generativa)
- [Recursos y licencias](#recursos-y-licencias)
- [Limitaciones y trabajo pendiente](#limitaciones-y-trabajo-pendiente)

## Introducción y objetivos

**Nexo** es una aplicación móvil para Android, desarrollada en Kotlin, que combina una red social con minijuegos. *Pequeños juegos. Grandes piques.*

El usuario juega a distintos minijuegos y obtiene una puntuación en cada partida. Después compara sus resultados con los de sus amigos en un ranking por día, mes o de siempre.

Trabajo final de **Programación de Aplicaciones Móviles Nativas** (ULPGC, curso 2026/2027).

**Objetivos:**

- Crear un sistema de acertijos progresivos que exija ingenio y conocimientos variados.
- Ofrecer varios minijuegos dentro de una estructura que permita añadir más.
- Permitir la competición mediante amistades y clasificaciones.
- Fomentar la rejugabilidad con retos diarios, récords y rachas.
- Separar la lógica de la interfaz con una arquitectura clara.

### Funcionalidades

- Registro, inicio y cierre de sesión y recuperación de la contraseña.
- Cuatro minijuegos, con un catálogo filtrable por categorías.
- Amigos por ID de jugador: enviar, aceptar, rechazar y cancelar solicitudes, y eliminar amigos.
- Clasificación global y de amigos para cada juego, por día, mes e histórico.
- Racha de días seguidos jugando.
- App en español e inglés, y volumen separado para la música y los efectos.

### Minijuegos

- **EmailG@me**: crear un email que cumpla reglas cada vez más difíciles (adivinar un país, un acertijo, la palabra del día…). Cada día salen 15 retos: 5 fijos, que aparecen siempre los primeros, y 10 al azar, distintos para cada jugador (para que no se copien) y repartidos como una baraja para que se repitan lo menos posible (`model/emailgame/DailyChallenges.kt`). Cada reto tiene 100 s desde que aparece y, al conseguirlo, da 1 punto por cada segundo que sobraba. Si se acaba el tiempo hay que cumplirlo igual, pero ese reto da 0 puntos (`model/emailgame/Scoring.kt`).
- **Trivial**: 10 preguntas de cultura general y humor, con 100 s para cada una. Cada acierto da 1 punto por segundo que sobraba.
- **Buscaminas**: tablero de 8×10 con 12 minas. El primer toque nunca es mina. Mantener pulsado (o el modo Bandera) marca una mina. Puntos: 5 por casilla descubierta y, si ganas, 500 más 2 por cada segundo por debajo de 300.
- **Snake**: se controla deslizando el dedo por el tablero o con las flechas. Cada comida da 10 puntos y la serpiente va cada vez más rápido.

### Pantallas

- **Acceso**: inicio de sesión y registro.
- **Jugar**: el minijuego seleccionado, la racha de días seguidos jugando y el reto del día.
- **Modo Arcade**: catálogo de minijuegos con filtros por categoría; al tocar uno se selecciona (y se recuerda al cerrar la app).
- **Amigos**: ranking con tus amigos o global, y el panel *Gestionar amigos* (añadir por ID, solicitudes).
- **Ajustes**: nombre de usuario, idioma, sonidos, invitar amigos, feedback, términos y cerrar sesión.

> El proyecto, la carpeta y el paquete de Android se siguen llamando `EmailGame` / `com.ulpgc.EmailGame` porque así se creó (cambiar el paquete obligaría a registrar la app de nuevo en Firebase). El nombre que ve el usuario es **Nexo** (`app_name` en `res/values/strings.xml`).

## Capturas de pantalla

### Acceso y navegación

<table>
  <tr>
    <td align="center" width="25%"><img src="docs/capturas/acceso.png" alt="Pantalla de inicio de sesión" width="200"><br>Inicio de sesión</td>
    <td align="center" width="25%"><img src="docs/capturas/registro.png" alt="Pantalla de registro" width="200"><br>Registro</td>
    <td align="center" width="25%"><img src="docs/capturas/jugar.png" alt="Pantalla principal Jugar" width="200"><br>Jugar</td>
    <td align="center" width="25%"><img src="docs/capturas/modo-arcade.png" alt="Catálogo de minijuegos" width="200"><br>Modo Arcade</td>
  </tr>
</table>

### Minijuegos en marcha

<table>
  <tr>
    <td align="center" width="25%"><img src="docs/capturas/emailgame.png" alt="EmailG@me con cinco retos cumplidos y uno pendiente" width="200"><br>EmailG@me</td>
    <td align="center" width="25%"><img src="docs/capturas/trivia.png" alt="Pregunta del Trivial" width="200"><br>Trivial</td>
    <td align="center" width="25%"><img src="docs/capturas/buscaminas.png" alt="Tablero del Buscaminas" width="200"><br>Buscaminas</td>
    <td align="center" width="25%"><img src="docs/capturas/snake.png" alt="Partida de Snake" width="200"><br>Snake</td>
  </tr>
</table>

### Resultado, amigos y ajustes

<table>
  <tr>
    <td align="center" width="25%"><img src="docs/capturas/resultado.png" alt="Panel de fin de partida" width="200"><br>Fin de partida</td>
    <td align="center" width="25%"><img src="docs/capturas/amigos.png" alt="Clasificación de amigos" width="200"><br>Clasificación</td>
    <td align="center" width="25%"><img src="docs/capturas/ajustes.png" alt="Pantalla de ajustes" width="200"><br>Ajustes</td>
    <td align="center" width="25%"><img src="docs/capturas/sonidos.png" alt="Panel de volumen" width="200"><br>Sonidos</td>
  </tr>
</table>

### Errores y adaptación

<p align="center">
  <img src="docs/capturas/error-id.png" alt="Aviso al buscar un ID de jugador no válido" width="360"><br>
  Aviso al buscar un ID con formato incorrecto
</p>
<p align="center">
  <img src="docs/capturas/emailgame-horizontal.png" alt="EmailG@me en horizontal" width="600"><br>
  Al girar el móvil se conservan el texto y los puntos
</p>

Capturas tomadas en un emulador con Android 17. Los datos de los usuarios están difuminados.

## Instalar la app (APK)

1. Descarga `Nexo-v1.0.0.apk` desde la [release v1.0.0](https://github.com/heleengb/EmailGame/releases/tag/v1.0.0). Necesitas **Android 8.0 o superior**.
2. Abre el archivo en el móvil y permite la instalación desde esa fuente cuando Android lo pida. También puedes usar `adb install Nexo-v1.0.0.apk`.
3. Abre Nexo con conexión a Internet y crea una cuenta.

Si ya tienes otra compilación de Nexo firmada con una clave distinta, desinstálala antes.

## Abrir, compilar y ejecutar el proyecto

### Requisitos

| Herramienta | Versión |
|---|---|
| Android Studio | Compatible con Android Gradle Plugin 9.5.1 |
| Android SDK Platform | 37.1 (*SDK Manager → SDK Platforms*) |
| JDK | 25 para Gradle (`gradle/gradle-daemon-jvm.properties`; Gradle puede descargarlo) |
| Gradle | 9.9.2, incluido con `gradlew` |
| Dispositivo | Móvil o emulador con Android 8.0 (API 26) o superior |

### Con Android Studio

1. Clona el repositorio: `git clone https://github.com/heleengb/EmailGame.git`
2. *File → Open* y elige la carpeta `EmailGame`.
3. Espera a que termine la sincronización de Gradle. Si pide el SDK 37.1, instálalo.
4. Elige un emulador o un móvil con la depuración USB activada y pulsa *Run*.

### Por terminal

Indica dónde está el SDK de Android, con la variable `ANDROID_HOME` o con `sdk.dir=/ruta/al/Android/Sdk` en `local.properties`. En Windows, usa `gradlew.bat` en lugar de `./gradlew`.

```bash
git clone https://github.com/heleengb/EmailGame.git
cd EmailGame
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug         # la instala en el móvil o emulador conectado
./gradlew testDebugUnitTest    # tests unitarios
```

### Configuración de Firebase

**Para probar la app no hay que configurar nada**: `app/google-services.json` ya está en el repositorio. Contiene los identificadores de cliente del proyecto, no claves de administración; el acceso a los datos lo controlan las reglas de `firestore.rules`.

Para usar **tu propio proyecto** de Firebase:

1. Crea un proyecto en [Firebase Console](https://console.firebase.google.com/) y registra una app Android con el paquete `com.ulpgc.EmailGame`.
2. Sustituye `app/google-services.json` por el tuyo.
3. Activa *Authentication → Correo electrónico/contraseña* y crea una base de datos de Cloud Firestore.
4. Publica las reglas de `firestore.rules`.
5. Sube los datos iniciales: guarda la clave de la cuenta de servicio como `firestore-seed/serviceAccount.json` y ejecuta:

```bash
cd firestore-seed
npm install
node upload.mjs    # sustituye los documentos que haya en cada colección
```

`serviceAccount.json`, los almacenes de claves (`*.jks`, `*.keystore`) y `local.properties` están en `.gitignore`: **no deben subirse nunca**.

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

En cada *push*, **GitHub Actions** (`.github/workflows/android.yml`, pestaña *Actions* del repositorio) ejecuta los tests unitarios, lint, la compilación *debug* (y *release* en las *pull requests* y en `master`) y, si está configurada su clave, el análisis de **SonarQube Cloud**.

- **SonarQube Cloud** (sonarcloud.io) muestra bugs probables, *code smells*, problemas de seguridad, código duplicado y cobertura de tests, con notas de la A a la E. La configuración está en `build.gradle.kts` (bloque `sonar { }`).
- **Cobertura:** la mide **Kover** (`./gradlew koverXmlReportDebug`, informe en `app/build/reports/kover/`).
- El token de Sonar se guarda como secreto `SONAR_TOKEN` en GitHub (*Settings → Secrets and variables → Actions*). Sin él, el paso de Sonar se salta: **es la situación actual**. La revisión se ha hecho con el plugin de Android Studio.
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
- Para subirlos de golpe (sustituyendo lo que haya): guarda la clave de la cuenta de servicio como `firestore-seed/serviceAccount.json` y ejecuta `npm install` y `node upload.mjs riddles songLyrics` dentro de `firestore-seed/` (sin argumentos sube todas: `riddles`, `songLyrics`, `countryPhotos`, `chessPuzzles`, `series` y `triviaQuestions`).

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

## Pruebas

Hay **84 tests unitarios** (JUnit) en `app/src/test`:

| Área | Tests | Qué comprueban |
|---|---|---|
| EmailG@me | 37 | Reglas, puntos, reparto diario y que existe un email que las cumple todas |
| Trivial | 15 | Selección, puntos, traducciones y preguntas mal escritas |
| Buscaminas | 6 | Primer toque, banderas, victoria y derrota |
| Snake | 6 | Crecimiento, choques y velocidad |
| Usuario, racha, marcas y sonido | 20 | Cambios de día y mes, ID públicos y volumen |

```bash
./gradlew testDebugUnitTest     # informe en app/build/reports/tests/
./gradlew koverLogDebug         # muestra la cobertura
./gradlew lintDebug             # errores típicos de Android
```

La cobertura es del 18 % de las líneas. Se concentra en la lógica de los juegos: las pantallas, los ViewModels y los repositorios no tienen tests automatizados.

Además se probaron a mano, en un emulador con Android 17, los cuatro juegos, el giro de pantalla, los errores al buscar amigos, el cambio de idioma, el cierre de sesión y el modo avión.

## Organización del trabajo

| Rama | Uso |
|---|---|
| `tomas` | Trabajo de Tomás |
| `helen` | Trabajo de Helen |
| `developer` | Integración de ambos |
| `master` | Versión estable |

- **Tomás:** arquitectura, Firebase, acceso, pantallas principales, idiomas, amistades, clasificaciones, catálogo, música, integración continua y Trivial.
- **Helen:** creación del repositorio, reglas y funcionamiento de EmailG@me, datos de los retos, Buscaminas, Snake y reparto diario.

Al ser dos personas y tener cada una su rama, nos coordinamos mediante ramas, sin issues ni pull requests. La versión entregada está identificada con la etiqueta [`v1.0.0`](https://github.com/heleengb/EmailGame/releases/tag/v1.0.0).

## Uso de IA generativa

- **Gemini:** prototipos y estilo visual.
- **Claude Code:** la mayor parte del código, además de tests, depuración y documentación, a partir de nuestras instrucciones.

Los resultados se revisaron en el emulador, con el plugin de SonarQube y con los tests. La memoria del proyecto incluye ejemplos de instrucciones y resultados.

## Recursos y licencias

| Recurso | Origen y licencia |
|---|---|
| Fuente Space Grotesk | SIL Open Font License 1.1 (`branding/fonts/SpaceGrotesk-OFL.txt`) |
| Fotos de países | Enlazadas desde [Wikimedia Commons](https://commons.wikimedia.org), donde figura la licencia de cada una |
| Música y fragmentos de canciones | De terceros; pueden tener derechos de autor. Solo para uso académico: hay que sustituirlos o licenciarlos antes de distribuir la app |
| Datos diarios de los retos | wordle.global, RAE, rae-api.com, Merriam-Webster, kworb.net y YouTube |
| Librerías | Las de la tabla [Versiones](#versiones), cada una con su propia licencia |

El repositorio no incluye una licencia de código abierto para el código propio.

## Limitaciones y trabajo pendiente

- El **reto del día** de la pantalla principal es fijo y todavía no da puntos.
- **Sin conexión**, las lecturas pueden usar la caché de Firestore, pero guardar una puntuación necesita Internet. Falta decidir el comportamiento definitivo.
- Al abandonar una partida de **EmailG@me** no se guarda el progreso.
- El **email** de cada usuario está en su perfil y puede leerlo cualquier usuario con sesión: hay que moverlo a un documento privado.
- La **puntuación** se calcula en el móvil; para evitar trampas habría que validarla en un servidor.
- Los datos de contacto de **feedback** y **términos** son de ejemplo.
- Faltan tests de interfaz, de ViewModels y de las reglas de Firestore, y una prueba completa con TalkBack.
- El texto del botón *Gestionar amigos* aparece cortado.
