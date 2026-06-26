package view;

import moxy.viewstate.MvpViewState;
import moxy.viewstate.ViewCommand;
import moxy.viewstate.strategy.AddToEndSingleStrategy;

public class GenericBaseView$$State extends MvpViewState<GenericBaseView> implements GenericBaseView {

    @Override
    public void render(int value) {
        RenderCommand renderCommand = new RenderCommand(value);
        viewCommands.beforeApply(renderCommand);

        if (hasNotView()) {
            return;
        }

        for (GenericBaseView view : views) {
            view.render(value);
        }

        viewCommands.afterApply(renderCommand);
    }

    public class RenderCommand extends ViewCommand<GenericBaseView> {

        public final int value;

        RenderCommand(int value) {
            super("render", AddToEndSingleStrategy.class);

            this.value = value;
        }

        @Override
        public void apply(GenericBaseView mvpView) {
            mvpView.render(value);
        }
    }
}
