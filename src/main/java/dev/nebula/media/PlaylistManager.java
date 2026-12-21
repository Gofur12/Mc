package dev.nebula.media;

import dev.nebula.LyricsNebula;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.loader.api.FabricLoader;

public final class PlaylistManager {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsNebula-PlaylistIO");
      var1.setDaemon(true);
      return var1;
   });
   private static final PlaylistManager INSTANCE = new PlaylistManager();
   private final Object lock = new Object();
   private final List<PlaylistManager.Playlist> store = new ArrayList<>();
   private volatile List<PlaylistManager.Playlist> snapshot = Collections.emptyList();
   private volatile String selectedPlaylistId = "";
   private volatile String activePlaylistId = "";
   private volatile String statusNotice = "";
   private volatile boolean loaded = false;

   private PlaylistManager() {
      try {
         if (IO_EXEC != null && !IO_EXEC.isShutdown()) {
            IO_EXEC.submit(this::loadFromDisk);
         } else {
            this.loadFromDisk();
         }
      } catch (Throwable var4) {
         Throwable var1 = var4;

         try {
            LyricsNebula.LOG.warn("[LyricsNebula] Gagal menjadwalkan load playlist awal, fallback sinkron", var1);
         } catch (Throwable var3) {
         }

         this.loadFromDisk();
      }
   }

   public static PlaylistManager get() {
      return INSTANCE;
   }

   private static Path filePath() {
      Path var0 = null;

      try {
         FabricLoader var1 = FabricLoader.getInstance();
         if (var1 != null && var1.getConfigDir() != null) {
            var0 = var1.getConfigDir().resolve("lyricsnebula");
         }
      } catch (Throwable var3) {
      }

      if (var0 == null) {
         var0 = Paths.get("config", "lyricsnebula");
      }

      try {
         if (!Files.exists(var0)) {
            Files.createDirectories(var0);
         }
      } catch (Throwable var2) {
      }

      return var0.resolve("playlists.json");
   }

   private void rebuildSnapshotLocked() {
      ArrayList var1 = new ArrayList(this.store.size());

      for (PlaylistManager.Playlist var3 : this.store) {
         if (var3 != null) {
            var1.add(var3.immutableCopy());
         }
      }

      this.snapshot = Collections.unmodifiableList(var1);
      if (this.selectedPlaylistId == null) {
         this.selectedPlaylistId = "";
      }

      if (this.selectedPlaylistId.isEmpty() && !this.store.isEmpty()) {
         this.selectedPlaylistId = this.store.get(0).id;
      } else if (!this.selectedPlaylistId.isEmpty()) {
         boolean var5 = false;

         for (PlaylistManager.Playlist var4 : this.store) {
            if (var4 != null && this.selectedPlaylistId.equals(var4.id)) {
               var5 = true;
               break;
            }
         }

         if (!var5) {
            this.selectedPlaylistId = this.store.isEmpty() ? "" : this.store.get(0).id;
         }
      }
   }

   private void loadFromDisk() {
      synchronized (this.lock) {
         if (!this.loaded) {
            this.loaded = true;

            try {
               Path var5 = filePath();
               String var4;
               PlaylistManager.PlaylistStore var14;
               if (var5 != null
                  && Files.exists(var5)
                  && Files.isRegularFile(var5)
                  && (var4 = Files.readString(var5, StandardCharsets.UTF_8)) != null
                  && !var4.isBlank()
                  && GSON != null
                  && (var14 = (PlaylistManager.PlaylistStore)GSON.fromJson(var4, PlaylistManager.PlaylistStore.class)) != null
                  && var14.playlists != null) {
                  this.store.clear();

                  for (PlaylistManager.Playlist var7 : var14.playlists) {
                     if (var7 != null) {
                        if (var7.id == null || var7.id.isBlank()) {
                           var7.id = UUID.randomUUID().toString();
                        }

                        if (var7.name == null || var7.name.isBlank()) {
                           var7.name = "Playlist Nebula";
                        }

                        if (var7.tracks == null) {
                           var7.tracks = new ArrayList<>();
                        } else {
                           var7.tracks.removeIf(var0 -> var0 == null);

                           for (PlaylistManager.PlaylistTrack var9 : var7.tracks) {
                              var9.genre = TitleCleaner.normalizeGenreOrDefault(var9.genre);
                           }
                        }

                        var7.genre = TitleCleaner.normalizeGenreOrDefault(var7.genre);
                        this.store.add(var7);
                     }
                  }
               }
            } catch (Throwable var12) {
               Throwable var3 = var12;

               try {
                  LyricsNebula.LOG.warn("[LyricsNebula] Gagal memuat playlists.json", var3);
               } catch (Throwable var11) {
               }
            }

            this.rebuildSnapshotLocked();
         }
      }
   }

   private void scheduleSaveLocked() {
      String var1;
      try {
         if (GSON == null) {
            return;
         }

         PlaylistManager.PlaylistStore var2 = new PlaylistManager.PlaylistStore();
         var2.version = 1;
         var2.playlists = new ArrayList<>(this.store.size());

         for (PlaylistManager.Playlist var4 : this.store) {
            if (var4 != null) {
               var2.playlists.add(var4.deepCopy());
            }
         }

         var1 = GSON.toJson(var2);
         if (var1 == null) {
            return;
         }
      } catch (Throwable var7) {
         Throwable var3 = var7;

         try {
            LyricsNebula.LOG.warn("[LyricsNebula] Gagal serialisasi playlists.json", var3);
         } catch (Throwable var5) {
         }

         return;
      }

      Runnable var9 = () -> {
         try {
            Path var12 = filePath();
            if (var12 == null) {
               return;
            }

            Path var2x = var12.getParent();
            if (var2x != null && !Files.exists(var2x)) {
               Files.createDirectories(var2x);
            }

            Path var3x = var12.resolveSibling("playlists.json.tmp");
            Files.writeString(var3x, var1, StandardCharsets.UTF_8);

            try {
               Files.move(var3x, var12, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Throwable var10) {
               try {
                  Files.move(var3x, var12, StandardCopyOption.REPLACE_EXISTING);
               } catch (Throwable var9x) {
                  Files.writeString(var12, var1, StandardCharsets.UTF_8);

                  try {
                     Files.deleteIfExists(var3x);
                  } catch (Throwable var8) {
                  }
               }
            }
         } catch (Throwable var11) {
            Throwable var1x = var11;

            try {
               LyricsNebula.LOG.warn("[LyricsNebula] Gagal menyimpan playlists.json", var1x);
            } catch (Throwable var7x) {
            }
         }
      };

      try {
         if (IO_EXEC != null && !IO_EXEC.isShutdown()) {
            IO_EXEC.submit(var9);
         } else {
            var9.run();
         }
      } catch (Throwable var6) {
         var9.run();
      }
   }

   public List<PlaylistManager.Playlist> playlists() {
      if (!this.loaded) {
         this.loadFromDisk();
      }

      return this.snapshot;
   }

   public String selectedPlaylistId() {
      if (!this.loaded) {
         this.loadFromDisk();
      }

      return this.selectedPlaylistId;
   }

   public String activePlaylistId() {
      return this.activePlaylistId;
   }

   public String statusNotice() {
      return this.statusNotice;
   }

   public void setStatusNotice(String var1) {
      this.statusNotice = var1 == null ? "" : var1;
   }

   public void selectPlaylist(String var1) {
      this.selectedPlaylistId = var1 == null ? "" : var1;
   }

   public PlaylistManager.Playlist selectedPlaylist() {
      List<PlaylistManager.Playlist> var1 = this.playlists();
      String var2 = this.selectedPlaylistId;
      if (var2 != null) {
         for (PlaylistManager.Playlist var4 : var1) {
            if (var4 != null && var2.equals(var4.id)) {
               return var4;
            }
         }
      }

      return var1.isEmpty() ? null : (PlaylistManager.Playlist)var1.get(0);
   }

   public PlaylistManager.Playlist createPlaylist(String var1) {
      synchronized (this.lock) {
         String var4 = var1 == null ? "" : var1.trim();
         if (var4.isEmpty()) {
            var4 = "Playlist " + (this.store.size() + 1);
         }

         PlaylistManager.Playlist var5 = new PlaylistManager.Playlist();
         var5.id = "pl_" + Long.toHexString(System.currentTimeMillis()) + "_" + (this.store.size() + 1);
         var5.name = var4;
         var5.createdAt = System.currentTimeMillis();
         var5.tracks = new ArrayList<>();
         this.store.add(var5);
         this.selectedPlaylistId = var5.id;
         this.statusNotice = "Playlist dibuat: " + var4;
         this.rebuildSnapshotLocked();
         this.scheduleSaveLocked();
         return var5.immutableCopy();
      }
   }

   public void deletePlaylist(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         synchronized (this.lock) {
            if (!this.loaded) {
               this.loadFromDisk();
            }

            String var4 = "";

            for (int var5 = 0; var5 < this.store.size(); var5++) {
               PlaylistManager.Playlist var6 = this.store.get(var5);
               if (var6 != null && var1.equals(var6.id)) {
                  var4 = var6.name != null ? var6.name : "";
                  this.store.remove(var5);
                  break;
               }
            }

            if (!var4.isEmpty()) {
               if (var1.equals(this.activePlaylistId)) {
                  this.activePlaylistId = "";
               }

               this.statusNotice = "Playlist dihapus: " + var4;
               this.rebuildSnapshotLocked();
               this.scheduleSaveLocked();
            }
         }
      }
   }

   public boolean addTrack(String var1, NativeAudioPlayer.NativeTrack var2) {
      if (var2 != null && var2.title != null && !var2.title.isBlank()) {
         synchronized (this.lock) {
            if (!this.loaded) {
               this.loadFromDisk();
            }

            Object var6 = null;
            if (var1 != null && !var1.isEmpty()) {
               for (PlaylistManager.Playlist var8 : this.store) {
                  if (var8 != null && var1.equals(var8.id)) {
                     var6 = var8;
                     break;
                  }
               }
            }

            if (var6 == null) {
               if (this.store.isEmpty()) {
                  PlaylistManager.Playlist var5 = new PlaylistManager.Playlist();
                  var5.id = "pl_fav";
                  var5.name = "Favorit Nebula";
                  var5.createdAt = System.currentTimeMillis();
                  var5.tracks = new ArrayList<>();
                  this.store.add(var5);
                  this.selectedPlaylistId = var5.id;
                  var6 = var5;
               } else {
                  var6 = this.store.get(0);
               }
            }

            if (((PlaylistManager.Playlist)var6).tracks == null) {
               ((PlaylistManager.Playlist)var6).tracks = new ArrayList<>();
            }

            PlaylistManager.PlaylistTrack var12 = PlaylistManager.PlaylistTrack.fromNativeTrack(var2);
            String var13 = var12.key();

            for (PlaylistManager.PlaylistTrack var9 : ((PlaylistManager.Playlist)var6).tracks) {
               if (var9 != null && var9.key().equals(var13)) {
                  this.statusNotice = "Sudah ada di " + ((PlaylistManager.Playlist)var6).name + ": " + var12.title;
                  return false;
               }
            }

            ((PlaylistManager.Playlist)var6).tracks.add(var12);
            this.selectedPlaylistId = ((PlaylistManager.Playlist)var6).id;
            this.statusNotice = "+ " + var12.title + " -> " + ((PlaylistManager.Playlist)var6).name;
            this.rebuildSnapshotLocked();
            this.scheduleSaveLocked();
            return true;
         }
      } else {
         this.statusNotice = "Tidak ada lagu aktif untuk ditambahkan";
         return false;
      }
   }

   public boolean addCurrentTrack(String var1) {
      NativeAudioPlayer.NativeTrack var2 = NativeAudioPlayer.get().activeTrack();
      if (var2 != null && NativeAudioPlayer.get().isActive()) {
         return this.addTrack(var1, var2);
      }

      Track var3 = MediaManager.get().track();
      if (var3 != null && !var3.isEmpty()) {
         String var4 = var3.sourceApp != null && !var3.sourceApp.isBlank() ? var3.sourceApp : "Spotify";
         if ("YouTube".equalsIgnoreCase(var4) || "Browser".equalsIgnoreCase(var4)) {
            var4 = "YT Music";
         }

         NativeAudioPlayer.NativeTrack var6 = new NativeAudioPlayer.NativeTrack(
            var3.key(), var4, var3.title, var3.artist, var3.album, var3.durationMs, "", null, "", "", "", "", false, var3.genre
         );
         return this.addTrack(var1, var6);
      } else {
         this.statusNotice = "Putar lagu dulu untuk ditambahkan ke Playlist";
         return false;
      }
   }

   public String setPlaylistGenre(String var1, String var2) {
      if (var1 != null && !var1.isEmpty()) {
         String var3 = TitleCleaner.normalizeGenreOrDefault(var2);
         synchronized (this.lock) {
            if (!this.loaded) {
               this.loadFromDisk();
            }

            for (PlaylistManager.Playlist var6 : this.store) {
               if (var6 != null && var1.equals(var6.id)) {
                  var6.genre = var3;
                  this.statusNotice = var6.name + " · Genre: " + var3;
                  this.rebuildSnapshotLocked();
                  this.scheduleSaveLocked();
                  return var3;
               }
            }

            return var3;
         }
      } else {
         return "General";
      }
   }

   public String cyclePlaylistGenre(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         synchronized (this.lock) {
            if (!this.loaded) {
               this.loadFromDisk();
            }

            for (PlaylistManager.Playlist var4 : this.store) {
               if (var4 != null && var1.equals(var4.id)) {
                  String var5 = TitleCleaner.nextGenre(var4.genre);
                  var4.genre = var5;
                  this.statusNotice = var4.name + " · Genre: " + var5;
                  this.rebuildSnapshotLocked();
                  this.scheduleSaveLocked();
                  return var5;
               }
            }

            return "General";
         }
      } else {
         return "General";
      }
   }

   public String setTrackGenre(String var1, int var2, String var3) {
      if (var1 != null && !var1.isEmpty() && var2 >= 0) {
         String var4 = TitleCleaner.normalizeGenreOrDefault(var3);
         synchronized (this.lock) {
            if (!this.loaded) {
               this.loadFromDisk();
            }

            for (PlaylistManager.Playlist var7 : this.store) {
               if (var7 != null && var1.equals(var7.id) && var7.tracks != null && var2 < var7.tracks.size()) {
                  PlaylistManager.PlaylistTrack var8 = var7.tracks.get(var2);
                  if (var8 != null) {
                     var8.genre = var4;
                     this.statusNotice = var8.title + " · Genre: " + var4;
                     this.rebuildSnapshotLocked();
                     this.scheduleSaveLocked();
                     return var4;
                  }
               }
            }

            return var4;
         }
      } else {
         return "General";
      }
   }

   public String cycleTrackGenre(String var1, int var2) {
      if (var1 != null && !var1.isEmpty() && var2 >= 0) {
         synchronized (this.lock) {
            if (!this.loaded) {
               this.loadFromDisk();
            }

            for (PlaylistManager.Playlist var5 : this.store) {
               if (var5 != null && var1.equals(var5.id) && var5.tracks != null && var2 < var5.tracks.size()) {
                  PlaylistManager.PlaylistTrack var6 = var5.tracks.get(var2);
                  if (var6 != null) {
                     String var7 = TitleCleaner.nextGenre(var6.genre);
                     var6.genre = var7;
                     this.statusNotice = var6.title + " · Genre: " + var7;
                     this.rebuildSnapshotLocked();
                     this.scheduleSaveLocked();
                     return var7;
                  }
               }
            }

            return "General";
         }
      } else {
         return "General";
      }
   }

   public void removeTrack(String var1, int var2) {
      if (var1 != null && !var1.isEmpty() && var2 >= 0) {
         synchronized (this.lock) {
            if (!this.loaded) {
               this.loadFromDisk();
            }

            for (PlaylistManager.Playlist var6 : this.store) {
               if (var6 != null && var1.equals(var6.id) && var6.tracks != null) {
                  if (var2 < var6.tracks.size()) {
                     PlaylistManager.PlaylistTrack var7 = var6.tracks.remove(var2);
                     String var8 = var7 != null && var7.title != null ? var7.title : "Track";
                     this.statusNotice = "Dihapus dari " + var6.name + ": " + var8;
                     this.rebuildSnapshotLocked();
                     this.scheduleSaveLocked();
                  }

                  return;
               }
            }
         }
      }
   }

   public void playPlaylist(String var1, int var2) {
      if (var1 != null && !var1.isEmpty()) {
         PlaylistManager.Playlist var3 = null;

         for (PlaylistManager.Playlist var5 : this.playlists()) {
            if (var5 != null && var1.equals(var5.id)) {
               var3 = var5;
               break;
            }
         }

         if (var3 != null && var3.tracks != null && !var3.tracks.isEmpty()) {
            ArrayList var7 = new ArrayList(var3.tracks.size());

            for (PlaylistManager.PlaylistTrack var6 : var3.tracks) {
               if (var6 != null) {
                  var7.add(var6.toNativeTrack());
               }
            }

            if (var7.isEmpty()) {
               this.statusNotice = "Playlist masih kosong";
            } else {
               this.activePlaylistId = var3.id;
               this.selectedPlaylistId = var3.id;
               int var9 = Math.max(0, Math.min(var7.size() - 1, var2));
               this.statusNotice = "Memutar playlist: " + var3.name;
               NativeAudioPlayer.get().playPlaylist(var3.id, var7, var9);
            }
         } else {
            this.statusNotice = "Playlist masih kosong";
         }
      } else {
         this.statusNotice = "Pilih playlist terlebih dahulu";
      }
   }

   public static final class Playlist {
      public String id = "";
      public String name = "";
      public String genre = "General";
      public long createdAt = 0L;
      public List<PlaylistManager.PlaylistTrack> tracks = new ArrayList<>();

      PlaylistManager.Playlist deepCopy() {
         PlaylistManager.Playlist var1 = new PlaylistManager.Playlist();
         var1.id = this.id == null ? "" : this.id;
         var1.name = this.name == null ? "Playlist Nebula" : this.name;
         var1.genre = TitleCleaner.normalizeGenreOrDefault(this.genre);
         var1.createdAt = this.createdAt;
         int var2 = this.tracks == null ? 0 : this.tracks.size();
         var1.tracks = new ArrayList<>(var2);
         if (this.tracks != null) {
            for (PlaylistManager.PlaylistTrack var4 : this.tracks) {
               if (var4 != null) {
                  var1.tracks.add(var4.copy());
               }
            }
         }

         return var1;
      }

      PlaylistManager.Playlist immutableCopy() {
         PlaylistManager.Playlist var1 = this.deepCopy();
         var1.tracks = Collections.unmodifiableList(var1.tracks);
         return var1;
      }
   }

   public static final class PlaylistStore {
      public int version = 1;
      public List<PlaylistManager.Playlist> playlists = new ArrayList<>();
   }

   public static final class PlaylistTrack {
      public String id = "";
      public String title = "";
      public String artist = "";
      public String album = "";
      public String platform = "Spotify";
      public long durationMs = 0L;
      public String streamUrl = "";
      public String localPath = "";
      public String coverUrl = "";
      public String externalUrl = "";
      public String spotifyUri = "";
      public String ytVideoId = "";
      public String genre = "General";
      public boolean preview = false;

      public String key() {
         return ((this.platform == null ? "" : this.platform) + "|" + (this.artist == null ? "" : this.artist) + "|" + (this.title == null ? "" : this.title))
            .toLowerCase(Locale.ROOT);
      }

      PlaylistManager.PlaylistTrack copy() {
         PlaylistManager.PlaylistTrack var1 = new PlaylistManager.PlaylistTrack();
         var1.id = this.id == null ? "" : this.id;
         var1.title = this.title == null ? "" : this.title;
         var1.artist = this.artist == null ? "" : this.artist;
         var1.album = this.album == null ? "" : this.album;
         var1.platform = this.platform == null ? "Spotify" : this.platform;
         var1.durationMs = this.durationMs;
         var1.streamUrl = this.streamUrl == null ? "" : this.streamUrl;
         var1.localPath = this.localPath == null ? "" : this.localPath;
         var1.coverUrl = this.coverUrl == null ? "" : this.coverUrl;
         var1.externalUrl = this.externalUrl == null ? "" : this.externalUrl;
         var1.spotifyUri = this.spotifyUri == null ? "" : this.spotifyUri;
         var1.ytVideoId = this.ytVideoId == null ? "" : this.ytVideoId;
         var1.genre = TitleCleaner.normalizeGenreOrDefault(this.genre);
         var1.preview = this.preview;
         return var1;
      }

      public static PlaylistManager.PlaylistTrack fromNativeTrack(NativeAudioPlayer.NativeTrack var0) {
         PlaylistManager.PlaylistTrack var1 = new PlaylistManager.PlaylistTrack();
         if (var0 == null) {
            var1.id = UUID.randomUUID().toString();
            return var1;
         } else {
            var1.id = var0.id != null && !var0.id.isEmpty() ? var0.id : UUID.randomUUID().toString();
            var1.title = var0.title == null ? "" : var0.title;
            var1.artist = var0.artist == null ? "" : var0.artist;
            var1.album = var0.album == null ? "" : var0.album;
            var1.platform = var0.platform != null && !var0.platform.isBlank() ? var0.platform : "Spotify";
            var1.durationMs = var0.durationMs;
            var1.streamUrl = var0.streamUrl == null ? "" : var0.streamUrl;
            var1.localPath = var0.localPath != null ? var0.localPath.toString() : "";
            var1.coverUrl = var0.coverUrl == null ? "" : var0.coverUrl;
            var1.externalUrl = var0.externalUrl == null ? "" : var0.externalUrl;
            var1.spotifyUri = var0.spotifyUri == null ? "" : var0.spotifyUri;
            var1.ytVideoId = var0.ytVideoId == null ? "" : var0.ytVideoId;
            var1.genre = var0.genre != null && !var0.genre.isBlank()
               ? TitleCleaner.normalizeGenreOrDefault(var0.genre)
               : TitleCleaner.inferGenre(var1.title, var1.artist, var1.album);
            var1.preview = var0.preview;
            return var1;
         }
      }

      public NativeAudioPlayer.NativeTrack toNativeTrack() {
         Path var1 = null;
         if (this.localPath != null && !this.localPath.isBlank()) {
            try {
               var1 = Paths.get(this.localPath);
            } catch (Throwable var3) {
            }
         }

         return new NativeAudioPlayer.NativeTrack(
            this.id == null ? "" : this.id,
            this.platform != null && !this.platform.isBlank() ? this.platform : "Spotify",
            this.title == null ? "" : this.title,
            this.artist == null ? "" : this.artist,
            this.album == null ? "" : this.album,
            this.durationMs,
            this.streamUrl == null ? "" : this.streamUrl,
            var1,
            this.coverUrl == null ? "" : this.coverUrl,
            this.externalUrl == null ? "" : this.externalUrl,
            this.spotifyUri == null ? "" : this.spotifyUri,
            this.ytVideoId == null ? "" : this.ytVideoId,
            this.preview,
            TitleCleaner.normalizeGenreOrDefault(this.genre)
         );
      }
   }
}
