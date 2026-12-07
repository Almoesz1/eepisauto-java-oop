#!/usr/bin/env python3
"""Generate camera-style zoomed object-focus renders with Gaussian bokeh from nb_fleet_lineup.png."""

from pathlib import Path
import math
import numpy as np
from PIL import Image, ImageFilter

ROOT = Path(__file__).resolve().parents[1]
GENERATED = ROOT / "assets" / "generated"
SRC_PATH = GENERATED / "nb_fleet_lineup.png"

OUT_W, OUT_H = 1200, 900
PAD = 240

# (output_filename, cx, cy, crop_w, rx_src, ry_src, angle_deg)
# Coordinates are in original 1376x768 image space; rx_src/ry_src are sharp core half-axes.
CAR_SPECS = [
    ("nb_car_gas.png", 392, 386, 496, 152, 62, -32.5),
    ("nb_car_hybrid.png", 604, 398, 512, 156, 70, -34.0),
    ("nb_car_diesel.png", 802, 390, 520, 158, 76, -35.0),
    ("nb_car_hydrogen.png", 1004, 436, 504, 154, 66, -31.0),
    ("nb_car_supercar.png", 1202, 450, 504, 162, 74, -32.5),
]


def pad_studio(im: Image.Image, pad: int) -> Image.Image:
    """Pad clean studio background seamlessly using averaged border strips."""
    arr = np.array(im, dtype=np.float32)
    h, w, c = arr.shape
    out = np.zeros((h + 2 * pad, w + 2 * pad, c), dtype=np.float32)
    out[pad:pad + h, pad:pad + w] = arr

    top_strip = arr[:16].mean(axis=0, keepdims=True)
    bot_strip = arr[-16:].mean(axis=0, keepdims=True)
    out[:pad, pad:pad + w] = top_strip
    out[pad + h:, pad:pad + w] = bot_strip

    left_strip = out[:, pad:pad + 16].mean(axis=1, keepdims=True)
    right_strip = out[:, pad + w - 16:pad + w].mean(axis=1, keepdims=True)
    out[:, :pad] = left_strip
    out[:, pad + w:] = right_strip

    padded = Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), "RGB")
    blurred = padded.filter(ImageFilter.GaussianBlur(radius=18))
    b_arr = np.array(blurred, dtype=np.uint8)
    # Keep original sharp interior intact; use smoothed extension outside border
    b_arr[pad:pad + h, pad:pad + w] = arr.astype(np.uint8)
    return Image.fromarray(b_arr, "RGB")


def make_dof_crop(
    padded: Image.Image,
    cx: float,
    cy: float,
    crop_w: int,
    rx_src: float,
    ry_src: float,
    angle_deg: float,
) -> Image.Image:
    """Create zoomed 4:3 crop with sharp subject and Gaussian optical bokeh surround."""
    crop_h = round(crop_w * 3 / 4)
    left = round(cx + PAD - crop_w / 2)
    top = round(cy + PAD - crop_h / 2)
    box = (left, top, left + crop_w, top + crop_h)

    cropped = padded.crop(box).resize((OUT_W, OUT_H), Image.Resampling.LANCZOS)
    sharp = cropped.filter(ImageFilter.UnsharpMask(radius=1.4, percent=105, threshold=2))
    mid_blur = cropped.filter(ImageFilter.GaussianBlur(radius=9))
    far_blur = cropped.filter(ImageFilter.GaussianBlur(radius=22))

    scale_x = OUT_W / crop_w
    scale_y = OUT_H / crop_h
    cx_out = (cx + PAD - left) * scale_x
    cy_out = (cy + PAD - top) * scale_y
    rx = rx_src * scale_x
    ry = ry_src * scale_y

    yy, xx = np.mgrid[0:OUT_H, 0:OUT_W].astype(np.float32)
    dx = xx - cx_out
    dy = yy - cy_out
    th = math.radians(angle_deg)
    cos_t, sin_t = math.cos(th), math.sin(th)
    u = dx * cos_t + dy * sin_t
    v = -dx * sin_t + dy * cos_t

    d_norm = ((np.abs(u) / rx) ** 2.6 + (np.abs(v) / ry) ** 2.6) ** (1.0 / 2.6)

    # Smooth two-stage optical falloff: sharp car -> mid blur -> creamy bokeh
    sharp_mask_raw = np.clip((1.06 - d_norm) / 0.22, 0.0, 1.0)
    mid_mask_raw = np.clip((1.34 - d_norm) / 0.34, 0.0, 1.0)

    sharp_mask = Image.fromarray((sharp_mask_raw * 255).astype(np.uint8), "L").filter(
        ImageFilter.GaussianBlur(radius=18)
    )
    mid_mask = Image.fromarray((mid_mask_raw * 255).astype(np.uint8), "L").filter(
        ImageFilter.GaussianBlur(radius=26)
    )

    stage1 = Image.composite(mid_blur, far_blur, mid_mask)
    return Image.composite(sharp, stage1, sharp_mask)


def main() -> None:
    src = Image.open(SRC_PATH).convert("RGB")
    padded = pad_studio(src, PAD)
    for fname, cx, cy, crop_w, rx, ry, angle in CAR_SPECS:
        out_img = make_dof_crop(padded, cx, cy, crop_w, rx, ry, angle)
        out_path = GENERATED / fname
        out_img.save(out_path, "PNG", optimize=True)
        print(f"wrote {out_path.name} ({out_img.size[0]}x{out_img.size[1]})")


if __name__ == "__main__":
    main()
