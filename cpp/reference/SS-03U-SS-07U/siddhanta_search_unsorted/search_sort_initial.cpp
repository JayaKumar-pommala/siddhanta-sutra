#include <algorithm>
#include <array>
#include <cassert>
#include <chrono>
#include <cstdint>
#include <iostream>
#include <limits>
#include <numeric>
#include <random>
#include <string>
#include <unordered_map>
#include <vector>
#include <immintrin.h>
using U=uint64_t;using I=uint32_t;using Z=size_t;
constexpr I MISSING=UINT32_MAX;
// Same contract throughout: first original position, or UINT32_MAX.
I linear(const std::vector<U>&a,U x){auto it=std::find(a.begin(),a.end(),x);return it==a.end()?MISSING:I(it-a.begin());}
__attribute__((target("avx2"))) I scan_avx(const std::vector<U>&a,U x){Z i=0;auto needle=_mm256_set1_epi64x((long long)x);for(;i+4<=a.size();i+=4){auto z=_mm256_loadu_si256((const __m256i*)(a.data()+i));unsigned m=_mm256_movemask_pd(_mm256_castsi256_pd(_mm256_cmpeq_epi64(z,needle)));if(m)return I(i+__builtin_ctz(m));}for(;i<a.size();++i)if(a[i]==x)return I(i);return MISSING;}
I chart_scan(const std::vector<U>&a,U x){return __builtin_cpu_supports("avx2")?scan_avx(a,x):linear(a,x);}
// Fixed-word mixer, engineering representation; not a Sanskrit historical formula.
U mix(U x){x^=x>>30;x*=0xbf58476d1ce4e5b9ULL;x^=x>>27;x*=0x94d049bb133111ebULL;return x^(x>>31);}
struct Chart {
 const std::vector<U>&a;std::vector<I> pos,off;Z mask;
 explicit Chart(const std::vector<U>&v,unsigned density=8):a(v){assert(a.size()<MISSING);Z b=1;while(b<(a.size()+density-1)/density)b*=2;mask=b-1;off.assign(b+1,0);pos.resize(a.size());for(U x:a)++off[bucket(x)+1];std::partial_sum(off.begin(),off.end(),off.begin());for(Z i=a.size();i-->0;)pos[--off[bucket(a[i])+1]]=I(i);for(Z j=0;j<b;++j)off[j]=off[j+1];off[b]=I(a.size());for(Z j=0;j<b;++j){auto l=pos.begin()+off[j],r=pos.begin()+off[j+1];if(r-l>16)std::sort(l,r,[&](I i,I k){return a[i]<a[k]||(a[i]==a[k]&&i<k);});}}
 Z bucket(U x)const{return mix(x)&mask;}
 I find(U x)const{Z b=bucket(x);I l=off[b],r=off[b+1];if(r-l<=16){for(I j=l;j<r;++j)if(a[pos[j]]==x)return pos[j];return MISSING;}auto p=std::lower_bound(pos.begin()+l,pos.begin()+r,x,[&](I i,U x){return a[i]<x;});return p!=pos.begin()+r&&a[*p]==x?*p:MISSING;}
 Z bytes()const{return sizeof(I)*(pos.capacity()+off.capacity());}
};
// Independent flat open addressing reference storing only original positions.
struct Flat{const std::vector<U>&a;std::vector<I> slot;Z mask;explicit Flat(const std::vector<U>&v):a(v){Z b=1;while(b<v.size()*10/7+1)b*=2;mask=b-1;slot.assign(b,MISSING);for(Z i=0;i<a.size();++i){Z j=mix(a[i])&mask;while(slot[j]!=MISSING&&a[slot[j]]!=a[i])j=(j+1)&mask;if(slot[j]==MISSING)slot[j]=I(i);}}I find(U x)const{Z j=mix(x)&mask;while(slot[j]!=MISSING){if(a[slot[j]]==x)return slot[j];j=(j+1)&mask;}return MISSING;}Z bytes()const{return slot.capacity()*sizeof(I);}};
// SS-07: exact digit-chart partition, skip invariant high digits, cycles in-place.
void insertion(U* a,Z n){for(Z i=1;i<n;++i){U v=a[i];Z j=i;while(j&&a[j-1]>v){a[j]=a[j-1];--j;}a[j]=v;}}
void digit_sort(U*a,Z n,int top=63){if(n<2)return;if(n<=32){insertion(a,n);return;}U vary=0,first=a[0];bool ordered=true;for(Z i=1;i<n;++i){vary|=a[i]^first;ordered&=a[i-1]<=a[i];}if(ordered||!vary)return;int high=63-__builtin_clzll(vary);high=std::min(high,top);int shift=std::max(0,high-7);Z count[256]={},start[257]={},next[256];auto digit=[&](U v){return (v>>shift)&255;};for(Z i=0;i<n;++i)++count[digit(a[i])];for(Z b=0;b<256;++b){start[b+1]=start[b]+count[b];next[b]=start[b];}for(Z b=0;b<256;++b){while(next[b]<start[b+1]){Z j=next[b];U v=a[j];Z d=digit(v);while(d!=b){std::swap(v,a[next[d]++]);d=digit(v);}a[j]=v;++next[b];}}if(shift)for(Z b=0;b<256;++b)if(count[b]>1)digit_sort(a+start[b],count[b],shift-1);}
// Modern reference: full 8-pass byte LSD radix, stable for keys.
void lsd(std::vector<U>&a){std::vector<U>tmp(a.size());for(unsigned s=0;s<64;s+=8){Z c[256]={},next[256]={};for(U x:a)++c[(x>>s)&255];for(Z i=1;i<256;++i)next[i]=next[i-1]+c[i-1];for(U x:a)tmp[next[(x>>s)&255]++]=x;a.swap(tmp);}}
using Clock=std::chrono::steady_clock;double elapsed(Clock::time_point t){return std::chrono::duration<double,std::milli>(Clock::now()-t).count();}double median(std::vector<double>v){std::sort(v.begin(),v.end());return v[v.size()/2];}
std::vector<U> data(Z n,int mode,std::mt19937_64&g){std::vector<U>a(n);for(Z i=0;i<n;++i){if(mode==0)a[i]=g();else if(mode==1)a[i]=g()%4096;else if(mode==2)a[i]=U(i)*5+(g()%3);else if(mode==3)a[i]=n-i;else a[i]=(g()%16)*1000000000000ULL+g()%10000;}if(mode==2&&n)for(Z i=0;i<n/100;++i)std::swap(a[g()%n],a[g()%n]);return a;}
void test(){std::mt19937_64 g(33501);Z checks=0;for(Z n=0;n<350;++n)for(int m=0;m<5;++m){auto a=data(n,m,g);if(n>3){a[0]=UINT64_MAX;a[1]=0;a[2]=UINT64_MAX;}Chart c(a);Flat f(a);for(Z i=0;i<40;++i){U x=i%2&&n?a[g()%n]:g();I z=linear(a,x);assert(c.find(x)==z&&f.find(x)==z&&chart_scan(a,x)==z);checks+=3;}auto b=a,r=a;digit_sort(b.data(),b.size());std::sort(r.begin(),r.end());assert(b==r);++checks;}std::cerr<<"unit comparisons="<<checks<<"\n";}
int main(int argc,char**argv){test();Z n=argc>1?std::stoull(argv[1]):1000000;int maxmode=argc>2?std::stoi(argv[2]):5;std::mt19937_64 g(33719);volatile U sink=0;std::cout<<"n,distribution,queries,chart_build_ms,flat_build_ms,hash_build_ms,chart_bytes,flat_bytes,hash_bucket_count,hash_unique,chart_ms,flat_ms,hash_ms,scan_queries,linear_ms,simd_ms,std_sort_ms,chart_sort_ms,lsd_ms\n";for(int mode=0;mode<maxmode;++mode){auto a=data(n,mode,g);auto t=Clock::now();Chart c(a);double cb=elapsed(t);t=Clock::now();Flat f(a);double fb=elapsed(t);t=Clock::now();std::unordered_map<U,I>h;h.reserve(n);for(Z i=0;i<n;++i)h.emplace(a[i],I(i));double hb=elapsed(t);auto hf=[&](U x){auto p=h.find(x);return p==h.end()?MISSING:p->second;};std::vector<U>qs(100000);for(Z i=0;i<qs.size();++i)qs[i]=i%2?a[g()%n]:g();for(U x:qs){I z=hf(x);assert(c.find(x)==z&&f.find(x)==z);}std::vector<double>ct,ft,ht,lt,vt,ss,ds,ls;auto tim=[&](auto fun,const std::vector<U>&q){auto t=Clock::now();U sum=0;for(U x:q)sum+=fun(x);sink^=sum;return elapsed(t);};std::vector<U>small(qs.begin(),qs.begin()+32);for(U x:small)assert(chart_scan(a,x)==hf(x)&&linear(a,x)==hf(x));for(int r=0;r<3;++r){if(r%2){ht.push_back(tim(hf,qs));ft.push_back(tim([&](U x){return f.find(x);},qs));ct.push_back(tim([&](U x){return c.find(x);},qs));}else{ct.push_back(tim([&](U x){return c.find(x);},qs));ft.push_back(tim([&](U x){return f.find(x);},qs));ht.push_back(tim(hf,qs));}lt.push_back(tim([&](U x){return linear(a,x);},small));vt.push_back(tim([&](U x){return chart_scan(a,x);},small));}auto ref=a;std::sort(ref.begin(),ref.end());for(int r=0;r<3;++r){auto run=[&](int id){auto b=a;auto t=Clock::now();if(id==0)std::sort(b.begin(),b.end());else if(id==1)digit_sort(b.data(),b.size());else lsd(b);double ms=elapsed(t);assert(b==ref);(id==0?ss:id==1?ds:ls).push_back(ms);};if(r%2){run(2);run(1);run(0);}else{run(0);run(1);run(2);}}std::cout<<n<<','<<mode<<','<<qs.size()<<','<<cb<<','<<fb<<','<<hb<<','<<c.bytes()<<','<<f.bytes()<<','<<h.bucket_count()<<','<<h.size()<<','<<median(ct)<<','<<median(ft)<<','<<median(ht)<<','<<small.size()<<','<<median(lt)<<','<<median(vt)<<','<<median(ss)<<','<<median(ds)<<','<<median(ls)<<std::endl;}std::cerr<<"checksum="<<sink<<"\n";}
