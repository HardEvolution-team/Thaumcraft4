"""1.7 sounds.json of the original jar -> 1.12 sounds.json (qualified names, domain thaumcraft4, categories)."""
import json,sys,zipfile
jar=sys.argv[1];out=sys.argv[2]
d=json.loads(zipfile.ZipFile(jar).read('assets/thaumcraft/sounds.json'))
cat_map={'master':'master','neutral':'neutral','hostile':'hostile','block':'block','blocks':'block','player':'player','ambient':'ambient','weather':'weather','record':'record','music':'music'}
r={}
for k,v in d.items():
    snd=[]
    for s in v['sounds']:
        if isinstance(s,str): s={'name':s}
        s=dict(s); s['name']='thaumcraft4:'+s['name'] if ':' not in s['name'] else s['name'].replace('thaumcraft:','thaumcraft4:')
        snd.append(s)
    r[k]={'category':cat_map.get(v.get('category','master'),'master'),'sounds':snd}
json.dump(r,open(out,'w'),indent=1)
print(len(r),'events')
