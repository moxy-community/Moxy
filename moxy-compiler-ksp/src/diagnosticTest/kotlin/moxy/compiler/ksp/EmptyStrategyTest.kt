package moxy.compiler.ksp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmptyStrategyTest {

    private val noStrategyView = """
        package sample

        import moxy.InjectViewState
        import moxy.MvpPresenter
        import moxy.MvpView

        interface SampleView : MvpView {
            fun show()
        }

        @InjectViewState
        class SamplePresenter : MvpPresenter<SampleView>()
    """

    @Test
    fun reportsErrorByDefault() {
        val result = compileWithKsp(noStrategyView)
        assertTrue(result.messages, result.messages.contains(EMPTY_STRATEGY_MESSAGE))
    }

    @Test
    fun disableEmptyStrategyCheckSuppressesError() {
        val result = compileWithKsp(noStrategyView, mapOf("disableEmptyStrategyCheck" to "true"))
        assertFalse(result.messages, result.messages.contains(EMPTY_STRATEGY_MESSAGE))
        assertNotNull(result.generatedFile("SampleView\$\$State.java"))
    }

    @Test
    fun defaultMoxyStrategyIsUsedForGeneration() {
        val result = compileWithKsp(
            noStrategyView,
            mapOf(
                "disableEmptyStrategyCheck" to "true",
                "defaultMoxyStrategy" to "moxy.viewstate.strategy.OneExecutionStateStrategy"
            )
        )
        val state = result.generatedFile("SampleView\$\$State.java")!!.readText()
        assertTrue(state, state.contains("OneExecutionStateStrategy"))
    }

    @Test
    fun unknownDefaultMoxyStrategyReportsError() {
        val result = compileWithKsp(noStrategyView, mapOf("defaultMoxyStrategy" to "com.example.NoSuchStrategy"))
        assertTrue(result.messages, result.messages.contains("Unable to parse option 'defaultMoxyStrategy'"))
    }

    @Test
    fun enableEmptyStrategyHelperGeneratesHelperWithoutError() {
        val result = compileWithKsp(noStrategyView, mapOf("enableEmptyStrategyHelper" to "true"))
        assertFalse(result.messages, result.messages.contains(EMPTY_STRATEGY_MESSAGE))
        assertNotNull("EmptyStrategyHelper.java was not generated", result.generatedFile("EmptyStrategyHelper.java"))
    }

    private companion object {
        const val EMPTY_STRATEGY_MESSAGE = "A View method has no strategy!"
    }
}
