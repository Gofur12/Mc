package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.lyrics.EtherealLyricSync;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_239.class_240;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class World3DLyrics {
   private static final int LIGHT = 15728880;
   private static final int MAX_ACTIVE = 2;
   private static final float HERO_SCALE = 1.9F;
   private static final float SUB_SCALE = 1.0F;
   private static final float SINGLE_LINE_MAX_PX = 240.0F;
   private static final int FALLBACK_ACCENT = -37177;
   private static final int DARK_CONTRAST = -15726568;
   private static final long NOTE_EVERY = 1700L;
   private static final String[] NOTES = new String[]{"♪ ♫", "♫ ♪ ♬", "♪ ♫ ♪", "♬ ♪", "♫ ♪ ♫ ♪"};
   private static final List<World3DLyrics.SpatialLine> activeLines = new ArrayList<>(4);
   private static long lastSongSeq = -1L;
   private static long lastPosMs = -1L;
   private static long lastSpawnKey = Long.MIN_VALUE;
   private static float pauseFade = 1.0F;
   private static Lyrics.Line noteLine;
   private static long noteSlot = -1L;
   private static long noteSong = -1L;
   private static float waitDotsFade = 0.0F;
   private static float waitDotsProgress = 0.0F;
   private static final Quaternionf BILLBOARD_Q = new Quaternionf();
   private static final Matrix4f LINE_MAT = new Matrix4f();
   private static final Matrix4f WORD_MAT = new Matrix4f();
   private static final Matrix4f DRAW_MAT = new Matrix4f();
   private static final double[] DIR_BUF = new double[3];
   private static int cachedAccentConfig = Integer.MIN_VALUE;
   private static int cachedThemeMain;
   private static int cachedThemeA;
   private static int cachedAccentResult = -37177;
   private static class_5250 wispEmber;
   private static class_5250 wispSnow;

   private World3DLyrics() {
   }

   private static void ensureWispGlyphs() {
      if (wispEmber == null) {
         wispEmber = Fonts.text("•", "minecraft");
      }

      if (wispSnow == null) {
         wispSnow = Fonts.text("*", "minecraft");
      }
   }

   public static void onEvent(MediaManager.Event var0) {
      if (var0.type() == MediaManager.EventType.SONG || var0.type() == MediaManager.EventType.STOP) {
         clear();
      }
   }

   public static void clear() {
      activeLines.clear();
      lastSpawnKey = Long.MIN_VALUE;
      lastPosMs = -1L;
      waitDotsFade = 0.0F;
      waitDotsProgress = 0.0F;
   }

   private static float cascadeStaggerMs(int var0, float var1) {
      return var0 <= 1 ? 0.0F : Math.min(20.0F, 175.0F / (var0 - 1)) / var1;
   }

   private static float cascadeFallMs(float var0) {
      return 210.0F / var0;
   }

   private static float exitDurationMs(World3DLyrics.SpatialLine var0, NebulaConfig var1, float var2) {
      if (var1.world3dExitMode == NebulaConfig.WorldLyricExitMode.CASCADE_FALL) {
         float var3 = cascadeStaggerMs(var0.charCount, var2);
         return var3 * Math.max(0, var0.charCount - 1) + cascadeFallMs(var2);
      } else {
         return 300.0F / var2;
      }
   }

   public static void tick() {
      MediaManager var3 = MediaManager.get();
      NebulaConfig var4 = ConfigManager.get();
      Lyrics var5 = var3.lyrics();
      long var6 = var3.position();
      if (var3.songSeq() != lastSongSeq) {
         lastSongSeq = var3.songSeq();
         activeLines.clear();
         lastSpawnKey = Long.MIN_VALUE;
         lastPosMs = -1L;
         waitDotsFade = 0.0F;
         waitDotsProgress = 0.0F;
      }

      boolean var2;
      pauseFade = Anim.approach(pauseFade, (var2 = var3.isPlaybackReady()) ? 1.0F : 0.0F, var2 ? 4.0F : 1.1F);
      boolean var8 = var5 == null || var5.lines.isEmpty();
      boolean var1 = var4.musicNotes && (!var8 || var3.lyricsState() == MediaManager.LyricsState.NOT_FOUND);
      if (var3.hasPlaybackStarted() && var6 >= 0L && (!var8 || var1)) {
         if (lastPosMs >= 0L && var6 < lastPosMs - 1500L) {
            activeLines.clear();
            lastSpawnKey = Long.MIN_VALUE;
            waitDotsFade = 0.0F;
            waitDotsProgress = 0.0F;
         }

         lastPosMs = var6;
         float var10 = Math.max(0.3F, var4.animSpeed);
         boolean var11 = var4.world3dExitMode == NebulaConfig.WorldLyricExitMode.CASCADE_FALL;
         long var12 = var11 ? 0L : 280L;

         for (int var14 = activeLines.size() - 1; var14 >= 0; var14--) {
            Object var0 = activeLines.get(var14);
            if (((World3DLyrics.SpatialLine)var0).exitAt < 0L && var6 > ((World3DLyrics.SpatialLine)var0).lineEnd + var12) {
               ((World3DLyrics.SpatialLine)var0).exitAt = var6;
            }
         }

         Iterator var28 = activeLines.iterator();

         while (var28.hasNext()) {
            Object var26 = var28.next();
            float var15 = exitDurationMs((World3DLyrics.SpatialLine)var26, var4, var10);
            if (((World3DLyrics.SpatialLine)var26).exitAt >= 0L && (float)var6 > (float)((World3DLyrics.SpatialLine)var26).exitAt + var15 + 30.0F) {
               var28.remove();
            }
         }

         EtherealLyricSync.SyncState var29 = !var8 ? var5.syncStateAt(var6) : null;
         Lyrics.Line var16 = null;
         if (var29 != null && var29.activeLineIdx() >= 0 && var29.activeLineIdx() < var5.lines.size()) {
            var16 = var5.lines.get(var29.activeLineIdx());
         } else if (var29 == null && !var8) {
            var16 = var5.lastStartedBefore(var6);
         }

         boolean var17 = var3.isPlaying() && var29 != null && var29.showWaitDots();
         waitDotsProgress = var17 ? var29.waitProgress(var6) : 0.0F;
         if (var17) {
            for (World3DLyrics.SpatialLine var19 : activeLines) {
               if (var19.exitAt < 0L) {
                  var19.exitAt = var6;
               }
            }
         }

         waitDotsFade = Anim.approach(waitDotsFade, var17 && activeLines.isEmpty() ? 1.0F : 0.0F, var17 ? 5.0F : 7.0F);
         Lyrics.Line var27 = var16;
         if (!var17 && var1 && var2 && isQuiet(var5, var27, var6)) {
            var27 = getNoteLine(var6);
         }

         if (!var17 && var27 != null && (float)var6 < (float)var27.end + 650.0F && var6 - var27.start < 6000L && !var27.words.isEmpty()) {
            long var30 = var27.index >= 0 ? var27.index : -1000000L - var27.start;
            if (var30 != lastSpawnKey) {
               for (World3DLyrics.SpatialLine var23 : activeLines) {
                  if (var23.exitAt < 0L) {
                     var23.exitAt = var6;
                  }
               }

               if (var11 && !activeLines.isEmpty() && var6 - var27.start < 450L) {
                  boolean var31 = false;

                  for (World3DLyrics.SpatialLine var24 : activeLines) {
                     float var25 = exitDurationMs(var24, var4, var10);
                     if ((float)var6 < (float)var24.exitAt + var25 * 0.9F) {
                        var31 = true;
                        break;
                     }
                  }

                  if (var31) {
                     return;
                  }
               }

               while (activeLines.size() >= 2) {
                  activeLines.remove(0);
               }

               World3DLyrics.SpatialLine var32 = createSpatialLine(var27, var4, var3.songSeq());
               if (var32 != null) {
                  activeLines.add(var32);
               }

               lastSpawnKey = var30;
            }
         }
      } else {
         activeLines.clear();
         lastSpawnKey = Long.MIN_VALUE;
         waitDotsFade = Anim.approach(waitDotsFade, 0.0F, 7.0F);
         waitDotsProgress = 0.0F;
      }
   }

   private static float neonBlinkMultiplier(double var0, int var2) {
      double var3 = (var0 + var2 % 3 * 0.035) % 2.4;
      if (var3 < 2.02) {
         return 0.97F + 0.03F * (float)Math.sin(var0 * 46.0 + var2 * 0.4);
      } else if (var3 < 2.08) {
         return 0.24F;
      } else if (var3 < 2.14) {
         return 1.0F;
      } else {
         return var3 < 2.2 ? 0.34F : 1.0F;
      }
   }

   public static void renderWorld(class_4587 var0, class_4597 var1) {
      NebulaConfig var3 = ConfigManager.get();
      if (var3.enabled && var3.lyricsShown() && !Hud.hideForScreenshot && (!activeLines.isEmpty() || !(waitDotsFade < 0.02F)) && !(pauseFade < 0.01F)) {
         class_310 var4 = class_310.method_1551();
         if (var4.field_1687 != null && var4.field_1724 != null) {
            if (var1 == null) {
               var1 = var4.method_22940().method_23000();
            }

            class_4184 var5 = var4.field_1773.method_19418();
            class_243 var6 = var5.method_71156();
            class_327 var7 = var4.field_1772;
            if (var7 != null) {
               long var8 = MediaManager.get().position();
               Lyrics var10 = MediaManager.get().lyrics();
               double var11 = System.nanoTime() / 1000000L / 1000.0;
               float var13 = Math.max(0.3F, var3.animSpeed);
               float var14 = pauseFade * Hud.focusA * var3.textOpacity;
               if (!(var14 < 0.02F)) {
                  NebulaConfig.WorldLyricColorMode var15 = var3.world3dColorMode != null ? var3.world3dColorMode : NebulaConfig.WorldLyricColorMode.THEME_SYNC;
                  NebulaConfig.WorldLyricExitMode var16 = var3.world3dExitMode != null ? var3.world3dExitMode : NebulaConfig.WorldLyricExitMode.DEFAULT_FADE;
                  Themes.Theme var17 = Themes.current();
                  EtherealSweepRenderer.SweepPalette var18 = EtherealSweepRenderer.resolveWorldPalette(var17);
                  int var19 = resolveAccentColor(var3, var17);
                  if (var3.beatGlow && Hud.beat > 0.01F) {
                     var19 = Col.brighten(var19, Math.min(0.35F, Hud.beat * 0.25F));
                  }

                  int var2 = var3.world3dNeonColor != null ? var3.world3dNeonColor.argb : -16715521;
                  if (var3.beatGlow && Hud.beat > 0.01F) {
                     var2 = Col.brighten(var2, Math.min(0.3F, Hud.beat * 0.22F));
                  }

                  Matrix4f var21 = var0.method_23760().method_23761();
                  if (waitDotsFade > 0.02F && activeLines.isEmpty()) {
                     double var22 = 3.8 * Math.max(0.75, Math.min(1.35, var3.lyricsDistance));
                     Proj.dir(Proj.yaw, Proj.pitch * 0.55F, DIR_BUF);
                     double[] var24 = DIR_BUF;
                     double var25 = Proj.cx + var24[0] * var22;
                     double var27 = Proj.cy + 0.25 + var3.floatHeight * 0.35F + var24[1] * var22;
                     double var29 = Proj.cz + var24[2] * var22;
                     double var31 = var6.field_1352 - var25;
                     double var33 = var6.field_1351 - var27;
                     double var35 = var6.field_1350 - var29;
                     double var37 = Math.sqrt(var31 * var31 + var35 * var35);
                     float var39 = var37 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var31, var35);
                     float var40 = var37 < 1.0E-4 ? 0.0F : (float)Math.atan2(-var33, var37);
                     if (var40 > 0.65F) {
                        var40 = 0.65F;
                     }

                     if (var40 < -0.65F) {
                        var40 = -0.65F;
                     }

                     BILLBOARD_Q.rotationYXZ(var39, var40, 0.0F);
                     LINE_MAT.set(var21);
                     LINE_MAT.translate((float)(var25 - var6.field_1352), (float)(var27 - var6.field_1351), (float)(var29 - var6.field_1350));
                     LINE_MAT.rotate(BILLBOARD_Q);
                     EtherealSweepRenderer.drawWaitDots3D(
                        (class_4597)var1,
                        var7,
                        LINE_MAT,
                        0.026F * Math.max(0.6F, var3.lyricsScale),
                        waitDotsProgress,
                        waitDotsFade * var14,
                        var18,
                        var3.glow && !Gfx.isUltraPerf()
                     );
                  }

                  int var73 = activeLines.size();

                  for (int var23 = 0; var23 < var73; var23++) {
                     World3DLyrics.SpatialLine var77 = activeLines.get(var23);
                     float var28 = 1.0F;
                     float var78 = 0.0F;
                     float var30 = 1.0F;
                     if (var77.exitAt >= 0L && var16 == NebulaConfig.WorldLyricExitMode.DEFAULT_FADE) {
                        float var26 = 300.0F / var13;
                        float var79 = Anim.progress(var8, var77.exitAt, (float)var77.exitAt + var26);
                        if (var79 >= 1.0F) {
                           continue;
                        }

                        var28 = 1.0F - Anim.easeInOut(var79);
                        var78 = 0.22F * var77.em * Anim.easeOutCubic(var79);
                        var30 = 1.0F - 0.14F * Anim.easeInCubic(var79);
                     }

                     float var76;
                     if (!((var76 = var14 * var28) < 0.02F)) {
                        double var80 = var6.field_1352 - var77.ax;
                        double var81 = var6.field_1351 - var77.ay;
                        double var82 = var6.field_1350 - var77.az;
                        float var74;
                        float var75;
                        if (var3.world3dFollowCamera) {
                           double var83 = Math.sqrt(var80 * var80 + var82 * var82);
                           var75 = var83 < 1.0E-4 ? var77.fixedYaw : (float)Math.atan2(var80, var82);
                           var74 = var83 < 1.0E-4 ? 0.0F : (float)Math.atan2(-var81, var83);
                           if (var74 > 0.85F) {
                              var74 = 0.85F;
                           } else if (var74 < -0.85F) {
                              var74 = -0.85F;
                           }
                        } else {
                           double var84 = Math.sin(var77.fixedYaw) * var80 + Math.cos(var77.fixedYaw) * var82;
                           var75 = var84 < 0.0 ? var77.fixedYaw + (float) Math.PI : var77.fixedYaw;
                           var74 = var77.fixedPitch;
                        }

                        BILLBOARD_Q.rotationYXZ(var75, var74, 0.0F);
                        LINE_MAT.set(var21);
                        LINE_MAT.translate(
                           (float)(var77.ax - var6.field_1352), (float)(var77.ay - var6.field_1351) + var78, (float)(var77.az - var6.field_1350)
                        );
                        LINE_MAT.rotate(BILLBOARD_Q);
                        boolean var85 = (var3.world3dFoxWisps || var15 == NebulaConfig.WorldLyricColorMode.FOX_AMBER) && !Gfx.isUltraPerf();
                        if (var85 && var76 >= 0.05F) {
                           ensureWispGlyphs();
                           float var38 = Math.max(NativeAudioPlayer.get().liveAmplitude(), NativeAudioPlayer.get().liveBass());
                           float var87 = var77.em * 0.052F * (1.0F + 0.35F * var38 + 0.14F * Hud.beat);
                           float var89 = 1.0F + 0.22F * var38;

                           for (int var41 = 0; var41 < 7; var41++) {
                              float var42 = Anim.hash01(var41 * 131L + var77.lineStart);
                              double var43 = var11 * (1.1 + var42 * 0.9) + var41 * 0.8975979;
                              float var45 = (1.15F + 1.35F * var42) * var77.em * 2.2F * var89 * (float)Math.cos(var43);
                              float var46 = ((float)Math.sin(var43 * 1.4 + var42 * 3.1) * 0.68F + 0.12F) * var77.em * 1.8F * var89;
                              float var47 = (float)Math.sin(var43) * 0.28F;
                              float var48 = 0.45F + 0.55F * (float)Math.sin(var11 * 4.2 + var41 * 1.3);
                              int var49 = (var41 & 1) == 0 ? -38118 : (var41 % 3 == 0 ? -460036 : -278748);
                              int var50 = Col.alpha(var49, var76 * Math.min(1.0F, 0.5F + 0.32F * var48 + 0.28F * var38));
                              if (var50 >>> 24 >= 20) {
                                 DRAW_MAT.set(LINE_MAT);
                                 DRAW_MAT.translate(var45, var46, var47);
                                 DRAW_MAT.scale(var87, -var87, var87);
                                 class_5250 var51 = (var41 & 1) == 0 ? wispEmber : wispSnow;
                                 var7.method_27522(var51, -2.5F, -4.0F, var50, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                              }
                           }
                        }

                        int var86 = var77.charCount;
                        float var88 = var77.popDurationMs / var13;
                        float var90 = cascadeStaggerMs(var86, var13);
                        float var91 = cascadeFallMs(var13);
                        float var92 = var77.exitAt >= 0L ? (float)(var8 - var77.exitAt) : 0.0F;
                        float[] var93 = var10 != null && var77.lineIndex >= 0 && var77.lineIndex < var10.lines.size()
                           ? EtherealSweepRenderer.progressPerLineWord(var10, var10.lines.get(var77.lineIndex), var8)
                           : null;

                        for (int var44 = 0; var44 < var86; var44++) {
                           int var104 = var77.charWordIdx[var44];
                           long var52 = var77.lineIndex >= 0 ? var77.lineStart + Math.min(var44, 14) * 14L : var77.charRevealAt[var44];
                           float var54 = Anim.progress(var8, var52, (float)var52 + var88);
                           if (!(var54 <= 0.0F)) {
                              float var55 = 1.0F;
                              float var56 = 0.0F;
                              float var57 = 1.0F;
                              if (var77.exitAt >= 0L && var16 == NebulaConfig.WorldLyricExitMode.CASCADE_FALL) {
                                 float var102 = Anim.clamp01((var92 - var44 * var90) / var91);
                                 if (var102 >= 1.0F) {
                                    continue;
                                 }

                                 var55 = 1.0F - Anim.easeInCubic(var102);
                                 var56 = -1.15F * var77.em * (var102 * var102);
                                 var57 = 1.0F - 0.12F * var102;
                              }

                              float var101;
                              float var103;
                              if (!((var103 = var76 * Anim.easeOutCubic(var54) * var55) < 0.02F)
                                 && !(
                                    (var101 = var77.em * var77.wordScale[var104] * ((0.42F + 0.58F * Anim.easeOutBack(var54)) * var30 * var57) / var77.fontH)
                                       <= 1.0E-5F
                                 )) {
                                 float var58;
                                 if (var77.exitAt >= 0L || var77.lineIndex < 0) {
                                    var58 = 1.0F;
                                 } else if (var93 != null && var104 < var93.length) {
                                    var58 = var93[var104];
                                 } else {
                                    long var59 = var77.revealAt[var104];
                                    long var61 = var104 + 1 < var77.wordCount ? var77.revealAt[var104 + 1] : var77.lineEnd;
                                    var58 = EtherealLyricSync.clamp01((float)(var8 - var59) / (float)Math.max(60L, var61 - var59));
                                 }

                                 int var105 = var104 < var77.wordCharCounts.length ? Math.max(1, var77.wordCharCounts[var104]) : 1;
                                 int var60 = var44 < var77.charIdxInWord.length ? var77.charIdxInWord[var44] : 0;
                                 float var106 = var58 <= 0.002F ? 0.0F : (var58 >= 0.995F ? 1.0F : EtherealLyricSync.clamp01(var58 * var105 - var60));
                                 WORD_MAT.set(LINE_MAT);
                                 WORD_MAT.translate(var77.wordX[var104], var77.wordY[var104] + var56, 0.0F);
                                 WORD_MAT.scale(var101, -var101, var101);
                                 float var62 = -var77.wordRawW[var104] * 0.5F + var77.charRelX[var44];
                                 float var63 = -var77.fontH * 0.5F + var77.fontH * var77.yShift;
                                 float var64 = var77.fontH * 0.068F;
                                 class_5250 var65 = var77.charTexts[var44];
                                 if (var106 <= 0.002F) {
                                    int var66 = Col.alpha(-15726568, var103 * 0.36F);
                                    if (var66 >>> 24 >= 20) {
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.18F);
                                       var7.method_27522(
                                          var65,
                                          var62 + var64 * 1.1F,
                                          var63 + var64 * 1.15F,
                                          var66,
                                          false,
                                          DRAW_MAT,
                                          (class_4597)var1,
                                          class_6415.field_33993,
                                          0,
                                          15728880
                                       );
                                    }

                                    int var67 = Col.alpha(var18.unsungArgb(), var103);
                                    if (var67 >>> 24 >= 20) {
                                       DRAW_MAT.set(WORD_MAT);
                                       var7.method_27522(var65, var62, var63, var67, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                    }
                                 } else {
                                    int var107 = Col.alpha(-15726568, var103 * (0.38F + 0.47F * var106));
                                    if (var107 >>> 24 >= 24) {
                                       DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.18F);
                                       var7.method_27522(
                                          var65,
                                          var62 + var64 * 1.15F,
                                          var63 + var64 * 1.25F,
                                          var107,
                                          false,
                                          DRAW_MAT,
                                          (class_4597)var1,
                                          class_6415.field_33993,
                                          0,
                                          15728880
                                       );
                                    }

                                    if (var15 == NebulaConfig.WorldLyricColorMode.RAINBOW) {
                                       float var68 = (float)((var11 * 0.42 - var44 * 0.055) % 1.0);
                                       if (var68 < 0.0F) {
                                          var68++;
                                       }

                                       int var108 = Col.hsv(var68, 0.88F, 1.0F);
                                       int var69 = Col.lerp(var18.unsungArgb(), var108, var106);
                                       int var98;
                                       if ((var98 = Col.alpha(var108, var103 * 0.55F * var106)) >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                          var7.method_27522(
                                             var65,
                                             var62 - var64 * 0.45F,
                                             var63 - var64 * 0.45F,
                                             var98,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       int var95;
                                       if ((var95 = Col.alpha(var69, var103)) >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var7.method_27522(var65, var62, var63, var95, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                       }
                                    } else if (var15 == NebulaConfig.WorldLyricColorMode.NEON_BLINK) {
                                       float var109 = neonBlinkMultiplier(var11, var44);
                                       int var113 = Col.alpha(var2, var103 * 0.42F * var109 * var106);
                                       if (var113 >>> 24 >= 20) {
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                          var7.method_27522(
                                             var65,
                                             var62 - var64 * 0.65F,
                                             var63 - var64 * 0.65F,
                                             var113,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                          var7.method_27522(
                                             var65,
                                             var62 + var64 * 0.65F,
                                             var63 + var64 * 0.65F,
                                             var113,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       int var99 = Col.lerp(var18.unsungArgb(), Col.lerp(var2, -1, 0.45F * var109), var106);
                                       int var96;
                                       if ((var96 = Col.alpha(var99, var103 * (0.28F + 0.72F * var109))) >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var7.method_27522(var65, var62, var63, var96, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                       }
                                    } else if (var15 == NebulaConfig.WorldLyricColorMode.NEON_PULSE) {
                                       float var114 = 0.5F + 0.5F * (float)Math.sin(var11 * 2.8 - var44 * 0.08);
                                       float var117 = 0.45F + 0.55F * var114;
                                       int var100 = Col.alpha(var2, var103 * 0.46F * var117 * var106);
                                       if (var100 >>> 24 >= 20) {
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                          var7.method_27522(
                                             var65,
                                             var62 - var64 * 0.6F,
                                             var63 - var64 * 0.6F,
                                             var100,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                          var7.method_27522(
                                             var65,
                                             var62 + var64 * 0.6F,
                                             var63 + var64 * 0.6F,
                                             var100,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       int var97 = Col.lerp(var18.unsungArgb(), Col.lerp(var2, -1, 0.38F * var114), var106);
                                       int var110;
                                       if ((var110 = Col.alpha(var97, var103 * var117)) >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var7.method_27522(var65, var62, var63, var110, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                       }
                                    } else if (var15 == NebulaConfig.WorldLyricColorMode.FOX_AMBER) {
                                       float var111 = Math.max(NativeAudioPlayer.get().liveAmplitude(), NativeAudioPlayer.get().liveBass());
                                       float var115 = Math.min(1.0F, 0.25F + 0.4F * Hud.beat + 0.6F * var111);
                                       float var118 = 0.5F + 0.5F * (float)Math.sin(var11 * 2.6 - var44 * 0.28);
                                       int var70 = var118 < 0.55F
                                          ? Col.lerp(-38118, -278748, var118 / 0.55F)
                                          : Col.lerp(-278748, -460036, (var118 - 0.55F) / 0.45F);
                                       int var71 = Col.alpha(Col.lerp(-38118, -460036, var115 * 0.55F), var103 * (0.48F + 0.36F * var115) * var106);
                                       if (var71 >>> 24 >= 20) {
                                          float var72 = 0.65F + 0.45F * var115;
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                          var7.method_27522(
                                             var65,
                                             var62 - var64 * var72,
                                             var63 - var64 * var72,
                                             var71,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                          var7.method_27522(
                                             var65,
                                             var62 + var64 * var72,
                                             var63 + var64 * var72,
                                             var71,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       int var120 = Col.alpha(Col.lerp(var18.unsungArgb(), var70, var106), var103);
                                       if (var120 >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var7.method_27522(var65, var62, var63, var120, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                       }
                                    } else {
                                       int var112 = var3.accentColor != 0 ? var19 : var18.glowRgb();
                                       int var116 = Col.alpha(var112, var103 * 0.88F * var106);
                                       if (var116 >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
                                          var7.method_27522(
                                             var65,
                                             var62 - var64 * 0.55F,
                                             var63 - var64 * 0.55F,
                                             var116,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                          DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                          var7.method_27522(
                                             var65,
                                             var62 + var64 * 0.7F,
                                             var63 + var64 * 0.75F,
                                             var116,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }

                                       int var119 = var3.accentColor != 0 ? -1 : Col.lerp(var18.activeArgb(), var18.sweepLeadArgb(), 0.35F);
                                       int var94;
                                       if ((var94 = Col.alpha(Col.lerp(var18.unsungArgb(), var119, var106), var103)) >>> 24 >= 24) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var7.method_27522(var65, var62, var63, var94, false, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var1 instanceof class_4598) {
                     ((class_4598)var1).method_22993();
                  }
               }
            }
         }
      }
   }

   static World3DLyrics.SpatialLine createSpatialLine(Lyrics.Line var0, NebulaConfig var1, long var2) {
      class_310 var6 = class_310.method_1551();
      double var7 = Proj.cx;
      double var9 = Proj.cy - 1.62;
      double var11 = Proj.cz;
      if (var6 != null && var6.field_1724 != null) {
         class_243 var13 = var6.field_1724.method_30950(1.0F);
         var7 = var13.field_1352;
         var9 = var13.field_1351;
         var11 = var13.field_1350;
      }

      long var42 = var0.index * 7919L + var2 * 104729L;
      float var15 = Anim.hash01(var42 * 31L + 7L);
      float var16 = Anim.hash01(var42 * 31L + 13L);
      float var17 = Anim.hash01(var42 * 31L + 29L);
      double var18 = 3.5 + var15 * 1.5;
      if (var1.lyricsDistance != 1.0F) {
         double var20 = var18 * Math.max(0.75F, Math.min(1.35F, var1.lyricsDistance));
         var18 = Math.max(3.5, Math.min(5.0, var20));
      }

      float var43 = Proj.yaw;
      double var21 = Math.toRadians(var43);
      double var23 = -Math.sin(var21);
      double var25 = Math.cos(var21);
      double var27 = -var25;
      double var29 = var23;
      double var31 = var1.randomPosition ? (var17 - 0.5) * 0.55 : 0.0;
      double var33 = var9 + 1.85 + var16 * 0.6;
      if (var6 != null && var6.field_1687 != null && var6.field_1724 != null) {
         double var35 = rayClearance(var6, var7, var33, var11, var23, var25, var18 + 0.5);
         if (var35 < var18 + 0.25) {
            var18 = Math.max(2.0, var35 - 0.45);
         }
      }

      double var4 = var7 + var23 * var18 + var27 * var31;
      double var44 = var11 + var25 * var18 + var29 * var31;
      double var37 = var7 - var4;
      double var39 = var11 - var44;
      float var41 = Math.abs(var37) < 1.0E-4 && Math.abs(var39) < 1.0E-4 ? (float)(var21 + Math.PI) : (float)Math.atan2(var37, var39);
      return new World3DLyrics.SpatialLine(var0, var1, var4, var33, var44, var41, 0.0F);
   }

   private static double rayClearance(class_310 var0, double var1, double var3, double var5, double var7, double var9, double var11) {
      try {
         class_243 var13 = new class_243(var1, var3, var5);
         class_243 var14 = new class_243(var1 + var7 * var11, var3, var5 + var9 * var11);
         class_3965 var15 = var0.field_1687.method_17742(new class_3959(var13, var14, class_3960.field_23142, class_242.field_1348, var0.field_1724));
         if (var15 != null && var15.method_17783() == class_240.field_1332) {
            return var15.method_17784().method_1022(var13);
         }
      } catch (Throwable var16) {
      }

      return var11;
   }

   static int resolveAccentColor(NebulaConfig var0, Themes.Theme var1) {
      int var2 = var1 != null ? var1.main() : 0;
      int var3 = var1 != null ? var1.a() : 0;
      if (var0.accentColor == cachedAccentConfig && var2 == cachedThemeMain && var3 == cachedThemeA) {
         return cachedAccentResult;
      }

      int var4 = 0;
      if (var0.accentColor != 0) {
         var4 = var0.accentColor | 0xFF000000;
      } else if (var1 != null) {
         int var5 = var3 | 0xFF000000;
         int var6 = var2 | 0xFF000000;
         float[] var7 = Col.toHsv(var5);
         float[] var8 = Col.toHsv(var6);
         if (var7[1] >= 0.25F && var7[2] >= 0.35F) {
            var4 = var7[2] < 0.72F ? Col.brighten(var5, 0.35F) : var5;
         } else if (var8[1] >= 0.25F && var8[2] >= 0.45F) {
            var4 = var8[2] < 0.75F ? Col.brighten(var6, 0.3F) : var6;
         }
      }

      int var10;
      if (var4 == 0) {
         var10 = -37177;
      } else {
         float[] var11 = Col.toHsv(var4);
         if (var11[1] < 0.2F) {
            var10 = -37177;
         } else {
            if (var11[2] < 0.7F) {
               var4 = Col.brighten(var4, 0.4F);
            }

            var10 = var4 | 0xFF000000;
         }
      }

      cachedAccentConfig = var0.accentColor;
      cachedThemeMain = var2;
      cachedThemeA = var3;
      cachedAccentResult = var10;
      return var10;
   }

   private static boolean isQuiet(Lyrics var0, Lyrics.Line var1, long var2) {
      if (var1 != null && var1.index >= 0 && var2 <= var1.end + 1200L) {
         return false;
      }

      if (var0 != null) {
         for (Lyrics.Line var5 : var0.lines) {
            if (var5.start > var2) {
               return var5.start - var2 > 2600L;
            }
         }
      }

      return true;
   }

   private static Lyrics.Line getNoteLine(long var0) {
      long var2 = var0 / 1700L;
      if (var2 != noteSlot || noteSong != lastSongSeq || noteLine == null) {
         noteSlot = var2;
         noteSong = lastSongSeq;
         long var4 = var2 * 1700L;
         noteLine = Lyrics.Line.notes(-1 - (int)(var2 % 100000L), NOTES[(int)(var2 % NOTES.length)], var4, var4 + 2900L);
      }

      return noteLine;
   }

   static final class SpatialLine {
      final double ax;
      final double ay;
      final double az;
      final float fixedYaw;
      final float fixedPitch;
      final float em;
      final float fontH;
      final float yShift;
      final long lineStart;
      final long lineEnd;
      final float popDurationMs;
      final int wordCount;
      final class_5250[] wordTexts;
      final float[] wordRawW;
      final float[] wordScale;
      final float[] wordX;
      final float[] wordY;
      final long[] revealAt;
      final int charCount;
      final class_5250[] charTexts;
      final int[] charWordIdx;
      final float[] charRelX;
      final long[] charRevealAt;
      final int lineIndex;
      final int[] charIdxInWord;
      final int[] wordCharCounts;
      long exitAt = -1L;

      SpatialLine(Lyrics.Line var1, NebulaConfig var2, double var3, double var5, double var7, float var9, float var10) {
         this.lineIndex = var1.index;
         this.ax = var3;
         this.ay = var5;
         this.az = var7;
         this.fixedYaw = var9;
         this.fixedPitch = var10;
         this.lineStart = var1.start;
         long var15 = var1.end > var1.start ? var1.end : var1.guessedEnd();
         this.lineEnd = Math.max(this.lineStart + 260L, var15);
         long var17 = Math.max(260L, this.lineEnd - this.lineStart);
         this.popDurationMs = Math.max(75.0F, Math.min(200.0F, (float)var17 * 0.36F));
         String var19 = var1.index < 0 ? "minecraft" : var2.font;
         this.fontH = Math.max(1.0F, Fonts.height(var19));
         this.yShift = Fonts.yShift(var19, var2.allCaps);
         this.em = 0.25F * Math.max(0.4F, Math.min(2.5F, var2.lyricsScale));
         int var14;
         this.wordCount = var14 = var1.words.size();
         this.wordTexts = new class_5250[var14];
         this.wordRawW = new float[var14];
         this.wordScale = new float[var14];
         this.wordX = new float[var14];
         this.wordY = new float[var14];
         this.revealAt = new long[var14];
         this.wordCharCounts = new int[var14];
         class_310 var20 = class_310.method_1551();
         class_327 var21 = var20 != null ? var20.field_1772 : null;
         float var22 = Math.max(0.24F, var21 != null ? Fonts.unitWidth(" ", var19, var21) : 0.32F);
         float var23 = var22 * this.em;
         boolean var24 = Fonts.isRtl(var1.text);
         boolean var25 = var2.world3dLayout == NebulaConfig.WorldLyricLayout.SINGLE_LINE;
         String[] var26 = new String[var14];
         float[] var27 = new float[var14];
         float[] var28 = new float[var14];
         long var29 = Math.max(120L, (long)(var17 * 0.8));

         for (int var13 = 0; var13 < var14; var13++) {
            Lyrics.Word var32 = var1.words.get(var13);
            String var31;
            var26[var13] = var31 = Lyrics.show(var32.text);
            this.wordTexts[var13] = Fonts.text(var31, var19);
            float var12;
            var27[var13] = var12 = var21 != null ? Fonts.unitWidth(var31, var19, var21) : Math.max(0.5F, var31.length() * 0.55F);
            this.wordRawW[var13] = var12 * this.fontH;
            this.revealAt[var13] = var14 <= 1 ? this.lineStart : this.lineStart + var29 * var13 / var14;
         }

         if (var25) {
            float var48 = 16.0F / this.fontH;
            float var55 = 0.0F;

            for (int var33 = 0; var33 < var14; var33++) {
               var55 += this.wordRawW[var33] * var48;
               if (var33 > 0) {
                  var55 += var22 * 16.0F;
               }
            }

            float var58 = var55 > 240.0F ? Math.max(0.32F, 240.0F / var55) : 1.0F;
            float var45 = 0.0F;

            for (int var34 = 0; var34 < var14; var34++) {
               this.wordScale[var34] = var58;
               var28[var34] = var27[var34] * var58 * this.em;
               var45 += var28[var34];
               if (var34 > 0) {
                  var45 += var23 * var58;
               }
            }

            float var62 = -var45 * 0.5F;

            for (int var11 = 0; var11 < var14; var11++) {
               float var35 = var62 + var28[var11] * 0.5F;
               this.wordX[var11] = var24 ? -var35 : var35;
               this.wordY[var11] = 0.0F;
               var62 += var28[var11] + var23 * var58;
            }
         } else {
            for (int var47 = 0; var47 < var14; var47++) {
               float var49;
               this.wordScale[var47] = var49 = var47 == 0 ? 1.9F : 1.0F;
               var28[var47] = var27[var47] * var49 * this.em;
            }

            if (var14 == 1) {
               this.wordX[0] = 0.0F;
               this.wordY[0] = 0.0F;
            } else {
               this.wordX[0] = 0.0F;
               this.wordY[0] = 0.62F * this.em;
               float var56 = 7.6F * this.em;
               ArrayList var59 = new ArrayList(2);
               int var63 = 1;
               float var46 = 0.0F;

               for (int var50 = 1; var50 < var14; var50++) {
                  float var66 = var28[var50] + (var50 > var63 ? var23 : 0.0F);
                  if (var50 > var63 && var46 + var66 > var56) {
                     var59.add(new int[]{var63, var50});
                     var63 = var50;
                     var46 = var28[var50];
                  } else {
                     var46 += var66;
                  }
               }

               var59.add(new int[]{var63, var14});
               int var51 = var59.size();

               for (int var43 = 0; var43 < var51; var43++) {
                  int[] var67 = (int[])var59.get(var43);
                  int var36 = var67[0];
                  int var37 = var67[1];
                  float var38 = 0.0F;

                  for (int var39 = var36; var39 < var37; var39++) {
                     var38 += var28[var39] + (var39 > var36 ? var23 : 0.0F);
                  }

                  float var72 = -var38 * 0.5F;
                  float var40 = var51 == 1 ? -0.62F * this.em : (-0.5F - var43 * 0.96F) * this.em;

                  for (int var41 = var36; var41 < var37; var41++) {
                     float var42 = var72 + var28[var41] * 0.5F;
                     this.wordX[var41] = var24 ? -var42 : var42;
                     this.wordY[var41] = var40;
                     var72 += var28[var41] + var23;
                  }
               }
            }
         }

         if (var24) {
            this.charCount = var14;
            this.charTexts = new class_5250[var14];
            this.charWordIdx = new int[var14];
            this.charRelX = new float[var14];
            this.charRevealAt = new long[var14];
            this.charIdxInWord = new int[var14];

            for (int var52 = 0; var52 < var14; var52++) {
               this.charTexts[var52] = this.wordTexts[var52];
               this.charWordIdx[var52] = var52;
               this.charRelX[var52] = 0.0F;
               this.charRevealAt[var52] = this.revealAt[var52];
               this.charIdxInWord[var52] = 0;
               this.wordCharCounts[var52] = 1;
            }
         } else {
            int var57 = 0;

            for (int var53 = 0; var53 < var14; var53++) {
               String var60 = var26[var53];
               int var64 = var60.isEmpty() ? 0 : var60.codePointCount(0, var60.length());
               this.wordCharCounts[var53] = Math.max(1, var64);
               var57 += var64;
            }

            this.charCount = var57;
            this.charTexts = new class_5250[var57];
            this.charWordIdx = new int[var57];
            this.charRelX = new float[var57];
            this.charRevealAt = new long[var57];
            this.charIdxInWord = new int[var57];
            int var54 = 0;

            for (int var61 = 0; var61 < var14; var61++) {
               String var65 = var26[var61];
               int var68 = 0;
               int var69 = 0;

               while (var68 < var65.length()) {
                  int var44 = var65.codePointAt(var68);
                  int var70 = var68 + Character.charCount(var44);
                  String var71 = var65.substring(var68, var70);
                  float var73 = var68 == 0
                     ? 0.0F
                     : (var21 != null ? Fonts.unitWidth(var65.substring(0, var68), var19, var21) * this.fontH : var68 * 0.55F * this.fontH);
                  this.charTexts[var54] = Fonts.text(var71, var19);
                  this.charWordIdx[var54] = var61;
                  this.charRelX[var54] = var73;
                  this.charRevealAt[var54] = this.revealAt[var61];
                  this.charIdxInWord[var54] = var69++;
                  var54++;
                  var68 = var70;
               }
            }
         }
      }
   }
}
