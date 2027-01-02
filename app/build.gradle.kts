import java.util.Properties

// ACRA - Load credentials from secret.properties
val secretProperties = Properties().apply {
    val file = rootProject.file("secret.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
}

android {
    namespace = "org.cssnr.remotewallpaper"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "org.cssnr.remotewallpaper.comp"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // ACRA - Acrarium backend setup: https://www.acra.ch/docs/Setup
        buildConfigField("String", "ACRA_URI", "\"${secretProperties.getProperty("acra.uri") ?: ""}\"")
        buildConfigField("String", "ACRA_USER", "\"${secretProperties.getProperty("acra.user") ?: ""}\"")
        buildConfigField("String", "ACRA_PASS", "\"${secretProperties.getProperty("acra.pass") ?: ""}\"")

        // Aptabase - host must not have a trailing slash (the SDK appends "/api/v0/event")
        buildConfigField("String", "APTABASE_KEY", "\"${secretProperties.getProperty("aptabase.key") ?: ""}\"")
        buildConfigField("String", "APTABASE_HOST", "\"${secretProperties.getProperty("aptabase.host") ?: ""}\"")

        // Support Chat - any cssnr/chat-server deployment; auth is the full header value, e.g. "Basic Abc123="
        buildConfigField("String", "CHAT_URL", "\"${secretProperties.getProperty("chat.url") ?: ""}\"")
        buildConfigField("String", "CHAT_AUTH", "\"${secretProperties.getProperty("chat.auth") ?: ""}\"")

        // Message Server - base URL or /chat endpoint; auth is the full Authorization header value
        buildConfigField("String", "MESSAGE_URL", "\"${secretProperties.getProperty("message.url") ?: ""}\"")
        buildConfigField("String", "MESSAGE_AUTH", "\"${secretProperties.getProperty("message.auth") ?: ""}\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
        }
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    sourceSets {
        getByName("main") {
            assets.directories.add("build/generated/chatAssets")
        }
    }
}

// Bundle README.md as an app asset for chat knowledge (see SupportChatConfig.instructions).
val syncChatKnowledge = tasks.register<Copy>("syncChatKnowledge") {
    description = "Bundle README.md as an app asset for chat knowledge."
    from(rootProject.file("README.md"))
    into(layout.buildDirectory.dir("generated/chatAssets"))
}

tasks.named("preBuild") {
    dependsOn(syncChatKnowledge)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.room3.runtime)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.material.kolor)
    implementation(libs.markdown.renderer.m3)
    implementation(libs.reveal.swipe)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.serialization.json)
    ksp(libs.androidx.room3.compiler)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.acra.http) {
        exclude(group = "com.google.auto.service", module = "auto-service")
    }
    implementation(libs.acra.toast) {
        exclude(group = "com.google.auto.service", module = "auto-service")
    }
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.aptabase)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
