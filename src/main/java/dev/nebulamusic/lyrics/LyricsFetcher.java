package dev.nebulamusicmusic.lyrics;

import dev.nebulamusicmusic.media.TitleCleaner;
import dev.nebulamusicmusic.util.Http;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.lang.Character.UnicodeScript;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LyricsFetcher {
   private static final Pattern LRC = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d+))?\\]");
   private static final Pattern OFFSET_TAG = Pattern.compile("(?i)\\[offset\\s*:\\s*([+-]?\\d+)\\]");
   private static final long MAX_DURATION_DIFF_MS = 3000L;
   private static final ExecutorService POOL = Executors.newFixedThreadPool(6, var0 -> {
      Thread var1 = new Thread(var0, "Nebula-Search");
      var1.setDaemon(true);
      return var1;
   });
   private static final Pattern SPEED = Pattern.compile("(?i)\\b(sped\\s*up|speed\\s*up|slowed(\\s*(down|\\+|and|&)?\\s*reverb)?|nightcore|daycore)\\b");
   private static final Pattern REMIX = Pattern.compile("(?i)\\b(remix|rmx|bootleg|mashup|flip|vip mix)\\b");
   private static final ThreadLocal<Double> MAX_DIFF = ThreadLocal.withInitial(() -> 2.5);
   private static final String MXM = "https://apic-desktop.musixmatch.com/ws/1.1/";
   private static final Map<String, String> MXM_HEADERS = Map.of("authority", "apic-desktop.musixmatch.com", "cookie", "AWSELBCORS=0; AWSELB=0");
   private static volatile String mxmToken;
   private static volatile long mxmTokenAt;
   private static final Map<String, String> NE_HEADERS = Map.of(
      "Referer",
      "https://music.163.com/",
      "Cookie",
      "appver=1.5.0.75771; os=pc",
      "User-Agent",
      "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36"
   );
   private static final Pattern YRC_LINE = Pattern.compile("^\\[(\\d+),(\\d+)\\](.*)$");
   private static final Pattern YRC_WORD = Pattern.compile("\\((\\d+),(\\d+),\\d+\\)([^(]*)");
   private static final Pattern WORD_TAG = Pattern.compile("<(\\d{1,3}):(\\d{1,2})(?:[.:](\\d+))?>");
   private static final Map<String, LyricsFetcher.PairedEntry> PAIRED_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, LyricsFetcher.PairedEntry>(64, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, LyricsFetcher.PairedEntry> var1) {
            return this.size() > 64;
         }
      }
   );
   private static volatile long gdstudioBreakerUntilMs;

   private LyricsFetcher() {
   }

   public static void registerPairedLyrics(String var0, String var1, String var2, Lyrics var3, long var4) {
      if (var3 != null && var3.synced && var3.lines != null && !var3.lines.isEmpty()) {
         LyricsFetcher.PairedEntry var7 = new LyricsFetcher.PairedEntry(var3, Math.max(0L, var4), var0 == null ? "" : var0, System.currentTimeMillis());
         if (var0 != null && !var0.isBlank()) {
            PAIRED_CACHE.put("id:" + var0.trim(), var7);
         }

         String var6;
         if (!(var6 = norm(var2)).isEmpty()) {
            String var8 = norm(TitleCleaner.mainArtist(var1));
            PAIRED_CACHE.put("meta:" + var8 + "|" + var6, var7);
         }
      }
   }

   public static Lyrics getPairedLyrics(String var0, String var1, String var2, long var3) {
      long var6 = System.currentTimeMillis();
      LyricsFetcher.PairedEntry var8 = null;
      if (var0 != null && !var0.isBlank()) {
         var8 = PAIRED_CACHE.get("id:" + var0.trim());
      }

      String var5;
      if (var8 == null && !(var5 = norm(var2)).isEmpty()) {
         String var9 = norm(TitleCleaner.mainArtist(var1));
         var8 = PAIRED_CACHE.get("meta:" + var9 + "|" + var5);
      }

      if (var8 != null && var8.lyrics != null) {
         if (var6 - var8.savedAtMs > 1800000L) {
            return null;
         }

         long var11 = 3000L;
         return var3 > 0L && var8.durationMs > 0L && Math.abs(var3 - var8.durationMs) > var11 ? null : var8.lyrics;
      } else {
         return null;
      }
   }

   public static Lyrics fetchUnified(String var0, String var1, String var2, String var3, long var4) {
      if (var4 > 900000L) {
         return null;
      }

      Lyrics var9 = getPairedLyrics(var0, var1, var2, var4);
      if (var9 != null && var9.synced) {
         return var9;
      }

      if (var0 != null && var0.startsWith("ne-")) {
         try {
            long var10 = Long.parseLong(var0.substring(3).trim());
            Lyrics var12 = fetchNeteaseLyricsById(var10, var1, var2, var4);
            if (var12 != null && var12.synced) {
               registerPairedLyrics(var0, var1, var2, var12, var4);
               return var12;
            }
         } catch (Throwable var13) {
         }
      }

      String[] var7;
      Lyrics var8;
      if (((var8 = fetch(var1, var2, var3, var4, 2.5)) == null || !var8.synced)
         && var0 != null
         && var0.startsWith("yt-")
         && var4 > 0L
         && var4 <= 900000L
         && (var8 = fetch((var7 = TitleCleaner.splitYoutube(var2, var1))[0], TitleCleaner.clean(var7[1]), "", var4, 3.0)) != null
         && var8.synced) {
         registerPairedLyrics(var0, var1, var2, var8, var4);
      }

      return var8;
   }

   public static Lyrics fetchNeteaseLyricsById(long var0, String var2, String var3, long var4) {
      if (var0 <= 0L) {
         return null;
      }

      String[] var7 = new String[]{var2 == null ? "" : var2, var3 == null ? "" : var3};
      boolean var6 = Http.DEADLINE.get() == null;
      if (var6) {
         Http.DEADLINE.set(System.currentTimeMillis() + 5000L);
      }

      try {
         Http.Response var11 = Http.get("https://music.163.com/api/song/lyric/v1?id=" + var0 + "&cp=false&tv=0&lv=1&rv=0&kv=1&yv=0&ytv=0&yrv=0", NE_HEADERS);
         if (var11.code() == 200) {
            JsonObject var12 = JsonParser.parseString(var11.body()).getAsJsonObject();
            Lyrics var9;
            String var10;
            if (var12.has("yrc")
               && var12.get("yrc").isJsonObject()
               && !(var10 = str(var12.getAsJsonObject("yrc"), "lyric")).isBlank()
               && (var9 = parseYrc(var10, var4)) != null
               && var9.lines.size() >= 3
               && (var7[1].isBlank() || sameScript(var7, var9))) {
               return var9.withMatchedDurationMs(var4);
            }

            if (var12.has("lrc")
               && var12.get("lrc").isJsonObject()
               && !(var10 = str(var12.getAsJsonObject("lrc"), "lyric")).isBlank()
               && (var9 = parseCleanNeteaseLrc(var10, var4)) != null
               && var9.lines.size() >= 3
               && (var7[1].isBlank() || sameScript(var7, var9))) {
               return var9.withMatchedDurationMs(var4);
            }
         }

         if (System.currentTimeMillis() < gdstudioBreakerUntilMs) {
            return null;
         }

         Http.Response var24 = Http.get(
            "https://music-api.gdstudio.xyz/api.php?types=lyric&source=netease&id=" + var0,
            Map.of("User-Agent", "Nebula/1.0 (Minecraft mod; https://modrinth.com/mod/nebula)")
         );
         if (var24.code() == 429 || var24.code() >= 500) {
            gdstudioBreakerUntilMs = System.currentTimeMillis() + 300000L;
            return null;
         }

         if (var24.code() == 200 && var24.body() != null && var24.body().trim().startsWith("{")) {
            JsonObject var13 = JsonParser.parseString(var24.body()).getAsJsonObject();
            String var14 = str(var13, "lyric");
            if (var14.isBlank()) {
               return null;
            }

            Lyrics var15 = parseCleanNeteaseLrc(var14, var4);
            return var15 != null && var15.lines.size() >= 3 && (var7[1].isBlank() || sameScript(var7, var15)) ? var15.withMatchedDurationMs(var4) : null;
         } else {
            return null;
         }
      } catch (Throwable var20) {
         return null;
      } finally {
         if (var6) {
            Http.DEADLINE.remove();
         }
      }
   }

   private static Lyrics parseCleanNeteaseLrc(String var0, long var1) {
      if (var0 != null && !var0.isBlank()) {
         StringBuilder var3 = new StringBuilder();

         for (String var7 : var0.split("\\r?\\n")) {
            String var9 = var7.trim();
            String var8;
            if (!var9.isEmpty()
               && !var9.startsWith("{")
               && !(var8 = var9.replaceAll("^(\\[[^\\]]*\\])+", "")).matches(".*[\\u4e00-\\u9fff].*[:：].*")
               && !var8.matches(
                  "(?i)\\s*(lyrics|lyricist|lyrics by|composer|producer|arranger|written by|mixed by|mastered by|recorded by|backing vocals?|vocals?|music|guitar|bass|drums|piano|strings)\\s*[:：].*"
               )) {
               var3.append(var9).append('\n');
            }
         }

         return parseLrc(var3.toString(), var1);
      } else {
         return null;
      }
   }

   public static Lyrics fetch(String var0, String var1, String var2, long var3) {
      return fetch(var0, var1, var2, var3, 2.5);
   }

   public static Lyrics fetch(String var0, String var1, String var2, long var3, double var5) {
      long var9 = System.currentTimeMillis() + 15000L;
      List var11 = TitleCleaner.variants(var0, var1);
      ArrayList<Callable<Lyrics>> var12 = new ArrayList();
      ArrayList<Callable<Lyrics>> var13 = new ArrayList();
      String[] var14 = (String[])var11.get(0);
      String[] var15 = (String[])var11.get(var11.size() - 1);
      var12.add(() -> exact(var14, var3));
      var12.add(() -> search(var14, var3));
      var12.add(() -> bestOf(Http.get("https://lrclib.net/api/search?" + Http.query(Map.of("q", (var15[0] + " " + var15[1]).trim())), null), var3, var15));
      var12.add(() -> bestByTitle(Http.get("https://lrclib.net/api/search?" + Http.query(Map.of("track_name", var14[1])), null), var3, var14));
      var12.add(() -> netease(var14, var3));

      for (int var16 = 1; var16 < var11.size(); var16++) {
         String[] var17 = (String[])var11.get(var16);
         var13.add(() -> exact(var17, var3));
         var13.add(() -> search(var17, var3));
         if (var16 == 1) {
            var13.add(() -> bestByTitle(Http.get("https://lrclib.net/api/search?" + Http.query(Map.of("track_name", var17[1])), null), var3, var17));
            var13.add(() -> netease(var17, var3));
         }
      }

      String var8 = var1 == null ? "" : var1;
      if (SPEED.matcher(var8).find()) {
         String[] var29 = new String[]{TitleCleaner.mainArtist(var0), TitleCleaner.clean(SPEED.matcher(var8).replaceAll(" "))};
         ArrayList<Callable<Lyrics>> var30 = new ArrayList();
         var30.add(() -> exact(var14, var3));
         var30.add(() -> stretched(var29, var3));
         return firstSynced(var30, var9);
      }

      boolean var28 = REMIX.matcher(var8).find();
      Future var18 = POOL.submit(() -> {
         Http.DEADLINE.set(var9);
         MAX_DIFF.set(var28 ? 2.0 : var5);

         try {
            return neteaseWords(var14, var3);
         } catch (Exception var13x) {
            return null;
         } finally {
            Http.DEADLINE.remove();
            MAX_DIFF.remove();
         }
      });
      Future var19 = POOL.submit(() -> {
         Http.DEADLINE.set(var9);
         MAX_DIFF.set(var28 ? 2.0 : var5);

         try {
            return musixmatchWords(var14, var3);
         } catch (Exception var13x) {
            return null;
         } finally {
            Http.DEADLINE.remove();
            MAX_DIFF.remove();
         }
      });
      double var20 = var28 ? 2.0 : var5;
      Lyrics var22 = firstSynced(var12, var9, var20);
      if (var22 == null && !var13.isEmpty()) {
         var22 = firstSynced(var13, var9, var20);
      }

      boolean var23 = false;

      try {
         Lyrics var7 = (Lyrics)var19.get(Math.max(1L, Math.min(4000L, var9 - System.currentTimeMillis())), TimeUnit.MILLISECONDS);
         if (var7 != null && var7.lines.size() >= 3) {
            var22 = var7;
            var23 = true;
         }
      } catch (Exception var26) {
         var19.cancel(true);
      }

      if (!var23 && (var22 == null || !var22.wordSynced)) {
         try {
            Lyrics var27 = (Lyrics)var18.get(Math.max(1L, Math.min(4000L, var9 - System.currentTimeMillis())), TimeUnit.MILLISECONDS);
            if (var27 != null && var27.wordSynced && var27.lines.size() >= 3) {
               var22 = var27;
            }
         } catch (Exception var25) {
            var18.cancel(true);
         }
      }

      if (var22 == null && System.currentTimeMillis() < var9 - 1500L) {
         var22 = firstSynced(var12, var9, Math.max(2.5, var5));
      }

      if (var22 != null && !sameScript(var14, var22)) {
         var22 = null;
      }

      return var22;
   }

   public static Lyrics fetchBestByActualDuration(String var0, String var1, String var2, String var3, long var4) {
      if (var4 > 0L && var4 <= 900000L && var2 != null && !var2.isBlank()) {
         long var6 = System.currentTimeMillis() + 7000L;
         List var8 = TitleCleaner.variants(var1, var2);
         String[] var9 = (String[])var8.get(0);
         String[] var10 = (String[])var8.get(var8.size() - 1);
         boolean var11 = REMIX.matcher(var2).find();
         ArrayList<Callable> var12 = new ArrayList();
         if (var0 != null && var0.startsWith("ne-")) {
            var12.add(() -> {
               try {
                  long var5 = Long.parseLong(var0.substring(3).trim());
                  Lyrics var7 = fetchNeteaseLyricsById(var5, var1, var2, var4);
                  if (var7 != null && var7.synced) {
                     long var8x = fetchNeteaseSongDurationMs(var5);
                     if (var8x <= 0L) {
                        var8x = var4;
                     }

                     long var10x = Math.abs(var8x - var4);
                     if (var10x <= 3000L) {
                        double var12x = var10x - (var7.wordSynced ? 120.0 : 0.0);
                        return List.of(new LyricsFetcher.DurationCandidate(var7.withMatchedDurationMs(var8x), var8x, var12x));
                     }
                  }
               } catch (Throwable var14) {
               }

               return Collections.emptyList();
            });
         }

         var12.add(() -> collectLrclibExactCandidate(var9, var3, var4, var11));
         var12.add(() -> collectLrclibSearchCandidates("track_name", var9[1], "artist_name", var9[0], var9, var4, var11));
         var12.add(() -> collectLrclibSearchCandidates("q", (var10[0] + " " + var10[1]).trim(), null, null, var10, var4, var11));
         var12.add(() -> collectLrclibSearchCandidates("track_name", var9[1], null, null, var9, var4, var11));
         var12.add(() -> collectNeteaseDurationCandidates(var9, var4, var11));
         if (var8.size() > 1) {
            String[] var13 = (String[])var8.get(1);
            var12.add(() -> collectLrclibSearchCandidates("track_name", var13[1], "artist_name", var13[0], var13, var4, var11));
         }

         ArrayList<Future> var23 = new ArrayList(var12.size());

         for (Callable var15 : var12) {
            var23.add(POOL.submit(() -> {
               Http.DEADLINE.set(var6);

               try {
                  return (List)var15.call();
               } catch (Throwable var8x) {
                  return Collections.emptyList();
               } finally {
                  Http.DEADLINE.remove();
               }
            }));
         }

         LyricsFetcher.DurationCandidate var24 = null;

         for (Future var16 : var23) {
            try {
               long var17 = Math.max(1L, var6 - System.currentTimeMillis());
               List<LyricsFetcher.DurationCandidate> var19 = (List)var16.get(var17, TimeUnit.MILLISECONDS);
               if (var19 != null) {
                  for (LyricsFetcher.DurationCandidate var21 : var19) {
                     if (var21 != null
                        && var21.lyrics != null
                        && var21.lyrics.synced
                        && sameScript(var9, var21.lyrics)
                        && (var24 == null || var21.score < var24.score)) {
                        var24 = var21;
                     }
                  }
               }
            } catch (Exception var22) {
               var16.cancel(true);
            }
         }

         return var24 != null ? var24.lyrics.withMatchedDurationMs(var24.durationMs) : null;
      } else {
         return null;
      }
   }

   private static List<LyricsFetcher.DurationCandidate> collectLrclibExactCandidate(String[] var0, String var1, long var2, boolean var4) throws Exception {
      if (var0 != null && var0.length >= 2 && var0[1] != null && !var0[1].isBlank()) {
         LinkedHashMap var5 = new LinkedHashMap();
         var5.put("artist_name", var0[0]);
         var5.put("track_name", var0[1]);
         if (var1 != null && !var1.isBlank()) {
            var5.put("album_name", var1);
         }

         var5.put("duration", String.valueOf(Math.round(var2 / 1000.0)));
         Http.Response var6 = Http.get("https://lrclib.net/api/get?" + Http.query(var5), null);
         if (var6.code() == 200 && var6.body() != null && var6.body().trim().startsWith("{")) {
            JsonObject var7 = JsonParser.parseString(var6.body()).getAsJsonObject();
            LyricsFetcher.DurationCandidate var8 = scoreLrclibCandidate(var7, var0, var2, var4);
            return var8 != null ? List.of(var8) : Collections.emptyList();
         } else {
            return Collections.emptyList();
         }
      } else {
         return Collections.emptyList();
      }
   }

   private static List<LyricsFetcher.DurationCandidate> collectLrclibSearchCandidates(
      String var0, String var1, String var2, String var3, String[] var4, long var5, boolean var7
   ) throws Exception {
      if (var1 != null && !var1.isBlank()) {
         LinkedHashMap var8 = new LinkedHashMap();
         var8.put(var0, var1);
         if (var2 != null && var3 != null && !var3.isBlank()) {
            var8.put(var2, var3);
         }

         Http.Response var9 = Http.get("https://lrclib.net/api/search?" + Http.query(var8), null);
         if (var9.code() == 200 && var9.body() != null && var9.body().trim().startsWith("[")) {
            JsonArray var10 = JsonParser.parseString(var9.body()).getAsJsonArray();
            ArrayList var11 = new ArrayList();

            for (JsonElement var13 : var10) {
               if (var13.isJsonObject()) {
                  LyricsFetcher.DurationCandidate var14 = scoreLrclibCandidate(var13.getAsJsonObject(), var4, var5, var7);
                  if (var14 != null) {
                     var11.add(var14);
                  }
               }
            }

            return var11;
         } else {
            return Collections.emptyList();
         }
      } else {
         return Collections.emptyList();
      }
   }

   private static LyricsFetcher.DurationCandidate scoreLrclibCandidate(JsonObject var0, String[] var1, long var2, boolean var4) {
      if (var0 != null && (!var0.has("instrumental") || var0.get("instrumental").isJsonNull() || !var0.get("instrumental").getAsBoolean())) {
         String var5 = str(var0, "syncedLyrics");
         if (var5.isBlank()) {
            return null;
         }

         long var6 = durationMsFromSeconds(var0, "duration");
         if (var6 <= 0L) {
            return null;
         }

         long var8 = Math.abs(var6 - var2);
         if (var8 > 3000L) {
            return null;
         }

         String var10 = str(var0, "trackName");
         String var11 = str(var0, "artistName");
         String var12 = norm(var10);
         String var13 = norm(var11);
         String var14 = norm(var1[1]);
         String var15 = norm(TitleCleaner.mainArtist(var1[0]));
         boolean var16 = !var14.isEmpty() && (var12.equals(var14) || var12.contains(var14) || var14.contains(var12));
         boolean var17 = var15.isEmpty() || !var13.isEmpty() && (var13.contains(var15) || var15.contains(var13));
         if (!var16 && !var17) {
            return null;
         }

         double var18 = var8;
         if (!var16) {
            var18 += 2200.0;
         } else if (!var12.equals(var14)) {
            var18 += 180.0;
         }

         if (!var17) {
            var18 += 2800.0;
         }

         if (!var4 && REMIX.matcher(var10).find()) {
            var18 += 2500.0;
         }

         Lyrics var20 = parseLrc(var5, var2);
         if (var20 != null && var20.synced && !var20.lines.isEmpty()) {
            if (var20.wordSynced) {
               var18 -= 120.0;
            }

            return new LyricsFetcher.DurationCandidate(var20.withMatchedDurationMs(var6), var6, var18);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static long fetchNeteaseSongDurationMs(long var0) {
      try {
         Http.Response var2 = Http.get("https://music.163.com/api/song/detail?ids=[" + var0 + "]", NE_HEADERS);
         if (var2.code() == 200 && var2.body() != null && var2.body().trim().startsWith("{")) {
            JsonObject var3 = JsonParser.parseString(var2.body()).getAsJsonObject();
            if (var3.has("songs") && var3.get("songs").isJsonArray()) {
               JsonArray var4 = var3.getAsJsonArray("songs");
               if (var4.size() > 0 && var4.get(0).isJsonObject()) {
                  JsonObject var5 = var4.get(0).getAsJsonObject();
                  if (var5.has("duration") && !var5.get("duration").isJsonNull()) {
                     return var5.get("duration").getAsLong();
                  }
               }
            }
         }
      } catch (Throwable var6) {
      }

      return -1L;
   }

   private static List<LyricsFetcher.DurationCandidate> collectNeteaseDurationCandidates(String[] var0, long var1, boolean var3) {
      try {
         String var4 = (var0[0] + " " + var0[1]).trim();
         if (var4.isEmpty()) {
            return Collections.emptyList();
         }

         Http.Response var5 = Http.get("https://music.163.com/api/search/get?" + Http.query(Map.of("s", var4, "type", "1", "limit", "10")), NE_HEADERS);
         if (var5.code() == 200 && var5.body() != null && var5.body().trim().startsWith("{")) {
            JsonObject var6 = JsonParser.parseString(var5.body()).getAsJsonObject();
            if (var6.has("result") && var6.getAsJsonObject("result").has("songs")) {
               String var7 = norm(var0[1]);
               String var8 = norm(TitleCleaner.mainArtist(var0[0]));
               ArrayList var9 = new ArrayList();
               ArrayList var10 = new ArrayList();

               for (JsonElement var12 : var6.getAsJsonObject("result").getAsJsonArray("songs")) {
                  if (var12.isJsonObject()) {
                     JsonObject var13 = var12.getAsJsonObject();
                     String var14 = str(var13, "name");
                     String var15 = norm(var14);
                     if (var15.equals(var7) || var15.startsWith(var7) || var7.startsWith(var15)) {
                        StringBuilder var16 = new StringBuilder();
                        if (var13.has("artists")) {
                           for (JsonElement var18 : var13.getAsJsonArray("artists")) {
                              var16.append(norm(str(var18.getAsJsonObject(), "name"))).append('|');
                           }
                        }

                        boolean var33 = var8.isEmpty() || var16.toString().contains(var8);
                        long var34 = var13.has("duration") && !var13.get("duration").isJsonNull() ? var13.get("duration").getAsLong() : -1L;
                        if (var34 > 0L) {
                           long var20 = Math.abs(var34 - var1);
                           if (var20 <= 3000L) {
                              double var22 = var20
                                 + (var33 ? 0.0 : 2800.0)
                                 + (var15.equals(var7) ? 0.0 : 180.0)
                                 + (!var3 && REMIX.matcher(var14).find() ? 2500.0 : 0.0);
                              var9.add(new long[]{var13.get("id").getAsLong(), var34});
                              var10.add(var22);
                           }
                        }
                     }
                  }
               }

               if (var9.isEmpty()) {
                  return Collections.emptyList();
               }

               Integer[] var26 = new Integer[var9.size()];

               for (int var27 = 0; var27 < var26.length; var27++) {
                  var26[var27] = var27;
               }

               Arrays.sort(var26, (var1x, var2) -> Double.compare((Double)var10.get(var1x), (Double)var10.get(var2)));
               ArrayList var28 = new ArrayList();
               int var29 = Math.min(2, var26.length);

               for (int var30 = 0; var30 < var29; var30++) {
                  int var31 = var26[var30];
                  long var32 = ((long[])var9.get(var31))[0];
                  long var35 = ((long[])var9.get(var31))[1];
                  double var36 = (Double)var10.get(var31);
                  Lyrics var37 = fetchNeteaseLyricsById(var32, var0[0], var0[1], var35);
                  if (var37 != null && var37.synced && var37.lines.size() >= 3) {
                     double var23 = var36 - (var37.wordSynced ? 120.0 : 0.0);
                     var28.add(new LyricsFetcher.DurationCandidate(var37.withMatchedDurationMs(var35), var35, var23));
                  }
               }

               return var28;
            } else {
               return Collections.emptyList();
            }
         } else {
            return Collections.emptyList();
         }
      } catch (Throwable var25) {
         return Collections.emptyList();
      }
   }

   private static Lyrics neonWay(String var0, String var1, String var2, long var3) throws Exception {
      if (var1 != null && !var1.isBlank()) {
         String var10 = var0 == null ? "" : var0;
         String var11 = null;
         LinkedHashMap var12 = new LinkedHashMap();
         var12.put("track_name", var1);
         var12.put("artist_name", var10);
         if (var2 != null && !var2.isBlank()) {
            var12.put("album_name", var2);
         }

         if (var3 > 0L) {
            var12.put("duration", String.valueOf(Math.round(var3 / 1000.0)));
         }

         long var13 = var3;
         String var5;
         JsonObject var6;
         long var7;
         Http.Response var9;
         if ((var9 = Http.get("https://lrclib.net/api/get?" + Http.query(var12), null)).code() == 200
            && isDurationMatch(var3, var7 = durationMsFromSeconds(var6 = JsonParser.parseString(var9.body()).getAsJsonObject(), "duration"))
            && !(var5 = str(var6, "syncedLyrics")).isBlank()) {
            var11 = var5;
            if (var7 > 0L) {
               var13 = var7;
            }
         }

         if (var11 == null) {
            String var29 = var1.replaceAll("\\s*[-–]\\s.*$", "").replaceAll("\\s*[(\\[].*?[)\\]]", "").trim();
            LinkedHashMap var15 = new LinkedHashMap();
            var15.put("track_name", var29.isEmpty() ? var1 : var29);
            var15.put("artist_name", var10);
            Http.Response var16 = Http.get("https://lrclib.net/api/search?" + Http.query(var15), null);
            if (var16.code() == 200) {
               double var17 = Double.MAX_VALUE;

               for (JsonElement var20 : JsonParser.parseString(var16.body()).getAsJsonArray()) {
                  JsonObject var21 = var20.getAsJsonObject();
                  String var22 = str(var21, "syncedLyrics");
                  if (!var22.isBlank()) {
                     long var23 = durationMsFromSeconds(var21, "duration");
                     if (var3 <= 0L || var23 > 0L && isDurationMatch(var3, var23)) {
                        double var25 = var3 <= 0L ? 0.0 : Math.abs(var23 - var3) / 1000.0;
                        double var27 = var25;
                        if (var27 < var17) {
                           var17 = var27;
                           var11 = var22;
                           if (var23 > 0L) {
                              var13 = var23;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var11 == null) {
            return null;
         }

         Lyrics var30 = parseLrc(var11, var3);
         return var30 != null && !sameScript(new String[]{var10, var1}, var30) ? null : (var30 != null ? var30.withMatchedDurationMs(var13) : null);
      } else {
         return null;
      }
   }

   private static double maxDiff() {
      return MAX_DIFF.get();
   }

   private static long parseFractionToMs(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         int var1 = var0.length();
         if (var1 == 1) {
            return Long.parseLong(var0) * 100L;
         } else {
            return var1 == 2 ? Long.parseLong(var0) * 10L : Long.parseLong(var0.substring(0, 3));
         }
      } else {
         return 0L;
      }
   }

   private static long durationMsFromSeconds(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1) && !var0.get(var1).isJsonNull()) {
         double var2 = var0.get(var1).getAsDouble();
         return var2 > 0.0 ? Math.round(var2 * 1000.0) : -1L;
      } else {
         return -1L;
      }
   }

   public static boolean isDurationMatch(long var0, long var2) {
      if (var0 > 0L && var2 > 0L) {
         if (maxDiff() >= 100000.0) {
            return true;
         }

         long var4 = Math.min(3000L, Math.max(2000L, Math.round(maxDiff() * 1000.0)));
         return Math.abs(var0 - var2) <= var4;
      } else {
         return true;
      }
   }

   private static String mxmToken(boolean var0) throws Exception {
      String var1 = mxmToken;
      if (!var0 && var1 != null && System.currentTimeMillis() - mxmTokenAt < 21600000L) {
         return var1;
      } else {
         Http.Response var2 = Http.get(
            "https://apic-desktop.musixmatch.com/ws/1.1/token.get?app_id=web-desktop-app-v1.0&t=" + Long.toString(System.nanoTime(), 36), MXM_HEADERS
         );
         if (var2.code() != 200) {
            return null;
         } else {
            JsonObject var3 = JsonParser.parseString(var2.body()).getAsJsonObject().getAsJsonObject("message");
            if (var3.getAsJsonObject("header").get("status_code").getAsInt() != 200) {
               return null;
            } else {
               var1 = var3.getAsJsonObject("body").get("user_token").getAsString();
               if (var1 != null && !var1.isBlank() && !var1.startsWith("UpgradeOnly")) {
                  mxmToken = var1;
                  mxmTokenAt = System.currentTimeMillis();
                  return var1;
               } else {
                  return null;
               }
            }
         }
      }
   }

   private static JsonObject mxmCall(String var0, Map<String, String> var1) throws Exception {
      for (int var2 = 0; var2 < 2; var2++) {
         String var3 = mxmToken(var2 > 0);
         if (var3 == null) {
            return null;
         }

         LinkedHashMap var4 = new LinkedHashMap(var1);
         var4.put("app_id", "web-desktop-app-v1.0");
         var4.put("usertoken", var3);
         var4.put("t", Long.toString(System.nanoTime(), 36));
         Http.Response var5 = Http.get("https://apic-desktop.musixmatch.com/ws/1.1/" + var0 + "?" + Http.query(var4), MXM_HEADERS);
         if (var5.code() != 200) {
            return null;
         }

         JsonObject var6 = JsonParser.parseString(var5.body()).getAsJsonObject().getAsJsonObject("message");
         int var7 = var6.getAsJsonObject("header").get("status_code").getAsInt();
         if (var7 != 401) {
            if (var7 == 200 && var6.get("body").isJsonObject()) {
               return var6.getAsJsonObject("body");
            }

            return null;
         }

         mxmToken = null;
      }

      return null;
   }

   private static Lyrics musixmatchWords(String[] var0, long var1) throws Exception {
      JsonObject var3 = mxmCall("matcher.track.get", Map.of("q_artist", var0[0], "q_track", var0[1]));
      if (var3 != null && var3.has("track")) {
         JsonObject var5 = var3.getAsJsonObject("track");
         String var6 = norm(str(var5, "track_name"));
         String var7 = norm(str(var5, "artist_name"));
         String var8 = norm(var0[1]);
         String var9 = norm(var0[0]);
         boolean var10 = !var8.isEmpty() && (var6.equals(var8) || var6.startsWith(var8) || var8.startsWith(var6));
         boolean var4 = var9.isEmpty() || var7.contains(var9) || var9.contains(var7);
         if (var10 && var4) {
            long var15 = durationMsFromSeconds(var5, "track_length");
            if (var1 > 0L && var15 > 0L) {
               double var17 = Math.abs(var15 - var1) / 1000.0;
               if (!isDurationMatch(var1, var15) || var17 > maxDiff()) {
                  return null;
               }
            }

            String var20 = var5.get("track_id").getAsString();
            Lyrics var13;
            JsonObject var14;
            if (var5.has("has_richsync")
               && var5.get("has_richsync").getAsInt() == 1
               && (var14 = mxmCall("track.richsync.get", Map.of("track_id", var20))) != null
               && var14.has("richsync")
               && (var13 = parseRichsync(var14.getAsJsonObject("richsync").get("richsync_body").getAsString(), var1)) != null
               && sameScript(var0, var13)) {
               return var13;
            }

            JsonObject var12;
            return var5.has("has_subtitles")
                  && var5.get("has_subtitles").getAsInt() == 1
                  && (var12 = mxmCall("track.subtitle.get", Map.of("track_id", var20, "subtitle_format", "lrc"))) != null
                  && var12.has("subtitle")
                  && (var13 = parseLrc(var12.getAsJsonObject("subtitle").get("subtitle_body").getAsString(), var1)) != null
                  && var13.synced
                  && var13.lines.size() >= 3
                  && sameScript(var0, var13)
               ? var13
               : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static Lyrics parseRichsync(String var0, long var1) {
      JsonArray var3 = JsonParser.parseString(var0).getAsJsonArray();
      ArrayList var4 = new ArrayList();
      ArrayList var5 = new ArrayList();
      ArrayList var6 = new ArrayList();

      for (JsonElement var8 : var3) {
         JsonObject var9 = var8.getAsJsonObject();
         double var10 = var9.get("ts").getAsDouble();
         double var12 = var9.get("te").getAsDouble();
         JsonArray var14 = var9.getAsJsonArray("l");
         ArrayList var15 = new ArrayList();
         StringBuilder var16 = new StringBuilder();
         double var17 = -1.0;
         ArrayList var19 = new ArrayList();
         ArrayList var20 = new ArrayList();

         for (JsonElement var22 : var14) {
            JsonObject var23 = var22.getAsJsonObject();
            String var24 = var23.get("c").getAsString();
            double var25 = var10 + var23.get("o").getAsDouble();
            if (var24.isBlank()) {
               if (var16.length() > 0) {
                  var20.add(var16.toString());
                  var19.add(new double[]{var17});
                  var16.setLength(0);
               }
            } else {
               if (var16.length() == 0) {
                  var17 = var25;
               }

               var16.append(var24.strip());
               if (var24.endsWith(" ")) {
                  var20.add(var16.toString());
                  var19.add(new double[]{var17});
                  var16.setLength(0);
               }
            }
         }

         if (var16.length() > 0) {
            var20.add(var16.toString());
            var19.add(new double[]{var17});
         }

         if (!var20.isEmpty()) {
            for (int var27 = 0; var27 < var20.size(); var27++) {
               long var29 = Math.round(((double[])var19.get(var27))[0] * 1000.0);
               long var30 = var27 + 1 < var20.size() ? Math.round(((double[])var19.get(var27 + 1))[0] * 1000.0) : Math.round(var12 * 1000.0);
               var15.add(Lyrics.Word.of((String)var20.get(var27), var29, Math.max(var29 + 60L, var30)));
            }

            String var28 = var9.has("x") ? var9.get("x").getAsString().trim() : String.join(" ", var20);
            var4.add(new long[]{Math.round(var10 * 1000.0), Math.round(var12 * 1000.0)});
            var5.add(var28.isEmpty() ? String.join(" ", var20) : var28);
            var6.add(var15);
         }
      }

      return var5.size() < 3 ? null : new Lyrics(var4, var5, true, "Musixmatch", var1, var6);
   }

   private static Lyrics stretched(String[] var0, long var1) throws Exception {
      if (var1 <= 0L) {
         return null;
      }

      MAX_DIFF.set(1.0E9);

      try {
         LinkedHashMap var4 = new LinkedHashMap();
         var4.put("track_name", var0[1]);
         if (!var0[0].isEmpty()) {
            var4.put("artist_name", var0[0]);
         }

         Http.Response var3;
         if ((var3 = Http.get("https://lrclib.net/api/search?" + Http.query(var4), null)).code() != 200) {
            return null;
         }

         String var5 = norm(var0[1]);
         String var6 = norm(var0[0]);
         JsonObject var7 = null;
         double var8 = Double.MAX_VALUE;

         for (JsonElement var11 : JsonParser.parseString(var3.body()).getAsJsonArray()) {
            JsonObject var14 = var11.getAsJsonObject();
            if (var14.has("syncedLyrics") && !var14.get("syncedLyrics").isJsonNull() && var14.has("duration") && !var14.get("duration").isJsonNull()) {
               String var15 = norm(str(var14, "trackName"));
               String var16 = norm(str(var14, "artistName"));
               double var12;
               if (!SPEED.matcher(str(var14, "trackName")).find()
                  && (var15.equals(var5) || var15.startsWith(var5) || var5.startsWith(var15))
                  && (var6.isEmpty() || var16.contains(var6) || var6.contains(var16))
                  && !((var12 = var1 / (var14.get("duration").getAsDouble() * 1000.0)) < 0.55)
                  && !(var12 > 1.6)) {
                  int var17 = var15.equals(var5) ? 0 : 10;
                  int var18 = REMIX.matcher(str(var14, "trackName")).find() ? 50 : 0;
                  double var19 = var17 + var18;
                  if (var19 < var8) {
                     var8 = var19;
                     var7 = var14;
                  }
               }
            }
         }

         if (var7 != null) {
            long var24 = (long)(var7.get("duration").getAsDouble() * 1000.0);
            Lyrics var25 = parseLrc(var7.get("syncedLyrics").getAsString(), var24);
            return var25 == null ? null : scaled(var25, (double)var1 / var24, var1);
         } else {
            return null;
         }
      } finally {
         MAX_DIFF.remove();
      }
   }

   private static Lyrics scaled(Lyrics var0, double var1, long var3) {
      ArrayList var5 = new ArrayList();
      ArrayList var6 = new ArrayList();
      ArrayList var7 = var0.wordSynced ? new ArrayList() : null;

      for (Lyrics.Line var9 : var0.lines) {
         var5.add(new long[]{Math.round(var9.start * var1), Math.round(var9.end * var1)});
         var6.add(var9.text);
         if (var7 != null) {
            ArrayList var10 = new ArrayList();

            for (Lyrics.Word var12 : var9.words) {
               var10.add(Lyrics.Word.of(var12.text, Math.round(var12.start * var1), Math.round(var12.end * var1)));
            }

            var7.add(var10);
         }
      }

      return new Lyrics(var5, var6, true, var0.source + " (stretched)", var3, var7);
   }

   private static Lyrics firstSynced(List<Callable<Lyrics>> var0, long var1) {
      return firstSynced(var0, var1, false);
   }

   private static Lyrics firstSynced(List<Callable<Lyrics>> var0, long var1, boolean var3) {
      return firstSynced(var0, var1, var3 ? 2.0 : 2.5);
   }

   private static Lyrics firstSynced(List<Callable<Lyrics>> var0, long var1, double var3) {
      ArrayList<Future> var5 = new ArrayList();

      for (Callable var7 : var0) {
         var5.add(POOL.submit(() -> {
            Http.DEADLINE.set(var1);
            MAX_DIFF.set(var3);

            try {
               Lyrics var5x = (Lyrics)var7.call();
               return var5x != null && var5x.synced ? var5x : null;
            } catch (Exception var10) {
               return null;
            } finally {
               Http.DEADLINE.remove();
               MAX_DIFF.remove();
            }
         }));
      }

      Lyrics var12 = null;

      for (Future var8 : var5) {
         if (var12 != null) {
            var8.cancel(true);
         } else {
            try {
               long var9 = Math.max(1L, var1 - System.currentTimeMillis());
               var12 = (Lyrics)var8.get(var9, TimeUnit.MILLISECONDS);
            } catch (Exception var11) {
            }
         }
      }

      return var12;
   }

   private static Lyrics exact(String[] var0, long var1) throws Exception {
      LinkedHashMap var4 = new LinkedHashMap();
      var4.put("artist_name", var0[0]);
      var4.put("track_name", var0[1]);
      if (var1 > 0L) {
         var4.put("duration", String.valueOf(Math.round(var1 / 1000.0)));
      }

      Http.Response var3;
      return (var3 = Http.get("https://lrclib.net/api/get?" + Http.query(var4), null)).code() != 200
         ? null
         : fromLrclib(JsonParser.parseString(var3.body()).getAsJsonObject(), var1);
   }

   private static Lyrics search(String[] var0, long var1) throws Exception {
      LinkedHashMap var3 = new LinkedHashMap();
      if (var0[0].isEmpty()) {
         var3.put("q", var0[1]);
      } else {
         var3.put("track_name", var0[1]);
         var3.put("artist_name", var0[0]);
      }

      return bestOf(Http.get("https://lrclib.net/api/search?" + Http.query(var3), null), var1, var0);
   }

   private static Lyrics bestOf(Http.Response var0, long var1, String[] var3) {
      if (var0.code() != 200) {
         return null;
      }

      JsonArray var4 = JsonParser.parseString(var0.body()).getAsJsonArray();
      JsonObject var5 = null;
      double var6 = Double.MAX_VALUE;
      String var8 = norm(var3[1]);
      String var9 = norm(TitleCleaner.mainArtist(var3[0]));

      for (JsonElement var11 : var4) {
         JsonObject var17 = var11.getAsJsonObject();
         if (!var17.has("instrumental") || !var17.get("instrumental").getAsBoolean()) {
            boolean var18 = var17.has("syncedLyrics") && !var17.get("syncedLyrics").isJsonNull();
            double var15 = var18 ? 0.0 : 1000.0;
            long var13;
            if (var1 > 0L && var17.has("duration") && !var17.get("duration").isJsonNull() && (var13 = durationMsFromSeconds(var17, "duration")) > 0L) {
               long var21 = Math.abs(var13 - var1);
               double var23 = var21 / 1000.0;
               if (var21 > 3000L || var23 > maxDiff()) {
                  continue;
               }

               var15 += var23 * 4.0;
            }

            String var25 = norm(str(var17, "trackName"));
            String var22 = norm(str(var17, "artistName"));
            boolean var26 = !var25.isEmpty() && (var25.contains(var8) || var8.contains(var25));
            boolean var12 = var9.isEmpty() || !var22.isEmpty() && (var22.contains(var9) || var9.contains(var22));
            if (var26 || var12) {
               if (!var26) {
                  var15 += 200.0;
               }

               if (!var12) {
                  var15 += 300.0;
               }

               if (var15 < var6) {
                  var6 = var15;
                  var5 = var17;
               }
            }
         }
      }

      return var5 != null && !(var6 > 1200.0) ? fromLrclib(var5, var1) : null;
   }

   private static Lyrics bestByTitle(Http.Response var0, long var1, String[] var3) {
      if (var0.code() != 200) {
         return null;
      }

      JsonArray var4 = JsonParser.parseString(var0.body()).getAsJsonArray();
      String var5 = norm(TitleCleaner.mainArtist(var3[0]));
      String var6 = norm(var3[1]);
      JsonObject var7 = null;
      double var8 = Double.MAX_VALUE;

      for (JsonElement var11 : var4) {
         JsonObject var12 = var11.getAsJsonObject();
         if (!var12.has("instrumental") || !var12.get("instrumental").getAsBoolean()) {
            String var13 = str(var12, "trackName");
            String var14 = str(var12, "artistName");
            if (norm(var13).equals(var6) || norm(var13).startsWith(var6)) {
               boolean var15 = var5.isEmpty() || norm(var14).contains(var5) || var5.contains(norm(var14));
               long var16 = durationMsFromSeconds(var12, "duration");
               long var18 = var1 > 0L && var16 > 0L ? Math.abs(var16 - var1) : 0L;
               double var20 = var18 / 1000.0;
               if (var18 <= 3000L && !(var20 > maxDiff())) {
                  boolean var22 = var12.has("syncedLyrics") && !var12.get("syncedLyrics").isJsonNull();
                  double var23 = (var22 ? 0 : 500) + var20 * 4.0;
                  int var25 = var15 ? 0 : 50;
                  int var26 = var25;
                  double var27 = var23 + var26;
                  if (var27 < var8) {
                     var8 = var27;
                     var7 = var12;
                  }
               }
            }
         }
      }

      return var7 == null || var1 > 0L && var8 > 560.0 ? null : fromLrclib(var7, var1);
   }

   private static Lyrics netease(String[] var0, long var1) {
      try {
         String var3 = (var0[0] + " " + var0[1]).trim();
         Http.Response var4 = Http.get("https://music.163.com/api/search/get?" + Http.query(Map.of("s", var3, "type", "1", "limit", "10")), NE_HEADERS);
         if (var4.code() != 200) {
            return null;
         }

         JsonObject var5 = JsonParser.parseString(var4.body()).getAsJsonObject();
         if (var5.has("result") && var5.getAsJsonObject("result").has("songs")) {
            String var6 = norm(var0[1]);
            String var7 = norm(TitleCleaner.mainArtist(var0[0]));
            long var8 = -1L;
            long var10 = var1;
            double var12 = Double.MAX_VALUE;

            for (JsonElement var15 : var5.getAsJsonObject("result").getAsJsonArray("songs")) {
               JsonObject var16 = var15.getAsJsonObject();
               String var17 = norm(str(var16, "name"));
               if (var17.equals(var6) || var17.startsWith(var6) || var6.startsWith(var17)) {
                  StringBuilder var18 = new StringBuilder();
                  if (var16.has("artists")) {
                     for (JsonElement var20 : var16.getAsJsonArray("artists")) {
                        var18.append(norm(str(var20.getAsJsonObject(), "name"))).append('|');
                     }
                  }

                  boolean var38 = var7.isEmpty() || var18.toString().contains(var7);
                  long var40 = var16.has("duration") && !var16.get("duration").isJsonNull() ? var16.get("duration").getAsLong() : -1L;
                  long var22 = var1 > 0L && var40 > 0L ? Math.abs(var40 - var1) : 0L;
                  double var24 = var22 / 1000.0;
                  if (var22 <= 3000L && !(var24 > maxDiff())) {
                     double var26 = var24 * 4.0 + (var38 ? 0 : 50);
                     int var28 = var17.equals(var6) ? 0 : 20;
                     double var29 = var26 + var28;
                     if (var29 < var12) {
                        var12 = var29;
                        var8 = var16.get("id").getAsLong();
                        if (var40 > 0L) {
                           var10 = var40;
                        }
                     }
                  }
               }
            }

            if (var8 < 0L) {
               return null;
            }

            Http.Response var32 = Http.get("https://music.163.com/api/song/lyric?id=" + var8 + "&lv=1&kv=1&tv=-1", NE_HEADERS);
            if (var32.code() != 200) {
               return null;
            }

            JsonObject var33 = JsonParser.parseString(var32.body()).getAsJsonObject();
            if (var33.has("lrc") && var33.getAsJsonObject("lrc").has("lyric")) {
               String var34 = var33.getAsJsonObject("lrc").get("lyric").getAsString();
               StringBuilder var35 = new StringBuilder();

               for (String var21 : var34.split("\\r?\\n")) {
                  String var42 = var21.replaceAll("^(\\[[^\\]]*\\])+", "");
                  if (!var42.matches(".*[\\u4e00-\\u9fff].*[:：].*")
                     && !var42.matches(
                        "(?i)\\s*(lyrics|lyricist|lyrics by|composer|producer|arranger|written by|mixed by|mastered by|recorded by|backing vocals?|vocals?|music|guitar|bass|drums|piano|strings)\\s*[:：].*"
                     )) {
                     var35.append(var21).append('\n');
                  }
               }

               Lyrics var37 = parseLrc(var35.toString(), var1);
               return var37 != null && var37.lines.size() >= 3 ? var37.withMatchedDurationMs(var10) : null;
            } else {
               return null;
            }
         } else {
            return null;
         }
      } catch (Exception var31) {
         return null;
      }
   }

   private static long neteaseId(String[] var0, long var1) throws Exception {
      String var3 = (var0[0] + " " + var0[1]).trim();
      Http.Response var4 = Http.get("https://music.163.com/api/search/get?" + Http.query(Map.of("s", var3, "type", "1", "limit", "10")), NE_HEADERS);
      if (var4.code() != 200) {
         return -1L;
      }

      JsonObject var5 = JsonParser.parseString(var4.body()).getAsJsonObject();
      if (var5.has("result") && var5.getAsJsonObject("result").has("songs")) {
         String var6 = norm(var0[1]);
         String var7 = norm(TitleCleaner.mainArtist(var0[0]));
         long var8 = -1L;
         double var10 = Double.MAX_VALUE;

         for (JsonElement var13 : var5.getAsJsonObject("result").getAsJsonArray("songs")) {
            JsonObject var14 = var13.getAsJsonObject();
            String var15 = norm(str(var14, "name"));
            if (var15.equals(var6) || var15.startsWith(var6) || var6.startsWith(var15)) {
               StringBuilder var16 = new StringBuilder();
               if (var14.has("artists")) {
                  for (JsonElement var18 : var14.getAsJsonArray("artists")) {
                     var16.append(norm(str(var18.getAsJsonObject(), "name"))).append('|');
                  }
               }

               boolean var28 = var7.isEmpty() || var16.toString().contains(var7);
               long var29 = var14.has("duration") && !var14.get("duration").isJsonNull() ? var14.get("duration").getAsLong() : -1L;
               long var20 = var1 > 0L && var29 > 0L ? Math.abs(var29 - var1) : 0L;
               double var22 = var20 / 1000.0;
               if (var28 && var20 <= 3000L && !(var22 > maxDiff())) {
                  int var24 = var15.equals(var6) ? 0 : 20;
                  int var25 = var24;
                  double var26 = var22 * 4.0 + var25;
                  if (var26 < var10) {
                     var10 = var26;
                     var8 = var14.get("id").getAsLong();
                  }
               }
            }
         }

         return var8;
      } else {
         return -1L;
      }
   }

   private static Lyrics neteaseWords(String[] var0, long var1) throws Exception {
      long var3 = neteaseId(var0, var1);
      if (var3 < 0L) {
         return null;
      } else {
         Http.Response var5 = Http.get("https://music.163.com/api/song/lyric/v1?id=" + var3 + "&cp=false&tv=0&lv=0&rv=0&kv=0&yv=0&ytv=0&yrv=0", NE_HEADERS);
         if (var5.code() != 200) {
            return null;
         } else {
            JsonObject var6 = JsonParser.parseString(var5.body()).getAsJsonObject();
            if (var6.has("yrc") && var6.getAsJsonObject("yrc").has("lyric")) {
               Lyrics var7 = parseYrc(var6.getAsJsonObject("yrc").get("lyric").getAsString(), var1);
               return var7 != null && sameScript(var0, var7) ? var7 : null;
            } else {
               return null;
            }
         }
      }
   }

   public static Lyrics parseYrc(String var0, long var1) {
      if (var0 != null && !var0.isBlank()) {
         long var3 = extractLrcOffsetMs(var0);
         ArrayList var5 = new ArrayList();
         ArrayList var6 = new ArrayList();
         ArrayList var7 = new ArrayList();

         for (String var11 : var0.split("\\r?\\n")) {
            Matcher var13 = YRC_LINE.matcher(var11.trim());
            if (var13.matches()) {
               long var14 = Math.max(0L, Long.parseLong(var13.group(1)) - var3);
               long var16 = Long.parseLong(var13.group(2));
               Matcher var18 = YRC_WORD.matcher(var13.group(3));
               ArrayList var19 = new ArrayList();
               StringBuilder var20 = new StringBuilder();
               StringBuilder var21 = new StringBuilder();
               long var22 = -1L;
               long var24 = -1L;

               while (var18.find()) {
                  long var26 = Math.max(0L, Long.parseLong(var18.group(1)) - var3);
                  long var28 = Long.parseLong(var18.group(2));
                  String var30 = var18.group(3);
                  if (var22 < 0L) {
                     var22 = var26;
                  }

                  var21.append(var30);
                  var24 = Math.max(var26, var26 + var28);
                  if (var30.endsWith(" ") || var30.matches(".*[\\u3000-\\u9fff\\uac00-\\ud7af].*")) {
                     String var31 = var21.toString().trim();
                     if (!var31.isEmpty()) {
                        var19.add(Lyrics.Word.of(var31, var22, var24));
                     }

                     var21.setLength(0);
                     var22 = -1L;
                  }

                  var20.append(var30);
               }

               String var32 = var21.toString().trim();
               if (!var32.isEmpty()) {
                  var19.add(Lyrics.Word.of(var32, var22, var24));
               }

               String var12;
               if (!(var12 = var20.toString().trim()).isEmpty()
                  && !var19.isEmpty()
                  && !var12.matches(".*[\\u4e00-\\u9fff].*[:：].*")
                  && !var12.matches(
                     "(?i)\\s*(lyrics|lyricist|lyrics by|composer|producer|arranger|written by|mixed by|mastered by|recorded by|backing vocals?|vocals?|music|guitar|bass|drums|piano|strings)\\s*[:：].*"
                  )) {
                  var5.add(new long[]{var14, var14 + var16});
                  var6.add(var12);
                  var7.add(var19);
               }
            }
         }

         return var6.size() < 3 ? null : new Lyrics(var5, var6, true, "netease words", var1, var7);
      } else {
         return null;
      }
   }

   private static String str(JsonObject var0, String var1) {
      return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : "";
   }

   static boolean sameScript(String[] var0, Lyrics var1) {
      String var4 = var0[0] + " " + var0[1];
      int var5 = 0;
      int var6 = 0;

      for (int var3 = 0; var3 < var4.length(); var3++) {
         char var2 = var4.charAt(var3);
         if (Character.isLetter((char)var2)) {
            if (UnicodeScript.of(var2) == UnicodeScript.LATIN) {
               var5++;
            } else {
               var6++;
            }
         }
      }

      if (var5 != 0 && var6 <= var5) {
         int var12 = 0;
         int var11 = 0;

         for (Lyrics.Line var8 : var1.lines) {
            for (int var9 = 0; var9 < var8.text.length(); var9++) {
               char var10 = var8.text.charAt(var9);
               if (Character.isLetter(var10)) {
                  if (UnicodeScript.of(var10) == UnicodeScript.LATIN) {
                     var12++;
                  } else {
                     var11++;
                  }
               }
            }
         }

         return var12 + var11 == 0 || var11 <= (var12 + var11) * 0.5;
      } else {
         return true;
      }
   }

   private static String norm(String var0) {
      String var1 = TitleCleaner.fold(var0).replaceAll("[^\\p{L}\\p{N}]+", "");
      if (var1.isEmpty() && var0 != null) {
         var1 = var0.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
      }

      return var1;
   }

   private static Lyrics fromLrclib(JsonObject var0, long var1) {
      long var4 = durationMsFromSeconds(var0, "duration");
      if (var1 > 0L && var4 > 0L && !isDurationMatch(var1, var4)) {
         return null;
      }

      if (var1 <= 0L && var4 > 0L) {
         var1 = var4;
      }

      long var6 = var4 > 0L ? var4 : var1;
      Lyrics var3;
      if (var0.has("syncedLyrics") && !var0.get("syncedLyrics").isJsonNull() && (var3 = parseLrc(var0.get("syncedLyrics").getAsString(), var1)) != null) {
         return var3.withMatchedDurationMs(var6);
      } else if (var0.has("plainLyrics") && !var0.get("plainLyrics").isJsonNull()) {
         Lyrics var8 = spread(var0.get("plainLyrics").getAsString(), var1, "lrclib");
         return var8 != null ? var8.withMatchedDurationMs(var6) : null;
      } else {
         return null;
      }
   }

   private static long extractLrcOffsetMs(String var0) {
      if (var0 != null && !var0.isBlank()) {
         long var1 = 0L;
         Matcher var3 = OFFSET_TAG.matcher(var0);

         while (var3.find()) {
            try {
               var1 = Long.parseLong(var3.group(1));
            } catch (NumberFormatException var5) {
            }
         }

         return Math.max(-60000L, Math.min(60000L, var1));
      } else {
         return 0L;
      }
   }

   public static Lyrics parseLrc(String var0, long var1) {
      if (var0 != null && !var0.isBlank()) {
         long var3 = extractLrcOffsetMs(var0);
         ArrayList var5 = new ArrayList();
         ArrayList var6 = new ArrayList();
         ArrayList<Object[]> var7 = new ArrayList();

         for (String var11 : var0.split("\\r?\\n")) {
            Matcher var12 = LRC.matcher(var11);
            ArrayList<Long> var13 = new ArrayList();

            int var14;
            for (var14 = 0; var12.find() && var12.start() == var14; var14 = var12.end()) {
               long var15 = Long.parseLong(var12.group(1)) * 60000L + Long.parseLong(var12.group(2)) * 1000L + parseFractionToMs(var12.group(3));
               long var17 = Math.max(0L, var15 - var3);
               var13.add(var17);
            }

            if (!var13.isEmpty()) {
               String var27 = var11.substring(var14);
               String var16 = var27.replaceAll("<\\d{1,3}:\\d{1,2}(?:[.:]\\d+)?>", "").trim();
               List var28 = enhancedWords(var27, var3);

               for (long var19 : var13) {
                  var7.add(new Object[]{var19, var16, var13.size() == 1 ? var28 : null});
               }
            }
         }

         var7.sort((var0x, var1x) -> Long.compare((Long)var0x[0], (Long)var1x[0]));
         ArrayList var21 = new ArrayList();
         boolean var22 = false;

         for (int var23 = 0; var23 < var7.size(); var23++) {
            String var25 = (String)((Object[])var7.get(var23))[1];
            if (!var25.isEmpty() && !var25.equals("♪")) {
               long var26 = (Long)((Object[])var7.get(var23))[0];
               long var24 = var23 + 1 < var7.size() ? (Long)((Object[])var7.get(var23 + 1))[0] : -1L;
               long[] var29;
               if (var24 > var26) {
                  var29 = new long[]{var26, var24};
               } else {
                  var29 = new long[]{var26};
               }

               var5.add(var29);
               var6.add(var25);
               List var30 = (List)((Object[])var7.get(var23))[2];
               if (var30 != null && !var30.isEmpty()) {
                  var22 = true;
                  Lyrics.Word var20 = (Lyrics.Word)var30.get(var30.size() - 1);
                  if (var20.end <= var20.start) {
                     var30.set(
                        var30.size() - 1,
                        Lyrics.Word.of(var20.text, var20.start, var24 > var20.start ? Math.min(var24, var20.start + 1500L) : var20.start + 600L)
                     );
                  }
               }

               var21.add(var30);
            }
         }

         return var6.isEmpty() ? null : new Lyrics(var5, var6, true, "lrclib", var1, var22 ? var21 : null);
      } else {
         return null;
      }
   }

   private static List<Lyrics.Word> enhancedWords(String var0, long var1) {
      Matcher var3 = WORD_TAG.matcher(var0);
      ArrayList var4 = new ArrayList();
      ArrayList var5 = new ArrayList();

      while (var3.find()) {
         long var6 = Long.parseLong(var3.group(1)) * 60000L + Long.parseLong(var3.group(2)) * 1000L + parseFractionToMs(var3.group(3));
         long var8 = Math.max(0L, var6 - var1);
         var4.add(new long[]{var8});
         var5.add(new int[]{var3.start(), var3.end()});
      }

      if (var4.size() < 2) {
         return null;
      }

      ArrayList var20 = new ArrayList();

      for (int var7 = 0; var7 < var4.size(); var7++) {
         int var21 = ((int[])var5.get(var7))[1];
         String var9 = var0.substring(var21, var7 + 1 < var5.size() ? ((int[])var5.get(var7 + 1))[0] : var0.length()).trim();
         if (!var9.isEmpty()) {
            String[] var10 = var9.split("\\s+");
            long var11 = ((long[])var4.get(var7))[0];
            long var13 = var7 + 1 < var4.size() ? ((long[])var4.get(var7 + 1))[0] : var11 + var10.length * 450L;

            for (int var15 = 0; var15 < var10.length; var15++) {
               long var16 = var11 + (var13 - var11) * var15 / var10.length;
               long var18 = var11 + (var13 - var11) * (var15 + 1) / var10.length;
               var20.add(Lyrics.Word.of(var10[var15], var16, var18));
            }
         }
      }

      return var20.isEmpty() ? null : var20;
   }

   public static Lyrics spread(String var0, long var1, String var3) {
      ArrayList var4 = new ArrayList();

      for (String var8 : var0.split("\\r?\\n")) {
         String var9 = var8.trim();
         if (!var9.isEmpty() && !var9.startsWith("[")) {
            var4.add(var9);
         }
      }

      if (var4.isEmpty()) {
         return null;
      }

      long var13 = 9000L;
      long var14 = var1 > 30000L ? var1 - 6000L : var13 + var4.size() * 3600L;
      double var15 = Math.max(1800.0, (double)(var14 - var13) / var4.size());
      ArrayList var11 = new ArrayList();

      for (int var12 = 0; var12 < var4.size(); var12++) {
         var11.add(new long[]{var13 + (long)(var12 * var15)});
      }

      return new Lyrics(var11, var4, false, var3, var1);
   }

   private record DurationCandidate(Lyrics lyrics, long durationMs, double score) {
   }

   private record PairedEntry(Lyrics lyrics, long durationMs, String sourceId, long savedAtMs) {
   }
}
