package dev.nebula.media;

import dev.nebula.LyricsNebula;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class NebulaDownloader {
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsNebula-Downloader");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService INDEX_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsNebula-DownloadIndex");
      var1.setDaemon(true);
      return var1;
   });
   private static final Pattern INVALID_CHARS = Pattern.compile("[\\\\/:*?\"<>|]");
   private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");
   private static final String[] AUDIO_EXTS = new String[]{".mp3", ".m4a", ".ogg", ".wav", ".aac"};
   private static final long INDEX_TTL_MS = 15000L;
   private static final int MAX_DOWNLOADED_CACHE = 512;
   private static final Map<String, Float> PROGRESS = new ConcurrentHashMap<>();
   private static final Map<String, Boolean> DOWNLOADING = new ConcurrentHashMap<>();
   private static final Map<String, Path> COMPLETED = new ConcurrentHashMap<>();
   private static final Map<String, Boolean> DOWNLOADED_CACHE = new ConcurrentHashMap<>();
   private static volatile Map<String, Path> indexedFiles = Collections.emptyMap();
   private static volatile Path cachedDownloadDir = null;
   private static volatile long lastIndexScanMs = 0L;
   private static final AtomicBoolean INDEX_SCAN_RUNNING = new AtomicBoolean(false);
   private static volatile boolean rescanRequested = false;
   private static volatile String statusMessage = "";

   private NebulaDownloader() {
   }

   public static String statusMessage() {
      return statusMessage;
   }

   public static boolean isDownloading(NativeAudioPlayer.NativeTrack var0) {
      return var0 != null && Boolean.TRUE.equals(DOWNLOADING.get(var0.key()));
   }

   public static float progress(NativeAudioPlayer.NativeTrack var0) {
      if (var0 == null) {
         return 0.0F;
      }

      Float var1 = PROGRESS.get(var0.key());
      return var1 == null ? 0.0F : var1;
   }

   public static void warmIndexAsync() {
      long var0 = System.currentTimeMillis();
      if (var0 - lastIndexScanMs > 15000L || indexedFiles.isEmpty()) {
         triggerIndexRefresh(false);
      }
   }

   private static void triggerIndexRefresh(boolean var0) {
      if (var0) {
         rescanRequested = true;
      }

      if (INDEX_SCAN_RUNNING.compareAndSet(false, true)) {
         INDEX_EXEC.execute(() -> {
            try {
               do {
                  rescanRequested = false;
                  Path var0x = resolveDownloadDir();
                  HashMap var1 = new HashMap();
                  if (var0x != null && Files.isDirectory(var0x)) {
                     try (Stream<Path> var2 = Files.list(var0x)) {
                        var2.forEach(var1x -> {
                           Path var2x = var1x.getFileName();
                           if (var2x != null) {
                              String var3 = var2x.toString().toLowerCase(Locale.ROOT);
                              if (var3.endsWith(".mp3") || var3.endsWith(".m4a") || var3.endsWith(".ogg") || var3.endsWith(".wav") || var3.endsWith(".aac")) {
                                 var1.put(var3, var1x);
                              }
                           }
                        });
                     } catch (Throwable var12) {
                     }
                  }

                  indexedFiles = var1;
                  DOWNLOADED_CACHE.clear();
                  lastIndexScanMs = System.currentTimeMillis();
               } while (rescanRequested);
            } finally {
               INDEX_SCAN_RUNNING.set(false);
            }
         });
      }
   }

   public static boolean isDownloaded(NativeAudioPlayer.NativeTrack var0) {
      if (var0 == null) {
         return false;
      }

      if (var0.localPath != null) {
         return true;
      }

      String var2 = var0.key();
      if (COMPLETED.containsKey(var2)) {
         return true;
      }

      long var3 = System.currentTimeMillis();
      if (var3 - lastIndexScanMs > 15000L) {
         triggerIndexRefresh(false);
      }

      Boolean var1;
      if ((var1 = DOWNLOADED_CACHE.get(var2)) != null) {
         return var1;
      }

      Map var5 = indexedFiles;
      boolean var6 = false;
      if (!var5.isEmpty()) {
         String var7 = baseFileName(var0).toLowerCase(Locale.ROOT);

         for (String var11 : AUDIO_EXTS) {
            Path var12 = (Path)var5.get(var7 + var11);
            if (var12 != null) {
               COMPLETED.putIfAbsent(var2, var12);
               var6 = true;
               break;
            }
         }
      }

      if (var6 || lastIndexScanMs > 0L) {
         if (DOWNLOADED_CACHE.size() > 512) {
            DOWNLOADED_CACHE.clear();
         }

         DOWNLOADED_CACHE.put(var2, var6);
      }

      return var6;
   }

   public static Path resolveDownloadDir() {
      Path var1 = cachedDownloadDir;
      if (var1 != null) {
         return var1;
      }

      for (Path var5 : new Path[]{
         Paths.get("/storage/emulated/0/Download/LyricsNebula"),
         Paths.get("/sdcard/Download/LyricsNebula"),
         FabricLoader.getInstance().getGameDir().resolve("lyricsnebula-downloads")
      }) {
         try {
            Files.createDirectories(var5);
            if (Files.isWritable(var5)) {
               Path var6 = var5.resolve(".lz_write_test");

               try (OutputStream var7 = Files.newOutputStream(var6)) {
                  var7.write(1);
               }

               Files.deleteIfExists(var6);
               cachedDownloadDir = var5;
               return var5;
            }
         } catch (Throwable var13) {
         }
      }

      Path var14 = FabricLoader.getInstance().getGameDir().resolve("lyricsnebula-downloads");

      try {
         Files.createDirectories(var14);
      } catch (Throwable var10) {
      }

      cachedDownloadDir = var14;
      return var14;
   }

   public static String baseFileName(NativeAudioPlayer.NativeTrack var0) {
      String var1 = sanitize(var0.artist);
      String var2 = sanitize(var0.title);
      if (!var1.isEmpty() && !"Lagu".equalsIgnoreCase(var1)) {
         return var1 + " - " + (var2.isEmpty() ? "track" : var2);
      } else {
         return var2.isEmpty() ? "track" : var2;
      }
   }

   private static String sanitize(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = INVALID_CHARS.matcher(var0).replaceAll(" ");
         if ((var1 = MULTI_SPACE.matcher(var1).replaceAll(" ").trim()).length() > 72) {
            var1 = var1.substring(0, 72).trim();
         }

         return var1;
      } else {
         return "";
      }
   }

   public static void download(NativeAudioPlayer.NativeTrack var0) {
      if (var0 != null && !var0.title.isEmpty()) {
         String var1 = var0.key();
         if (!Boolean.TRUE.equals(DOWNLOADING.putIfAbsent(var1, Boolean.TRUE))) {
            PROGRESS.put(var1, 0.0F);
            statusMessage = "Menyiapkan unduhan: " + var0.title;
            EXEC.execute(
               () -> {
                  Path var2 = null;

                  try {
                     if (var0.localPath == null || !Files.exists(var0.localPath)) {
                        NativeMusicHub.resolveFullAudio(var0);
                        String var3 = var0.streamUrl;
                        if ((var3 == null || var3.isBlank())
                           && (var3 = NativeMusicHub.resolveFallbackAudioUrl(var0.artist, var0.title, var0)) != null
                           && !var3.isBlank()) {
                           var0.streamUrl = var3;
                        }

                        if (var3 != null && !var3.isBlank()) {
                           Path var4 = resolveDownloadDir();
                           String var5 = baseFileName(var0);
                           var2 = var4.resolve(var5 + ".part");
                           String var6 = downloadStreamToFile(var3, var2, var1);
                           Path var7 = var4.resolve(var5 + "." + var6);
                           Files.move(var2, var7, StandardCopyOption.REPLACE_EXISTING);
                           var2 = null;
                           COMPLETED.put(var1, var7);
                           DOWNLOADED_CACHE.put(var1, Boolean.TRUE);
                           PROGRESS.put(var1, 1.0F);
                           statusMessage = "Tersimpan: " + var7.getFileName().toString();
                           triggerIndexRefresh(true);
                           NativeMusicHub.search(NativeMusicHub.Channel.LOCAL, "", null);
                           return;
                        }

                        statusMessage = "Gagal unduh: stream tidak ditemukan untuk " + var0.title;
                        return;
                     }

                     COMPLETED.put(var1, var0.localPath);
                     DOWNLOADED_CACHE.put(var1, Boolean.TRUE);
                     PROGRESS.put(var1, 1.0F);
                     statusMessage = "Sudah tersimpan: " + var0.title;
                  } catch (Throwable var18) {
                     cachedDownloadDir = null;
                     LyricsNebula.LOG.warn("[LyricsNebula] Download failed for {}: {}", new Object[]{var0.title, var18.toString()});
                     statusMessage = "Gagal unduh: " + var0.title;
                     return;
                  } finally {
                     if (var2 != null) {
                        try {
                           Files.deleteIfExists(var2);
                        } catch (Throwable var17) {
                        }
                     }

                     DOWNLOADING.remove(var1);
                  }
               }
            );
         }
      }
   }

   private static String downloadStreamToFile(String var0, Path var1, String var2) throws IOException {
      String var3 = var0;
      int var4 = 0;

      while (var4 < 6) {
         HttpURLConnection var6 = (HttpURLConnection)new URL(var3).openConnection();
         var6.setInstanceFollowRedirects(false);
         var6.setConnectTimeout(4000);
         var6.setReadTimeout(5000);
         var6.setRequestProperty(
            "User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
         );
         var6.setRequestProperty("Accept", "*/*");

         int var7;
         try {
            var7 = var6.getResponseCode();
         } catch (SocketTimeoutException var30) {
            var6.disconnect();
            throw new IOException("Timeout", var30);
         }

         if (var7 >= 300 && var7 < 400) {
            String var5 = var6.getHeaderField("Location");
            var6.disconnect();
            if (var5 != null && !var5.isBlank()) {
               var3 = new URL(new URL(var3), var5).toString();
               var4++;
               continue;
            }

            throw new IOException("Empty redirect");
         }

         if (var7 >= 400) {
            var6.disconnect();
            throw new IOException("HTTP " + var7);
         }

         long var8 = var6.getContentLengthLong();
         String var10 = var6.getContentType();
         byte[] var11 = new byte[16];
         int var12 = 0;

         try (
            BufferedInputStream var13 = new BufferedInputStream(var6.getInputStream(), 16384);
            BufferedOutputStream var14 = new BufferedOutputStream(Files.newOutputStream(var1), 16384);
         ) {
            byte[] var16 = new byte[16384];
            long var17 = 0L;

            int var15;
            while ((var15 = var13.read(var16)) >= 0) {
               if (var15 != 0) {
                  if (var12 < var11.length) {
                     int var19 = Math.min(var11.length - var12, var15);
                     System.arraycopy(var16, 0, var11, var12, var19);
                     var12 += var19;
                  }

                  if (var17 + var15 > 67108864L) {
                     throw new IOException("Download exceeds 64MB limit");
                  }

                  var14.write(var16, 0, var15);
                  var17 += var15;
                  if (var8 > 0L) {
                     PROGRESS.put(var2, Math.min(0.99F, (float)var17 / (float)var8));
                  }
               }
            }

            var14.flush();
            if (var17 < 1024L || var12 >= 4 && (var11[0] == 60 || var11[0] == 123 && var11[1] == 34)) {
               throw new IOException("Non-audio download payload");
            }
         } catch (SocketTimeoutException var33) {
            throw new IOException("Timeout", var33);
         } finally {
            var6.disconnect();
         }

         return detectExt(var3, var10, var11, var12);
      }

      throw new IOException("Too many redirects");
   }

   private static String detectExt(String var0, String var1, byte[] var2, int var3) {
      if (var3 >= 12 && var2[4] == 102 && var2[5] == 116 && var2[6] == 121 && var2[7] == 112) {
         return "m4a";
      } else if (var3 >= 4 && var2[0] == 79 && var2[1] == 103 && var2[2] == 103 && var2[3] == 83) {
         return "ogg";
      } else if (var3 >= 12 && var2[0] == 82 && var2[1] == 73 && var2[2] == 70 && var2[3] == 70) {
         return "wav";
      } else if (var3 >= 3 && var2[0] == 73 && var2[1] == 68 && var2[2] == 51) {
         return "mp3";
      } else if (var3 >= 2 && (var2[0] & 255) == 255 && (var2[1] & 246) == 240) {
         return "aac";
      } else {
         String var4 = (var1 == null ? "" : var1).toLowerCase(Locale.ROOT);
         String var5 = (var0 == null ? "" : var0).toLowerCase(Locale.ROOT);
         if (var4.contains("mp4") || var4.contains("m4a") || var5.contains(".m4a") || var5.contains(".mp4")) {
            return "m4a";
         } else if (var4.contains("ogg") || var5.contains(".ogg")) {
            return "ogg";
         } else {
            return !var4.contains("wav") && !var5.contains(".wav") ? "mp3" : "wav";
         }
      }
   }
}
