package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.util.Anim;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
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

public final class CollagePopLyrics {
   private static final int LIGHT = 15728880;
   private static final float POP_IN_SECONDS = 0.18F;
   private static final float EXIT_SECONDS = 0.18F;
   private static final float EXIT_MIN_SCALE = 0.75F;
   private static final float MAX_CLUSTER_WIDTH_RATIO = 0.6F;
   private static final float ANCHOR_Y_RATIO = 0.25F;
   private static final float WORLD_METER_PER_PX = 0.022F;
   private static final int BLOCK_SHADOW_RGB = 1972262;
   private static final int[] EDITORIAL_PALETTE = new int[]{16777215, 16758741, 10413311, 16767374};
   private static final Set<String> CONNECTOR_WORDS = new HashSet<>(
      List.of(
         "to",
         "the",
         "my",
         "a",
         "an",
         "in",
         "on",
         "of",
         "at",
         "by",
         "for",
         "is",
         "am",
         "be",
         "it",
         "or",
         "so",
         "we",
         "he",
         "she",
         "me",
         "you",
         "got",
         "and",
         "but",
         "are",
         "was",
         "were",
         "had",
         "has",
         "have",
         "can",
         "all",
         "not",
         "our",
         "her",
         "his",
         "out",
         "up",
         "no",
         "if",
         "as",
         "i",
         "im",
         "oh",
         "ah",
         "ya",
         "us",
         "do",
         "go",
         "let",
         "too",
         "now",
         "see",
         "way",
         "one",
         "two",
         "dan",
         "di",
         "ke",
         "ku",
         "mu",
         "ini",
         "itu",
         "tak",
         "kau",
         "aku",
         "dia",
         "dari",
         "yang",
         "untuk"
      )
   );
   private static CollagePopLyrics.CollageCluster activeCluster = null;
   private static CollagePopLyrics.CollageCluster exitingCluster = null;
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

   private CollagePopLyrics() {
   }

   public static void onEvent(MediaManager.Event var0) {
      if (var0 != null && (var0.type() == MediaManager.EventType.SONG || var0.type() == MediaManager.EventType.STOP)) {
         clear();
      }
   }

   public static void clear() {
      activeCluster = null;
      exitingCluster = null;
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
         if (var3 != null && var4 != null && var3.enabled && var3.lyricsShown() && var3.lyricsStyle == NebulaConfig.LyricsStyle.COLLAGE_POP) {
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
            if (var3.collagePopDimension == NebulaConfig.KineticDimension.MODE_3D) {
               updateWorldAnchor(var3, var2);
            }

            if (var4.hasPlaybackStarted() && var9 >= 0L) {
               if (lastPosMs >= 0L && var9 < lastPosMs - 1500L) {
                  activeCluster = null;
                  exitingCluster = null;
                  pendingLine = null;
                  lastSpawnedLineKey = Long.MIN_VALUE;
               }

               lastPosMs = var9;
               float var13 = Math.max(0.4F, var3.animSpeed);
               Lyrics.Line var14 = var11 != null && !var11.lines.isEmpty() ? var11.lastStartedBefore(var9) : null;
               boolean var15 = var7 && var14 != null && var9 <= var14.end + 350L && var9 - var14.start < 8500L;
               if (activeCluster != null) {
                  boolean var16 = !var15 || var14 != null && var14.index != activeCluster.lineIndex || var9 > activeCluster.lineEndMs + 320L;
                  if (var16) {
                     exitingCluster = activeCluster;
                     exitingCluster.exiting = true;
                     exitingCluster.exitAge = 0.0F;
                     activeCluster = null;
                  }
               }

               if (exitingCluster != null) {
                  exitingCluster.exitAge += var2 * var13;
                  if (exitingCluster.exitAge >= 0.18F) {
                     exitingCluster = null;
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

               if (exitingCluster == null && activeCluster == null && pendingLine != null) {
                  class_310 var23 = class_310.method_1551();
                  if (var23 != null && var23.field_1772 != null && var23.method_22683() != null) {
                     int var17 = Math.max(1, var23.method_22683().method_4486());
                     int var18 = Math.max(1, var23.method_22683().method_4502());
                     boolean var19 = var3.collagePopDimension == NebulaConfig.KineticDimension.MODE_3D;
                     float var20 = var19 ? 220.0F : Math.max(120.0F, var17 * 0.6F);
                     CollagePopLyrics.CollageCluster var21 = buildCluster(pendingLine, lineParity++, var9, var20, var3.lyricsScale, var5, var23.field_1772);
                     if (var21 != null) {
                        if (!var3.modernFollowCamera) {
                           captureClusterWorldAnchor(var21, var3);
                           captureClusterHudAnchor(
                              var21, var3, var17 * clamp(var3.screenLyricsX, 0.05F, 0.95F), var18 * clamp(var3.screenLyricsY, 0.05F, 0.95F)
                           );
                        }

                        activeCluster = var21;
                        lastSpawnedLineKey = pendingLine.index;
                     }

                     pendingLine = null;
                  }
               }

               if (activeCluster != null) {
                  updateWordAnimations(activeCluster, var9, var2 * var13);
               }

               if (exitingCluster != null) {
                  updateWordAnimations(exitingCluster, var9, var2 * var13);
               }
            } else {
               activeCluster = null;
               exitingCluster = null;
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
         boolean var4 = var2.collagePopDimension == NebulaConfig.KineticDimension.MODE_3D;
         float var5 = var4 ? 220.0F : Math.max(120.0F, var3 * 0.6F);
         if (activeCluster != null) {
            layoutClusterWithFont(activeCluster, var5, var2.lyricsScale, var0, var1.field_1772);
         }

         if (exitingCluster != null) {
            layoutClusterWithFont(exitingCluster, var5, var2.lyricsScale, var0, var1.field_1772);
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
                  && var2.lyricsStyle == NebulaConfig.LyricsStyle.COLLAGE_POP
                  && var2.collagePopDimension != NebulaConfig.KineticDimension.MODE_3D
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
                        if (exitingCluster != null) {
                           renderCluster2D(var0, var8, var9, exitingCluster, var2, var6, var7, var4, var5, var3, var10, var11, var12);
                        }

                        if (activeCluster != null) {
                           renderCluster2D(var0, var8, var9, activeCluster, var2, var6, var7, var4, var5, var3, var10, var11, var12);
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
         && var2.lyricsStyle == NebulaConfig.LyricsStyle.COLLAGE_POP
         && var2.collagePopDimension == NebulaConfig.KineticDimension.MODE_3D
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
            if (!(var4 < 0.02F) && (exitingCluster != null || activeCluster != null)) {
               if (var1 == null) {
                  var1 = var3.method_22940().method_23000();
               }

               class_4184 var5 = var3.field_1773.method_19418();
               class_243 var6 = var5.method_71156();
               class_327 var7 = var3.field_1772;
               float var8 = (float)Math.sin(Anim.seconds() * 1.35) * 0.022F;
               Matrix4f var9 = var0.method_23760().method_23761();
               boolean var10 = var2.glow && !var2.ultraPerf;
               float var11 = resolveGlowStrength(var2);
               int var12 = resolveCustomGlowRgb(var2);
               if (exitingCluster != null) {
                  applyClusterMatrix3D(var9, var6, exitingCluster, var2, var8);
                  renderCluster3D((class_4597)var1, var7, exitingCluster, var4, var2.randomPosition, var10, var11, var12);
               }

               if (activeCluster != null) {
                  applyClusterMatrix3D(var9, var6, activeCluster, var2, var8);
                  renderCluster3D((class_4597)var1, var7, activeCluster, var4, var2.randomPosition, var10, var11, var12);
               }

               if (var1 instanceof class_4598) {
                  ((class_4598)var1).method_22993();
               }
            }
         }
      }
   }

   private static void captureClusterWorldAnchor(CollagePopLyrics.CollageCluster var0, NebulaConfig var1) {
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

   private static void captureClusterHudAnchor(CollagePopLyrics.CollageCluster var0, NebulaConfig var1, float var2, float var3) {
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

   private static void applyClusterMatrix3D(Matrix4f var0, class_243 var1, CollagePopLyrics.CollageCluster var2, NebulaConfig var3, float var4) {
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
            captureClusterWorldAnchor(var2, var3);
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

   private static void updateWordAnimations(CollagePopLyrics.CollageCluster var0, long var1, float var3) {
      for (int var4 = 0; var4 < var0.words.length; var4++) {
         CollagePopLyrics.CollageWord var5 = var0.words[var4];
         if (!var0.exiting && !var5.revealed && var1 >= var5.revealMs) {
            var5.revealed = true;
            var5.revealAge = 0.0F;
         } else if (var5.revealed) {
            var5.revealAge += var3;
         }
      }
   }

   private static void renderCluster2D(
      class_332 var0,
      class_327 var1,
      Matrix3x2fStack var2,
      CollagePopLyrics.CollageCluster var3,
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
      float var13 = var3.exiting ? clamp(var3.exitAge / 0.18F, 0.0F, 1.0F) : 0.0F;
      if (!var3.exiting || !(var13 >= 1.0F)) {
         float var14 = var13 * var13 * (3.0F - 2.0F * var13);
         float var15 = var3.exiting ? 1.0F - 0.25F * var14 : 1.0F;
         float var16 = var9 * (var3.exiting ? 1.0F - var14 : 1.0F);
         if (!(var16 < 0.02F)) {
            float var17 = var5;
            float var18 = var6;
            float var19 = 1.0F;
            if (var4.modernFollowCamera) {
               var3.hasHudAnchor = false;
            } else {
               if (!var3.hasHudAnchor) {
                  captureClusterHudAnchor(var3, var4, var5, var6);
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
               float var40 = Math.max(0.0F, var7 * 0.45F - var3.halfSpanW * var15);
               float var21 = var3.randSide * (0.08F + 0.1F * var3.randHashX) * var7;
               var17 += clamp(var21, -var40, var40) * var19;
               var18 += (var3.randHashY - 0.5F) * 0.055F * var8 * var19;
            }

            float var41 = 9.0F / var3.fontH;
            int var42 = Math.max(1, Math.round(var3.fontH / 9.0F));
            int var22 = Math.max(var42, Math.round(var42 * (1.2F + 0.65F * var11)));

            for (int var23 = 0; var23 < var3.words.length; var23++) {
               CollagePopLyrics.CollageWord var24 = var3.words[var23];
               if (var24.revealed) {
                  float var25 = clamp(var24.revealAge / 0.18F, 0.0F, 1.0F);
                  float var26 = evalPunchyPopScale(var25);
                  float var27 = clamp(var25 / 0.35F, 0.0F, 1.0F);
                  float var28 = var16 * var27;
                  int var29 = Math.round(var28 * 255.0F);
                  if (var29 >= 6) {
                     if (var29 > 255) {
                        var29 = 255;
                     }

                     float var30 = var17 + var24.relX * var15 * var19;
                     float var31 = var18 + var24.relY * var15 * var19;
                     float var32 = var24.scale * var26 * var15 * var19 * var41;
                     int var33 = var29 << 24 | 1972262;
                     int var34 = var29 << 24 | var24.colorRgb & 16777215;
                     int var35 = Math.round(-var24.rawEmW * 0.5F);
                     int var36 = Math.round(-var3.fontH * 0.5F + var3.fontH * var24.yShift);
                     var2.pushMatrix();
                     var2.translate(var30, var31);
                     var2.scale(var32, var32);
                     if (var10 && var11 > 0.02F) {
                        int var37 = Math.min(200, Math.round(var29 * (0.14F + 0.24F * var11)));
                        if (var37 >= 8) {
                           int var38 = var12 != 0 ? var12 : var24.colorRgb & 16777215;
                           int var39 = var37 << 24 | var38;
                           var0.method_51439(var1, var24.textComp, var35 - var22, var36 - var22, var39, false);
                           var0.method_51439(var1, var24.textComp, var35 + var22, var36 - var22, var39, false);
                           var0.method_51439(var1, var24.textComp, var35 - var22, var36 + var22, var39, false);
                           var0.method_51439(var1, var24.textComp, var35 + var22, var36 + var22, var39, false);
                        }
                     }

                     var0.method_51439(var1, var24.textComp, var35 + var42 * 3, var36 + var42 * 3, var33, false);
                     var0.method_51439(var1, var24.textComp, var35 + var42 * 2, var36 + var42 * 2, var33, false);
                     var0.method_51439(var1, var24.textComp, var35 + var42, var36 + var42, var33, false);
                     var0.method_51439(var1, var24.textComp, var35, var36, var34, false);
                     var2.popMatrix();
                  }
               }
            }
         }
      }
   }

   private static void renderCluster3D(
      class_4597 var0, class_327 var1, CollagePopLyrics.CollageCluster var2, float var3, boolean var4, boolean var5, float var6, int var7
   ) {
      float var8 = var2.exiting ? clamp(var2.exitAge / 0.18F, 0.0F, 1.0F) : 0.0F;
      if (!var2.exiting || !(var8 >= 1.0F)) {
         float var9 = var8 * var8 * (3.0F - 2.0F * var8);
         float var10 = var2.exiting ? 1.0F - 0.25F * var9 : 1.0F;
         float var11 = var3 * (var2.exiting ? 1.0F - var9 : 1.0F);
         if (!(var11 < 0.02F)) {
            float var12 = var4 ? var2.randSide * (0.42F + 0.52F * var2.randHashX) : 0.0F;
            float var13 = var4 ? (var2.randHashY - 0.5F) * 0.28F : 0.0F;
            float var14 = 9.0F / var2.fontH;
            float var15 = var2.fontH / 9.0F;
            float var16 = var15 * (1.25F + 0.65F * var6);

            for (int var17 = 0; var17 < var2.words.length; var17++) {
               CollagePopLyrics.CollageWord var18 = var2.words[var17];
               if (var18.revealed) {
                  float var19 = clamp(var18.revealAge / 0.18F, 0.0F, 1.0F);
                  float var20 = evalPunchyPopScale(var19);
                  float var21 = clamp(var19 / 0.35F, 0.0F, 1.0F);
                  int var22 = Math.round(var11 * var21 * 255.0F);
                  if (var22 >= 18) {
                     if (var22 > 255) {
                        var22 = 255;
                     }

                     float var23 = var12 + var18.relX * var10 * 0.022F;
                     float var24 = var13 - var18.relY * var10 * 0.022F;
                     float var25 = var18.scale * var20 * var10 * var14 * 0.022F;
                     WORD_MAT.set(LINE_MAT);
                     WORD_MAT.translate(var23, var24, 0.0F);
                     WORD_MAT.scale(var25, -var25, var25);
                     float var26 = -var18.rawEmW * 0.5F;
                     float var27 = -var2.fontH * 0.5F + var2.fontH * var18.yShift;
                     int var28 = var22 << 24 | 1972262;
                     int var29 = var22 << 24 | var18.colorRgb & 16777215;
                     if (var5 && var6 > 0.02F) {
                        int var30 = Math.min(200, Math.round(var22 * (0.18F + 0.26F * var6)));
                        if (var30 >= 20) {
                           int var31 = var7 != 0 ? var7 : var18.colorRgb & 16777215;
                           int var32 = var30 << 24 | var31;
                           DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.22F);
                           var1.method_27522(var18.textComp, var26 - var16, var27 - var16, var32, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                           var1.method_27522(var18.textComp, var26 + var16, var27 - var16, var32, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                           var1.method_27522(var18.textComp, var26 - var16, var27 + var16, var32, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                           var1.method_27522(var18.textComp, var26 + var16, var27 + var16, var32, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                        }
                     }

                     DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.15F);
                     var1.method_27522(
                        var18.textComp, var26 + var15 * 3.0F, var27 + var15 * 3.0F, var28, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880
                     );
                     DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.1F);
                     var1.method_27522(
                        var18.textComp, var26 + var15 * 2.0F, var27 + var15 * 2.0F, var28, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880
                     );
                     DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.05F);
                     var1.method_27522(var18.textComp, var26 + var15, var27 + var15, var28, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                     DRAW_MAT.set(WORD_MAT);
                     var1.method_27522(var18.textComp, var26, var27, var29, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880);
                  }
               }
            }
         }
      }
   }

   private static float evalPunchyPopScale(float var0) {
      if (var0 >= 1.0F) {
         return 1.0F;
      } else if (var0 < 0.62F) {
         float var4 = var0 / 0.62F;
         float var5 = 1.0F - var4;
         float var6 = 1.0F - var5 * var5 * var5;
         return 0.35F + 0.80999994F * var6;
      } else {
         float var1 = (var0 - 0.62F) / 0.38F;
         float var2 = 1.0F - var1;
         float var3 = 1.0F - var2 * var2;
         return 1.16F - 0.15999997F * var3;
      }
   }

   private static CollagePopLyrics.CollageCluster buildCluster(Lyrics.Line var0, int var1, long var2, float var4, float var5, String var6, class_327 var7) {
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

      CollagePopLyrics.CollageWord[] var26 = new CollagePopLyrics.CollageWord[var9];
      String[] var12 = new String[var9];
      boolean[] var13 = new boolean[var9];
      int var14 = 0;
      long var15 = var0.start - 40L;

      for (int var17 = 0; var17 < var9; var17++) {
         String var18;
         long var19;
         if (var8 != null && !var8.isEmpty()) {
            Lyrics.Word var33 = (Lyrics.Word)var8.get(var17);
            var18 = var33.text != null ? var33.text : "";
            var19 = var33.start;
         } else {
            var18 = var10[var17];
            long var21 = Math.max(300L, var0.end - var0.start);
            var19 = var0.start + var21 * var17 / Math.max(1, var9);
         }

         if (var19 <= var15) {
            var19 = var15 + 45L;
         }

         var15 = var19;
         String var34 = Lyrics.show(var18);
         if (var34 == null) {
            var34 = "";
         }

         String var22 = stripPunctuation(var34).toLowerCase(Locale.ROOT);
         var12[var17] = var22;
         boolean var23 = var22.isEmpty() || CONNECTOR_WORDS.contains(var22);
         boolean var24 = !var23 && var22.length() > 4;
         var13[var17] = var24;
         if (var24) {
            var14++;
         }

         CollagePopLyrics.CollageWord var25 = new CollagePopLyrics.CollageWord();
         var25.rawText = var18;
         var25.text = var34;
         var25.cleanToken = var22;
         var25.revealMs = var19;
         var25.revealed = var2 >= var19;
         var25.revealAge = var25.revealed ? Math.min(0.18F, Math.max(0.0F, (float)(var2 - var19) / 1000.0F)) : 0.0F;
         var25.colorRgb = EDITORIAL_PALETTE[(var1 + var17) % EDITORIAL_PALETTE.length];
         var26[var17] = var25;
      }

      if (var14 == 0) {
         int var27 = -1;
         int var30 = 0;

         for (int var31 = 0; var31 < var9; var31++) {
            String var20 = var12[var31];
            int var35 = var20.length() + (CONNECTOR_WORDS.contains(var20) ? 0 : 3);
            if (var35 > var30) {
               var30 = var35;
               var27 = var31;
            }
         }

         if (var27 >= 0) {
            var13[var27] = true;
         }
      }

      for (int var28 = 0; var28 < var9; var28++) {
         var26[var28].isKeyword = var13[var28];
      }

      long var29 = var0.index * 7919L + lastSongSeq * 104729L + var1 * 31L;
      CollagePopLyrics.CollageCluster var32 = new CollagePopLyrics.CollageCluster();
      var32.lineIndex = var0.index;
      var32.lineEndMs = var0.end;
      var32.words = var26;
      var32.randSide = (var1 & 1) == 0 ? -1.0F : 1.0F;
      var32.randHashX = Anim.hash01(var29 ^ 5871781006564002453L);
      var32.randHashY = Anim.hash01(var29 ^ -7723592293110705685L);
      layoutClusterWithFont(var32, var4, var5, var6, var7);
      return var32;
   }

   private static void layoutClusterWithFont(CollagePopLyrics.CollageCluster var0, float var1, float var2, String var3, class_327 var4) {
      if (var0 != null && var0.words != null && var0.words.length != 0 && var4 != null) {
         float var5 = clamp(var2, 0.65F, 1.65F);
         float var6 = Math.max(1.0F, Fonts.height(var3));
         var0.fontH = var6;
         CollagePopLyrics.CollageWord[] var7 = var0.words;
         int var8 = var7.length;
         boolean[] var9 = new boolean[var8];

         for (int var10 = 0; var10 < var8; var10++) {
            CollagePopLyrics.CollageWord var11 = var7[var10];
            String var12 = Lyrics.show(var11.rawText != null ? var11.rawText : var11.text);
            if (var12 == null) {
               var12 = "";
            }

            var11.text = var12;
            var11.textComp = Fonts.text(var12, var3);
            var11.yShift = Fonts.yShift(var3, Fonts.capsOnly(var12));
            float var13 = Fonts.unitWidth(var12, var3, var4);
            var11.normWidth = Math.max(4.0F, var13 * 9.0F);
            var11.rawEmW = Math.max(4.0F, var13 * var6);
            var9[var10] = var11.isKeyword;
            float var14 = Anim.hash01(var0.lineIndex * 1103515245L + var10 * 2654435761L);
            if (var11.isKeyword) {
               float var15 = clamp((var11.cleanToken.length() - 4) / 6.0F, 0.0F, 1.0F);
               var11.scale = (1.45F + var15 * 0.25F) * var5;
            } else {
               var11.scale = (0.85F + var14 * 0.15F) * var5;
            }
         }

         int var31 = var8 == 1 ? 1 : (var8 <= 6 ? 2 : 3);
         List var32 = packIntoTiers(var7, var9, var31, var1);
         float var33 = 5.0F * var5;
         float[] var34 = new float[var32.size()];
         float[] var35 = new float[var32.size()];
         float var36 = 0.0F;

         for (int var16 = 0; var16 < var32.size(); var16++) {
            List var17 = (List)var32.get(var16);
            float var18 = 0.0F;
            float var19 = 0.0F;
            float var20 = 5.5F * var5;

            for (int var21 = 0; var21 < var17.size(); var21++) {
               CollagePopLyrics.CollageBlock var22 = (CollagePopLyrics.CollageBlock)var17.get(var21);
               var18 += var22.width;
               if (var21 < var17.size() - 1) {
                  var18 += var20;
               }

               if (var22.height > var19) {
                  var19 = var22.height;
               }
            }

            var35[var16] = var18;
            var34[var16] = var19;
            var36 += var19;
            if (var16 < var32.size() - 1) {
               var36 += var33;
            }
         }

         float var37 = -var36 * 0.5F;

         for (int var38 = 0; var38 < var32.size(); var38++) {
            List var39 = (List)var32.get(var38);
            float var40 = var35[var38];
            float var41 = var34[var38];
            float var42 = var37 + var41 * 0.5F;
            float var43 = -var40 * 0.5F;
            float var23 = 5.5F * var5;

            for (int var24 = 0; var24 < var39.size(); var24++) {
               CollagePopLyrics.CollageBlock var25 = (CollagePopLyrics.CollageBlock)var39.get(var24);
               float var26 = var43 + var25.width * 0.5F;
               if (var25.bottomWord == null) {
                  CollagePopLyrics.CollageWord var27 = var25.topWord;
                  float var28 = (Anim.hash01(var0.lineIndex * 97L + var24 * 31L + var38 * 13L) - 0.5F) * (var25.isKeyword ? 1.5F : 4.5F) * var5;
                  var27.relX = var26;
                  var27.relY = var42 + var28;
               } else {
                  float var44 = 9.0F * var25.topWord.scale;
                  float var45 = 9.0F * var25.bottomWord.scale;
                  float var29 = 2.5F * var5;
                  float var30 = var44 + var29 + var45;
                  var25.topWord.relX = var26;
                  var25.topWord.relY = var42 - var30 * 0.5F + var44 * 0.5F;
                  var25.bottomWord.relX = var26;
                  var25.bottomWord.relY = var42 + var30 * 0.5F - var45 * 0.5F;
               }

               var43 += var25.width + var23;
            }

            var37 += var41 + var33;
         }

         var0.halfSpanW = resolveCollisionsAndFit(var7, var1, var5);
      }
   }

   private static List<List<CollagePopLyrics.CollageBlock>> packIntoTiers(CollagePopLyrics.CollageWord[] var0, boolean[] var1, int var2, float var3) {
      ArrayList var4 = new ArrayList();
      int var5 = 0;

      while (var5 < var0.length) {
         if (!var1[var5] && var5 + 1 < var0.length && !var1[var5 + 1] && var0.length >= 3) {
            CollagePopLyrics.CollageWord var18 = var0[var5];
            CollagePopLyrics.CollageWord var7 = var0[var5 + 1];
            float var8 = var18.normWidth * var18.scale;
            float var9 = var7.normWidth * var7.scale;
            float var10 = 9.0F * var18.scale + 2.5F + 9.0F * var7.scale;
            var4.add(new CollagePopLyrics.CollageBlock(var18, var7, Math.max(var8, var9), var10, false));
            var5 += 2;
         } else {
            CollagePopLyrics.CollageWord var6 = var0[var5];
            var4.add(new CollagePopLyrics.CollageBlock(var6, null, var6.normWidth * var6.scale, 9.0F * var6.scale, var1[var5]));
            var5++;
         }
      }

      if (var4.size() <= 1) {
         ArrayList var20 = new ArrayList(1);
         var20.add(var4);
         return var20;
      }

      int var19 = Math.min(var2, var4.size());
      float var21 = 0.0F;

      for (int var22 = 0; var22 < var4.size(); var22++) {
         var21 += ((CollagePopLyrics.CollageBlock)var4.get(var22)).width + 6.0F;
      }

      float var23 = Math.min(var3 * 0.88F, Math.max(60.0F, var21 / var19));
      ArrayList var24 = new ArrayList(var19);
      ArrayList var25 = new ArrayList();
      float var11 = 0.0F;

      for (int var12 = 0; var12 < var4.size(); var12++) {
         CollagePopLyrics.CollageBlock var13 = (CollagePopLyrics.CollageBlock)var4.get(var12);
         int var14 = var4.size() - var12;
         int var15 = var19 - var24.size() - 1;
         boolean var16 = !var25.isEmpty() && (var11 + var13.width > var3 || var11 + var13.width * 0.55F > var23);
         boolean var17 = !var25.isEmpty() && var15 > 0 && var14 <= var15;
         if ((var16 || var17) && var24.size() < var19 - 1) {
            var24.add(var25);
            var25 = new ArrayList();
            var11 = 0.0F;
         }

         var25.add(var13);
         var11 += var13.width + 6.0F;
      }

      if (!var25.isEmpty()) {
         var24.add(var25);
      }

      return var24;
   }

   private static float resolveCollisionsAndFit(CollagePopLyrics.CollageWord[] var0, float var1, float var2) {
      if (var0.length == 0) {
         return 0.0F;
      }

      float var3 = 2.5F * var2;
      float var4 = 2.0F * var2;

      for (int var5 = 0; var5 < 4; var5++) {
         for (int var6 = 0; var6 < var0.length; var6++) {
            CollagePopLyrics.CollageWord var7 = var0[var6];
            float var8 = var7.normWidth * var7.scale * 0.5F + var3;
            float var9 = 9.0F * var7.scale * 0.5F + var4;

            for (int var10 = var6 + 1; var10 < var0.length; var10++) {
               CollagePopLyrics.CollageWord var11 = var0[var10];
               float var12 = var11.normWidth * var11.scale * 0.5F + var3;
               float var13 = 9.0F * var11.scale * 0.5F + var4;
               float var14 = var11.relX - var7.relX;
               float var15 = var11.relY - var7.relY;
               float var16 = var8 + var12 - Math.abs(var14);
               float var17 = var9 + var13 - Math.abs(var15);
               if (var16 > 0.0F && var17 > 0.0F) {
                  if (var17 <= var16) {
                     float var18 = (var17 + 0.5F) * 0.5F;
                     if (var15 >= 0.0F) {
                        var7.relY -= var18;
                        var11.relY += var18;
                     } else {
                        var7.relY += var18;
                        var11.relY -= var18;
                     }
                  } else {
                     float var33 = (var16 + 0.5F) * 0.5F;
                     if (var14 >= 0.0F) {
                        var7.relX -= var33;
                        var11.relX += var33;
                     } else {
                        var7.relX += var33;
                        var11.relX -= var33;
                     }
                  }
               }
            }
         }
      }

      float var19 = Float.MAX_VALUE;
      float var20 = -Float.MAX_VALUE;
      float var21 = Float.MAX_VALUE;
      float var22 = -Float.MAX_VALUE;

      for (int var23 = 0; var23 < var0.length; var23++) {
         CollagePopLyrics.CollageWord var25 = var0[var23];
         float var27 = var25.normWidth * var25.scale * 0.5F;
         float var29 = 9.0F * var25.scale * 0.5F;
         if (var25.relX - var27 < var19) {
            var19 = var25.relX - var27;
         }

         if (var25.relX + var27 > var20) {
            var20 = var25.relX + var27;
         }

         if (var25.relY - var29 < var21) {
            var21 = var25.relY - var29;
         }

         if (var25.relY + var29 > var22) {
            var22 = var25.relY + var29;
         }
      }

      float var24 = (var19 + var20) * 0.5F;
      float var26 = (var21 + var22) * 0.5F;
      float var28 = var20 - var19;
      float var30 = var28 > var1 && var28 > 1.0F ? var1 / var28 : 1.0F;

      for (int var31 = 0; var31 < var0.length; var31++) {
         CollagePopLyrics.CollageWord var32 = var0[var31];
         var32.relX = (var32.relX - var24) * var30;
         var32.relY = (var32.relY - var26) * var30;
         var32.scale *= var30;
      }

      return var28 * var30 * 0.5F;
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

   private static String stripPunctuation(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         StringBuilder var1 = new StringBuilder(var0.length());

         for (int var2 = 0; var2 < var0.length(); var2++) {
            char var3 = var0.charAt(var2);
            if (Character.isLetterOrDigit(var3)) {
               var1.append(var3);
            }
         }

         return var1.toString();
      } else {
         return "";
      }
   }

   private static float approachExp(float var0, float var1, float var2, float var3) {
      float var4 = 1.0F - (float)Math.exp(-var2 * var3);
      float var5 = var0 + (var1 - var0) * var4;
      return Math.abs(var1 - var5) < 5.0E-4F ? var1 : var5;
   }

   private static float clamp(float var0, float var1, float var2) {
      return var0 < var1 ? var1 : (var0 > var2 ? var2 : var0);
   }

   private static final class CollageBlock {
      final CollagePopLyrics.CollageWord topWord;
      final CollagePopLyrics.CollageWord bottomWord;
      final float width;
      final float height;
      final boolean isKeyword;

      CollageBlock(CollagePopLyrics.CollageWord var1, CollagePopLyrics.CollageWord var2, float var3, float var4, boolean var5) {
         this.topWord = var1;
         this.bottomWord = var2;
         this.width = var3;
         this.height = var4;
         this.isKeyword = var5;
      }
   }

   private static final class CollageCluster {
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
      CollagePopLyrics.CollageWord[] words;
      boolean exiting = false;
      float exitAge = 0.0F;
   }

   private static final class CollageWord {
      String rawText;
      String text;
      String cleanToken;
      class_5250 textComp;
      boolean isKeyword;
      float normWidth;
      float rawEmW;
      float yShift;
      float relX;
      float relY;
      float scale;
      int colorRgb;
      long revealMs;
      boolean revealed;
      float revealAge;
   }
}
