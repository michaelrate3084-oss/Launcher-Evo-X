#!/usr/bin/env python3
"""Sintetiza app/src/main/res/raw/intro.wav (sonido original, sin muestras de terceros).

Línea de tiempo (s), sincronizada con IntroView.java:
  0.25-0.47  relés de los faros (parpadeo) + zumbido de xenón
  1.15-2.05  motor acelerando junto con el tacómetro, silbido de turbo
  2.03-2.78  flutter del turbo (stu-tu-tu) y el motor baja
  2.40-3.60  golpe grave, barrido de aire y acorde suave con campanitas
Uso: python3 tools/make_intro_sound.py
"""
import wave, os
import numpy as np

SR = 22050
DUR = 3.9
N = int(SR * DUR)
t = np.arange(N) / SR
rng = np.random.default_rng(7)
mix = np.zeros(N)


def add(sig, t0, gain=1.0):
    i = int(t0 * SR)
    j = min(N, i + len(sig))
    if i < N:
        mix[i:j] += gain * sig[: j - i]


def lowpass(x, cutoff):
    """Pasa-bajos de un polo; cutoff puede ser un arreglo (Hz) por muestra."""
    cutoff = np.broadcast_to(cutoff, x.shape)
    a = 1 - np.exp(-2 * np.pi * cutoff / SR)
    y = np.empty_like(x)
    s = 0.0
    for k in range(len(x)):
        s += a[k] * (x[k] - s)
        y[k] = s
    return y


def smooth(u):
    u = np.clip(u, 0, 1)
    return u * u * (3 - 2 * u)


# --- Relés / clics de los faros -------------------------------------------
def click(amp):
    n = int(0.05 * SR)
    tt = np.arange(n) / SR
    noise = rng.standard_normal(n)
    body = np.sin(2 * np.pi * 1700 * tt) * 0.6 + noise * 0.5
    return amp * body * np.exp(-tt / 0.006) * np.minimum(1, tt / 0.0008)


for ts, a in [(0.25, 0.55), (0.31, 0.35), (0.37, 0.55), (0.42, 0.35), (0.47, 0.6)]:
    add(click(a), ts)

# Golpe sordo del relé al estabilizarse
n = int(0.22 * SR)
tt = np.arange(n) / SR
add(np.sin(2 * np.pi * (95 - 45 * tt / 0.22) * tt) * np.exp(-tt / 0.07) * 0.5, 0.47)

# Zumbido de xenón subiendo
n = int(0.75 * SR)
tt = np.arange(n) / SR
f = 1400 + 1800 * (tt / 0.75)
env = np.sin(np.pi * tt / 0.75) ** 2
add(np.sin(2 * np.pi * np.cumsum(f) / SR) * env * 0.05, 0.25)

# --- Motor acelerando con el tacómetro ------------------------------------
e0, e1 = 1.05, 2.75
n = int((e1 - e0) * SR)
te = np.arange(n) / SR + e0
rpm = np.full(n, 32.0)
up = (te >= 1.15) & (te < 1.95)
u = (te[up] - 1.15) / 0.8
rpm[up] = 32 + (175 - 32) * (u * u * (1.4 - 0.4 * u))
hold = (te >= 1.95) & (te < 2.05)
rpm[hold] = 175 + 4 * np.sin((te[hold] - 1.95) * 200)
down = (te >= 2.05) & (te < 2.6)
d = (te[down] - 2.05) / 0.55
rpm[down] = 175 - (175 - 48) * smooth(d) ** 0.7
rpm[te >= 2.6] = 48
phase = 2 * np.pi * np.cumsum(rpm) / SR
eng = np.zeros(n)
for k in range(1, 9):
    eng += np.sin(k * phase + 0.4 * k * k) / (k ** 1.15)
eng *= 1 + 0.25 * np.sin(phase * 0.5)  # latido de cilindros
eng = np.tanh(1.8 * eng / 2.2)
cut = 260 + 3200 * smooth((rpm - 32) / 150.0)
eng = lowpass(eng, cut)
eenv = smooth((te - e0) / 0.12) * (1 - smooth((te - 2.35) / 0.4))
add(eng * eenv, e0, 0.55)

# Silbido de turbo
tw0, tw1 = 1.25, 2.05
n = int((tw1 - tw0) * SR)
tt = np.arange(n) / SR
f = 1800 + 3600 * smooth(tt / (tw1 - tw0)) ** 1.3
env = smooth(tt / 0.3) * (1 - smooth((tt - 0.65) / 0.15))
add(np.sin(2 * np.pi * np.cumsum(f) / SR) * env * 0.035 * (1 + 0.2 * np.sin(tt * 90)), tw0)

# Flutter del turbo sin válvula de alivio ("stu-tu-tu-tu") al soltar el acelerador
fl0 = 2.03
fl_len = 0.75
pos = 0.0
k = 0
while pos < fl_len:
    u = pos / fl_len
    rate = 24.0 - 11.0 * u            # los golpes se van espaciando
    amp = (1 - u) ** 1.4               # y perdiendo fuerza
    n = int(0.05 * SR)
    tt = np.arange(n) / SR
    nz = rng.standard_normal(n)
    nz = lowpass(nz, 2600.0) - lowpass(nz, 380.0)          # aire "chuf"
    burst = nz * np.exp(-tt / 0.012) * np.minimum(1, tt / 0.0015)
    thump = np.sin(2 * np.pi * (140 - 40 * u) * tt) * np.exp(-tt / 0.018)
    chirp = np.sin(2 * np.pi * (900 + 300 * (k % 2)) * tt) * np.exp(-tt / 0.006) * 0.25
    add((burst * 0.9 + thump * 0.6 + chirp) * amp, fl0 + pos, 0.55)
    pos += 1.0 / rate
    k += 1
# silbido del turbo que cae mientras flutea
n = int(fl_len * SR)
tt = np.arange(n) / SR
f = 5200 - 3800 * smooth(tt / fl_len)
add(np.sin(2 * np.pi * np.cumsum(f) / SR) * (1 - tt / fl_len) ** 2 * 0.03, fl0)

# --- Transición: golpe grave, aire, acorde y campanitas -------------------
n = int(0.7 * SR)
tt = np.arange(n) / SR
add(np.sin(2 * np.pi * np.cumsum(70 - 32 * np.minimum(1, tt / 0.5)) / SR) * np.exp(-tt / 0.28) * 0.55, 2.40)

n = int(1.3 * SR)
tt = np.arange(n) / SR
nz = rng.standard_normal(n)
cut = 250 + 6000 * smooth(tt / 0.75) * (1 - 0.8 * smooth((tt - 0.75) / 0.55))
air = lowpass(nz, cut)
add(air * (np.sin(np.pi * np.clip(tt / 1.3, 0, 1)) ** 1.6) * 0.5, 2.35)

n = int(1.5 * SR)
tt = np.arange(n) / SR
penv = smooth(tt / 0.5) * (1 - smooth((tt - 0.8) / 0.7))
for fr in (110.0, 164.8, 220.0, 261.6, 329.6, 493.9):
    for det in (-0.6, 0.6):
        add(np.sin(2 * np.pi * (fr + det) * tt) * penv * 0.035, 2.45)


def bell(fr):
    n = int(0.7 * SR)
    tt = np.arange(n) / SR
    return (np.sin(2 * np.pi * fr * tt) + 0.3 * np.sin(2 * np.pi * fr * 2.01 * tt)) * np.exp(-tt / 0.16) * np.minimum(1, tt / 0.003)


for ts, fr in [(2.62, 659.3), (2.76, 880.0), (2.92, 1046.5)]:
    add(bell(fr), ts, 0.07)

# --- Masterización --------------------------------------------------------
mix = np.tanh(1.3 * mix)
mix *= smooth(t / 0.01) * (1 - smooth((t - (DUR - 0.25)) / 0.25))
mix *= 0.85 / np.max(np.abs(mix))
out = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "raw", "intro.wav")
os.makedirs(os.path.dirname(out), exist_ok=True)
with wave.open(out, "wb") as w:
    w.setnchannels(1)
    w.setsampwidth(2)
    w.setframerate(SR)
    w.writeframes((mix * 32767).astype("<i2").tobytes())
print("ok", os.path.getsize(out), "bytes", round(DUR, 2), "s")
