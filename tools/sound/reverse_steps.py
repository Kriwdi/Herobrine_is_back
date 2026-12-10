"""Visszafelé játszott léptek (ambient.reverse_step1-4): lassan felerősödő, hirtelen elvágott ropogás.
Saját szintézis (zaj + szűrés), nem vanilla hangból készül. Futtatás: python3 tools/sound/reverse_steps.py"""
import numpy as np, subprocess, wave, os, tempfile
SR = 44100
OUT = os.path.join(os.path.dirname(__file__), "../../src/main/resources/assets/herobrine/sounds/ambient/")
rng = np.random.default_rng(31)

def lowpass(x, a):
    y = np.zeros_like(x); acc = 0.0
    for i, v in enumerate(x):
        acc += a * (v - acc); y[i] = acc
    return y

def step(kind):
    n = int(SR * (0.22 + 0.05 * rng.random()))
    noise = rng.standard_normal(n)
    if kind == "grass":
        body = lowpass(noise, 0.25) + 0.25 * lowpass(noise, 0.7)
    elif kind == "stone":
        body = noise - lowpass(noise, 0.15)
        body = lowpass(body, 0.5)
    elif kind == "gravel":
        crackle = (rng.random(n) < 0.02) * rng.standard_normal(n) * 3
        body = lowpass(noise * 0.6 + crackle, 0.45)
    else:  # wood
        t = np.arange(n) / SR
        body = lowpass(noise, 0.3) * 0.6 + 0.5 * np.sin(2 * np.pi * 140 * t) * lowpass(np.abs(noise), 0.02)
    # visszafelé: exponenciálisan erősödik, a végén éles, rövid "ütés", aztán csend
    t = np.linspace(0, 1, n)
    env = np.power(t, 3.2)
    hit = int(n * 0.94)
    env[hit:] = np.linspace(1.0, 0.0, n - hit) ** 0.4
    x = body * env
    x = x / (np.max(np.abs(x)) + 1e-9) * 0.85
    pad = np.zeros(int(SR * 0.05))
    return np.concatenate([pad, x, pad])

def write(name, x):
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as f:
        path = f.name
    with wave.open(path, "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((np.clip(x, -1, 1) * 32767).astype(np.int16).tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", path, "-c:a", "libvorbis", "-q:a", "4", OUT + name], check=True)
    os.remove(path)

for i, kind in enumerate(["grass", "stone", "gravel", "wood"], 1):
    write(f"reverse_step{i}.ogg", step(kind))
print("ok")
