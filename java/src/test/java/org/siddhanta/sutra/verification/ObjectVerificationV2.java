package org.siddhanta.sutra.verification;
import org.siddhanta.sutra.ss07.v2.compact.CompactSort;

import java.util.*;
public final class ObjectVerificationV2 {
 record X(int key,long wide,int ordinal,String label){}
 static long checks;
 static void check(X[] a,X[] b){for(int i=0;i<a.length;i++){if(a[i]!=b[i])throw new AssertionError("identity or order at "+i);checks++;}}
 public static void main(String[] args){Random r=new Random(72152);Comparator<X> ci=Comparator.comparingInt(X::key),cl=Comparator.comparingLong(X::wide),cc=Comparator.comparing(X::label).thenComparingInt(X::key);int[] caps={1,7,64,1024,32768};
 for(int n=0;n<=260;n++)for(int cap:caps){X[] a=new X[n];for(int i=0;i<n;i++)a[i]=new X(r.nextInt(17)-8,r.nextLong(),i,"v"+r.nextInt(5));X[] e=a.clone(),b=a.clone();Arrays.sort(e,ci);CompactSort.sortByInt(b,X::key,cap);check(e,b);e=a.clone();b=a.clone();Arrays.sort(e,cl);CompactSort.sortByLong(b,X::wide,cap);check(e,b);e=a.clone();b=a.clone();Arrays.sort(e,cc);CompactSort.sort(b,cc,cap);check(e,b);}
 for(int n:new int[]{32767,32768,32769,65537,200000})for(int d=0;d<5;d++){X[] a=new X[n];for(int i=0;i<n;i++){int v=d==0?r.nextInt():d==1?r.nextInt(8):d==2?n-i:d==3?i:Integer.MIN_VALUE+(i%2==0?0:Integer.MAX_VALUE);long w=d==0?r.nextLong():d==1?r.nextInt(8):d==4?(i%2==0?Long.MIN_VALUE:Long.MAX_VALUE):v;a[i]=new X(v,w,i,"v"+(i%3));}for(int cap:new int[]{127,32768}){X[] e=a.clone(),b=a.clone();Arrays.sort(e,ci);CompactSort.sortByInt(b,X::key,cap);check(e,b);e=a.clone();b=a.clone();Arrays.sort(e,cl);CompactSort.sortByLong(b,X::wide,cap);check(e,b);e=a.clone();b=a.clone();Arrays.sort(e,cc);CompactSort.sort(b,cc,cap);check(e,b);}}
 for(int d=0;d<40;d++){int n=10000;X[] data=new X[n];for(int i=0;i<n;i++)data[i]=new X(i/3,i/4,i,"x");for(int j=0;j<d*3;j++){int a=r.nextInt(n),b=r.nextInt(n);X t=data[a];data[a]=data[b];data[b]=t;}X[] exp=data.clone(),got=data.clone();Arrays.sort(exp,ci);CompactSort.sort(got,ci);check(exp,got);got=data.clone();CompactSort.sortByInt(got,X::key);check(exp,got);exp=data.clone();got=data.clone();Arrays.sort(exp,cl);CompactSort.sortByLong(got,X::wide);check(exp,got);}
 for(int d=0;d<4;d++){X[] data=new X[100000];for(int i=0;i<data.length;i++){int k=r.nextInt(16);if(d==1&&i==99999)k=99;if(d==2&&i>50000)k=r.nextInt(1000);data[i]=new X(k,k,i,"x");}X[] exp=data.clone(),got=data.clone();Arrays.sort(exp,ci);CompactSort.sort(got,ci);check(exp,got);got=data.clone();CompactSort.sortByInt(got,X::key);check(exp,got);}
 X[] a={null,new X(1,2,0,"x"),null,new X(1,2,1,"x")},e=a.clone();Comparator<X> c=Comparator.nullsFirst(ci);Arrays.sort(e,c);CompactSort.sort(a,c,1);check(e,a);System.out.println("{\"identity_assertions\":"+checks+",\"failures\":0}");}
}
