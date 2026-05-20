plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.bateas.almacore"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.bateas.almacore"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    //////////1ras dependencias
    // Material Design
    implementation("com.google.android.material:material:1.12.0")

    // Retrofit para consumir el backend
        implementation("com.squareup.retrofit2:retrofit:3.0.0")
        implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    // OkHttp para conexión HTTP y logs
        implementation("com.squareup.okhttp3:okhttp:4.12.0")
        implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Corrutinas para llamadas asíncronas
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // DataStore para guardar sesión
        implementation("androidx.datastore:datastore-preferences:1.1.1")

    // ViewModel y LiveData
        implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
        implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.7")

    // Navigation Component
        implementation("androidx.navigation:navigation-fragment-ktx:2.8.5")
        implementation("androidx.navigation:navigation-ui-ktx:2.8.5")

    // CameraX
    implementation("androidx.camera:camera-core:1.4.1")
    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.4.1")

    // ML Kit - Escaneo de códigos QR / barras
    implementation("com.google.mlkit:barcode-scanning:17.3.0")

    // ML Kit - Reconocimiento de texto OCR
    implementation("com.google.mlkit:text-recognition:16.0.1")
}