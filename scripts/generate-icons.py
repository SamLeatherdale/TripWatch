#!/usr/bin/env python3
"""Generate Android VectorDrawable launcher/notification/complication icons and
512x512 Play Store / Fastlane PNGs from the canonical SVGs in art/.

Dependencies:
    pip install fonttools resvg-py pillow

Usage:
    python scripts/generate-icons.py
"""
from __future__ import annotations

import io
import math
import pathlib
import re
import xml.etree.ElementTree as ET
from dataclasses import dataclass

import resvg_py
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.ttLib import TTFont
from PIL import Image

REPO_ROOT = pathlib.Path(__file__).resolve().parent.parent
ART_DIR = REPO_ROOT / "art"
FONT_PATH = ART_DIR / "fonts" / "GoogleSans-Medium-Basic.ttf"

COLOR_SVG = ART_DIR / "tripwatch-color.svg"
MONO_SVG = ART_DIR / "tripwatch-mono.svg"
NOTIF_SVG = ART_DIR / "tripwatch-notification.svg"

BG_COLOR = "#282828"

# Bottom badge bar geometry (108x108 adaptive icon coordinates; 72dp circle bottom = y=90)
BADGE_Y = 73.0
BADGE_TEXT_Y = 84.4  # optically centered Google Sans cap-height inside y=73..90

# Transform applied to canonical 108x108 art/ SVGs when a bottom bar is present:
# gently lifts & scales down so the clock stays at <=32.3dp (inside 66dp safe zone)
# and the train headlights sit clearly above y=73.
BADGE_ART_SCALE = 0.92257
BADGE_ART_TY = 1.89

SVG_NS = "http://www.w3.org/2000/svg"
NS = {"svg": SVG_NS}


@dataclass(frozen=True)
class VariantSpec:
    source_set: str          # Android source set under common/src/<source_set>/res/
    body_stops: tuple[str, str, str, str] | None   # orange-body 4 stops (None = keep SVG default)
    dial_stops: tuple[str, str, str] | None        # dial-grad 3 stops
    shadow_colors: dict[str, str] | None           # map of orange accent/shadow hexes
    badge_text: str | None = None
    badge_bg: str | None = None
    badge_font_size: float = 10.6


VARIANTS: tuple[VariantSpec, ...] = (
    VariantSpec(
        source_set="main",
        body_stops=None,
        dial_stops=None,
        shadow_colors=None,
    ),
    VariantSpec(
        source_set="debug",
        body_stops=("#52EA9A", "#32DE84", "#26C472", "#1B9E5A"),
        dial_stops=("#52EA9A", "#2ED47D", "#1B9E5A"),
        shadow_colors={
            "#B83E00": "#116B3C",
            "#9C3100": "#0E5731",
            "#B83D00": "#116B3C",
            "#A83600": "#116B3C",
            "#F25C00": "#26C472",
        },
        badge_text="Dev",
        badge_bg="#1B8A50",
        badge_font_size=10.6,
    ),
    VariantSpec(
        source_set="maps",
        body_stops=("#47A8F5", "#2196F3", "#1982D6", "#1266AB"),
        dial_stops=("#47A8F5", "#1E8CE6", "#1266AB"),
        shadow_colors={
            "#B83E00": "#0D477A",
            "#9C3100": "#0B3B66",
            "#B83D00": "#0D477A",
            "#A83600": "#0D477A",
            "#F25C00": "#1982D6",
        },
        badge_text="Maps",
        badge_bg="#1565C0",
        badge_font_size=10.6,
    ),
    VariantSpec(
        source_set="mapsDebug",
        body_stops=("#E85050", "#D32F2F", "#BA2525", "#961B1B"),
        dial_stops=("#E85050", "#CB2B2B", "#961B1B"),
        shadow_colors={
            "#B83E00": "#6E1212",
            "#9C3100": "#590F0F",
            "#B83D00": "#6E1212",
            "#A83600": "#6E1212",
            "#F25C00": "#BA2525",
        },
        badge_text="M·Dev",
        badge_bg="#A32020",
        badge_font_size=10.0,
    ),
)


# ---------------------------------------------------------------------------
# Color & formatting helpers
# ---------------------------------------------------------------------------

def fmt(v: float) -> str:
    s = f"{v:.3f}".rstrip("0").rstrip(".")
    return "0" if s == "-0" else s


def hex_with_opacity(color: str, opacity: float = 1.0) -> str:
    c = color.strip().lstrip("#")
    if len(c) == 3:
        c = "".join(ch * 2 for ch in c)
    if len(c) == 8:
        base_a = int(c[:2], 16) / 255.0
        rgb = c[2:].upper()
    elif len(c) == 6:
        base_a = 1.0
        rgb = c.upper()
    else:
        raise ValueError(f"Unsupported color: {color}")
    a = max(0, min(255, round(base_a * opacity * 255)))
    if a == 255:
        return f"#{rgb}"
    return f"#{a:02X}{rgb}"


def normalize_d(d: str) -> str:
    return re.sub(r"\s+", " ", d.strip())


# ---------------------------------------------------------------------------
# Google Sans text -> SVG/VectorDrawable path outlines
# ---------------------------------------------------------------------------

class GlyphOutliner:
    """Converts text strings into centered SVG pathData using Google Sans Medium TTF."""

    def __init__(self, font_path: pathlib.Path):
        self.font = TTFont(str(font_path))
        self.glyph_set = self.font.getGlyphSet()
        self.cmap = self.font.getBestCmap()
        self.upm = self.font["head"].unitsPerEm
        self.hmtx = self.font["hmtx"]

    def text_to_path_data(
        self,
        text: str,
        center_x: float,
        baseline_y: float,
        font_size: float,
        letter_spacing: float = 0.05,
    ) -> str:
        scale = font_size / self.upm
        # Compute total advance width + per-glyph X positions
        advances = []
        for ch in text:
            gname = self.cmap.get(ord(ch))
            if gname is None:
                raise ValueError(f"Glyph {ch!r} missing from {FONT_PATH}")
            adv = self.hmtx[gname][0] * scale
            advances.append((gname, adv))

        total_w = sum(a for _, a in advances) + letter_spacing * max(0, len(advances) - 1)
        x = center_x - total_w / 2.0

        parts: list[str] = []
        for gname, adv in advances:
            pen = SVGPathPen(self.glyph_set)
            self.glyph_set[gname].draw(pen)
            raw_d = pen.getCommands()
            if raw_d:
                parts.append(self._transform_glyph_d(raw_d, x, baseline_y, scale))
            x += adv + letter_spacing
        return " ".join(parts)

    @staticmethod
    def _transform_glyph_d(d: str, tx: float, ty: float, scale: float) -> str:
        """Transform absolute TTF glyph commands (M, L, Q, C, H, V, Z) with Y-flip."""
        tokens = re.findall(r"[MLQHVCZmlqhvc]|[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?", d)
        out: list[str] = []
        i = 0
        cmd = ""
        cx = cy = 0.0
        sx = sy = 0.0

        def map_pt(px: float, py: float) -> tuple[float, float]:
            return tx + px * scale, ty - py * scale

        while i < len(tokens):
            tok = tokens[i]
            if tok.isalpha():
                cmd = tok
                i += 1
                if cmd in ("Z", "z"):
                    out.append("Z")
                    cx, cy = sx, sy
                continue

            if cmd == "M":
                px, py = float(tokens[i]), float(tokens[i + 1])
                i += 2
                mx, my = map_pt(px, py)
                out.append(f"M{fmt(mx)},{fmt(my)}")
                cx, cy = px, py
                sx, sy = px, py
                cmd = "L"
            elif cmd == "L":
                px, py = float(tokens[i]), float(tokens[i + 1])
                i += 2
                mx, my = map_pt(px, py)
                out.append(f"L{fmt(mx)},{fmt(my)}")
                cx, cy = px, py
            elif cmd == "H":
                px = float(tokens[i])
                i += 1
                mx, my = map_pt(px, cy)
                out.append(f"L{fmt(mx)},{fmt(my)}")
                cx = px
            elif cmd == "V":
                py = float(tokens[i])
                i += 1
                mx, my = map_pt(cx, py)
                out.append(f"L{fmt(mx)},{fmt(my)}")
                cy = py
            elif cmd == "Q":
                x1, y1, px, py = (float(tokens[i + k]) for k in range(4))
                i += 4
                mx1, my1 = map_pt(x1, y1)
                mx, my = map_pt(px, py)
                out.append(f"Q{fmt(mx1)},{fmt(my1)} {fmt(mx)},{fmt(my)}")
                cx, cy = px, py
            elif cmd == "C":
                x1, y1, x2, y2, px, py = (float(tokens[i + k]) for k in range(6))
                i += 6
                mx1, my1 = map_pt(x1, y1)
                mx2, my2 = map_pt(x2, y2)
                mx, my = map_pt(px, py)
                out.append(f"C{fmt(mx1)},{fmt(my1)} {fmt(mx2)},{fmt(my2)} {fmt(mx)},{fmt(my)}")
                cx, cy = px, py
            elif cmd == "m":
                px, py = cx + float(tokens[i]), cy + float(tokens[i + 1])
                i += 2
                mx, my = map_pt(px, py)
                out.append(f"M{fmt(mx)},{fmt(my)}")
                cx, cy = px, py
                sx, sy = px, py
                cmd = "l"
            elif cmd == "l":
                px, py = cx + float(tokens[i]), cy + float(tokens[i + 1])
                i += 2
                mx, my = map_pt(px, py)
                out.append(f"L{fmt(mx)},{fmt(my)}")
                cx, cy = px, py
            elif cmd == "h":
                px = cx + float(tokens[i])
                i += 1
                mx, my = map_pt(px, cy)
                out.append(f"L{fmt(mx)},{fmt(my)}")
                cx = px
            elif cmd == "v":
                py = cy + float(tokens[i])
                i += 1
                mx, my = map_pt(cx, py)
                out.append(f"L{fmt(mx)},{fmt(my)}")
                cy = py
            elif cmd == "q":
                x1, y1 = cx + float(tokens[i]), cy + float(tokens[i + 1])
                px, py = cx + float(tokens[i + 2]), cy + float(tokens[i + 3])
                i += 4
                mx1, my1 = map_pt(x1, y1)
                mx, my = map_pt(px, py)
                out.append(f"Q{fmt(mx1)},{fmt(my1)} {fmt(mx)},{fmt(my)}")
                cx, cy = px, py
            elif cmd == "c":
                x1, y1 = cx + float(tokens[i]), cy + float(tokens[i + 1])
                x2, y2 = cx + float(tokens[i + 2]), cy + float(tokens[i + 3])
                px, py = cx + float(tokens[i + 4]), cy + float(tokens[i + 5])
                i += 6
                mx1, my1 = map_pt(x1, y1)
                mx2, my2 = map_pt(x2, y2)
                mx, my = map_pt(px, py)
                out.append(f"C{fmt(mx1)},{fmt(my1)} {fmt(mx2)},{fmt(my2)} {fmt(mx)},{fmt(my)}")
                cx, cy = px, py
            else:
                raise ValueError(f"Unsupported glyph command: {cmd!r} in {d[:60]}")
        return "".join(out)


# ---------------------------------------------------------------------------
# SVG primitive -> pathData & bounding box helpers
# ---------------------------------------------------------------------------

def rect_to_d_bbox(el: ET.Element) -> tuple[str, tuple[float, float, float, float]]:
    x = float(el.get("x", "0"))
    y = float(el.get("y", "0"))
    w = float(el.get("width", "0"))
    h = float(el.get("height", "0"))
    rx = float(el.get("rx", "0"))
    ry = float(el.get("ry", str(rx)))
    rx = min(rx, w / 2.0)
    ry = min(ry, h / 2.0)
    if rx <= 0 or ry <= 0:
        d = f"M{fmt(x)},{fmt(y)} H{fmt(x + w)} V{fmt(y + h)} H{fmt(x)} Z"
    else:
        d = (
            f"M{fmt(x + rx)},{fmt(y)} "
            f"H{fmt(x + w - rx)} "
            f"A{fmt(rx)},{fmt(ry)} 0 0 1 {fmt(x + w)},{fmt(y + ry)} "
            f"V{fmt(y + h - ry)} "
            f"A{fmt(rx)},{fmt(ry)} 0 0 1 {fmt(x + w - rx)},{fmt(y + h)} "
            f"H{fmt(x + rx)} "
            f"A{fmt(rx)},{fmt(ry)} 0 0 1 {fmt(x)},{fmt(y + h - ry)} "
            f"V{fmt(y + ry)} "
            f"A{fmt(rx)},{fmt(ry)} 0 0 1 {fmt(x + rx)},{fmt(y)} Z"
        )
    return d, (x, y, w, h)


def circle_to_d_bbox(el: ET.Element) -> tuple[str, tuple[float, float, float, float]]:
    cx = float(el.get("cx", "0"))
    cy = float(el.get("cy", "0"))
    r = float(el.get("r", "0"))
    d = (
        f"M{fmt(cx - r)},{fmt(cy)} "
        f"A{fmt(r)},{fmt(r)} 0 1 0 {fmt(cx + r)},{fmt(cy)} "
        f"A{fmt(r)},{fmt(r)} 0 1 0 {fmt(cx - r)},{fmt(cy)} Z"
    )
    return d, (cx - r, cy - r, 2 * r, 2 * r)


def line_to_d_bbox(el: ET.Element) -> tuple[str, tuple[float, float, float, float]]:
    x1, y1 = float(el.get("x1", "0")), float(el.get("y1", "0"))
    x2, y2 = float(el.get("x2", "0")), float(el.get("y2", "0"))
    d = f"M{fmt(x1)},{fmt(y1)} L{fmt(x2)},{fmt(y2)}"
    x0, y0 = min(x1, x2), min(y1, y2)
    return d, (x0, y0, abs(x2 - x1), abs(y2 - y1))


def polygon_to_d_bbox(el: ET.Element) -> tuple[str, tuple[float, float, float, float]]:
    nums = [float(n) for n in re.findall(r"[-+]?(?:\d+\.?\d*|\.\d+)", el.get("points", ""))]
    pts = list(zip(nums[0::2], nums[1::2]))
    d = "M" + " L".join(f"{fmt(x)},{fmt(y)}" for x, y in pts) + " Z"
    xs = [p[0] for p in pts]
    ys = [p[1] for p in pts]
    return d, (min(xs), min(ys), max(xs) - min(xs), max(ys) - min(ys))


def path_bbox(d: str) -> tuple[float, float, float, float]:
    """Conservative bounding box for path elements that receive objectBoundingBox gradients."""
    tokens = re.findall(r"[MLHVCSQTAZmlhvcsqtaz]|[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?", d)
    xs: list[float] = []
    ys: list[float] = []
    cx = cy = 0.0
    i = 0
    cmd = ""
    while i < len(tokens):
        t = tokens[i]
        if t.isalpha():
            cmd = t
            i += 1
            continue
        if cmd == "M":
            cx, cy = float(tokens[i]), float(tokens[i + 1])
            xs.append(cx); ys.append(cy); i += 2; cmd = "L"
        elif cmd in ("L", "T"):
            cx, cy = float(tokens[i]), float(tokens[i + 1])
            xs.append(cx); ys.append(cy); i += 2
        elif cmd == "H":
            cx = float(tokens[i]); xs.append(cx); i += 1
        elif cmd == "V":
            cy = float(tokens[i]); ys.append(cy); i += 1
        elif cmd == "C":
            for k in (0, 2, 4):
                xs.append(float(tokens[i + k])); ys.append(float(tokens[i + k + 1]))
            cx, cy = float(tokens[i + 4]), float(tokens[i + 5]); i += 6
        elif cmd in ("S", "Q"):
            for k in (0, 2):
                xs.append(float(tokens[i + k])); ys.append(float(tokens[i + k + 1]))
            cx, cy = float(tokens[i + 2]), float(tokens[i + 3]); i += 4
        elif cmd == "A":
            cx, cy = float(tokens[i + 5]), float(tokens[i + 6])
            xs.append(cx); ys.append(cy); i += 7
        else:
            i += 1
    if not xs:
        return (0.0, 0.0, 1.0, 1.0)
    return (min(xs), min(ys), max(xs) - min(xs), max(ys) - min(ys))


def parse_pct_or_float(val: str, default: float = 0.0) -> float:
    if val is None:
        return default
    val = val.strip()
    if val.endswith("%"):
        return float(val[:-1]) / 100.0
    return float(val)


def parse_transform(t: str) -> dict[str, float]:
    out: dict[str, float] = {}
    if not t:
        return out
    m = re.search(r"translate\(([^)]+)\)", t)
    if m:
        nums = [float(x) for x in re.findall(r"[-+]?(?:\d+\.?\d*|\.\d+)", m.group(1))]
        out["translateX"] = nums[0]
        out["translateY"] = nums[1] if len(nums) > 1 else 0.0
    m = re.search(r"scale\(([^)]+)\)", t)
    if m:
        nums = [float(x) for x in re.findall(r"[-+]?(?:\d+\.?\d*|\.\d+)", m.group(1))]
        out["scaleX"] = nums[0]
        out["scaleY"] = nums[1] if len(nums) > 1 else nums[0]
    m = re.search(r"rotate\(([^)]+)\)", t)
    if m:
        nums = [float(x) for x in re.findall(r"[-+]?(?:\d+\.?\d*|\.\d+)", m.group(1))]
        out["rotation"] = nums[0]
        if len(nums) >= 3:
            out["pivotX"] = nums[1]
            out["pivotY"] = nums[2]
    return out


# ---------------------------------------------------------------------------
# SVG -> Android VectorDrawable XML converter (scoped to our canonical art SVGs)
# ---------------------------------------------------------------------------

def svg_to_vectordrawable(
    svg_text: str,
    *,
    width_dp: int,
    height_dp: int,
    override_fill: str | None = None,
    badge_transform: bool = False,
    badge_bar_rect: tuple[float, float, float, float] | None = None,
    badge_bar_fill: str | None = None,
    badge_text_d: str | None = None,
    badge_text_fill: str | None = None,
    mono_cutout_badge: bool = False,
) -> str:
    root = ET.fromstring(svg_text)
    vb = [float(v) for v in root.get("viewBox", "0 0 108 108").split()]
    vw, vh = vb[2], vb[3]

    defs = root.find("svg:defs", NS)
    gradients: dict[str, ET.Element] = {}
    clip_paths: dict[str, str] = {}
    uses_aapt = False

    if defs is not None:
        for el in defs:
            tag = el.tag.split("}")[-1]
            eid = el.get("id", "")
            if tag in ("linearGradient", "radialGradient") and eid:
                gradients[eid] = el
            elif tag == "clipPath" and eid:
                p = el[0]
                ptag = p.tag.split("}")[-1]
                if ptag == "path":
                    clip_paths[eid] = normalize_d(p.get("d", ""))
                elif ptag == "circle":
                    clip_paths[eid] = circle_to_d_bbox(p)[0]
                elif ptag == "rect":
                    clip_paths[eid] = rect_to_d_bbox(p)[0]

    lines: list[str] = []

    def emit_gradient(grad_el: ET.Element, bbox: tuple[float, float, float, float], indent: str) -> None:
        nonlocal uses_aapt
        uses_aapt = True
        bx, by, bw, bh = bbox
        gtag = grad_el.tag.split("}")[-1]
        lines.append(f'{indent}<aapt:attr name="android:fillColor">')
        if gtag == "linearGradient":
            x1 = bx + parse_pct_or_float(grad_el.get("x1"), 0.0) * bw
            y1 = by + parse_pct_or_float(grad_el.get("y1"), 0.0) * bh
            x2 = bx + parse_pct_or_float(grad_el.get("x2"), 1.0) * bw
            y2 = by + parse_pct_or_float(grad_el.get("y2"), 0.0) * bh
            lines.append(f"{indent}    <gradient")
            lines.append(f'{indent}        android:type="linear"')
            lines.append(f'{indent}        android:startX="{fmt(x1)}"')
            lines.append(f'{indent}        android:startY="{fmt(y1)}"')
            lines.append(f'{indent}        android:endX="{fmt(x2)}"')
            lines.append(f'{indent}        android:endY="{fmt(y2)}">')
        else:
            cx = bx + parse_pct_or_float(grad_el.get("cx"), 0.5) * bw
            cy = by + parse_pct_or_float(grad_el.get("cy"), 0.5) * bh
            r = parse_pct_or_float(grad_el.get("r"), 0.5) * max(bw, bh)
            lines.append(f"{indent}    <gradient")
            lines.append(f'{indent}        android:type="radial"')
            lines.append(f'{indent}        android:centerX="{fmt(cx)}"')
            lines.append(f'{indent}        android:centerY="{fmt(cy)}"')
            lines.append(f'{indent}        android:gradientRadius="{fmt(r)}">')
        for stop in grad_el.findall("svg:stop", NS):
            off = parse_pct_or_float(stop.get("offset"), 0.0)
            scolor = stop.get("stop-color", "#000000")
            salpha = float(stop.get("stop-opacity", "1"))
            lines.append(
                f'{indent}        <item android:offset="{fmt(off)}" '
                f'android:color="{hex_with_opacity(scolor, salpha)}" />'
            )
        lines.append(f"{indent}    </gradient>")
        lines.append(f"{indent}</aapt:attr>")

    def emit_node(el: ET.Element, inherited: dict[str, str], indent: str) -> None:
        tag = el.tag.split("}")[-1]
        if tag == "defs":
            return

        # Merge inheritable presentation attributes
        style = dict(inherited)
        for attr in ("fill", "stroke", "stroke-width", "stroke-linecap", "stroke-linejoin", "fill-rule"):
            val = el.get(attr)
            if val is not None:
                style[attr] = val
        op = float(el.get("opacity", "1")) * float(inherited.get("_opacity", "1"))
        style["_opacity"] = str(op)

        if tag == "g":
            tf = parse_transform(el.get("transform", ""))
            clip_ref = el.get("clip-path", "")
            clip_id = re.search(r"url\(#([^)]+)\)", clip_ref).group(1) if "url(#" in clip_ref else None
            need_group = bool(tf or clip_id)
            child_indent = indent + "    " if need_group else indent
            if need_group:
                attrs = []
                for k in ("translateX", "translateY", "scaleX", "scaleY", "rotation", "pivotX", "pivotY"):
                    if k in tf:
                        attrs.append(f'android:{k}="{fmt(tf[k])}"')
                if attrs:
                    lines.append(f"{indent}<group")
                    for idx, a in enumerate(attrs):
                        end = ">" if idx == len(attrs) - 1 else ""
                        lines.append(f"{indent}    {a}{end}")
                else:
                    lines.append(f"{indent}<group>")
                if clip_id:
                    lines.append(f'{child_indent}<clip-path android:pathData="{clip_paths[clip_id]}" />')
            for child in el:
                emit_node(child, style, child_indent)
            if need_group:
                lines.append(f"{indent}</group>")
            return

        if tag == "path":
            d = normalize_d(el.get("d", ""))
            bbox = path_bbox(d)
        elif tag == "rect":
            d, bbox = rect_to_d_bbox(el)
        elif tag == "circle":
            d, bbox = circle_to_d_bbox(el)
        elif tag == "line":
            d, bbox = line_to_d_bbox(el)
        elif tag == "polygon":
            d, bbox = polygon_to_d_bbox(el)
        else:
            return

        tf = parse_transform(el.get("transform", ""))
        path_indent = indent + "    " if tf else indent
        if tf:
            attrs = [f'android:{k}="{fmt(v)}"' for k, v in tf.items()]
            lines.append(f"{indent}<group " + " ".join(attrs) + ">")

        fill = style.get("fill", "#000000")
        stroke = style.get("stroke")
        fill_rule = style.get("fill-rule", "nonzero")
        fill_alpha = float(el.get("fill-opacity", "1")) * op
        stroke_alpha = float(el.get("stroke-opacity", "1")) * op

        pattrs = [f'android:pathData="{d}"']
        grad_el = None
        if override_fill and fill != "none":
            pattrs.append(f'android:fillColor="{override_fill}"')
        elif fill.startswith("url(#"):
            gid = re.search(r"url\(#([^)]+)\)", fill).group(1)
            grad_el = gradients[gid]
        elif fill != "none":
            pattrs.append(f'android:fillColor="{hex_with_opacity(fill)}"')

        if fill != "none" and fill_alpha < 0.999 and grad_el is None:
            pattrs.append(f'android:fillAlpha="{fmt(fill_alpha)}"')
        if fill_rule == "evenodd":
            pattrs.append('android:fillType="evenOdd"')

        if stroke and stroke != "none":
            pattrs.append(f'android:strokeColor="{hex_with_opacity(stroke)}"')
            pattrs.append(f'android:strokeWidth="{style.get("stroke-width", "1")}"')
            if stroke_alpha < 0.999:
                pattrs.append(f'android:strokeAlpha="{fmt(stroke_alpha)}"')
            cap = style.get("stroke-linecap")
            if cap in ("round", "square"):
                pattrs.append(f'android:strokeLineCap="{cap}"')
            join = style.get("stroke-linejoin")
            if join in ("round", "bevel"):
                pattrs.append(f'android:strokeLineJoin="{join}"')

        if grad_el is not None:
            lines.append(f"{path_indent}<path")
            for a in pattrs[:-1]:
                lines.append(f"{path_indent}    {a}")
            lines.append(f"{path_indent}    {pattrs[-1]}>")
            emit_gradient(grad_el, bbox, path_indent + "    ")
            lines.append(f"{path_indent}</path>")
        else:
            lines.append(f"{path_indent}<path")
            for idx, a in enumerate(pattrs):
                end = " />" if idx == len(pattrs) - 1 else ""
                lines.append(f"{path_indent}    {a}{end}")

        if tf:
            lines.append(f"{indent}</group>")

    if badge_transform:
        tx = 54.0 * (1.0 - BADGE_ART_SCALE)
        if badge_bar_rect is not None:
            # Clip artwork above the bottom bar so monochrome cutout glyphs stay completely clean
            lines.append("    <group>")
            lines.append(
                f'        <clip-path android:pathData="M0,0 H{fmt(vw)} V{fmt(badge_bar_rect[1])} H0 Z" />'
            )
            lines.append(
                f'        <group android:translateX="{fmt(tx)}" '
                f'android:translateY="{fmt(BADGE_ART_TY)}" '
                f'android:scaleX="{fmt(BADGE_ART_SCALE)}" '
                f'android:scaleY="{fmt(BADGE_ART_SCALE)}">'
            )
            base_indent = "            "
        else:
            lines.append(
                f'    <group android:translateX="{fmt(tx)}" '
                f'android:translateY="{fmt(BADGE_ART_TY)}" '
                f'android:scaleX="{fmt(BADGE_ART_SCALE)}" '
                f'android:scaleY="{fmt(BADGE_ART_SCALE)}">'
            )
            base_indent = "        "
    else:
        base_indent = "    "

    for child in root:
        emit_node(child, {"_opacity": "1"}, base_indent)

    if badge_transform:
        if badge_bar_rect is not None:
            lines.append("        </group>")
            lines.append("    </group>")
        else:
            lines.append("    </group>")

    # Bottom Chrome Dev-style badge bar + outlined Google Sans glyphs
    if badge_bar_rect is not None and badge_text_d is not None:
        bx, by, bw, bh = badge_bar_rect
        bar_d = f"M{fmt(bx)},{fmt(by)} H{fmt(bx + bw)} V{fmt(by + bh)} H{fmt(bx)} Z"
        if mono_cutout_badge:
            # Combine bar rect + text outlines with evenOdd so text is truly transparent!
            lines.append("    <path")
            lines.append(f'        android:fillColor="{override_fill or "#FFFFFF"}"')
            lines.append('        android:fillType="evenOdd"')
            lines.append(f'        android:pathData="{bar_d} {badge_text_d}" />')
        else:
            lines.append("    <path")
            lines.append(f'        android:fillColor="{badge_bar_fill}"')
            lines.append(f'        android:pathData="{bar_d}" />')
            lines.append("    <path")
            lines.append(f'        android:fillColor="{badge_text_fill or "#FFFFFF"}"')
            lines.append(f'        android:pathData="{badge_text_d}" />')

    header = [
        '<?xml version="1.0" encoding="utf-8"?>',
        "<!-- Generated by scripts/generate-icons.py from art/*.svg. Do not edit by hand. -->",
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
    ]
    if uses_aapt:
        header.append('    xmlns:aapt="http://schemas.android.com/aapt"')
    header.extend([
        f'    android:width="{width_dp}dp"',
        f'    android:height="{height_dp}dp"',
        f'    android:viewportWidth="{fmt(vw)}"',
        f'    android:viewportHeight="{fmt(vh)}">',
    ])
    return "\n".join(header + lines + ["</vector>"]) + "\n"


def apply_color_variant(svg_text: str, spec: VariantSpec) -> str:
    s = svg_text
    if spec.body_stops:
        stops = "\n".join(
            f'      <stop offset="{off}" stop-color="{col}" />'
            for off, col in zip(("0%", "28%", "75%", "100%"), spec.body_stops)
        )
        s = re.sub(
            r'(<linearGradient id="orange-body"[^>]*>).*?(</linearGradient>)',
            rf"\1\n{stops}\n    \2",
            s,
            flags=re.S,
        )
    if spec.dial_stops:
        stops = "\n".join(
            f'      <stop offset="{off}" stop-color="{col}" />'
            for off, col in zip(("0%", "65%", "100%"), spec.dial_stops)
        )
        s = re.sub(
            r'(<radialGradient id="dial-grad"[^>]*>).*?(</radialGradient>)',
            rf"\1\n{stops}\n    \2",
            s,
            flags=re.S,
        )
    if spec.shadow_colors:
        for old_hex, new_hex in spec.shadow_colors.items():
            s = s.replace(old_hex, new_hex)
    return s


def export_store_pngs(color_svg_text: str) -> None:
    """Render 512x512 Play Store & Fastlane PNGs on #282828 with balanced full-bleed padding."""
    m = re.search(r"<svg[^>]*>(.*)</svg>", color_svg_text, re.S)
    assert m is not None
    inner = m.group(1)
    # Canonical SVG is sized for the 66dp adaptive safe zone inside 108dp.
    # Scale up ~1.34x around (54, 54) so it fills the 512x512 Play Store icon cleanly.
    zoom = 1.34
    tx = 54.0 * (1.0 - zoom)
    ty = 54.0 * (1.0 - zoom)
    store_svg = (
        '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="512" height="512">\n'
        f'  <rect x="0" y="0" width="108" height="108" fill="{BG_COLOR}" />\n'
        f'  <g transform="translate({fmt(tx)}, {fmt(ty)}) scale({fmt(zoom)})">\n'
        f"{inner}\n"
        "  </g>\n"
        "</svg>\n"
    )
    png_bytes = resvg_py.svg_to_bytes(store_svg, width=512, height=512)
    im = Image.open(io.BytesIO(png_bytes)).convert("RGBA")
    for dest in (
        REPO_ROOT / "wear" / "src" / "main" / "ic_launcher-playstore.png",
        REPO_ROOT / "fastlane" / "metadata" / "android" / "en-AU" / "images" / "icon.png",
    ):
        dest.parent.mkdir(parents=True, exist_ok=True)
        im.save(dest, format="PNG")
        print(f"Wrote {dest.relative_to(REPO_ROOT)} ({dest.stat().st_size} bytes)")


def write_file(path: pathlib.Path, content: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8", newline="\n")
    print(f"Wrote {path.relative_to(REPO_ROOT)} ({len(content)} bytes)")


def main() -> None:
    color_svg_base = COLOR_SVG.read_text(encoding="utf-8")
    mono_svg_base = MONO_SVG.read_text(encoding="utf-8")
    notif_svg_base = NOTIF_SVG.read_text(encoding="utf-8")
    outliner = GlyphOutliner(FONT_PATH)

    for spec in VARIANTS:
        res_dir = REPO_ROOT / "common" / "src" / spec.source_set / "res" / "drawable"
        has_badge = spec.badge_text is not None
        badge_rect = (0.0, BADGE_Y, 108.0, 108.0 - BADGE_Y) if has_badge else None
        text_d = (
            outliner.text_to_path_data(
                spec.badge_text,
                center_x=54.0,
                baseline_y=BADGE_TEXT_Y,
                font_size=spec.badge_font_size,
            )
            if has_badge
            else None
        )

        # Color adaptive foreground
        variant_color_svg = apply_color_variant(color_svg_base, spec)
        fg_xml = svg_to_vectordrawable(
            variant_color_svg,
            width_dp=108,
            height_dp=108,
            badge_transform=has_badge,
            badge_bar_rect=badge_rect,
            badge_bar_fill=spec.badge_bg,
            badge_text_d=text_d,
            badge_text_fill="#FFFFFF",
            mono_cutout_badge=False,
        )
        write_file(res_dir / "ic_launcher_foreground.xml", fg_xml)

        # Monochrome adaptive layer (white silhouette; Android 13+ applies theme tint)
        mono_xml = svg_to_vectordrawable(
            mono_svg_base,
            width_dp=108,
            height_dp=108,
            override_fill="@android:color/white",
            badge_transform=has_badge,
            badge_bar_rect=badge_rect,
            badge_text_d=text_d,
            mono_cutout_badge=True,
        )
        write_file(res_dir / "ic_launcher_monochrome.xml", mono_xml)

    # 24dp notification & complication icons (Wide A)
    notif_xml = svg_to_vectordrawable(
        notif_svg_base,
        width_dp=24,
        height_dp=24,
        override_fill="@android:color/white",
    )
    main_drawable = REPO_ROOT / "common" / "src" / "main" / "res" / "drawable"
    write_file(main_drawable / "ic_notification.xml", notif_xml)
    write_file(main_drawable / "ambient_tripwatch.xml", notif_xml)

    # 512x512 Play Store & Fastlane PNGs
    export_store_pngs(color_svg_base)


if __name__ == "__main__":
    main()
