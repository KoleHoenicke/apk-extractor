plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val uploadStorePath = providers.environmentVariable("APK_EXTRACTOR_UPLOAD_STORE_FILE").orNull
val uploadStorePassword = providers.environmentVariable("APK_EXTRACTOR_UPLOAD_STORE_PASSWORD").orNull
val uploadKeyAlias = providers.environmentVariable("APK_EXTRACTOR_UPLOAD_KEY_ALIAS").orNull
val uploadKeyPassword = providers.environmentVariable("APK_EXTRACTOR_UPLOAD_KEY_PASSWORD").orNull

android {
    namespace = "com.kolehoenicke.apkextractor"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.kolehoenicke.apkextractor"
        minSdk = 26
        targetSdk = 37
        versionCode = 12
        versionName = "1.0.8"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    androidResources {
        generateLocaleConfig = true
        localeFilters += listOf("en", "es", "pt", "fr", "ar", "fa", "ru", "de", "ko", "b+zh+Hans")
    }

    buildFeatures {
        compose = true
    }

    sourceSets {
        getByName("main").assets.directories.add(rootProject.file("licenses").absolutePath)
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            if (
                uploadStorePath != null &&
                uploadStorePassword != null &&
                uploadKeyAlias != null &&
                uploadKeyPassword != null
            ) {
                signingConfig = signingConfigs.create("playUpload") {
                    storeFile = file(uploadStorePath)
                    storePassword = uploadStorePassword
                    keyAlias = uploadKeyAlias
                    keyPassword = uploadKeyPassword
                }
            }
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3:1.6.0-alpha03")
    implementation("androidx.compose.material3.adaptive:adaptive:1.3.0")
    // Optional spatial UI. The same APK retains its phone/tablet/desktop UI.
    implementation("androidx.xr.runtime:runtime:1.0.0")
    implementation("androidx.xr.scenecore:scenecore:1.0.0")
    implementation("androidx.xr.compose:compose:1.1.0-alpha01")
    implementation("androidx.xr.compose.material3:material3:1.0.0-alpha18")
    // XR extension classes are supplied by the platform, including in minified builds.
    compileOnly("com.android.extensions.xr:extensions-xr:1.3.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.documentfile:documentfile:1.1.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.appfunctions:appfunctions:1.1.0-alpha02")
    ksp("androidx.appfunctions:appfunctions-compiler:1.1.0-alpha02")
    implementation("com.google.android.play:review:2.0.2")
    constraints {
        implementation("androidx.fragment:fragment:1.9.2") {
            because("Play Review transitively requests Fragment 1.1.0, which Play flags as outdated")
        }
    }
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("junit:junit:4.13.2")

    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
}
