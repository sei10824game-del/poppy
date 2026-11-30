import sys, os
from PIL import Image, ImageChops
a, b = sys.argv[1], sys.argv[2]
bad = 0
for f in sorted(os.listdir(b)):
    pa = os.path.join(a, f)
    if not os.path.exists(pa): print(f, 'NEW (no baseline)'); continue
    x, y = Image.open(pa).convert('RGB'), Image.open(os.path.join(b, f)).convert('RGB')
    d = ImageChops.difference(x, y).convert('L').point(lambda v: 255 if v > 24 else 0)
    pct = 100 * sum(1 for v in d.getdata() if v) / (d.width * d.height)
    flag = 'CHANGED' if pct > 0.3 else 'ok'
    bad += flag == 'CHANGED'
    print(f'{f}: {pct:.2f}% pixels differ  {flag}')
sys.exit(1 if bad else 0)
