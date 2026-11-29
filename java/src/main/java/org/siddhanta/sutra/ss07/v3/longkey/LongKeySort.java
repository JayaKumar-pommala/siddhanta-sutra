package org.siddhanta.sutra.ss07.v3.longkey;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.ToLongFunction;
import org.siddhanta.sutra.ss07.v3.internal.NumericEngine;
/** SS-07 v3: stable long-key object sorting. Independent tuning profile. */
public final class LongKeySort {
    private LongKeySort() {}
    public static final int BUFFER = 8192;
    public static <T> void sort(T[] a, ToLongFunction<? super T> key) {
        Objects.requireNonNull(key);
        NumericEngine.sort(a, key, Comparator.comparingLong(key), 64, BUFFER);
    }
}
