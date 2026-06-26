package target;

import moxy.presenter.InjectPresenter;
import moxy.presenter.ProvidePresenterTag;
import presenter.EmptyViewPresenter;
import view.EmptyView;

public class TagPresenterTarget implements EmptyView {
    @InjectPresenter
    EmptyViewPresenter presenter;

    @ProvidePresenterTag(presenterClass = EmptyViewPresenter.class)
    String provideTag() {
        return "tag";
    }
}
