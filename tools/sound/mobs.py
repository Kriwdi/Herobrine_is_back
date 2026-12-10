"""Saját mob-hangok (mob/<név>/ambient|hurt|death 1-2): tisztán szintetizált hangok, nem vanilla hangból készülnek.
Futtatás: python3 tools/sound/mobs.py"""
import numpy as np, subprocess, wave, os, tempfile
SR = 44100
ROOT = os.path.join(os.path.dirname(__file__), "../../src/main/resources/assets/herobrine/sounds/mob/")
rng = np.random.default_rng(73)

def t_(d): return np.arange(int(SR * d)) / SR

def lowpass(x, a):
    y = np.empty_like(x); acc = 0.0
    for i, v in enumerate(x):
        acc += a * (v - acc); y[i] = acc
    return y

def reson(x, f, r=0.995):
    """Kétpólusú rezonátor (formáns / fémes mód)."""
    w = 2 * np.pi * f / SR; a1 = -2 * r * np.cos(w); a2 = r * r
    y = np.zeros_like(x); y1 = y2 = 0.0
    for i, v in enumerate(x):
        y0 = v - a1 * y1 - a2 * y2; y[i] = y0; y2, y1 = y1, y0
    return y

def env(n, a=0.01, r=0.3):
    e = np.ones(n); na = max(1, int(SR * a)); nr = max(1, int(SR * r))
    e[:na] = np.linspace(0, 1, na); e[-nr:] *= np.linspace(1, 0, nr) ** 1.5
    return e

def norm(x, g=0.85):
    return x / (np.max(np.abs(x)) + 1e-9) * g

def saw(f, t):
    ph = np.cumsum(f / SR) if np.ndim(f) else f * t
    return 2 * (ph % 1.0) - 1

def vowel(src, formants):
    return sum(reson(src, f, 0.993) * g for f, g in formants)

# ---------------- mobok ----------------

def crawler(kind, v):
    if kind == "ambient":  # nedves kattogás + mély torokhang
        n = int(SR * 1.4); x = np.zeros(n)
        for c in rng.integers(0, n - 2000, 7 + v * 3):
            x[c:c + 400] += rng.standard_normal(400) * np.exp(-np.arange(400) / 60)
        x = reson(x, 1800 + 300 * v, 0.98) * 0.4 + lowpass(rng.standard_normal(n), 0.01) * np.sin(2 * np.pi * 6 * t_(1.4)) * 2
        return norm(x * env(n, 0.05, 0.4), 0.6)
    if kind == "hurt":  # rövid, lecsúszó vijjogás
        t = t_(0.35); f = 900 - 1200 * t + 120 * v
        x = vowel(saw(f, t) + 0.3 * rng.standard_normal(len(t)), [(700, 1), (1200, .6)])
        return norm(x * env(len(t), 0.005, 0.2))
    t = t_(1.3); f = 500 * np.exp(-2.2 * t) + 60  # halál: lelassuló hörgés
    x = vowel(saw(f, t), [(600, 1), (1000, .5)]) * (0.6 + 0.4 * np.sign(np.sin(2 * np.pi * (18 - 10 * t) * t)))
    return norm(x * env(len(t), 0.01, 0.6))

def stalker(kind, v):
    if kind == "ambient":  # szinte hallhatatlan statikus búgás, lüktetve
        t = t_(2.0); n = len(t)
        x = lowpass(rng.standard_normal(n), 0.05) * (0.5 + 0.5 * np.sin(2 * np.pi * 0.7 * t)) + 0.3 * np.sin(2 * np.pi * (49 + v) * t)
        return norm(x * env(n, 0.5, 0.8), 0.45)
    if kind == "hurt":  # digitális recsegés
        t = t_(0.3); n = len(t); x = rng.standard_normal(n)
        hold = np.repeat(x[::40], 40)[:n]
        return norm(np.round(hold * 3) / 3 * env(n, 0.002, 0.1) + 0.3 * np.sin(2 * np.pi * (2400 - 600 * v) * t))
    t = t_(1.6); n = len(t)  # halál: visszafelé szívó suhogás, hirtelen vége
    x = lowpass(rng.standard_normal(n), 0.15) * np.power(np.linspace(0, 1, n), 3)
    x[-int(SR * 0.05):] *= np.linspace(1, 0, int(SR * 0.05))
    return norm(x)

def knight(kind, v):
    def metal(n, base, decay):
        e = np.zeros(n); e[0] = 1
        exc = lowpass(rng.standard_normal(n), 0.6) * np.exp(-np.arange(n) / 120) + e
        return sum(reson(exc, base * m, 1 - decay / m) * g for m, g in [(1, 1), (2.76, .6), (5.4, .35), (8.9, .2)])
    if kind == "ambient":  # páncél nyikorgása, lélegzés a sisak alatt
        n = int(SR * 1.2); t = t_(1.2)
        creak = reson(np.sign(np.sin(2 * np.pi * (14 + 6 * v) * t)) * lowpass(rng.standard_normal(n), 0.2), 420, 0.99)
        breath = lowpass(rng.standard_normal(n), 0.08) * np.sin(np.pi * t / 1.2) ** 2
        return norm(creak * 0.5 + breath, 0.6)
    if kind == "hurt":
        n = int(SR * 0.6); return norm(metal(n, 520 + 140 * v, 0.0009) * env(n, 0.001, 0.5))
    n = int(SR * 2.0); x = metal(n, 300, 0.0006)
    thud = lowpass(rng.standard_normal(n), 0.01) * np.exp(-np.arange(n) / 9000)
    x[int(SR * 0.45):] += metal(n - int(SR * 0.45), 410 + 50 * v, 0.0008) * 0.8
    return norm((x + thud * 4) * env(n, 0.001, 1.0))

def executioner(kind, v):
    if kind == "ambient":  # mély, durva morgás
        t = t_(1.6); f = 52 + 6 * v + 4 * np.sin(2 * np.pi * 1.3 * t)
        src = saw(f, t) * (0.7 + 0.3 * lowpass(rng.standard_normal(len(t)), 0.002) * 20)
        return norm(vowel(src, [(240, 1), (520, .7), (900, .3)]) * env(len(t), 0.2, 0.5))
    if kind == "hurt":
        t = t_(0.45); f = 110 - 40 * t
        return norm(vowel(saw(f, t) + 0.2 * rng.standard_normal(len(t)), [(300, 1), (700, .6)]) * env(len(t), 0.01, 0.25))
    t = t_(2.4); f = 140 * np.exp(-0.9 * t) + 30
    return norm(vowel(saw(f, t) + 0.15 * rng.standard_normal(len(t)), [(280, 1), (640, .8), (1100, .3)]) * env(len(t), 0.05, 1.2))

def haunted_miner(kind, v):
    if kind == "ambient":  # távoli csákány-koccanás + köhögés
        n = int(SR * 1.5); x = np.zeros(n)
        for k in range(2 + v):
            s = int(SR * (0.1 + 0.35 * k)); imp = np.zeros(n - s); imp[0] = 1
            x[s:] += reson(imp, 2100 + 200 * k, 0.9993) * 0.3
        c = int(SR * 0.95); cough = lowpass(rng.standard_normal(int(SR * 0.25)), 0.3) * np.exp(-np.arange(int(SR * 0.25)) / 2500)
        x[c:c + len(cough)] += vowel(cough, [(500, 1), (1500, .4)]) * 0.15
        return norm(x, 0.55)
    if kind == "hurt":
        t = t_(0.3); return norm(vowel(saw(180 - 60 * t + 20 * v, t) + 0.4 * rng.standard_normal(len(t)), [(550, 1), (1700, .4)]) * env(len(t), 0.005, 0.2))
    t = t_(1.5); x = vowel(saw(160 * np.exp(-1.3 * t) + 50, t), [(500, 1), (1400, .4)])
    rocks = np.zeros(len(t))
    for c in rng.integers(int(SR * 0.5), len(t) - 3000, 9):
        rocks[c:c + 2500] += rng.standard_normal(2500) * np.exp(-np.arange(2500) / 300)
    return norm((x + lowpass(rocks, 0.3)) * env(len(t), 0.01, 0.6))

def lost_soul(kind, v):
    if kind == "ambient":  # szomorú, levegős zümmögés
        t = t_(2.2); base = 330 * (1.0 if v == 1 else 0.89)
        x = sum(np.sin(2 * np.pi * base * r * t + 0.4 * np.sin(2 * np.pi * 5 * t)) * g for r, g in [(1, 1), (1.2, .5), (1.5, .35)])
        x += lowpass(rng.standard_normal(len(t)), 0.3) * 0.25
        return norm(x * np.sin(np.pi * t / 2.2) ** 2, 0.5)
    if kind == "hurt":
        t = t_(0.5); x = np.sin(2 * np.pi * 880 * t) + np.sin(2 * np.pi * 932 * t)
        return norm(x * np.exp(-t * 7))
    t = t_(2.0); f = 520 * np.exp(-0.6 * t)
    x = np.sin(2 * np.pi * np.cumsum(f) / SR) * 0.6 + lowpass(rng.standard_normal(len(t)), 0.2) * 0.5
    return norm(x * env(len(t), 0.05, 1.6), 0.7)

def bone_collector(kind, v):
    def clicks(n, count, spread):
        x = np.zeros(n)
        for c in np.sort(rng.integers(0, max(1, int(n * spread)), count)):
            if c + 600 < n:
                x[c:c + 600] += reson(np.r_[1.0, np.zeros(599)], 1400 + rng.random() * 1600, 0.997) * (0.5 + rng.random())
        return x
    if kind == "ambient":
        n = int(SR * 1.1); return norm(clicks(n, 10 + 4 * v, 0.9) * env(n, 0.01, 0.2), 0.6)
    if kind == "hurt":
        n = int(SR * 0.35); crack = rng.standard_normal(n) * np.exp(-np.arange(n) / 800)
        return norm(reson(crack, 1900 + 300 * v, 0.99) + clicks(n, 4, 0.5))
    n = int(SR * 1.6); x = clicks(n, 40, 0.85)
    return norm(x * np.linspace(1, 0.3, n) + lowpass(rng.standard_normal(n), 0.02) * np.exp(-np.arange(n) / 6000) * 3)

def cultist(kind, v):
    if kind == "ambient":  # mormolt kántálás két hangon
        t = t_(2.2); f = np.where((t * 1.8).astype(int) % 2 == 0, 110, 98 + 6 * v)
        src = saw(f, t) * (0.6 + 0.4 * np.sin(2 * np.pi * 3.6 * t) ** 2)
        vow = [(400, 1), (800, .5)] if v == 1 else [(300, 1), (870, .6)]
        return norm(vowel(src, vow) * env(len(t), 0.3, 0.5), 0.55)
    if kind == "hurt":
        t = t_(0.35); return norm(vowel(saw(210 - 80 * t + 15 * v, t), [(650, 1), (1100, .5)]) * env(len(t), 0.005, 0.2))
    t = t_(1.8); x = vowel(saw(170 * np.exp(-0.7 * t) + 40, t), [(700, 1), (1150, .6)])
    return norm(x * env(len(t), 0.01, 1.1))

MOBS = dict(crawler=crawler, stalker=stalker, knight=knight, executioner=executioner,
            haunted_miner=haunted_miner, lost_soul=lost_soul, bone_collector=bone_collector, cultist=cultist)

def write(path, x):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as f:
        tmp = f.name
    with wave.open(tmp, "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((np.clip(x, -1, 1) * 32767).astype(np.int16).tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", tmp, "-c:a", "libvorbis", "-q:a", "3", path], check=True)
    os.remove(tmp)

for mob, fn in MOBS.items():
    for kind in ("ambient", "hurt", "death"):
        for v in (1, 2):
            write(f"{ROOT}{mob}/{kind}{v}.ogg", fn(kind, v))
print("ok")
