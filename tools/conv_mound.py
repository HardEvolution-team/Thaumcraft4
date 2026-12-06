"""TC4 WorldGenMound.generate2 setBlock list -> assets/thaumcraft4/structures/mound.txt ("x y z block meta", in order)."""
import re, sys
src, out = sys.argv[1], sys.argv[2]
pat = re.compile(r"world\.setBlock\(i \+ (\d+), j ([+-]) (\d+), k \+ (\d+), Blocks\.([a-z_]+)(?:, (\d+), \d)?\);")
rows = []
text = open(src, encoding="utf-8").read()
text = text[text.index("boolean generate(World"):text.index("ChestGenHooks info =")]
for m in pat.finditer(text):
    x, sg, y, z, b, md = m.groups()
    y = int(y) * (1 if sg == "+" else -1)
    rows.append(f"{x} {y} {z} {b} {md or 0}")
open(out, "w", newline="\n").write("# TC4 barrow mound, converted by tools/conv_mound.py\n" + "\n".join(rows) + "\n")
print(len(rows))
