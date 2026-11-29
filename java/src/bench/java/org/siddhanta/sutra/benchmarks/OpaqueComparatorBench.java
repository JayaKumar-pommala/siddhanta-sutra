package org.siddhanta.sutra.benchmarks;
import org.siddhanta.sutra.ss07.v2.compact.CompactSort;
import org.siddhanta.sutra.ss07.v3.stringcomparator.StringComparatorSort;

import java.util.*;
/** Second unrelated object shape; opaque String comparator, no numeric key extraction. */
public final class OpaqueComparatorBench {
 record Payload(String text){} record Node(Payload payload,int ordinal){}
 static final Comparator<Node> CMP=Comparator.comparing(x->x.payload().text());
 static void sort(Node[] a,int m){if(m==0)Arrays.sort(a,CMP);else if(m==1)CompactSort.sort(a,CMP);else StringComparatorSort.sort(a,CMP);}
 public static void main(String[] args){int n=Integer.parseInt(args[0]);long seed=Long.parseLong(args[1]);int rounds=5;Bench.MEM.setThreadAllocatedMemoryEnabled(true);Random r=new Random(seed);Node[] a=new Node[n];for(int i=0;i<n;i++){String s=Long.toUnsignedString(r.nextLong(),36);a[i]=new Node(new Payload(s),i);}var expected=a.clone();Arrays.sort(expected,CMP);var x=a.clone();for(int w=0;w<3;w++)for(int m=0;m<3;m++){System.arraycopy(a,0,x,0,n);sort(x,m);for(int i=0;i<n;i++)if(x[i]!=expected[i])throw new AssertionError("warmup");}System.out.println("category,type,n,workload,method,operations,median_ms,median_thread_alloc_bytes,runs_ns,runs_alloc_bytes");Bench.measure("sort","opaque_string_comparator",n,"random_strings",new String[]{"Arrays_sort","V2","V3_selected"},1,rounds,m->System.arraycopy(a,0,x,0,n),m->{sort(x,m);return x[n-1].ordinal();},z->{for(int i=0;i<n;i++)if(x[i]!=expected[i])throw new AssertionError("identity "+i);Bench.check(true);});System.err.println("verified="+Bench.checks+" seed="+seed);}
}
