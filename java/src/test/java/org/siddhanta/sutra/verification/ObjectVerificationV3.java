package org.siddhanta.sutra.verification;
import org.siddhanta.sutra.ss07.v3.halfmerge.HalfMergeSort;
import org.siddhanta.sutra.ss07.v3.ordinal.OrdinalSort;
import org.siddhanta.sutra.ss07.v3.integerkey.IntegerKeySort;
import org.siddhanta.sutra.ss07.v3.longkey.LongKeySort;
import org.siddhanta.sutra.ss07.v3.comparator.ComparatorSort;

import java.util.*;
public final class ObjectVerificationV3 {
 record X(int key,long wide,String label,int serial){}
 static long checks,sorts;static final Comparator<X> CI=Comparator.comparingInt(X::key),CL=Comparator.comparingLong(X::wide),CC=Comparator.comparing(X::label).thenComparingLong(X::wide);
 static void check(X[] a,Comparator<X> c,int profile){X[] expected=a.clone(),actual=a.clone();Arrays.sort(expected,c);switch(profile){case 0->ComparatorSort.sort(actual,c);case 1->IntegerKeySort.sort(actual,X::key);case 2->LongKeySort.sort(actual,X::wide);case 3->HalfMergeSort.sort(actual,c);case 4->OrdinalSort.sort(actual,c);case 5->ComparatorSort.sort(actual,c,127,16,false);case 6->ComparatorSort.sort(actual,c,127,16,true);}for(int j=0;j<a.length;j++){if(actual[j]!=expected[j])throw new AssertionError("identity mismatch profile="+profile+" n="+a.length+" pos="+j);checks++;}sorts++;}
 public static void main(String[] args){Random r=new Random(83105);for(int n=0;n<=200;n++){X[] a=new X[n];for(int j=0;j<n;j++)a[j]=new X(r.nextInt(17)-8,r.nextInt(31)-15,"x"+r.nextInt(5),j);for(int p=0;p<7;p++)check(a,p==1?CI:p==2?CL:CC,p);}
 for(int n:new int[]{2047,2048,8191,8192,8193,32767,32768,65536,65537,200000})for(int d=0;d<8;d++){X[] a=new X[n];for(int j=0;j<n;j++){int k=switch(d){case 0->r.nextInt();case 1->r.nextInt(16)-8;case 2->j/3;case 3->n-j;case 4->j%2==0?Integer.MIN_VALUE:Integer.MAX_VALUE;case 5->7;case 6->j==n-1?Integer.MAX_VALUE:0;default->(r.nextInt(8)<<20)+r.nextInt(8);};long w=switch(d){case 0->r.nextLong();case 4->j%2==0?Long.MIN_VALUE:Long.MAX_VALUE;case 6->j==n-1?Long.MAX_VALUE:Long.MIN_VALUE;default->k;};a[j]=new X(k,w,"x"+(d==0?r.nextInt(9):0),j);}if(d==2)for(int j=0;j<n/1000;j++){int p=r.nextInt(n),q=r.nextInt(n);X t=a[p];a[p]=a[q];a[q]=t;}for(int p=0;p<7;p++)check(a,p==1?CI:p==2?CL:CC,p);}
 // One unknown class outside all sampled positions, all duplicate ties, nulls.
 X[] a=new X[100000];for(int i=0;i<a.length;i++)a[i]=new X(0,i%2,"same",i);a[99999]=new X(0,-1,"same",99999);for(int p:new int[]{0,3,4,5,6})check(a,CC,p);
 X[] nulls={null,new X(1,2,"x",0),null,new X(1,2,"x",1)};for(int p:new int[]{0,3,4,5,6})check(nulls,Comparator.nullsLast(CC),p);
 // Stress large regional skew and packed ordinals at array boundaries.
 X[] big=new X[1000000];for(int i=0;i<big.length;i++)big[i]=new X(r.nextInt(),r.nextLong(),"x"+r.nextInt(4),i);check(big,CC,0);check(big,CI,1);check(big,CL,2);
 System.out.println("{\"identity_assertions\":"+checks+",\"sorts\":"+sorts+",\"failures\":0}");}
}
