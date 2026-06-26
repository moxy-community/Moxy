package moxy.compiler.ksp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ViewDiagnosticsTest {

    @Test
    fun superinterfaceStrategyClashReportsError() {
        val result = compileWithKsp(
            """
            package sample

            import moxy.InjectViewState
            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.viewstate.strategy.alias.AddToEndSingle
            import moxy.viewstate.strategy.alias.OneExecution

            interface ViewA : MvpView {
                @OneExecution fun someFun(bird: String)
            }

            interface ViewB : MvpView {
                @AddToEndSingle fun someFun(dog: String)
            }

            interface ExtendBothViews : ViewA, ViewB

            @InjectViewState
            class ExtendBothPresenter : MvpPresenter<ExtendBothViews>()
            """
        )
        assertTrue(result.messages, result.messages.contains("Strategy clash in superinterfaces of ExtendBothViews"))
    }

    @Test
    fun superinterfaceClashOverriddenSucceeds() {
        val result = compileWithKsp(
            """
            package sample

            import moxy.InjectViewState
            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.viewstate.strategy.OneExecutionStateStrategy
            import moxy.viewstate.strategy.StateStrategyType
            import moxy.viewstate.strategy.alias.AddToEnd
            import moxy.viewstate.strategy.alias.AddToEndSingle

            interface ViewA : MvpView {
                @AddToEnd fun someFun()
            }

            interface ViewB : MvpView {
                @AddToEndSingle fun someFun()
            }

            @StateStrategyType(OneExecutionStateStrategy::class)
            interface SomeView : ViewA, ViewB {
                override fun someFun()
            }

            @InjectViewState
            class SomePresenter : MvpPresenter<SomeView>()
            """
        )
        assertFalse(result.messages, result.messages.contains("Strategy clash"))
    }

    @Test
    fun moreThanOneStrategyOnMethodReportsError() {
        val result = compileWithKsp(
            """
            package sample

            import moxy.InjectViewState
            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.viewstate.strategy.AddToEndSingleStrategy
            import moxy.viewstate.strategy.StateStrategyType
            import moxy.viewstate.strategy.alias.OneExecution

            interface SampleView : MvpView {
                @OneExecution
                @StateStrategyType(AddToEndSingleStrategy::class)
                fun show()
            }

            @InjectViewState
            class SamplePresenter : MvpPresenter<SampleView>()
            """
        )
        assertTrue(result.messages, result.messages.contains("There's more than one state strategy type defined for method"))
    }

    @Test
    fun moreThanOneStrategyOnInterfaceReportsError() {
        val result = compileWithKsp(
            """
            package sample

            import moxy.InjectViewState
            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.viewstate.strategy.AddToEndSingleStrategy
            import moxy.viewstate.strategy.StateStrategyType
            import moxy.viewstate.strategy.alias.OneExecution

            @OneExecution
            @StateStrategyType(AddToEndSingleStrategy::class)
            interface SampleView : MvpView {
                @OneExecution fun show()
            }

            @InjectViewState
            class SamplePresenter : MvpPresenter<SampleView>()
            """
        )
        assertTrue(result.messages, result.messages.contains("There's more than one state strategy type defined for 'SampleView'"))
    }

    @Test
    fun nonVoidMethodReportsError() {
        val result = compileWithKsp(
            """
            package sample

            import moxy.InjectViewState
            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.viewstate.strategy.alias.AddToEndSingle

            @AddToEndSingle
            interface SampleView : MvpView {
                fun show(): String
            }

            @InjectViewState
            class SamplePresenter : MvpPresenter<SampleView>()
            """
        )
        assertTrue(result.messages, result.messages.contains("contains non-void method"))
    }
}
