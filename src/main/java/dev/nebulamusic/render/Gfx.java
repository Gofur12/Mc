package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_10799;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_4587.class_4665;
import net.minecraft.class_4597.class_4598;

public final class Gfx {
   private static class_4587 wPose;
   private static class_4597 wBuf;
   public static float worldDepth;
   private static final float[] W0;
   private static final float[] W1;
   private static final float[] W2;
   private static final float[] W3;
   private static final float[] TMP_F0 = new float[3];
   private static final float[] TMP_F1 = new float[3];
   private static final float[] TMP_F2 = new float[3];
   private static final float[] TMP_F3 = new float[3];
   private static final int[] WORLD_QUAD_ORDER = new int[]{0, 1, 2, 3, 3, 2, 1, 0};
   private static float[] bandNxBuf = new float[32];
   private static float[] bandNyBuf = new float[32];
   private static long cachedScaleFrame = -1L;
   private static float cachedScaleVal = 1.0F;
   private static class_327 cachedFontRenderer;
   private static final Set<class_1921> wUsed;
   private static int wSeq;
   private static final Gfx.Seg[] SEGS;
   private static int segNext;
   private static final class_2960 ROUND;
   private static final class_2960 RING;
   private static final class_2960 SOFT;
   private static final class_2960 DOT;
   private static final class_2960 GLOW;
   private static final class_2960 BAND;
   private static final int MAX_ELLIPSE_CACHE = 1024;
   private static final Map<String, String> ELLIPSE_CACHE = new LinkedHashMap<String, String>(256, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, String> var1) {
         return this.size() > 1024;
      }
   };
   private static final int ELLIPSE_FAST_SLOTS = 16;
   private static final String[] ELLIPSE_FAST_STR = new String[16];
   private static final String[] ELLIPSE_FAST_FONT = new String[16];
   private static final int[] ELLIPSE_FAST_FS = new int[16];
   private static final int[] ELLIPSE_FAST_MW = new int[16];
   private static final String[] ELLIPSE_FAST_RES = new String[16];
   private static int ellipseFastCursor;
   private static final float[] COS64 = new float[65];
   private static final float[] SIN64 = new float[65];
   private static final String[] TIME_CACHE = new String[3600];
   private static final StringBuilder TIME_SB = new StringBuilder(12);

   private Gfx() {
   }

   public static boolean inWorld() {
      return wPose != null;
   }

   public static boolean isUltraPerf() {
      NebulaConfig var0 = ConfigManager.get();
      return var0 != null && var0.ultraPerf;
   }

   public static String formatTime(long var0) {
      long var4 = Math.max(0L, var0 / 1000L);
      if (var4 < TIME_CACHE.length) {
         return TIME_CACHE[(int)var4];
      }

      StringBuilder var2 = TIME_SB;
      StringBuilder var3 = TIME_SB;
      synchronized (TIME_SB) {
         TIME_SB.setLength(0);
         long var8 = var4 / 60L;
         long var10 = var4 % 60L;
         TIME_SB.append(var8).append(var10 < 10L ? ":0" : ":").append(var10);
         return TIME_SB.toString();
      }
   }

   public static void beginWorld(class_4587 var0, class_4597 var1) {
      wPose = var0;
      wBuf = var1;
      worldDepth = skyDepth();
      wSeq = 0;
   }

   public static float skyDepth() {
      class_310 var0 = class_310.method_1551();
      return Math.max(20.0F, Math.min(96.0F, var0.field_1690.method_38521() * 16.0F * 0.5F));
   }

   public static void flushWorld() {
      flushBands();
      if (wBuf instanceof class_4598 var1) {
         for (class_1921 var3 : wUsed) {
            var1.method_22994(var3);
         }
      }
   }

   public static void endWorld() {
      flushBands();
      if (wBuf instanceof class_4598 var1) {
         for (class_1921 var3 : wUsed) {
            var1.method_22994(var3);
         }
      }

      wUsed.clear();
      wPose = null;
      wBuf = null;
   }

   private static void wQuad(
      class_2960 var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      int var13
   ) {
      wQuadC(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var13, var13, var13);
   }

   private static void wQuadC(
      class_2960 var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      int var13,
      int var14,
      int var15,
      int var16
   ) {
      if (Col.a(var13) >= 2 || Col.a(var14) >= 2 || Col.a(var15) >= 2 || Col.a(var16) >= 2) {
         float var18 = (var3 - var1) * (var6 - var2) - (var5 - var1) * (var4 - var2);
         float var19 = worldDepth * (1.0F - Math.min(0.03F, wSeq++ * 3.0E-6F));
         Proj.unproject(var1, var2, var19, W0);
         Proj.unproject(var3, var4, var19, W1);
         Proj.unproject(var5, var6, var19, W2);
         Proj.unproject(var7, var8, var19, W3);
         class_1921 var20 = class_12249.method_76014(var0);
         wUsed.add(var20);
         class_4588 var21 = wBuf.method_73477(var20);
         class_4665 var22 = wPose.method_23760();
         byte var23 = 0;
         int var24 = 15728880;
         if (var18 < 0.0F) {
            vert(var21, var22, W0, var9, var10, var13, var23, var24);
            vert(var21, var22, W1, var11, var10, var14, var23, var24);
            vert(var21, var22, W2, var11, var12, var15, var23, var24);
            vert(var21, var22, W3, var9, var12, var16, var23, var24);
         } else {
            vert(var21, var22, W3, var9, var12, var16, var23, var24);
            vert(var21, var22, W2, var11, var12, var15, var23, var24);
            vert(var21, var22, W1, var11, var10, var14, var23, var24);
            vert(var21, var22, W0, var9, var10, var13, var23, var24);
         }
      }
   }

   private static void vert(class_4588 var0, class_4665 var1, float[] var2, float var3, float var4, int var5, int var6, int var7) {
      var0.method_56824(var1, var2[0], var2[1], var2[2])
         .method_39415(var5)
         .method_22913(var3, var4)
         .method_22922(var6)
         .method_60803(var7)
         .method_60831(var1, 0.0F, 1.0F, 0.0F);
   }

   private static void wStrip(
      class_2960 var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10
   ) {
      float var11 = var3 - var1;
      float var12 = var4 - var2;
      float var13 = (float)Math.sqrt(var11 * var11 + var12 * var12);
      if (!(var13 < 0.001F)) {
         float var14 = -var12 / var13 * var5 / 2.0F;
         float var15 = var11 / var13 * var5 / 2.0F;
         wQuad(
            var0, var1 - var14, var2 - var15, var3 - var14, var4 - var15, var3 + var14, var4 + var15, var1 + var14, var2 + var15, var6, var7, var8, var9, var10
         );
      }
   }

   public static void bandPath(class_332 var0, float[] var1, float[] var2, int var3, float var4, int var5) {
      if (var3 >= 2 && Col.a(var5) != 0) {
         if (!inWorld()) {
            for (int var17 = 1; var17 < var3; var17++) {
               band(var0, var1[var17 - 1], var2[var17 - 1], var1[var17], var2[var17], var4, var5);
            }
         } else {
            float var8 = var4 / 2.0F;
            if (bandNxBuf.length < var3) {
               bandNxBuf = new float[var3];
               bandNyBuf = new float[var3];
            }

            float[] var9 = bandNxBuf;
            float[] var10 = bandNyBuf;

            for (int var7 = 0; var7 < var3; var7++) {
               int var11 = Math.max(0, var7 - 1);
               int var12 = Math.min(var3 - 1, var7 + 1);
               float var13 = var1[var12] - var1[var11];
               float var6;
               float var14 = (float)Math.sqrt(var13 * var13 + (var6 = var2[var12] - var2[var11]) * var6);
               if (var14 < 1.0E-4F) {
                  var13 = 1.0F;
                  var6 = 0.0F;
                  var14 = 1.0F;
               }

               var9[var7] = -var6 / var14 * var8;
               var10[var7] = var13 / var14 * var8;
            }

            for (int var16 = 1; var16 < var3; var16++) {
               float var15 = (float)(var16 - 1) / (var3 - 1);
               float var18 = (float)var16 / (var3 - 1);
               wQuad(
                  BAND,
                  var1[var16 - 1] - var9[var16 - 1],
                  var2[var16 - 1] - var10[var16 - 1],
                  var1[var16] - var9[var16],
                  var2[var16] - var10[var16],
                  var1[var16] + var9[var16],
                  var2[var16] + var10[var16],
                  var1[var16 - 1] + var9[var16 - 1],
                  var2[var16 - 1] + var10[var16 - 1],
                  0.5F,
                  0.0F,
                  0.5F,
                  1.0F,
                  var5
               );
            }
         }
      }
   }

   private static void joinBand(float var0, float var1, float var2, float var3, float var4, int var5) {
      float var6 = var2 - var0;
      float var7 = var3 - var1;
      float var8 = (float)Math.sqrt(var6 * var6 + var7 * var7);
      if (!(var8 < 0.001F)) {
         float var9 = -var7 / var8;
         float var10 = var6 / var8;
         float var11 = var4 / 2.0F;
         float var12 = var9 * var11;
         float var13 = var10 * var11;

         for (Gfx.Seg var17 : SEGS) {
            float var18;
            if (var17.on
               && !(Math.abs(var17.x1 - var0) > 0.001F)
               && !(Math.abs(var17.y1 - var1) > 0.001F)
               && !((var18 = var11 / Math.max(1.0E-4F, var17.h)) < 0.7F)
               && !(var18 > 1.43F)) {
               float var19 = var17.nx + var9;
               float var20 = var17.ny + var10;
               float var21 = (float)Math.sqrt(var19 * var19 + var20 * var20);
               if (!(var21 < 0.3F)) {
                  float var31;
                  float var32;
                  float var22 = Math.min(2.0F, 1.0F / Math.max(0.5F, (var31 = var19 / var21) * var9 + (var32 = var20 / var21) * var10));
                  float var23 = (var17.h + var11) / 2.0F * var22;
                  int var24 = Col.lerp(var17.color, var5, 0.5F);
                  emitSeg(var17, var31 * var23, var32 * var23, var24);
                  store(var17, var0, var1, var2, var3, var11, var9, var10, var31 * var23, var32 * var23, var5);
                  var17.startColor = var24;
                  return;
               }
               break;
            }
         }

         Gfx.Seg var25 = null;

         for (Gfx.Seg var30 : SEGS) {
            if (!var30.on) {
               var25 = var30;
               break;
            }
         }

         if (var25 == null) {
            Gfx.Seg var27 = SEGS[segNext];
            segNext = (segNext + 1) % SEGS.length;
            emitSeg(var27, var27.nx * var27.h, var27.ny * var27.h, var27.color);
            var25 = var27;
         }

         store(var25, var0, var1, var2, var3, var11, var9, var10, var12, var13, var5);
         var25.startColor = var5;
      }
   }

   private static void store(
      Gfx.Seg var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10
   ) {
      var0.on = true;
      var0.x0 = var1;
      var0.y0 = var2;
      var0.x1 = var3;
      var0.y1 = var4;
      var0.h = var5;
      var0.nx = var6;
      var0.ny = var7;
      var0.sx = var8;
      var0.sy = var9;
      var0.color = var10;
   }

   private static void emitSeg(Gfx.Seg var0, float var1, float var2, int var3) {
      if (var0.on) {
         var0.on = false;
         wQuadC(
            BAND,
            var0.x0 - var0.sx,
            var0.y0 - var0.sy,
            var0.x1 - var1,
            var0.y1 - var2,
            var0.x1 + var1,
            var0.y1 + var2,
            var0.x0 + var0.sx,
            var0.y0 + var0.sy,
            0.0F,
            0.0F,
            1.0F,
            1.0F,
            var0.startColor,
            var3,
            var3,
            var0.startColor
         );
      }
   }

   private static void flushBands() {
      for (Gfx.Seg var3 : SEGS) {
         emitSeg(var3, var3.nx * var3.h, var3.ny * var3.h, var3.color);
      }
   }

   public static void bandPathC(class_332 var0, float[] var1, float[] var2, float[] var3, int[] var4, int var5) {
      if (var5 >= 2) {
         if (inWorld()) {
            flushWorld();
         }

         if (!inWorld()) {
            for (int var16 = 1; var16 < var5; var16++) {
               band(var0, var1[var16 - 1], var2[var16 - 1], var1[var16], var2[var16], (var3[var16 - 1] + var3[var16]) / 2.0F, var4[var16]);
            }
         } else {
            if (bandNxBuf.length < var5) {
               bandNxBuf = new float[var5];
               bandNyBuf = new float[var5];
            }

            float[] var7 = bandNxBuf;
            float[] var8 = bandNyBuf;

            for (int var6 = 0; var6 < var5; var6++) {
               int var10 = Math.max(0, var6 - 1);
               int var11 = Math.min(var5 - 1, var6 + 1);
               float var12 = var1[var11] - var1[var10];
               float var9;
               float var13 = (float)Math.sqrt(var12 * var12 + (var9 = var2[var11] - var2[var10]) * var9);
               if (var13 < 1.0E-4F) {
                  if (var6 > 0) {
                     var7[var6] = var7[var6 - 1];
                     var8[var6] = var8[var6 - 1];
                  }
               } else {
                  float var14 = var3[var6] / 2.0F;
                  var7[var6] = -var9 / var13 * var14;
                  var8[var6] = var12 / var13 * var14;
               }
            }

            for (int var15 = 1; var15 < var5; var15++) {
               if (Col.a(var4[var15 - 1]) >= 2 || Col.a(var4[var15]) >= 2) {
                  wQuadC(
                     BAND,
                     var1[var15 - 1] - var7[var15 - 1],
                     var2[var15 - 1] - var8[var15 - 1],
                     var1[var15] - var7[var15],
                     var2[var15] - var8[var15],
                     var1[var15] + var7[var15],
                     var2[var15] + var8[var15],
                     var1[var15 - 1] + var7[var15 - 1],
                     var2[var15 - 1] + var8[var15 - 1],
                     0.0F,
                     0.0F,
                     1.0F,
                     1.0F,
                     var4[var15 - 1],
                     var4[var15],
                     var4[var15],
                     var4[var15 - 1]
                  );
               }
            }
         }
      }
   }

   public static float scale() {
      long var0 = Anim.frameId();
      if (var0 > 0L && var0 == cachedScaleFrame) {
         return cachedScaleVal;
      }

      float var2 = class_310.method_1551().method_22683().method_4495();
      if (var0 > 0L) {
         cachedScaleFrame = var0;
         cachedScaleVal = var2;
      }

      return var2;
   }

   public static class_327 font() {
      if (cachedFontRenderer != null) {
         return cachedFontRenderer;
      }

      class_327 var0 = class_310.method_1551().field_1772;
      if (var0 != null) {
         cachedFontRenderer = var0;
      }

      return var0;
   }

   public static void rect(class_332 var0, float var1, float var2, float var3, float var4, int var5) {
      if (Col.a(var5) != 0 && !(var3 <= 0.0F) && !(var4 <= 0.0F)) {
         if (inWorld()) {
            wQuad(DOT, var1, var2, var1 + var3, var2, var1 + var3, var2 + var4, var1, var2 + var4, 0.48F, 0.48F, 0.52F, 0.52F, var5);
         } else {
            float var6 = scale();
            var0.method_51448().pushMatrix();
            var0.method_51448().scale(1.0F / var6, 1.0F / var6);
            int var7 = Math.round(var1 * var6);
            int var8 = Math.round(var2 * var6);
            int var9 = Math.round((var1 + var3) * var6);
            int var10 = Math.round((var2 + var4) * var6);
            if (var9 > var7 && var10 > var8) {
               var0.method_25294(var7, var8, var9, var10, var5);
            }

            var0.method_51448().popMatrix();
         }
      }
   }

   public static void gradientV(class_332 var0, float var1, float var2, float var3, float var4, int var5, int var6) {
      float var7 = scale();
      var0.method_51448().pushMatrix();
      var0.method_51448().scale(1.0F / var7, 1.0F / var7);
      var0.method_25296(Math.round(var1 * var7), Math.round(var2 * var7), Math.round((var1 + var3) * var7), Math.round((var2 + var4) * var7), var5, var6);
      var0.method_51448().popMatrix();
   }

   public static void gradientH(class_332 var0, float var1, float var2, float var3, float var4, int var5, int var6) {
      float var7 = scale();
      int var8 = Math.round(var1 * var7);
      int var9 = Math.round((var1 + var3) * var7);
      int var10 = Math.round(var2 * var7);
      int var11 = Math.round((var2 + var4) * var7);
      int var12 = var5 == var6 ? 1 : Math.max(1, Math.min(12, (var9 - var8) / 24));
      var0.method_51448().pushMatrix();
      var0.method_51448().scale(1.0F / var7, 1.0F / var7);

      for (int var13 = 0; var13 < var12; var13++) {
         int var14 = var8 + (var9 - var8) * var13 / var12;
         int var15 = var8 + (var9 - var8) * (var13 + 1) / var12;
         var0.method_25294(var14, var10, var15, var11, Col.lerp(var5, var6, (var13 + 0.5F) / var12));
      }

      var0.method_51448().popMatrix();
   }

   public static void band(class_332 var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      float var7 = var3 - var1;
      float var8 = var4 - var2;
      float var9 = (float)Math.sqrt(var7 * var7 + var8 * var8);
      if (!(var9 < 0.5F) && Col.a(var6) != 0) {
         if (inWorld()) {
            joinBand(var1, var2, var3, var4, var5, var6);
         } else {
            float var10 = scale();
            var0.method_51448().pushMatrix();
            var0.method_51448().translate(var1, var2);
            var0.method_51448().rotate((float)Math.atan2(var8, var7));
            var0.method_51448().scale(1.0F / var10, 1.0F / var10);
            int var11 = Math.round(var9 * var10) + 2;
            int var12 = Math.max(2, Math.round(var5 * var10));
            var0.method_25293(class_10799.field_56883, BAND, -1, -var12 / 2, 0.0F, 0.0F, var11, var12, 64, 64, 64, 64, var6);
            var0.method_51448().popMatrix();
         }
      }
   }

   public static void worldPicture(class_2960 var0, double[] var1, double[] var2, double[] var3, double[] var4, int var5) {
      worldPicture(var0, var1, var2, var3, var4, 0.0F, 0.0F, 1.0F, 1.0F, var5);
   }

   public static void worldQuad(class_2960 var0, double[][] var1, float[][] var2, int[] var3) {
      if (inWorld()) {
         if (Col.a(var3[0]) >= 2 || Col.a(var3[1]) >= 2 || Col.a(var3[2]) >= 2 || Col.a(var3[3]) >= 2) {
            class_1921 var4 = class_12249.method_76014(var0);
            wUsed.add(var4);
            class_4588 var5 = wBuf.method_73477(var4);
            class_4665 var6 = wPose.method_23760();
            byte var7 = 0;
            int var8 = 15728880;

            for (int var12 : WORLD_QUAD_ORDER) {
               toFloat3(var1[var12], TMP_F0);
               vert(var5, var6, TMP_F0, var2[var12][0], var2[var12][1], var3[var12], var7, var8);
            }
         }
      }
   }

   public static void worldPictureV(class_2960 var0, double[] var1, double[] var2, double[] var3, double[] var4, int var5, int var6) {
      if (inWorld() && (Col.a(var5) >= 2 || Col.a(var6) >= 2)) {
         class_1921 var7 = class_12249.method_76014(var0);
         wUsed.add(var7);
         class_4588 var8 = wBuf.method_73477(var7);
         class_4665 var9 = wPose.method_23760();
         byte var10 = 0;
         int var11 = 15728880;
         toFloat3(var1, TMP_F0);
         toFloat3(var2, TMP_F1);
         toFloat3(var3, TMP_F2);
         toFloat3(var4, TMP_F3);
         vert(var8, var9, TMP_F0, 0.0F, 0.0F, var5, var10, var11);
         vert(var8, var9, TMP_F1, 1.0F, 0.0F, var5, var10, var11);
         vert(var8, var9, TMP_F2, 1.0F, 1.0F, var6, var10, var11);
         vert(var8, var9, TMP_F3, 0.0F, 1.0F, var6, var10, var11);
         vert(var8, var9, TMP_F3, 0.0F, 1.0F, var6, var10, var11);
         vert(var8, var9, TMP_F2, 1.0F, 1.0F, var6, var10, var11);
         vert(var8, var9, TMP_F1, 1.0F, 0.0F, var5, var10, var11);
         vert(var8, var9, TMP_F0, 0.0F, 0.0F, var5, var10, var11);
      }
   }

   public static void worldPicture(
      class_2960 var0, double[] var1, double[] var2, double[] var3, double[] var4, float var5, float var6, float var7, float var8, int var9
   ) {
      if (inWorld() && Col.a(var9) >= 2) {
         class_1921 var10 = class_12249.method_76014(var0);
         wUsed.add(var10);
         class_4588 var11 = wBuf.method_73477(var10);
         class_4665 var12 = wPose.method_23760();
         byte var13 = 0;
         int var14 = 15728880;
         toFloat3(var1, TMP_F0);
         toFloat3(var2, TMP_F1);
         toFloat3(var3, TMP_F2);
         toFloat3(var4, TMP_F3);
         vert(var11, var12, TMP_F0, var5, var6, var9, var13, var14);
         vert(var11, var12, TMP_F1, var7, var6, var9, var13, var14);
         vert(var11, var12, TMP_F2, var7, var8, var9, var13, var14);
         vert(var11, var12, TMP_F3, var5, var8, var9, var13, var14);
         vert(var11, var12, TMP_F3, var5, var8, var9, var13, var14);
         vert(var11, var12, TMP_F2, var7, var8, var9, var13, var14);
         vert(var11, var12, TMP_F1, var7, var6, var9, var13, var14);
         vert(var11, var12, TMP_F0, var5, var6, var9, var13, var14);
      }
   }

   private static void toFloat3(double[] var0, float[] var1) {
      var1[0] = (float)var0[0];
      var1[1] = (float)var0[1];
      var1[2] = (float)var0[2];
   }

   public static void image(class_332 var0, class_2960 var1, int var2, int var3, float var4, float var5, float var6, float var7, int var8) {
      if (Col.a(var8) != 0 && !(var6 <= 0.0F) && !(var7 <= 0.0F)) {
         if (inWorld()) {
            wQuad(var1, var4, var5, var4 + var6, var5, var4 + var6, var5 + var7, var4, var5 + var7, 0.0F, 0.0F, 1.0F, 1.0F, var8);
         } else {
            float var9 = scale();
            int var10 = Math.round(var4 * var9);
            int var11 = Math.round(var5 * var9);
            int var12 = Math.max(1, Math.round(var6 * var9));
            int var13 = Math.max(1, Math.round(var7 * var9));
            var0.method_51448().pushMatrix();
            var0.method_51448().scale(1.0F / var9, 1.0F / var9);
            var0.method_25293(class_10799.field_56883, var1, var10, var11, 0.0F, 0.0F, var12, var13, var2, var3, var2, var3, var8);
            var0.method_51448().popMatrix();
         }
      }
   }

   private static void single(class_332 var0, class_2960 var1, float var2, float var3, float var4, int var5) {
      if (inWorld()) {
         wQuad(var1, var2 - var4, var3 - var4, var2 + var4, var3 - var4, var2 + var4, var3 + var4, var2 - var4, var3 + var4, 0.0F, 0.0F, 1.0F, 1.0F, var5);
      } else {
         float var6 = scale();
         int var7 = Math.max(1, Math.round(var4 * 2.0F * var6));
         int var8 = Math.round(var2 * var6) - var7 / 2;
         int var9 = Math.round(var3 * var6) - var7 / 2;
         var0.method_51448().pushMatrix();
         var0.method_51448().scale(1.0F / var6, 1.0F / var6);
         var0.method_25293(class_10799.field_56883, var1, var8, var9, 0.0F, 0.0F, var7, var7, 128, 128, 128, 128, var5);
         var0.method_51448().popMatrix();
      }
   }

   private static void nine(
      class_332 var0, class_2960 var1, int var2, int var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10
   ) {
      float var11 = scale();
      int var12 = Math.round(var4 * var11);
      int var13 = Math.round(var5 * var11);
      int var14 = Math.round((var4 + var6) * var11);
      int var15 = Math.round((var5 + var7) * var11);
      int var16 = var14 - var12;
      int var17 = var15 - var13;
      if (var16 > 0 && var17 > 0) {
         int var18 = Math.max(1, Math.min(Math.round(var8 * var11), Math.min(var16, var17) / 2));
         int var19 = var2 - 2 * var3;
         var0.method_51448().pushMatrix();
         var0.method_51448().scale(1.0F / var11, 1.0F / var11);
         int var20 = var16 - 2 * var18;
         int var21 = var17 - 2 * var18;
         var0.method_25293(class_10799.field_56883, var1, var12, var13, 0.0F, 0.0F, var18, var18, var3, var3, var2, var2, var9);
         if (var20 > 0) {
            var0.method_25293(class_10799.field_56883, var1, var12 + var18, var13, var3, 0.0F, var20, var18, var19, var3, var2, var2, var9);
         }

         var0.method_25293(class_10799.field_56883, var1, var14 - var18, var13, var3 + var19, 0.0F, var18, var18, var3, var3, var2, var2, var9);
         if (var21 > 0) {
            if (var9 != var10 && var1 == ROUND && var21 > Math.max(6, Math.round(8.0F * var11))) {
               var0.method_25296(var12, var13 + var18, var14, var15 - var18, var9, var10);
            } else {
               int var22 = var9 == var10 ? var9 : Col.lerp(var9, var10, 0.5F);
               var0.method_25293(class_10799.field_56883, var1, var12, var13 + var18, 0.0F, var3, var18, var21, var3, var19, var2, var2, var22);
               if (var20 > 0) {
                  var0.method_25293(class_10799.field_56883, var1, var12 + var18, var13 + var18, var3, var3, var20, var21, var19, var19, var2, var2, var22);
               }

               var0.method_25293(class_10799.field_56883, var1, var14 - var18, var13 + var18, var3 + var19, var3, var18, var21, var3, var19, var2, var2, var22);
            }
         }

         var0.method_25293(class_10799.field_56883, var1, var12, var15 - var18, 0.0F, var3 + var19, var18, var18, var3, var3, var2, var2, var10);
         if (var20 > 0) {
            var0.method_25293(class_10799.field_56883, var1, var12 + var18, var15 - var18, var3, var3 + var19, var20, var18, var19, var3, var2, var2, var10);
         }

         var0.method_25293(class_10799.field_56883, var1, var14 - var18, var15 - var18, var3 + var19, var3 + var19, var18, var18, var3, var3, var2, var2, var10);
         var0.method_51448().popMatrix();
      }
   }

   public static void round(class_332 var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      if (Col.a(var6) != 0 && !(var3 <= 0.0F) && !(var4 <= 0.0F)) {
         if (var5 < 0.4F) {
            rect(var0, var1, var2, var3, var4, var6);
         } else {
            nine(var0, ROUND, 136, 64, var1, var2, var3, var4, var5, var6, var6);
         }
      }
   }

   public static void roundGradient(class_332 var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      if (!(var3 <= 0.0F) && !(var4 <= 0.0F)) {
         if (isUltraPerf()) {
            round(var0, var1, var2, var3, var4, var5, var6);
         } else if (var5 < 0.4F) {
            gradientV(var0, var1, var2, var3, var4, var6, var7);
         } else {
            nine(var0, ROUND, 136, 64, var1, var2, var3, var4, var5, var6, var7);
         }
      }
   }

   public static void roundOutline(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      if (Col.a(var7) != 0 && !(var3 <= 0.0F) && !(var4 <= 0.0F)) {
         if (!inWorld()) {
            float var23 = Math.max(var5, var6 * 3.0F);
            float var24 = Math.max(var23, var6 * 16.0F);
            var24 = Math.min(var24, Math.min(var3, var4) / 2.0F);
            nine(var0, RING, 136, 64, var1, var2, var3, var4, var24, var7, var7);
         } else {
            float var8 = var1 + var3 / 2.0F;
            float var9 = var2 + var4 / 2.0F;
            float var10 = var3 / 2.0F;
            float var11 = var4 / 2.0F;
            byte var12 = 64;
            float var13 = Math.max(1.2F, var6 * 2.4F) / 2.0F;
            float var14 = var10 - var13;
            float var15 = var11 - var13;
            float var16 = var10 + var13;
            float var17 = var11 + var13;

            for (int var18 = 0; var18 < var12; var18++) {
               float var19 = COS64[var18];
               float var20 = SIN64[var18];
               float var21 = COS64[var18 + 1];
               float var22 = SIN64[var18 + 1];
               wQuad(
                  BAND,
                  var8 + var19 * var14,
                  var9 + var20 * var15,
                  var8 + var21 * var14,
                  var9 + var22 * var15,
                  var8 + var21 * var16,
                  var9 + var22 * var17,
                  var8 + var19 * var16,
                  var9 + var20 * var17,
                  0.0F,
                  0.0F,
                  1.0F,
                  1.0F,
                  var7
               );
            }
         }
      }
   }

   public static void roundOutlineSpecular(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8, int var9, int var10
   ) {
      if (!(var3 <= 0.0F) && !(var4 <= 0.0F) && !inWorld()) {
         if (isUltraPerf()) {
            roundOutline(var0, var1, var2, var3, var4, var5, var6, var7);
         } else {
            float var16 = scale();
            int var17 = Math.round(var1 * var16);
            int var18 = Math.round(var2 * var16);
            int var19 = Math.round((var1 + var3) * var16);
            int var20 = Math.round((var2 + var4) * var16);
            int var21 = var19 - var17;
            int var22 = var20 - var18;
            if (var21 > 0 && var22 > 0) {
               float var23 = Math.max(var5, var6 * 11.0F);
               int var24 = Math.max(1, Math.min(Math.round(var23 * var16), Math.min(var21, var22) / 2));
               int var25 = var21 - 2 * var24;
               int var26 = var22 - 2 * var24;
               short var27 = 136;
               byte var28 = 64;
               int var29 = var27 - 2 * var28;
               var0.method_51448().pushMatrix();
               var0.method_51448().scale(1.0F / var16, 1.0F / var16);
               if (Col.a(var7) > 1) {
                  var0.method_25293(class_10799.field_56883, RING, var17, var18, 0.0F, 0.0F, var24, var24, var28, var28, var27, var27, var7);
               }

               if (Col.a(var8) > 1) {
                  var0.method_25293(class_10799.field_56883, RING, var19 - var24, var18, var28 + var29, 0.0F, var24, var24, var28, var28, var27, var27, var8);
               }

               if (Col.a(var9) > 1) {
                  var0.method_25293(class_10799.field_56883, RING, var17, var20 - var24, 0.0F, var28 + var29, var24, var24, var28, var28, var27, var27, var9);
               }

               if (Col.a(var10) > 1) {
                  var0.method_25293(
                     class_10799.field_56883, RING, var19 - var24, var20 - var24, var28 + var29, var28 + var29, var24, var24, var28, var28, var27, var27, var10
                  );
               }

               if (var25 > 0 && (Col.a(var7) > 1 || Col.a(var8) > 1)) {
                  int var15 = var7 != var8 && var25 >= 48 ? Math.max(2, Math.min(4, var25 / 72)) : 1;

                  for (int var14 = 0; var14 < var15; var14++) {
                     int var13 = var17 + var24 + var25 * var14 / var15;
                     int var12 = var17 + var24 + var25 * (var14 + 1) / var15;
                     int var11 = var15 == 1 ? Col.lerp(var7, var8, 0.5F) : Col.lerp(var7, var8, (var14 + 0.5F) / var15);
                     if (var12 > var13 && Col.a(var11) > 1) {
                        var0.method_25293(class_10799.field_56883, RING, var13, var18, var28, 0.0F, var12 - var13, var24, var29, var28, var27, var27, var11);
                     }
                  }
               }

               if (var25 > 0 && (Col.a(var9) > 1 || Col.a(var10) > 1)) {
                  int var43 = var9 != var10 && var25 >= 48 ? Math.max(2, Math.min(4, var25 / 80)) : 1;

                  for (int var40 = 0; var40 < var43; var40++) {
                     int var37 = var17 + var24 + var25 * var40 / var43;
                     int var34 = var17 + var24 + var25 * (var40 + 1) / var43;
                     int var31 = var43 == 1 ? Col.lerp(var9, var10, 0.5F) : Col.lerp(var9, var10, (var40 + 0.5F) / var43);
                     if (var34 > var37 && Col.a(var31) > 1) {
                        var0.method_25293(
                           class_10799.field_56883, RING, var37, var20 - var24, var28, var28 + var29, var34 - var37, var24, var29, var28, var27, var27, var31
                        );
                     }
                  }
               }

               if (var26 > 0 && (Col.a(var7) > 1 || Col.a(var9) > 1)) {
                  int var44 = var7 != var9 && var26 >= 48 ? Math.max(2, Math.min(4, var26 / 72)) : 1;

                  for (int var41 = 0; var41 < var44; var41++) {
                     int var38 = var18 + var24 + var26 * var41 / var44;
                     int var35 = var18 + var24 + var26 * (var41 + 1) / var44;
                     int var32 = var44 == 1 ? Col.lerp(var7, var9, 0.5F) : Col.lerp(var7, var9, (var41 + 0.5F) / var44);
                     if (var35 > var38 && Col.a(var32) > 1) {
                        var0.method_25293(class_10799.field_56883, RING, var17, var38, 0.0F, var28, var24, var35 - var38, var28, var29, var27, var27, var32);
                     }
                  }
               }

               if (var26 > 0 && (Col.a(var8) > 1 || Col.a(var10) > 1)) {
                  int var45 = var8 != var10 && var26 >= 48 ? Math.max(2, Math.min(4, var26 / 80)) : 1;

                  for (int var42 = 0; var42 < var45; var42++) {
                     int var39 = var18 + var24 + var26 * var42 / var45;
                     int var36 = var18 + var24 + var26 * (var42 + 1) / var45;
                     int var33 = var45 == 1 ? Col.lerp(var8, var10, 0.5F) : Col.lerp(var8, var10, (var42 + 0.5F) / var45);
                     if (var36 > var39 && Col.a(var33) > 1) {
                        var0.method_25293(
                           class_10799.field_56883, RING, var19 - var24, var39, var28 + var29, var28, var24, var36 - var39, var28, var29, var27, var27, var33
                        );
                     }
                  }
               }

               var0.method_51448().popMatrix();
            }
         }
      }
   }

   public static void circle(class_332 var0, float var1, float var2, float var3, int var4) {
      if (!(var3 <= 0.0F) && Col.a(var4) != 0) {
         single(var0, DOT, var1, var2, var3, var4);
      }
   }

   public static void shadow(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      if (Col.a(var7) != 0 && !isUltraPerf()) {
         float var8 = var6 * 1.6F;
         nine(var0, SOFT, 128, 48, var1 - var8, var2 - var8 + var6 * 0.4F, var3 + 2.0F * var8, var4 + 2.0F * var8, Math.max(var5, var6) + var8, var7, var7);
      }
   }

   public static void blob(class_332 var0, float var1, float var2, float var3, int var4) {
      if (Col.a(var4) != 0 && !(var3 <= 0.5F) && !isUltraPerf()) {
         single(var0, GLOW, var1, var2, var3, var4);
      }
   }

   public static void glow(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      if (Col.a(var7) != 0 && !isUltraPerf()) {
         float var8 = var6 * 1.6F;
         nine(var0, SOFT, 128, 48, var1 - var8, var2 - var8, var3 + 2.0F * var8, var4 + 2.0F * var8, Math.max(var5, var6) + var8, var7, var7);
      }
   }

   public static void line(class_332 var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      float var7 = var3 - var1;
      float var8 = var4 - var2;
      float var9 = (float)Math.sqrt(var7 * var7 + var8 * var8);
      if (!(var9 < 0.01F) && Col.a(var6) != 0) {
         if (inWorld()) {
            wStrip(DOT, var1, var2, var3, var4, Math.max(0.5F, var5), 0.48F, 0.48F, 0.52F, 0.52F, var6);
         } else {
            float var10 = scale();
            var0.method_51448().pushMatrix();

            try {
               var0.method_51448().translate(var1, var2);
               var0.method_51448().rotate((float)Math.atan2(var8, var7));
               var0.method_51448().scale(1.0F / var10, 1.0F / var10);
               int var11 = Math.round(var9 * var10);
               int var12 = Math.max(1, Math.round(var5 * var10));
               var0.method_25294(0, -var12 / 2, var11, -var12 / 2 + var12, var6);
            } finally {
               var0.method_51448().popMatrix();
            }
         }
      }
   }

   public static void streak(class_332 var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      byte var7 = 6;

      for (int var8 = 0; var8 < var7; var8++) {
         float var9 = (float)var8 / var7;
         float var10 = (float)(var8 + 1) / var7;
         line(
            var0,
            var1 + (var3 - var1) * var9,
            var2 + (var4 - var2) * var9,
            var1 + (var3 - var1) * var10,
            var2 + (var4 - var2) * var10,
            var5,
            Col.alpha(var6, (float)(var8 + 1) / var7)
         );
      }
   }

   public static float textWidth(String var0, String var1, float var2) {
      return Fonts.unitWidth(var0, var1, font()) * var2;
   }

   private static float textRaw(class_332 var0, String var1, String var2, float var3, float var4, float var5, int var6) {
      if (!var1.isEmpty() && Col.a(var6) >= 4) {
         class_327 var7 = font();
         class_5250 var8 = Fonts.text(var1, var2);
         float var9 = var5 / Fonts.height(var2);
         var0.method_51448().pushMatrix();

         try {
            var0.method_51448().translate(var3, var4 + var5 * Fonts.yShift(var2, Fonts.capsOnly(var1)));
            var0.method_51448().scale(var9, var9);
            var0.method_51439(var7, var8, 0, 0, var6, false);
         } finally {
            var0.method_51448().popMatrix();
         }

         return Fonts.unitWidth(var1, var2, var7) * var5;
      } else {
         return 0.0F;
      }
   }

   public static float text(class_332 var0, String var1, String var2, float var3, float var4, float var5, int var6) {
      if (!var1.isEmpty() && Col.a(var6) >= 4) {
         if (var5 >= 6.8F && !inWorld() && !isUltraPerf() && ThemeRenderer.isGlassTheme() && (var6 >> 16 & 0xFF) + (var6 >> 8 & 0xFF) + (var6 & 0xFF) > 270) {
            float var8 = Math.max(0.45F, var5 * 0.055F);
            int var9 = Col.alpha(1577058304, Col.a(var6) / 255.0F);
            if (Col.a(var9) >= 4) {
               textRaw(var0, var1, var2, var3 + var8 * 0.65F, var4 + var8, var5, var9);
            }
         }

         return textRaw(var0, var1, var2, var3, var4, var5, var6);
      } else {
         return 0.0F;
      }
   }

   public static float textCentered(class_332 var0, String var1, String var2, float var3, float var4, float var5, int var6) {
      float var7 = textWidth(var1, var2, var5);
      text(var0, var1, var2, var3 - var7 / 2.0F, var4, var5, var6);
      return var7;
   }

   public static String ellipsize(String var0, String var1, float var2, float var3) {
      if (var0 != null && !var0.isEmpty()) {
         if (textWidth(var0, var1, var2) <= var3) {
            return var0;
         }

         int var4 = Math.round(var2 * 10.0F);
         int var5 = Math.round(var3 * 2.0F);
         String var6 = var1 == null ? "" : var1;
         synchronized (ELLIPSE_CACHE) {
            for (int var8 = 0; var8 < 16; var8++) {
               if (ELLIPSE_FAST_FS[var8] == var4
                  && ELLIPSE_FAST_MW[var8] == var5
                  && var0.equals(ELLIPSE_FAST_STR[var8])
                  && var6.equals(ELLIPSE_FAST_FONT[var8])) {
                  return ELLIPSE_FAST_RES[var8];
               }
            }
         }

         String var18 = var0 + "\u0000" + var1 + "\u0000" + var4 + "\u0000" + var5;
         synchronized (ELLIPSE_CACHE) {
            String var9 = ELLIPSE_CACHE.get(var18);
            if (var9 != null) {
               int var22 = ellipseFastCursor;
               ellipseFastCursor = var22 + 1 & 15;
               ELLIPSE_FAST_STR[var22] = var0;
               ELLIPSE_FAST_FONT[var22] = var6;
               ELLIPSE_FAST_FS[var22] = var4;
               ELLIPSE_FAST_MW[var22] = var5;
               ELLIPSE_FAST_RES[var22] = var9;
               return var9;
            }
         }

         String var20 = "…";
         int var21 = 0;
         int var10 = var0.length();

         while (var21 < var10) {
            int var11 = (var21 + var10 + 1) / 2;
            if (textWidth(var0.substring(0, var11) + var20, var1, var2) <= var3) {
               var21 = var11;
            } else {
               var10 = var11 - 1;
            }
         }

         String var23 = var0.substring(0, var21).trim() + var20;
         synchronized (ELLIPSE_CACHE) {
            ELLIPSE_CACHE.put(var18, var23);
            int var13 = ellipseFastCursor;
            ellipseFastCursor = var13 + 1 & 15;
            ELLIPSE_FAST_STR[var13] = var0;
            ELLIPSE_FAST_FONT[var13] = var6;
            ELLIPSE_FAST_FS[var13] = var4;
            ELLIPSE_FAST_MW[var13] = var5;
            ELLIPSE_FAST_RES[var13] = var23;
            return var23;
         }
      } else {
         return "";
      }
   }

   private static void textShadow(class_332 var0, String var1, String var2, float var3, float var4, float var5, float var6, int var7, float var8) {
      int var9 = ConfigManager.get().textShadow;
      int var10 = ConfigManager.get().shadowColor;
      if (var10 != 0) {
         var7 = var10 | 0xFF000000;
      }

      int var11 = var10 != 0 ? var10 | 0xFF000000 : -16120302;
      if (var9 == 1) {
         textRaw(var0, var1, var2, var3 + var6 * 0.6F, var4 + var6 * 1.0F, var5, Col.alpha(var7, var8));
      } else if (var9 == 2) {
         textRaw(var0, var1, var2, var3 + var6 * 1.3F, var4 + var6 * 2.0F, var5, Col.alpha(var11, var8));
         textRaw(var0, var1, var2, var3 + var6 * 0.7F, var4 + var6 * 1.1F, var5, Col.alpha(var11, var8));
      }
   }

   public static void neon(
      class_332 var0, String var1, String var2, float var3, float var4, float var5, int var6, int var7, int var8, float var9, boolean var10, float var11
   ) {
      if (!(var9 <= 0.01F)) {
         float var12 = textWidth(var1, var2, var5);
         float var13 = var3 - var12 / 2.0F;
         float var14 = Math.max(0.6F, var5 * 0.055F);
         boolean var15 = ConfigManager.get().textStyle == NebulaConfig.TextStyle.CLEAN;
         textShadow(var0, var1, var2, var13, var4, var5, var14, var15 ? -15396054 : Col.darken(var7, 0.75F), var9);
         if (var15) {
            textRaw(var0, var1, var2, var13, var4, var5, Col.alpha(Col.lerp(var6, -1, 0.2F), var9));
         } else {
            float var16 = ConfigManager.get().twoColorStrength;
            if (var10 && var16 > 0.01F) {
               int var17 = ConfigManager.get().twoColorColor;
               int var18 = var17 != 0 ? var17 | 0xFF000000 : var7;
               int var19 = var17 != 0 ? var17 | 0xFF000000 : var8;
               float var20 = var14 * (0.35F + 0.65F * var16);
               float var21 = var9 * Math.min(1.0F, 0.3F + 0.7F * var16);
               textRaw(var0, var1, var2, var13 - var20, var4 + var20 * 0.5F, var5, Col.alpha(var18, var21));
               textRaw(var0, var1, var2, var13 + var20, var4 - var20 * 0.5F, var5, Col.alpha(var19, var21));
            }

            textRaw(var0, var1, var2, var13, var4, var5, Col.alpha(var6, var9));
         }
      }
   }

   static {
      for (int var0 = 0; var0 < 65; var0++) {
         double var1 = var0 * Math.PI * 2.0 / 64.0;
         COS64[var0] = (float)Math.cos(var1);
         SIN64[var0] = (float)Math.sin(var1);
      }

      for (int var3 = 0; var3 < TIME_CACHE.length; var3++) {
         int var4 = var3 / 60;
         int var2 = var3 % 60;
         TIME_CACHE[var3] = var4 + (var2 < 10 ? ":0" : ":") + var2;
      }

      worldDepth = 64.0F;
      W0 = new float[3];
      W1 = new float[3];
      W2 = new float[3];
      W3 = new float[3];
      wUsed = new HashSet<>();
      SEGS = new Gfx.Seg[]{new Gfx.Seg(), new Gfx.Seg(), new Gfx.Seg(), new Gfx.Seg(), new Gfx.Seg(), new Gfx.Seg()};
      ROUND = Nebula.id("textures/gui/shape/round.png");
      RING = Nebula.id("textures/gui/shape/ring.png");
      SOFT = Nebula.id("textures/gui/shape/soft.png");
      DOT = Nebula.id("textures/gui/shape/dot.png");
      GLOW = Nebula.id("textures/gui/shape/glow.png");
      BAND = Nebula.id("textures/gui/shape/band.png");
   }

   private static final class Seg {
      boolean on;
      float x0;
      float y0;
      float x1;
      float y1;
      float h;
      float nx;
      float ny;
      float sx;
      float sy;
      int color;
      int startColor;
   }
}
