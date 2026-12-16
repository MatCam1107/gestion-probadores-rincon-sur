// =========================================================================
// 1. PLUGINS: Activan las herramientas principales para compilar el proyecto
// =========================================================================
import java.util.Properties
plugins {
    alias(libs.plugins.android.application) // Convierte este módulo en una app Android (.apk)
    alias(libs.plugins.kotlin.android)      // Permite compilar código Kotlin para Android
    alias(libs.plugins.kotlin.compose)      // Habilita el compilador de Jetpack Compose (pantallas UI)
    alias(libs.plugins.ksp)                 // Procesador de anotaciones que usa Room para crear la BD local
}

// Datos de firma guardados localmente; no se escriben contraseñas en este archivo.
val archivoFirma = rootProject.file("keystore.properties")
val datosFirma = Properties().apply {
    if (archivoFirma.isFile) {
        archivoFirma.inputStream().use { load(it) }
    }
}

// =========================================================================
// 2. ANDROID: Configuración general de tu aplicación y versiones de SDK
// =========================================================================
android {
    namespace = "cl.duoc.gestionprobadores.grupo9" // Paquete base de tu app
    compileSdk = 36                                // Versión del SDK usada para compilar

    defaultConfig {
        applicationId = "cl.duoc.gestionprobadores.grupo9" // Identificador único de la app en Android
        minSdk = 33                                        // Android mínimo soportado (Android 13)
        targetSdk = 36                                     // Android objetivo
        versionCode = 1                                    // Número interno de versión
        versionName = "1.0"                                // Versión visible para el usuario

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" // Motor de pruebas en emulador
    }

    signingConfigs {
        if (archivoFirma.isFile) {
            create("release") {
                storeFile = rootProject.file(datosFirma.getProperty("storeFile"))
                storePassword = datosFirma.getProperty("storePassword")
                keyAlias = datosFirma.getProperty("keyAlias")
                keyPassword = datosFirma.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false // Desactiva ofuscación de código al generar el APK Release
            if (archivoFirma.isFile) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    // Compatibilidad con Java 17
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    // Activa Jetpack Compose en este módulo
    buildFeatures {
        compose = true
    }
}

// =========================================================================
// 3. DEPENDENCIES: Librerías externas que usa tu app y tus pruebas
// =========================================================================
dependencies {
    // --- Core Android y ciclo de vida (ViewModel + StateFlow en Compose) ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    // --- Interfaz visual: Jetpack Compose, Material 3, íconos, animaciones y navegación ---
    implementation(platform(libs.androidx.compose.bom)) // Coordina versiones compatibles de Compose
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.navigation.compose)

    // --- Base de datos local (Room / SQLite) ---
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler) // Genera automáticamente los DAOs y AppDatabase

    // --- Corrutinas (tareas en segundo plano sin congelar la pantalla) ---
    implementation(libs.kotlinx.coroutines.android)

    // --- Cámara nativa (CameraX) y carga de fotos en pantalla (Coil) ---
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.coil.compose)

    // --- Red HTTP: Retrofit y convertidor JSON Gson (Guía 14) ---
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // --- Pruebas unitarias en src/test (JUnit 4/5, Kotest, MockK y Corrutinas) ---
    testImplementation(libs.junit)                                         // JUnit 4 (para tus tests actuales)
    testImplementation("io.kotest:kotest-runner-junit5:5.8.0")             // Kotest (Guía 15)
    testImplementation("io.kotest:kotest-assertions-core:5.8.0")           // Aserciones shouldBe / shouldContain
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")           // Motor JUnit 5
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.10.0")       // Permite correr JUnit 4 y JUnit 5 juntos
    testImplementation("io.mockk:mockk:1.13.10")                           // MockK para simular repositorios/APIs
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0") // Probar corrutinas en tests

    // --- Pruebas de interfaz en emulador en src/androidTest (Compose UI Test y Espresso) ---
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // --- Herramientas solo para desarrollo y previsualización ---
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// =========================================================================
// 4. CONFIGURACIÓN DE PRUEBAS: Obligatorio para ejecutar Kotest y JUnit 5
// =========================================================================
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}