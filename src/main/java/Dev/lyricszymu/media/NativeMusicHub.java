package Dev.lyricszymu.media;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.lyrics.LyricsFetcher;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_156;

public final class NativeMusicHub {
   public static final int INITIAL_SEARCH_TARGET = 65;
   public static final int MAX_SEARCH_RESULTS = 100;
   private static final int LOAD_MORE_BATCH_TARGET = 25;
   private static final long MAX_YT_DURATION_MS = 900000L;
   private static final long MAX_YT_INSTRUMENTAL_DURATION_MS = 14400000L;
   private static final Pattern INSTRUMENTAL_QUERY_PATTERN = Pattern.compile(
      "(?i)(instrumen|instrumental|instrument|bgm|backsound|back\\s*sound|relax|relaksasi|study|belajar|sleep|tidur|meditat|lofi|lo-fi|ambient|soundtrack|\\bost\\b|orchestra|orkestra|piano|guitar|gitar|violin|biola|sax|cello|flute|suling|seruling|gamelan|angklung|acoustic|akustik|classical|klasik|jazz|cafe|kafe|rain|hujan|white\\s*noise|nature|healing|\\bspa\\b|\\byoga\\b|\\bzen\\b|focus|fokus|nonstop|non-stop|megamix|compilation|kompilasi|full\\s*album|karaoke|minus\\s*one|\\bhour\\b|\\bhours\\b|\\bjam\\b|extended|\\b\\d+\\s*(h|hr|hrs|hour|hours|j|jam|menit)\\b)"
   );
   private static final Pattern NON_STANDARD_VERSION_PATTERN = Pattern.compile(
      "(?i)\\b(dj|remix|rmx|flip|remake|re-make|extended|cover|mashup|bootleg|rework|vip|edit|live|acoustic|akustik|acustico|acústico|karaoke|minus\\s*one|lullaby|music\\s*box|musicbox|8[-\\s]?bit|8bit|16[-\\s]?bit|16bit|sped\\s*up|speed\\s*up|slowed|nightcore|8d|reverb|bass\\s*boosted|loop|lo-fi|lofi|tribute|ringtone|instrumen|instrumental|piano\\s+version|guitar\\s+version|bgm|hour|hours|jam|mix|nonstop|non-stop|compilation|medley|ost|soundtrack)\\b"
   );
   private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36";
   private static final String DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
   private static final byte[] JIOSAAVN_DES_KEY = "38346591".getBytes(StandardCharsets.UTF_8);
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-MusicHub");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService LOAD_MORE_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-MusicHubMore");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService HUB_IO_POOL = Executors.newFixedThreadPool(6, var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-HubIO");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService LYRICS_BG_POOL = Executors.newFixedThreadPool(2, var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-LyricsBG");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService HTTP_CALLBACK_POOL = Executors.newCachedThreadPool(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-HubHttp");
      var1.setDaemon(true);
      return var1;
   });
   private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
      .version(Version.HTTP_2)
      .followRedirects(Redirect.NORMAL)
      .connectTimeout(Duration.ofMillis(4000L))
      .executor(HTTP_CALLBACK_POOL)
      .build();
   private static final long SEARCH_CACHE_TTL_MS = 300000L;
   private static final Map<String, NativeMusicHub.CachedSearch> SEARCH_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, NativeMusicHub.CachedSearch>(32, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, NativeMusicHub.CachedSearch> var1) {
            return this.size() > 24;
         }
      }
   );
   private static final Set<String> LYRICS_IN_FLIGHT = ConcurrentHashMap.newKeySet();
   private static final Set<String> PRE_RESOLVE_IN_FLIGHT = ConcurrentHashMap.newKeySet();
   private static final CopyOnWriteArrayList<NativeAudioPlayer.NativeTrack> SPOTIFY_LIST = new CopyOnWriteArrayList<>();
   private static final CopyOnWriteArrayList<NativeAudioPlayer.NativeTrack> YTM_LIST = new CopyOnWriteArrayList<>();
   private static final CopyOnWriteArrayList<NativeAudioPlayer.NativeTrack> LOCAL_LIST = new CopyOnWriteArrayList<>();
   private static final Object SESSION_LOCK = new Object();
   private static final AtomicLong SPOTIFY_GEN = new AtomicLong(0L);
   private static final AtomicLong YTM_GEN = new AtomicLong(0L);
   private static final AtomicLong PLAY_GEN = new AtomicLong(0L);
   private static final String[] PIPED_MIRRORS = new String[0];
   private static final String[] INVIDIOUS_FALLBACK_HOSTS = new String[0];
   private static volatile NativeMusicHub.SearchSession spotifySession = null;
   private static volatile NativeMusicHub.SearchSession ytmSession = null;
   private static volatile boolean loading = false;
   private static volatile boolean resolvingPlayback = false;
   private static volatile String resolvingTitle = "";
   private static volatile String lastErrorMessage = "";
   private static volatile long lastErrorUntilMs = 0L;
   private static volatile String lastResolveFailureReason = "";
   private static volatile boolean sawHttp403 = false;
   private static volatile boolean sawTimeout = false;
   private static volatile String lastHttpError = "";
   private static volatile boolean lastPlayerWasBotCheck = false;
   private static volatile boolean loadingMoreSpotify = false;
   private static volatile boolean loadingMoreYtm = false;
   private static volatile String status = "";
   private static volatile String lastSpotifyQuery = "";
   private static volatile String lastYtmQuery = "";
   private static volatile String lastLocalQuery = "";
   private static volatile boolean initialLoadedSpotify = false;
   private static volatile boolean initialLoadedYtm = false;
   private static volatile boolean initialLoadedLocal = false;
   private static volatile String cachedSoundCloudClientId = "";
   private static volatile long cachedSoundCloudClientIdAt = 0L;
   private static volatile List<String> cachedInvidiousInstances = List.of();
   private static volatile long cachedInvidiousAt = 0L;
   private static volatile String cachedVisitorData = "";
   private static volatile long cachedVisitorDataAt = 0L;
   private static final ConcurrentHashMap<String, Long> HOST_BREAKER_UNTIL = new ConcurrentHashMap<>();
   public static final String YT_ANDROID_VR_CLIENT_NAME = "ANDROID_VR";
   public static final String YT_ANDROID_VR_CLIENT_VERSION = "1.60.19";
   public static final String YT_ANDROID_VR_CLIENT_ID = "28";
   public static final String YT_ANDROID_VR_UA = "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip";
   private static final Pattern EXPIRE_PARAM_PATTERN = Pattern.compile("(?:[?&]expire=|/expire/)(\\d{9,12})");
   private static final long STREAM_CACHE_DEFAULT_TTL_MS = 3600000L;
   private static final Map<String, NativeMusicHub.CachedStream> STREAM_URL_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, NativeMusicHub.CachedStream>(64, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, NativeMusicHub.CachedStream> var1) {
            return this.size() > 64;
         }
      }
   );
   private static final Pattern FALLBACK_NOISE_BRACKETS = Pattern.compile(
      "(?i)\\s*[\\(\\[\\{【]\\s*(?:official(?:\\s+(?:music\\s*)?(?:video|audio|mv|lyric(?:s)?\\s*(?:video)?|visuali[sz]er|clip|4k|hd|hq|remaster(?:ed)?|version))?|music\\s*video|lyric(?:s)?\\s*video|lyrics?|lirik(?:\\s*lagu)?|audio(?:\\s*only)?|visuali[sz]er|video\\s*clip|clip\\s*officiel|mv|pv|hd|hq|4k|1080p|uhd|cc|sub(?:titled|\\s*[a-z]{2,12})?|[a-z]{2,10}\\s+sub(?:s|titled)?|vietsub|terjemahan|color\\s*coded|explicit|clean(?:\\s*version)?)[^\\)\\]\\}】]*[\\)\\]\\}】]"
   );
   private static final Pattern FALLBACK_TRAILING_NOISE = Pattern.compile(
      "(?i)(?:\\s*[\\-|•/]?\\s*\\b(?:official\\s*(?:music\\s*)?(?:video|audio|mv|lyric(?:s)?\\s*(?:video)?|visuali[sz]er)|music\\s*video|lyric(?:s)?\\s*video|lyrics?|official\\s*mv|audio\\s*only)\\b)+\\s*$"
   );

   public static long extractExpireEpochSec(String var0) {
      if (var0 != null && !var0.isBlank()) {
         Matcher var1 = EXPIRE_PARAM_PATTERN.matcher(var0);
         if (var1.find()) {
            try {
               return Long.parseLong(var1.group(1));
            } catch (NumberFormatException var3) {
            }
         }

         return -1L;
      } else {
         return -1L;
      }
   }

   public static boolean isStreamUrlExpired(String var0) {
      long var1 = extractExpireEpochSec(var0);
      if (var1 <= 0L) {
         return false;
      }

      long var3 = System.currentTimeMillis() / 1000L;
      return var3 >= var1 - 60L;
   }

   private static String trackStreamCacheKey(NativeAudioPlayer.NativeTrack var0) {
      return var0 == null ? "" : (var0.id + "|" + var0.artist + "|" + var0.title).toLowerCase(Locale.ROOT).trim();
   }

   private static NativeMusicHub.CachedStream getValidCachedStream(NativeAudioPlayer.NativeTrack var0) {
      String var1 = trackStreamCacheKey(var0);
      if (var1.isEmpty()) {
         return null;
      }

      NativeMusicHub.CachedStream var2 = STREAM_URL_CACHE.get(var1);
      if (var2 == null) {
         return null;
      }

      long var3 = System.currentTimeMillis();
      long var5 = var3 / 1000L;
      boolean var7 = var2.expireEpochSec > 0L && var5 >= var2.expireEpochSec - 60L
         || isStreamUrlExpired(var2.url)
         || var2.expireEpochSec <= 0L && var3 - var2.cachedAtMs > 3600000L;
      boolean var8 = var0.rejectedStreamUrls.contains(var2.url)
         || !var2.videoId.isEmpty() && var0.failedIds.contains(var2.videoId)
         || isDeprecatedPreviewUrl(var2.url);
      if (!var7 && !var8) {
         return var2;
      }

      STREAM_URL_CACHE.remove(var1);
      return null;
   }

   private static void putCachedStream(NativeAudioPlayer.NativeTrack var0, String var1, String var2, String var3, String var4, long var5) {
      if (var0 != null && var1 != null && !var1.isBlank() && !isDeprecatedPreviewUrl(var1) && !isStreamUrlExpired(var1)) {
         String var7 = trackStreamCacheKey(var0);
         if (!var7.isEmpty()) {
            long var8 = extractExpireEpochSec(var1);
            STREAM_URL_CACHE.put(
               var7,
               new NativeMusicHub.CachedStream(
                  var1, var2 == null ? "" : var2, var3 == null ? "" : var3, var4 == null ? "" : var4, var5, System.currentTimeMillis(), var8
               )
            );
         }
      }
   }

   public static void invalidateFailedStream(NativeAudioPlayer.NativeTrack var0, String var1, String var2) {
      if (var1 != null && !var1.isBlank()) {
         synchronized (STREAM_URL_CACHE) {
            STREAM_URL_CACHE.entrySet().removeIf(var1x -> var1x.getValue() != null && var1.equals(var1x.getValue().url));
         }
      }

      if (var0 != null) {
         String var7 = trackStreamCacheKey(var0);
         if (!var7.isEmpty()) {
            STREAM_URL_CACHE.remove(var7);
         }

         if (var1 != null && !var1.isBlank()) {
            var0.rejectedStreamUrls.add(var1);
         }

         if (var2 != null && !var2.isBlank()) {
            var0.failedIds.add(var2);
         }

         if (var0.activeStreamVideoId != null && !var0.activeStreamVideoId.isBlank()) {
            var0.failedIds.add(var0.activeStreamVideoId);
         }

         boolean var4 = "youtube".equals(var0.activeStreamProvider) || var1 != null && (var1.contains("googlevideo.com") || var1.contains("youtube.com"));
         if (var4 && var0.ytVideoId != null && !var0.ytVideoId.isBlank()) {
            var0.failedIds.add(var0.ytVideoId);
         }

         if ("zymu".equals(var0.activeStreamProvider) && var0.id != null && var0.id.startsWith("ne-")) {
            String var5 = var0.id.substring(3).trim();
            if (!var5.isEmpty()) {
               var0.failedIds.add(var5);
            }
         }

         var0.streamUrl = "";
         var0.streamUserAgent = "";
         var0.streamResolvedByHub = false;
         var0.activeStreamVideoId = "";
         var0.activeStreamProvider = "";
         if (var1 != null && var1.equals(var0.backupStreamUrl)) {
            var0.backupStreamUrl = "";
            var0.backupStreamUserAgent = "";
            var0.backupStreamProvider = "";
         }
      }
   }

   private static String extractHost(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            String var1 = URI.create(var0).getHost();
            return var1 == null ? "" : var1.toLowerCase(Locale.ROOT);
         } catch (Throwable var2) {
            return "";
         }
      } else {
         return "";
      }
   }

   private static boolean isHostTripped(String var0) {
      String var1 = extractHost(var0);
      if (var1.isEmpty()) {
         return false;
      }

      Long var2 = HOST_BREAKER_UNTIL.get(var1);
      if (var2 == null) {
         return false;
      }

      if (System.currentTimeMillis() < var2) {
         return true;
      }

      HOST_BREAKER_UNTIL.remove(var1, var2);
      return false;
   }

   private static void tripHostBreaker(String var0, long var1, String var3) {
      String var4 = extractHost(var0);
      if (!var4.isEmpty()) {
         long var5 = System.currentTimeMillis();
         long var7 = var5 + Math.max(15000L, var1);
         Long var9 = HOST_BREAKER_UNTIL.put(var4, var7);
         if (var9 == null || var9 < var5) {
            LyricsZymu.LOG.warn("[LyricsZymu-Music] Circuit breaker aktif untuk {} selama {}s ({})", new Object[]{var4, var1 / 1000L, var3});
         }
      }
   }

   public static boolean isInstrumentalOrLongQuery(String var0) {
      return var0 != null && !var0.isBlank() && INSTRUMENTAL_QUERY_PATTERN.matcher(var0).find();
   }

   public static long maxYoutubeDurationMs(String var0) {
      return isInstrumentalOrLongQuery(var0) ? 14400000L : 900000L;
   }

   public static boolean isNonStandardMusicVersion(String var0) {
      return var0 != null && !var0.isBlank() && NON_STANDARD_VERSION_PATTERN.matcher(var0).find();
   }

   private static String normalizeKeywordText(String var0) {
      return SongMatchScorer.normalizeKeywordText(var0);
   }

   private static boolean hasDisallowedStrictAlt(String var0, String var1, String var2, String var3) {
      return SongMatchScorer.hasDisallowedDerivative(var0, var1, "", var2, var3);
   }

   private static boolean hasDisallowedStrictAlt(String var0, String var1, String var2, String var3, String var4) {
      return SongMatchScorer.hasDisallowedDerivative(var0, var1, var2, var3, var4);
   }

   private static boolean isAllowedCatalogResult(String var0, NativeAudioPlayer.NativeTrack var1) {
      if (var1 == null || var1.title == null || var1.title.isBlank()) {
         return false;
      } else {
         return var0 != null && !var0.isBlank() ? !SongMatchScorer.hasDisallowedDerivative(var0, "", var0, var1.title, var1.artist) : true;
      }
   }

   private static boolean isGenericArtistLabel(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
         return var1.isEmpty()
            || var1.equals("youtube")
            || var1.equals("youtube music")
            || var1.equals("spotify")
            || var1.equals("unknown")
            || var1.equals("unknown artist")
            || var1.equals("various artists")
            || var1.equals("various")
            || var1.equals("topic")
            || var1.equals("vevo")
            || var1.equals("official")
            || var1.equals("lyrics")
            || var1.equals("lyric video")
            || var1.equals("ncs")
            || var1.equals("nocopyrightsounds")
            || var1.equals("trap nation")
            || var1.equals("chill nation")
            || var1.equals("bass nation")
            || var1.equals("cloudkid")
            || var1.equals("mrsuicidesheep")
            || var1.equals("unique vibes")
            || var1.equals("the vibe guide")
            || var1.startsWith("7clouds");
      } else {
         return true;
      }
   }

   private static boolean isPublisherOrLabelArtist(String var0) {
      if (var0 == null || var0.isBlank()) {
         return true;
      }

      if (isGenericArtistLabel(var0)) {
         return true;
      }

      String var1 = var0.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
      return var1.contains("warner music")
         || var1.contains("sony music")
         || var1.contains("universal music")
         || var1.contains("atlantic records")
         || var1.contains("columbia records")
         || var1.contains("republic records")
         || var1.endsWith(" records")
         || var1.endsWith(" entertainment")
         || var1.endsWith(" music thailand")
         || var1.endsWith(" music indonesia")
         || var1.endsWith(" music japan")
         || var1.endsWith(" music korea")
         || var1.endsWith(" channel")
         || var1.contains("lyrics")
         || var1.contains("sub");
   }

   private static String[] sanitizeMetadataForFallback(String var0, String var1) {
      String var2 = var0 == null ? "" : var0.trim();
      var2 = var2.replaceAll("(?i)\\s*[-–—]\\s*topic$", "").replaceAll("(?i)\\s*vevo$", "").replaceAll("(?i)\\s*official(\\s*(channel|music))?$", "").trim();
      if (isGenericArtistLabel(var2)) {
         var2 = "";
      }

      String var3 = var1 == null ? "" : var1.trim();
      var3 = var3.replaceFirst("^\\(\\d+\\)\\s*", "");
      var3 = var3.replaceAll("\\s*\\|\\s*.*$", "");
      var3 = FALLBACK_NOISE_BRACKETS.matcher(var3).replaceAll(" ");
      var3 = FALLBACK_TRAILING_NOISE.matcher(var3).replaceAll(" ");
      var3 = var3.replaceAll("\\s{2,}", " ").replaceAll("\\s+[-–—|]\\s*$", "").trim();

      for (int var4 = 0; var4 < 2; var4++) {
         boolean var5 = false;

         for (String var9 : new String[]{" - ", " – ", " — "}) {
            int var10 = var3.indexOf(var9);
            if (var10 > 0 && var10 + var9.length() < var3.length()) {
               String var11 = var3.substring(0, var10).trim();
               String var12 = var3.substring(var10 + var9.length()).trim();
               if (!var12.isEmpty()) {
                  if (var2.isEmpty() || isPublisherOrLabelArtist(var2)) {
                     if (!isGenericArtistLabel(var11) && !isNonStandardMusicVersion(var11)) {
                        var2 = var11;
                     } else if (isPublisherOrLabelArtist(var2)) {
                        var2 = "";
                     }

                     var3 = var12;
                     var5 = true;
                     break;
                  }

                  String var13 = normalizeWords(TitleCleaner.fold(var11));
                  String var14 = normalizeWords(TitleCleaner.fold(var2));
                  boolean var15 = !var13.isEmpty()
                     && !var14.isEmpty()
                     && (var13.equals(var14) || var13.replace(" ", "").equals(var14.replace(" ", "")) || var14.contains(var13) || var13.contains(var14));
                  if (var15) {
                     if (var11.contains(" ") && !var2.contains(" ")) {
                        var2 = var11;
                     }

                     var3 = var12;
                     var5 = true;
                     break;
                  }
               }
            }
         }

         if (!var5) {
            break;
         }
      }

      var3 = FALLBACK_TRAILING_NOISE.matcher(var3).replaceAll(" ").replaceAll("\\s{2,}", " ").replaceAll("\\s+[-–—|]\\s*$", "").trim();
      if (var3.isEmpty() && var1 != null && !var1.isBlank()) {
         var3 = TitleCleaner.clean(var1);
      }

      return new String[]{var2, var3};
   }

   private static String extractEffectiveTargetArtist(String var0, String var1) {
      String[] var2 = sanitizeMetadataForFallback(var0, var1);
      if (!var2[0].isEmpty()) {
         return var2[0];
      }

      if (!isGenericArtistLabel(var0)) {
         return var0.trim();
      }

      if (var1 != null && !var1.isBlank()) {
         String[] var3 = TitleCleaner.splitYoutube(var1, var0 == null ? "" : var0);
         if (var3 != null && var3.length > 0 && !isGenericArtistLabel(var3[0])) {
            return var3[0].trim();
         }
      }

      return "";
   }

   private static int levenshteinDistance(String var0, String var1) {
      int var2 = var0.length();
      int var3 = var1.length();
      if (var2 == 0) {
         return var3;
      }

      if (var3 == 0) {
         return var2;
      }

      int[] var4 = new int[var3 + 1];
      int[] var5 = new int[var3 + 1];
      int var6 = 0;

      while (var6 <= var3) {
         var4[var6] = var6++;
      }

      for (int var10 = 1; var10 <= var2; var10++) {
         var5[0] = var10;
         char var7 = var0.charAt(var10 - 1);

         for (int var8 = 1; var8 <= var3; var8++) {
            int var9 = var7 == var1.charAt(var8 - 1) ? 0 : 1;
            var5[var8] = Math.min(Math.min(var5[var8 - 1] + 1, var4[var8] + 1), var4[var8 - 1] + var9);
         }

         int[] var11 = var4;
         var4 = var5;
         var5 = var11;
      }

      return var4[var3];
   }

   private static double pairArtistSimilarity(String var0, String var1) {
      String var2 = normalizeWords(TitleCleaner.fold(var0));
      String var3 = normalizeWords(TitleCleaner.fold(var1));
      if (!var2.isEmpty() && !var3.isEmpty()) {
         if (var2.equals(var3)) {
            return 1.0;
         }

         String var4 = var2.replace(" ", "");
         String var5 = var3.replace(" ", "");
         if (var4.equals(var5)) {
            return 0.98;
         }

         int var6 = Math.max(var2.length(), var3.length());
         double var7 = var6 > 0 ? 1.0 - (double)levenshteinDistance(var2, var3) / var6 : 0.0;
         String[] var9 = var2.split("\\s+");
         String[] var10 = var3.split("\\s+");
         HashSet<String> var11 = new HashSet<>(Arrays.asList(var9));
         HashSet var12 = new HashSet<>(Arrays.asList(var10));
         int var13 = 0;

         for (String var15 : var11) {
            if (!var15.isEmpty() && var12.contains(var15)) {
               var13++;
            }
         }

         int var17 = var11.size() + var12.size() - var13;
         double var18 = var17 > 0 ? (double)var13 / var17 : 0.0;
         return Math.max(var7, var18);
      } else {
         return 0.0;
      }
   }

   private static double artistSimilarity(String var0, String var1) {
      if (!isGenericArtistLabel(var0) && !isGenericArtistLabel(var1)) {
         double var2 = pairArtistSimilarity(var0, var1);
         String[] var4 = var0.split("(?i)\\s*(?:,|&|/|;|\\bfeat\\.?\\b|\\bft\\.?\\b|\\bx\\b)\\s*");
         String[] var5 = var1.split("(?i)\\s*(?:,|&|/|;|\\bfeat\\.?\\b|\\bft\\.?\\b|\\bx\\b)\\s*");

         for (String var9 : var4) {
            if (var9 != null && !var9.isBlank()) {
               for (String var13 : var5) {
                  if (var13 != null && !var13.isBlank()) {
                     var2 = Math.max(var2, pairArtistSimilarity(var9, var13));
                  }
               }
            }
         }

         return var2;
      } else {
         return 0.0;
      }
   }

   private NativeMusicHub() {
   }

   public static boolean loading() {
      return loading;
   }

   public static boolean isResolvingPlayback() {
      return resolvingPlayback;
   }

   public static String resolvingTitle() {
      return resolvingTitle;
   }

   public static String lastErrorMessage() {
      return System.currentTimeMillis() < lastErrorUntilMs ? lastErrorMessage : "";
   }

   public static String lastFailureSummary() {
      if (sawHttp403 && sawTimeout) {
         return "HTTP 403 / Timeout";
      } else if (sawHttp403) {
         return "HTTP 403";
      } else if (sawTimeout) {
         return "Timeout";
      } else if (lastHttpError != null && !lastHttpError.isBlank()) {
         return lastHttpError;
      } else {
         return lastResolveFailureReason == null ? "" : lastResolveFailureReason;
      }
   }

   private static void resetFailureTracking() {
      sawHttp403 = false;
      sawTimeout = false;
      lastHttpError = "";
      lastResolveFailureReason = "";
      lastPlayerWasBotCheck = false;
   }

   private static void recordHttpFailure(int var0) {
      if (var0 == 400 || var0 == 403) {
         sawHttp403 = true;
      }

      lastHttpError = "HTTP " + var0;
      lastResolveFailureReason = lastFailureSummary();
   }

   private static void recordExceptionFailure(Throwable var0) {
      if (var0 != null) {
         String var1 = var0.getMessage() != null ? var0.getMessage().toLowerCase(Locale.ROOT) : "";
         if (var0 instanceof SocketTimeoutException || var0 instanceof HttpTimeoutException || var1.contains("timed out") || var1.contains("timeout")) {
            sawTimeout = true;
         } else if (lastHttpError.isEmpty()) {
            lastHttpError = var0.getClass().getSimpleName();
         }
      }

      lastResolveFailureReason = lastFailureSummary();
   }

   public static void reportPlaybackError(String var0) {
      String var1 = var0 != null && !var0.isBlank() ? var0.trim() : "Stream tidak tersedia";
      lastErrorMessage = var1.startsWith("Gagal") ? var1 : "Gagal stream (" + var1 + ")";
      lastErrorUntilMs = System.currentTimeMillis() + 8500L;
      status = lastErrorMessage;
   }

   public static boolean loadingMore(NativeMusicHub.Channel var0) {
      if (var0 == NativeMusicHub.Channel.SPOTIFY) {
         return loadingMoreSpotify;
      } else {
         return var0 == NativeMusicHub.Channel.YTMUSIC ? loadingMoreYtm : false;
      }
   }

   public static boolean hasMore(NativeMusicHub.Channel var0) {
      if (var0 == NativeMusicHub.Channel.SPOTIFY) {
         NativeMusicHub.SearchSession var2 = spotifySession;
         return var2 != null && var2.hasMore && SPOTIFY_LIST.size() < 100;
      }

      if (var0 != NativeMusicHub.Channel.YTMUSIC) {
         return false;
      }

      NativeMusicHub.SearchSession var1 = ytmSession;
      return var1 != null && var1.hasMore && YTM_LIST.size() < 100;
   }

   public static String status() {
      if (resolvingPlayback) {
         return "Memuat audio...";
      }

      String var0 = NativeAudioPlayer.get().statusMessage();
      if (NativeAudioPlayer.get().isActive() && var0 != null && !var0.isBlank()) {
         return var0;
      }

      String var1 = lastErrorMessage();
      return !var1.isEmpty() ? var1 : status;
   }

   public static List<NativeAudioPlayer.NativeTrack> tracks(NativeMusicHub.Channel var0) {
      if (var0 == NativeMusicHub.Channel.YTMUSIC) {
         return YTM_LIST;
      } else {
         return var0 == NativeMusicHub.Channel.LOCAL ? LOCAL_LIST : SPOTIFY_LIST;
      }
   }

   public static void ensureInitial(NativeMusicHub.Channel var0, Runnable var1) {
      if (var0 == NativeMusicHub.Channel.SPOTIFY) {
         if (!initialLoadedSpotify) {
            initialLoadedSpotify = true;
            search(NativeMusicHub.Channel.SPOTIFY, "", var1);
         }
      } else if (var0 == NativeMusicHub.Channel.YTMUSIC) {
         if (!initialLoadedYtm) {
            initialLoadedYtm = true;
            search(NativeMusicHub.Channel.YTMUSIC, "", var1);
         }
      } else if (var0 == NativeMusicHub.Channel.LOCAL && !initialLoadedLocal) {
         initialLoadedLocal = true;
         search(NativeMusicHub.Channel.LOCAL, "", var1);
      }
   }

   public static void search(NativeMusicHub.Channel var0, String var1, Runnable var2) {
      String var3 = var1 == null ? "" : var1.trim();
      loading = true;
      if (var0 == NativeMusicHub.Channel.SPOTIFY) {
         SPOTIFY_GEN.incrementAndGet();
         loadingMoreSpotify = false;
      } else if (var0 == NativeMusicHub.Channel.YTMUSIC) {
         YTM_GEN.incrementAndGet();
         loadingMoreYtm = false;
      }

      status = var3.isEmpty() ? "Memuat " + var0.label + "..." : "Mencari di " + var0.label + ": " + var3;
      EXEC.submit(() -> {
         try {
            List var3x;
            if (var0 == NativeMusicHub.Channel.SPOTIFY) {
               long var4 = SPOTIFY_GEN.get();
               lastSpotifyQuery = var3;
               String var6 = "SPOTIFY|" + var3.toLowerCase(Locale.ROOT);
               NativeMusicHub.CachedSearch var7 = getCachedSearch(var6);
               if (var7 != null) {
                  var3x = new ArrayList<>(var7.tracks);
                  synchronized (SESSION_LOCK) {
                     if (var4 == SPOTIFY_GEN.get()) {
                        SPOTIFY_LIST.clear();
                        SPOTIFY_LIST.addAll(var3x);
                        spotifySession = new NativeMusicHub.SearchSession(var7.session, var4);
                     }
                  }
               } else {
                  NativeMusicHub.SearchSession var30 = new NativeMusicHub.SearchSession(var4, var3);
                  var3x = fetchSpotifyCatalogSession(var30, 65);
                  if (!var3x.isEmpty()) {
                     putCachedSearch(var6, var3x, var30);
                  }

                  synchronized (SESSION_LOCK) {
                     if (var4 == SPOTIFY_GEN.get()) {
                        SPOTIFY_LIST.clear();
                        SPOTIFY_LIST.addAll(var3x);
                        spotifySession = var30;
                     }
                  }
               }
            } else if (var0 == NativeMusicHub.Channel.YTMUSIC) {
               long var27 = YTM_GEN.get();
               lastYtmQuery = var3;
               String var28 = var3.isEmpty() ? "official audio top hits" : var3;
               String var29 = "YTMUSIC|" + var28.toLowerCase(Locale.ROOT);
               NativeMusicHub.CachedSearch var31 = getCachedSearch(var29);
               if (var31 != null) {
                  var3x = new ArrayList<>(var31.tracks);
                  synchronized (SESSION_LOCK) {
                     if (var27 == YTM_GEN.get()) {
                        YTM_LIST.clear();
                        YTM_LIST.addAll(var3x);
                        ytmSession = new NativeMusicHub.SearchSession(var31.session, var27);
                     }
                  }
               } else {
                  NativeMusicHub.SearchSession var33 = new NativeMusicHub.SearchSession(var27, var28);
                  var3x = fetchYoutubeMusicSession(var33, 65);
                  if (!var3x.isEmpty()) {
                     putCachedSearch(var29, var3x, var33);
                  }

                  synchronized (SESSION_LOCK) {
                     if (var27 == YTM_GEN.get()) {
                        YTM_LIST.clear();
                        YTM_LIST.addAll(var3x);
                        ytmSession = var33;
                     }
                  }
               }
            } else {
               lastLocalQuery = var3;
               var3x = scanLocalMusic(var3);
               LOCAL_LIST.clear();
               LOCAL_LIST.addAll(var3x);
            }

            status = var3x.isEmpty() ? "Tidak ada hasil di " + var0.label : "Menampilkan " + var3x.size() + " lagu di " + var0.label;
         } catch (Throwable var25) {
            LyricsZymu.LOG.warn("[LyricsZymu] MusicHub search error: {}", var25.toString());
            status = "Gagal memuat " + var0.label + ": " + var25.getMessage();
         } finally {
            loading = false;
            if (var2 != null) {
               var2.run();
            }
         }
      });
   }

   public static void loadMore(NativeMusicHub.Channel var0, Runnable var1) {
      if (var0 != NativeMusicHub.Channel.LOCAL && !loading) {
         NativeMusicHub.SearchSession var2;
         if (var0 == NativeMusicHub.Channel.SPOTIFY) {
            var2 = spotifySession;
            if (var2 == null || !var2.hasMore || loadingMoreSpotify || SPOTIFY_LIST.size() >= 100) {
               return;
            }

            loadingMoreSpotify = true;
         } else {
            var2 = ytmSession;
            if (var2 == null || !var2.hasMore || loadingMoreYtm || YTM_LIST.size() >= 100) {
               return;
            }

            loadingMoreYtm = true;
         }

         LOAD_MORE_EXEC.submit(() -> {
            try {
               if (var0 == NativeMusicHub.Channel.SPOTIFY) {
                  if (var2.generation != SPOTIFY_GEN.get()) {
                     return;
                  }

                  int var20 = SPOTIFY_LIST.size();
                  int var21 = Math.min(100 - var20, 25);
                  if (var21 > 0) {
                     List var22 = fetchSpotifyCatalogMore(var2, var21);
                     synchronized (SESSION_LOCK) {
                        int var24;
                        if (var2.generation == SPOTIFY_GEN.get() && !var22.isEmpty() && (var24 = 100 - SPOTIFY_LIST.size()) > 0) {
                           SPOTIFY_LIST.addAll(var22.size() > var24 ? var22.subList(0, var24) : var22);
                        }

                        if (SPOTIFY_LIST.size() >= 100) {
                           var2.hasMore = false;
                        }
                     }

                     if (!var22.isEmpty() && var2.generation == SPOTIFY_GEN.get()) {
                        status = "Menampilkan " + SPOTIFY_LIST.size() + " lagu di " + var0.label;
                     }

                     return;
                  }

                  var2.hasMore = false;
                  return;
               }

               if (var0 != NativeMusicHub.Channel.YTMUSIC) {
                  return;
               }

               if (var2.generation != YTM_GEN.get()) {
                  return;
               }

               int var3 = YTM_LIST.size();
               int var4 = Math.min(100 - var3, 25);
               if (var4 <= 0) {
                  var2.hasMore = false;
                  return;
               }

               List var5 = fetchYoutubeMusicMore(var2, var4);
               synchronized (SESSION_LOCK) {
                  int var8;
                  if (var2.generation == YTM_GEN.get() && !var5.isEmpty() && (var8 = 100 - YTM_LIST.size()) > 0) {
                     YTM_LIST.addAll(var5.size() > var8 ? var5.subList(0, var8) : var5);
                  }

                  if (YTM_LIST.size() >= 100) {
                     var2.hasMore = false;
                  }
               }

               if (!var5.isEmpty() && var2.generation == YTM_GEN.get()) {
                  status = "Menampilkan " + YTM_LIST.size() + " lagu di " + var0.label;
               }
            } catch (Throwable var18) {
               LyricsZymu.LOG.warn("[LyricsZymu] MusicHub loadMore error: {}", var18.toString());
               return;
            } finally {
               if (var0 == NativeMusicHub.Channel.SPOTIFY) {
                  loadingMoreSpotify = false;
               } else {
                  loadingMoreYtm = false;
               }

               if (var1 != null) {
                  var1.run();
               }
            }
         });
      }
   }

   public static String lastQuery(NativeMusicHub.Channel var0) {
      if (var0 == NativeMusicHub.Channel.YTMUSIC) {
         return lastYtmQuery;
      } else {
         return var0 == NativeMusicHub.Channel.LOCAL ? lastLocalQuery : lastSpotifyQuery;
      }
   }

   private static boolean isPlayCancelled(long var0) {
      return var0 > 0L && var0 != PLAY_GEN.get();
   }

   private static boolean isCancelled(long var0, long var2) {
      return isPlayCancelled(var0) ? true : var2 > 0L && !NativeAudioPlayer.get().isGenerationActive(var2);
   }

   public static void play(NativeAudioPlayer.NativeTrack var0, NativeMusicHub.Channel var1) {
      if (var0 != null) {
         if (var1 == NativeMusicHub.Channel.SPOTIFY && SpotifyWeb.connected() && !var0.spotifyUri.isEmpty()) {
            SpotifyWeb.playItem(new SpotifyWeb.Item("track", var0.spotifyUri, var0.id, var0.title, var0.artist, var0.durationMs), null);
         }

         long var2 = PLAY_GEN.incrementAndGet();
         ArrayList var4 = new ArrayList<>(tracks(var1));
         resolvingPlayback = true;
         resolvingTitle = var0.title;
         lastErrorMessage = "";
         lastErrorUntilMs = 0L;
         resetFailureTracking();
         status = "Memuat audio...";
         long var5 = NativeAudioPlayer.get().beginLoadingTrack(var0, var4);
         MediaManager.get().resync();
         LyricsZymu.LOG
            .info(
               "[LyricsZymu-Music] Memilih langsung '{}' - '{}' (platform={}, ytVideoId={}), mulai memuat audio di background...",
               new Object[]{var0.title, var0.artist, var0.platform, var0.ytVideoId}
            );
         HUB_IO_POOL.submit(
            () -> {
               try {
                  boolean var5x = resolvePlayableStreamUrl(var0, var2, var5);
                  if (isCancelled(var2, var5)) {
                     return;
                  }

                  if (var5x) {
                     var0.streamResolvedByHub = true;
                     resolvingPlayback = false;
                     resolvingTitle = "";
                     LyricsZymu.LOG
                        .info(
                           "[LyricsZymu-Music] Stream terbuka '{}' [provider={}] -> {}",
                           new Object[]{var0.title, var0.activeStreamProvider, var0.localPath != null ? var0.localPath.toString() : var0.streamUrl}
                        );
                     NativeAudioPlayer.get().startResolvedTrackPlayback(var0, var5);
                     MediaManager.get().resync();
                  } else {
                     String var9 = lastFailureSummary();
                     if (var9 == null || var9.isBlank()) {
                        var9 = "Stream audio tidak tersedia";
                     }

                     String var10 = var9.startsWith("Gagal") ? var9 : "Gagal stream (" + var9 + ")";
                     resolvingPlayback = false;
                     resolvingTitle = "";
                     NativeAudioPlayer.get().failLoadingTrack(var5, var10);
                     reportPlaybackError(var10);
                     MediaManager.get().resync();
                     LyricsZymu.LOG.warn("[LyricsZymu-Music] Gagal stream '{}' ({})", new Object[]{var0.title, var9});
                  }
               } catch (Throwable var8) {
                  if (!isCancelled(var2, var5)) {
                     String var6 = var8.getMessage() != null && !var8.getMessage().isBlank() ? var8.getMessage() : var8.getClass().getSimpleName();
                     String var7 = var6.startsWith("Gagal") ? var6 : "Gagal stream (" + var6 + ")";
                     resolvingPlayback = false;
                     resolvingTitle = "";
                     NativeAudioPlayer.get().failLoadingTrack(var5, var7);
                     reportPlaybackError(var7);
                     MediaManager.get().resync();
                     LyricsZymu.LOG.warn("[LyricsZymu-Music] Exception saat memutar '{}': {}", new Object[]{var0.title, var7, var8});
                  }
               }
            }
         );
      }
   }

   public static void playRequestTrack(NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null) {
         long var1 = PLAY_GEN.incrementAndGet();
         List var3 = Collections.singletonList(var0);
         resolvingPlayback = true;
         resolvingTitle = var0.title;
         lastErrorMessage = "";
         lastErrorUntilMs = 0L;
         resetFailureTracking();
         status = "Memuat audio...";
         long var4 = NativeAudioPlayer.get().beginLoadingTrack(var0, var3);
         MediaManager.get().resync();
         LyricsZymu.LOG
            .info(
               "[LyricsZymu-Music] Memutar request !sr '{}' - '{}' (platform={}, ytVideoId={})",
               new Object[]{var0.title, var0.artist, var0.platform, var0.ytVideoId}
            );
         HUB_IO_POOL.submit(() -> {
            try {
               boolean var5 = resolvePlayableStreamUrl(var0, var1, var4);
               if (isCancelled(var1, var4)) {
                  return;
               }

               if (var5) {
                  var0.streamResolvedByHub = true;
                  resolvingPlayback = false;
                  resolvingTitle = "";
                  NativeAudioPlayer.get().startResolvedTrackPlayback(var0, var4);
                  MediaManager.get().resync();
               } else {
                  String var9 = lastFailureSummary();
                  if (var9 == null || var9.isBlank()) {
                     var9 = "Stream audio tidak tersedia";
                  }

                  String var10 = var9.startsWith("Gagal") ? var9 : "Gagal stream (" + var9 + ")";
                  resolvingPlayback = false;
                  resolvingTitle = "";
                  NativeAudioPlayer.get().failLoadingTrack(var4, var10);
                  reportPlaybackError(var10);
                  MediaManager.get().resync();
                  LyricsZymu.LOG.warn("[LyricsZymu-Music] Gagal stream request !sr '{}' ({})", new Object[]{var0.title, var9});
               }
            } catch (Throwable var8) {
               if (!isCancelled(var1, var4)) {
                  String var6 = var8.getMessage() != null && !var8.getMessage().isBlank() ? var8.getMessage() : var8.getClass().getSimpleName();
                  String var7 = var6.startsWith("Gagal") ? var6 : "Gagal stream (" + var6 + ")";
                  resolvingPlayback = false;
                  resolvingTitle = "";
                  NativeAudioPlayer.get().failLoadingTrack(var4, var7);
                  reportPlaybackError(var7);
                  MediaManager.get().resync();
                  LyricsZymu.LOG.warn("[LyricsZymu-Music] Exception saat memutar request !sr '{}': {}", new Object[]{var0.title, var7, var8});
               }
            }
         });
      }
   }

   public static boolean resolvePlayableStreamUrl(NativeAudioPlayer.NativeTrack var0) {
      return resolvePlayableStreamUrl(var0, 0L, 0L);
   }

   public static boolean resolvePlayableStreamUrl(NativeAudioPlayer.NativeTrack var0, long var1) {
      return resolvePlayableStreamUrl(var0, var1, 0L);
   }

   public static boolean resolvePlayableStreamUrl(NativeAudioPlayer.NativeTrack var0, long var1, long var3) {
      if (var0 != null && !isCancelled(var1, var3)) {
         if (var0.localPath != null && Files.exists(var0.localPath)) {
            var0.preview = false;
            return true;
         }

         Path var5 = findLocalMatch(var0.artist, var0.title);
         if (var5 != null) {
            var0.localPath = var5;
            var0.streamUrl = var5.toUri().toString();
            var0.preview = false;
            return true;
         }

         if (isCancelled(var1, var3)) {
            return false;
         }

         String var6 = var0.streamUrl == null ? "" : var0.streamUrl.trim();
         if (!var6.isEmpty() && isStreamUrlExpired(var6)) {
            LyricsZymu.LOG.info("[LyricsZymu-Music] URL awal '{}' kadaluarsa (expire), buang dari cache...", var0.title);
            invalidateFailedStream(var0, var6, var0.activeStreamVideoId);
            var6 = "";
         }

         if (!var6.isEmpty() && !isDeprecatedPreviewUrl(var6) && !var0.rejectedStreamUrls.contains(var6)) {
            if (probeAudioStream(var6, var0.streamUserAgent)) {
               ensurePairedLyricsAsync(var0);
               preResolveBackupStreamAsync(var0, var1, var3);
               return true;
            }

            LyricsZymu.LOG.warn("[LyricsZymu-Music] Stream awal gagal probe untuk '{}', clear url={}", new Object[]{var0.title, var6});
            invalidateFailedStream(var0, var6, var0.activeStreamVideoId);
         }

         if (isCancelled(var1, var3)) {
            return false;
         }

         NativeMusicHub.CachedStream var7 = getValidCachedStream(var0);
         if (var7 != null && probeAudioStream(var7.url, var7.userAgent)) {
            var0.streamUrl = var7.url;
            var0.streamUserAgent = var7.userAgent;
            var0.activeStreamVideoId = var7.videoId;
            var0.activeStreamProvider = var7.provider;
            var0.preview = false;
            if (var7.durationMs > 0L && var0.durationMs <= 0L) {
               var0.durationMs = var7.durationMs;
            }

            ensurePairedLyricsAsync(var0);
            preResolveBackupStreamAsync(var0, var1, var3);
            return true;
         } else {
            if (isCancelled(var1, var3)) {
               return false;
            }

            resolveFullAudioInternal(var0, var1, var3);
            if (isCancelled(var1, var3)) {
               return false;
            }

            if (var0.localPath != null && Files.exists(var0.localPath)) {
               return true;
            }

            String var8 = var0.streamUrl == null ? "" : var0.streamUrl.trim();
            if (!var8.isEmpty() && !isDeprecatedPreviewUrl(var8) && !isStreamUrlExpired(var8)) {
               if (probeAudioStream(var8, var0.streamUserAgent)) {
                  ensurePairedLyricsAsync(var0);
                  preResolveBackupStreamAsync(var0, var1, var3);
                  return true;
               }

               invalidateFailedStream(var0, var8, var0.activeStreamVideoId);
            }

            if (isCancelled(var1, var3)) {
               return false;
            } else {
               String var9 = resolveFallbackAudioUrlInternal(var0.artist, var0.title, var0, var1, var3);
               if (isCancelled(var1, var3)) {
                  return false;
               } else if (var9 != null && !var9.isBlank() && !isStreamUrlExpired(var9) && probeAudioStream(var9, var0.streamUserAgent)) {
                  var0.streamUrl = var9;
                  ensurePairedLyricsAsync(var0);
                  preResolveBackupStreamAsync(var0, var1, var3);
                  return true;
               } else {
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   public static CompletableFuture<NativeAudioPlayer.NativeTrack> resolveRequestTrackAsync(String var0, String var1) {
      return CompletableFuture.supplyAsync(() -> resolveBestTrackForRequest(var0, var1), HUB_IO_POOL);
   }

   public static NativeAudioPlayer.NativeTrack resolveBestTrackForRequest(String var0, String var1) {
      String var2 = var0 == null ? "" : var0.replaceAll("\\s+", " ").trim();
      if (var2.isEmpty()) {
         return null;
      }

      String var3 = var1 == null ? "YTMUSIC" : var1.trim().toUpperCase(Locale.ROOT);
      String[] var4;
      if ("LOCAL".equals(var3)) {
         var4 = new String[]{"LOCAL", "YTMUSIC", "SPOTIFY"};
      } else if ("SPOTIFY".equals(var3)) {
         var4 = new String[]{"SPOTIFY", "YTMUSIC", "LOCAL"};
      } else {
         var4 = new String[]{"YTMUSIC", "SPOTIFY", "LOCAL"};
      }

      LinkedHashMap var5 = new LinkedHashMap();
      NativeAudioPlayer.NativeTrack var6 = null;

      for (String var10 : var4) {
         List var11 = switch (var10) {
            case "LOCAL" -> scanLocalMusic(var2);
            case "SPOTIFY" -> fetchSpotifyCatalogSession(new NativeMusicHub.SearchSession(0L, var2), 10);
            default -> fetchYoutubeMusicSession(new NativeMusicHub.SearchSession(0L, var2), 10);
         };
         var5.put(var10, var11);
         var6 = pickBestQueryCandidate(var2, var11, false);
         if (var6 != null) {
            break;
         }
      }

      if (var6 == null) {
         for (String var17 : var4) {
            var6 = pickBestQueryCandidate(var2, (List<NativeAudioPlayer.NativeTrack>)var5.get(var17), true);
            if (var6 != null) {
               break;
            }
         }
      }

      if (var6 != null) {
         var6.requestQuery = var2;
         ensurePairedLyricsAsync(var6);
      }

      return var6;
   }

   private static NativeAudioPlayer.NativeTrack pickBestQueryCandidate(String var0, List<NativeAudioPlayer.NativeTrack> var1, boolean var2) {
      if (var1 != null && !var1.isEmpty()) {
         NativeAudioPlayer.NativeTrack var3 = null;
         int var4 = Integer.MIN_VALUE;
         NativeAudioPlayer.NativeTrack var5 = null;
         int var6 = Integer.MIN_VALUE;
         int var7 = Math.min(12, var1.size());

         for (int var8 = 0; var8 < var7; var8++) {
            NativeAudioPlayer.NativeTrack var9 = (NativeAudioPlayer.NativeTrack)var1.get(var8);
            if (var9 != null && var9.title != null && !var9.title.isBlank()) {
               String var10 = var9.artist == null ? "" : var9.artist;
               SongMatchScorer.CandidateScore var11 = SongMatchScorer.scoreCatalogCandidate(var0, var9.title, var10, (var7 - var8) * 3, var9.durationMs);
               if (var11.relevant) {
                  if (!var11.penalized) {
                     if (var3 == null || var11.score > var4) {
                        var3 = var9;
                        var4 = var11.score;
                     }
                  } else if (var2 && (var5 == null || var11.score > var6)) {
                     var5 = var9;
                     var6 = var11.score;
                  }
               }
            }
         }

         if (var3 != null) {
            return var3;
         } else {
            return var2 ? var5 : null;
         }
      } else {
         return null;
      }
   }

   public static void openInExternalApp(NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null) {
         String var1;
         if (!var0.spotifyUri.isEmpty()) {
            var1 = var0.spotifyUri;
         } else if (!var0.externalUrl.isEmpty()) {
            var1 = var0.externalUrl;
         } else if (!"YT Music".equals(var0.platform) && var0.ytVideoId.isEmpty()) {
            String var4 = URLEncoder.encode((var0.artist + " " + var0.title).trim(), StandardCharsets.UTF_8);
            var1 = "spotify:search:" + var4;
         } else {
            String var2 = URLEncoder.encode((var0.artist + " " + var0.title).trim(), StandardCharsets.UTF_8);
            var1 = !var0.ytVideoId.isEmpty() ? "https://music.youtube.com/watch?v=" + var0.ytVideoId : "https://music.youtube.com/search?q=" + var2;
         }

         try {
            class_156.method_668().method_670(var1);
         } catch (Throwable var3) {
         }

         sendMacroCommand("open_uri", var1);
      }
   }

   public static void sendMacroCommand(String var0, String var1) {
      Thread var2 = new Thread(
         () -> {
            HttpURLConnection var2x = null;

            try {
               String var3 = "http://127.0.0.1:8766/cmd?action="
                  + URLEncoder.encode(var0 == null ? "" : var0, StandardCharsets.UTF_8)
                  + "&q="
                  + URLEncoder.encode(var1 == null ? "" : var1, StandardCharsets.UTF_8);
               var2x = (HttpURLConnection)new URL(var3).openConnection();
               var2x.setConnectTimeout(450);
               var2x.setReadTimeout(700);
               var2x.getResponseCode();
            } catch (Throwable var7) {
            } finally {
               if (var2x != null) {
                  var2x.disconnect();
               }
            }
         },
         "LyricsZymu-MacroCmd"
      );
      var2.setDaemon(true);
      var2.start();
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchSpotifyCatalog(String var0) {
      return fetchSpotifyCatalogSession(new NativeMusicHub.SearchSession(0L, var0 == null ? "" : var0), 65);
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchSpotifyCatalogSession(NativeMusicHub.SearchSession var0, int var1) {
      ArrayList var2 = new ArrayList();
      int var3 = Math.min(100, var1);
      CompletableFuture var4 = CompletableFuture.supplyAsync(() -> collectDeezerRaw(var0, var3, 3), HUB_IO_POOL);
      CompletableFuture var5 = CompletableFuture.supplyAsync(() -> collectItunesRaw(var0, var3, 2), HUB_IO_POOL);
      List<NativeAudioPlayer.NativeTrack> var6 = Collections.emptyList();
      List<NativeAudioPlayer.NativeTrack> var7 = Collections.emptyList();

      try {
         var6 = (List)var4.join();
      } catch (Throwable var11) {
      }

      try {
         var7 = (List)var5.join();
      } catch (Throwable var10) {
      }

      for (NativeAudioPlayer.NativeTrack var9 : var6) {
         if (isAllowedCatalogResult(var0.query, var9)) {
            if (var2.size() >= var3 || var0.totalCollected >= 100) {
               var0.spotifyOverflow.addLast(var9);
            } else if (var0.addSpotifyUnique(var9)) {
               var2.add(var9);
            }
         }
      }

      for (NativeAudioPlayer.NativeTrack var14 : var7) {
         if (isAllowedCatalogResult(var0.query, var14)) {
            if (var2.size() >= var3 || var0.totalCollected >= 100) {
               var0.spotifyOverflow.addLast(var14);
            } else if (var0.addSpotifyUnique(var14)) {
               var2.add(var14);
            }
         }
      }

      if (var2.isEmpty() && !var0.query.isEmpty()) {
         for (NativeAudioPlayer.NativeTrack var15 : searchCatalogFallbackTracks(var0.query, 60)) {
            if (var2.size() >= var3) {
               break;
            }

            if (isAllowedCatalogResult(var0.query, var15) && var0.addSpotifyUnique(var15)) {
               var2.add(var15);
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100 && (!var0.spotifyOverflow.isEmpty() || var0.deezerHasMore || var0.itunesHasMore);
      return var2;
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchSpotifyCatalogMore(NativeMusicHub.SearchSession var0, int var1) {
      ArrayList var2 = new ArrayList();
      int var3 = Math.min(100, var0.totalCollected + var1);

      while (!var0.spotifyOverflow.isEmpty() && var0.totalCollected < var3 && var0.totalCollected < 100) {
         NativeAudioPlayer.NativeTrack var4 = var0.spotifyOverflow.pollFirst();
         if (isAllowedCatalogResult(var0.query, var4) && var0.addSpotifyUnique(var4)) {
            var2.add(var4);
         }
      }

      if (var0.totalCollected < var3 && (var0.deezerHasMore || var0.itunesHasMore)) {
         int var13 = var3 - var0.totalCollected;
         CompletableFuture var5 = var0.deezerHasMore
            ? CompletableFuture.supplyAsync(() -> collectDeezerRaw(var0, var13, 2), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         CompletableFuture var6 = var0.itunesHasMore
            ? CompletableFuture.supplyAsync(() -> collectItunesRaw(var0, var13, 2), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         List<NativeAudioPlayer.NativeTrack> var7 = Collections.emptyList();
         List<NativeAudioPlayer.NativeTrack> var8 = Collections.emptyList();

         try {
            var7 = (List)var5.join();
         } catch (Throwable var12) {
         }

         try {
            var8 = (List)var6.join();
         } catch (Throwable var11) {
         }

         for (NativeAudioPlayer.NativeTrack var10 : var7) {
            if (isAllowedCatalogResult(var0.query, var10)) {
               if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
                  var0.spotifyOverflow.addLast(var10);
               } else if (var0.addSpotifyUnique(var10)) {
                  var2.add(var10);
               }
            }
         }

         for (NativeAudioPlayer.NativeTrack var15 : var8) {
            if (isAllowedCatalogResult(var0.query, var15)) {
               if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
                  var0.spotifyOverflow.addLast(var15);
               } else if (var0.addSpotifyUnique(var15)) {
                  var2.add(var15);
               }
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100 && (!var0.spotifyOverflow.isEmpty() || var0.deezerHasMore || var0.itunesHasMore);
      return var2;
   }

   private static List<NativeAudioPlayer.NativeTrack> collectDeezerRaw(NativeMusicHub.SearchSession var0, int var1, int var2) {
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var2 && var0.deezerHasMore && var3.size() < var1 && var3.size() < 100; var4++) {
         try {
            if (var0.generation != 0L && var0.generation != SPOTIFY_GEN.get()) {
               return var3;
            }

            String var10000;
            if (!var0.deezerNextUrl.isEmpty()) {
               var10000 = var0.deezerNextUrl;
            } else {
               String var5 = var0.query;
               var10000 = var0.query.isEmpty()
                  ? "https://api.deezer.com/chart/0/tracks?limit=50&index=" + var0.deezerIndex
                  : "https://api.deezer.com/search?q=" + URLEncoder.encode(var5, StandardCharsets.UTF_8) + "&limit=50&index=" + var0.deezerIndex;
            }

            String var6 = var10000;
            String var9 = httpGet(var6);
            if (var9 == null || var9.isBlank()) {
               var0.deezerHasMore = false;
               break;
            }

            NativeMusicHub.DeezerPage var7 = parseDeezerResponse(var9);
            if (var7.tracks.isEmpty()) {
               var0.deezerHasMore = false;
               break;
            }

            var3.addAll(var7.tracks);
            var0.deezerIndex = var0.deezerIndex + var7.rawCount;
            if (!var7.nextUrl.isEmpty()) {
               var0.deezerNextUrl = var7.nextUrl;
               var0.deezerHasMore = var0.deezerIndex < 150;
            } else if (var7.rawCount >= 25 && var0.deezerIndex < 100) {
               var0.deezerNextUrl = "";
               var0.deezerHasMore = true;
            } else {
               var0.deezerNextUrl = "";
               var0.deezerHasMore = false;
            }
         } catch (Throwable var8) {
            var0.deezerHasMore = false;
            break;
         }
      }

      return var3;
   }

   private static List<NativeAudioPlayer.NativeTrack> collectItunesRaw(NativeMusicHub.SearchSession var0, int var1, int var2) {
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var2 && var0.itunesHasMore && var3.size() < var1 && var3.size() < 100; var4++) {
         try {
            if (var0.generation != 0L && var0.generation != SPOTIFY_GEN.get()) {
               return var3;
            }

            String var5 = var0.query.isEmpty() ? "top pop hits" : var0.query;
            String var6 = "https://itunes.apple.com/search?term="
               + URLEncoder.encode(var5, StandardCharsets.UTF_8)
               + "&media=music&entity=song&limit=50&offset="
               + var0.itunesOffset;
            String var7 = httpGet(var6);
            if (var7 == null || var7.isBlank()) {
               var0.itunesHasMore = false;
               break;
            }

            List var8 = parseItunesResponse(var7);
            if (var8.isEmpty()) {
               var0.itunesHasMore = false;
               break;
            }

            var3.addAll(var8);
            var0.itunesOffset = var0.itunesOffset + var8.size();
            var0.itunesHasMore = var8.size() >= 25 && var0.itunesOffset < 120;
         } catch (Throwable var9) {
            var0.itunesHasMore = false;
            break;
         }
      }

      return var3;
   }

   public static NativeMusicHub.DeezerPage parseDeezerResponse(String var0) {
      ArrayList var1 = new ArrayList();
      String var2 = "";
      int var3 = 0;
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonObject var5 = JsonParser.parseString(var0).getAsJsonObject();
            var2 = str(var5, "next");
            JsonArray var4 = var5.has("data") && var5.get("data").isJsonArray() ? var5.getAsJsonArray("data") : null;
            if (var4 != null) {
               var3 = var4.size();

               for (JsonElement var8 : var4) {
                  if (var8.isJsonObject()) {
                     JsonObject var9 = var8.getAsJsonObject();
                     String var10 = str(var9, "id");
                     String var11 = str(var9, "title");
                     if (!var11.isEmpty()) {
                        String var12 = var9.has("artist") && var9.get("artist").isJsonObject() ? str(var9.getAsJsonObject("artist"), "name") : "";
                        String var13 = var9.has("album") && var9.get("album").isJsonObject() ? str(var9.getAsJsonObject("album"), "title") : "";
                        String var14 = var9.has("album") && var9.get("album").isJsonObject() ? str(var9.getAsJsonObject("album"), "cover_medium") : "";
                        long var15 = longVal(var9, "duration") * 1000L;
                        String var17 = URLEncoder.encode((var12 + " " + var11).trim(), StandardCharsets.UTF_8).replace("+", "%20");
                        var1.add(
                           new NativeAudioPlayer.NativeTrack(
                              "sp-" + var10,
                              "Spotify",
                              var11,
                              var12,
                              var13,
                              var15,
                              "",
                              null,
                              var14,
                              "https://open.spotify.com/search/" + var17,
                              "spotify:search:" + var17,
                              "",
                              false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var18) {
         }

         return new NativeMusicHub.DeezerPage(var1, var2, var3);
      } else {
         return new NativeMusicHub.DeezerPage(var1, "", 0);
      }
   }

   public static List<NativeAudioPlayer.NativeTrack> parseItunesResponse(String var0) {
      ArrayList var1 = new ArrayList();
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonObject var3 = JsonParser.parseString(var0).getAsJsonObject();
            JsonArray var2 = var3.has("results") && var3.get("results").isJsonArray() ? var3.getAsJsonArray("results") : null;
            if (var2 != null) {
               for (JsonElement var6 : var2) {
                  if (var6.isJsonObject()) {
                     JsonObject var7 = var6.getAsJsonObject();
                     String var8 = str(var7, "trackName");
                     String var9 = str(var7, "artistName");
                     if (!var8.isEmpty()) {
                        String var10 = str(var7, "collectionName");
                        String var11 = str(var7, "artworkUrl100").replace("100x100bb", "250x250bb");
                        long var12 = longVal(var7, "trackTimeMillis");
                        String var14 = "it-" + str(var7, "trackId");
                        String var15 = URLEncoder.encode((var9 + " " + var8).trim(), StandardCharsets.UTF_8).replace("+", "%20");
                        var1.add(
                           new NativeAudioPlayer.NativeTrack(
                              var14,
                              "Spotify",
                              var8,
                              var9,
                              var10,
                              var12,
                              "",
                              null,
                              var11,
                              "https://open.spotify.com/search/" + var15,
                              "spotify:search:" + var15,
                              "",
                              false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var16) {
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchYoutubeMusic(String var0) {
      return fetchYoutubeMusicSession(new NativeMusicHub.SearchSession(0L, var0 == null ? "" : var0), 65);
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchYoutubeMusicSession(NativeMusicHub.SearchSession var0, int var1) {
      int var2 = Math.min(100, var1);
      boolean var3 = isInstrumentalOrLongQuery(var0.query);
      int var4 = var3 ? Math.min(var2, 20) : Math.min(var2, 40);
      int var5 = var3 ? 1 : 2;
      int var6 = var3 ? 3 : 2;
      CompletableFuture var7 = CompletableFuture.supplyAsync(() -> collectYoutubeMusicRaw(var0, var4, var5), HUB_IO_POOL);
      CompletableFuture var8 = CompletableFuture.supplyAsync(() -> collectYoutubeWebRaw(var0, var2, var6), HUB_IO_POOL);
      List<NativeAudioPlayer.NativeTrack> var9 = Collections.emptyList();
      List<NativeAudioPlayer.NativeTrack> var10 = Collections.emptyList();

      try {
         var9 = (List)var7.join();
      } catch (Throwable var15) {
      }

      try {
         var10 = (List)var8.join();
      } catch (Throwable var14) {
      }

      ArrayList var11 = new ArrayList();

      for (NativeAudioPlayer.NativeTrack var13 : var9) {
         if (isAllowedCatalogResult(var0.query, var13)) {
            if (var11.size() >= var2 || var0.totalCollected >= 100) {
               var0.ytOverflow.addLast(var13);
            } else if (var0.addYtUnique(var13)) {
               var11.add(var13);
            }
         }
      }

      for (NativeAudioPlayer.NativeTrack var18 : var10) {
         if (isAllowedCatalogResult(var0.query, var18)) {
            if (var11.size() >= var2 || var0.totalCollected >= 100) {
               var0.ytOverflow.addLast(var18);
            } else if (var0.addYtUnique(var18)) {
               var11.add(var18);
            }
         }
      }

      if (var11.isEmpty()) {
         for (NativeAudioPlayer.NativeTrack var19 : searchCatalogFallbackTracks(var0.query, 60)) {
            if (var11.size() >= var2) {
               break;
            }

            if (isAllowedCatalogResult(var0.query, var19) && var0.addYtUnique(var19)) {
               var11.add(var19);
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100
         && (
            !var0.ytOverflow.isEmpty()
               || !var0.ytmExhausted && !var0.ytmToken.isEmpty()
               || !var0.ytWebExhausted && !var0.ytWebToken.isEmpty()
               || !var0.ytWebExhausted
         );
      return var11;
   }

   private static List<NativeAudioPlayer.NativeTrack> fetchYoutubeMusicMore(NativeMusicHub.SearchSession var0, int var1) {
      ArrayList var2 = new ArrayList();
      int var3 = Math.min(100, var0.totalCollected + var1);

      while (!var0.ytOverflow.isEmpty() && var0.totalCollected < var3 && var0.totalCollected < 100) {
         NativeAudioPlayer.NativeTrack var4 = var0.ytOverflow.pollFirst();
         if (isAllowedCatalogResult(var0.query, var4) && var0.addYtUnique(var4)) {
            var2.add(var4);
         }
      }

      if (var0.totalCollected < var3) {
         boolean var16 = !var0.ytmExhausted && !var0.ytmToken.isEmpty();
         boolean var5 = !var0.ytWebExhausted;
         int var6 = Math.max(10, var1 / 2);
         int var7 = var3 - var0.totalCollected;
         CompletableFuture var8 = var16
            ? CompletableFuture.supplyAsync(() -> collectYoutubeMusicRaw(var0, var6, 1), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         CompletableFuture var9 = var5
            ? CompletableFuture.supplyAsync(() -> collectYoutubeWebRaw(var0, var7, 2), HUB_IO_POOL)
            : CompletableFuture.completedFuture(Collections.emptyList());
         List<NativeAudioPlayer.NativeTrack> var10 = Collections.emptyList();
         List<NativeAudioPlayer.NativeTrack> var11 = Collections.emptyList();

         try {
            var10 = (List)var8.join();
         } catch (Throwable var15) {
         }

         try {
            var11 = (List)var9.join();
         } catch (Throwable var14) {
         }

         for (NativeAudioPlayer.NativeTrack var13 : var10) {
            if (isAllowedCatalogResult(var0.query, var13)) {
               if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
                  var0.ytOverflow.addLast(var13);
               } else if (var0.addYtUnique(var13)) {
                  var2.add(var13);
               }
            }
         }

         for (NativeAudioPlayer.NativeTrack var18 : var11) {
            if (isAllowedCatalogResult(var0.query, var18)) {
               if (var0.totalCollected >= var3 || var0.totalCollected >= 100) {
                  var0.ytOverflow.addLast(var18);
               } else if (var0.addYtUnique(var18)) {
                  var2.add(var18);
               }
            }
         }
      }

      var0.hasMore = var0.totalCollected < 100
         && (
            !var0.ytOverflow.isEmpty()
               || !var0.ytmExhausted && !var0.ytmToken.isEmpty()
               || !var0.ytWebExhausted && !var0.ytWebToken.isEmpty()
               || !var0.ytWebExhausted
         );
      return var2;
   }

   private static List<NativeAudioPlayer.NativeTrack> collectYoutubeMusicRaw(NativeMusicHub.SearchSession var0, int var1, int var2) {
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var2 && !var0.ytmExhausted && var3.size() < var1 && var3.size() < 100 && (var4 <= 0 || !var0.ytmToken.isEmpty()); var4++) {
         if (var0.generation != 0L && var0.generation != YTM_GEN.get()) {
            return var3;
         }

         try {
            JsonObject var6 = new JsonObject();
            var6.addProperty("clientName", "WEB_REMIX");
            var6.addProperty("clientVersion", "1.20240101.01.00");
            JsonObject var7 = new JsonObject();
            var7.add("client", var6);
            JsonObject var8 = new JsonObject();
            var8.add("context", var7);
            String var5;
            if (var0.ytmBatchIndex == 0 && var0.ytmToken.isEmpty()) {
               var8.addProperty("query", var0.query);
               var8.addProperty("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV");
               var5 = "https://music.youtube.com/youtubei/v1/search?prettyPrint=false";
            } else {
               if (var0.ytmToken.isEmpty()) {
                  var0.ytmExhausted = true;
                  break;
               }

               var8.addProperty("continuation", var0.ytmToken);
               var5 = "https://music.youtube.com/youtubei/v1/search?ctoken="
                  + URLEncoder.encode(var0.ytmToken, StandardCharsets.UTF_8)
                  + "&continuation="
                  + URLEncoder.encode(var0.ytmToken, StandardCharsets.UTF_8)
                  + "&type=next&prettyPrint=false";
            }

            String var9 = httpPostJson(
               var5, var8.toString(), "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
            );
            var0.ytmBatchIndex++;
            if (var9 == null || var9.isBlank()) {
               var0.ytmExhausted = true;
               break;
            }

            NativeMusicHub.YtBatchResult var10 = parseYoutubeMusicJson(var9);
            var3.addAll(var10.tracks);
            if (!var10.continuationToken.isEmpty() && !var10.continuationToken.equals(var0.ytmToken)) {
               var0.ytmToken = var10.continuationToken;
            } else {
               var0.ytmToken = "";
               var0.ytmExhausted = true;
            }
         } catch (Throwable var11) {
            var0.ytmToken = "";
            var0.ytmExhausted = true;
            break;
         }
      }

      return var3;
   }

   private static List<NativeAudioPlayer.NativeTrack> collectYoutubeWebRaw(NativeMusicHub.SearchSession var0, int var1, int var2) {
      ArrayList var3 = new ArrayList();
      long var4 = maxYoutubeDurationMs(var0.query);

      for (int var6 = 0; var6 < var2 && !var0.ytWebExhausted && var3.size() < var1 && var3.size() < 100; var6++) {
         if (var0.ytWebBatchIndex > 0 && var0.ytWebToken.isEmpty()) {
            var0.ytWebExhausted = true;
            break;
         }

         if (var0.generation != 0L && var0.generation != YTM_GEN.get()) {
            return var3;
         }

         try {
            boolean var8 = var0.ytWebBatchIndex == 0 && var0.ytWebToken.isEmpty();
            JsonObject var9 = new JsonObject();
            var9.addProperty("clientName", "WEB");
            var9.addProperty("clientVersion", "2.20261201.00.00");
            JsonObject var10 = new JsonObject();
            var10.add("client", var9);
            JsonObject var11 = new JsonObject();
            var11.add("context", var10);
            if (var8) {
               var11.addProperty("query", var0.query);
               var11.addProperty("params", "EgIQAQ==");
            } else {
               if (var0.ytWebToken.isEmpty()) {
                  var0.ytWebExhausted = true;
                  break;
               }

               var11.addProperty("continuation", var0.ytWebToken);
            }

            String var12 = httpPostJsonOrigin(
               "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
               var11.toString(),
               "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
               "https://www.youtube.com"
            );
            var0.ytWebBatchIndex++;
            NativeMusicHub.YtBatchResult var7 = var12 != null && !var12.isBlank()
               ? parseYoutubeWebJson(var12, var4)
               : new NativeMusicHub.YtBatchResult(new ArrayList<>(), "");
            if (var8 && var7.tracks.isEmpty()) {
               try {
                  JsonObject var14 = new JsonObject();
                  var14.addProperty("clientName", "WEB");
                  var14.addProperty("clientVersion", "2.20261201.00.00");
                  JsonObject var15 = new JsonObject();
                  var15.add("client", var14);
                  JsonObject var16 = new JsonObject();
                  var16.add("context", var15);
                  var16.addProperty("query", var0.query);
                  String var17 = httpPostJsonOrigin(
                     "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
                     var16.toString(),
                     "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
                     "https://www.youtube.com"
                  );
                  if (var17 != null && !var17.isBlank()) {
                     var7 = parseYoutubeWebJson(var17, var4);
                  }
               } catch (Throwable var18) {
               }
            }

            if (var7.tracks.isEmpty() && var7.continuationToken.isEmpty()) {
               var0.ytWebToken = "";
               var0.ytWebExhausted = true;
               break;
            }

            var3.addAll(var7.tracks);
            if (!var7.continuationToken.isEmpty() && !var7.continuationToken.equals(var0.ytWebToken)) {
               var0.ytWebToken = var7.continuationToken;
            } else {
               var0.ytWebToken = "";
               var0.ytWebExhausted = true;
            }
         } catch (Throwable var19) {
            var0.ytWebToken = "";
            var0.ytWebExhausted = true;
            break;
         }
      }

      return var3;
   }

   public static NativeMusicHub.YtBatchResult parseYoutubeMusicJson(String var0) {
      ArrayList var1 = new ArrayList();
      String var2 = "";
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonElement var3 = JsonParser.parseString(var0);
            ArrayList var4 = new ArrayList();
            collectRenderers(var3, var4);
            var2 = extractContinuationToken(var3);
            LinkedHashSet var5 = new LinkedHashSet();

            for (JsonObject var7 : var4) {
               String var9 = extractVideoId(var7);
               if (!var9.isEmpty() && var5.add(var9)) {
                  String var10 = "";
                  String var11 = "";
                  String var12 = "";
                  long var13 = 0L;
                  if (var7.has("flexColumns") && var7.get("flexColumns").isJsonArray()) {
                     JsonArray var15 = var7.getAsJsonArray("flexColumns");
                     if (var15.size() >= 1) {
                        var10 = readFlexText(var15.get(0));
                     }

                     if (var15.size() >= 2) {
                        String var16 = readFlexText(var15.get(1));

                        for (String var20 : var16.split(" • ")) {
                           String var21 = var20.trim();
                           if (!var21.isEmpty() && !var21.equalsIgnoreCase("Song") && !var21.equalsIgnoreCase("Video")) {
                              long var22 = parseDurationMs(var21);
                              if (var22 > 0L) {
                                 var13 = var22;
                              } else if (var11.isEmpty()) {
                                 var11 = var21;
                              } else if (var12.isEmpty()) {
                                 var12 = var21;
                              }
                           }
                        }
                     }
                  }

                  if (!var10.isEmpty()) {
                     String var8 = extractThumbnail(var7);
                     var1.add(
                        new NativeAudioPlayer.NativeTrack(
                           "yt-" + var9,
                           "YT Music",
                           var10,
                           var11.isEmpty() ? "YouTube Music" : var11,
                           var12,
                           var13,
                           "",
                           null,
                           var8,
                           "https://music.youtube.com/watch?v=" + var9,
                           "",
                           var9,
                           false
                        )
                     );
                  }
               }
            }
         } catch (Throwable var24) {
         }

         return new NativeMusicHub.YtBatchResult(var1, var2);
      } else {
         return new NativeMusicHub.YtBatchResult(var1, "");
      }
   }

   public static NativeMusicHub.YtBatchResult parseYoutubeWebJson(String var0) {
      return parseYoutubeWebJson(var0, 900000L);
   }

   public static NativeMusicHub.YtBatchResult parseYoutubeWebJson(String var0, long var1) {
      ArrayList var5 = new ArrayList();
      String var6 = "";
      long var3 = var1 > 0L ? var1 : 900000L;
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonElement var9 = JsonParser.parseString(var0);
            ArrayList var10 = new ArrayList();
            collectVideoRenderers(var9, var10);
            var6 = extractContinuationToken(var9);
            LinkedHashSet var11 = new LinkedHashSet();

            for (JsonObject var13 : var10) {
               String var16 = str(var13, "videoId");
               if (!var16.isEmpty() && var11.add(var16) && !isShortsOrLiveVideo(var13)) {
                  String var17 = readRunsOrSimpleText(var13.get("title"));
                  if (var17.isEmpty()) {
                     var17 = readRunsOrSimpleText(var13.get("headline"));
                  }

                  if (!(var17 = var17.replaceFirst("^\\(\\d+\\)\\s*", "").replaceAll("(?i)\\s*[-–—|]\\s*youtube(\\s*music)?\\s*$", "").trim()).isEmpty()) {
                     String var18 = readRunsOrSimpleText(var13.get("ownerText"));
                     if (var18.isEmpty()) {
                        var18 = readRunsOrSimpleText(var13.get("longBylineText"));
                     }

                     if (var18.isEmpty()) {
                        var18 = readRunsOrSimpleText(var13.get("shortBylineText"));
                     }

                     var18 = var18.replaceAll("(?i)\\s*-\\s*topic$", "").trim();
                     String var19 = readRunsOrSimpleText(var13.get("lengthText"));
                     long var20 = parseDurationMs(var19);
                     if (var20 <= 0L || var20 >= 30000L && var20 <= var3) {
                        String var22 = "";
                        JsonArray var14;
                        JsonObject var15;
                        if (var13.has("thumbnail")
                           && var13.get("thumbnail").isJsonObject()
                           && (var15 = var13.getAsJsonObject("thumbnail")).has("thumbnails")
                           && var15.get("thumbnails").isJsonArray()
                           && (var14 = var15.getAsJsonArray("thumbnails")).size() > 0
                           && var14.get(var14.size() - 1).isJsonObject()) {
                           var22 = str(var14.get(var14.size() - 1).getAsJsonObject(), "url");
                        }

                        if (var22.isEmpty()) {
                           var22 = "https://i.ytimg.com/vi/" + var16 + "/mqdefault.jpg";
                        }

                        var5.add(
                           new NativeAudioPlayer.NativeTrack(
                              "yt-" + var16,
                              "YouTube",
                              var17,
                              var18.isEmpty() ? "YouTube" : var18,
                              "",
                              var20,
                              "",
                              null,
                              var22,
                              "https://www.youtube.com/watch?v=" + var16,
                              "",
                              var16,
                              false
                           )
                        );
                     }
                  }
               }
            }
         } catch (Throwable var23) {
         }

         return new NativeMusicHub.YtBatchResult(var5, var6);
      } else {
         return new NativeMusicHub.YtBatchResult(var5, "");
      }
   }

   public static List<NativeAudioPlayer.NativeTrack> mergeYoutubeDualSource(
      List<NativeAudioPlayer.NativeTrack> var0, List<NativeAudioPlayer.NativeTrack> var1, int var2
   ) {
      ArrayList var4 = new ArrayList();
      LinkedHashSet var5 = new LinkedHashSet();
      if (var0 != null) {
         for (NativeAudioPlayer.NativeTrack var7 : var0) {
            if (var4.size() >= var2) {
               break;
            }

            if (var7 != null) {
               String var3 = !var7.ytVideoId.isEmpty() ? var7.ytVideoId : var7.id;
               if (var3.isEmpty() || var5.add(var3)) {
                  var4.add(var7);
               }
            }
         }
      }

      if (var1 != null) {
         for (NativeAudioPlayer.NativeTrack var11 : var1) {
            if (var4.size() >= var2) {
               break;
            }

            if (var11 != null) {
               String var9 = !var11.ytVideoId.isEmpty() ? var11.ytVideoId : var11.id;
               if (var9.isEmpty() || var5.add(var9)) {
                  var4.add(var11);
               }
            }
         }
      }

      return var4;
   }

   private static boolean isShortsOrLiveVideo(JsonObject var0) {
      try {
         if (var0.has("navigationEndpoint") && var0.get("navigationEndpoint").isJsonObject()) {
            JsonObject var2 = var0.getAsJsonObject("navigationEndpoint");
            if (var2.has("reelWatchEndpoint")) {
               return true;
            }

            JsonObject var1;
            if (var2.has("commandMetadata")
               && var2.get("commandMetadata").isJsonObject()
               && (var1 = var2.getAsJsonObject("commandMetadata")).has("webCommandMetadata")
               && var1.get("webCommandMetadata").isJsonObject()
               && str(var1.getAsJsonObject("webCommandMetadata"), "url").contains("/shorts/")) {
               return true;
            }
         }

         if (!var0.has("lengthText")) {
            return true;
         }

         if (var0.has("badges") && var0.get("badges").isJsonArray()) {
            for (JsonElement var8 : var0.getAsJsonArray("badges")) {
               JsonObject var3;
               if (var8.isJsonObject() && (var3 = var8.getAsJsonObject()).has("metadataBadgeRenderer") && var3.get("metadataBadgeRenderer").isJsonObject()) {
                  String var4 = str(var3.getAsJsonObject("metadataBadgeRenderer"), "style");
                  String var5 = str(var3.getAsJsonObject("metadataBadgeRenderer"), "label").toUpperCase(Locale.ROOT);
                  if (var4.contains("LIVE") || var5.equals("LIVE") || var5.contains("SHORTS")) {
                     return true;
                  }
               }
            }
         }
      } catch (Throwable var6) {
      }

      return false;
   }

   private static String readRunsOrSimpleText(JsonElement var0) {
      if (var0 != null && var0.isJsonObject()) {
         JsonObject var1 = var0.getAsJsonObject();
         String var2 = str(var1, "simpleText");
         if (!var2.isEmpty()) {
            return var2.trim();
         }

         if (var1.has("runs") && var1.get("runs").isJsonArray()) {
            StringBuilder var3 = new StringBuilder();

            for (JsonElement var5 : var1.getAsJsonArray("runs")) {
               String var6;
               if (var5.isJsonObject() && !(var6 = str(var5.getAsJsonObject(), "text")).isEmpty()) {
                  var3.append(var6);
               }
            }

            return var3.toString().trim();
         } else {
            return "";
         }
      } else {
         return "";
      }
   }

   private static void collectVideoRenderers(JsonElement var0, List<JsonObject> var1) {
      if (var0 != null) {
         if (!var0.isJsonObject()) {
            if (var0.isJsonArray()) {
               for (JsonElement var3 : var0.getAsJsonArray()) {
                  collectVideoRenderers(var3, var1);
               }
            }
         } else {
            JsonObject var5 = var0.getAsJsonObject();
            if (var5.has("videoRenderer") && var5.get("videoRenderer").isJsonObject()) {
               var1.add(var5.getAsJsonObject("videoRenderer"));
            } else if (var5.has("compactVideoRenderer") && var5.get("compactVideoRenderer").isJsonObject()) {
               var1.add(var5.getAsJsonObject("compactVideoRenderer"));
            } else if (var5.has("videoWithContextRenderer") && var5.get("videoWithContextRenderer").isJsonObject()) {
               var1.add(var5.getAsJsonObject("videoWithContextRenderer"));
            }

            for (String var4 : var5.keySet()) {
               collectVideoRenderers(var5.get(var4), var1);
            }
         }
      }
   }

   public static String extractContinuationToken(JsonElement var0) {
      if (var0 == null) {
         return "";
      }

      if (!var0.isJsonObject()) {
         if (var0.isJsonArray()) {
            for (JsonElement var2 : var0.getAsJsonArray()) {
               String var3 = extractContinuationToken(var2);
               if (!var3.isEmpty()) {
                  return var3;
               }
            }
         }
      } else {
         JsonObject var11 = var0.getAsJsonObject();
         String var7;
         JsonObject var10;
         if (var11.has("continuationEndpoint")
            && var11.get("continuationEndpoint").isJsonObject()
            && (var10 = var11.getAsJsonObject("continuationEndpoint")).has("continuationCommand")
            && var10.get("continuationCommand").isJsonObject()
            && !(var7 = str(var10.getAsJsonObject("continuationCommand"), "token")).isEmpty()) {
            return var7;
         }

         if (var11.has("nextContinuationData")
            && var11.get("nextContinuationData").isJsonObject()
            && !(var7 = str(var11.getAsJsonObject("nextContinuationData"), "continuation")).isEmpty()) {
            return var7;
         }

         if (var11.has("continuationCommand")
            && var11.get("continuationCommand").isJsonObject()
            && !(var7 = str(var11.getAsJsonObject("continuationCommand"), "token")).isEmpty()) {
            return var7;
         }

         for (String var5 : var11.keySet()) {
            String var6 = extractContinuationToken(var11.get(var5));
            if (!var6.isEmpty()) {
               return var6;
            }
         }
      }

      return "";
   }

   private static List<NativeAudioPlayer.NativeTrack> searchCatalogFallbackTracks(String var0) {
      return searchCatalogFallbackTracks(var0, 60);
   }

   private static List<NativeAudioPlayer.NativeTrack> searchCatalogFallbackTracks(String var0, int var1) {
      ArrayList var8 = new ArrayList();

      try {
         String var7 = "https://music.163.com/api/search/get?s=" + URLEncoder.encode(var0, StandardCharsets.UTF_8) + "&type=1&limit=" + var1;
         String var6 = httpGetNetease(var7);
         JsonObject var9;
         if (var6 != null
            && var6.trim().startsWith("{")
            && (var9 = JsonParser.parseString(var6).getAsJsonObject()).has("result")
            && var9.get("result").isJsonObject()
            && var9.getAsJsonObject("result").has("songs")) {
            for (JsonElement var11 : var9.getAsJsonObject("result").getAsJsonArray("songs")) {
               if (var11.isJsonObject()) {
                  JsonObject var12 = var11.getAsJsonObject();
                  String var4 = str(var12, "id");
                  String var3 = str(var12, "name");
                  if (!var4.isEmpty() && !var3.isEmpty()) {
                     StringBuilder var2 = new StringBuilder();
                     if (var12.has("artists") && var12.get("artists").isJsonArray()) {
                        for (JsonElement var14 : var12.getAsJsonArray("artists")) {
                           String var15;
                           if (var14.isJsonObject() && !(var15 = str(var14.getAsJsonObject(), "name")).isEmpty()) {
                              if (var2.length() > 0) {
                                 var2.append(", ");
                              }

                              var2.append(var15);
                           }
                        }
                     }

                     String var27 = var12.has("album") && var12.get("album").isJsonObject() ? str(var12.getAsJsonObject("album"), "name") : "";
                     long var28 = longVal(var12, "duration");
                     String var16 = var2.toString();
                     if (!hasDisallowedStrictAlt(var0, "", var3, var16)) {
                        var8.add(
                           new NativeAudioPlayer.NativeTrack(
                              "ne-" + var4, "YT Music", var3, var16, var27, var28, "", null, "", "https://music.163.com/#/song?id=" + var4, "", "", false
                           )
                        );
                     }
                  }
               }
            }
         }
      } catch (Throwable var18) {
      }

      if (var8.isEmpty() && !isHostTripped("https://music-api.gdstudio.xyz")) {
         try {
            String var23 = "https://music-api.gdstudio.xyz/api.php?types=search&source=netease&name="
               + URLEncoder.encode(var0, StandardCharsets.UTF_8)
               + "&count="
               + Math.min(var1, 50);
            String var22 = httpGet(var23);
            if (var22 != null && var22.trim().startsWith("[")) {
               for (JsonElement var25 : JsonParser.parseString(var22).getAsJsonArray()) {
                  if (var25.isJsonObject()) {
                     JsonObject var26 = var25.getAsJsonObject();
                     String var5 = str(var26, "id");
                     String var21 = str(var26, "name");
                     if (!var5.isEmpty() && !var21.isEmpty()) {
                        String var20 = joinArtists(var26.get("artist"));
                        if (!hasDisallowedStrictAlt(var0, "", var21, var20)) {
                           String var19 = str(var26, "album");
                           var8.add(
                              new NativeAudioPlayer.NativeTrack(
                                 "ne-" + var5, "YT Music", var21, var20, var19, 0L, "", null, "", "https://music.163.com/#/song?id=" + var5, "", "", false
                              )
                           );
                        }
                     }
                  }
               }
            }
         } catch (Throwable var17) {
         }
      }

      return var8;
   }

   public static void resolveFullAudio(NativeAudioPlayer.NativeTrack var0) {
      resolveFullAudioInternal(var0, 0L, 0L);
   }

   public static void resolveFullAudio(NativeAudioPlayer.NativeTrack var0, long var1) {
      resolveFullAudioInternal(var0, var1, 0L);
   }

   public static void resolveFullAudioForPlayer(NativeAudioPlayer.NativeTrack var0, long var1) {
      resolveFullAudioInternal(var0, 0L, var1);
   }

   private static boolean isRemixOrNonOfficial(NativeAudioPlayer.NativeTrack var0) {
      return var0 == null ? false : isNonStandardMusicVersion(var0.title) || var0.durationMs > 600000L;
   }

   private static void resolveFullAudioInternal(NativeAudioPlayer.NativeTrack var0, long var1, long var3) {
      if (var0 != null && !isCancelled(var1, var3)) {
         if (var0.localPath != null && Files.exists(var0.localPath)) {
            var0.preview = false;
         } else {
            if (var0.streamUrl != null && !var0.streamUrl.isBlank() && isStreamUrlExpired(var0.streamUrl)) {
               invalidateFailedStream(var0, var0.streamUrl, var0.activeStreamVideoId);
            }

            if (var0.streamUrl == null
               || var0.streamUrl.isBlank()
               || var0.preview
               || isDeprecatedPreviewUrl(var0.streamUrl)
               || var0.rejectedStreamUrls.contains(var0.streamUrl)) {
               Path var5 = findLocalMatch(var0.artist, var0.title);
               if (var5 != null) {
                  var0.localPath = var5;
                  var0.streamUrl = var5.toUri().toString();
                  var0.preview = false;
               } else {
                  NativeMusicHub.CachedStream var6 = getValidCachedStream(var0);
                  if (var6 != null) {
                     var0.streamUrl = var6.url;
                     var0.streamUserAgent = var6.userAgent;
                     var0.activeStreamVideoId = var6.videoId;
                     var0.activeStreamProvider = var6.provider;
                     var0.preview = false;
                  } else {
                     try {
                        boolean var7 = isRemixOrNonOfficial(var0);
                        String var8 = "";
                        if (!var7 && var0.durationMs <= 900000L && !isCancelled(var1, var3)) {
                           try {
                              NativeMusicHub.StreamChoice var9 = resolveViaUnifiedNetease(var0.artist, var0.title, var0, false);
                              if (var9 == null && !isHostTripped("https://music-api.gdstudio.xyz")) {
                                 var9 = resolveViaGdstudioJoox(var0.artist, var0.title, var0, false);
                              }

                              if (var9 != null && !var9.url.isEmpty() && !var0.rejectedStreamUrls.contains(var9.url)) {
                                 applyWinningStreamMetadata(var0, var9);
                                 var0.streamUrl = var9.url;
                                 var0.streamUserAgent = "";
                                 var0.activeStreamProvider = var9.providerTag;
                                 var0.activeStreamVideoId = var9.sourceId;
                                 putCachedStream(var0, var9.url, "", var9.sourceId, var9.providerTag, var0.durationMs);
                                 ensurePairedLyricsAsync(var0);
                                 return;
                              }
                           } catch (Throwable var16) {
                              LyricsZymu.LOG
                                 .warn(
                                    "[LyricsZymu-Music] Slot 1 (zymu) gagal untuk '{}', langsung lanjut Slot 2/3: {}",
                                    new Object[]{var0.title, var16.toString()}
                                 );
                           }

                           if (isHostTripped("https://music-api.gdstudio.xyz")) {
                              lastHttpError = "";
                              lastResolveFailureReason = "";
                           }
                        }

                        if (isCancelled(var1, var3)) {
                           return;
                        }

                        boolean var20 = false;

                        try {
                           if (!var0.ytVideoId.isEmpty() && !var0.failedIds.contains(var0.ytVideoId)) {
                              var8 = resolveYoutubeDirectStream(var0.ytVideoId, var0, var1, var3);
                              if (!var8.isEmpty() && !var0.rejectedStreamUrls.contains(var8)) {
                                 var0.streamUrl = var8;
                                 ensurePairedLyricsAsync(var0);
                                 preResolveBackupStreamAsync(var0, var1, var3);
                                 return;
                              }

                              var0.failedIds.add(var0.ytVideoId);
                              var20 = lastPlayerWasBotCheck;
                           }

                           if (!isCancelled(var1, var3) && !var20) {
                              var8 = resolveYoutubeFreshCandidate(var0, var1, var3, 2);
                              if (!var8.isEmpty() && !var0.rejectedStreamUrls.contains(var8)) {
                                 var0.streamUrl = var8;
                                 ensurePairedLyricsAsync(var0);
                                 preResolveBackupStreamAsync(var0, var1, var3);
                                 return;
                              }

                              var20 = lastPlayerWasBotCheck;
                           }
                        } catch (Throwable var15) {
                           LyricsZymu.LOG
                              .warn("[LyricsZymu-Music] Slot 2 (YouTube) gagal untuk '{}', lanjut ke Slot 3+: {}", new Object[]{var0.title, var15.toString()});
                        }

                        if (isCancelled(var1, var3)) {
                           return;
                        }

                        String[] var10 = resolveEffectiveFallbackMeta(var0);
                        String var11 = var10[0];
                        String var12 = var10[1];

                        try {
                           NativeMusicHub.StreamChoice var13 = resolveSlot3Choices(var11, var12, var0, true);
                           if (!isCancelled(var1, var3) && var13 != null && !var13.url.isEmpty() && !var0.rejectedStreamUrls.contains(var13.url)) {
                              applyWinningStreamMetadata(var0, var13);
                              var0.streamUrl = var13.url;
                              var0.streamUserAgent = "";
                              var0.activeStreamProvider = var13.providerTag;
                              var0.activeStreamVideoId = var13.sourceId == null ? "" : var13.sourceId;
                              putCachedStream(var0, var13.url, "", var0.activeStreamVideoId, var13.providerTag, var0.durationMs);
                              ensurePairedLyricsAsync(var0);
                              return;
                           }
                        } catch (Throwable var14) {
                           LyricsZymu.LOG.warn("[LyricsZymu-Music] Slot 3+ gagal untuk '{}': {}", new Object[]{var0.title, var14.toString()});
                        }

                        if (!isCancelled(var1, var3) && var0.durationMs <= 900000L && !isHostTripped("https://music-api.gdstudio.xyz")) {
                           NativeMusicHub.StreamChoice var22 = resolveViaGdstudioJoox(var11, var12, var0, true);
                           if (var22 == null || var22.url.isEmpty() || var0.rejectedStreamUrls.contains(var22.url)) {
                              var22 = resolveViaUnifiedNetease(var11, var12, var0, true);
                           }

                           if (var22 != null && !var22.url.isEmpty() && !var0.rejectedStreamUrls.contains(var22.url)) {
                              applyWinningStreamMetadata(var0, var22);
                              var0.streamUrl = var22.url;
                              var0.streamUserAgent = "";
                              var0.activeStreamProvider = var22.providerTag;
                              var0.activeStreamVideoId = var22.sourceId == null ? "" : var22.sourceId;
                              putCachedStream(var0, var22.url, "", var0.activeStreamVideoId, var22.providerTag, var0.durationMs);
                              ensurePairedLyricsAsync(var0);
                              return;
                           }
                        }
                     } catch (Throwable var17) {
                        LyricsZymu.LOG.warn("[LyricsZymu] resolveFullAudio error for {}: {}", new Object[]{var0.title, var17.toString()});
                     }
                  }
               }
            }
         }
      }
   }

   public static String resolveYoutubeAudioUrl(String var0, String var1, String var2, NativeAudioPlayer.NativeTrack var3) {
      if (var3 != null) {
         if (var0 != null && !var0.isBlank() && !var3.failedIds.contains(var0)) {
            String var6 = resolveYoutubeDirectStream(var0, var3, 0L, 0L);
            if (!var6.isEmpty() && !var3.rejectedStreamUrls.contains(var6)) {
               ensurePairedLyricsAsync(var3);
               return var6;
            }
         }

         if (!lastPlayerWasBotCheck) {
            String var7 = resolveYoutubeFreshCandidate(var3, 0L, 0L, 2);
            if (!var7.isEmpty() && !var3.rejectedStreamUrls.contains(var7)) {
               ensurePairedLyricsAsync(var3);
               return var7;
            }
         }

         String[] var8 = resolveEffectiveFallbackMeta(var3);
         NativeMusicHub.StreamChoice var5 = resolveSlot3Choices(var8[0], var8[1], var3, true);
         if (var5 != null && !var5.url.isEmpty() && !var3.rejectedStreamUrls.contains(var5.url)) {
            applyWinningStreamMetadata(var3, var5);
            var3.streamUserAgent = "";
            var3.activeStreamProvider = var5.providerTag;
            var3.activeStreamVideoId = var5.sourceId == null ? "" : var5.sourceId;
            return var5.url;
         } else {
            return "";
         }
      } else {
         String var4 = resolveYoutubeDirectStream(var0, null, 0L, 0L);
         return !var4.isEmpty() ? var4 : resolveFallbackAudioUrl(var1, var2, null);
      }
   }

   public static String resolveFallbackAudioUrl(String var0, String var1, NativeAudioPlayer.NativeTrack var2) {
      return resolveFallbackAudioUrlInternal(var0, var1, var2, 0L, 0L);
   }

   private static String resolveFallbackAudioUrlInternal(String var0, String var1, NativeAudioPlayer.NativeTrack var2, long var3, long var5) {
      if (isCancelled(var3, var5)) {
         return "";
      }

      if (var2 != null) {
         if (var2.backupStreamUrl != null
            && !var2.backupStreamUrl.isBlank()
            && !var2.rejectedStreamUrls.contains(var2.backupStreamUrl)
            && !isStreamUrlExpired(var2.backupStreamUrl)
            && probeAudioStream(var2.backupStreamUrl, var2.backupStreamUserAgent)) {
            String var13 = var2.backupStreamUrl;
            String var14 = var2.backupStreamUserAgent;
            String var9 = var2.backupStreamProvider;
            var2.backupStreamUrl = "";
            var2.backupStreamUserAgent = "";
            var2.backupStreamProvider = "";
            var2.streamUserAgent = var14 == null ? "" : var14;
            var2.activeStreamProvider = var9 == null ? "" : var9;
            var2.preview = false;
            ensurePairedLyricsAsync(var2);
            return var13;
         }

         if (!lastPlayerWasBotCheck && !var2.ytVideoId.isEmpty() && !var2.failedIds.contains(var2.ytVideoId)) {
            String var10 = resolveYoutubeDirectStream(var2.ytVideoId, var2, var3, var5);
            if (!var10.isEmpty() && !var2.rejectedStreamUrls.contains(var10)) {
               ensurePairedLyricsAsync(var2);
               return var10;
            }

            var2.failedIds.add(var2.ytVideoId);
         }

         if (!lastPlayerWasBotCheck) {
            String var11 = resolveYoutubeFreshCandidate(var2, var3, var5, 2);
            if (!var11.isEmpty() && !var2.rejectedStreamUrls.contains(var11)) {
               ensurePairedLyricsAsync(var2);
               return var11;
            }
         }

         String[] var12 = resolveEffectiveFallbackMeta(var2);
         NativeMusicHub.StreamChoice var8 = resolveSlot3Choices(var12[0], var12[1], var2, true);
         if (var8 == null && !isHostTripped("https://music-api.gdstudio.xyz")) {
            var8 = resolveViaGdstudioJoox(var12[0], var12[1], var2, true);
            if (var8 == null) {
               var8 = resolveViaUnifiedNetease(var12[0], var12[1], var2, true);
            }
         }

         if (var8 != null && !var8.url.isEmpty() && !var2.rejectedStreamUrls.contains(var8.url)) {
            applyWinningStreamMetadata(var2, var8);
            var2.streamUserAgent = "";
            var2.activeStreamProvider = var8.providerTag;
            var2.activeStreamVideoId = var8.sourceId == null ? "" : var8.sourceId;
            putCachedStream(var2, var8.url, "", var2.activeStreamVideoId, var8.providerTag, var2.durationMs);
            ensurePairedLyricsAsync(var2);
            return var8.url;
         } else {
            return "";
         }
      } else {
         NativeMusicHub.StreamChoice var7 = resolveSlot3Choices(var0, var1, null, true);
         return var7 != null && var7.url != null ? var7.url : "";
      }
   }

   public static String recoverStreamForPlayback(NativeAudioPlayer.NativeTrack var0, long var1, boolean var3, boolean var4, int var5) {
      if (var0 != null && !isCancelled(0L, var1)) {
         if (var3 && var5 < 2) {
            LyricsZymu.LOG
               .info(
                  "[LyricsZymu-Music] Mencari kandidat videoId YouTube terbaru untuk '{}' (percobaan ke-{}, blacklist={})",
                  new Object[]{var0.title, var5 + 1, var0.failedIds.size()}
               );
            String var6 = resolveYoutubeFreshCandidate(var0, 0L, var1, Math.max(1, 2 - var5));
            if (!var6.isEmpty() && !var0.rejectedStreamUrls.contains(var6) && !isStreamUrlExpired(var6)) {
               ensurePairedLyricsAsync(var0);
               preResolveBackupStreamAsync(var0, 0L, var1);
               return var6;
            }
         }

         if (isCancelled(0L, var1)) {
            return "";
         }

         if (!var3) {
            if (!var0.ytVideoId.isEmpty() && !var0.failedIds.contains(var0.ytVideoId)) {
               String var10 = resolveYoutubeDirectStream(var0.ytVideoId, var0, 0L, var1);
               if (!var10.isEmpty() && !var0.rejectedStreamUrls.contains(var10)) {
                  ensurePairedLyricsAsync(var0);
                  preResolveBackupStreamAsync(var0, 0L, var1);
                  return var10;
               }

               var0.failedIds.add(var0.ytVideoId);
            }

            if (!lastPlayerWasBotCheck) {
               String var11 = resolveYoutubeFreshCandidate(var0, 0L, var1, 2);
               if (!var11.isEmpty() && !var0.rejectedStreamUrls.contains(var11)) {
                  ensurePairedLyricsAsync(var0);
                  preResolveBackupStreamAsync(var0, 0L, var1);
                  return var11;
               }
            }
         }

         if (isCancelled(0L, var1)) {
            return "";
         }

         if (var0.backupStreamUrl != null
            && !var0.backupStreamUrl.isBlank()
            && !"youtube".equals(var0.backupStreamProvider)
            && !var0.rejectedStreamUrls.contains(var0.backupStreamUrl)
            && !isStreamUrlExpired(var0.backupStreamUrl)) {
            String var12 = var0.backupStreamUrl;
            String var7 = var0.backupStreamUserAgent;
            String var8 = var0.backupStreamProvider;
            var0.backupStreamUrl = "";
            var0.backupStreamUserAgent = "";
            var0.backupStreamProvider = "";
            boolean var9 = var12.toLowerCase(Locale.ROOT).contains(".m3u8") ? probeHlsPlaylist(var12) : probeAudioStream(var12, var7);
            if (var9) {
               var0.streamUserAgent = var7 == null ? "" : var7;
               var0.activeStreamProvider = var8 == null ? "soundcloud" : var8;
               var0.activeStreamVideoId = "";
               var0.preview = false;
               LyricsZymu.LOG.info("[LyricsZymu-Music] Menggunakan jalur cadangan pre-resolve [{}] untuk '{}'", var0.activeStreamProvider, var0.title);
               putCachedStream(var0, var12, var0.streamUserAgent, "", var0.activeStreamProvider, var0.durationMs);
               return var12;
            }
         }

         LyricsZymu.LOG.info("[LyricsZymu-Music] Eskalasi lintas provider ke Slot 3+ (SoundCloud HLS prioritas) untuk '{}'", var0.title);
         String var13 = resolveSlot3FallbackStream(var0, true, 0L, var1);
         if (!var13.isEmpty() && !var0.rejectedStreamUrls.contains(var13)) {
            ensurePairedLyricsAsync(var0);
            return var13;
         }

         if (!isHostTripped("https://music-api.gdstudio.xyz")) {
            String[] var14 = resolveEffectiveFallbackMeta(var0);
            NativeMusicHub.StreamChoice var15 = resolveViaGdstudioJoox(var14[0], var14[1], var0, true);
            if (var15 == null || var15.url.isEmpty() || var0.rejectedStreamUrls.contains(var15.url)) {
               var15 = resolveViaUnifiedNetease(var14[0], var14[1], var0, true);
            }

            if (var15 != null && !var15.url.isEmpty() && !var0.rejectedStreamUrls.contains(var15.url)) {
               applyWinningStreamMetadata(var0, var15);
               var0.streamUserAgent = "";
               var0.activeStreamProvider = var15.providerTag;
               var0.activeStreamVideoId = var15.sourceId == null ? "" : var15.sourceId;
               putCachedStream(var0, var15.url, "", var0.activeStreamVideoId, var15.providerTag, var0.durationMs);
               ensurePairedLyricsAsync(var0);
               return var15.url;
            }
         }

         return "";
      } else {
         return "";
      }
   }

   private static String resolveYoutubeFreshCandidate(NativeAudioPlayer.NativeTrack var0, long var1, long var3, int var5) {
      if (var0 != null && !isCancelled(var1, var3)) {
         String[] var6 = sanitizeMetadataForFallback(var0.artist, var0.title);
         String var7 = var6[0];
         String var8 = var6[1];
         String var9 = (var7 + " " + var8).trim();
         if (var9.isEmpty()) {
            return "";
         }

         NativeMusicHub.SearchSession var10 = new NativeMusicHub.SearchSession(0L, var9);
         CompletableFuture var11 = CompletableFuture.supplyAsync(() -> collectYoutubeMusicRaw(var10, 12, 1), HUB_IO_POOL);
         CompletableFuture var12 = CompletableFuture.supplyAsync(() -> collectYoutubeWebRaw(var10, 12, 1), HUB_IO_POOL);
         ArrayList<NativeAudioPlayer.NativeTrack> var13 = new ArrayList();

         try {
            var13.addAll((Collection)var11.join());
         } catch (Throwable var25) {
         }

         try {
            var13.addAll((Collection)var12.join());
         } catch (Throwable var24) {
         }

         long var14 = var0.initialCatalogDurationMs > 0L ? var0.initialCatalogDurationMs : var0.durationMs;
         ArrayList<NativeMusicHub.Candidate> var16 = new ArrayList();
         HashSet var17 = new HashSet();
         String var18 = var0.requestQuery != null ? var0.requestQuery : "";

         for (NativeAudioPlayer.NativeTrack var20 : var13) {
            if (var20 != null
               && var20.ytVideoId != null
               && !var20.ytVideoId.isBlank()
               && var17.add(var20.ytVideoId)
               && !var0.failedIds.contains(var20.ytVideoId)
               && !hasDisallowedStrictAlt(var8, var7, var18, var20.title, var20.artist)) {
               int var21 = scoreMatch(var8, var7, var20.title, var20.artist, var18);
               if (var21 >= 45) {
                  if (var14 > 0L && var20.durationMs > 0L) {
                     if (var20.durationMs < 35000L) {
                        continue;
                     }

                     long var22 = Math.abs(var20.durationMs - var14);
                     if (var14 <= 600000L && var22 > 25000L || var14 > 600000L && var22 > var14 * 0.25) {
                        continue;
                     }
                  }

                  var21 = applyDurationScore(var21, var14, var20.durationMs, true);
                  if (var21 != Integer.MIN_VALUE) {
                     var16.add(new NativeMusicHub.Candidate(var20.ytVideoId, var20.title, var20.artist, var20.durationMs, var21));
                  }
               }
            }
         }

         var16.sort((var0x, var1x) -> Integer.compare(var1x.score, var0x.score));
         int var26 = 0;

         for (NativeMusicHub.Candidate var29 : var16) {
            if (var26 >= var5 || isCancelled(var1, var3)) {
               break;
            }

            var26++;
            String var30 = resolveYoutubeDirectStream(var29.id, var0, var1, var3);
            if (!var30.isEmpty() && !var0.rejectedStreamUrls.contains(var30)) {
               return var30;
            }

            var0.failedIds.add(var29.id);
            if (lastPlayerWasBotCheck) {
               LyricsZymu.LOG
                  .info("[LyricsZymu-Music] YouTube bot-check (LOGIN_REQUIRED) terdeteksi, hentikan loop kandidat YT dan langsung eskalasi ke fallback...");
               break;
            }
         }

         return "";
      } else {
         return "";
      }
   }

   private static String[] resolveEffectiveFallbackMeta(NativeAudioPlayer.NativeTrack var0) {
      if (var0 == null) {
         return new String[]{"", ""};
      }

      String[] var1 = sanitizeMetadataForFallback(var0.artist, var0.title);
      String var2 = var1[0];
      String var3 = var1[1];
      boolean var4 = (var2.isEmpty() || isPublisherOrLabelArtist(var0.artist)) && var0.ytVideoId != null && !var0.ytVideoId.isBlank();
      if (var4) {
         try {
            String var5 = "https://www.youtube.com/oembed?url="
               + URLEncoder.encode("https://www.youtube.com/watch?v=" + var0.ytVideoId, StandardCharsets.UTF_8)
               + "&format=json";
            String var6 = httpGetWithTimeouts(
               var5,
               "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
               "https://www.youtube.com/",
               "",
               2500,
               3000
            );
            if (var6 != null && var6.trim().startsWith("{")) {
               JsonObject var7 = JsonParser.parseString(var6).getAsJsonObject();
               String var8 = str(var7, "title");
               String var9 = str(var7, "author_name");
               if (!var8.isEmpty()) {
                  String[] var10 = sanitizeMetadataForFallback(var9, var8);
                  if (!var10[0].isEmpty() && !var10[1].isEmpty()) {
                     LyricsZymu.LOG.info("[LyricsZymu-Music] Metadata fallback diperkaya oEmbed: '{}' -> '{}' - '{}'", new Object[]{var8, var10[0], var10[1]});
                     return var10;
                  }
               }
            }
         } catch (Throwable var11) {
         }
      }

      return var1;
   }

   private static NativeMusicHub.StreamChoice resolveSlot3Choices(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      String[] var4 = sanitizeMetadataForFallback(var0, var1);
      String var5 = var4[0];
      String var6 = var4[1];
      if ((var5 + " " + var6).trim().isEmpty()) {
         return null;
      }

      CompletableFuture var7 = CompletableFuture.supplyAsync(() -> resolveViaSoundCloudProgressive(var5, var6, var2, var3), HUB_IO_POOL);
      CompletableFuture var8 = CompletableFuture.supplyAsync(() -> resolveViaAudius(var5, var6, var2, var3), HUB_IO_POOL);
      CompletableFuture var9 = CompletableFuture.supplyAsync(() -> resolveViaJioSaavn(var5, var6, var2, var3), HUB_IO_POOL);

      try {
         NativeMusicHub.StreamChoice var10 = (NativeMusicHub.StreamChoice)var7.get(8000L, TimeUnit.MILLISECONDS);
         if (var10 != null && !var10.url.isEmpty() && (var2 == null || !var2.rejectedStreamUrls.contains(var10.url))) {
            return var10;
         }
      } catch (Throwable var19) {
      }

      NativeMusicHub.StreamChoice var20 = null;
      NativeMusicHub.StreamChoice var11 = null;

      try {
         var20 = (NativeMusicHub.StreamChoice)var8.get(5500L, TimeUnit.MILLISECONDS);
      } catch (Throwable var18) {
      }

      try {
         var11 = (NativeMusicHub.StreamChoice)var9.get(5500L, TimeUnit.MILLISECONDS);
      } catch (Throwable var17) {
      }

      NativeMusicHub.StreamChoice var12 = null;

      for (NativeMusicHub.StreamChoice var16 : new NativeMusicHub.StreamChoice[]{var20, var11}) {
         if (var16 != null
            && !var16.url.isEmpty()
            && (var2 == null || !var2.rejectedStreamUrls.contains(var16.url))
            && (var12 == null || var16.score > var12.score)) {
            var12 = var16;
         }
      }

      return var12;
   }

   private static String resolveSlot3FallbackStream(NativeAudioPlayer.NativeTrack var0, boolean var1, long var2, long var4) {
      if (var0 != null && !isCancelled(var2, var4)) {
         String[] var6 = resolveEffectiveFallbackMeta(var0);
         NativeMusicHub.StreamChoice var7 = resolveSlot3Choices(var6[0], var6[1], var0, var1);
         if (!isCancelled(var2, var4) && var7 != null && !var7.url.isEmpty()) {
            applyWinningStreamMetadata(var0, var7);
            var0.streamUserAgent = "";
            var0.activeStreamProvider = var7.providerTag;
            var0.activeStreamVideoId = var7.sourceId == null ? "" : var7.sourceId;
            putCachedStream(var0, var7.url, "", var0.activeStreamVideoId, var7.providerTag, var0.durationMs);
            return var7.url;
         } else {
            return "";
         }
      } else {
         return "";
      }
   }

   private static void preResolveBackupStreamAsync(NativeAudioPlayer.NativeTrack var0, long var1, long var3) {
      if (var0 != null && !isCancelled(var1, var3)) {
         if (var0.localPath == null && (var0.streamUrl == null || !var0.streamUrl.startsWith("file:"))) {
            if (!"zymu".equals(var0.activeStreamProvider)
               || var0.streamUrl == null
               || var0.streamUrl.isBlank()
               || var0.preview
               || isStreamUrlExpired(var0.streamUrl)) {
               if (var0.backupStreamUrl == null || var0.backupStreamUrl.isBlank() || isStreamUrlExpired(var0.backupStreamUrl)) {
                  String var5 = var0.key();
                  if (var5 != null && !var5.isBlank() && PRE_RESOLVE_IN_FLIGHT.add(var5)) {
                     HUB_IO_POOL.submit(
                        () -> {
                           try {
                              if (isCancelled(var1, var3)) {
                                 return;
                              }

                              if (var0.localPath != null || var0.streamUrl != null && var0.streamUrl.startsWith("file:")) {
                                 return;
                              }

                              if (!"zymu".equals(var0.activeStreamProvider)
                                 || var0.streamUrl == null
                                 || var0.streamUrl.isBlank()
                                 || var0.preview
                                 || isStreamUrlExpired(var0.streamUrl)) {
                                 if (var0.backupStreamUrl != null && !var0.backupStreamUrl.isBlank() && !isStreamUrlExpired(var0.backupStreamUrl)) {
                                    return;
                                 }

                                 NativeMusicHub.StreamChoice var6 = resolveSlot3Choices(var0.artist, var0.title, var0, true);
                                 if (isCancelled(var1, var3)) {
                                    return;
                                 }

                                 if (var6 != null && !var6.url.isEmpty() && !var0.rejectedStreamUrls.contains(var6.url) && !var6.url.equals(var0.streamUrl)) {
                                    var0.backupStreamUrl = var6.url;
                                    var0.backupStreamUserAgent = "";
                                    var0.backupStreamProvider = var6.providerTag;
                                    LyricsZymu.LOG
                                       .debug("[LyricsZymu-Music] Pre-resolve jalur cadangan siap [{}] untuk '{}'", new Object[]{var6.providerTag, var0.title});
                                 }

                                 return;
                              }
                           } catch (Throwable var10) {
                              return;
                           } finally {
                              PRE_RESOLVE_IN_FLIGHT.remove(var5);
                           }
                        }
                     );
                  }
               }
            }
         }
      }
   }

   private static void ensurePairedLyricsAsync(NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null && !var0.title.isEmpty() && var0.durationMs <= 900000L) {
         if (LyricsFetcher.getPairedLyrics(var0.id, var0.artist, var0.title, var0.durationMs) == null) {
            String var1 = (var0.id + "|" + var0.artist + "|" + var0.title).toLowerCase(Locale.ROOT);
            if (LYRICS_IN_FLIGHT.add(var1)) {
               LYRICS_BG_POOL.submit(() -> {
                  try {
                     ensurePairedLyricsForTrack(var0);
                  } finally {
                     LYRICS_IN_FLIGHT.remove(var1);
                  }
               });
            }
         }
      }
   }

   private static void ensurePairedLyricsForTrack(NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null && !var0.title.isEmpty() && var0.durationMs <= 900000L) {
         if (LyricsFetcher.getPairedLyrics(var0.id, var0.artist, var0.title, var0.durationMs) == null) {
            try {
               Lyrics var1 = LyricsFetcher.fetchUnified(var0.id, var0.artist, var0.title, var0.album, var0.durationMs);
               if (var1 != null && var1.synced) {
                  LyricsFetcher.registerPairedLyrics(var0.id, var0.artist, var0.title, var1, var0.durationMs);
               }
            } catch (Throwable var2) {
            }
         }
      }
   }

   private static void applyWinningStreamMetadata(NativeAudioPlayer.NativeTrack var0, NativeMusicHub.StreamChoice var1) {
      if (var0 != null && var1 != null && var1.url != null && !var1.url.isEmpty()) {
         synchronized (var0) {
            var0.preview = false;
            if (var1.durationMs > 0L && (var0.durationMs <= 0L || Math.abs(var1.durationMs - var0.durationMs) <= 6000L)) {
               var0.durationMs = var1.durationMs;
            }
         }
      }
   }

   private static int applyDurationScore(int var0, long var1, long var3, boolean var5) {
      if (var1 > 0L && var3 > 0L) {
         long var6 = Math.abs(var3 - var1);
         if (!var5 && var6 > 6000L) {
            return Integer.MIN_VALUE;
         }

         if (var6 > 6000L) {
            return var0 - 350 - (int)Math.min(400L, (var6 - 6000L) / 250L);
         }

         int var8 = 160 - (int)(var6 * 160L / 6000L);
         return var0 + var8;
      } else {
         return var0;
      }
   }

   private static String resolveCatalogFullStream(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      return resolveCatalogFullStream(var0, var1, var2, var3, 0L);
   }

   private static String resolveCatalogFullStream(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3, long var4) {
      if (isPlayCancelled(var4)) {
         return "";
      }

      String var7 = var0 == null ? "" : var0.trim();
      String var6 = var1 == null ? "" : var1.trim();
      if ((var7 + " " + var6).trim().isEmpty()) {
         return "";
      }

      long var9 = var2 != null ? var2.durationMs : 0L;
      boolean var11 = isHostTripped("https://music-api.gdstudio.xyz");
      CompletableFuture var12 = var11
         ? CompletableFuture.completedFuture(null)
         : CompletableFuture.supplyAsync(() -> resolveViaUnifiedNetease(var7, var6, var2, var3), HUB_IO_POOL);
      CompletableFuture var13 = CompletableFuture.supplyAsync(() -> resolveViaSoundCloudProgressive(var7, var6, var2, var3), HUB_IO_POOL);
      CompletableFuture var14 = CompletableFuture.supplyAsync(() -> resolveViaAudius(var7, var6, var2, var3), HUB_IO_POOL);
      CompletableFuture var15 = CompletableFuture.supplyAsync(() -> resolveViaJioSaavn(var7, var6, var2, var3), HUB_IO_POOL);
      NativeMusicHub.StreamChoice var16 = null;
      if (!var11) {
         try {
            NativeMusicHub.StreamChoice var17 = (NativeMusicHub.StreamChoice)var12.get(1800L, TimeUnit.MILLISECONDS);
            if (var17 != null && !var17.url.isEmpty()) {
               boolean var18 = var9 <= 0L || var17.durationMs > 0L && Math.abs(var17.durationMs - var9) <= 1500L;
               if (var18 && var17.score >= (var9 > 0L ? 210 : 115)) {
                  applyWinningStreamMetadata(var2, var17);
                  if (var2 != null) {
                     var2.activeStreamProvider = "zymu";
                     var2.activeStreamVideoId = var17.sourceId;
                  }

                  return var17.url;
               }

               var16 = var17;
            }
         } catch (Throwable var27) {
         }
      }

      if (isPlayCancelled(var4)) {
         return "";
      }

      NativeMusicHub.StreamChoice var28 = null;
      NativeMusicHub.StreamChoice var29 = null;
      NativeMusicHub.StreamChoice var19 = null;

      try {
         var28 = (NativeMusicHub.StreamChoice)var13.join();
      } catch (Throwable var26) {
      }

      if (isPlayCancelled(var4)) {
         return "";
      }

      try {
         var29 = (NativeMusicHub.StreamChoice)var14.join();
      } catch (Throwable var25) {
      }

      if (isPlayCancelled(var4)) {
         return "";
      }

      try {
         var19 = (NativeMusicHub.StreamChoice)var15.join();
      } catch (Throwable var24) {
      }

      if (isPlayCancelled(var4)) {
         return "";
      }

      for (NativeMusicHub.StreamChoice var23 : new NativeMusicHub.StreamChoice[]{var28, var29, var19}) {
         if (var23 != null && !var23.url.isEmpty() && (var16 == null || var23.score > var16.score)) {
            var16 = var23;
         }
      }

      if (var16 != null && !var16.url.isEmpty()) {
         applyWinningStreamMetadata(var2, var16);
         if (var2 != null) {
            var2.activeStreamProvider = var16.providerTag;
            var2.activeStreamVideoId = var16.sourceId;
         }

         return var16.url;
      } else {
         return "";
      }
   }

   private static NativeMusicHub.StreamChoice resolveViaUnifiedNetease(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      if (isHostTripped("https://music-api.gdstudio.xyz")) {
         return null;
      }

      try {
         String[] var4 = sanitizeMetadataForFallback(var0, var1);
         String var5 = var4[0];
         String var6 = var4[1];
         ArrayList<NativeMusicHub.Candidate> var16 = new ArrayList();
         long var14 = var2 != null ? var2.durationMs : 0L;
         String var13;
         if (var2 != null
            && var2.id != null
            && var2.id.startsWith("ne-")
            && !(var13 = var2.id.substring(3).trim()).isEmpty()
            && !var2.failedIds.contains(var13)) {
            var16.add(new NativeMusicHub.Candidate(var13, var6, var5, var14, 1000));
         }

         var13 = (var5 + " " + var6).trim();
         if (var13.isEmpty()) {
            return null;
         }

         String var12;
         JsonObject var19;
         if ((var12 = httpGetNetease("https://music.163.com/api/search/get?s=" + URLEncoder.encode(var13, StandardCharsets.UTF_8) + "&type=1&limit=12"))
               != null
            && var12.trim().startsWith("{")
            && (var19 = JsonParser.parseString(var12).getAsJsonObject()).has("result")
            && var19.get("result").isJsonObject()
            && var19.getAsJsonObject("result").has("songs")) {
            for (JsonElement var21 : var19.getAsJsonObject("result").getAsJsonArray("songs")) {
               if (var21.isJsonObject()) {
                  JsonObject var10 = var21.getAsJsonObject();
                  String var9 = str(var10, "id");
                  String var8 = str(var10, "name");
                  if (!var9.isEmpty() && !var8.isEmpty() && (var2 == null || !var2.failedIds.contains(var9))) {
                     StringBuilder var7 = new StringBuilder();
                     if (var10.has("artists") && var10.get("artists").isJsonArray()) {
                        for (JsonElement var23 : var10.getAsJsonArray("artists")) {
                           String var24;
                           if (var23.isJsonObject() && !(var24 = str(var23.getAsJsonObject(), "name")).isEmpty()) {
                              if (var7.length() > 0) {
                                 var7.append(", ");
                              }

                              var7.append(var24);
                           }
                        }
                     }

                     String var54 = var7.toString();
                     String var57 = var2 != null && var2.requestQuery != null ? var2.requestQuery : "";
                     if (!hasDisallowedStrictAlt(var6, var5, var57, var8, var54)) {
                        long var60 = longVal(var10, "duration");
                        int var26 = scoreMatch(var6, var5, var8, var54, var57);
                        if (var26 >= (var3 ? 10 : 35)) {
                           var26 = applyDurationScore(var26, var14, var60, var3);
                           if (var26 != Integer.MIN_VALUE) {
                              var16.add(new NativeMusicHub.Candidate(var9, var8, var54, var60, var26));
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var16.isEmpty() && !isHostTripped("https://music-api.gdstudio.xyz")) {
            NativeMusicHub.HttpCallResult var50 = httpGetStatusAndBody(
               "https://music-api.gdstudio.xyz/api.php?types=search&source=netease&name=" + URLEncoder.encode(var13, StandardCharsets.UTF_8) + "&count=8",
               "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
               "",
               "",
               4000,
               5000
            );
            if (var50.statusCode == 503 || var50.statusCode == 429 || isHostTripped("https://music-api.gdstudio.xyz")) {
               LyricsZymu.LOG
                  .info("[LyricsZymu-Music] Circuit breaker gdstudio aktif (HTTP {}), langsung lanjut fallback Slot 2 / Slot 3...", var50.statusCode);
               return null;
            }

            String var11 = var50.body;
            if (var11 != null && var11.trim().startsWith("[")) {
               String var52 = var2 != null && var2.requestQuery != null ? var2.requestQuery : "";

               for (JsonElement var58 : JsonParser.parseString(var11).getAsJsonArray()) {
                  if (var58.isJsonObject()) {
                     JsonObject var47 = var58.getAsJsonObject();
                     String var46 = str(var47, "url_id");
                     if (var46.isEmpty()) {
                        var46 = str(var47, "id");
                     }

                     String var44 = str(var47, "name");
                     String var43 = joinArtists(var47.get("artist"));
                     int var61;
                     if (!var46.isEmpty()
                        && !var44.isEmpty()
                        && (var2 == null || !var2.failedIds.contains(var46))
                        && !hasDisallowedStrictAlt(var6, var5, var52, var44, var43)
                        && (var61 = scoreMatch(var6, var5, var44, var43, var52)) >= (var3 ? 10 : 35)) {
                        var16.add(new NativeMusicHub.Candidate(var46, var44, var43, 0L, var61));
                     }
                  }
               }
            }
         }

         var16.sort((var0x, var1x) -> Integer.compare(var1x.score, var0x.score));
         String var48 = "";
         NativeMusicHub.Candidate var51 = null;
         int var53 = var16.isEmpty() ? 0 : ((NativeMusicHub.Candidate)var16.get(0)).score;

         label354:
         for (int var56 = 0; var56 < Math.min(4, var16.size()); var56++) {
            if (isHostTripped("https://music-api.gdstudio.xyz")) {
               LyricsZymu.LOG.info("[LyricsZymu-Music] Circuit breaker gdstudio aktif di tengah resolve, langsung lanjut Slot 2 / Slot 3...");
               return null;
            }

            NativeMusicHub.Candidate var59 = (NativeMusicHub.Candidate)var16.get(var56);
            if (var51 != null && var59.score < var53 - 20) {
               break;
            }

            String var45 = "";

            for (String var27 : new String[]{"320", "192", "128"}) {
               if (isHostTripped("https://music-api.gdstudio.xyz")) {
                  return null;
               }

               NativeMusicHub.HttpCallResult var28 = httpGetStatusAndBody(
                  "https://music-api.gdstudio.xyz/api.php?types=url&source=netease&id=" + URLEncoder.encode(var59.id, StandardCharsets.UTF_8) + "&br=" + var27,
                  "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
                  "",
                  "",
                  4000,
                  5000
               );
               if (var28.statusCode == 503 || var28.statusCode == 429 || isHostTripped("https://music-api.gdstudio.xyz")) {
                  LyricsZymu.LOG
                     .info("[LyricsZymu-Music] gdstudio mengembalikan HTTP {} (breaker 300s aktif), langsung lanjut Slot 2 / Slot 3...", var28.statusCode);
                  return null;
               }

               String var29 = var28.body;
               if (var29 != null && var29.trim().startsWith("{")) {
                  JsonObject var30 = JsonParser.parseString(var29).getAsJsonObject();
                  String var31 = str(var30, "url");
                  long var32 = longVal(var30, "size");
                  long var34 = var59.durationMs > 60000L ? var59.durationMs / 1000L : 0L;
                  long var36 = "320".equals(var27) ? 22000L : ("192".equals(var27) ? 14000L : 10500L);
                  long var38 = var34 > 0L ? Math.max(1000000L, var34 * var36) : 1000000L;
                  boolean var40 = var2 != null && var2.rejectedStreamUrls.contains(var31);
                  if (!var31.isEmpty()
                     && !var40
                     && !isDeprecatedPreviewUrl(var31)
                     && !isStreamUrlExpired(var31)
                     && (var32 <= 0L || var32 >= var38)
                     && probeAudioStream(var31)) {
                     var45 = var31;
                     if (!var45.isEmpty()) {
                        long var63 = var59.durationMs > 0L ? var59.durationMs : var14;
                        Lyrics var66 = null;

                        try {
                           long var67 = Long.parseLong(var59.id);
                           var66 = LyricsFetcher.fetchNeteaseLyricsById(var67, var5, var6, var63);
                        } catch (Throwable var41) {
                        }

                        if (var66 != null && var66.synced) {
                           if (var2 != null) {
                              long var68 = var2.durationMs > 0L ? var2.durationMs : var59.durationMs;
                              LyricsFetcher.registerPairedLyrics(var2.id, var2.artist, var2.title, var66, var68);
                           }

                           return new NativeMusicHub.StreamChoice(var45, var59.score + 20, var59.durationMs, "zymu", var59.id);
                        }

                        if (var51 == null) {
                           var48 = var45;
                           var51 = var59;
                        }
                     }
                     continue label354;
                  }
               }
            }
            break;
         }

         if (var51 != null && !var48.isEmpty()) {
            return new NativeMusicHub.StreamChoice(var48, var51.score, var51.durationMs, "zymu", var51.id);
         }
      } catch (Throwable var42) {
         LyricsZymu.LOG.warn("[LyricsZymu-Music] Error Slot 1 (zymu) untuk '{}': {}, lanjut fallback...", new Object[]{var1, var42.toString()});
      }

      return null;
   }

   private static NativeMusicHub.StreamChoice resolveViaGdstudioJoox(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      if (isHostTripped("https://music-api.gdstudio.xyz")) {
         return null;
      }

      try {
         String[] var4 = sanitizeMetadataForFallback(var0, var1);
         String var5 = var4[0];
         String var6 = var4[1];
         String var7 = (var5 + " " + var6).trim();
         if (var7.isEmpty()) {
            return null;
         }

         NativeMusicHub.HttpCallResult var8 = httpGetStatusAndBody(
            "https://music-api.gdstudio.xyz/api.php?types=search&source=joox&name=" + URLEncoder.encode(var7, StandardCharsets.UTF_8) + "&count=6",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
            "",
            "",
            4000,
            5000
         );
         if (var8.statusCode == 503 || var8.statusCode == 429 || isHostTripped("https://music-api.gdstudio.xyz")) {
            return null;
         }

         String var9 = var8.body;
         if (var9 == null || !var9.trim().startsWith("[")) {
            return null;
         }

         ArrayList<NativeMusicHub.Candidate> var10 = new ArrayList();

         for (JsonElement var12 : JsonParser.parseString(var9).getAsJsonArray()) {
            if (var12.isJsonObject()) {
               JsonObject var13 = var12.getAsJsonObject();
               String var14 = str(var13, "url_id");
               if (var14.isEmpty()) {
                  var14 = str(var13, "id");
               }

               String var15 = str(var13, "name");
               String var16 = joinArtists(var13.get("artist"));
               if (!var14.isEmpty() && !var15.isEmpty() && (var2 == null || !var2.failedIds.contains("jx-" + var14))) {
                  String var17 = var2 != null && var2.requestQuery != null ? var2.requestQuery : "";
                  if (!hasDisallowedStrictAlt(var6, var5, var17, var15, var16)) {
                     int var18 = scoreMatch(var6, var5, var15, var16, var17);
                     if (var18 >= (var3 ? 15 : 35)) {
                        var10.add(new NativeMusicHub.Candidate(var14, var15, var16, 0L, var18));
                     }
                  }
               }
            }
         }

         var10.sort((var0x, var1x) -> Integer.compare(var1x.score, var0x.score));

         for (int var24 = 0; var24 < Math.min(3, var10.size()); var24++) {
            if (isHostTripped("https://music-api.gdstudio.xyz")) {
               return null;
            }

            NativeMusicHub.Candidate var25 = (NativeMusicHub.Candidate)var10.get(var24);

            for (String var29 : new String[]{"320", "192", "128"}) {
               if (isHostTripped("https://music-api.gdstudio.xyz")) {
                  return null;
               }

               NativeMusicHub.HttpCallResult var30 = httpGetStatusAndBody(
                  "https://music-api.gdstudio.xyz/api.php?types=url&source=joox&id=" + URLEncoder.encode(var25.id, StandardCharsets.UTF_8) + "&br=" + var29,
                  "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
                  "",
                  "",
                  4000,
                  5000
               );
               if (var30.statusCode == 503 || var30.statusCode == 429 || isHostTripped("https://music-api.gdstudio.xyz")) {
                  return null;
               }

               if (var30.body != null && var30.body.trim().startsWith("{")) {
                  JsonObject var31 = JsonParser.parseString(var30.body).getAsJsonObject();
                  String var19 = str(var31, "url");
                  long var20 = longVal(var31, "size");
                  boolean var22 = var2 != null && var2.rejectedStreamUrls.contains(var19);
                  if (!var19.isEmpty()
                     && !var22
                     && !isDeprecatedPreviewUrl(var19)
                     && !isStreamUrlExpired(var19)
                     && (var20 <= 0L || var20 >= 1000000L)
                     && probeAudioStream(var19)) {
                     LyricsZymu.LOG
                        .info("[LyricsZymu-Music] Resolved JOOX '{}' - '{}' (br={}, score={})", new Object[]{var25.artist, var25.title, var29, var25.score});
                     return new NativeMusicHub.StreamChoice(var19, var25.score + 8, var25.durationMs, "joox", "jx-" + var25.id);
                  }
               }
            }
         }
      } catch (Throwable var23) {
         LyricsZymu.LOG.warn("[LyricsZymu-Music] Error JOOX fallback untuk '{}': {}", new Object[]{var1, var23.toString()});
      }

      return null;
   }

   private static NativeMusicHub.StreamChoice resolveViaJioSaavn(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      try {
         String[] var4 = sanitizeMetadataForFallback(var0, var1);
         String var5 = var4[0];
         String var6 = var4[1];
         if (var5.isEmpty() || var6.isEmpty()) {
            return null;
         }

         String var8 = (var5 + " " + var6).trim();
         String var9 = httpGetWithTimeouts(
            "https://www.jiosaavn.com/api.php?__call=search.getResults&_format=json&_marker=0&api_version=4&ctx=web6dot0&n=8&p=1&q="
               + URLEncoder.encode(var8, StandardCharsets.UTF_8),
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
            "",
            "",
            4000,
            4000
         );
         if (var9 == null || !var9.trim().startsWith("{")) {
            return null;
         }

         JsonObject var10 = JsonParser.parseString(var9).getAsJsonObject();
         if (!var10.has("results") || !var10.get("results").isJsonArray()) {
            return null;
         }

         long var11 = var2 != null ? var2.durationMs : 0L;
         ArrayList<NativeMusicHub.Candidate> var13 = new ArrayList();

         for (JsonElement var15 : var10.getAsJsonArray("results")) {
            if (var15.isJsonObject()) {
               JsonObject var19 = var15.getAsJsonObject();
               String var7 = str(var19, "title");
               JsonObject var20 = var19.has("more_info") && var19.get("more_info").isJsonObject() ? var19.getAsJsonObject("more_info") : null;
               String var18;
               if (var20 != null && !(var18 = str(var20, "encrypted_media_url")).isEmpty()) {
                  long var21 = 0L;

                  try {
                     String var17 = str(var20, "duration");
                     if (!var17.isEmpty()) {
                        var21 = Long.parseLong(var17);
                     }
                  } catch (Throwable var25) {
                  }

                  if (var21 <= 0L || var21 >= 45L) {
                     String var32 = str(var20, "singers");
                     if (var32.isEmpty()) {
                        var32 = str(var19, "subtitle");
                     }

                     if (!(artistSimilarity(var5, var32) < 0.75)) {
                        String var23 = var2 != null && var2.requestQuery != null ? var2.requestQuery : "";
                        int var16;
                        if (!hasDisallowedStrictAlt(var6, var5, var23, var7, var32) && (var16 = scoreMatch(var6, var5, var7, var32, var23)) >= 45) {
                           var16 = applyDurationScore(var16, var11, var21 * 1000L, var3);
                           if (var16 != Integer.MIN_VALUE && var16 >= 50) {
                              NativeMusicHub.Candidate var24 = new NativeMusicHub.Candidate(var18, var7, var32, var21 * 1000L, var16);
                              var24.flag = "true".equalsIgnoreCase(str(var20, "320kbps"));
                              var13.add(var24);
                           }
                        }
                     }
                  }
               }
            }
         }

         var13.sort((var0x, var1x) -> Integer.compare(var1x.score, var0x.score));

         for (int var28 = 0; var28 < Math.min(2, var13.size()); var28++) {
            NativeMusicHub.Candidate var29 = (NativeMusicHub.Candidate)var13.get(var28);
            String var31 = decryptJioSaavnUrl(var29.id);
            if (!var31.isEmpty()) {
               String var27 = var29.flag ? var31.replace("_96.mp4", "_320.mp4") : var31.replace("_96.mp4", "_160.mp4");
               if ((var2 == null || !var2.rejectedStreamUrls.contains(var27))
                  && probeAudioStream(
                     var27, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36", 4000
                  )) {
                  return new NativeMusicHub.StreamChoice(var27, var29.score + 4, var29.durationMs, "jiosaavn", "");
               }
            }
         }
      } catch (Throwable var26) {
      }

      return null;
   }

   private static NativeMusicHub.StreamChoice resolveViaAudius(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      try {
         String[] var4 = sanitizeMetadataForFallback(var0, var1);
         String var5 = var4[0];
         String var6 = var4[1];
         if (var5.isEmpty() || var6.isEmpty()) {
            return null;
         }

         String var7 = (var5 + " " + var6).trim();
         String var8 = httpGet("https://api.audius.co/v1/tracks/search?query=" + URLEncoder.encode(var7, StandardCharsets.UTF_8) + "&app_name=LyricsZymu");
         if (var8 == null || !var8.trim().startsWith("{")) {
            return null;
         }

         JsonObject var9 = JsonParser.parseString(var8).getAsJsonObject();
         if (!var9.has("data") || !var9.get("data").isJsonArray()) {
            return null;
         }

         long var10 = var2 != null ? var2.durationMs : 0L;
         String var12 = normalizeKeywordText((var6 == null ? "" : var6) + " " + var5);
         ArrayList<NativeMusicHub.Candidate> var13 = new ArrayList();

         for (JsonElement var15 : var9.getAsJsonArray("data")) {
            if (var15.isJsonObject()) {
               JsonObject var20 = var15.getAsJsonObject();
               String var21 = str(var20, "id");
               String var22 = str(var20, "title");
               long var18 = longVal(var20, "duration");
               if (!var21.isEmpty() && !var22.isEmpty() && (var18 <= 0L || var18 >= 45L) && (var2 == null || !var2.failedIds.contains("au-" + var21))) {
                  JsonObject var23 = var20.has("user") && var20.get("user").isJsonObject() ? var20.getAsJsonObject("user") : null;
                  if (var23 != null && boolVal(var23, "is_verified")) {
                     String var16 = str(var23, "name");
                     if (!(artistSimilarity(var5, var16) < 0.75)) {
                        String var24 = normalizeKeywordText(var22);
                        if (!var24.contains("8d")
                              && !var24.contains("432hz")
                              && !var24.contains("reverb")
                              && !var24.contains("bass boosted")
                              && !var24.contains("pitch")
                           || var12.contains("8d")
                           || var12.contains("432hz")
                           || var12.contains("reverb")
                           || var12.contains("pitch")) {
                           String var25 = var2 != null && var2.requestQuery != null ? var2.requestQuery : "";
                           if (!hasDisallowedStrictAlt(var6, var5, var25, var22, var16)) {
                              int var17 = scoreMatch(var6, var5, var22, var16, var25);
                              if (var17 >= 45) {
                                 var17 = applyDurationScore(var17, var10, var18 * 1000L, var3);
                                 if (var17 != Integer.MIN_VALUE && var17 >= 50) {
                                    var13.add(new NativeMusicHub.Candidate(var21, var22, var16, var18 * 1000L, var17));
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         var13.sort((var0x, var1x) -> Integer.compare(var1x.score, var0x.score));

         for (int var27 = 0; var27 < Math.min(2, var13.size()); var27++) {
            NativeMusicHub.Candidate var28 = (NativeMusicHub.Candidate)var13.get(var27);
            String var29 = "https://api.audius.co/v1/tracks/" + URLEncoder.encode(var28.id, StandardCharsets.UTF_8) + "/stream?app_name=LyricsZymu";
            if ((var2 == null || !var2.rejectedStreamUrls.contains(var29)) && probeAudioStream(var29)) {
               return new NativeMusicHub.StreamChoice(var29, var28.score, var28.durationMs, "audius", "au-" + var28.id);
            }
         }
      } catch (Throwable var26) {
      }

      return null;
   }

   private static NativeMusicHub.StreamChoice resolveViaSoundCloudProgressive(String var0, String var1, NativeAudioPlayer.NativeTrack var2, boolean var3) {
      try {
         String[] var4 = sanitizeMetadataForFallback(var0, var1);
         String var5 = var4[0];
         String var6 = var4[1];
         String var7 = (var5 + " " + var6).trim();
         if (var7.isEmpty()) {
            return null;
         }

         String var8 = getSoundCloudClientId();
         if (var8.isEmpty()) {
            return null;
         }

         String var9 = httpGet(
            "https://api-v2.soundcloud.com/search/tracks?q=" + URLEncoder.encode(var7, StandardCharsets.UTF_8) + "&client_id=" + var8 + "&limit=15"
         );
         if (var9 == null || !var9.trim().startsWith("{")) {
            cachedSoundCloudClientId = "";
            return null;
         }

         JsonObject var10 = JsonParser.parseString(var9).getAsJsonObject();
         if (!var10.has("collection") || !var10.get("collection").isJsonArray()) {
            return null;
         }

         long var11 = var2 != null ? var2.durationMs : 0L;
         ArrayList var13 = new ArrayList();
         ArrayList var14 = new ArrayList();

         for (JsonElement var16 : var10.getAsJsonArray("collection")) {
            if (var16.isJsonObject()) {
               JsonObject var17 = var16.getAsJsonObject();
               String var18 = str(var17, "id");
               if (var18.isEmpty() || var2 == null || !var2.failedIds.contains("sc-" + var18)) {
                  long var19 = longVal(var17, "duration");
                  if (var19 >= 45000L) {
                     String var21 = str(var17, "policy").toUpperCase(Locale.ROOT);
                     long var22 = longVal(var17, "full_duration");
                     if (!"SNIP".equals(var21) && !"BLOCK".equals(var21) && (var22 <= var19 + 15000L || !(var19 < var22 * 0.75))) {
                        String var24 = str(var17, "title");
                        String var25 = var17.has("user") && var17.get("user").isJsonObject() ? str(var17.getAsJsonObject("user"), "username") : "";
                        String var26 = var2 != null && var2.requestQuery != null ? var2.requestQuery : "";
                        if (!hasDisallowedStrictAlt(var6, var5, var26, var24, var25)) {
                           int var27 = scoreMatch(var6, var5, var24, var25, var26);
                           if (var27 >= (var3 ? 20 : 40)) {
                              var27 = applyDurationScore(var27, var11, var19, var3);
                              if (var27 != Integer.MIN_VALUE && var27 >= 50) {
                                 JsonObject var28 = var17.has("media") && var17.get("media").isJsonObject() ? var17.getAsJsonObject("media") : null;
                                 if (var28 != null && var28.has("transcodings") && var28.get("transcodings").isJsonArray()) {
                                    var13.add(var17);
                                    var14.add(var27);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         Integer[] var40 = new Integer[var13.size()];

         for (int var41 = 0; var41 < var40.length; var41++) {
            var40[var41] = var41;
         }

         Arrays.sort(var40, (var1x, var2x) -> Integer.compare((Integer)var14.get(var2x), (Integer)var14.get(var1x)));

         for (int var42 = 0; var42 < Math.min(4, var40.length); var42++) {
            JsonObject var43 = (JsonObject)var13.get(var40[var42]);
            int var44 = (Integer)var14.get(var40[var42]);
            String var45 = str(var43, "id");
            long var20 = longVal(var43, "duration");
            String var46 = str(var43, "track_authorization");
            JsonArray var23 = var43.getAsJsonObject("media").getAsJsonArray("transcodings");
            ArrayList var47 = new ArrayList();

            for (JsonElement var50 : var23) {
               if (var50.isJsonObject()) {
                  JsonObject var53 = var50.getAsJsonObject();
                  if (!boolVal(var53, "snipped")) {
                     String var55 = str(var53, "url").toLowerCase(Locale.ROOT);
                     if (!var55.contains("api-v2.soundcloud.com/media/") || !var55.contains("/stream/hls")) {
                        var47.add(var53);
                     }
                  }
               }
            }

            var47.sort((var0x, var1x) -> Integer.compare(scoreSoundCloudTranscoding(var1x), scoreSoundCloudTranscoding(var0x)));

            for (JsonObject var51 : var47) {
               JsonObject var54 = var51.has("format") && var51.get("format").isJsonObject() ? var51.getAsJsonObject("format") : null;
               if (var54 != null) {
                  String var56 = str(var54, "protocol").toLowerCase(Locale.ROOT);
                  if ("hls".equals(var56) || "progressive".equals(var56)) {
                     String var29 = str(var51, "url");
                     if (!var29.isEmpty()) {
                        String var30 = var29.toLowerCase(Locale.ROOT);
                        if (!var30.contains("api-v2.soundcloud.com/media/") || !var30.contains("/stream/hls")) {
                           boolean var31 = var30.contains("playback.media-streaming.soundcloud.cloud") || var30.contains("cf-hls-media.sndcdn.com");
                           if (var31 && var30.contains(".m3u8") && (var2 == null || !var2.rejectedStreamUrls.contains(var29)) && probeHlsPlaylist(var29)) {
                              LyricsZymu.LOG
                                 .info(
                                    "[LyricsZymu-Music] Resolved SoundCloud (modern-hls) '{}' -> {} (score={})",
                                    new Object[]{str(var43, "title"), var29, var44}
                                 );
                              return new NativeMusicHub.StreamChoice(var29, var44 + 14, var20, "soundcloud", var45.isEmpty() ? "" : "sc-" + var45);
                           }

                           String var32 = var29.contains("?") ? "&" : "?";
                           String var33 = var31
                              ? var29
                              : var29
                                 + var32
                                 + "client_id="
                                 + var8
                                 + (var46.isEmpty() ? "" : "&track_authorization=" + URLEncoder.encode(var46, StandardCharsets.UTF_8));
                           NativeMusicHub.HttpCallResult var34 = httpGetStatusAndBody(
                              var33,
                              "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
                              "",
                              "",
                              4000,
                              5000
                           );
                           if (var34.statusCode != 401 && var34.statusCode != 403) {
                              if (var34.statusCode != 404) {
                                 String var35 = var34.body;
                                 if (var35 != null && !var35.isBlank()) {
                                    String var36 = "";
                                    if (var35.contains("#EXTM3U")) {
                                       var36 = var33;
                                    } else if (var35.trim().startsWith("{")) {
                                       var36 = str(JsonParser.parseString(var35).getAsJsonObject(), "url");
                                    }

                                    if (!var36.isEmpty() && (var2 == null || !var2.rejectedStreamUrls.contains(var36)) && !isStreamUrlExpired(var36)) {
                                       boolean var37 = "hls".equals(var56)
                                          || var36.contains("playback.media-streaming.soundcloud.cloud")
                                          || var36.contains("cf-hls-media.sndcdn.com")
                                          || var36.contains("playlist.m3u8");
                                       boolean var38 = var37 ? probeHlsPlaylist(var36) : probeAudioStream(var36);
                                       if (var38) {
                                          LyricsZymu.LOG
                                             .info(
                                                "[LyricsZymu-Music] Resolved SoundCloud ({}) '{}' -> {} (score={})",
                                                new Object[]{var37 ? "hls" : var56, str(var43, "title"), var36, var44}
                                             );
                                          return new NativeMusicHub.StreamChoice(
                                             var36, var44 + (var37 ? 12 : 6), var20, "soundcloud", var45.isEmpty() ? "" : "sc-" + var45
                                          );
                                       }
                                    }
                                 }
                              }
                           } else {
                              cachedSoundCloudClientId = "";
                           }
                        }
                     }
                  }
               }
            }
         }
      } catch (Throwable var39) {
      }

      return null;
   }

   private static int scoreSoundCloudTranscoding(JsonObject var0) {
      JsonObject var1 = var0.has("format") && var0.get("format").isJsonObject() ? var0.getAsJsonObject("format") : null;
      if (var1 == null) {
         return -1;
      } else {
         String var2 = str(var1, "protocol").toLowerCase(Locale.ROOT);
         String var3 = str(var1, "mime_type").toLowerCase(Locale.ROOT);
         String var4 = str(var0, "url").toLowerCase(Locale.ROOT);
         if (var4.contains("api-v2.soundcloud.com/media/") && var4.contains("/stream/hls")) {
            return -1;
         } else {
            int var5 = !var4.contains("playback.media-streaming.soundcloud.cloud") && !var4.contains("cf-hls-media.sndcdn.com") ? 0 : 40;
            int var6 = !var4.contains("/hls") && !var4.contains(".m3u8") ? 0 : 5;
            if ("hls".equals(var2) && var3.contains("mpeg")) {
               return 100 + var5 + var6;
            } else if ("hls".equals(var2) && var3.contains("mp4")) {
               return 90 + var5 + var6;
            } else if ("hls".equals(var2)) {
               return 80 + var5 + var6;
            } else if ("progressive".equals(var2) && var3.contains("mpeg")) {
               return 50;
            } else {
               return "progressive".equals(var2) ? 40 : 0;
            }
         }
      }
   }

   private static boolean probeHlsPlaylist(String var0) {
      if (var0 != null && !var0.isBlank() && !isStreamUrlExpired(var0)) {
         String var1 = httpGet(var0);
         return var1 != null && var1.contains("#EXTM3U") && (var1.contains("#EXTINF") || var1.contains("#EXT-X-STREAM-INF"));
      } else {
         return false;
      }
   }

   private static synchronized String fetchYoutubeVisitorData() {
      long var0 = System.currentTimeMillis();
      if (!cachedVisitorData.isEmpty() && var0 - cachedVisitorDataAt < 1800000L) {
         return cachedVisitorData;
      }

      try {
         JsonObject var2 = new JsonObject();
         var2.addProperty("clientName", "ANDROID_VR");
         var2.addProperty("clientVersion", "1.60.19");
         var2.addProperty("hl", "en");
         var2.addProperty("gl", "US");
         var2.addProperty("deviceMake", "Oculus");
         var2.addProperty("deviceModel", "Quest 3");
         var2.addProperty("osName", "Android");
         var2.addProperty("osVersion", "12L");
         var2.addProperty("androidSdkVersion", 32);
         JsonObject var3 = new JsonObject();
         var3.add("client", var2);
         JsonObject var4 = new JsonObject();
         var4.add("context", var3);
         String var5 = httpPostJsonYoutube(
            "https://www.youtube.com/youtubei/v1/visitor_id?prettyPrint=false",
            var4.toString(),
            "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip",
            "28",
            "1.60.19",
            ""
         );
         if (var5 != null && var5.trim().startsWith("{")) {
            JsonObject var6 = JsonParser.parseString(var5).getAsJsonObject();
            String var7 = str(var6, "visitorData");
            if (var7.isEmpty() && var6.has("responseContext") && var6.get("responseContext").isJsonObject()) {
               var7 = str(var6.getAsJsonObject("responseContext"), "visitorData");
            }

            if (!var7.isEmpty()) {
               cachedVisitorData = var7;
               cachedVisitorDataAt = var0;
               return cachedVisitorData;
            }
         }
      } catch (Throwable var8) {
      }

      try {
         String var10 = httpGetWithHeaders(
            "https://www.youtube.com/sw.js_data",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
            "https://www.youtube.com/"
         );
         if (var10 != null && !var10.isEmpty()) {
            Matcher var11 = Pattern.compile("\"([A-Za-z0-9_-]{10,120}=*%3D*|Cg[A-Za-z0-9_-]{10,120})\"").matcher(var10);

            while (var11.find()) {
               String var12 = var11.group(1);
               if (var12.startsWith("Cg") || var12.contains("%3D") || var12.length() >= 18) {
                  cachedVisitorData = var12.replace("%3D", "=");
                  cachedVisitorDataAt = var0;
                  return cachedVisitorData;
               }
            }
         }
      } catch (Throwable var9) {
      }

      return cachedVisitorData;
   }

   private static String[] fetchYoutubePlayerStream(String var0, NativeAudioPlayer.NativeTrack var1, boolean var2) {
      try {
         String var3 = var2 ? fetchYoutubeVisitorData() : "";
         JsonObject var4 = new JsonObject();
         var4.addProperty("clientName", "ANDROID_VR");
         var4.addProperty("clientVersion", "1.60.19");
         var4.addProperty("hl", "en");
         var4.addProperty("gl", "US");
         var4.addProperty("deviceMake", "Oculus");
         var4.addProperty("deviceModel", "Quest 3");
         var4.addProperty("osName", "Android");
         var4.addProperty("osVersion", "12L");
         var4.addProperty("androidSdkVersion", 32);
         var4.addProperty("utcOffsetMinutes", 0);
         if (!var3.isEmpty()) {
            var4.addProperty("visitorData", var3);
         }

         JsonObject var5 = new JsonObject();
         var5.add("client", var4);
         JsonObject var6 = new JsonObject();
         var6.add("context", var5);
         var6.addProperty("videoId", var0);
         var6.addProperty("contentCheckOk", Boolean.TRUE);
         var6.addProperty("racyCheckOk", Boolean.TRUE);
         String var7 = httpPostJsonYoutube(
            "https://www.youtube.com/youtubei/v1/player?prettyPrint=false",
            var6.toString(),
            "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip",
            "28",
            "1.60.19",
            var3
         );
         if (var7 != null && !var7.isBlank() && var7.trim().startsWith("{")) {
            JsonObject var8 = JsonParser.parseString(var7).getAsJsonObject();
            String var9 = "";
            String var10 = "";
            if (var8.has("playabilityStatus") && var8.get("playabilityStatus").isJsonObject()) {
               JsonObject var11 = var8.getAsJsonObject("playabilityStatus");
               var9 = str(var11, "status");
               var10 = str(var11, "reason");
               if (var10.isEmpty() && var11.has("errorScreen") && var11.get("errorScreen").isJsonObject()) {
                  JsonObject var12 = var11.getAsJsonObject("errorScreen");
                  if (var12.has("playerErrorMessageRenderer") && var12.get("playerErrorMessageRenderer").isJsonObject()) {
                     var10 = readRunsOrSimpleText(var12.getAsJsonObject("playerErrorMessageRenderer").get("reason"));
                  }
               }
            }

            if (!var9.isEmpty() && !"OK".equalsIgnoreCase(var9)) {
               String var26 = var10.toLowerCase(Locale.ROOT);
               if ("LOGIN_REQUIRED".equalsIgnoreCase(var9) || var26.contains("not a bot") || var26.contains("sign in")) {
                  lastPlayerWasBotCheck = true;
               }

               LyricsZymu.LOG
                  .warn(
                     "[LyricsZymu-Music] YouTube playabilityStatus={} untuk videoId={}: {} (picu fallback)",
                     new Object[]{var9, var0, var10.isEmpty() ? "-" : var10}
                  );
               lastResolveFailureReason = "YT " + var9 + (var10.isEmpty() ? "" : ": " + var10);
               return null;
            }

            String var25 = "";
            String var27 = "";
            String var13 = "";
            if (var8.has("videoDetails") && var8.get("videoDetails").isJsonObject()) {
               JsonObject var14 = var8.getAsJsonObject("videoDetails");
               var25 = str(var14, "title");
               var27 = str(var14, "author");
               var13 = str(var14, "lengthSeconds");
            }

            if (var1 != null) {
               long var28 = 0L;
               if (!var13.isEmpty()) {
                  try {
                     var28 = Long.parseLong(var13) * 1000L;
                  } catch (Throwable var23) {
                  }
               }

               if (var28 > 0L && var28 < 35000L) {
                  LyricsZymu.LOG.warn("[LyricsZymu-Music] Video YT terlalu pendek ({}ms), tolak videoId={}", new Object[]{var28, var0});
                  return null;
               }

               long var16 = var1.initialCatalogDurationMs > 0L ? var1.initialCatalogDurationMs : var1.durationMs;
               if (var16 > 0L && var28 > 0L) {
                  long var18 = Math.abs(var28 - var16);
                  if (var16 <= 600000L && var18 > 25000L || var16 > 600000L && var18 > var16 * 0.25) {
                     LyricsZymu.LOG.warn("[LyricsZymu-Music] Durasi YT melenceng ({}ms vs {}ms), tolak videoId={}", new Object[]{var28, var16, var0});
                     return null;
                  }
               }

               if (!var1.title.isEmpty() && !var25.isEmpty()) {
                  String[] var31 = sanitizeMetadataForFallback(var1.artist, var1.title);
                  String var19 = var31[0];
                  String var20 = var31[1];
                  String var21 = var1.requestQuery != null ? var1.requestQuery : "";
                  if (hasDisallowedStrictAlt(var20, var19, var21, var25, var27)) {
                     LyricsZymu.LOG
                        .warn("[LyricsZymu-Music] Judul YT '{}' tidak sesuai versi target '{}', tolak videoId={}", new Object[]{var25, var1.title, var0});
                     return null;
                  }

                  boolean var22 = var0.equals(var1.ytVideoId) && ("YouTube".equals(var1.platform) || "YT Music".equals(var1.platform));
                  if (!var22 && scoreMatch(var20, var19, var25, var27, var21) < 25) {
                     LyricsZymu.LOG.warn("[LyricsZymu-Music] Judul YT '{}' melenceng dari '{}', tolak videoId={}", new Object[]{var25, var1.title, var0});
                     return null;
                  }
               }
            }

            if (var8.has("streamingData") && var8.get("streamingData").isJsonObject()) {
               JsonObject var29 = var8.getAsJsonObject("streamingData");
               NativeMusicHub.YoutubeFormatPick var15 = pickBestYoutubeAudioStream(var29);
               if (var15.url.isEmpty()) {
                  if (var15.sawSignatureCipher) {
                     LyricsZymu.LOG
                        .warn(
                           "[LyricsZymu-Music] YouTube videoId={} hanya berisi signatureCipher tanpa URL langsung (playabilityStatus={}), picu fallback provider berikutnya",
                           new Object[]{var0, var9}
                        );
                     lastResolveFailureReason = "YT signatureCipher tanpa URL langsung";
                  } else {
                     LyricsZymu.LOG.warn("[LyricsZymu-Music] YouTube videoId={} tidak memiliki format audio langsung yang kompatibel, picu fallback", var0);
                  }

                  return null;
               }

               String var30 = var15.url;
               if (!isStreamUrlExpired(var30)
                  && (var1 == null || !var1.rejectedStreamUrls.contains(var30))
                  && probeAudioStream(
                     var30, "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip"
                  )) {
                  LyricsZymu.LOG
                     .info(
                        "[LyricsZymu-Music] Resolved direct YT stream ({} {}, itag={}) untuk videoId={}",
                        new Object[]{"ANDROID_VR", "1.60.19", var15.itag, var0}
                     );
                  return new String[]{
                     var30, var13, "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip"
                  };
               }

               LyricsZymu.LOG.warn("[LyricsZymu-Music] Probe stream YT itag={} gagal untuk videoId={}, picu fallback", new Object[]{var15.itag, var0});
            }
         }
      } catch (Throwable var24) {
         recordExceptionFailure(var24);
         LyricsZymu.LOG.warn("[LyricsZymu-Music] InnerTube {} gagal untuk {}: {}", new Object[]{"ANDROID_VR", var0, var24.toString(), var24});
      }

      return null;
   }

   private static String resolveYoutubeDirectStream(String var0, NativeAudioPlayer.NativeTrack var1) {
      return resolveYoutubeDirectStream(var0, var1, 0L, 0L);
   }

   private static String resolveYoutubeDirectStream(String var0, NativeAudioPlayer.NativeTrack var1, long var2) {
      return resolveYoutubeDirectStream(var0, var1, var2, 0L);
   }

   private static String resolveYoutubeDirectStream(String var0, NativeAudioPlayer.NativeTrack var1, long var2, long var4) {
      if (var0 == null || var0.isBlank() || isCancelled(var2, var4)) {
         return "";
      }

      if (var1 != null && var1.failedIds.contains(var0)) {
         return "";
      }

      lastPlayerWasBotCheck = false;
      String[] var6 = fetchYoutubePlayerStream(var0, var1, true);
      if (var6 == null && !lastPlayerWasBotCheck && !isCancelled(var2, var4)) {
         var6 = fetchYoutubePlayerStream(var0, var1, false);
      }

      if (isCancelled(var2, var4)) {
         return "";
      }

      if (var6 == null || var6[0] == null || var6[0].isEmpty() || isStreamUrlExpired(var6[0]) || var1 != null && var1.rejectedStreamUrls.contains(var6[0])) {
         if (var1 != null) {
            var1.failedIds.add(var0);
         }

         return "";
      } else {
         long var7 = var1 != null ? var1.durationMs : 0L;
         if (var6[1] != null && !var6[1].isEmpty()) {
            try {
               long var9 = Long.parseLong(var6[1]) * 1000L;
               if (var9 > 0L) {
                  var7 = var9;
               }
            } catch (Throwable var11) {
            }
         }

         if (var1 != null) {
            var1.preview = false;
            var1.streamUserAgent = "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip";
            var1.activeStreamVideoId = var0;
            var1.activeStreamProvider = "youtube";
            if (var7 > 0L) {
               var1.durationMs = var7;
            }

            putCachedStream(
               var1,
               var6[0],
               "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip",
               var0,
               "youtube",
               var1.durationMs
            );
         }

         return var6[0];
      }
   }

   private static String resolveViaPiped(String var0, NativeAudioPlayer.NativeTrack var1) {
      return "";
   }

   private static String resolveViaPiped(String var0, NativeAudioPlayer.NativeTrack var1, long var2) {
      return "";
   }

   private static List<String> getLiveInvidiousHosts() {
      return Collections.emptyList();
   }

   private static synchronized String getSoundCloudClientId() {
      long var0 = System.currentTimeMillis();
      if (!cachedSoundCloudClientId.isEmpty() && var0 - cachedSoundCloudClientIdAt < 3600000L) {
         return cachedSoundCloudClientId;
      }

      try {
         String var2 = httpGet("https://soundcloud.com");
         if (var2 == null || var2.isEmpty()) {
            return "";
         }

         Matcher var3 = Pattern.compile("https://a-v2\\.sndcdn\\.com/assets/[^\"]+\\.js").matcher(var2);
         ArrayList var4 = new ArrayList();

         while (var3.find()) {
            var4.add(var3.group());
         }

         for (int var5 = var4.size() - 1; var5 >= Math.max(0, var4.size() - 6); var5--) {
            String var7 = httpGet((String)var4.get(var5));
            Matcher var6;
            if (var7 != null && (var6 = Pattern.compile("client_id\\s*:\\s*\"([A-Za-z0-9]{20,40})\"").matcher(var7)).find()) {
               cachedSoundCloudClientId = var6.group(1);
               cachedSoundCloudClientIdAt = var0;
               return cachedSoundCloudClientId;
            }
         }
      } catch (Throwable var8) {
      }

      return "";
   }

   private static String decryptJioSaavnUrl(String var0) {
      try {
         byte[] var1 = Base64.getDecoder().decode(var0);
         Cipher var2 = Cipher.getInstance("DES/ECB/PKCS5Padding");
         var2.init(2, new SecretKeySpec(JIOSAAVN_DES_KEY, "DES"));
         return new String(var2.doFinal(var1), StandardCharsets.UTF_8).trim();
      } catch (Throwable var3) {
         return "";
      }
   }

   private static int scoreMatch(String var0, String var1, String var2, String var3) {
      return SongMatchScorer.scoreMatch(var0, var1, var2, var3, "");
   }

   private static int scoreMatch(String var0, String var1, String var2, String var3, String var4) {
      return SongMatchScorer.scoreMatch(var0, var1, var2, var3, var4);
   }

   private static int tokenOverlap(String var0, String var1) {
      return SongMatchScorer.tokenOverlap(var0, var1);
   }

   private static String normalizeWords(String var0) {
      return SongMatchScorer.normalizeWords(var0);
   }

   private static String joinArtists(JsonElement var0) {
      if (var0 == null || var0.isJsonNull()) {
         return "";
      }

      if (var0.isJsonPrimitive()) {
         return primStr(var0);
      }

      if (var0.isJsonArray()) {
         StringBuilder var1 = new StringBuilder();

         for (JsonElement var3 : var0.getAsJsonArray()) {
            String var4 = primStr(var3);
            if (!var4.isEmpty()) {
               if (var1.length() > 0) {
                  var1.append(", ");
               }

               var1.append(var4);
            }
         }

         return var1.toString();
      } else {
         return "";
      }
   }

   private static NativeMusicHub.YoutubeFormatPick pickBestYoutubeAudioStream(JsonObject var0) {
      if (var0 == null) {
         return new NativeMusicHub.YoutubeFormatPick("", -1, false);
      }

      String var1 = "";
      int var2 = -1;
      int var3 = Integer.MIN_VALUE;
      boolean var4 = false;
      JsonArray[] var5 = new JsonArray[]{
         var0.has("adaptiveFormats") && var0.get("adaptiveFormats").isJsonArray() ? var0.getAsJsonArray("adaptiveFormats") : null,
         var0.has("formats") && var0.get("formats").isJsonArray() ? var0.getAsJsonArray("formats") : null
      };

      for (JsonArray var9 : var5) {
         if (var9 != null) {
            for (JsonElement var11 : var9) {
               if (var11.isJsonObject()) {
                  JsonObject var12 = var11.getAsJsonObject();
                  String var13 = str(var12, "url");
                  if (var13.isEmpty()) {
                     if (var12.has("signatureCipher") || var12.has("cipher")) {
                        var4 = true;
                     }
                  } else if (!isDeprecatedPreviewUrl(var13)) {
                     String var14 = str(var12, "mimeType").toLowerCase(Locale.ROOT);
                     String var15 = str(var12, "codec").toLowerCase(Locale.ROOT);
                     int var16 = (int)longVal(var12, "itag");
                     boolean var17 = var14.contains("audio/mpeg") || var14.contains("mp3");
                     boolean var18 = var16 == 140
                        || var16 == 139
                        || var16 == 141
                        || var14.contains("audio/mp4")
                        || var14.contains("mp4a")
                        || var15.contains("mp4a");
                     boolean var19 = var16 == 18 && var14.contains("mp4");
                     boolean var20 = var16 == 251 || var14.contains("audio/webm") && var14.contains("opus");
                     if ((var17 || var18 || var19 || var20) && (var19 || !var14.startsWith("video/"))) {
                        String var21 = str(var12, "contentLength");
                        if (!var21.isEmpty()) {
                           try {
                              long var22 = Long.parseLong(var21);
                              if (var22 > 0L && var22 < 1000000L) {
                                 continue;
                              }
                           } catch (Throwable var27) {
                           }
                        }

                        int var28 = 128000;
                        String var23 = str(var12, "bitrate");
                        if (!var23.isEmpty()) {
                           try {
                              var28 = Integer.parseInt(var23);
                           } catch (Throwable var26) {
                           }
                        }

                        short var24;
                        if (var16 == 140) {
                           var24 = 4000;
                        } else if (var16 == 141) {
                           var24 = 3500;
                        } else if (var16 == 139) {
                           var24 = 3000;
                        } else if (var17) {
                           var24 = 2600;
                        } else if (var18) {
                           var24 = 2400;
                        } else if (var19) {
                           var24 = 1800;
                        } else {
                           var24 = 900;
                        }

                        int var25 = var24 + Math.min(400, var28 / 1000);
                        if (var25 > var3) {
                           var3 = var25;
                           var1 = var13;
                           var2 = var16;
                        }
                     }
                  }
               }
            }
         }
      }

      return new NativeMusicHub.YoutubeFormatPick(var1, var2, var4);
   }

   private static long parseTotalStreamBytes(int var0, HttpURLConnection var1) {
      if (var0 != 206) {
         return var1.getContentLengthLong();
      }

      String var2 = var1.getHeaderField("Content-Range");
      if (var2 != null && !var2.isBlank()) {
         int var3 = var2.lastIndexOf(47);
         if (var3 >= 0 && var3 + 1 < var2.length()) {
            String var4 = var2.substring(var3 + 1).trim();
            if (!"*".equals(var4)) {
               try {
                  return Long.parseLong(var4);
               } catch (NumberFormatException var6) {
               }
            }
         }
      }

      return -1L;
   }

   private static boolean probeAudioStream(String var0) {
      return probeAudioStream(var0, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36", 5000);
   }

   private static boolean probeAudioStream(String var0, String var1) {
      return probeAudioStream(var0, var1, 5000);
   }

   private static boolean probeAudioStream(String var0, String var1, int var2) {
      if (var0 != null && !var0.isBlank() && !isDeprecatedPreviewUrl(var0) && !isStreamUrlExpired(var0)) {
         String var3 = var0.toLowerCase(Locale.ROOT);
         String var4 = var1 != null && !var1.isBlank()
            ? var1
            : (
               !var3.contains("googlevideo.com") && !var3.contains("youtube.com")
                  ? "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                  : "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip"
            );
         int var5 = Math.max(1000, Math.min(4000, var2));
         int var6 = Math.max(1000, var2);
         String var7 = var0;

         for (int var8 = 0; var8 < 5; var8++) {
            if (isDeprecatedPreviewUrl(var7) || isStreamUrlExpired(var7)) {
               LyricsZymu.LOG.warn("[LyricsZymu-Music] Probe stream preview/expired diblokir url={}", var7);
               return false;
            }

            HttpURLConnection var9 = null;

            try {
               var9 = (HttpURLConnection)new URL(var7).openConnection();
               var9.setInstanceFollowRedirects(false);
               var9.setConnectTimeout(var5);
               var9.setReadTimeout(var6);
               var9.setRequestProperty("User-Agent", var4);
               var9.setRequestProperty("Accept", "*/*");
               var9.setRequestProperty("Connection", "keep-alive");
               var9.setRequestProperty("Range", "bytes=0-63");
               int var10 = var9.getResponseCode();
               if (var10 < 300 || var10 >= 400) {
                  if (var10 >= 200 && var10 < 400) {
                     String var32 = var9.getContentType();
                     String var12 = var32 == null ? "" : var32.toLowerCase(Locale.ROOT);
                     if (!var12.contains("text/html") && !var12.contains("application/json")) {
                        long var13 = parseTotalStreamBytes(var10, var9);

                        byte[] var15;
                        try (InputStream var16 = var9.getInputStream()) {
                           var15 = var16 == null ? new byte[0] : var16.readNBytes(32);
                        }

                        if (var15.length >= 4 && var15[0] != 60 && (var15[0] != 123 || var15[1] != 34)) {
                           boolean var33 = var15[0] == 73 && var15[1] == 68 && var15[2] == 51 || (var15[0] & 255) == 255 && (var15[1] & 224) == 224;
                           boolean var17 = var15.length >= 8 && var15[4] == 102 && var15[5] == 116 && var15[6] == 121 && var15[7] == 112;
                           boolean var18 = var15[0] == 79 && var15[1] == 103 && var15[2] == 103 && var15[3] == 83;
                           boolean var19 = var15[0] == 82 && var15[1] == 73 && var15[2] == 70 && var15[3] == 70;
                           boolean var20 = var15.length >= 7
                                 && var15[0] == 35
                                 && var15[1] == 69
                                 && var15[2] == 88
                                 && var15[3] == 84
                                 && var15[4] == 77
                                 && var15[5] == 51
                                 && var15[6] == 85
                              || var12.contains("mpegurl")
                              || var7.toLowerCase(Locale.ROOT).contains(".m3u8");
                           boolean var21 = var15.length >= 4 && (var15[0] & 255) == 26 && var15[1] == 69 && (var15[2] & 255) == 223 && (var15[3] & 255) == 163
                              || var12.contains("webm");
                           if (var21) {
                              LyricsZymu.LOG.warn("[LyricsZymu-Music] Probe stream WebM/Opus ditolak karena belum didukung decoder native untuk url={}", var7);
                              return false;
                           }

                           if (!var20 && var13 > 0L && var13 < 1000000L) {
                              LyricsZymu.LOG.warn("[LyricsZymu-Music] Probe stream ditolak (< 1MB preview: {} B) untuk url={}", new Object[]{var13, var7});
                              return false;
                           }

                           return var33 || var17 || var18 || var19 || var20 || var12.contains("audio/");
                        }

                        return false;
                     }

                     return false;
                  }

                  recordHttpFailure(var10);
                  LyricsZymu.LOG.warn("[LyricsZymu-Music] Probe stream HTTP {} untuk url={}", new Object[]{var10, var7});
                  return false;
               }

               String var11 = var9.getHeaderField("Location");
               var9.disconnect();
               if (var11 == null || var11.isBlank()) {
                  return false;
               }

               var7 = new URL(new URL(var7), var11).toString();
            } catch (Throwable var30) {
               recordExceptionFailure(var30);
               LyricsZymu.LOG.warn("[LyricsZymu-Music] Probe stream gagal untuk url={}: {}", new Object[]{var7, var30.toString(), var30});
               return false;
            } finally {
               if (var9 != null) {
                  var9.disconnect();
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isDeprecatedPreviewUrl(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.contains("cdnt-preview.dzcdn.net")
         || var1.contains("dzcdn.net")
         || var1.contains("cdnt-preview")
         || var1.contains("itunes.apple.com")
         || var1.contains("p.scdn.co");
   }

   private static Path findLocalMatch(String var0, String var1) {
      if (var1 == null) {
         return null;
      }

      if (var1.isBlank()) {
         return null;
      }

      String var2 = normalizeMatch(var1);
      String var3 = normalizeMatch(var0);
      if (var2.length() < 2) {
         return null;
      }

      for (Path var5 : localMusicDirs()) {
         try {
            if (Files.isDirectory(var5)) {
               Stream<Path> var6 = Files.walk(var5, 3);

               try {
                  for (Path var7 : var6.filter(var0x -> Files.isRegularFile(var0x)).toList()) {
                     String var10 = var7.getFileName().toString();
                     String var9 = var10.toLowerCase(Locale.ROOT);
                     String var8;
                     if (!var10.startsWith(".")
                        && !var10.contains(".trashed")
                        && (var9.endsWith(".mp3") || var9.endsWith(".m4a") || var9.endsWith(".aac") || var9.endsWith(".ogg") || var9.endsWith(".wav"))
                        && (var8 = normalizeMatch(var10)).contains(var2)
                        && (var3.isEmpty() || var8.contains(var3))) {
                        return var7;
                     }
                  }
               } finally {
                  if (var6 != null) {
                     var6.close();
                  }
                  continue;
               }
            }
         } catch (Throwable var18) {
         }
      }

      Path var19 = findCachedLocalAudio(var0, var1);
      return var19 != null ? var19 : null;
   }

   public static Path audioCacheDir() {
      try {
         Path var0 = ConfigManager.dir().resolve("audio-cache");
         Files.createDirectories(var0);
         return var0;
      } catch (Throwable var1) {
         return null;
      }
   }

   private static String safeCacheBaseName(String var0, String var1) {
      String var2 = var0 == null ? "" : var0.replaceAll("[\\\\/:*?\"<>|]", "").replaceAll("\\s+", " ").trim();
      String var3 = var1 == null ? "" : var1.replaceAll("[\\\\/:*?\"<>|]", "").replaceAll("\\s+", " ").trim();
      String var4 = var2.isEmpty() ? var3 : (var3.isEmpty() ? var2 : var2 + " - " + var3);
      if (var4.length() > 96) {
         var4 = var4.substring(0, 96).trim();
      }

      return var4;
   }

   private static String normalizeCacheExt(String var0) {
      String var1 = var0 == null ? "" : var0.trim().toLowerCase(Locale.ROOT);
      if ("mp3".equals(var1)) {
         return ".mp3";
      } else if ("m4a".equals(var1) || "mp4".equals(var1)) {
         return ".m4a";
      } else if ("aac".equals(var1)) {
         return ".aac";
      } else if ("ogg".equals(var1)) {
         return ".ogg";
      } else {
         return "wav".equals(var1) ? ".wav" : ".m4a";
      }
   }

   public static Path findCachedLocalAudio(String var0, String var1) {
      try {
         LZConfig var2 = ConfigManager.get();
         if (var2 != null && !var2.autoCacheAudio) {
            return null;
         }
      } catch (Throwable var16) {
      }

      Path var19 = audioCacheDir();
      if (var19 != null && Files.isDirectory(var19)) {
         String var3 = safeCacheBaseName(var0, var1);
         if (!var3.isEmpty()) {
            for (String var7 : new String[]{".m4a", ".mp3", ".aac", ".ogg", ".wav"}) {
               Path var8 = var19.resolve(var3 + var7);

               try {
                  if (Files.isRegularFile(var8) && Files.size(var8) >= 1000000L) {
                     Files.setLastModifiedTime(var8, FileTime.fromMillis(System.currentTimeMillis()));
                     return var8;
                  }
               } catch (Throwable var15) {
               }
            }
         }

         if (var1 != null && !var1.isBlank()) {
            String var20 = normalizeMatch(var1);
            String var21 = normalizeMatch(var0);
            if (var20.length() < 2) {
               return null;
            }

            try (Stream<Path> var22 = Files.list(var19)) {
               for (Path var24 : var22.filter(var0x -> Files.isRegularFile(var0x)).toList()) {
                  String var9 = var24.getFileName().toString();
                  String var10 = var9.toLowerCase(Locale.ROOT);
                  if (!var9.startsWith(".")
                     && !var10.endsWith(".part")
                     && !var10.endsWith(".tmp")
                     && (var10.endsWith(".mp3") || var10.endsWith(".m4a") || var10.endsWith(".aac") || var10.endsWith(".ogg") || var10.endsWith(".wav"))) {
                     String var11 = normalizeMatch(var9);
                     if (var11.contains(var20) && (var21.isEmpty() || var11.contains(var21)) && Files.size(var24) >= 1000000L) {
                        try {
                           Files.setLastModifiedTime(var24, FileTime.fromMillis(System.currentTimeMillis()));
                        } catch (Throwable var14) {
                        }

                        return var24;
                     }
                  }
               }
            } catch (Throwable var18) {
            }

            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void saveTrackToAutoCache(NativeAudioPlayer.NativeTrack var0, Path var1, String var2) {
      if (var0 != null && !var0.preview && var0.localPath == null && var1 != null) {
         if (!"webm".equalsIgnoreCase(var2)) {
            try {
               LZConfig var3 = ConfigManager.get();
               if (var3 != null && !var3.autoCacheAudio) {
                  return;
               }

               if (!Files.isRegularFile(var1)) {
                  return;
               }

               long var4 = Files.size(var1);
               if (var4 < 1000000L || var4 > 80000000L) {
                  return;
               }

               Path var6 = audioCacheDir();
               if (var6 == null) {
                  return;
               }

               String var7 = safeCacheBaseName(var0.artist, var0.title);
               if (var7.isEmpty()) {
                  var7 = var0.id != null && !var0.id.isBlank()
                     ? var0.id.replaceAll("[\\\\/:*?\"<>|]", "_")
                     : "track_" + Long.toHexString(System.currentTimeMillis());
               }

               String var8 = normalizeCacheExt(var2);
               Path var9 = var6.resolve(var7 + var8);
               if (Files.exists(var9) && Files.size(var9) >= 1000000L) {
                  Files.setLastModifiedTime(var9, FileTime.fromMillis(System.currentTimeMillis()));
                  return;
               }

               Path var10 = var6.resolve("." + var7 + var8 + ".part");

               try {
                  Files.copy(var1, var10, StandardCopyOption.REPLACE_EXISTING);
                  Files.move(var10, var9, StandardCopyOption.REPLACE_EXISTING);
                  Files.setLastModifiedTime(var9, FileTime.fromMillis(System.currentTimeMillis()));
                  LyricsZymu.LOG.info("[LyricsZymu-Cache] Auto-cache tersimpan: {} ({} KB)", var9.getFileName().toString(), var4 / 1024L);
               } finally {
                  try {
                     Files.deleteIfExists(var10);
                  } catch (Throwable var18) {
                  }
               }

               int var11 = var3 != null ? Math.max(50, Math.min(2048, var3.autoCacheMaxMb)) : 500;
               pruneAudioCacheIfNeeded(var6, var11 * 1024L * 1024L, 100);
            } catch (Throwable var20) {
               LyricsZymu.LOG.debug("[LyricsZymu-Cache] Gagal menyimpan auto-cache '{}': {}", new Object[]{var0.title, var20.toString()});
            }
         }
      }
   }

   private static void pruneAudioCacheIfNeeded(Path var0, long var1, int var3) {
      try {
         label94: {
            try (Stream<Path> var4 = Files.list(var0)) {
               ArrayList<Path> var5 = new ArrayList();
               long var6 = 0L;

               for (Path var9 : var4.toList()) {
                  if (Files.isRegularFile(var9)) {
                     String var10 = var9.getFileName().toString();
                     if (!var10.startsWith(".") && !var10.endsWith(".part") && !var10.endsWith(".tmp")) {
                        var5.add(var9);
                        var6 += Files.size(var9);
                     }
                  }
               }

               if (var6 > var1 || var5.size() > var3) {
                  var5.sort(Comparator.comparingLong(var0x -> {
                     try {
                        return Files.getLastModifiedTime(var0x).toMillis();
                     } catch (Throwable var2) {
                        return 0L;
                     }
                  }));
                  int var17 = var5.size();

                  for (Path var19 : var5) {
                     if (var6 <= var1 && var17 <= var3) {
                        return;
                     }

                     try {
                        long var11 = Files.size(var19);
                        if (Files.deleteIfExists(var19)) {
                           var6 -= var11;
                           var17--;
                        }
                     } catch (Throwable var14) {
                     }
                  }
                  break label94;
               }
            }

            return;
         }
      } catch (Throwable var16) {
      }
   }

   private static String normalizeMatch(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
   }

   private static Set<Path> localMusicDirs() {
      LinkedHashSet var0 = new LinkedHashSet();

      try {
         Path var1 = ConfigManager.dir().resolve("music");
         Files.createDirectories(var1);
         var0.add(var1);
      } catch (Throwable var3) {
      }

      var0.add(Paths.get("/sdcard/Download/LyricsZymu"));
      var0.add(Paths.get("/storage/emulated/0/Download/LyricsZymu"));
      var0.add(Paths.get("/storage/emulated/0/Music"));
      var0.add(Paths.get("/sdcard/Music"));
      var0.add(Paths.get("/storage/emulated/0/Download"));
      var0.add(Paths.get("/sdcard/Download"));
      var0.add(Paths.get("/storage/emulated/0/LyricsZymu/Music"));
      var0.add(Paths.get("/sdcard/LyricsZymu/Music"));

      try {
         var0.add(FabricLoader.getInstance().getGameDir().resolve("lyricszymu-downloads"));
      } catch (Throwable var2) {
      }

      return var0;
   }

   private static List<NativeAudioPlayer.NativeTrack> scanLocalMusic(String var0) {
      ArrayList var1 = new ArrayList();
      String var2 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT).trim();
      LinkedHashSet var3 = new LinkedHashSet();

      for (Path var5 : localMusicDirs()) {
         if (var1.size() >= 300) {
            break;
         }

         try {
            if (Files.isDirectory(var5)) {
               Stream<Path> var6 = Files.walk(var5, 3);

               try {
                  var6.filter(var0x -> Files.isRegularFile(var0x)).forEach(var3x -> addLocalFile(var1, var3, var2, var3x));
               } finally {
                  if (var6 != null) {
                     var6.close();
                  }
                  continue;
               }
            }
         } catch (Throwable var11) {
         }
      }

      return var1;
   }

   private static void addLocalFile(List<NativeAudioPlayer.NativeTrack> var0, Set<String> var1, String var2, Path var3) {
      if (var0.size() < 300) {
         String var5 = var3.getFileName().toString();
         String var6 = var5.toLowerCase(Locale.ROOT);
         String var4;
         if (!var5.startsWith(".")
            && !var5.contains(".trashed")
            && (var6.endsWith(".mp3") || var6.endsWith(".m4a") || var6.endsWith(".aac") || var6.endsWith(".ogg") || var6.endsWith(".wav"))
            && var1.add(var4 = var3.toAbsolutePath().normalize().toString())) {
            String var7 = var5.substring(0, var5.lastIndexOf(46));
            String var8 = "Lagu HP";
            String var9 = var7;
            int var10 = var7.indexOf(" - ");
            if (var10 > 0 && var10 + 3 < var7.length()) {
               var8 = var7.substring(0, var10).trim();
               var9 = var7.substring(var10 + 3).trim();
            }

            if (var2.isEmpty() || var9.toLowerCase(Locale.ROOT).contains(var2) || var8.toLowerCase(Locale.ROOT).contains(var2)) {
               String var11 = var3.getParent() != null ? var3.getParent().getFileName().toString() : "Local";
               var0.add(
                  new NativeAudioPlayer.NativeTrack(
                     "loc-" + Integer.toHexString(var4.hashCode()), "Musik HP", var9, var8, var11, 0L, "", var3, "", "", "", "", false
                  )
               );
            }
         }
      }
   }

   public static byte[] fetchCoverForQuery(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            String var4 = httpGet("https://api.deezer.com/search?q=" + URLEncoder.encode(var0.trim(), StandardCharsets.UTF_8) + "&limit=1");
            String var1;
            JsonObject var2;
            JsonObject var3;
            if (var4 != null
               && !var4.isBlank()
               && (var3 = JsonParser.parseString(var4).getAsJsonObject()).has("data")
               && var3.get("data").isJsonArray()
               && var3.getAsJsonArray("data").size() > 0
               && (var2 = var3.getAsJsonArray("data").get(0).getAsJsonObject()).has("album")
               && var2.get("album").isJsonObject()
               && !(var1 = str(var2.getAsJsonObject("album"), "cover_medium")).isEmpty()) {
               return NativeAudioPlayer.downloadBytes(var1, 524288);
            }
         } catch (Throwable var5) {
         }

         return null;
      } else {
         return null;
      }
   }

   private static void collectRenderers(JsonElement var0, List<JsonObject> var1) {
      if (var0 != null) {
         if (!var0.isJsonObject()) {
            if (var0.isJsonArray()) {
               for (JsonElement var3 : var0.getAsJsonArray()) {
                  collectRenderers(var3, var1);
               }
            }
         } else {
            JsonObject var5 = var0.getAsJsonObject();
            if (var5.has("musicResponsiveListItemRenderer") && var5.get("musicResponsiveListItemRenderer").isJsonObject()) {
               var1.add(var5.getAsJsonObject("musicResponsiveListItemRenderer"));
            }

            for (String var4 : var5.keySet()) {
               collectRenderers(var5.get(var4), var1);
            }
         }
      }
   }

   private static String extractVideoId(JsonObject var0) {
      try {
         JsonObject var1 = var0.getAsJsonObject("overlay")
            .getAsJsonObject("musicItemThumbnailOverlayRenderer")
            .getAsJsonObject("content")
            .getAsJsonObject("musicPlayButtonRenderer")
            .getAsJsonObject("playNavigationEndpoint")
            .getAsJsonObject("watchEndpoint");
         String var2 = str(var1, "videoId");
         if (!var2.isEmpty()) {
            return var2;
         }
      } catch (Throwable var4) {
      }

      try {
         return str(var0.getAsJsonObject("playlistItemData"), "videoId");
      } catch (Throwable var3) {
         return "";
      }
   }

   private static String readFlexText(JsonElement var0) {
      try {
         JsonArray var1 = var0.getAsJsonObject().getAsJsonObject("musicResponsiveListItemFlexColumnRenderer").getAsJsonObject("text").getAsJsonArray("runs");
         StringBuilder var2 = new StringBuilder();

         for (JsonElement var4 : var1) {
            if (var4.isJsonObject()) {
               var2.append(str(var4.getAsJsonObject(), "text"));
            }
         }

         return var2.toString().trim();
      } catch (Throwable var5) {
         return "";
      }
   }

   private static String extractThumbnail(JsonObject var0) {
      try {
         JsonArray var1 = var0.getAsJsonObject("thumbnail").getAsJsonObject("musicThumbnailRenderer").getAsJsonObject("thumbnail").getAsJsonArray("thumbnails");
         if (var1.size() > 0) {
            return str(var1.get(var1.size() - 1).getAsJsonObject(), "url");
         }
      } catch (Throwable var2) {
      }

      return "";
   }

   private static long parseDurationMs(String var0) {
      if (var0 != null && var0.trim().matches("\\d{1,3}:\\d{2}(:\\d{2})?")) {
         var0 = var0.trim();
         String[] var1 = var0.split(":");

         try {
            if (var1.length == 2) {
               return (Long.parseLong(var1[0]) * 60L + Long.parseLong(var1[1])) * 1000L;
            }

            if (var1.length == 3) {
               return (Long.parseLong(var1[0]) * 3600L + Long.parseLong(var1[1]) * 60L + Long.parseLong(var1[2])) * 1000L;
            }
         } catch (NumberFormatException var3) {
         }

         return 0L;
      } else {
         return 0L;
      }
   }

   private static String primStr(JsonElement var0) {
      if (var0 != null && !var0.isJsonNull() && var0.isJsonPrimitive()) {
         try {
            return var0.getAsString();
         } catch (Throwable var2) {
            return "";
         }
      } else {
         return "";
      }
   }

   private static String str(JsonObject var0, String var1) {
      return var0 != null && var0.has(var1) ? primStr(var0.get(var1)) : "";
   }

   private static long longVal(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1)) {
         JsonElement var2 = var0.get(var1);
         if (var2 != null && !var2.isJsonNull() && var2.isJsonPrimitive()) {
            try {
               return var2.getAsLong();
            } catch (Throwable var4) {
               return 0L;
            }
         }
      }

      return 0L;
   }

   private static boolean boolVal(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1)) {
         JsonElement var2 = var0.get(var1);
         if (var2 != null && !var2.isJsonNull() && var2.isJsonPrimitive()) {
            try {
               return var2.getAsBoolean();
            } catch (Throwable var4) {
               return false;
            }
         }
      }

      return false;
   }

   private static String readCappedUtf8(InputStream var0, int var1) throws Exception {
      ByteArrayOutputStream var3 = new ByteArrayOutputStream(8192);
      byte[] var4 = new byte[8192];
      int var5 = 0;

      int var2;
      while ((var2 = var0.read(var4)) >= 0) {
         if (var2 != 0) {
            int var6 = Math.min(var2, var1 - var5);
            if (var6 > 0) {
               var3.write(var4, 0, var6);
               var5 += var6;
            }

            if (var5 >= var1) {
               break;
            }
         }
      }

      return var3.toString(StandardCharsets.UTF_8);
   }

   private static String readResponseUtf8(HttpResponse<InputStream> var0, int var1) throws Exception {
      if (var0 != null && var0.statusCode() < 400) {
         String var12 = var0.headers().firstValue("content-encoding").orElse("").toLowerCase(Locale.ROOT);

         try (InputStream var3 = (InputStream)var0.body()) {
            if (var3 == null) {
               return "";
            }

            if (var12.contains("gzip")) {
               try (GZIPInputStream var13 = new GZIPInputStream(var3)) {
                  return readCappedUtf8(var13, var1);
               }
            } else {
               return readCappedUtf8(var3, var1);
            }
         }
      } else {
         if (var0 != null && var0.body() != null) {
            try {
               InputStream var2 = (InputStream)var0.body();
               if (var2 != null) {
                  var2.close();
               }
            } catch (Throwable var10) {
            }
         }

         return "";
      }
   }

   private static NativeMusicHub.CachedSearch getCachedSearch(String var0) {
      NativeMusicHub.CachedSearch var1 = SEARCH_CACHE.get(var0);
      if (var1 == null) {
         return null;
      } else if (System.currentTimeMillis() - var1.createdAtMs > 300000L) {
         SEARCH_CACHE.remove(var0);
         return null;
      } else {
         return var1;
      }
   }

   private static void putCachedSearch(String var0, List<NativeAudioPlayer.NativeTrack> var1, NativeMusicHub.SearchSession var2) {
      if (var1 != null && !var1.isEmpty() && var2 != null) {
         SEARCH_CACHE.put(
            var0, new NativeMusicHub.CachedSearch(System.currentTimeMillis(), new ArrayList<>(var1), new NativeMusicHub.SearchSession(var2, var2.generation))
         );
      }
   }

   private static String httpGetWithHeaders(String var0, String var1, String var2) {
      return httpGetWithHeaders(var0, var1, var2, "");
   }

   private static String httpGetWithHeaders(String var0, String var1, String var2, String var3) {
      return httpGetWithTimeouts(var0, var1, var2, var3, 4000, 5000);
   }

   private static String httpGetWithTimeouts(String var0, String var1, String var2, String var3, int var4, int var5) {
      return httpGetStatusAndBody(var0, var1, var2, var3, var4, var5).body;
   }

   private static NativeMusicHub.HttpCallResult httpGetStatusAndBody(String var0, String var1, String var2, String var3, int var4, int var5) {
      if (isHostTripped(var0)) {
         return new NativeMusicHub.HttpCallResult(503, "");
      }

      String var6 = var0;
      String var7 = var1 != null && !var1.isBlank()
         ? var1
         : "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
      int var8 = Math.max(500, Math.min(4000, var4));
      int var9 = Math.max(500, var5);

      for (int var10 = 0; var10 < 5; var10++) {
         if (isHostTripped(var6)) {
            return new NativeMusicHub.HttpCallResult(503, "");
         }

         HttpURLConnection var11 = null;

         try {
            var11 = (HttpURLConnection)new URL(var6).openConnection();
            var11.setInstanceFollowRedirects(false);
            var11.setConnectTimeout(var8);
            var11.setReadTimeout(var9);
            var11.setRequestMethod("GET");
            var11.setRequestProperty("User-Agent", var7);
            var11.setRequestProperty("Accept", "*/*");
            var11.setRequestProperty("Accept-Encoding", "gzip");
            if (var2 != null && !var2.isBlank()) {
               var11.setRequestProperty("Referer", var2);
            }

            if (var3 != null && !var3.isBlank()) {
               var11.setRequestProperty("Cookie", var3);
            }

            int var12 = var11.getResponseCode();
            if (var12 < 300 || var12 >= 400) {
               if (var12 >= 400) {
                  recordHttpFailure(var12);
                  if (var12 == 429 || var12 >= 500) {
                     tripHostBreaker(var6, 300000L, "HTTP " + var12);
                  }

                  LyricsZymu.LOG.warn("[LyricsZymu-Music] HTTP GET {} untuk url={}", new Object[]{var12, var6});
                  return new NativeMusicHub.HttpCallResult(var12, "");
               }

               String var31 = var11.getContentEncoding();

               try (InputStream var14 = var11.getInputStream()) {
                  if (var14 == null) {
                     return new NativeMusicHub.HttpCallResult(var12, "");
                  }

                  if (var31 != null && var31.toLowerCase(Locale.ROOT).contains("gzip")) {
                     try (GZIPInputStream var32 = new GZIPInputStream(var14)) {
                        return new NativeMusicHub.HttpCallResult(var12, readCappedUtf8(var32, 2097152));
                     }
                  }

                  return new NativeMusicHub.HttpCallResult(var12, readCappedUtf8(var14, 2097152));
               }
            }

            String var13 = var11.getHeaderField("Location");
            var11.disconnect();
            if (var13 == null || var13.isBlank()) {
               return new NativeMusicHub.HttpCallResult(var12, "");
            }

            var6 = new URL(new URL(var6), var13).toString();
         } catch (Throwable var29) {
            recordExceptionFailure(var29);
            LyricsZymu.LOG.warn("[LyricsZymu-Music] HTTP GET gagal untuk url={}: {}", new Object[]{var6, var29.toString(), var29});
            return new NativeMusicHub.HttpCallResult(-1, "");
         } finally {
            if (var11 != null) {
               var11.disconnect();
            }
         }
      }

      return new NativeMusicHub.HttpCallResult(-1, "");
   }

   private static String httpGetNetease(String var0) {
      return httpGetWithHeaders(
         var0,
         "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
         "https://music.163.com/",
         "appver=1.5.0.75771; os=pc"
      );
   }

   private static String httpGet(String var0) {
      return httpGetWithHeaders(var0, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36", "");
   }

   private static String httpPostJson(String var0, String var1, String var2) {
      return httpPostJsonOrigin(var0, var1, var2, "https://music.youtube.com");
   }

   private static String httpPostJsonYoutube(String var0, String var1, String var2, String var3, String var4, String var5) {
      if (isHostTripped(var0)) {
         return "";
      }

      HttpURLConnection var6 = null;

      try {
         String var7 = var2 != null && !var2.isBlank()
            ? var2
            : "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
         byte[] var8 = var1.getBytes(StandardCharsets.UTF_8);
         var6 = (HttpURLConnection)new URL(var0).openConnection();
         var6.setInstanceFollowRedirects(true);
         var6.setConnectTimeout(4000);
         var6.setReadTimeout(5000);
         var6.setRequestMethod("POST");
         var6.setDoOutput(true);
         var6.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
         var6.setRequestProperty("User-Agent", var7);
         var6.setRequestProperty("Accept", "*/*");
         var6.setRequestProperty("Origin", "https://www.youtube.com");
         var6.setRequestProperty("Referer", "https://www.youtube.com/");
         var6.setRequestProperty("Accept-Encoding", "gzip");
         if (var3 != null && !var3.isBlank()) {
            var6.setRequestProperty("X-YouTube-Client-Name", var3);
         }

         if (var4 != null && !var4.isBlank()) {
            var6.setRequestProperty("X-YouTube-Client-Version", var4);
         }

         if (var5 != null && !var5.isBlank()) {
            var6.setRequestProperty("X-Goog-Visitor-Id", var5);
         }

         try (OutputStream var9 = var6.getOutputStream()) {
            var9.write(var8);
         }

         int var38 = var6.getResponseCode();
         if (var38 >= 400) {
            recordHttpFailure(var38);
            if (var38 == 400) {
               cachedVisitorData = "";
            }

            if (var38 == 429 || var38 >= 500) {
               tripHostBreaker(var0, 300000L, "HTTP " + var38);
            }

            String var39 = "";

            try (InputStream var40 = var6.getErrorStream()) {
               if (var40 != null) {
                  String var43 = var6.getContentEncoding();
                  String var44 = var43 != null && var43.toLowerCase(Locale.ROOT).contains("gzip")
                     ? readCappedUtf8(new GZIPInputStream(var40), 1024)
                     : readCappedUtf8(var40, 1024);
                  var39 = var44.replaceAll("\\s+", " ").trim();
               }
            } catch (Throwable var34) {
            }

            LyricsZymu.LOG.warn("[LyricsZymu-Music] HTTP POST {} untuk url={} (client={} {}): {}", new Object[]{var38, var0, var3, var4, var39});
            return "";
         } else {
            String var10 = var6.getContentEncoding();

            try (InputStream var11 = var6.getInputStream()) {
               if (var11 == null) {
                  return "";
               }

               if (var10 != null && var10.toLowerCase(Locale.ROOT).contains("gzip")) {
                  try (GZIPInputStream var42 = new GZIPInputStream(var11)) {
                     return readCappedUtf8(var42, 2097152);
                  }
               } else {
                  return readCappedUtf8(var11, 2097152);
               }
            }
         }
      } catch (Throwable var36) {
         recordExceptionFailure(var36);
         LyricsZymu.LOG.warn("[LyricsZymu-Music] HTTP POST gagal untuk url={}: {}", new Object[]{var0, var36.toString(), var36});
         return "";
      } finally {
         if (var6 != null) {
            var6.disconnect();
         }
      }
   }

   private static String httpPostJsonOrigin(String var0, String var1, String var2, String var3) {
      if (isHostTripped(var0)) {
         return "";
      }

      HttpURLConnection var4 = null;

      try {
         String var5 = var2 != null && !var2.isBlank()
            ? var2
            : "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
         byte[] var6 = var1.getBytes(StandardCharsets.UTF_8);
         var4 = (HttpURLConnection)new URL(var0).openConnection();
         var4.setInstanceFollowRedirects(true);
         var4.setConnectTimeout(4000);
         var4.setReadTimeout(5000);
         var4.setRequestMethod("POST");
         var4.setDoOutput(true);
         var4.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
         var4.setRequestProperty("User-Agent", var5);
         var4.setRequestProperty("Accept", "*/*");
         var4.setRequestProperty("Origin", var3);
         var4.setRequestProperty("Accept-Encoding", "gzip");

         try (OutputStream var7 = var4.getOutputStream()) {
            var7.write(var6);
         }

         int var30 = var4.getResponseCode();
         if (var30 >= 400) {
            recordHttpFailure(var30);
            if (var30 == 429 || var30 >= 500) {
               tripHostBreaker(var0, 300000L, "HTTP " + var30);
            }

            LyricsZymu.LOG.warn("[LyricsZymu-Music] HTTP POST {} untuk url={}", new Object[]{var30, var0});
            return "";
         } else {
            String var8 = var4.getContentEncoding();

            try (InputStream var9 = var4.getInputStream()) {
               if (var9 == null) {
                  return "";
               }

               if (var8 != null && var8.toLowerCase(Locale.ROOT).contains("gzip")) {
                  try (GZIPInputStream var32 = new GZIPInputStream(var9)) {
                     return readCappedUtf8(var32, 2097152);
                  }
               } else {
                  return readCappedUtf8(var9, 2097152);
               }
            }
         }
      } catch (Throwable var28) {
         recordExceptionFailure(var28);
         LyricsZymu.LOG.warn("[LyricsZymu-Music] HTTP POST gagal untuk url={}: {}", new Object[]{var0, var28.toString(), var28});
         return "";
      } finally {
         if (var4 != null) {
            var4.disconnect();
         }
      }
   }

   private static final class CachedSearch {
      final long createdAtMs;
      final List<NativeAudioPlayer.NativeTrack> tracks;
      final NativeMusicHub.SearchSession session;

      CachedSearch(long var1, List<NativeAudioPlayer.NativeTrack> var3, NativeMusicHub.SearchSession var4) {
         this.createdAtMs = var1;
         this.tracks = var3;
         this.session = var4;
      }
   }

   private record CachedStream(String url, String userAgent, String videoId, String provider, long durationMs, long cachedAtMs, long expireEpochSec) {
   }

   private static final class Candidate {
      final String id;
      final String title;
      final String artist;
      final long durationMs;
      final int score;
      boolean flag;

      Candidate(String var1, String var2, String var3, long var4, int var6) {
         this.id = var1;
         this.title = var2;
         this.artist = var3;
         this.durationMs = var4;
         this.score = var6;
      }
   }

   public enum Channel {
      SPOTIFY("Spotify"),
      YTMUSIC("YT Music"),
      LOCAL("Musik HP");

      public final String label;

      Channel(String nullxx) {
         this.label = nullxx;
      }
   }

   public static final class DeezerPage {
      public final List<NativeAudioPlayer.NativeTrack> tracks;
      public final String nextUrl;
      public final int rawCount;

      public DeezerPage(List<NativeAudioPlayer.NativeTrack> var1, String var2, int var3) {
         this.tracks = var1;
         this.nextUrl = var2 == null ? "" : var2;
         this.rawCount = var3;
      }
   }

   private record HttpCallResult(int statusCode, String body) {
   }

   private static final class SearchSession {
      final long generation;
      final String query;
      final Set<String> spotifySeenKeys = new HashSet<>();
      final Set<String> ytSeenVideoIds = new HashSet<>();
      final Deque<NativeAudioPlayer.NativeTrack> spotifyOverflow = new ArrayDeque<>();
      final Deque<NativeAudioPlayer.NativeTrack> ytOverflow = new ArrayDeque<>();
      int totalCollected = 0;
      volatile int deezerIndex = 0;
      volatile String deezerNextUrl = "";
      volatile boolean deezerHasMore = true;
      volatile int itunesOffset = 0;
      volatile boolean itunesHasMore = true;
      volatile int ytmBatchIndex = 0;
      volatile String ytmToken = "";
      volatile boolean ytmExhausted = false;
      volatile int ytWebBatchIndex = 0;
      volatile String ytWebToken = "";
      volatile boolean ytWebExhausted = false;
      volatile boolean hasMore = false;

      SearchSession(long var1, String var3) {
         this.generation = var1;
         this.query = var3 == null ? "" : var3;
      }

      SearchSession(NativeMusicHub.SearchSession var1, long var2) {
         this.generation = var2;
         this.query = var1.query;
         synchronized (var1) {
            this.spotifySeenKeys.addAll(var1.spotifySeenKeys);
            this.ytSeenVideoIds.addAll(var1.ytSeenVideoIds);
            this.spotifyOverflow.addAll(var1.spotifyOverflow);
            this.ytOverflow.addAll(var1.ytOverflow);
            this.totalCollected = var1.totalCollected;
         }

         this.deezerIndex = var1.deezerIndex;
         this.deezerNextUrl = var1.deezerNextUrl;
         this.deezerHasMore = var1.deezerHasMore;
         this.itunesOffset = var1.itunesOffset;
         this.itunesHasMore = var1.itunesHasMore;
         this.ytmBatchIndex = var1.ytmBatchIndex;
         this.ytmToken = var1.ytmToken;
         this.ytmExhausted = var1.ytmExhausted;
         this.ytWebBatchIndex = var1.ytWebBatchIndex;
         this.ytWebToken = var1.ytWebToken;
         this.ytWebExhausted = var1.ytWebExhausted;
         this.hasMore = var1.hasMore;
      }

      synchronized boolean addSpotifyUnique(NativeAudioPlayer.NativeTrack var1) {
         if (var1 != null && this.totalCollected < 100) {
            String var2 = (var1.title + "|" + var1.artist).toLowerCase(Locale.ROOT).trim();
            if (!this.spotifySeenKeys.add(var2)) {
               return false;
            }

            this.totalCollected++;
            return true;
         } else {
            return false;
         }
      }

      synchronized boolean addYtUnique(NativeAudioPlayer.NativeTrack var1) {
         if (var1 != null && this.totalCollected < 100) {
            String var2 = !var1.ytVideoId.isEmpty() ? var1.ytVideoId : var1.id;
            if (!var2.isEmpty() && !this.ytSeenVideoIds.add(var2)) {
               return false;
            }

            String var4 = (var1.title + "|" + var1.artist).toLowerCase(Locale.ROOT).trim();
            if (!this.spotifySeenKeys.add(var4)) {
               return false;
            }

            this.totalCollected++;
            return true;
         } else {
            return false;
         }
      }
   }

   private record StreamChoice(String url, int score, long durationMs, String providerTag, String sourceId) {
   }

   private record YoutubeFormatPick(String url, int itag, boolean sawSignatureCipher) {
   }

   public static final class YtBatchResult {
      public final List<NativeAudioPlayer.NativeTrack> tracks;
      public final String continuationToken;

      public YtBatchResult(List<NativeAudioPlayer.NativeTrack> var1, String var2) {
         this.tracks = var1;
         this.continuationToken = var2 == null ? "" : var2;
      }
   }
}
