#!/usr/bin/env python3
"""Download all product images referenced in DataSeeder.java to frontend/public/images/products/.

Usage (from repo root, on a machine with internet access):
    python scripts/download_product_images.py
    python scripts/download_product_images.py --rewrite-seeder
"""

from __future__ import annotations

import argparse
import re
import sys
import urllib.error
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SEEDER_PATH = ROOT / "backend" / "src" / "main" / "java" / "com" / "esct" / "shopizer" / "config" / "DataSeeder.java"
OUT_DIR = ROOT / "frontend" / "public" / "images" / "products"
URL_PATTERN = re.compile(r"https://cdn\.dummyjson\.com/product-images/([^/]+)/([^/]+)/([^\"/]+)")


def download_all(rewrite_seeder: bool = False) -> int:
    if not SEEDER_PATH.exists():
        print(f"Error: DataSeeder.java not found at {SEEDER_PATH}", file=sys.stderr)
        return 1

    content = SEEDER_PATH.read_text(encoding="utf-8")
    matches = list(URL_PATTERN.finditer(content))
    if not matches:
        print("No cdn.dummyjson.com product-images URLs found in DataSeeder.java.")
        return 0

    seen: dict[str, Path] = {}
    failed: list[str] = []

    for m in matches:
        url = m.group(0)
        if url in seen:
            continue

        category, slug, filename = m.group(1), m.group(2), m.group(3)
        ext = Path(filename).suffix or ".webp"
        target = OUT_DIR / category / f"{slug}{ext}"
        target.parent.mkdir(parents=True, exist_ok=True)
        seen[url] = target

        if target.exists() and target.stat().st_size > 0:
            print(f"[skip] {target.relative_to(ROOT)}")
            continue

        try:
            req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
            with urllib.request.urlopen(req, timeout=15) as resp:
                data = resp.read()
            target.write_bytes(data)
            print(f"[ok]   {target.relative_to(ROOT)} ({len(data)} bytes)")
        except (urllib.error.URLError, TimeoutError, OSError) as exc:
            print(f"[fail] {url} -> {exc}", file=sys.stderr)
            failed.append(url)

    if rewrite_seeder and not failed:
        def replace_url(m: re.Match[str]) -> str:
            category, slug, filename = m.group(1), m.group(2), m.group(3)
            ext = Path(filename).suffix or ".webp"
            return f"/images/products/{category}/{slug}{ext}"

        updated = URL_PATTERN.sub(replace_url, content)
        SEEDER_PATH.write_text(updated, encoding="utf-8")
        print(f"\nUpdated {SEEDER_PATH.relative_to(ROOT)} to use local /images/products/ paths.")
    elif rewrite_seeder and failed:
        print("\nSkipped --rewrite-seeder because some downloads failed.", file=sys.stderr)

    print(f"\nDone: {len(seen) - len(failed)}/{len(seen)} images ready.")
    return 1 if failed else 0


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Download seeded product images locally.")
    parser.add_argument(
        "--rewrite-seeder",
        action="store_true",
        help="Rewrite DataSeeder.java URLs to /images/products/... after downloading.",
    )
    args = parser.parse_args()
    raise SystemExit(download_all(rewrite_seeder=args.rewrite_seeder))
