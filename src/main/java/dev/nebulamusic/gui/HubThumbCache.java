package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Col;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1060;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class HubThumbCache {
   public static final int MAX_TEXTURES = 18;
   public static final int THUMB_PX = 48;
   private static final int MAX_UPLOADS_PER_FRAME = 8;
   private static final int MAX_IN_FLIGHT = 16;
   private static final int MAX_READY_PIXELS = 48;
   private static final int MAX_DOWNLOAD_BYTES = 262144;
   private static final long STALE_FRAME_WINDOW = 240L;
   private static final long FAILED_RETRY_MS = 30000L;
   private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36";
   private static final Pattern GOOGLE_SIZE_PAT = Pattern.compile("=w\\d+-h\\d+[^/?&#]*");
   private static final Pattern ITUNES_SIZE_PAT = Pattern.compile("\\b\\d+x\\d+bb\\b");
   private static final int[] ROUND_ALPHA_MASK_48 = buildAlphaMask(48);
   private static final ExecutorService EXEC = Executors.newFixedThreadPool(6, var0 -> {
      Thread var1 = new Thread(var0, "Nebula-HubThumb");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService HTTP_EXEC = Executors.newCachedThreadPool(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-HubThumbHttp");
      var1.setDaemon(true);
      return var1;
   });
   private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
      .version(Version.HTTP_2)
      .followRedirects(Redirect.NORMAL)
      .connectTimeout(Duration.ofMillis(3500L))
      .executor(HTTP_EXEC)
      .build();
   private static final Map<String, HubThumbCache.ThumbEntry> TEXTURES = new LinkedHashMap<>(32, 0.75F, true);
   private static final ConcurrentHashMap<String, int[]> READY_PIXELS = new ConcurrentHashMap<>();
   private static final Set<String> IN_FLIGHT = ConcurrentHashMap.newKeySet();
   private static final ConcurrentHashMap<String, Long> LAST_SEEN_FRAME = new ConcurrentHashMap<>();
   private static final Map<String, Long> FAILED = Collections.synchronizedMap(new LinkedHashMap<String, Long>(64, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, Long> var1) {
         return this.size() > 64;
      }
   });
   private static final AtomicLong FRAME_SEQ = new AtomicLong(1L);
   private static final AtomicInteger SLOT_GEN = new AtomicInteger(0);
   private static final AtomicInteger EPOCH = new AtomicInteger(0);
   private static int uploadsThisFrame = 0;

   private HubThumbCache() {
   }

   private static int[] buildAlphaMask(int var0) {
      int[] var1 = new int[var0 * var0];
      float var2 = Math.max(2.0F, var0 * 0.2F);
      float var3 = var0 * 0.5F;
      float var4 = var3 - var2;

      for (int var5 = 0; var5 < var0; var5++) {
         float var6 = Math.max(0.0F, Math.abs(var5 + 0.5F - var3) - var4);
         int var7 = var5 * var0;

         for (int var8 = 0; var8 < var0; var8++) {
            float var9 = Math.max(0.0F, Math.abs(var8 + 0.5F - var3) - var4);
            float var10 = (float)Math.hypot(var9, var6);
            float var11 = Math.max(0.0F, Math.min(1.0F, var2 - var10 + 0.5F));
            int var12 = Math.round(var11 * 255.0F);
            var1[var7 + var8] = var12 << 24;
         }
      }

      return var1;
   }

   public static void beginFrame() {
      FRAME_SEQ.incrementAndGet();
      uploadsThisFrame = 0;
   }

   public static int cachedTextureCount() {
      return TEXTURES.size();
   }

   public static int pendingCount() {
      return IN_FLIGHT.size();
   }

   private static boolean isRecentlyFailed(String var0) {
      Long var1 = FAILED.get(var0);
      if (var1 == null) {
         return false;
      } else if (System.currentTimeMillis() - var1 > 30000L) {
         FAILED.remove(var0);
         return false;
      } else {
         return true;
      }
   }

   public static String toFastThumbUrl(String var0) {
      if (var0 == null || var0.isEmpty()) {
         return var0;
      } else if (var0.contains("cdn-images.dzcdn.net")) {
         return var0.replace("/250x250-", "/56x56-").replace("/500x500-", "/56x56-").replace("/1000x1000-", "/56x56-");
      } else if (var0.contains("mzstatic.com")) {
         return ITUNES_SIZE_PAT.matcher(var0).replaceFirst("60x60bb");
      } else if (var0.contains("googleusercontent.com") || var0.contains("yt3.ggpht.com")) {
         return GOOGLE_SIZE_PAT.matcher(var0).replaceFirst("=w120-h120-l90-rj");
      } else {
         return var0.contains("i.ytimg.com/vi/")
            ? var0.replace("/maxresdefault.jpg", "/default.jpg")
               .replace("/sddefault.jpg", "/default.jpg")
               .replace("/hq720.jpg", "/default.jpg")
               .replace("/hqdefault.jpg", "/default.jpg")
               .replace("/mqdefault.jpg", "/default.jpg")
            : var0;
      }
   }

   public static boolean drawOrRequest(class_332 var0, String var1, float var2, float var3, float var4, float var5) {
      if (var1 != null && !var1.isBlank() && var0 != null) {
         String var6 = var1.trim();
         long var7 = FRAME_SEQ.get();
         LAST_SEEN_FRAME.put(var6, var7);
         HubThumbCache.ThumbEntry var9 = TEXTURES.get(var6);
         if (var9 != null) {
            drawEntry(var0, var9, var2, var3, var4, var5);
            return true;
         }

         if (uploadsThisFrame < 8) {
            int[] var10 = READY_PIXELS.remove(var6);
            if (var10 != null) {
               var9 = uploadTexture(var6, var10);
               if (var9 != null) {
                  uploadsThisFrame++;
                  drawEntry(var0, var9, var2, var3, var4, var5);
                  return true;
               }
            }
         }

         if (!READY_PIXELS.containsKey(var6) && !isRecentlyFailed(var6) && IN_FLIGHT.size() < 16 && IN_FLIGHT.add(var6)) {
            int var12 = EPOCH.get();
            EXEC.submit(() -> loadTask(var6, var7, var12));
         }

         return false;
      } else {
         return false;
      }
   }

   private static void loadTask(String var0, long var1, int var3) {
      try {
         if (var3 != EPOCH.get()) {
            return;
         }

         Long var4 = LAST_SEEN_FRAME.get(var0);
         if (var4 == null || FRAME_SEQ.get() - var4 > 240L) {
            return;
         }

         String var5 = toFastThumbUrl(var0);
         byte[] var6 = downloadCapped(var5, 262144);
         if ((var6 == null || var6.length == 0) && !var5.equals(var0) && var3 == EPOCH.get()) {
            var6 = downloadCapped(var0, 262144);
         }

         if (var6 == null || var6.length == 0 || var3 != EPOCH.get()) {
            FAILED.put(var0, System.currentTimeMillis());
            return;
         }

         var4 = LAST_SEEN_FRAME.get(var0);
         if (var4 == null || FRAME_SEQ.get() - var4 > 240L) {
            return;
         }

         BufferedImage var7 = ImageIO.read(new ByteArrayInputStream(var6));
         if (var7 == null) {
            FAILED.put(var0, System.currentTimeMillis());
            return;
         }

         int[] var8 = downsampleSquareRounded(var7, 48);
         if (var8 == null || var3 != EPOCH.get()) {
            return;
         }

         if (READY_PIXELS.size() >= 48) {
            trimReadyPixels();
         }

         READY_PIXELS.put(var0, var8);
      } catch (Throwable var12) {
         FAILED.put(var0, System.currentTimeMillis());
         return;
      } finally {
         IN_FLIGHT.remove(var0);
      }
   }

   private static void trimReadyPixels() {
      long var0 = FRAME_SEQ.get();
      Iterator var2 = READY_PIXELS.entrySet().iterator();

      while (var2.hasNext() && READY_PIXELS.size() >= 48) {
         Entry var3 = (Entry)var2.next();
         Long var4 = LAST_SEEN_FRAME.get(var3.getKey());
         if (var4 == null || var0 - var4 > 24L) {
            var2.remove();
         }
      }

      if (READY_PIXELS.size() >= 48) {
         Iterator var5 = READY_PIXELS.keySet().iterator();
         if (var5.hasNext()) {
            var5.next();
            var5.remove();
         }
      }
   }

   public static int[] downsampleSquareRounded(BufferedImage var0, int var1) {
      if (var0 != null && var1 > 0) {
         int var2 = var0.getWidth();
         int var3 = var0.getHeight();
         if (var2 > 0 && var3 > 0) {
            int var4 = Math.min(var2, var3);
            int var5 = (var2 - var4) / 2;
            int var6 = (var3 - var4) / 2;
            int[] var7 = var0.getRGB(var5, var6, var4, var4, null, 0, var4);
            int[] var8 = new int[var1 * var1];
            int[] var9 = var1 == 48 ? ROUND_ALPHA_MASK_48 : buildAlphaMask(var1);

            for (int var10 = 0; var10 < var1; var10++) {
               int var11 = var10 * var4 / var1 * var4;
               int var12 = var10 * var1;

               for (int var13 = 0; var13 < var1; var13++) {
                  int var14 = var13 * var4 / var1;
                  int var15 = var12 + var13;
                  var8[var15] = var9[var15] | var7[var11 + var14] & 16777215;
               }
            }

            return var8;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static HubThumbCache.ThumbEntry uploadTexture(String var0, int[] var1) {
      try {
         int var2 = SLOT_GEN.incrementAndGet();
         class_2960 var3 = Nebula.id("dynamic/hub_thumb_" + var2);
         class_1011 var4 = new class_1011(48, 48, false);

         for (int var5 = 0; var5 < 48; var5++) {
            int var6 = var5 * 48;

            for (int var7 = 0; var7 < 48; var7++) {
               var4.method_61941(var7, var5, var1[var6 + var7]);
            }
         }

         class_1060 var10 = class_310.method_1551().method_1531();
         var10.method_4616(var3, new class_1043(() -> "nebula hub thumb " + var2, var4));
         HubThumbCache.ThumbEntry var11 = new HubThumbCache.ThumbEntry(var3, 48);
         TEXTURES.put(var0, var11);

         while (TEXTURES.size() > 18) {
            Iterator var12 = TEXTURES.entrySet().iterator();
            if (!var12.hasNext()) {
               break;
            }

            Entry var8 = (Entry)var12.next();
            var12.remove();
            destroyEntry(var10, (HubThumbCache.ThumbEntry)var8.getValue());
         }

         return var11;
      } catch (Throwable var9) {
         return null;
      }
   }

   private static void drawEntry(class_332 var0, HubThumbCache.ThumbEntry var1, float var2, float var3, float var4, float var5) {
      float var6 = Gfx.scale();
      int var7 = Math.max(2, Math.round(var4 * var6));
      var0.method_51448().pushMatrix();
      var0.method_51448().translate(var2, var3);
      var0.method_51448().scale(1.0F / var6, 1.0F / var6);
      var0.method_25293(class_10799.field_56883, var1.id, 0, 0, 0.0F, 0.0F, var7, var7, var1.size, var1.size, var1.size, var1.size, Col.alpha(-1, var5));
      var0.method_51448().popMatrix();
   }

   private static void destroyEntry(class_1060 var0, HubThumbCache.ThumbEntry var1) {
      if (var1 != null) {
         try {
            var0.method_4615(var1.id);
         } catch (Throwable var3) {
         }
      }
   }

   public static void clear() {
      EPOCH.incrementAndGet();
      READY_PIXELS.clear();
      IN_FLIGHT.clear();
      LAST_SEEN_FRAME.clear();
      FAILED.clear();

      try {
         class_1060 var0 = class_310.method_1551().method_1531();

         for (HubThumbCache.ThumbEntry var2 : TEXTURES.values()) {
            destroyEntry(var0, var2);
         }
      } catch (Throwable var3) {
      }

      TEXTURES.clear();
   }

   private static byte[] downloadCapped(String var0, int var1) {
      try {
         HttpRequest var2 = HttpRequest.newBuilder(URI.create(var0))
            .timeout(Duration.ofMillis(4000L))
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36")
            .header("Accept", "image/jpeg,image/png,image/*,*/*")
            .GET()
            .build();
         HttpResponse var3 = HTTP_CLIENT.send(var2, BodyHandlers.ofInputStream());
         int var4 = var3.statusCode();
         if (var4 >= 200 && var4 < 300) {
            long var36 = var3.headers().firstValueAsLong("content-length").orElse(-1L);
            if (var36 > var1 * 2L) {
               try {
                  InputStream var39 = (InputStream)var3.body();
                  if (var39 != null) {
                     var39.close();
                  }
               } catch (Throwable var25) {
               }

               return null;
            }

            try (InputStream var38 = (InputStream)var3.body()) {
               if (var38 != null) {
                  ByteArrayOutputStream var41 = new ByteArrayOutputStream(4096);
                  byte[] var42 = new byte[4096];
                  int var43 = 0;

                  int var45;
                  while ((var45 = var38.read(var42)) >= 0) {
                     if (var45 != 0) {
                        if (var43 + var45 > var1) {
                           return null;
                        }

                        var41.write(var42, 0, var45);
                        var43 += var45;
                     }
                  }

                  return var41.toByteArray();
               }

               return null;
            }
         }

         try {
            InputStream var5 = (InputStream)var3.body();
            if (var5 != null) {
               var5.close();
            }
         } catch (Throwable var26) {
         }
      } catch (Throwable var31) {
      }

      HttpURLConnection var32 = null;

      try {
         String var33 = var0;

         for (int var34 = 0; var34 < 3; var34++) {
            var32 = (HttpURLConnection)new URL(var33).openConnection();
            var32.setInstanceFollowRedirects(false);
            var32.setConnectTimeout(3000);
            var32.setReadTimeout(4000);
            var32.setRequestProperty(
               "User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            );
            var32.setRequestProperty("Accept", "image/jpeg,image/png,image/*,*/*");
            int var35 = var32.getResponseCode();
            if (var35 < 300 || var35 >= 400) {
               if (var35 < 200 || var35 >= 300) {
                  return null;
               }

               try (InputStream var37 = var32.getInputStream()) {
                  ByteArrayOutputStream var7 = new ByteArrayOutputStream(4096);
                  byte[] var8 = new byte[4096];
                  int var9 = 0;

                  int var10;
                  while ((var10 = var37.read(var8)) >= 0) {
                     if (var10 != 0) {
                        if (var9 + var10 > var1) {
                           return null;
                        }

                        var7.write(var8, 0, var10);
                        var9 += var10;
                     }
                  }

                  return var7.toByteArray();
               }
            }

            String var6 = var32.getHeaderField("Location");
            var32.disconnect();
            var32 = null;
            if (var6 == null || var6.isBlank()) {
               return null;
            }

            var33 = new URL(new URL(var33), var6).toString();
         }
      } catch (Throwable var28) {
      } finally {
         if (var32 != null) {
            var32.disconnect();
         }
      }

      return null;
   }

   private static final class ThumbEntry {
      final class_2960 id;
      final int size;

      ThumbEntry(class_2960 var1, int var2) {
         this.id = var1;
         this.size = var2;
      }
   }
}
