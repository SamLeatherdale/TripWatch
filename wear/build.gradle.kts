import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics.plugin)
    alias(libs.plugins.roborazzi)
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
    androidResources {
        // Keep generateLocaleConfig unset/false so AGP does not replace the
        // manual locale_config.xml with locales discovered in library AARs.
        localeFilters += listOf(
            "en-rAU",
            "zh-rCN",
            "fr",
            "fr-rCA",
            "de",
            "el",
            "hi",
            "in",
            "it",
            "ja",
            "ko",
            "pt",
            "pt-rBR",
            "pt-rPT",
            "es",
            "es-rUS",
            "b+es+419",
            "th",
            "vi",
            "pa",
        )
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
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
    implementation(libs.androidx.compose.ui.tooling.preview)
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
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.compose.ui.test)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    androidTestImplementation(composeBom)
    androidTestImplementation(libs.androidx.compose.ui.test)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // https://developer.android.com/training/wearables/tiles/preview
    debugImplementation(libs.androidx.wear.tiles.tooling)
}

abstract class VerifyAapt2Resources : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val shrunkResources: RegularFileProperty

    @get:Internal
    abstract val sdkDirectory: DirectoryProperty

    @get:Input
    abstract val requiredSnippets: ListProperty<String>

    @get:OutputFile
    abstract val reportFile: RegularFileProperty

    @TaskAction
    fun verify() {
        val buildToolsDir = sdkDirectory.get().asFile.resolve("build-tools")
        val aapt2 = buildToolsDir.listFiles()
            ?.filter { it.isDirectory }
            ?.sortedByDescending { it.name }
            ?.flatMap { dir -> listOf(dir.resolve("aapt2"), dir.resolve("aapt2.exe")) }
            ?.firstOrNull { it.isFile }
            ?: error("Could not find aapt2 under $buildToolsDir")

        val process = ProcessBuilder(aapt2.absolutePath, "dump", "resources", shrunkResources.get().asFile.absolutePath)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        val exitCode = process.waitFor()
        check(exitCode == 0) { "aapt2 dump resources failed ($exitCode):\n$output" }

        val missing = requiredSnippets.get().filterNot { output.contains(it) }
        check(missing.isEmpty()) {
            "Missing required resources in ${shrunkResources.get().asFile.name} (check res/raw/keep.xml):\n" +
                missing.joinToString("\n") { " - $it" }
        }
        reportFile.get().asFile.apply {
            parentFile.mkdirs()
            writeText("Verified ${requiredSnippets.get().size} resource entries in ${shrunkResources.get().asFile.name}\n")
        }
    }
}

val verifyLiteReleaseResources = tasks.register<VerifyAapt2Resources>("verifyLiteReleaseResources") {
    dependsOn("minifyLiteReleaseWithR8")
    shrunkResources.set(
        layout.buildDirectory.file(
            "intermediates/shrunk_resources_proto_format/liteRelease/minifyLiteReleaseWithR8/shrunk-resources-proto-format-lite-release.ap_"
        )
    )
    sdkDirectory.set(androidComponents.sdkComponents.sdkDirectory)
    requiredSnippets.set(
        listOf(
            "array/android_wear_capabilities",
            "\"wear\"",
            "\"data_layer_app_helper_device_watch\"",
            "xml/complication_preview_absolute_departure",
            "xml/complication_preview_platform",
            "xml/complication_preview_relative_departure",
            "xml/complication_preview_transport_type",
            "xml/complication_preview_trip_progress",
            "drawable/tile_current_trip_preview",
            "drawable/tile_trip_list_preview",
        )
    )
    reportFile.set(layout.buildDirectory.file("reports/verify-resources/liteRelease.txt"))
}

tasks.matching { it.name == "assembleLiteRelease" || it.name == "bundleLiteRelease" }.configureEach {
    finalizedBy(verifyLiteReleaseResources)
}

tasks.withType<Test>().configureEach {
    // Pass an absolute path to -Ddocs.screenshot.dir so relative paths don't resolve per module.
    System.getProperty("docs.screenshot.dir")?.let { dir ->
        systemProperty("docs.screenshot.dir", dir)
        outputs.upToDateWhen { false }
    }
}

