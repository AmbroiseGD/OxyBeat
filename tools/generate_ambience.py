#!/usr/bin/env python3
"""Synthesizes OxyBeat's ambient background loops (white noise, ocean, rain, birds, fire/wind).

The sounds are generated from scratch, so they carry no third-party license: they are released
under the same GPL-3.0-or-later license as the rest of the project (or CC0, at your option).

Every loop is exactly periodic by construction (noise is shaped in the frequency domain and all
events wrap around the end of the buffer), so MediaPlayer looping has no seam.

Usage:
    pip install numpy soundfile
    python tools/generate_ambience.py            # writes app/src/main/res/raw/*.ogg
    python tools/generate_ambience.py --out some/dir
"""
import argparse
from pathlib import Path

import numpy as np
import soundfile as sf

SR = 32_000          # sample rate (Hz); plenty for ambience, keeps files small
DUR = 30             # loop length (s)
N = SR * DUR
T = np.arange(N) / SR
RAW_DIR = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "res" / "raw"


def lowpass(f, fc, order=2):
    return 1.0 / np.sqrt(1.0 + (f / fc) ** (2 * order))


def highpass(f, fc, order=2):
    r = (f / fc) ** order
    return r / np.sqrt(1.0 + r * r)


def shaped_noise(rng, gain_fn):
    """Gaussian noise filtered in the frequency domain; result is exactly N-periodic."""
    spec = np.fft.rfft(rng.standard_normal(N))
    f = np.fft.rfftfreq(N, 1 / SR)
    gain = gain_fn(f)
    gain[0] = 0.0
    x = np.fft.irfft(spec * gain, N)
    return x / np.std(x)


def slow_envelope(rng, harmonics, lo=0.0, hi=1.0):
    """Smooth periodic envelope built from integer harmonics of the loop length."""
    x = np.zeros(N)
    for k in harmonics:
        x += rng.uniform(0.5, 1.0) * np.sin(2 * np.pi * k * T / DUR + rng.uniform(0, 2 * np.pi))
    x = (x - x.min()) / (x.max() - x.min())
    return lo + (hi - lo) * x


def add_wrapped(buf, start, event):
    buf[(start + np.arange(len(event))) % N] += event


def reverb(x, rng, rt=0.4, wet=0.25):
    """Circular convolution with a decaying-noise impulse response (keeps the loop seamless)."""
    n = int(rt * SR * 3)
    t = np.arange(n) / SR
    ir = rng.standard_normal(n) * np.exp(-t / rt)
    ir /= np.sqrt(np.sum(ir ** 2))
    padded = np.zeros(N)
    padded[:n] = ir
    wet_sig = np.fft.irfft(np.fft.rfft(x) * np.fft.rfft(padded), N)
    return (1 - wet) * x + wet * wet_sig


def finish(x, target_rms_db=-24.0, peak=0.9):
    x = x - np.mean(x)
    x *= 10 ** (target_rms_db / 20) / np.sqrt(np.mean(x ** 2))
    x = np.tanh(x / peak) * peak
    return x.astype(np.float32)


def white_noise(rng):
    # Flat spectrum with a gentle top roll-off so it is soothing rather than harsh.
    x = shaped_noise(rng, lambda f: lowpass(f, 9000, 1) * highpass(f, 40, 1))
    return finish(x, -26.0)


def ocean(rng):
    rumble = shaped_noise(rng, lambda f: lowpass(f, 1100, 2) / np.maximum(f, 60) ** 0.5)
    hiss = shaped_noise(rng, lambda f: highpass(f, 1200, 2) * lowpass(f, 7000, 2))
    wave = slow_envelope(rng, harmonics=[3, 4, 5, 7], lo=0.0, hi=1.0)
    wave = wave ** 1.6
    foam = np.roll(wave, int(0.9 * SR)) ** 2.2
    x = rumble * (0.30 + 0.70 * wave) + 0.9 * hiss * foam
    return finish(x, -23.0)


def rain(rng):
    bed = shaped_noise(rng, lambda f: highpass(f, 700, 2) * lowpass(f, 9500, 2) / np.maximum(f, 200) ** 0.3)
    drops = np.zeros(N)
    for _ in range(int(DUR * 90)):
        n = int(rng.uniform(0.004, 0.012) * SR)
        t = np.arange(n) / SR
        amp = rng.lognormal(-1.2, 0.7)
        fc = rng.uniform(1800, 6500)
        add_wrapped(drops, rng.integers(0, N),
                    amp * np.exp(-t / rng.uniform(0.0015, 0.004)) * np.sin(2 * np.pi * fc * t + rng.uniform(0, 6.28)))
    swell = slow_envelope(rng, harmonics=[1, 2, 3], lo=0.85, hi=1.0)
    x = reverb(0.7 * bed * swell + 0.9 * drops, rng, rt=0.25, wet=0.2)
    return finish(x, -24.0)


def fire_wind(rng):
    rumble = shaped_noise(rng, lambda f: lowpass(f, 600, 2) / np.maximum(f, 60) ** 0.4)
    wind = shaped_noise(rng, lambda f: highpass(f, 250, 2) * lowpass(f, 1500, 2))
    gust = slow_envelope(rng, harmonics=[2, 3, 5, 8], lo=0.15, hi=1.0)
    flicker = slow_envelope(rng, harmonics=[11, 17, 23], lo=0.6, hi=1.0)
    crackle = np.zeros(N)
    for _ in range(int(DUR * 7)):
        n = int(rng.uniform(0.002, 0.012) * SR)
        t = np.arange(n) / SR
        burst = np.diff(rng.standard_normal(n + 1)) * np.exp(-t / rng.uniform(0.001, 0.005))
        add_wrapped(crackle, rng.integers(0, N), burst * rng.lognormal(-0.4, 0.9))
    for _ in range(int(DUR * 1.2)):
        n = int(rng.uniform(0.01, 0.03) * SR)
        t = np.arange(n) / SR
        pop = rng.standard_normal(n) * np.exp(-t / 0.006)
        add_wrapped(crackle, rng.integers(0, N), pop * rng.uniform(1.5, 3.0))
    x = 0.8 * rumble * flicker + 0.55 * wind * gust + 0.6 * crackle
    return finish(x, -25.0)


def _chirp(rng, dur, f0, f1, harmonics=(1.0, 0.35, 0.12), vibrato=0.0):
    n = int(dur * SR)
    t = np.arange(n) / SR
    freq = np.linspace(f0, f1, n) * (1 + vibrato * np.sin(2 * np.pi * rng.uniform(25, 40) * t))
    phase = 2 * np.pi * np.cumsum(freq) / SR
    tone = sum(a * np.sin((i + 1) * phase) for i, a in enumerate(harmonics))
    return tone * np.sin(np.pi * np.arange(n) / n) ** 2


def birds(rng):
    bed = shaped_noise(rng, lambda f: lowpass(f, 1800, 2) / np.maximum(f, 100) ** 0.5)
    song = np.zeros(N)
    for _ in range(46):
        start = rng.integers(0, N)
        loudness = rng.uniform(0.15, 0.8)
        kind = rng.choice(["tweet", "trill", "whistle"])
        pos = start
        if kind == "tweet":
            base = rng.uniform(2600, 5200)
            for _ in range(rng.integers(2, 5)):
                c = _chirp(rng, rng.uniform(0.07, 0.15), base * rng.uniform(0.8, 1.0), base * rng.uniform(1.0, 1.4))
                add_wrapped(song, pos, loudness * c)
                pos += len(c) + int(rng.uniform(0.08, 0.2) * SR)
        elif kind == "trill":
            base = rng.uniform(3800, 5800)
            for i in range(rng.integers(8, 20)):
                c = _chirp(rng, 0.03, base, base * (1.15 if i % 2 else 0.9), harmonics=(1.0, 0.2))
                add_wrapped(song, pos, loudness * 0.8 * c)
                pos += int(0.055 * SR)
        else:
            rising = rng.random() < 0.5
            f0, f1 = (2000, 3400) if rising else (3400, 2100)
            add_wrapped(song, pos, loudness * _chirp(rng, rng.uniform(0.3, 0.6), f0, f1, vibrato=0.03))
    x = reverb(song, rng, rt=0.5, wet=0.3) + 0.04 * bed * np.max(np.abs(song))
    return finish(x / np.max(np.abs(x)) * 0.9, -26.0, peak=0.85)


SOUNDS = {
    "white_noise": white_noise,
    "ocean_waves": ocean,
    "gentle_rain": rain,
    "birds": birds,
    "fire_wind": fire_wind,
}


def write_ogg(path, x):
    # Chunked writes: a single huge write overflows the stack in libsndfile's Vorbis encoder on Windows.
    with sf.SoundFile(path, "w", samplerate=SR, channels=1, format="OGG", subtype="VORBIS") as out:
        for i in range(0, len(x), 4096):
            out.write(x[i:i + 4096])


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--out", type=Path, default=RAW_DIR)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    for index, (name, fn) in enumerate(SOUNDS.items()):
        x = fn(np.random.default_rng(1000 + index))
        path = args.out / f"{name}.ogg"
        write_ogg(path, x)
        rms = 20 * np.log10(np.sqrt(np.mean(x.astype(np.float64) ** 2)))
        print(f"{path.name:18s} {path.stat().st_size / 1024:7.0f} KB  rms {rms:6.1f} dBFS  peak {np.abs(x).max():.2f}")


if __name__ == "__main__":
    main()
