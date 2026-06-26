package view

import moxy.InjectViewState
import moxy.MvpPresenter
import moxy.MvpView
import moxy.viewstate.strategy.AddToEndSingleStrategy
import moxy.viewstate.strategy.OneExecutionStateStrategy
import moxy.viewstate.strategy.SingleStateStrategy
import moxy.viewstate.strategy.StateStrategyType
import moxy.viewstate.strategy.alias.AddToEndSingle
import moxy.viewstate.strategy.alias.OneExecution
import moxy.viewstate.strategy.alias.Skip
import java.io.Serializable

interface EmptyView : MvpView

interface SimpleView : MvpView {
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun testEvent()
}

@StateStrategyType(AddToEndSingleStrategy::class)
interface StrategiesView : MvpView {

    @StateStrategyType(SingleStateStrategy::class)
    fun singleState()

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun oneExecution()

    fun withoutStrategy()
}

interface OverloadingView : MvpView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun method(string: String)

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun method(number: Int)

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun method(`object`: Any)
}

interface GenericView<T> : MvpView {
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun testEvent(param: T)
}

interface GenericWithExtendsView<T : Serializable> : MvpView {
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun testEvent(param: T)
}

interface GenericMethodsView : MvpView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun <T> generic(param: T)

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun <T : Number> genericWithExtends(param: T)
}

interface ExtendsOfGenericView : GenericWithExtendsView<Serializable>

@AddToEndSingle
interface AliasView : MvpView {

    @OneExecution
    fun oneExecution()

    @Skip
    fun skip()

    fun inheritedFromInterface()
}

interface TypesView : MvpView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun withList(items: List<String>)

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun withMap(map: Map<String, Int>)

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun withArray(values: Array<String>)

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun withPrimitiveArray(numbers: IntArray)
}

interface GenericBaseView : MvpView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun render(value: Int)
}

interface KeywordParamView : MvpView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun itemMoved(old: Int, new: Int)
}

@InjectViewState
class EmptyViewPresenter : MvpPresenter<EmptyView>()

@InjectViewState
class SimpleViewPresenter : MvpPresenter<SimpleView>()

@InjectViewState
class StrategiesViewPresenter : MvpPresenter<StrategiesView>()

@InjectViewState
class OverloadingViewPresenter : MvpPresenter<OverloadingView>()

@InjectViewState
class GenericViewPresenter : MvpPresenter<GenericView<Any>>()

@InjectViewState
class GenericWithExtendsViewPresenter : MvpPresenter<GenericWithExtendsView<Serializable>>()

@InjectViewState
class GenericMethodsViewPresenter : MvpPresenter<GenericMethodsView>()

@InjectViewState
class ExtendsOfGenericViewPresenter : MvpPresenter<ExtendsOfGenericView>()

@InjectViewState
class AliasViewPresenter : MvpPresenter<AliasView>()

@InjectViewState
class TypesViewPresenter : MvpPresenter<TypesView>()

open class BaseTestPresenter<T : MvpView?> : MvpPresenter<T>()

class GenericBasePresenter : BaseTestPresenter<GenericBaseView>()

@InjectViewState
class KeywordParamViewPresenter : MvpPresenter<KeywordParamView>()
