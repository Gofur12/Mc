#!/usr/bin/env python3
"""One-shot, auditable source/resource identity migration for the Nebula module."""
from pathlib import Path
import shutil
import subprocess

ROOT = Path(".")
JAVA_ROOT = ROOT / "src/main/java"
RES_ROOT = ROOT / "src/main/resources"

# Restore the ambient-music helper portion of the former title-screen renderer.
# The old TitleScreenMixin is deleted, so it cannot render or replace the vanilla title screen.
helper_path = JAVA_ROOT / "Dev/lyricszymu/gui/ZymuTitleScreenRenderer.java"
helper_target = JAVA_ROOT / "Dev/lyricszymu/gui/NebulaTitleScreenRenderer.java"
if not helper_target.exists():
    try:
        helper_source = subprocess.check_output([
            "git", "show", "origin/main:src/main/java/Dev/lyricszymu/gui/ZymuTitleScreenRenderer.java"
        ], text=True)
        helper_target.parent.mkdir(parents=True, exist_ok=True)
        helper_target.write_text(helper_source, encoding="utf-8")
    except subprocess.CalledProcessError as exc:
        raise SystemExit("Could not restore ambient music helper from main: " + str(exc))

# The old wrapper is superseded: the migrated screen becomes the real NebulaHubScreen.
old_wrapper = JAVA_ROOT / "Dev/nebula/gui/NebulaHubScreen.java"
if old_wrapper.exists():
    old_wrapper.unlink()

# Remove obsolete vanilla title/menu injection code. These classes were not registered
# in the active mixin config; deleting them prevents accidental reactivation.
obsolete = [
    JAVA_ROOT / "Dev/lyricszymu/mixin/TitleScreenMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/GameMenuScreenMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/PressableWidgetMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/SliderWidgetMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuEntryListMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuLanServerEntryMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuOptionEntryMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuScreenMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuScrollableMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuServerEntryMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuServerListMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuSubListLayoutMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuTextFieldMixin.java",
    JAVA_ROOT / "Dev/lyricszymu/mixin/ZymuWorldEntryMixin.java",
]
for path in obsolete:
    if path.exists():
        path.unlink()

# Drop the old bundled mod binary; the repository now builds its own Nebula artifact.
old_binary = ROOT / "original/LyricsZymu-Mobile-1_6_1_21_11.jar"
if old_binary.exists():
    old_binary.unlink()
if (ROOT / "original").exists() and not any((ROOT / "original").iterdir()):
    (ROOT / "original").rmdir()

# Replace brand-specific identifiers in text, preserving third-party vendored packages.
replacements = [
    ("Dev.lyricszymu", "dev.nebula"),
    ("Dev/lyricszymu", "dev/nebula"),
    ("Dev.nebula", "dev.nebula"),
    ("LyricsZymuScreen", "NebulaHubScreen"),
    ("LyricsZymuClient", "NebulaClient"),
    ("LyricsZymuDownloader", "NebulaDownloader"),
    ("LZConfig", "NebulaConfig"),
    ("CornerLzBadge", "NebulaBadge"),
    ("Zymu", "Nebula"),
    ("zymu", "nebula"),
    ("LyricsNebula", "Nebula"),
    ("lyricsnebula", "nebula"),
    ("Nebula-Lyrics-Hub", "Nebula"),
    ("Nebula Lyrics Hub", "Nebula Client"),
    ("LzBadgeCorner", "NebulaBadgeCorner"),
    ("lzCornerBadge", "nebulaBadgeEnabled"),
    ("lzBadgeCorner", "nebulaBadgeCorner"),
    ("lzBadgeX", "nebulaBadgeX"),
    ("lzBadgeY", "nebulaBadgeY"),
    ("LZ_BADGE", "NEBULA_BADGE"),
    ("LYRICSZYMU", "NEBULA"),
]
text_suffixes = {
    ".java", ".json", ".gradle", ".properties", ".yml", ".yaml",
    ".toml", ".md", ".txt", ".cfg", ".accesswidener", ".fsh", ".vsh",
}
for path in list(ROOT.rglob("*")):
    if not path.is_file() or ".git" in path.parts:
        continue
    if ".github" in path.parts and "workflows" in path.parts:
        continue  # Workflow files are maintained separately; GITHUB_TOKEN lacks workflow write scope.
    if path.suffix.lower() not in text_suffixes:
        continue
    try:
        content = path.read_text(encoding="utf-8")
    except (UnicodeDecodeError, OSError):
        continue
    updated = content
    for old, new in replacements:
        updated = updated.replace(old, new)
    if updated != content:
        path.write_text(updated, encoding="utf-8")

# Rename badge identifiers while preserving a one-time alias for existing user configs.
config_path = JAVA_ROOT / "Dev/lyricszymu/config/ConfigManager.java"
if not config_path.exists():
    config_path = JAVA_ROOT / "dev/nebula/config/ConfigManager.java"
if config_path.exists():
    config_text = config_path.read_text(encoding="utf-8")
    anchor = "      for (Entry var12 : new ArrayList<Entry>(var2.entrySet())) {"
    alias_code = """      String[][] legacyBadgeKeys = new String[][]{
         { "lz" + "CornerBadge", "nebulaBadgeEnabled" },
         { "lz" + "BadgeCorner", "nebulaBadgeCorner" },
         { "lz" + "BadgeX", "nebulaBadgeX" },
         { "lz" + "BadgeY", "nebulaBadgeY" }
      };
      for (String[] alias : legacyBadgeKeys) {
         if (var2.has(alias[0])) {
            if (!var2.has(alias[1])) var2.add(alias[1], var2.get(alias[0]));
            var2.remove(alias[0]);
         }
      }

"""
    if anchor in config_text and "legacyBadgeKeys" not in config_text:
        config_path.write_text(config_text.replace(anchor, alias_code + anchor, 1), encoding="utf-8")

# Rename the source package and resource namespace directories.
moves = [
    (JAVA_ROOT / "Dev/lyricszymu", JAVA_ROOT / "dev/nebula"),
    (RES_ROOT / "assets/lyricszymu", RES_ROOT / "assets/nebula"),
]
for source, target in moves:
    if source.exists():
        target.parent.mkdir(parents=True, exist_ok=True)
        if target.exists():
            shutil.copytree(source, target, dirs_exist_ok=True)
            shutil.rmtree(source)
        else:
            shutil.move(str(source), str(target))

# Normalize the Java package root casing after moving the legacy package.
old_java_root = JAVA_ROOT / "Dev"
new_java_root = JAVA_ROOT / "dev"
if old_java_root.exists():
    new_java_root.mkdir(parents=True, exist_ok=True)
    for child in list(old_java_root.iterdir()):
        destination = new_java_root / child.name
        if destination.exists() and destination.is_dir() and child.is_dir():
            shutil.copytree(child, destination, dirs_exist_ok=True)
            shutil.rmtree(child)
        elif destination.exists():
            destination.unlink()
            shutil.move(str(child), str(destination))
        else:
            shutil.move(str(child), str(destination))
    if old_java_root.exists() and not any(old_java_root.iterdir()):
        old_java_root.rmdir()

# Rename all paths with legacy brand tokens, bottom-up to avoid parent collisions.
for path in sorted(ROOT.rglob("*"), key=lambda p: len(p.parts), reverse=True):
    if ".git" in path.parts or not path.exists():
        continue
    name = path.name
    renamed = name.replace("LyricsZymuScreen", "NebulaHubScreen")
    renamed = renamed.replace("LyricsZymuClient", "NebulaClient")
    renamed = renamed.replace("LyricsZymuDownloader", "NebulaDownloader")
    renamed = renamed.replace("LZConfig", "NebulaConfig")
    renamed = renamed.replace("CornerLzBadge", "NebulaBadge")
    renamed = renamed.replace("LyricsZymu", "Nebula")
    renamed = renamed.replace("LyricsNebula", "Nebula")
    renamed = renamed.replace("Zymu", "Nebula")
    renamed = renamed.replace("lyricszymu", "nebula")
    renamed = renamed.replace("lyricsnebula", "nebula")
    renamed = renamed.replace("zymu", "nebula")
    if renamed != name:
        target = path.with_name(renamed)
        target.parent.mkdir(parents=True, exist_ok=True)
        if target.exists():
            if path.is_dir() and target.is_dir():
                shutil.copytree(path, target, dirs_exist_ok=True)
                shutil.rmtree(path)
            else:
                path.unlink()
        else:
            path.rename(target)

# Rename Fabric metadata files and point Loom at the new access widener.
for old, new in [
    (RES_ROOT / "lyricszymu.mixins.json", RES_ROOT / "nebula.mixins.json"),
    (RES_ROOT / "lyricszymu.accesswidener", RES_ROOT / "nebula.accesswidener"),
]:
    if old.exists():
        old.rename(new)

# Rebrand build coordinates and output artifact.
settings = ROOT / "settings.gradle"
if settings.exists():
    s = settings.read_text(encoding="utf-8").replace("rootProject.name = 'lyricszymu'", "rootProject.name = 'nebula'")
    settings.write_text(s, encoding="utf-8")
build = ROOT / "build.gradle"
if build.exists():
    s = build.read_text(encoding="utf-8")
    s = s.replace("Nebula-Lyrics-Hub", "Nebula")
    s = s.replace("lyricszymu.accesswidener", "nebula.accesswidener")
    build.write_text(s, encoding="utf-8")

# Keep only active HUD/render mixins; remove vanilla title/menu mixin registrations.
mixins = RES_ROOT / "nebula.mixins.json"
if mixins.exists():
    import json
    data = json.loads(mixins.read_text(encoding="utf-8"))
    data["package"] = "dev.nebula.mixin"
    data["client"] = [
        name for name in data.get("client", [])
        if name not in {
            "TitleScreenMixin", "GameMenuScreenMixin", "PressableWidgetMixin",
            "SliderWidgetMixin", "NebulaEntryListMixin", "NebulaLanServerEntryMixin",
            "NebulaOptionEntryMixin", "NebulaScreenMixin", "NebulaScrollableMixin",
            "NebulaServerEntryMixin", "NebulaServerListMixin", "NebulaSubListLayoutMixin",
            "NebulaTextFieldMixin", "NebulaWorldEntryMixin"
        }
    ]
    mixins.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")

# Ensure the Fabric descriptor uses Nebula identity and entrypoint.
fabric = RES_ROOT / "fabric.mod.json"
if fabric.exists():
    import json
    data = json.loads(fabric.read_text(encoding="utf-8"))
    data["id"] = "nebula"
    data["name"] = "Nebula"
    data["icon"] = "assets/nebula/icon.png"
    data["entrypoints"] = {"client": ["dev.nebula.NebulaClient"]}
    data["mixins"] = ["nebula.mixins.json"]
    data["accessWidener"] = "nebula.accesswidener"
    fabric.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")

# Final source-level audit. Old identifiers must not remain in tracked text files.
leftovers = []
for path in ROOT.rglob("*"):
    if not path.is_file() or ".git" in path.parts:
        continue
    if path.suffix.lower() not in text_suffixes:
        continue
    try:
        content = path.read_text(encoding="utf-8")
    except (UnicodeDecodeError, OSError):
        continue
    if any(token in content for token in ("lyricszymu", "LyricsZymu", "Zymu", "Dev.lyricszymu", "Dev/lyricszymu", "lyricsnebula", "LyricsNebula", "LzBadgeCorner", "lzCornerBadge", "lzBadgeCorner", "lzBadgeX", "lzBadgeY", "LZ_BADGE")):
        leftovers.append(str(path))
if leftovers:
    raise SystemExit("Legacy identity remains in text files:\n" + "\n".join(leftovers[:100]))

print("Nebula source/resource rebrand completed.")
