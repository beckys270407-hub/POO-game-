# Adding your own background track

Drop a file named exactly **`background.wav`** into this folder:

```
EnchantedSlippers/
└── assets/
    └── music/
        └── background.wav   <-- your song goes here
```

The game finds it automatically (both from the folder and from the classpath)
and loops it continuously. No code changes needed.

## Important details

- **Use WAV (PCM).** Standard Java SE `javax.sound.sampled` plays WAV, AU and
  AIFF out of the box, but **not MP3** — MP3 decoding would need an external
  library, which this project deliberately avoids. Convert your song to WAV
  first (Audacity, ffmpeg, etc.).
- Any length works — a full ~1.5–2 minute song is perfectly fine (`Clip` loads
  it into memory; ~17 MB for a 95-second stereo WAV at 44.1 kHz). The player
  loops it forever with `Clip.LOOP_CONTINUOUSLY`. A short loop-friendly section
  just makes the repeat less noticeable; a gentle fade-in/out at the file
  boundaries smooths the join (the bundled track has both).
- 22050 Hz or 44100 Hz, mono or stereo, 8/16-bit are all fine.
- If this file is missing or unreadable, the game falls back to an original,
  synthesised 8-bit arcade loop — so there is always music.

## Using audio from a game or movie for a uni project

Real talk, bestie: for a **private class demo** a short excerpt is generally
tolerated, but "it's for uni" is **not** a legal exemption by itself. Copyright
fair-use style judgments weigh the purpose (educational / non-commercial), how
much you took (a few seconds vs a whole song), and whether it hurts the
original's market. Uploading the full track to a public GitHub repo is the
risky part — that's distribution, and it can get a DMCA takedown or a prof's
complaint.

The setup here is deliberately safe for that:

- `*.wav`, `*.au` and `*.aiff` in this folder are **gitignored**. Drop your
  movie/game loop in locally for your presentation, and it will *not* be
  committed or pushed.
- Because the game falls back to the generated loop when the file is absent,
  the repository you submit still compiles, runs and has music for anyone else.
- If you later want the track **in** the repo, use royalty-free or Creative
  Commons music instead (e.g. Kevin MacLeod / incompetech.com, the YouTube
  Audio Library, Free Music Archive) and credit it in the main README.
  Only `git add -f assets/music/background.wav` if you actually own the rights.

To extract a clip from a video with ffmpeg (if you have it):

```bash
ffmpeg -i movie.mp4 -ss 00:01:23 -t 15 -vn -ac 2 -ar 44100 background.wav
```

## In-game controls

- Click **Music: ON / OFF** on the main menu, or press **M** at any time, to
  mute and unmute.
- PERFECT / GOOD / MISS also play short synthesized blips.

Everything in the repo is original and copyright-safe unless you add your own
licensed track locally.
