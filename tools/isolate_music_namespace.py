#!/usr/bin/env python3
"""Relocate the Music Hub source and resource namespaces away from Nebula core.

This migration is intentionally idempotent, isolated, and verified by the branch build.
"""
from pathlib import Path
import shutil

ROOT = Path(".")
JAVA = ROOT / "src/main/java"
RES = ROOT / "src/main/resources"

def move_dir(src: Path, dst: Path):
    if not src.exists():
        return
    if dst.exists():
        raise SystemExit(f"Refusing to merge namespace directories: {src} -> {dst}")
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.move(str(src), str(dst))

# Relocate every Java package owned or bundled by this standalone Music Hub.
move_dir(JAVA / "dev/nebula", JAVA / "dev/nebulamusic")
move_dir(JAVA / "javazoom", JAVA / "dev/nebulamusic/lib/javazoom")
move_dir(JAVA / "net/sourceforge/jaad", JAVA / "dev/nebulamusic/lib/jaad")

# Relocate assets and decoder data so copying src/ cannot overwrite Nebula core.
move_dir(RES / "assets/nebula", RES / "assets/nebulamusic")
move_dir(RES / "javazoom", RES / "dev/nebulamusic/lib/javazoom")
move_dir(RES / "nebula.mixins.json", RES / "nebulamusic.mixins.json")
move_dir(RES / "nebula.accesswidener", RES / "nebulamusic.accesswidener")

# Fabric requires this exact name inside the built JAR, but the source filename
# must remain unique when this src/ tree is copied into the Nebula project.
mod_json = RES / "fabric.mod.json"
if mod_json.exists():
    target = RES / "nebulamusic.mod.json"
    if target.exists():
        raise SystemExit(f"Refusing to overwrite {target}")
    mod_json.rename(target)

replacements = (
    ("dev.nebula", "dev.nebulamusic"),
    ("dev/nebula", "dev/nebulamusic"),
    ("net.sourceforge.jaad", "dev.nebulamusic.lib.jaad"),
    ("net/sourceforge/jaad", "dev/nebulamusic/lib/jaad"),
    ("javazoom.jl", "dev.nebulamusic.lib.javazoom.jl"),
    ("javazoom/", "dev/nebulamusic/lib/javazoom/"),
    ("assets/nebula", "assets/nebulamusic"),
    ("nebula:", "nebulamusic:"),
    ("nebula.mixins.json", "nebulamusic.mixins.json"),
    ("nebula.accesswidener", "nebulamusic.accesswidener"),
    ('"id": "nebula"', '"id": "nebulamusic"'),
)
text_suffixes = {".java", ".json", ".txt", ".fsh", ".mcmeta", ".accesswidener",
                 ".gradle", ".properties", ".md", ".yml"}
for base in (ROOT / "src/main/java", RES):
    if not base.exists():
        continue
    for path in base.rglob("*"):
        if not path.is_file() or path.suffix.lower() not in text_suffixes:
            continue
        try:
            original = path.read_text(encoding="utf-8")
        except UnicodeDecodeError:
            continue
        updated = original
        for old, new in replacements:
            updated = updated.replace(old, new)
        if updated != original:
            path.write_text(updated, encoding="utf-8")

# Keep the built Fabric mod metadata canonical while preserving a unique source path.
gradle = ROOT / "build.gradle"
content = gradle.read_text(encoding="utf-8")
content = content.replace("group = 'dev.nebula'", "group = 'dev.nebulamusic'")
content = content.replace("archivesName = 'Nebula'", "archivesName = 'NebulaMusicHub'")
content = content.replace("file('src/main/resources/nebula.accesswidener')",
                          "file('src/main/resources/nebulamusic.accesswidener')")
content = content.replace("filesMatching('fabric.mod.json')",
                          "filesMatching('nebulamusic.mod.json')")
if "rename 'nebulamusic.mod.json', 'fabric.mod.json'" not in content:
    content = content.replace(
        "filesMatching('nebulamusic.mod.json') { expand 'version': project.version }",
        "filesMatching('nebulamusic.mod.json') { expand 'version': project.version }\n    rename 'nebulamusic.mod.json', 'fabric.mod.json'"
    )
gradle.write_text(content, encoding="utf-8")

settings = ROOT / "settings.gradle"
settings.write_text(settings.read_text(encoding="utf-8").replace(
    "rootProject.name = 'nebula'", "rootProject.name = 'nebula-music-hub'"),
    encoding="utf-8")

print("Music Hub namespace relocation completed.")
