# Anyagblokkok vanília-stílusú újragenerálása (vtex). A színek a korábbi textúrák átlagszínéből jönnek
# (tools/art/block_colors.json), így a mod színvilága megmarad, csak a kidolgozás lesz vanília-szerű.
# Futtatás: python3 tools/art/blocks2.py <textures/block mappa> [--preview kimenet.png]
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
import vtex as V

HERE = os.path.dirname(__file__)
COLORS = os.path.join(HERE, 'block_colors.json')

# Ércek alapkövei és drágakő-színei
GEMS = {
    'shadowite_ore': ('gloomstone_like', (150, 100, 200)),
    'soul_crystal_ore': ('soul_soil_like', (110, 215, 225)),
    'null_shard_ore': ('end_stone_like', (200, 110, 235)),
    'nullite_ore': ('end_stone_like', (60, 56, 80)),
    'nightstone_ore': ('deepslate_like', (80, 120, 220)),
    'heartstone_ore': ('deepslate_like', (210, 40, 50)),
    'light_crystal_ore': ('gloomstone_like', (130, 220, 240)),
    'ashcoal_ore': ('ash_stone_like', (40, 36, 38)),
}
STONES = {
    'gloomstone_like': (52, 50, 58),
    'soul_soil_like': (78, 60, 48),
    'end_stone_like': (222, 222, 164),
    'deepslate_like': (76, 76, 82),
    'ash_stone_like': (110, 106, 102),
}


def recipes(c):
    """név -> függvény, ami a 16x16 képet adja. c: név -> alapszín."""
    R = lambda n, **k: V.ramp(c[n], **k)
    r = {}
    # Kőzetek és talajok
    r['gloomstone'] = lambda: V.stone(R('gloomstone'), 11)
    r['silent_stone'] = lambda: V.stone(R('silent_stone'), 12, rough=2.0, spread=1.6)
    r['abyssal_bedrock'] = lambda: V.stone(R('abyssal_bedrock', dark=0.3, light=1.7), 13, rough=3.4, spread=3.0)
    r['ember_end_stone'] = lambda: _ember(R('ember_end_stone'))
    r['cobbled_gloomstone'] = lambda: V.cobble(R('cobbled_gloomstone'), 14)
    r['gloomstone_bricks'] = lambda: V.bricks(R('gloomstone_bricks'), 15)
    r['cracked_gloomstone_bricks'] = lambda: V.bricks(R('cracked_gloomstone_bricks'), 15, cracked=True)
    r['polished_gloomstone'] = lambda: V.polished(R('polished_gloomstone'), 16)
    r['chiseled_gloomstone'] = lambda: V.polished(R('chiseled_gloomstone'), 17, inner=V.carve_square)
    r['chiseled_gloomstone_top'] = lambda: V.polished(R('chiseled_gloomstone_top'), 18, inner=lambda lv: V.carve_square(lv, 3, 12))
    r['obsidian_bricks'] = lambda: V.bricks(R('obsidian_bricks', dark=0.5, light=2.2), 19, face=2.4)
    r['polished_obsidian'] = lambda: V.polished(R('polished_obsidian', dark=0.5, light=2.2), 20, face=2.2)
    r['chiseled_obsidian'] = lambda: V.polished(R('chiseled_obsidian', dark=0.5, light=2.2), 21, inner=lambda lv: V.carve_square(lv, 4, 11, 2.2), face=2.2)
    r['umbral_obsidian'] = lambda: V.obsidian(R('umbral_obsidian', dark=0.5, light=2.6), 22)
    r['abyssal_sand'] = lambda: V.granular(R('abyssal_sand'), 23)
    r['bone_sand'] = lambda: V.granular(R('bone_sand'), 24, specks=0.3)
    r['end_ash'] = lambda: V.granular(R('end_ash'), 25, specks=0.18)
    r['blood_soil'] = lambda: V.granular(R('blood_soil'), 26, clumps=2.2)
    r['gloom_dirt'] = lambda: V.granular(R('gloom_dirt'), 27, clumps=2.0)
    r['mire_mud'] = lambda: V.moss(R('mire_mud'), 28)
    r['silent_mud'] = lambda: V.granular(R('silent_mud'), 29, specks=0.12, clumps=1.2)
    r['ashen_soil_top'] = lambda: V.granular(R('ashen_soil_top'), 30, specks=0.3)
    r['ashen_soil_side'] = lambda: _side(V.granular(R('ashen_soil_side'), 31), V.granular(R('ashen_soil_top'), 30, specks=0.3))
    r['eyed_soil'] = lambda: _eyes(V.granular(R('eyed_soil'), 32, clumps=2.0))
    r['dusk_moss'] = lambda: V.moss(R('dusk_moss'), 33)
    r['hush_moss'] = lambda: V.moss(R('hush_moss'), 34)
    r['vein_block'] = lambda: _veins(R('vein_block'))
    # Fa és lomb
    r['shadow_log'] = lambda: V.log_side(R('shadow_log'), 40)
    r['shadow_log_top'] = lambda: V.log_top(R('shadow_planks'), R('shadow_log'), 41)
    r['shadow_planks'] = lambda: V.planks(R('shadow_planks'), 42)
    r['soul_log'] = lambda: V.log_side(R('soul_log'), 43)
    r['soul_log_top'] = lambda: V.log_top(R('soul_log_top'), R('soul_log'), 44)
    r['white_log'] = lambda: V.log_side(R('white_log', dark=0.62, light=1.12), 45, furrow=1.8)
    r['white_log_top'] = lambda: V.log_top(R('white_planks', dark=0.7, light=1.1), R('white_log', dark=0.62, light=1.12), 46)
    r['stripped_white_log'] = lambda: V.log_side(R('stripped_white_log', dark=0.7, light=1.1), 47, furrow=0.9)
    r['stripped_white_log_top'] = lambda: V.log_top(R('white_planks', dark=0.7, light=1.1), R('stripped_white_log', dark=0.7, light=1.1), 48)
    r['white_planks'] = lambda: V.planks(R('white_planks', dark=0.66, light=1.12), 49)
    r['charred_chorus'] = lambda: V.log_side(R('charred_chorus'), 50, furrow=3.0)
    r['charred_chorus_top'] = lambda: V.log_top(R('charred_chorus_top'), R('charred_chorus'), 51)
    r['shadow_foliage'] = lambda: V.leaves(R('shadow_foliage'), 52)
    r['soul_leaves'] = lambda: V.moss(R('soul_leaves'), 53)
    r['white_leaves'] = lambda: V.leaves(R('white_leaves', dark=0.7, light=1.12), 54)
    r['rotten_hay_side'] = lambda: V.hay_side(R('rotten_hay_side'), R('shadow_log'), 55)
    r['rotten_hay_top'] = lambda: V.hay_top(R('rotten_hay_top'), 56)
    r['ancient_bone_block'] = lambda: V.log_side(R('ancient_bone_block', dark=0.7, light=1.15), 57, furrow=1.2)
    r['ancient_bone_block_top'] = lambda: _bone_top(R('ancient_bone_block_top', dark=0.62, light=1.15))
    # Ércek és tárolóblokkok
    for name, (base, gem) in GEMS.items():
        r[name] = (lambda n=name, b=base, g=gem: V.ore(_ore_stone(b, n), V.ramp(g, n=6), hash(n) % 1000 + 60))
    r['shadowite_block'] = lambda: V.storage(R('shadowite_block'), 70)
    r['soul_crystal_block'] = lambda: V.crystal(R('soul_crystal_block'), 71)
    r['nullite_block'] = lambda: V.storage(R('nullite_block', dark=0.4, light=2.0), 72, face=2.6)
    r['nightstone_block'] = lambda: V.storage(R('nightstone_block'), 73)
    r['heartstone_block'] = lambda: V.storage(R('heartstone_block'), 74)
    r['ashcoal_block'] = lambda: V.storage(R('ashcoal_block', dark=0.5, light=2.0), 75, face=2.4, sheen=False)
    r['light_crystal_block'] = lambda: V.crystal(R('light_crystal_block'), 76)
    # Üveg és lámpa
    r['night_glass'] = lambda: V.glass(R('night_glass'), 80, inner_alpha=110)
    r['void_glass'] = lambda: V.glass(R('void_glass'), 81, inner_alpha=140)
    r['crystal_lamp'] = lambda: V.lamp(V.ramp((70, 70, 80)), R('crystal_lamp'), 82)
    return r


def _ore_stone(kind, name):
    pal = V.ramp(STONES[kind])
    if kind == 'end_stone_like':
        return V.granular(pal, 90, specks=0.2)
    if kind == 'soul_soil_like':
        return V.granular(pal, 91, clumps=2.0)
    return V.stone(pal, 92 + len(name) % 3)


def _side(side, top):
    """Talaj oldala: felül a tető anyaga csipkézett peremmel lelóg."""
    import random
    im = side.copy()
    r = random.Random(5)
    for x in range(16):
        d = 3 + (r.random() < 0.5) + (r.random() < 0.25)
        for y in range(d):
            im.putpixel((x, y), top.getpixel((x, y)))
    return im


def _eyes(im):
    pal = [(20, 10, 10), (230, 225, 215), (150, 20, 20)]
    for x, y in ((3, 4), (11, 9), (6, 12)):
        im.putpixel((x, y), pal[1] + (255,))
        im.putpixel((x + 1, y), pal[1] + (255,))
        im.putpixel((x, y + 1), pal[1] + (255,))
        im.putpixel((x + 1, y + 1), pal[2] + (255,))
        im.putpixel((x - 1, y), pal[0] + (255,))
        im.putpixel((x + 2, y + 1), pal[0] + (255,))
    return im


def _veins(pal):
    import math
    nz = V.Noise(35)
    lv = [[0.0] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            v = abs(math.sin((nz.fbm(x, y, (8, 4)) * 6.0)))
            lv[y][x] = 1.5 + v * 3.4 + (0.6 if v > 0.92 else 0)
    return V.paint(lv, pal)


def _ember(pal):
    im = V.granular(pal, 36, specks=0.2)
    glow = V.ramp((240, 120, 40), n=4)
    for x, y in ((3, 3), (12, 6), (7, 11), (1, 13), (14, 14)):
        im.putpixel((x, y), glow[3] + (255,))
        im.putpixel(((x + 1) % 16, y), glow[2] + (255,))
        im.putpixel((x, (y + 1) % 16), glow[1] + (255,))
    return im


def _bone_top(pal):
    import math
    im = V.Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if x in (0, 15) or y in (0, 15):
                i = 2
            elif d < 2.5:
                i = 1 if d < 1.5 else 3
            elif d < 4:
                i = 5
            else:
                i = 4 - ((x + y) % 4 == 0)
            im.putpixel((x, y), pal[i] + (255,))
    return im


def main(out_dir, preview=None):
    with open(COLORS) as f:
        colors = {k: tuple(v) for k, v in json.load(f).items()}
    rec = recipes(colors)
    names = sorted(rec)
    for n in names:
        rec[n]().save(os.path.join(out_dir, n + '.png'))
    if preview:
        from PIL import Image, ImageDraw
        cols = 10
        W = Image.new('RGB', (cols * 80, ((len(names) + cols - 1) // cols) * 92), (40, 40, 48))
        d = ImageDraw.Draw(W)
        for i, n in enumerate(names):
            im = Image.open(os.path.join(out_dir, n + '.png')).resize((64, 64), 0)
            x, y = (i % cols) * 80, (i // cols) * 92
            W.paste(im, (x + 8, y + 4), im)
            d.text((x + 2, y + 72), n[:13], fill=(230, 230, 120))
        W.save(preview)
    print(len(names), 'blocks')


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[3] if len(sys.argv) > 3 and sys.argv[2] == '--preview' else None)
