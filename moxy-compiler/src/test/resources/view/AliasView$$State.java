package view;

import moxy.viewstate.MvpViewState;
import moxy.viewstate.ViewCommand;
import moxy.viewstate.strategy.AddToEndSingleStrategy;
import moxy.viewstate.strategy.OneExecutionStateStrategy;
import moxy.viewstate.strategy.SkipStrategy;

public class AliasView$$State extends MvpViewState<AliasView> implements AliasView {

    @Override
    public void oneExecution() {
        OneExecutionCommand oneExecutionCommand = new OneExecutionCommand();
        viewCommands.beforeApply(oneExecutionCommand);

        if (hasNotView()) {
            return;
        }

        for (AliasView view : views) {
            view.oneExecution();
        }

        viewCommands.afterApply(oneExecutionCommand);
    }

    @Override
    public void skip() {
        SkipCommand skipCommand = new SkipCommand();
        viewCommands.beforeApply(skipCommand);

        if (hasNotView()) {
            return;
        }

        for (AliasView view : views) {
            view.skip();
        }

        viewCommands.afterApply(skipCommand);
    }

    @Override
    public void inheritedFromInterface() {
        InheritedFromInterfaceCommand inheritedFromInterfaceCommand = new InheritedFromInterfaceCommand();
        viewCommands.beforeApply(inheritedFromInterfaceCommand);

        if (hasNotView()) {
            return;
        }

        for (AliasView view : views) {
            view.inheritedFromInterface();
        }

        viewCommands.afterApply(inheritedFromInterfaceCommand);
    }

    public class OneExecutionCommand extends ViewCommand<AliasView> {

        OneExecutionCommand() {
            super("oneExecution", OneExecutionStateStrategy.class);
        }

        @Override
        public void apply(AliasView mvpView) {
            mvpView.oneExecution();
        }
    }

    public class SkipCommand extends ViewCommand<AliasView> {

        SkipCommand() {
            super("skip", SkipStrategy.class);
        }

        @Override
        public void apply(AliasView mvpView) {
            mvpView.skip();
        }
    }

    public class InheritedFromInterfaceCommand extends ViewCommand<AliasView> {

        InheritedFromInterfaceCommand() {
            super("inheritedFromInterface", AddToEndSingleStrategy.class);
        }

        @Override
        public void apply(AliasView mvpView) {
            mvpView.inheritedFromInterface();
        }
    }
}
