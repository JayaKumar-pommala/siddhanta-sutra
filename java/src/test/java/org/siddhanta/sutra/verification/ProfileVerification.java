package org.siddhanta.sutra.verification;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import org.siddhanta.sutra.ss07.v3.integerkey.IntegerKeySort;
import org.siddhanta.sutra.ss07.v3.longkey.LongKeySort;
import org.siddhanta.sutra.ss07.v3.comparator.ComparatorSort;
import org.siddhanta.sutra.ss07.v3.stringcomparator.StringComparatorSort;

public final class ProfileVerification {
    record Item(int key, long wide, String text, int originalPosition) {}
    public static void main(String[] args) {
        Random r = new Random(815027L);
        long checks = 0;
        int sorts = 0;
        for (int n : new int[]{0,1,24,2047,2048,8192,65537,100000}) {
            for (int d=0; d<3; d++) {
                Item[] input = new Item[n];
                for(int i=0;i<n;i++) {
                    int k = d==1 ? r.nextInt(16)-8 : r.nextInt();
                    long w = d==1 ? k : r.nextLong();
                    String s = d==2 ? (i%5==0 ? null : "s"+r.nextInt(12)) : "s"+r.nextInt(d==1?16:10000);
                    input[i]=new Item(k,w,s,i);
                }
                for(int p=0;p<4;p++) {
                    Item[] a=input.clone(), e=input.clone();
                    Comparator<Item> c=switch(p) {
                        case 0 -> Comparator.comparingInt(Item::key);
                        case 1 -> Comparator.comparingLong(Item::wide);
                        case 2 -> Comparator.comparing(Item::text,Comparator.nullsFirst(Comparator.naturalOrder())).thenComparingLong(Item::wide);
                        default -> Comparator.comparing(Item::text,Comparator.nullsLast(Comparator.reverseOrder()));
                    };
                    Arrays.sort(e,c);
                    switch(p) {
                        case 0 -> IntegerKeySort.sort(a,Item::key);
                        case 1 -> LongKeySort.sort(a,Item::wide);
                        case 2 -> ComparatorSort.sort(a,c);
                        default -> StringComparatorSort.sort(a,c);
                    }
                    for(int i=0;i<n;i++) { if(a[i]!=e[i]) throw new AssertionError("profile="+p+" n="+n+" index="+i); checks++; }
                    sorts++;
                }
                if(d!=2) {
                    Item[] a=input.clone(),e=input.clone();Arrays.sort(e,Comparator.comparing(Item::text));StringComparatorSort.sortByString(a,Item::text);
                    for(int i=0;i<n;i++){if(a[i]!=e[i])throw new AssertionError("string extractor");checks++;}sorts++;
                }
            }
        }
        System.out.println("{\"profile_identity_assertions\":"+checks+",\"sorts\":"+sorts+",\"failures\":0}");
    }
}
