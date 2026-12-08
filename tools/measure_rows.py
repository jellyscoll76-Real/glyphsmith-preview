import sys
from PIL import Image
import numpy as np

def runs(path, tol=6.0):
    a = np.asarray(Image.open(path).convert("RGB")).astype(np.int16)
    H, W, _ = a.shape
    inner = a[:, 10:W-10]
    std = inner.reshape(H, -1, 3).std(axis=(1, 2)).mean(axis=1) if False else \
          inner.std(axis=1).mean(axis=1)
    med = np.median(inner, axis=1)
    uniform = std < tol
    out, y = [], 0
    while y < H:
        if uniform[y]:
            y0 = y
            while y < H and uniform[y]: y += 1
            if y - y0 >= 8:
                c = np.median(med[y0:y], axis=0).astype(int)
                out.append((y0, y-1, y-y0, "#%02X%02X%02X" % tuple(c)))
        else:
            y += 1
    return H, out

for p in sys.argv[1:]:
    H, out = runs(p)
    print(f"== {p}  (H={H})")
    for y0, y1, h, c in out:
        print(f"   uniform y {y0:>4}-{y1:<4}  h={h:<4} {c}")

# checkerboard cell size probe on an editor screenshot
print("\n== checkerboard probe ==")
a = np.asarray(Image.open("/home/user/refs/screens/p05.png").convert("RGB")).astype(int)
row = a[700, 10:400, 0]          # a canvas row
changes = np.where(np.diff(row) != 0)[0]
print("x transitions:", changes[:12].tolist())
col = a[560:860, 60, 0]
ch2 = np.where(np.diff(col) != 0)[0]
print("y transitions:", ch2[:12].tolist())
