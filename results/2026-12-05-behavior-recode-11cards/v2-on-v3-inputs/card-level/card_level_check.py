import json, csv, math
import os
REPO=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', '..', '..'))
d=json.load(open(REPO+'/docs/nhi-v3-reference/data/scenarios_v3_signals_v2.json'))
R5=['D1.1','D1.2','D1.3','D2.1','D2.2','D2.3','D2.4','D3.1','D3.2','D3.3','D3.4','D4.1','D4.2','D5.1','D5.2','D5.3','D6.1','D6.2']
SRC={s:s for s in R5}; SRC['D2.4']='D1.2'; SRC['D3.4']='D3.2'
ANCH=[0,25,50,75,100]
M=[["LOW","MONITOR_REMEDIATE","MONITOR_REMEDIATE","INVESTIGATE","INVESTIGATE"],
["MONITOR_REMEDIATE","MONITOR_REMEDIATE","INVESTIGATE","INVESTIGATE","HIGH"],
["MONITOR_REMEDIATE","INVESTIGATE","INVESTIGATE","HIGH","HIGH"],
["INVESTIGATE","INVESTIGATE","HIGH","HIGH","CRITICAL"],
["INVESTIGATE","HIGH","HIGH","CRITICAL","CRITICAL"]]
DEC=["LOW","MONITOR_REMEDIATE","INVESTIGATE","HIGH","CRITICAL"]
L=["Very low","Low","Moderate","High","Very high"]
def vec(s,arm='arm2'):
    out={}
    for k,x in d['scenarios'][s][arm].items():
        p=x['prov']; val=x['value']
        out[k]=('S',val,val) if p=='S' else ('R',val[0],val[1]) if p=='R' else ('M',0,100) if p=='M' else (p,0,0)
    return out
def dims(v3):
    lo={};hi={}
    for dim in ['D1','D2','D3','D4','D5','D6']:
        a=b=0
        for s in R5:
            if not s.startswith(dim): continue
            p,l,h=v3[SRC[s]]
            if p=='NA': continue
            if p=='M': b=100
            elif p=='R': a=max(a,l); b=max(b,h)
            else: a=max(a,l); b=max(b,l)
        lo[dim]=a; hi[dim]=b
    return lo,hi
def v2(v3, variant):
    lo,hi=dims(v3)
    likd=['D1','D2','D3','D5'] if variant!='base' else ['D1','D2','D3','D4','D5']
    Ll=ANCH.index(max(lo[x] for x in likd)); Lh=ANCH.index(max(hi[x] for x in likd))
    il=ANCH.index(lo['D6']); ih=ANCH.index(hi['D6'])
    if variant=='v3impact':  # access moved to impact, v3 formula on levels
        cl=ANCH.index(lo['D4']); ch=ANCH.index(hi['D4'])
        il=min(math.ceil((cl+il)/2), il); ih=min(math.ceil((ch+ih)/2), ih)
    return DEC.index(M[Ll][il]), DEC.index(M[Lh][ih]), ANCH.index(max(lo[x] for x in ['D1','D2','D3','D5'])), ANCH.index(lo['D4'])
cons={}; v3r={}
with open(REPO+'/results/2026-12-05-behavior-recode-11cards/unanchored-expert-agreement/output/card_by_card_consensus_and_models.csv') as f:
    for r in csv.DictReader(f):
        cons[r['card']]=L.index(r['consensus_(median_of_two,_ties_to_higher)'])
        rg=r['v3_range_(lowest_to_upper)'].split(' to '); v3r[r['card']]=(L.index(rg[0]),L.index(rg[-1]))
exp=json.load(open(REPO+'/results/2026-12-05-behavior-recode-11cards/v3-detail/reference/expected_outputs.json'))['scenarios']
def qwk(a,b,k=5):
    n=len(a); O=[[0]*k for _ in range(k)]
    for x,y in zip(a,b): O[x][y]+=1
    ra=[sum(O[i]) for i in range(k)]; cb=[sum(O[i][j] for i in range(k)) for j in range(k)]
    return 1-sum(((i-j)**2)*O[i][j] for i in range(k) for j in range(k))/sum(((i-j)**2)*ra[i]*cb[j]/n for i in range(k) for j in range(k))
ids=sorted(cons); res={k:[] for k in ('base','nod4','v3impact')}
print('card cons | v3 lo-hi (lik lo, imp lo) | v2 lo-hi | v2 noD4-in-lik lo | v2 access-as-v3-impact lo | v2 lik lo from D1-3,5 / D4 lo')
for s in ids:
    v=vec(s); b=v2(v,'base'); n=v2(v,'nod4'); t=v2(v,'v3impact')
    for k,x in (('base',b),('nod4',n),('v3impact',t)): res[k].append(x[0])
    e=exp[s]['arm2']; mark='*' if b[0]!=v3r[s][0] else ' '
    print(f"{mark}{s} {L[cons[s]]:4} | {L[v3r[s][0]]}-{L[v3r[s][1]]} (L {e['likelihood'][0]}, I {e['inherent_impact'][0]}, floor {e['damage_floor_applied']}) | {L[b[0]]}-{L[b[1]]} | {L[n[0]]} | {L[t[0]]} | {b[2]}/{b[3]}")
c=[cons[i] for i in ids]; v3lo=[v3r[i][0] for i in ids]
print('QWK lowest vs consensus: v3',round(qwk(v3lo,c),3), {k:round(qwk(x,c),3) for k,x in res.items()})
for k,x in res.items():
    print(k,'below/eq/above',sum(a<y for a,y in zip(x,c)),sum(a==y for a,y in zip(x,c)),sum(a>y for a,y in zip(x,c)),'equal to v3 lowest',sum(a==y for a,y in zip(x,v3lo)))
print('v3 below/eq/above',sum(a<y for a,y in zip(v3lo,c)),sum(a==y for a,y in zip(v3lo,c)),sum(a>y for a,y in zip(v3lo,c)))
