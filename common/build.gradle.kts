import com.android.build.api.variant.BuildConfigField
import com.google.protobuf.gradle.proto
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.tasks.AbstractCopyTask
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.google.protobuf)
    alias(libs.plugins.openapi.generator)
}

val envFile = rootProject.file("env.properties")
val env = Properties().apply {
    FileInputStream(envFile).use(::load)
}

val apiKey: String = env.getProperty("API_KEY")

val mapsProps = Properties().apply {
    listOf(rootProject.file("maps.properties"), rootProject.file("local.properties"))
        .firstOrNull { it.exists() }
        ?.let { FileInputStream(it).use(::load) }
}
val mapsApiKey: String = mapsProps.getProperty("MAPS_API_KEY", "").trim().trim('"')

val openApiSpecs = mapOf(
    "tfnsw" to "${projectDir}/src/main/openapi/trip-planner.yaml",
    "maps" to "${projectDir}/src/maps/openapi/google-maps-platform-openapi3.yml"
)

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        optIn.add("kotlinx.serialization.ExperimentalSerializationApi")
    }
}

android {
    namespace = "com.samleatherdale.tripwatch.common"
    compileSdk = 37

    lint {
        targetSdk = 37
    }
    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
    flavorDimensions += "transitapi"
    productFlavors {
        create("lite") {
            dimension = "transitapi"
        }
        create("maps") {
            dimension = "transitapi"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

openApiValidate {
    inputSpec.set("${projectDir}/src/main/openapi/trip-planner.yaml")
    recommend.set(true)
}

// Generate multiple specs: https://github.com/OpenAPITools/openapi-generator/issues/5571
// Built-in Kotlin only accepts generated sources through the variant API, and
// OpenAPI's outputDir is a String property, so copy the Kotlin tree into a
// DirectoryProperty the variant can depend on.
val openApiSourceTasks = openApiSpecs.map { (pkg, spec) ->
    val pkgName = "org.openapitools.client.$pkg"
    val generateTask =
        tasks.register<org.openapitools.generator.gradle.plugin.tasks.GenerateTask>("openApiGenerate_$pkg") {
            generatorName.set("kotlin")
            cleanupOutput.set(true)
            apiPackage.set(pkgName)
            packageName.set(pkgName)
            inputSpec.set(spec)
            outputDir.set(
                layout.buildDirectory.dir("generated/openapi/$pkg").map { it.asFile.path }
            )
            configOptions.set(
                mapOf(
                    "apiSuffix" to "",
                    "packageName" to pkgName,
                    "library" to "jvm-retrofit2",
                    "idea" to "true",
                    "useCoroutines" to "true",
                    "serializationLibrary" to "kotlinx_serialization",
                    "sourceFolder" to "src/main/kotlin"
                )
            )
        }
    val syncTask = tasks.register<OpenApiKotlinSources>("syncOpenApiSources_$pkg") {
        dependsOn(generateTask)
        generatedKotlin.set(layout.buildDirectory.dir("generated/openapi/$pkg/src/main/kotlin"))
        kotlinSources.set(layout.buildDirectory.dir("generated/openapi-sources/$pkg"))
    }
    pkg to syncTask
}.toMap()

androidComponents {
    onVariants { variant ->
        variant.buildConfigFields?.put(
            "API_KEY",
            BuildConfigField(
                type = "String",
                value = apiKey,
                comment = "TfNSW Open Data API key",
            ),
        )
        variant.sources.kotlin?.addGeneratedSourceDirectory(
            openApiSourceTasks.getValue("tfnsw")
        ) { it.kotlinSources }
        if (variant.productFlavors.any { it.second == "maps" }) {
            variant.buildConfigFields?.put(
                "MAPS_API_KEY",
                BuildConfigField(
                    type = "String",
                    value = "\"$mapsApiKey\"",
                    comment = "Google Maps API key",
                ),
            )
            variant.sources.kotlin?.addGeneratedSourceDirectory(
                openApiSourceTasks.getValue("maps")
            ) { it.kotlinSources }
        }
    }
}

// Gradle 9 fails Copy tasks that see the same proto twice. Flavor source sets
// inherit src/main/proto, so the file is packaged once from main and again
// from the flavor. The copies are identical.
tasks.withType<AbstractCopyTask>().configureEach {
    if (name.contains("ProtoResources")) {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
}

protobuf {
    protoc {
        // Download from repositories
        artifact = "com.google.protobuf:protoc:${libs.versions.protobuf.get()}"
    }

    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("java") {
                    option("lite")
                }
            }
        }
    }
}

abstract class OpenApiKotlinSources : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val generatedKotlin: DirectoryProperty

    @get:OutputDirectory
    abstract val kotlinSources: DirectoryProperty

    @TaskAction
    fun copySources() {
        val dest = kotlinSources.get().asFile
        dest.deleteRecursively()
        val src = generatedKotlin.get().asFile
        if (src.exists()) {
            src.copyRecursively(dest)
        } else {
            dest.mkdirs()
        }
    }
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    implementation(platform(libs.kotlin.bom))
    implementation(libs.bundles.shared)
    implementation(libs.retrofit.protobuf) {
        isTransitive = false
    }

    "mapsImplementation"(libs.google.maps.places)
    "mapsImplementation"(libs.google.maps.places.ktx)

    // Tests
    testImplementation(kotlin("test"))
    testImplementation(composeBom)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(composeBom)
}