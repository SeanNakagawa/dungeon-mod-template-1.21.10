"""Makes the Assassin's and the Vanguard's sounds from noise and sine waves, so nothing is borrowed. Needs numpy and soundfile.
Run from the project folder: python3 tools/make_sounds.py"""
import json
import os
import numpy as np
import soundfile

RATE = 44100
OUT = "src/main/resources/assets/dungeon-mod/sounds"
rng = np.random.default_rng(7)


def time(seconds):
    return np.arange(int(RATE * seconds)) / RATE


def noise(seconds, low, high):
    """Noise with only these frequencies in it."""
    n = int(RATE * seconds)
    spectrum = np.fft.rfft(rng.standard_normal(n))
    f = np.fft.rfftfreq(n, 1 / RATE)
    keep = 1 / (1 + (low / np.maximum(f, 1)) ** 4) / (1 + (f / high) ** 4)
    out = np.fft.irfft(spectrum * keep, n)
    return out / np.abs(out).max()


def sweep(seconds, start, end, curve=1.0):
    t = time(seconds)
    f = start + (end - start) * (t / seconds) ** curve
    return np.sin(2 * np.pi * np.cumsum(f) / RATE)


def fall(seconds, speed, attack=0.0008):
    t = time(seconds)
    return np.minimum(1, t / attack) * np.exp(-t * speed)


def bell(seconds, peak=0.5, power=2.0):
    """Up and down again, the loudest at peak."""
    t = time(seconds) / seconds
    up = np.where(t < peak, t / peak, (1 - t) / (1 - peak))
    return np.sin(np.clip(up, 0, 1) * np.pi / 2) ** power


def moving(seconds, starts, ends, peak):
    """Wind whose color changes on the way: a few bands of noise that fade into each other."""
    t = time(seconds) / seconds
    out = np.zeros(len(t))
    bands = 7
    for i in range(bands):
        at = i / (bands - 1)
        low, high = starts[0] + (ends[0] - starts[0]) * at, starts[1] + (ends[1] - starts[1]) * at
        out += noise(seconds, low, high) * np.exp(-((t - at) * bands / 1.3) ** 2)
    return out * bell(seconds, peak)


def join(length, *parts):
    """Each part is when it starts, how loud, and the sound."""
    out = np.zeros(int(RATE * length))
    for at, loud, sound in parts:
        i = int(at * RATE)
        end = min(len(out), i + len(sound))
        out[i:end] += loud * sound[:end - i]
    return out


def save(name, sound, loud=0.85):
    sound = np.tanh(sound * 1.4)
    sound = sound / np.abs(sound).max() * loud
    edge = int(0.004 * RATE)
    sound[-edge:] *= np.linspace(1, 0, edge)
    soundfile.write(f"{OUT}/{name}.ogg", sound, RATE, format="OGG", subtype="VORBIS")


os.makedirs(OUT, exist_ok=True)
for i in range(3):
    k = 1 + (i - 1) * 0.07
    # A small sonic boom: a dull click, a deep push of air under it, and a low tail.
    save(f"crack{i + 1}", join(0.6, (0, 0.95, noise(0.05, 1000 * k, 5800) * fall(0.05, 95)), (0.004, 0.65, noise(0.14, 320 * k, 2000) * fall(0.14, 36)),
                               (0.002, 1.15, sweep(0.32, 125 * k, 40) * fall(0.32, 14)), (0.015, 0.45, noise(0.56, 80, 480) * fall(0.56, 9, 0.02))))
    # At full Velocity: deeper still, longer, and a second one right behind it like the real ones have.
    save(f"crack_full{i + 1}", join(1.1, (0, 0.8, noise(0.06, 650 * k, 4600) * fall(0.06, 70)), (0.03, 0.65, noise(0.08, 480 * k, 3400) * fall(0.08, 60)),
                                    (0.002, 1.35, sweep(0.6, 98 * k, 30) * fall(0.6, 7)), (0.032, 0.5, sweep(0.5, 150 * k, 45) * fall(0.5, 10)),
                                    (0.01, 0.55, noise(0.4, 110, 950) * fall(0.4, 13)), (0.05, 0.45, noise(1.0, 55, 340) * fall(1.0, 5, 0.03))), 0.95)
    save(f"snap{i + 1}", join(0.2, (0, 0.8, noise(0.035, 1500 * k, 6000) * fall(0.035, 140)), (0.002, 0.4, noise(0.13, 380, 1600) * fall(0.13, 40)), (0.001, 0.5, sweep(0.18, 150 * k, 60) * fall(0.18, 24))), 0.65)
    save(f"slash{i + 1}", join(0.2, (0, 0.8, moving(0.17, (2200 * k, 6000), (4200 * k, 10000), 0.25)), (0.03, 0.22, sweep(0.12, 5200 * k, 3800) * fall(0.12, 38))), 0.6)
for i in range(2):
    save(f"whoosh{i + 1}", moving(0.5 + i * 0.08, (500, 2400), (160, 700), 0.22), 0.7)
save("wind", noise(1.3, 180, 700) * bell(1.3, 0.5, 2), 0.7)
t = time(3.7)
roar = (noise(3.7, 90, 420) + 0.6 * noise(3.7, 500, 1700) * (0.6 + 0.4 * np.sin(2 * np.pi * 6.5 * t))) * (0.75 + 0.25 * np.sin(2 * np.pi * 3.2 * t))
save("roar", roar * np.minimum(1, t / 0.5) * np.minimum(1, (3.7 - t) / 0.7))
save("full_speed", join(0.7, (0, 0.8, sweep(0.3, 95, 48) * fall(0.3, 12)), (0.03, 0.3, sweep(0.6, 620, 940, 0.5) * bell(0.6, 0.25)), (0.03, 0.18, sweep(0.6, 930, 1410, 0.5) * bell(0.6, 0.25)), (0, 0.35, moving(0.6, (300, 900), (1500, 5000), 0.4))), 0.7)
save("boom", join(1.4, (0, 0.4, noise(0.05, 550, 3200) * fall(0.05, 80)), (0, 1.35, sweep(1.2, 80, 28) * fall(1.2, 4)), (0, 0.3, sweep(0.7, 94, 34) * fall(0.7, 6)), (0.01, 0.6, noise(1.3, 40, 170) * fall(1.3, 4.5)), (0.03, 0.15, noise(0.9, 180, 650) * fall(0.9, 7, 0.02))), 0.95)
t = time(1.3)
save("hum", (sweep(1.3, 70, 210, 1.6) + 0.5 * sweep(1.3, 141, 424, 1.6) + 0.5 * noise(1.3, 200, 1400) * (t / 1.3)) * (0.25 + 0.75 * t / 1.3) * np.minimum(1, t / 0.1) * (0.8 + 0.2 * np.sin(2 * np.pi * 23 * t)), 0.75)
save("inhale", moving(0.55, (250, 900), (1400, 5200), 0.85), 0.7)
save("clap", join(0.85, (0, 1, noise(0.05, 700, 5000) * fall(0.05, 70)), (0.014, 0.75, noise(0.07, 520, 3500) * fall(0.07, 70)), (0, 1.2, sweep(0.55, 105, 34) * fall(0.55, 8.5)), (0.02, 0.4, noise(0.8, 100, 650) * fall(0.8, 7.5))), 0.93)
save("strike", join(1.4, (0, 1, noise(0.05, 2000, 9000) * fall(0.05, 90)), (0, 1, sweep(0.6, 110, 32) * fall(0.6, 8)), (0.005, 0.4, sweep(1.2, 2350, 2300) * fall(1.2, 5)), (0.005, 0.25, sweep(1.2, 3920, 3870) * fall(1.2, 7)), (0.02, 0.4, noise(1.2, 300, 2400) * fall(1.2, 5, 0.02))), 0.95)
# Hundreds of small cuts, closer and closer together.
parts = []
at = 0.0
while at < 2.9:
    parts.append((at, 0.2 + 0.5 * at / 3, noise(0.07, 2500 + rng.random() * 2500, 10000) * fall(0.07, 60)))
    at += 0.075 - 0.05 * at / 3
parts.append((0, 0.3, noise(3, 250, 1400) * (time(3) / 3)))
save("storm", join(3.0, *parts), 0.75)

# The Vanguard: weight, stone, and energy that builds up and is let go.
for i in range(2):
    k = 1 + (i - 0.5) * 0.1
    save(f"thud{i + 1}", join(0.75, (0, 0.55, noise(0.05, 300 * k, 2600) * fall(0.05, 80)), (0, 1.3, sweep(0.6, 105 * k, 34) * fall(0.6, 9)), (0.004, 0.7, noise(0.6, 50, 300) * fall(0.6, 9)),
                              (0.03, 0.22, noise(0.6, 500, 2200) * fall(0.6, 9, 0.03))), 0.95)
parts = [(0, 0.8, sweep(0.5, 80, 38) * fall(0.5, 9)), (0, 0.5, noise(1.2, 150, 900) * fall(1.2, 5, 0.01))]
for i in range(26): # chunks, fewer and fewer
    parts.append((0.9 * rng.random() ** 2, 0.7 * (1 - i / 34), noise(0.06, 500 + rng.random() * 900, 3500 + rng.random() * 2500) * fall(0.06, 70)))
save("stone", join(1.3, *parts), 0.9)
t = time(0.9)
save("charge", (sweep(0.9, 88, 132) + 0.6 * sweep(0.9, 176, 266) + 0.25 * sweep(0.9, 353, 530) + 0.35 * noise(0.9, 300, 1800) * (t / 0.9)) * bell(0.9, 0.6) * (0.8 + 0.2 * np.sin(2 * np.pi * 17 * t)), 0.7)
save("release", join(1.0, (0, 0.8, noise(0.06, 700, 5000) * fall(0.06, 60)), (0, 1.1, sweep(0.7, 210, 42, 0.5) * fall(0.7, 6)), (0.01, 0.4, sweep(0.6, 640, 150, 0.6) * fall(0.6, 9)), (0.01, 0.6, moving(0.9, (900, 4200), (150, 700), 0.15))), 0.95)
for i in range(2):
    k = 1 + (i - 0.5) * 0.12
    save(f"brace{i + 1}", join(0.5, (0, 0.8, noise(0.04, 700 * k, 5000) * fall(0.04, 100)), (0, 0.9, sweep(0.3, 170 * k, 70) * fall(0.3, 15)), (0.004, 0.35, sweep(0.45, 410 * k, 520 * k) * fall(0.45, 11)), (0.004, 0.2, sweep(0.45, 815 * k, 1010 * k) * fall(0.45, 13))), 0.85)
save("ring", join(1.1, (0, 0.5, noise(0.02, 2500, 9000) * fall(0.02, 160)), (0, 0.7, sweep(1.1, 1568, 1568) * fall(1.1, 5)), (0, 0.4, sweep(1.1, 3140, 3140) * fall(1.1, 7)), (0, 0.22, sweep(1.1, 4720, 4720) * fall(1.1, 10)), (0, 0.15, sweep(1.1, 1574, 1574) * fall(1.1, 4))), 0.7)

names = {"crack": 3, "crack_full": 3, "snap": 3, "slash": 3, "whoosh": 2, "wind": 0, "roar": 0, "full_speed": 0, "boom": 0, "hum": 0, "inhale": 0, "clap": 0, "strike": 0, "storm": 0,
         "thud": 2, "stone": 0, "charge": 0, "release": 0, "brace": 2, "ring": 0}
said = {"crack": "Air cracks", "crack_full": "Air breaks", "snap": "Air snaps", "slash": "Blade cuts", "whoosh": "Someone rushes by", "roar": "Storm roars", "boom": "Air slams", "hum": "Air trembles",
        "inhale": "Air is pulled in", "clap": "Air claps", "strike": "Final strike", "storm": "Storm of cuts", "full_speed": "Full Velocity",
        "thud": "Heavy blow", "stone": "Stone breaks", "charge": "Energy builds up", "release": "Energy is let go", "brace": "Arms take a hit", "ring": "Blow is turned away"}
sounds = {}
for name, many in names.items():
    sounds[name] = {"sounds": [f"dungeon-mod:{name}{i + 1}" for i in range(many)] if many else [f"dungeon-mod:{name}"]}
    if name in said:
        sounds[name]["subtitle"] = f"subtitles.dungeon-mod.{name}"
json.dump(sounds, open(f"{OUT}/../sounds.json", "w"), indent=2)
path = f"{OUT}/../lang/en_us.json"
lang = json.load(open(path))
lang.update({f"subtitles.dungeon-mod.{name}": text for name, text in said.items()})
json.dump(lang, open(path, "w"), indent=2, ensure_ascii=False)
open(path, "a").write("\n")
