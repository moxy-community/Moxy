package moxy.compiler.ksp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BinderDiagnosticsTest {

    private val presenterAndView = """
        package sample

        import moxy.InjectViewState
        import moxy.MvpPresenter
        import moxy.MvpView
        import moxy.presenter.InjectPresenter
        import moxy.viewstate.strategy.alias.AddToEndSingle

        @AddToEndSingle
        interface SampleView : MvpView {
            fun show()
        }

        @InjectViewState
        class SamplePresenter : MvpPresenter<SampleView>()
    """

    @Test
    fun injectPresenterInNonViewReportsError() {
        val result = compileWithKsp(
            """
            $presenterAndView

            class NotAView {
                @JvmField
                @InjectPresenter
                var presenter: SamplePresenter? = null
            }
            """
        )
        assertTrue(
            result.messages,
            result.messages.contains("You can not use @InjectPresenter in a class that is not a View typed with target Presenter")
        )
    }

    @Test
    fun injectPresenterInViewSucceeds() {
        val result = compileWithKsp(
            """
            $presenterAndView

            class SampleTarget : SampleView {
                @JvmField
                @InjectPresenter
                var presenter: SamplePresenter? = null

                override fun show() {}
            }
            """
        )
        assertFalse(result.messages, result.messages.contains("is not a View typed with target Presenter"))
    }
}
