from PIL import Image
import numpy as np

for p in ["p03","p05","p20"]:
    im = np.asarray(Image.open(f"/home/user/refs/screens/{p}.png").convert("L")).astype(int)
    rows = np.where((im > 200).any(axis=1))[0]
    # group consecutive rows
    groups=[]; 
    if len(rows):
        s=rows[0]; prev=rows[0]
        for r in rows[1:]:
            if r-prev>3: groups.append((s,prev)); s=r
            prev=r
        groups.append((s,prev))
    print(f"{p}: bright row groups (first 6): {groups[:6]}")
    # top bar vertical extent
    for (a,b) in groups[:2]:
        if a < 120:
            band = im[a:b+1,:]
            cols = np.where((band>200).any(axis=0))[0]
            # cluster columns
            cl=[]; s=cols[0]; prev=cols[0]
            for c in cols[1:]:
                if c-prev>12: cl.append(((s+prev)//2)); s=c
                prev=c
            cl.append(((s+prev)//2))
            print(f"    top bar y={a}-{b}  icon centres={cl}  (n={len(cl)})")
