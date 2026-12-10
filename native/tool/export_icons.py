#!/usr/bin/env python3
"""Exports the launcher icons from the masters in native/brand/.

    python3 native/tool/export_icons.py

One icon per master, chosen in Settings (LauncherIcon.kt): app-icon.svg is the default
ic_launcher, app-icon-light.svg ic_launcher_light, app-icon-emerald.svg
ic_launcher_emerald, app-icon-gold.svg ic_launcher_gold. Each gets, in res/mipmap-<density>/, the adaptive background and
foreground layers (108 dp; the foreground at 66% so launcher masks keep the lettering)
and the legacy square icon for Android 7, plus its adaptive-icon XML in
mipmap-anydpi-v26/. The monochrome layer (themed icons) is shared and left alone.

Renders with headless Google Chrome and encodes with cwebp (brew install webp).
"""
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BRAND = ROOT / "brand"
RES = ROOT / "app/src/main/res"
CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
MASTERS = {"app-icon.svg": "ic_launcher", "app-icon-light.svg": "ic_launcher_light", "app-icon-emerald.svg": "ic_launcher_emerald", "app-icon-gold.svg": "ic_launcher_gold"}
ADAPTIVE = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
  <background android:drawable="@mipmap/{0}_background"/>
  <foreground android:drawable="@mipmap/{0}_foreground"/>
  <monochrome android:drawable="@mipmap/ic_launcher_monochrome"/>
</adaptive-icon>
"""


def layers(svg: str) -> dict[str, str]:
    """Splits a master into the full icon, its background and its 66% foreground."""
    head, body = svg.split("</defs>", 1)
    body = body.replace("</svg>", "")
    bg = re.search(r'<rect width="256" height="256" fill="url\(#bg\)"/>', body).group(0)
    art = body.replace(bg, "")
    fore = f'<g transform="translate(128 128) scale(.66) translate(-128 -128)">{art}</g>'
    return {
        "": svg,
        "_background": f"{head}</defs>{bg}</svg>",
        "_foreground": f"{head}</defs>{fore}</svg>",
    }


def render(svg: str, size: int, out: Path, tmp: Path) -> None:
    page = tmp / "icon.html"
    page.write_text(
        "<!DOCTYPE html><html><body style='margin:0;background:transparent'>"
        f"<img src='icon.svg' width='{size}' height='{size}' style='display:block'></body></html>"
    )
    (tmp / "icon.svg").write_text(svg)
    png = tmp / "icon.png"
    subprocess.run(
        [CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1",
         "--default-background-color=00000000", f"--window-size={size},{size}",
         f"--screenshot={png}", page.as_uri()],
        check=True, capture_output=True,
    )
    subprocess.run(["cwebp", "-quiet", "-lossless", "-exact", str(png), "-o", str(out)], check=True)


def main() -> None:
    if not Path(CHROME).exists() or not shutil.which("cwebp"):
        sys.exit("Needs Google Chrome and cwebp (brew install webp).")
    with tempfile.TemporaryDirectory() as t:
        tmp = Path(t)
        only = sys.argv[1:]  # optional: export just these masters
        for master, name in MASTERS.items():
            if only and master not in only:
                continue
            parts = layers((BRAND / master).read_text())
            for density, scale in DENSITIES.items():
                out = RES / f"mipmap-{density}"
                for suffix, svg in parts.items():
                    size = round((48 if suffix == "" else 108) * scale)
                    render(svg, size, out / f"{name}{suffix}.webp", tmp)
            (RES / "mipmap-anydpi-v26" / f"{name}.xml").write_text(ADAPTIVE.format(name))
            print(f"{master} → {name}")


if __name__ == "__main__":
    main()
