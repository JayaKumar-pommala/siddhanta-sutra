package org.siddhanta.sutra.ss07.v3.ordinal;

import java.util.Comparator;
import java.util.Objects;
/** Stable comparison by (key, original ordinal), using packed ordinal lanes.
 * In-place introspective partition, O(n log n) worst-case, O(n) ordinal bytes.
 * No numeric key extraction and no Arrays.sort in implementation. */
public final class OrdinalSort {
 private OrdinalSort(){}
 public static <T> void sort(T[] a,Comparator<? super T> c){Objects.requireNonNull(a);Objects.requireNonNull(c);int n=a.length;if(n<2)return;boolean up=true,down=true;for(int i=1;i<n;i++){int v=c.compare(a[i-1],a[i]);up&=v<=0;down&=v>0;if(!up&&!down)break;}if(up)return;if(down){for(int i=0,j=n-1;i<j;i++,j--){T x=a[i];a[i]=a[j];a[j]=x;}return;}new Work<>(a,c,0,n).run();}
 public static <T> void local(T[] a,Comparator<? super T> c,int l,int h){new Work<>(a,c,l,h).run();}
 private static final class Work<T>{final T[] a;final Comparator<? super T> c;final int base,n;final char[] low;final byte[] high;final int[] wide;
 Work(T[] a,Comparator<? super T> c,int l,int h){this.a=a;this.c=c;base=l;n=h-l;low=n<=16777216?new char[n]:null;high=n>65536&&low!=null?new byte[n]:null;wide=low==null?new int[n]:null;for(int i=0;i<n;i++)set(i,i);}
 int get(int i){if(wide!=null)return wide[i];return low[i]|(high==null?0:(high[i]&255)<<16);}
 void set(int i,int v){if(wide!=null)wide[i]=v;else{low[i]=(char)v;if(high!=null)high[i]=(byte)(v>>>16);}}
 int cmp(int i,int j){int k=c.compare(a[base+i],a[base+j]);return k!=0?k:Integer.compare(get(i),get(j));}
 int cmp(int i,T p,int ord){int k=c.compare(a[base+i],p);return k!=0?k:Integer.compare(get(i),ord);}
 void swap(int i,int j){if(i==j)return;T x=a[base+i];a[base+i]=a[base+j];a[base+j]=x;int v=get(i);set(i,get(j));set(j,v);}
 void run(){intro(0,n,2*(31-Integer.numberOfLeadingZeros(n)));}
 void intro(int l,int h,int depth){while(h-l>20){if(depth--==0){heap(l,h);return;}int m=(l+h)>>>1;if(cmp(l,m)>0)swap(l,m);if(cmp(m,h-1)>0)swap(m,h-1);if(cmp(l,m)>0)swap(l,m);T p=a[base+m];int ord=get(m),i=l,j=h-1;while(i<=j){while(cmp(i,p,ord)<0)i++;while(cmp(j,p,ord)>0)j--;if(i<=j){swap(i,j);i++;j--;}}if(j+1-l<h-i){intro(l,j+1,depth);l=i;}else{intro(i,h,depth);h=j+1;}}
 for(int i=l+1;i<h;i++){T v=a[base+i];int o=get(i),j=i;while(j>l&&cmp(j-1,v,o)>0){a[base+j]=a[base+j-1];set(j,get(j-1));j--;}a[base+j]=v;set(j,o);}}
 void heap(int l,int h){int len=h-l;for(int i=len/2-1;i>=0;i--)down(l,i,len);for(int j=len-1;j>0;j--){swap(l,l+j);down(l,0,j);}}
 void down(int l,int i,int n){while(i<n/2){int j=i*2+1;if(j+1<n&&cmp(l+j,l+j+1)<0)j++;if(cmp(l+i,l+j)>=0)return;swap(l+i,l+j);i=j;}}
 }
}
