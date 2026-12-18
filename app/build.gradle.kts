
plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}


android {
    namespace = "com.example.casaxp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.casaxp"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {


    implementation("androidx.recyclerview:recyclerview:1.4.0")


    // Firebase BoM: administra las versiones compatibles

    implementation(platform("com.google.firebase:firebase-bom:34.19.0"))


    // Firebase Authentication: registro e inicio de sesión
    implementation("com.google.firebase:firebase-auth")

    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}


dependencies {


    implementation("com.google.firebase:firebase-firestore")

    // Conserva las dependencias AndroidX existentes

    // Firebase: mantener la BoM que ya funciona en CasaXP
    implementation(platform("com.google.firebase:firebase-bom:34.19.0"))

    // Autenticación Firebase
    implementation("com.google.firebase:firebase-auth")

    // Inteligencia artificial Gemini
    implementation("com.google.firebase:firebase-ai")

    // App Check para pruebas con el emulador
    implementation("com.google.firebase:firebase-appcheck-debug")

    // Corrutinas asociadas al ciclo de vida
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
}
