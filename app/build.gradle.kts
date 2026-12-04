plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // KSP genera en compilación el código de Room (implementaciones de @Dao y @Database)
    alias(libs.plugins.ksp)
    // Room: guarda el esquema de cada versión de la BD en app/schemas (necesario para probar migraciones)
    alias(libs.plugins.room)
}

android {
    namespace = "com.yeison.studioapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.yeison.studioapp"
        // UT1: dispositivo principal smartphone Android 8.0 o superior.
        // API 26 también permite usar java.time (fechas de caducidad SSL/dominio) sin librerías extra.
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true   // BuildConfig.VERSION_NAME en la pantalla "Acerca de"
    }
}

// Sprint 11: cada versión de la base de datos se exporta como JSON (1.json, 2.json...) y se sube a Git.
// MigrationTestHelper usa esos archivos para crear la BD antigua y comprobar la migración.
room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    // Jetpack Compose (versiones alineadas por el BOM)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.compose.material.icons.core)   // Icons.Default.Menu, Add, Delete...

    // Navegación entre pantallas (NavHost, rutas con argumentos)
    implementation(libs.androidx.navigation.compose)
    // Alinea kotlinx-serialization (Navigation 1.7.3) con la que pide room-testing (1.8.1). Ver libs.versions.toml
    implementation(libs.kotlinx.serialization.core)

    // MVVM: viewModel(factory = ...) y collectAsStateWithLifecycle()
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Persistencia local con Room (+ soporte de corrutinas/Flow en room-ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidsvg)   // Sprint 15: favicons en SVG
    ksp(libs.androidx.room.compiler)

    // Pruebas
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)   // runTest y Dispatchers.setMain para ViewModels
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.room.testing)   // MigrationTestHelper
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
