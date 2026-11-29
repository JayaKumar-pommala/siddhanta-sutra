package org.siddhanta.sutra.ss07.v3.comparator;
import java.util.*;
import org.siddhanta.sutra.ss07.v3.internal.RegionalSupport;
import org.siddhanta.sutra.ss07.v3.ordinal.OrdinalSort;
/** SS-07 v3: stable arbitrary comparator sorting. */
public final class ComparatorSort {
 private ComparatorSort() {}
 public static final int BUFFER=32768, REGIONS=64;
 public static <T> void sort(T[] a,Comparator<? super T> c){sort(a,c,BUFFER,REGIONS,true);}
 public static <T> void sort(T[] a,Comparator<? super T> c,int cap,int regions){sort(a,c,cap,regions,false);}
 public static <T> void sort(T[] a,Comparator<? super T> c,int cap,int regions,boolean ordinal){
  Objects.requireNonNull(a);Objects.requireNonNull(c);if(cap<32||cap>1048576||regions<2||regions>256||Integer.bitCount(regions)!=1)throw new IllegalArgumentException();
  int n=a.length;if(n<2)return;
  // Exact monotonic fast path; strict descent only to preserve ties.
  boolean up=true,down=true;for(int i=1;i<n;i++){int k=c.compare(a[i-1],a[i]);up&=k<=0;down&=k>0;if(!up&&!down)break;}if(up)return;if(down){for(int i=0,j=n-1;i<j;i++,j--){T t=a[i];a[i]=a[j];a[j]=t;}return;}
  if(n<2048){OrdinalSort.local(a,c,0,n);return;}
  if(RegionalSupport.sparseRepair(a,c,Math.min(cap,32768)))return;
  RegionalSupport.Work<T> w=new RegionalSupport.Work<>(a,c,Math.min(cap,n));int sample=Math.min(n,regions*16);Object[] samples=new Object[sample];for(int i=0;i<sample;i++)samples[i]=a[(int)((long)i*n/sample)];
  @SuppressWarnings("unchecked") T[] p=(T[])samples; // erased T[] is Object[]
  // Small sample sort uses our own insertion/merge routine, not Java sort.
  for(int i=1;i<sample;i++){T x=p[i];int j=i;while(j>0&&c.compare(p[j-1],x)>0){p[j]=p[j-1];j--;}p[j]=x;}
  int distinct=1;for(int j=1;j<sample;j++)if(c.compare(p[j-1],p[j])!=0)distinct++;
  if(distinct<=32){Object[] reps=new Object[distinct];int u=0;for(int j=0;j<sample;j++)if(j==0||c.compare(p[j-1],p[j])!=0)reps[u++]=p[j];final int kmax=u;
   // Sampled classes are only proposals. All objects must be classified exactly.
   // If an unknown class appears, every already-scattered prefix remains stable
   // with respect to equal keys. Continue with general region partitioning.
   if(w.partition(u,v->{int l=0,h=kmax-1;while(l<=h){int m=(l+h)>>>1;@SuppressWarnings("unchecked") T r=(T)reps[m];int k=c.compare(v,r);if(k==0)return m;if(k<0)h=m-1;else l=m+1;}return -1;}))return;
  }
  Object[] tree=new Object[regions];for(int i=1;i<regions;i++){int level=31-Integer.numberOfLeadingZeros(i),first=1<<level;int rank=(2*(i-first)+1)*(regions>>(level+1));tree[i]=p[(int)((long)rank*sample/regions)];}
  w.partition(regions,(v)->{int k=1;while(k<regions){@SuppressWarnings("unchecked") T pivot=(T)tree[k];k=(k<<1)+(c.compare(v,pivot)>=0?1:0);}return k-regions;});
  int off=0;for(int count:w.totals){if(count>1){if(ordinal)w.ordinal(off,off+count);else w.local(off,off+count);}off+=count;}
 }
}
