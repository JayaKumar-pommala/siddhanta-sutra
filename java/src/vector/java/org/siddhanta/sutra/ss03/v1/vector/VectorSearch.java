package org.siddhanta.sutra.ss03.v1.vector;

import jdk.incubator.vector.*;
/** Optional JDK incubator module; not required by the Java-17-compatible core. */
public final class VectorSearch {
 private static final VectorSpecies<Integer> I=IntVector.SPECIES_PREFERRED;
 private static final VectorSpecies<Long> L=LongVector.SPECIES_PREFERRED;
 private VectorSearch(){}
 public static int intLanes(){return I.length();}public static int longLanes(){return L.length();}
 public static int first(int[] a,int x){int i=0,end=I.loopBound(a.length);for(;i<end;i+=I.length()){var m=IntVector.fromArray(I,a,i).eq(x);if(m.anyTrue())return i+m.firstTrue();}for(;i<a.length;i++)if(a[i]==x)return i;return -1;}
 public static int first(long[] a,long x){int i=0,end=L.loopBound(a.length);for(;i<end;i+=L.length()){var m=LongVector.fromArray(L,a,i).eq(x);if(m.anyTrue())return i+m.firstTrue();}for(;i<a.length;i++)if(a[i]==x)return i;return -1;}
 public static int last(int[] a,int x){int i=a.length;for(;i>=I.length();){i-=I.length();var m=IntVector.fromArray(I,a,i).eq(x);if(m.anyTrue())return i+m.lastTrue();}for(int j=i-1;j>=0;j--)if(a[j]==x)return j;return -1;}
 public static int last(long[] a,long x){int i=a.length;for(;i>=L.length();){i-=L.length();var m=LongVector.fromArray(L,a,i).eq(x);if(m.anyTrue())return i+m.lastTrue();}for(int j=i-1;j>=0;j--)if(a[j]==x)return j;return -1;}
}
