package target;

import java.util.ArrayList;
import java.util.List;
import moxy.MvpPresenter;
import moxy.PresenterBinder;
import moxy.presenter.PresenterField;
import presenter.EmptyViewPresenter;

public class ParentTarget$$PresentersBinder extends PresenterBinder<ParentTarget> {
    public List<PresenterField<? super ParentTarget>> getPresenterFields() {
        List<PresenterField<? super ParentTarget>> presenters = new ArrayList<>(1);

        presenters.add(new ParentPresenterBinder());

        return presenters;
    }

    public class ParentPresenterBinder extends PresenterField<ParentTarget> {
        public ParentPresenterBinder() {
            super("parentPresenter", null, EmptyViewPresenter.class);
        }

        @Override
        public void bind(ParentTarget target, MvpPresenter presenter) {
            target.parentPresenter = (EmptyViewPresenter) presenter;
        }

        @Override
        public MvpPresenter<?> providePresenter(ParentTarget delegated) {
            return new EmptyViewPresenter();
        }
    }
}
