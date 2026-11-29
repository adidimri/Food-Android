#!/usr/bin/env python3
"""Assemble the frames written by LiveDemoFlowTest into docs/demo.gif.

Usage:
    ./gradlew :app:recordRoborazziDebug --tests '*LiveDemoFlowTest*' -PliveScreenshots
    python3 scripts/make_demo_gif.py   # needs Pillow (pip install pillow)
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
FRAMES = sorted((ROOT / "app/build/demo-frames").glob("frame_*.png"))
OUTPUT = ROOT / "docs/demo.gif"
WIDTH = 320  # README-friendly size; keeps the GIF small


def main() -> None:
    if not FRAMES:
        raise SystemExit("No frames found. Run ./gradlew :app:recordRoborazziDebug first.")
    images = []
    for path in FRAMES:
        image = Image.open(path).convert("RGB")
        height = round(image.height * WIDTH / image.width)
        resized = image.resize((WIDTH, height), Image.LANCZOS)
        images.append(resized.quantize(colors=128, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE))
    durations = [1600] * len(images)
    durations[0] = 2000
    durations[-1] = 3000
    images[0].save(OUTPUT, save_all=True, append_images=images[1:], duration=durations, loop=0, optimize=True)
    print(f"Wrote {OUTPUT.relative_to(ROOT)} ({len(images)} frames, {OUTPUT.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()
