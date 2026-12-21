package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.lyrics.EtherealLyricSync;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.mixin.GameRendererAccessor;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.class_12206;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1944;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4063;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_758;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_239.class_240;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_4597.class_4598;
import net.minecraft.class_758.class_4596;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class WorldLyrics {
   private static final float ENTER_MS = 300.0F;
   private static final float EXIT_MS = 650.0F;
   private static final double SKY_DIST = 48.0;
   private static final int LIGHT = 15728880;
   private static final List<WorldLyrics.Placed> visible = new ArrayList<>();
   private static final Set<Long> shown = new HashSet<>();
   private static long lastT = -1L;
   private static long songSeq = -1L;
   private static float pauseFade = 1.0F;
   private static float baseYaw;
   private static final double[] P = new double[4];
   private static int layer;
   private static boolean ghostNow;
   private static float layerStep = 0.06F;
   private static final String[] NOTES = new String[]{"♪ ♫", "♫ ♪ ♬", "♪ ♫ ♪", "♬ ♪", "♫ ♪ ♫ ♪"};
   private static final long NOTE_EVERY = 1700L;
   private static Lyrics.Line noteLine;
   private static long noteSlot = -1L;
   private static long noteSong = -1L;
   private static Set<WorldLyrics.Placed> ghostOnly;
   private static boolean waitDotsActive;
   private static float waitDotsProgress;
   private static float waitDotsFade;
   private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);
   private static final double[] TMP_DIR = new double[3];
   private static final double[] TMP_ANCHOR = new double[3];
   private static final Quaternionf TMP_Q = new Quaternionf();
   private static final Quaternionf TMP_Q2 = new Quaternionf();
   private static final Vector3f TMP_VEC = new Vector3f();
   private static final Matrix4f TMP_DOTS_MAT = new Matrix4f();
   private static final Matrix4f TMP_SUB_MAT = new Matrix4f();
   private static final Matrix4f TMP_DRAW_MAT = new Matrix4f();
   private static final float[] TMP_ANIM = new float[5];

   private WorldLyrics() {
   }

   static void onEvent(MediaManager.Event var0) {
      if (var0.type() == MediaManager.EventType.SONG || var0.type() == MediaManager.EventType.STOP) {
         visible.clear();
         shown.clear();
         waitDotsActive = false;
         waitDotsProgress = 0.0F;
         waitDotsFade = 0.0F;
         AirLyrics.clear();
         World3DLyrics.onEvent(var0);
      }
   }

   public static void clear() {
      visible.clear();
      shown.clear();
      waitDotsActive = false;
      waitDotsProgress = 0.0F;
      waitDotsFade = 0.0F;
      AirLyrics.clear();
      World3DLyrics.clear();
   }

   static double skyDistance() {
      return skyDist();
   }

   private static boolean chunked(NebulaConfig var0) {
      return var0.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING || skyWords(var0);
   }

   private static boolean skyWords(NebulaConfig var0) {
      return var0.lyricsStyle == NebulaConfig.LyricsStyle.SKY && var0.skyWords;
   }

   private static boolean inWorld(NebulaConfig var0) {
      return var0.lyricsStyle != NebulaConfig.LyricsStyle.SCREEN;
   }

   private static List<int[]> chunks(Lyrics.Line var0, NebulaConfig var1, long var2) {
      ArrayList var4 = new ArrayList();
      int var5 = var0.words.size();
      if (!chunked(var1)) {
         var4.add(new int[]{0, var5});
         return var4;
      }

      int var6 = 0;

      for (int var7 = 0; var6 < var5; var7++) {
         float var8 = rnd(var2, 300 + var7);
         byte var9 = 1;
         int var10 = Math.min(var5, var6 + var9);
         var4.add(new int[]{var6, var10});
         var6 = var10;
      }

      return var4;
   }

   static void tick() {
      MediaManager var3 = MediaManager.get();
      NebulaConfig var4 = ConfigManager.get();
      if (var4.lyricsStyle == NebulaConfig.LyricsStyle.WORLD_3D) {
         visible.clear();
         World3DLyrics.tick();
      } else if (AirLyrics.handles(var4)) {
         visible.clear();
      } else {
         Lyrics var5 = var3.lyrics();
         long var6 = var3.position();
         if (var3.songSeq() != songSeq) {
            songSeq = var3.songSeq();
            shown.clear();
            visible.clear();
            baseYaw = Proj.yaw;
         }

         boolean var2;
         boolean var8 = var2 = var3.isPlaybackReady();
         pauseFade = Anim.approach(pauseFade, var2 ? 1.0F : 0.0F, var2 ? 4.0F : 1.1F);
         boolean var9 = var5 == null || var5.lines.isEmpty();
         boolean var1 = var4.musicNotes && (!var9 || var3.lyricsState() == MediaManager.LyricsState.NOT_FOUND);
         if (var3.hasPlaybackStarted() && var6 >= 0L && (!var9 || var1)) {
            if (lastT >= 0L && var6 < lastT - 1500L) {
               visible.clear();
               shown.clear();
            }

            lastT = var6;
            EtherealLyricSync.SyncState var11 = !var9 ? var5.syncStateAt(var6) : null;
            Lyrics.Line var12 = null;
            if (var11 != null && var11.activeLineIdx() >= 0 && var11.activeLineIdx() < var5.lines.size()) {
               var12 = var5.lines.get(var11.activeLineIdx());
            } else if (var11 == null && !var9) {
               var12 = var5.lastStartedBefore(var6);
            }

            boolean var13 = var8 && var11 != null && var11.showWaitDots();
            waitDotsActive = var13;
            waitDotsProgress = var13 ? var11.waitProgress(var6) : 0.0F;
            waitDotsFade = Anim.approach(waitDotsFade, var13 ? 1.0F : 0.0F, var13 ? 6.0F : 8.0F);
            boolean var0 = var4.lyricsStyle == NebulaConfig.LyricsStyle.SKY && !var4.skyWords;
            if (!var13 && var1 && var8 && var9) {
               var12 = noteLine(var6);
            }

            if (var2 && !var13 && var12 != null && (float)var6 < (float)var12.end + 650.0F && var6 - var12.start < 6000L && !var12.words.isEmpty()) {
               long var15 = var12.index * 7919L + songSeq * 104729L;

               for (int[] var18 : chunks(var12, var4, var15)) {
                  if (find(var12, var18[0]) == null && !shown.contains(var12.index * 1000L + var18[0])) {
                     long var19 = var12.words.get(var18[0]).start;
                     if ((!chunked(var4) || var6 >= var19 - 80L) && (!chunked(var4) || var6 <= var12.words.get(var18[1] - 1).end + 1200L)) {
                        shown.add(var12.index * 1000L + var18[0]);
                        WorldLyrics.Placed var21 = new WorldLyrics.Placed(var12, var18[0], var18[1], var15 + var18[0] * 613L);
                        place(var21, var4);
                        if (var18[0] == 0) {
                           for (WorldLyrics.Placed var23 : visible) {
                              if ((var12.index >= 0 || var23.line.index >= 0)
                                 && (!var0 || var12.index % 2 != 1 || var23.line.index != var12.index - 1)
                                 && var23.exitAt < 0L
                                 && var23.line != var12) {
                                 var23.exitAt = var4.maxLines <= 1
                                    ? Math.min(var23.exitAt >= 0L ? var23.exitAt : var6, var6)
                                    : (
                                       chunked(var4)
                                          ? Math.max(var23.lastEnd(), Math.min(var6, var12.start) + 250L)
                                          : Math.max(var23.line.start, Math.min(var6, var12.start))
                                    );
                              }
                           }
                        }

                        visible.add(var21);
                     }
                  }
               }
            }

            int var27 = var4.maxLines <= 1 ? 1 : (chunked(var4) ? Math.max(2, var4.maxLines * 3) : Math.max(var0 ? 2 : 1, var4.maxLines));
            int var16 = 0;

            for (int var28 = visible.size() - 1; var28 >= 0; var28--) {
               WorldLyrics.Placed var37 = visible.get(var28);
               if (var37.exitAt < 0L) {
                  long var38 = var4.maxLines <= 1 ? 180L : (chunked(var4) ? (var4.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING ? 900L : 1500L) : 600L);
                  if (++var16 > var27) {
                     var37.exitAt = var6;
                  } else {
                     long var20 = var37.line.index >= 0 ? var37.line.end : 0L;
                     if (var0 && !var9 && var37.line.index >= 0 && var37.line.index % 2 == 0 && var37.line.index + 1 < var5.lines.size()) {
                        var20 = Math.max(var20, var5.lines.get(var37.line.index + 1).end);
                     }

                     long var30;
                     if (var6 > (var30 = Math.max(var37.lastEnd() + var38, var20))) {
                        var37.exitAt = var30;
                     }
                  }
               }
            }

            float var29 = Math.max(0.3F, var4.animSpeed);
            Iterator var31 = visible.iterator();

            while (var31.hasNext()) {
               WorldLyrics.Placed var34 = (WorldLyrics.Placed)var31.next();
               boolean var32 = var34.exitAt >= 0L && (float)var6 > (float)var34.exitAt + 650.0F / var29 + (float)(60L * var34.n());
               if (var32 || var34.lookedAway && var34.viewVis < 0.02F) {
                  var31.remove();
               }
            }

            if (!(pauseFade < 0.01F)) {
               Themes.Theme var33 = Themes.current();
               if (inWorld(var4)) {
                  for (WorldLyrics.Placed var36 : visible) {
                     update(var36, var6, var4, var33);
                  }
               }
            }
         } else {
            visible.clear();
            waitDotsActive = false;
            waitDotsFade = Anim.approach(waitDotsFade, 0.0F, 8.0F);
         }
      }
   }

   static void render(class_332 var0) {
      NebulaConfig var1 = ConfigManager.get();
      if (!(pauseFade < 0.01F) && !inWorld(var1)) {
         if (!visible.isEmpty() || !(waitDotsFade < 0.02F)) {
            long var2 = MediaManager.get().position();
            float var4 = Math.max(0.3F, var1.animSpeed);
            Themes.Theme var5 = Themes.current();
            EtherealSweepRenderer.SweepPalette var6 = EtherealSweepRenderer.resolvePalette(true);
            Lyrics var7 = MediaManager.get().lyrics();
            if (waitDotsFade > 0.02F && visible.isEmpty()) {
               float var8 = waitDotsFade * pauseFade * Hud.focusA * var1.textOpacity;
               float var9 = Math.max(0.75F, var1.lyricsScale);
               float var10 = var1.screenLyricsX * Proj.width;
               float var11 = Math.max(24.0F, var1.screenLyricsY * Proj.height);
               EtherealSweepRenderer.drawWaitDots2D(var0, var10, var11, 3.0F * var9, 11.5F * var9, waitDotsProgress, var8, var6, var1.glow);
            }

            for (WorldLyrics.Placed var13 : visible) {
               drawScreen(var0, var13, var2, var1, var5, var6, var7, var4);
            }
         }
      }
   }

   private static void update(WorldLyrics.Placed var0, long var1, NebulaConfig var3, Themes.Theme var4) {
      class_310 var5 = class_310.method_1551();
      if (var3.lyricsStyle == NebulaConfig.LyricsStyle.SKY) {
         if (++var0.occlTick % 10 == 1 && var5.field_1687 != null) {
            class_2338 var6 = class_2338.method_49637(Proj.cx, Proj.cy, Proj.cz);
            boolean var7 = !var3.showUnderground
               && !var5.field_1687.method_8311(var6.method_10084())
               && var5.field_1687.method_8314(class_1944.field_9284, var6) < 4;
            var0.occl = var7 ? 0.0F : 1.0F;
         }

         var0.viewVis = 1.0F;
      } else {
         anchorInto(var0, var3, TMP_ANCHOR);
         double[] var25 = TMP_ANCHOR;
         double var8 = var25[0] - Proj.cx;
         double var10 = var25[1] - Proj.cy;
         double var12 = var25[2] - Proj.cz;
         double var14 = Math.sqrt(var8 * var8 + var10 * var10 + var12 * var12);
         float var16 = (float)Math.toDegrees(Math.atan2(-var8, var12));
         float var17 = var14 < 1.0E-4 ? 0.0F : (float)(-Math.toDegrees(Math.asin(var10 / var14)));
         float var18 = Math.abs(wrap(var16 - Proj.yaw));
         float var19 = Math.abs(var17 - Proj.pitch);
         boolean var24 = var18 < 52.0F && var19 < 42.0F && var14 < 24.0F * Math.max(1.0F, var3.lyricsDistance) + 4.0F;
         if (var3.lyricsStyle == NebulaConfig.LyricsStyle.WALL) {
            var24 = var14 < 40.0;
         }

         if (!var24 && var0.viewVis > 0.5F) {
            var0.lookedAway = true;
         }

         var0.viewVis = Anim.approach(var0.viewVis, var24 && !var0.lookedAway ? 1.0F : 0.0F, var0.lookedAway ? 9.0F : 12.0F);
         if (++var0.occlTick % 6 == 1 && var5.field_1687 != null && var5.field_1724 != null) {
            class_243 var21 = new class_243(Proj.cx, Proj.cy, Proj.cz);
            class_243 var22 = new class_243(var25[0], var25[1], var25[2]);
            class_3965 var23 = var5.field_1687.method_17742(new class_3959(var21, var22, class_3960.field_23142, class_242.field_1348, var5.field_1724));
            var0.occl = 1.0F;
         }

         if (var3.lyricsStyle == NebulaConfig.LyricsStyle.WALL) {
            var0.occl = 1.0F;
         }
      }

      var0.occlVis = Anim.approach(var0.occlVis, var0.occl, 6.0F);
   }

   private static double[] anchor(WorldLyrics.Placed var0, NebulaConfig var1) {
      double[] var2 = new double[3];
      anchorInto(var0, var1, var2);
      return var2;
   }

   private static void anchorInto(WorldLyrics.Placed var0, NebulaConfig var1, double[] var2) {
      if (var1.lyricsStyle == NebulaConfig.LyricsStyle.SKY && !var1.viewLock) {
         var2[0] = var0.ax;
         var2[1] = var0.ay;
         var2[2] = var0.az;
      } else if (var1.lyricsStyle == NebulaConfig.LyricsStyle.SKY) {
         float var3 = var1.viewLock ? Proj.yaw + var0.yaw : var0.yaw;
         float var4 = var1.viewLock ? Proj.pitch + var0.pitch : var0.pitch;
         Proj.dir(var3, var4, TMP_DIR);
         var2[0] = Proj.cx + TMP_DIR[0] * 48.0;
         var2[1] = Proj.cy + TMP_DIR[1] * 48.0;
         var2[2] = Proj.cz + TMP_DIR[2] * 48.0;
      } else if (var1.viewLock) {
         Proj.dir(Proj.yaw + var0.yaw, Proj.pitch + var0.pitch, TMP_DIR);
         var2[0] = Proj.cx + TMP_DIR[0] * var0.dist;
         var2[1] = Proj.cy + TMP_DIR[1] * var0.dist;
         var2[2] = Proj.cz + TMP_DIR[2] * var0.dist;
      } else {
         var2[0] = var0.ax;
         var2[1] = var0.ay;
         var2[2] = var0.az;
      }
   }

   private static Quaternionf facingInto(WorldLyrics.Placed var0, NebulaConfig var1, Quaternionf var2) {
      if (var0.surf != null) {
         return var2.set(var0.surf);
      }

      float var3;
      float var4;
      if (var1.viewLock) {
         var4 = Proj.yaw + var0.yaw;
         var3 = Proj.pitch + var0.pitch;
      } else {
         var4 = var0.yaw;
         var3 = var0.pitch;
      }

      if (var1.lyricsStyle == NebulaConfig.LyricsStyle.SKY) {
         var4 += var0.turn;
      }

      var3 = Math.max(-35.0F, Math.min(35.0F, var3));
      return var2.rotationYXZ((float) Math.PI - var4 * (float) (Math.PI / 180.0), -(var3 * (float) (Math.PI / 180.0)), 0.0F);
   }

   private static float em(WorldLyrics.Placed var0, NebulaConfig var1) {
      if (var1.lyricsStyle == NebulaConfig.LyricsStyle.SKY) {
         return (float)(150.0 * Math.tan(Math.toRadians(3.1))) * var1.lyricsScale;
      } else {
         return var1.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING
            ? (float)(0.0765 * Math.max(2.5, var0.sizeDist)) * var1.lyricsScale * var0.fit
            : (float)(0.085 * Math.max(2.5, var0.dist)) * var1.lyricsScale * var0.fit;
      }
   }

   public static boolean lateForShaders() {
      NebulaConfig var0 = ConfigManager.get();
      return IrisCompat.shadersOn() && var0.lyricsStyle != NebulaConfig.LyricsStyle.WALL && var0.lyricsStyle != NebulaConfig.LyricsStyle.WORLD_3D;
   }

   public static void renderWorld(class_4587 var0, class_4597 var1) {
      renderWorld(var0, var1, false);
   }

   public static void renderGhost(class_4587 var0, class_4597 var1) {
      NebulaConfig var2 = ConfigManager.get();
      if (!lateForShaders()) {
         if (!AirLyrics.handles(var2)) {
            if (var2.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING) {
               ghostOnly = playerCovers();
               if (ghostOnly.isEmpty()) {
                  return;
               }
            } else {
               if (var2.lyricsStyle != NebulaConfig.LyricsStyle.SKY) {
                  return;
               }

               ghostOnly = null;
            }

            try {
               renderWorld(var0, var1, true);
            } finally {
               ghostOnly = null;
            }
         }
      }
   }

   private static void renderWorld(class_4587 var0, class_4597 var1, boolean var2) {
      NebulaConfig var4 = ConfigManager.get();
      if (var4.lyricsStyle == NebulaConfig.LyricsStyle.WORLD_3D) {
         if (!var2) {
            World3DLyrics.renderWorld(var0, (class_4597)var1);
         }
      } else if (AirLyrics.handles(var4)) {
         class_310 var53 = class_310.method_1551();
         if (!var2 && var4.enabled && var4.lyricsShown() && !Hud.hideForScreenshot && var53.field_1687 != null && var53.field_1724 != null) {
            if (var1 == null) {
               var1 = var53.method_22940().method_23000();
            }


            try {
               AirLyrics.render(var0, (class_4597)var1, lateForShaders() ? class_6415.field_33994 : class_6415.field_33993);
            } finally {
            }
         }
      } else if (var4.enabled
         && var4.lyricsShown()
         && inWorld(var4)
         && !Hud.hideForScreenshot
         && (!visible.isEmpty() || !(waitDotsFade < 0.02F))
         && !(pauseFade < 0.01F)) {
         class_310 var5 = class_310.method_1551();
         if (var5.field_1687 != null && var5.field_1724 != null) {
            if (var1 == null) {
               var1 = var5.method_22940().method_23000();
            }

            class_4184 var6 = var5.field_1773.method_19418();
            class_243 var7 = var6.method_71156();
            long var8 = MediaManager.get().position();
            float var10 = Math.max(0.3F, var4.animSpeed);
            Themes.Theme var11 = Themes.current();
            EtherealSweepRenderer.SweepPalette var12 = EtherealSweepRenderer.resolveWorldPalette(var11);
            Lyrics var13 = MediaManager.get().lyrics();
            boolean var14 = var4.lyricsStyle == NebulaConfig.LyricsStyle.SKY;
            boolean var15 = var4.lyricsStyle == NebulaConfig.LyricsStyle.WALL;
            class_6415 var3 = var15 ? class_6415.field_33995 : class_6415.field_33993;
            if (lateForShaders() || var2) {
               var3 = class_6415.field_33994;
            }

            ghostNow = var2;
            layerStep = var15 ? 0.004F : 0.06F;
            float var17 = var4.glow ? 0.65F : 0.0F;
            float var18 = var4.beatGlow ? Hud.beat : 0.0F;
            GpuBufferSlice var19 = null;
            if (var14) {
               try {
                  var19 = RenderSystem.getShaderFog();
                  class_758 var20 = ((GameRendererAccessor)var5.field_1773).nebula$fogRenderer();
                  RenderSystem.setShaderFog(var20.method_71109(class_4596.field_60101));
               } catch (Throwable var52) {
                  var19 = null;
               }
            }

            if (waitDotsFade > 0.02F && !var2 && visible.isEmpty()) {
               double var54 = var14 ? Math.min(28.0, skyDist() * 0.65) : Math.max(3.2, Math.min(10.0, 5.2 * var4.lyricsDistance));
               Proj.dir(Proj.yaw, var14 ? Math.min(Proj.pitch - 12.0F, -10.0F) : Proj.pitch * 0.55F, TMP_DIR);
               double[] var22 = TMP_DIR;
               double var23 = Proj.cx + var22[0] * var54;
               double var25 = Proj.cy + (var14 ? 0.0 : var4.floatHeight * 0.3F) + var22[1] * var54;
               double var27 = Proj.cz + var22[2] * var54;
               double var29 = var7.field_1352 - var23;
               double var31 = var7.field_1351 - var25;
               double var33 = var7.field_1350 - var27;
               double var35 = Math.sqrt(var29 * var29 + var33 * var33);
               float var37 = var35 < 1.0E-4 ? (Proj.yaw + 180.0F) * (float) (Math.PI / 180.0) : (float)Math.atan2(var29, var33);
               float var38 = var35 < 1.0E-4 ? 0.0F : Math.max(-0.75F, Math.min(0.75F, (float)Math.atan2(-var31, var35)));
               TMP_DOTS_MAT.set(var0.method_23760().method_23761());
               TMP_DOTS_MAT.translate((float)(var23 - var7.field_1352), (float)(var25 - var7.field_1351), (float)(var27 - var7.field_1350));
               TMP_DOTS_MAT.rotate(TMP_Q.rotationYXZ(var37, var38, 0.0F));
               float var39 = 0.028F * Math.max(0.75F, var4.lyricsScale) * (float)(var54 / 4.8);
               float var40 = waitDotsFade * pauseFade * Hud.focusA * var4.textOpacity;
               EtherealSweepRenderer.drawWaitDots3D((class_4597)var1, var5.field_1772, TMP_DOTS_MAT, var39, waitDotsProgress, var40, var12, var4.glow);
            }

            for (WorldLyrics.Placed var21 : visible) {
               if (!var2 || ghostOnly == null || ghostOnly.contains(var21)) {
                  if (!var2 && var4.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING) {
                     var21.coverFade = Anim.approach(var21.coverFade, overPlayer(var21, var4) ? 0.35F : 1.0F, 6.0F);
                  }

                  String var56 = fontOf(var21, var4);
                  float var57 = (var2 ? 1.0F : var21.coverFade)
                     * pauseFade
                     * Hud.focusA
                     * var4.textOpacity
                     * var21.occlVis
                     * (var14 ? 1.0F : Anim.easeInOut(var21.viewVis))
                     * (var2 ? 0.3F : 1.0F);
                  if (!(var57 < 0.02F)) {
                     anchorInto(var21, var4, TMP_ANCHOR);
                     double[] var24 = TMP_ANCHOR;
                     float var58 = em(var21, var4);
                     float[] var26 = var21.line.index >= 0 && var13 != null ? EtherealSweepRenderer.progressPerLineWord(var13, var21.line, var8) : null;
                     var0.method_22903();
                     var0.method_22904(var24[0] - var7.field_1352, var24[1] - var7.field_1351, var24[2] - var7.field_1350);
                     Quaternionf var59 = facingInto(var21, var4, TMP_Q);
                     var0.method_22907(var59);
                     if (!var15 && var21.surf == null) {
                        Vector3f var28 = var59.transform(TMP_VEC.set(0.0F, 0.0F, 1.0F));
                        double var61 = var7.field_1352 - var24[0];
                        double var63 = var7.field_1351 - var24[1];
                        double var65 = var7.field_1350 - var24[2];
                        if (var28.x * var61 + var28.y * var63 + var28.z * var65 < 0.0) {
                           var0.method_22907(TMP_Q2.rotationY((float) Math.PI));
                        }
                     }

                     if (var21.tilt != 0.0F) {
                        var0.method_22907(TMP_Q2.rotationZ(-var21.tilt * (float) (Math.PI / 180.0)));
                     }

                     for (int var60 = 0; var60 < var21.n(); var60++) {
                        Lyrics.Word var62 = var21.line.words.get(var21.w0 + var60);
                        float[] var30 = wordAnim(var21, var60, var62, var8, var4, var10);
                        if (var30 != null) {
                           float var64 = var30[0] * var57;
                           float var32 = var30[1];
                           float var66 = var30[2];
                           float var34 = var30[3];
                           double var67 = var15 ? 0.0 : Math.sin(Anim.seconds() * 1.6 + var60 * 0.9 + var21.seed) * (var14 ? 0.02 : 0.04);
                           float var68 = var21.wsize[var60] * var34;
                           var0.method_22903();
                           var0.method_46416((var21.wx0[var60] + var32) * var58, -(var21.wy0[var60] + var66 + (float)var67) * var58, 0.0F);
                           if (var21.wrot[var60] != 0.0F) {
                              var0.method_22907(TMP_Q2.rotationZ(-var21.wrot[var60] * (float) (Math.PI / 180.0)));
                           }

                           float var69 = var58 * var68 / Fonts.height(var56);
                           var0.method_22905(var69, -var69, var69);
                           if (var15) {
                              layerStep = 0.006F / Math.max(1.0E-4F, var69);
                           }

                           int var70 = var21.w0 + var60;
                           float var71 = var21.line.index < 0
                              ? 1.0F
                              : (
                                 var26 != null && var70 < var26.length
                                    ? var26[var70]
                                    : (
                                       var8 >= var62.end
                                          ? 1.0F
                                          : (
                                             var8 > var62.start
                                                ? EtherealLyricSync.clamp01((float)(var8 - var62.start) / (float)Math.max(40L, var62.end - var62.start))
                                                : 0.0F
                                          )
                                    )
                              );
                           boolean var41 = var71 > 0.0F && var71 < 1.0F || var8 >= var62.start && var8 < var62.end + 80L;
                           float var42 = var17 + (var41 ? 0.35F : 0.0F) + var18 * 0.5F;
                           String var43 = Lyrics.show(var62.text);
                           Matrix4f var44 = var0.method_23760().method_23761();
                           if (var30[4] < 1.0F && !var43.isEmpty()) {
                              String var45 = var43.substring(0, Math.max(1, (int)Math.ceil(var43.length() * var30[4])));
                              class_327 var46 = class_310.method_1551().field_1772;
                              float var47 = Fonts.height(var56);
                              float var48 = (Fonts.unitWidth(var45, var56, var46) - Fonts.unitWidth(var43, var56, var46)) * var47 / 2.0F;
                              TMP_SUB_MAT.set(var44).translate(var48, 0.0F, 0.0F);
                              var44 = TMP_SUB_MAT;
                              var43 = var45;
                           }

                           sweptNeon3d(var44, var43, var56, var11, var12, var71, var64, var4.twoColor, var42, (class_4597)var1, var3);
                           var0.method_22909();
                        }
                     }

                     var0.method_22909();
                  }
               }
            }

            if (var1 instanceof class_4598) {
               ((class_4598)var1).method_22993();
            }

            if (var19 != null) {
               RenderSystem.setShaderFog(var19);
            }
         }
      }
   }

   private static void sweptNeon3d(
      Matrix4f var0,
      String var1,
      String var2,
      Themes.Theme var3,
      EtherealSweepRenderer.SweepPalette var4,
      float var5,
      float var6,
      boolean var7,
      float var8,
      class_4597 var9,
      class_6415 var10
   ) {
      if (var1 != null && !var1.isEmpty()) {
         if (!ghostNow && !(var5 >= 0.995F)) {
            class_327 var11 = class_310.method_1551().field_1772;
            layer = 0;
            float var12 = Fonts.height(var2);
            float var13 = Fonts.unitWidth(var1, var2, var11) * var12;
            float var14 = -var13 / 2.0F;
            float var15 = -var12 / 2.0F + var12 * Fonts.yShift(var2, ConfigManager.get().allCaps);
            if (var5 <= 0.002F) {
               class_5250 var30 = Fonts.text(var1, var2);
               int var31 = Col.alpha(-16118508, var6 * 0.48F);
               if (var31 >>> 24 >= 26) {
                  float var33 = var12 * 0.05F;
                  draw(var11, var30, var14 + var33 * 0.8F, var15 + var33 * 1.1F, var31, var0, var9, var10);
               }

               draw(var11, var30, var14, var15, Col.alpha(var4.unsungArgb(), var6), var0, var9, var10);
            } else {
               int var16 = var1.length();
               int var17 = var1.codePointCount(0, var16);
               if (var17 > 1 && !Fonts.isRtl(var1)) {
                  int var32 = Col.lerp(var4.activeArgb(), var4.sweepLeadArgb(), 0.42F);
                  float var19 = EtherealLyricSync.clamp01(var5);
                  int var20 = 0;
                  int var21 = 0;

                  while (var21 < var16) {
                     int var22 = var1.codePointAt(var21);
                     int var23 = var21 + Character.charCount(var22);
                     String var24 = var1.substring(var21, var23);
                     float var25 = var21 == 0 ? 0.0F : Fonts.unitWidth(var1.substring(0, var21), var2, var11) * var12;
                     float var26 = EtherealLyricSync.clamp01(var19 * var17 - var20);
                     int var27 = Col.lerp(var4.unsungArgb(), var32, var26);
                     class_5250 var28 = Fonts.text(var24, var2);
                     if (var26 > 0.35F) {
                        float var29 = var12 * 0.055F;
                        draw(
                           var11,
                           var28,
                           var14 + var25 + var29 * 0.65F,
                           var15 + var29 * 0.9F,
                           Col.alpha(var4.glowRgb() | 0xFF000000, var6 * 0.35F * var26),
                           var0,
                           var9,
                           var10
                        );
                     }

                     draw(var11, var28, var14 + var25, var15, Col.alpha(var27, var6), var0, var9, var10);
                     var20++;
                     var21 = var23;
                  }
               } else {
                  int var18 = Col.lerp(var4.unsungArgb(), Col.lerp(var4.activeArgb(), var4.sweepLeadArgb(), 0.4F), var5);
                  draw(var11, Fonts.text(var1, var2), var14, var15, Col.alpha(var18, var6), var0, var9, var10);
               }
            }
         } else {
            neon3d(var0, var1, var2, var3, var4, var6, var7, var8, var9, var10);
         }
      }
   }

   private static void neon3d(
      Matrix4f var0,
      String var1,
      String var2,
      Themes.Theme var3,
      EtherealSweepRenderer.SweepPalette var4,
      float var5,
      boolean var6,
      float var7,
      class_4597 var8,
      class_6415 var9
   ) {
      class_327 var10 = class_310.method_1551().field_1772;
      layer = 0;
      class_5250 var11 = Fonts.text(var1, var2);
      float var12 = Fonts.height(var2);
      float var13 = Fonts.unitWidth(var1, var2, var10) * var12;
      float var14 = -var13 / 2.0F;
      float var15 = -var12 / 2.0F + var12 * Fonts.yShift(var2, ConfigManager.get().allCaps);
      float var16 = var12 * 0.055F;
      int var17 = var4 != null ? var4.activeArgb() : var3.main();
      int var18 = var4 != null ? var4.glowRgb() | 0xFF000000 : var3.a();
      int var19 = var4 != null ? var4.sweepLeadArgb() : var3.b();
      if (ghostNow) {
         draw(var10, var11, var14, var15, Col.alpha(var17, var5), var0, var8, var9);
      } else {
         int var20 = ConfigManager.get().textShadow;
         boolean var21 = ConfigManager.get().textStyle == NebulaConfig.TextStyle.CLEAN;
         int var22 = ConfigManager.get().shadowColor;
         if (var20 == 1) {
            int var23 = var22 != 0 ? var22 | 0xFF000000 : (var21 ? -15396054 : Col.darken(var18, 0.75F));
            draw(var10, var11, var14 + var16 * 0.6F, var15 + var16 * 1.0F, Col.alpha(var23, var5), var0, var8, var9);
         } else if (var20 == 2) {
            int var29 = var22 != 0 ? var22 | 0xFF000000 : -16120302;
            draw(var10, var11, var14 + var16 * 1.3F, var15 + var16 * 2.0F, Col.alpha(var29, var5), var0, var8, var9);
            draw(var10, var11, var14 + var16 * 0.7F, var15 + var16 * 1.1F, Col.alpha(var29, var5), var0, var8, var9);
         }

         if (var21) {
            draw(var10, var11, var14, var15, Col.alpha(Col.lerp(var17, -1, 0.2F), var5), var0, var8, var9);
            seeThrough(var10, var11, var14, var15, Col.lerp(var17, -1, 0.2F), var5, var0, var8, var9);
         } else {
            float var30 = ConfigManager.get().twoColorStrength;
            if (var30 > 0.01F) {
               int var24 = ConfigManager.get().twoColorColor;
               int var25 = var24 != 0 ? var24 | 0xFF000000 : var18;
               int var26 = var24 != 0 ? var24 | 0xFF000000 : var19;
               float var27 = var16 * (0.35F + 0.65F * var30);
               float var28 = var5 * Math.min(1.0F, 0.3F + 0.7F * var30);
               draw(var10, var11, var14 - var27, var15 + var27 * 0.5F, Col.alpha(var25, var28), var0, var8, var9);
               draw(var10, var11, var14 + var27, var15 - var27 * 0.5F, Col.alpha(var26, var28), var0, var8, var9);
            }

            draw(var10, var11, var14, var15, Col.alpha(var17, var5), var0, var8, var9);
            seeThrough(var10, var11, var14, var15, var17, var5, var0, var8, var9);
         }
      }
   }

   private static void seeThrough(
      class_327 var0, class_2561 var1, float var2, float var3, int var4, float var5, Matrix4f var6, class_4597 var7, class_6415 var8
   ) {
      if (var8 == class_6415.field_33993) {
         draw(var0, var1, var2, var3, Col.alpha(var4, var5 * 0.32F), var6, var7, class_6415.field_33994);
      }
   }

   private static void draw(class_327 var0, class_2561 var1, float var2, float var3, int var4, Matrix4f var5, class_4597 var6, class_6415 var7) {
      int var8 = layer++;
      if (var4 >>> 24 >= 26) {
         TMP_DRAW_MAT.set(var5).translate(0.0F, 0.0F, layerStep * var8);
         var0.method_27522(var1, var2, var3, var4, false, TMP_DRAW_MAT, var6, var7, 0, 15728880);
      }
   }

   private static float[] wordAnim(WorldLyrics.Placed var0, int var1, Lyrics.Word var2, long var3, NebulaConfig var5, float var6) {
      long var11 = chunked(var5) ? var2.start - 40L : var0.line.start - 40L + Math.min(var1, 8) * 16L;
      float var13 = Anim.progress(var3, var11, (float)var11 + 300.0F / var6);
      if (var13 <= 0.0F) {
         return null;
      }

      float var14 = 0.0F;
      float var15 = 0.0F;
      float var16 = 1.0F;
      float var17 = 1.0F;
      float var10;
      switch (var5.enterAnim) {
         case NEON:
            float var23 = (float)(var3 - var11) * var6;
            var10 = Anim.clamp01(var23 / 140.0F);
            var16 = 1.0F + 0.22F * (1.0F - Anim.easeOutCubic(Anim.clamp01(var23 / 240.0F)));
            var17 = Anim.clamp01(var23 / 230.0F);
            break;
         case FADE:
            var10 = Anim.easeInOut(var13);
            break;
         case RISE:
            float var22;
            var10 = var22 = Anim.easeOutCubic(var13);
            var15 = (1.0F - var22) * 0.9F;
            break;
         default:
            float var18 = Anim.easeOutBack(var13);
            var10 = Anim.easeOutCubic(var13);
            var15 = (1.0F - Anim.easeOutCubic(var13)) * 0.45F;
            var16 = 0.82F + 0.18F * var18;
      }

      if (var0.exitAt >= 0L) {
         long var24 = var0.exitAt + 55L * var1;
         float var9 = Anim.progress(var3, var24, (float)var24 + 650.0F / var6);
         if (var9 >= 1.0F) {
            return null;
         }

         float var20 = Anim.easeInCubic(var9);
         var10 *= 1.0F - Anim.easeInOut(var9);
         switch (var5.exitAnim) {
            case FLOAT_UP:
               var15 -= var20 * 1.6F;
               var16 *= 1.0F + var20 * 0.08F;
               break;
            case DRIFT:
               var14 += var20 * 1.8F * (rnd(var0.seed, 90) > 0.5F ? 1 : -1);
               var15 -= var20 * 0.35F;
         }
      }

      long var7;
      if (var0.w0 + var1 == var0.line.words.size() - 1
         && var3 >= var2.start
         && (var7 = Math.max(var2.end, var0.line.end) - var2.start) >= 650L
         && var3 < var2.start + var7 + 300L) {
         float var25 = (float)((var3 - var2.start) % 860L) / 860.0F;
         float var19 = (float)(Math.exp(-Math.pow((var25 - 0.08F) / 0.05F, 2.0)) + 0.55 * Math.exp(-Math.pow((var25 - 0.27F) / 0.05F, 2.0)));
         float var21 = Anim.clamp01((float)(var3 - var2.start) / 200.0F);
         var16 *= 1.0F + 0.085F * var19 * var21;
      }

      TMP_ANIM[0] = var10;
      TMP_ANIM[1] = var14;
      TMP_ANIM[2] = var15;
      TMP_ANIM[3] = var16;
      TMP_ANIM[4] = var17;
      return TMP_ANIM;
   }

   private static double clearance(float var0, float var1, double var2) {
      class_310 var4 = class_310.method_1551();
      if (var4.field_1687 != null && var4.field_1724 != null) {
         class_243 var5 = new class_243(Proj.cx, Proj.cy, Proj.cz);
         Proj.dir(var0, var1, TMP_DIR);
         double[] var6 = TMP_DIR;
         class_243 var7 = new class_243(Proj.cx + var6[0] * var2, Proj.cy + var6[1] * var2, Proj.cz + var6[2] * var2);
         class_3965 var8 = var4.field_1687.method_17742(new class_3959(var5, var7, class_3960.field_23142, class_242.field_1348, var4.field_1724));
         return var8.method_17783() != class_240.field_1332 ? var2 : var8.method_17784().method_1022(var5);
      } else {
         return var2;
      }
   }

   private static WorldLyrics.Placed findIndex(int var0) {
      for (WorldLyrics.Placed var2 : visible) {
         if (var2.line.index == var0) {
            return var2;
         }
      }

      return null;
   }

   private static double skyDist() {
      class_310 var0 = class_310.method_1551();
      double var1 = var0.field_1773.method_32796() * 0.85;
      return Math.max(20.0, Math.min(var1, ConfigManager.get().skyDistance));
   }

   private static double cloudY() {
      class_310 var0 = class_310.method_1551();
      if (var0.field_1687 != null && var0.field_1690.method_1632() != class_4063.field_18162 && var0.field_1687.method_8597().comp_642()) {
         try {
            Float var1 = (Float)var0.field_1687.method_75728().method_75695(class_12206.field_63748, new class_243(Proj.cx, Proj.cy, Proj.cz));
            return var1 == null ? Double.NaN : var1.floatValue();
         } catch (Throwable var2) {
            return 192.33;
         }
      } else {
         return Double.NaN;
      }
   }

   private static int blocked(float var0, float var1, double var2, float var4) {
      int var5 = 0;
      if (clearance(var0, var1, var2) < var2 - 0.3) {
         var5++;
      }

      if (clearance(var0 - var4, var1, var2) < var2 - 0.3) {
         var5++;
      }

      if (clearance(var0 + var4, var1, var2) < var2 - 0.3) {
         var5++;
      }

      return var5;
   }

   private static boolean inClouds(float var0, double var1, double var3) {
      if (Double.isNaN(var3)) {
         return false;
      }

      Proj.dir(0.0F, var0, TMP_DIR);
      double var5 = Proj.cy + TMP_DIR[1] * var1;
      return Math.abs(var5 - var3) < 6.0;
   }

   static float wrap(float var0) {
      if ((var0 = var0 % 360.0F) > 180.0F) {
         var0 -= 360.0F;
      }

      if (var0 < -180.0F) {
         var0 += 360.0F;
      }

      return var0;
   }

   private static boolean quiet(Lyrics var0, Lyrics.Line var1, long var2) {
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

   private static Lyrics.Line noteLine(long var0) {
      long var2 = var0 / 1700L;
      if (var2 != noteSlot || noteSong != songSeq || noteLine == null) {
         noteSlot = var2;
         noteSong = songSeq;
         long var4 = var2 * 1700L;
         noteLine = Lyrics.Line.notes(-1 - (int)(var2 % 100000L), NOTES[(int)(var2 % NOTES.length)], var4, var4 + 2900L);
      }

      return noteLine;
   }

   private static String fontOf(WorldLyrics.Placed var0, NebulaConfig var1) {
      return var0.line.index < 0 ? "minecraft" : var1.font;
   }

   private static WorldLyrics.Placed find(Lyrics.Line var0, int var1) {
      for (WorldLyrics.Placed var3 : visible) {
         if (var3.line == var0 && var3.w0 == var1) {
            return var3;
         }
      }

      return null;
   }

   private static float rnd(long var0, int var2) {
      return Anim.hash01(var0 * 31L + var2);
   }

   private static boolean overPlayer(WorldLyrics.Placed var0, NebulaConfig var1) {
      class_310 var6 = class_310.method_1551();
      if (var6.field_1687 != null && var6.field_1724 != null) {
         boolean var7 = !var6.field_1690.method_31044().method_31034();
         anchorInto(var0, var1, TMP_ANCHOR);
         double[] var8 = TMP_ANCHOR;
         double var9 = var8[0] - Proj.cx;
         double var2;
         double var4;
         double var11 = Math.sqrt(var9 * var9 + (var4 = var8[1] - Proj.cy) * var4 + (var2 = var8[2] - Proj.cz) * var2);
         if (var11 < 0.001) {
            return false;
         }

         float var13 = (float)Math.toDegrees(Math.atan2(-var9, var2));
         float var14 = (float)(-Math.toDegrees(Math.asin(var4 / var11)));
         float var15 = (float)(var0.dist / var11);

         for (class_1657 var17 : var6.field_1687.method_18456()) {
            class_238 var18;
            class_243 var19;
            double var20;
            if ((var17 != var6.field_1724 || var7)
               && !((var20 = (var19 = (var18 = var17.method_5829()).method_1005().method_1023(Proj.cx, Proj.cy, Proj.cz)).method_1033()) > 48.0)
               && !(var20 < 0.3)
               && !(var20 < var11)) {
               float var22 = (float)Math.toDegrees(Math.atan2(-var19.field_1352, var19.field_1350));
               float var23 = (float)(-Math.toDegrees(Math.asin(var19.field_1351 / var20)));
               float var24 = (float)Math.toDegrees(Math.atan(var18.method_17939() * 0.5 / var20));
               float var25 = (float)Math.toDegrees(Math.atan(var18.method_17940() * 0.5 / var20));
               if (Math.abs(wrap(var13 - var22)) < var24 + var0.angW * var15 && Math.abs(var14 - var23) < var25 + var0.angH * var15) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static Set<WorldLyrics.Placed> playerCovers() {
      HashSet var0 = new HashSet();
      class_310 var1 = class_310.method_1551();
      if (var1.field_1687 != null && var1.field_1724 != null) {
         NebulaConfig var2 = ConfigManager.get();
         class_243 var3 = new class_243(Proj.cx, Proj.cy, Proj.cz);
         boolean var4 = !var1.field_1690.method_31044().method_31034();

         for (class_1657 var6 : var1.field_1687.method_18456()) {
            class_238 var7;
            class_243 var8;
            double var9;
            if ((var6 != var1.field_1724 || var4)
               && !((var9 = (var8 = (var7 = var6.method_5829()).method_1005().method_1020(var3)).method_1033()) > 48.0)
               && !(var9 < 0.3)) {
               float var11 = (float)Math.toDegrees(Math.atan2(-var8.field_1352, var8.field_1350));
               float var12 = (float)(-Math.toDegrees(Math.asin(var8.field_1351 / var9)));
               float var13 = (float)Math.toDegrees(Math.atan(var7.method_17939() * 0.5 / var9));
               float var14 = (float)Math.toDegrees(Math.atan(var7.method_17940() * 0.5 / var9));

               for (WorldLyrics.Placed var16 : visible) {
                  anchorInto(var16, var2, TMP_ANCHOR);
                  double[] var21 = TMP_ANCHOR;
                  double var22 = var21[0] - Proj.cx;
                  double var17;
                  double var19;
                  double var24 = Math.sqrt(var22 * var22 + (var19 = var21[1] - Proj.cy) * var19 + (var17 = var21[2] - Proj.cz) * var17);
                  if (!(var24 < var9)) {
                     float var26 = (float)Math.toDegrees(Math.atan2(-var22, var17));
                     float var27 = (float)(-Math.toDegrees(Math.asin(var19 / var24)));
                     float var28 = (float)Math.toDegrees(Math.atan(1.6 / var24));
                     float var29 = (float)Math.toDegrees(Math.atan(0.5 / var24));
                     if (Math.abs(wrap(var26 - var11)) < var13 + var28 && Math.abs(var27 - var12) < var14 + var29) {
                        var0.add(var16);
                     }
                  }
               }
            }
         }

         return var0;
      } else {
         return var0;
      }
   }

   private static List<float[]> avoidBoxes() {
      ArrayList var1 = new ArrayList();
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 != null && var2.field_1724 != null) {
         class_243 var3 = new class_243(Proj.cx, Proj.cy, Proj.cz);
         ArrayList<class_1297> var4 = new ArrayList<>();

         for (class_1657 var6 : var2.field_1687.method_18456()) {
            if (var6 != var2.field_1724) {
               var4.add(var6);
            }
         }

         class_1297 var16 = var2.field_1692;
         class_1309 var0;
         if (var16 instanceof class_1309 && !var4.contains(var0 = (class_1309)var16)) {
            var4.add(var0);
         }

         for (class_1297 var7 : var4) {
            class_238 var8 = var7.method_5829();
            class_243 var9 = var8.method_1005().method_1020(var3);
            double var10 = var9.method_1033();
            if (!(var10 > 40.0) && !(var10 < 0.3)) {
               float var12 = (float)Math.toDegrees(Math.atan2(-var9.field_1352, var9.field_1350));
               float var13 = (float)(-Math.toDegrees(Math.asin(var9.field_1351 / var10)));
               float var14 = (float)Math.toDegrees(Math.atan((var8.method_17939() * 0.5 + 0.9) / var10));
               float var15 = (float)Math.toDegrees(Math.atan((var8.method_17940() * 0.5 + 1.0) / var10));
               var1.add(new float[]{var12, var13, var14, var15});
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static float crowd(class_243 var0) {
      float var1 = 0.0F;

      for (WorldLyrics.Placed var3 : visible) {
         double var4 = Math.sqrt(
            (var3.ax - var0.field_1352) * (var3.ax - var0.field_1352)
               + (var3.ay - var0.field_1351) * (var3.ay - var0.field_1351)
               + (var3.az - var0.field_1350) * (var3.az - var0.field_1350)
         );
         if (var4 < 3.5) {
            var1 += (float)(3.5 - var4) * 160.0F;
         }
      }

      return var1;
   }

   private static boolean empty(class_310 var0, class_2338 var1) {
      return var0.field_1687.method_8320(var1).method_26220(var0.field_1687, var1).method_1110() && var0.field_1687.method_8316(var1).method_15769();
   }

   private static boolean solid(class_310 var0, class_2338 var1) {
      return !var0.field_1687.method_8320(var1).method_26220(var0.field_1687, var1).method_1110() || !var0.field_1687.method_8316(var1).method_15769();
   }

   private static void wallPlace(WorldLyrics.Placed var0, long var1) {
      class_310 var3 = class_310.method_1551();
      class_243 var4 = new class_243(Proj.cx, Proj.cy, Proj.cz);
      class_243 var5 = null;
      class_243 var6 = null;
      Quaternionf var7 = null;
      float var8 = -1.0E9F;
      if (var3.field_1687 != null && var3.field_1724 != null) {
         for (int var14 = 0; var14 < 10; var14++) {
            float var13 = Proj.yaw + (var14 == 0 ? 0.0F : (rnd(var1, 200 + var14 * 2) * 2.0F - 1.0F) * 35.0F);
            double[] var16 = Proj.dir(
               var13, Math.max(-30.0F, Math.min(25.0F, Proj.pitch * 0.5F + (var14 == 0 ? 0.0F : (rnd(var1, 201 + var14 * 2) - 0.5F) * 24.0F)))
            );
            class_3965 var12 = var3.field_1687
               .method_17742(
                  new class_3959(
                     var4, var4.method_1031(var16[0] * 16.0, var16[1] * 16.0, var16[2] * 16.0), class_3960.field_17558, class_242.field_1347, var3.field_1724
                  )
               );
            if (var12.method_17783() == class_240.field_1332) {
               class_2350 var17 = var12.method_17780();
               double var18 = var12.method_17784().method_1022(var4);
               if (var17.method_10166().method_10179() && !(var18 < 2.5)) {
                  class_243 var11 = new class_243(var17.method_10148(), 0.0, var17.method_10165());
                  class_243 var10 = new class_243(var11.field_1350, 0.0, -var11.field_1352);
                  float var9 = 1000.0F - (float)Math.abs(var18 - 6.0) * 20.0F - Math.abs(wrap(var13 - Proj.yaw)) * 2.0F - crowd(var12.method_17784());

                  for (int var20 = -2; var20 <= 2; var20++) {
                     if (var20 != 0) {
                        class_243 var22 = var12.method_17784().method_1019(var10.method_1021(var20 * 1.1));
                        class_2338 var23 = class_2338.method_49638(var22.method_1020(var11.method_1021(0.5)));
                        class_2338 var24 = class_2338.method_49638(var22.method_1019(var11.method_1021(0.5)));
                        boolean var21 = !var3.field_1687.method_8320(var23).method_26215() && empty(var3, var24);
                        if (!var21) {
                           var9 -= Math.abs(var20) == 1 ? 260.0F : 120.0F;
                        }
                     }
                  }

                  if (var9 > var8) {
                     var8 = var9;
                     var6 = var11;
                     var5 = var12.method_17784().method_1019(var11.method_1021(0.04));
                     float var36 = (float)Math.toDegrees(Math.atan2(var11.field_1352, -var11.field_1350));
                     var7 = new Quaternionf().rotationYXZ((float) Math.PI - (float)Math.toRadians(var36), 0.0F, 0.0F);
                  }
               }
            }
         }

         if (var5 == null) {
            float var33 = -1.0E9F;

            for (int var15 = 0; var15 < 8; var15++) {
               float var32 = Proj.yaw + (var15 == 0 ? 0.0F : (rnd(var1, 230 + var15 * 2) * 2.0F - 1.0F) * 25.0F);
               double var34 = 4.5 + rnd(var1, 231 + var15 * 2) * 2.5;
               double[] var35 = Proj.dir(var32, 0.0F);
               class_243 var30 = var4.method_1031(var35[0] * var34, 1.0, var35[2] * var34);
               class_3965 var19 = var3.field_1687
                  .method_17742(new class_3959(var30, var30.method_1031(0.0, -8.0, 0.0), class_3960.field_17558, class_242.field_1347, var3.field_1724));
               float var26;
               class_243 var29;
               class_3965 var31;
               if (var19.method_17783() == class_240.field_1332
                  && var19.method_17780() == class_2350.field_11036
                  && (
                     (var31 = var3.field_1687
                                 .method_17742(
                                    new class_3959(
                                       var4,
                                       var29 = var19.method_17784().method_1031(0.0, 0.04, 0.0),
                                       class_3960.field_23142,
                                       class_242.field_1348,
                                       var3.field_1724
                                    )
                                 ))
                              .method_17783()
                           != class_240.field_1332
                        || !(var31.method_17784().method_1022(var29) > 0.3)
                  )
                  && !((var26 = (var15 == 0 ? 50 : 0) - crowd(var29)) <= var33)) {
                  var33 = var26;
                  var5 = var29;
                  var6 = new class_243(0.0, 1.0, 0.0);
                  float var37 = (float)Math.toDegrees(Math.atan2(-(var29.field_1352 - var4.field_1352), var29.field_1350 - var4.field_1350));
                  var7 = new Quaternionf().rotationYXZ((float) Math.PI - (float)Math.toRadians(var37), -((float)Math.toRadians(90.0)), 0.0F);
               }
            }
         }
      }

      if (var5 == null) {
         double[] var27 = Proj.dir(Proj.yaw, Math.max(-20.0F, Math.min(20.0F, Proj.pitch)));
         var5 = var4.method_1031(var27[0] * 6.0, var27[1] * 6.0, var27[2] * 6.0);
      }

      var0.ax = var5.field_1352;
      var0.ay = var5.field_1351;
      var0.az = var5.field_1350;
      class_243 var28 = var5.method_1020(var4);
      var0.dist = Math.max(2.5, var28.method_1033());
      var0.yaw = (float)Math.toDegrees(Math.atan2(-var28.field_1352, var28.field_1350));
      var0.pitch = var0.dist < 1.0E-4 ? 0.0F : (float)(-Math.toDegrees(Math.asin(var28.field_1351 / var28.method_1033())));
      var0.surf = var7;
      var0.surfN = var7 == null ? null : var6;
      var0.fit = 1.0F;
   }

   private static void fitToSurface(WorldLyrics.Placed var0, NebulaConfig var1, float[] var2) {
      class_310 var3 = class_310.method_1551();
      if (var0.surf != null && var0.surfN != null && var3.field_1687 != null) {
         float var4 = Float.MAX_VALUE;
         float var5 = -Float.MAX_VALUE;
         float var6 = Float.MAX_VALUE;
         float var7 = -Float.MAX_VALUE;

         for (int var8 = 0; var8 < var0.n(); var8++) {
            var4 = Math.min(var4, var0.wx0[var8] - var2[var8] / 2.0F);
            var5 = Math.max(var5, var0.wx0[var8] + var2[var8] / 2.0F);
            var6 = Math.min(var6, -var0.wy0[var8] - var0.wsize[var8] * 0.45F);
            var7 = Math.max(var7, -var0.wy0[var8] + var0.wsize[var8] * 0.45F);
         }

         if (!(var4 > var5)) {
            Vector3f var33 = var0.surf.transform(new Vector3f(1.0F, 0.0F, 0.0F));
            Vector3f var9 = var0.surf.transform(new Vector3f(0.0F, 1.0F, 0.0F));
            class_243 var10 = new class_243(var33.x, var33.y, var33.z);
            class_243 var11 = new class_243(var9.x, var9.y, var9.z);
            class_243 var12 = var0.surfN;
            class_243 var13 = new class_243(var0.ax, var0.ay, var0.az);
            float[] var14 = new float[]{1.0F, 0.8F, 0.65F, 0.5F};
            double[] var15 = new double[]{0.0, 0.5, -0.5, 1.0, -1.0, 1.5, -1.5, 2.0, -2.0, 3.0, -3.0};
            double[] var16 = new double[]{0.0, 1.0, -1.0};
            float[] var17 = var14;
            int var18 = var17.length;

            for (int var19 = 0; var19 < var18; var19++) {
               float var20;
               var0.fit = var20 = var17[var19];
               float var21 = em(var0, var1);

               for (double var25 : var16) {
                  for (double var30 : var15) {
                     class_243 var32 = var13.method_1019(var10.method_1021(var30)).method_1019(var11.method_1021(var25));
                     if (fits(var3, var32, var10, var11, var12, var4 * var21, var5 * var21, var6 * var21, var7 * var21)) {
                        var0.ax = var32.field_1352;
                        var0.ay = var32.field_1351;
                        var0.az = var32.field_1350;
                        return;
                     }
                  }
               }
            }

            var0.fit = 0.5F;
         }
      }
   }

   private static boolean fits(
      class_310 var0, class_243 var1, class_243 var2, class_243 var3, class_243 var4, double var5, double var7, double var9, double var11
   ) {
      int var13 = Math.max(2, (int)Math.ceil((var7 - var5) / 0.45));
      int var14 = Math.max(1, (int)Math.ceil((var11 - var9) / 0.45));

      for (int var15 = 0; var15 <= var13; var15++) {
         double var16 = var5 + (var7 - var5) * var15 / var13;

         for (int var18 = 0; var18 <= var14; var18++) {
            double var19 = var9 + (var11 - var9) * var18 / var14;
            class_243 var21 = var1.method_1019(var2.method_1021(var16)).method_1019(var3.method_1021(var19));
            class_2338 var22 = class_2338.method_49638(var21.method_1020(var4.method_1021(0.3)));
            class_2338 var23 = class_2338.method_49638(var21.method_1019(var4.method_1021(0.3)));
            if (!solid(var0, var22)) {
               return false;
            }

            if (!empty(var0, var23)) {
               return false;
            }
         }
      }

      return true;
   }

   private static void place(WorldLyrics.Placed var0, NebulaConfig var1) {
      long var17 = var0.seed;
      boolean var19 = var1.randomPosition;
      if (var1.followView || var1.viewLock) {
         ;
      }

      boolean var21 = var1.lyricsStyle == NebulaConfig.LyricsStyle.SKY;
      boolean var16 = var1.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING && IrisCompat.shadersOn();
      int var23 = var19 ? (var1.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING ? 40 : 12) : (!var21 && !var16 ? 1 : 8);
      double var24 = var1.lyricsStyle == NebulaConfig.LyricsStyle.SCREEN ? Double.NaN : cloudY();
      float var26 = -1.0E9F;
      float var27 = 0.0F;
      float var28 = 0.0F;
      float var29 = 0.5F;
      float var30 = 0.3F;
      float var31 = 6.0F;
      float var32 = 0.0F;
      float var33 = 0.0F;
      double var34 = 6.0;
      List<float[]> var36 = var1.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING ? avoidBoxes() : List.of();

      for (int var15 = 0; var15 < var23; var15++) {
         float var46 = var19 ? rnd(var17, 100 + var15 * 3) * 2.0F - 1.0F : 0.0F;
         float var47 = var19 ? rnd(var17, 101 + var15 * 3) : 0.5F;
         float var48 = var19 ? rnd(var17, 102 + var15 * 3) : 0.5F;
         float var14 = 0.0F;
         float var13 = 0.0F;
         float var12 = 0.0F;
         float var11 = 0.0F;
         float var10 = 0.0F;
         float var49 = 0.0F;
         double var50 = 8.0;
         float var52 = 6.0F;
         float var9 = 1000.0F;
         switch (var1.lyricsStyle) {
            case SKY:
               if (var1.skyWords) {
                  var50 = skyDist();
                  var14 = Proj.yaw + var46 * 36.0F;
                  var13 = Math.max(-55.0F, Math.min(-4.0F, Proj.pitch * 0.5F - 16.0F + (var47 - 0.5F) * 30.0F));
                  int var45 = blocked(var14, var13, var50, 6.0F);
                  var9 -= var45 * 450;
                  if (inClouds(var13, var50, var24)) {
                     var9 -= 500.0F;
                  }
               } else {
                  var50 = skyDist();
                  float var71 = (float)Math.toDegrees(Math.atan(em(var0, var1) / var50));
                  float var98 = var71 * 2.0F;
                  float var93 = var71 * 1.9F;
                  int var7 = var0.line.index >= 0 ? (var0.line.index % 2 == 0 ? -1 : 1) : 0;
                  WorldLyrics.Placed var118 = var7 > 0 ? findIndex(var0.line.index - 1) : null;
                  if (var118 != null) {
                     if (var15 > 0) {
                        continue;
                     }

                     var10 = var118.pairYaw;
                     var49 = var118.pairPitch;
                     var9 += 5000.0F;
                  } else {
                     float var64 = var15 == 0 ? 0.0F : var46;
                     float var88 = var15 == 0 ? 0.5F : var47;
                     if (var15 == 0) {
                        var9 += 120.0F;
                     }

                     var10 = Proj.yaw + var64 * 14.0F;
                     var49 = Math.min(Proj.pitch - (8.0F + (var88 - 0.5F) * 6.0F) - (var15 >= var23 / 2 ? 4.0F : 0.0F), -3.0F - var93);
                  }

                  var14 = var10 + var7 * var98;
                  var13 = var49 + var7 * var93;
                  float var65 = var14;
                  float var89 = var13;
                  int var125 = blocked(var65, var89, var50, 8.0F);
                  var9 -= var125 * 450;
                  if (inClouds(var89, var50, var24)) {
                     var9 -= 500.0F;
                  }
               }
               break;
            case FLOATING:
               if (var16 && !var19) {
                  var46 = var15 == 0 ? 0.0F : rnd(var17, 100 + var15 * 3) * 2.0F - 1.0F;
                  var47 = var15 == 0 ? 0.5F : rnd(var17, 101 + var15 * 3);
                  var48 = var15 == 0 ? 0.5F : rnd(var17, 102 + var15 * 3);
                  if (var15 == 0) {
                     var9 += 120.0F;
                  }
               }

               var14 = !var1.followView && !var1.viewLock
                  ? Proj.yaw + (var46 < 0.0F ? -1.0F : 1.0F) * (8.0F + Math.abs(var46) * 26.0F)
                  : (var1.viewLock ? 0.0F : Proj.yaw) + var46 * 13.0F;
               float var41 = (var47 - 0.5F) * 26.0F;
               var13 = Math.max(-40.0F, Math.min(28.0F, (var1.viewLock ? 0.0F : Proj.pitch * 0.6F) + var41 - 9.0F));
               var50 = (var16 ? 4.5F + var48 * 2.5F : 5.0F + var48 * 2.5F) * Math.max(0.4F, Math.min(2.0F, var1.lyricsDistance));
               float var6 = var1.viewLock ? Proj.yaw + var14 : var14;
               float var53 = var1.viewLock ? Proj.pitch + var13 : var13;
               float var44 = Math.abs(wrap(var6 - Proj.yaw));
               float var43 = Math.abs(var53 - Proj.pitch);
               if (var44 < 4.0F && var43 < 3.0F) {
                  var9 -= 250.0F;
               }

               for (float[] var55 : var36) {
                  float var56 = Math.abs(wrap(var6 - var55[0])) - var55[2] - 12.0F;
                  float var57 = Math.abs(var53 - var55[1]) - var55[3] - 6.0F;
                  if (var56 < 0.0F && var57 < 0.0F) {
                     var9 -= 4000.0F;
                  }
               }

               if (!var36.isEmpty() && var44 < 14.0F && var43 < 10.0F) {
                  var9 -= 1500.0F;
               }

               float var8 = (float)Math.toDegrees(Math.atan(2.8 / var50));
               int var124 = blocked(var6, var53, var50, var8);
               var9 -= var124 * 800;
               float var130 = (float)Math.toDegrees(Math.atan(0.7 / var50));
               int var132 = blocked(var6, var53 - var130, var50, var8) + blocked(var6, var53 + var130, var50, var8);
               var9 -= (var124 + var132) * 700;
               if (inClouds(var53, var50, var24)) {
                  var9 -= 500.0F;
               }

               var52 = (float)(var50 / Math.max(0.4F, Math.min(2.0F, var1.lyricsDistance)));
               double var39 = clearance(var6, var53, var50 + 4.0);
               if (var39 < var50 + 4.0) {
                  var9 -= 800.0F;
                  if (var39 < 2.2) {
                     var9 -= 700.0F;
                  }

                  var50 = Math.max(1.8, var39 - 0.8);
                  var9 -= (float)(8.0 - var39) * 10.0F;
               }
               break;
            case SCREEN:
               var12 = var1.screenLyricsX + (var19 ? var46 * 0.26F : 0.0F);
               var11 = var1.screenLyricsY + (var19 ? (var47 - 0.5F) * 0.24F : 0.0F);
               if (Math.abs(var12 - 0.5F) < 0.18F && Math.abs(var11 - 0.5F) < 0.12F) {
                  var11 = 0.32F;
               }
         }

         float var90 = 1000.0F;
         float var66 = 0.0F;

         for (WorldLyrics.Placed var119 : visible) {
            if (var119.exitAt < 0L || var1.lyricsStyle != NebulaConfig.LyricsStyle.SCREEN) {
               float var99;
               if (var1.lyricsStyle == NebulaConfig.LyricsStyle.SCREEN) {
                  float var94 = (var119.sx - var12) * 1.6F;
                  var66 = var119.sy - var11;
                  var99 = (float)Math.sqrt(var94 * var94 + var66 * var66) * 100.0F;
               } else {
                  var66 = var119.yaw;
                  float var38 = var119.pitch;
                  double var58;
                  double var60;
                  double var126;
                  double var133;
                  if (!var1.viewLock
                     && var1.lyricsStyle != NebulaConfig.LyricsStyle.WALL
                     && (
                           var60 = Math.sqrt(
                              (var58 = var119.ax - Proj.cx) * var58 + (var133 = var119.ay - Proj.cy) * var133 + (var126 = var119.az - Proj.cz) * var126
                           )
                        )
                        > 0.001) {
                     var66 = (float)Math.toDegrees(Math.atan2(-var58, var126));
                     var38 = (float)(-Math.toDegrees(Math.asin(var133 / var60)));
                  }

                  float var62 = Math.abs(wrap(var66 - var14));
                  float var37 = Math.abs(var38 - var13) * 2.2F;
                  var99 = (float)Math.sqrt(var62 * var62 + var37 * var37);
               }

               var90 = Math.min(var90, var99);
            }
         }

         if ((var1.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING || skyWords(var1)) && !var1.viewLock) {
            float var120 = skyWords(var1) ? em(var0, var1) : (float)(0.0765 * Math.max(2.5, var52)) * var1.lyricsScale;
            int var103 = 0;

            for (int var127 = var0.w0; var127 < var0.w1; var127++) {
               var103 += var0.line.words.get(var127).text.length() + 1;
            }

            float var100 = (float)Math.toDegrees(Math.atan(var103 * 0.55F * var120 / 2.0F / var50));
            float var95 = (float)Math.toDegrees(Math.atan(0.8F * var120 / var50));

            for (WorldLyrics.Placed var131 : visible) {
               double var134 = var131.ax - Proj.cx;
               double var86 = var131.ay - Proj.cy;
               double var135 = var131.az - Proj.cz;
               double var136 = Math.sqrt(var134 * var134 + var86 * var86 + var135 * var135);
               if (!(var136 < 0.001)) {
                  float var83 = (float)(var131.dist / var136);
                  float var137 = (float)Math.toDegrees(Math.atan2(-var134, var135));
                  float var85 = (float)(-Math.toDegrees(Math.asin(var86 / var136)));
                  if (Math.abs(wrap(var137 - var14)) < var100 + var131.angW * var83 + 3.0F && Math.abs(var85 - var13) < var95 + var131.angH * var83 + 2.5F) {
                     var9 -= 12000.0F;
                  } else if (Math.abs(wrap(var137 - var14)) < var100 + var131.angW * var83 + 6.0F
                     && Math.abs(var85 - var13) < var95 + var131.angH * var83 + 4.0F) {
                     var9 -= 600.0F;
                  }
               }
            }
         }

         if (var90 < 22.0F) {
            var9 -= (22.0F - var90) * 40.0F;
         }

         if ((var9 = var9 + Math.min(var90, 60.0F) * 4.0F) > var26) {
            var26 = var9;
            var27 = var14;
            var28 = var13;
            var34 = var50;
            var29 = var12;
            var30 = var11;
            var31 = var52;
            var32 = var10;
            var33 = var49;
         }
      }

      var0.yaw = var27;
      var0.pitch = var28;
      var0.sx = var29;
      var0.sy = var30;
      var0.dist = var34;
      var0.sizeDist = var31;
      var0.pairYaw = var32;
      var0.pairPitch = var33;
      var0.surf = null;
      if (var1.lyricsStyle == NebulaConfig.LyricsStyle.WALL) {
         wallPlace(var0, var17);
      }

      if ((var1.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING || var1.lyricsStyle == NebulaConfig.LyricsStyle.SKY) && !var1.viewLock) {
         double[] var84 = Proj.dir(var27, var28);
         var0.ax = Proj.cx + var84[0] * var34;
         var0.ay = Proj.cy + var84[1] * var34;
         var0.az = Proj.cz + var84[2] * var34;
      }

      if (var1.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING && !var1.viewLock) {
         var0.ay = var0.ay + var1.floatHeight;
      }

      boolean var5 = var1.lyricsStyle == NebulaConfig.LyricsStyle.SKY;
      if (var5 && var1.arcLayout) {
         float var10000 = (rnd(var17, 5) > 0.5F ? 1.0F : -1.0F) * (var1.skyWords ? 8.0F + rnd(var17, 6) * 16.0F : 3.0F + rnd(var17, 6) * 4.0F);
      } else {
         var0.turn = 0.0F;
      }

      if (var1.arcLayout) {
         if (var5) {
            if (var1.skyWords) {
               float var138 = -22.0F + rnd(var17, 4) * 44.0F;
            } else {
               float var139 = -1.5F + rnd(var17, 4) * 3.0F;
            }
         } else {
            float var140 = -10.0F + rnd(var17, 4) * 14.0F;
         }
      } else {
         var0.tilt = 0.0F;
      }

      if (var1.lyricsStyle == NebulaConfig.LyricsStyle.WALL) {
         var0.tilt = var1.arcLayout ? -3.0F + rnd(var17, 4) * 6.0F : 0.0F;
      }

      List var87 = var0.line.words;
      int var40 = var0.n();
      String var91 = fontOf(var0, var1);
      float var79 = Gfx.textWidth(" ", var91, 1.0F);
      float[] var92 = new float[var40];

      for (int var96 = 0; var96 < var40; var96++) {
         int var101 = var0.w0 + var96;
         float var80 = 1.0F;
         if (var1.varySizes) {
            float var78 = rnd(var17, 10 + var101);
            if (var78 > 0.82F) {
               var80 = 1.4F;
            } else if (var78 > 0.55F) {
               var80 = 1.12F;
            } else {
               var80 = var78 < 0.2F ? 0.82F : 0.96F;
            }

            if (var96 == 0 && ((Lyrics.Word)var87.get(var101)).text.length() <= 2 && !var5) {
               var80 = 1.35F;
            }
         }

         var0.wsize[var96] = var80;
         var92[var96] = (Gfx.textWidth(Lyrics.show(((Lyrics.Word)var87.get(var101)).text), var91, 1.0F) + 0.08F) * var80;
         var0.wrot[var96] = var1.arcLayout && !var5 ? (rnd(var17, 40 + var101) - 0.5F) * 8.0F : 0.0F;
      }

      float var97 = Math.max(0.26F, var79);
      float var102 = var5 ? 18.0F : (chunked(var1) ? 99.0F : 9.5F);
      ArrayList<int[]> var104 = new ArrayList();

      for (int var105 = 0; var105 < 20; var105++) {
         var104.clear();
         int var107 = 0;
         float var76 = 0.0F;

         for (int var109 = 0; var109 < var40; var109++) {
            float var81 = var92[var109] + (var109 > var107 ? var97 : 0.0F);
            if (var109 > var107 && var76 + var81 > var102) {
               var104.add(new int[]{var107, var109});
               var107 = var109;
               var76 = var92[var109];
            } else {
               var76 += var81;
            }
         }

         var104.add(new int[]{var107, var40});
         if (!var5 || var104.size() <= 3) {
            break;
         }

         var102 *= 1.25F;
      }

      float var106 = 0.0F;

      for (int[] var110 : var104) {
         float var82 = 0.0F;

         for (int var4 = var110[0]; var4 < var110[1]; var4++) {
            var82 += var92[var4] + (var4 > var110[0] ? var97 : 0.0F);
         }

         var106 = Math.max(var106, var82);
      }

      float var2;
      float var111 = var2 = var5 ? 1.4F : 1.5F;
      float var112 = (var104.size() - 1) * var111;

      for (int var63 = 0; var63 < var104.size(); var63++) {
         int var70 = ((int[])var104.get(var63))[0];
         int var113 = ((int[])var104.get(var63))[1];
         float var69 = 0.0F;

         for (int var51 = var70; var51 < var113; var51++) {
            var69 += var92[var51] + (var51 > var70 ? var97 : 0.0F);
         }

         float var72 = var5
            ? 0.0F
            : (var104.size() > 1 ? (var63 == 0 ? -1.0F : 1.0F) * (var5 ? 0.9F : 0.6F) * (var19 ? 0.5F + rnd(var17, 60 + var63) * 0.5F : 0.6F) : 0.0F);
         float var77 = var5 ? -var106 / 2.0F : -var69 / 2.0F + var72;

         for (int var114 = var70; var114 < var113; var114++) {
            float var116;
            var0.wx0[var114] = var116 = var77 + var92[var114] / 2.0F;
            float var121 = var1.arcLayout ? (var5 ? 0.008F : 0.03F) * (var116 * var116) : 0.0F;
            var0.wy0[var114] = -var112 / 2.0F + var63 * var111 + (var5 ? -var121 : var121) - (var0.wsize[var114] - 1.0F) * 0.35F;
            var77 += var92[var114] + var97;
         }
      }

      var0.rowsN = var104.size();
      float var117 = em(var0, var1);
      var0.angW = (float)Math.toDegrees(Math.atan(var106 * 0.5F * var117 / Math.max(0.5, var0.dist)));
      var0.angH = (float)Math.toDegrees(Math.atan(var104.size() * 0.7F * var117 / Math.max(0.5, var0.dist)));
      WorldLyrics.Placed var115;
      if (var5
         && !var1.viewLock
         && !var1.skyWords
         && var0.line.index >= 0
         && var0.line.index % 2 == 1
         && (var115 = findIndex(var0.line.index - 1)) != null
         && var115.rowsN + var0.rowsN > 2) {
         float var122 = (float)Math.toDegrees(Math.atan(em(var0, var1) / var0.dist));
         var0.pitch = var0.pitch + (var115.rowsN - 1 + var0.rowsN - 1) * var111 * 0.5F * var122;
         double[] var129 = Proj.dir(var0.yaw, var0.pitch);
         var0.ax = Proj.cx + var129[0] * var0.dist;
         var0.ay = Proj.cy + var129[1] * var0.dist;
         var0.az = Proj.cz + var129[2] * var0.dist;
      }

      if (Fonts.isRtl(var0.line.text)) {
         for (int var123 = 0; var123 < var40; var123++) {
            var0.wx0[var123] = -var0.wx0[var123];
         }
      }

      if (var1.lyricsStyle == NebulaConfig.LyricsStyle.WALL) {
         fitToSurface(var0, var1, var92);
      }

      if (var1.lyricsStyle == NebulaConfig.LyricsStyle.FLOATING && !var1.viewLock) {
         keepOutOfBlocks(var0, var1, var92);
      }
   }

   private static void keepOutOfBlocks(WorldLyrics.Placed var0, NebulaConfig var1, float[] var2) {
      class_310 var5 = class_310.method_1551();
      if (var5.field_1687 != null) {
         float var6 = em(var0, var1);
         Quaternionf var7 = facingInto(var0, var1, TMP_Q).mul(TMP_Q2.rotationZ(-var0.tilt * (float) (Math.PI / 180.0)));
         double var8 = var0.ax;
         double var10 = var0.ay;
         double var12 = var0.az;
         if (wordsInBlocks(var5, var0, var7, var6, var2)) {
            double var14 = var8 - Proj.cx;
            double var16 = var10 - Proj.cy;
            double var18 = var12 - Proj.cz;
            double var20 = Math.sqrt(var14 * var14 + var16 * var16 + var18 * var18);

            for (double var3 = var20 - 0.4; var3 >= 1.8; var3 -= 0.4) {
               double var22 = var3 / var20;
               var0.ax = Proj.cx + var14 * var22;
               var0.ay = Proj.cy + var16 * var22;
               var0.az = Proj.cz + var18 * var22;
               if (!wordsInBlocks(var5, var0, var7, var6, var2)) {
                  var0.dist = var3;
                  return;
               }
            }

            for (double var24 = 0.5; var24 <= 3.01; var24 += 0.5) {
               var0.ax = var8;
               var0.ay = var10 + var24;
               var0.az = var12;
               if (!wordsInBlocks(var5, var0, var7, var6, var2)) {
                  return;
               }
            }

            var0.ax = var8;
            var0.ay = var10;
            var0.az = var12;
         }
      }
   }

   private static boolean wordsInBlocks(class_310 var0, WorldLyrics.Placed var1, Quaternionf var2, float var3, float[] var4) {
      Vector3f var5 = new Vector3f();
      class_2339 var6 = new class_2339();

      for (int var7 = 0; var7 < var1.n(); var7++) {
         float var8 = var4[var7] * var3 * 0.5F;
         float var9 = 0.42F * var1.wsize[var7] * var3;
         float var10 = var1.wx0[var7] * var3;
         float var11 = -var1.wy0[var7] * var3;
         int var12 = Math.max(3, (int)Math.ceil(var8 * 2.0F / 0.2F) + 1);
         int var13 = Math.max(2, (int)Math.ceil(var9 * 2.0F / 0.2F) + 1);

         for (int var14 = 0; var14 < var12; var14++) {
            for (int var15 = 0; var15 < var13; var15++) {
               var5.set(var10 - var8 + 2.0F * var8 * var14 / (var12 - 1), var11 - var9 + 2.0F * var9 * var15 / (var13 - 1), 0.0F);
               var2.transform(var5);
               double var17 = var1.ax + var5.x;
               double var19 = var1.ay + var5.y;
               double var21 = var1.az + var5.z;
               var6.method_10102(Math.floor(var17), Math.floor(var19), Math.floor(var21));
               class_2680 var23 = var0.field_1687.method_8320(var6);
               class_265 var16;
               if (!var23.method_26215() && !(var16 = var23.method_26218(var0.field_1687, var6)).method_1110()) {
                  double var24 = var17 - var6.method_10263();
                  double var26 = var19 - var6.method_10264();
                  double var28 = var21 - var6.method_10260();

                  for (class_238 var31 : var16.method_1090()) {
                     Objects.requireNonNull(var31);
                     if (var24 >= -0.05) {
                        Objects.requireNonNull(var31);
                        if (var24 <= 0.05) {
                           Objects.requireNonNull(var31);
                           if (var26 >= -0.05) {
                              Objects.requireNonNull(var31);
                              if (var26 <= 0.05) {
                                 Objects.requireNonNull(var31);
                                 if (var28 >= -0.05) {
                                    Objects.requireNonNull(var31);
                                    if (var28 <= 0.05) {
                                       return true;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private static void drawScreen(
      class_332 var0, WorldLyrics.Placed var1, long var2, NebulaConfig var4, Themes.Theme var5, EtherealSweepRenderer.SweepPalette var6, Lyrics var7, float var8
   ) {
      float var9 = var1.sx * Proj.width;
      float var10 = var1.sy * Proj.height;
      float var11 = 15.0F * var4.lyricsScale;
      float var12 = pauseFade * Hud.focusA * var4.textOpacity;
      if (!(var12 < 0.01F)) {
         String var13 = fontOf(var1, var4);
         float var14 = var4.glow ? 0.65F : 0.0F;
         float var15 = var4.beatGlow ? Hud.beat : 0.0F;
         boolean var16 = false;
         float[] var17 = var1.line.index >= 0 && var7 != null ? EtherealSweepRenderer.progressPerLineWord(var7, var1.line, var2) : null;
         var0.method_51448().pushMatrix();
         var0.method_51448().translate(var9, var10);
         var0.method_51448().rotate(var1.tilt * (float) (Math.PI / 180.0));
         List var18 = var1.line.words;

         for (int var19 = 0; var19 < var1.n(); var19++) {
            Lyrics.Word var20 = (Lyrics.Word)var18.get(var1.w0 + var19);
            float[] var21 = wordAnim(var1, var19, var20, var2, var4, var8);
            if (var21 != null) {
               float var22 = var21[0];
               float var23 = var21[1];
               float var24 = var21[2];
               float var25 = var21[3];
               double var26 = Math.sin(Anim.seconds() * 1.6 + var19 * 0.9 + var1.seed) * 0.04;
               float var28 = var11 * var1.wsize[var19] * var25;
               float var29 = (var1.wx0[var19] + var23) * var11;
               float var30 = (float)((var1.wy0[var19] + var24 + var26) * var11) - var28 / 2.0F;
               if (var16) {
                  float var31 = Anim.progress(var2, var20.end + 120L, (float)(var20.end + 120L) + 380.0F / var8);
                  if (var31 >= 1.0F) {
                     continue;
                  }

                  var22 *= 1.0F - Anim.easeInCubic(var31);
                  var28 = var11 * 1.7F * var25;
                  var29 = var23 * var11;
                  var30 = (float)((var24 - var31 * 0.6F + var26) * var11) - var28 / 2.0F;
               }

               int var51 = var1.w0 + var19;
               float var32 = var1.line.index < 0
                  ? 1.0F
                  : (
                     var17 != null && var51 < var17.length
                        ? var17[var51]
                        : (
                           var2 >= var20.end
                              ? 1.0F
                              : (
                                 var2 > var20.start
                                    ? EtherealLyricSync.clamp01((float)(var2 - var20.start) / (float)Math.max(40L, var20.end - var20.start))
                                    : 0.0F
                              )
                        )
                  );
               boolean var33 = var32 > 0.0F && var32 < 1.0F || var2 >= var20.start && var2 < var20.end + 80L;
               float var34 = var14 + (var33 ? 0.35F : 0.0F) + var15 * 0.5F;
               String var35 = Lyrics.show(var20.text);
               float var36 = var22 * var12;
               var0.method_51448().pushMatrix();
               var0.method_51448().translate(var29, var30 + var28 / 2.0F);
               if (var1.wrot[var19] != 0.0F) {
                  var0.method_51448().rotate(var1.wrot[var19] * (float) (Math.PI / 180.0));
               }

               if (var32 <= 0.002F) {
                  float var37 = Gfx.textWidth(var35, var13, var28);
                  Gfx.text(var0, var35, var13, -var37 * 0.5F + 0.5F, -var28 / 2.0F + 0.5F, var28, Col.alpha(1879048192, var36 * 0.45F));
                  Gfx.text(var0, var35, var13, -var37 * 0.5F, -var28 / 2.0F, var28, Col.alpha(var6.unsungArgb(), var36));
               } else if (var32 >= 0.995F) {
                  Gfx.neon(
                     var0,
                     var35,
                     var13,
                     0.0F,
                     -var28 / 2.0F,
                     var28,
                     var6.activeArgb(),
                     var6.sweepLeadArgb(),
                     var6.glowRgb() | 0xFF000000,
                     var36,
                     var4.twoColor,
                     var34
                  );
               } else {
                  float var52 = Gfx.textWidth(var35, var13, var28);
                  float var38 = -var52 * 0.5F;
                  float var39 = -var28 / 2.0F;
                  int var40 = Col.lerp(var6.activeArgb(), var6.sweepLeadArgb(), 0.45F);
                  int var41 = var35.length();
                  int var42 = var35.codePointCount(0, var41);
                  if (var42 > 1 && !Fonts.isRtl(var35)) {
                     int var53 = 0;
                     int var44 = 0;

                     while (var44 < var41) {
                        int var45 = var35.codePointAt(var44);
                        int var46 = var44 + Character.charCount(var45);
                        String var47 = var35.substring(var44, var46);
                        float var48 = var44 == 0 ? 0.0F : Gfx.textWidth(var35.substring(0, var44), var13, var28);
                        float var49 = EtherealLyricSync.clamp01(var32 * var42 - var53);
                        int var50 = Col.lerp(var6.unsungArgb(), var40, var49);
                        if (var49 > 0.35F && !Gfx.isUltraPerf()) {
                           Gfx.text(var0, var47, var13, var38 + var48 + 0.5F, var39 + 0.5F, var28, Col.alpha(var6.glowRgb(), var36 * 0.28F * var49));
                        }

                        Gfx.text(var0, var47, var13, var38 + var48, var39, var28, Col.alpha(var50, var36));
                        var53++;
                        var44 = var46;
                     }
                  } else {
                     int var43 = Col.lerp(var6.unsungArgb(), var40, var32);
                     Gfx.text(var0, var35, var13, var38, var39, var28, Col.alpha(var43, var36));
                  }
               }

               var0.method_51448().popMatrix();
            }
         }

         var0.method_51448().popMatrix();
      }
   }

   private static final class Placed {
      final Lyrics.Line line;
      final int w0;
      final int w1;
      final long seed;
      float yaw;
      float pitch;
      double dist = 6.0;
      double ax;
      double ay;
      double az;
      float turn;
      float sx;
      float sy;
      float tilt;
      Quaternionf surf;
      class_243 surfN;
      float fit = 1.0F;
      float pairYaw;
      float pairPitch;
      int rowsN = 1;
      float coverFade = 1.0F;
      float angW = 6.0F;
      float angH = 2.0F;
      float sizeDist = 6.0F;
      final float[] wx0;
      final float[] wy0;
      final float[] wsize;
      final float[] wrot;
      long exitAt = -1L;
      float occl = 1.0F;
      float occlVis = 1.0F;
      float viewVis = 0.0F;
      boolean lookedAway;
      int occlTick;

      Placed(Lyrics.Line var1, int var2, int var3, long var4) {
         this.line = var1;
         this.w0 = var2;
         this.w1 = var3;
         this.seed = var4;
         int var6 = var3 - var2;
         this.wx0 = new float[var6];
         this.wy0 = new float[var6];
         this.wsize = new float[var6];
         this.wrot = new float[var6];
      }

      int n() {
         return this.w1 - this.w0;
      }

      long lastEnd() {
         return this.line.words.get(this.w1 - 1).end;
      }
   }
}
