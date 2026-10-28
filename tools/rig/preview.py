"""Offline előnézet: a rig-specek (spec.py) és a generált textúrák kirajzolása (alap póz, 3/4 nézet)."""
import sys, os, math
sys.path.insert(0, os.path.dirname(__file__))
from spec import RIGS
from gen import pack
from PIL import Image, ImageDraw
import numpy as np

def rot(rx, ry, rz):
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]); Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]); Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx

def render(name, tex_dir, yaw=35, pitch=12, scale=9, size=(260, 340)):
    rig = RIGS[name]; tw, th = rig['tex']
    tex = Image.open(os.path.join(tex_dir, name + '.png')).convert('RGBA')
    allboxes = [(pi, bi, b) for pi, p in enumerate(rig['parts']) for bi, b in enumerate(p['boxes'])]
    packed, _ = pack([b for _, _, b in allboxes], tw)
    uv = {(pi, bi): packed[k] for k, (pi, bi, b) in enumerate(allboxes)}
    # részek transzformációi
    T = {}
    byname = {p['name']: p for p in rig['parts']}
    def transform(pname):
        if pname in T: return T[pname]
        p = byname[pname]
        R = rot(*(math.radians(a) for a in p['rot'])); t = np.array(p['pivot'], float)
        if p['parent']:
            PR, Pt = transform(p['parent'])
            res = (PR @ R, PR @ t + Pt)
        else:
            res = (R, t)
        T[pname] = res
        return res
    cam = rot(math.radians(pitch), 0, 0) @ rot(0, math.radians(yaw), 0)
    quads = []
    for (pi, bi, b) in allboxes:
        p = rig['parts'][pi]; R, t = transform(p['name'])
        x0, y0, z0, w, h, d = b[:6]; w, h, d = int(w), int(h), int(d)
        x1, y1, z1 = x0 + w, y0 + h, z0 + d
        V = {1: (x0, y0, z0), 2: (x1, y0, z0), 3: (x1, y1, z0), 4: (x0, y1, z0), 5: (x0, y0, z1), 6: (x1, y0, z1), 7: (x1, y1, z1), 8: (x0, y1, z1)}
        u, v = uv[(pi, bi)]
        xt = [u, u + d, u + d + w, u + d + w + w, u + d + w + d, u + d + w + d + w]; yt = [v, v + d, v + d + h]
        polys = [((6, 5, 1, 2), xt[1], yt[0], xt[2], yt[1]), ((3, 4, 8, 7), xt[2], yt[1], xt[3], yt[0]), ((1, 5, 8, 4), xt[0], yt[1], xt[1], yt[2]),
                 ((2, 1, 4, 3), xt[1], yt[1], xt[2], yt[2]), ((6, 2, 3, 7), xt[2], yt[1], xt[4], yt[2]), ((5, 6, 7, 8), xt[4], yt[1], xt[5], yt[2])]
        for verts, u0, v0, u1, v1 in polys:
            P = [R @ np.array(V[k], float) + t for k in verts]
            # vertex0=(u1,v0) vertex1=(u0,v0) vertex2=(u0,v1) vertex3=(u1,v1)
            du, dv = u1 - u0, v1 - v0
            nu, nv = int(abs(du)), int(abs(dv))
            if nu == 0 or nv == 0: continue
            for iu in range(nu):
                for iv in range(nv):
                    tu = u0 + (iu + 0.5) * (1 if du > 0 else -1); tv = v0 + (iv + 0.5) * (1 if dv > 0 else -1)
                    if not (0 <= int(tu) < tw and 0 <= int(tv) < th): continue
                    col = tex.getpixel((int(tu), int(tv)))
                    if col[3] < 20: continue
                    pts = []
                    for a, c in ((iu, iv), (iu + 1, iv), (iu + 1, iv + 1), (iu, iv + 1)):
                        s_ = a / nu; t_ = c / nv   # s: u0->u1, t: v0->v1
                        # bilinear: (u1,v0)=P0 (u0,v0)=P1 (u0,v1)=P2 (u1,v1)=P3
                        top = P[1] * (1 - s_) + P[0] * s_; bot = P[2] * (1 - s_) + P[3] * s_
                        pts.append(top * (1 - t_) + bot * t_)
                    cpts = [cam @ np.array([-q[0], -q[1], q[2]]) for q in pts]
                    depth = sum(q[2] for q in cpts) / 4
                    quads.append((depth, [(q[0], q[1]) for q in cpts], col))
    img = Image.new('RGBA', size, (70, 80, 90, 255)); dr = ImageDraw.Draw(img)
    cxp, cyp = size[0] / 2, size[1] - 20
    for depth, pts, col in sorted(quads, key=lambda q: -q[0]):
        dr.polygon([(cxp + x * scale, cyp - (y + 24) * scale) for x, y in pts], fill=col[:3] + (255,))
    dr.text((4, 4), name, fill=(255, 255, 255, 255))
    return img

if __name__ == '__main__':
    tex_dir = sys.argv[1]; names = sys.argv[2:] or list(RIGS)
    imgs = []
    for n in names:
        sc = 9 if n not in ('basalt_golem', 'executioner', 'void_walker', 'null_sentinel', 'stalker') else 6
        imgs.append(render(n, tex_dir, scale=sc))
        imgs.append(render(n, tex_dir, yaw=200, scale=sc))
    cols = 4; W = Image.new('RGBA', (260 * cols, 340 * ((len(imgs) + cols - 1) // cols)))
    for i, im in enumerate(imgs): W.paste(im, ((i % cols) * 260, (i // cols) * 340))
    W.save('/tmp/claude-0/preview.png'); print('ok')
