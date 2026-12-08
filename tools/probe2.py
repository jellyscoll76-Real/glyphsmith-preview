from PIL import Image
import numpy as np, collections
im = np.asarray(Image.open("/home/user/refs/screens/p05.png").convert("RGB"))
# checkerboard interior patch, away from the text
patch = im[560:800, 40:300].reshape(-1,3)
c = collections.Counter(map(tuple, patch))
print("checkerboard top colours:", [("#%02X%02X%02X"%k, v) for k,v in c.most_common(3)])

# panel top edge + bg for a range of screenshots
for p in ["p03","p05","p09","p11","p14","p16","p17","p21"]:
    a = np.asarray(Image.open(f"/home/user/refs/screens/{p}.png").convert("RGB"))
    col = a[1300:1560, 700]          # right edge column, inside panel
    vals, idx = [], []
    prev=None
    for i,vv in enumerate(col):
        t=tuple(vv)
        if t!=prev: idx.append((1300+i,"#%02X%02X%02X"%t)); prev=t
    print(p, "panel-edge transitions:", idx[:4])
