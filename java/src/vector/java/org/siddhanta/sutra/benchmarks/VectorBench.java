package org.siddhanta.sutra.benchmarks;
import org.siddhanta.sutra.ss03.v1.direct.Search;
import org.siddhanta.sutra.ss03.v1.vector.VectorSearch;

import java.util.*;
public final class VectorBench {
 public static void main(String[] args){int n=Integer.parseInt(args[0]),rounds=Integer.parseInt(args[1]);Random r=new Random(713+n);long checks=0;
 for(int len=0;len<=257;len++){int[] a=new int[len];long[] b=new long[len];for(int i=0;i<len;i++){a[i]=r.nextInt(16)-8;b[i]=r.nextInt(16)-8;}for(int q=-10;q<=10;q++){int i1=Bench.scan(a,q),i2=Bench.scan(b,(long)q),j1=-1,j2=-1;for(int i=0;i<len;i++){if(a[i]==q)j1=i;if(b[i]==q)j2=i;}Bench.check(VectorSearch.first(a,q)==i1);Bench.check(VectorSearch.first(b,q)==i2);Bench.check(VectorSearch.last(a,q)==j1);Bench.check(VectorSearch.last(b,q)==j2);checks+=4;}}
 System.err.printf("vector checks=%d lanes=%d/%d%n",checks,VectorSearch.intLanes(),VectorSearch.longLanes());
 int[] a=Bench.ints(n,0);long[] b=Bench.longs(n,0);Bench.MEM.setThreadAllocatedMemoryEnabled(true);
 for(int z=0;z<1200;z++){int i=z%Math.min(n,1000);Bench.sink+=VectorSearch.first(a,a[i]);Bench.sink+=VectorSearch.first(b,b[i]);}
 int[] aa=Bench.ints(10000,0);long[] bb=Bench.longs(10000,0);for(int z=0;z<2000;z++){Bench.sink+=Bench.scan(aa,-999);Bench.sink+=Bench.scan(bb,-999L);Bench.sink+=Search.firstLanes(aa,-999);Bench.sink+=Search.firstLanes(bb,-999L);Bench.sink+=VectorSearch.first(aa,-999);Bench.sink+=VectorSearch.first(bb,-999L);}
 System.out.println("category,type,n,workload,method,operations,median_ms,median_thread_alloc_bytes,runs_ns,runs_alloc_bytes");String[] methods={"scalar","SS_lanes","SS_vector"};int count=n<100000?8192:24;
 for(String s:new String[]{"early","middle","late","absent","mixed"}){int[] q=new int[count];long[] p=new long[count];long e=0,f=0;for(int j=0;j<count;j++){int idx=s.equals("early")?r.nextInt(4):s.equals("middle")?n/2:s.equals("late")?n-1:r.nextInt(n);if(s.equals("absent")||s.equals("mixed")&&j%2==1){int x;long y;do{x=r.nextInt();}while(Bench.scan(a,x)>=0);do{y=r.nextLong();}while(Bench.scan(b,y)>=0);q[j]=x;p[j]=y;}else{q[j]=a[idx];p[j]=b[idx];}int v=Bench.scan(a,q[j]),w=Bench.scan(b,p[j]);Bench.check(v==VectorSearch.first(a,q[j]));Bench.check(w==VectorSearch.first(b,p[j]));e+=v;f+=w;}final long ei=e,ef=f;Bench.measure("search","int",n,s,methods,count,rounds,m->{},m->{long z=0;for(int x:q)z+=switch(m){case 0->Bench.scan(a,x);case 1->Search.firstLanes(a,x);default->VectorSearch.first(a,x);};return z;},z->Bench.check(z==ei));Bench.measure("search","long",n,s,methods,count,rounds,m->{},m->{long z=0;for(long x:p)z+=switch(m){case 0->Bench.scan(b,x);case 1->Search.firstLanes(b,x);default->VectorSearch.first(b,x);};return z;},z->Bench.check(z==ef));}
 System.err.println("total comparisons="+Bench.checks+"; observed failures=0; runtime="+System.getProperty("java.version"));}
}
