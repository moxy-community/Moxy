package view;

import java.util.List;
import java.util.Map;

import moxy.MvpView;
import moxy.viewstate.strategy.AddToEndSingleStrategy;
import moxy.viewstate.strategy.StateStrategyType;

public interface TypesView extends MvpView {

    @StateStrategyType(AddToEndSingleStrategy.class)
    void withList(List<String> items);

    @StateStrategyType(AddToEndSingleStrategy.class)
    void withMap(Map<String, Integer> map);

    @StateStrategyType(AddToEndSingleStrategy.class)
    void withArray(String[] values);

    @StateStrategyType(AddToEndSingleStrategy.class)
    void withPrimitiveArray(int[] numbers);
}
