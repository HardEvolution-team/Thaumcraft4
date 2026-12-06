"""bump.py <version> <changelog lines...> : gradle.properties mod_version + CHANGELOG entry"""
import sys,re
v=sys.argv[1]; lines=sys.argv[2:]
g=open('gradle.properties',encoding='utf8',newline='').read()
g=re.sub(r'mod_version = [^\r\n\x01]*\x01?', lambda m:'mod_version = '+v+'\n', g, count=1)
open('gradle.properties','w',encoding='utf8',newline='').write(g)
c=open('CHANGELOG.md',encoding='utf8').read()
c=c.replace('# Changelog\n\n','# Changelog\n\n## %s\n%s\n\n'%(v,'\n'.join('- '+l for l in lines)),1)
open('CHANGELOG.md','w',encoding='utf8').write(c)
