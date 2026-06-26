package view.strategies_inheritance

import moxy.InjectViewState
import moxy.MvpPresenter

@InjectViewState
class ParentViewPresenter : MvpPresenter<ParentView>()

@InjectViewState
class ChildViewPresenter : MvpPresenter<ChildView>()
