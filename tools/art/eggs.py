# Spawn tojások vanília-stílusban: tojásforma sötét körvonallal, gömbszerű árnyalás (fény balról-felülről),
# csillanás, és a foltok is árnyaltak. A két színt (alap + folt) a meglévő tojásból olvassuk ki (eggs.json).
import json, math, os, random, sys
sys.path.insert(0, os.path.dirname(__file__))
import vtex as V
from PIL import Image

HERE = os.path.dirname(__file__)


def colors_of(path):
    """Két színcsoport (2-means) a tojás belsejéből: a nagyobb az alap, a kisebb a folt."""
    im = Image.open(path).convert('RGBA')
    w, h = im.size
    px = []
    for y in range(h):
        for x in range(w):
            p = im.getpixel((x, y))
            if p[3] < 128:
                continue
            inner = all(0 <= x + a < w and 0 <= y + b < h and im.getpixel((x + a, y + b))[3] >= 128
                        for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if inner:
                px.append(p[:3])
    lum = lambda c: 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]
    srt = sorted(px, key=lum)
    c1, c2 = srt[len(srt) // 5], srt[len(srt) * 4 // 5]
    for _ in range(12):
        g1, g2 = [], []
        for p in px:
            d1 = sum((a - b) ** 2 for a, b in zip(p, c1))
            d2 = sum((a - b) ** 2 for a, b in zip(p, c2))
            (g1 if d1 <= d2 else g2).append(p)
        if not g1 or not g2:
            break
        c1 = tuple(sum(p[i] for p in g1) // len(g1) for i in range(3))
        c2 = tuple(sum(p[i] for p in g2) // len(g2) for i in range(3))
    if not g1 or not g2 or sum(abs(a - b) for a, b in zip(c1, c2)) < 40:
        base = c1 if g1 else c2
        return base, tuple(min(255, c + 70) for c in base)
    big, small = (c1, c2) if len(g1) >= len(g2) else (c2, c1)
    return big, small


def mask():
    m = [[False] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            yy = (y - 8.4) / 6.9
            if abs(yy) > 1:
                continue
            w = 5.6 * math.sqrt(1 - yy * yy) * (0.82 + 0.18 * (y / 15))
            if abs(x - 7.5) <= w:
                m[y][x] = True
    return m


def egg(base, spot, seed):
    M = mask()
    bp = V.ramp(base, n=7)
    sp = V.ramp(spot, n=7)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    r = random.Random(seed)
    spots = set()
    tries = 0
    while len(spots) < 14 and tries < 400:
        tries += 1
        x, y = r.randrange(3, 13), r.randrange(3, 15)
        if not M[y][x] or (x < 7 and y < 7 and x + y < 9):
            continue
        shape = r.choice([[(0, 0)], [(0, 0), (1, 0)], [(0, 0), (0, 1)], [(0, 0), (1, 0), (0, 1), (1, 1)], [(0, 0), (1, 0), (1, 1)]])
        cells = [(x + a, y + b) for a, b in shape]
        if all(0 <= cx < 16 and 0 <= cy < 16 and M[cy][cx] for cx, cy in cells):
            if any(abs(cx - sx) + abs(cy - sy) < 2 for cx, cy in cells for sx, sy in spots if (sx, sy) not in cells):
                continue
            spots.update(cells)
    for y in range(16):
        for x in range(16):
            if not M[y][x]:
                continue
            edge = any(not (0 <= x + a < 16 and 0 <= y + b < 16 and M[y + b][x + a]) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            # gömbnormál közelítése, fény balról-felülről
            nx, ny = (x - 7.5) / 5.6, (y - 8.4) / 6.9
            light = 0.55 - 0.5 * nx - 0.45 * ny
            idx = 1 + light * 4.2
            pal = sp if (x, y) in spots else bp
            if edge:
                c = bp[0] if (x >= 8 or y >= 9) else bp[1]
            else:
                c = pal[max(1, min(6, int(round(idx))))]
            im.putpixel((x, y), c + (255,))
    for x, y in ((5, 4), (5, 5), (6, 4)):  # csillanás
        if M[y][x]:
            im.putpixel((x, y), (V.ramp(base, n=7, light=1.7)[6] if (x, y) not in spots else sp[6]) + (255,))
    return im


def main(item_dir, preview=None):
    cfg = os.path.join(HERE, 'eggs.json')
    names = sorted(f[:-4] for f in os.listdir(item_dir) if f.endswith('_spawn_egg.png'))
    if os.path.exists(cfg):
        cols = json.load(open(cfg))
    else:
        cols = {n: [list(c) for c in colors_of(os.path.join(item_dir, n + '.png'))] for n in names}
        json.dump(cols, open(cfg, 'w'), indent=0)
    for i, n in enumerate(names):
        b, s = cols[n]
        egg(tuple(b), tuple(s), i * 13 + 5).save(os.path.join(item_dir, n + '.png'))
    if preview:
        from PIL import ImageDraw
        W = Image.new('RGB', (10 * 80, ((len(names) + 9) // 10) * 92), (40, 40, 48))
        d = ImageDraw.Draw(W)
        for i, n in enumerate(names):
            im = Image.open(os.path.join(item_dir, n + '.png')).resize((64, 64), 0)
            x, y = (i % 10) * 80, (i // 10) * 92
            W.paste(im, (x + 8, y + 4), im)
            d.text((x + 2, y + 72), n[:13], fill=(230, 230, 120))
        W.save(preview)
    print(len(names), 'eggs')


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[3] if len(sys.argv) > 3 else None)
