"""mark.py <item> <version> <state x|~> <note>  -> marks a PLAN.md item, e.g. mark.py 7.1 0.0.30 x "notes" """
import sys,re
k,v,st,note=sys.argv[1:5]
s=open('PLAN.md',encoding='utf8').read()
pat=re.compile(r'- \[[ ~]\] '+re.escape(k)+r' ')
assert pat.search(s),k
s=pat.sub('- [%s] %s (%s, %s; %s) '%(st,k,__import__('datetime').date.today().isoformat(),v,note),s,1)
open('PLAN.md','w',encoding='utf8').write(s)
