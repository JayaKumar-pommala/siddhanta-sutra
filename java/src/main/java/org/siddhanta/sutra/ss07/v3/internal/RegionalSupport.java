package org.siddhanta.sutra.ss07.v3.internal;
import java.util.*;
import java.util.function.*;
import org.siddhanta.sutra.ss07.v3.ordinal.OrdinalSort;
/** Internal stable partition, sparse repair, rotation and local sorting primitives. */
public final class RegionalSupport {
 private RegionalSupport() {}
    /** Exact sparse-disorder route. An inexpensive sample is only an eligibility
     * heuristic. No mutation until the retained subsequence is fully verified. */
    public static <T> boolean sparseRepair(T[] a,Comparator<? super T> c,int cap){
        int n=a.length,limit=Math.min(cap,n/8);if(limit<2)return false;
        int sample=Math.min(256,n-1),bad=0;for(int j=0;j<sample;j++){int i=(int)((long)j*(n-1)/sample);if(c.compare(a[i],a[i+1])>0&&++bad>sample/12)return false;}
        // Retain a monotone subsequence. When an adjacent retained pair
        // violates order, remove both endpoints. The gap between them consists
        // solely of already removed positions. Coalesce that gap in O(1).
        long[] runs=new long[Math.min(16,limit/2)];int nr=0,k=0,prev=0;
        for(int i=1;i<n;i++){
            if(prev<0||c.compare(a[prev],a[i])<=0){prev=i;continue;}
            k+=2;if(k>limit)return false;int l=prev;
            if(nr>0&&(int)(runs[nr-1]>>>32)==prev+1)nr--;
            if(nr>0&&(int)runs[nr-1]==prev){l=(int)(runs[--nr]>>>32);}
            if(nr==runs.length)runs=Arrays.copyOf(runs,Math.min(limit/2,runs.length*2));
            runs[nr++]=((long)l<<32)|(i+1L);prev=l-1;
        }
        if(k==0)return true;
        int[] pos=new int[k],order=new int[k],temp=new int[k];Object[] removed=new Object[k];int j=0;
        for(int t=0;t<nr;t++)for(int i=(int)(runs[t]>>>32);i<(int)runs[t];i++){pos[j]=i;removed[j]=a[i];order[j]=j;j++;}
        if(j!=k)throw new AssertionError("interval cardinality");
        sortRemoved(removed,order,temp,c);
        // Compact retained references by whole runs, then reconstruct the
        // original stable order by exact insertion boundaries. For original
        // removed position pos[q], exactly pos[q]-q retained items preceded it.
        int read=0,write=0;for(int t=0;t<nr;t++){int p=(int)(runs[t]>>>32),len=p-read;System.arraycopy(a,read,a,write,len);write+=len;read=(int)runs[t];}System.arraycopy(a,read,a,write,n-read);
        int h=n-k,d=n;
        for(int t=k-1;t>=0;t--){int q=order[t];@SuppressWarnings("unchecked") T v=(T)removed[q];int l=lower(a,0,h,v,c),u=l<h&&c.compare(a[l],v)==0?upper(a,l,h,v,c):l;int split=Math.max(l,Math.min(u,pos[q]-q));int len=h-split;d-=len;System.arraycopy(a,split,a,d,len);a[--d]=v;h=split;}
        return true;
    }
    @SuppressWarnings("unchecked") private static <T> void sortRemoved(Object[] refs,int[] order,int[] temp,Comparator<? super T> c){
        int n=order.length;int[] src=order,dst=temp;
        for(int w=1;w<n;w*=2){for(int lo=0;lo<n;lo+=2*w){int m=Math.min(lo+w,n),hi=Math.min(lo+2*w,n),i=lo,j=m,k=lo;while(i<m&&j<hi){if(c.compare((T)refs[src[i]],(T)refs[src[j]])<=0)dst[k++]=src[i++];else dst[k++]=src[j++];}if(i<m)System.arraycopy(src,i,dst,k,m-i);else if(j<hi)System.arraycopy(src,j,dst,k,hi-j);}int[] a=src;src=dst;dst=a;}if(src!=order)System.arraycopy(src,0,order,0,n);
    }
    private static <T> int lower(T[] a,int l,int h,T x,Comparator<? super T> c){while(l<h){int m=(l+h)>>>1;if(c.compare(a[m],x)<0)l=m+1;else h=m;}return l;}
    private static <T> int upper(T[] a,int l,int h,T x,Comparator<? super T> c){while(l<h){int m=(l+h)>>>1;if(c.compare(a[m],x)<=0)l=m+1;else h=m;}return l;}

 public static final class Work<T>{
  final T[] a;final Comparator<? super T> c;public final int cap;final Object[] buf;public int[] totals;char[] ord;int base;
  public Work(T[] a,Comparator<? super T> c,int cap){this.a=a;this.c=c;this.cap=cap;buf=new Object[cap];}
  public boolean partition(int b,ToIntFunction<T> f){int n=a.length;byte[] tag=new byte[cap];int[] offsets=new int[b];int[][] rows=new int[32][b];int[] starts=new int[32],ends=new int[32],level=new int[32];int depth=0;
   for(int l=0;l<n;){int len=Math.min(cap,n-l),h=l+len;int[] row=rows[depth];Arrays.fill(row,0);for(int i=0;i<len;i++){int k=f.applyAsInt(a[l+i]);if(k<0)return false;tag[i]=(byte)k;row[k]++;}int off=0;for(int j=0;j<b;j++){offsets[j]=off;off+=row[j];}for(int i=0;i<len;i++)buf[offsets[tag[i]&255]++]=a[l+i];System.arraycopy(buf,0,a,l,len);starts[depth]=l;ends[depth]=h;level[depth]=0;depth++;
    while(depth>1&&level[depth-2]==level[depth-1]){int k=depth-2;groups(starts[k],ends[k],ends[k+1],rows[k],rows[k+1],0,b);for(int j=0;j<b;j++)rows[k][j]+=rows[k+1][j];ends[k]=ends[k+1];level[k]++;depth--; } l=h;}
   while(depth>1){int k=depth-2;groups(starts[k],ends[k],ends[k+1],rows[k],rows[k+1],0,b);for(int j=0;j<b;j++)rows[k][j]+=rows[k+1][j];ends[k]=ends[k+1];depth--; }totals=rows[0];return true;
  }
  void groups(int l,int m,int h,int[] x,int[] y,int low,int high){if(l==m||m==h||high-low<=1)return;int g=(low+high)>>>1,p=l,q=m;for(int j=low;j<g;j++){p+=x[j];q+=y[j];}int z=p+q-m;rotate(p,m,q);groups(l,p,z,x,y,low,g);groups(z,q,h,x,y,g,high);}
  void rotate(int l,int m,int h){while(l<m&&m<h){int x=m-l,y=h-m;if(x<=cap){System.arraycopy(a,l,buf,0,x);System.arraycopy(a,m,a,l,y);System.arraycopy(buf,0,a,l+y,x);return;}if(y<=cap){System.arraycopy(a,m,buf,0,y);System.arraycopy(a,l,a,l+y,x);System.arraycopy(buf,0,a,l,y);return;}if(x<=y){swap(l,m,x);l+=x;m+=x;}else{swap(m-y,m,y);h=m;m-=y;}}}
  void swap(int l,int r,int n){for(int i=0;i<n;){int k=Math.min(cap,n-i);System.arraycopy(a,l+i,buf,0,k);System.arraycopy(a,r+i,a,l+i,k);System.arraycopy(buf,0,a,r+i,k);i+=k;}}
  // A region is already stable in encounter order, so a 16-bit local ordinal
  // suffices for <=65536 objects; reuse the same ordinal buffer in every region.
  public void ordinal(int l,int h){int n=h-l;boolean ordered=true;for(int i=l+1;i<h;i++)if(c.compare(a[i-1],a[i])>0){ordered=false;break;}if(ordered)return;if(n>65536){OrdinalSort.local(a,c,l,h);return;}if(ord==null)ord=new char[65536];base=l;for(int i=0;i<n;i++)ord[i]=(char)i;intro(0,n,2*(31-Integer.numberOfLeadingZeros(n)));}
  int cmp(int i,int j){int k=c.compare(a[base+i],a[base+j]);return k!=0?k:Integer.compare(ord[i],ord[j]);}
  int cmp(int i,T v,char o){int k=c.compare(a[base+i],v);return k!=0?k:Integer.compare(ord[i],o);}
  void oswap(int i,int j){if(i==j)return;T t=a[base+i];a[base+i]=a[base+j];a[base+j]=t;char q=ord[i];ord[i]=ord[j];ord[j]=q;}
  void intro(int l,int h,int depth){while(h-l>20){if(depth--==0){heap(l,h);return;}int m=(l+h)>>>1;if(cmp(l,m)>0)oswap(l,m);if(cmp(m,h-1)>0)oswap(m,h-1);if(cmp(l,m)>0)oswap(l,m);T p=a[base+m];char o=ord[m];int i=l,j=h-1;while(i<=j){while(cmp(i,p,o)<0)i++;while(cmp(j,p,o)>0)j--;if(i<=j){oswap(i,j);i++;j--;}}if(j+1-l<h-i){intro(l,j+1,depth);l=i;}else{intro(i,h,depth);h=j+1;}}
   for(int i=l+1;i<h;i++){T v=a[base+i];char o=ord[i];int j=i;while(j>l&&cmp(j-1,v,o)>0){a[base+j]=a[base+j-1];ord[j]=ord[j-1];j--;}a[base+j]=v;ord[j]=o;}}
  void heap(int l,int h){int n=h-l;for(int i=n/2-1;i>=0;i--)down(l,i,n);for(int j=n-1;j>0;j--){oswap(l,l+j);down(l,0,j);}}
  void down(int l,int i,int n){while(i<n/2){int j=i*2+1;if(j+1<n&&cmp(l+j,l+j+1)<0)j++;if(cmp(l+i,l+j)>=0)return;oswap(l+i,l+j);i=j;}}
  public void local(int l,int h){if(h-l<=24){insertion(l,h);return;}if(h-l<=cap*2){for(int i=l;i<h;i+=24)insertion(i,Math.min(h,i+24));for(int w=24;w<h-l;w*=2){for(int i=l;i<h-w;i+=2*w)merge(i,i+w,Math.min(h,i+2*w));}return;}int m=(l+h)>>>1;local(l,m);local(m,h);merge(l,m,h);}
  void insertion(int l,int h){for(int i=l+1;i<h;i++){T v=a[i];if(c.compare(a[i-1],v)<=0)continue;int p=upper(l,i,v);int len=i-p;if(len>3)System.arraycopy(a,p,a,p+1,len);else for(int j=i;j>p;j--)a[j]=a[j-1];a[p]=v;}}
  int lower(int l,int h,T v){while(l<h){int m=(l+h)>>>1;if(c.compare(a[m],v)<0)l=m+1;else h=m;}return l;}
  int upper(int l,int h,T v){while(l<h){int m=(l+h)>>>1;if(c.compare(a[m],v)<=0)l=m+1;else h=m;}return l;}
  @SuppressWarnings("unchecked") void merge(int l,int m,int h){if(l==m||m==h||c.compare(a[m-1],a[m])<=0)return;int x=m-l,y=h-m;
   if(x<=cap&&x<=y){System.arraycopy(a,l,buf,0,x);int i=0,j=m,k=l;T v=(T)buf[i],u=a[j];while(true){if(c.compare(v,u)<=0){a[k++]=v;if(++i==x)break;v=(T)buf[i];}else{a[k++]=u;if(++j==h)break;u=a[j];}}if(i<x)System.arraycopy(buf,i,a,k,x-i);return;}
   if(y<=cap){System.arraycopy(a,m,buf,0,y);int i=m-1,j=y-1,k=h-1;T u=a[i],v=(T)buf[j];while(true){if(c.compare(u,v)>0){a[k--]=u;if(--i<l)break;u=a[i];}else{a[k--]=v;if(--j<0)break;v=(T)buf[j];}}if(j>=0)System.arraycopy(buf,0,a,l,j+1);return;}
   int p,q;if(x>y){p=l+x/2;q=lower(m,h,a[p]);}else{q=m+y/2;p=upper(l,m,a[q]);}int z=p+q-m;rotate(p,m,q);merge(l,p,z);merge(z,q,h);
  }
  @SuppressWarnings("unchecked") public void radix(int l,int len,ToLongFunction<? super T> key,int width,long[] k,long[] t,int[] count){long base=key.applyAsLong(a[l]),mask=0;k[0]=base;for(int i=1;i<len;i++){k[i]=key.applyAsLong(a[l+i]);mask|=k[i]^base;}boolean in=true;for(int shift=0;shift<width;shift+=8){if(((mask>>>shift)&255)==0)continue;int sign=shift==width-8?128:0;Arrays.fill(count,0);for(int i=0;i<len;i++)count[((int)(k[i]>>>shift)&255)^sign]++;int p=0;for(int j=0;j<256;j++){int v=count[j];count[j]=p;p+=v;}if(in){for(int i=0;i<len;i++){long v=k[i];int j=count[((int)(v>>>shift)&255)^sign]++;t[j]=v;buf[j]=a[l+i];}}else{for(int i=0;i<len;i++){long v=k[i];int j=count[((int)(v>>>shift)&255)^sign]++;t[j]=v;a[l+j]=(T)buf[i];}}long[] z=k;k=t;t=z;in=!in;}if(!in)System.arraycopy(buf,0,a,l,len);}
 }
}
