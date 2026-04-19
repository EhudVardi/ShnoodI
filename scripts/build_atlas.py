#!/usr/bin/env python3
"""Pack game textures into a single atlas PNG.
Run from repo root: python scripts/build_atlas.py
Prints Java UV constants to paste into TextureAtlas.java."""

import os, sys

try:
    from PIL import Image
except ImportError:
    sys.exit("Missing Pillow — run: pip install pillow")

RES = os.path.join("app", "src", "main", "res", "drawable-nodpi")
OUT = os.path.join(RES, "texture_atlas.png")

TEXTURES = [
    ("CIRCLE", "texture_circle_white_300x300.png"),
    ("RING",   "texture_thick_hollow_circle_white_300x300.png"),
    ("WHITE",  "background_white.png"),
    ("ARROW",  "button_arrow.png"),
]

PADDING = 2  # pixels between sub-textures to prevent linear-filter bleeding

imgs = []
for name, fname in TEXTURES:
    path = os.path.join(RES, fname)
    img = Image.open(path).convert("RGBA")
    imgs.append((name, img))
    print(f"  {name}: {img.width}x{img.height}")

total_w = sum(img.width  for _, img in imgs) + PADDING * (len(imgs) - 1)
max_h   = max(img.height for _, img in imgs)

def npow2(n):
    p = 1
    while p < n:
        p <<= 1
    return p

atlas_w = npow2(total_w)
atlas_h = npow2(max_h)
atlas   = Image.new("RGBA", (atlas_w, atlas_h), (0, 0, 0, 0))

print(f"\nAtlas size: {atlas_w}x{atlas_h}")
print("\n// Paste these into TextureAtlas.java — regenerate if images change:")

x = 0
for name, img in imgs:
    atlas.paste(img, (x, 0))
    u0 = x / atlas_w
    # vOffset accounts for TextureLoader's vertical flip: images are placed at
    # y=0 (top) but the flip moves them to the bottom of GPU texture space.
    v0 = (atlas_h - img.height) / atlas_h
    us = img.width  / atlas_w
    vs = img.height / atlas_h
    print(f"    private static final float[] R_{name} = "
          f"{{ {u0:.6f}f, {v0:.6f}f, {us:.6f}f, {vs:.6f}f }};")
    x += img.width + PADDING

atlas.save(OUT)
print(f"\nSaved: {OUT}")
