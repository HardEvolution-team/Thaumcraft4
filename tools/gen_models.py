"""Generates our own blockstate/model JSON (no original asset: only references to the original textures) for TC4
blocks that use vanilla classes: stairs and slabs. Run: python tools/gen_models.py"""
import json, os
root = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'thaumcraft4')
M = 'thaumcraft4'
def w(rel, obj):
    p = os.path.join(root, rel); os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, 'w', encoding='utf-8').write(json.dumps(obj, indent=2) + '\n')
tpl = open(os.path.join(os.path.dirname(__file__), 'stairs_template.json'), encoding='utf-8').read()

STAIRS = {'blockstairsarcanestone': 'arcane_stone', 'blockstairseldritch': 'es_1',
          'blockstairsgreatwood': 'planks_greatwood', 'blockstairssilverwood': 'planks_silverwood'}
for name, tex in STAIRS.items():
    w(f'blockstates/{name}.json', json.loads(tpl.replace('gibby_pun:picestairs', f'{M}:{name}')))
    t = {k: f'{M}:blocks/{tex}' for k in ('bottom', 'top', 'side')}
    for suffix, parent in (('', 'block/stairs'), ('_inner', 'block/inner_stairs'), ('_outer', 'block/outer_stairs')):
        w(f'models/block/{name}{suffix}.json', {'parent': parent, 'textures': t})

SLABS = {('blockcosmeticslabstone', 'blockcosmeticdoubleslabstone'): ['arcane_stone', 'es_1'],
         ('blockcosmeticslabwood', 'blockcosmeticdoubleslabwood'): ['planks_greatwood', 'planks_silverwood']}
for (single, double), texs in SLABS.items():
    v, dv = {}, {}
    for i, tex in enumerate(texs):
        t = {k: f'{M}:blocks/{tex}' for k in ('bottom', 'top', 'side')}
        w(f'models/block/{single}_{i}.json', {'parent': 'block/half_slab', 'textures': t})
        w(f'models/block/{single}_{i}_top.json', {'parent': 'block/upper_slab', 'textures': t})
        w(f'models/block/{double}_{i}.json', {'parent': 'block/cube_all', 'textures': {'all': f'{M}:blocks/{tex}'}})
        v[f'half=bottom,type={i}'] = {'model': f'{M}:{single}_{i}'}
        v[f'half=top,type={i}'] = {'model': f'{M}:{single}_{i}_top'}
        dv[f'type={i}'] = {'model': f'{M}:{double}_{i}'}
    w(f'blockstates/{single}.json', {'variants': v})
    w(f'blockstates/{double}.json', {'variants': dv})
print('ok')
