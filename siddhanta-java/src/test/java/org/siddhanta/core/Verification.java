package org.siddhanta.core;
import java.util.*;
import java.util.function.*;

public final class Verification {
    private static long checks;
    private static void check(boolean b,String label){checks++;if(!b)throw new AssertionError(label);}
    record Sample(int key,long wide,int ordinal,String name) {}
    static final class Custom { final int id; final String label; Custom(int id,String label){this.id=id;this.label=label;} @Override public boolean equals(Object other){return other instanceof Custom x&&id==x.id;} @Override public int hashCode(){return id;} }
    private static int[] oracle(int[] a,int x){return java.util.stream.IntStream.range(0,a.length).filter(i->a[i]==x).toArray();}
    private static int[] oracle(long[] a,long x){return java.util.stream.IntStream.range(0,a.length).filter(i->a[i]==x).toArray();}
    public static void main(String[] args){
        Random r=new Random(321401);long search=0,sort=0,object=0;
        for(int n=0;n<=256;n++)for(int dist=0;dist<5;dist++){
            int[] a=new int[n];long[] b=new long[n];for(int i=0;i<n;i++){a[i]=switch(dist){case 0->r.nextInt();case 1->r.nextInt(13)-6;case 2->Integer.MIN_VALUE+(i%23)*256;case 3->i;default->n-i;};b[i]=switch(dist){case 0->r.nextLong();case 1->r.nextInt(13)-6;case 2->Long.MAX_VALUE-(i%23)*65536L;case 3->i;default->n-i;};}
            if(n>0&&dist==0){a[0]=Integer.MIN_VALUE;b[0]=Long.MIN_VALUE;a[n-1]=Integer.MAX_VALUE;b[n-1]=Long.MAX_VALUE;}
            for(int j=0;j<12;j++){int x=n>0&&j<6?a[r.nextInt(n)]:r.nextInt(21)-10;long y=n>0&&j<6?b[r.nextInt(n)]:r.nextInt(21)-10;int[] ea=oracle(a,x),eb=oracle(b,y);
                check(SiddhantaSearch.first(a,x)==(ea.length==0?-1:ea[0]),"first int");check(SiddhantaSearch.last(a,x)==(ea.length==0?-1:ea[ea.length-1]),"last int");check(Arrays.equals(SiddhantaSearch.all(a,x),ea),"all int");check(SiddhantaSearch.contains(a,x)==(ea.length!=0),"contains int");
                check(SiddhantaSearch.first(b,y)==(eb.length==0?-1:eb[0]),"first long");check(SiddhantaSearch.last(b,y)==(eb.length==0?-1:eb[eb.length-1]),"last long");check(Arrays.equals(SiddhantaSearch.all(b,y),eb),"all long");check(SiddhantaSearch.contains(b,y)==(eb.length!=0),"contains long");check(SiddhantaSearch.firstLanes(a,x)==(ea.length==0?-1:ea[0]),"lanes first int");check(SiddhantaSearch.lastLanes(a,x)==(ea.length==0?-1:ea[ea.length-1]),"lanes last int");check(SiddhantaSearch.firstLanes(b,y)==(eb.length==0?-1:eb[0]),"lanes first long");check(SiddhantaSearch.lastLanes(b,y)==(eb.length==0?-1:eb[eb.length-1]),"lanes last long");search+=12;}
            int[] exp=a.clone();Arrays.sort(exp);long[] exb=b.clone();Arrays.sort(exb);for(var p:SiddhantaSort.Profile.values()){int[] aa=a.clone();long[] bb=b.clone();SiddhantaSort.sort(aa,p);SiddhantaSort.sort(bb,p);check(Arrays.equals(aa,exp),"sort int "+n+" "+p);check(Arrays.equals(bb,exb),"sort long "+n+" "+p);sort+=2;}
            Sample[] data=new Sample[n];for(int i=0;i<n;i++)data[i]=new Sample(a[i],b[i],i,"k"+(i%5));
            Comparator<Sample> ci=Comparator.comparingInt(Sample::key),cl=Comparator.comparingLong(Sample::wide),cc=Comparator.comparing(Sample::name).thenComparingInt(Sample::key);
            Sample[] e=data.clone(),t=data.clone();Arrays.sort(e,ci);SiddhantaSort.sortByInt(t,Sample::key);check(Arrays.equals(e,t),"stable int-key "+n);for(int i=0;i<n;i++)check(e[i]==t[i],"identity int");object+=n+1;
            e=data.clone();t=data.clone();Arrays.sort(e,cl);SiddhantaSort.sortByLong(t,Sample::wide);check(Arrays.equals(e,t),"stable long-key "+n);for(int i=0;i<n;i++)check(e[i]==t[i],"identity long");object+=n+1;
            e=data.clone();t=data.clone();Arrays.sort(e,cc);SiddhantaSort.sort(t,cc);check(Arrays.equals(e,t),"stable comparator "+n);object++;
        }
        // High-cardinality and dense inputs, signed extrema and invariant noncontiguous bits.
        for(int n:new int[]{1000,16384,65537,1000000})for(int d=0;d<4;d++){
            int[] a=new int[n];long[] b=new long[n];for(int i=0;i<n;i++){a[i]=d==0?r.nextInt():d==1?r.nextInt(32)-16:d==2?r.nextInt()&0x01010101:Integer.MIN_VALUE+r.nextInt(256);b[i]=d==0?r.nextLong():d==1?r.nextInt(32)-16:d==2?r.nextLong()&0x0101010101010101L:Long.MAX_VALUE-r.nextInt(256);}
            int[] ea=a.clone();long[] eb=b.clone();Arrays.sort(ea);Arrays.sort(eb);for(var p:SiddhantaSort.Profile.values()){int[] x=a.clone();long[] y=b.clone();SiddhantaSort.sort(x,p);SiddhantaSort.sort(y,p);check(Arrays.equals(x,ea),"large int");check(Arrays.equals(y,eb),"large long");sort+=2;}
        }
        Custom[] c={new Custom(9,"a"),null,new Custom(3,"b"),new Custom(9,"c"),null};check(SiddhantaSearch.first(c,new Custom(9,"other"))==0,"equals");check(SiddhantaSearch.last(c,new Custom(9,"other"))==3,"last equals");check(SiddhantaSearch.contains(c,null),"contains null");check(Arrays.equals(SiddhantaSearch.all(c,null),new int[]{1,4}),"null all");check(SiddhantaSearch.firstBy(c,x->x==null?null:x.label,"c")==3,"nested key");check(SiddhantaSearch.lastBy(c,x->x==null?null:x.label,null)==4,"null key");check(Arrays.equals(SiddhantaSearch.allBy(c,x->x==null?null:x.label,null),new int[]{1,4}),"all keys");
        check(SiddhantaSearch.firstByInt(c,x->x==null?-1:x.id,9)==0,"first by int");check(SiddhantaSearch.lastByInt(c,x->x==null?-1:x.id,9)==3,"last by int");check(SiddhantaSearch.firstByLong(c,x->x==null?-1:x.id,3)==2,"first by long");check(SiddhantaSearch.lastByLong(c,x->x==null?-1:x.id,9)==3,"last by long");check(Arrays.equals(SiddhantaSearch.allByInt(c,x->x==null?-1:x.id,9),new int[]{0,3}),"all by int");check(Arrays.equals(SiddhantaSearch.allByLong(c,x->x==null?-1:x.id,9),new int[]{0,3}),"all by long");object+=13;
        int[] calls={0};check(SiddhantaSearch.firstWhere(c,x->{calls[0]++;return x==null;})==1&&calls[0]==2,"predicate short circuit");calls[0]=0;check(SiddhantaSearch.lastWhere(c,x->{calls[0]++;return x==null;})==4&&calls[0]==1,"reverse short circuit");calls[0]=0;check(Arrays.equals(SiddhantaSearch.allWhere(c,x->{calls[0]++;return x==null;}),new int[]{1,4})&&calls[0]==5,"one evaluation");object+=3;
        Comparator<Custom> nulls=Comparator.nullsFirst(Comparator.comparingInt(x->x.id));Custom[] cc=c.clone(),dd=c.clone();Arrays.sort(cc,nulls);SiddhantaSort.sort(dd,nulls);for(int i=0;i<c.length;i++)check(cc[i]==dd[i],"null comparator stable");object+=c.length;
        calls[0]=0;Custom[] t=c.clone();SiddhantaSort.sortByInt(t,x->{calls[0]++;return x==null?-1:x.id;});check(calls[0]==c.length,"once int extraction");calls[0]=0;t=c.clone();SiddhantaSort.sortByLong(t,x->{calls[0]++;return x==null?-1:x.id;});check(calls[0]==c.length,"once long extraction");object+=2;
        // Force dense stable destination path and arbitrary custom object identity.
        Custom[] large=new Custom[100000];for(int i=0;i<large.length;i++)large[i]=new Custom(r.nextInt(8)-4,""+i);
        Custom[] expected=large.clone();Arrays.sort(expected,Comparator.comparingInt(x->x.id));SiddhantaSort.sortByInt(large,x->x.id);for(int i=0;i<large.length;i++)check(large[i]==expected[i],"dense stable identity");object+=large.length;
        System.out.printf(Locale.ROOT,"{\"search_assertions\":%d,\"primitive_sort_assertions\":%d,\"object_assertions\":%d,\"total_assertions\":%d,\"observed_failures\":0}%n",search,sort,object,checks);
    }
}
