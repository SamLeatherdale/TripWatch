import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics.plugin)
}

val signingProps = Properties().apply {
    listOf(rootProject.file("env.properties"), rootProject.file("signing.properties"))
        .filter { it.exists() }
        .forEach { file -> FileInputStream(file).use(::load) }
}
val keystoreFile = signingProps.getProperty("KEY_STORE_FILE")?.takeIf { it.isNotBlank() }

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        optIn.add("kotlin.RequiresOptIn")
        optIn.add("com.google.android.horologist.annotations.ExperimentalHorologistApi")
    }
}

android {
    signingConfigs {
        if (keystoreFile != null) {
            create("release") {
                storeFile = file(keystoreFile)
                storePassword = signingProps.getProperty("KEY_STORE_PASSWORD")
                keyAlias = signingProps.getProperty("KEY_STORE_ALIAS")
                keyPassword = signingProps.getProperty("KEY_PASSWORD")
            }
        }
    }
    namespace = "com.samleatherdale.tripwatch.wear"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.samleatherdale.tripwatch"
        minSdk = 26
        targetSdk = 37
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
            signingConfig = signingConfigs.findByName("release")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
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


    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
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
    implementation(libs.androidx.wear.protolayout.material3)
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
    testImplementation(composeBom)
    testImplementation(libs.junit)
    testImplementation(libs.mockK)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(composeBom)
    androidTestImplementation(libs.androidx.compose.ui.test)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // https://developer.android.com/training/wearables/tiles/preview
    debugImplementation(libs.androidx.wear.tiles.tooling)
}
