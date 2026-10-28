import sys, os, random
from PIL import Image
def base(kind, seed):
    r = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if kind == 'deepslate':
                v = 74 + r.randint(-8, 6) - (12 if (y + (x // 5)) % 4 == 0 else 0)
                c = (v, v, v + 4)
            elif kind == 'end_stone':
                v = r.randint(-9, 7); c = (220 + v, 222 + v, 160 + v)
                if r.random() < 0.12: c = (196 + v, 194 + v, 136 + v)
            elif kind == 'soul_soil':
                v = r.randint(-8, 8); c = (78 + v, 58 + v, 46 + v)
                if r.random() < 0.15: c = (58 + v, 42 + v, 34 + v)
            im.putpixel((x, y), tuple(max(0, min(255, k)) for k in c) + (255,))
    return im
CLUSTERS = [(2, 1, 3), (10, 2, 2), (6, 6, 3), (12, 9, 3), (1, 10, 2), (7, 12, 3)]
SHAPES = [[(1, 0, 'L'), (0, 1, 'L'), (1, 1, 'M'), (2, 1, 'D'), (1, 2, 'D'), (2, 2, 'O'), (0, 2, 'O')],
          [(0, 0, 'L'), (1, 0, 'M'), (0, 1, 'M'), (1, 1, 'D'), (2, 1, 'O'), (1, 2, 'O')],
          [(1, 0, 'L'), (2, 0, 'M'), (0, 1, 'L'), (1, 1, 'M'), (2, 1, 'D'), (3, 1, 'O'), (1, 2, 'D'), (2, 2, 'O')]]
def ore(kind, pal, seed, out, clusters=CLUSTERS):
    """pal: (light, mid, dark, outline)"""
    im = base(kind, seed); r = random.Random(seed + 7)
    m = {'L': pal[0], 'M': pal[1], 'D': pal[2], 'O': pal[3]}
    for k, (cx, cy, n) in enumerate(clusters):
        for dx, dy, ch in SHAPES[(k + seed) % len(SHAPES)]:
            x, y = cx + dx, cy + dy
            if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), m[ch] + (255,))
    im.save(out)
def storage(pal, seed, out, sheen=None):
    r = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15): c = pal[0]
            elif x == 1 or y == 1: c = pal[3]
            elif x == 14 or y == 14: c = pal[1]
            else:
                c = pal[2]
                if (x + y) % 7 == 0 and 3 <= x <= 12 and 3 <= y <= 12: c = pal[3]
                if (x - y) % 9 == 4: c = pal[1]
            im.putpixel((x, y), c + (255,))
    for x, y in ((3, 3), (4, 3), (3, 4), (12, 11), (11, 12)):
        im.putpixel((x, y), pal[4] + (255,))
    if sheen:
        for i in range(4, 12): im.putpixel((i, 15 - i), sheen + (255,))
    im.save(out)
def torch(out):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(8, 16):
        im.putpixel((7, y), (90, 66, 30, 255)); im.putpixel((8, y), (130, 98, 48, 255))
    for x, y, c in ((7, 6, (180, 245, 255)), (8, 6, (120, 220, 240)), (7, 7, (90, 200, 230)), (8, 7, (60, 160, 200)),
                    (7, 5, (230, 255, 255)), (8, 5, (170, 240, 250))):
        im.putpixel((x, y), c + (255,))
    im.save(out)
SH = [(42, 18, 62), (68, 32, 100), (104, 58, 146), (146, 100, 194), (206, 172, 238), (22, 8, 32)]
SC = [(40, 112, 122), (70, 170, 182), (112, 216, 226), (172, 244, 250), (236, 255, 255), (18, 58, 66)]
NU = [(58, 10, 80), (108, 30, 140), (168, 60, 200), (220, 122, 240), (255, 214, 255), (16, 0, 22)]
NX = [(6, 6, 8), (18, 18, 24), (34, 34, 46), (70, 70, 96), (210, 210, 240), (0, 0, 0)]
def build(d):
    os.makedirs(d, exist_ok=True)
    ore('deepslate', [SH[4], SH[3], SH[1], SH[5]], 1, os.path.join(d, 'shadowite_ore.png'))
    ore('soul_soil', [SC[4], SC[2], SC[1], SC[5]], 2, os.path.join(d, 'soul_crystal_ore.png'))
    ore('end_stone', [NU[4], NU[2], NU[1], NU[5]], 3, os.path.join(d, 'null_shard_ore.png'))
    ore('end_stone', [(200, 190, 240), (40, 40, 54), (10, 10, 14), (0, 0, 0)], 4, os.path.join(d, 'nullite_ore.png'),
        [(3, 3, 3), (10, 8, 3), (5, 11, 2), (11, 2, 2)])
    storage(SH, 9, os.path.join(d, 'shadowite_block.png'))
    storage(SC, 10, os.path.join(d, 'soul_crystal_block.png'))
    storage(NX, 11, os.path.join(d, 'nullite_block.png'), sheen=(120, 60, 170))
    torch(os.path.join(d, 'ward_torch.png'))
if __name__ == '__main__':
    build(sys.argv[1])
    from PIL import ImageDraw
    fs = ['shadowite_ore', 'soul_crystal_ore', 'null_shard_ore', 'nullite_ore', 'shadowite_block', 'soul_crystal_block', 'nullite_block', 'ward_torch']
    W = Image.new('RGBA', (80 * 8, 92), (60, 60, 60, 255)); dr = ImageDraw.Draw(W)
    for i, f in enumerate(fs):
        im = Image.open(os.path.join(sys.argv[1], f + '.png')).resize((64, 64), 0); W.paste(im, (i * 80 + 8, 4), im); dr.text((i * 80 + 2, 72), f[:13], fill=(255, 255, 255))
    W.save('/tmp/claude-0/blocks_new.png'); print('ok')
