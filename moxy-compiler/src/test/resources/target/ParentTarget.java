package target;

import moxy.presenter.InjectPresenter;
import presenter.EmptyViewPresenter;
import view.EmptyView;

public class ParentTarget implements EmptyView {
    @InjectPresenter
    EmptyViewPresenter parentPresenter;
}
