#!/usr/bin/env python3
"""Icones do HUD do Def Jam 2 PT-BR (tema "Block Night"): PNGs 512x512 em res/drawable-nodpi/hud_*.png.

Cada icone e o glifo branco com contorno escuro, sem disco e sem letra: o TouchControls.java desenha o
vidro, o aro de acento, os arcos, o ripple e o rotulo da acao em PT-BR. As formas vem de controls_art.py
(as mesmas do port original: luva, tenis, mao, chevrons, escudo, raio, mira, seta, engrenagem) mais o play
do INICIAR.

Cada glifo e medido (bbox alfa) e reenquadrado para preencher 88% da caixa 512x512, centrado, com a
espessura do traco fixa no espaco final (WHITE_STROKE / DARK_STROKE no viewBox 260) -- assim todos os
icones tem o mesmo peso visual independente do tamanho original do desenho. Rode:
    python3 tools/hud_icons.py
"""
import re
import subprocess
import sys
import tempfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import controls_art as ca  # noqa: E402

OUT = ca.ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi"
PX = 512
DARK = "#06111a"
FILL = 0.88        # quanto da caixa o glifo ocupa (maior dimensao)
WHITE_STROKE = 18.0  # traco branco final, em unidades do viewBox 260
DARK_STROKE = 31.0   # contorno escuro final, em unidades do viewBox 260


def play():
    """INICIAR: um triangulo de play."""
    return ca.shape("M100 84 L180 130 L100 176 Z")


ICONS = {
    "soco": ca.glove,        # SOCO
    "chute": ca.sneaker,     # CHUTE
    "agarrar": ca.hand,      # AGARRAR
    "correr": ca.dash,       # CORRER
    "defender": ca.shield,   # DEFENDER
    "pesado": ca.bolt,       # PESADO / selo dos macros
    "alvo": ca.crosshair,    # ALVO
    "iniciar": play,         # INICIAR
    "voltar": ca.back,       # VOLTAR
    "engrenagem": ca.cog,    # AJUSTES
}


def layer(markup, color, width_mul, fill_opacity):
    """O mesmo glifo numa cor, com os tracos multiplicados por width_mul e o preenchimento em fill_opacity."""
    m = markup.replace("#ffffff", color).replace("fill-opacity='0.16'", "fill-opacity='%s'" % fill_opacity)
    m = re.sub(r"stroke-width='([0-9.]+)'", lambda g: "stroke-width='%.2f'" % (float(g.group(1)) * width_mul), m)
    return ("<g stroke='%s' stroke-opacity='1' stroke-width='%.2f' stroke-linecap='round' stroke-linejoin='round' "
            "fill='none'>%s</g>" % (color, ca.W * width_mul, m))


def layers_for(body, k):
    """Tracos com espessura final WHITE_STROKE/DARK_STROKE depois do scale(k) do reenquadramento."""
    white = (WHITE_STROKE / k) / ca.W
    dark = (DARK_STROKE / k) / ca.W
    return layer(body, DARK, dark, 1.0) + layer(body, "#ffffff", white, 0.28)


def wrap(inner, transform=None):
    if transform is None:
        body = inner
    else:
        body = "%s%s</g>" % (transform, inner)
    return ("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 260 260' width='%d' height='%d'>%s</svg>"
            % (PX, PX, body))


def bbox(png):
    """(w, h, x, y) do que tem alfa, em pixels do PNG 512."""
    out = subprocess.run(
        ["magick", str(png), "-alpha", "extract", "-threshold", "1%", "-format", "%@", "info:"],
        check=True, capture_output=True, text=True).stdout.strip()
    w, rest = out.split("x")
    h, x, y = (int(v) for v in rest.split("+"))
    return int(w), h, x, y


def icon_svg(draw, tmp, name):
    body = draw()
    png = tmp / (name + ".png")
    k = 2.0
    for _ in range(4):
        src = tmp / (name + ".svg")
        src.write_text(wrap(layers_for(body, k)))
        subprocess.run(["rsvg-convert", str(src), "-w", str(PX), "-h", str(PX), "-o", str(png)], check=True)
        w, h, x, y = bbox(png)
        new_k = FILL * PX / max(w, h)
        if abs(new_k - k) < 0.002:
            k = new_k
            break
        k = new_k
    # bbox final do glifo cru (sem o transform) para centrar
    src.write_text(wrap(layers_for(body, k)))
    subprocess.run(["rsvg-convert", str(src), "-w", str(PX), "-h", str(PX), "-o", str(png)], check=True)
    w, h, x, y = bbox(png)
    cx = (x + w * 0.5) * 260.0 / PX
    cy = (y + h * 0.5) * 260.0 / PX
    tf = "<g transform='translate(130 130) scale(%.5f) translate(%.3f %.3f)'>" % (k, -cx, -cy)
    return wrap(layers_for(body, k), tf)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmpd:
        tmp = Path(tmpd)
        for name, draw in ICONS.items():
            src = tmp / (name + ".svg")
            src.write_text(icon_svg(draw, tmp, name))
            subprocess.run(["rsvg-convert", str(src), "-w", str(PX), "-h", str(PX), "-o", str(OUT / ("hud_%s.png" % name))],
                           check=True)
    print("hud icons:", ", ".join(ICONS))


if __name__ == "__main__":
    main()
