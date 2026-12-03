"""
Renders 4 pixel-faithful v3.1 JavaFX UI screenshots matching primary.fxml + main.css
(Showroom 6 categories + Sort, Checkout Promo Modal, Dynamic Service Packages, Dealer Admin Panel)
using WeasyPrint + pdftoppm into ppt_assets/.
"""

import os
import shutil
import subprocess
import tempfile
import weasyprint

OUT_DIR = "ppt_assets"

COMMON_CSS = """
@page { size: 1200px 720px; margin: 0; }
* { box-sizing: border-box; margin: 0; padding: 0; }
body {
  width: 1200px; height: 720px;
  font-family: "Inter", "Segoe UI", "DejaVu Sans", sans-serif;
  background: #f8fafc; color: #0f172a;
  overflow: hidden;
}
.app { display: flex; width: 1200px; height: 720px; position: relative; }
.sidebar {
  width: 230px; background: #ffffff;
  border-right: 1px solid #e2e8f0;
  padding: 22px 14px 18px 14px;
  display: flex; flex-direction: column;
}
.brand { display: flex; align-items: center; margin-bottom: 22px; padding-left: 6px; }
.brand-mark {
  width: 40px; height: 40px; border-radius: 11px; background: #4f46e5;
  color: #ffffff; font-weight: 800; font-size: 18px;
  text-align: center; line-height: 40px; margin-right: 11px;
}
.brand-name { font-size: 15px; font-weight: 700; color: #0f172a; }
.brand-sub { font-size: 11.5px; color: #64748b; }
.sec-lbl { font-size: 10.5px; font-weight: 700; color: #94a3b8; letter-spacing: 0.06em; padding: 0 0 6px 12px; }
.nav {
  font-size: 13.5px; color: #64748b; padding: 9px 13px; border-radius: 9px; margin-bottom: 3px;
}
.nav.active { background: #eef2ff; color: #4f46e5; font-weight: 700; }
.profile {
  margin-top: auto; background: #f8fafc; border: 1px solid #e2e8f0;
  border-radius: 13px; padding: 13px;
}
.prof-top { display: flex; align-items: center; margin-bottom: 10px; }
.avatar {
  width: 34px; height: 34px; border-radius: 50%; background: #eef2ff; color: #4f46e5;
  font-weight: 700; font-size: 14px; text-align: center; line-height: 34px; margin-right: 9px;
}
.prof-name { font-size: 13px; font-weight: 700; }
.tier-pill {
  display: inline-block; font-size: 10px; font-weight: 700; padding: 2px 8px;
  border-radius: 99px; background: #fef3c7; color: #b45309; margin-top: 2px;
}
.tier-admin { background: #dcfce7; color: #15803d; }
.bal-cap { font-size: 10px; font-weight: 700; color: #64748b; letter-spacing: 0.05em; }
.bal-val { font-size: 14.5px; font-weight: 800; color: #0f172a; margin-top: 2px; }
.switch-btn {
  margin-top: 8px; text-align: center; font-size: 11.5px; color: #64748b;
  padding: 5px; border-radius: 7px; border: 1px solid #e2e8f0; background: #ffffff;
}
.main { flex: 1; padding: 26px 30px; overflow: hidden; }
.page-hdr { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18px; }
.page-title { font-size: 24px; font-weight: 800; color: #0f172a; }
.page-sub { font-size: 13px; color: #64748b; margin-top: 3px; }
.controls { display: flex; align-items: center; }
.ctrl {
  background: #ffffff; border: 1px solid #cbd5e1; border-radius: 9px;
  padding: 8px 12px; font-size: 12.5px; color: #334155; margin-left: 8px;
}
.ctrl-muted { color: #94a3b8; width: 175px; }
.cards-grid { display: flex; flex-wrap: wrap; }
.car-card {
  width: 288px; background: #ffffff; border: 1px solid #e2e8f0;
  border-radius: 15px; padding: 12px; margin: 0 16px 16px 0;
}
.car-card:nth-child(3n) { margin-right: 0; }
.car-img {
  height: 112px; border-radius: 11px; position: relative;
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 10px;
}
.img-ev { background: #eef2ff; }
.img-hybrid { background: #ecfdf5; }
.img-diesel { background: #f1f5f9; }
.img-hydrogen { background: #e0f2fe; }
.img-supercar { background: #ffe4e6; }
.img-gas { background: #fff7ed; }
.car-wm { font-size: 27px; font-weight: 800; letter-spacing: 0.04em; opacity: 0.24; }
.wm-ev { color: #4f46e5; }
.wm-hybrid { color: #059669; }
.wm-diesel { color: #334155; }
.wm-hydrogen { color: #0284c7; }
.wm-supercar { color: #e11d48; }
.wm-gas { color: #ea580c; }
.pill {
  position: absolute; top: 9px; left: 9px;
  font-size: 9.5px; font-weight: 800; padding: 3px 9px; border-radius: 99px;
}
.pill-tax {
  position: absolute; top: 9px; right: 9px;
  font-size: 9.5px; font-weight: 700; padding: 3px 8px; border-radius: 99px;
  background: #fef3c7; color: #b45309;
}
.p-ev { background: #e0e7ff; color: #4338ca; }
.p-hybrid { background: #d1fae5; color: #047857; }
.p-diesel { background: #e2e8f0; color: #334155; }
.p-hydrogen { background: #bae6fd; color: #0369a1; }
.p-supercar { background: #fecdd3; color: #be123c; }
.p-gas { background: #ffedd5; color: #c2410c; }
.car-name { font-size: 15px; font-weight: 700; color: #0f172a; }
.car-spec { font-size: 11px; color: #64748b; margin-top: 3px; height: 28px; }
.price-row { display: flex; justify-content: space-between; align-items: baseline; margin: 8px 0 10px 0; }
.price { font-size: 15px; font-weight: 800; color: #0f172a; }
.stock { font-size: 11px; color: #64748b; }
.btn-row { display: flex; }
.btn {
  flex: 1; text-align: center; padding: 8px 0; border-radius: 9px;
  font-size: 12.5px; font-weight: 700;
}
.btn-sec { background: #ffffff; border: 1px solid #cbd5e1; color: #0f172a; margin-right: 8px; }
.btn-pri { background: #4f46e5; color: #ffffff; }
.btn-pri-full { background: #4f46e5; color: #ffffff; padding: 11px 0; border-radius: 10px; text-align: center; font-weight: 700; font-size: 13.5px; }
.panel {
  background: #ffffff; border: 1px solid #e2e8f0; border-radius: 15px; padding: 20px;
}
.list-item {
  padding: 12px 14px; border-radius: 9px; font-size: 13.5px; color: #334155; margin-bottom: 4px;
}
.list-item.sel { background: #eef2ff; color: #4f46e5; font-weight: 700; }
.kpi-strip { display: flex; margin-bottom: 18px; }
.kpi-box {
  flex: 1; background: #ffffff; border: 1px solid #e2e8f0; border-radius: 14px;
  padding: 16px 18px; margin-right: 14px;
}
.kpi-box:last-child { margin-right: 0; }
.kpi-cap { font-size: 10.5px; font-weight: 700; color: #64748b; letter-spacing: 0.05em; }
.kpi-val { font-size: 23px; font-weight: 800; color: #0f172a; margin-top: 4px; }
.kpi-green { color: #16a34a; }
.inp {
  background: #ffffff; border: 1px solid #cbd5e1; border-radius: 9px;
  padding: 9px 12px; font-size: 12.5px; color: #0f172a; margin-bottom: 9px;
}
.inp-ph { color: #94a3b8; }
.overlay {
  position: absolute; top: 0; left: 0; width: 1200px; height: 720px;
  background: rgba(15, 23, 42, 0.56);
  display: flex; align-items: center; justify-content: center;
  z-index: 50;
}
.modal {
  width: 500px; background: #ffffff; border-radius: 20px; padding: 28px;
  border: 1px solid #cbd5e1; position: relative; z-index: 60;
}
"""

def sidebar_html(active, is_admin=False):
    if is_admin:
        navs = [("Showroom", False), ("Riwayat", False), ("Manajemen Dealer", True)]
        prof = """
        <div class="prof-top">
          <div class="avatar">A</div>
          <div><div class="prof-name">Admin PENS</div><span class="tier-pill tier-admin">Dealer Admin</span></div>
        </div>
        <div class="bal-cap">DEPARTEMEN</div>
        <div class="bal-val">Showroom Operations</div>
        <div class="switch-btn">Ganti Akun</div>
        """
    else:
        navs = [
            ("Showroom", active == "Showroom"),
            ("Portofolio", active == "Portofolio"),
            ("Servis", active == "Servis"),
            ("Pajak &amp; Asuransi", active == "Pajak"),
            ("Trade-In", active == "Trade-In"),
            ("Riwayat", active == "Riwayat"),
            ("VIP Lounge", active == "VIP"),
        ]
        prof = """
        <div class="prof-top">
          <div class="avatar">R</div>
          <div><div class="prof-name">Reza Ali</div><span class="tier-pill">Gold VVIP</span></div>
        </div>
        <div class="bal-cap">SALDO</div>
        <div class="bal-val">Rp 8.500.000.000</div>
        <div class="switch-btn">Ganti Akun</div>
        """
    nav_str = "".join(f'<div class="nav {"active" if act else ""}">{lbl}</div>' for lbl, act in navs)
    return f"""
    <div class="sidebar">
      <div class="brand">
        <div class="brand-mark">E</div>
        <div><div class="brand-name">EEPIS Motors</div><div class="brand-sub">Dealer Terpadu v3.1</div></div>
      </div>
      <div class="sec-lbl">MENU</div>
      {nav_str}
      <div class="profile">{prof}</div>
    </div>
    """

def showroom_cards_html():
    cars = [
        ("ev", "ELECTRIC", "Pajak 5%", "PORSCHE", "Porsche Taycan Turbo S", "Listrik Murni (EV) | 93 kWh | Jarak: 500 km", "Rp 3.500.000.000", "Stok 3"),
        ("hybrid", "HYBRID", "Pajak 8%", "PORSCHE", "Porsche Panamera E-Hybrid", "Plug-in Hybrid | 2900cc + 26 kWh | 8-Speed PDK", "Rp 3.400.000.000", "Stok 2"),
        ("hydrogen", "HYDROGEN", "Pajak 3%", "TOYOTA", "Toyota Mirai FCEV", "Hidrogen (FCEV) | 5.6 kg H2 | Jarak: 647 km", "Rp 1.150.000.000", "Stok 3"),
        ("diesel", "DIESEL", "Pajak 11%", "TOYOTA", "Toyota Land Cruiser 300 GR-S", "3346cc Turbo Diesel | 700 Nm | Full-Time 4WD", "Rp 2.680.000.000", "Stok 2"),
        ("supercar", "SUPERCAR", "Pajak 15%", "PORSCHE", "Porsche 911 GT3 RS", "Supercar | 3996cc | 0-100: 3.2s | Max 296 km/h", "Rp 8.200.000.000", "Stok 1"),
        ("gas", "GASOLINE", "Pajak 11%", "BMW", "BMW M3 Competition", "Bahan Bakar Bensin | 3000cc | 8-Speed Auto", "Rp 2.300.000.000", "Stok 2"),
    ]
    out = []
    for k, pill, tax, wm, name, spec, price, stock in cars:
        out.append(f"""
        <div class="car-card">
          <div class="car-img img-{k}">
            <span class="pill p-{k}">{pill}</span>
            <span class="pill-tax">{tax}</span>
            <span class="car-wm wm-{k}">{wm}</span>
          </div>
          <div class="car-name">{name}</div>
          <div class="car-spec">{spec}</div>
          <div class="price-row"><span class="price">{price}</span><span class="stock">{stock}</span></div>
          <div class="btn-row"><div class="btn btn-sec">Test Drive</div><div class="btn btn-pri">Beli</div></div>
        </div>
        """)
    return "".join(out)

SCREENS = {
    "v3_showroom": f"""
    <div class="app">
      {sidebar_html("Showroom")}
      <div class="main">
        <div class="page-hdr">
          <div>
            <div class="page-title">Showroom</div>
            <div class="page-sub">30 unit dari dataset CSV (EV, Bensin, Hybrid, Diesel, Hidrogen, Supercar).</div>
          </div>
          <div class="controls">
            <div class="ctrl ctrl-muted">Cari merek / model</div>
            <div class="ctrl">Semua Tipe ▾</div>
            <div class="ctrl">Harga Terendah ▾</div>
          </div>
        </div>
        <div class="cards-grid">{showroom_cards_html()}</div>
      </div>
    </div>
    """,

    "v3_checkout": f"""
    <div class="app">
      {sidebar_html("Showroom")}
      <div class="main">
        <div class="page-hdr">
          <div><div class="page-title">Showroom</div><div class="page-sub">30 unit dari dataset CSV</div></div>
        </div>
        <div class="cards-grid">{showroom_cards_html()}</div>
      </div>
      <div class="overlay">
        <div class="modal">
          <div style="font-size:10.5px; font-weight:700; color:#64748b; letter-spacing:0.06em;">KONFIRMASI PEMBELIAN</div>
          <div style="font-size:20px; font-weight:800; color:#0f172a; margin:3px 0 16px 0;">Porsche Panamera E-Hybrid (HYBRID)</div>
          <div style="background:#f8fafc; border-radius:12px; padding:14px 16px; border:1px solid #e2e8f0; margin-bottom:16px;">
            <div style="display:flex; justify-content:space-between; margin-bottom:7px; font-size:13.5px;"><span style="color:#64748b;">Harga OTR</span><strong>Rp 3.400.000.000</strong></div>
            <div style="display:flex; justify-content:space-between; margin-bottom:7px; font-size:13.5px;"><span style="color:#64748b;">Diskon Tier (Gold 8%)</span><strong style="color:#16a34a;">-Rp 272.000.000</strong></div>
            <div style="display:flex; justify-content:space-between; margin-bottom:7px; font-size:13.5px;"><span style="color:#64748b;">Promo (GREENEV)</span><strong style="color:#16a34a;">-Rp 50.000.000</strong></div>
            <div style="display:flex; justify-content:space-between; margin-bottom:10px; font-size:13.5px;"><span style="color:#64748b;">Pajak Polimorfis (8%)</span><strong style="color:#dc2626;">+Rp 246.240.000</strong></div>
            <div style="border-top:1px solid #cbd5e1; padding-top:10px; display:flex; justify-content:space-between; font-size:16px; font-weight:800;"><span>Total Bayar</span><span style="color:#4f46e5;">Rp 3.324.240.000</span></div>
          </div>
          <div style="font-size:10.5px; font-weight:700; color:#64748b; margin-bottom:6px;">KODE PROMO OPSIONAL (EEPIS10 / GREENEV / VIP50JT)</div>
          <div style="display:flex; margin-bottom:6px;">
            <div class="inp" style="flex:1; margin:0 8px 0 0; font-weight:700; border-color:#4f46e5;">GREENEV</div>
            <div class="btn btn-sec" style="flex:0 0 105px; margin:0;">Terapkan</div>
          </div>
          <div style="font-size:11.5px; color:#15803d; font-weight:600; margin-bottom:18px;">✓ Promo GREENEV aktif: potongan ekstra Rp 50.000.000 · memanggil buyVehicle(car, promoCode)</div>
          <div class="btn-row">
            <div class="btn btn-sec" style="padding:11px 0;">Batal</div>
            <div class="btn btn-pri" style="padding:11px 0;">Bayar Sekarang</div>
          </div>
        </div>
      </div>
    </div>
    """,

    "v3_servis": f"""
    <div class="app">
      {sidebar_html("Servis")}
      <div class="main">
        <div class="page-hdr">
          <div>
            <div class="page-title">Servis Berkala</div>
            <div class="page-sub">Biaya dan checklist servis menyesuaikan tipe kendaraan (IServiceable) &amp; paket layanan.</div>
          </div>
        </div>
        <div style="display:flex; height:570px;">
          <div class="panel" style="flex:1; margin-right:20px;">
            <div class="list-item sel">Porsche Panamera E-Hybrid  [HYBRID]</div>
            <div class="list-item">Porsche Taycan Turbo S  [ELECTRIC]</div>
            <div class="list-item">Toyota Mirai FCEV  [HYDROGEN]</div>
            <div class="list-item">Porsche 911 GT3 RS  [SUPERCAR]</div>
          </div>
          <div class="panel" style="width:365px; height:fit-content;">
            <div class="kpi-cap" style="margin-bottom:6px;">PAKET LAYANAN SERVIS</div>
            <div class="inp" style="display:flex; justify-content:space-between; font-weight:600;"><span>Premium Care (1.5x)</span><span>▾</span></div>
            <div style="font-size:12px; color:#64748b; margin-bottom:16px;">Mencakup detailing interior, coating ringan, &amp; pembaruan ECU/software.</div>
            <div class="kpi-cap">ESTIMASI BIAYA SERVIS</div>
            <div style="font-size:28px; font-weight:800; color:#0f172a; margin:4px 0 12px 0;">Rp 4.350.000</div>
            <div style="font-size:12.5px; color:#475569; line-height:1.5; background:#f8fafc; border:1px solid #e2e8f0; border-radius:10px; padding:11px; margin-bottom:16px;">
              <strong>Checklist PHEV (IServiceable):</strong><br>
              Servis ganda: ganti oli mesin 2900cc + kalibrasi motor listrik &amp; baterai 26 kWh + inspeksi 50 titik.
            </div>
            <div class="btn-pri-full">Bayar &amp; Servis</div>
          </div>
        </div>
      </div>
    </div>
    """,

    "v3_admin": f"""
    <div class="app">
      {sidebar_html("Admin", is_admin=True)}
      <div class="main">
        <div class="page-hdr" style="margin-bottom:14px;">
          <div>
            <div class="page-title">Manajemen Dealer</div>
            <div class="page-sub">Panel khusus DealerAdmin (turunan kedua User) untuk restock &amp; tambah unit via VehicleFactory.</div>
          </div>
        </div>
        <div class="kpi-strip">
          <div class="kpi-box"><div class="kpi-cap">MODEL TERDAFTAR</div><div class="kpi-val">30 Model</div></div>
          <div class="kpi-box"><div class="kpi-cap">TOTAL STOK FISIK</div><div class="kpi-val">92 Unit</div></div>
          <div class="kpi-box"><div class="kpi-cap">OMZET DEALER (AUDIT LOG)</div><div class="kpi-val kpi-green">Rp 3.328.590.000</div></div>
        </div>
        <div style="display:flex; height:455px;">
          <div class="panel" style="flex:1; margin-right:18px; display:flex; flex-direction:column;">
            <div style="font-size:15px; font-weight:700; margin-bottom:10px;">Inventaris &amp; Restock Unit</div>
            <div style="flex:1;">
              <div class="list-item sel">Porsche 911 GT3 RS [SUPERCAR] · Rp 8.200.000.000 (Stok: 1)</div>
              <div class="list-item">Porsche Panamera E-Hybrid [HYBRID] · Rp 3.400.000.000 (Stok: 2)</div>
              <div class="list-item">Toyota Mirai FCEV [HYDROGEN] · Rp 1.150.000.000 (Stok: 3)</div>
              <div class="list-item">Toyota Land Cruiser 300 GR-S [DIESEL] · Rp 2.680.000.000 (Stok: 2)</div>
              <div class="list-item">BYD Seal Performance AWD [ELECTRIC] · Rp 750.000.000 (Stok: 5)</div>
            </div>
            <div class="btn-row" style="margin-top:10px;">
              <div class="btn btn-sec" style="padding:10px 0;">+1 Unit Stok</div>
              <div class="btn btn-pri" style="padding:10px 0;">+5 Unit Stok</div>
            </div>
          </div>
          <div class="panel" style="width:360px;">
            <div style="font-size:15px; font-weight:700; margin-bottom:10px;">Tambah Kendaraan Baru</div>
            <div class="inp" style="display:flex; justify-content:space-between; font-weight:600;"><span>Plug-in Hybrid (PHEV)</span><span>▾</span></div>
            <div style="display:flex;"><div class="inp" style="flex:1; margin-right:8px;">Lexus</div><div class="inp" style="flex:1;">RX 500h</div></div>
            <div style="display:flex;"><div class="inp" style="flex:1; margin-right:8px;">1950000000</div><div class="inp" style="width:82px;">3</div></div>
            <div class="inp">Sonic Titanium</div>
            <div style="display:flex;"><div class="inp" style="flex:1; margin-right:8px;">2400</div><div class="inp" style="flex:1;">18</div></div>
            <div class="inp">6-Speed Direct Shift AT</div>
            <div class="btn-pri-full" style="margin-top:4px;">Tambahkan ke Showroom</div>
          </div>
        </div>
      </div>
    </div>
    """
}

def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    tmp = tempfile.mkdtemp(prefix="v3_shots_")
    for name, body in SCREENS.items():
        html = f"<!DOCTYPE html><html><head><meta charset='UTF-8'><style>{COMMON_CSS}</style></head><body>{body}</body></html>"
        pdf_path = os.path.join(tmp, f"{name}.pdf")
        png_prefix = os.path.join(tmp, name)
        weasyprint.HTML(string=html).write_pdf(pdf_path)
        subprocess.run(["pdftoppm", "-png", "-r", "130", "-singlefile", pdf_path, png_prefix], check=True)
        dst = os.path.join(OUT_DIR, f"{name}.png")
        shutil.move(f"{png_prefix}.png", dst)
        print(f"Rendered {dst}")

if __name__ == "__main__":
    main()
