plugins {
    id("com.android.library")
    id("com.vanniktech.maven.publish")
}

android {
    namespace = "com.github.moxy_community.moxy.material"
    compileSdk = 34

    defaultConfig {
        minSdk = 21

        consumerProguardFiles("../moxy/src/main/resources/META-INF/proguard/moxy.pro")
    }

    buildFeatures {
        buildConfig = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    api(project(":moxy"))
    compileOnly(Deps.android)

    compileOnly(project(":stub-androidx"))
    compileOnly(project(":stub-material"))
}
