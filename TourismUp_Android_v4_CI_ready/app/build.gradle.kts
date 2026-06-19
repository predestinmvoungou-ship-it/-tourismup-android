// app/build.gradle.kts
//
// CORRECTION : ce fichier était entièrement ABSENT du pack original.
// Le contenu ci-dessous reprend la configuration qui se trouvait, par erreur,
// dans le build.gradle.kts racine (avec une syntaxe Groovy invalide), corrigée
// en syntaxe Kotlin DSL et déplacée au bon niveau (module :app).

import java.util.Properties
import java.io.FileInputStream

// CORRECTION : project.findProperty() ne lit PAS automatiquement local.properties
// (seul gradle.properties est chargé implicitement). On charge donc explicitement
// local.properties ici pour permettre de fournir des clés API sans les committer.
val localProperties = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        load(FileInputStream(localFile))
    }
}

fun localOrProjectProperty(key: String, default: String): String {
    return localProperties.getProperty(key)
        ?: (project.findProperty(key) as String?)
        ?: default
}

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.tourismup.rca"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.tourismup.rca"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0-RCA"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Valeurs par défaut — à remplacer par vos propres clés avant publication.
        // Ne jamais committer de vraies clés API dans le contrôle de version :
        // créez un fichier local.properties (non versionné) à la racine du projet
        // avec MAPBOX_ACCESS_TOKEN=... et ORANGE_MONEY_MERCHANT_KEY=...
        buildConfigField("String", "MAPBOX_ACCESS_TOKEN", "\"${localOrProjectProperty("MAPBOX_ACCESS_TOKEN", "YOUR_MAPBOX_TOKEN")}\"")
        buildConfigField("String", "API_BASE_URL", "\"https://api.tourismup-rca.com/\"")
        buildConfigField("String", "ORANGE_MONEY_MERCHANT_KEY", "\"${localOrProjectProperty("ORANGE_MONEY_MERCHANT_KEY", "YOUR_OM_KEY")}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
        debug {
            isMinifyEnabled = false
            buildConfigField("String", "API_BASE_URL", "\"https://staging-api.tourismup-rca.com/\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Core Android
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation("androidx.core:core-splashscreen:1.0.1")

    // Compose BOM
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // ViewModel & State
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")

    // Room - Base de données locale
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Retrofit - API REST
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-kotlinx-serialization:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    // OkHttp - Client HTTP
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Hilt - Injection de dépendances
    implementation("com.google.dagger:hilt-android:2.51.1")
    ksp("com.google.dagger:hilt-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // WorkManager - Sync background
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.hilt:hilt-work:1.2.0")
    ksp("androidx.hilt:hilt-compiler:1.2.0")

    // DataStore - Préférences
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Mapbox Maps SDK (Offline support)
    implementation("com.mapbox.maps:android:11.22.1")

    // Coil - Chargement images
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Accompanist - Permissions
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

    // Location
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.06.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
