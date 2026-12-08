from PIL import Image
import numpy as np

def classify_runs(vals, lo, hi):
    mid = (lo+hi)/2
    b = (vals > mid).astype(int)
    out, i = [], 0
    while i < len(b):
        j = i
        while j < len(b) and b[j]==b[i]: j += 1
        out.append((i, j-i, "light" if b[i] else "dark"))
        i = j
    return out

a = np.asarray(Image.open("/home/user/refs/screens/p05.png").convert("RGB")).astype(int)
row = a[700, 20:300, 0]
print("checkerboard x runs (row 700):", [(s,l,t) for s,l,t in classify_runs(row, 150, 170)][:10])
col = a[400:1000, 100, 0]
print("checkerboard y runs (col 100):", [(s+400,l,t) for s,l,t in classify_runs(col, 150, 170)][:10])
print("checker light/dark levels:", int(np.percentile(row,5)), int(np.percentile(row,95)))

# --- column profiling of bottom tool rail ---
def clusters(path, y0, y1, thresh=18, minw=6, gap=6):
    im = np.asarray(Image.open(path).convert("L")).astype(float)
    band = im[y0:y1, :]
    colstd = band.std(axis=0)
    on = colstd > thresh
    out, x = [], 0
    W = len(on)
    while x < W:
        if on[x]:
            x0 = x
            while x < W and (on[x] or (x+gap < W and on[x:x+gap].any())): x += 1
            if x - x0 >= minw: out.append((x0, x-1, x-x0, (x0+x-1)//2))
        else:
            x += 1
    return out

for p in ["p04","p05","p11","p14","p20"]:
    c = clusters(f"/home/user/refs/screens/{p}.png", 1452, 1516)
    print(f"\n{p} tool rail: {len(c)} icon clusters")
    print("   centers:", [x[3] for x in c])
    print("   widths :", [x[2] for x in c])

print("\n--- top bar (y 26..80) icon clusters ---")
for p in ["p03","p05"]:
    c = clusters(f"/home/user/refs/screens/{p}.png", 26, 80, thresh=25)
    print(f"{p}: {len(c)} clusters, centers {[x[3] for x in c]}")
