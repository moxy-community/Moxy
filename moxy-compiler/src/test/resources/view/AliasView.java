package view;

import moxy.MvpView;
import moxy.viewstate.strategy.alias.AddToEndSingle;
import moxy.viewstate.strategy.alias.OneExecution;
import moxy.viewstate.strategy.alias.Skip;

@AddToEndSingle
public interface AliasView extends MvpView {

    @OneExecution
    void oneExecution();

    @Skip
    void skip();

    void inheritedFromInterface();
}
