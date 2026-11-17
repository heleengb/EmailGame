// core:data -> la "M" de MVVM: modelos de datos y repositorios (Firebase).
// Es el único módulo que habla con Firebase. Nadie más importa Firebase.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.ulpgc.EmailGame.core.data"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    // Permite usar "await()" con Firebase en vez de callbacks
    implementation(libs.kotlinx.coroutines.play.services)
}
