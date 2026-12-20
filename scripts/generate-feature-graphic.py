#!/usr/bin/env python3
"""Dynamically generate fastlane/metadata/android/en-AU/images/featureGraphic.png (1024x500)
from the canonical TripWatch SVG icon, Google Sans Medium font, and Wear OS screenshots.

Dependencies:
    pip install fonttools resvg-py pillow

Usage:
    python scripts/generate-feature-graphic.py
    python scripts/generate-feature-graphic.py --screenshots 1_en-AU.png 2_en-AU.png 3_en-AU.png
"""
from __future__ import annotations

import argparse
import io
import pathlib
import re

import resvg_py
from PIL import Image, ImageDraw, ImageFilter

from pathlib import Path
import importlib.util

REPO_ROOT = pathlib.Path(__file__).resolve().parent.parent
ART_DIR = REPO_ROOT / "art"
IMAGES_DIR = REPO_ROOT / "fastlane" / "metadata" / "android" / "en-AU" / "images"
WEAR_SHOTS_DIR = IMAGES_DIR / "wearScreenshots"
OUTPUT_PATH = IMAGES_DIR / "featureGraphic.png"

WIDTH = 1024
HEIGHT = 500
BG_COLOR = "#222426"
ACCENT_ORANGE = "#F5891F"


def _load_outliner():
    """Reuse GlyphOutliner from scripts/generate-icons.py so Google Sans paths match."""
    import sys

    spec = importlib.util.spec_from_file_location(
        "generate_icons", REPO_ROOT / "scripts" / "generate-icons.py"
    )
    assert spec is not None and spec.loader is not None
    mod = importlib.util.module_from_spec(spec)
    sys.modules[spec.name] = mod
    spec.loader.exec_module(mod)
    return mod.GlyphOutliner(mod.FONT_PATH)


def render_header_svg(title: str, subtitle: str) -> Image.Image:
    """Render background glow, canonical color icon, and Google Sans title/subtitle."""
    color_svg = (ART_DIR / "tripwatch-color.svg").read_text(encoding="utf-8")
    m = re.search(r"<svg[^>]*>(.*)</svg>", color_svg, re.S)
    assert m is not None
    icon_inner = m.group(1)

    outliner = _load_outliner()
    title_d = outliner.text_to_path_data(
        title, center_x=0.0, baseline_y=0.0, font_size=62.0, letter_spacing=-0.4
    )
    sub_d = outliner.text_to_path_data(
        subtitle, center_x=0.0, baseline_y=0.0, font_size=26.0, letter_spacing=0.4
    )

    # Center icon + stacked title/subtitle horizontally in the upper band (y=24..195)
    icon_zoom = 1.48
    icon_cx, icon_cy = 350.0, 108.0
    icon_tx = icon_cx - 54.0 * icon_zoom
    icon_ty = icon_cy - 54.0 * icon_zoom

    text_cx = 564.0
    title_y = 108.0
    sub_y = 148.0

    svg = f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {WIDTH} {HEIGHT}" width="{WIDTH}" height="{HEIGHT}">
  <defs>
    <radialGradient id="bg-glow" cx="50%" cy="22%" r="68%">
      <stop offset="0%" stop-color="#362A22" />
      <stop offset="55%" stop-color="#252729" />
      <stop offset="100%" stop-color="#1A1B1D" />
    </radialGradient>
    <radialGradient id="icon-halo" cx="50%" cy="50%" r="50%">
      <stop offset="0%" stop-color="#FA6300" stop-opacity="0.22" />
      <stop offset="100%" stop-color="#FA6300" stop-opacity="0" />
    </radialGradient>
  </defs>
  <rect x="0" y="0" width="{WIDTH}" height="{HEIGHT}" fill="url(#bg-glow)" />
  <circle cx="{icon_cx}" cy="{icon_cy}" r="115" fill="url(#icon-halo)" />
  <g transform="translate({icon_tx:.2f}, {icon_ty:.2f}) scale({icon_zoom})">
    {icon_inner}
  </g>
  <g transform="translate({text_cx}, {title_y})">
    <path fill="#FFFFFF" d="{title_d}" />
  </g>
  <g transform="translate({text_cx}, {sub_y})">
    <path fill="{ACCENT_ORANGE}" d="{sub_d}" />
  </g>
</svg>"""
    png = resvg_py.svg_to_bytes(svg, width=WIDTH, height=HEIGHT)
    return Image.open(io.BytesIO(png)).convert("RGBA")


def make_watch_card(shot_path: pathlib.Path, size: int = 236, frame: str = "diffuse") -> Image.Image:
    """Frame a Wear OS screenshot with supersampled antialiased edges and optional soft diffuse glow.

    frame:
      - 'diffuse': no hard border; pure black backing matching the dark app canvas diffuses smoothly
      - 'rounded': antialiased rounded-square cutout with soft shadow (no harsh rim)
      - 'circle': antialiased circular cutout with soft shadow (for round Wear OS captures)
    """
    ss = 4  # 4x supersampling eliminates jagged curve aliasing
    pad = 24
    total = size + pad * 2
    layer = Image.new("RGBA", (total * ss, total * ss), (0, 0, 0, 0))

    def shape_mask(w: int, h: int, inset: int = 0, radius_px: int = 0) -> Image.Image:
        m = Image.new("L", (w, h), 0)
        d = ImageDraw.Draw(m)
        box = (inset, inset, w - 1 - inset, h - 1 - inset)
        if frame == "circle":
            d.ellipse(box, fill=255)
        else:
            d.rounded_rectangle(box, radius=radius_px, fill=255)
        return m

    radius_hi = (42 if frame == "rounded" else 48) * ss
    box_pad = pad * ss
    size_hi = size * ss

    # Soft black diffuse halo that fades smoothly into the dark banner background (no hard border)
    halo = Image.new("RGBA", (total * ss, total * ss), (0, 0, 0, 0))
    hd = ImageDraw.Draw(halo)
    if frame == "circle":
        hd.ellipse(
            (box_pad - 2 * ss, box_pad - 2 * ss, box_pad + size_hi + 2 * ss, box_pad + size_hi + 2 * ss),
            fill=(0, 0, 0, 225),
        )
    else:
        hd.rounded_rectangle(
            (box_pad - 2 * ss, box_pad - 2 * ss, box_pad + size_hi + 2 * ss, box_pad + size_hi + 2 * ss),
            radius=radius_hi + 2 * ss,
            fill=(0, 0, 0, 225),
        )
    halo = halo.filter(ImageFilter.GaussianBlur(radius=14 * ss))
    layer.alpha_composite(halo)

    # Pure black backing matching the screenshot background so edges blend seamlessly
    shot = Image.open(shot_path).convert("RGBA").resize((size_hi, size_hi), Image.Resampling.LANCZOS)
    mask = shape_mask(size_hi, size_hi, inset=0, radius_px=radius_hi)
    if frame == "diffuse":
        # Feather the outer edge very gently so black screenshot corners dissolve into the halo
        mask = mask.filter(ImageFilter.GaussianBlur(radius=2.5 * ss))
    layer.paste(shot, (box_pad, box_pad), mask)

    return layer.resize((total, total), Image.Resampling.LANCZOS)


def main() -> None:
    parser = argparse.ArgumentParser(description="Generate Play Store featureGraphic.png (1024x500)")
    parser.add_argument(
        "--screenshots",
        nargs=3,
        default=["1_en-AU.png", "2_en-AU.png", "3_en-AU.png"],
        help="Three filenames under fastlane/.../wearScreenshots/",
    )
    parser.add_argument(
        "--frame",
        choices=["diffuse", "rounded", "circle"],
        default="diffuse",
        help="Edge style: 'diffuse' (borderless soft black fade), 'rounded', or 'circle'.",
    )
    parser.add_argument("--title", default="TripWatch")
    parser.add_argument("--subtitle", default="for Wear OS")
    parser.add_argument("--output", default=str(OUTPUT_PATH))
    args = parser.parse_args()

    canvas = render_header_svg(args.title, args.subtitle)

    # Composite 3 Wear OS watch screenshots evenly across the lower band
    shot_size = 244
    gap = 50
    total_w = shot_size * 3 + gap * 2
    start_x = (WIDTH - total_w) // 2
    top_y = 205
    pad = 24

    for idx, fname in enumerate(args.screenshots):
        shot_path = WEAR_SHOTS_DIR / fname
        if not shot_path.exists():
            raise FileNotFoundError(f"Missing screenshot: {shot_path}")
        card = make_watch_card(shot_path, size=shot_size, frame=args.frame)
        x = start_x + idx * (shot_size + gap) - pad
        y = top_y - pad
        canvas.alpha_composite(card, (x, y))

    out_path = pathlib.Path(args.output)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    canvas.convert("RGB").save(out_path, format="PNG")
    print(f"Wrote {out_path} ({out_path.stat().st_size} bytes, {WIDTH}x{HEIGHT})")


if __name__ == "__main__":
    main()
