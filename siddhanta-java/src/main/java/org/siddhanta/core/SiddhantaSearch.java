package org.siddhanta.core;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.*;

/** SS-JS-01: exact directional search without preprocessing. */
public final class SiddhantaSearch {
    private SiddhantaSearch() {}

    /** First zero-based occurrence or -1. Eight lanes, then scalar tail. */
    public static int firstLanes(int[] a, int x) {
        int i = 0, end = a.length - 7;
        for (; i < end; i += 8) {
            if ((a[i] == x) | (a[i+1] == x) | (a[i+2] == x) | (a[i+3] == x)
              | (a[i+4] == x) | (a[i+5] == x) | (a[i+6] == x) | (a[i+7] == x)) {
                for (int j = i; j < i+8; j++) if (a[j] == x) return j;
            }
        }
        for (; i < a.length; i++) if (a[i] == x) return i;
        return -1;
    }
    public static int firstLanes(long[] a, long x) {
        int i = 0, end = a.length - 3;
        for (; i < end; i += 4) {
            if ((a[i] == x) | (a[i+1] == x) | (a[i+2] == x) | (a[i+3] == x)) {
                for (int j = i; j < i+4; j++) if (a[j] == x) return j;
            }
        }
        for (; i < a.length; i++) if (a[i] == x) return i;
        return -1;
    }
    public static int lastLanes(int[] a, int x) {
        int i = a.length - 1;
        for (; i >= 7; i -= 8) {
            if ((a[i] == x) | (a[i-1] == x) | (a[i-2] == x) | (a[i-3] == x)
              | (a[i-4] == x) | (a[i-5] == x) | (a[i-6] == x) | (a[i-7] == x)) {
                for (int j = i; j > i-8; j--) if (a[j] == x) return j;
            }
        }
        for (; i >= 0; i--) if (a[i] == x) return i;
        return -1;
    }
    public static int lastLanes(long[] a, long x) {
        int i = a.length - 1;
        for (; i >= 3; i -= 4) {
            if ((a[i] == x) | (a[i-1] == x) | (a[i-2] == x) | (a[i-3] == x)) {
                for (int j = i; j > i-4; j--) if (a[j] == x) return j;
            }
        }
        for (; i >= 0; i--) if (a[i] == x) return i;
        return -1;
    }
    // Scalar remains the default because the portable lane experiment did not
    // reliably improve random-array latency. Optional VectorSearch is separate.
    public static int first(int[] a,int x){for(int i=0;i<a.length;i++)if(a[i]==x)return i;return -1;}
    public static int first(long[] a,long x){for(int i=0;i<a.length;i++)if(a[i]==x)return i;return -1;}
    public static int last(int[] a,int x){for(int i=a.length-1;i>=0;i--)if(a[i]==x)return i;return -1;}
    public static int last(long[] a,long x){for(int i=a.length-1;i>=0;i--)if(a[i]==x)return i;return -1;}
    public static boolean contains(int[] a, int x) { return first(a,x) >= 0; }
    public static boolean contains(long[] a, long x) { return first(a,x) >= 0; }
    public static <T> boolean contains(T[] a, T x) { return first(a,x) >= 0; }
    public static <T> int first(T[] a, T target) { if(target==null){for(int i=0;i<a.length;i++)if(a[i]==null)return i;}else{for(int i=0;i<a.length;i++)if(target.equals(a[i]))return i;}return -1; }
    public static <T> int last(T[] a, T target) { if(target==null){for(int i=a.length-1;i>=0;i--)if(a[i]==null)return i;}else{for(int i=a.length-1;i>=0;i--)if(target.equals(a[i]))return i;}return -1; }
    public static <T> int firstWhere(T[] a, Predicate<? super T> test) {
        Objects.requireNonNull(test);
        for (int i=0;i<a.length;i++) if (test.test(a[i])) return i;
        return -1;
    }
    public static <T> int lastWhere(T[] a, Predicate<? super T> test) {
        Objects.requireNonNull(test);
        for (int i=a.length-1;i>=0;i--) if (test.test(a[i])) return i;
        return -1;
    }
    public static <T,K> int firstBy(T[] a, Function<? super T,? extends K> key, K x) {
        Objects.requireNonNull(key);
        for(int i=0;i<a.length;i++) if(Objects.equals(x,key.apply(a[i]))) return i;
        return -1;
    }
    public static <T,K> int lastBy(T[] a, Function<? super T,? extends K> key, K x) {
        Objects.requireNonNull(key);
        for(int i=a.length-1;i>=0;i--) if(Objects.equals(x,key.apply(a[i]))) return i;
        return -1;
    }
    public static <T> int firstByInt(T[] a, ToIntFunction<? super T> key, int x) {
        Objects.requireNonNull(key);
        for(int i=0;i<a.length;i++) if(key.applyAsInt(a[i])==x) return i;
        return -1;
    }
    public static <T> int firstByLong(T[] a, ToLongFunction<? super T> key, long x) {
        Objects.requireNonNull(key);
        for(int i=0;i<a.length;i++) if(key.applyAsLong(a[i])==x) return i;
        return -1;
    }
    public static <T> int lastByInt(T[] a, ToIntFunction<? super T> key, int x) {
        Objects.requireNonNull(key);
        for(int i=a.length-1;i>=0;i--) if(key.applyAsInt(a[i])==x) return i;
        return -1;
    }
    public static <T> int lastByLong(T[] a, ToLongFunction<? super T> key, long x) {
        Objects.requireNonNull(key);
        for(int i=a.length-1;i>=0;i--) if(key.applyAsLong(a[i])==x) return i;
        return -1;
    }
    /** All positions in encounter order. One predicate evaluation per element. */
    public static int[] all(int[] a,int x) { Positions p=new Positions(); for(int i=0;i<a.length;i++) if(a[i]==x)p.add(i); return p.finish(); }
    public static int[] all(long[] a,long x) { Positions p=new Positions(); for(int i=0;i<a.length;i++) if(a[i]==x)p.add(i); return p.finish(); }
    public static <T> int[] all(T[] a,T x) { return allWhere(a,v->Objects.equals(x,v)); }
    public static <T> int[] allWhere(T[] a,Predicate<? super T> test) { Objects.requireNonNull(test); Positions p=new Positions(); for(int i=0;i<a.length;i++) if(test.test(a[i]))p.add(i); return p.finish(); }
    public static <T,K> int[] allBy(T[] a,Function<? super T,? extends K> key,K x) { Objects.requireNonNull(key); return allWhere(a,v->Objects.equals(x,key.apply(v))); }
    public static <T> int[] allByInt(T[] a,ToIntFunction<? super T> key,int x) { Objects.requireNonNull(key); return allWhere(a,v->key.applyAsInt(v)==x); }
    public static <T> int[] allByLong(T[] a,ToLongFunction<? super T> key,long x) { Objects.requireNonNull(key); return allWhere(a,v->key.applyAsLong(v)==x); }
    private static final class Positions {
        int[] a=new int[0]; int size;
        void add(int i) { if(size==a.length) { int next=(int)Math.min(Integer.MAX_VALUE-8L, Math.max(8L, (long)a.length*2)); if(next<=size) throw new OutOfMemoryError("match count exceeds array capacity"); a=Arrays.copyOf(a,next); } a[size++]=i; }
        int[] finish(){ return size==a.length?a:Arrays.copyOf(a,size); }
    }
}
