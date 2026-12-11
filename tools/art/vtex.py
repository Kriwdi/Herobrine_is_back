# Vanília-stílusú 16x16 textúra-eszköztár.
# Elvek (a vanília textúrák megfigyeléséből): 5-7 árnyalatú skála, az árnyék hidegebb és telítettebb,
# a csúcsfény melegebb és fakóbb; fény balról-felülről (dombornyomás); foltok és formák, nem pixelzaj;
# minden minta 16-ban ismétlődik (csempézhető).
import colorsys, math, random
from PIL import Image

N = 16


def clamp(v):
    return max(0, min(255, int(round(v))))


def ramp(base, n=7, dark=0.42, light=1.38, hue_shift=0.035, cool=0.62):
    """Árnyalatskála a base színből: 0 = legsötétebb ... n-1 = legvilágosabb."""
    r, g, b = [c / 255 for c in base]
    h, s, v = colorsys.rgb_to_hsv(r, g, b)
    out = []
    for i in range(n):
        t = i / (n - 1)
        k = dark + (light - dark) * t
        vv = v * k
        # sötét anyagoknál is legyen olvasható a forma: legalább ~0.3 fényerő-tartomány
        span = v * (light - dark)
        if span < 0.3:
            vv = max(0.03, v + (t - 0.45) * 0.3 / (light - dark) * (light - dark))
        vv = min(1.0, vv)
        # sötétben a hideg (kék-lila) felé, világosban a meleg (sárga) felé tolódik az árnyalat
        target = cool if t < 0.5 else 0.14
        amt = hue_shift * abs(t - 0.5) * 2
        dh = ((target - h + 0.5) % 1.0) - 0.5
        hh = (h + dh * amt) % 1.0
        ss = max(0.0, min(1.0, s * (1.15 - 0.4 * t)))
        rr, gg, bb = colorsys.hsv_to_rgb(hh, ss, vv)
        out.append((clamp(rr * 255), clamp(gg * 255), clamp(bb * 255)))
    return out


def avg_color(path, alpha_only=True):
    im = Image.open(path).convert('RGBA')
    im = im.crop((0, 0, im.width, min(im.width, im.height)))
    px = [p for p in im.getdata() if p[3] > 128]
    if not px:
        return (128, 128, 128)
    px.sort(key=lambda p: p[0] + p[1] + p[2])
    mid = px[len(px) // 4: len(px) * 3 // 4] or px
    return tuple(sum(p[i] for p in mid) // len(mid) for i in range(3))


# ---------------- csempézhető zaj ----------------

class Noise:
    def __init__(self, seed, period=N):
        self.r = random.Random(seed)
        self.period = period
        self.cache = {}

    def grid(self, cell, ix, iy):
        p = max(1, self.period // cell)
        key = (cell, ix % p, iy % p)
        if key not in self.cache:
            self.cache[key] = self.r.random()
        return self.cache[key]

    def value(self, x, y, cell):
        fx, fy = x / cell, y / cell
        ix, iy = math.floor(fx), math.floor(fy)
        tx, ty = fx - ix, fy - iy
        tx = tx * tx * (3 - 2 * tx)
        ty = ty * ty * (3 - 2 * ty)
        a, b = self.grid(cell, ix, iy), self.grid(cell, ix + 1, iy)
        c, d = self.grid(cell, ix, iy + 1), self.grid(cell, ix + 1, iy + 1)
        return (a + (b - a) * tx) + ((c + (d - c) * tx) - (a + (b - a) * tx)) * ty

    def fbm(self, x, y, cells=(8, 4, 2), weights=(0.55, 0.3, 0.15)):
        return sum(self.value(x, y, c) * w for c, w in zip(cells, weights)) / sum(weights)


def field(fn):
    return [[fn(x, y) for x in range(N)] for y in range(N)]


def emboss(h, strength=1.0):
    """Dombornyomás: fény balról-felülről. h: magasságmező (0..1). Visszaad -1..1 körüli árnyalás-eltolást."""
    out = [[0.0] * N for _ in range(N)]
    for y in range(N):
        for x in range(N):
            d = h[y][x] - h[(y + 1) % N][(x + 1) % N]
            out[y][x] = max(-1.0, min(1.0, d * strength))
    return out


def paint(levels, pal, alpha=None):
    """levels: indexmátrix a palettába (float is lehet, kerekítjük)."""
    im = Image.new('RGBA', (N, N))
    n = len(pal)
    for y in range(N):
        for x in range(N):
            i = max(0, min(n - 1, int(round(levels[y][x]))))
            a = 255 if alpha is None else alpha[y][x]
            im.putpixel((x, y), pal[i] + (a,))
    return im


def quant(v, lo, hi):
    return lo + (hi - lo) * max(0.0, min(1.0, v))


# ---------------- anyagok ----------------

def stone(pal, seed, rough=2.6, base=3.0, spread=2.2, cells=(8, 4, 2)):
    """Foltos kőzet: lágy foltok + dombornyomás, néhány kavics-csillanás."""
    nz = Noise(seed)
    h = field(lambda x, y: nz.fbm(x, y, cells))
    e = emboss(h, rough)
    lv = [[base + (h[y][x] - 0.5) * spread * 2 + e[y][x] * 1.4 for x in range(N)] for y in range(N)]
    r = random.Random(seed * 7 + 1)
    for _ in range(5):  # apró kavicsok: sötét pötty, fölötte balra világos
        x, y = r.randrange(N), r.randrange(N)
        lv[y][x] = 1
        lv[(y - 1) % N][(x - 1) % N] = len(pal) - 2
    return paint(lv, pal)


def granular(pal, seed, base=3.0, specks=0.22, clumps=1.6):
    """Szemcsés talaj (homok, hamu, iszap): finom foltok és szórt szemcsék fény-árnyék párral."""
    nz = Noise(seed)
    h = field(lambda x, y: nz.fbm(x, y, (4, 2), (0.6, 0.4)))
    lv = [[base + (h[y][x] - 0.5) * clumps * 2 for x in range(N)] for y in range(N)]
    r = random.Random(seed + 3)
    for _ in range(int(N * N * specks / 4)):
        x, y = r.randrange(N), r.randrange(N)
        lv[y][x] = base - 1.6
        if r.random() < 0.7:
            lv[(y - 1) % N][x] = base + 1.4
    return paint(lv, pal)


def cobble(pal, seed, mortar=0):
    """Macskakő: Voronoi-kövek, élükön sötét fuga, kövenként külön árnyalat és dombornyomás."""
    r = random.Random(seed)
    pts = []
    for gy in range(3):
        for gx in range(3):
            pts.append((gx * 5.3 + r.uniform(0.5, 4.5), gy * 5.3 + r.uniform(0.5, 4.5), r.uniform(-0.8, 0.8)))
    lv = [[0.0] * N for _ in range(N)]
    hh = [[0.0] * N for _ in range(N)]
    for y in range(N):
        for x in range(N):
            ds = []
            for px, py, t in pts:
                dx = min(abs(x - px), N - abs(x - px))
                dy = min(abs(y - py), N - abs(y - py))
                ds.append((math.hypot(dx, dy), t))
            ds.sort()
            edge = ds[1][0] - ds[0][0]
            hh[y][x] = min(1.0, edge / 3.0)
            lv[y][x] = 3.2 + ds[0][1] if edge > 0.9 else mortar + 0.6
    e = emboss(hh, 2.2)
    for y in range(N):
        for x in range(N):
            if lv[y][x] > 1:
                lv[y][x] += e[y][x] * 1.6
    return paint(lv, pal)


def bricks(pal, seed, bh=4, bw=8, cracked=False, mortar=0, face=3.4):
    """Téglafal: soronként eltolt téglák, felső élükön fény, alsón árnyék, finom felületi folt."""
    nz = Noise(seed)
    r = random.Random(seed)
    lv = [[0.0] * N for _ in range(N)]
    tint = {}
    for y in range(N):
        row = y // bh
        off = (bw // 2) * (row % 2)
        for x in range(N):
            xx = (x + off) % N
            col = xx // bw
            key = (row, col)
            if key not in tint:
                tint[key] = r.uniform(-0.5, 0.5)
            iy, ix = y % bh, xx % bw
            if iy == bh - 1 or ix == bw - 1:
                lv[y][x] = mortar + 0.4
            else:
                v = face + tint[key] + (nz.value(x, y, 4) - 0.5) * 1.2
                if iy == 0:
                    v += 1.1
                elif iy == bh - 2:
                    v -= 0.8
                if ix == 0:
                    v += 0.5
                elif ix == bw - 2:
                    v -= 0.5
                lv[y][x] = v
    if cracked:
        x, y = r.randrange(3, 13), 0
        while y < N:
            lv[y][x % N] = mortar
            if r.random() < 0.55:
                x += r.choice((-1, 1))
                lv[y][x % N] = mortar + 0.5
            y += 1
        for _ in range(2):
            x, y = r.randrange(N), r.randrange(N)
            for k in range(r.randint(2, 4)):
                lv[(y + k) % N][(x + k * r.choice((0, 1))) % N] = mortar + 0.3
    return paint(lv, pal)


def polished(pal, seed, inner=None, face=3.4):
    """Csiszolt kő: kétlépcsős keret (külső sötét él, belső fényes perem), sima belső enyhe folttal."""
    nz = Noise(seed)
    lv = [[0.0] * N for _ in range(N)]
    for y in range(N):
        for x in range(N):
            v = face + (nz.value(x, y, 8) - 0.5) * 0.9
            if x == 0 or y == 0:
                v = face + 1.6
            if x == N - 1 or y == N - 1:
                v = face - 1.8
            if (x == 1 or y == 1) and 0 < x < N - 1 and 0 < y < N - 1:
                v = face + 0.9
            if (x == N - 2 or y == N - 2) and 0 < x < N - 1 and 0 < y < N - 1:
                v = face - 0.9
            lv[y][x] = v
    if inner:
        inner(lv)
    return paint(lv, pal)


def carve_square(lv, a=4, b=11, face=3.4):
    """Bevésett négyzet (chiseled): a perem árnyékos fent-balra, fényes lent-jobbra."""
    for y in range(a, b + 1):
        for x in range(a, b + 1):
            if x in (a, b) or y in (a, b):
                lv[y][x] = face - 1.2 if (x == a or y == a) else face + 1.0
            else:
                lv[y][x] = face - 0.4
    c = (a + b) // 2
    for y in range(c - 1, c + 2):
        for x in range(c - 1, c + 2):
            lv[y][x] = face + 0.8 if (x, y) == (c - 1, c - 1) else face - 0.2
    lv[c][c] = face + 1.6


def planks(pal, seed, face=3.2):
    """Deszka: 4 px magas deszkák, hosszanti erezet, illesztések eltolva, fent fény, lent árnyék."""
    r = random.Random(seed)
    nz = Noise(seed)
    lv = [[0.0] * N for _ in range(N)]
    seams = [r.randrange(N) for _ in range(4)]
    for y in range(N):
        b = y // 4
        for x in range(N):
            iy = y % 4
            grain = nz.value(x * 0.25 + b * 3, y * 2.0, 2)
            v = face + (grain - 0.5) * 1.4
            if iy == 0:
                v += 0.9
            if iy == 3:
                v = face - 1.6
            if x == seams[b]:
                v = face - 1.4
            if x == (seams[b] + 1) % N and iy != 3:
                v += 0.8
            lv[y][x] = v
    for b in range(4):  # szögek az illesztések mellett
        x = (seams[b] - 2) % N
        lv[b * 4 + 1][x] = face - 2.0
    return paint(lv, pal)


def log_side(pal, seed, face=3.0, furrow=2.4):
    """Fakéreg: függőleges barázdák, néhány görcs."""
    nz = Noise(seed)
    r = random.Random(seed)
    h = field(lambda x, y: nz.value(x * 2.0, y * 0.35, 2) * 0.7 + nz.value(x, y, 4) * 0.3)
    e = emboss(h, 2.0)
    lv = [[face + (h[y][x] - 0.5) * furrow + e[y][x] for x in range(N)] for y in range(N)]
    for _ in range(2):
        x, y = r.randrange(N), r.randrange(N)
        lv[y][x] = 0.5
        lv[(y - 1) % N][x] = face + 1.4
        lv[(y + 1) % N][x] = face - 1.0
    return paint(lv, pal)


def log_top(pal, bark, seed, face=3.4):
    """Rönk teteje: évgyűrűk, kéregszegély a bark palettából."""
    im = Image.new('RGBA', (N, N))
    r = random.Random(seed)
    cx, cy = 7.5 + r.uniform(-0.6, 0.6), 7.5 + r.uniform(-0.6, 0.6)
    for y in range(N):
        for x in range(N):
            if x in (0, N - 1) or y in (0, N - 1):
                i = 2 + ((x * 3 + y * 5) % 3) - 1
                im.putpixel((x, y), bark[max(0, min(len(bark) - 1, i))] + (255,))
                continue
            d = math.hypot(x - cx, y - cy)
            ring = (d + 0.35 * math.sin(math.atan2(y - cy, x - cx) * 3)) % 2.6
            v = face + (0.9 if ring < 1.1 else -0.5) - d * 0.06
            if d < 1.2:
                v = face + 1.4
            im.putpixel((x, y), pal[max(0, min(len(pal) - 1, int(round(v))))] + (255,))
    return im


def leaves(pal, seed, holes=0.22, face=3.0):
    """Lomb (kivágott): levélcsomók dombornyomással, csomók közt átlátszó rések."""
    nz = Noise(seed)
    r = random.Random(seed)
    h = field(lambda x, y: nz.fbm(x, y, (4, 2), (0.65, 0.35)))
    e = emboss(h, 2.6)
    lv = [[face + (h[y][x] - 0.5) * 2.5 + e[y][x] * 1.3 for x in range(N)] for y in range(N)]
    alpha = [[255] * N for _ in range(N)]
    hz = field(lambda x, y: nz.value(x + 5, y + 9, 2))
    flat = sorted(hz[y][x] for y in range(N) for x in range(N))
    cut = flat[int(len(flat) * holes)]
    for y in range(N):
        for x in range(N):
            if hz[y][x] < cut:
                alpha[y][x] = 0
    return paint(lv, pal, alpha)


def ore(stone_img, gem, seed, count=5, outline=None):
    """Érc a kőalapon: 2-4 px-es rögök sötét körvonallal, a rög belsejében fény (fent-bal) és árnyék."""
    im = stone_img.copy()
    r = random.Random(seed)
    shapes = [
        [(0, 0), (1, 0), (0, 1), (1, 1), (2, 1)],
        [(1, 0), (0, 1), (1, 1), (2, 1), (1, 2)],
        [(0, 0), (1, 0), (2, 0), (1, 1)],
        [(0, 0), (1, 0), (0, 1), (1, 1)],
        [(0, 0), (1, 1), (2, 1), (1, 2), (2, 2)],
    ]
    used = set()
    placed = 0
    tries = 0
    out = outline or gem[0]
    while placed < count and tries < 200:
        tries += 1
        shp = shapes[r.randrange(len(shapes))]
        ox, oy = r.randrange(1, 13), r.randrange(1, 13)
        cells = [(ox + dx, oy + dy) for dx, dy in shp]
        ring = {(x + a, y + b) for x, y in cells for a in (-1, 0, 1) for b in (-1, 0, 1)}
        if ring & used:
            continue
        used |= ring
        placed += 1
        cs = set(cells)
        for x, y in cells:
            up = (x, y - 1) not in cs or (x - 1, y) not in cs
            down = (x, y + 1) not in cs or (x + 1, y) not in cs
            i = len(gem) - 1 if up and not down else 1 if down and not up else len(gem) // 2
            im.putpixel((x, y), gem[i] + (255,))
        for x, y in cells:  # körvonal a rög alsó-jobb oldalán (árnyék)
            for a, b in ((1, 0), (0, 1), (1, 1)):
                p = (x + a, y + b)
                if p not in cs and 0 <= p[0] < N and 0 <= p[1] < N:
                    im.putpixel(p, out + (255,))
    return im


def storage(pal, seed, face=3.4, sheen=True, grid=True):
    """Tárolóblokk (vanília-szerű): erős keret, belül négy lap fazettákkal, átlós csillanás."""
    lv = [[face] * N for _ in range(N)]
    for y in range(N):
        for x in range(N):
            if x == 0 or y == 0:
                lv[y][x] = face + 1.6
            elif x == N - 1 or y == N - 1:
                lv[y][x] = face - 2.0
            elif grid and (x in (7, 8) or y in (7, 8)):
                lv[y][x] = face - 1.0 if (x == 8 or y == 8) else face + 0.7
            else:
                ix, iy = x % 8, y % 8
                v = face
                if ix == 1 or iy == 1:
                    v += 0.9
                if ix == 6 or iy == 6:
                    v -= 0.8
                lv[y][x] = v
    if sheen:
        for k in range(3):
            for x0, y0 in ((2, 5), (10, 13)):
                x, y = x0 + k, y0 - k
                if 0 < x < N - 1 and 0 < y < N - 1:
                    lv[y][x] = face + 2.4 - k * 0.3
    return paint(lv, pal)


def crystal(pal, seed, face=3.0):
    """Kristálytömb: nagy fazetták (háromszögek) eltérő fényben, világos élek."""
    r = random.Random(seed)
    pts = [(r.uniform(0, N), r.uniform(0, N)) for _ in range(6)]
    lv = [[0.0] * N for _ in range(N)]
    shade = [face + r.uniform(-1.4, 1.6) for _ in pts]
    for y in range(N):
        for x in range(N):
            ds = sorted((min(abs(x - px), N - abs(x - px)) ** 2 + min(abs(y - py), N - abs(y - py)) ** 2, i)
                        for i, (px, py) in enumerate(pts))
            i = ds[0][1]
            edge = math.sqrt(ds[1][0]) - math.sqrt(ds[0][0])
            lv[y][x] = shade[i] + ((x + y) % 5 == 0) * 0.4
            if edge < 0.7:
                lv[y][x] = len(pal) - 1.4
    for y in range(N):
        lv[y][0] = min(lv[y][0], face - 1.4)
        lv[y][N - 1] = face - 2
    for x in range(N):
        lv[0][x] = face + 1.6
        lv[N - 1][x] = face - 2
    return paint(lv, pal)


def glass(pal, seed, inner_alpha=70):
    """Üveg: keret, belül áttetsző, két átlós csillanás-csík."""
    im = Image.new('RGBA', (N, N), (0, 0, 0, 0))
    for y in range(N):
        for x in range(N):
            if x in (0, N - 1) or y in (0, N - 1):
                im.putpixel((x, y), pal[4 if (x == 0 or y == 0) else 1] + (255,))
            else:
                im.putpixel((x, y), pal[3] + (inner_alpha,))
    for k in range(4):
        for x0, y0 in ((3, 6), (8, 12)):
            x, y = x0 + k, y0 - k
            if 0 < x < N - 1 and 0 < y < N - 1:
                im.putpixel((x, y), pal[-1] + (200,))
    return im


def lamp(pal, glow, seed):
    """Lámpa: sötét fémkeret és rács, mögötte izzó belső fény."""
    lv_im = Image.new('RGBA', (N, N))
    for y in range(N):
        for x in range(N):
            d = math.hypot(x - 7.5, y - 7.5)
            if x in (0, N - 1) or y in (0, N - 1):
                c = pal[1]
            elif x in (1, N - 2) or y in (1, N - 2):
                c = pal[3] if (x == 1 or y == 1) else pal[0]
            elif x in (5, 10) or y in (5, 10):
                c = pal[2]
            else:
                c = glow[max(0, min(len(glow) - 1, int(round(len(glow) - 1 - d * 0.55))))]
            lv_im.putpixel((x, y), c + (255,))
    return lv_im


def obsidian(pal, seed, face=1.6):
    """Obszidián-jelleg: nagyon sötét alap, ferde üveges csillanás-szilánkok."""
    nz = Noise(seed)
    r = random.Random(seed)
    lv = [[face + (nz.fbm(x, y, (8, 4)) - 0.5) * 1.6 for x in range(N)] for y in range(N)]
    for _ in range(5):
        x, y = r.randrange(N), r.randrange(N)
        ln = r.randint(2, 4)
        for k in range(ln):
            lv[(y + k) % N][(x - k) % N] = face + 2.4 - k * 0.4
    return paint(lv, pal)


def moss(pal, seed, face=3.0):
    """Moha/szőnyeg: puha, csomós felület erős dombornyomással."""
    nz = Noise(seed)
    h = field(lambda x, y: nz.fbm(x, y, (4, 2), (0.6, 0.4)))
    e = emboss(h, 3.0)
    return paint([[face + (h[y][x] - 0.5) * 2.0 + e[y][x] * 1.5 for x in range(N)] for y in range(N)], pal)


def hay_side(pal, band, seed):
    """Szénabála oldala: függőleges szálak, két kötöző-sáv."""
    nz = Noise(seed)
    lv = [[3.0 + (nz.value(x * 3, y * 0.3, 2) - 0.5) * 2.4 for x in range(N)] for y in range(N)]
    im = paint(lv, pal)
    for y in (3, 12):
        for x in range(N):
            im.putpixel((x, y), band[2] + (255,))
            im.putpixel((x, y + 1), band[1] + (255,))
    return im


def hay_top(pal, seed):
    nz = Noise(seed)
    r = random.Random(seed)
    lv = [[3.0 + (nz.fbm(x, y, (2, 1), (0.6, 0.4)) - 0.5) * 3 for x in range(N)] for y in range(N)]
    for _ in range(14):
        x, y = r.randrange(N), r.randrange(N)
        for k in range(3):
            lv[y][(x + k) % N] = 4.6 if k == 0 else 3.8
    return paint(lv, pal)
