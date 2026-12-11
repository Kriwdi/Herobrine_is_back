"""Hangok illesztése a vanilla Minecraft hangzásához.

Mit csinál (a mért vanilla referenciák alapján: zombi, enderman, pók, wither, vex):
  * Egységes hangerő kategóriánként (RMS cél) + lágy limiter -4.5 dBFS-re (a Vorbis-kódolás tüskéi miatt), így egyik hang sem ugrik ki.
  * A "steril" szintetikus lény-hangokat (szinte tiszta szinusz, spektrális laposság < 0.03) organikussá teszi:
    burkolót követő légzés-zaj, érdes amplitúdó-remegés, enyhe torzítás (felharmonikusok), lassú hangmagasság-ingadozás.
  * A csak mélybasszus hangoknak (drone, rumble, szívverés) felharmonikust ad, hogy laptop-/fejhallgatón is hallatsszanak.
  * Az egyforma variánsokat (pl. death1 == death2) hangmagasságban és textúrában szétválasztja.
A zene (music/) érintetlen marad.

Futtatás: python3 tools/sound/vanillaize.py <eredeti sounds mappa> <cél sounds mappa>
(Az eredetik a git-történetben megvannak; a szkriptet mindig az eredetiken kell futtatni.)"""
import os, sys, subprocess, zlib
import numpy as np

SR = 44100


def load(p):
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", p, "-f", "f32le", "-ac", "1", "-ar", str(SR), "-"],
                         capture_output=True, check=True).stdout
    return np.frombuffer(raw, dtype=np.float32).astype(np.float64)


def save(p, x):
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-",
                    "-c:a", "libvorbis", "-q:a", "4", p], input=x.astype(np.float32).tobytes(), check=True)


def db(x): return 20 * np.log10(x + 1e-12)


def rms(x): return float(np.sqrt(np.mean(x ** 2)))


def flatness(x):
    x = x[::2]  # 22050 Hz, 1024-es ablak (ugyanaz a mérés, mint a referenciáknál)
    r = rms(x); fr = []
    for i in range(0, len(x) - 1024, 512):
        seg = x[i:i + 1024]
        if rms(seg) < r * 0.3: continue
        s = np.abs(np.fft.rfft(seg * np.hanning(1024))) + 1e-9
        fr.append(np.exp(np.mean(np.log(s))) / np.mean(s))
    return float(np.median(fr)) if fr else 0.0


def centroid(x):
    s = np.abs(np.fft.rfft(x)); f = np.fft.rfftfreq(len(x), 1 / SR)
    return float(np.sum(s * f) / (np.sum(s) + 1e-12))


def band(x, lo, hi):
    """FFT-s sávszűrő lágy élekkel."""
    X = np.fft.rfft(x); f = np.fft.rfftfreq(len(x), 1 / SR)
    g = 1 / (1 + (lo / np.maximum(f, 1)) ** 4) / (1 + (f / hi) ** 4)
    return np.fft.irfft(X * g, len(x))


def smooth(x, ms):
    n = max(1, int(SR * ms / 1000)); k = np.ones(n) / n
    return np.convolve(x, k, mode="same")


def envelope(x): return smooth(np.abs(x), 12)


def slow_noise(rng, n, rate):
    """Lassan változó, -1..1 körüli véletlen görbe (rate Hz)."""
    pts = max(4, int(n / SR * rate) + 3)
    v = rng.uniform(-1, 1, pts)
    return np.interp(np.arange(n), np.linspace(0, n, pts), v)


def warp(x, rng, depth, rate=3.0, ratio=1.0):
    """Hangmagasság-ingadozás (vibrato/jitter) és fix transzponálás újramintavételezéssel."""
    n = len(x)
    speed = ratio * (1 + depth * slow_noise(rng, int(n / ratio) + 2, rate))
    pos = np.cumsum(speed); pos = pos[pos < n - 1]
    return np.interp(pos, np.arange(n), x)


def saturate(x, drive):
    p = np.max(np.abs(x)) + 1e-9
    return np.tanh(drive * x / p) / np.tanh(drive) * p


def organic(x, rng, cen):
    """Szintetikus, tiszta hangból élőlény-szerű hang."""
    x = warp(x, rng, 0.012, rate=5.0)
    e = envelope(x)
    # érdesség: gyors, véletlen amplitúdó-remegés (torok-hörgés jelleg)
    rough = 1 + 0.35 * band(rng.standard_normal(len(x)), 25, 70) / 0.15
    x = x * np.clip(rough, 0.2, 1.8)
    x = 0.55 * x + 0.45 * saturate(x, 3.0)
    # légzés: a hang spektrumához illő sávú zaj a burkoló szerint
    lo, hi = max(200, cen * 0.6), min(4000, max(1200, cen * 2.5))
    breath = band(rng.standard_normal(len(x)), lo, hi)
    breath *= e / (rms(breath) + 1e-9) * 0.18
    return x + breath


def sub_lift(x, rng):
    """Csak mélybasszus (<150 Hz) hang: felharmonikusok + halk, mély zörej."""
    e = envelope(x)
    h = saturate(x, 4.0)
    rumble = band(rng.standard_normal(len(x)), 60, 420)
    rumble *= e / (rms(rumble) + 1e-9) * 0.22
    return 0.5 * x + 0.5 * h + rumble


def limit(x, ceil_db=-4.5):
    c = 10 ** (ceil_db / 20)
    # lágy könyök: a küszöb 70%-a felett tanh-kompresszió
    k = 0.7 * c
    y = x.copy(); m = np.abs(x) > k
    y[m] = np.sign(x[m]) * (k + (c - k) * np.tanh((np.abs(x[m]) - k) / (c - k)))
    return y


def fade(x, ms=6):
    n = min(len(x) // 4, int(SR * ms / 1000))
    if n > 0:
        x[:n] *= np.linspace(0, 1, n); x[-n:] *= np.linspace(1, 0, n)
    return x


def target_rms(rel):
    name = os.path.basename(rel)
    if rel.startswith("boss/"):
        return -16.0 if "theme" in name else -14.0
    if rel.startswith("herobrine/"):
        return -16.0 if "attack" in name else -18.0
    if rel.startswith(("mob/", "dark/")):
        return -23.0 if "ambient" in name else -20.0
    if rel.startswith("ambient/darkness/"):
        return -23.0
    if "whisper" in name or "static" in name: return -25.0
    if "reverse_step" in name: return -23.0
    return -23.0


# Szándékosan tiszta, zenei hangok: csak hangerő-illesztést kapnak.
KEEP_TONAL = ("chime", "glass", "drip", "knock", "owl", "altar/")


def process(rel, x, seen):
    rng = np.random.default_rng(zlib.crc32(rel.encode()))
    fl, ce = flatness(x), centroid(x)
    creature = rel.startswith(("mob/", "dark/", "boss/", "herobrine/", "entity/")) or any(
        k in rel for k in ("children", "scream", "groan", "breath"))
    tags = []
    h = hash(np.round(x[::97], 3).tobytes())
    if h in seen:  # egyforma variáns: transzponálás + más textúra
        x = warp(x, rng, 0.0, ratio=0.93); tags.append("variant")
    seen.add(h)
    if not any(k in rel for k in KEEP_TONAL):
        if ce < 150:
            x = sub_lift(x, rng); tags.append("sub")
        if creature and fl < 0.03:
            x = organic(x, rng, ce); tags.append("organic")
    g = 10 ** ((target_rms(rel) - db(rms(x))) / 20)
    x = limit(x * g)
    # a limiter után az RMS kicsit eshet: egy korrekciós kör
    g2 = 10 ** ((target_rms(rel) - db(rms(x))) / 20)
    x = limit(x * min(g2, 1.6))
    return fade(x), tags, fl, ce


def main(src, dst):
    seen = set()
    for root, _, files in sorted(os.walk(src)):
        for f in sorted(files):
            if not f.endswith(".ogg"): continue
            p = os.path.join(root, f); rel = os.path.relpath(p, src)
            if rel.startswith("music/"): continue
            x = load(p)
            y, tags, fl, ce = process(rel, x, seen)
            out = os.path.join(dst, rel); os.makedirs(os.path.dirname(out), exist_ok=True)
            save(out, y)
            print(f"{rel:45s} {db(rms(x)):6.1f} -> {db(rms(y)):6.1f} dB  flat {fl:.3f}  {' '.join(tags)}")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
