package org.siddhanta.sutra.ss07.v3.internal;
import java.util.*;
import java.util.function.*;
import org.siddhanta.sutra.ss07.v2.compact.CompactSort;
/** Internal shared numeric kernel; public only for language-profile packages. */
public final class NumericEngine {
 private NumericEngine() {}
 public static <T> void sort(T[] a,ToLongFunction<? super T> key,Comparator<? super T> c,int width,int cap){
  Objects.requireNonNull(a);Objects.requireNonNull(key);int n=a.length;if(n<2)return;if(n>=2048&&RegionalSupport.sparseRepair(a,c,Math.min(cap,8192)))return;long base=key.applyAsLong(a[0]),mask=0,prev=base,min=base,max=base;boolean ordered=true;for(int i=1;i<n;i++){long k=key.applyAsLong(a[i]);mask|=base^k;ordered&=prev<=k;prev=k;min=Math.min(min,k);max=Math.max(max,k);}if(ordered)return;
  int bits=width==32?32-Integer.numberOfLeadingZeros((int)mask):64-Long.numberOfLeadingZeros(mask);if(n<2048){if(width==32)CompactSort.sortByInt(a,v->(int)key.applyAsLong(v));else CompactSort.sortByLong(a,key);return;}
  long span=max-min;if(span>=0&&span<256){RegionalSupport.Work<T> w=new RegionalSupport.Work<>(a,c,Math.min(32768,n));final long origin=min;w.partition((int)span+1,v->(int)(key.applyAsLong(v)-origin));return;}RegionalSupport.Work<T> w=new RegionalSupport.Work<>(a,c,Math.min(cap,n));int shift=Math.max(0,bits-8);int sign=bits==width?128:0;w.partition(256,v->((int)(key.applyAsLong(v)>>>shift)&255)^sign);
  int off=0,maxBucket=0;for(int z:w.totals)maxBucket=Math.max(maxBucket,z);long[] keys=new long[Math.min(w.cap,maxBucket)],other=new long[keys.length];int[] counts=new int[256];
  for(int count:w.totals){if(count>1){if(count<=w.cap)w.radix(off,count,key,width,keys,other,counts);else w.ordinal(off,off+count);}off+=count;}
 }
}
