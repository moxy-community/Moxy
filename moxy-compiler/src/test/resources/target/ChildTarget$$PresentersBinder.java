package target;

import java.util.ArrayList;
import java.util.List;
import moxy.MvpPresenter;
import moxy.PresenterBinder;
import moxy.presenter.PresenterField;
import presenter.EmptyViewPresenter;

public class ChildTarget$$PresentersBinder extends PresenterBinder<ChildTarget> {
    public List<PresenterField<? super ChildTarget>> getPresenterFields() {
        List<PresenterField<? super ChildTarget>> presenters = new ArrayList<>(1);

        presenters.add(new ChildPresenterBinder());
        presenters.addAll(new ParentTarget$$PresentersBinder().getPresenterFields());

        return presenters;
    }

    public class ChildPresenterBinder extends PresenterField<ChildTarget> {
        public ChildPresenterBinder() {
            super("childPresenter", null, EmptyViewPresenter.class);
        }

        @Override
        public void bind(ChildTarget target, MvpPresenter presenter) {
            target.childPresenter = (EmptyViewPresenter) presenter;
        }

        @Override
        public MvpPresenter<?> providePresenter(ChildTarget delegated) {
            return new EmptyViewPresenter();
        }
    }
}
