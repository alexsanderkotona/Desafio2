plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "br.unisanta.appfirebase"
    compileSdk = 36

    defaultConfig {
        applicationId = "br.unisanta"
        minSdk = 24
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
// A BOM (Bill of Materials) gerencia as versões de todas as bibliotecas Firebase
    implementation(platform("com.google.firebase:firebase-bom:33.1.1"))

    // Dependência para o Firebase Authentication com extensões Kotlin
    implementation("com.google.firebase:firebase-auth-ktx")

    // Dependência para o Cloud Firestore com extensões Kotlin
    implementation("com.google.firebase:firebase-firestore-ktx")

    // *** DEPENDÊNCIA ESSENCIAL QUE FALTAVA ***
    // Fornece o objeto `Firebase` e outras extensões comuns
    implementation("com.google.firebase:firebase-common-ktx")

}