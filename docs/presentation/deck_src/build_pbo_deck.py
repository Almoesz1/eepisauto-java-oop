#!/usr/bin/env python3
"""Inject compressed local assets and inline SVGs into slides.html, then build the final deck."""
import base64
import io
import pathlib
import subprocess
import sys
from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent.parent.parent
DECK_SRC = ROOT / "docs" / "presentation" / "deck_src"
ASSETS = ROOT / "docs" / "presentation" / "assets"
GENERATED = ASSETS / "generated"
OUT_HTML = ROOT / "docs" / "presentation" / "PBO_Fitur_OOP_Deck.html"
SKILL_BUILD = pathlib.Path("/home/rrzaalii/.gemini/config/skills/html-deck-design/scripts/build_deck.py")


def to_webp_data_uri(img_path: pathlib.Path, max_width: int = 1280, quality: int = 84) -> str:
    im = Image.open(img_path).convert("RGB")
    if im.width > max_width:
        h = int(im.height * (max_width / im.width))
        im = im.resize((max_width, h), Image.LANCZOS)
    buf = io.BytesIO()
    im.save(buf, format="WEBP", quality=quality, method=6)
    raw = buf.getvalue()
    print(f"encoded {img_path.name} -> {len(raw)/1024:.1f} KB WebP")
    b64 = base64.b64encode(raw).decode("ascii")
    return f"data:image/webp;base64,{b64}"


def load_inline_svg(svg_path: pathlib.Path) -> str:
    txt = svg_path.read_text(encoding="utf-8").strip()
    if txt.startswith("<?xml"):
        txt = txt.split("?>", 1)[1].strip()
    return txt


def to_svg_data_uri(svg_path: pathlib.Path) -> str:
    raw = svg_path.read_bytes()
    b64 = base64.b64encode(raw).decode("ascii")
    print(f"encoded {svg_path.name} -> {len(raw)/1024:.1f} KB SVG")
    return f"data:image/svg+xml;base64,{b64}"


def main():
    template = (DECK_SRC / "slides.template.html").read_text(encoding="utf-8")

    replacements = {
        "{{IMG_HERO_CAR}}": to_webp_data_uri(GENERATED / "nb_hero_car.png", max_width=1200, quality=86),
        "{{IMG_CAR_GAS}}": to_webp_data_uri(GENERATED / "nb_car_gas.png", max_width=1200, quality=86),
        "{{IMG_CAR_SUPERCAR}}": to_webp_data_uri(GENERATED / "nb_car_supercar.png", max_width=1200, quality=86),
        "{{IMG_CAR_HYBRID}}": to_webp_data_uri(GENERATED / "nb_car_hybrid.png", max_width=1200, quality=86),
        "{{IMG_CAR_DIESEL}}": to_webp_data_uri(GENERATED / "nb_car_diesel.png", max_width=1200, quality=86),
        "{{IMG_CAR_HYDROGEN}}": to_webp_data_uri(GENERATED / "nb_car_hydrogen.png", max_width=1200, quality=86),
        "{{IMG_USER_VIP}}": to_svg_data_uri(GENERATED / "user_vip_cards.svg"),
        "{{IMG_SECURITY_VAULT}}": to_webp_data_uri(GENERATED / "Security.jpg", max_width=1200, quality=88),
        "{{IMG_POLYMORPHISM}}": to_svg_data_uri(GENERATED / "polymorphism_hero.svg"),
        "{{IMG_PROBLEM}}": to_webp_data_uri(GENERATED / "nb_problem_dealership.png", max_width=1000, quality=85),
        "{{IMG_FLEET}}": to_webp_data_uri(GENERATED / "nb_fleet_lineup.png", max_width=1200, quality=85),
        "{{IMG_TEST_DRIVE_3D}}": to_webp_data_uri(GENERATED / "nb_test_drive_2d.png", max_width=800, quality=85),
        "{{IMG_ENGINE}}": to_webp_data_uri(GENERATED / "nb_service_engine.png", max_width=1000, quality=85),
        "{{IMG_SHOWROOM}}": to_webp_data_uri(ASSETS / "01_showroom.png", max_width=1200, quality=85),
        "{{IMG_CHECKOUT}}": to_webp_data_uri(ASSETS / "02_checkout_promo.png", max_width=1200, quality=85),
        "{{IMG_TEST_DRIVE}}": to_webp_data_uri(ASSETS / "03_test_drive.png", max_width=1200, quality=85),
        "{{IMG_PORTOFOLIO}}": to_webp_data_uri(ASSETS / "04_portofolio_pajak.png", max_width=1200, quality=85),
        "{{IMG_SERVIS}}": to_webp_data_uri(ASSETS / "05_servis.png", max_width=1200, quality=85),
        "{{IMG_ADMIN}}": to_webp_data_uri(ASSETS / "06_admin_audit.png", max_width=1200, quality=85),
        "{{SVG_ARCH}}": load_inline_svg(GENERATED / "arch_4_layers.svg"),
        "{{SVG_UML}}": load_inline_svg(GENERATED / "uml_overview.svg"),
    }

    for key, val in replacements.items():
        if key not in template:
            sys.exit(f"missing placeholder in template: {key}")
        template = template.replace(key, val)

    slides_html = DECK_SRC / "slides.html"
    slides_html.write_text(template, encoding="utf-8")

    cmd = [
        sys.executable,
        str(SKILL_BUILD),
        "--slides",
        str(slides_html),
        "--style",
        "corporate",
        "--lang",
        "id",
        "--title",
        "EEPIS Auto VIP Dealership v3.1 — Presentasi UAS PBO",
        "--extra-css",
        str(DECK_SRC / "extra.css"),
        "--out",
        str(OUT_HTML),
    ]
    subprocess.run(cmd, check=True)


if __name__ == "__main__":
    main()
