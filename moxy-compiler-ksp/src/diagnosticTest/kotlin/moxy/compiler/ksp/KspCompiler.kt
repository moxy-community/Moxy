package moxy.compiler.ksp

import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.sourcesGeneratedBySymbolProcessor
import com.tschuchort.compiletesting.useKsp2
import java.io.File

fun compileWithKsp(
    source: String,
    options: Map<String, String> = emptyMap()
): JvmCompilationResult =
    compileWithKsp(listOf(SourceFile.kotlin("Sample.kt", source.trimIndent())), options)

fun compileWithKsp(
    sources: List<SourceFile>,
    options: Map<String, String> = emptyMap()
): JvmCompilationResult {
    return KotlinCompilation().apply {
        this.sources = sources
        useKsp2()
        configureKsp {
            symbolProcessorProviders.add(MvpKspProcessorProvider())
            processorOptions.putAll(options)
            withCompilation = true
        }
        inheritClassPath = true
    }.compile()
}

fun JvmCompilationResult.generatedFile(name: String): File? =
    sourcesGeneratedBySymbolProcessor.firstOrNull { it.name == name }
