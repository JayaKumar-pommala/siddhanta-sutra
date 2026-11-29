package org.siddhanta.sutra.benchmarks;
import org.siddhanta.sutra.ss07.v2.compact.CompactSort;
import org.siddhanta.sutra.ss07.v3.halfmerge.HalfMergeSort;
import org.siddhanta.sutra.ss07.v3.ordinal.OrdinalSort;
import org.siddhanta.sutra.ss07.v3.integerkey.IntegerKeySort;
import org.siddhanta.sutra.ss07.v3.longkey.LongKeySort;
import org.siddhanta.sutra.ss07.v3.comparator.ComparatorSort;

import java.util.*;
public final class RegionalBench {
 public static void main(String[] args){int n=Integer.parseInt(args[0]),rounds=Integer.parseInt(args[1]),type=Integer.parseInt(args[2]),dist=Integer.parseInt(args[3]);int cap=args.length>4?Integer.parseInt(args[4]):65536;int regions=args.length>5?Integer.parseInt(args[5]):64;long seed=args.length>6?Long.parseLong(args[6]):82031;boolean confirmation=args.length>7;
 Bench.MEM.setThreadAllocatedMemoryEnabled(true);Comparator<Bench.Item> c=type==0?Bench.CI:type==1?Bench.CL:Bench.CC;
 for(int i=0;i<10;i++){var a=Bench.objects(30000,i%2);Arrays.sort(a.clone(),c);sort(a.clone(),type,1,c,cap,regions);sort(a.clone(),type,2,c,cap,regions);if(type==2){sort(a.clone(),type,3,c,cap,regions);sort(a.clone(),type,4,c,cap,regions);sort(a.clone(),type,5,c,cap,regions);}}
 Random r=new Random(seed);Bench.Item[] a=new Bench.Item[n];String[] labels={"alpha","beta","gamma","delta","epsilon","theta","eta","zeta"};for(int i=0;i<n;i++){int k=r.nextInt();long w=r.nextLong();String label=labels[r.nextInt(8)];if(dist==1){k=r.nextInt(16);w=k;label="same";}else if(dist==2){k=i;w=i;label="same";}else if(dist==3){k=r.nextInt(1000000);w=k;label="same";}a[i]=new Bench.Item(k,w,i,label);}if(dist==2)for(int i=0;i<n/1000;i++){int x=r.nextInt(n),y=r.nextInt(n);var t=a[x];a[x]=a[y];a[y]=t;}
 var e=a.clone();Arrays.sort(e,c);var x=a.clone();if(confirmation){for(int warm=0;warm<2;warm++)for(int m=0;m<3;m++){System.arraycopy(a,0,x,0,n);if(type==2&&m==2)ComparatorSort.sort(x,c);else sort(x,type,m,c,cap,regions);for(int i=0;i<n;i++)if(e[i]!=x[i])throw new AssertionError("warmup mismatch");}}System.out.println("category,type,n,workload,method,operations,median_ms,median_thread_alloc_bytes,runs_ns,runs_alloc_bytes");Bench.measure("sort",new String[]{"int","long","comparator"}[type],n,new String[]{"random","16_classes","sparse_disorder","clustered"}[dist],type==2&&!confirmation?new String[]{"Arrays_sort","V2","V3","HalfMerge","Ordinal","RegionalOrdinal"}:new String[]{"Arrays_sort","V2","V3_selected"},1,rounds,m->System.arraycopy(a,0,x,0,n),m->{if(confirmation&&type==2&&m==2)ComparatorSort.sort(x,c);else sort(x,type,m,c,cap,regions);return x[n-1].ordinal();},z->{for(int i=0;i<n;i++)if(e[i]!=x[i])throw new AssertionError("identity "+i);Bench.check(true);});System.err.println("verified="+Bench.checks+" seed="+seed+" cap="+cap+" regions="+regions);
 }
 static void sort(Bench.Item[] a,int type,int m,Comparator<Bench.Item> c,int cap,int regions){if(m==0)Arrays.sort(a,c);else if(m==1){if(type==0)CompactSort.sortByInt(a,Bench.IK);else if(type==1)CompactSort.sortByLong(a,Bench.LK);else CompactSort.sort(a,c);}else if(m==3)HalfMergeSort.sort(a,c);else if(m==4)OrdinalSort.sort(a,c);else if(m==5)ComparatorSort.sort(a,c,cap,regions,true);else{if(type==0)IntegerKeySort.sort(a,Bench.IK);else if(type==1)LongKeySort.sort(a,Bench.LK);else ComparatorSort.sort(a,c,cap,regions);}}
}
