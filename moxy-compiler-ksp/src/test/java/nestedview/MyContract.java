package nestedview;

import moxy.MvpView;
import moxy.viewstate.strategy.OneExecutionStateStrategy;
import moxy.viewstate.strategy.StateStrategyType;

public interface MyContract {

    @StateStrategyType(OneExecutionStateStrategy.class)
    interface View extends MvpView {
        void someMethod();
    }
}
