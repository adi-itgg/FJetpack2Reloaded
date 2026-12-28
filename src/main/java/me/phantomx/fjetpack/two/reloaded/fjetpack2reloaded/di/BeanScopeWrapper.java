package me.phantomx.fjetpack.two.reloaded.fjetpack2reloaded.di;

import io.avaje.inject.BeanScope;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.function.Supplier;

@RequiredArgsConstructor
public class BeanScopeWrapper {

    private final Supplier<BeanScope> beanScope;

    public<T> List<T> getAll(Class<T> type) {
        return beanScope.get().list(type);
    }

}
