package moxy.compiler.ksp

import com.tschuchort.compiletesting.KotlinCompilation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class KspSmokeTest {

    @Test
    fun generatesViewState() {
        val result = compileWithKsp(
            """
            package sample

            import moxy.InjectViewState
            import moxy.MvpPresenter
            import moxy.MvpView
            import moxy.viewstate.strategy.alias.AddToEndSingle

            @AddToEndSingle
            interface SampleView : MvpView {
                fun show()
            }

            @InjectViewState
            class SamplePresenter : MvpPresenter<SampleView>()
            """
        )

        assertEquals(result.messages, KotlinCompilation.ExitCode.OK, result.exitCode)
        assertNotNull("SampleView\$\$State.java was not generated", result.generatedFile("SampleView\$\$State.java"))
    }
}
