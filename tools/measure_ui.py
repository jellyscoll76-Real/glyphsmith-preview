import os, json, collections
from PIL import Image
import numpy as np

SRC = "/home/user/refs/screens"
OUT = "/home/user/docs/ui-measurements.json"

def rows_key(p, tol):
    return tuple((p // tol).tolist())

results = {}
for fn in sorted(os.listdir(SRC)):
    if not fn.endswith(".png"): continue
    im = Image.open(os.path.join(SRC, fn)).convert("RGB")
    a = np.asarray(im).astype(np.int16)
    H, W, _ = a.shape
    # background estimate: most common colour in a central strip
    strip = a[H//2-4:H//2+4, 10:W-10].reshape(-1,3)
    bg = np.median(strip, axis=0)
    # per-row: distance from bg, restricted to interior columns (avoid nav bar edges)
    inner = a[:, 8:W-8]
    d = np.abs(inner - bg).sum(axis=2).max(axis=1)
    is_band = d > 12
    bands, y = [], 0
    while y < H:
        if is_band[y]:
            y0 = y
            while y < H and is_band[y]: y += 1
            bands.append((y0, y-1, y - y0))
        else:
            y += 1
    # colour census of the two most prominent uniform full-width bands
    def census(y0,y1,binw=8):
        seg = a[y0:y1+1, 8:W-8]
        q = (seg // binw) * binw
        flat = q.reshape(-1,3)
        c = collections.Counter(map(tuple, flat))
        return [(f"#{r:02X}{g:02X}{b:02X}", n) for (r,g,b), n in c.most_common(4)]
    results[fn] = {
        "size": [W, H],
        "estimated_bg": "#%02X%02X%02X" % tuple(int(v) for v in bg),
        "content_bands_y": [{"y0": b[0], "y1": b[1], "height": b[2]} for b in bands if b[2] > 40],
        "band_colours": {f"{b[0]}-{b[1]}": census(b[0], b[1]) for b in bands if b[2] > 120},
    }

with open(OUT, "w") as f:
    json.dump(results, f, indent=1)

# Print a compact summary of the canvas-region bands (the most useful part)
for fn, r in results.items():
    tall = [b for b in r["content_bands_y"] if b["height"] > 100]
    print(f'{fn}  bg={r["estimated_bg"]}')
    for b in tall:
        cols = r["band_colours"].get(f'{b["y0"]}-{b["y1"]}', [])
        top = ", ".join(f"{c}×{n//1000}k" for c, n in cols[:3])
        print(f'    y {b["y0"]:>4}-{b["y1"]:<4} h={b["height"]:<4} {top}')
print("\nwrote", OUT)
