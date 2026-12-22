#!/usr/bin/env python3
"""Icones do launcher do Def Jam 2 PT-BR (identidade "Block Night").

Gera, para todas as densidades (mdpi..xxxhdpi):
  - mipmap-*/ic_launcher.webp           quadrado arredondado obsidiana + emblema
  - mipmap-*/ic_launcher_round.webp     circulo obsidiana + emblema
  - mipmap-*/ic_launcher_foreground.webp  emblema transparente na zona segura (108dp, ~66dp de zona segura)
  - mipmap-*/ic_launcher_background.webp  gradiente obsidiana (base #0A141E)
Os XML de mipmap-anydpi-v26 continuam apontando para background/foreground.

O emblema e desenhado em SVG (rsvg-convert) e composto em PIL: fundo obsidiana #0A141E com brilho central,
anel de instrumento ouro #F2C14E, ticks de 10 graus (maiores a cada 30), arcos gelo #7FD7FF e ambar #FFB347,
e a luva de boxe branca (mesma silhueta do hud_soco.png / controls_art.glove).

Uso:  /home/nullbyte/DevCaches/venv/bin/python tools/app_icon.py [--preview DIR]
"""
import argparse
import math
import subprocess
import sys
import tempfile
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app" / "src" / "main" / "res"

# densidade -> (lado do icone legado em px, lado do adaptativo 108dp em px)
DENSITIES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}

OBSIDIAN = "#0A141E"
GOLD = "#F2C14E"
ICE = "#7FD7FF"
AMBER = "#FFB347"
SEAM = "#0A141E"

MASTER = 1024          # lado do SVG mestre / do fundo
C = MASTER / 2         # centro do emblema
EMBLEM_LEGACY = 0.94   # fracao do icone legado que o PNG do emblema ocupa
EMBLEM_ADAPTIVE = 0.64  # fracao do canvas 108dp: mantem o emblema dentro da zona segura de 66dp


def polar(r, deg):
    a = math.radians(deg)
    return C + r * math.cos(a), C + r * math.sin(a)


def arc_path(r, a0, a1):
    x0, y0 = polar(r, a0)
    x1, y1 = polar(r, a1)
    large = 1 if abs(a1 - a0) > 180 else 0
    sweep = 1 if a1 > a0 else 0
    return "M%.1f %.1f A%d %d 0 %d %d %.1f %.1f" % (x0, y0, r, r, large, sweep, x1, y1)


def emblem_svg():
    """O emblema: disco, anel ouro, ticks, arcos gelo/ambar e a luva branca no centro (1024x1024)."""
    out = ["<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1024 1024' width='1024' height='1024'>",
           "<defs>",
           "<radialGradient id='plate' cx='50%' cy='44%' r='62%'>",
           "<stop offset='0' stop-color='#163450'/>",
           "<stop offset='0.55' stop-color='#0E2033'/>",
           "<stop offset='1' stop-color='#0A141E'/>",
           "</radialGradient>",
           "</defs>"]

    # prato interno do medidor (deixa a luva branca saltar)
    out.append("<circle cx='%d' cy='%d' r='324' fill='url(#plate)'/>" % (C, C))

    # ticks: 36 ao redor, maiores a cada 30 graus
    for i in range(36):
        ang = i * 10
        major = (i % 3 == 0)
        r0, r1 = (376, 432) if major else (396, 432)
        w = 11 if major else 6
        op = 1.0 if major else 0.5
        x0, y0 = polar(r0, ang)
        x1, y1 = polar(r1, ang)
        out.append("<line x1='%.1f' y1='%.1f' x2='%.1f' y2='%.1f' stroke='%s' stroke-width='%d' "
                   "stroke-opacity='%.2f' stroke-linecap='round'/>" % (x0, y0, x1, y1, GOLD, w, op))

    # anel de instrumento ouro + filete interno
    out.append("<circle cx='%d' cy='%d' r='336' fill='none' stroke='%s' stroke-width='18'/>" % (C, C, GOLD))
    out.append("<circle cx='%d' cy='%d' r='314' fill='none' stroke='%s' stroke-width='3' stroke-opacity='0.45'/>"
               % (C, C, GOLD))

    # arcos externos: gelo em cima a esquerda, ambar em cima a direita
    out.append("<path d='%s' fill='none' stroke='%s' stroke-width='20' stroke-linecap='round'/>"
               % (arc_path(464, 192, 252), ICE))
    out.append("<path d='%s' fill='none' stroke='%s' stroke-width='20' stroke-linecap='round'/>"
               % (arc_path(464, 288, 348), AMBER))
    # marcas curtas no rodape do medidor (eco dos arcos)
    out.append("<path d='%s' fill='none' stroke='%s' stroke-width='14' stroke-linecap='round' stroke-opacity='0.8'/>"
               % (arc_path(464, 66, 86), ICE))
    out.append("<path d='%s' fill='none' stroke='%s' stroke-width='14' stroke-linecap='round' stroke-opacity='0.8'/>"
               % (arc_path(464, 94, 114), AMBER))

    # a luva de boxe branca: mesma silhueta do controls_art.glove(), solida, com as costuras em obsidiana
    s = 3.3
    tx, ty = -129, -129
    out.append("<g transform='translate(%d %d) scale(%.3f) translate(%d %d)'>" % (C, C, s, tx, ty))
    # luva (mitre + polegar) e punho, brancos
    out.append("<path d='M104 150 L103.62 146 Q78 150 76 130 Q76 108 100.38 112 L100 108 Q98 70 140 70 "
               "Q182 70 180 110 L176 142 Q175 150 166 150 Z' fill='#FFFFFF' stroke='#FFFFFF' stroke-width='2' "
               "stroke-linejoin='round'/>")
    out.append("<path d='M110 150 L168 150 L168 182 Q168 188 162 188 L116 188 Q110 188 110 182 Z' "
               "fill='#FFFFFF' stroke='#FFFFFF' stroke-width='2' stroke-linejoin='round'/>")
    # costuras: separacao do polegar, topo do punho e cadarco
    out.append("<path d='M100.38 112 L103.62 146' fill='none' stroke='%s' stroke-width='5.5' stroke-linecap='round'/>"
               % SEAM)
    out.append("<path d='M111 150 L167 150' fill='none' stroke='%s' stroke-width='5.5' stroke-linecap='round'/>"
               % SEAM)
    out.append("<path d='M124 169 L154 169' fill='none' stroke='%s' stroke-width='5.5' stroke-linecap='round'/>"
               % SEAM)
    out.append("</g>")

    out.append("</svg>")
    return "".join(out)


def background_svg(cy="46%", mid="#0C1A27"):
    """Fundo obsidiana com brilho central (base #0A141E)."""
    return ("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1024 1024' width='1024' height='1024'>"
            "<defs><radialGradient id='g' cx='50%' cy='" + cy + "' r='72%'>"
            "<stop offset='0' stop-color='#15293D'/>"
            "<stop offset='0.5' stop-color='" + mid + "'/>"
            "<stop offset='1' stop-color='#070D14'/>"
            "</radialGradient></defs>"
            "<rect width='1024' height='1024' fill='url(#g)'/></svg>")


def render_svg(markup, out_png, size=MASTER):
    with tempfile.TemporaryDirectory() as tmp:
        src = Path(tmp) / "art.svg"
        src.write_text(markup, encoding="utf-8")
        subprocess.run(["rsvg-convert", str(src), "-w", str(size), "-h", str(size), "-o", str(out_png)],
                       check=True)


def rounded_mask(size, radius_frac=0.225, ss=4):
    big = Image.new("L", (size * ss, size * ss), 0)
    ImageDraw.Draw(big).rounded_rectangle((0, 0, size * ss - 1, size * ss - 1),
                                          radius=int(round(size * radius_frac * ss)), fill=255)
    return big.resize((size, size), Image.LANCZOS)


def circle_mask(size, ss=4):
    big = Image.new("L", (size * ss, size * ss), 0)
    ImageDraw.Draw(big).ellipse((0, 0, size * ss - 1, size * ss - 1), fill=255)
    return big.resize((size, size), Image.LANCZOS)


def fit(img, side):
    return img.resize((side, side), Image.LANCZOS)


def compose_tile(bg, emblem, side, shape):
    """Icone legado: fundo + emblema centrado, mascarado em quadrado arredondado ou circulo."""
    tile = fit(bg, side).convert("RGBA")
    e = fit(emblem, max(1, int(round(side * EMBLEM_LEGACY))))
    off = (side - e.width) // 2
    tile.alpha_composite(e, (off, off))
    mask = rounded_mask(side) if shape == "round_rect" else circle_mask(side)
    tile.putalpha(ImageChops.multiply(tile.getchannel("A"), mask))
    return tile


def compose_foreground(emblem, side):
    """Camada da frente do icone adaptativo: emblema transparente centrado na zona segura."""
    out = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    e = fit(emblem, max(1, int(round(side * EMBLEM_ADAPTIVE))))
    off = (side - e.width) // 2
    out.alpha_composite(e, (off, off))
    return out


def save_webp(img, path, quality=95):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, "WEBP", quality=quality, method=6)


def main():
    ap = argparse.ArgumentParser(description="Gera os icones do launcher do Def Jam 2 PT-BR (Block Night).")
    ap.add_argument("--preview", help="diretorio para previews PNG (opcional)")
    args = ap.parse_args()

    with tempfile.TemporaryDirectory() as tmp:
        emblem_png = Path(tmp) / "emblem.png"
        bg_png = Path(tmp) / "bg.png"
        render_svg(emblem_svg(), emblem_png)
        render_svg(background_svg(), bg_png)
        emblem = Image.open(emblem_png).convert("RGBA")
        bg = Image.open(bg_png).convert("RGB")

        report = []
        for dens, legacy in DENSITIES.items():
            adaptive = legacy * 108 // 48
            folder = RES / ("mipmap-" + dens)

            square = compose_tile(bg, emblem, legacy, "round_rect")
            round_ = compose_tile(bg, emblem, legacy, "circle")
            fg = compose_foreground(emblem, adaptive)
            back = fit(bg, adaptive).convert("RGB")

            save_webp(square, folder / "ic_launcher.webp")
            save_webp(round_, folder / "ic_launcher_round.webp")
            save_webp(fg, folder / "ic_launcher_foreground.webp")
            save_webp(back, folder / "ic_launcher_background.webp", quality=92)

            report.append((dens, legacy, adaptive))

        if args.preview:
            pdir = Path(args.preview)
            pdir.mkdir(parents=True, exist_ok=True)
            # icone legado 192 e 48 (o de 48 ampliado para conferir a leitura)
            big = compose_tile(bg, emblem, 432, "round_rect")
            big.save(pdir / "ic_launcher_432_preview.png")
            small = compose_tile(bg, emblem, 48, "round_rect")
            small.resize((192, 192), Image.NEAREST).save(pdir / "ic_launcher_48_x4.png")
            roundbig = compose_tile(bg, emblem, 432, "circle")
            roundbig.save(pdir / "ic_launcher_round_432_preview.png")
            # adaptativo: frente sobre fundo, mascara de circulo de 72dp/108dp (viewport visivel)
            for tag, side in (("432", 432), ("72dp", 72)):
                f = compose_foreground(emblem, 432)
                comp = fit(bg, 432).convert("RGBA")
                comp.alpha_composite(f)
                mask = circle_mask(432)
                comp.putalpha(mask)
                if side != 432:
                    # viewport de 72dp dentro de 108dp -> recorte central
                    crop = int(432 * 72 / 108)
                    off = (432 - crop) // 2
                    comp = comp.crop((off, off, off + crop, off + crop))
                comp.save(pdir / ("adaptive_circle_%s.png" % tag))

    print("%-9s %-12s %-12s %-12s %-12s" % ("dens", "ic_launcher", "round", "foreground", "background"))
    for dens, legacy, adaptive in report:
        print("%-9s %-12s %-12s %-12s %-12s" % (dens, "%dx%d" % (legacy, legacy), "%dx%d" % (legacy, legacy),
                                                 "%dx%d" % (adaptive, adaptive), "%dx%d" % (adaptive, adaptive)))
    print("icones gravados em", RES)


if __name__ == "__main__":
    main()
