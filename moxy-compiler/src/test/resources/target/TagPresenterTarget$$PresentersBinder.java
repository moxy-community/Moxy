package target;

import java.util.ArrayList;
import java.util.List;
import moxy.MvpPresenter;
import moxy.PresenterBinder;
import moxy.presenter.PresenterField;
import presenter.EmptyViewPresenter;

public class TagPresenterTarget$$PresentersBinder extends PresenterBinder<TagPresenterTarget> {
    public List<PresenterField<? super TagPresenterTarget>> getPresenterFields() {
        List<PresenterField<? super TagPresenterTarget>> presenters = new ArrayList<>(1);

        presenters.add(new PresenterBinder());

        return presenters;
    }

    public class PresenterBinder extends PresenterField<TagPresenterTarget> {
        public PresenterBinder() {
            super("presenter", null, EmptyViewPresenter.class);
        }

        @Override
        public void bind(TagPresenterTarget target, MvpPresenter presenter) {
            target.presenter = (EmptyViewPresenter) presenter;
        }

        @Override
        public MvpPresenter<?> providePresenter(TagPresenterTarget delegated) {
            return new EmptyViewPresenter();
        }

        @Override
        public String getTag(TagPresenterTarget delegated) {
            return String.valueOf(delegated.provideTag());
        }
    }
}
