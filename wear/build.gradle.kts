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
    namespace = "com.samleatherdale.tripwatch.wear"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.samleatherdale.tripwatch"
        minSdk = 26
        targetSdk = 34
        versionCode = libs.versions.wearVersionCode.map { it.toInt() }.get()
        versionName = libs.versions.wearVersionName.get()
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
        isCoreLibraryDesugaringEnabled = true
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
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    implementation(libs.bundles.shared)
    implementation(platform(libs.kotlin.bom))
    implementation(project(":common"))
    implementation(libs.retrofit.protobuf) {
        isTransitive = false
    }
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.icons)
    implementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.wear)
    implementation(libs.androidx.wear.compose.material)
    implementation(libs.androidx.wear.compose.foundation)
    implementation(libs.androidx.wear.compose.navigation)
    implementation(libs.androidx.wear.protolayout)
    implementation(libs.androidx.wear.protolayout.expression)
    implementation(libs.androidx.wear.protolayout.material)
    implementation(libs.androidx.wear.remote.interactions)
    implementation(libs.androidx.wear.tiles.material)
    implementation(libs.androidx.wear.tiles.tooling.preview)
    implementation(libs.androidx.wear.tooling.preview)
    implementation(libs.androidx.wear.watchface.complications)
    implementation(libs.androidx.work)
    implementation(libs.play.services.location)
    implementation(libs.horologist.composables)
    implementation(libs.horologist.compose.layout)
    implementation(libs.horologist.compose.tools)
    implementation(libs.horologist.datalayer.watch)
    implementation(libs.horologist.tiles)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)

    // Tests
    testImplementation(kotlin("test"))
    testImplementation(libs.junit)
    testImplementation(libs.mockK)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.compose.ui.test)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // https://developer.android.com/training/wearables/tiles/preview
    debugImplementation(libs.androidx.wear.tiles.tooling)
}
