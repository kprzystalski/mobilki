plugins {
    id("com.android.application")
    // Wtyczka jest konieczna, aby kompilować funkcje @Composable.
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    // Przestrzeń nazw klas aplikacji.
    namespace = "pl.edu.todocompose"
    compileSdk = 37

    defaultConfig {
        applicationId = "pl.edu.todocompose"
        minSdk = 26              // Minimalna wersja Androida: 8.0
        targetSdk = 35           // Wersja API, pod którą dostosowano zachowanie aplikacji
        versionCode = 1
        versionName = "1.0"
    }

    // Java 17 to zgodny i bezpieczny wybór dla Android Gradle Plugin.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true          // Interfejs tworzymy w Jetpack Compose.
    }

    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }
}

dependencies {
    // BOM: jedna wersja zestawu bibliotek Jetpack Compose.
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)

    // Integracja ComponentActivity i Composable oraz Activity Result API.
    implementation("androidx.activity:activity-compose:1.13.0")

    // UI: przyciski, pola tekstowe, karty i styl Material Design 3.
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.ui:ui")

    // Podgląd @Preview w Android Studio (nieobowiązkowy na urządzeniu).
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Proste testy jednostkowe modelu Task.
    testImplementation("junit:junit:4.13.2")
}
