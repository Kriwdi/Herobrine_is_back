import sys, os, math, random
sys.path.insert(0, os.path.dirname(__file__))
from spec import RIGS, MATS
from PIL import Image

def clamp(v): return max(0, min(255, int(v)))

def faces(u, v, w, h, d):
    """Face rectangles (x, y, width, height) in the texture (vanilla Cube layout)."""
    return {
        'top':    (u+d, v, w, d),
        'bottom': (u+d+w, v, w, d),
        'west':   (u, v+d, d, h),
        'north':  (u+d, v+d, w, h),
        'east':   (u+d+w, v+d, d, h),
        'south':  (u+2*d+w, v+d, w, h),
    }

def base_pixel(mat, fx, fy, fw, fh, face, rnd, col_noise):
    (r, g, b), var, style = MATS[mat]
    n = rnd.uniform(-var, var)
    if style == 'checker':
        on = ((fx // 2) + (fy // 2)) % 2 == 0
        return (248, 0, 248, 255) if on else (0, 0, 0, 255)
    if style == 'cloth':
        n = n * 0.5 + col_noise[fx % len(col_noise)]
        shade = -12 * (fy / max(1, fh - 1)) if face not in ('top', 'bottom') else 0
        c = (r + n + shade, g + n + shade, b + n + shade)
    elif style == 'basalt':
        stripe = ((fx // 2) % 2) * 10 - 5
        c = (r + n + stripe, g + n + stripe, b + n + stripe + 2)
        if rnd.random() < 0.05: c = (c[0] - 18, c[1] - 18, c[2] - 18)
    elif style == 'bone':
        c = (r + n, g + n, b + n)
        if rnd.random() < 0.06: c = (r - 50, g - 50, b - 50)
    elif style == 'crystal':
        t = (fx + fy) / max(1, fw + fh)
        hl = 40 if (fx - fy) % 4 == 0 else 0
        c = (r + 30 - 60 * t + n + hl, g + 30 - 60 * t + n + hl, b + 30 - 60 * t + n + hl)
    elif style == 'void':
        c = (r + n, g + n * 0.6, b + n)
        if rnd.random() < 0.035: c = (60 + rnd.randint(0, 40), 20, 90 + rnd.randint(0, 50))
    else:  # stone
        c = (r + n, g + n, b + n)
        if rnd.random() < 0.08: c = (c[0] * 0.8, c[1] * 0.8, c[2] * 0.8)
    if face == 'top': c = tuple(x + 12 for x in c)
    if face == 'bottom': c = tuple(x - 14 for x in c)
    if fx == 0 or fy == 0 or fx == fw - 1 or fy == fh - 1:
        c = tuple(x * 0.82 for x in c)
    return (clamp(c[0]), clamp(c[1]), clamp(c[2]), 255)

def paint_box(img, glow, u, v, box, rnd):
    x, y, z, w, h, d, mat, feats = box
    w, h, d = int(w), int(h), int(d)
    F = faces(u, v, w, h, d)
    col_noise = [rnd.uniform(-8, 8) for _ in range(64)]
    for face, (fx0, fy0, fw, fh) in F.items():
        for fy in range(fh):
            for fx in range(fw):
                img.putpixel((fx0 + fx, fy0 + fy), base_pixel(mat, fx, fy, fw, fh, face, rnd, col_noise))

    def put(face, fx, fy, color, emissive=True):
        fx0, fy0, fw, fh = F[face]
        if 0 <= fx < fw and 0 <= fy < fh:
            c = (color[0], color[1], color[2], 255)
            img.putpixel((fx0 + fx, fy0 + fy), c)
            if emissive: glow.putpixel((fx0 + fx, fy0 + fy), c)

    def clear(face, fx, fy):
        fx0, fy0, fw, fh = F[face]
        if 0 <= fx < fw and 0 <= fy < fh:
            img.putpixel((fx0 + fx, fy0 + fy), (0, 0, 0, 0))

    for feat in feats:
        kind = feat[0]
        if kind == 'eyes':
            col, row, gap = feat[1], feat[2], feat[3]
            cx = w / 2.0
            wide = 2 if w >= 7 else 1
            for k in range(wide):
                put('north', int(cx - gap - wide) + k, row, col)
                put('north', int(math.ceil(cx + gap)) + k, row, col)
        elif kind == 'eyes4':
            col = feat[1]
            for fx, fy in ((1, 1), (3, 1), (0, 2), (4, 2)):
                put('north', fx, fy, col)
        elif kind == 'slits':
            col = feat[1]
            for fx, fy in ((1, 3), (2, 3), (2, 4), (4, 4), (4, 3), (5, 3)):
                put('north', fx, fy, col)
        elif kind == 'slit':
            col = feat[1]
            row = h // 2
            for fx in range(1, w - 1):
                put('north', fx, row, col)
            put('north', w // 2, row - 1, col)
            put('north', w // 2 - 1, row + 1, col)
        elif kind == 'sockets':
            col = feat[1]
            for fx, fy in ((1, 3), (2, 3), (1, 4), (2, 4), (5, 3), (6, 3), (5, 4), (6, 4), (3, 5), (4, 5)):
                put('north', fx, fy, (25, 20, 18), False)
            put('north', 2, 4, col)
            put('north', 5, 4, col)
            for fx in range(2, 6):
                put('north', fx, 6 if fx % 2 else 7, (60, 55, 50), False)
        elif kind in ('runes', 'seams', 'cracks'):
            col = feat[1]
            n = feat[2] if len(feat) > 2 else (3 if kind == 'runes' else 2)
            for face in ('north', 'south', 'west', 'east') if kind != 'runes' else ('north', 'south'):
                fx0, fy0, fw, fh = F[face]
                if fw < 2 or fh < 2: continue
                count = n if kind != 'seams' else max(1, fw // 4)
                for _ in range(count):
                    px, py = rnd.randrange(fw), rnd.randrange(fh)
                    length = rnd.randint(2, 5) if kind != 'seams' else fh
                    for _ in range(length):
                        put(face, px, py, col)
                        if kind == 'seams':
                            py += 1
                            if rnd.random() < 0.35: px += rnd.choice((-1, 1))
                        elif kind == 'runes':
                            if rnd.random() < 0.5: px += 1
                            else: py += 1
                        else:
                            px += rnd.choice((-1, 0, 1)); py += rnd.choice((-1, 1))
        elif kind == 'glow':
            col = feat[1]
            for face, (fx0, fy0, fw, fh) in F.items():
                for fy in range(fh):
                    for fx in range(fw):
                        t = 0.75 + 0.25 * rnd.random()
                        if fx in (0, fw - 1) or fy in (0, fh - 1): t *= 0.85
                        put(face, fx, fy, (clamp(col[0] * t), clamp(col[1] * t), clamp(col[2] * t)))
        elif kind == 'edge_glow':
            col = feat[1]
            for face, (fx0, fy0, fw, fh) in F.items():
                for fy in range(fh):
                    for fx in range(fw):
                        if (fx in (0, fw - 1) or fy in (0, fh - 1)) and rnd.random() < 0.6:
                            put(face, fx, fy, col)
        elif kind == 'tip':
            col = feat[1]
            if h >= w and h >= d:  # függőleges: alul
                for face in ('north', 'south', 'west', 'east'):
                    fx0, fy0, fw, fh = F[face]
                    for fx in range(fw):
                        put(face, fx, fh - 1, col)
                        if rnd.random() < 0.5: put(face, fx, fh - 2, col)
                for fx in range(w):
                    for fy in range(d): put('bottom', fx, fy, col)
            elif w >= d:  # x irányú
                neg = x + w <= 0.01
                end_face = 'west' if neg else 'east'
                fx0, fy0, fw, fh = F[end_face]
                for fx in range(fw):
                    for fy in range(fh): put(end_face, fx, fy, col)
                for face in ('north', 'top'):
                    put(face, 0 if neg else w - 1, 0, col); put(face, 0 if neg else w - 1, F[face][3] - 1, col)
                for face in ('south', 'bottom'):
                    put(face, w - 1 if neg else 0, 0, col); put(face, w - 1 if neg else 0, F[face][3] - 1, col)
            else:  # z irányú: hátul
                fx0, fy0, fw, fh = F['south']
                for fx in range(fw):
                    for fy in range(fh): put('south', fx, fy, col)
                for fx in range(w): put('top', fx, 0, col)
        elif kind == 'hollow':
            fx0, fy0, fw, fh = F['north']
            for fy in range(1, fh - 1):
                for fx in range(1, fw - 1):
                    clear('north', fx, fy)
            # a csuklya alja is nyitott
            fx0, fy0, fw, fh = F['bottom']
            for fy in range(1, fh - 1):
                for fx in range(1, fw - 1):
                    clear('bottom', fx, fy)
        elif kind == 'fade':
            for face in ('north', 'south', 'west', 'east'):
                fx0, fy0, fw, fh = F[face]
                for fy in range(fh):
                    p = (fy / max(1, fh - 1)) ** 1.5 * 0.75
                    for fx in range(fw):
                        if rnd.random() < p: clear(face, fx, fy)
            fx0, fy0, fw, fh = F['bottom']
            for fy in range(fh):
                for fx in range(fw):
                    if rnd.random() < 0.7: clear('bottom', fx, fy)
        elif kind == 'tatter':
            for face in ('north', 'south'):
                fx0, fy0, fw, fh = F[face]
                for fx in range(fw):
                    cut = rnd.choice((0, 0, 1, 2))
                    for k in range(cut): clear(face, fx, fh - 1 - k)

def pack(boxes, tw):
    """Polcos csomagolás: (index, u, v)."""
    order = sorted(range(len(boxes)), key=lambda i: -(int(boxes[i][5]) + int(boxes[i][4])))
    x = y = shelf = 0
    out = {}
    for i in order:
        bw = 2 * (int(boxes[i][3]) + int(boxes[i][5])); bh = int(boxes[i][5]) + int(boxes[i][4])
        if x + bw > tw:
            x = 0; y += shelf; shelf = 0
        out[i] = (x, y)
        x += bw; shelf = max(shelf, bh)
    return out, y + shelf

def fmt(f):
    s = repr(round(float(f), 4))
    return s + 'F'

def generate(out_java_dir, asset_dir):
    java = ['package hu.kriwdi.herobrine.client.rig;', '',
            'import net.minecraft.client.model.geom.PartPose;',
            'import net.minecraft.client.model.geom.builders.CubeListBuilder;',
            'import net.minecraft.client.model.geom.builders.LayerDefinition;',
            'import net.minecraft.client.model.geom.builders.MeshDefinition;',
            'import net.minecraft.client.model.geom.builders.PartDefinition;', '',
            '/** GENERÁLT FÁJL (tools: rig/gen.py) – a saját mob-modellek geometriája. Kézzel ne szerkeszd. */',
            'public final class RigMeshes {']
    os.makedirs(asset_dir, exist_ok=True)
    for name, rig in RIGS.items():
        tw, th = rig['tex']
        rnd = random.Random(name)
        allboxes = [(pi, bi, b) for pi, p in enumerate(rig['parts']) for bi, b in enumerate(p['boxes'])]
        packed, used = pack([b for _, _, b in allboxes], tw)
        assert used <= th, (name, used, th)
        img = Image.new('RGBA', (tw, th), (0, 0, 0, 0))
        glow = Image.new('RGBA', (tw, th), (0, 0, 0, 0))
        uv = {}
        for k, (pi, bi, b) in enumerate(allboxes):
            u, v = packed[k]
            uv[(pi, bi)] = (u, v)
            paint_box(img, glow, u, v, b, rnd)
        img.save(os.path.join(asset_dir, name + '.png'))
        if any(glow.getpixel((x, y))[3] for x in range(tw) for y in range(th)):
            glow.save(os.path.join(asset_dir, name + '_glow.png'))
        fn = ''.join(w.capitalize() if i else w for i, w in enumerate(name.split('_')))
        java.append(f'\tpublic static LayerDefinition {fn}Layer() {{')
        java.append('\t\tMeshDefinition mesh = new MeshDefinition();')
        java.append('\t\tPartDefinition root = mesh.getRoot();')
        var = {None: 'root'}
        for pi, p in enumerate(rig['parts']):
            cubes = 'CubeListBuilder.create()'
            for bi, b in enumerate(p['boxes']):
                u, v = uv[(pi, bi)]
                cubes += f'.texOffs({u}, {v}).addBox({fmt(b[0])}, {fmt(b[1])}, {fmt(b[2])}, {fmt(b[3])}, {fmt(b[4])}, {fmt(b[5])})'
            px, py, pz = p['pivot']; rx, ry, rz = (math.radians(a) for a in p['rot'])
            pose = f'PartPose.offsetAndRotation({fmt(px)}, {fmt(py)}, {fmt(pz)}, {fmt(rx)}, {fmt(ry)}, {fmt(rz)})'
            vname = 'p_' + p['name']
            java.append(f'\t\tPartDefinition {vname} = {var[p["parent"]]}.addOrReplaceChild("{p["name"]}", {cubes}, {pose});')
            var[p['name']] = vname
        java.append(f'\t\treturn LayerDefinition.create(mesh, {tw}, {th});')
        java.append('\t}')
        java.append('')
    java.append('\tprivate RigMeshes() {\n\t}\n}')
    os.makedirs(out_java_dir, exist_ok=True)
    open(os.path.join(out_java_dir, 'RigMeshes.java'), 'w').write('\n'.join(java) + '\n')

if __name__ == '__main__':
    for root in sys.argv[1:]:
        generate(root + '/src/client/java/hu/kriwdi/herobrine/client/rig',
                 root + '/src/main/resources/assets/herobrine_visszateres/textures/entity/rig')
    print('ok')
