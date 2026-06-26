package moxy.compiler.ksp

import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Corner cases where KSP (reading Kotlin directly) could diverge from KAPT (which read normalized Java
 * stubs). Type cases assert the generated $$State COMPILES — a matching override proves the JVM signature
 * (package, wildcards, arity) was reproduced. Discovery cases assert the $$State is GENERATED — a missing
 * one compiles green (loaded by name at runtime) and only fails later, so compilation cannot catch it.
 */
class DiscrepancyProbeTest {

    @Test
    fun wildcardProjectionCompiles() {
        // Kotlin projects declaration-site variance into Java wildcards; the override must repeat them.
        assertViewCompiles(
            """
            interface Item                                                      // non-final -> 'out' adds '? extends'
            class Value                                                         // final -> 'out' adds no wildcard

            interface WildcardsView : MvpView {
                @AddToEndSingle fun useSiteOut(items: List<out Number>)         // ? extends Number
                @AddToEndSingle fun star(items: List<*>)                        // ?
                @AddToEndSingle fun declSiteCovariance(items: List<Item>)       // ? extends Item (List<out E>)
                @AddToEndSingle fun functionVariance(updater: (Value) -> Value) // Function1<? super Value, Value>
                @AddToEndSingle fun nested(data: Map<String, List<Item>>)       // wildcards at every level
                @AddToEndSingle fun forced(items: List<@JvmWildcard String>)    // ? extends String (forced)
                @AddToEndSingle @JvmSuppressWildcards fun suppressed(items: List<Item>) // List<Item>, no wildcard
            }

            @InjectViewState
            class WildcardsPresenter : MvpPresenter<WildcardsView>()
            """
        )
    }

    @Test
    fun typeMappingCompiles() {
        // Kotlin types that do not map 1:1 to Java: function types, concrete collections, arrays, nullable
        // arguments, typealiases, generic bounds, varargs, default values, and inherited generic view methods.
        assertViewCompiles(
            """
            import java.io.Serializable

            typealias Callback = (Int) -> Unit

            interface BaseGenericView<T> : MvpView {
                @AddToEndSingle fun bind(item: T)                              // T substituted to String below
            }

            interface MappingView : BaseGenericView<String> {
                @AddToEndSingle fun functional(callback: Callback)             // kotlin.jvm.functions.Function1
                @AddToEndSingle fun concrete(map: HashMap<String, Int>)        // java.util.HashMap
                @AddToEndSingle fun grid(rows: Array<Array<String>>)          // String[][]
                @AddToEndSingle fun nullable(items: List<String?>, counts: Map<String, Int?>)
                @AddToEndSingle fun varargs(vararg values: Int)                // int...
                @AddToEndSingle fun <T> bounded(value: T) where T : Comparable<T>, T : Serializable
                @AddToEndSingle fun defaulted(message: String, retry: Boolean = false)
            }

            @InjectViewState
            class MappingPresenter : MvpPresenter<MappingView>()
            """
        )
    }

    @Test
    fun mixedKotlinJavaViewHierarchyCompiles() {
        // A Kotlin view extending a Java view interface must inherit the Java method, else $$State stays abstract.
        val javaBase = SourceFile.java(
            "JavaBaseView.java",
            """
            package sample;

            import moxy.MvpView;
            import moxy.viewstate.strategy.AddToEndSingleStrategy;
            import moxy.viewstate.strategy.StateStrategyType;

            public interface JavaBaseView extends MvpView {
                @StateStrategyType(AddToEndSingleStrategy.class)
                void showFromJava(String message);
            }
            """.trimIndent()
        )
        val kotlin = SourceFile.kotlin(
            "Mixed.kt",
            """
            package sample

            import moxy.InjectViewState
            import moxy.MvpPresenter
            import moxy.viewstate.strategy.alias.AddToEndSingle

            interface KotlinView : JavaBaseView {
                @AddToEndSingle fun showFromKotlin()
            }

            @InjectViewState
            class MixedPresenter : MvpPresenter<KotlinView>()
            """.trimIndent()
        )
        val result = compileWithKsp(listOf(javaBase, kotlin))
        assertEquals(result.messages, KotlinCompilation.ExitCode.OK, result.exitCode)
    }

    @Test
    fun customStrategyAliasResolves() {
        // A user-defined annotation meta-annotated with @StateStrategyType must resolve like the built-in aliases.
        // Compilation would not catch a wrong strategy, so assert the resolved strategy in the generated source.
        val result = compileWithKsp(
            """
            package sample

            import moxy.InjectViewState
            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.viewstate.strategy.AddToEndSingleStrategy
            import moxy.viewstate.strategy.StateStrategyType

            @StateStrategyType(AddToEndSingleStrategy::class)
            annotation class MyStrategy

            interface AliasView : MvpView {
                @MyStrategy fun render()
            }

            @InjectViewState
            class AliasPresenter : MvpPresenter<AliasView>()
            """
        )
        val state = result.generatedFile("AliasView\$\$State.java")?.readText()
            ?: throw AssertionError("AliasView\$\$State not generated:\n${result.messages}")
        assertTrue(state, state.contains("AddToEndSingleStrategy"))
    }

    @Test
    fun latentDiscoveryGeneratesViewStates() {
        // A presenter reachable only through a generic base, a nested class, or a typealias base must still be
        // discovered. A missing $$State compiles green (loaded by name) and fails only at runtime.
        val result = compileWithKsp(
            """
            package sample

            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.viewstate.strategy.alias.AddToEndSingle

            open class BasePresenter<T : MvpView> : MvpPresenter<T>()
            typealias AliasBase<V> = MvpPresenter<V>

            interface GenericBaseView : MvpView { @AddToEndSingle fun a() }
            class GenericBasePresenter : BasePresenter<GenericBaseView>()

            interface NestedView : MvpView { @AddToEndSingle fun b() }
            class Outer { class NestedPresenter : BasePresenter<NestedView>() }

            interface AliasedView : MvpView { @AddToEndSingle fun c() }
            class AliasedPresenter : AliasBase<AliasedView>()

            class Holder { interface DeepView : MvpView { @AddToEndSingle fun d() } }
            class DeepPresenter : MvpPresenter<Holder.DeepView>()
            """
        )
        val missing = listOf(
            "GenericBaseView\$\$State.java",
            "NestedView\$\$State.java",
            "AliasedView\$\$State.java",
            "Holder\$DeepView\$\$State.java"
        ).filter { result.generatedFile(it) == null }
        assertTrue("Missing generated ViewState(s): $missing\n${result.messages}", missing.isEmpty())
    }

    @Test
    fun multipleInjectPresenterFieldsKeepOrder() {
        val result = compileWithKsp(
            """
            package sample

            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.presenter.InjectPresenter

            interface FirstView : MvpView
            interface SecondView : MvpView
            class FirstPresenter : MvpPresenter<FirstView>()
            class SecondPresenter : MvpPresenter<SecondView>()

            class MultiTarget : FirstView, SecondView {
                @JvmField @InjectPresenter var first: FirstPresenter? = null
                @JvmField @InjectPresenter var second: SecondPresenter? = null
            }
            """
        )
        val binder = result.generatedFile("MultiTarget\$\$PresentersBinder.java")?.readText()
            ?: throw AssertionError("binder not generated:\n${result.messages}")
        assertTrue(binder, binder.indexOf("FirstBinder") in 0 until binder.indexOf("SecondBinder"))
    }

    private fun assertViewCompiles(viewAndPresenter: String) {
        val result = compileWithKsp(
            """
            package sample

            import moxy.InjectViewState
            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.viewstate.strategy.alias.AddToEndSingle
            $viewAndPresenter
            """
        )
        assertEquals(result.messages, KotlinCompilation.ExitCode.OK, result.exitCode)
    }
}
