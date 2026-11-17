# EmailGame

## Autores

- Cristian Tomás Vega Appelqvist
- Helen González Báez

## Introducción

**EmailGame** es una aplicación móvil para Android, desarrollada en Kotlin, que combina una red social con minijuegos.

El usuario juega a distintos minijuegos y obtiene una puntuación en cada partida. Después puede comparar sus resultados con los de sus amigos en una vista de puntuaciones.

La app se organiza en estas vistas:

- **Ajustes del usuario**: configuración de la cuenta y preferencias.
- **Minijuegos**: una vista para cada minijuego, donde el usuario juega y consigue su puntuación.
- **Puntuaciones**: muestra las puntuaciones del usuario y las de sus amigos para poder compararlas.

## Arquitectura

La app sigue la arquitectura **MVVM (Model, View, ViewModel)**. Todo el código está en un único módulo (`app`), organizado en una carpeta por capa.

### Stack tecnológico

| Elemento | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Estado | `ViewModel` + `StateFlow` |
| Backend | Firebase (Authentication + Cloud Firestore) |
| Build | Gradle (Kotlin DSL) + *version catalog* (`gradle/libs.versions.toml`) |
| SDK | `minSdk 26`, `targetSdk 37` |

### Estructura

```
app/src/main/java/com/ulpgc/EmailGame/
├── MainActivity.kt            → Punto de entrada y navegación entre pantallas
│
├── model/                     → M: datos y lógica de negocio
│   ├── User.kt, Score.kt
│   ├── repository/              → Acceso a Firebase (Auth, usuarios, puntuaciones)
│   ├── emailgame/               → Reglas del juego del email
│   └── trivia/                  → Preguntas de la trivia
│
├── viewmodel/                 → VM: estado de cada pantalla y reacción a eventos
│   ├── EmailGameViewModel.kt
│   └── TriviaViewModel.kt
│
└── view/                      → V: pantallas (Composables). Solo pintan
    ├── theme/                   → Colores, tipografía y tema
    ├── HomeScreen.kt
    ├── EmailGameScreen.kt
    └── minigames/               → Contrato MiniGame, registro y pantallas de cada minijuego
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

### Base de datos (Cloud Firestore)

```
users/{uid}                      → name, email, createdAt
users/{uid}/friends/{friendUid}  → since
scores/{uid}_{gameId}            → uid, gameId, points, updatedAt   (mejor puntuación)
```

### Añadir un minijuego

1. **Model**: sus datos y reglas en `model/<juego>/`.
2. **ViewModel**: `viewmodel/<Juego>ViewModel.kt`.
3. **View**: su pantalla y un `object` que implemente `MiniGame` en `view/minigames/<juego>/`.
4. Añadirlo a la lista de `view/minigames/MiniGameRegistry.kt`.

Al terminar, el minijuego llama a `onFinish(score)` y la app guarda la puntuación en Firebase.

### Pendiente

- Pantalla de **inicio de sesión y registro**.
- Pantalla de **puntuaciones** (ranking con amigos).
- Pantalla de **ajustes del usuario**.
