#!/usr/bin/env python3
"""Makes the Eleventh's voice: small sung syllables built from harmonics shaped by a moving mouth, and the relic's
knocks and cracks. Writes Ogg files and sounds.json into assets/darktorch_companion. Needs numpy and ffmpeg."""
import json, pathlib, subprocess
import numpy as np

RATE = 44100
OUT = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/darktorch_companion"
rng = np.random.default_rng(11)
# Mouth shapes: the two loudest bands, for a very small throat.
MOUTH = {"oo": (480, 1100), "ah": (1150, 2000), "eh": (850, 2700), "ee": (520, 3600), "mm": (380, 900), "oh": (700, 1400)}


def syllable(f0, f1, secs, a, b, bend=0.0, wobble=0.015, rough=0.0, breath=0.05, loud=1.0, attack=0.018):
    """One sung note sliding f0 to f1 Hz while the mouth goes from a to b."""
    n = int(secs * RATE)
    t = np.linspace(0, 1, n)
    pitch = f0 * (f1 / f0) ** t * (1 + bend * np.sin(np.pi * t))
    pitch *= 1 + wobble * np.sin(2 * np.pi * 7.5 * t * secs + rng.uniform(0, 6)) * np.minimum(1, t * 3)
    if rough:
        pitch *= 1 + rough * np.sin(2 * np.pi * 43 * t * secs)
    phase = 2 * np.pi * np.cumsum(pitch) / RATE
    la, lb = (np.array(MOUTH[m]) for m in (a, b))
    glide = np.clip(t * 1.6 - 0.2, 0, 1)
    out = np.zeros(n)
    for k in range(1, 16):
        f = k * pitch
        gain = 0.25 / k
        for band, width, weight in ((0, 260, 1.0), (1, 420, 0.55)):
            centre = la[band] + (lb[band] - la[band]) * glide
            gain = gain + weight / k ** 0.5 * np.exp(-((f - centre) / width) ** 2)
        out += np.sin(k * phase) * gain * (f < 14000)
    noise = np.diff(rng.normal(size=n + 1))
    out = out / np.abs(out).max() + breath * noise * np.exp(-t * 6)
    env = np.minimum(1, t * secs / attack) * np.minimum(1, (1 - t) * secs / 0.05) ** 1.2
    return out * env * loud


def rest(secs):
    return np.zeros(int(secs * RATE))


def bell(freq, secs, loud=0.3, parts=((1, 1), (2.76, .5), (5.4, .25), (8.9, .1))):
    t = np.arange(int(secs * RATE)) / RATE
    return loud * sum(a * np.sin(2 * np.pi * freq * m * t) * np.exp(-t * (3.5 + 2 * m) / secs) for m, a in parts)


def tap(freq, secs=0.12, loud=1.0, grit=0.3):
    """A knuckle on fired clay."""
    t = np.arange(int(secs * RATE)) / RATE
    body = sum(a * np.sin(2 * np.pi * freq * m * t) * np.exp(-t * d) for m, a, d in ((1, 1, 45), (1.58, .6, 60), (2.9, .4, 90), (4.7, .2, 130)))
    return loud * (body + grit * rng.normal(size=t.size) * np.exp(-t * 260))


def grit(secs, grains, loud=0.6):
    out = np.zeros(int(secs * RATE))
    for _ in range(grains):
        g = tap(rng.uniform(900, 3800), 0.04, rng.uniform(0.1, loud), 1.0)
        at = int((rng.random() ** 1.7) * (out.size - g.size))
        out[at:at + g.size] += g
    return out


def whirl(secs, turns):
    """Something light going round and round your head and up: air that swells each time it passes, and a rising chime."""
    n = int(secs * RATE)
    t = np.linspace(0, 1, n)
    out = np.zeros(n)
    noise = np.fft.rfft(rng.normal(size=n))
    f = np.fft.rfftfreq(n, 1 / RATE)
    turn = turns * t ** 0.7
    for band in range(9):
        centre = 260 * 1.55 ** band
        layer = np.fft.irfft(noise * np.exp(-(np.log(np.maximum(f, 1) / centre) / 0.24) ** 2), n)
        near = np.exp(-((band - (1.5 + 5 * t + 1.3 * np.cos(2 * np.pi * turn))) / 1.3) ** 2)
        out += layer / np.abs(layer).max() * near
    out *= (0.45 + 0.55 * np.cos(np.pi * turn) ** 2) * np.minimum(1, t * 9) * np.minimum(1, (1 - t) * 6)
    chime = [(secs * (0.25 + 0.11 * i), bell(587 * 2 ** (k / 12), 0.7, 0.05 + 0.02 * i)) for i, k in enumerate((0, 3, 7, 10, 12, 15))]
    return mix((0, out), *chime)


def mix(*layers):
    n = max(at + s.size for at, s in ((int(a * RATE), s) for a, s in layers))
    out = np.zeros(n)
    for a, s in layers:
        i = int(a * RATE)
        out[i:i + s.size] += s
    return out


def seq(*parts):
    return np.concatenate(parts)


s = syllable
VOICES = {
    "hello": [lambda: seq(s(520, 700, .13, "oo", "ah"), rest(.03), s(700, 1020, .24, "ah", "ee", .06)),
              lambda: seq(s(600, 820, .12, "mm", "ah"), rest(.02), s(820, 780, .10, "ah", "oh"), s(780, 1080, .2, "oh", "ee"))],
    "curious": [lambda: s(560, 900, .3, "oo", "eh", -.08), lambda: seq(s(620, 600, .1, "mm", "oo"), s(600, 980, .24, "oo", "ee", -.05)),
                lambda: s(500, 860, .36, "mm", "ah", -.1)],
    "yes": [lambda: seq(s(760, 900, .09, "eh", "ah"), rest(.03), s(900, 1080, .13, "ah", "ee")), lambda: s(720, 1000, .18, "mm", "ee", .04)],
    "no": [lambda: seq(s(620, 560, .13, "mm", "eh"), rest(.05), s(540, 400, .24, "eh", "oh")), lambda: s(640, 380, .34, "eh", "oh", .05, rough=.02)],
    "happy": [lambda: seq(s(700, 1000, .11, "ah", "ee"), rest(.02), s(840, 1180, .12, "ah", "ee"), rest(.02), s(1000, 1320, .22, "ah", "ee", .05)),
              lambda: seq(s(780, 1200, .2, "oo", "ee", .08), rest(.02), s(1180, 1050, .18, "ee", "ah"))],
    "giggle": [lambda: seq(*(q for i in range(5) for q in (s(960 - 45 * i, 880 - 45 * i, .065, "eh", "ee", breath=.12), rest(.035)))),
               lambda: seq(*(q for i in range(4) for q in (s(880 + 50 * i, 830 + 50 * i, .07, "ah", "ee", breath=.14), rest(.03))))],
    "scared": [lambda: s(980, 860, .38, "ee", "oo", .05, wobble=.07, loud=.8), lambda: seq(s(1050, 1000, .09, "ee", "eh", wobble=.05), rest(.04), s(940, 780, .28, "ee", "oo", wobble=.08))],
    "sad": [lambda: s(620, 390, .62, "ah", "oo", .06, wobble=.03), lambda: seq(s(560, 520, .2, "mm", "oo"), rest(.06), s(520, 350, .42, "oh", "oo", wobble=.035))],
    "cross": [lambda: s(420, 330, .3, "mm", "eh", .1, rough=.06, breath=.1), lambda: seq(s(440, 470, .1, "mm", "eh", rough=.06), rest(.03), s(430, 300, .22, "eh", "oh", rough=.07))],
    "effort": [lambda: s(480, 620, .16, "mm", "eh", rough=.03), lambda: s(520, 460, .14, "mm", "oh", .1, rough=.03), lambda: s(560, 700, .13, "mm", "ah")],
    "aha": [lambda: mix((0, seq(s(560, 640, .12, "oo", "ah"), rest(.05), s(720, 1240, .34, "ah", "ee", .08))), (.2, bell(1864, .8, .22)), (.28, bell(2349, .8, .2)))],
    "sleepy": [lambda: s(520, 330, .8, "ah", "oo", .16, wobble=.01, breath=.12, attack=.12), lambda: s(480, 340, .6, "oh", "mm", .1, breath=.12, attack=.1)],
    "hurt": [lambda: s(1150, 700, .2, "ee", "ah", .05, breath=.15), lambda: s(1050, 620, .17, "eh", "oh", breath=.15)],
    "hum": [lambda: seq(*(s(f, f * 1.01, d, "mm", "mm", wobble=.012, loud=.8, attack=.04) for f, d in ((587, .2), (698, .2), (880, .34)))),
            lambda: seq(*(s(f, f * 1.01, d, "mm", "oo", wobble=.012, loud=.8, attack=.04) for f, d in ((880, .2), (784, .2), (587, .36))))],
    "knock": [lambda: mix((0, tap(430)), (.17, tap(450, loud=.8)), (.3, tap(470, loud=.9))), lambda: mix((0, tap(410)), (.2, tap(440, loud=.9)))],
    "crack": [lambda: mix((0, tap(260, .16, 1, 1.2)), (.01, grit(.35, 14)))],
    "hatch": [lambda: mix((0, tap(200, .22, 1, 1.4)), (.02, grit(.9, 40)), (.12, bell(587, 1.8, .3)), (.22, bell(880, 1.7, .26)), (.34, bell(1175, 1.7, .24)), (.5, bell(1760, 1.6, .2)))],
    "whoosh": [lambda: whirl(1.5, 2.5), lambda: whirl(1.35, 2)],
    "burst": [lambda: mix((0, s(520, 1500, .42, "oh", "ee", .1, wobble=.03, rough=.02)), (.3, bell(392, 2.0, .55)), (.3, bell(1175, 1.8, .35)), (.32, .5 * rng.normal(size=int(.9 * RATE)) * np.exp(-np.linspace(0, 9, int(.9 * RATE)))))],
}


def room(x):
    """A little of the inside of a jar."""
    out = np.concatenate([x, np.zeros(int(.18 * RATE))])
    for delay, much in ((.011, .28), (.019, .2), (.031, .14), (.053, .08)):
        i = int(delay * RATE)
        out[i:i + x.size] += much * x
    return out


def main():
    (OUT / "sounds").mkdir(parents=True, exist_ok=True)
    table = {}
    for name, takes in VOICES.items():
        files = []
        for i, take in enumerate(takes):
            x = room(take())
            x = x / np.abs(x).max() * (0.62 if name in ("knock", "hum", "sleepy") else 0.8)
            file = f"{name}{i + 1}"
            subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "f32le", "-ar", str(RATE), "-ac", "1", "-i", "-", "-c:a", "libvorbis", "-q:a", "4",
                            "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", str(OUT / "sounds" / f"{file}.ogg")], input=x.astype(np.float32).tobytes(), check=True)
            files.append(f"darktorch_companion:{file}")
        table[name] = {"subtitle": f"subtitles.darktorch.eleventh.{name}", "sounds": files}
    # The same whimper, a good deal sharper.
    table["alarm"] = {"subtitle": "subtitles.darktorch.eleventh.alarm", "sounds": [{"name": f"darktorch_companion:scared{i}", "pitch": 1.35} for i in (1, 2)]}
    (OUT / "sounds.json").write_text(json.dumps(table, indent=2) + "\n")


if __name__ == "__main__":
    main()
