plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
}

android {
    namespace = "ir.divarfiling.mobile"
    compileSdk = 35

    defaultConfig {
        applicationId = "ir.divarfiling.mobile"
        minSdk = 26
        targetSdk = 35
        versionCode = 62
        versionName = "2.7.12"

        // Opt-in only when the native library AND both verified model hashes are provided.
        val nativeAsr = providers.gradleProperty("enableTinyAsrNative").orNull == "true"
        val asrHash = providers.gradleProperty("localAsrSha256").orNull.orEmpty()
        val vadHash = providers.gradleProperty("localVadSha256").orNull.orEmpty()
        if (nativeAsr) {
            require(Regex("[a-fA-F0-9]{64}").matches(asrHash) &&
                Regex("[a-fA-F0-9]{64}").matches(vadHash)) {
                "Native ASR requires valid localAsrSha256 and localVadSha256 Gradle properties"
            }
        }
        buildConfigField("boolean", "ENABLE_LOCAL_ASR", nativeAsr.toString())
        buildConfigField("String", "LOCAL_ASR_SHA256", "\"$asrHash\"")
        buildConfigField("String", "LOCAL_VAD_SHA256", "\"$vadHash\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "API_BASE_URL", "\"https://divarfiling.ir/api/mobile/v1/\"")
        buildConfigField("String", "DIVAR_API_HOST", "\"https://api.divar.ir\"")
        buildConfigField("boolean", "USE_STORE_UPDATE", "false")
        buildConfigField(
            "String",
            "STORE_UPDATE_URL",
            "\"https://divarfiling.ir/download/android/\"",
        )
    }

    flavorDimensions += "distribution"
    productFlavors {
        create("direct") {
            dimension = "distribution"
        }
    }

    signingConfigs {
        create("release") {
            val storeFilePath = System.getenv("ANDROID_KEYSTORE_PATH")
            val storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
            val keyAlias = System.getenv("ANDROID_KEY_ALIAS")
            val keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            if (!storeFilePath.isNullOrBlank() && !storePassword.isNullOrBlank()
                && !keyAlias.isNullOrBlank() && !keyPassword.isNullOrBlank()
            ) {
                storeFile = file(storeFilePath)
                this.storePassword = storePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", "\"https://divarfiling.ir/api/mobile/v1/\"")
        }
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            val releaseSigning = signingConfigs.findByName("release")
            if (releaseSigning?.storeFile?.exists() == true) {
                signingConfig = releaseSigning
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    // Enable native TinyASR only when the pinned Android Rust archive and header are supplied.
    // Normal builds remain unchanged until a verified ARM64 archive is available.
    if (providers.gradleProperty("enableTinyAsrNative").orNull == "true") {
        externalNativeBuild {
            cmake {
                path = file("src/main/cpp/CMakeLists.txt")
                version = "3.22.1"
            }
        }
        defaultConfig {
            ndk { abiFilters += "arm64-v8a" }
            externalNativeBuild {
                cmake {
                    arguments += listOf(
                        "-DTINYASR_STATICLIB=${project.findProperty("tinyAsrStaticlib") ?: ""}",
                        "-DTINYASR_INCLUDE=${project.findProperty("tinyAsrInclude") ?: ""}",
                    )
                }
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.osmdroid.android)
    implementation(libs.icons.lucide)
    implementation(libs.androidx.security.crypto)
    implementation(libs.androidx.browser)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso)
    androidTestImplementation(platform(libs.androidx.compose.bom))

    debugImplementation(libs.androidx.compose.ui.tooling)
}
