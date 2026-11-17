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

> El proyecto está en una fase inicial. Lo que sigue describe la arquitectura que ya se ve en el código y las piezas que todavía faltan.

### Resumen

EmailGame usa una **arquitectura modular por funcionalidades** (*multi-module, feature-based*), inspirada en la guía oficial de Android y en el proyecto de referencia *Now in Android*. Cada parte de la app vive en su propio módulo de Gradle. La interfaz se construye con **Jetpack Compose**, y en las pantallas con lógica se aplica el patrón **MVVM** con **flujo de datos unidireccional** (UDF).

### Stack tecnológico

| Elemento | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Estado | `ViewModel` + `StateFlow` |
| Build | Gradle (Kotlin DSL) + *version catalog* (`gradle/libs.versions.toml`) |
| SDK | `minSdk 26`, `targetSdk 37` |

### Estructura de módulos

```
:app                    → Punto de entrada. Une todos los módulos y gestiona la navegación.
│
├── :core
│   ├── :core:common        → Código compartido y contratos (interfaz MiniGame).
│   └── :core:designsystem  → Tema, colores y tipografía comunes.
│
├── :feature
│   ├── :feature:home       → Menú principal.
│   └── :feature:emailgame  → Juego principal "crea tu email" (MVVM).
│
└── :minigames
    └── :minigames:trivia   → Minijuego de preguntas (plantilla para nuevos minijuegos).
```

### Reglas de dependencia

Las dependencias siguen una sola dirección:

```
            :app
     ┌───────┼──────────┐
     ▼       ▼          ▼
 :feature:*  :minigames:*
     │            │
     └─────┬──────┘
           ▼
        :core:*
```

- `:core` no depende de ningún otro módulo del proyecto.
- `:feature:*` y `:minigames:*` solo dependen de `:core`. No se conocen entre sí.
- `:app` es el único módulo que conoce a todos y los conecta.

Así cada funcionalidad queda aislada: se puede modificar o eliminar sin afectar al resto, y los módulos compilan en paralelo.

### Minijuegos como *plugins*

Los minijuegos funcionan como piezas intercambiables:

1. **Contrato**: `core/common/.../minigame/MiniGame.kt` define la interfaz que todo minijuego debe implementar (`id`, `title`, `description` y un `@Composable Content(onFinish: (score) -> Unit)`).
2. **Implementación**: cada minijuego vive en su propio módulo dentro de `minigames/` y expone un único `object` que implementa `MiniGame`. El resto de su código es `internal`.
3. **Registro**: `app/.../MiniGameRegistry.kt` contiene la lista `allMiniGames`. Es el único sitio donde se nombra cada minijuego.
4. **Consumo**: `HomeScreen` recibe la lista de minijuegos y los pinta sin saber cuáles son. Al terminar, el minijuego devuelve la puntuación con `onFinish(score)`.

Para **añadir un minijuego**: copiar `minigames/trivia`, cambiar el package y los datos y registrarlo en `settings.gradle.kts`, `app/build.gradle.kts` y `MiniGameRegistry.kt`.

### Capa de presentación (MVVM + UDF)

En `:feature:emailgame`:

- `GameViewModel` guarda el estado de la pantalla en un `StateFlow<GameUiState>`.
- La UI (`GameScreen`) observa ese estado y avisa al ViewModel de los eventos (`onTextChanged`).
- La lógica de dominio (las reglas) está separada en `rules/` mediante la interfaz `Rule`. Así se puede probar con tests unitarios (`EmailRulesTest`).

Los minijuegos sencillos, como `trivia`, guardan su estado directamente en Compose con `rememberSaveable`, sin ViewModel.

### Navegación

Por ahora la navegación es manual. `MainActivity` guarda la pantalla actual en una variable de estado (`rememberSaveable`) y decide con un `when` qué pantalla mostrar. El botón *atrás* siempre vuelve al menú.

### Lo que falta por definir

Con el código actual todavía no se puede definir la arquitectura completa. Faltan:

- **Capa de datos**: no hay repositorios, base de datos local (p. ej. Room) ni conexión a un backend. Será necesaria para guardar puntuaciones, usuarios y amigos (ver el `TODO` en `MainActivity`).
- **Capa de dominio**: en un futuro podría añadirse un módulo `:core:domain` con casos de uso (p. ej. "guardar puntuación", "obtener ranking de amigos").
- **Inyección de dependencias**: no se usa ninguna librería todavía (Hilt o Koin serían opciones habituales).
- **Vistas pendientes**: aún no existen los módulos de **ajustes** ni de **puntuaciones**. Siguiendo la estructura actual, encajarían como `:feature:settings` y `:feature:scores`.
- **Navegación**: cuando crezca el número de pantallas, conviene migrar a *Navigation Compose*.
