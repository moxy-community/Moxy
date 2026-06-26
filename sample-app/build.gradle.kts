plugins {
    id("com.android.application")
    id("com.google.devtools.ksp")
    id("kotlinx-serialization")
    id("dagger.hilt.android.plugin")
}

repositories {
    google()
    mavenCentral()
}

android {
    namespace = "moxy.sample"
    compileSdk = 34

    defaultConfig {
        applicationId = "moxy.sample"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("release") {
            keyAlias = "Moxy"
            keyPassword = "MoxyRelease"
            storePassword = "MoxyRelease"
            storeFile = file("DemoReleaseKeystore")
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.txt")
        }
    }

    buildFeatures {
        viewBinding = true
    }

    // we've placed source code in "kotlin folder" but you don't have to do that.
    sourceSets {
        getByName("main") {
            java.srcDir("src/main/kotlin")
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true

        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    packaging {
        resources.excludes.add("META-INF/*.kotlin_module")
    }
}

ksp {
    arg("disableEmptyStrategyCheck", "false")
    arg("enableEmptyStrategyHelper", "true")
    arg("defaultMoxyStrategy", "moxy.viewstate.strategy.AddToEndSingleStrategy")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.add("-Xjvm-default=all")
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_1_8)
    }
}

dependencies {
    // Kotlin
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    // AndroidX
    implementation("androidx.appcompat:appcompat:1.6.1")

    // AndroidX KTX
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-common-java8:2.7.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // Material Design
    implementation("com.google.android.material:material:1.11.0")

    // HTTP client
    implementation("io.ktor:ktor-client-android:2.3.11")
    implementation("io.ktor:ktor-client-content-negotiation:2.3.11")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.11")

    // Image loader
    implementation("io.coil-kt:coil:2.6.0")

    implementation("com.google.dagger:hilt-android:2.60")
    ksp("com.google.dagger:hilt-android-compiler:2.60")

    // java.time and other stuff without third-party libraries
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    // Moxy
    // uncomment to test library from local sources
    implementation(project(":moxy-androidx"))
    implementation(project(":moxy-ktx"))
    ksp(project(":moxy-compiler-ksp"))

    // uncomment to test library from maven
//    val moxyVersion = "2.2.3"
//    implementation("com.github.moxy-community:moxy-androidx:$moxyVersion")
//    implementation("com.github.moxy-community:moxy-ktx:$moxyVersion")
//    ksp("com.github.moxy-community:moxy-compiler-ksp:$moxyVersion")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.2.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}
