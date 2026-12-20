# LyricsZymu (Fabric, MC 1.21.11) - versi dipangkas: musik, lirik, UI

Hasil decompile Vineflower 1.12.0 dari jar asli (`original/`), lalu fitur selain musik/lirik/UI dihapus.

Dipertahankan:
- Pemutar musik: native (NativeAudioPlayer/NativeMusicHub), Spotify, YouTube Music, playlist, MobileBridgeBackend
- Lirik + semua gaya lirik (Air, World, Kinetic, Collage Pop, Sticker Pulse, Sparkle Drift, Ethereal, dll)
- UI: LyricsZymuScreen (tab Music, Themes, Lyrics, Style, Display, Move, Saved), PlayerScreen, HudEditor,
  TopBar/notch, widget player HUD + badge, title screen/menu theme, HotbarStyle

Dihapus: stream bridge (TikTok/Saweria/SociaBuzz/request/chat), chat HUD, cosmetic/wings, sky/world panel,
perf/FpsBoost, extra HUD (koordinat/armor/status), keys/CPS, license key.

Catatan:
- Nama Minecraft masih intermediary (class_332 dst). Butuh remap ke Yarn/Mojang sebelum bisa dikembangkan nyaman.
- Belum pernah dikompilasi penuh (tanpa Minecraft/Fabric di sandbox). Hanya dicek: tidak ada referensi dangling ke kelas proyek.
- `javazoom/` dan `net/sourceforge/jaad/` adalah library pihak ketiga yang ikut ter-bundle.
- Lisensi mod asli: ARR (EBYmc). Jadikan repo private.

## Build
Isi `fabric_api_version` dan `modmenu_version` di `gradle.properties` (lihat https://fabricmc.net/develop),
lalu jalankan workflow "Build jar" di tab Actions (bisa dari HP). Jar hasil + build.log ada di artifact.
Belum pernah diuji: kalau gagal, kirim build.log, error kompilasi pertama biasanya cukup untuk diperbaiki.

## Workflow
- `extract-zip.yml`: upload zip ke repo (mis. `upload/source.zip`), lalu Actions > "Extract zip ke repo" > Run workflow. Isi zip diekstrak ke root repo dan di-commit. Folder `.github` di dalam zip dilewati.
- `build-jar.yml`: build jar, hasil di artifact `LyricsZymu-jar` (log di artifact `build-log` kalau gagal).
