plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // Processamento de código para o Room
    alias(libs.plugins.ksp) apply false
}