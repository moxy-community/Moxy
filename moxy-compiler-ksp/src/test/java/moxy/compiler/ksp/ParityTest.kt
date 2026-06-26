package moxy.compiler.ksp

import com.google.testing.compile.CompilationSubject
import com.google.testing.compile.Compiler
import com.google.testing.compile.JavaFileObjects
import moxy.MvpProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.objectweb.asm.ClassReader
import org.objectweb.asm.util.TraceClassVisitor
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintWriter
import javax.tools.JavaFileObject

class ParityTest {

    private val goldensDir = File(System.getProperty("moxyGoldensDir"))
    private val generatedDir = File(System.getProperty("kspGeneratedDir"))

    @Test fun emptyView() = assertViewStateParity("EmptyView")

    @Test fun simpleView() = assertViewStateParity("SimpleView")

    @Test fun strategiesView() = assertViewStateParity("StrategiesView")

    @Test fun overloadingView() = assertViewStateParity("OverloadingView")

    @Test fun genericView() = assertViewStateParity("GenericView")

    @Test fun genericWithExtendsView() = assertViewStateParity("GenericWithExtendsView")

    @Test fun genericMethodsView() = assertViewStateParity("GenericMethodsView")

    @Test fun extendsOfGenericView() = assertViewStateParity("ExtendsOfGenericView")

    @Test fun aliasView() = assertViewStateParity("AliasView")

    @Test fun typesView() = assertViewStateParity("TypesView")

    @Test fun genericBaseView() = assertViewStateParity("GenericBaseView")

    @Test fun genericBasePresenterProvider() {
        val provider = generatedDir.walkTopDown()
            .firstOrNull { it.name == "GenericBasePresenter${MvpProcessor.VIEW_STATE_PROVIDER_SUFFIX}.java" }
        assertNotNull("GenericBasePresenter${MvpProcessor.VIEW_STATE_PROVIDER_SUFFIX} was not generated", provider)
    }

    @Test fun parentView() = assertParity("view/strategies_inheritance", "ParentView", MvpProcessor.VIEW_STATE_SUFFIX)

    @Test fun childView() = assertParity("view/strategies_inheritance", "ChildView", MvpProcessor.VIEW_STATE_SUFFIX)

    @Test fun parameterNameClash() = assertCompiles("view/parameternameclash", "ParameterNameClashView")

    @Test fun keywordParam() = assertCompiles("view", "KeywordParamView")

    @Test fun nestedView() = assertCompiles("nestedview", "MyContract\$View")

    @Test fun simpleInjectPresenter() = assertBinderParity("SimpleInjectPresenterTarget")

    @Test fun simpleProvidePresenter() = assertBinderParity("SimpleProvidePresenterTarget")

    @Test fun genericPresenter() = assertBinderParity("GenericPresenterTarget")

    @Test fun tagPresenter() = assertBinderParity("TagPresenterTarget")

    @Test fun childTarget() = assertBinderParity("ChildTarget")

    private fun assertViewStateParity(view: String) = assertParity("view", view, MvpProcessor.VIEW_STATE_SUFFIX)

    private fun assertBinderParity(target: String) = assertParity("target", target, MvpProcessor.PRESENTER_BINDER_SUFFIX)

    private fun assertCompiles(packageName: String, simpleName: String) {
        val fileName = "$simpleName${MvpProcessor.VIEW_STATE_SUFFIX}.java"
        val generated = generatedDir.walkTopDown()
            .firstOrNull { it.name == fileName }
            ?.readText()
            ?: error("$fileName was not generated under $generatedDir")
        compile(packageName, simpleName, MvpProcessor.VIEW_STATE_SUFFIX, generated)
    }

    private fun assertParity(packageName: String, simpleName: String, suffix: String) {
        val fileName = "$simpleName$suffix.java"
        val generated = generatedDir.walkTopDown()
            .firstOrNull { it.name == fileName }
            ?.readText()
            ?: error("$fileName was not generated under $generatedDir")
        val golden = File(goldensDir, "$packageName/$fileName").readText()

        assertEquals(
            compile(packageName, simpleName, suffix, golden),
            compile(packageName, simpleName, suffix, generated)
        )
    }

    private fun compile(packageName: String, simpleName: String, suffix: String, source: String): Map<String, String> {
        val className = packageName.replace('/', '.') + ".$simpleName$suffix"
        val compilation = Compiler.javac().compile(JavaFileObjects.forSourceString(className, source))
        CompilationSubject.assertThat(compilation).succeeded()
        return compilation.generatedFiles()
            .filter { it.kind == JavaFileObject.Kind.CLASS && it.name.contains("$packageName/$simpleName$suffix") }
            .associate { it.name.substringAfterLast('/') to bytecode(it) }
    }

    private fun bytecode(file: JavaFileObject): String {
        val out = ByteArrayOutputStream()
        file.openInputStream().use {
            ClassReader(it).accept(TraceClassVisitor(PrintWriter(out)), ClassReader.SKIP_DEBUG)
        }
        return out.toString()
    }
}
