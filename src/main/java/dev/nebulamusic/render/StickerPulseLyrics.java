package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.util.Anim;
import java.util.List;
import java.util.Objects;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class StickerPulseLyrics {
   private static final int LIGHT = 15728880;
   private static final float STRETCH_SECONDS = 0.22F;
   private static final float EXIT_SECONDS = 0.16F;
   private static final float EXIT_MIN_SCALE = 0.86F;
   private static final float MAX_LINE_WIDTH_RATIO = 0.6F;
   private static final float ANCHOR_Y_RATIO = 0.25F;
   private static final float WORLD_METER_PER_PX = 0.022F;
   private static final int LIGHT_FILL_RGB = 16777215;
   private static final int LIGHT_OUTLINE_RGB = 1052694;
   private static final int DARK_FILL_RGB = 1052694;
   private static final int DARK_OUTLINE_RGB = 16119807;
   private static StickerPulseLyrics.StickerLine activeLine = null;
   private static StickerPulseLyrics.StickerLine exitingLine = null;
   private static Lyrics.Line pendingLine = null;
   private static long lastSongSeq = -1L;
   private static long lastSpawnedLineKey = Long.MIN_VALUE;
   private static long lastPosMs = -1L;
   private static long lastNanoTime = -1L;
   private static long lastTickFrameId = -1L;
   private static int lineParity = 0;
   private static float visibilityFade = 0.0F;
   private static String activeFontId = "";
   private static boolean activeAllCaps = true;
   private static boolean worldAnchorInit = false;
   private static double worldAnchorX = 0.0;
   private static double worldAnchorY = 0.0;
   private static double worldAnchorZ = 0.0;
   private static final Quaternionf BILLBOARD_Q = new Quaternionf();
   private static final Matrix4f LINE_MAT = new Matrix4f();
   private static final Matrix4f WORD_MAT = new Matrix4f();
   private static final Matrix4f DRAW_MAT = new Matrix4f();
   private static final double[] PROJ_BUF = new double[4];
   private static final float[] UNPROJ_BUF = new float[3];

   private StickerPulseLyrics() {
   }

   public static void onEvent(MediaManager.Event var0) {
      if (var0 != null && (var0.type() == MediaManager.EventType.SONG || var0.type() == MediaManager.EventType.STOP)) {
         clear();
      }
   }

   public static void clear() {
      activeLine = null;
      exitingLine = null;
      pendingLine = null;
      lastSpawnedLineKey = Long.MIN_VALUE;
      lastPosMs = -1L;
      lastNanoTime = -1L;
      visibilityFade = 0.0F;
      worldAnchorInit = false;
   }

   public static void tick() {
      if (lastTickFrameId != Anim.frameId()) {
         lastTickFrameId = Anim.frameId();
         long var0 = System.nanoTime();
         float var2 = lastNanoTime <= 0L ? 0.016F : clamp((float)(var0 - lastNanoTime) / 1.0E9F, 0.0F, 0.05F);
         lastNanoTime = var0;
         NebulaConfig var3 = ConfigManager.get();
         MediaManager var4 = MediaManager.get();
         if (var3 != null && var4 != null && var3.enabled && var3.lyricsShown() && var3.lyricsStyle == NebulaConfig.LyricsStyle.STICKER_PULSE) {
            if (var4.songSeq() != lastSongSeq) {
               lastSongSeq = var4.songSeq();
               clear();
            }

            String var5 = resolveFont(var3);
            boolean var6 = var3.allCaps;
            if (!Objects.equals(activeFontId, var5) || activeAllCaps != var6) {
               activeFontId = var5;
               activeAllCaps = var6;
               reapplyFont(var5);
            }

            boolean var7 = var4.isPlaying() && var4.hasPlaybackStarted();
            boolean var8 = var4.isPlaybackReady();
            long var9 = var4.position();
            Lyrics var11 = var4.lyrics();
            float var12 = var8 ? 1.0F : 0.0F;
            visibilityFade = approachExp(visibilityFade, var12, var8 ? 8.0F : 4.0F, var2);
            if (var3.stickerPulseDimension == NebulaConfig.KineticDimension.MODE_3D) {
               updateWorldAnchor(var3, var2);
            }

            if (var4.hasPlaybackStarted() && var9 >= 0L) {
               if (lastPosMs >= 0L && var9 < lastPosMs - 1500L) {
                  activeLine = null;
                  exitingLine = null;
                  pendingLine = null;
                  lastSpawnedLineKey = Long.MIN_VALUE;
               }

               lastPosMs = var9;
               float var13 = Math.max(0.4F, var3.animSpeed);
               Lyrics.Line var14 = var11 != null && !var11.lines.isEmpty() ? var11.lastStartedBefore(var9) : null;
               boolean var15 = var7 && var14 != null && var9 <= var14.end + 350L && var9 - var14.start < 8500L;
               if (activeLine != null) {
                  boolean var16 = !var15 || var14 != null && var14.index != activeLine.lineIndex || var9 > activeLine.lineEndMs + 320L;
                  if (var16) {
                     exitingLine = activeLine;
                     exitingLine.exiting = true;
                     exitingLine.exitAge = 0.0F;
                     activeLine = null;
                  }
               }

               if (exitingLine != null) {
                  exitingLine.exitAge += var2 * var13;
                  if (exitingLine.exitAge >= 0.16F) {
                     exitingLine = null;
                  }
               }

               if (var15) {
                  long var22 = var14.index;
                  if (var22 != lastSpawnedLineKey) {
                     pendingLine = var14;
                  }
               } else {
                  pendingLine = null;
               }

               if (exitingLine == null && activeLine == null && pendingLine != null) {
                  class_310 var23 = class_310.method_1551();
                  if (var23 != null && var23.field_1772 != null && var23.method_22683() != null) {
                     int var17 = Math.max(1, var23.method_22683().method_4486());
                     int var18 = Math.max(1, var23.method_22683().method_4502());
                     boolean var19 = var3.stickerPulseDimension == NebulaConfig.KineticDimension.MODE_3D;
                     float var20 = var19 ? 220.0F : Math.max(120.0F, var17 * 0.6F);
                     StickerPulseLyrics.StickerLine var21 = buildLine(pendingLine, lineParity++, var9, var20, var3.lyricsScale, var5, var23.field_1772);
                     if (var21 != null) {
                        if (!var3.modernFollowCamera) {
                           captureLineWorldAnchor(var21, var3);
                           captureLineHudAnchor(var21, var3, var17 * clamp(var3.screenLyricsX, 0.05F, 0.95F), var18 * clamp(var3.screenLyricsY, 0.05F, 0.95F));
                        }

                        activeLine = var21;
                        lastSpawnedLineKey = pendingLine.index;
                     }

                     pendingLine = null;
                  }
               }

               if (activeLine != null) {
                  updateWordAnimations(activeLine, var9, var2 * var13);
               }

               if (exitingLine != null) {
                  updateWordAnimations(exitingLine, var9, var2 * var13);
               }
            } else {
               activeLine = null;
               exitingLine = null;
               pendingLine = null;
               lastSpawnedLineKey = Long.MIN_VALUE;
               lastPosMs = -1L;
            }
         } else {
            clear();
         }
      }
   }

   private static void reapplyFont(String var0) {
      class_310 var1 = class_310.method_1551();
      NebulaConfig var2 = ConfigManager.get();
      if (var1 != null && var1.field_1772 != null && var1.method_22683() != null && var2 != null) {
         int var3 = Math.max(1, var1.method_22683().method_4486());
         boolean var4 = var2.stickerPulseDimension == NebulaConfig.KineticDimension.MODE_3D;
         float var5 = var4 ? 220.0F : Math.max(120.0F, var3 * 0.6F);
         if (activeLine != null) {
            layoutLineWithFont(activeLine, var5, var2.lyricsScale, var0, var1.field_1772);
         }

         if (exitingLine != null) {
            layoutLineWithFont(exitingLine, var5, var2.lyricsScale, var0, var1.field_1772);
         }
      }
   }

   private static void updateWorldAnchor(NebulaConfig var0, float var1) {
      double var2 = clamp(3.6F * var0.lyricsDistance, 2.4F, 6.2F);
      double[] var4 = Proj.dir(Proj.yaw, Proj.pitch * 0.55F);
      double var5 = Proj.cx + var4[0] * var2;
      double var7 = Proj.cy + 0.25 + var0.floatHeight * 0.35F + var4[1] * var2;
      double var9 = Proj.cz + var4[2] * var2;
      if (!worldAnchorInit) {
         worldAnchorX = var5;
         worldAnchorY = var7;
         worldAnchorZ = var9;
         worldAnchorInit = true;
      } else {
         double var11 = var5 - worldAnchorX;
         double var13 = var7 - worldAnchorY;
         double var15 = var9 - worldAnchorZ;
         if (var11 * var11 + var13 * var13 + var15 * var15 > 144.0) {
            worldAnchorX = var5;
            worldAnchorY = var7;
            worldAnchorZ = var9;
         } else {
            float var17 = 1.0F - (float)Math.exp(-8.5F * var1);
            worldAnchorX += var11 * var17;
            worldAnchorY += var13 * var17;
            worldAnchorZ += var15 * var17;
         }
      }
   }

   public static void render(class_332 var0) {
      if (var0 != null) {
         class_310 var1 = class_310.method_1551();
         if (var1 != null && var1.field_1724 != null && var1.field_1687 != null && var1.field_1772 != null) {
            if (var1.field_1690 == null || !var1.field_1690.field_1842) {
               NebulaConfig var2 = ConfigManager.get();
               if (var2 != null
                  && var2.enabled
                  && var2.lyricsShown()
                  && var2.lyricsStyle == NebulaConfig.LyricsStyle.STICKER_PULSE
                  && var2.stickerPulseDimension != NebulaConfig.KineticDimension.MODE_3D
                  && !Hud.hideForScreenshot) {
                  if (lastTickFrameId != Anim.frameId()) {
                     tick();
                  }

                  float var3 = visibilityFade * Hud.focusA * clamp(var2.textOpacity, 0.1F, 1.0F);
                  if (!(var3 < 0.02F)) {
                     int var4 = var0.method_51421();
                     int var5 = var0.method_51443();
                     if (var4 > 0 && var5 > 0) {
                        float var6 = var4 * clamp(var2.screenLyricsX, 0.05F, 0.95F);
                        float var7 = var5 * clamp(var2.screenLyricsY, 0.05F, 0.95F);
                        class_327 var8 = var1.field_1772;
                        Matrix3x2fStack var9 = var0.method_51448();
                        boolean var10 = var2.glow && !var2.ultraPerf;
                        float var11 = resolveGlowStrength(var2);
                        int var12 = resolveCustomGlowRgb(var2);
                        if (exitingLine != null) {
                           renderLine2D(var0, var8, var9, exitingLine, var2, var6, var7, var4, var5, var3, var10, var11, var12);
                        }

                        if (activeLine != null) {
                           renderLine2D(var0, var8, var9, activeLine, var2, var6, var7, var4, var5, var3, var10, var11, var12);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void renderWorld(class_4587 var0, class_4597 var1) {
      NebulaConfig var2 = ConfigManager.get();
      if (var2 != null
         && var2.enabled
         && var2.lyricsShown()
         && var2.lyricsStyle == NebulaConfig.LyricsStyle.STICKER_PULSE
         && var2.stickerPulseDimension == NebulaConfig.KineticDimension.MODE_3D
         && !Hud.hideForScreenshot) {
         class_310 var3 = class_310.method_1551();
         if (var3 != null && var3.field_1687 != null && var3.field_1724 != null && var3.field_1772 != null) {
            if (lastTickFrameId != Anim.frameId()) {
               tick();
            }

            if (!worldAnchorInit) {
               updateWorldAnchor(var2, 0.016F);
            }

            float var4 = visibilityFade * Hud.focusA * clamp(var2.textOpacity, 0.1F, 1.0F);
            if (!(var4 < 0.02F) && (exitingLine != null || activeLine != null)) {
               if (var1 == null) {
                  var1 = var3.method_22940().method_23000();
               }

               class_4184 var5 = var3.field_1773.method_19418();
               class_243 var6 = var5.method_71156();
               class_327 var7 = var3.field_1772;
               float var8 = (float)Math.sin(Anim.seconds() * 1.55) * 0.02F;
               Matrix4f var9 = var0.method_23760().method_23761();
               boolean var10 = var2.glow && !var2.ultraPerf;
               float var11 = resolveGlowStrength(var2);
               int var12 = resolveCustomGlowRgb(var2);
               if (exitingLine != null) {
                  applyLineMatrix3D(var9, var6, exitingLine, var2, var8);
                  renderLine3D((class_4597)var1, var7, exitingLine, var4, var2.randomPosition, var10, var11, var12);
               }

               if (activeLine != null) {
                  applyLineMatrix3D(var9, var6, activeLine, var2, var8);
                  renderLine3D((class_4597)var1, var7, activeLine, var4, var2.randomPosition, var10, var11, var12);
               }

               if (var1 instanceof class_4598) {
                  ((class_4598)var1).method_22993();
               }
            }
         }
      }
   }

   private static void captureLineWorldAnchor(StickerPulseLyrics.StickerLine var0, NebulaConfig var1) {
      if (var0 != null && var1 != null) {
         double var2 = clamp(3.6F * var1.lyricsDistance, 2.4F, 6.2F);
         double[] var4 = Proj.dir(Proj.yaw, Proj.pitch * 0.55F);
         var0.ax = Proj.cx + var4[0] * var2;
         var0.ay = Proj.cy + 0.25 + var1.floatHeight * 0.35F + var4[1] * var2;
         var0.az = Proj.cz + var4[2] * var2;
         double var5 = Proj.cx - var0.ax;
         double var7 = Proj.cy - var0.ay;
         double var9 = Proj.cz - var0.az;
         double var11 = Math.sqrt(var5 * var5 + var9 * var9);
         var0.fixedYaw = var11 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var5, var9);
         var0.fixedPitch = var11 < 1.0E-4 ? 0.0F : clamp((float)Math.atan2(-var7, var11), -0.55F, 0.55F);
         var0.hasWorldAnchor = true;
      }
   }

   private static void captureLineHudAnchor(StickerPulseLyrics.StickerLine var0, NebulaConfig var1, float var2, float var3) {
      if (var0 != null && var1 != null && !(Proj.width <= 0.0F) && !(Proj.focal() <= 1.0)) {
         float var4 = clamp(3.6F * var1.lyricsDistance, 2.4F, 6.2F);
         Proj.unproject(var2, var3, var4, UNPROJ_BUF);
         var0.hudAx = Proj.cx + UNPROJ_BUF[0];
         var0.hudAy = Proj.cy + UNPROJ_BUF[1];
         var0.hudAz = Proj.cz + UNPROJ_BUF[2];
         var0.hudSpawnDist = var4;
         var0.hasHudAnchor = true;
      }
   }

   private static void applyLineMatrix3D(Matrix4f var0, class_243 var1, StickerPulseLyrics.StickerLine var2, NebulaConfig var3, float var4) {
      double var5;
      double var7;
      double var9;
      float var11;
      float var12;
      if (var3.modernFollowCamera) {
         var2.hasWorldAnchor = false;
         var5 = worldAnchorX;
         var7 = worldAnchorY;
         var9 = worldAnchorZ;
         double var13 = var1.field_1352 - var5;
         double var15 = var1.field_1351 - var7;
         double var17 = var1.field_1350 - var9;
         double var19 = Math.sqrt(var13 * var13 + var17 * var17);
         var11 = var19 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var13, var17);
         var12 = var19 < 1.0E-4 ? 0.0F : clamp((float)Math.atan2(-var15, var19), -0.78F, 0.78F);
      } else {
         if (!var2.hasWorldAnchor) {
            captureLineWorldAnchor(var2, var3);
         }

         var5 = var2.ax;
         var7 = var2.ay;
         var9 = var2.az;
         double var21 = var1.field_1352 - var5;
         double var22 = var1.field_1350 - var9;
         double var23 = Math.sin(var2.fixedYaw) * var21 + Math.cos(var2.fixedYaw) * var22;
         var11 = var23 < 0.0 ? var2.fixedYaw + (float) Math.PI : var2.fixedYaw;
         var12 = var23 < 0.0 ? -var2.fixedPitch : var2.fixedPitch;
      }

      BILLBOARD_Q.rotationYXZ(var11, var12, var4);
      LINE_MAT.set(var0);
      LINE_MAT.translate((float)(var5 - var1.field_1352), (float)(var7 - var1.field_1351), (float)(var9 - var1.field_1350));
      LINE_MAT.rotate(BILLBOARD_Q);
   }

   private static void updateWordAnimations(StickerPulseLyrics.StickerLine var0, long var1, float var3) {
      for (int var4 = 0; var4 < var0.words.length; var4++) {
         StickerPulseLyrics.StickerWord var5 = var0.words[var4];
         if (!var0.exiting && !var5.revealed && var1 >= var5.revealMs) {
            var5.revealed = true;
            var5.revealAge = 0.0F;
         } else if (var5.revealed) {
            var5.revealAge += var3;
         }
      }
   }

   private static void renderLine2D(
      class_332 var0,
      class_327 var1,
      Matrix3x2fStack var2,
      StickerPulseLyrics.StickerLine var3,
      NebulaConfig var4,
      float var5,
      float var6,
      int var7,
      int var8,
      float var9,
      boolean var10,
      float var11,
      int var12
   ) {
      float var13 = var3.exiting ? clamp(var3.exitAge / 0.16F, 0.0F, 1.0F) : 0.0F;
      if (!var3.exiting || !(var13 >= 1.0F)) {
         float var14 = var13 * var13 * (3.0F - 2.0F * var13);
         float var15 = var3.exiting ? 1.0F - 0.13999999F * var14 : 1.0F;
         float var16 = var9 * (var3.exiting ? 1.0F - var14 : 1.0F);
         if (!(var16 < 0.02F)) {
            float var17 = var5;
            float var18 = var6;
            float var19 = 1.0F;
            if (var4.modernFollowCamera) {
               var3.hasHudAnchor = false;
            } else {
               if (!var3.hasHudAnchor) {
                  captureLineHudAnchor(var3, var4, var5, var6);
               }

               if (var3.hasHudAnchor) {
                  if (!Proj.project(var3.hudAx, var3.hudAy, var3.hudAz, PROJ_BUF)) {
                     return;
                  }

                  double var20 = Math.max(var7, var8) * 0.75;
                  if (!Proj.onScreen(PROJ_BUF, var20)) {
                     return;
                  }

                  var17 = (float)PROJ_BUF[0];
                  var18 = (float)PROJ_BUF[1];
                  var19 = clamp(var3.hudSpawnDist / Math.max(0.6F, (float)PROJ_BUF[2]), 0.45F, 1.85F);
               }
            }

            if (var4.randomPosition) {
               float var44 = Math.max(0.0F, var7 * 0.45F - var3.halfSpanW * var15);
               float var21 = var3.randSide * (0.08F + 0.1F * var3.randHashX) * var7;
               var17 += clamp(var21, -var44, var44) * var19;
               var18 += (var3.randHashY - 0.5F) * 0.055F * var8 * var19;
            }

            float var45 = 9.0F / var3.fontH;
            int var46 = Math.max(1, Math.round(var3.fontH / 9.0F));
            int var22 = Math.max(var46 * 3, Math.round(var46 * (2.6F + 0.85F * var11)));
            int var23 = Themes.current().a() & 16777215;

            for (int var24 = 0; var24 < var3.words.length; var24++) {
               StickerPulseLyrics.StickerWord var25 = var3.words[var24];
               if (var25.revealed) {
                  float var26 = clamp(var25.revealAge / 0.22F, 0.0F, 1.0F);
                  float var27 = evalStretchScaleX(var26);
                  float var28 = evalBounceScaleY(var26);
                  float var29 = clamp(var26 / 0.24F, 0.0F, 1.0F);
                  int var30 = Math.round(var16 * var29 * 255.0F);
                  if (var30 >= 6) {
                     if (var30 > 255) {
                        var30 = 255;
                     }

                     float var31 = var17 + var25.relX * var15 * var19;
                     float var32 = var18 + var25.relY * var15 * var19;
                     float var33 = var25.baseScale * var27 * var15 * var19 * var45;
                     float var34 = var25.baseScale * var28 * var15 * var19 * var45;
                     int var35 = var25.inverted ? 1052694 : 16777215;
                     int var36 = var25.inverted ? 16119807 : 1052694;
                     int var37 = var30 << 24 | var35;
                     int var38 = var30 << 24 | var36;
                     int var39 = Math.round(-var25.rawEmW * 0.5F);
                     int var40 = Math.round(-var3.fontH * 0.5F + var3.fontH * var25.yShift);
                     var2.pushMatrix();
                     var2.translate(var31, var32);
                     var2.scale(var33, var34);
                     if (var10 && var11 > 0.02F) {
                        int var41 = Math.min(195, Math.round(var30 * (0.13F + 0.23F * var11)));
                        if (var41 >= 8) {
                           int var42 = var12 != 0 ? var12 : var23;
                           int var43 = var41 << 24 | var42;
                           var0.method_51439(var1, var25.textComp, var39 - var22, var40 - var22, var43, false);
                           var0.method_51439(var1, var25.textComp, var39 + var22, var40 - var22, var43, false);
                           var0.method_51439(var1, var25.textComp, var39 - var22, var40 + var22, var43, false);
                           var0.method_51439(var1, var25.textComp, var39 + var22, var40 + var22, var43, false);
                        }
                     }

                     for (int var47 = -2; var47 <= 2; var47++) {
                        for (int var48 = -2; var48 <= 2; var48++) {
                           if ((var47 != 0 || var48 != 0) && (Math.abs(var47) != 2 || Math.abs(var48) != 2)) {
                              var0.method_51439(var1, var25.textComp, var39 + var47 * var46, var40 + var48 * var46, var38, false);
                           }
                        }
                     }

                     var0.method_51439(var1, var25.textComp, var39, var40, var37, false);
                     var2.popMatrix();
                  }
               }
            }
         }
      }
   }

   private static void renderLine3D(
      class_4597 var0, class_327 var1, StickerPulseLyrics.StickerLine var2, float var3, boolean var4, boolean var5, float var6, int var7
   ) {
      float var8 = var2.exiting ? clamp(var2.exitAge / 0.16F, 0.0F, 1.0F) : 0.0F;
      if (!var2.exiting || !(var8 >= 1.0F)) {
         float var9 = var8 * var8 * (3.0F - 2.0F * var8);
         float var10 = var2.exiting ? 1.0F - 0.13999999F * var9 : 1.0F;
         float var11 = var3 * (var2.exiting ? 1.0F - var9 : 1.0F);
         if (!(var11 < 0.02F)) {
            float var12 = var4 ? var2.randSide * (0.42F + 0.52F * var2.randHashX) : 0.0F;
            float var13 = var4 ? (var2.randHashY - 0.5F) * 0.28F : 0.0F;
            float var14 = 9.0F / var2.fontH;
            float var15 = var2.fontH / 9.0F;
            float var16 = var15 * (2.6F + 0.85F * var6);
            int var17 = Themes.current().a() & 16777215;

            for (int var18 = 0; var18 < var2.words.length; var18++) {
               StickerPulseLyrics.StickerWord var19 = var2.words[var18];
               if (var19.revealed) {
                  float var20 = clamp(var19.revealAge / 0.22F, 0.0F, 1.0F);
                  float var21 = evalStretchScaleX(var20);
                  float var22 = evalBounceScaleY(var20);
                  float var23 = clamp(var20 / 0.24F, 0.0F, 1.0F);
                  int var24 = Math.round(var11 * var23 * 255.0F);
                  if (var24 >= 18) {
                     if (var24 > 255) {
                        var24 = 255;
                     }

                     float var25 = var12 + var19.relX * var10 * 0.022F;
                     float var26 = var13 - var19.relY * var10 * 0.022F;
                     float var27 = var19.baseScale * var21 * var10 * var14 * 0.022F;
                     float var28 = var19.baseScale * var22 * var10 * var14 * 0.022F;
                     float var29 = var19.baseScale * var10 * var14 * 0.022F;
                     WORD_MAT.set(LINE_MAT);
                     WORD_MAT.translate(var25, var26, 0.0F);
                     WORD_MAT.scale(var27, -var28, var29);
                     float var30 = -var19.rawEmW * 0.5F;
                     float var31 = -var2.fontH * 0.5F + var2.fontH * var19.yShift;
                     int var32 = var19.inverted ? 1052694 : 16777215;
                     int var33 = var19.inverted ? 16119807 : 1052694;
                     int var34 = var24 << 24 | var32;
                     int var35 = var24 << 24 | var33;
                     if (var5 && var6 > 0.02F) {
                        int var36 = Math.min(195, Math.round(var24 * (0.16F + 0.25F * var6)));
                        if (var36 >= 20) {
                           int var37 = var7 != 0 ? var7 : var17;
                           int var38 = var36 << 24 | var37;
                           DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.2F);
                           var1.method_27522(var19.textComp, var30 - var16, var31 - var16, var38, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                           var1.method_27522(var19.textComp, var30 + var16, var31 - var16, var38, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                           var1.method_27522(var19.textComp, var30 - var16, var31 + var16, var38, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                           var1.method_27522(var19.textComp, var30 + var16, var31 + var16, var38, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                        }
                     }

                     DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);

                     for (int var39 = -2; var39 <= 2; var39++) {
                        for (int var40 = -2; var40 <= 2; var40++) {
                           if ((var39 != 0 || var40 != 0) && (Math.abs(var39) != 2 || Math.abs(var40) != 2)) {
                              var1.method_27522(
                                 var19.textComp,
                                 var30 + var39 * var15,
                                 var31 + var40 * var15,
                                 var35,
                                 false,
                                 DRAW_MAT,
                                 var0,
                                 class_6415.field_33993,
                                 0,
                                 15728880
                              );
                           }
                        }
                     }

                     DRAW_MAT.set(WORD_MAT);
                     var1.method_27522(var19.textComp, var30, var31, var34, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                  }
               }
            }
         }
      }
   }

   private static float evalStretchScaleX(float var0) {
      if (var0 >= 1.0F) {
         return 1.0F;
      } else if (var0 < 0.56F) {
         float var4 = var0 / 0.56F;
         float var5 = 1.0F - var4;
         float var6 = 1.0F - var5 * var5 * var5;
         return 1.45F + -0.51000005F * var6;
      } else {
         float var1 = (var0 - 0.56F) / 0.44F;
         float var2 = 1.0F - var1;
         float var3 = 1.0F - var2 * var2;
         return 0.94F + 0.060000002F * var3;
      }
   }

   private static float evalBounceScaleY(float var0) {
      if (var0 >= 1.0F) {
         return 1.0F;
      } else if (var0 < 0.56F) {
         float var4 = var0 / 0.56F;
         float var5 = 1.0F - var4;
         float var6 = 1.0F - var5 * var5 * var5;
         return 0.78F + 0.27999997F * var6;
      } else {
         float var1 = (var0 - 0.56F) / 0.44F;
         float var2 = 1.0F - var1;
         float var3 = 1.0F - var2 * var2;
         return 1.06F + -0.059999943F * var3;
      }
   }

   private static StickerPulseLyrics.StickerLine buildLine(Lyrics.Line var0, int var1, long var2, float var4, float var5, String var6, class_327 var7) {
      if (var0 == null) {
         return null;
      }

      List var8 = var0.words;
      int var9 = var8 != null ? var8.size() : 0;
      String[] var10 = null;
      if (var9 == 0) {
         String var11 = var0.text != null ? var0.text.trim() : "";
         if (var11.isEmpty()) {
            return null;
         }

         var10 = var11.split("\\s+");
         var9 = var10.length;
      }

      if (var9 <= 0) {
         return null;
      }

      StickerPulseLyrics.StickerWord[] var20 = new StickerPulseLyrics.StickerWord[var9];
      long var12 = var0.start - 40L;

      for (int var14 = 0; var14 < var9; var14++) {
         String var15;
         long var16;
         if (var8 != null && !var8.isEmpty()) {
            Lyrics.Word var23 = (Lyrics.Word)var8.get(var14);
            var15 = var23.text != null ? var23.text : "";
            var16 = var23.start;
         } else {
            var15 = var10[var14];
            long var18 = Math.max(300L, var0.end - var0.start);
            var16 = var0.start + var18 * var14 / Math.max(1, var9);
         }

         if (var16 <= var12) {
            var16 = var12 + 45L;
         }

         var12 = var16;
         String var24 = Lyrics.show(var15);
         if (var24 == null) {
            var24 = "";
         }

         StickerPulseLyrics.StickerWord var19 = new StickerPulseLyrics.StickerWord();
         var19.rawText = var15;
         var19.text = var24;
         var19.revealMs = var16;
         var19.revealed = var2 >= var16;
         var19.revealAge = var19.revealed ? Math.min(0.22F, Math.max(0.0F, (float)(var2 - var16) / 1000.0F)) : 0.0F;
         var19.inverted = (var1 + var14 & 1) == 1;
         var20[var14] = var19;
      }

      long var21 = var0.index * 7919L + lastSongSeq * 104729L + var1 * 31L;
      StickerPulseLyrics.StickerLine var22 = new StickerPulseLyrics.StickerLine();
      var22.lineIndex = var0.index;
      var22.lineEndMs = var0.end;
      var22.words = var20;
      var22.randSide = (var1 & 1) == 0 ? -1.0F : 1.0F;
      var22.randHashX = Anim.hash01(var21 ^ 5871781006564002453L);
      var22.randHashY = Anim.hash01(var21 ^ -7723592293110705685L);
      layoutLineWithFont(var22, var4, var5, var6, var7);
      return var22;
   }

   private static void layoutLineWithFont(StickerPulseLyrics.StickerLine var0, float var1, float var2, String var3, class_327 var4) {
      if (var0 != null && var0.words != null && var0.words.length != 0 && var4 != null) {
         float var5 = clamp(var2, 0.65F, 1.85F) * 1.32F;
         float var6 = Math.max(1.0F, Fonts.height(var3));
         var0.fontH = var6;
         float var7 = Math.max(3.0F, Fonts.unitWidth(" ", var3, var4) * 9.0F);
         StickerPulseLyrics.StickerWord[] var8 = var0.words;
         int var9 = var8.length;
         float var10 = 0.0F;

         for (int var11 = 0; var11 < var9; var11++) {
            StickerPulseLyrics.StickerWord var12 = var8[var11];
            String var13 = Lyrics.show(var12.rawText != null ? var12.rawText : var12.text);
            if (var13 == null) {
               var13 = "";
            }

            var12.text = var13;
            var12.textComp = Fonts.text(var13, var3);
            var12.yShift = Fonts.yShift(var3, Fonts.capsOnly(var13));
            float var14 = Fonts.unitWidth(var13, var3, var4);
            var12.normWidth = Math.max(4.0F, var14 * 9.0F);
            var12.rawEmW = Math.max(4.0F, var14 * var6);
            var10 += var12.normWidth;
            if (var11 < var9 - 1) {
               var10 += var7;
            }
         }

         if (var9 != 1 && !(var10 * var5 <= var1)) {
            int var20 = 1;
            float var22 = Float.MAX_VALUE;
            float var23 = 0.0F;
            float var24 = 0.0F;

            for (int var15 = 1; var15 < var9; var15++) {
               float var16 = measureRangeNormWidth(var8, 0, var15, var7);
               float var17 = measureRangeNormWidth(var8, var15, var9, var7);
               float var18 = Math.max(var16, var17);
               if (var18 < var22) {
                  var22 = var18;
                  var20 = var15;
                  var23 = var16;
                  var24 = var17;
               }
            }

            float var25 = var22 * var5;
            float var26 = var25 > var1 && var25 > 1.0F ? var1 / var25 : 1.0F;
            float var27 = var5 * var26;
            float var28 = 15.0F * var27;
            layoutCenteredRow(var8, 0, var20, var23, var7, -var28 * 0.5F, var27);
            layoutCenteredRow(var8, var20, var9, var24, var7, var28 * 0.5F, var27);
            var0.halfSpanW = var22 * var27 * 0.5F;
         } else {
            float var19 = var10 * var5 > var1 && var10 > 1.0F ? var1 / (var10 * var5) : 1.0F;
            float var21 = var5 * var19;
            layoutCenteredRow(var8, 0, var9, var10, var7, 0.0F, var21);
            var0.halfSpanW = var10 * var21 * 0.5F;
         }
      }
   }

   private static float measureRangeNormWidth(StickerPulseLyrics.StickerWord[] var0, int var1, int var2, float var3) {
      float var4 = 0.0F;

      for (int var5 = var1; var5 < var2; var5++) {
         var4 += var0[var5].normWidth;
         if (var5 < var2 - 1) {
            var4 += var3;
         }
      }

      return var4;
   }

   private static void layoutCenteredRow(StickerPulseLyrics.StickerWord[] var0, int var1, int var2, float var3, float var4, float var5, float var6) {
      float var7 = -var3 * 0.5F * var6;

      for (int var8 = var1; var8 < var2; var8++) {
         StickerPulseLyrics.StickerWord var9 = var0[var8];
         float var10 = var9.normWidth * var6;
         var9.relX = var7 + var10 * 0.5F;
         var9.relY = var5;
         var9.baseScale = var6;
         var7 += var10 + var4 * var6;
      }
   }

   private static String resolveFont(NebulaConfig var0) {
      return var0 != null && var0.font != null && !var0.font.isEmpty() ? var0.font : "righteous";
   }

   private static float resolveGlowStrength(NebulaConfig var0) {
      if (var0 == null) {
         return 0.7F;
      }

      float var1 = var0.beatGlow ? Hud.beat * 0.35F : 0.0F;
      return clamp(var0.glowIntensity + var1, 0.0F, 1.65F);
   }

   private static int resolveCustomGlowRgb(NebulaConfig var0) {
      return var0 != null && var0.glowColor != 0 ? var0.glowColor & 16777215 : 0;
   }

   private static float approachExp(float var0, float var1, float var2, float var3) {
      float var4 = 1.0F - (float)Math.exp(-var2 * var3);
      float var5 = var0 + (var1 - var0) * var4;
      return Math.abs(var1 - var5) < 5.0E-4F ? var1 : var5;
   }

   private static float clamp(float var0, float var1, float var2) {
      return var0 < var1 ? var1 : (var0 > var2 ? var2 : var0);
   }

   private static final class StickerLine {
      int lineIndex;
      long lineEndMs;
      float fontH = 9.0F;
      float halfSpanW = 0.0F;
      float randSide = 1.0F;
      float randHashX = 0.5F;
      float randHashY = 0.5F;
      boolean hasWorldAnchor = false;
      double ax = 0.0;
      double ay = 0.0;
      double az = 0.0;
      float fixedYaw = 0.0F;
      float fixedPitch = 0.0F;
      boolean hasHudAnchor = false;
      double hudAx = 0.0;
      double hudAy = 0.0;
      double hudAz = 0.0;
      float hudSpawnDist = 3.6F;
      StickerPulseLyrics.StickerWord[] words;
      boolean exiting = false;
      float exitAge = 0.0F;
   }

   private static final class StickerWord {
      String rawText;
      String text;
      class_5250 textComp;
      float normWidth;
      float rawEmW;
      float yShift;
      float relX;
      float relY;
      float baseScale;
      boolean inverted;
      long revealMs;
      boolean revealed;
      float revealAge;
   }
}
