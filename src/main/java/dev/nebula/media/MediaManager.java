package dev.nebula.media;

import dev.nebula.LyricsNebula;
import dev.nebula.config.ConfigManager;
import dev.nebula.config.NebulaConfig;
import dev.nebula.lyrics.Lyrics;
import dev.nebula.lyrics.LyricsFetcher;
import com.google.gson.Gson;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MediaManager {
   private static final MediaManager INSTANCE = new MediaManager();
   private final SmtcBackend smtc = new SmtcBackend();
   private final ConcurrentLinkedQueue<Runnable> commands = new ConcurrentLinkedQueue<>();
   private final ConcurrentLinkedQueue<MediaManager.Event> events = new ConcurrentLinkedQueue<>();
   private final ExecutorService lyricsPool = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsNebula-Lyrics");
      var1.setDaemon(true);
      return var1;
   });
   private final ExecutorService rematchPool = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsNebula-LyricsRematch");
      var1.setDaemon(true);
      return var1;
   });
   private volatile Track track;
   private volatile Lyrics lyrics;
   private volatile MediaManager.LyricsState lyricsState = MediaManager.LyricsState.NONE;
   private volatile String statusKey = "lyricsnebula.status.searching";
   private volatile boolean running;
   private volatile long songSeq;
   private volatile long actualMatchedSeq = -1L;
   private volatile long actualMatchedDurationMs = -1L;
   private volatile long actualMatchedGen = -1L;
   private Thread thread;
   private String lastKey = "";
   private boolean lastPlaying;
   private long missingSince = -1L;
   private long pausedUpdatedFt = -2L;
   private long lastOffset = Long.MIN_VALUE;
   private long lastPollNs = -1L;
   private int stable;
   private volatile byte[] cover;
   private volatile long coverSeq = -1L;
   private volatile int repeat;
   private volatile long repeatHold;
   private int lastReportedRepeat = -1;
   private volatile boolean pollSoon;
   private volatile boolean forceSync;
   private volatile boolean playbackStarted;
   private volatile long lastReportedPos = -1L;
   private volatile long externalZeroSinceMs = -1L;
   private volatile long lastSyncedPositionMs = 0L;
   private volatile long lastSyncTimestampMs = 0L;
   private volatile boolean isAudioPlaying = false;
   private long lastApiAt;
   private final long[] apiOffs = new long[5];
   private int apiN;
   private volatile String manualGenreKey = "";
   private volatile String manualGenreValue = "";
   private static final Gson GSON = new Gson();

   public static MediaManager get() {
      return INSTANCE;
   }

   private MediaManager() {
   }

   public void start() {
      if (!this.running) {
         this.running = true;
         this.thread = new Thread(this::loop, "LyricsNebula-Media");
         this.thread.setDaemon(true);
         this.thread.start();
      }
   }

   public void stop() {
      this.running = false;
      if (this.thread != null) {
         this.thread.interrupt();
      }

      this.lyricsPool.shutdownNow();
      this.rematchPool.shutdownNow();
   }

   public Track track() {
      return this.track;
   }

   public Lyrics lyrics() {
      return this.lyrics;
   }

   public MediaManager.LyricsState lyricsState() {
      return this.lyricsState;
   }

   public String statusKey() {
      return this.statusKey;
   }

   public long songSeq() {
      return this.songSeq;
   }

   public byte[] cover() {
      return this.cover;
   }

   public long coverSeq() {
      return this.coverSeq;
   }

   public boolean isPlaying() {
      Track var1 = this.track;
      return var1 != null && var1.playing;
   }

   public boolean hasPlaybackStarted() {
      return this.playbackStarted;
   }

   public boolean isPlaybackReady() {
      Track var1 = this.track;
      if (var1 == null) {
         return false;
      }

      NativeAudioPlayer var2 = NativeAudioPlayer.get();
      return var2.isActive() ? var2.isAudioStarted() && !var2.isBuffering() && var1.playing && this.playbackStarted : var1.playing && this.playbackStarted;
   }

   public boolean isBuffering() {
      NativeAudioPlayer var1 = NativeAudioPlayer.get();
      if (var1.isActive()) {
         return var1.isResolvingAudio() || var1.isBuffering() || var1.isPlaying() && !var1.isAudioStarted();
      } else if (!SpotifyWeb.busy() && !NativeMusicHub.loading() && !NativeMusicHub.isResolvingPlayback()) {
         Track var2 = this.track;
         return var2 != null && var2.playing && !this.playbackStarted;
      } else {
         return true;
      }
   }

   public String connectingSource() {
      NativeAudioPlayer var1 = NativeAudioPlayer.get();
      if (var1.isActive() && var1.activeTrack() != null) {
         String var4 = var1.activeTrack().platform;
         return var4 != null && !var4.isEmpty() ? var4 : "Spotify";
      }

      Track var2 = this.track;
      if (var2 != null && var2.sourceApp != null && !var2.sourceApp.isEmpty()) {
         return "Browser".equals(var2.sourceApp) ? "YouTube" : var2.sourceApp;
      }

      if (SpotifyWeb.busy()) {
         return "Spotify";
      }

      NebulaConfig var3 = ConfigManager.get();
      return var3 != null && var3.source == NebulaConfig.Source.YOUTUBE ? "YT Music" : "Spotify";
   }

   private void updateSyncAnchor(long var1, boolean var3) {
      this.lastSyncedPositionMs = Math.max(0L, var1);
      this.isAudioPlaying = var3;
      this.lastSyncTimestampMs = var3 ? System.currentTimeMillis() : 0L;
   }

   private long interpolatedPositionMs(Track var1) {
      long var5 = this.lastSyncedPositionMs;
      NativeAudioPlayer var7 = NativeAudioPlayer.get();
      boolean var4 = this.isAudioPlaying && var1 != null && var1.playing && this.lastSyncTimestampMs > 0L;
      if (var7.isActive() && (var7.isBuffering() || !var7.isPlaying() || !var7.isAudioStarted())) {
         var4 = false;
      }

      long var2;
      if (var4 && (var2 = System.currentTimeMillis() - this.lastSyncTimestampMs) > 0L) {
         var5 += var2;
      }

      if (var1 != null && var1.durationMs > 0L) {
         var5 = Math.min(var5, var1.durationMs);
      }

      return Math.max(0L, var5);
   }

   public long positionRaw() {
      Track var1 = this.track;
      if (var1 == null) {
         return -1L;
      } else {
         NativeAudioPlayer var2 = NativeAudioPlayer.get();
         if (var2.isActive()) {
            return !var2.isAudioStarted() ? 0L : var2.currentPositionMs();
         } else {
            return !this.playbackStarted ? 0L : this.interpolatedPositionMs(var1);
         }
      }
   }

   public long position() {
      Track var1 = this.track;
      if (var1 == null) {
         return -1L;
      }

      NativeAudioPlayer var2 = NativeAudioPlayer.get();
      long var3;
      if (var2.isActive()) {
         if (!var2.isAudioStarted()) {
            return 0L;
         }

         var3 = var2.lyricPositionMs();
      } else {
         if (!this.playbackStarted) {
            return 0L;
         }

         var3 = this.interpolatedPositionMs(var1);
      }

      NebulaConfig var5 = ConfigManager.get();
      Integer var6 = var5.songOffsets == null ? null : var5.songOffsets.get(var1.key());
      return Math.max(0L, var3 + var5.syncOffsetMs + var5.lyricOffsetMs + (var6 == null ? 0 : var6));
   }

   public int songLyricOffsetMs() {
      Track var1 = this.track;
      NebulaConfig var2 = ConfigManager.get();
      return var1 != null && var2 != null && var2.songOffsets != null ? var2.songOffsets.getOrDefault(var1.key(), 0) : 0;
   }

   public int adjustSongLyricOffsetMs(int var1) {
      Track var2 = this.track;
      NebulaConfig var3 = ConfigManager.get();
      if (var2 != null && var3 != null) {
         if (var3.songOffsets == null) {
            var3.songOffsets = new HashMap<>();
         }

         int var4 = Math.max(-15000, Math.min(15000, var3.songOffsets.getOrDefault(var2.key(), 0) + var1));
         if (var4 == 0) {
            var3.songOffsets.remove(var2.key());
         } else {
            var3.songOffsets.put(var2.key(), var4);
         }

         ConfigManager.save();
         return var4;
      } else {
         return 0;
      }
   }

   public void resetSongLyricOffsetMs() {
      Track var1 = this.track;
      NebulaConfig var2 = ConfigManager.get();
      if (var1 != null && var2 != null && var2.songOffsets != null) {
         if (var2.songOffsets.remove(var1.key()) != null) {
            ConfigManager.save();
         }
      }
   }

   public MediaManager.Event pollEvent() {
      return this.events.poll();
   }

   public void playPause() {
      this.commands.add(() -> {
         this.backend().playPause();
         this.pollSoon = true;
      });
   }

   public void next() {
      this.commands.add(() -> {
         this.backend().next();
         this.pollSoon = true;
      });
   }

   public void previous() {
      this.commands.add(() -> {
         this.backend().previous();
         this.pollSoon = true;
      });
   }

   public int repeat() {
      return this.repeat;
   }

   public void cycleRepeat() {
      int var1;
      this.repeat = var1 = this.repeat == 0 ? 2 : (this.repeat == 2 ? 1 : 0);
      this.repeatHold = System.currentTimeMillis() + 4000L;
      this.commands.add(() -> {
         this.backend().setRepeat(var1);
         Track var2 = this.track;
         if (var2 != null && "Spotify".equals(var2.sourceApp)) {
            this.lyricsPool.submit(() -> SpotifyWeb.setRepeat(var1));
         }

         this.pollSoon = true;
      });
   }

   public void seek(long var1) {
      this.commands
         .add(
            () -> {
               this.backend().seek(var1);
               Track var4 = this.track;
               if (var4 != null) {
                  this.track = new Track(
                     var4.title,
                     var4.artist,
                     var4.album,
                     var4.durationMs,
                     var1,
                     var4.playing,
                     var4.sourceApp,
                     var1,
                     var4.updatedFt,
                     System.nanoTime(),
                     var4.genre
                  );
               }

               boolean var3;
               this.playbackStarted = (var3 = NativeAudioPlayer.get().isActive()) ? false : var1 > 0L;
               this.lastReportedPos = var1;
               this.externalZeroSinceMs = -1L;
               this.updateSyncAnchor(this.playbackStarted ? var1 : 0L, !var3 && this.playbackStarted && var4 != null && var4.playing);
               this.pollSoon = true;
            }
         );
   }

   public void reconnect() {
      this.commands.add(() -> {
         this.smtc.close();
         this.lastKey = "";
         this.track = null;
         this.lyrics = null;
         this.lyricsState = MediaManager.LyricsState.NONE;
         this.actualMatchedSeq = -1L;
         this.actualMatchedDurationMs = -1L;
         this.actualMatchedGen = -1L;
         this.playbackStarted = false;
         this.lastReportedPos = -1L;
         this.externalZeroSinceMs = -1L;
         this.updateSyncAnchor(0L, false);
      });
   }

   public void refetch() {
      Track var1 = this.track;
      if (var1 != null) {
         try {
            Files.deleteIfExists(cacheFile(var1));
         } catch (Exception var3) {
         }

         this.fetchLyrics(var1, this.songSeq);
      }
   }

   public void resync() {
      this.forceSync = true;
      this.pollSoon = true;
   }

   public String setTrackGenre(String var1) {
      String var2 = TitleCleaner.normalizeGenreOrDefault(var1);
      Track var3 = this.track;
      if (var3 != null && !var3.isEmpty()) {
         this.manualGenreKey = var3.key();
         this.manualGenreValue = var2;
         this.track = new Track(
            var3.title,
            var3.artist,
            var3.album,
            var3.durationMs,
            var3.positionMs,
            var3.playing,
            var3.sourceApp,
            var3.rawPositionMs,
            var3.updatedFt,
            var3.sampledAtNanos,
            var2
         );
      }

      return var2;
   }

   private MediaBackend backend() {
      return this.smtc;
   }

   private void loop() {
      while (this.running) {
         long var3 = System.currentTimeMillis();

         try {
            Runnable var5;
            while ((var5 = this.commands.poll()) != null) {
               try {
                  var5.run();
               } catch (Throwable var10) {
                  LyricsNebula.LOG.debug("media command failed", new Object[]{var10});
               }
            }

            if (!ConfigManager.get().enabled) {
               try {
                  Thread.sleep(500L);
                  continue;
               } catch (InterruptedException var9) {
                  if (this.running) {
                     continue;
                  }

                  return;
               }
            }

            this.tick();
         } catch (Throwable var11) {
            LyricsNebula.LOG.debug("media poll failed", new Object[]{var11});
         }

         long var12 = 50L;
         if (this.pollSoon) {
            this.pollSoon = false;
            var12 = 25L;
         }

         long var1;
         if ((var1 = var12 - (System.currentTimeMillis() - var3)) > 0L) {
            try {
               Thread.sleep(var1);
            } catch (InterruptedException var8) {
               if (!this.running) {
                  return;
               }
            }
         }
      }

      this.cover = null;
      this.lyrics = null;
      this.smtc.close();
   }

   private void tick() throws Exception {
      NebulaConfig var1 = ConfigManager.get();
      Track var2 = null;
      if (var1.enabled) {
         MediaBackend var3 = this.backend();
         var2 = var3.poll(var1.source);
         int var4 = var3.repeatMode();
         if (var4 >= 0 && var4 <= 2 && var4 != this.lastReportedRepeat) {
            if (System.currentTimeMillis() > this.repeatHold || this.lastReportedRepeat < 0) {
               this.repeat = var4;
            }

            this.lastReportedRepeat = var4;
         }

         if (this.repeat < 0) {
            this.repeat = 0;
         }

         this.statusKey = var3.statusKey();
      }

      if (var2 != null && !var2.isEmpty()) {
         this.missingSince = -1L;
         String var22 = var2.key();
         if (!var22.isEmpty() && var22.equals(this.manualGenreKey) && this.manualGenreValue != null && !this.manualGenreValue.isEmpty()) {
            var2 = new Track(
               var2.title,
               var2.artist,
               var2.album,
               var2.durationMs,
               var2.positionMs,
               var2.playing,
               var2.sourceApp,
               var2.rawPositionMs,
               var2.updatedFt,
               var2.sampledAtNanos,
               this.manualGenreValue
            );
         }

         if (!var22.equals(this.lastKey)) {
            this.lastKey = var22;
            this.manualGenreKey = "";
            this.manualGenreValue = "";
            this.lastPlaying = var2.playing;
            this.pausedUpdatedFt = var2.playing ? -2L : var2.updatedFt;
            this.stable = 0;
            this.lastOffset = Long.MIN_VALUE;
            this.apiN = 0;
            long var23 = var2.rawPositionMs >= 0L ? var2.rawPositionMs : var2.positionMs;
            NativeAudioPlayer var6 = NativeAudioPlayer.get();
            boolean var7 = var6.isActive();
            this.playbackStarted = var7 ? var6.isAudioStarted() : var23 > 0L;
            this.lastReportedPos = var23;
            long var8 = this.externalZeroSinceMs = !this.playbackStarted && var2.playing && !var7 ? System.currentTimeMillis() : -1L;
            if (!this.playbackStarted && !var7) {
               var2 = Track.at(var2, 0L);
            }

            this.track = var2;
            boolean var10 = var7 ? var6.isBuffering() || !var6.isAudioStarted() : !this.playbackStarted;
            this.updateSyncAnchor(this.playbackStarted ? var2.positionMs : 0L, var2.playing && this.playbackStarted && !var10);
            long var11 = ++this.songSeq;
            this.actualMatchedSeq = -1L;
            this.actualMatchedDurationMs = -1L;
            this.actualMatchedGen = -1L;
            this.lyrics = null;
            this.events.add(new MediaManager.Event(MediaManager.EventType.SONG, var2, System.nanoTime()));
            this.cover = null;
            this.coverSeq = -1L;
            this.commands.add(() -> {
               byte[] var3x = null;

               try {
                  var3x = this.backend().cover();
               } catch (Throwable var5) {
               }

               if (var11 == this.songSeq && var3x != null && var3x.length >= 64) {
                  this.cover = var3x;
                  this.coverSeq = var11;
               }
            });
            this.fetchLyrics(var2, var11);
         } else {
            Track var26 = this.track;
            NativeAudioPlayer var27 = NativeAudioPlayer.get();
            boolean var28 = var27.isActive();
            boolean var9 = var2.updatedFt > 0L && var2.updatedFt != this.pausedUpdatedFt;
            long var29 = System.nanoTime();
            if (!var28) {
               if (var26 != null && var2.playing) {
                  if (var26.playing) {
                     long var15 = var26.positionNow();
                     long var13 = var2.positionMs - var15;
                     long var24 = this.lastPollNs > 0L ? (var29 - this.lastPollNs) / 1000000L : 250L;
                     this.stable = this.lastOffset != Long.MIN_VALUE && Math.abs(var13 - this.lastOffset) <= 60L + var24 / 5L ? this.stable + 1 : 0;
                     this.lastOffset = var13;
                     long var17 = Math.abs(var13);
                     boolean var19 = var26.rawPositionMs >= 0L
                        && var2.rawPositionMs >= 0L
                        && Math.abs(var2.rawPositionMs - var26.rawPositionMs) > 400L
                        && var2.updatedFt != var26.updatedFt;
                     boolean var20 = var1.source == NebulaConfig.Source.SPOTIFY && SpotifyWeb.positionFor(var2) >= 0L;
                     boolean var12 = var19 && this.stable >= 1 || var9 && this.stable >= 2 && !var20;
                     if (var12 && var17 > (this.forceSync ? 120 : 250)) {
                        LyricsNebula.LOG
                           .debug(
                              "[LyricsNebula sync] re-sync {} ms (ours {} -> windows {}), fresh={}, seek={}, stable={}",
                              new Object[]{var13, var15, var2.positionMs, var9, var19, this.stable}
                           );
                        var2 = Track.at(var2, var2.positionMs);
                        this.lastOffset = 0L;
                     } else {
                        var2 = var26.keepClock(var2);
                     }
                  } else {
                     this.stable = 0;
                     this.lastOffset = Long.MIN_VALUE;
                     if (!var9 && var2.rawPositionMs >= 0L) {
                        long var37 = Math.abs(var2.rawPositionMs - var26.positionMs) < 3000L ? var26.positionMs : var2.rawPositionMs;
                        var2 = Track.at(var2, var37);
                     }
                  }
               }

               if (var1.source == NebulaConfig.Source.SPOTIFY && var2.playing) {
                  SpotifyWeb.start();
                  long var38 = SpotifyWeb.sampleAt();
                  long var32 = SpotifyWeb.positionFor(var2);
                  if (var32 >= 0L && var38 != this.lastApiAt) {
                     this.lastApiAt = var38;
                     long var25 = var32 - var2.positionNow();
                     this.apiOffs[this.apiN++ % this.apiOffs.length] = var25;
                     int var40 = Math.min(this.apiN, this.apiOffs.length);
                     long[] var18 = Arrays.copyOf(this.apiOffs, var40);
                     Arrays.sort(var18);
                     long var41 = var18[var40 / 2];
                     boolean var30 = Math.abs(var25) > 1500L;
                     if (var30 || var40 >= 3 && Math.abs(var41) > 90L) {
                        LyricsNebula.LOG.debug("[LyricsNebula sync] spotify re-sync {} ms", new Object[]{var30 ? var25 : var41});
                        var2 = Track.at(var2, var2.positionNow() + (var30 ? var25 : var41));
                        this.apiN = 0;
                     }
                  }
               } else {
                  this.apiN = 0;
               }
            }

            this.lastPollNs = var29;
            boolean var31 = this.forceSync;
            this.forceSync = false;
            if (var28) {
               byte[] var34;
               if (this.cover == null && (var34 = var27.coverBytes()) != null && var34.length >= 64) {
                  this.cover = var34;
                  this.coverSeq = this.songSeq;
               }

               this.playbackStarted = var27.isAudioStarted();
               this.externalZeroSinceMs = -1L;
               long var14 = this.playbackStarted ? var27.currentPositionMs() : 0L;
               this.updateSyncAnchor(var14, false);
               var2 = Track.at(var2, var14);
            } else {
               long var33 = var2.rawPositionMs >= 0L ? var2.rawPositionMs : var2.positionMs;
               if (!this.playbackStarted) {
                  if (var33 <= 0L && (this.lastReportedPos < 0L || var33 <= this.lastReportedPos)) {
                     if (var2.playing) {
                        if (this.externalZeroSinceMs < 0L) {
                           this.externalZeroSinceMs = System.currentTimeMillis();
                        }

                        if (System.currentTimeMillis() - this.externalZeroSinceMs >= 1200L && !SpotifyWeb.busy() && !NativeMusicHub.loading()) {
                           this.playbackStarted = true;
                        }
                     } else {
                        this.externalZeroSinceMs = -1L;
                     }
                  } else {
                     this.playbackStarted = true;
                     this.externalZeroSinceMs = -1L;
                  }
               }

               this.lastReportedPos = var33;
               if (!this.playbackStarted) {
                  var2 = Track.at(var2, 0L);
               }
            }

            if (!var2.playing) {
               this.pausedUpdatedFt = var2.updatedFt;
            }

            this.track = var2;
            if (!var27.isActive()) {
               boolean var35 = !this.playbackStarted || SpotifyWeb.busy() || NativeMusicHub.loading();
               boolean var36 = var2.playing && this.playbackStarted && !var35;
               long var39 = this.playbackStarted ? var2.positionNow() : 0L;
               this.updateSyncAnchor(var39, var36);
            }

            if (var26 != null && var2.playing != this.lastPlaying) {
               this.events.add(new MediaManager.Event(var2.playing ? MediaManager.EventType.RESUME : MediaManager.EventType.PAUSE, var2, System.nanoTime()));
            }

            this.lastPlaying = var2.playing;
         }
      } else if (this.track != null) {
         if (this.missingSince < 0L) {
            this.missingSince = System.currentTimeMillis();
         }

         if (System.currentTimeMillis() - this.missingSince > 2500L) {
            this.events.add(new MediaManager.Event(MediaManager.EventType.STOP, this.track, System.nanoTime()));
            this.track = null;
            this.lastKey = "";
            this.cover = null;
            this.lyrics = null;
            this.playbackStarted = false;
            this.lastReportedPos = -1L;
            this.externalZeroSinceMs = -1L;
            this.updateSyncAnchor(0L, false);
         }
      }
   }

   private void fetchLyrics(Track var1, long var2) {
      this.lyricsState = MediaManager.LyricsState.SEARCHING;
      this.lyricsPool
         .submit(
            () -> {
               if (var2 == this.songSeq) {
                  NativeAudioPlayer var4 = NativeAudioPlayer.get();
                  Track var5 = var1;
                  String var6 = "";
                  if (var4.isActive() && var4.activeTrack() != null) {
                     NativeAudioPlayer.NativeTrack var9 = var4.activeTrack();
                     var6 = var9.id;
                     long var10 = var4.actualDurationMs();
                     long var7 = var10 > 0L ? var10 : (var9.durationMs > 0L ? var9.durationMs : var4.estimatedTotalMs());
                     if (var7 > 0L && var7 != var1.durationMs) {
                        var5 = new Track(
                           var1.title,
                           var1.artist,
                           var1.album,
                           var7,
                           var1.positionMs,
                           var1.playing,
                           var1.sourceApp,
                           var1.rawPositionMs,
                           var1.updatedFt,
                           var1.sampledAtNanos,
                           var1.genre
                        );
                     }
                  }

                  Lyrics var17 = LyricsFetcher.getPairedLyrics(var6, var5.artist, var5.title, var5.durationMs);
                  if (var17 != null && var17.synced) {
                     writeCache(var5, var17);
                     if (var2 == this.songSeq) {
                        this.lyrics = var17;
                        this.lyricsState = MediaManager.LyricsState.FOUND;
                     }
                  } else {
                     Lyrics var8 = readCache(var5);

                     for (int var18 = 1; var8 == null || !var8.synced; var18++) {
                        if (var2 != this.songSeq) {
                           return;
                        }

                        Lyrics var19 = LyricsFetcher.getPairedLyrics(var6, var5.artist, var5.title, var5.durationMs);
                        if (var19 != null && var19.synced) {
                           var8 = var19;
                           writeCache(var5, var19);
                           break;
                        }

                        Lyrics var11 = null;

                        try {
                           var11 = LyricsFetcher.fetchUnified(var6, var5.artist, var5.title, var5.album, var5.durationMs);
                        } catch (Throwable var16) {
                        }

                        if (var11 != null) {
                           if (var8 == null || var11.synced) {
                              var8 = var11;
                           }

                           writeCache(var5, var11);
                        }

                        if (var8 != null && var8.synced || var18 >= 5) {
                           break;
                        }

                        long var12 = System.currentTimeMillis() + 1500L * var18;

                        while (System.currentTimeMillis() < var12) {
                           if (var2 != this.songSeq) {
                              return;
                           }

                           try {
                              Thread.sleep(100L);
                           } catch (InterruptedException var15) {
                              return;
                           }
                        }
                     }

                     if (var2 == this.songSeq) {
                        if (var8 != null && !var8.synced) {
                           var8 = null;
                        }

                        boolean var20 = this.actualMatchedSeq == var2
                           && this.lyrics != null
                           && this.lyrics.synced
                           && (
                              var8 == null
                                 || this.actualMatchedDurationMs > 0L
                                    && this.lyrics.matchedDurationMs > 0L
                                    && Math.abs(this.lyrics.matchedDurationMs - this.actualMatchedDurationMs)
                                       <= Math.abs((var8.matchedDurationMs > 0L ? var8.matchedDurationMs : Long.MAX_VALUE) - this.actualMatchedDurationMs)
                           );
                        if (!var20) {
                           this.lyrics = var8;
                           this.lyricsState = var8 == null ? MediaManager.LyricsState.NOT_FOUND : MediaManager.LyricsState.FOUND;
                        }
                     }
                  }
               }
            }
         );
   }

   public void onActualDurationKnown(NativeAudioPlayer.NativeTrack var1, long var2, long var4) {
      if (var1 != null && var2 > 0L && var2 <= 900000L) {
         this.pollSoon = true;
         this.rematchPool
            .submit(
               () -> {
                  try {
                     Track var6 = this.track;
                     String var7 = (var1.title + "|" + var1.artist).toLowerCase(Locale.ROOT);

                     for (int var8 = 0; var8 < 20 && (var6 == null || !var6.key().equals(var7)); var8++) {
                        if (NativeAudioPlayer.get().currentGenerationId() != var4) {
                           return;
                        }

                        Thread.sleep(25L);
                        var6 = this.track;
                     }

                     if (NativeAudioPlayer.get().currentGenerationId() != var4 || var6 == null || !var6.key().equals(var7)) {
                        return;
                     }

                     long var20 = this.songSeq;
                     if (this.actualMatchedGen == var4 && this.actualMatchedSeq == var20 && this.actualMatchedDurationMs == var2) {
                        return;
                     }

                     this.actualMatchedGen = var4;
                     this.actualMatchedSeq = var20;
                     this.actualMatchedDurationMs = var2;
                     Lyrics var10 = this.lyrics;
                     if (var10 != null && var10.synced && var10.matchedDurationMs > 0L && Math.abs(var10.matchedDurationMs - var2) <= 450L) {
                        return;
                     }

                     Lyrics var11 = LyricsFetcher.fetchBestByActualDuration(var1.id, var1.artist, var1.title, var1.album, var2);
                     if (var11 == null || !var11.synced || var11.lines.isEmpty()) {
                        return;
                     }

                     if (NativeAudioPlayer.get().currentGenerationId() != var4 || var20 != this.songSeq) {
                        return;
                     }

                     Lyrics var12 = this.lyrics;
                     boolean var13 = var12 == null || !var12.synced;
                     if (!var13 && var11.matchedDurationMs > 0L) {
                        if (var12.matchedDurationMs <= 0L) {
                           var13 = true;
                        } else {
                           long var14 = Math.abs(var12.matchedDurationMs - var2);
                           long var16 = Math.abs(var11.matchedDurationMs - var2);
                           var13 = var16 + 250L < var14 || var16 <= var14 && var11.wordSynced && !var12.wordSynced;
                        }
                     }

                     if (var13) {
                        Track var21 = new Track(
                           var6.title,
                           var6.artist,
                           var6.album,
                           var2,
                           var6.positionMs,
                           var6.playing,
                           var6.sourceApp,
                           var6.rawPositionMs,
                           var6.updatedFt,
                           var6.sampledAtNanos,
                           var6.genre
                        );
                        this.lyrics = var11;
                        this.lyricsState = MediaManager.LyricsState.FOUND;
                        LyricsFetcher.registerPairedLyrics(var1.id, var1.artist, var1.title, var11, var2);
                        writeCache(var21, var11);
                     }
                  } catch (InterruptedException var18) {
                  } catch (Throwable var19) {
                     LyricsNebula.LOG.debug("actual-duration lyrics rematch failed", new Object[]{var19});
                  }
               }
            );
      }
   }

   private static Path cacheFile(Track var0) throws Exception {
      Path var1 = ConfigManager.dir().resolve("cache");
      Files.createDirectories(var1);
      byte[] var2 = MessageDigest.getInstance("SHA-1").digest((var0.key() + "|v8").getBytes(StandardCharsets.UTF_8));
      return var1.resolve(HexFormat.of().formatHex(var2, 0, 10) + ".json");
   }

   private static Lyrics readCache(Track var0) {
      try {
         Path var1 = cacheFile(var0);
         if (!Files.exists(var1)) {
            return null;
         }

         MediaManager.CacheEntry var2 = (MediaManager.CacheEntry)GSON.fromJson(Files.readString(var1, StandardCharsets.UTF_8), MediaManager.CacheEntry.class);
         if (var2 != null && !var2.texts.isEmpty()) {
            if (var0.durationMs > 0L && var2.duration > 0L && Math.abs(var0.durationMs - var2.duration) > 3000L) {
               return null;
            }

            if (var0.durationMs > 0L && var2.matchedDuration > 0L && Math.abs(var0.durationMs - var2.matchedDuration) > 3000L) {
               return null;
            }

            ArrayList var3 = new ArrayList();

            for (int var4 = 0; var4 < var2.texts.size(); var4++) {
               var3.add(new long[]{var2.starts.get(var4), var2.ends.get(var4)});
            }

            ArrayList var9 = null;
            if (var2.words != null && var2.words.size() == var2.texts.size()) {
               var9 = new ArrayList();

               for (int var5 = 0; var5 < var2.words.size(); var5++) {
                  ArrayList var6 = new ArrayList();

                  for (int var7 = 0; var7 < var2.words.get(var5).size(); var7++) {
                     var6.add(Lyrics.Word.of(var2.words.get(var5).get(var7), var2.wordStarts.get(var5).get(var7), var2.wordEnds.get(var5).get(var7)));
                  }

                  var9.add(var6);
               }
            }

            long var10 = var2.matchedDuration > 0L ? var2.matchedDuration : var2.duration;
            return new Lyrics(var3, var2.texts, var2.synced, var2.source, var2.duration, var9).withMatchedDurationMs(var10);
         } else {
            return null;
         }
      } catch (Exception var8) {
         return null;
      }
   }

   private static void writeCache(Track var0, Lyrics var1) {
      try {
         MediaManager.CacheEntry var2 = new MediaManager.CacheEntry();
         var2.synced = var1.synced;
         var2.source = var1.source;
         var2.duration = var0.durationMs;
         var2.matchedDuration = var1.matchedDurationMs > 0L ? var1.matchedDurationMs : var0.durationMs;
         if (var1.wordSynced) {
            var2.words = new ArrayList<>();
            var2.wordStarts = new ArrayList<>();
            var2.wordEnds = new ArrayList<>();
         }

         for (Lyrics.Line var4 : var1.lines) {
            var2.starts.add(var4.start);
            var2.ends.add(var4.end);
            var2.texts.add(var4.text);
            if (var1.wordSynced) {
               ArrayList var5 = new ArrayList();
               ArrayList var6 = new ArrayList();
               ArrayList var7 = new ArrayList();

               for (Lyrics.Word var9 : var4.words) {
                  var5.add(var9.text);
                  var6.add(var9.start);
                  var7.add(var9.end);
               }

               var2.words.add(var5);
               var2.wordStarts.add(var6);
               var2.wordEnds.add(var7);
            }
         }

         Files.writeString(cacheFile(var0), GSON.toJson(var2), StandardCharsets.UTF_8);
      } catch (Exception var10) {
      }
   }

   private static final class CacheEntry {
      boolean synced;
      String source;
      long duration;
      long matchedDuration;
      List<Long> starts = new ArrayList<>();
      List<Long> ends = new ArrayList<>();
      List<String> texts = new ArrayList<>();
      List<List<String>> words;
      List<List<Long>> wordStarts;
      List<List<Long>> wordEnds;
   }

   public record Event(MediaManager.EventType type, Track track, long atNanos) {
   }

   public enum EventType {
      SONG,
      PAUSE,
      RESUME,
      STOP;
   }

   public enum LyricsState {
      NONE,
      SEARCHING,
      FOUND,
      NOT_FOUND;
   }
}
