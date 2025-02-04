import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics.plugin)
}

val envFile = rootProject.file("env.properties")
val env = Properties().apply {
    load(FileInputStream(envFile))
}

kotlin {
    jvmToolchain(21)
}

android {
    signingConfigs {
        create("release") {
            storeFile = file(env.getProperty("KEY_STORE_FILE"))
            storePassword = env.getProperty("KEY_STORE_PASSWORD")
            keyAlias = env.getProperty("KEY_STORE_ALIAS")
            keyPassword = env.getProperty("KEY_PASSWORD")
        }
    }
    namespace = "com.samleatherdale.tripwatch.phone"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.samleatherdale.tripwatch"
        minSdk = 26
        targetSdk = 35
        versionCode = libs.versions.phoneVersionCode.map { it.toInt() }.get()
        versionName = libs.versions.phoneVersionName.get()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
                "../common/consumer-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            applicationIdSuffix = ".debug"
        }
    }

    flavorDimensions += "transitapi"
    productFlavors {
        create("lite") {
            dimension = "transitapi"
        }
        create("maps") {
            dimension = "transitapi"
            applicationIdSuffix = ".maps"
            versionNameSuffix = "-maps"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
        freeCompilerArgs += listOf(
            "-opt-in=kotlin.RequiresOptIn",
            "-opt-in=com.google.android.horologist.annotations.ExperimentalHorologistApi",
        )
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
}

dependencies {
    implementation(libs.bundles.shared)
    implementation(platform(libs.kotlin.bom))
    implementation(project(":common"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.browser)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.icons)
    implementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.wear.remote.interactions)
    implementation(platform(libs.firebase.bom))
    implementation(libs.google.firebase.analytics)
    implementation(libs.google.firebase.crashlytics)
    implementation(libs.horologist.datalayer.phone)
    implementation(libs.play.services.code.scanner)
    implementation(libs.play.services.location)

    // Tests
    testImplementation(kotlin("test"))
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}