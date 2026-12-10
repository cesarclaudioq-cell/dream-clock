#!/usr/bin/env python3
"""Download and import reviewed CC0 art into the isolated DREAM CLOCK Premium branch."""
from __future__ import annotations
import hashlib
import shutil
import subprocess
import tempfile
import zipfile
from pathlib import Path
from urllib.request import Request, urlopen

ROOT = Path("android/app/src/main/assets/premium")
ANIMALS_URL = "https://opengameart.org/sites/default/files/kenney_animalPackRedux.zip"
BACKGROUND_URL = "https://opengameart.org/sites/default/files/kenney_backgroundElements.zip"
GEMS_URL = "https://opengameart.org/sites/default/files/Gems%20-%20No%20Background.zip"
REMASTERED_BASE = "https://raw.githubusercontent.com/Tiddybub/2d-assets/main/tiles-terrain/background-elements-remastered/Backgrounds/"

ANIMALS = [
    "bear", "buffalo", "chick", "chicken", "cow", "crocodile", "duck",
    "elephant", "frog", "goat", "hippo", "horse", "monkey", "moose",
    "narwhal", "owl", "parrot", "pig", "sloth", "snake", "walrus", "whale",
]
SAMPLE_BACKGROUNDS = [
    "colored_castle.png", "colored_desert.png", "colored_forest.png",
    "colored_talltrees.png",
]
REMASTERED_BACKGROUNDS = {
    "backgroundCastles.png": "kenney-castles.png",
    "backgroundColorDesert.png": "kenney-desert-color.png",
    "backgroundColorFall.png": "kenney-autumn.png",
    "backgroundColorForest.png": "kenney-forest-color.png",
    "backgroundColorGrass.png": "kenney-grass-color.png",
    "backgroundDesert.png": "kenney-desert.png",
    "backgroundForest.png": "kenney-forest.png",
}

def download(url: str, target: Path) -> bytes:
    target.parent.mkdir(parents=True, exist_ok=True)
    request = Request(url, headers={"User-Agent": "DREAM-CLOCK-CC0-Premium-Importer/1.0"})
    with urlopen(request, timeout=120) as response:
        data = response.read()
    if not data:
        raise RuntimeError(f"Empty response: {url}")
    target.write_bytes(data)
    print(f"Downloaded {target.name}: {len(data)} bytes, SHA256={hashlib.sha256(data).hexdigest()}")
    return data

def find_entry(archive: zipfile.ZipFile, suffix: str) -> zipfile.ZipInfo:
    wanted = suffix.lower().replace("\\\\", "/")
    hits = [
        item for item in archive.infolist()
        if not item.is_dir() and item.filename.lower().replace("\\\\", "/").endswith(wanted)
    ]
    if len(hits) != 1:
        raise RuntimeError(f"Expected one ZIP member ending in {suffix}; found {len(hits)}")
    return hits[0]

def copy_entry(archive: zipfile.ZipFile, suffix: str, target: Path) -> None:
    data = archive.read(find_entry(archive, suffix))
    if not data:
        raise RuntimeError(f"Empty ZIP image: {suffix}")
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(data)

def main() -> None:
    temp = Path(tempfile.mkdtemp(prefix="dream-clock-cc0-"))
    try:
        animal_zip = temp / "animal-pack-redux.zip"
        background_zip = temp / "background-elements.zip"
        gems_zip = temp / "gems-no-background.zip"
        download(ANIMALS_URL, animal_zip)
        download(BACKGROUND_URL, background_zip)
        download(GEMS_URL, gems_zip)

        pets_dir = ROOT / "pets"
        scenes_dir = ROOT / "scenes"
        gems_dir = ROOT / "accessories" / "gems"
        pets_dir.mkdir(parents=True, exist_ok=True)
        scenes_dir.mkdir(parents=True, exist_ok=True)
        gems_dir.mkdir(parents=True, exist_ok=True)

        with zipfile.ZipFile(animal_zip) as archive:
            for animal in ANIMALS:
                copy_entry(archive, f"PNG/Round/{animal}.png", pets_dir / f"kenney_{animal}.png")

        with zipfile.ZipFile(background_zip) as archive:
            sample_names = {
                "colored_castle.png": "kenney-sample-castle.png",
                "colored_desert.png": "kenney-sample-desert.png",
                "colored_forest.png": "kenney-sample-forest.png",
                "colored_talltrees.png": "kenney-sample-talltrees.png",
            }
            for source_name, target_name in sample_names.items():
                copy_entry(archive, f"Samples/{source_name}", scenes_dir / target_name)

        for source_name, target_name in REMASTERED_BACKGROUNDS.items():
            download(REMASTERED_BASE + source_name, scenes_dir / target_name)

        with zipfile.ZipFile(gems_zip) as archive:
            gem_pngs = sorted(
                (item for item in archive.infolist()
                 if not item.is_dir()
                 and item.filename.lower().endswith(".png")
                 and "__macosx/" not in item.filename.lower()),
                key=lambda item: item.filename.lower()
            )
            if len(gem_pngs) != 100:
                raise RuntimeError(f"Expected 100 individual transparent gem PNGs; found {len(gem_pngs)}")
            for index, item in enumerate(gem_pngs, start=1):
                data = archive.read(item)
                if not data:
                    raise RuntimeError(f"Empty gem image: {item.filename}")
                (gems_dir / f"gem-{index:03d}.png").write_bytes(data)

        counts = (
            len(list(pets_dir.glob("kenney_*.png"))),
            len(list(scenes_dir.glob("kenney-*.png"))),
            len(list(gems_dir.glob("gem-*.png")))
        )
        if counts != (22, 11, 100):
            raise RuntimeError(f"Unexpected imported totals: {counts}")
        print(f"CC0 assets imported: {counts[0]} pets, {counts[1]} scenes, {counts[2]} accessories.")
    finally:
        shutil.rmtree(temp, ignore_errors=True)

if __name__ == "__main__":
    main()
