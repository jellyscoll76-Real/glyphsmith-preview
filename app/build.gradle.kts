plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// Repeatable test signing: enabled only when the keystore path and password are
// provided via environment variables. Never hard-code credentials here; the
// keystore itself is never committed (see .gitignore / .secrets/).
val testKeystorePath: String? = System.getenv("GLYPHSMITH_TEST_KEYSTORE")
val testStorePassword: String? = System.getenv("GLYPHSMITH_TEST_STOREPASS")
val hasTestSigning = !testKeystorePath.isNullOrBlank() && !testStorePassword.isNullOrBlank()

android {
    namespace = "dev.glyphsmith.preview"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        // Interim development identifier. NOT the final application ID.
        applicationId = "dev.glyphsmith.preview"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0-preview"
    }

    signingConfigs {
        create("test") {
            if (hasTestSigning) {
                storeFile = file(testKeystorePath!!)
                storeType = "PKCS12"
                storePassword = testStorePassword
                keyAlias = "glyphsmith-test"
                keyPassword = testStorePassword
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            // When the dedicated test key is available via env vars, use it so
            // repeat builds can update an existing installation. Otherwise the
            // default (ephemeral per-machine) debug key is used — see
            // docs/milestones/MILESTONE-1-VERIFICATION.md.
            if (hasTestSigning) {
                signingConfig = signingConfigs.getByName("test")
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // No release signing config is wired up here on purpose. Release
            // signing is deliberately separate and handled via CI secrets.
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.java.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.java.get())
    }

    kotlinOptions {
        jvmTarget = libs.versions.java.get()
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        // Aligned with Kotlin 1.9.24 per the Compose compiler compatibility map.
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
}
