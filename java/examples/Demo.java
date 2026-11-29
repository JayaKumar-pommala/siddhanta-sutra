import java.util.Arrays;
import java.util.Comparator;
import org.siddhanta.sutra.ss03.v1.direct.Search;
import org.siddhanta.sutra.ss07.v1.adaptive.Sort;

public class Demo {
    record Entry(int code, long timestamp, String payload) {}
    public static void main(String[] args) {
        int[] keys={93,-17,71,42,-17,Integer.MIN_VALUE};
        System.out.println("first -17: "+Search.first(keys,-17));
        System.out.println("all -17: "+Arrays.toString(Search.all(keys,-17)));
        Sort.sort(keys);
        System.out.println("sorted keys: "+Arrays.toString(keys));
        Entry[] records={new Entry(7,30,"first"),new Entry(-2,99,"second"),new Entry(7,20,"third")};
        System.out.println("code 7 positions: "+Arrays.toString(Search.allByInt(records,Entry::code,7)));
        Sort.sortByInt(records,Entry::code);
        System.out.println("stable code order: "+Arrays.toString(records));
        Sort.sortByLong(records,Entry::timestamp);
        System.out.println("timestamp order: "+Arrays.toString(records));
        Sort.sort(records,Comparator.comparing(Entry::payload));
        System.out.println("custom comparator: "+Arrays.toString(records));
    }
}
