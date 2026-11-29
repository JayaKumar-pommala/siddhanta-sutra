package org.siddhanta.sutra.ss07.v3.integerkey;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.ToIntFunction;
import org.siddhanta.sutra.ss07.v3.internal.NumericEngine;
/** SS-07 v3: stable integer-key object sorting. Independent tuning profile. */
public final class IntegerKeySort {
    private IntegerKeySort() {}
    public static final int BUFFER = 8192;
    public static <T> void sort(T[] a, ToIntFunction<? super T> key) {
        Objects.requireNonNull(key);
        NumericEngine.sort(a, x->key.applyAsInt(x), Comparator.comparingInt(key), 32, BUFFER);
    }
}
