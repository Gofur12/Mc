package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Col;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1060;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class CoverArt {
   private static final int MAX_CACHED_TEXTURES = 8;
   private static final class_2960 DEFAULT_ID = Nebula.id("dynamic/cover");
   private static final ExecutorService COVER_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-CoverDecode");
      var1.setDaemon(true);
      return var1;
   });
   private static final AtomicInteger SLOT_GEN = new AtomicInteger();
   private static final Map<String, CoverArt.CachedEntry> CACHE = new LinkedHashMap<>(12, 0.75F, true);
   private static long loadedSeq = -2L;
   private static String activeCacheKey = "";
   private static volatile CoverArt.CachedEntry activeEntry = null;
   private static volatile int[] decoded = null;
   private static volatile long decodedSeq = -3L;
   private static volatile String decodedKey = "";
   public static final int FALLBACK_PRIMARY = -14796150;
   public static final int FALLBACK_SECONDARY = -13418155;
   public static final int FALLBACK_BASE = -16315886;

   private CoverArt() {
   }

   public static class_2960 id() {
      CoverArt.CachedEntry var0 = activeEntry;
      return var0 != null ? var0.id : DEFAULT_ID;
   }

   private static String coverKey(MediaManager var0, byte[] var1) {
      String var2 = var0.track() != null ? var0.track().key() : "";
      int var3 = var1.length;
      if (var1.length > 0) {
         var3 = var3 * 31 + (var1[0] & 255);
         var3 = var3 * 31 + (var1[var1.length / 2] & 255);
         var3 = var3 * 31 + (var1[var1.length - 1] & 255);
      }

      return var2 + "|" + var1.length + "|" + var3;
   }

   public static boolean ready() {
      MediaManager var0 = MediaManager.get();
      long var1 = var0.coverSeq();
      if (var1 != var0.songSeq()) {
         if (activeEntry != null && loadedSeq != var1) {
            activeEntry = null;
            activeCacheKey = "";
         }

         return false;
      } else if (var1 == loadedSeq) {
         CoverArt.CachedEntry var9 = activeEntry;
         if (var9 != null) {
            return true;
         }

         int[] var10 = decoded;
         if (var10 != null && decodedSeq == var1) {
            CoverArt.CachedEntry var11 = uploadToCache(decodedKey, var10);
            decoded = null;
            if (var11 != null) {
               activeEntry = var11;
               activeCacheKey = decodedKey;
               return true;
            }
         }

         return false;
      } else {
         byte[] var3 = var0.cover();
         if (var3 != null && var3.length != 0) {
            String var4 = coverKey(var0, var3);
            CoverArt.CachedEntry var5 = CACHE.get(var4);
            if (var5 != null) {
               loadedSeq = var1;
               activeEntry = var5;
               activeCacheKey = var4;
               decoded = null;
               return true;
            } else {
               loadedSeq = var1;
               activeEntry = null;
               activeCacheKey = var4;
               decoded = null;
               long var6 = var1;
               String var8 = var4;
               COVER_EXEC.submit(() -> {
                  if (var6 == var0.songSeq()) {
                     try {
                        BufferedImage var5x = ImageIO.read(new ByteArrayInputStream(var3));
                        if (var5x == null) {
                           return;
                        }

                        int var6x = Math.min(var5x.getWidth(), var5x.getHeight());
                        int var7 = (var5x.getWidth() - var6x) / 2;
                        int var8x = (var5x.getHeight() - var6x) / 2;
                        int var9x = Math.min(128, var6x);
                        int[] var10x = new int[var9x * var9x + 1];
                        var10x[0] = var9x;

                        for (int var11x = 0; var11x < var9x; var11x++) {
                           int var12 = var8x + var11x * var6x / var9x;

                           for (int var13 = 0; var13 < var9x; var13++) {
                              var10x[1 + var11x * var9x + var13] = 0xFF000000 | var5x.getRGB(var7 + var13 * var6x / var9x, var12) & 16777215;
                           }
                        }

                        decodedKey = var8;
                        decodedSeq = var6;
                        decoded = var10x;
                     } catch (Throwable var14) {
                     }
                  }
               });
               return false;
            }
         } else {
            loadedSeq = var1;
            activeEntry = null;
            activeCacheKey = "";
            decoded = null;
            return false;
         }
      }
   }

   private static CoverArt.CachedEntry uploadToCache(String var0, int[] var1) {
      try {
         int var4 = var1[0];
         int var5 = SLOT_GEN.incrementAndGet();
         class_2960 var6 = Nebula.id("dynamic/cover_" + var5);
         class_2960 var7 = Nebula.id("dynamic/cover_round_" + var5);
         class_1011 var8 = new class_1011(var4, var4, false);

         for (int var9 = 0; var9 < var4; var9++) {
            for (int var3 = 0; var3 < var4; var3++) {
               var8.method_61941(var3, var9, var1[1 + var9 * var4 + var3]);
            }
         }

         class_1060 var19 = class_310.method_1551().method_1531();
         var19.method_4616(var6, new class_1043(() -> "nebula cover " + var5, var8));
         int var18 = Math.min(var4, 96);
         class_1011 var10 = new class_1011(var18, var18, false);
         float var11 = var18 / 2.0F;

         for (int var2 = 0; var2 < var18; var2++) {
            for (int var12 = 0; var12 < var18; var12++) {
               float var13 = (float)Math.hypot(var12 + 0.5F - var11, var2 + 0.5F - var11);
               float var14 = Math.max(0.0F, Math.min(1.0F, var11 - var13));
               int var15 = var1[1 + var2 * var4 / var18 * var4 + var12 * var4 / var18];
               var10.method_61941(var12, var2, (int)(var14 * 255.0F) << 24 | var15 & 16777215);
            }
         }

         var19.method_4616(var7, new class_1043(() -> "nebula cover round " + var5, var10));
         int var17 = vividOf(var1);
         int[] var20 = extractAdaptivePalette(var1);
         CoverArt.CachedEntry var21 = new CoverArt.CachedEntry(var6, var7, var4, var4, var18, var17, var20[0], var20[1], var20[2]);
         CACHE.put(var0, var21);

         while (CACHE.size() > 8) {
            String var22 = CACHE.keySet().iterator().next();
            CoverArt.CachedEntry var23 = CACHE.remove(var22);
            if (var23 != null) {
               destroyEntry(var23);
            }
         }

         return var21;
      } catch (Throwable var16) {
         Nebula.LOG.debug("Cover art failed", var16);
         return null;
      }
   }

   public static int vivid() {
      CoverArt.CachedEntry var0 = activeEntry;
      return var0 != null ? var0.vivid : 0;
   }

   public static boolean hasAdaptivePalette() {
      return activeEntry != null;
   }

   public static int adaptivePrimary() {
      CoverArt.CachedEntry var0 = activeEntry;
      return var0 != null ? var0.primaryVibrant : -14796150;
   }

   public static int adaptiveSecondary() {
      CoverArt.CachedEntry var0 = activeEntry;
      return var0 != null ? var0.secondaryAccent : -13418155;
   }

   public static int adaptiveBase() {
      CoverArt.CachedEntry var0 = activeEntry;
      return var0 != null ? var0.deepDarkBase : -16315886;
   }

   private static int[] extractAdaptivePalette(int[] var0) {
      int var1 = var0[0];
      int var2 = var1 * var1;
      if (var2 <= 0) {
         return new int[]{-14796150, -13418155, -16315886};
      }

      double[] var3 = new double[24];
      double[] var4 = new double[24];
      double[] var5 = new double[24];
      double[] var6 = new double[24];
      double var7 = 0.0;
      double var9 = 0.0;
      double var11 = 0.0;
      double var13 = 0.0;
      double var15 = 0.0;
      double var17 = 0.0;
      double var19 = 0.0;
      double var21 = 0.0;
      float[] var23 = new float[3];
      int var24 = Math.max(1, var2 > 4096 ? 2 : 1);

      for (int var25 = 1; var25 <= var2; var25 += var24) {
         int var26 = var0[var25];
         int var27 = var26 >> 16 & 0xFF;
         int var28 = var26 >> 8 & 0xFF;
         int var29 = var26 & 0xFF;
         Color.RGBtoHSB(var27, var28, var29, var23);
         float var30 = var23[1];
         float var31 = var23[2];
         var7 += var27;
         var9 += var28;
         var11 += var29;
         var13++;
         if (var31 >= 0.04F && var31 <= 0.42F) {
            double var32 = 1.0 + var30 * 0.6;
            var15 += var27 * var32;
            var17 += var28 * var32;
            var19 += var29 * var32;
            var21 += var32;
         }

         if (var30 >= 0.14F && var31 >= 0.1F) {
            double var55 = (0.35 + 1.55 * var30 * var30) * (0.35 + 0.65 * Math.sin(Math.min(1.0F, var31) * Math.PI * 0.85));
            int var34 = Math.min(23, Math.max(0, (int)(var23[0] * 24.0F) % 24));
            var3[var34] += var55;
            var4[var34] += var27 * var55;
            var5[var34] += var28 * var55;
            var6[var34] += var29 * var55;
         }
      }

      int var42 = -1;
      double var43 = 0.0;

      for (int var44 = 0; var44 < 24; var44++) {
         double var46 = var3[var44] + 0.3 * (var3[(var44 + 24 - 1) % 24] + var3[(var44 + 1) % 24]);
         if (var46 > var43) {
            var43 = var46;
            var42 = var44;
         }
      }

      int var45 = -14796150;
      if (var42 >= 0 && var3[var42] > 0.0) {
         int var48 = (var42 + 24 - 1) % 24;
         int var51 = (var42 + 1) % 24;
         double var54 = var3[var42] + 0.3 * (var3[var48] + var3[var51]);
         int var33 = (int)((var4[var42] + 0.3 * (var4[var48] + var4[var51])) / var54);
         int var63 = (int)((var5[var42] + 0.3 * (var5[var48] + var5[var51])) / var54);
         int var35 = (int)((var6[var42] + 0.3 * (var6[var48] + var6[var51])) / var54);
         Color.RGBtoHSB(Math.max(0, Math.min(255, var33)), Math.max(0, Math.min(255, var63)), Math.max(0, Math.min(255, var35)), var23);
         float var36 = Math.max(0.54F, Math.min(0.95F, var23[1] * 1.15F));
         float var37 = Math.max(0.56F, Math.min(0.92F, var23[2] * 1.12F));
         var45 = 0xFF000000 | Color.HSBtoRGB(var23[0], var36, var37) & 16777215;
      } else if (var13 > 0.0) {
         int var47 = (int)(var7 / var13);
         int var50 = (int)(var9 / var13);
         int var53 = (int)(var11 / var13);
         var45 = Col.lerp(-14796150, 0xFF000000 | var47 << 16 | var50 << 8 | var53, 0.35F);
      }

      int var49 = -1;
      double var52 = 0.0;
      if (var42 >= 0) {
         for (int var56 = 0; var56 < 24; var56++) {
            int var58 = Math.abs(var56 - var42);
            var58 = Math.min(var58, 24 - var58);
            if (var58 >= 3) {
               double var64 = var3[var56] + 0.25 * (var3[(var56 + 24 - 1) % 24] + var3[(var56 + 1) % 24]);
               if (var64 > var52) {
                  var52 = var64;
                  var49 = var56;
               }
            }
         }
      }

      int var57;
      if (var49 >= 0 && var52 >= var43 * 0.12 && var3[var49] > 0.0) {
         int var61 = (var49 + 24 - 1) % 24;
         int var65 = (var49 + 1) % 24;
         double var69 = var3[var49] + 0.25 * (var3[var61] + var3[var65]);
         int var72 = (int)((var4[var49] + 0.25 * (var4[var61] + var4[var65])) / var69);
         int var38 = (int)((var5[var49] + 0.25 * (var5[var61] + var5[var65])) / var69);
         int var39 = (int)((var6[var49] + 0.25 * (var6[var61] + var6[var65])) / var69);
         Color.RGBtoHSB(Math.max(0, Math.min(255, var72)), Math.max(0, Math.min(255, var38)), Math.max(0, Math.min(255, var39)), var23);
         float var40 = Math.max(0.48F, Math.min(0.92F, var23[1] * 1.1F));
         float var41 = Math.max(0.5F, Math.min(0.88F, var23[2] * 1.08F));
         var57 = 0xFF000000 | Color.HSBtoRGB(var23[0], var40, var41) & 16777215;
      } else {
         Color.RGBtoHSB(Col.r(var45), Col.g(var45), Col.b(var45), var23);
         float var60 = (var23[0] + 0.1F) % 1.0F;
         var57 = 0xFF000000 | Color.HSBtoRGB(var60, Math.max(0.42F, var23[1] * 0.85F), Math.max(0.46F, var23[2] * 0.82F)) & 16777215;
      }

      int var62 = -16315886;
      if (var21 > 0.0) {
         var62 = 0xFF000000 | Math.min(48, (int)(var15 / var21)) << 16 | Math.min(48, (int)(var17 / var21)) << 8 | Math.min(56, (int)(var19 / var21));
      }

      int var66 = Col.lerp(var62, var45, 0.2F);
      var66 = Col.lerp(var66, var57, 0.08F);
      Color.RGBtoHSB(Col.r(var66), Col.g(var66), Col.b(var66), var23);
      float var70 = Math.max(0.06F, Math.min(0.14F, var23[2] > 0.01F ? var23[2] : 0.09F));
      float var71 = Math.min(0.75F, Math.max(0.25F, var23[1]));
      var66 = 0xFF000000 | Color.HSBtoRGB(var23[0], var71, var70) & 16777215;
      return new int[]{var45, var57, var66};
   }

   private static int vividOf(int[] var0) {
      double var1 = 0.0;
      double var3 = 0.0;
      double var5 = 0.0;
      double var7 = 0.0;
      int var9 = var0[0];
      float[] var10 = new float[3];

      for (byte var11 = 1; var11 < 1 + var9 * var9; var11 += 3) {
         int var12 = var0[var11];
         int var13 = var12 >> 16 & 0xFF;
         int var14 = var12 >> 8 & 0xFF;
         int var15 = var12 & 0xFF;
         Color.RGBtoHSB(var13, var14, var15, var10);
         double var16 = var10[1] * var10[1] * var10[2] * var10[2] + 1.0E-4;
         var1 += var13 * var16;
         var3 += var14 * var16;
         var5 += var15 * var16;
         var7 += var16;
      }

      if (var7 <= 0.0) {
         return 13938487;
      }

      Color.RGBtoHSB((int)(var1 / var7), (int)(var3 / var7), (int)(var5 / var7), var10);
      return Color.HSBtoRGB(var10[0], Math.max(0.45F, var10[1]), Math.max(0.85F, var10[2])) & 16777215;
   }

   public static void clearUnused() {
      NebulaConfig var0 = ConfigManager.get();
      if (!var0.enabled || MediaManager.get().track() == null) {
         activeEntry = null;
         activeCacheKey = "";
         decoded = null;
         loadedSeq = -2L;
      }
   }

   public static void drawRound(class_332 var0, float var1, float var2, float var3, float var4) {
      CoverArt.CachedEntry var5 = activeEntry;
      if (var5 != null) {
         float var6 = Gfx.scale();
         int var7 = Math.max(2, Math.round(var3 * 2.0F * var6));
         var0.method_51448().pushMatrix();
         var0.method_51448().translate(var1, var2);
         var0.method_51448().scale(1.0F / var6, 1.0F / var6);
         var0.method_25293(
            class_10799.field_56883, var5.idRound, -var7 / 2, -var7 / 2, 0.0F, 0.0F, var7, var7, var5.rw, var5.rw, var5.rw, var5.rw, Col.alpha(-1, var4)
         );
         var0.method_51448().popMatrix();
      }
   }

   public static void draw(class_332 var0, float var1, float var2, float var3, float var4) {
      CoverArt.CachedEntry var5 = activeEntry;
      if (var5 != null) {
         float var6 = Gfx.scale();
         int var7 = Math.round(var3 * var6);
         var0.method_51448().pushMatrix();
         var0.method_51448().translate(var1, var2);
         var0.method_51448().scale(1.0F / var6, 1.0F / var6);
         var0.method_25293(class_10799.field_56883, var5.id, 0, 0, 0.0F, 0.0F, var7, var7, var5.w, var5.h, var5.w, var5.h, Col.alpha(-1, var4));
         var0.method_51448().popMatrix();
      }
   }

   private static void destroyEntry(CoverArt.CachedEntry var0) {
      try {
         class_1060 var1 = class_310.method_1551().method_1531();
         var1.method_4615(var0.id);
         var1.method_4615(var0.idRound);
      } catch (Throwable var2) {
      }
   }

   private static final class CachedEntry {
      final class_2960 id;
      final class_2960 idRound;
      final int w;
      final int h;
      final int rw;
      final int vivid;
      final int primaryVibrant;
      final int secondaryAccent;
      final int deepDarkBase;

      CachedEntry(class_2960 var1, class_2960 var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9) {
         this.id = var1;
         this.idRound = var2;
         this.w = var3;
         this.h = var4;
         this.rw = var5;
         this.vivid = var6;
         this.primaryVibrant = var7;
         this.secondaryAccent = var8;
         this.deepDarkBase = var9;
      }
   }
}
