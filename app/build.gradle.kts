// App module build file.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "app.kurdishcalendar"
    compileSdk = 35

    defaultConfig {
        applicationId = "app.kurdishcalendar"
        // minSdk 26 = Android 8.0: java.time works without desugaring and adaptive icons are native.
        minSdk = 26
        targetSdk = 35
        versionCode = 12
        versionName = "0.11.0"

        // "owner/name" of the GitHub repository, passed by CI (-PgithubRepo=...). Empty for local builds,
        // which disables the "check for updates" button.
        val githubRepo = (project.findProperty("githubRepo") as String?).orEmpty()
        buildConfigField("String", "GITHUB_REPO", "\"$githubRepo\"")
    }

    // Release signing uses environment variables that only the release workflow sets (from GitHub Secrets).
    // Without them the release build stays unsigned and no secret is ever needed for normal builds.
    signingConfigs {
        val keystorePath = System.getenv("KEYSTORE_PATH")
        if (!keystorePath.isNullOrBlank()) {
            create("release") {
                storeFile = file(keystorePath)
                storeType = "pkcs12"
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    // One APK per ABI plus a universal APK (the app has no native code, so sizes are similar).
    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86_64")
            isUniversalApk = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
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
        buildConfig = true // BuildConfig.VERSION_NAME is written into backup files
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    testImplementation("junit:junit:4.13.2")
}
