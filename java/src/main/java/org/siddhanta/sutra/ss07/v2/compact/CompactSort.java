package org.siddhanta.sutra.ss07.v2.compact;


import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;

/** SS-07 v2. Stable bounded-buffer sort. No full-length auxiliary array.
 * Numeric block modes extract keys per block; merge comparisons may re-extract.
 * Keys/comparator must be deterministic and ordering must not change during sort.
 */
public final class CompactSort {
    private CompactSort() {}
    public static final int DEFAULT_BUFFER=32768;
    private static final int MIN_RUN=32;
    public static <T> void sort(T[] a,Comparator<? super T> c){sort(a,c,DEFAULT_BUFFER);}
    public static <T> void sort(T[] a,Comparator<? super T> c,int capacity){
        Objects.requireNonNull(a);Objects.requireNonNull(c);validate(capacity);int n=a.length;if(n<2)return;
        int first=run(a,0,n,c);if(first==n)return;
        if(n>=2048&&sparseRepair(a,c,capacity))return;
        if(n>=4096&&classSort(a,c,capacity))return;
        Work<T> w=new Work<>(a,c,Math.min(capacity,n/2));
        int lo=0,hi=first;while(lo<n){if(lo!=0)hi=run(a,lo,n,c);int end=lo+Math.min(n-lo,MIN_RUN);if(hi<end){insertion(a,lo,hi,end,c);hi=end;}w.push(lo,hi);lo=hi;}
        w.finish();
    }
    public static <T> void sortByInt(T[] a,ToIntFunction<? super T> key){sortByInt(a,key,DEFAULT_BUFFER);}
    public static <T> void sortByLong(T[] a,ToLongFunction<? super T> key){sortByLong(a,key,DEFAULT_BUFFER);}
    public static <T> void sortByInt(T[] a,ToIntFunction<? super T> key,int capacity){Objects.requireNonNull(key);numeric(a,x->key.applyAsInt(x),Comparator.comparingInt(key),capacity,true);}
    public static <T> void sortByLong(T[] a,ToLongFunction<? super T> key,int capacity){Objects.requireNonNull(key);numeric(a,key,Comparator.comparingLong(key),capacity,false);}
    private static void validate(int b){if(b<1||b>1048576)throw new IllegalArgumentException("buffer must be 1..1048576");}
    private static <T> void numeric(T[] a,ToLongFunction<? super T> key,Comparator<? super T> cmp,int capacity,boolean isInt){
        Objects.requireNonNull(a);validate(capacity);int n=a.length;if(n<2)return;
        int first=run(a,0,n,cmp);if(first==n)return;
        if(n>=2048&&sparseRepair(a,cmp,capacity))return;
        if(n>=4096&&classSort(a,cmp,capacity))return;
        int b=Math.min(capacity,Math.max(1,n/2));Work<T> w=new Work<>(a,cmp,b);
        // Local mathematical coordinates only. A stable digit scatter moves references
        // together with keys. No permutation-wide key array or reference array.
        long[] ka=new long[b],kb=new long[b];Object[] refs=w.buffer(b);int[] count=new int[256];
        for(int lo=0;lo<n;){int len=Math.min(b,n-lo),hi=lo+len;long mask=0,base=key.applyAsLong(a[lo]),prev=base;ka[0]=base;boolean ordered=true;
            for(int i=1;i<len;i++){long k=key.applyAsLong(a[lo+i]);ka[i]=k;mask|=k^base;ordered&=prev<=k;prev=k;}
            if(!ordered){boolean inArray=true;long[] src=ka,dst=kb;int width=isInt?32:64;
                for(int shift=0;shift<width;shift+=8){if(((mask>>>shift)&255)==0)continue;Arrays.fill(count,0);for(int i=0;i<len;i++)count[digit(src[i],shift,width)]++;
                    int off=0;for(int j=0;j<256;j++){int t=count[j];count[j]=off;off+=t;}
                    if(inArray){for(int i=0;i<len;i++){long k=src[i];int p=count[digit(k,shift,width)]++;dst[p]=k;refs[p]=a[lo+i];}}
                    else{for(int i=0;i<len;i++){long k=src[i];int p=count[digit(k,shift,width)]++;dst[p]=k;@SuppressWarnings("unchecked") T v=(T)refs[i];a[lo+p]=v;}}
                    long[] t=src;src=dst;dst=t;inArray=!inArray;
                }if(!inArray)System.arraycopy(refs,0,a,lo,len);
            }w.push(lo,hi);lo=hi;
        }w.finish();
    }
    /** Limited comparator equivalence classes: sample for eligibility, then
     * exact comparison for each item. Unrecognized classes use ordinary runs. */
    @SuppressWarnings("unchecked") private static <T> boolean classSort(T[] a,Comparator<? super T> c,int cap){
        int n=a.length;if(cap<256)return false;Object[] reps=new Object[32];int u=0;
        for(int j=0;j<128;j++){T v=a[(int)((long)j*n/128)];int l=0,h=u;while(l<h){int m=(l+h)>>>1;if(c.compare((T)reps[m],v)<0)l=m+1;else h=m;}
            if(l<u&&c.compare((T)reps[l],v)==0)continue;if(u==reps.length)return false;System.arraycopy(reps,l,reps,l+1,u-l);reps[l]=v;u++;}
        int b=Math.min(n/2,cap);Work<T> w=new Work<>(a,c,b);Object[] buf=w.buffer(b);byte[] tags=new byte[b];int[] counts=new int[u];int[] offsets=new int[u];int[][] regions=new int[64][u];int[] starts=new int[64],ends=new int[64],levels=new int[64];int depth=0;
        for(int lo=0;lo<n;){int len=Math.min(b,n-lo),hi=lo+len;boolean good=true;Arrays.fill(counts,0);
            for(int i=0;i<len;i++){T v=a[lo+i];int l=0,h=u-1,found=-1;while(l<=h){int m=(l+h)>>>1,k=c.compare(v,(T)reps[m]);if(k==0){found=m;break;}if(k<0)h=m-1;else l=m+1;}if(found<0){good=false;break;}tags[i]=(byte)found;counts[found]++;}
            if(!good){ // No current block has been changed. Existing runs are stable.
                for(int i=0;i<depth;i++)w.push(starts[i],ends[i]);
                for(int p=lo;p<n;){int q=run(a,p,n,c),end=p+Math.min(n-p,MIN_RUN);if(q<end){insertion(a,p,q,end,c);q=end;}w.push(p,q);p=q;}
                w.finish();return true;
            }
            int off=0;for(int j=0;j<u;j++){offsets[j]=off;off+=counts[j];}for(int i=0;i<len;i++)buf[offsets[tags[i]]++]=a[lo+i];System.arraycopy(buf,0,a,lo,len);
            starts[depth]=lo;ends[depth]=hi;levels[depth]=0;System.arraycopy(counts,0,regions[depth],0,u);depth++;
            while(depth>1&&levels[depth-2]==levels[depth-1]){int k=depth-2;w.mergeGroups(starts[k],ends[k],ends[k+1],regions[k],regions[k+1],0,u);for(int j=0;j<u;j++)regions[k][j]+=regions[k+1][j];ends[k]=ends[k+1];levels[k]++;depth--;}
            lo=hi;
        }
        while(depth>1){int k=depth-2;w.mergeGroups(starts[k],ends[k],ends[k+1],regions[k],regions[k+1],0,u);for(int j=0;j<u;j++)regions[k][j]+=regions[k+1][j];ends[k]=ends[k+1];depth--;}
        return true;
    }
    /** Exact sparse-disorder route. An inexpensive sample is only an eligibility
     * heuristic. No mutation until the retained subsequence is fully verified. */
    private static <T> boolean sparseRepair(T[] a,Comparator<? super T> c,int cap){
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
        for(int t=k-1;t>=0;t--){int q=order[t];@SuppressWarnings("unchecked") T v=(T)removed[q];int l=lower(a,0,h,v,c),u=upper(a,l,h,v,c);int split=Math.max(l,Math.min(u,pos[q]-q));int len=h-split;d-=len;System.arraycopy(a,split,a,d,len);a[--d]=v;h=split;}
        return true;
    }
    @SuppressWarnings("unchecked") private static <T> void sortRemoved(Object[] refs,int[] order,int[] temp,Comparator<? super T> c){
        int n=order.length;int[] src=order,dst=temp;
        for(int w=1;w<n;w*=2){for(int lo=0;lo<n;lo+=2*w){int m=Math.min(lo+w,n),hi=Math.min(lo+2*w,n),i=lo,j=m,k=lo;while(i<m&&j<hi){if(c.compare((T)refs[src[i]],(T)refs[src[j]])<=0)dst[k++]=src[i++];else dst[k++]=src[j++];}if(i<m)System.arraycopy(src,i,dst,k,m-i);else if(j<hi)System.arraycopy(src,j,dst,k,hi-j);}int[] a=src;src=dst;dst=a;}if(src!=order)System.arraycopy(src,0,order,0,n);
    }
    private static int digit(long k,int shift,int width){return (int)((k>>>shift)&255)^(shift==width-8?128:0);}
    private static <T> int run(T[] a,int lo,int hi,Comparator<? super T> c){int j=lo+1;if(j>=hi)return hi;if(c.compare(a[lo],a[j])>0){while(++j<hi&&c.compare(a[j-1],a[j])>0){}reverse(a,lo,j);}else while(++j<hi&&c.compare(a[j-1],a[j])<=0){}return j;}
    private static <T> void insertion(T[] a,int lo,int start,int hi,Comparator<? super T> c){for(int i=start;i<hi;i++){T x=a[i];if(c.compare(a[i-1],x)<=0)continue;int l=upper(a,lo,i,x,c);System.arraycopy(a,l,a,l+1,i-l);a[l]=x;}}
    private static <T> int lower(T[] a,int l,int h,T x,Comparator<? super T> c){while(l<h){int m=(l+h)>>>1;if(c.compare(a[m],x)<0)l=m+1;else h=m;}return l;}
    private static <T> int upper(T[] a,int l,int h,T x,Comparator<? super T> c){while(l<h){int m=(l+h)>>>1;if(c.compare(a[m],x)<=0)l=m+1;else h=m;}return l;}
    private static <T> void reverse(T[] a,int l,int h){for(int j=h-1;l<j;l++,j--){T x=a[l];a[l]=a[j];a[j]=x;}}
    private static final class Work<T>{
        final T[] a;final Comparator<? super T> c;final int cap;Object[] tmp;final int[] starts=new int[64],ends=new int[64];int size;
        Work(T[] a,Comparator<? super T> c,int cap){this.a=a;this.c=c;this.cap=cap;}
        void push(int l,int h){starts[size]=l;ends[size++]=h;while(size>1){int k=size-2;int x=ends[k]-starts[k],y=ends[k+1]-starts[k+1];if(size>2&&ends[k-1]-starts[k-1]<= (long)x+y){if(ends[k-1]-starts[k-1]<y)k--;mergeAt(k);}else if(x<=y)mergeAt(k);else break;}}
        void finish(){while(size>1){int k=size-2;if(k>0&&ends[k-1]-starts[k-1]<ends[k+1]-starts[k+1])k--;mergeAt(k);}}
        void mergeAt(int k){merge(starts[k],ends[k],ends[k+1]);ends[k]=ends[k+1];for(int j=k+1;j<size-1;j++){starts[j]=starts[j+1];ends[j]=ends[j+1];}size--;}
        Object[] buffer(int n){if(tmp==null)tmp=new Object[cap];return tmp;}
        void rotate(int l,int m,int h){while(l<m&&m<h){int x=m-l,y=h-m;if(x<=cap){Object[] t=buffer(x);System.arraycopy(a,l,t,0,x);System.arraycopy(a,m,a,l,y);System.arraycopy(t,0,a,l+y,x);return;}if(y<=cap){Object[] t=buffer(y);System.arraycopy(a,m,t,0,y);System.arraycopy(a,l,a,l+y,x);System.arraycopy(t,0,a,l,y);return;}if(x<=y){swapBlocks(l,m,x);l+=x;m+=x;}else{swapBlocks(m-y,m,y);h=m;m-=y;}}}
        void swapBlocks(int l,int r,int n){Object[] t=buffer(cap);for(int i=0;i<n;){int z=Math.min(cap,n-i);System.arraycopy(a,l+i,t,0,z);System.arraycopy(a,r+i,a,l+i,z);System.arraycopy(t,0,a,r+i,z);i+=z;}}
        // The class counts certify every boundary. No comparator call in the merge.
        void mergeGroups(int l,int m,int h,int[] left,int[] right,int lo,int hi){if(l==m||m==h||hi-lo<=1)return;int g=(lo+hi)>>>1,x=0,y=0;for(int j=lo;j<g;j++){x+=left[j];y+=right[j];}int p=l+x,q=m+y,z=p+y;rotate(p,m,q);mergeGroups(l,p,z,left,right,lo,g);mergeGroups(z,q,h,left,right,g,hi);}
        @SuppressWarnings("unchecked") int upperTemp(Object[] t,int l,int h,T v){int step=1;while(step<h-l&&c.compare((T)t[l+step-1],v)<=0){if(step>(h-l)/2){step=h-l;break;}step*=2;}int low=l+step/2,high=l+Math.min(step,h-l); // use safe original low if final step was capped
            low=l;while(low<high){int m=(low+high)>>>1;if(c.compare((T)t[m],v)<=0)low=m+1;else high=m;}return low;}
        int gallopLower(int l,int h,T v){int step=1;while(step<h-l&&c.compare(a[l+step-1],v)<0){if(step>(h-l)/2){step=h-l;break;}step*=2;}return lower(a,l,l+Math.min(step,h-l),v,c);}
        int gallopUpperBack(int l,int h,T v){int step=1;while(step<h-l&&c.compare(a[h-step],v)>0){if(step>(h-l)/2){step=h-l;break;}step*=2;}return upper(a,h-Math.min(step,h-l),h,v,c);}
        @SuppressWarnings("unchecked") int lowerTempBack(Object[] t,int l,int h,T v){int step=1;while(step<h-l&&c.compare((T)t[h-step],v)>=0){if(step>(h-l)/2){step=h-l;break;}step*=2;}l=h-Math.min(step,h-l);while(l<h){int m=(l+h)>>>1;if(c.compare((T)t[m],v)<0)l=m+1;else h=m;}return l;}
        @SuppressWarnings("unchecked") void merge(int l,int m,int h){if(l==m||m==h||c.compare(a[m-1],a[m])<=0)return;l=upper(a,l,m,a[m],c);h=lower(a,m,h,a[m-1],c);int x=m-l,y=h-m;if(x==0||y==0)return;
            if(x<=cap&&x<=y){Object[] t=buffer(x);System.arraycopy(a,l,t,0,x);int i=0,j=m,k=l,win=0;while(i<x&&j<h){T v=(T)t[i];if(c.compare(v,a[j])<=0){a[k++]=v;i++;win=win>=0?win+1:1;if(win>=7&&i<x){int z=upperTemp(t,i,x,a[j]);int len=z-i;System.arraycopy(t,i,a,k,len);i=z;k+=len;win=0;}}else{a[k++]=a[j++];win=win<=0?win-1:-1;if(win<=-7&&j<h){int z=gallopLower(j,h,v);int len=z-j;System.arraycopy(a,j,a,k,len);j=z;k+=len;win=0;}}}if(i<x)System.arraycopy(t,i,a,k,x-i);return;}
            if(y<=cap){Object[] t=buffer(y);System.arraycopy(a,m,t,0,y);int i=m-1,j=y-1,k=h-1,win=0;while(i>=l&&j>=0){T v=(T)t[j];if(c.compare(a[i],v)>0){a[k--]=a[i--];win=win>=0?win+1:1;if(win>=7&&i>=l){int z=gallopUpperBack(l,i+1,v);int len=i+1-z;System.arraycopy(a,z,a,k-len+1,len);i=z-1;k-=len;win=0;}}else{a[k--]=v;j--;win=win<=0?win-1:-1;if(win<=-7&&j>=0){int z=lowerTempBack(t,0,j+1,a[i]);int len=j+1-z;System.arraycopy(t,z,a,k-len+1,len);j=z-1;k-=len;win=0;}}}if(j>=0)System.arraycopy(t,0,a,l,j+1);return;}
            int p,q;if(x>y){p=l+x/2;q=lower(a,m,h,a[p],c);}else{q=m+y/2;p=upper(a,l,m,a[q],c);}int z=p+(q-m);rotate(p,m,q);merge(l,p,z);merge(z,q,h);
        }
    }
}
