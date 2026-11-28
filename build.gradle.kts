// Archivo de build raíz: declara los plugins que usarán los módulos (sin aplicarlos aquí).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}
