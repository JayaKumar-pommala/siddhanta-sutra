package org.siddhanta.sutra.ss07.v1.adaptive;


import java.util.Comparator;
import java.util.Objects;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;

/** SS-07 v1: invariant coordinate sorting; generic stable reference permutation. */
public final class Sort {
    private Sort() {}
    private static final int CUT=32, B=256, RANGE_CAP=65536;
    public enum Profile { AUTO, COORDINATE, LOCAL_INVARIANTS }
    public static void sort(int[] a) { sort(a,Profile.AUTO); }
    public static void sort(long[] a) { sort(a,Profile.AUTO); }
    public static void sort(int[] a,Profile profile) {
        Objects.requireNonNull(profile); int n=a.length;if(n<2)return;
        if(n<=CUT){insertion(a,0,n);return;}
        int first=a[0],prev=first,min=first,max=first,v=0;boolean asc=true,desc=true;
        for(int i=1;i<n;i++){int x=a[i];v|=x^first;asc&=prev<=x;desc&=prev>=x;min=Math.min(min,x);max=Math.max(max,x);prev=x;}
        if(asc)return;if(desc){reverse(a,0,n);return;}
        long span=(long)max-min+1;
        if(profile==Profile.AUTO && span<=RANGE_CAP && span<=n/8){int[] c=new int[(int)span];for(int x:a)c[x-min]++;int i=0;for(int j=0;j<c.length;j++)for(int t=c[j];t>0;t--)a[i++]=min+j;return;}
        split(a,0,n,v,0,new Work(4),profile==Profile.LOCAL_INVARIANTS);
    }
    public static void sort(long[] a,Profile profile) {
        Objects.requireNonNull(profile);int n=a.length;if(n<2)return;
        if(n<=CUT){insertion(a,0,n);return;}
        long first=a[0],prev=first,min=first,max=first,v=0;boolean asc=true,desc=true;
        for(int i=1;i<n;i++){long x=a[i];v|=x^first;asc&=prev<=x;desc&=prev>=x;min=Math.min(min,x);max=Math.max(max,x);prev=x;}
        if(asc)return;if(desc){reverse(a,0,n);return;}
        long diff=max-min;
        if(profile==Profile.AUTO && diff>=0 && diff<RANGE_CAP && diff<n/8-1){int[] c=new int[(int)diff+1];for(long x:a)c[(int)(x-min)]++;int i=0;for(int j=0;j<c.length;j++)for(int t=c[j];t>0;t--)a[i++]=min+j;return;}
        split(a,0,n,v,0,new Work(8),profile==Profile.LOCAL_INVARIANTS);
    }
    /** Three counters per digit, per depth; no allocation per partition. */
    private static final class Work {
        final int[][] count,start,next;
        Work(int depth){count=new int[depth][B];start=new int[depth][B];next=new int[depth][B];}
    }
    private static void split(int[] a,int lo,int hi,int mask,int depth,Work w,boolean local){
        if(hi-lo<2||mask==0)return;if(hi-lo<=CUT){insertion(a,lo,hi);return;}
        if(local&&depth>0){mask=0;int f=a[lo];for(int i=lo+1;i<hi;i++)mask|=a[i]^f;if(mask==0)return;}
        int shift=(31-Integer.numberOfLeadingZeros(mask))&~7;
        int[] c=w.count[depth],s=w.start[depth],p=w.next[depth];java.util.Arrays.fill(c,0);
        for(int i=lo;i<hi;i++)c[((a[i]^Integer.MIN_VALUE)>>>shift)&255]++;
        int off=lo;for(int j=0;j<B;j++){s[j]=p[j]=off;off+=c[j];}
        for(int j=0;j<B;j++) { int end=s[j]+c[j];while(p[j]<end){int i=p[j],x=a[i],d=((x^Integer.MIN_VALUE)>>>shift)&255;if(d==j){p[j]++;}else{int to=p[d]++;a[i]=a[to];a[to]=x;}} }
        int rest=mask & ((1<<shift)-1);if(rest==0)return;
        for(int j=0;j<B;j++)if(c[j]>1)split(a,s[j],s[j]+c[j],rest,depth+1,w,local);
    }
    private static void split(long[] a,int lo,int hi,long mask,int depth,Work w,boolean local){
        if(hi-lo<2||mask==0)return;if(hi-lo<=CUT){insertion(a,lo,hi);return;}
        if(local&&depth>0){mask=0;long f=a[lo];for(int i=lo+1;i<hi;i++)mask|=a[i]^f;if(mask==0)return;}
        int shift=(63-Long.numberOfLeadingZeros(mask))&~7;
        int[] c=w.count[depth],s=w.start[depth],p=w.next[depth];java.util.Arrays.fill(c,0);
        for(int i=lo;i<hi;i++)c[(int)(((a[i]^Long.MIN_VALUE)>>>shift)&255)]++;
        int off=lo;for(int j=0;j<B;j++){s[j]=p[j]=off;off+=c[j];}
        for(int j=0;j<B;j++){int end=s[j]+c[j];while(p[j]<end){int i=p[j];long x=a[i];int d=(int)(((x^Long.MIN_VALUE)>>>shift)&255);if(d==j)p[j]++;else{int to=p[d]++;a[i]=a[to];a[to]=x;}}}
        long rest=mask & ((1L<<shift)-1);if(rest==0)return;
        for(int j=0;j<B;j++)if(c[j]>1)split(a,s[j],s[j]+c[j],rest,depth+1,w,local);
    }
    private static void insertion(int[] a,int lo,int hi){for(int i=lo+1;i<hi;i++){int x=a[i],j=i;while(j>lo&&a[j-1]>x){a[j]=a[j-1];j--;}a[j]=x;}}
    private static void insertion(long[] a,int lo,int hi){for(int i=lo+1;i<hi;i++){long x=a[i];int j=i;while(j>lo&&a[j-1]>x){a[j]=a[j-1];j--;}a[j]=x;}}
    private static void reverse(int[] a,int lo,int hi){for(int j=hi-1;lo<j;lo++,j--){int x=a[lo];a[lo]=a[j];a[j]=x;}}
    private static void reverse(long[] a,int lo,int hi){for(int j=hi-1;lo<j;lo++,j--){long x=a[lo];a[lo]=a[j];a[j]=x;}}

    /** Stable integer-key order. Key extracted exactly once, original index is tie-breaker. */
    public static <T> void sortByInt(T[] a,ToIntFunction<? super T> key){
        Objects.requireNonNull(key);int n=a.length;if(n==0)return;
        long[] packed=new long[n];boolean ordered=true;int prev=0,min=0,max=0;
        for(int i=0;i<n;i++){int k=key.applyAsInt(a[i]);if(i==0)min=max=k;else{ordered&=prev<=k;min=Math.min(min,k);max=Math.max(max,k);}prev=k;packed[i]=((long)k<<32)|(i&0xffffffffL);}
        if(ordered)return;
        long span=(long)max-min+1;
        if(span<=RANGE_CAP&&span<=n/8){
            int[] c=new int[(int)span];for(long p:packed)c[(int)(p>>32)-min]++;
            int pos=0;for(int j=0;j<c.length;j++){int m=c[j];c[j]=pos;pos+=m;}
            for(int i=0;i<n;i++)packed[i]=c[(int)(packed[i]>>32)-min]++;
            // Forward destination map, exact stable placement; no second object array.
            for(int i=0;i<n;i++)while(packed[i]!=i){int j=(int)packed[i];T t=a[i];a[i]=a[j];a[j]=t;long q=packed[i];packed[i]=packed[j];packed[j]=q;}
            return;
        }
        sort(packed);
        // Sorted source map. Bit 31 is free for valid nonnegative Java indexes.
        for(int i=0;i<n;i++){if(((int)packed[i])<0)continue;T saved=a[i];int cur=i;
            while(true){int src=(int)packed[cur];packed[cur]|=0x80000000L;if(src==i){a[cur]=saved;break;}a[cur]=a[src];cur=src;}
        }
    }
    /** Stable long-key order. Two primitive position buffers, one immutable key array. */
    public static <T> void sortByLong(T[] a,ToLongFunction<? super T> key){
        Objects.requireNonNull(key);int n=a.length;if(n==0)return;long[] keys=new long[n];long first=0,prev=0,mask=0;boolean ordered=true;
        for(int i=0;i<n;i++){long k=key.applyAsLong(a[i]);if(i==0)first=k;else ordered&=prev<=k;prev=k;mask|=k^first;keys[i]=k;}
        if(ordered)return;
        int[] src=new int[n],dst=new int[n],c=new int[B];for(int i=0;i<n;i++)src[i]=i;
        for(int shift=0;shift<64;shift+=8){if(((mask>>>shift)&255)==0)continue;java.util.Arrays.fill(c,0);
            for(int i:src)c[(int)(((keys[i]^Long.MIN_VALUE)>>>shift)&255)]++;
            int off=0;for(int j=0;j<B;j++){int k=c[j];c[j]=off;off+=k;}
            for(int i:src)dst[c[(int)(((keys[i]^Long.MIN_VALUE)>>>shift)&255)]++]=i;
            int[] t=src;src=dst;dst=t;
        }
        for(int i=0;i<n;i++){if(src[i]<0)continue;T saved=a[i];int cur=i;
            while(true){int j=src[cur];src[cur]=~j;if(j==i){a[cur]=saved;break;}a[cur]=a[j];cur=j;}
        }
    }
    /** Stable comparator sort: detect ordered/reverse runs, then merge pairs. */
    public static <T> void sort(T[] a,Comparator<? super T> cmp){
        Objects.requireNonNull(cmp);int n=a.length;if(n<2)return;Object[] temp=null;
        while(true){int lo=0,merges=0;while(lo<n){int mid=run(a,lo,n,cmp);if(mid==n)break;int hi=run(a,mid,n,cmp);
                if(cmp.compare(a[mid-1],a[mid])>0){if(temp==null)temp=new Object[n/2];merge(a,lo,mid,hi,temp,cmp);}merges++;lo=hi;}
            if(merges==0)return;
        }
    }
    private static <T> int run(T[] a,int lo,int hi,Comparator<? super T> c){int j=lo+1;if(j==hi)return j;if(c.compare(a[j-1],a[j])>0){while(j<hi&&c.compare(a[j-1],a[j])>0)j++;for(int x=lo,y=j-1;x<y;x++,y--){T t=a[x];a[x]=a[y];a[y]=t;}}else{while(j<hi&&c.compare(a[j-1],a[j])<=0)j++;}return j;}
    @SuppressWarnings("unchecked")
    private static <T> void merge(T[] a,int lo,int mid,int hi,Object[] t,Comparator<? super T> c){
        int l=mid-lo,r=hi-mid;
        if(l<=r){System.arraycopy(a,lo,t,0,l);int i=0,j=mid,k=lo;while(i<l&&j<hi){T v=(T)t[i];if(c.compare(v,a[j])<=0){a[k++]=v;i++;}else a[k++]=a[j++];}while(i<l)a[k++]=(T)t[i++];}
        else {System.arraycopy(a,mid,t,0,r);int i=mid-1,j=r-1,k=hi-1;while(i>=lo&&j>=0){T v=(T)t[j];if(c.compare(a[i],v)>0)a[k--]=a[i--];else{a[k--]=v;j--;}}while(j>=0)a[k--]=(T)t[j--];}
    }
}
