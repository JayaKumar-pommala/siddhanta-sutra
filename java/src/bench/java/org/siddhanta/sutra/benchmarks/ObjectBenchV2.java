package org.siddhanta.sutra.benchmarks;
import org.siddhanta.sutra.ss07.v1.adaptive.Sort;
import org.siddhanta.sutra.ss07.v2.compact.CompactSort;

import java.util.*;
import java.util.function.*;
/** Matched original V1, OpenJDK and V2 profiles; copy/verification outside timer. */
public final class ObjectBenchV2 {
 static final Comparator<Bench.Item>[] CMPS= new Comparator[]{Bench.CI,Bench.CL,Bench.CC};
 static void sort(Bench.Item[] x,int type,int method,int cap){var c=CMPS[type];switch(method){case 0->Arrays.sort(x,c);case 1->{if(type==0)Sort.sortByInt(x,Bench.IK);else if(type==1)Sort.sortByLong(x,Bench.LK);else Sort.sort(x,c);}case 2->{if(type==0)CompactSort.sortByInt(x,Bench.IK,cap);else if(type==1)CompactSort.sortByLong(x,Bench.LK,cap);else CompactSort.sort(x,c,cap);}case 3->CompactSort.sort(x,c,cap);}}
 public static void main(String[] args){int n=Integer.parseInt(args[0]),rounds=Integer.parseInt(args[1]),cap=Integer.parseInt(args[2]);Bench.MEM.setThreadAllocatedMemoryEnabled(true);System.out.println("category,type,n,workload,method,operations,median_ms,median_thread_alloc_bytes,runs_ns,runs_alloc_bytes");for(int i=0;i<8;i++)for(int t=0;t<3;t++)for(int m=0;m<4;m++)sort(Bench.objects(20000,i%4),t,m,cap);
 for(int d:args.length>3?new int[]{Integer.parseInt(args[3])}:new int[]{0,1,3,5,8,9}){for(int t=0;t<3;t++){if(args.length>4&&t!=Integer.parseInt(args[4]))continue;final int type=t;var a=Bench.objects(n,d<8?d:1);if(d==8||d==10){Arrays.sort(a,CMPS[t]);Random r=new Random(8302+n+t);for(int j=0;j<n/(d==10?1000:100);j++){int p=r.nextInt(n),q=r.nextInt(n);var v=a[p];a[p]=a[q];a[q]=v;}}else if(d==9){Random r=new Random(932+n);for(int j=0;j<n;j++){int k=r.nextInt(16);a[j]=new Bench.Item(k,k,j,"same");}}var x=a.clone();var e=a.clone();Arrays.sort(e,CMPS[t]);Bench.measure("sort",new String[]{"object_int","object_long","object_comparator"}[t],n,d==8?"comparator_nearly_sorted":d==10?"sparse_disorder_0_1pct":d==9?"16_classes":Bench.DIST[d],new String[]{"Arrays_sort","V1","V2_block","V2_compare"},1,rounds,m->System.arraycopy(a,0,x,0,n),m->{sort(x,type,m,cap);return x[n-1].ordinal();},z->{for(int i=0;i<n;i++)if(e[i]!=x[i])throw new AssertionError("identity/order "+i);Bench.check(true);});}}
 System.err.println("verified sorts="+Bench.checks+" capacity="+cap+" java="+System.getProperty("java.version"));}
}
