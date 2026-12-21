package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.Track;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_332;

public final class CodeLyricsBackground {
   private static final int BG_DARK = -16052974;
   private static final int BG_VIGNETTE = -16447733;
   private static final int TAB_BAR_BG = -15592162;
   private static final int TAB_ACTIVE_BG = -16052974;
   private static final int CRUMB_BAR_BG = -15855335;
   private static final int IDE_BORDER = -14735561;
   private static final int ACTIVE_BAR_BG = -15394009;
   private static final int PILL_BG = -15657438;
   private static final int PILL_BORDER = -13945010;
   private static final int TERM_BG = -15986664;
   private static final int STATUS_BAR_BG = -15460058;
   private static final int COL_KEYWORD = -41843;
   private static final int COL_FUNC_NAME = -1720197;
   private static final int COL_METHOD = -10375185;
   private static final int COL_IDENT = -2069387;
   private static final int COL_STRING = -1720197;
   private static final int COL_IMPORT_STR = -6765703;
   private static final int COL_PUNCT = -5524801;
   private static final int COL_LINE_NUM = -11378827;
   private static final int COL_COMMENT = -8550245;
   private static final int COL_COMMENT_TEXT = -1971979;
   private static final int COL_ACCENT_BLUE = -13058568;
   private static final int COL_TERM_OK = -14490264;
   private static final int GLOW_AMBER = -1732804;
   private static final int GLOW_CRIMSON = -3392709;
   private static final int[] EMBER_COLORS = new int[]{-19372, -36283, -1720197, -44215};
   private static final String CODE_FONT = Ui.F;
   private static final String CODE_FONT_BOLD = Ui.FB;
   private static final float CODE_SCALE = 1.6F;
   private static final float PILL_SCALE = 1.2F;
   private static final float FONT_SIZE = 14.400001F;
   private static final float PILL_FONT_SIZE = 10.8F;
   private static final float LINE_STEP = 21.5F;
   private static final float PILL_GAP = 24.5F;
   private static final float TILT_RADIANS = (float)Math.toRadians(-4.0);
   private static final int EMBER_COUNT = 28;
   private static final float[] EMBER_X = new float[28];
   private static final float[] EMBER_Y = new float[28];
   private static final float[] EMBER_VY = new float[28];
   private static final float[] EMBER_VX = new float[28];
   private static final float[] EMBER_SIZE = new float[28];
   private static final float[] EMBER_ALPHA = new float[28];
   private static final float[] EMBER_PHASE = new float[28];
   private static final StringBuilder SB = new StringBuilder(128);
   private static final List<String> TMP_WORDS = new ArrayList<>(16);
   private static long cachedSongSeq = Long.MIN_VALUE;
   private static Lyrics cachedLyricsRef = null;
   private static String cachedTrackTitle = null;
   private static String cachedTrackArtist = null;
   private static String cachedFuncName = "ambientNightSession";
   private static String cachedFileName = "midnight_glow.nebula.ts";
   private static String cachedPlayingComment = "// Playing: Midnight Glow - Nebula | LRCLIB Sync";
   private static CodeLyricsBackground.CodeLine[] cachedLines = new CodeLyricsBackground.CodeLine[0];
   private static int cachedLyricLineCount = 0;
   private static boolean cachedIdleMode = false;
   private static float scrollY = 0.0F;
   private static float pillAnchorRow = 0.0F;
   private static float camX = 0.0F;
   private static int lastActiveIdx = -1;
   private static float pillAppear = 1.0F;
   private static long lastIdleTickMs = 0L;
   private static long cachedTimePosSec = -1L;
   private static long cachedTimeDurSec = -2L;
   private static String cachedTimeBracket = "[0:00 / --:--]";
   private static int cachedLn = -1;
   private static int cachedCol = -1;
   private static String cachedLnColStr = "Ln 1, Col 1";
   private static int cachedSyncAct = -1;
   private static int cachedSyncTot = -1;
   private static String cachedSyncLineStr = "Active line 1/1 synced | Render: GL/Vulkan";

   private CodeLyricsBackground() {
   }

   public static boolean isPerformanceMode() {
      NebulaConfig var0 = ConfigManager.get();
      return Gfx.isUltraPerf() || var0 != null && var0.quality == 0;
   }

   public static void render(class_332 var0, int var1, int var2, float var3, UiTheme var4) {
      float var5 = Math.min(182.0F, Math.max(134.0F, var1 * 0.28F));
      float var6 = 12.0F + var5;
      float var7 = var1 - 120.0F;
      render(var0, var1, var2, var3, var4, var6, var7, var2 - 90.0F);
   }

   public static void render(class_332 var0, int var1, int var2, float var3, UiTheme var4, float var5, float var6, float var7) {
      if (var0 != null && var1 > 0 && var2 > 0 && !(var3 <= 0.01F)) {
         boolean var8 = isPerformanceMode();
         int var9 = Col.alpha(-16052974, var3);
         int var10 = Col.alpha(-15855335, var3);
         var0.method_25296(0, 0, var1, var2, var9, var10);
         if (!var8) {
            float var11 = var1 * 0.64F;
            float var12 = var2 + 16.0F;
            Gfx.blob(var0, var11, var12, var1 * 0.5F, Col.alpha(-1732804, var3 * 0.22F));
            Gfx.blob(var0, var11 - var1 * 0.16F, var12 + 6.0F, var1 * 0.36F, Col.alpha(-3392709, var3 * 0.18F));
            int var13 = Math.max(28, var2 / 4);
            var0.method_25296(0, var2 - var13, var1, var2, Col.alpha(-3392709, 0.0F), Col.alpha(-1732804, var3 * 0.1F));
            drawEmbers(var0, var1, var2, var3);
         } else {
            int var88 = Math.max(24, var2 / 5);
            var0.method_25296(0, var2 - var88, var1, var2, Col.alpha(-3392709, 0.0F), Col.alpha(-1732804, var3 * 0.11F));
         }

         MediaManager var89 = MediaManager.get();
         ensureTokenized(var89);
         CodeLyricsBackground.CodeLine[] var90 = cachedLines;
         int var91 = var90.length;
         int var14 = Math.max(0, cachedLyricLineCount);
         int var15 = 0;
         long var16 = 0L;
         if (cachedIdleMode) {
            long var18 = System.currentTimeMillis();
            if (lastIdleTickMs == 0L) {
               lastIdleTickMs = var18;
            }

            long var20 = (var18 - lastIdleTickMs) % (Math.max(1, var14) * 3200L);
            var15 = (int)(var20 / 3200L);
            var16 = var20;
         } else if (var14 > 0) {
            var16 = Math.max(0L, var89.position());
            int var92 = 0;

            while (var92 < var14 && var90[var92].startMs <= var16) {
               var15 = var92++;
            }
         }

         if (var15 != lastActiveIdx) {
            lastActiveIdx = var15;
            pillAppear = 0.0F;
         }

         pillAppear = Anim.approach(pillAppear, 1.0F, 12.0F);
         scrollY = Anim.approach(scrollY, var15 * 21.5F, 9.5F);
         pillAnchorRow = Anim.approach(pillAnchorRow, var15, 10.0F);
         float var93 = Math.max(var5 + 10.0F, var1 * 0.28F);
         if (var93 > var1 - 150.0F) {
            var93 = Math.max(120.0F, var1 - 150.0F);
         }

         float var19 = Math.max(138.0F, var1 - var93 - 12.0F);
         float var94 = 8.0F;
         float var21 = Math.min(var2 - 88.0F, var7 > 0.0F ? var7 : var2 - 88.0F);
         var21 = Math.max(var94 + 124.0F, var21);
         float var22 = 17.5F;
         float var23 = 12.0F;
         drawEditorTabBar(var0, var93, var94, var19, var22, var6, var3, var4);
         drawBreadcrumbBar(var0, var93, var94 + var22, var19, var23, var3);
         float var24 = 13.0F;
         float var25 = var21 - var24;
         float var26 = 38.0F;
         float var27 = var25 - var26 - 2.0F;
         float var28 = var94 + var22 + var23 + 3.0F;
         float var29 = Math.max(var28 + 68.0F, var27 - 4.0F);
         float var30 = var29 - var28;
         float var31 = var19 >= 220.0F ? 22.0F : 16.0F;
         float var32 = var93 + var19 - var31 - 2.0F;
         float var33 = 24.0F;
         float var34 = var93 + var33 + 6.0F;
         float var35 = Math.max(64.0F, var32 - var34 - 8.0F);
         int var36 = 0;
         float var37 = 0.0F;
         boolean var38 = true;
         int var39 = 4;
         if (var14 > 0 && var15 < var14) {
            CodeLyricsBackground.CodeLine var40 = var90[var15];
            var39 = var40.lineNumber;
            long var41 = var40.startMs;
            long var43 = var15 + 1 < var14 ? var90[var15 + 1].startMs : (var40.endMs > var41 ? var40.endMs : var41 + 3200L);
            long var45 = Math.max(360L, var43 - var41);
            float var47 = Math.max(220.0F, (float)var45 * 0.78F);
            float var48 = Anim.clamp01((float)(var16 - var41) / var47);
            int var49 = var40.fullText.length();
            if (var48 >= 0.999F) {
               var36 = var49;
               var38 = false;
            } else {
               var36 = Math.max(1, (int)Math.ceil((double)var48 * var49));
               var38 = true;
            }

            var37 = measureTypedWidth(var40, var36);
         }

         float var96 = Math.max(0.0F, var37 - var35 * 0.56F);
         camX = Anim.approach(camX, var96, 8.5F);
         float var97 = var30 >= 135.0F ? 13.0F : 11.0F;
         float var42 = var30 >= 135.0F ? Math.min(10.2F, Math.max(7.6F, var35 * 0.032F)) : Math.min(8.6F, Math.max(7.0F, var35 * 0.028F));
         float var98 = var97 * 3.0F + 3.0F;
         float var44 = var28 + var98;
         float var99 = Math.max(40.0F, var29 - var44);
         float var46 = var44 + var99 * 0.34F;
         float var100 = var93 + (var32 - var93) * 0.5F;
         float var101 = var28 + var30 * 0.5F;
         if (!var8) {
            var0.method_51448().pushMatrix();
            var0.method_51448().translate(var100, var101);
            var0.method_51448().rotate(TILT_RADIANS);
            var0.method_51448().translate(-var100, -var101);
         }

         try {
            drawOpeningBlock(var0, var93, var34, var28, var35, var97, var42, var3);
            int var102 = Math.max(0, (int)Math.floor(var93 - 10.0F));
            int var50 = Math.max(0, (int)Math.floor(var44 - 2.0F));
            int var51 = Math.min(var1, (int)Math.ceil(var32 - 2.0F));
            int var52 = Math.min(var2, (int)Math.ceil(var29 + 2.0F));
            if (var51 > var102 && var52 > var50 && var91 > 0) {
               var0.method_44379(var102, var50, var51, var52);

               try {
                  float var53 = var46;

                  for (int var54 = 0; var54 < var91; var54++) {
                     float var55 = Anim.clamp01(var54 - pillAnchorRow) * 24.5F;
                     float var56 = var46 + var54 * 21.5F - scrollY + var55;
                     if (!(var56 + 21.5F + 18.0F < var44) && !(var56 > var29)) {
                        float var57 = Anim.clamp01((var56 - (var44 - 4.0F)) / 14.0F);
                        float var58 = Anim.clamp01((var29 - (var56 + 8.6F)) / 14.0F);
                        float var59 = var57 * var58;
                        if (!(var59 <= 0.02F)) {
                           CodeLyricsBackground.CodeLine var60 = var90[var54];
                           boolean var61 = var54 == var15;
                           if (var61) {
                              var53 = var56;
                              Gfx.round(var0, var93 + 2.0F, var56 - 2.5F, var32 - var93 - 6.0F, 20.5F, 3.5F, Col.alpha(-15394009, var3 * 0.9F * var59));
                              Gfx.rect(var0, var93 + 2.0F, var56 - 1.0F, 2.0F, 17.5F, Col.alpha(-41843, var3 * 0.94F * var59));
                           }

                           int var62 = Math.abs(var54 - var15);
                           float var63 = var61 ? 1.0F : (var62 == 1 ? 0.35F : (var62 == 2 ? 0.27F : 0.2F));
                           float var64 = var3 * var63 * var59;
                           int var65 = var61 ? -1720197 : -11378827;
                           Gfx.text(var0, var60.lineNumStr, CODE_FONT, var93 + 6.0F, var56 + 3.5F, 8.2F, Col.alpha(var65, var61 ? var3 * 0.88F : var64));
                           int var66 = Math.max(var102, (int)Math.floor(var34 - 2.0F));
                           int var67 = Math.min(var51, (int)Math.ceil(var34 + var35));
                           if (var67 > var66) {
                              var0.method_44379(var66, var50, var67, var52);

                              try {
                                 float var68 = var61 ? camX : 0.0F;
                                 float var69 = var34 - var68;
                                 float var70 = var56 + 1.5F;
                                 if (var61) {
                                    drawTypedTokens(var0, var60, var36, var69, var70, var64, false);
                                    if (!var8 && var36 > 0) {
                                       drawMirrorReflection(var0, var60, var36, var69, var70 + 14.400001F + 1.4F, var3 * var59);
                                    }

                                    boolean var71 = var38 || System.currentTimeMillis() / 480L % 2L == 0L;
                                    if (var71) {
                                       float var72 = var69 + var37 + 1.0F;
                                       Gfx.rect(var0, var72, var70 - 0.5F, 1.4F, 15.900001F, Col.alpha(-1, var3 * 0.96F * var59));
                                    }
                                 } else {
                                    drawTypedTokens(var0, var60, var60.fullText.length(), var69, var70, var64, false);
                                 }
                              } finally {
                                 var0.method_44380();
                              }
                           }
                        }
                     }
                  }

                  if (var15 >= 0 && var15 < var14) {
                     CodeLyricsBackground.CodeLine var105 = var90[var15];
                     float var106 = var53 + 21.5F + 1.5F + (1.0F - pillAppear) * 4.0F;
                     float var107 = var3 * (0.28F + 0.72F * pillAppear);
                     if (var106 + 19.0F >= var44 && var106 <= var29) {
                        drawCommentPill(var0, var34, var106, var35, var105.rawLyric, var107, var4);
                     }
                  }
               } finally {
                  var0.method_44380();
               }
            }
         } finally {
            if (!var8) {
               var0.method_51448().popMatrix();
            }
         }

         drawCodeMinimap(var0, var32, var28 + 2.0F, var31, var30 - 4.0F, var90, var15, var3, var4);
         Track var103 = var89.track();
         long var104 = var103 != null ? Math.max(0L, var103.durationMs) : 0L;
         drawMiniTerminalPanel(var0, var93, var27, var19, var26, var16, var104, var15 + 1, Math.max(1, var14), var103, var3, var4);
         drawIdeStatusBar(var0, var93, var25, var19, var24, var39, var36 + 1, var3, var4);
         drawVignette(var0, var1, var2, var3);
      }
   }

   private static void drawEditorTabBar(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, UiTheme var7) {
      Gfx.rect(var0, var1, var2, var3, var4, Col.alpha(-15592162, var6 * 0.94F));
      Gfx.rect(var0, var1, var2 + var4 - 0.7F, var3, 0.7F, Col.alpha(-14735561, var6 * 0.9F));
      float var8 = Math.max(var1 + 80.0F, var5 - 8.0F);
      float var9 = var8 - var1;
      String var10 = cachedFileName;
      float var11 = 6.2F;
      float var12 = 15.0F;
      float var13 = 8.0F;
      float var14 = Math.min(164.0F, var9 * 0.68F);
      String var15 = Gfx.ellipsize(var10, CODE_FONT_BOLD, var11, Math.max(36.0F, var14 - var12 - var13));
      float var16 = Math.min(var14, var12 + Gfx.textWidth(var15, CODE_FONT_BOLD, var11) + var13);
      Gfx.rect(var0, var1, var2, var16, var4, Col.alpha(-16052974, var6 * 0.98F));
      Gfx.gradientH(var0, var1, var2, var16, 1.5F, Col.alpha(-13058568, var6 * 0.96F), Col.alpha(-1720197, var6 * 0.96F));
      Gfx.rect(var0, var1 + var16 - 0.6F, var2, 0.6F, var4, Col.alpha(-14735561, var6 * 0.85F));
      Icons.draw(var0, "music", var1 + 8.0F, var2 + var4 * 0.5F + 0.4F, 6.8F, Col.alpha(-10375185, var6 * 0.95F));
      Gfx.text(var0, var15, CODE_FONT_BOLD, var1 + 15.0F, var2 + (var4 - var11) * 0.5F + 0.2F, var11, Col.alpha(-1643017, var6 * 0.96F));
      float var17 = var1 + var16;
      float var18 = var8 - var17;
      if (var18 >= 54.0F) {
         String var19 = Gfx.ellipsize("audio_fft.glsl", CODE_FONT, 6.0F, Math.max(24.0F, var18 - 18.0F));
         float var20 = Math.min(var18, 16.0F + Gfx.textWidth(var19, CODE_FONT, 6.0F) + 6.0F);
         Gfx.circle(var0, var17 + 8.5F, var2 + var4 * 0.5F + 0.3F, 2.0F, Col.alpha(-41843, var6 * 0.72F));
         Gfx.text(var0, var19, CODE_FONT, var17 + 14.0F, var2 + (var4 - 6.0F) * 0.5F + 0.2F, 6.0F, Col.alpha(-8550243, var6 * 0.88F));
         Gfx.rect(var0, var17 + var20, var2 + 3.0F, 0.6F, var4 - 6.0F, Col.alpha(-14735561, var6 * 0.65F));
      }
   }

   private static void drawBreadcrumbBar(class_332 var0, float var1, float var2, float var3, float var4, float var5) {
      Gfx.rect(var0, var1, var2, var3, var4, Col.alpha(-15855335, var5 * 0.92F));
      Gfx.rect(var0, var1, var2 + var4 - 0.6F, var3, 0.6F, Col.alpha(-15196112, var5 * 0.85F));
      float var6 = var1 + 8.0F;
      float var7 = var2 + (var4 - 5.5F) * 0.5F;
      float var8 = 5.5F;
      String[] var9 = new String[]{"src", "nebula", "player", "sync.ts"};

      for (int var10 = 0; var10 < var9.length; var10++) {
         boolean var11 = var10 == var9.length - 1;
         if (var6 + 24.0F > var1 + var3 - 6.0F) {
            break;
         }

         if (var11) {
            Gfx.circle(var0, var6 + 2.0F, var2 + var4 * 0.5F, 1.7F, Col.alpha(-13058568, var5 * 0.9F));
            var6 += 5.5F;
         }

         int var12 = var11 ? -2827029 : -8879208;
         Gfx.text(var0, var9[var10], CODE_FONT, var6, var7, var8, Col.alpha(var12, var5 * 0.9F));
         var6 += Gfx.textWidth(var9[var10], CODE_FONT, var8);
         if (!var11) {
            String var13 = " › ";
            Gfx.text(var0, var13, CODE_FONT, var6, var7, var8, Col.alpha(-11840152, var5 * 0.85F));
            var6 += Gfx.textWidth(var13, CODE_FONT, var8);
         }
      }
   }

   private static void drawOpeningBlock(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = var3;
      Gfx.text(var0, "01", CODE_FONT, var1 + 6.0F, var8 + 1.0F, 6.8F, Col.alpha(-11378827, var7 * 0.65F));
      float var9 = var2;
      int var10 = Math.max(0, (int)Math.floor(var2 - 2.0F));
      int var11 = Math.max(var10 + 4, (int)Math.ceil(var2 + var4));
      int var12 = Math.max(0, (int)Math.floor(var3 - 4.0F));
      int var13 = Math.max(var12 + 8, (int)Math.ceil(var3 + var5 * 3.2F));
      var0.method_44379(var10, var12, var11, var13);

      try {
         var9 += drawSeg(var0, "import", CODE_FONT, var9, var8, var6, Col.alpha(-41843, var7 * 0.88F));
         var9 += drawSeg(var0, " { ", CODE_FONT, var9, var8, var6, Col.alpha(-5524801, var7 * 0.82F));
         var9 += drawSeg(var0, "SyncLyrics", CODE_FONT, var9, var8, var6, Col.alpha(-1720197, var7 * 0.88F));
         var9 += drawSeg(var0, ", ", CODE_FONT, var9, var8, var6, Col.alpha(-5524801, var7 * 0.82F));
         var9 += drawSeg(var0, "AudioEngine", CODE_FONT, var9, var8, var6, Col.alpha(-1720197, var7 * 0.88F));
         var9 += drawSeg(var0, " } ", CODE_FONT, var9, var8, var6, Col.alpha(-5524801, var7 * 0.82F));
         var9 += drawSeg(var0, "from", CODE_FONT, var9, var8, var6, Col.alpha(-41843, var7 * 0.88F));
         var9 += drawSeg(var0, " \"@nebula/core\"", CODE_FONT, var9, var8, var6, Col.alpha(-6765703, var7 * 0.86F));
         drawSeg(var0, ";", CODE_FONT, var9, var8, var6, Col.alpha(-5524801, var7 * 0.82F));
         float var14 = var3 + var5;
         Gfx.text(var0, "02", CODE_FONT, var1 + 6.0F, var14 + 1.0F, 6.8F, Col.alpha(-11378827, var7 * 0.65F));
         String var15 = Gfx.ellipsize(cachedPlayingComment, CODE_FONT, var6, Math.max(40.0F, var4 - 4.0F));
         Gfx.text(var0, var15, CODE_FONT, var2, var14, var6, Col.alpha(-8550245, var7 * 0.82F));
         float var16 = var3 + var5 * 2.0F;
         Gfx.text(var0, "03", CODE_FONT, var1 + 6.0F, var16 + 1.0F, 6.8F, Col.alpha(-11378827, var7 * 0.72F));
         float var17 = var2;
         var17 += drawSeg(var0, "async function ", CODE_FONT_BOLD, var17, var16, var6, Col.alpha(-41843, var7 * 0.94F));
         float var18 = Math.max(32.0F, var2 + var4 - var17 - 18.0F);
         String var19 = Gfx.ellipsize(cachedFuncName, CODE_FONT_BOLD, var6, var18);
         var17 += drawSeg(var0, var19, CODE_FONT_BOLD, var17, var16, var6, Col.alpha(-1720197, var7 * 0.96F));
         drawSeg(var0, "() {", CODE_FONT, var17, var16, var6, Col.alpha(-5524801, var7 * 0.88F));
      } finally {
         var0.method_44380();
      }
   }

   private static float drawSeg(class_332 var0, String var1, String var2, float var3, float var4, float var5, int var6) {
      Gfx.text(var0, var1, var2, var3, var4, var5, var6);
      return Gfx.textWidth(var1, var2, var5);
   }

   private static void drawCodeMinimap(
      class_332 var0, float var1, float var2, float var3, float var4, CodeLyricsBackground.CodeLine[] var5, int var6, float var7, UiTheme var8
   ) {
      if (!(var4 < 20.0F) && !(var3 < 10.0F)) {
         Gfx.round(var0, var1, var2, var3, var4, 3.0F, Col.alpha(-16184302, var7 * 0.78F));
         Gfx.rect(var0, var1, var2 + 2.0F, 0.7F, var4 - 4.0F, Col.alpha(-14735561, var7 * 0.75F));
         int var9 = var5.length;
         if (var9 > 0) {
            float var10 = 4.0F;
            float var11 = Math.max(8.0F, var4 - var10 * 2.0F);
            float var12 = Math.min(3.2F, var11 / Math.max(1, var9));
            float var13 = Math.max(1.1F, Math.min(1.6F, var12 * 0.65F));
            float var14 = Math.max(4.0F, var3 - 6.0F);

            for (int var15 = 0; var15 < var9; var15++) {
               CodeLyricsBackground.CodeLine var16 = var5[var15];
               float var17 = var2 + var10 + var15 * var12;
               if (var17 + var13 > var2 + var4 - 2.0F) {
                  break;
               }

               boolean var18 = var15 == var6;
               float var19 = Anim.clamp01(var16.totalWidth / 240.0F);
               float var20 = Math.max(4.0F, var14 * (0.28F + 0.72F * var19));
               int var21 = var18 ? -13058568 : var16.minimapColor;
               float var22 = var18 ? var7 * 0.96F : var7 * 0.34F;
               Gfx.rect(var0, var1 + 3.0F, var17, var20, var13, Col.alpha(var21, var22));
            }

            if (var6 >= 0 && var6 < var9) {
               float var23 = var2 + var10 + var6 * var12;
               float var24 = Math.max(6.0F, Math.min(12.0F, var12 * 3.0F));
               float var25 = Math.max(var2 + 1.5F, Math.min(var2 + var4 - var24 - 1.5F, var23 - var24 * 0.35F));
               int var26 = ThemeRenderer.getAccent();
               Gfx.round(var0, var1 + 1.0F, var25, var3 - 2.0F, var24, 2.0F, Col.alpha(var26, var7 * 0.16F));
               Gfx.roundOutline(var0, var1 + 1.0F, var25, var3 - 2.0F, var24, 2.0F, 0.7F, Col.alpha(var26, var7 * 0.75F));
            }
         }
      }
   }

   private static void drawMiniTerminalPanel(
      class_332 var0, float var1, float var2, float var3, float var4, long var5, long var7, int var9, int var10, Track var11, float var12, UiTheme var13
   ) {
      Gfx.round(var0, var1, var2, var3, var4, 4.0F, Col.alpha(-15986664, var12 * 0.88F));
      Gfx.roundOutline(var0, var1, var2, var3, var4, 4.0F, 0.7F, Col.alpha(-14735561, var12 * 0.9F));
      int var14 = ThemeRenderer.getAccent();
      Gfx.rect(var0, var1 + 1.0F, var2 + 1.0F, 2.0F, var4 - 2.0F, Col.alpha(var14, var12 * 0.75F));
      long var15 = Math.max(0L, var5 / 1000L);
      long var17 = var7 > 0L ? var7 / 1000L : -1L;
      if (var15 != cachedTimePosSec || var17 != cachedTimeDurSec) {
         cachedTimePosSec = var15;
         cachedTimeDurSec = var17;
         String var19 = Gfx.formatTime(var5);
         String var20 = var7 > 0L ? Gfx.formatTime(var7) : "--:--";
         cachedTimeBracket = "[" + var19 + " / " + var20 + "]";
      }

      if (var9 != cachedSyncAct || var10 != cachedSyncTot) {
         cachedSyncAct = var9;
         cachedSyncTot = var10;
         cachedSyncLineStr = "Active line " + var9 + "/" + var10 + " synced | Render: GL/Vulkan";
      }

      float var45 = 6.0F;
      float var46 = 10.6F;
      float var21 = var1 + 8.0F;
      float var22 = Math.max(40.0F, var3 - 14.0F);
      int var23 = Math.max(0, (int)Math.floor(var1 + 2.0F));
      int var24 = Math.max(0, (int)Math.floor(var2 + 1.0F));
      int var25 = Math.max(var23 + 4, (int)Math.ceil(var1 + var3 - 3.0F));
      int var26 = Math.max(var24 + 4, (int)Math.ceil(var2 + var4 - 1.0F));
      var0.method_44379(var23, var24, var25, var26);

      try {
         float var27 = var2 + 4.5F;
         float var28 = var21;
         var28 += drawSeg(var0, "> [ZYMU-CLI] ", CODE_FONT_BOLD, var28, var27, var45, Col.alpha(-10375185, var12 * 0.94F));
         String var29 = "Streaming audio buffer... ";
         float var30 = Math.max(20.0F, var21 + var22 - var28 - Gfx.textWidth(cachedTimeBracket, CODE_FONT, var45) - 4.0F);
         String var31 = Gfx.ellipsize(var29, CODE_FONT, var45, var30);
         var28 += drawSeg(var0, var31, CODE_FONT, var28, var27, var45, Col.alpha(-3418655, var12 * 0.9F));
         Gfx.text(var0, cachedTimeBracket, CODE_FONT_BOLD, var28, var27, var45, Col.alpha(-1720197, var12 * 0.94F));
         float var32 = var27 + var46;
         float var33 = var21 + 1.5F;
         float var34 = var32 + 3.2F;
         int var35 = Col.alpha(-14490264, var12 * 0.96F);
         Gfx.line(var0, var33, var34, var33 + 2.1F, var34 + 2.1F, 1.15F, var35);
         Gfx.line(var0, var33 + 2.1F, var34 + 2.1F, var33 + 5.6F, var34 - 2.0F, 1.15F, var35);
         String var36 = Gfx.ellipsize(cachedSyncLineStr, CODE_FONT, var45, Math.max(30.0F, var22 - 10.0F));
         Gfx.text(var0, var36, CODE_FONT, var21 + 9.0F, var32, var45, Col.alpha(-2760206, var12 * 0.92F));
         float var37 = var32 + var46;
         String var38 = var11 != null && var11.sourceApp != null && !var11.sourceApp.isEmpty() ? var11.sourceApp : "NativeAudio";
         String var39 = var11 != null && var11.title != null && !var11.title.isEmpty() ? var11.title : "Midnight Glow (Standby)";
         String var40 = Gfx.ellipsize("Source: " + var38 + " | Track: " + var39 + " | Sync: Realtime", CODE_FONT, var45, Math.max(30.0F, var22 - 44.0F));
         float var41 = var21;
         var41 += drawSeg(var0, "[LRCLIB] ", CODE_FONT_BOLD, var41, var37, var45, Col.alpha(-41843, var12 * 0.88F));
         Gfx.text(var0, var40, CODE_FONT, var41, var37, var45, Col.alpha(-7563349, var12 * 0.88F));
      } finally {
         var0.method_44380();
      }
   }

   private static void drawIdeStatusBar(class_332 var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7, UiTheme var8) {
      Gfx.round(var0, var1, var2, var3, var4, 3.0F, Col.alpha(-15460058, var7 * 0.96F));
      Gfx.rect(var0, var1, var2, var3, 0.7F, Col.alpha(-14735561, var7 * 0.9F));
      if (var5 != cachedLn || var6 != cachedCol) {
         cachedLn = var5;
         cachedCol = var6;
         cachedLnColStr = "Ln " + var5 + ", Col " + var6;
      }

      float var9 = 5.6F;
      float var10 = var2 + (var4 - var9) * 0.5F;
      int var11 = ThemeRenderer.getAccent();
      float var12 = 42.0F;
      Gfx.round(var0, var1, var2, var12, var4, 3.0F, Col.alpha(var11, var7 * 0.22F));
      float var13 = var1 + 6.0F;
      float var14 = var2 + var4 * 0.5F;
      int var15 = Col.alpha(var11, var7 * 0.95F);
      Gfx.line(var0, var13, var14 - 2.6F, var13, var14 + 2.6F, 0.95F, var15);
      Gfx.line(var0, var13, var14 + 0.5F, var13 + 3.0F, var14 - 1.8F, 0.95F, var15);
      Gfx.circle(var0, var13, var14 - 2.5F, 1.1F, var15);
      Gfx.circle(var0, var13 + 3.0F, var14 - 1.9F, 1.1F, var15);
      Gfx.text(var0, "main*", CODE_FONT_BOLD, var1 + 13.0F, var10, var9, Col.alpha(-1708551, var7 * 0.95F));
      Gfx.text(var0, cachedLnColStr, CODE_FONT, var1 + var12 + 8.0F, var10, var9, Col.alpha(-6641731, var7 * 0.92F));
      String var16 = "NebulaScript";
      String var17 = "UTF-8";
      float var18 = Gfx.textWidth(var16, CODE_FONT_BOLD, var9);
      float var19 = Gfx.textWidth(var17, CODE_FONT, var9);
      float var20 = var1 + var3 - 7.0F - var18;
      float var21 = var20 - 10.0F - var19;
      if (var21 > var1 + var12 + 66.0F) {
         Gfx.text(var0, var17, CODE_FONT, var21, var10, var9, Col.alpha(-7563349, var7 * 0.88F));
      }

      if (var20 > var1 + var12 + 58.0F) {
         Gfx.text(var0, var16, CODE_FONT_BOLD, var20, var10, var9, Col.alpha(-1720197, var7 * 0.95F));
      }
   }

   private static void drawTypedTokens(class_332 var0, CodeLyricsBackground.CodeLine var1, int var2, float var3, float var4, float var5, boolean var6) {
      if (var2 > 0) {
         CodeLyricsBackground.Token[] var7 = var1.tokens;

         for (int var8 = 0; var8 < var7.length; var8++) {
            CodeLyricsBackground.Token var9 = var7[var8];
            if (var9.startChar >= var2) {
               break;
            }

            int var10 = Math.min(var9.text.length(), var2 - var9.startChar);
            if (var10 > 0) {
               String var11 = var9.prefixes[var10];
               float var12 = var3 + var9.xOffset;
               float var13 = var6 ? var5 * 0.14F : var5;
               Gfx.text(var0, var11, CODE_FONT, var12, var4, 14.400001F, Col.alpha(var9.color, var13));
            }
         }
      }
   }

   private static void drawMirrorReflection(class_332 var0, CodeLyricsBackground.CodeLine var1, int var2, float var3, float var4, float var5) {
      var0.method_51448().pushMatrix();
      var0.method_51448().translate(0.0F, var4);
      var0.method_51448().scale(1.0F, -0.45F);
      drawTypedTokens(var0, var1, var2, var3, -16.56F, var5, true);
      var0.method_51448().popMatrix();
   }

   private static void drawCommentPill(class_332 var0, float var1, float var2, float var3, String var4, float var5, UiTheme var6) {
      String var7 = var4 != null && !var4.isEmpty() ? var4 : "♪";
      String var8 = "// ";
      float var9 = Gfx.textWidth(var8, CODE_FONT, 10.8F);
      float var10 = 9.0F;
      float var11 = Math.max(40.0F, var3 - var10 * 2.0F - var9);
      String var12 = Gfx.ellipsize(var7, CODE_FONT, 10.8F, var11);
      float var13 = Gfx.textWidth(var12, CODE_FONT, 10.8F);
      float var14 = Math.min(var3, var10 * 2.0F + var9 + var13);
      float var15 = 19.0F;
      Gfx.round(var0, var1, var2, var14, var15, 9.5F, Col.alpha(-15657438, var5 * 0.9F));
      int var16 = Col.lerp(-13945010, ThemeRenderer.getAccent(), 0.28F);
      Gfx.roundOutline(var0, var1, var2, var14, var15, 9.5F, 0.75F, Col.alpha(var16, var5 * 0.78F));
      float var17 = var2 + (var15 - 10.8F) * 0.5F + 0.1F;
      Gfx.text(var0, var8, CODE_FONT, var1 + var10, var17, 10.8F, Col.alpha(-8550245, var5 * 0.88F));
      Gfx.text(var0, var12, CODE_FONT, var1 + var10 + var9, var17, 10.8F, Col.alpha(-1971979, var5 * 0.96F));
   }

   private static void drawEmbers(class_332 var0, int var1, int var2, float var3) {
      float var4 = Anim.dt();
      double var5 = Anim.seconds();

      for (int var7 = 0; var7 < 28; var7++) {
         EMBER_Y[var7] = EMBER_Y[var7] - EMBER_VY[var7] * var4;
         EMBER_X[var7] = EMBER_X[var7] + (EMBER_VX[var7] * var4 + (float)Math.sin(var5 * 1.4 + EMBER_PHASE[var7]) * 2.8E-4F);
         if (EMBER_Y[var7] < -0.04F) {
            EMBER_Y[var7] = 1.04F;
         }

         if (EMBER_X[var7] < 0.0F) {
            EMBER_X[var7]++;
         } else if (EMBER_X[var7] > 1.0F) {
            EMBER_X[var7]--;
         }

         float var8 = EMBER_Y[var7];
         float var9 = Anim.clamp01(var8 * 4.2F) * Anim.clamp01((1.0F - var8) * 3.8F);
         float var10 = 0.65F + 0.35F * (float)Math.sin(var5 * 2.4 + EMBER_PHASE[var7]);
         float var11 = EMBER_X[var7] * var1;
         float var12 = var8 * var2;
         int var13 = Col.alpha(EMBER_COLORS[var7 & 3], var3 * EMBER_ALPHA[var7] * var9 * var10);
         if (Col.a(var13) >= 4) {
            Gfx.circle(var0, var11, var12, EMBER_SIZE[var7], var13);
         }
      }
   }

   private static void drawVignette(class_332 var0, int var1, int var2, float var3) {
      int var4 = Math.max(16, var2 / 8);
      int var5 = Math.max(20, var2 / 7);
      int var6 = Col.alpha(-16447733, 0.0F);
      int var7 = Col.alpha(-16447733, var3 * 0.56F);
      int var8 = Col.alpha(-16447733, var3 * 0.5F);
      var0.method_25296(0, 0, var1, var4, var7, var6);
      var0.method_25296(0, var2 - var5, var1, var2, var6, var8);
      int var9 = Math.max(18, var1 / 9);
      Gfx.gradientH(var0, 0.0F, 0.0F, var9, var2, Col.alpha(-16447733, var3 * 0.6F), var6);
      Gfx.gradientH(var0, var1 - var9, 0.0F, var9, var2, var6, Col.alpha(-16447733, var3 * 0.46F));
   }

   private static float measureTypedWidth(CodeLyricsBackground.CodeLine var0, int var1) {
      if (var1 <= 0) {
         return 0.0F;
      }

      if (var1 >= var0.fullText.length()) {
         return var0.totalWidth;
      }

      CodeLyricsBackground.Token[] var2 = var0.tokens;

      for (int var3 = 0; var3 < var2.length; var3++) {
         CodeLyricsBackground.Token var4 = var2[var3];
         if (var1 <= var4.endChar) {
            int var5 = Math.max(0, var1 - var4.startChar);
            return var4.xOffset + var4.prefixWidths[var5];
         }
      }

      return var0.totalWidth;
   }

   private static void ensureTokenized(MediaManager var0) {
      long var1 = var0.songSeq();
      Lyrics var3 = var0.lyrics();
      Track var4 = var0.track();
      String var5 = var4 != null && var4.title != null && !var4.title.isEmpty() ? var4.title : "";
      String var6 = var4 != null && var4.artist != null && !var4.artist.isEmpty() ? var4.artist : "";
      boolean var7 = var3 == null || var3.lines == null || var3.lines.isEmpty();
      if (var1 != cachedSongSeq
         || var3 != cachedLyricsRef
         || !var5.equals(cachedTrackTitle)
         || !var6.equals(cachedTrackArtist)
         || var7 != cachedIdleMode
         || cachedLines.length <= 0) {
         cachedSongSeq = var1;
         cachedLyricsRef = var3;
         cachedTrackTitle = var5;
         cachedTrackArtist = var6;
         cachedIdleMode = var7;
         lastActiveIdx = -1;
         String var8 = var5.isEmpty() ? "Midnight Glow" : var5;
         String var9 = var6.isEmpty() ? "Nebula" : var6;
         cachedFileName = toFileSlug(var8) + ".nebula.ts";
         cachedPlayingComment = "// Playing: " + var8 + " - " + var9 + " | LRCLIB Sync";
         if (var7) {
            cachedFuncName = var5.isEmpty() ? "ambientNightSession" : toCamelCaseIdentifier(var5, "ambientSession");
            CodeLyricsBackground.CodeLine[] var16 = buildIdleLines(var5);
            cachedLyricLineCount = var16.length;
            cachedLines = appendClosingBlock(var16);
            scrollY = 0.0F;
            pillAnchorRow = 0.0F;
            camX = 0.0F;
         } else {
            cachedFuncName = toCamelCaseIdentifier(var5, "playTrack");
            List var10 = var3.lines;
            int var11 = var10.size();
            CodeLyricsBackground.CodeLine[] var12 = new CodeLyricsBackground.CodeLine[var11];

            for (int var13 = 0; var13 < var11; var13++) {
               Lyrics.Line var14 = (Lyrics.Line)var10.get(var13);
               String var15 = var14.text == null ? "" : var14.text.trim();
               var12[var13] = tokenizeLine(var13 + 4, var15, var14.start, var14.end, var13);
            }

            cachedLyricLineCount = var11;
            cachedLines = appendClosingBlock(var12);
            scrollY = 0.0F;
            pillAnchorRow = 0.0F;
            camX = 0.0F;
         }
      }
   }

   private static CodeLyricsBackground.CodeLine[] appendClosingBlock(CodeLyricsBackground.CodeLine[] var0) {
      int var1 = var0.length;
      CodeLyricsBackground.CodeLine[] var2 = new CodeLyricsBackground.CodeLine[var1 + 2];
      System.arraycopy(var0, 0, var2, 0, var1);
      int var3 = (var1 > 0 ? var0[var1 - 1].lineNumber : 3) + 1;
      long var4 = var1 > 0 ? var0[var1 - 1].endMs : 0L;
      var2[var1] = buildClosingBraceLine(var3, var4);
      var2[var1 + 1] = buildClosingCallLine(var3 + 1, var4 + 1000L);
      return var2;
   }

   private static CodeLyricsBackground.CodeLine buildClosingBraceLine(int var0, long var1) {
      ArrayList var3 = new ArrayList(1);
      addTok(var3, "}", -5524801);
      return buildCodeLine(var0, "}", var3, var1, var1 + 500L, -5524801, true);
   }

   private static CodeLyricsBackground.CodeLine buildClosingCallLine(int var0, long var1) {
      ArrayList var3 = new ArrayList(10);
      addTok(var3, "await", -41843);
      addTok(var3, " ", -5524801);
      addTok(var3, "AudioEngine", -1720197);
      addTok(var3, ".", -5524801);
      addTok(var3, "play", -10375185);
      addTok(var3, "({ ", -5524801);
      addTok(var3, "sync", -2069387);
      addTok(var3, ": ", -5524801);
      addTok(var3, "\"realtime\"", -1720197);
      addTok(var3, " });", -5524801);
      return buildCodeLine(var0, "await AudioEngine.play({ sync: \"realtime\" });", var3, var1, var1 + 1000L, -41843, true);
   }

   private static CodeLyricsBackground.CodeLine[] buildIdleLines(String var0) {
      String[] var1 = new String[]{
         "was to get a look at your kid sister",
         "listening to the quiet sky tonight",
         "waiting for the next beat to drop",
         "drift softly across the neon lights",
         "ready whenever you press play"
      };
      CodeLyricsBackground.CodeLine[] var2 = new CodeLyricsBackground.CodeLine[var1.length];

      for (int var3 = 0; var3 < var1.length; var3++) {
         String var4 = var3 == 0 && !var0.isEmpty() ? var0 : var1[var3];
         var2[var3] = tokenizeLine(var3 + 4, var4, var3 * 3200L, (var3 + 1) * 3200L, var3);
      }

      return var2;
   }

   private static CodeLyricsBackground.CodeLine tokenizeLine(int var0, String var1, long var2, long var4, int var6) {
      ArrayList var7 = new ArrayList(10);
      extractAsciiWords(var1, TMP_WORDS);
      addTok(var7, "  ", -5524801);
      if (!var1.isEmpty() && !"♪".equals(var1) && !TMP_WORDS.isEmpty()) {
         int var13 = TMP_WORDS.size();
         if (var13 == 1) {
            String var9 = sanitizeStringLiteral(TMP_WORDS.get(0));
            addTok(var7, "echo", -10375185);
            addTok(var7, "(", -5524801);
            addTok(var7, "\"" + var9 + "\"", -1720197);
            addTok(var7, ");", -5524801);
         } else if (var13 == 2) {
            String var14 = toSafeIdent(TMP_WORDS.get(0), "pulse");
            String var10 = sanitizeStringLiteral(TMP_WORDS.get(1));
            addTok(var7, var14, -2069387);
            addTok(var7, ".", -5524801);
            addTok(var7, "emit", -10375185);
            addTok(var7, "(", -5524801);
            addTok(var7, "\"" + var10 + "\"", -1720197);
            addTok(var7, ");", -5524801);
         } else if (var13 == 3) {
            String var15 = toSafeIdent(TMP_WORDS.get(0), "line");
            String var19 = toSafeIdent(TMP_WORDS.get(1), "sync");
            String var11 = sanitizeStringLiteral(TMP_WORDS.get(2));
            addTok(var7, var15, -2069387);
            addTok(var7, ".", -5524801);
            addTok(var7, var19, -10375185);
            addTok(var7, "(", -5524801);
            addTok(var7, "\"" + var11 + "\"", -1720197);
            addTok(var7, ");", -5524801);
         } else if (var13 == 4) {
            String var16 = toSafeIdent(TMP_WORDS.get(0), "we");
            String var20 = toSafeIdent(TMP_WORDS.get(1), "keep");
            String var22 = sanitizeStringLiteral(joinSpaces(TMP_WORDS, 2, 4));
            addTok(var7, var16, -2069387);
            addTok(var7, ".", -5524801);
            addTok(var7, var20, -10375185);
            addTok(var7, "(", -5524801);
            addTok(var7, "\"" + var22 + "\"", -1720197);
            addTok(var7, ");", -5524801);
         } else {
            String var17 = toSafeIdent(TMP_WORDS.get(0), "flow");
            int var21 = var13 >= 5 ? 3 : 2;
            String var23 = joinCamel(TMP_WORDS, 1, var21);
            String var12 = sanitizeStringLiteral(joinSpaces(TMP_WORDS, var21, var13));
            addTok(var7, var17, -2069387);
            addTok(var7, ".", -5524801);
            addTok(var7, var23, -10375185);
            addTok(var7, "(", -5524801);
            addTok(var7, "\"" + var12 + "\"", -1720197);
            addTok(var7, ");", -5524801);
         }

         int var18 = var6 % 3 == 0 ? -10375185 : (var6 % 3 == 1 ? -1720197 : -2069387);
         return buildCodeLine(var0, var1, var7, var2, var4, var18, false);
      } else {
         if (!var1.isEmpty() && !"♪".equals(var1)) {
            String var8 = sanitizeStringLiteral(var1);
            addTok(var7, "echo", -10375185);
            addTok(var7, "(", -5524801);
            addTok(var7, "\"" + var8 + "\"", -1720197);
            addTok(var7, ");", -5524801);
         } else {
            addTok(var7, "await", -41843);
            addTok(var7, " ", -5524801);
            addTok(var7, "melody", -2069387);
            addTok(var7, ".", -5524801);
            addTok(var7, "breathe", -10375185);
            addTok(var7, "();", -5524801);
         }

         return buildCodeLine(var0, var1, var7, var2, var4, -10375185, false);
      }
   }

   private static CodeLyricsBackground.CodeLine buildCodeLine(
      int var0, String var1, List<CodeLyricsBackground.Token> var2, long var3, long var5, int var7, boolean var8
   ) {
      SB.setLength(0);
      int var9 = 0;
      float var10 = 0.0F;
      CodeLyricsBackground.Token[] var11 = new CodeLyricsBackground.Token[var2.size()];

      for (int var12 = 0; var12 < var2.size(); var12++) {
         CodeLyricsBackground.Token var13 = (CodeLyricsBackground.Token)var2.get(var12);
         CodeLyricsBackground.Token var14 = new CodeLyricsBackground.Token(var13.text, var13.color, var9, var10, true);
         var11[var12] = var14;
         SB.append(var14.text);
         var9 = var14.endChar;
         var10 += var14.width;
      }

      return new CodeLyricsBackground.CodeLine(var0, var1, var11, SB.toString(), var10, var3, var5, var7, var8);
   }

   private static void addTok(List<CodeLyricsBackground.Token> var0, String var1, int var2) {
      var0.add(new CodeLyricsBackground.Token(var1, var2, 0, 0.0F, false));
   }

   private static void extractAsciiWords(String var0, List<String> var1) {
      var1.clear();
      if (var0 != null && !var0.isEmpty()) {
         SB.setLength(0);

         for (int var2 = 0; var2 < var0.length(); var2++) {
            char var3 = var0.charAt(var2);
            if ((var3 < 'a' || var3 > 'z') && (var3 < 'A' || var3 > 'Z') && (var3 < '0' || var3 > '9')) {
               if ((var3 != '\'' || SB.length() <= 0) && SB.length() > 0) {
                  var1.add(SB.toString());
                  SB.setLength(0);
               }
            } else {
               SB.append(var3);
            }
         }

         if (SB.length() > 0) {
            var1.add(SB.toString());
            SB.setLength(0);
         }
      }
   }

   private static String toFileSlug(String var0) {
      String var1 = var0.replaceAll("\\s*[\\(\\[].*?[\\)\\]]", " ").trim();
      if (var1.isEmpty()) {
         var1 = var0;
      }

      ArrayList var2 = new ArrayList(6);
      extractAsciiWords(var1, var2);
      if (var2.isEmpty()) {
         return "midnight_glow";
      }

      StringBuilder var3 = new StringBuilder(28);
      int var4 = Math.min(var2.size(), 4);

      for (int var5 = 0; var5 < var4; var5++) {
         if (var3.length() > 0) {
            var3.append('_');
         }

         var3.append(((String)var2.get(var5)).toLowerCase(Locale.ROOT));
      }

      String var6 = var3.toString();
      return var6.length() > 24 ? var6.substring(0, 24) : var6;
   }

   private static String toCamelCaseIdentifier(String var0, String var1) {
      if (var0 != null && !var0.trim().isEmpty()) {
         String var2 = var0.replaceAll("\\s*[\\(\\[].*?[\\)\\]]", " ").trim();
         if (var2.isEmpty()) {
            var2 = var0;
         }

         ArrayList var3 = new ArrayList(8);
         extractAsciiWords(var2, var3);
         if (var3.isEmpty()) {
            return var1;
         }

         String var4 = joinCamel(var3, 0, Math.min(var3.size(), 5));
         if (var4.length() > 28) {
            var4 = var4.substring(0, 28);
         }

         return var4;
      } else {
         return var1;
      }
   }

   private static String joinCamel(List<String> var0, int var1, int var2) {
      StringBuilder var3 = new StringBuilder(32);

      for (int var4 = var1; var4 < var2; var4++) {
         String var5 = ((String)var0.get(var4)).toLowerCase(Locale.ROOT);
         if (!var5.isEmpty()) {
            if (var3.length() == 0) {
               if (Character.isDigit(var5.charAt(0))) {
                  var3.append('_');
               }

               var3.append(var5);
            } else {
               var3.append(Character.toUpperCase(var5.charAt(0))).append(var5.substring(1));
            }
         }
      }

      return var3.length() == 0 ? "flow" : var3.toString();
   }

   private static String joinSpaces(List<String> var0, int var1, int var2) {
      StringBuilder var3 = new StringBuilder(48);

      for (int var4 = var1; var4 < var2; var4++) {
         if (var3.length() > 0) {
            var3.append(' ');
         }

         var3.append(((String)var0.get(var4)).toLowerCase(Locale.ROOT));
      }

      return var3.toString();
   }

   private static String toSafeIdent(String var0, String var1) {
      String var2 = var0.toLowerCase(Locale.ROOT);
      if (var2.isEmpty()) {
         return var1;
      } else {
         return Character.isDigit(var2.charAt(0)) ? "_" + var2 : var2;
      }
   }

   private static String sanitizeStringLiteral(String var0) {
      if (var0 == null) {
         return "";
      }

      StringBuilder var1 = new StringBuilder(var0.length());

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         if (var3 != '"' && var3 != '\\' && !Character.isISOControl(var3)) {
            var1.append(var3);
         }
      }

      String var4 = var1.toString().trim();
      if (var4.length() > 48) {
         int var5 = var4.lastIndexOf(32, 45);
         var4 = (var5 > 18 ? var4.substring(0, var5) : var4.substring(0, 45)).trim() + "...";
      }

      return var4;
   }

   static {
      long var0 = 1592607257L;

      for (int var2 = 0; var2 < 28; var2++) {
         long var3 = var0 * 6364136223846793005L + 1442695040888963407L;
         EMBER_X[var2] = (float)(var3 >>> 16 & 65535L) / 65535.0F;
         long var4 = var3 * 6364136223846793005L + 1442695040888963407L;
         EMBER_Y[var2] = (float)(var4 >>> 16 & 65535L) / 65535.0F;
         long var5 = var4 * 6364136223846793005L + 1442695040888963407L;
         EMBER_VY[var2] = 0.02F + (float)(var5 >>> 16 & 65535L) / 65535.0F * 0.038F;
         long var6 = var5 * 6364136223846793005L + 1442695040888963407L;
         EMBER_VX[var2] = ((float)(var6 >>> 16 & 65535L) / 65535.0F - 0.5F) * 0.014F;
         long var7 = var6 * 6364136223846793005L + 1442695040888963407L;
         EMBER_SIZE[var2] = 0.95F + (float)(var7 >>> 16 & 65535L) / 65535.0F * 1.45F;
         var0 = var7 * 6364136223846793005L + 1442695040888963407L;
         EMBER_ALPHA[var2] = 0.2F + (float)(var0 >>> 16 & 65535L) / 65535.0F * 0.36F;
         EMBER_PHASE[var2] = var2 * 0.93F;
      }
   }

   private static final class CodeLine {
      final int lineNumber;
      final String lineNumStr;
      final String rawLyric;
      final String fullText;
      final CodeLyricsBackground.Token[] tokens;
      final float totalWidth;
      final long startMs;
      final long endMs;
      final int minimapColor;
      final boolean isClosing;

      CodeLine(int var1, String var2, CodeLyricsBackground.Token[] var3, String var4, float var5, long var6, long var8, int var10, boolean var11) {
         this.lineNumber = var1;
         this.lineNumStr = var1 < 10 ? "0" + var1 : Integer.toString(var1);
         this.rawLyric = var2;
         this.tokens = var3;
         this.fullText = var4;
         this.totalWidth = var5;
         this.startMs = var6;
         this.endMs = var8;
         this.minimapColor = var10;
         this.isClosing = var11;
      }
   }

   private static final class Token {
      final String text;
      final int color;
      final int startChar;
      final int endChar;
      final float xOffset;
      final float width;
      final String[] prefixes;
      final float[] prefixWidths;

      Token(String var1, int var2, int var3, float var4, boolean var5) {
         this.text = var1;
         this.color = var2;
         this.startChar = var3;
         this.endChar = var3 + var1.length();
         this.xOffset = var4;
         if (!var5) {
            this.prefixes = null;
            this.prefixWidths = null;
            this.width = 0.0F;
         } else {
            int var6 = var1.length();
            this.prefixes = new String[var6 + 1];
            this.prefixWidths = new float[var6 + 1];
            this.prefixes[0] = "";
            this.prefixWidths[0] = 0.0F;

            for (int var7 = 1; var7 <= var6; var7++) {
               String var8 = var7 == var6 ? var1 : var1.substring(0, var7);
               this.prefixes[var7] = var8;
               this.prefixWidths[var7] = Gfx.textWidth(var8, CodeLyricsBackground.CODE_FONT, 14.400001F);
            }

            this.width = this.prefixWidths[var6];
         }
      }
   }
}
