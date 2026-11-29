package org.siddhanta.sutra.ss07.v3.halfmerge;

import java.util.Comparator;
import java.util.Objects;
/** Stable half-buffer merge experiment. O(n log n) time, ceil(n/2) refs. */
public final class HalfMergeSort {
 private HalfMergeSort(){}
 public static <T> void sort(T[] a,Comparator<? super T> c){Objects.requireNonNull(a);Objects.requireNonNull(c);int n=a.length;if(n<2)return;boolean up=true,down=true;for(int i=1;i<n;i++){int v=c.compare(a[i-1],a[i]);up&=v<=0;down&=v>0;if(!up&&!down)break;}if(up)return;if(down){for(int i=0,j=n-1;i<j;i++,j--){T t=a[i];a[i]=a[j];a[j]=t;}return;}int m=n/2;Object[] b=new Object[n-m];half(a,0,m,b,c);half(a,m,n,b,c);if(c.compare(a[m-1],a[m])<=0)return;System.arraycopy(a,0,b,0,m);merge(b,0,m,a,m,n,a,0,c);}
 @SuppressWarnings("unchecked") private static <T> void half(T[] a,int l,int h,Object[] b,Comparator<? super T> c){int len=h-l;for(int i=l;i<h;i+=16){int e=Math.min(h,i+16);for(int j=i+1;j<e;j++){T v=a[j];if(c.compare(a[j-1],v)<=0)continue;int x=i,y=j;while(x<y){int m=(x+y)>>>1;if(c.compare(a[m],v)<=0)x=m+1;else y=m;}for(int k=j;k>x;k--)a[k]=a[k-1];a[x]=v;}}
 boolean in=true;for(int width=16;width<len;){for(int i=0;i<len;){int m=i+Math.min(width,len-i),e=m+Math.min(width,len-m);if(in)merge(a,l+i,l+m,a,l+m,l+e,b,i,c);else merge(b,i,m,b,m,e,a,l+i,c);i=e;}in=!in;if(width>len/2)break;width*=2;}if(!in)System.arraycopy(b,0,a,l,len);
 }
 @SuppressWarnings("unchecked") private static <T> void merge(Object[] a,int i,int m,Object[] b,int j,int h,Object[] out,int k,Comparator<? super T> c){if(i==m){System.arraycopy(b,j,out,k,h-j);return;}if(j==h){System.arraycopy(a,i,out,k,m-i);return;}if(c.compare((T)a[m-1],(T)b[j])<=0){System.arraycopy(a,i,out,k,m-i);System.arraycopy(b,j,out,k+m-i,h-j);return;}T v=(T)a[i],u=(T)b[j];while(true){if(c.compare(v,u)<=0){out[k++]=v;if(++i==m)break;v=(T)a[i];}else{out[k++]=u;if(++j==h)break;u=(T)b[j];}}if(i<m)System.arraycopy(a,i,out,k,m-i);else if(j<h)System.arraycopy(b,j,out,k,h-j);}
}
