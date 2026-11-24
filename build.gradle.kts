// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.sonarqube) // análisis de calidad en SonarQube Cloud (./gradlew sonar)
}

// --- SonarQube Cloud: qué proyecto es y dónde está la cobertura de los tests ---
// El token NO va aquí: se lee de la variable de entorno SONAR_TOKEN (secreto de GitHub).
sonar {
    properties {
        property("sonar.host.url", "https://sonarcloud.io")
        property("sonar.organization", "heleengb")          // la "organization key" de SonarQube Cloud
        property("sonar.projectKey", "heleengb_EmailGame")  // la "project key" de SonarQube Cloud
        property("sonar.projectName", "Nexo")
        // Informe de cobertura que genera Kover (./gradlew koverXmlReportDebug)
        property(
            "sonar.coverage.jacoco.xmlReportPaths",
            "${rootDir}/app/build/reports/kover/reportDebug.xml",
        )
    }
}