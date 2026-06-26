const val kotlinVersion = "2.4.0"
const val kspVersion = "2.3.9"

object Versions {
    const val kotlin = kotlinVersion
}

object Deps {

    const val android = "com.google.android:android:1.6_r2"
    const val javapoet = "com.squareup:javapoet:1.13.0"
    const val ksp = "com.google.devtools.ksp:symbol-processing-api:$kspVersion"
    const val junit = "junit:junit:4.13.2"
    const val mockito = "org.mockito:mockito-core:4.11.0"
    const val truth = "com.google.truth:truth:1.4.2"
    const val compiletesting = "com.google.testing.compile:compile-testing:0.21.0"
    const val kctfork = "dev.zacsweers.kctfork:ksp:0.13.0"
    const val asm = "org.ow2.asm:asm:9.7"
    const val asmUtil = "org.ow2.asm:asm-util:9.7"
    const val autoservice = "com.google.auto.service:auto-service:1.1.1"
    const val autocommon = "com.google.auto:auto-common:1.2.2"
    const val kotlinStdlibForCompiler = "org.jetbrains.kotlin:kotlin-stdlib:$kotlinVersion"
    const val coroutines = "org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1"
    const val coroutinesTest = "org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1"
    const val gradleIncapHelperAnnotations = "net.ltgt.gradle.incap:incap:1.0.0"
    const val gradleIncapHelperProcessor = "net.ltgt.gradle.incap:incap-processor:1.0.0"
}
