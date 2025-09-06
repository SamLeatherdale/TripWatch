import com.google.protobuf.gradle.proto
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.google.maps.secrets)
    alias(libs.plugins.google.protobuf)
    alias(libs.plugins.openapi.generator)
}

val envFile = rootProject.file("env.properties")
val env = Properties().apply {
    load(FileInputStream(envFile))
}

val apiKey: String = env.getProperty("API_KEY")

val openApiSpecs = mapOf(
    "tfnsw" to "${projectDir}/src/main/openapi/trip-planner.yaml",
    "maps" to "${projectDir}/src/maps/openapi/google-maps-platform-openapi3.yml"
)

kotlin {
    jvmToolchain(21)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        optIn.add("kotlinx.serialization.ExperimentalSerializationApi")
    }
}

android {
    namespace = "com.samleatherdale.tripwatch.common"
    compileSdk = 36

    lint {
        targetSdk = 36
    }
    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField("String", "API_KEY", apiKey)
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
    buildFeatures {
        compose = true
    }
    sourceSets {
        getByName("main") {
            java {
                openApiSpecs.forEach { set ->
                    srcDir(
                        layout.buildDirectory.dir("generated/openapi/${set.key}/src/main/kotlin")
                            .map { it.asFile.path })
                }
            }
            proto {
                srcDir("src/main/proto")
            }
        }
    }
}

openApiValidate {
    inputSpec.set("${projectDir}/src/main/openapi/trip-planner.yaml")
    recommend.set(true)
}

// Generate multiple specs: https://github.com/OpenAPITools/openapi-generator/issues/5571
openApiSpecs.forEach { (pkg, spec) ->
    val pkgName = "org.openapitools.client.$pkg"
    val buildDir =
        layout.buildDirectory.dir("generated/openapi/${pkg}").map { it.asFile.path }
    tasks.register<org.openapitools.generator.gradle.plugin.tasks.GenerateTask>("openApiGenerate_$pkg") {
        generatorName.set("kotlin")
        cleanupOutput.set(true)
        apiPackage.set(pkgName)
        packageName.set(pkgName)
        inputSpec.set(spec)
        outputDir.set(buildDir)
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
}

afterEvaluate {
    listOf(
        "compileLiteDebugKotlin",
        "compileLiteReleaseKotlin",
        "compileMapsDebugKotlin",
        "compileMapsReleaseKotlin"
    ).forEach {
        tasks.named(it) {
            dependsOn(tasks.named("openApiGenerate_tfnsw"))
        }
    }
    listOf(
        "compileMapsDebugKotlin",
        "compileMapsReleaseKotlin"
    ).forEach {
        tasks.named(it) {
            dependsOn(tasks.named("openApiGenerate_maps"))
        }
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