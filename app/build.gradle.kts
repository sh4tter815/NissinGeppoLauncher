plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.nissingeppolauncher"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.nissingeppolauncher"
        minSdk = 26
        targetSdk = 37
        versionCode = 1008
        versionName = "0.1.7"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        val ksPassword = System.getenv("KEYSTORE_PASSWORD")
        if (!ksPassword.isNullOrEmpty()) {
            create("unified") {
                storeFile = rootProject.file("Key.jks")
                storePassword = ksPassword
                keyAlias = System.getenv("KEY_ALIAS") ?: "key0"
                keyPassword = System.getenv("KEY_PASSWORD") ?: ksPassword
            }
        }
    }

    buildTypes {
        debug {
            val ksPassword = System.getenv("KEYSTORE_PASSWORD")
            if (!ksPassword.isNullOrEmpty()) {
                signingConfig = signingConfigs.getByName("unified")
            }
        }
        release {
            val ksPassword = System.getenv("KEYSTORE_PASSWORD")
            if (!ksPassword.isNullOrEmpty()) {
                signingConfig = signingConfigs.getByName("unified")
            }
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
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "META-INF/CONTRIBUTORS.md"
            excludes += "META-INF/LICENSE.md"
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation("com.atilika.kuromoji:kuromoji-ipadic:0.9.0")
}
