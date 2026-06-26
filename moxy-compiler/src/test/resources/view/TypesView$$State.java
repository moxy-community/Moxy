package view;

import java.lang.String;
import java.util.List;
import java.util.Map;
import moxy.viewstate.MvpViewState;
import moxy.viewstate.ViewCommand;
import moxy.viewstate.strategy.AddToEndSingleStrategy;

public class TypesView$$State extends MvpViewState<TypesView> implements TypesView {

    @Override
    public void withList(List<String> items) {
        WithListCommand withListCommand = new WithListCommand(items);
        viewCommands.beforeApply(withListCommand);

        if (hasNotView()) {
            return;
        }

        for (TypesView view : views) {
            view.withList(items);
        }

        viewCommands.afterApply(withListCommand);
    }

    @Override
    public void withMap(Map<String, Integer> map) {
        WithMapCommand withMapCommand = new WithMapCommand(map);
        viewCommands.beforeApply(withMapCommand);

        if (hasNotView()) {
            return;
        }

        for (TypesView view : views) {
            view.withMap(map);
        }

        viewCommands.afterApply(withMapCommand);
    }

    @Override
    public void withArray(String[] values) {
        WithArrayCommand withArrayCommand = new WithArrayCommand(values);
        viewCommands.beforeApply(withArrayCommand);

        if (hasNotView()) {
            return;
        }

        for (TypesView view : views) {
            view.withArray(values);
        }

        viewCommands.afterApply(withArrayCommand);
    }

    @Override
    public void withPrimitiveArray(int[] numbers) {
        WithPrimitiveArrayCommand withPrimitiveArrayCommand = new WithPrimitiveArrayCommand(numbers);
        viewCommands.beforeApply(withPrimitiveArrayCommand);

        if (hasNotView()) {
            return;
        }

        for (TypesView view : views) {
            view.withPrimitiveArray(numbers);
        }

        viewCommands.afterApply(withPrimitiveArrayCommand);
    }

    public class WithListCommand extends ViewCommand<TypesView> {

        public final List<String> items;

        WithListCommand(List<String> items) {
            super("withList", AddToEndSingleStrategy.class);

            this.items = items;
        }

        @Override
        public void apply(TypesView mvpView) {
            mvpView.withList(items);
        }
    }

    public class WithMapCommand extends ViewCommand<TypesView> {

        public final Map<String, Integer> map;

        WithMapCommand(Map<String, Integer> map) {
            super("withMap", AddToEndSingleStrategy.class);

            this.map = map;
        }

        @Override
        public void apply(TypesView mvpView) {
            mvpView.withMap(map);
        }
    }

    public class WithArrayCommand extends ViewCommand<TypesView> {

        public final String[] values;

        WithArrayCommand(String[] values) {
            super("withArray", AddToEndSingleStrategy.class);

            this.values = values;
        }

        @Override
        public void apply(TypesView mvpView) {
            mvpView.withArray(values);
        }
    }

    public class WithPrimitiveArrayCommand extends ViewCommand<TypesView> {

        public final int[] numbers;

        WithPrimitiveArrayCommand(int[] numbers) {
            super("withPrimitiveArray", AddToEndSingleStrategy.class);

            this.numbers = numbers;
        }

        @Override
        public void apply(TypesView mvpView) {
            mvpView.withPrimitiveArray(numbers);
        }
    }
}
