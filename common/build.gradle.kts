import com.google.protobuf.gradle.proto

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.google.protobuf)
    alias(libs.plugins.openapi.generator)
}

kotlin {
    jvmToolchain(17)
}

android {
    namespace = "com.samleatherdale.tripwatch.common"
    compileSdk = 35

    lint {
        targetSdk = 35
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
        freeCompilerArgs += listOf(
            "-opt-in=kotlinx.serialization.ExperimentalSerializationApi"
        )
    }
    buildFeatures {
        compose = true
    }
    sourceSets {
        getByName("main") {
            java {
                srcDir(layout.buildDirectory.dir("/generated/openapi/src/main/kotlin")
                    .map { it.asFile.path })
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

openApiGenerate {
    generatorName.set("kotlin")
    inputSpec.set("${projectDir}/src/main/openapi/trip-planner.yaml")
    outputDir.set(layout.buildDirectory.dir("generated/openapi").map { it.asFile.path })
    cleanupOutput.set(false)
    configOptions.set(
        mapOf(
            "apiSuffix" to "TripPlannerApi",
            "library" to "jvm-retrofit2",
            "useCoroutines" to "true",
            "serializationLibrary" to "kotlinx_serialization",
            "sourceFolder" to "src/main/kotlin"
        )
    )
}

afterEvaluate {
    tasks.named("compileDebugKotlin") {
        dependsOn(tasks.named("openApiGenerate"))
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
    implementation(libs.bundles.shared)
    implementation(libs.retrofit.protobuf) {
        isTransitive = false
    }

    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}