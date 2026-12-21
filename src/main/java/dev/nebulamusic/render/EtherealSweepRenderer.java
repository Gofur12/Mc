package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.lyrics.EtherealLyricSync;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;

public final class EtherealSweepRenderer {
   private static final int LIGHT = 15728880;
   private static final float[] EMPTY_PROGRESS = new float[0];
   private static final class_5250 DOT_GLYPH = Fonts.text("•", "minecraft");
   private static final Map<String, List<String>> TOKEN_CACHE = Collections.synchronizedMap(new LinkedHashMap<String, List<String>>(64, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, List<String>> var1) {
         return this.size() > 128;
      }
   });
   private static final Map<String, List<EtherealSweepRenderer.AlignedRow>> WRAP_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, List<EtherealSweepRenderer.AlignedRow>>(64, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, List<EtherealSweepRenderer.AlignedRow>> var1) {
            return this.size() > 128;
         }
      }
   );
   private static final Map<String, EtherealSweepRenderer.WordSpanCache> WORD_SPAN_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, EtherealSweepRenderer.WordSpanCache>(64, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, EtherealSweepRenderer.WordSpanCache> var1) {
            return this.size() > 128;
         }
      }
   );
   private static final Matrix4f DOT_MAT = new Matrix4f();
   private static float[] scratchTokProg = new float[32];
   private static UiTheme lastWorldPalUi;
   private static int lastWorldPalMain;
   private static int lastWorldPalA;
   private static int lastWorldPalAcc;
   private static int lastWorldPalSec;
   private static EtherealSweepRenderer.SweepPalette lastWorldPal;
   private static UiTheme lastPalUi;
   private static boolean lastPalLight;
   private static int lastPalAcc;
   private static int lastPalSec;
   private static int lastPalThemeA;
   private static EtherealSweepRenderer.SweepPalette lastPal;
   private static EtherealLyricSync.WordTimeline lastTokTl;
   private static int lastTokOffset = Integer.MIN_VALUE;
   private static String lastTokRowText;
   private static List<String> lastTokList;

   private EtherealSweepRenderer() {
   }

   public static EtherealSweepRenderer.SweepPalette resolvePalette() {
      return resolvePalette(false);
   }

   public static EtherealSweepRenderer.SweepPalette resolveWorldPalette(Themes.Theme var0) {
      UiTheme var1 = ThemeRenderer.getTheme();
      int var2 = var0 != null ? var0.main() : -13058568;
      int var3 = var0 != null ? var0.a() : var2;
      int var4 = var1 == UiTheme.RE_GLASS ? ThemeRenderer.getAccent() : 0;
      int var5 = var1 == UiTheme.RE_GLASS ? ThemeRenderer.getAccentSecondary() : 0;
      if (lastWorldPal != null
         && lastWorldPalUi == var1
         && lastWorldPalMain == var2
         && lastWorldPalA == var3
         && lastWorldPalAcc == var4
         && lastWorldPalSec == var5) {
         return lastWorldPal;
      }

      EtherealSweepRenderer.SweepPalette var6;
      if (var1 == UiTheme.FOX_GLASS) {
         var6 = new EtherealSweepRenderer.SweepPalette(-30147, -137590, Col.alpha(-460036, 0.44F), 16739098, -38118, Col.alpha(-3418655, 0.36F));
      } else if (var1 == UiTheme.RE_GLASS) {
         var6 = new EtherealSweepRenderer.SweepPalette(
            Col.lerp(var4, -1, 0.24F), Col.lerp(var5, -1, 0.35F), Col.alpha(-1906448, 0.44F), var4 & 16777215, var4, Col.alpha(-3418655, 0.36F)
         );
      } else if (var1 == UiTheme.OBSIDIAN_GOLD) {
         var6 = new EtherealSweepRenderer.SweepPalette(-278748, -68665, Col.alpha(-2699326, 0.42F), 16096779, -680437, Col.alpha(-5726319, 0.36F));
      } else if (var1 == UiTheme.TERMINAL) {
         var6 = new EtherealSweepRenderer.SweepPalette(-14483576, -14494738, Col.alpha(-15293622, 0.46F), 2293640, -14483576, Col.alpha(-15309516, 0.42F));
      } else {
         var6 = new EtherealSweepRenderer.SweepPalette(
            Col.lerp(var2, -1, 0.35F), -1, Col.alpha(-3089688, 0.44F), var3 & 16777215, var2, Col.alpha(-3089688, 0.36F)
         );
      }

      lastWorldPalUi = var1;
      lastWorldPalMain = var2;
      lastWorldPalA = var3;
      lastWorldPalAcc = var4;
      lastWorldPalSec = var5;
      lastWorldPal = var6;
      return var6;
   }

   public static EtherealSweepRenderer.SweepPalette resolvePalette(boolean var0) {
      UiTheme var1 = ThemeRenderer.getTheme();
      boolean var2 = !var0 && ThemeRenderer.isGlassTheme() && ThemeRenderer.isReGlassLight();
      boolean var3 = var1 != UiTheme.FOX_GLASS && var1 != UiTheme.RE_GLASS && var1 != UiTheme.OBSIDIAN_GOLD && var1 != UiTheme.TERMINAL;
      int var4 = var1 != UiTheme.RE_GLASS && !var3 ? 0 : ThemeRenderer.getAccent();
      int var5 = var1 == UiTheme.RE_GLASS ? ThemeRenderer.getAccentSecondary() : 0;
      Themes.Theme var6 = var3 ? Themes.current() : null;
      int var7 = var3 && var6 != null ? var6.a() : var4;
      if (lastPal != null && lastPalUi == var1 && lastPalLight == var2 && lastPalAcc == var4 && lastPalSec == var5 && lastPalThemeA == var7) {
         return lastPal;
      }

      EtherealSweepRenderer.SweepPalette var8;
      if (var1 == UiTheme.FOX_GLASS) {
         int var9 = var2 ? -1419252 : -30147;
         int var10 = var2 ? -429290 : -278748;
         int var11 = var2 ? Col.alpha(-12102295, 0.48F) : Col.alpha(-1906448, 0.38F);
         int var12 = var2 ? Col.alpha(-10193781, 0.38F) : Col.alpha(-7035976, 0.34F);
         var8 = new EtherealSweepRenderer.SweepPalette(var9, var10, var11, 16739098, -38118, var12);
      } else if (var1 == UiTheme.RE_GLASS) {
         int var13 = var2 ? Col.darken(var4, 0.08F) : Col.lerp(var4, -1, 0.25F);
         int var14 = var2 ? var4 : Col.lerp(var5, -1, 0.38F);
         int var15 = var2 ? Col.alpha(-12102295, 0.46F) : Col.alpha(-1906448, 0.38F);
         int var16 = var2 ? Col.alpha(-10193781, 0.36F) : Col.alpha(-7035976, 0.34F);
         var8 = new EtherealSweepRenderer.SweepPalette(var13, var14, var15, var4 & 16777215, var4, var16);
      } else if (var1 == UiTheme.OBSIDIAN_GOLD) {
         var8 = new EtherealSweepRenderer.SweepPalette(-278748, -68665, Col.alpha(-3884891, 0.4F), 16096779, -680437, Col.alpha(-7043213, 0.36F));
      } else if (var1 == UiTheme.TERMINAL) {
         var8 = new EtherealSweepRenderer.SweepPalette(-14483576, -14494738, Col.alpha(-15293622, 0.45F), 2293640, -14483576, Col.alpha(-15309516, 0.4F));
      } else {
         var8 = new EtherealSweepRenderer.SweepPalette(
            Col.lerp(var4, -1, 0.28F), -1, Col.alpha(-3089688, 0.42F), var7 & 16777215, var4, Col.alpha(-7035976, 0.36F)
         );
      }

      lastPalUi = var1;
      lastPalLight = var2;
      lastPalAcc = var4;
      lastPalSec = var5;
      lastPalThemeA = var7;
      lastPal = var8;
      return var8;
   }

   public static List<String> cachedTokens(String var0, EtherealLyricSync.WordTimeline var1, int var2) {
      if (var0 == null || var0.isEmpty()) {
         return List.of();
      } else if (lastTokList != null && lastTokTl == var1 && lastTokOffset == var2 && var0.equals(lastTokRowText)) {
         return lastTokList;
      } else {
         int var3 = var1 != null ? System.identityHashCode(var1) : 0;
         String var4 = var3 + "\u0000" + var2 + "\u0000" + var0;
         List var5 = TOKEN_CACHE.get(var4);
         if (var5 != null) {
            lastTokTl = var1;
            lastTokOffset = var2;
            lastTokRowText = var0;
            lastTokList = var5;
            return var5;
         } else {
            List var6 = Collections.unmodifiableList(EtherealLyricSync.splitSyncTokens(var0, var1, var2));
            TOKEN_CACHE.put(var4, var6);
            lastTokTl = var1;
            lastTokOffset = var2;
            lastTokRowText = var0;
            lastTokList = var6;
            return var6;
         }
      }
   }

   public static List<EtherealSweepRenderer.AlignedRow> wrapAlignedRows(String var0, String var1, float var2, float var3) {
      if (var0 != null && !var0.isEmpty()) {
         boolean var4 = ConfigManager.get() != null && ConfigManager.get().allCaps;
         String var5 = var0 + "\u0000" + var1 + "\u0000" + Math.round(var2 * 10.0F) + "\u0000" + Math.round(var3 * 2.0F) + "\u0000" + var4;
         List var6 = WRAP_CACHE.get(var5);
         if (var6 != null) {
            return var6;
         }

         ArrayList var7 = new ArrayList(2);
         int var8 = var0.length();
         int var9 = 0;

         while (var9 < var8 && Character.isWhitespace(var0.charAt(var9))) {
            var9++;
         }

         while (var9 < var8) {
            if (Gfx.textWidth(Lyrics.show(var0.substring(var9)), var1, var2) <= var3) {
               String var14 = var0.substring(var9).stripTrailing();
               if (!var14.isEmpty()) {
                  var7.add(new EtherealSweepRenderer.AlignedRow(var14, var9));
               }
               break;
            }

            int var10 = var9 + 1;
            int var11 = -1;

            while (var10 <= var8) {
               String var12 = var0.substring(var9, var10);
               if (Gfx.textWidth(Lyrics.show(var12), var1, var2) > var3) {
                  break;
               }

               if (var10 < var8 && Character.isWhitespace(var0.charAt(var10))) {
                  var11 = var10;
               }

               var10++;
            }

            int var16;
            if (var11 > var9) {
               var16 = var11;
            } else {
               var16 = Math.max(var9 + 1, var10 - 1);
            }

            String var13 = var0.substring(var9, var16).stripTrailing();
            if (!var13.isEmpty()) {
               var7.add(new EtherealSweepRenderer.AlignedRow(var13, var9));
            }

            var9 = var16;

            while (var9 < var8 && Character.isWhitespace(var0.charAt(var9))) {
               var9++;
            }
         }

         if (var7.isEmpty()) {
            var7.add(new EtherealSweepRenderer.AlignedRow(var0, 0));
         }

         List var15 = Collections.unmodifiableList(var7);
         WRAP_CACHE.put(var5, var15);
         return var15;
      } else {
         return List.of();
      }
   }

   public static void drawSweptRowCentered2D(
      class_332 var0,
      String var1,
      EtherealLyricSync.WordTimeline var2,
      int var3,
      int var4,
      long var5,
      String var7,
      float var8,
      float var9,
      float var10,
      EtherealSweepRenderer.SweepPalette var11,
      float var12,
      boolean var13,
      boolean var14
   ) {
      if (var1 != null && !var1.isEmpty() && !(var12 <= 0.01F)) {
         float var15 = Gfx.textWidth(Lyrics.show(var1), var7, var10);
         boolean var16 = var2 != null && Fonts.isRtl(var2.text);
         drawSweptRow2D(var0, var1, var2, var3, var4, var5, var7, var8 - var15 * 0.5F, var9, var10, var11, var12, var13, var14, var16);
      }
   }

   public static void drawSweptRow2D(
      class_332 var0,
      String var1,
      EtherealLyricSync.WordTimeline var2,
      int var3,
      int var4,
      long var5,
      String var7,
      float var8,
      float var9,
      float var10,
      EtherealSweepRenderer.SweepPalette var11,
      float var12,
      boolean var13,
      boolean var14,
      boolean var15
   ) {
      if (var0 != null && var1 != null && !var1.isEmpty() && !(var12 <= 0.01F)) {
         List var16 = cachedTokens(var1, var2, var3);
         if (!var16.isEmpty()) {
            int var17 = Math.max(1, var4);
            int var18 = var16.size();
            if (scratchTokProg.length < var18) {
               scratchTokProg = new float[Math.max(var18, 32)];
            }

            float[] var19 = scratchTokProg;
            EtherealLyricSync.computeSequentialProgress(var16, var2, var3, var17, var5, var19);
            if (var15) {
               float var28 = Gfx.textWidth(Lyrics.show(var1), var7, var10);
               float var29 = var8 + var28;

               for (int var30 = 0; var30 < var16.size(); var30++) {
                  String var31 = (String)var16.get(var30);
                  String var32 = Lyrics.show(var31);
                  float var33 = Gfx.textWidth(var32, var7, var10);
                  var29 -= var33;
                  if (!var31.isBlank()) {
                     float var26 = var19[var30];
                     if (var26 <= 0.002F) {
                        Gfx.text(var0, var32, var7, var29, var9, var10, Col.alpha(var11.unsungArgb(), var12));
                     } else if (var26 >= 0.995F) {
                        if (var13 && !Gfx.isUltraPerf()) {
                           Gfx.text(var0, var32, var7, var29 + 0.5F, var9 + 0.5F, var10, Col.alpha(var11.glowRgb(), var12 * 0.28F));
                        }

                        Gfx.text(var0, var32, var7, var29, var9, var10, Col.alpha(var11.activeArgb(), var12));
                     } else {
                        int var27 = Col.lerp(var11.unsungArgb(), var11.activeArgb(), EtherealLyricSync.clamp01(var26));
                        Gfx.text(var0, var32, var7, var29, var9, var10, Col.alpha(var27, var12));
                     }
                  }
               }
            } else {
               float var20 = var8;

               for (int var21 = 0; var21 < var16.size(); var21++) {
                  String var22 = (String)var16.get(var21);
                  String var23 = Lyrics.show(var22);
                  float var24 = Gfx.textWidth(var23, var7, var10);
                  if (!var22.isBlank() && !(var24 <= 0.01F)) {
                     float var25 = var19[var21];
                     if (var25 <= 0.002F) {
                        Gfx.text(var0, var23, var7, var20, var9, var10, Col.alpha(var11.unsungArgb(), var12));
                     } else if (var25 >= 0.995F) {
                        if (var13 && !Gfx.isUltraPerf()) {
                           Gfx.text(var0, var23, var7, var20 + 0.55F, var9 + 0.55F, var10, Col.alpha(var11.glowRgb(), var12 * 0.28F));
                        }

                        Gfx.text(var0, var23, var7, var20, var9, var10, Col.alpha(var11.activeArgb(), var12));
                     } else {
                        drawPartialToken2D(var0, var23, var7, var20, var9, var24, var10, var25, var11, var12, var13, var14);
                     }

                     var20 += var24;
                  } else {
                     var20 += var24;
                  }
               }
            }
         }
      }
   }

   private static void drawPartialToken2D(
      class_332 var0,
      String var1,
      String var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      EtherealSweepRenderer.SweepPalette var8,
      float var9,
      boolean var10,
      boolean var11
   ) {
      float var12 = EtherealLyricSync.clamp01(var7);
      int var13 = Col.lerp(var8.activeArgb(), var8.sweepLeadArgb(), 0.45F);
      if (var11) {
         Gfx.text(var0, var1, var2, var3, var4, var6, Col.alpha(var8.unsungArgb(), var9));
         int var26 = (int)Math.floor(var3 - 1.0F);
         int var27 = Math.round(var3 + var5 * var12);
         int var29 = (int)Math.floor(var4 - 2.0F);
         int var30 = (int)Math.ceil(var4 + var6 + 3.0F);
         if (var27 > var26 && var30 > var29) {
            var0.method_44379(var26, var29, var27, var30);

            try {
               if (var10 && !Gfx.isUltraPerf()) {
                  Gfx.text(var0, var1, var2, var3 + 0.55F, var4 + 0.55F, var6, Col.alpha(var8.glowRgb(), var9 * 0.34F));
               }

               Gfx.text(var0, var1, var2, var3, var4, var6, Col.alpha(var13, var9));
            } finally {
               var0.method_44380();
            }
         }
      } else {
         int var14 = var1.length();
         int var15 = var1.codePointCount(0, var14);
         if (var15 <= 1) {
            int var28 = Col.lerp(var8.unsungArgb(), var13, var12);
            Gfx.text(var0, var1, var2, var3, var4, var6, Col.alpha(var28, var9));
         } else {
            int var16 = 0;
            int var17 = 0;

            while (var17 < var14) {
               int var18 = var1.codePointAt(var17);
               int var19 = var17 + Character.charCount(var18);
               String var20 = var1.substring(var17, var19);
               float var21 = var17 == 0 ? 0.0F : Gfx.textWidth(var1.substring(0, var17), var2, var6);
               float var22 = EtherealLyricSync.clamp01(var12 * var15 - var16);
               int var23 = Col.lerp(var8.unsungArgb(), var13, var22);
               if (var10 && !Gfx.isUltraPerf() && var22 > 0.35F) {
                  Gfx.text(var0, var20, var2, var3 + var21 + 0.45F, var4 + 0.45F, var6, Col.alpha(var8.glowRgb(), var9 * 0.25F * var22));
               }

               Gfx.text(var0, var20, var2, var3 + var21, var4, var6, Col.alpha(var23, var9));
               var16++;
               var17 = var19;
            }
         }
      }
   }

   public static void drawWaitDots2D(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, EtherealSweepRenderer.SweepPalette var7, boolean var8
   ) {
      if (var0 != null && !(var6 <= 0.01F)) {
         float var9 = EtherealLyricSync.clamp01(var5);
         double var10 = Anim.seconds();
         float var12 = var1 - var4;

         for (int var13 = 0; var13 < 3; var13++) {
            float var14 = EtherealLyricSync.clamp01(var9 * 3.0F - var13);
            float var15 = 1.0F - (1.0F - var14) * (1.0F - var14);
            float var16 = (float)(0.5 + 0.5 * Math.sin(var10 * 4.2 - var13 * 0.95));
            float var17 = var15 > 0.02F && var15 < 0.98F ? 0.16F * var16 : 0.0F;
            float var18 = var3 * (0.78F + 0.3F * var15 + var17);
            float var19 = var12 + var13 * var4;
            int var20 = var7.dotIdleArgb();
            int var21 = Col.lerp(var7.dotActiveArgb(), var7.sweepLeadArgb(), 0.25F * var16);
            int var22 = Col.lerp(var20, var21, Math.max(var15, 0.14F * var16));
            if (var8 && !Gfx.isUltraPerf() && var15 > 0.08F) {
               Gfx.blob(var0, var19, var2, var18 * 2.5F, Col.alpha(var7.glowRgb(), var6 * (0.28F * var15)));
            }

            Gfx.circle(var0, var19, var2, var18, Col.alpha(var22, var6));
         }
      }
   }

   public static void drawWaitDots3D(
      class_4597 var0, class_327 var1, Matrix4f var2, float var3, float var4, float var5, EtherealSweepRenderer.SweepPalette var6, boolean var7
   ) {
      if (var0 != null && var1 != null && var2 != null && !(var5 <= 0.02F)) {
         float var8 = EtherealLyricSync.clamp01(var4);
         double var9 = Anim.seconds();
         float var11 = var3 * 10.5F;
         Matrix4f var12 = DOT_MAT;

         for (int var13 = 0; var13 < 3; var13++) {
            float var14 = EtherealLyricSync.clamp01(var8 * 3.0F - var13);
            float var15 = 1.0F - (1.0F - var14) * (1.0F - var14);
            float var16 = (float)(0.5 + 0.5 * Math.sin(var9 * 4.2 - var13 * 0.95));
            float var17 = (float)Math.sin(var9 * 3.4 - var13 * 0.85) * var3 * 1.4F;
            float var18 = var3 * (0.95F + 0.36F * var15 + (var15 > 0.02F && var15 < 0.98F ? 0.16F * var16 : 0.0F));
            float var19 = (var13 - 1) * var11;
            int var20 = Col.lerp(var6.dotIdleArgb(), var6.dotActiveArgb(), Math.max(var15, 0.16F * var16));
            int var21 = Col.alpha(var20, var5 * (0.48F + 0.52F * var15));
            if (var21 >>> 24 >= 18) {
               if (var7 && !Gfx.isUltraPerf() && var15 > 0.1F) {
                  int var22 = Col.alpha(var6.glowRgb(), var5 * 0.34F * var15);
                  if (var22 >>> 24 >= 18) {
                     var12.set(var2);
                     var12.translate(var19, var17, -0.05F);
                     var12.scale(var18 * 1.32F, -var18 * 1.32F, var18 * 1.32F);
                     var1.method_27522(DOT_GLYPH, -1.5F, -4.0F, var22, false, var12, var0, class_6415.field_33993, 0, 15728880);
                  }
               }

               var12.set(var2);
               var12.translate(var19, var17, 0.0F);
               var12.scale(var18, -var18, var18);
               var1.method_27522(DOT_GLYPH, -1.5F, -4.0F, var21, false, var12, var0, class_6415.field_33993, 0, 15728880);
            }
         }
      }
   }

   public static float[] computeLineTokenProgress(Lyrics var0, int var1, long var2) {
      if (var0 != null && var1 >= 0 && var1 < var0.lines.size()) {
         EtherealLyricSync.WordTimeline var4 = var0.timelineAt(var1);
         if (var4 != null && !var4.text.isEmpty()) {
            List var5 = cachedTokens(var4.text, var4, 0);
            return var5.isEmpty() ? EMPTY_PROGRESS : EtherealLyricSync.computeSequentialProgress(var5, var4, 0, Math.max(1, var4.text.length()), var2);
         } else {
            return EMPTY_PROGRESS;
         }
      } else {
         return EMPTY_PROGRESS;
      }
   }

   public static float progressForWordIndex(float[] var0, List<String> var1, int var2) {
      if (var0 != null && var1 != null && var2 >= 0) {
         int var3 = 0;
         int var4 = Math.min(var0.length, var1.size());

         for (int var5 = 0; var5 < var4; var5++) {
            String var6 = (String)var1.get(var5);
            if (var6 != null && !var6.isBlank()) {
               if (var3 == var2) {
                  return var0[var5];
               }

               var3++;
            }
         }

         return 0.0F;
      } else {
         return 0.0F;
      }
   }

   public static float[] progressPerLineWord(Lyrics var0, Lyrics.Line var1, long var2) {
      if (var0 != null && var1 != null && var1.words != null && !var1.words.isEmpty()) {
         int var4 = var1.words.size();
         float[] var5 = new float[var4];
         EtherealLyricSync.WordTimeline var6 = var0.timelineAt(var1.index);
         if (var6 != null && !var6.text.isEmpty()) {
            List var17 = cachedTokens(var6.text, var6, 0);
            int var18 = var17.size();
            if (scratchTokProg.length < var18) {
               scratchTokProg = new float[Math.max(var18, 32)];
            }

            float[] var9 = scratchTokProg;
            EtherealLyricSync.computeSequentialProgress(var17, var6, 0, Math.max(1, var6.text.length()), var2, var9);
            EtherealSweepRenderer.WordSpanCache var10 = cachedWordSpans(var6, var1, var17);

            for (int var11 = 0; var11 < var4; var11++) {
               int var12 = var10.cleanLen[var11];
               if (var12 == 0) {
                  var5[var11] = var11 > 0 ? var5[var11 - 1] : 0.0F;
               } else {
                  int var13 = var10.hitCount[var11];
                  if (var13 <= 0) {
                     var5[var11] = EtherealLyricSync.tokenProgress(var6, var11, var10.wStart[var11], var12, var6.text.length(), var2, 0.0F);
                  } else {
                     float var14 = 0.0F;
                     int var15 = var10.tokEnd[var11];

                     for (int var16 = var10.tokStart[var11]; var16 < var15; var16++) {
                        if (!((String)var17.get(var16)).isBlank()) {
                           var14 += var9[var16];
                        }
                     }

                     var5[var11] = var14 / var13;
                  }
               }
            }

            return var5;
         } else {
            for (int var7 = 0; var7 < var4; var7++) {
               Lyrics.Word var8 = var1.words.get(var7);
               if (var2 >= var8.end) {
                  var5[var7] = 1.0F;
               } else if (var2 > var8.start) {
                  var5[var7] = EtherealLyricSync.clamp01((float)(var2 - var8.start) / (float)Math.max(40L, var8.end - var8.start));
               }
            }

            return var5;
         }
      } else {
         return EMPTY_PROGRESS;
      }
   }

   private static EtherealSweepRenderer.WordSpanCache cachedWordSpans(EtherealLyricSync.WordTimeline var0, Lyrics.Line var1, List<String> var2) {
      int var3 = var1.words.size();
      String var4 = System.identityHashCode(var0) + "\u0000" + var1.index + "\u0000" + var3;
      EtherealSweepRenderer.WordSpanCache var5 = WORD_SPAN_CACHE.get(var4);
      if (var5 != null) {
         return var5;
      }

      EtherealSweepRenderer.WordSpanCache var6 = new EtherealSweepRenderer.WordSpanCache(var3);
      int var7 = var2.size();
      int[] var8 = new int[var7];
      int[] var9 = new int[var7];
      boolean[] var10 = new boolean[var7];
      int var11 = 0;

      for (int var12 = 0; var12 < var7; var12++) {
         String var13 = (String)var2.get(var12);
         var8[var12] = var11;
         var11 += var13.length();
         var9[var12] = var11;
         var10[var12] = var13.isBlank();
      }

      int var23 = 0;

      for (int var24 = 0; var24 < var3; var24++) {
         String var14 = var1.words.get(var24).text;
         String var15 = EtherealLyricSync.normalizeSpaces(var14);
         if (var15.isEmpty()) {
            var6.cleanLen[var24] = 0;
         } else {
            int var16 = var0.text.indexOf(var15, var23);
            int var17 = var16 >= 0 ? var16 : var23;
            int var18 = var16 >= 0 ? var16 + var15.length() : Math.min(var0.text.length(), var17 + var15.length());
            var23 = var18;
            var6.wStart[var24] = var17;
            var6.cleanLen[var24] = var15.length();
            int var19 = -1;
            int var20 = 0;
            int var21 = 0;

            for (int var22 = 0; var22 < var7; var22++) {
               if (!var10[var22] && var9[var22] > var17 && var8[var22] < var18) {
                  if (var19 < 0) {
                     var19 = var22;
                  }

                  var20 = var22 + 1;
                  var21++;
               }
            }

            var6.tokStart[var24] = var19 >= 0 ? var19 : 0;
            var6.tokEnd[var24] = var19 >= 0 ? var20 : 0;
            var6.hitCount[var24] = var21;
         }
      }

      WORD_SPAN_CACHE.put(var4, var6);
      return var6;
   }

   public record AlignedRow(String text, int offset) {
   }

   public record SweepPalette(int activeArgb, int sweepLeadArgb, int unsungArgb, int glowRgb, int dotActiveArgb, int dotIdleArgb) {
   }

   private static final class WordSpanCache {
      final int[] wStart;
      final int[] cleanLen;
      final int[] tokStart;
      final int[] tokEnd;
      final int[] hitCount;

      WordSpanCache(int var1) {
         this.wStart = new int[var1];
         this.cleanLen = new int[var1];
         this.tokStart = new int[var1];
         this.tokEnd = new int[var1];
         this.hitCount = new int[var1];
      }
   }
}
