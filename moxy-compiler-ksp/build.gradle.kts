plugins {
    id("java")
    id("kotlin")
    id("com.google.devtools.ksp")
    id("com.vanniktech.maven.publish")
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

dependencies {
    implementation(project(":moxy"))

    implementation(Deps.kotlinStdlibForCompiler)
    implementation(Deps.javapoet)
    implementation(Deps.ksp)

    kspTest(project(":moxy-compiler-ksp"))
    testImplementation(Deps.compiletesting)
    testImplementation(Deps.asm)
    testImplementation(Deps.asmUtil)
    testImplementation(Deps.junit)
    testImplementation(Deps.truth)
}

val compilerJvmArgs = listOf(
    "--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.model=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED",
    "--add-opens=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED",
    "--add-opens=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED",
)

tasks.withType<Test>().configureEach {
    systemProperty("moxyGoldensDir", project(":moxy-compiler").file("src/test/resources").absolutePath)
    systemProperty("kspGeneratedDir", layout.buildDirectory.dir("generated/ksp/test").get().asFile.absolutePath)
    jvmArgs(compilerJvmArgs)
}

val diagnosticTest by sourceSets.creating {
    compileClasspath += sourceSets["main"].output
    runtimeClasspath += sourceSets["main"].output
}

configurations["diagnosticTestImplementation"].extendsFrom(configurations["testImplementation"])

dependencies {
    "diagnosticTestImplementation"(Deps.kctfork)
}

tasks.named<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>("compileDiagnosticTestKotlin") {
    compilerOptions {
        freeCompilerArgs.add("-opt-in=org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi")
    }
}

val diagnosticTestTask = tasks.register<Test>("diagnosticTest") {
    description = "Runs in-process KSP diagnostics tests via kctfork."
    group = "verification"
    testClassesDirs = diagnosticTest.output.classesDirs
    classpath = diagnosticTest.runtimeClasspath
    useJUnit()
    jvmArgs(compilerJvmArgs)
}

tasks.named("check") {
    dependsOn(diagnosticTestTask)
}
