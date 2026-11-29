#include <algorithm>
#include <cassert>
#include <chrono>
#include <cstdint>
#include <iostream>
#include <limits>
#include <random>
#include <string>
#include <unordered_map>
#include <vector>
using U=uint64_t;using Z=size_t;using W=__uint128_t;
// SS-01: one proportional proposal, exact boundary check, bounded correction.
Z proportional(const std::vector<U>& a,U x){Z n=a.size();if(!n||x<=a.front())return 0;if(x>a.back())return n;Z i=(W)(x-a.front())*(n-1)/(a.back()-a.front());if(a[i]<x)return std::lower_bound(a.begin()+i+1,a.end(),x)-a.begin();if(!i||a[i-1]<x)return i;return std::lower_bound(a.begin(),a.begin()+i,x)-a.begin();}
// Reference: up to eight interpolation steps, then binary fallback.
Z interpolation_ref(const std::vector<U>&a,U x){Z l=0,r=a.size();for(int j=0;j<8&&l<r;++j){if(x<=a[l])return l;if(x>a[r-1])return r;Z i=l+(W)(x-a[l])*(r-l-1)/(a[r-1]-a[l]);if(a[i]<x)l=i+1;else{if(i==l||a[i-1]<x)return i;r=i;}}return std::lower_bound(a.begin()+l,a.begin()+r,x)-a.begin();}
// SS-02: exact rank of a target in certified nonoverlapping arithmetic blocks.
struct Run{U first,last,step;Z start;};
struct Index{std::vector<Run> r;std::vector<U> raw;Z n=0;
 explicit Index(const std::vector<U>& a){n=a.size();if(!std::is_sorted(a.begin(),a.end()))throw std::invalid_argument("sorted input required"); for(Z i=0;i<n;){Z j=i+1;U step=j<n?a[j]-a[i]:0;if(j<n){++j;while(j<n&&a[j]-a[j-1]==step)++j;}r.push_back({a[i],a[j-1],step,i});if(r.size()>=n/4 && j<n){raw=a;std::vector<Run>().swap(r);return;}i=j;}if(r.size()*sizeof(Run)>=n*sizeof(U)){raw=a;std::vector<Run>().swap(r);}else r.shrink_to_fit();}
 Z lower(U x)const{if(!raw.empty())return proportional(raw,x);auto t=std::lower_bound(r.begin(),r.end(),x,[](const Run& b,U v){return b.last<v;});if(t==r.end())return n;if(x<=t->first||!t->step)return t->start;U d=x-t->first;return t->start+d/t->step+(d%t->step!=0);}
 Z bytes()const{return r.capacity()*sizeof(Run)+raw.capacity()*sizeof(U);} Z blocks()const{return r.size();}
};
// Unit tests including duplicate keys, gaps, empty arrays, full-width arithmetic.
void test(){std::mt19937_64 g(332);size_t checks=0;auto verify=[&](const std::vector<U>&a,U x,const Index&b){Z z=std::lower_bound(a.begin(),a.end(),x)-a.begin();assert(proportional(a,x)==z);assert(b.lower(x)==z);checks+=2;};for(Z n=0;n<300;++n){for(int mode=0;mode<3;++mode){std::vector<U>a(n);U x=0;for(auto&v:a){x+=mode==0?0:mode==1?3:g()%9;v=x;}Index b(a);for(U q=0;q<2*n+10;++q)verify(a,q,b);}}for(auto a:{std::vector<U>{0,1,UINT64_MAX},std::vector<U>{UINT64_MAX,UINT64_MAX},std::vector<U>{0,UINT64_MAX-1,UINT64_MAX}}){Index b(a);for(U x:{U(0),U(1),U(2),UINT64_MAX-1,UINT64_MAX})verify(a,x,b);}std::cerr<<"correctness comparisons="<<checks<<"\n";}
using Clock=std::chrono::steady_clock;
template<class F>double measure(F f,const std::vector<U>&q,U&sink){auto t=Clock::now();U sum=0;for(U x:q)sum+=f(x);sink^=sum;return std::chrono::duration<double,std::milli>(Clock::now()-t).count();}
double med(std::vector<double>x){std::sort(x.begin(),x.end());return x[x.size()/2];}
int main(){test();std::mt19937_64 g(32191);const Z n=1000000, nq=100000;U sink=0;std::cout<<"dataset,n,queries,runs,raw_bytes,index_bytes,build_ms,binary_ms,interpolation_ms,proportional_ms,chart_ms\n";for(std::string kind:{"arithmetic","piecewise","irregular","duplicates"}){std::vector<U>a(n);U x=100;for(Z i=0;i<n;++i){x+=kind=="arithmetic"?7:kind=="piecewise"?((i/1000)%97+1):kind=="duplicates"?(i%100==0?5:0):1+g()%200;a[i]=x;}auto t=Clock::now();Index b(a);double build=std::chrono::duration<double,std::milli>(Clock::now()-t).count();std::vector<U> q(nq);for(Z i=0;i<nq;++i)q[i]=i%2?a[g()%n]:g()%(a.back()+1000);auto f0=[&](U x){return (Z)(std::lower_bound(a.begin(),a.end(),x)-a.begin());};auto fi=[&](U x){return interpolation_ref(a,x);};auto f1=[&](U x){return proportional(a,x);};auto f2=[&](U x){return b.lower(x);};for(U x:q){auto y=f0(x);assert(fi(x)==y&&f1(x)==y&&f2(x)==y);}std::vector<double> t0,ti,t1,t2;for(int k=0;k<7;++k){if(k%2){t2.push_back(measure(f2,q,sink));t1.push_back(measure(f1,q,sink));ti.push_back(measure(fi,q,sink));t0.push_back(measure(f0,q,sink));}else{t0.push_back(measure(f0,q,sink));ti.push_back(measure(fi,q,sink));t1.push_back(measure(f1,q,sink));t2.push_back(measure(f2,q,sink));}}std::cout<<kind<<","<<n<<","<<nq<<","<<b.blocks()<<","<<a.capacity()*sizeof(U)<<","<<b.bytes()<<","<<build<<","<<med(t0)<<","<<med(ti)<<","<<med(t1)<<","<<med(t2)<<"\n";}std::cerr<<"checksum="<<sink<<"\n";}
