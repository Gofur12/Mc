package dev.nebulamusicmusic.media;

import java.util.Locale;

public final class Track {
   public final String title;
   public final String artist;
   public final String album;
   public final long durationMs;
   public final long positionMs;
   public final long sampledAtNanos;
   public final boolean playing;
   public final String sourceApp;
   public final long rawPositionMs;
   public final long updatedFt;
   public final String genre;

   public Track(String var1, String var2, String var3, long var4, long var6, boolean var8, String var9) {
      this(var1, var2, var3, var4, var6, var8, var9, -1L);
   }

   public Track(String var1, String var2, String var3, long var4, long var6, boolean var8, String var9, long var10) {
      this(var1, var2, var3, var4, var6, var8, var9, var10, -1L, System.nanoTime());
   }

   public Track(String var1, String var2, String var3, long var4, long var6, boolean var8, String var9, long var10, long var12, long var14) {
      this(var1, var2, var3, var4, var6, var8, var9, var10, var12, var14, null);
   }

   public Track(String var1, String var2, String var3, long var4, long var6, boolean var8, String var9, long var10, long var12, long var14, String var16) {
      this.title = var1 == null ? "" : var1.trim();
      this.artist = var2 == null ? "" : var2.trim();
      this.album = var3 == null ? "" : var3.trim();
      this.durationMs = Math.max(0L, var4);
      this.positionMs = Math.max(0L, var6);
      this.sampledAtNanos = var14;
      this.playing = var8;
      this.sourceApp = var9 == null ? "" : var9;
      this.rawPositionMs = var10;
      this.updatedFt = var12;
      this.genre = var16 != null && !var16.isBlank()
         ? TitleCleaner.normalizeGenreOrDefault(var16)
         : TitleCleaner.inferGenre(this.title, this.artist, this.album);
   }

   public Track keepClock(Track var1) {
      String var2 = var1.genre != null && !"General".equals(var1.genre) ? var1.genre : this.genre;
      return new Track(
         var1.title,
         var1.artist,
         var1.album,
         var1.durationMs,
         this.positionMs,
         var1.playing,
         var1.sourceApp,
         var1.rawPositionMs,
         var1.updatedFt,
         this.sampledAtNanos,
         var2
      );
   }

   public static Track at(Track var0, long var1) {
      return new Track(
         var0.title,
         var0.artist,
         var0.album,
         var0.durationMs,
         var1,
         var0.playing,
         var0.sourceApp,
         var0.rawPositionMs,
         var0.updatedFt,
         System.nanoTime(),
         var0.genre
      );
   }

   public String key() {
      return (this.artist + "\u0000" + this.title).toLowerCase(Locale.ROOT);
   }

   public long positionNow() {
      long var1 = this.positionMs;
      if (this.playing) {
         var1 += (System.nanoTime() - this.sampledAtNanos) / 1000000L;
      }

      if (this.durationMs > 0L) {
         var1 = Math.min(var1, this.durationMs);
      }

      return var1;
   }

   public boolean isEmpty() {
      return this.title.isEmpty();
   }
}
