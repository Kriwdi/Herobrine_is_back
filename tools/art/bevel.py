# Item-textúrák egységesítése vanília-stílusra: fény balról-felülről.
# - a felül/balra szabad élű belső pixelek világosabbak (csúcsfény), az alul/jobbra szabadok sötétebbek
# - a nagyon sötét itemek középtónusait kicsit megemeli, hogy a forma olvasható legyen
# - ahol nincs sötét körvonal, rajzol egyet az anyag legsötétebb árnyalatából
# Idempotens: a bevel.json-ban tárolt eredeti képekből dolgozik (tools/art/items_src/).
import os, shutil, sys
from PIL import Image

HERE = os.path.dirname(__file__)
SRC = os.path.join(HERE, 'items_src')


def lum(c):
    return 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]


def adj(c, k):
    return tuple(max(0, min(255, int(v + k))) for v in c)


def scale(c, f, add=0):
    return tuple(max(0, min(255, int(v * f + add))) for v in c)


def process(im):
    im = im.convert('RGBA')
    w, h = im.size
    A = lambda x, y: 0 <= x < w and 0 <= y < h and im.getpixel((x, y))[3] >= 128
    out = im.copy()
    opaque = [(x, y) for y in range(h) for x in range(w) if A(x, y)]
    if not opaque:
        return out
    edge = {(x, y) for x, y in opaque if any(not A(x + a, y + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))}
    inner = [p for p in opaque if p not in edge]
    mean_in = sum(lum(im.getpixel(p)) for p in inner) / max(1, len(inner))
    mean_edge = sum(lum(im.getpixel(p)) for p in edge) / max(1, len(edge))
    dark_item = mean_in < 95
    has_outline = mean_edge < mean_in * 0.62
    for x, y in opaque:
        c = im.getpixel((x, y))[:3]
        if (x, y) in edge:
            if not has_outline:
                c = scale(c, 0.45)
            out.putpixel((x, y), c + (255,))
            continue
        if dark_item:
            c = scale(c, 1.18, 10)
        # a szomszédos él felől jövő fény
        up = (x, y - 1) in edge or (x - 1, y) in edge
        down = (x, y + 1) in edge or (x + 1, y) in edge
        if up and not down:
            c = adj(c, 26 if dark_item else 18)
        elif down and not up:
            c = adj(c, -16)
        out.putpixel((x, y), c + (255,))
    return out


SKIP = {'white_door'}  # ajtó: külön kezelve lent


def door(im):
    """Az ajtó itemnek kapjon körvonalat (egyébként fehér a fehéren)."""
    im = im.convert('RGBA')
    w, h = im.size
    out = im.copy()
    for y in range(h):
        for x in range(w):
            p = im.getpixel((x, y))
            if p[3] < 128:
                continue
            e = any(not (0 <= x + a < w and 0 <= y + b < h) or im.getpixel((x + a, y + b))[3] < 128 for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if e:
                out.putpixel((x, y), (120, 116, 108, 255))
    return out


def main(item_dir):
    os.makedirs(SRC, exist_ok=True)
    n = 0
    for f in sorted(os.listdir(item_dir)):
        if not f.endswith('.png') or f.endswith('_spawn_egg.png'):
            continue
        src = os.path.join(SRC, f)
        if not os.path.exists(src):
            shutil.copy(os.path.join(item_dir, f), src)
        im = Image.open(src)
        name = f[:-4]
        res = door(im) if name == 'white_door' else process(im)
        res.save(os.path.join(item_dir, f))
        n += 1
    print(n, 'items')


if __name__ == '__main__':
    main(sys.argv[1])
