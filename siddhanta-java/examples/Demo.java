import java.util.Arrays;
import java.util.Comparator;
import org.siddhanta.core.SiddhantaSearch;
import org.siddhanta.core.SiddhantaSort;

public class Demo {
    record Entry(int code, long timestamp, String payload) {}
    public static void main(String[] args) {
        int[] keys={93,-17,71,42,-17,Integer.MIN_VALUE};
        System.out.println("first -17: "+SiddhantaSearch.first(keys,-17));
        System.out.println("all -17: "+Arrays.toString(SiddhantaSearch.all(keys,-17)));
        SiddhantaSort.sort(keys);
        System.out.println("sorted keys: "+Arrays.toString(keys));
        Entry[] records={new Entry(7,30,"first"),new Entry(-2,99,"second"),new Entry(7,20,"third")};
        System.out.println("code 7 positions: "+Arrays.toString(SiddhantaSearch.allByInt(records,Entry::code,7)));
        SiddhantaSort.sortByInt(records,Entry::code);
        System.out.println("stable code order: "+Arrays.toString(records));
        SiddhantaSort.sortByLong(records,Entry::timestamp);
        System.out.println("timestamp order: "+Arrays.toString(records));
        SiddhantaSort.sort(records,Comparator.comparing(Entry::payload));
        System.out.println("custom comparator: "+Arrays.toString(records));
    }
}
