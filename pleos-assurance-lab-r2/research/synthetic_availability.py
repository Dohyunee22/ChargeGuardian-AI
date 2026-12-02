"""Offline synthetic research demonstration; NOT an app prediction model.
No real data, no real charger locations, no deployment or model artifact.
"""
import random
import json
import math
from collections import defaultdict


def generate(seed=20261202, n=2000):
    rng=random.Random(seed)
    state=1
    observations=[]
    for t in range(n):
        peak=int((t%48) in range(16,36))
        # Deliberately invented transition law for educational evaluation only.
        p=0.82-0.25*peak if state else 0.55-0.30*peak
        future=int(rng.random()<p)
        observations.append((t,state,peak,future))
        state=future
    return observations


def fit(rows):
    counts=defaultdict(lambda:[1,2]) # Laplace smoothing
    for _,state,peak,y in rows:
        counts[(state,peak)][0]+=y
        counts[(state,peak)][1]+=1
    return {k:a/b for k,(a,b) in counts.items()}


def metrics(rows, predict):
    pairs=[(predict(state,peak),y) for _,state,peak,y in rows]
    return {'n':len(pairs),'brier':sum((p-y)**2 for p,y in pairs)/len(pairs),
            'accuracy':sum((p>=0.5)==bool(y) for p,y in pairs)/len(pairs)}


def experiment():
    data=generate()
    train=data[:1399]; test=data[1400:] # one-row embargo prevents shared boundary target
    assert train[-1][0]+1<test[0][0]
    model=fit(train)
    result={'source':'SYNTHETIC_ONLY','seed':20261202,'train_n':len(train),'test_n':len(test),
            'persistence':metrics(test,lambda s,p:float(s)),
            'transition_baseline':metrics(test,lambda s,p:model.get((s,p),0.5))}
    for m in [result['persistence'],result['transition_baseline']]:
        assert all(math.isfinite(m[k]) and 0<=m[k]<=1 for k in ('brier','accuracy'))
    assert experiment_reproducible(data)
    return result


def experiment_reproducible(data):
    return data==generate() and fit(data[:1399])==fit(generate()[:1399])

if __name__=='__main__':
    print(json.dumps(experiment(),indent=2))
    print('PASS: chronological split, deterministic synthetic data, metric bounds')
