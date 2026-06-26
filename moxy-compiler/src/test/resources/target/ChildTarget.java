package target;

import moxy.presenter.InjectPresenter;
import presenter.EmptyViewPresenter;

public class ChildTarget extends ParentTarget {
    @InjectPresenter
    EmptyViewPresenter childPresenter;
}
