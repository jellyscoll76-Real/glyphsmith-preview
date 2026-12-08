from PIL import Image
import numpy as np

def light_clusters(path, y0, y1, thr=170, gap=10, minw=5):
    im = np.asarray(Image.open(path).convert("L")).astype(int)
    band = im[y0:y1, :]
    cnt = (band > thr).sum(axis=0)
    on = cnt > 0
    W = len(on); out=[]; x=0
    while x < W:
        if on[x]:
            x0=x
            while x < W and on[x:x+gap].any(): x+=1
            if x-x0 >= minw: out.append(((x0+x-1)//2, x-x0))
        else: x+=1
    return out

print("=== BOTTOM TOOL RAIL (icon row only, y=1455..1495) ===")
for p in ["p04","p05","p06","p09","p11","p12","p13","p14","p16","p17","p18","p20","p21"]:
    c = light_clusters(f"/home/user/refs/screens/{p}.png", 1455, 1492)
    print(f"{p}: {len(c):>2} items  centers={[x[0] for x in c]}")

print("\n=== TOP BAR (y=28..78) ===")
for p in ["p03","p05","p20"]:
    c = light_clusters(f"/home/user/refs/screens/{p}.png", 28, 78, gap=14)
    print(f"{p}: {len(c)} items  centers={[x[0] for x in c]}")

# checkerboard period via autocorrelation
im = np.asarray(Image.open("/home/user/refs/screens/p05.png").convert("L")).astype(float)
seg = im[560:600, 100:600]
seg = seg - seg.mean(axis=1, keepdims=True)
prof = seg.mean(axis=0); prof -= prof.mean()
ac = np.correlate(prof, prof, "full")[len(prof)-1:]
ac /= ac[0]
peaks = [i for i in range(4, 160) if ac[i] > ac[i-1] and ac[i] >= ac[i+1] and ac[i] > 0.3]
print("\ncheckerboard x period candidates (px):", peaks[:6])
segy = im[500:1000, 120:160]; segy = segy - segy.mean(axis=1, keepdims=True)
py = segy.mean(axis=1); py -= py.mean()
acy = np.correlate(py, py, "full")[len(py)-1:]; acy /= acy[0]
peaksy = [i for i in range(4, 200) if acy[i] > acy[i-1] and acy[i] >= acy[i+1] and acy[i] > 0.3]
print("checkerboard y period candidates (px):", peaksy[:6])
