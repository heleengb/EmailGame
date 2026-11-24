plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services) // lee app/google-services.json
    alias(libs.plugins.kover) // mide qué parte del código cubren los tests (para SonarQube)
}

android {
    namespace = "com.ulpgc.EmailGame"
    compileSdk {
        // 37.1: lo exige Compose 1.13 (BOM 2026.11.01)
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.ulpgc.EmailGame"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // R8: en la versión que se reparte, optimiza, quita el código que no se usa
            // y ofusca (renombra) clases y funciones para que no se pueda leer el código de la app.
            // Si algo falla SOLO en release, falta una regla en src/main/keepRules/rules.keep.
            isMinifyEnabled = true
            isShrinkResources = true // quita también imágenes y textos que no se usan
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true // genera BuildConfig.VERSION_NAME, que se muestra en Ajustes
    }
}

dependencies {
    // Firebase (lo usa la capa Model: model/repository/)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.kotlinx.coroutines.play.services) // permite usar await() con Firebase

    // ViewModel en Compose, navegación entre pantallas e iconos
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.appcompat) // cambiar el idioma solo para esta app (AppCompatDelegate)
    implementation(libs.androidx.datastore.preferences) // guardar preferencias en el móvil (volumen...)
    implementation(libs.androidx.compose.material.icons.extended) // todos los iconos de Material (R8 quita los que no se usan)
    implementation(libs.coil.compose) // cargar fotos de Internet (reto del país)
    implementation(libs.coil.network.okhttp)
    implementation(libs.okhttp) // descargar páginas web (Wordle, RAE, Spotify, YouTube)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}