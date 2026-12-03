"""
Academic Presentation Generator — EEPIS Auto VIP Dealership v3.1
Follows the `academic-pptx` skill standards:
- Structured Argument mode (Situation / Complication / Resolution)
- White content slides + Dark Navy (#1F4E79) Title & Conclusions sandwich
- Single sans-serif typeface (Arial), >= 20 pt body text, max ~40 words/slide
- Action titles on every content slide (Ghost Deck Test compliant)
- Left exhibit + Right interpretive takeaways + Yellow "So What" callout
- No decorative icons, no title accent lines, no gradients
- Full approachable Indonesian speaker notes embedded on every slide
"""

import os
import tempfile
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np

from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE

# ---------------------------------------------------------------------------
# Academic Design Tokens (Strictly 3 colors + neutrals)
# ---------------------------------------------------------------------------
W_IN = 13.333
H_IN = 7.5
MARGIN = 0.65

FONT_FACE = "Arial"

C_WHITE      = RGBColor(0xFF, 0xFF, 0xFF)
C_PRIMARY    = RGBColor(0x1F, 0x4E, 0x79)  # Dark Navy
C_ACCENT     = RGBColor(0x2E, 0x75, 0xB6)  # Mid-Blue
C_SOFT_BLUE  = RGBColor(0xEB, 0xF3, 0xFA)  # Soft Callout Fill
C_SUB_LIGHT  = RGBColor(0xC6, 0xDB, 0xEF)  # Light text on dark navy
C_BODY       = RGBColor(0x2D, 0x2D, 0x2D)  # Near-black
C_MUTED      = RGBColor(0x66, 0x66, 0x66)  # Gray captions & citations
C_BORDER     = RGBColor(0xD0, 0xD7, 0xDE)  # Light neutral border
C_SURFACE    = RGBColor(0xF6, 0xF8, 0xFA)  # Subtle neutral panel fill
C_HL_FILL    = RGBColor(0xFF, 0xF2, 0xCC)  # Yellow "So What" highlight fill
C_HL_BORDER  = RGBColor(0xD6, 0xB6, 0x56)  # Yellow callout border
C_HL_TEXT    = RGBColor(0x6B, 0x47, 0x00)  # Dark amber text

OUTPUT_PPTX = "EEPIS_Auto_VIP_Dealership_v3_Academic.pptx"


# ---------------------------------------------------------------------------
# Low-level Slide Helpers
# ---------------------------------------------------------------------------
def set_bg(slide, color):
    bg = slide.background
    fill = bg.fill
    fill.solid()
    fill.fore_color.rgb = color


def add_notes(slide, text):
    notes_slide = slide.notes_slide
    tf = notes_slide.notes_text_frame
    tf.text = text.strip()


def add_textbox(slide, x, y, w, h, text, size=20, bold=False, italic=False,
                color=C_BODY, align=PP_ALIGN.LEFT, valign=MSO_ANCHOR.TOP):
    box = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = box.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = valign
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = Inches(0.03)
    p = tf.paragraphs[0]
    p.alignment = align
    run = p.add_run()
    run.text = text
    run.font.name = FONT_FACE
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.italic = italic
    run.font.color.rgb = color
    return box


def add_action_title(slide, title, appendix_label=None):
    top_y = 0.42
    if appendix_label:
        add_textbox(slide, MARGIN, 0.22, W_IN - 2 * MARGIN, 0.32,
                    appendix_label, size=14, italic=True, color=C_MUTED)
        top_y = 0.52
    add_textbox(slide, MARGIN, top_y, W_IN - 2 * MARGIN, 1.05,
                title, size=24, bold=True, color=C_PRIMARY, align=PP_ALIGN.LEFT)


def add_footer(slide, citation, slide_num):
    add_textbox(slide, MARGIN, 6.86, 10.6, 0.38,
                citation, size=12.5, color=C_MUTED, align=PP_ALIGN.LEFT)
    add_textbox(slide, W_IN - MARGIN - 1.0, 6.86, 1.0, 0.38,
                str(slide_num), size=12.5, color=C_MUTED, align=PP_ALIGN.RIGHT)


def add_rect(slide, x, y, w, h, fill_color, border_color=None, border_pt=1.0, rounded=False):
    shape_type = MSO_SHAPE.ROUNDED_RECTANGLE if rounded else MSO_SHAPE.RECTANGLE
    shp = slide.shapes.add_shape(shape_type, Inches(x), Inches(y), Inches(w), Inches(h))
    shp.fill.solid()
    shp.fill.fore_color.rgb = fill_color
    if border_color is not None:
        shp.line.color.rgb = border_color
        shp.line.width = Pt(border_pt)
    else:
        shp.line.fill.background()
    if rounded and hasattr(shp, "adjustments") and len(shp.adjustments) > 0:
        shp.adjustments[0] = 0.06
    return shp


def add_so_what(slide, x, y, w, h, text):
    shp = add_rect(slide, x, y, w, h, C_HL_FILL, C_HL_BORDER, border_pt=1.2, rounded=True)
    tf = shp.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    tf.margin_left = Inches(0.16)
    tf.margin_right = Inches(0.16)
    tf.margin_top = Inches(0.06)
    tf.margin_bottom = Inches(0.06)
    p = tf.paragraphs[0]
    p.alignment = PP_ALIGN.LEFT
    r1 = p.add_run()
    r1.text = "Inti Temuan: "
    r1.font.name = FONT_FACE
    r1.font.size = Pt(15)
    r1.font.bold = True
    r1.font.color.rgb = C_HL_TEXT
    r2 = p.add_run()
    r2.text = text
    r2.font.name = FONT_FACE
    r2.font.size = Pt(15)
    r2.font.bold = False
    r2.font.color.rgb = C_HL_TEXT
    return shp


def add_bullets(slide, x, y, w, h, items, header=None, body_size=20, space_after=14):
    cur_y = y
    if header:
        add_textbox(slide, x, cur_y, w, 0.42, header, size=20, bold=True, color=C_ACCENT)
        cur_y += 0.46
    box = slide.shapes.add_textbox(Inches(x), Inches(cur_y), Inches(w), Inches(h - (cur_y - y)))
    tf = box.text_frame
    tf.word_wrap = True
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = Inches(0.02)

    for idx, item in enumerate(items):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.alignment = PP_ALIGN.LEFT
        p.space_after = Pt(space_after)
        p.line_spacing = 1.18

        if isinstance(item, tuple):
            lead, rest = item
            r0 = p.add_run()
            r0.text = "•  " + lead + " "
            r0.font.name = FONT_FACE
            r0.font.size = Pt(body_size)
            r0.font.bold = True
            r0.font.color.rgb = C_BODY

            r1 = p.add_run()
            r1.text = rest
            r1.font.name = FONT_FACE
            r1.font.size = Pt(body_size)
            r1.font.bold = False
            r1.font.color.rgb = C_BODY
        else:
            r0 = p.add_run()
            r0.text = "•  " + item
            r0.font.name = FONT_FACE
            r0.font.size = Pt(body_size)
            r0.font.color.rgb = C_BODY
    return box


def add_styled_table(slide, x, y, w, h, headers, rows, col_widths=None, font_size=14,
                     highlight_rows=None):
    highlight_rows = set(highlight_rows or [])
    n_rows = len(rows) + 1
    n_cols = len(headers)
    table_shape = slide.shapes.add_table(n_rows, n_cols, Inches(x), Inches(y), Inches(w), Inches(h))
    table = table_shape.table

    if col_widths:
        for i, cw in enumerate(col_widths):
            table.columns[i].width = Inches(cw)

    # Header row
    for c_idx, head in enumerate(headers):
        cell = table.cell(0, c_idx)
        cell.fill.solid()
        cell.fill.fore_color.rgb = C_PRIMARY
        cell.vertical_anchor = MSO_ANCHOR.MIDDLE
        cell.margin_left = Inches(0.10)
        cell.margin_right = Inches(0.10)
        cell.margin_top = Inches(0.06)
        cell.margin_bottom = Inches(0.06)
        p = cell.text_frame.paragraphs[0]
        p.alignment = PP_ALIGN.LEFT
        r = p.add_run()
        r.text = head
        r.font.name = FONT_FACE
        r.font.size = Pt(font_size)
        r.font.bold = True
        r.font.color.rgb = C_WHITE

    # Data rows
    for r_idx, row in enumerate(rows):
        is_hl = r_idx in highlight_rows
        bg_col = C_HL_FILL if is_hl else (C_WHITE if r_idx % 2 == 0 else C_SURFACE)
        for c_idx, val in enumerate(row):
            cell = table.cell(r_idx + 1, c_idx)
            cell.fill.solid()
            cell.fill.fore_color.rgb = bg_col
            cell.vertical_anchor = MSO_ANCHOR.MIDDLE
            cell.margin_left = Inches(0.10)
            cell.margin_right = Inches(0.10)
            cell.margin_top = Inches(0.05)
            cell.margin_bottom = Inches(0.05)
            p = cell.text_frame.paragraphs[0]
            p.alignment = PP_ALIGN.LEFT
            r = p.add_run()
            r.text = val
            r.font.name = FONT_FACE
            r.font.size = Pt(font_size)
            r.font.bold = (c_idx == 0) or is_hl
            r.font.color.rgb = C_HL_TEXT if is_hl else C_BODY
    return table_shape


def add_code_panel(slide, x, y, w, h, title, code_lines, font_size=14.5):
    add_rect(slide, x, y, w, h, C_SURFACE, C_BORDER, border_pt=1.0, rounded=True)
    # Top label bar inside panel
    add_rect(slide, x, y, w, 0.42, C_PRIMARY, None, rounded=False)
    add_textbox(slide, x + 0.16, y + 0.06, w - 0.32, 0.32,
                title, size=14, bold=True, color=C_WHITE)

    box = slide.shapes.add_textbox(Inches(x + 0.18), Inches(y + 0.52), Inches(w - 0.36), Inches(h - 0.60))
    tf = box.text_frame
    tf.word_wrap = True
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = Inches(0.02)
    for idx, line in enumerate(code_lines):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.space_after = Pt(3)
        p.line_spacing = 1.15
        r = p.add_run()
        r.text = line
        r.font.name = FONT_FACE
        r.font.size = Pt(font_size)
        is_comment = line.strip().startswith("//")
        r.font.italic = is_comment
        r.font.bold = ("public " in line or "throw " in line) and not is_comment
        r.font.color.rgb = C_MUTED if is_comment else C_BODY


# ---------------------------------------------------------------------------
# Matplotlib High-DPI Exhibit Generator (Slide 9: Polymorphism Comparison)
# ---------------------------------------------------------------------------
def build_polymorphism_chart(tmp_dir):
    out_path = os.path.join(tmp_dir, "polymorphism_chart.png")

    labels = ["Hidrogen\n(FCEV)", "Listrik\n(EV)", "Hybrid\n(PHEV)", "Bensin\n(ICE)", "Diesel\n(4x4)", "Supercar\n(Track)"]
    tax_rates = [3, 5, 8, 11, 11, 15]
    service_costs = [2.2, 1.8, 2.9, 2.5, 2.75, 5.5]

    plt.rcParams["font.family"] = "sans-serif"
    plt.rcParams["font.sans-serif"] = ["DejaVu Sans", "Arial"]

    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 4.4), dpi=300)
    fig.patch.set_facecolor("white")

    y = np.arange(len(labels))
    bar_colors_tax = ["#2E75B6", "#2E75B6", "#2E75B6", "#2E75B6", "#2E75B6", "#1F4E79"]
    bar_colors_srv = ["#2E75B6", "#1F4E79", "#2E75B6", "#2E75B6", "#2E75B6", "#1F4E79"]

    # Panel 1: Tax Rate (%)
    bars1 = ax1.barh(y, tax_rates, color=bar_colors_tax, height=0.58)
    ax1.set_yticks(y)
    ax1.set_yticklabels(labels, fontsize=11.5, color="#2D2D2D", fontweight="bold")
    ax1.invert_yaxis()
    ax1.set_xlim(0, 19)
    ax1.set_xlabel("Tarif Pajak (%)", fontsize=11.5, color="#444444", fontweight="bold")
    ax1.set_title("ITaxable.getTaxRate()", fontsize=12.5, color="#1F4E79", fontweight="bold", pad=10)
    ax1.spines["top"].set_visible(False)
    ax1.spines["right"].set_visible(False)
    ax1.spines["left"].set_color("#CCCCCC")
    ax1.spines["bottom"].set_color("#CCCCCC")
    ax1.grid(axis="x", linestyle="--", alpha=0.35, color="#AAAAAA")
    ax1.set_axisbelow(True)
    for bar, val in zip(bars1, tax_rates):
        ax1.text(val + 0.45, bar.get_y() + bar.get_height() / 2, f"{val}%",
                 va="center", ha="left", fontsize=11, fontweight="bold", color="#1F4E79")

    # Panel 2: Base Service Cost (Juta Rp)
    bars2 = ax2.barh(y, service_costs, color=bar_colors_srv, height=0.58)
    ax2.set_yticks(y)
    ax2.set_yticklabels([""] * len(labels))
    ax2.invert_yaxis()
    ax2.set_xlim(0, 7.0)
    ax2.set_xlabel("Biaya Servis Dasar (Rp Juta)", fontsize=11.5, color="#444444", fontweight="bold")
    ax2.set_title("IServiceable.calculateBaseServiceCost()", fontsize=12.5, color="#1F4E79", fontweight="bold", pad=10)
    ax2.spines["top"].set_visible(False)
    ax2.spines["right"].set_visible(False)
    ax2.spines["left"].set_color("#CCCCCC")
    ax2.spines["bottom"].set_color("#CCCCCC")
    ax2.grid(axis="x", linestyle="--", alpha=0.35, color="#AAAAAA")
    ax2.set_axisbelow(True)
    for bar, val in zip(bars2, service_costs):
        ax2.text(val + 0.14, bar.get_y() + bar.get_height() / 2, f"Rp {val:.2g} Jt",
                 va="center", ha="left", fontsize=11, fontweight="bold", color="#1F4E79")

    plt.tight_layout(pad=1.3)
    fig.savefig(out_path, dpi=300, facecolor="white")
    plt.close(fig)
    return out_path


# ---------------------------------------------------------------------------
# Main Deck Construction
# ---------------------------------------------------------------------------
def build_deck():
    prs = Presentation()
    prs.slide_width = Inches(W_IN)
    prs.slide_height = Inches(H_IN)
    blank = prs.slide_layouts[6]

    tmp_dir = tempfile.mkdtemp(prefix="eepis_pptx_")
    poly_chart = build_polymorphism_chart(tmp_dir)

    # =========================================================================
    # SLIDE 1: TITLE SLIDE (Dark Navy Treatment)
    # =========================================================================
    s1 = prs.slides.add_slide(blank)
    set_bg(s1, C_PRIMARY)

    add_textbox(
        s1, 0.85, 1.45, 11.6, 2.2,
        "Membangun Sistem Dealer Otomotif Multi-Kendaraan\nyang Aman dan Mudah Diperluas Melalui\nArsitektur Object-Oriented Programming (OOP)",
        size=34, bold=True, color=C_WHITE
    )
    add_textbox(
        s1, 0.85, 3.85, 11.6, 0.55,
        "Studi Kasus Implementasi: EEPIS Auto VIP Dealership v3.1  (Java 11 & JavaFX 21)",
        size=20, bold=False, color=C_SUB_LIGHT
    )
    add_rect(s1, 0.85, 4.55, 2.6, 0.05, C_ACCENT)
    add_textbox(
        s1, 0.85, 4.82, 11.6, 1.1,
        "Mustofa Barakbah (3125600065)  ·  Reza Ali Muhammad (3125600061)\n"
        "Kelompok 3 — 1 D4 IT C, Teknik Informatika\n"
        "Politeknik Elektronika Negeri Surabaya (PENS)  ·  2026",
        size=17, color=C_WHITE
    )
    add_notes(s1, (
        "Selamat pagi/siang Bapak/Ibu Dosen dan teman-teman. Kami dari Kelompok 3 akan memaparkan "
        "bagaimana seluruh prinsip Object-Oriented Programming kami terapkan secara nyata pada "
        "aplikasi desktop EEPIS Auto VIP Dealership versi 3.1."
    ))

    # =========================================================================
    # SLIDE 2: KONTEKS PRODUK & FITUR UTAMA (Situation)
    # =========================================================================
    s2 = prs.slides.add_slide(blank)
    set_bg(s2, C_WHITE)
    add_action_title(
        s2,
        "EEPIS Auto VIP Dealership v3.1 menyatukan katalog 30 mobil, transaksi VIP,\npurna jual, admin dealer, dan Test Drive 60 FPS dalam satu platform"
    )

    # Left Exhibit: Structured 2-Role Feature Map
    add_rect(s2, MARGIN, 1.65, 7.15, 3.95, C_SURFACE, C_BORDER, rounded=True)
    add_textbox(s2, MARGIN + 0.22, 1.80, 6.7, 0.4,
                "Peta Ekosistem Fitur Aplikasi (8 Modul Terpadu)", size=17, bold=True, color=C_PRIMARY)

    # Customer box
    add_rect(s2, MARGIN + 0.22, 2.30, 4.15, 3.05, C_WHITE, C_ACCENT, border_pt=1.5, rounded=True)
    add_textbox(s2, MARGIN + 0.36, 2.40, 3.85, 0.36,
                "Peran 1: Pelanggan VIP (7 Modul)", size=15.5, bold=True, color=C_ACCENT)
    add_textbox(
        s2, MARGIN + 0.36, 2.80, 3.85, 2.45,
        "1. Showroom (30 unit CSV, filter & sort)\n"
        "2. Mini-Game Test Drive 2D (60 FPS)\n"
        "3. Portofolio Garasi & Grafik Aset\n"
        "4. Servis Berkala (3 paket perawatan)\n"
        "5. Kalkulasi Pajak Polimorfis\n"
        "6. Trade-In (jual kembali otomatis)\n"
        "7. Riwayat Faktur & VIP Lounge",
        size=14.5, color=C_BODY
    )

    # Admin box
    add_rect(s2, MARGIN + 4.55, 2.30, 2.40, 3.05, C_WHITE, C_PRIMARY, border_pt=1.5, rounded=True)
    add_textbox(s2, MARGIN + 4.68, 2.40, 2.15, 0.55,
                "Peran 2: Staff Admin\n(Manajemen Dealer)", size=15.5, bold=True, color=C_PRIMARY)
    add_textbox(
        s2, MARGIN + 4.68, 3.05, 2.15, 2.15,
        "1. Restock stok fisik\n   (+1 / +5 unit)\n"
        "2. Tambah mobil baru\n   ke 6 kategori\n"
        "3. Pantau omzet dari\n   AuditLogService",
        size=15, color=C_BODY
    )

    add_so_what(s2, MARGIN, 5.76, 7.15, 0.80,
                "1 aplikasi JavaFX, 2 peran pengguna, 6 tipe penggerak mobil, dan 30 unit nyata dari dataset CSV.")

    # Right Takeaways
    add_bullets(
        s2, 8.10, 1.65, 4.58, 4.9,
        header="Ringkasan Produk",
        items=[
            ("Tujuan:", "Menyimulasikan operasional dealer mobil mewah secara terukur, aman, dan interaktif."),
            ("Alur Pelanggan:", "Pilih mobil, uji coba di lintasan 2D, beli dengan diskon/promo, lalu kelola aset."),
            ("Alur Operasional:", "Admin dapat berganti akun langsung untuk mengisi ulang stok dan memantau pendapatan.")
        ],
        body_size=20
    )
    add_footer(s2, "Sumber kode: App.java, primary.fxml, src/main/resources/data/vehicles.csv", 2)
    add_notes(s2, (
        "EEPIS Auto VIP Dealership adalah aplikasi manajemen dealer mobil modern berbasis JavaFX. "
        "Tujuannya bukan sekadar menampilkan katalog, tapi menyimulasikan alur bisnis dealer secara penuh: "
        "pelanggan bisa menelusuri 30 mobil nyata dari BYD Dolphin sampai Lamborghini Huracan, "
        "menjajal akselerasinya lewat mini-game Test Drive 60 FPS, membeli dengan diskon tier VIP atau kode promo, "
        "mengurus servis dan pajak, hingga menjual kembali unit lewat Trade-In. "
        "Ada juga mode Staff Admin untuk menambah stok dan mendaftarkan unit baru."
    ))

    # =========================================================================
    # SLIDE 3: PERTANYAAN DESAIN (Complication / Research Question)
    # =========================================================================
    s3 = prs.slides.add_slide(blank)
    set_bg(s3, C_WHITE)
    add_action_title(
        s3,
        "Pertanyaan Desain: bagaimana membangun dealer multi-kendaraan yang aman\nsecara finansial dan mudah diperluas tanpa membongkar kode inti?"
    )

    # Prominent Callout Box
    qbox = add_rect(s3, 1.35, 1.85, 10.63, 2.05, C_SOFT_BLUE, C_ACCENT, border_pt=2.0, rounded=True)
    tf = qbox.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    tf.margin_left = Inches(0.45)
    tf.margin_right = Inches(0.45)
    p = tf.paragraphs[0]
    p.alignment = PP_ALIGN.CENTER
    r = p.add_run()
    r.text = (
        "\"Bagaimana menyusun arsitektur OOP agar aturan pajak, servis, depresiasi, dan fisika\n"
        "dari 6 jenis kendaraan yang berbeda tetap konsisten, saldo pelanggan tidak bisa dibobol,\n"
        "dan penambahan jenis mobil baru tidak memicu rantai if-else di UI maupun game engine?\""
    )
    r.font.name = FONT_FACE
    r.font.size = Pt(21)
    r.font.bold = True
    r.font.color.rgb = C_PRIMARY

    # Two concise columns below: Complication vs Resolution
    add_bullets(
        s3, MARGIN, 4.25, 5.8, 2.3,
        header="Masalah Pendekatan Prosedural",
        items=[
            ("Data terbuka:", "Saldo dan garasi mudah dimodifikasi langsung dari controller."),
            ("Rantai if-else:", "Menambah 1 tipe mobil memaksa ubah kode di UI, pajak, servis, dan game.")
        ],
        body_size=20
    )
    add_bullets(
        s3, 6.85, 4.25, 5.8, 2.3,
        header="Jawaban Arsitektur OOP v3.1",
        items=[
            ("Enkapsulasi ketat:", "Validasi terpusat di BankAccount, Garage, dan Custom Exception."),
            ("Polimorfisme & Pola Desain:", "9 package MVC, 7 interface, 4 Design Pattern, dan 0 instanceof.")
        ],
        body_size=20
    )
    add_footer(s3, "Kerangka argumen: Situation–Complication–Resolution (SCR)", 3)
    add_notes(s3, (
        "Kenapa proyek ini butuh arsitektur OOP yang disiplin? Di dunia nyata, tiap tipe mobil punya aturan berbeda: "
        "mobil hidrogen pajaknya 3%, listrik 5% tanpa ganti oli, sedangkan supercar pajaknya 15% dengan servis khusus sirkuit. "
        "Kalau semua itu ditulis prosedural dengan if-else di controller, kode cepat berantakan dan saldo rawan negatif. "
        "Pertanyaan inilah yang menjadi fondasi seluruh desain kelas di EEPIS Auto v3.1."
    ))

    # =========================================================================
    # SLIDE 4: ARSITEKTUR 9 PACKAGE & CLASS/OBJECT (Methods)
    # =========================================================================
    s4 = prs.slides.add_slide(blank)
    set_bg(s4, C_WHITE)
    add_action_title(
        s4,
        "Pemisahan 9 sub-package MVC dan dataset CSV 30 mobil membuat logika\nbisnis 100% terpisah dari tampilan JavaFX"
    )

    # Left Exhibit: 4-Layer Architecture Diagram
    layers = [
        ("4. Presentation Layer (JavaFX)", "eepisauto.controller (PrimaryController)  ·  primary.fxml  ·  main.css", C_WHITE, C_ACCENT),
        ("3. Interactive Simulation (Canvas)", "eepisauto.game (TestDriveGame, GameEntity, TrafficCar, CoinPickup)", C_WHITE, C_ACCENT),
        ("2. Service & Dataset Loader", "eepisauto.service (DealershipService, VehicleDatasetLoader ← vehicles.csv)", C_SOFT_BLUE, C_PRIMARY),
        ("1. Pure Domain & Contracts (0% JavaFX)", "contract/  ·  exception/  ·  model.vehicle/  ·  model.user/  ·  model.finance/", C_SOFT_BLUE, C_PRIMARY),
    ]
    ly = 1.68
    for title, desc, fill_c, border_c in layers:
        add_rect(s4, MARGIN, ly, 7.15, 0.88, fill_c, border_c, border_pt=1.5, rounded=True)
        add_textbox(s4, MARGIN + 0.18, ly + 0.08, 6.8, 0.34, title, size=15.5, bold=True, color=C_PRIMARY)
        add_textbox(s4, MARGIN + 0.18, ly + 0.44, 6.8, 0.36, desc, size=13.5, color=C_BODY)
        ly += 1.00

    add_so_what(s4, MARGIN, 5.76, 7.15, 0.80,
                "Lapisan Model & Service mengandung 0 import JavaFX sehingga seluruh logika bisa diuji langsung via JUnit 5.")

    # Right Takeaways
    add_bullets(
        s4, 8.10, 1.65, 4.58, 4.9,
        header="Pemetaan Class & Object",
        items=[
            ("Class (Blueprint):", "54+ kelas/interface terbagi rapi dalam 9 package di module-info.java."),
            ("Object (Runtime):", "30 objek kendaraan dimuat dari vehicles.csv oleh VehicleDatasetLoader."),
            ("Thin Controller:", "PrimaryController hanya mengurus event UI lalu mendelegasikan ke DealershipService.")
        ],
        body_size=20
    )
    add_footer(s4, "Sumber kode: module-info.java, service/VehicleDatasetLoader.java, service/DealershipService.java", 4)
    add_notes(s4, (
        "Ini gambaran besar arsitektur proyek kami dalam 4 lapisan dan 9 sub-package. "
        "Poin terpentingnya ada di lapisan 1 dan 2: seluruh model, kontrak, exception, dan service 100 persen Java murni tanpa import JavaFX. "
        "Saat aplikasi dibuka, DealershipService memanggil VehicleDatasetLoader untuk membaca 30 mobil nyata dari file vehicles.csv "
        "dan mengubahnya menjadi objek-objek konkret melalui VehicleFactory."
    ))

    # =========================================================================
    # SLIDE 5: PILAR 1 — ENCAPSULATION & DATA INTEGRITY
    # =========================================================================
    s5 = prs.slides.add_slide(blank)
    set_bg(s5, C_WHITE)
    add_action_title(
        s5,
        "Enkapsulasi ketat pada BankAccount, Garage, dan Vehicle mencegah saldo\nnegatif, manipulasi garasi, dan transaksi saat stok kosong"
    )

    add_code_panel(
        s5, MARGIN, 1.65, 7.15, 3.92,
        "model/finance/BankAccount.java  &  model/user/Garage.java",
        [
            "// 1. Saldo private — mustahil diubah langsung dari luar",
            "private double balance;",
            "public void withdraw(double amount) throws DealershipException {",
            "    if (amount <= 0) throw new InvalidTransactionException(...);",
            "    if (this.balance < amount)",
            "        throw new InsufficientBalanceException(amount, this.balance);",
            "    this.balance -= amount;",
            "}",
            "",
            "// 2. Koleksi garasi dilindungi salinan read-only",
            "public List<Vehicle> getVehicles() {",
            "    return Collections.unmodifiableList(vehicles);",
            "}"
        ],
        font_size=14
    )
    add_so_what(s5, MARGIN, 5.76, 7.15, 0.80,
                "PrimaryController tidak bisa lagi memodifikasi saldo atau stok langsung; semua wajib lewat gerbang validasi.")

    add_bullets(
        s5, 8.10, 1.65, 4.58, 4.9,
        header="Mekanisme Proteksi Data",
        items=[
            ("Data Hiding:", "Semua atribut di Vehicle, Customer, BankAccount, dan Garage berstatus private."),
            ("Validasi Konstruktor:", "Harga <= 0 atau stok negatif langsung ditolak sejak objek dibuat."),
            ("Exception Hierarchy:", "Anomali melempar InsufficientBalance, OutOfStock, atau InvalidTransactionException.")
        ],
        body_size=20
    )
    add_footer(s5, "Sumber kode: model/finance/BankAccount.java, model/user/Garage.java, exception/DealershipException.java", 5)
    add_notes(s5, (
        "Pilar pertama adalah Encapsulation atau menyembunyikan data agar tidak rusak. "
        "Saldo rekening kami kunci private di dalam BankAccount, sehingga hanya bisa berkurang lewat withdraw() yang mengecek kecukupan dana. "
        "Daftar mobil di Garage juga dikembalikan lewat Collections.unmodifiableList supaya tidak bisa disusupi dari luar. "
        "Kalau ada pelanggaran seperti saldo kurang atau stok habis, sistem melempar custom exception turunan DealershipException dan menampilkannya lewat notifikasi toast tanpa membuat aplikasi crash."
    ))

    # =========================================================================
    # SLIDE 6: PILAR 2A — ABSTRACTION (Abstract Class vs Interface)
    # =========================================================================
    s6 = prs.slides.add_slide(blank)
    set_bg(s6, C_WHITE)
    add_action_title(
        s6,
        "Empat abstract class menyimpan atribut dan alur inti bersama sekaligus\nmencegah pembuatan objek mentah yang tidak konkret"
    )

    add_styled_table(
        s6, MARGIN, 1.65, 7.15, 3.85,
        headers=["Aspek", "Abstract Class (4 Kelas)", "Interface (10 Kontrak)"],
        rows=[
            ["Contoh di Kode", "User, Customer, Vehicle, GameEntity", "ITaxable, IChargeable, Repository<T>"],
            ["Hubungan OOP", "Is-A (identitas inti: ElectricCar adalah Vehicle)", "Can-Do (kapabilitas: bisa di-charge / diisi bensin)"],
            ["Simpan State?", "Ya (brand, price, stock, BankAccount, Garage)", "Tidak (hanya kontrak + default/static helper)"],
            ["Pewarisan", "Maksimal 1 superclass (extends tunggal)", "Boleh banyak sekaligus (implements jamak)"]
        ],
        col_widths=[1.65, 2.75, 2.75],
        font_size=14,
        highlight_rows=[1]
    )
    add_so_what(s6, MARGIN, 5.76, 7.15, 0.80,
                "Pakai abstract class saat ada identitas & state bersama; pakai interface saat mendefinisikan kemampuan terpisah.")

    add_bullets(
        s6, 8.10, 1.65, 4.58, 4.9,
        header="Peran Abstract Class",
        items=[
            ("Anti Objek Mentah:", "Mustahil membuat new Vehicle() atau new Customer() tanpa jenis yang jelas."),
            ("Method Abstrak Wajib:", "Vehicle.getSpecs(), Customer.calculateDiscount(), dan GameEntity.onCollide()."),
            ("Alur Bersama:", "Customer menyediakan Template Method final buyVehicle() untuk semua tier.")
        ],
        body_size=20
    )
    add_footer(s6, "Sumber kode: model/vehicle/Vehicle.java, model/user/User.java, model/user/Customer.java, game/GameEntity.java", 6)
    add_notes(s6, (
        "Pilar kedua kami bagi menjadi dua slide agar jelas bedanya Abstract Class dan Interface. "
        "Di slide ini, kami menggunakan abstract class untuk entitas yang punya identitas inti dan data bersama—"
        "seperti Vehicle yang menyimpan harga dan stok, atau Customer yang menyimpan BankAccount dan Garage. "
        "Dengan dibuat abstract, tidak ada yang bisa membuat 'mobil abstrak' tanpa jelas jenisnya, dan setiap turunan wajib mengisi method abstraknya."
    ))

    # =========================================================================
    # SLIDE 7: PILAR 2B — INTERFACE & MULTIPLE IMPLEMENTATION
    # =========================================================================
    s7 = prs.slides.add_slide(blank)
    set_bg(s7, C_WHITE)
    add_action_title(
        s7,
        "Tujuh interface domain terpisah dan interface arsitektur memungkinkan\nHybridCar menggabungkan banyak kapabilitas tanpa pewarisan ganda"
    )

    add_styled_table(
        s7, MARGIN, 1.65, 7.15, 3.85,
        headers=["Kelas Kendaraan", "4 Kontrak Dasar*", "IChargeable", "IRefuelable", "IZeroEmission"],
        rows=[
            ["ElectricCar", "✓  (via Vehicle)", "✓", "—", "✓"],
            ["GasCar / Diesel / Supercar", "✓  (via Vehicle)", "—", "✓", "—"],
            ["HybridCar (Dual)", "✓  (via Vehicle)", "✓", "✓", "—"],
            ["HydrogenCar (FCEV)", "✓  (via Vehicle)", "—", "—", "✓"]
        ],
        col_widths=[2.15, 1.70, 1.10, 1.10, 1.10],
        font_size=13.5,
        highlight_rows=[2]
    )
    add_textbox(
        s7, MARGIN, 5.52, 7.15, 0.25,
        "*4 Kontrak Dasar pada Vehicle: ITaxable, IServiceable, ITradeable, IDrivable (+ Comparable<Vehicle>).",
        size=11.5, italic=True, color=C_MUTED
    )
    add_so_what(s7, MARGIN, 5.82, 7.15, 0.78,
                "HybridCar mengimplementasikan IChargeable + IRefuelable sekaligus (Multiple Inheritance via Interface).")

    add_bullets(
        s7, 8.10, 1.65, 4.58, 4.9,
        header="Penerapan Interface",
        items=[
            ("Interface Segregation:", "7 interface di eepisauto.contract dipisah per kapabilitas kendaraan."),
            ("Default & Static:", "ITaxable.calculateTax() dan formatRate() menghindari duplikasi rumus."),
            ("Arsitektur & Java:", "Repository<T>, DealershipEventListener, & Comparable<Vehicle>.")
        ],
        body_size=20
    )
    add_footer(s7, "Sumber kode: contract/*.java, service/Repository.java, service/DealershipEventListener.java", 7)
    add_notes(s7, (
        "Nah, karena Java tidak mengizinkan satu kelas mewarisi dua superclass sekaligus, kami memecah kemampuan kendaraan "
        "menjadi 7 interface terpisah di package eepisauto.contract. Hasilnya sangat bersih: ElectricCar punya IChargeable dan IZeroEmission, "
        "HydrogenCar juga memakai IZeroEmission, sedangkan HybridCar bisa mengimplementasikan IChargeable sekaligus IRefuelable. "
        "Di lapisan service kami juga memakai interface generik Repository<T> dan Functional Interface DealershipEventListener."
    ))

    # =========================================================================
    # SLIDE 8: PILAR 3 — INHERITANCE & COMPOSITION
    # =========================================================================
    s8 = prs.slides.add_slide(blank)
    set_bg(s8, C_WHITE)
    add_action_title(
        s8,
        "Pewarisan bertingkat (User & Vehicle) yang dipadukan dengan komposisi\nkomponen menjaga struktur kode realistis tanpa duplikasi"
    )

    # Left Exhibit: Clean 2-tree hierarchy + Composition boxes
    add_rect(s8, MARGIN, 1.65, 7.15, 3.95, C_SURFACE, C_BORDER, rounded=True)

    # Tree 1: User Hierarchy
    add_rect(s8, MARGIN + 0.18, 1.80, 3.30, 3.65, C_WHITE, C_ACCENT, border_pt=1.3, rounded=True)
    add_textbox(s8, MARGIN + 0.30, 1.88, 3.05, 0.34,
                "Hierarki User (Multi-Level)", size=15, bold=True, color=C_ACCENT)
    add_textbox(
        s8, MARGIN + 0.30, 2.26, 3.05, 3.08,
        "User (abstract)\n"
        " ├── Customer (abstract)\n"
        " │    ├── RegularCustomer (0%)\n"
        " │    ├── SilverCustomer (3%)\n"
        " │    └── GoldCustomer (8%+CB)\n"
        " └── DealerAdmin (Restock)\n\n"
        "Composition (Has-A):\n"
        "Customer *-- BankAccount\n"
        "Customer *-- Garage",
        size=13.5, color=C_BODY
    )

    # Tree 2: Vehicle Hierarchy
    add_rect(s8, MARGIN + 3.65, 1.80, 3.32, 3.65, C_WHITE, C_PRIMARY, border_pt=1.3, rounded=True)
    add_textbox(s8, MARGIN + 3.77, 1.88, 3.10, 0.34,
                "Hierarki Vehicle (6 Subtipe)", size=15, bold=True, color=C_PRIMARY)
    add_textbox(
        s8, MARGIN + 3.77, 2.26, 3.10, 3.08,
        "Vehicle (abstract)\n"
        " ├── ElectricCar (*-- BatteryPack)\n"
        " ├── HybridCar (*-- Battery + Engine)\n"
        " ├── DieselCar (*-- DieselEngine)\n"
        " ├── HydrogenCar (*-- FuelCellStack)\n"
        " └── GasCar (*-- CombustionEngine)\n"
        "      └── Supercar (Multi-Level!)\n\n"
        "Semua Vehicle *-- DrivingProfile",
        size=13.5, color=C_BODY
    )

    add_so_what(s8, MARGIN, 5.76, 7.15, 0.80,
                "Multi-level inheritance aktif di 2 pohon (User→Customer→Gold & Vehicle→GasCar→Supercar) + Covariant DieselEngine.")

    add_bullets(
        s8, 8.10, 1.65, 4.58, 4.9,
        header="Keunggulan Desain Ini",
        items=[
            ("Tanpa Duplikasi:", "Atribut umum (id, name, brand, price, stock) ditulis sekali di superclass."),
            ("Cabang Kedua User:", "DealerAdmin memanfaatkan abstraksi User untuk operasi restock showroom."),
            ("Covariant & LSP:", "DieselEngine mewarisi CombustionEngine dan dikembalikan oleh DieselCar.")
        ],
        body_size=20
    )
    add_footer(s8, "Sumber kode: model/user/DealerAdmin.java, model/vehicle/Supercar.java, model/vehicle/DieselEngine.java", 8)
    add_notes(s8, (
        "Pilar ketiga adalah Inheritance dan Composition. Kami punya dua pohon pewarisan bertingkat: "
        "di sisi pengguna, User diturunkan menjadi Customer dan DealerAdmin; sedangkan di sisi kendaraan, "
        "Supercar mewarisi GasCar yang mewarisi Vehicle sehingga otomatis mendapat mesin bensin plus top speed dan akselerasi 0-100. "
        "Untuk komponen fisiknya kami memakai Composition: pelanggan memiliki BankAccount dan Garage, "
        "sedangkan mobil memiliki BatteryPack, CombustionEngine, DieselEngine, atau FuelCellStack."
    ))

    # =========================================================================
    # SLIDE 9: PILAR 4 — RUNTIME POLYMORPHISM (Matplotlib Chart Exhibit)
    # =========================================================================
    s9 = prs.slides.add_slide(blank)
    set_bg(s9, C_WHITE)
    add_action_title(
        s9,
        "Dynamic Dispatch menghilangkan 100% pengecekan instanceof di UI dan game\nengine sehingga pajak, servis, dan fisika tiap mobil berjalan otomatis"
    )

    # Left Exhibit: High-DPI Matplotlib Chart
    s9.shapes.add_picture(poly_chart, Inches(MARGIN), Inches(1.62), width=Inches(7.15))
    add_so_what(s9, MARGIN, 5.76, 7.15, 0.80,
                "0 baris instanceof di PrimaryController & TestDriveGame — tambah 3 mobil baru, kode game tidak berubah sama sekali.")

    add_bullets(
        s9, 8.10, 1.65, 4.58, 4.9,
        header="Dynamic Dispatch di Kode",
        items=[
            ("Pajak & Servis:", "Satu panggilan v.calculateTax() & v.getServiceChecklist() menghasilkan 6 perilaku unik."),
            ("VIP Lounge:", "customer.claimDailyReward() memberi 1 Jt / 10 Jt / 50 Jt tanpa cek tier."),
            ("Test Drive 60 FPS:", "Game cukup membaca car.getDrivingProfile() & GameEntity.onCollide().")
        ],
        body_size=20
    )
    add_footer(s9, "Sumber kode: controller/PrimaryController.java, game/TestDriveGame.java, game/GameEntity.java", 9)
    add_notes(s9, (
        "Di slide ini terlihat hasil nyata dari Runtime Polymorphism. Pada grafik di kiri, keenam tipe kendaraan "
        "memiliki tarif pajak dari 3% untuk Hidrogen sampai 15% untuk Supercar, serta biaya servis dasar dari 1,8 juta sampai 5,5 juta. "
        "Seluruh perbedaan ini berjalan otomatis lewat satu tipe referensi Vehicle tanpa satu pun if instanceof di PrimaryController maupun TestDriveGame. "
        "Buktinya, ketika kami menambahkan DieselCar, HydrogenCar, dan Supercar, kode TestDriveGame tidak perlu diubah satu baris pun."
    ))

    # =========================================================================
    # SLIDE 10: COMPILE-TIME POLYMORPHISM (OVERLOADING) & RICH ENUMS
    # =========================================================================
    s10 = prs.slides.add_slide(blank)
    set_bg(s10, C_WHITE)
    add_action_title(
        s10,
        "Method Overloading dan Rich Enum memungkinkan satu alur transaksi\nmenangani pembelian dengan promo maupun servis multi-paket secara bersih"
    )

    add_code_panel(
        s10, MARGIN, 1.65, 7.15, 3.92,
        "model/user/Customer.java  &  model/finance/PromoCode.java",
        [
            "// Method Overloading — Pembelian biasa vs dengan kode promo",
            "public final Transaction buyVehicle(Vehicle vehicle)",
            "public final Transaction buyVehicle(Vehicle vehicle, String promoCode)",
            "",
            "// Method Overloading — Servis standar vs paket kustom",
            "public Transaction serviceVehicle(Vehicle vehicle)",
            "public Transaction serviceVehicle(Vehicle vehicle, ServicePackage pkg)",
            "",
            "// Rich Enum PromoCode dengan logika validasi kategori",
            "GREENEV -> diskon Rp 50 Jt khusus ELECTRIC, HYBRID, & HYDROGEN",
            "EEPIS10 -> diskon ekstra 5% semua unit  |  VIP50JT -> min OTR 2 M"
        ],
        font_size=14
    )
    add_so_what(s10, MARGIN, 5.76, 7.15, 0.80,
                "PromoCode.GREENEV otomatis melempar InvalidTransactionException jika dipakai pada mobil Bensin/Diesel/Supercar.")

    add_bullets(
        s10, 8.10, 1.65, 4.58, 4.9,
        header="Overloading & Rich Enum",
        items=[
            ("Method Overloading:", "Aktif di buyVehicle(), serviceVehicle(), calculateTax(), dan tradeInVehicle()."),
            ("Constructor Overload:", "Tersedia di Vehicle, Transaction, FuelCellStack, & DealershipException."),
            ("Rich Enum:", "VehicleCategory, ServicePackage, PromoCode, & TransactionType.")
        ],
        body_size=20
    )
    add_footer(s10, "Sumber kode: model/user/Customer.java, model/finance/PromoCode.java, model/finance/ServicePackage.java", 10)
    add_notes(s10, (
        "Selain polymorphism saat runtime, kami juga menerapkan Compile-Time Polymorphism lewat Method dan Constructor Overloading. "
        "Di modal Checkout, kalau pelanggan tidak memasukkan kode promo, sistem memanggil buyVehicle(car); "
        "kalau diisi kode seperti GREENEV atau EEPIS10, sistem memanggil buyVehicle(car, promoCode). "
        "Aturan diskonnya tidak ditulis pakai string mentah, tapi dikemas rapi di dalam Rich Enum PromoCode dan ServicePackage."
    ))

    # =========================================================================
    # SLIDE 11: DESIGN PATTERNS, GENERICS & JUNIT 5
    # =========================================================================
    s11 = prs.slides.add_slide(blank)
    set_bg(s11, C_WHITE)
    add_action_title(
        s11,
        "Empat Design Pattern, Bounded Generics, dan 3 suite JUnit 5 menjaga\narsitektur tetap rapi, terukur, dan terverifikasi otomatis"
    )

    add_styled_table(
        s11, MARGIN, 1.65, 7.15, 3.88,
        headers=["Pola / Konsep", "File Implementasi", "Peran Nyata di Aplikasi"],
        rows=[
            ["Factory Pattern", "CustomerFactory, VehicleFactory", "Instansiasi 3 tier & 6 tipe mobil tanpa if di UI"],
            ["Template Method", "final Customer.buyVehicle()", "Kunci urutan transaksi atomik, delegasi bonus"],
            ["Observer Pattern", "DealershipEventListener, AuditLogService", "Catat riwayat, INV-2026-xxxx, & omzet otomatis"],
            ["Strategy Pattern", "VehicleSortStrategy (Comparator)", "Urutkan katalog (harga, merek, stok) dinamis"],
            ["Bounded Generics", "VehicleInventory<T extends Vehicle>", "Filter & query katalog aman secara tipe"]
        ],
        col_widths=[1.75, 2.45, 2.95],
        font_size=13.5,
        highlight_rows=[2]
    )
    add_so_what(s11, MARGIN, 5.76, 7.15, 0.80,
                "3 suite JUnit 5 (VehicleOopTest, CustomerAndTransactionTest, ServiceAndPatternsTest) memverifikasi seluruh kontrak.")

    add_bullets(
        s11, 8.10, 1.65, 4.58, 4.9,
        header="Kualitas Rekayasa Kode",
        items=[
            ("Static & Imutabel:", "Transaction.SEQUENCE membuat faktur unik; PaymentBreakdown final."),
            ("Observer Otomatis:", "Setiap transaksi otomatis masuk Riwayat dan KPI omzet Admin."),
            ("Teruji JUnit 5:", "Menguji enkapsulasi, 3 custom exception, dan loader 30 unit CSV.")
        ],
        body_size=20
    )
    add_footer(s11, "Sumber kode: service/*.java, model/finance/Transaction.java, src/test/java/eepisauto/*.java", 11)
    add_notes(s11, (
        "Untuk menjaga kode tetap bersih dan mudah dirawat, kami menerapkan empat Design Pattern standar industri: "
        "Factory untuk membuat objek, Template Method pada final buyVehicle() agar alur pembayaran tidak bisa dirusak subclass, "
        "Observer lewat AuditLogService yang otomatis mencatat riwayat dan menghitung omzet, serta Strategy pada VehicleSortStrategy untuk urutan showroom. "
        "Semua kontrak ini dilengkapi pengujian otomatis JUnit 5 di folder src/test."
    ))

    # =========================================================================
    # SLIDE 12: DISKUSI, KETERBATASAN & PENGEMBANGAN (Discussion)
    # =========================================================================
    s12 = prs.slides.add_slide(blank)
    set_bg(s12, C_WHITE)
    add_action_title(
        s12,
        "Arsitektur domain OOP sudah teruji kokoh, namun persistensi in-memory\ndan pembayaran tunai lokal masih menjadi ruang pengembangan"
    )

    # Left Exhibit: Strengths vs Limitations/Next Steps
    add_rect(s12, MARGIN, 1.65, 3.45, 3.92, C_SOFT_BLUE, C_ACCENT, border_pt=1.5, rounded=True)
    add_textbox(s12, MARGIN + 0.18, 1.78, 3.1, 0.36,
                "Kekuatan Saat Ini", size=17, bold=True, color=C_PRIMARY)
    add_textbox(
        s12, MARGIN + 0.18, 2.24, 3.1, 3.2,
        "1. Pemisahan 100% domain\n   dari UI JavaFX\n\n"
        "2. Terbuka untuk ekstensi\n   (Open/Closed Principle)\n\n"
        "3. 30 unit nyata dari CSV\n   mudah diperbarui tanpa\n   kompilasi ulang",
        size=16, color=C_BODY
    )

    add_rect(s12, MARGIN + 3.70, 1.65, 3.45, 3.92, C_SURFACE, C_BORDER, border_pt=1.5, rounded=True)
    add_textbox(s12, MARGIN + 3.88, 1.78, 3.1, 0.36,
                "Keterbatasan & Solusi", size=17, bold=True, color=C_PRIMARY)
    add_textbox(
        s12, MARGIN + 3.88, 2.24, 3.1, 3.2,
        "1. Data garasi & riwayat\n   masih in-memory\n   → Tambah JdbcRepository\n\n"
        "2. Pembayaran baru tunai\n   debet saldo langsung\n   → Tambah Strategy\n   PaymentMethod (Kredit)",
        size=16, color=C_BODY
    )

    add_so_what(s12, MARGIN, 5.76, 7.15, 0.80,
                "Karena DealershipService bergantung pada interface Repository<T>, migrasi ke SQL tidak mengubah logika bisnis.")

    add_bullets(
        s12, 8.10, 1.65, 4.58, 4.9,
        header="Implikasi Arsitektur",
        items=[
            ("Dependency Inversion:", "Lapisan service hanya mengenal interface Repository<T>, bukan implementasi penyimpanannya."),
            ("Siap Database:", "Tinggal menulis 1 class SQL baru untuk mengganti InMemoryRepository<T>."),
            ("Siap Multi-Payment:", "Bisa ditambah skema cicilan/leasing tanpa merusak buyVehicle().")
        ],
        body_size=20
    )
    add_footer(s12, "Sumber kode: service/Repository.java, service/InMemoryRepository.java, service/DealershipService.java", 12)
    add_notes(s12, (
        "Kami juga menyadari dua keterbatasan sistem saat ini: pertama, data transaksi masih tersimpan di memori "
        "sehingga reset ketika aplikasi ditutup; kedua, metode pembayaran baru mendukung debet tunai langsung. "
        "Namun justru di sinilah keunggulan desain OOP kami: karena service bergantung pada interface Repository<T>, "
        "migrasi ke database SQL cukup dengan menambah satu class JdbcRepository tanpa mengubah kode bisnis atau UI."
    ))

    # =========================================================================
    # SLIDE 13: CONCLUSIONS (Dark Navy Sandwich — Stays On Screen During Q&A)
    # =========================================================================
    s13 = prs.slides.add_slide(blank)
    set_bg(s13, C_PRIMARY)

    add_textbox(s13, MARGIN, 0.45, 12.0, 0.5, "Kesimpulan", size=22, bold=False, color=C_SUB_LIGHT)
    add_rect(s13, MARGIN, 1.02, 12.03, 0.04, C_ACCENT)

    conclusions = [
        ("1. Enkapsulasi menjamin integritas finansial:",
         "BankAccount, Garage (unmodifiable), dan 3 subclass DealershipException memastikan saldo tidak pernah negatif dan transaksi stok kosong selalu tertolak."),
        ("2. Abstraksi & 7 interface mendukung skalabilitas:",
         "Pemisahan abstract class vs interface memungkinkan HybridCar, HydrogenCar, DieselCar, hingga multi-level Supercar bekerja mulus dari 30 dataset CSV."),
        ("3. Polimorfisme meniadakan 100% instanceof:",
         "Pajak (3%–15%), servis, trade-in, reward VIP, dan fisika Test Drive 60 FPS berjalan dinamis tanpa membongkar controller atau game engine."),
        ("4. Pola desain & JUnit 5 membuat kode siap dikembangkan:",
         "Factory, Template Method, Observer, Strategy, dan Bounded Generics menjaga struktur tetap modular serta siap dihubungkan ke database nyata.")
    ]
    box = s13.shapes.add_textbox(Inches(MARGIN), Inches(1.28), Inches(12.03), Inches(4.85))
    tf = box.text_frame
    tf.word_wrap = True
    for idx, (lead, body) in enumerate(conclusions):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.space_after = Pt(18)
        p.line_spacing = 1.20
        r1 = p.add_run()
        r1.text = lead + " "
        r1.font.name = FONT_FACE
        r1.font.size = Pt(20)
        r1.font.bold = True
        r1.font.color.rgb = C_WHITE
        r2 = p.add_run()
        r2.text = body
        r2.font.name = FONT_FACE
        r2.font.size = Pt(20)
        r2.font.color.rgb = C_SUB_LIGHT

    add_textbox(
        s13, MARGIN, 6.55, 12.03, 0.55,
        "Kelompok 3 (Mustofa Barakbah & Reza Ali Muhammad)  ·  1 D4 IT C — Teknik Informatika PENS  |  Repo: eepisauto-java-oop",
        size=14.5, color=C_SUB_LIGHT
    )
    add_notes(s13, (
        "Sebagai penutup, empat kesimpulan di layar merangkum bagaimana seluruh pilar OOP bekerja bersama di "
        "EEPIS Auto VIP Dealership v3.1. Slide kesimpulan ini akan tetap kami tampilkan selama sesi tanya jawab. "
        "Silakan apabila Bapak/Ibu Dosen atau rekan-rekan ada pertanyaan atau masukan."
    ))

    # =========================================================================
    # SLIDE 14: REFERENCES
    # =========================================================================
    s14 = prs.slides.add_slide(blank)
    set_bg(s14, C_WHITE)
    add_textbox(s14, MARGIN, 0.42, 12.0, 0.6, "Referensi", size=26, bold=True, color=C_PRIMARY)

    refs = [
        "Bloch, J. (2018). Effective Java (3rd ed.). Addison-Wesley Professional.",
        "Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). Design Patterns: Elements of Reusable Object-Oriented Software. Addison-Wesley.",
        "JUnit Team. (2024). JUnit 5 User Guide (v5.10.2). https://junit.org/junit5/docs/current/user-guide/",
        "Martin, R. C. (2017). Clean Architecture: A Craftsman's Guide to Software Structure and Design. Prentice Hall.",
        "OpenJFX Community. (2025). JavaFX 21 API Documentation (FXML, Canvas, AnimationTimer, Charts). https://openjfx.io/",
        "Oracle Corporation. (2024). The Java Tutorials: Object-Oriented Programming Concepts & Java Platform Module System (JDK 11+). https://docs.oracle.com/javase/tutorial/",
        "Dataset Harga OTR Indonesia & Spesifikasi FCEV (2025–2026): BYD Indonesia, Toyota Astra Motor, Lexus Indonesia, BMW Group Indonesia, Edmunds, & BMW PressClub (dirangkum di src/main/resources/data/vehicles.csv)."
    ]
    rbox = s14.shapes.add_textbox(Inches(MARGIN), Inches(1.25), Inches(12.03), Inches(5.35))
    rtf = rbox.text_frame
    rtf.word_wrap = True
    for idx, ref in enumerate(refs):
        p = rtf.paragraphs[0] if idx == 0 else rtf.add_paragraph()
        p.space_after = Pt(12)
        p.line_spacing = 1.2
        r = p.add_run()
        r.text = ref
        r.font.name = FONT_FACE
        r.font.size = Pt(14.5)
        r.font.color.rgb = C_BODY
    add_footer(s14, "Daftar pustaka dan sumber teknis EEPIS Auto VIP Dealership v3.1", 14)
    add_notes(s14, "Slide referensi resmi yang mencakup rujukan teori OOP, Design Patterns, Java/JavaFX, JUnit 5, serta sumber data kendaraan.")

    # =========================================================================
    # APPENDIX A: 6 VEHICLE CATEGORIES MATRIX
    # =========================================================================
    sa = prs.slides.add_slide(blank)
    set_bg(sa, C_WHITE)
    add_action_title(
        sa,
        "Keenam subclass Vehicle menerapkan kombinasi pajak, biaya servis, depresiasi,\ndan interface khusus yang sepenuhnya unik",
        appendix_label="Appendix A — Rincian Polimorfisme 6 Kategori Kendaraan (vehicles.csv)"
    )

    add_styled_table(
        sa, MARGIN, 1.75, 12.03, 4.15,
        headers=["Kategori & Class", "Unit CSV", "Pajak (ITaxable)", "Servis Dasar", "Depresiasi", "Interface Khusus & Komposisi"],
        rows=[
            ["Hidrogen (HydrogenCar)", "3", "3%", "Rp 2.200.000", "24%", "IZeroEmission · FuelCellStack"],
            ["Listrik (ElectricCar)", "8", "5%", "Rp 1.800.000", "25%", "IChargeable, IZeroEmission · BatteryPack"],
            ["Hybrid (HybridCar)", "6", "8%", "Rp 2.900.000", "22%", "IChargeable + IRefuelable · Dual Powertrain"],
            ["Bensin (GasCar)", "5", "11%", "Rp 2.500.000", "30%", "IRefuelable · CombustionEngine"],
            ["Diesel (DieselCar)", "4", "11%", "Rp 2.750.000", "26%", "IRefuelable · DieselEngine (Covariant)"],
            ["Supercar (extends GasCar)", "4", "15%", "Rp 5.500.000", "18%", "Multi-Level Inheritance · topSpeedKmh"]
        ],
        col_widths=[2.60, 0.95, 1.45, 1.65, 1.25, 4.13],
        font_size=14,
        highlight_rows=[2, 5]
    )
    add_so_what(sa, MARGIN, 6.02, 12.03, 0.70,
                "Total 30 unit nyata (Rp 429 Juta – Rp 13,2 Miliar) dimuat otomatis dari /data/vehicles.csv oleh VehicleDatasetLoader.")
    add_footer(sa, "Sumber kode: model/vehicle/*.java, src/main/resources/data/vehicles.csv", "A")
    add_notes(sa, "Slide cadangan Q&A untuk menjawab pertanyaan detail mengenai perbedaan 6 kategori mobil dan isi dataset CSV.")

    # =========================================================================
    # APPENDIX B: ATOMIC TRANSACTION FLOW & EXCEPTION HIERARCHY
    # =========================================================================
    sb = prs.slides.add_slide(blank)
    set_bg(sb, C_WHITE)
    add_action_title(
        sb,
        "Template Method final Customer.buyVehicle() menjamin validasi stok, promo,\ndan saldo tuntas sebelum mutasi aset terjadi",
        appendix_label="Appendix B — Alur Transaksi Atomik & Hierarki Custom Exception"
    )

    steps = [
        ("1. Cek Stok", "vehicle.getStock() <= 0 → throw OutOfStockException"),
        ("2. Hitung Harga & Promo", "previewPurchase(): diskon tier + PromoCode.parse() → InvalidTransactionException jika invalid"),
        ("3. Autodebet Saldo", "account.withdraw(finalTotal) → throw InsufficientBalanceException (dengan nilai shortfall)"),
        ("4. Mutasi Atomik & Bonus", "decreaseStock() + garage.addVehicle() + applyBonus() (GoldCustomer: cashback 2%)"),
        ("5. Faktur & Observer", "Buat Transaction (INV-2026-xxxx) → DealershipService notifikasi AuditLogService & cetak Receipt")
    ]
    sy = 1.75
    for step_t, step_d in steps:
        add_rect(sb, MARGIN, sy, 12.03, 0.80, C_SURFACE, C_BORDER, rounded=True)
        add_rect(sb, MARGIN, sy, 2.75, 0.80, C_PRIMARY, None, rounded=False)
        add_textbox(sb, MARGIN + 0.14, sy + 0.18, 2.48, 0.45, step_t, size=15.5, bold=True, color=C_WHITE)
        add_textbox(sb, MARGIN + 2.95, sy + 0.18, 8.90, 0.48, step_d, size=15.5, color=C_BODY)
        sy += 0.92

    add_footer(sb, "Sumber kode: model/user/Customer.java, model/finance/TransactionReceipt.java, exception/*.java", "B")
    add_notes(sb, "Slide cadangan Q&A untuk menjelaskan urutan atomik di dalam Template Method final Customer.buyVehicle().")

    # =========================================================================
    # APPENDIX C: TEST DRIVE 2D MINI-GAME OOP ARCHITECTURE
    # =========================================================================
    sc = prs.slides.add_slide(blank)
    set_bg(sc, C_WHITE)
    add_action_title(
        sc,
        "Polimorfisme DrivingProfile dan GameEntity memisahkan fisika mobil serta\nobjek lintasan dari loop JavaFX Canvas 60 FPS",
        appendix_label="Appendix C — Bedah OOP Mini-Game TestDriveGame (eepisauto.game)"
    )

    add_code_panel(
        sc, MARGIN, 1.75, 7.15, 3.92,
        "game/GameEntity.java  &  game/TestDriveGame.java",
        [
            "// Polimorfisme fisika dari DrivingProfile (tanpa instanceof)",
            "DrivingProfile profile = car.getDrivingProfile();",
            "this.accel = profile.getAcceleration();",
            "this.maxSpeed = profile.getMaxSpeed();",
            "this.playerColor = Color.web(profile.getBodyHexColor());",
            "",
            "// Polimorfisme objek lintasan (TrafficCar & CoinPickup)",
            "for (GameEntity e : entities) {",
            "    if (e.intersects(...)) {",
            "        if (e.onCollide(this)) it.remove();",
            "    }",
            "}"
        ],
        font_size=14
    )
    add_so_what(sc, MARGIN, 5.84, 7.15, 0.78,
                "Flag boolean coin lama telah diganti hierarki GameEntity → TrafficCar & CoinPickup yang murni OOP.")

    add_bullets(
        sc, 8.10, 1.75, 4.58, 4.8,
        header="Perbandingan Karakter Fisika",
        items=[
            ("ElectricCar:", "Akselerasi 44 (torsi instan), aksen garis putih EV."),
            ("Supercar:", "Akselerasi 52 & top speed 800, warna crimson Track."),
            ("Reward Terenkapsulasi:", "Koin memberi +Rp 100.000/koin via awardTestDriveBonus().")
        ],
        body_size=20
    )
    add_footer(sc, "Sumber kode: game/TestDriveGame.java, game/GameEntity.java, game/TrafficCar.java, game/CoinPickup.java", "C")
    add_notes(sc, "Slide cadangan Q&A untuk membedah penerapan OOP di dalam mini-game Canvas 60 FPS.")

    prs.save(OUTPUT_PPTX)
    print(f"Successfully generated {OUTPUT_PPTX} ({len(prs.slides)} slides).")


if __name__ == "__main__":
    build_deck()
