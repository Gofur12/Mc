# Nebula Lyrics Hub (Fabric, Minecraft 1.21.11)

Modul musik dan lirik untuk Nebula Client. Repository ini menjadi sumber build modul yang kemudian dibundel ke repository `Gofur12/nebula` sebagai nested Fabric mod.

## Fitur yang dipertahankan
- Pemutar musik: Native Player, Spotify, YouTube Music, playlist, dan antrean.
- Sinkronisasi lirik dan style Floating, World 3D, Kinetic, Collage Pop, Sticker Pulse, dan Sparkle Drift.
- Dynamic Island / Top Bar, player HUD, dan HUD editor.
- Hub dengan navigasi tab di bagian bawah.
- Tema dan warna mengikuti ThemeManager milik Nebula saat modul dijalankan di dalam Nebula Client.

## Perubahan UI
- Title screen khusus modul dinonaktifkan; title screen Nebula/Minecraft tetap menjadi pemilik tampilan utama.
- Kustomisasi menu Minecraft (title, pause, options, world/server list, dan screen widgets) dinonaktifkan.
- Dynamic Island dan HUD musik tetap aktif.
- Style lirik Sky dihapus dari pilihan; konfigurasi lama otomatis dipindahkan ke Floating.
- Pemilih tema lokal dan halaman preset tema dihapus.

## Kompatibilitas internal
Nama mod ID `lyricsnebula`, package lama, dan folder resource lama masih dipertahankan sebagai namespace kompatibilitas untuk mencegah resource ID, font, shader, serta mixin menjadi rusak. Nama yang terlihat di UI, HUD, metadata, dan artefak build menggunakan branding Nebula.

## Build dan rilis
Workflow **Build jar** membangun modul dengan Java 21 dan Fabric 1.21.11, lalu menerbitkan release bergulir:

- Release tag: `nebula-lyrics-hub`
- Asset: `Nebula-Lyrics-Hub.jar`
- Artifact Actions: `Nebula-Lyrics-Hub`

Repository Nebula mengunduh asset release ini saat build, memasukkannya sebagai nested Fabric mod, lalu menyediakan tombol **Lyrics Hub** di quick menu title screen. Tombol tersebut membuka `NebulaHubScreen` yang menampilkan layar hub modul ini.
