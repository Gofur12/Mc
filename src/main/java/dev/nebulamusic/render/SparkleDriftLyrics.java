package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.Track;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_124;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class SparkleDriftLyrics {
   private static final int LIGHT = 15728880;
   private static final int MAX_ACTIVE_LINES = 3;
   private static final int MAX_PARTICLES = 32;
   private static final int MAX_CACHE = 512;
   private static final int CYAN_HIGHLIGHT = -10690074;
   private static final int PURE_WHITE = -1;
   private static final int SHADOW_CONTRAST = -16379880;
   private static final float BASE_DIST_M = 3.85F;
   private static final float MAX_WRAP_EM = 132.0F;
   private static final float[] SLOT_RIGHT = new float[]{0.96F, -1.0F, 1.0F, -0.96F};
   private static final float[] SLOT_UP = new float[]{-0.48F, 0.56F, 0.52F, -0.52F};
   private static final float[] SLOT_DEPTH = new float[]{0.0F, 0.14F, -0.08F, 0.1F};
   private static final float[] SLOT_ROLL_DEG = new float[]{-2.2F, 2.5F, -1.8F, 2.3F};
   private static final float[] SLOT_INWARD_YAW_DEG = new float[]{-7.5F, 7.5F, -7.0F, 7.0F};
   private static final float[] SLOT_ROLL_RAD = new float[4];
   private static final float[] SLOT_INWARD_YAW_RAD = new float[4];
   private static final class_5250 STAR_GLYPH = class_2561.method_43470("✦").method_27692(class_124.field_1067);
   private static final class_5250 PLUS_GLYPH = class_2561.method_43470("+").method_27692(class_124.field_1067);
   private static final Map<String, Map<String, class_5250>> BI_TEXT_CACHE = new HashMap<>(8);
   private static final Map<String, Map<String, Float>> BI_WIDTH_CACHE = new HashMap<>(8);
   private static final SparkleDriftLyrics.DriftLine[] LINE_POOL = new SparkleDriftLyrics.DriftLine[3];
   private static final SparkleDriftLyrics.DriftLine[] ORDERED_LINES = new SparkleDriftLyrics.DriftLine[3];
   private static int activeLineCount = 0;
   private static final SparkleDriftLyrics.StarParticle[] PARTICLES = new SparkleDriftLyrics.StarParticle[32];
   private static int particleCursor = 0;
   private static long lastSongSeq = -1L;
   private static long lastSpawnKey = Long.MIN_VALUE;
   private static long lastPosMs = -1L;
   private static long lastTickFrameId = -1L;
   private static int slotCounter = 0;
   private static float pauseFade = 0.0F;
   private static String activeFontId = "";
   private static boolean activeAllCaps = true;
   private static boolean horizonInit = false;
   private static double horizonX = 0.0;
   private static double horizonY = 0.0;
   private static double horizonZ = 0.0;
   private static float horizonYawDeg = 0.0F;
   private static float horizonPitchDeg = 0.0F;
   private static String introTrackKey = "";
   private static String introTitleRaw = "";
   private static String introArtistRaw = "";
   private static class_5250 introTitleText = null;
   private static class_5250 introArtistText = null;
   private static float introTitleW = 0.0F;
   private static float introArtistW = 0.0F;
   private static float introFontH = 16.0F;
   private static float introYShift = 0.35F;
   private static long introEndMs = 0L;
   private static long introNextSparkMs = 0L;
   private static float introAlpha = 0.0F;
   private static float introDriftUp = 0.0F;
   private static final Quaternionf BILLBOARD_Q = new Quaternionf();
   private static final Matrix4f LINE_MAT = new Matrix4f();
   private static final Matrix4f CHAR_MAT = new Matrix4f();
   private static final Matrix4f DRAW_MAT = new Matrix4f();

   private SparkleDriftLyrics() {
   }

   public static void onEvent(MediaManager.Event var0) {
      if (var0 != null && (var0.type() == MediaManager.EventType.SONG || var0.type() == MediaManager.EventType.STOP)) {
         clear();
      }
   }

   public static void clear() {
      for (int var0 = 0; var0 < 3; var0++) {
         LINE_POOL[var0].active = false;
         ORDERED_LINES[var0] = null;
      }

      activeLineCount = 0;
      lastSpawnKey = Long.MIN_VALUE;
      lastPosMs = -1L;
      horizonInit = false;
      introTrackKey = "";
      introTitleText = null;
      introArtistText = null;
      introAlpha = 0.0F;
      introDriftUp = 0.0F;
      introEndMs = 0L;
      introNextSparkMs = 0L;

      for (int var1 = 0; var1 < 32; var1++) {
         PARTICLES[var1].active = false;
      }
   }

   public static void clearFontCaches() {
      synchronized (BI_TEXT_CACHE) {
         BI_TEXT_CACHE.clear();
      }

      synchronized (BI_WIDTH_CACHE) {
         BI_WIDTH_CACHE.clear();
      }
   }

   private static <V> Map<String, V> newLruMap() {
      return new LinkedHashMap<String, V>(128, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, V> var1) {
            return this.size() > 512;
         }
      };
   }

   private static class_5250 boldItalicText(String var0, String var1) {
      if (var0 == null) {
         var0 = "";
      }

      String var2 = var1 == null ? "minecraft" : var1;
      synchronized (BI_TEXT_CACHE) {
         Map var4 = BI_TEXT_CACHE.get(var2);
         if (var4 != null) {
            class_5250 var5 = (class_5250)var4.get(var0);
            if (var5 != null) {
               return var5;
            }
         } else {
            var4 = newLruMap();
            BI_TEXT_CACHE.put(var2, var4);
         }

         class_2583 var9 = Fonts.style(var1);
         class_5250 var6 = class_2561.method_43470(var0).method_27696(var9).method_27692(class_124.field_1067).method_27692(class_124.field_1056);
         var4.put(var0, var6);
         return var6;
      }
   }

   private static float boldItalicUnitWidth(String var0, String var1, class_327 var2) {
      if (var0 != null && !var0.isEmpty()) {
         String var3 = var1 == null ? "minecraft" : var1;
         synchronized (BI_WIDTH_CACHE) {
            Map var5 = BI_WIDTH_CACHE.get(var3);
            if (var5 != null) {
               Float var6 = (Float)var5.get(var0);
               if (var6 != null) {
                  return var6;
               }
            }
         }

         float var11 = var2 != null ? var2.method_27527().method_27488(boldItalicText(var0, var1)) : var0.length() * 6.0F;
         float var12 = var11 / Math.max(1.0F, Fonts.height(var1));
         synchronized (BI_WIDTH_CACHE) {
            Map var7 = BI_WIDTH_CACHE.get(var3);
            if (var7 == null) {
               var7 = newLruMap();
               BI_WIDTH_CACHE.put(var3, var7);
            }

            var7.put(var0, var12);
            return var12;
         }
      } else {
         return 0.0F;
      }
   }

   public static void tick() {
      if (lastTickFrameId != Anim.frameId()) {
         lastTickFrameId = Anim.frameId();
         NebulaConfig var0 = ConfigManager.get();
         MediaManager var1 = MediaManager.get();
         if (var0 != null && var1 != null && var0.enabled && var0.lyricsShown() && var0.lyricsStyle == NebulaConfig.LyricsStyle.SPARKLE_DRIFT) {
            if (var1.songSeq() != lastSongSeq) {
               lastSongSeq = var1.songSeq();
               clear();
            }

            String var2 = resolveFont(var0);
            boolean var3 = var0.allCaps;
            if (!Objects.equals(activeFontId, var2) || activeAllCaps != var3) {
               activeFontId = var2;
               activeAllCaps = var3;
               clearFontCaches();
               introTrackKey = "";
            }

            float var4 = Anim.dt();
            updateHorizonFrame(var0, var4);
            updateParticles(var4);
            boolean var5 = var1.isPlaybackReady();
            boolean var6 = var1.isPlaying() && var1.hasPlaybackStarted();
            long var7 = var1.position();
            Lyrics var9 = var1.lyrics();
            Track var10 = var1.track();
            pauseFade = Anim.approach(pauseFade, var5 ? 1.0F : 0.0F, var5 ? 4.5F : 2.0F);
            if (var1.hasPlaybackStarted() && var7 >= 0L) {
               if (lastPosMs >= 0L && var7 < lastPosMs - 1500L) {
                  deactivateAllLines();
                  lastSpawnKey = Long.MIN_VALUE;
               }

               lastPosMs = var7;
               class_310 var11 = class_310.method_1551();
               class_327 var12 = var11 != null ? var11.field_1772 : null;
               if (var10 != null && !var10.isEmpty()) {
                  String var13 = var10.key() + "|" + (var9 != null && !var9.lines.isEmpty() ? var9.lines.get(0).start : -1L);
                  if (!Objects.equals(introTrackKey, var13)) {
                     introTrackKey = var13;
                     prepareIntroCard(var10, var9, var2, var3, var12);
                  }
               } else {
                  introTitleText = null;
                  introArtistText = null;
               }

               if (introTitleText != null && var7 >= 0L && var7 < introEndMs && var5) {
                  float var21 = Anim.clamp01((float)var7 / 320.0F);
                  float var14 = Math.max(400.0F, (float)introEndMs - 520.0F);
                  float var15 = var7 > (long)var14
                     ? 1.0F - Anim.easeInOut(Anim.clamp01(((float)var7 - var14) / Math.max(120.0F, (float)introEndMs - var14)))
                     : 1.0F;
                  introAlpha = var21 * var15;
                  introDriftUp = var7 > (long)var14
                     ? 0.24F * Anim.easeOutCubic(Anim.clamp01(((float)var7 - var14) / Math.max(120.0F, (float)introEndMs - var14)))
                     : 0.0F;
                  if (var7 >= introNextSparkMs && introAlpha > 0.35F) {
                     introNextSparkMs = var7 + 240L;
                     emitIntroSparkle(var0);
                  }
               } else {
                  introAlpha = Anim.approach(introAlpha, 0.0F, 6.0F);
               }

               float var22 = Math.max(0.4F, var0.animSpeed);
               float var23 = 0.92F / var22;

               for (int var24 = activeLineCount - 1; var24 >= 0; var24--) {
                  SparkleDriftLyrics.DriftLine var16 = ORDERED_LINES[var24];
                  if (var16 != null && var16.active) {
                     var16.age += var4;
                     if (!var16.exiting) {
                        if (var16.lingerWait > 0.0F) {
                           var16.lingerWait -= var4;
                           if (var16.lingerWait <= 0.0F) {
                              var16.exiting = true;
                              var16.exitAge = 0.0F;
                           }
                        } else if (!var6 || var7 > var16.lineEndMs + 550L) {
                           var16.exiting = true;
                           var16.exitAge = 0.0F;
                        }
                     } else {
                        var16.exitAge = var16.exitAge + var4 * (var16.acceleratedExit ? 1.55F : 1.0F);
                        float var17 = Anim.clamp01(var16.exitAge / var23);
                        var16.driftY = 0.44F * Anim.easeOutCubic(var17);
                        if (var17 >= 1.0F) {
                           var16.active = false;
                           removeOrderedAt(var24);
                           continue;
                        }
                     }

                     emitLineSparkles(var16, var7, var0);
                  } else {
                     removeOrderedAt(var24);
                  }
               }

               boolean var25 = var9 != null && !var9.lines.isEmpty();
               Lyrics.Line var26 = var25 ? var9.lastStartedBefore(var7) : null;
               if (var6 && var26 != null && !var26.words.isEmpty() && var7 <= var26.end + 480L && var7 - var26.start < 7500L) {
                  long var27 = var26.index >= 0 ? var26.index : -1000000L - var26.start;
                  if (var27 != lastSpawnKey) {
                     for (int var19 = 0; var19 < activeLineCount; var19++) {
                        SparkleDriftLyrics.DriftLine var20 = ORDERED_LINES[var19];
                        if (var20 != null && var20.active) {
                           if (!var20.exiting && var20.lingerWait <= 0.0F) {
                              var20.lingerWait = 0.36F / var22;
                           } else if (var20.exiting) {
                              var20.acceleratedExit = true;
                           }
                        }
                     }

                     for (; activeLineCount >= 3; removeOrderedAt(0)) {
                        SparkleDriftLyrics.DriftLine var28 = ORDERED_LINES[0];
                        if (var28 != null) {
                           var28.active = false;
                        }
                     }

                     SparkleDriftLyrics.DriftLine var29 = acquireLineSlot();
                     int var30 = slotCounter++ & 3;
                     if (populateLine(var29, var26, var30, var0, var2, var12)) {
                        ORDERED_LINES[activeLineCount++] = var29;
                     }

                     lastSpawnKey = var27;
                  }
               }
            } else {
               deactivateAllLines();
               introAlpha = Anim.approach(introAlpha, 0.0F, 4.0F);
            }
         } else {
            clear();
         }
      }
   }

   public static void renderWorld(class_4587 var0, class_4597 var1) {
      NebulaConfig var2 = ConfigManager.get();
      if (var2 != null && var2.enabled && var2.lyricsShown() && var2.lyricsStyle == NebulaConfig.LyricsStyle.SPARKLE_DRIFT && !Hud.hideForScreenshot) {
         class_310 var3 = class_310.method_1551();
         if (var3 != null && var3.field_1687 != null && var3.field_1724 != null && var3.field_1772 != null) {
            if (lastTickFrameId != Anim.frameId()) {
               tick();
            }

            if (!horizonInit) {
               updateHorizonFrame(var2, 0.016F);
            }

            float var4 = pauseFade * Hud.focusA * Anim.clamp01(var2.textOpacity);
            if (!(var4 < 0.02F) || !(introAlpha < 0.02F)) {
               if (var1 == null) {
                  var1 = var3.method_22940().method_23000();
               }

               class_4184 var5 = var3.field_1773.method_19418();
               class_243 var6 = var5.method_71156();
               class_327 var7 = var3.field_1772;
               Matrix4f var8 = var0.method_23760().method_23761();
               long var9 = MediaManager.get().position();
               int var11 = resolveHighlightColor(var2);
               float var12 = Math.max(0.4F, var2.animSpeed);
               float var13 = 0.92F / var12;
               float var14 = Math.max(0.5F, Math.min(2.2F, var2.lyricsScale));
               float var15 = resolveDistance(var2);
               float var16 = var15 / 3.85F;
               boolean var17 = var2.glow && !var2.ultraPerf;
               if (introAlpha > 0.02F && introTitleText != null) {
                  renderIntroCard(var8, var6, (class_4597)var1, var7, var2, var4, var11, var15, var14, var17);
               }

               for (int var18 = 0; var18 < activeLineCount; var18++) {
                  SparkleDriftLyrics.DriftLine var19 = ORDERED_LINES[var18];
                  if (var19 != null && var19.active) {
                     float var20 = 1.0F;
                     float var21 = 1.0F;
                     if (var19.exiting) {
                        float var22 = Anim.clamp01(var19.exitAge / var13);
                        if (var22 >= 1.0F) {
                           continue;
                        }

                        var20 = 1.0F - Anim.easeInOut(var22);
                        var21 = 1.0F - 0.06F * var22;
                     }

                     float var53 = var4 * var20;
                     if (!(var53 < 0.02F)) {
                        double var23;
                        double var25;
                        double var27;
                        float var29;
                        float var30;
                        if (var2.modernFollowCamera) {
                           computeLiveSlotPose(var19, var15, var16, var19.driftY);
                           var23 = var19.liveWx;
                           var25 = var19.liveWy;
                           var27 = var19.liveWz;
                           var29 = var19.liveFaceYaw;
                           var30 = var19.liveFacePitch;
                        } else {
                           var23 = var19.fixedWx;
                           var25 = var19.fixedWy + var19.driftY;
                           var27 = var19.fixedWz;
                           double var31 = var6.field_1352 - var23;
                           double var33 = var6.field_1350 - var27;
                           double var35 = Math.sin(var19.fixedYaw) * var31 + Math.cos(var19.fixedYaw) * var33;
                           var29 = var35 < 0.0 ? var19.fixedYaw + (float) Math.PI : var19.fixedYaw;
                           var30 = var35 < 0.0 ? -var19.fixedPitch : var19.fixedPitch;
                        }

                        float var54 = SLOT_ROLL_RAD[var19.slot];
                        float var32 = SLOT_INWARD_YAW_RAD[var19.slot];
                        BILLBOARD_Q.rotationYXZ(var29 + var32, var30, var54);
                        LINE_MAT.set(var8);
                        LINE_MAT.translate((float)(var23 - var6.field_1352), (float)(var25 - var6.field_1351), (float)(var27 - var6.field_1350));
                        LINE_MAT.rotate(BILLBOARD_Q);
                        float var55 = var19.em * var21;
                        int var34 = var19.charCount;

                        for (int var56 = 0; var56 < var34; var56++) {
                           long var36 = var19.charRevealMs[var56];
                           if (var9 >= var36) {
                              float var38 = Anim.clamp01((float)(var9 - var36) / 115.0F);
                              float var39 = var53 * Anim.easeOutCubic(var38);
                              int var40 = Math.min(255, Math.max(0, (int)(var39 * 255.0F)));
                              if (var40 >= 20) {
                                 int var41 = var19.charWordIdx[var56];
                                 long var42 = var19.wordEndMs[var41];
                                 boolean var44 = var9 <= var42 + 110L;
                                 int var45;
                                 if (var44) {
                                    var45 = var11 & 16777215;
                                 } else {
                                    float var46 = Anim.clamp01((float)(var9 - (var42 + 110L)) / 240.0F);
                                    var45 = Col.lerp(var11, -1, Anim.easeOutCubic(var46)) & 16777215;
                                 }

                                 float var57 = (0.72F + 0.28F * Anim.easeOutBack(var38)) * (var44 ? 1.06F : 1.0F);
                                 float var47 = var55 * var57 / var19.fontH;
                                 if (!(var47 <= 1.0E-5F)) {
                                    CHAR_MAT.set(LINE_MAT);
                                    CHAR_MAT.translate(var19.charWorldX[var56] * var21, var19.charWorldY[var56] * var21, 0.0F);
                                    CHAR_MAT.scale(var47, -var47, var47);
                                    float var48 = -var19.charRawW[var56] * 0.5F;
                                    float var49 = -var19.fontH * 0.5F + var19.fontH * var19.yShift;
                                    class_5250 var50 = var19.charTexts[var56];
                                    if (var17 && var44) {
                                       int var51 = Math.min(180, (int)(var40 * 0.28F));
                                       if (var51 >= 20) {
                                          float var52 = var19.fontH * 0.055F;
                                          DRAW_MAT.set(CHAR_MAT).translate(0.0F, 0.0F, -0.05F);
                                          var7.method_27522(
                                             var50,
                                             var48 + var52,
                                             var49 + var52,
                                             var51 << 24 | var11 & 16777215,
                                             false,
                                             DRAW_MAT,
                                             (class_4597)var1,
                                             class_6415.field_33993,
                                             0,
                                             15728880
                                          );
                                       }
                                    }

                                    DRAW_MAT.set(CHAR_MAT);
                                    var7.method_27522(
                                       var50, var48, var49, var40 << 24 | var45, true, DRAW_MAT, (class_4597)var1, class_6415.field_33993, 0, 15728880
                                    );
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               renderParticles3D(var8, var6, (class_4597)var1, var7, var4, var14);
               if (var1 instanceof class_4598) {
                  ((class_4598)var1).method_22993();
               }
            }
         }
      }
   }

   private static void renderIntroCard(
      Matrix4f var0, class_243 var1, class_4597 var2, class_327 var3, NebulaConfig var4, float var5, int var6, float var7, float var8, boolean var9
   ) {
      float var10 = Math.max(var5, pauseFade * Hud.focusA) * introAlpha * Anim.clamp01(var4.textOpacity);
      int var11 = Math.min(255, Math.max(0, (int)(var10 * 255.0F)));
      if (var11 >= 20) {
         float var12 = var7 / 3.85F;
         double var13 = Math.toRadians(horizonYawDeg);
         double var15 = Math.toRadians(horizonPitchDeg);
         double var17 = -Math.sin(var13) * Math.cos(var15);
         double var19 = -Math.sin(var15);
         double var21 = Math.cos(var13) * Math.cos(var15);
         double var23 = -Math.sin(var13) * Math.sin(var15);
         double var25 = Math.cos(var15);
         double var27 = Math.cos(var13) * Math.sin(var15);
         double var29 = horizonX + var17 * var7 + var23 * (0.68F * var12 + introDriftUp);
         double var31 = horizonY + var19 * var7 + var25 * (0.68F * var12 + introDriftUp);
         double var33 = horizonZ + var21 * var7 + var27 * (0.68F * var12 + introDriftUp);
         double var35 = var1.field_1352 - var29;
         double var37 = var1.field_1351 - var31;
         double var39 = var1.field_1350 - var33;
         double var41 = Math.sqrt(var35 * var35 + var39 * var39);
         float var43 = var41 < 1.0E-4 ? (float)Math.toRadians(horizonYawDeg + 180.0F) : (float)Math.atan2(var35, var39);
         float var44 = var41 < 1.0E-4 ? 0.0F : clamp((float)Math.atan2(-var37, var41), -0.65F, 0.65F);
         BILLBOARD_Q.rotationYXZ(var43, var44, 0.0F);
         LINE_MAT.set(var0);
         LINE_MAT.translate((float)(var29 - var1.field_1352), (float)(var31 - var1.field_1351), (float)(var33 - var1.field_1350));
         LINE_MAT.rotate(BILLBOARD_Q);
         float var45 = 0.25F * var8 * var12;
         float var46 = var45 * 1.48F / introFontH;
         float var47 = Math.min(1.0F, 128.0F / Math.max(1.0F, introTitleW * introFontH * 1.48F));
         var46 *= var47;
         CHAR_MAT.set(LINE_MAT);
         CHAR_MAT.translate(0.0F, 0.14F * var12, 0.0F);
         CHAR_MAT.scale(var46, -var46, var46);
         float var48 = -introTitleW * introFontH * 0.5F;
         float var49 = -introFontH * 0.5F + introFontH * introYShift;
         if (var9) {
            int var50 = Math.min(170, (int)(var11 * 0.28F));
            if (var50 >= 20) {
               DRAW_MAT.set(CHAR_MAT).translate(0.0F, 0.0F, -0.05F);
               var3.method_27522(
                  introTitleText, var48 + 0.7F, var49 + 0.7F, var50 << 24 | var6 & 16777215, false, DRAW_MAT, var2, class_6415.field_33993, 0, 15728880
               );
            }
         }

         DRAW_MAT.set(CHAR_MAT);
         var3.method_27522(introTitleText, var48, var49, var11 << 24 | 16777215, true, DRAW_MAT, var2, class_6415.field_33993, 0, 15728880);
         if (introArtistText != null) {
            int var55 = Math.min(255, Math.max(0, (int)(var11 * 0.92F)));
            if (var55 >= 20) {
               float var51 = var45 * 0.88F / introFontH;
               float var52 = Math.min(1.0F, 120.0F / Math.max(1.0F, introArtistW * introFontH * 0.88F));
               var51 *= var52;
               CHAR_MAT.set(LINE_MAT);
               CHAR_MAT.translate(0.0F, -0.1F * var12, 0.0F);
               CHAR_MAT.scale(var51, -var51, var51);
               float var53 = -introArtistW * introFontH * 0.5F;
               DRAW_MAT.set(CHAR_MAT);
               var3.method_27522(introArtistText, var53, var49, var55 << 24 | var6 & 16777215, true, DRAW_MAT, var2, class_6415.field_33993, 0, 15728880);
            }
         }
      }
   }

   private static void renderParticles3D(Matrix4f var0, class_243 var1, class_4597 var2, class_327 var3, float var4, float var5) {
      double var6 = Math.toRadians(Proj.yaw + 180.0F);
      double var8 = Math.toRadians(-Proj.pitch * 0.65F);
      float var10 = 0.0155F * Math.max(0.65F, Math.min(1.6F, var5));

      for (int var11 = 0; var11 < 32; var11++) {
         SparkleDriftLyrics.StarParticle var12 = PARTICLES[var11];
         if (var12.active) {
            float var13 = Anim.clamp01(var12.age / var12.life);
            if (var13 >= 1.0F) {
               var12.active = false;
            } else {
               float var14 = (float)Math.sin(var13 * Math.PI);
               int var15 = Math.min(255, Math.max(0, (int)(var14 * var4 * 255.0F)));
               if (var15 >= 20) {
                  float var16 = 0.72F + 0.34F * (float)Math.sin(var12.age * 13.0 + var12.phase);
                  float var17 = var10 * var12.size * var16;
                  BILLBOARD_Q.rotationYXZ((float)var6, (float)var8, var12.spin + var12.age * var12.spinVel);
                  CHAR_MAT.set(var0);
                  CHAR_MAT.translate((float)(var12.wx - var1.field_1352), (float)(var12.wy - var1.field_1351), (float)(var12.wz - var1.field_1350));
                  CHAR_MAT.rotate(BILLBOARD_Q);
                  CHAR_MAT.scale(var17, -var17, var17);
                  DRAW_MAT.set(CHAR_MAT);
                  var3.method_27522(
                     var12.isPlus ? PLUS_GLYPH : STAR_GLYPH,
                     -3.0F,
                     -4.0F,
                     var15 << 24 | var12.rgb & 16777215,
                     false,
                     DRAW_MAT,
                     var2,
                     class_6415.field_33993,
                     0,
                     15728880
                  );
               }
            }
         }
      }
   }

   private static void prepareIntroCard(Track var0, Lyrics var1, String var2, boolean var3, class_327 var4) {
      String var5 = var0.title != null ? var0.title.trim() : "";
      String var6 = var0.artist != null ? var0.artist.trim() : "";
      if (var5.isEmpty()) {
         introTitleText = null;
         introArtistText = null;
      } else {
         String var7 = var3 ? Lyrics.upper(var5) : var5;
         String var8 = var3 ? Lyrics.upper(var6) : var6;
         if (var7.length() > 36) {
            var7 = var7.substring(0, 35).trim() + "…";
         }

         if (var8.length() > 34) {
            var8 = var8.substring(0, 33).trim() + "…";
         }

         introTitleRaw = var7;
         introArtistRaw = var8;
         introFontH = Math.max(1.0F, Fonts.height(var2));
         introYShift = Fonts.yShift(var2, var3);
         introTitleText = boldItalicText(introTitleRaw, var2);
         introTitleW = boldItalicUnitWidth(introTitleRaw, var2, var4);
         if (!introArtistRaw.isEmpty()) {
            introArtistText = boldItalicText(introArtistRaw, var2);
            introArtistW = boldItalicUnitWidth(introArtistRaw, var2, var4);
         } else {
            introArtistText = null;
            introArtistW = 0.0F;
         }

         long var9 = var1 != null && !var1.lines.isEmpty() ? var1.lines.get(0).start : -1L;
         if (var9 > 900L) {
            introEndMs = Math.min(3000L, Math.max(2000L, var9 - 120L));
         } else {
            introEndMs = 2400L;
         }

         introNextSparkMs = 120L;
      }
   }

   private static void emitIntroSparkle(NebulaConfig var0) {
      float var1 = resolveDistance(var0);
      float var2 = var1 / 3.85F;
      double var3 = Math.toRadians(horizonYawDeg);
      double var5 = Math.toRadians(horizonPitchDeg);
      double var7 = -Math.sin(var3) * Math.cos(var5);
      double var9 = -Math.sin(var5);
      double var11 = Math.cos(var3) * Math.cos(var5);
      double var13 = -Math.cos(var3);
      double var15 = -Math.sin(var3);
      double var17 = -Math.sin(var3) * Math.sin(var5);
      double var19 = Math.cos(var5);
      double var21 = Math.cos(var3) * Math.sin(var5);
      double var23 = horizonX + var7 * var1 + var17 * (0.68F * var2 + introDriftUp);
      double var25 = horizonY + var9 * var1 + var19 * (0.68F * var2 + introDriftUp);
      double var27 = horizonZ + var11 * var1 + var21 * (0.68F * var2 + introDriftUp);
      int var29 = resolveHighlightColor(var0);
      ThreadLocalRandom var30 = ThreadLocalRandom.current();

      for (int var31 = 0; var31 < 2; var31++) {
         float var32 = (var30.nextFloat() - 0.5F) * 1.1F * var2;
         float var33 = (var30.nextFloat() - 0.5F) * 0.28F * var2;
         spawnStarParticle(
            var23 + var13 * var32 + var17 * var33,
            var25 + var19 * var33,
            var27 + var15 * var32 + var21 * var33,
            (var30.nextFloat() - 0.5F) * 0.25F,
            0.18F + var30.nextFloat() * 0.24F,
            (var30.nextFloat() - 0.5F) * 0.25F,
            var30.nextFloat() < 0.55F ? var29 : -1
         );
      }
   }

   private static void emitLineSparkles(SparkleDriftLyrics.DriftLine var0, long var1, NebulaConfig var3) {
      if (!var0.exiting || !(var0.exitAge > 0.25F)) {
         int var4 = -1;
         int var5 = var0.lastSparkCharIdx + 1;

         while (var5 < var0.charCount && var1 >= var0.charRevealMs[var5]) {
            var4 = var5++;
         }

         if (var4 >= 0) {
            var5 = var0.lastSparkCharIdx >= 0 && var0.lastSparkCharIdx < var0.charCount ? var0.charWordIdx[var0.lastSparkCharIdx] : -1;
            int var6 = var0.charWordIdx[var4];
            boolean var7 = var6 != var5;
            boolean var8 = var4 - var0.lastSparkCharIdx >= 2;
            if (var7 || var8) {
               var0.lastSparkCharIdx = var4;
               float var9 = resolveDistance(var3);
               float var10 = var9 / 3.85F;
               double var11;
               double var13;
               double var15;
               float var17;
               float var18;
               if (var3.modernFollowCamera) {
                  computeLiveSlotPose(var0, var9, var10, var0.driftY);
                  var11 = var0.liveWx;
                  var13 = var0.liveWy;
                  var15 = var0.liveWz;
                  var17 = var0.liveFaceYaw;
                  var18 = var0.liveFacePitch;
               } else {
                  var11 = var0.fixedWx;
                  var13 = var0.fixedWy + var0.driftY;
                  var15 = var0.fixedWz;
                  var17 = var0.fixedYaw;
                  var18 = var0.fixedPitch;
               }

               float var19 = var17 + SLOT_INWARD_YAW_RAD[var0.slot];
               float var20 = var18;
               float var21 = SLOT_ROLL_RAD[var0.slot];
               float var22 = (float)Math.cos(var19);
               float var23 = (float)Math.sin(var19);
               float var24 = (float)Math.cos(var20);
               float var25 = (float)Math.sin(var20);
               float var26 = (float)Math.cos(var21);
               float var27 = (float)Math.sin(var21);
               float var28 = var22 * var26 + var23 * var25 * var27;
               float var29 = var24 * var27;
               float var30 = -var23 * var26 + var22 * var25 * var27;
               float var31 = -var22 * var27 + var23 * var25 * var26;
               float var32 = var24 * var26;
               float var33 = var23 * var27 + var22 * var25 * var26;
               float var34 = var23 * var24;
               float var35 = -var25;
               float var36 = var22 * var24;
               float var37 = var0.charWorldX[var4] + var0.charHalfWorldW[var4];
               float var38 = var0.charWorldY[var4];
               double var39 = var11 + (var28 * var37 + var31 * var38);
               double var41 = var13 + (var29 * var37 + var32 * var38);
               double var43 = var15 + (var30 * var37 + var33 * var38);
               ThreadLocalRandom var45 = ThreadLocalRandom.current();
               int var46 = var7 ? 4 + var45.nextInt(4) : 4;
               if (var3.ultraPerf) {
                  var46 = Math.min(3, var46);
               }

               int var47 = resolveHighlightColor(var3);

               for (int var48 = 0; var48 < var46; var48++) {
                  float var49 = (var45.nextFloat() - 0.3F) * 0.14F;
                  float var50 = (var45.nextFloat() - 0.5F) * 0.12F;
                  float var51 = (var45.nextFloat() - 0.5F) * 0.08F;
                  float var52 = 0.16F;
                  float var53 = var28 * var49 * 2.2F + var31 * (var52 + var45.nextFloat() * 0.24F) + var34 * var51 * 1.4F;
                  float var54 = var29 * var49 * 2.2F + var32 * (var52 + var45.nextFloat() * 0.24F) + var35 * var51 * 1.4F + 0.12F;
                  float var55 = var30 * var49 * 2.2F + var33 * (var52 + var45.nextFloat() * 0.24F) + var36 * var51 * 1.4F;
                  int var56 = var45.nextFloat() < 0.62F ? var47 : -1;
                  spawnStarParticle(
                     var39 + (var28 * var49 + var31 * var50),
                     var41 + (var29 * var49 + var32 * var50),
                     var43 + (var30 * var49 + var33 * var50),
                     var53,
                     var54,
                     var55,
                     var56
                  );
               }
            }
         }
      }
   }

   private static void spawnStarParticle(double var0, double var2, double var4, float var6, float var7, float var8, int var9) {
      ThreadLocalRandom var10 = ThreadLocalRandom.current();
      SparkleDriftLyrics.StarParticle var11 = PARTICLES[particleCursor];
      particleCursor = (particleCursor + 1) % 32;
      var11.active = true;
      var11.wx = var0;
      var11.wy = var2;
      var11.wz = var4;
      var11.vx = var6;
      var11.vy = var7;
      var11.vz = var8;
      var11.age = 0.0F;
      var11.life = 0.48F + var10.nextFloat() * 0.38F;
      var11.size = 0.72F + var10.nextFloat() * 0.56F;
      var11.phase = var10.nextFloat() * (float) (Math.PI * 2);
      var11.spin = var10.nextFloat() * (float) (Math.PI * 2);
      var11.spinVel = (var10.nextFloat() - 0.5F) * 2.8F;
      var11.isPlus = var10.nextFloat() < 0.42F;
      var11.rgb = var9;
   }

   private static void updateParticles(float var0) {
      if (!(var0 <= 0.0F)) {
         float var1 = (float)Math.exp(-2.6 * var0);

         for (int var2 = 0; var2 < 32; var2++) {
            SparkleDriftLyrics.StarParticle var3 = PARTICLES[var2];
            if (var3.active) {
               var3.age += var0;
               if (var3.age >= var3.life) {
                  var3.active = false;
               } else {
                  var3.wx = var3.wx + var3.vx * var0;
                  var3.wy = var3.wy + var3.vy * var0;
                  var3.wz = var3.wz + var3.vz * var0;
                  var3.vx *= var1;
                  var3.vz *= var1;
                  var3.vy += 0.08F * var0;
               }
            }
         }
      }
   }

   private static void updateHorizonFrame(NebulaConfig var0, float var1) {
      float var2 = clamp(Proj.pitch * 0.42F, -22.0F, 22.0F);
      if (!horizonInit) {
         horizonX = Proj.cx;
         horizonY = Proj.cy;
         horizonZ = Proj.cz;
         horizonYawDeg = Proj.yaw;
         horizonPitchDeg = var2;
         horizonInit = true;
      } else {
         double var3 = (Proj.cx - horizonX) * (Proj.cx - horizonX) + (Proj.cy - horizonY) * (Proj.cy - horizonY) + (Proj.cz - horizonZ) * (Proj.cz - horizonZ);
         if (var3 > 64.0) {
            horizonX = Proj.cx;
            horizonY = Proj.cy;
            horizonZ = Proj.cz;
            horizonYawDeg = Proj.yaw;
            horizonPitchDeg = var2;
         } else {
            float var5 = Math.min(1.0F, var1 * 14.0F);
            horizonX = horizonX + (Proj.cx - horizonX) * var5;
            horizonY = horizonY + (Proj.cy - horizonY) * var5;
            horizonZ = horizonZ + (Proj.cz - horizonZ) * var5;
            float var6 = wrapDegrees(Proj.yaw - horizonYawDeg);
            float var7 = Math.min(1.0F, var1 * 8.5F);
            horizonYawDeg = wrapDegrees(horizonYawDeg + var6 * var7);
            horizonPitchDeg = horizonPitchDeg + (var2 - horizonPitchDeg) * var7;
         }
      }
   }

   private static void computeLiveSlotPose(SparkleDriftLyrics.DriftLine var0, float var1, float var2, float var3) {
      double var4 = Math.toRadians(horizonYawDeg);
      double var6 = Math.toRadians(horizonPitchDeg);
      double var8 = -Math.sin(var4) * Math.cos(var6);
      double var10 = -Math.sin(var6);
      double var12 = Math.cos(var4) * Math.cos(var6);
      double var14 = -Math.cos(var4);
      double var16 = -Math.sin(var4);
      double var18 = -Math.sin(var4) * Math.sin(var6);
      double var20 = Math.cos(var6);
      double var22 = Math.cos(var4) * Math.sin(var6);
      double var24 = Math.max(2.35, (double)var1 + SLOT_DEPTH[var0.slot] * var2);
      float var26 = computeSafeSlotRight(var0.slot, var0.halfSpanM, var2);
      float var27 = SLOT_UP[var0.slot] * var2 + var3;
      var0.liveWx = horizonX + var8 * var24 + var14 * var26 + var18 * var27;
      var0.liveWy = horizonY + var10 * var24 + var20 * var27;
      var0.liveWz = horizonZ + var12 * var24 + var16 * var26 + var22 * var27;
      double var28 = horizonX - var0.liveWx;
      double var30 = horizonY - var0.liveWy;
      double var32 = horizonZ - var0.liveWz;
      double var34 = Math.sqrt(var28 * var28 + var32 * var32);
      var0.liveFaceYaw = var34 < 1.0E-4 ? (float)Math.toRadians(horizonYawDeg + 180.0F) : (float)Math.atan2(var28, var32);
      var0.liveFacePitch = var34 < 1.0E-4 ? 0.0F : clamp((float)Math.atan2(-var30, var34), -0.68F, 0.68F);
   }

   private static float computeSafeSlotRight(int var0, float var1, float var2) {
      float var3 = SLOT_RIGHT[var0] * var2;
      float var4 = 0.28F * var2;
      float var5 = 1.48F * var2;
      return var3 >= 0.0F ? Math.min(var5, Math.max(var3, var1 + var4)) : -Math.min(var5, Math.max(-var3, var1 + var4));
   }

   private static boolean populateLine(SparkleDriftLyrics.DriftLine var0, Lyrics.Line var1, int var2, NebulaConfig var3, String var4, class_327 var5) {
      List var6 = var1.words;
      int var7 = var6.size();
      if (var7 == 0) {
         return false;
      }

      var0.reset();
      var0.active = true;
      var0.slot = var2 & 3;
      var0.lineStartMs = var1.start;
      long var8 = var1.end > var1.start ? var1.end : var1.guessedEnd();
      var0.lineEndMs = Math.max(var0.lineStartMs + 320L, var8);
      var0.fontH = Math.max(1.0F, Fonts.height(var4));
      var0.yShift = Fonts.yShift(var4, var3.allCaps);
      float var10 = Math.max(0.5F, Math.min(2.2F, var3.lyricsScale));
      float var11 = resolveDistance(var3);
      float var12 = var11 / 3.85F;
      var0.em = 0.21F * var10 * var12;
      var0.ensureWordCapacity(var7);
      var0.wordCount = var7;
      boolean var13 = Fonts.isRtl(var1.text);
      float var14 = Math.max(0.24F, var5 != null ? boldItalicUnitWidth(" ", var4, var5) : 0.32F);
      float var15 = var14 * 16.0F;
      String[] var16 = new String[var7];
      float[] var17 = new float[var7];
      float[] var18 = new float[var7];
      byte var19 = 0;

      for (int var20 = 0; var20 < var7; var20++) {
         Lyrics.Word var21 = (Lyrics.Word)var6.get(var20);
         String var22 = Lyrics.show(var21.text);
         if (var22 == null) {
            var22 = "";
         }

         var16[var20] = var22;
         float var23 = var5 != null ? boldItalicUnitWidth(var22, var4, var5) : Math.max(0.5F, var22.length() * 0.56F);
         var17[var20] = var23;
         var18[var20] = var23 * 16.0F;
         var0.wordEndMs[var20] = Math.max(var21.start + 60L, var21.end);
         var19 += var13 ? (var22.isEmpty() ? 0 : 1) : (var22.isEmpty() ? 0 : var22.codePointCount(0, var22.length()));
      }

      if (var19 == 0) {
         return false;
      }

      int var55 = var7;
      float var56 = 0.0F;

      for (int var57 = 0; var57 < var7; var57++) {
         var56 += var18[var57] + (var57 > 0 ? var15 : 0.0F);
      }

      float var58 = 132.0F / Math.max(0.75F, var10 * 0.85F);
      if (var7 >= 3 && var56 > var58) {
         float var59 = var56 * 0.5F;
         float var24 = 0.0F;
         float var25 = Float.MAX_VALUE;

         for (int var26 = 0; var26 < var7 - 1; var26++) {
            var24 += var18[var26] + (var26 > 0 ? var15 : 0.0F);
            float var27 = Math.abs(var24 - var59);
            if (var27 < var25) {
               var25 = var27;
               var55 = var26 + 1;
            }
         }
      }

      int var60 = var55 < var7 ? 2 : 1;
      float var61 = 0.0F;

      for (int var62 = 0; var62 < var55; var62++) {
         var61 += var18[var62] + (var62 > 0 ? var15 : 0.0F);
      }

      float var63 = 0.0F;

      for (int var64 = var55; var64 < var7; var64++) {
         var63 += var18[var64] + (var64 > var55 ? var15 : 0.0F);
      }

      float var65 = Math.max(var61, var63);
      float var66 = var65 > var58 ? Math.max(0.52F, var58 / var65) : 1.0F;
      var0.em *= var66;
      float var28 = var0.em / 16.0F;
      var0.halfSpanM = var65 * 0.5F * var28;
      var0.ensureCharCapacity(var19);
      var0.charCount = var19;
      int var29 = 0;

      for (int var30 = 0; var30 < var60; var30++) {
         int var31 = var30 == 0 ? 0 : var55;
         int var32 = var30 == 0 ? var55 : var7;
         float var33 = var30 == 0 ? var61 : var63;
         float var34 = var60 == 1 ? 0.0F : (var30 == 0 ? 0.58F * var0.em : -0.58F * var0.em);
         float var35 = -var33 * 0.5F;

         for (int var36 = var31; var36 < var32; var36++) {
            String var37 = var16[var36];
            Lyrics.Word var38 = (Lyrics.Word)var6.get(var36);
            long var39 = var38.start;
            long var41 = Math.max(var39 + 65L, var38.end);
            if (var13) {
               float var67 = var35 + var18[var36] * 0.5F;
               var0.charTexts[var29] = boldItalicText(var37, var4);
               var0.charWordIdx[var29] = var36;
               var0.charWorldX[var29] = -(var67 * var28);
               var0.charWorldY[var29] = var34;
               var0.charRawW[var29] = var17[var36] * var0.fontH;
               var0.charHalfWorldW[var29] = var18[var36] * 0.5F * var28;
               var0.charRevealMs[var29] = var39;
               var29++;
            } else {
               int var43 = var37.codePointCount(0, var37.length());
               int var44 = 0;
               int var45 = 0;
               float var46 = 0.0F;

               while (var45 < var37.length()) {
                  int var47 = var37.codePointAt(var45);
                  int var48 = var45 + Character.charCount(var47);
                  String var49 = var37.substring(var45, var48);
                  float var50 = var5 != null ? boldItalicUnitWidth(var37.substring(0, var48), var4, var5) : var48 * 0.56F;
                  float var51 = Math.max(0.18F, var50 - var46);
                  float var52 = var35 + (var46 + var51 * 0.5F) * 16.0F;
                  var0.charTexts[var29] = boldItalicText(var49, var4);
                  var0.charWordIdx[var29] = var36;
                  var0.charWorldX[var29] = var52 * var28;
                  var0.charWorldY[var29] = var34;
                  var0.charRawW[var29] = var51 * var0.fontH;
                  var0.charHalfWorldW[var29] = var51 * 8.0F * var28;
                  long var53 = Math.max(40L, (long)((float)(var41 - var39) * 0.72F));
                  var0.charRevealMs[var29] = var43 <= 1 ? var39 : var39 + var53 * var44 / var43;
                  var46 = var50;
                  var45 = var48;
                  var44++;
                  var29++;
               }
            }

            var35 += var18[var36] + var15;
         }
      }

      var0.charCount = var29;
      captureFixedAnchor(var0, var3, var11, var12);
      return var0.charCount > 0;
   }

   private static void captureFixedAnchor(SparkleDriftLyrics.DriftLine var0, NebulaConfig var1, float var2, float var3) {
      class_310 var4 = class_310.method_1551();
      double var5 = Proj.cx;
      double var7 = Proj.cy;
      double var9 = Proj.cz;
      if (var4 != null && var4.field_1724 != null) {
         class_243 var11 = var4.field_1724.method_30950(1.0F);
         var5 = var11.field_1352;
         var7 = var11.field_1351;
         var9 = var11.field_1350;
      }

      double var49 = Math.toRadians(Proj.yaw);
      double var13 = Math.toRadians(clamp(Proj.pitch * 0.42F, -22.0F, 22.0F));
      double var15 = -Math.sin(var49) * Math.cos(var13);
      double var17 = -Math.sin(var13);
      double var19 = Math.cos(var49) * Math.cos(var13);
      double var21 = -Math.cos(var49);
      double var23 = -Math.sin(var49);
      double var25 = -Math.sin(var49) * Math.sin(var13);
      double var27 = Math.cos(var13);
      double var29 = Math.cos(var49) * Math.sin(var13);
      double var31 = Math.max(2.35, (double)var2 + SLOT_DEPTH[var0.slot] * var3);
      float var33 = computeSafeSlotRight(var0.slot, var0.halfSpanM, var3);
      float var34 = SLOT_UP[var0.slot] * var3;
      double var35 = var15 * var31 + var21 * var33 + var25 * var34;
      double var37 = var17 * var31 + var27 * var34;
      double var39 = var19 * var31 + var23 * var33 + var29 * var34;
      var0.fixedWx = var5 + var35;
      var0.fixedWy = var7 + var37;
      var0.fixedWz = var9 + var39;
      double var41 = var5 - var0.fixedWx;
      double var43 = var7 - var0.fixedWy;
      double var45 = var9 - var0.fixedWz;
      double var47 = Math.sqrt(var41 * var41 + var45 * var45);
      var0.fixedYaw = var47 < 1.0E-4 ? (float)(var49 + Math.PI) : (float)Math.atan2(var41, var45);
      var0.fixedPitch = var47 < 1.0E-4 ? 0.0F : clamp((float)Math.atan2(-var43, var47), -0.68F, 0.68F);
   }

   private static int resolveHighlightColor(NebulaConfig var0) {
      int var1 = -10690074;
      if (var0 != null && var0.sparkleDriftThemeAccent) {
         int var2 = ThemeRenderer.getAccent() | 0xFF000000;
         float[] var3 = Col.toHsv(var2);
         if (var3[1] >= 0.16F) {
            var1 = var3[2] < 0.72F ? Col.brighten(var2, 0.32F) : var2;
         }
      }

      if (var0 != null && var0.beatGlow && Hud.beat > 0.01F) {
         var1 = Col.brighten(var1, Math.min(0.26F, Hud.beat * 0.2F));
      }

      return var1 | 0xFF000000;
   }

   private static float resolveDistance(NebulaConfig var0) {
      float var1 = var0 != null ? var0.lyricsDistance : 1.0F;
      return clamp(3.85F * var1, 2.75F, 6.2F);
   }

   private static String resolveFont(NebulaConfig var0) {
      return var0 != null && var0.font != null && !var0.font.isEmpty() ? var0.font : "righteous";
   }

   private static void deactivateAllLines() {
      for (int var0 = 0; var0 < 3; var0++) {
         LINE_POOL[var0].active = false;
         ORDERED_LINES[var0] = null;
      }

      activeLineCount = 0;
   }

   private static void removeOrderedAt(int var0) {
      for (int var1 = var0; var1 < activeLineCount - 1; var1++) {
         ORDERED_LINES[var1] = ORDERED_LINES[var1 + 1];
      }

      if (activeLineCount > 0) {
         ORDERED_LINES[--activeLineCount] = null;
      }
   }

   private static SparkleDriftLyrics.DriftLine acquireLineSlot() {
      for (int var0 = 0; var0 < 3; var0++) {
         if (!LINE_POOL[var0].active) {
            return LINE_POOL[var0];
         }
      }

      SparkleDriftLyrics.DriftLine var1 = ORDERED_LINES[0];
      if (var1 != null) {
         var1.active = false;
         removeOrderedAt(0);
         return var1;
      } else {
         return LINE_POOL[0];
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return var0 < var1 ? var1 : (var0 > var2 ? var2 : var0);
   }

   private static float wrapDegrees(float var0) {
      var0 %= 360.0F;
      if (var0 >= 180.0F) {
         var0 -= 360.0F;
      }

      if (var0 < -180.0F) {
         var0 += 360.0F;
      }

      return var0;
   }

   static {
      for (int var0 = 0; var0 < 3; var0++) {
         LINE_POOL[var0] = new SparkleDriftLyrics.DriftLine();
      }

      for (int var1 = 0; var1 < 32; var1++) {
         PARTICLES[var1] = new SparkleDriftLyrics.StarParticle();
      }

      for (int var2 = 0; var2 < 4; var2++) {
         SLOT_ROLL_RAD[var2] = (float)Math.toRadians(SLOT_ROLL_DEG[var2]);
         SLOT_INWARD_YAW_RAD[var2] = (float)Math.toRadians(SLOT_INWARD_YAW_DEG[var2]);
      }
   }

   private static final class DriftLine {
      boolean active = false;
      int slot = 0;
      long lineStartMs = 0L;
      long lineEndMs = 0L;
      float fontH = 16.0F;
      float yShift = 0.35F;
      float em = 0.21F;
      float halfSpanM = 0.6F;
      float age = 0.0F;
      float lingerWait = 0.0F;
      boolean exiting = false;
      boolean acceleratedExit = false;
      float exitAge = 0.0F;
      float driftY = 0.0F;
      int lastSparkCharIdx = -1;
      double fixedWx = 0.0;
      double fixedWy = 0.0;
      double fixedWz = 0.0;
      float fixedYaw = 0.0F;
      float fixedPitch = 0.0F;
      double liveWx = 0.0;
      double liveWy = 0.0;
      double liveWz = 0.0;
      float liveFaceYaw = 0.0F;
      float liveFacePitch = 0.0F;
      int wordCount = 0;
      long[] wordEndMs = new long[16];
      int charCount = 0;
      class_5250[] charTexts = new class_5250[96];
      int[] charWordIdx = new int[96];
      float[] charWorldX = new float[96];
      float[] charWorldY = new float[96];
      float[] charRawW = new float[96];
      float[] charHalfWorldW = new float[96];
      long[] charRevealMs = new long[96];

      void reset() {
         this.active = false;
         this.age = 0.0F;
         this.lingerWait = 0.0F;
         this.exiting = false;
         this.acceleratedExit = false;
         this.exitAge = 0.0F;
         this.driftY = 0.0F;
         this.lastSparkCharIdx = -1;
         this.wordCount = 0;
         this.charCount = 0;
      }

      void ensureWordCapacity(int var1) {
         if (var1 > this.wordEndMs.length) {
            this.wordEndMs = new long[var1 + 8];
         }
      }

      void ensureCharCapacity(int var1) {
         if (var1 > this.charTexts.length) {
            int var2 = var1 + 24;
            this.charTexts = new class_5250[var2];
            this.charWordIdx = new int[var2];
            this.charWorldX = new float[var2];
            this.charWorldY = new float[var2];
            this.charRawW = new float[var2];
            this.charHalfWorldW = new float[var2];
            this.charRevealMs = new long[var2];
         }
      }
   }

   private static final class StarParticle {
      boolean active = false;
      double wx = 0.0;
      double wy = 0.0;
      double wz = 0.0;
      float vx = 0.0F;
      float vy = 0.0F;
      float vz = 0.0F;
      float age = 0.0F;
      float life = 0.6F;
      float size = 1.0F;
      float phase = 0.0F;
      float spin = 0.0F;
      float spinVel = 0.0F;
      boolean isPlus = false;
      int rgb = 16777215;
   }
}
