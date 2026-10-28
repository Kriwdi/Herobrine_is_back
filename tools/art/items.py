import sys, os
sys.path.insert(0, os.path.dirname(__file__))
import shapes as S
from PIL import Image
STICK = {'h': (73, 54, 21), 'H': (137, 103, 39)}
DARKWOOD = {'h': (40, 26, 20), 'H': (78, 52, 36)}
def pal(o, c1, c2, c3, c4, c5, **kw):
    d = {'o': o, '1': c1, '2': c2, '3': c3, '4': c4, '5': c5, 'w': (240, 240, 240), 'k': (16, 14, 18)}
    d.update(STICK); d.update(kw); return d
SH = pal((22, 8, 32), (42, 18, 62), (68, 32, 100), (104, 58, 146), (146, 100, 194), (206, 172, 238))
SC = pal((18, 58, 66), (40, 112, 122), (70, 170, 182), (112, 216, 226), (172, 244, 250), (236, 255, 255))
NU = pal((16, 0, 22), (58, 10, 80), (108, 30, 140), (168, 60, 200), (220, 122, 240), (255, 214, 255))
NX = pal((0, 0, 0), (10, 10, 14), (24, 24, 32), (42, 42, 56), (76, 76, 100), (200, 200, 230), e=(150, 60, 210))
SILVER = pal((38, 42, 54), (108, 116, 130), (158, 166, 180), (198, 206, 218), (228, 234, 242), (255, 255, 255), e=(110, 216, 226))
GOLD = pal((90, 52, 8), (180, 120, 20), (220, 165, 40), (250, 212, 70), (255, 240, 140), (255, 255, 220), e=(110, 216, 226))
BLADE = pal((8, 6, 10), (28, 24, 32), (50, 44, 58), (78, 70, 92), (112, 100, 134), (190, 60, 60))
IRON = pal((34, 34, 40), (70, 70, 78), (110, 110, 118), (150, 150, 158), (196, 196, 204), (240, 240, 245))
PAPER = pal((90, 70, 40), (170, 150, 110), (200, 182, 140), (222, 208, 170), (238, 228, 196), (250, 244, 220), e=(150, 30, 30), k=(60, 10, 10))
LEATHER = pal((40, 14, 14), (70, 22, 22), (96, 32, 30), (124, 44, 40), (150, 60, 52), (190, 90, 80), g=(40, 26, 20), e=(240, 240, 240))
RED = pal((40, 0, 0), (90, 6, 10), (140, 14, 20), (190, 30, 36), (230, 70, 70), (255, 160, 160))
ITEMS = {
    'shadowite_sword': (S.SWORD, SH), 'shadowite_pickaxe': (S.PICKAXE, SH), 'shadowite_axe': (S.AXE, SH), 'shadowite_shovel': (S.SHOVEL, SH),
    'shadowite_hoe': (S.HOE, SH), 'shadowite_helmet': (S.HELMET, SH), 'shadowite_chestplate': (S.CHESTPLATE, SH),
    'shadowite_leggings': (S.LEGGINGS, SH), 'shadowite_boots': (S.BOOTS, SH),
    'blessed_sword': (S.SWORD, SILVER, [(5, 9, 'e'), (4, 8, 'e')]),
    'null_dagger': (S.DAGGER, dict(NU, **DARKWOOD)),
    'soul_scythe': (S.SCYTHE, dict(SH, **DARKWOOD), [(2, 2, '5'), (6, 2, '5')]),
    'shadow_blade': (S.SWORD, dict(BLADE, **DARKWOOD)),
    'thunder_staff': (S.STAFF, dict(GOLD, e=(120, 220, 255), **DARKWOOD)),
    'holy_arrow': (S.ARROW, GOLD),
    'shadowite_shard': (S.SHARD, SH), 'soul_crystal': (S.GEM, SC), 'null_shard': (S.SHARD, NU),
    'raw_nullite': (S.RAW, NX, [(6, 5, 'e'), (10, 7, 'e'), (5, 9, 'e')]), 'nullite_ingot': (S.INGOT, NX, [(7, 7, 'e'), (11, 6, 'e')]),
    'nullite_upgrade_smithing_template': (S.TEMPLATE, pal((20, 18, 30), (54, 52, 70), (84, 82, 104), (120, 118, 140), (160, 160, 180), (220, 220, 240), e=(120, 40, 170), k=(0, 0, 0))),
    'nullite_sword': (S.SWORD, dict(NX, **DARKWOOD), [(8, 6, 'e'), (11, 3, 'e')]),
    'nullite_pickaxe': (S.PICKAXE, dict(NX, **DARKWOOD), [(6, 2, 'e')]),
    'nullite_axe': (S.AXE, dict(NX, **DARKWOOD), [(5, 3, 'e')]),
    'nullite_shovel': (S.SHOVEL, dict(NX, **DARKWOOD), [(13, 2, 'e')]),
    'nullite_hoe': (S.HOE, dict(NX, **DARKWOOD), [(9, 2, 'e')]),
    'holy_water': (S.SPLASH, pal((40, 60, 90), (120, 170, 220), (160, 205, 240), (200, 230, 250), (230, 245, 255), (255, 255, 255), k=(120, 90, 50))),
    'soul_elixir': (S.POTION, dict(SC, k=(120, 90, 50))),
    'journal': (S.BOOK, LEATHER),
    'forgotten_map': (S.MAP, PAPER),
    'shadow_compass': (S.COMPASS, pal((20, 20, 26), (36, 34, 44), (60, 56, 72), (90, 86, 104), (130, 126, 146), (200, 200, 210), e=(200, 30, 30), k=(240, 240, 240))),
    'white_eye': (S.EYE, pal((20, 20, 24), (60, 60, 66), (96, 96, 104), (130, 130, 140), (170, 170, 180), (220, 220, 230), e=(255, 255, 255), k=(150, 150, 160))),
    'herobrine_heart': (S.HEART, RED),
    'herobrine_disc': (S.DISC, pal((10, 10, 12), (0, 0, 0), (0, 0, 0), (0, 0, 0), (0, 0, 0), (255, 255, 255), g=(120, 14, 20), e=(240, 240, 240), k=(22, 20, 26))),
    'blessed_bell': (S.BELL, GOLD),
    'purity_amulet': (S.AMULET, GOLD),
    'soul_trap': (S.LANTERN, dict(IRON, e=(40, 44, 54))),
    'filled_soul_trap': (S.LANTERN, dict(IRON, e=(110, 230, 240), **{'5': (230, 255, 255), '4': (170, 240, 250)})),
}
def draw(shape, p, extra=()):
    rows = [r for r in shape.strip('\n').split('\n')]
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows[:16]):
        for x, ch in enumerate(row[:16]):
            if ch != '.' and ch in p: im.putpixel((x, y), tuple(p[ch]) + (255,))
    for x, y, ch in extra: im.putpixel((x, y), tuple(p[ch]) + (255,))
    return im
def build(out_dir, names=None):
    os.makedirs(out_dir, exist_ok=True)
    for name, spec in ITEMS.items():
        if names and name not in names: continue
        shape, p = spec[0], spec[1]; extra = spec[2] if len(spec) > 2 else ()
        draw(shape, p, extra).save(os.path.join(out_dir, name + '.png'))
if __name__ == '__main__':
    out = sys.argv[1]; build(out)
    from PIL import ImageDraw
    names = list(ITEMS)
    W = Image.new('RGBA', (80 * 8, 92 * ((len(names) + 7) // 8)), (60, 60, 60, 255)); d = ImageDraw.Draw(W)
    for i, n in enumerate(names):
        im = Image.open(os.path.join(out, n + '.png')).resize((64, 64), 0); x, y = (i % 8) * 80, (i // 8) * 92
        W.paste(im, (x + 8, y + 4), im); d.text((x + 2, y + 72), n[:13], fill=(255, 255, 255))
    W.save('/tmp/claude-0/items_new.png'); print('ok')

def armor_layer(pal, path, legs=False):
    """Vanilla-elrendezésű páncélréteg (64x32): fémes lemezek, szegélyek, szegecsek."""
    import random
    r = random.Random(4 if legs else 5)
    im = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    def box(u, v, w, h, d, kind):
        faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'west': (u, v + d, d, h), 'north': (u + d, v + d, w, h),
                 'east': (u + d + w, v + d, d, h), 'south': (u + 2 * d + w, v + d, w, h)}
        for face, (x0, y0, ww, hh) in faces.items():
            for y in range(hh):
                for x in range(ww):
                    edge = x in (0, ww - 1) or y in (0, hh - 1)
                    k = '1' if edge else ('4' if y == 1 else '3' if y < hh // 2 else '2')
                    if not edge and (x in (1, ww - 2)) and (y in (1, hh - 2)): k = '5'
                    if not edge and r.random() < 0.04: k = '4'
                    im.putpixel((x0 + x, y0 + y), pal[k] + (255,))
            if face == 'north' and kind == 'head':
                for x in range(1, ww - 1): im.putpixel((x0 + x, y0 + 4), pal['o'] + (255,))
                for x in range(2, ww - 2): im.putpixel((x0 + x, y0 + 5), pal['o'] + (255,))
                for y in range(6, hh): 
                    for x in range(2, ww - 2): im.putpixel((x0 + x, y0 + y), (0, 0, 0, 0))
            if face == 'north' and kind == 'body':
                for y in range(2, hh - 1): im.putpixel((x0 + ww // 2, y0 + y), pal['2'] + (255,))
    if legs:
        box(16, 16, 8, 12, 4, 'legs'); box(0, 16, 4, 12, 4, 'legs')
    else:
        box(0, 0, 8, 8, 8, 'head'); box(16, 16, 8, 12, 4, 'body'); box(40, 16, 4, 12, 4, 'arm'); box(0, 16, 4, 12, 4, 'boot')
    os.makedirs(os.path.dirname(path), exist_ok=True); im.save(path)
