package org.siddhanta.sutra.ss07.v3.stringcomparator;
import java.util.Comparator;
import java.util.function.Function;
import org.siddhanta.sutra.ss07.v3.comparator.ComparatorSort;
/** SS-07 v3: independent String comparator profile using the shared stable comparator kernel. */
public final class StringComparatorSort {
    private StringComparatorSort() {}
    public static final int BUFFER = 32768, REGIONS = 64;
    public static <T> void sort(T[] a, Comparator<? super T> comparator) {
        ComparatorSort.sort(a, comparator, BUFFER, REGIONS, true);
    }
    public static <T> void sortByString(T[] a, Function<? super T, String> key) {
        sort(a, Comparator.comparing(key));
    }
}
