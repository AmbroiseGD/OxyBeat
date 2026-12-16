# Audio in OxyBeat

| File (`app/src/main/res/raw/`) | What it is | License |
| :--- | :--- | :--- |
| `white_noise.ogg`, `ocean_waves.ogg`, `gentle_rain.ogg`, `birds.ogg`, `fire_wind.ogg` | Seamless 30 s loops synthesized by `tools/generate_ambience.py` | GPL-3.0-or-later (same as the code); you may also treat them as CC0 |
| `clair_de_lune.ogg` | Debussy's *Clair de lune*, recording by Laurens Goedhart (2011) | CC BY 3.0 (attribution required). Composition is public domain. Not GPL |

The attribution text lives in `app/src/main/assets/music_licence/` and in the app under
Settings → Credits & Legal. Keep both up to date when you add or change audio.

## Regenerating the ambient loops

```bash
pip install numpy soundfile
python tools/generate_ambience.py
```

Output is deterministic (fixed random seeds) and exactly periodic, so `MediaPlayer.isLooping` has no
seam. Tweak the synthesis functions to change the character of a sound.

## Replacing a loop with a real recording

Only use sounds you can legally redistribute **as a file in a public repository**:

- OK: CC0 / Public Domain (for example Freesound with the "Creative Commons 0" license filter),
  or CC BY (add the credit to `music_licence/` and to the in-app credits).
- Not OK: Pixabay, most "royalty-free" stock sites, YouTube rips. Those licenses usually allow use
  inside an app but forbid distributing the raw files, which a public repo does.
- Avoid CC BY-NC (non-commercial) and CC BY-SA/ND: they complicate GPL distribution and app stores.

Convert to a loopable Ogg Vorbis, mono, 32-44 kHz, quality about 3 (roughly 100 kbps) with ffmpeg:

```bash
ffmpeg -i input.wav -ac 1 -ar 32000 -c:a libvorbis -q:a 3 app/src/main/res/raw/gentle_rain.ogg
```

Use the same file name as the existing resource (extension does not matter to `R.raw`). Make the loop
seamless in an editor such as Audacity (crossfade the end into the start) before exporting, and
delete any old file with the same base name so the resource is not duplicated.
