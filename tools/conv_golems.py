# TC4 golem sources: post-pass after _tools/conv_tragic chain. Usage: conv_golems.py CONV_ROOT PORT_SRC_JAVA
# Remaps thaumcraft.* packages/imports to the port, fixes BlockPos/EnumFacing 1.7 field access and wraps
# IInventory slot access so the TC4 null-stack convention keeps working (InventoryUtils.slot/setSlot).
import os, re, sys

conv, port = sys.argv[1], sys.argv[2]
BASE = 'com.electrifiedded.thaumcraft4'
simple = {}
for r, _, fs in os.walk(port):
    for f in fs:
        if f.endswith('.java'):
            rel = os.path.relpath(os.path.join(r, f), port)[:-5].replace(os.sep, '.')
            simple.setdefault(f[:-5], rel)

PKG = [('thaumcraft.common.entities.golems', BASE + '.entities.golems'),
       ('thaumcraft.common.entities.ai', BASE + '.entities.ai'),
       ('thaumcraft.client.renderers.models.entities', BASE + '.client.model.entity'),
       ('thaumcraft.client.renderers.entity', BASE + '.client.entity'),
       ('thaumcraft.client.gui', BASE + '.client.gui'),
       ('thaumcraft.common.entities', BASE + '.entities'),
       ('thaumcraft.common.lib.utils', BASE + '.util')]

def newpkg(p):
    for a, b in PKG:
        if p == a or p.startswith(a + '.'):
            return b + p[len(a):]
    return None

out = {}
for r, _, fs in os.walk(conv):
    for f in fs:
        if not f.endswith('.java'):
            continue
        t = open(os.path.join(r, f), encoding='utf8').read()
        m = re.search(r'^package ([\w.]+);', t, re.M)
        np = newpkg(m.group(1))
        t = t.replace(m.group(0), 'package %s;' % np)
        out[f[:-5]] = np + '.' + f[:-5]
        def imp(mm):
            fq = mm.group(1)
            if not fq.startswith('thaumcraft.'):
                return mm.group(0)
            name = fq.rsplit('.', 1)[1]
            if name == 'Config':
                return 'import %s.config.TC4Config;' % BASE
            if name in simple:
                return 'import %s.%s;' % (BASE, simple[name])
            p = newpkg(fq.rsplit('.', 1)[0])
            return 'import %s;' % (fq if p is None else p + '.' + name) if p else '//TODO import ' + fq + ';'
        t = re.sub(r'^import ([\w.]+);', imp, t, flags=re.M)
        t = re.sub(r'\bConfig\.', 'TC4Config.', t)
        # BlockPos 1.7 fields
        names = set(re.findall(r'\bBlockPos\s+(\w+)\s*[=;,)]', t)) | {'getHomePosition()'}
        for n in names:
            for a, g in (('posX', 'getX()'), ('posY', 'getY()'), ('posZ', 'getZ()')):
                t = t.replace('%s.%s' % (n, a), '%s.%s' % (n, g))
        t = re.sub(r'new BlockPos\(\)', 'BlockPos.ORIGIN', t)
        # ForgeDirection -> EnumFacing
        t = re.sub(r'EnumFacing\.getOrientation\(', 'EnumFacing.byIndex(', t)
        t = re.sub(r'\.offsetX\b', '.getXOffset()', t)
        t = re.sub(r'\.offsetY\b', '.getYOffset()', t)
        t = re.sub(r'\.offsetZ\b', '.getZOffset()', t)
        t = re.sub(r'\.getOpposite\(\)', '.getOpposite()', t)
        # null-stack boundary on IInventory
        if f not in ('InventoryUtils.java', 'InventoryMob.java'):
            t = re.sub(r'(\(\(\w+\)\s*\w+\)|[\w]+(?:\.\w+)*(?:\(\))?)\.getStackInSlot\(', r'InventoryUtils.slot(\1, ', t)
            t = re.sub(r'(\(\(\w+\)\s*\w+\)|[\w]+(?:\.\w+)*(?:\(\))?)\.setInventorySlotContents\(', r'InventoryUtils.setSlot(\1, ', t)
        t = t.replace('.openChest()', '.openInventory(null)').replace('.closeChest()', '.closeInventory(null)')
        t = t.replace('ItemStack.areItemStacksEqual(', 'InventoryUtils.stacksEqual(')
        if 'InventoryUtils.' in t and 'import %s.util.InventoryUtils;' % BASE not in t and f != 'InventoryUtils.java':
            t = t.replace(';\n', ';\nimport %s.util.InventoryUtils;\n' % BASE, 1)
        t = re.sub(r'public boolean continueExecuting\(', 'public boolean shouldContinueExecuting(', t)
        dst = os.path.join(port, *np.split('.'), f)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        if os.path.exists(dst):
            print('skip existing', dst)
            continue
        open(dst, 'w', encoding='utf8').write(t)
        print('wrote', np + '.' + f[:-5])
