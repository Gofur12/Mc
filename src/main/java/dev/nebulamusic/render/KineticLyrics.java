package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.lyrics.EtherealLyricSync;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_243;
import net.minecraft.class_2561;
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

public final class KineticLyrics {
   private static final int LIGHT = 15728880;
   private static final int MAX_VISIBLE_STACK = 2;
   private static final int MAX_ACTIVE_OBJECTS = 6;
   private static final int MAX_PARTICLES = 42;
   private static final int PERIWINKLE = -4929796;
   private static final int CREAM_GOLD = -137590;
   private static final int PURE_WHITE = -1;
   private static final int TERM_BG = -16446712;
   private static final int TERM_BORDER = -14483576;
   private static final int TERM_PROMPT = -13315175;
   private static final int TERM_GREEN = -14483576;
   private static final int TERM_DIM = -15293622;
   private static final int TERM_ACTIVE = -5770288;
   private static final int TERM_CYAN = -14494738;
   private static final String[] NOTE_ICONS = new String[]{"♪", "♫", "♬", "♫", "♪"};
   private static final class_5250[] NOTE_TEXTS = new class_5250[]{
      class_2561.method_43470("♪"), class_2561.method_43470("♫"), class_2561.method_43470("♬"), class_2561.method_43470("♫"), class_2561.method_43470("♪")
   };
   private static final class_5250 TERM_PROMPT_TEXT = class_2561.method_43470("> ");
   private static final class_5250 TERM_PROMPT_SHORT_TEXT = class_2561.method_43470(">");
   private static final class_5250 TERM_CURSOR_TEXT = class_2561.method_43470("_");
   private static final class_5250 TERM_LBRACKET_TEXT = class_2561.method_43470("> [");
   private static final class_5250 TERM_RBRACKET_TEXT = class_2561.method_43470("]");
   private static final class_5250 TERM_RBRACKET_CUR_TEXT = class_2561.method_43470("]_");
   private static final class_5250 SYM_SPARKLE_TEXT = class_2561.method_43470("✦");
   private static final class_5250 SYM_DUST_TEXT = class_2561.method_43470("·");
   private static final List<KineticLyrics.KineticLine> lines = new ArrayList<>(8);
   private static final KineticLyrics.SparkleParticle[] PARTICLES = new KineticLyrics.SparkleParticle[42];
   private static int particleCursor = 0;
   private static long lastSongSeq = -1L;
   private static long lastSpawnKey = Long.MIN_VALUE;
   private static long lastPosMs = -1L;
   private static long lastTickFrameId = -1L;
   private static long lastParticleEmitMs = 0L;
   private static int lineParityCounter = 0;
   private static float pauseFade = 0.0F;
   private static float noteFade = 0.0F;
   private static float waitDotsFade = 0.0F;
   private static float waitDotsProgress = 0.0F;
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
   private static final double[] DIR_BUF = new double[3];
   private static final float[] UNPROJ_BUF = new float[3];
   private static boolean noteWorldInit = false;
   private static double noteAx = 0.0;
   private static double noteAy = 0.0;
   private static double noteAz = 0.0;
   private static float noteFixedYaw = 0.0F;
   private static float noteFixedPitch = 0.0F;
   private static boolean noteHudInit = false;
   private static double noteHudAx = 0.0;
   private static double noteHudAy = 0.0;
   private static double noteHudAz = 0.0;
   private static float noteHudSpawnDist = 3.6F;

   private KineticLyrics() {
   }

   public static void onEvent(MediaManager.Event var0) {
      if (var0 != null && (var0.type() == MediaManager.EventType.SONG || var0.type() == MediaManager.EventType.STOP)) {
         clear();
      }
   }

   public static void clear() {
      lines.clear();
      lastSpawnKey = Long.MIN_VALUE;
      lastPosMs = -1L;
      noteFade = 0.0F;
      waitDotsFade = 0.0F;
      waitDotsProgress = 0.0F;
      worldAnchorInit = false;
      noteWorldInit = false;
      noteHudInit = false;

      for (int var0 = 0; var0 < 42; var0++) {
         PARTICLES[var0].active = false;
      }
   }

   public static void tick() {
      if (lastTickFrameId != Anim.frameId()) {
         lastTickFrameId = Anim.frameId();
         NebulaConfig var0 = ConfigManager.get();
         MediaManager var1 = MediaManager.get();
         if (var0 != null && var1 != null && var0.enabled && var0.lyricsShown() && var0.lyricsStyle == NebulaConfig.LyricsStyle.KINETIC) {
            if (var1.songSeq() != lastSongSeq) {
               lastSongSeq = var1.songSeq();
               clear();
            }

            String var2 = resolveFont(var0);
            boolean var3 = var0.allCaps;
            if (!Objects.equals(activeFontId, var2) || activeAllCaps != var3) {
               activeFontId = var2;
               activeAllCaps = var3;
               reapplyFontToActiveLines(var2);
            }

            boolean var4 = var1.isPlaying() && var1.hasPlaybackStarted();
            boolean var5 = var1.isPlaybackReady();
            long var6 = var1.position();
            Lyrics var8 = var1.lyrics();
            pauseFade = Anim.approach(pauseFade, var5 ? 1.0F : 0.0F, var5 ? 4.5F : 2.0F);
            if (var1.hasPlaybackStarted() && var6 >= 0L) {
               if (lastPosMs >= 0L && var6 < lastPosMs - 1500L) {
                  lines.clear();
                  lastSpawnKey = Long.MIN_VALUE;
               }

               lastPosMs = var6;
               float var9 = Math.max(0.35F, var0.animSpeed);
               float var10 = Anim.dt();
               boolean var11 = var8 != null && !var8.lines.isEmpty();
               EtherealLyricSync.SyncState var12 = var11 ? var8.syncStateAt(var6) : null;
               Lyrics.Line var13 = null;
               if (var12 != null && var12.activeLineIdx() >= 0 && var12.activeLineIdx() < var8.lines.size()) {
                  var13 = var8.lines.get(var12.activeLineIdx());
               } else if (var12 == null && var11) {
                  var13 = var8.lastStartedBefore(var6);
               }

               boolean var14 = var4 && var12 != null && var12.showWaitDots();
               waitDotsProgress = var14 ? var12.waitProgress(var6) : 0.0F;
               boolean var15 = var4 && (var14 || isQuiet(var8, var13, var6));
               if (var0.kineticDimension == NebulaConfig.KineticDimension.MODE_3D) {
                  updateWorldAnchor(var0, var10);
               }

               for (int var16 = 0; var16 < lines.size(); var16++) {
                  KineticLyrics.KineticLine var17 = lines.get(var16);
                  if (!var17.exiting && (!var4 || var15 || var6 > var17.lineEndMs + 420L)) {
                     var17.startExit();
                  }
               }

               if (var4 && !var15 && var13 != null && var6 <= var13.end + 350L && var6 - var13.start < 7500L) {
                  long var39 = var13.index;
                  if (var39 != lastSpawnKey) {
                     int var18 = 0;

                     for (int var19 = 0; var19 < lines.size(); var19++) {
                        if (!lines.get(var19).exiting) {
                           var18++;
                        }
                     }

                     while (var18 >= 2) {
                        boolean var44 = false;

                        for (int var20 = 0; var20 < lines.size(); var20++) {
                           KineticLyrics.KineticLine var21 = lines.get(var20);
                           if (!var21.exiting) {
                              var21.startExit();
                              var18--;
                              var44 = true;
                              break;
                           }
                        }

                        if (!var44) {
                           break;
                        }
                     }

                     while (lines.size() >= 6) {
                        lines.remove(0);
                     }

                     KineticLyrics.KineticLine var45 = createKineticLine(var13, lineParityCounter++, var6, var2);
                     if (var45 != null) {
                        if (!var0.modernFollowCamera) {
                           class_310 var47 = class_310.method_1551();
                           float var49 = var47 != null && var47.method_22683() != null ? var47.method_22683().method_4486() : 420.0F;
                           float var22 = var47 != null && var47.method_22683() != null ? var47.method_22683().method_4502() : 240.0F;
                           captureLineWorldAnchor(var45, var0);
                           captureLineHudAnchor(var45, var0, var49 * clamp(var0.screenLyricsX, 0.05F, 0.95F), var22 * clamp(var0.screenLyricsY, 0.05F, 0.95F));
                        }

                        lines.add(var45);
                     }

                     lastSpawnKey = var39;
                  }
               }

               int var40 = 0;

               for (int var41 = 0; var41 < lines.size(); var41++) {
                  if (!lines.get(var41).exiting) {
                     var40++;
                  }
               }

               int var42 = 0;
               class_310 var43 = class_310.method_1551();
               int var46 = var43 != null && var43.method_22683() != null ? var43.method_22683().method_4486() : 420;
               boolean var48 = var0.kineticDimension == NebulaConfig.KineticDimension.MODE_3D;
               float var50 = var48 ? 185.0F : var46 * 0.84F;
               float var51 = clamp(var0.lyricsScale, 0.55F, 2.25F) * 1.32F;
               float var23 = 11.5F * var51;
               NebulaConfig.KineticColorMode var24 = resolveColorMode(var0);
               int var25 = resolveNeonArgb(var0);
               Iterator var26 = lines.iterator();

               while (var26.hasNext()) {
                  KineticLyrics.KineticLine var27 = (KineticLyrics.KineticLine)var26.next();
                  if (!var27.exiting) {
                     float var28;
                     float var29;
                     float var30;
                     if (var40 <= 1) {
                        var28 = 0.0F;
                        var29 = 1.0F;
                        var30 = 1.0F;
                     } else if (var42 == 0) {
                        var28 = -var23;
                        var29 = 0.92F;
                        var30 = 0.86F;
                     } else {
                        var28 = var23;
                        var29 = 1.0F;
                        var30 = 1.0F;
                     }

                     var27.yOffset = Anim.approach(var27.yOffset, var28, 10.5F);
                     var27.slotScale = Anim.approach(var27.slotScale, var29, 10.5F);
                     var27.slotAlpha = Anim.approach(var27.slotAlpha, var30, 10.5F);
                     var27.enterAge += var10 * var9;
                     var42++;
                  } else {
                     var27.exitAge += var10 * var9;
                  }

                  float var53 = Math.min(1.0F, var50 / Math.max(1.0F, var27.totalWidth * var51 * var27.slotScale));
                  float var55 = var51 * var27.slotScale * var53;
                  float var57 = var27.yOffset;
                  boolean var31 = false;

                  for (int var32 = 0; var32 < var27.words.length; var32++) {
                     KineticLyrics.KineticWord var33 = var27.words[var32];
                     if (!var27.exiting && !var33.revealed && var6 >= var33.revealMs) {
                        var33.revealed = true;
                        var33.revealAge = 0.0F;
                        float var34 = (var33.baseX + var33.width * 0.5F) * var55;
                        spawnSparkleBurst(var34, var57, var27.parity, 1, var24, var25);
                     } else if (var33.revealed) {
                        var33.revealAge += var10 * var9;
                     }

                     if (var27.exiting) {
                        float var64 = var32 * 0.036F;
                        float var35 = Anim.clamp01((var27.exitAge - var64) / 0.58F);
                        if (!var33.scatterSpawned && var27.exitAge >= var64) {
                           var33.scatterSpawned = true;
                           if ((var32 & 1) == 0) {
                              float var36 = (var33.baseX + var33.width * 0.5F) * var55;
                              spawnDustParticle(var36, var57, var27.parity, var24, var25);
                           }
                        }

                        if (var35 < 1.0F) {
                           var31 = true;
                        }
                     } else {
                        var31 = true;
                     }
                  }

                  if (var27.exiting && !var31) {
                     var26.remove();
                  }
               }

               boolean var52 = var14 && var40 == 0;
               waitDotsFade = Anim.approach(waitDotsFade, var52 ? 1.0F : 0.0F, var52 ? 5.0F : 7.0F);
               boolean var54 = var4 && var15 && var40 == 0 && !var14 && (var0.musicNotes || !var11);
               noteFade = Anim.approach(noteFade, var54 ? 1.0F : 0.0F, var54 ? 3.5F : 5.5F);
               if (noteFade <= 0.02F && waitDotsFade <= 0.02F) {
                  noteWorldInit = false;
                  noteHudInit = false;
               }

               long var56 = System.currentTimeMillis();
               if (var56 - lastParticleEmitMs >= 145L && (pauseFade > 0.1F || noteFade > 0.1F)) {
                  if (!lines.isEmpty()) {
                     KineticLyrics.KineticLine var58 = lines.get(lines.size() - 1);
                     if (!var58.exiting && var58.words.length > 0) {
                        lastParticleEmitMs = var56;
                        ThreadLocalRandom var60 = ThreadLocalRandom.current();
                        int var62 = Math.min(var58.words.length - 1, (int)(var60.nextDouble() * var58.words.length));
                        KineticLyrics.KineticWord var65 = var58.words[var62];
                        if (var65.revealed) {
                           float var66 = Math.min(1.0F, var50 / Math.max(1.0F, var58.totalWidth * var51 * var58.slotScale));
                           float var67 = var51 * var58.slotScale * var66;
                           float var37 = (var65.baseX + var60.nextFloat() * var65.width) * var67;
                           float var38 = var58.yOffset + (var60.nextFloat() - 0.5F) * 10.0F;
                           spawnAmbientSparkle(var37, var38, var58.parity, var24, var25);
                        }
                     }
                  } else if (noteFade > 0.35F) {
                     lastParticleEmitMs = var56;
                     ThreadLocalRandom var59 = ThreadLocalRandom.current();
                     float var61 = (var59.nextFloat() - 0.5F) * (76.0F * var51);
                     float var63 = (var59.nextFloat() - 0.5F) * 12.0F;
                     spawnAmbientSparkle(var61, var63, 0, var24, var25);
                  }
               }

               updateParticles(var10);
            } else {
               lines.clear();
               noteFade = Anim.approach(noteFade, 0.0F, 4.0F);
               waitDotsFade = Anim.approach(waitDotsFade, 0.0F, 5.0F);
               updateParticles(Anim.dt());
            }
         } else {
            lines.clear();
            noteFade = 0.0F;
            waitDotsFade = 0.0F;
            waitDotsProgress = 0.0F;
            worldAnchorInit = false;
            noteWorldInit = false;
            noteHudInit = false;
         }
      }
   }

   private static void reapplyFontToActiveLines(String var0) {
      class_310 var1 = class_310.method_1551();
      if (var1 != null && var1.field_1772 != null && !lines.isEmpty()) {
         class_327 var2 = var1.field_1772;

         for (int var3 = 0; var3 < lines.size(); var3++) {
            measureLineWithFont(lines.get(var3), var0, var2);
         }
      }
   }

   private static void updateWorldAnchor(NebulaConfig var0, float var1) {
      double var2 = clamp(3.6F * var0.lyricsDistance, 2.5F, 6.0F);
      Proj.dir(Proj.yaw, Proj.pitch * 0.55F, DIR_BUF);
      double[] var4 = DIR_BUF;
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
                  && var2.lyricsStyle == NebulaConfig.LyricsStyle.KINETIC
                  && var2.kineticDimension != NebulaConfig.KineticDimension.MODE_3D
                  && !Hud.hideForScreenshot) {
                  if (lastTickFrameId != Anim.frameId()) {
                     tick();
                  }

                  float var3 = pauseFade * Hud.focusA * clamp(var2.textOpacity, 0.1F, 1.0F);
                  if (!(var3 < 0.02F) || !(noteFade < 0.02F) || !(waitDotsFade < 0.02F)) {
                     int var4 = var0.method_51421();
                     int var5 = var0.method_51443();
                     if (var4 > 0 && var5 > 0) {
                        class_327 var6 = var1.field_1772;
                        float var7 = var4 * clamp(var2.screenLyricsX, 0.05F, 0.95F);
                        float var8 = var5 * clamp(var2.screenLyricsY, 0.05F, 0.95F);
                        float var9 = clamp(var2.lyricsScale, 0.55F, 2.25F) * 1.32F;
                        double var10 = Anim.seconds();
                        long var12 = MediaManager.get().position();
                        Lyrics var14 = MediaManager.get().lyrics();
                        NebulaConfig.KineticColorMode var15 = resolveColorMode(var2);
                        EtherealSweepRenderer.SweepPalette var16 = EtherealSweepRenderer.resolvePalette(true);
                        int var17 = resolveNeonArgb(var2);
                        boolean var18 = var2.glow && !var2.ultraPerf;
                        float var19 = resolveGlowStrength(var2);
                        int var20 = resolveCustomGlowRgb(var2);
                        Matrix3x2fStack var21 = var0.method_51448();
                        float var22 = clamp(var2.textOpacity, 0.1F, 1.0F);
                        if (var2.modernFollowCamera) {
                           noteHudInit = false;
                           renderParticles2D(var0, var21, var7, var8, 1.0F, var22);
                           if (waitDotsFade > 0.02F) {
                              EtherealSweepRenderer.drawWaitDots2D(
                                 var0, var7, var8, 2.8F * var9, 10.5F * var9, waitDotsProgress, waitDotsFade * var22, var16, var18
                              );
                           } else if (noteFade > 0.02F) {
                              renderInstrumentalNotes2D(var0, var6, var21, var7, var8, var9, var10, noteFade * var22, var15, var17, var18, var19, var20);
                           }
                        } else {
                           boolean var23 = false;
                           if (!lines.isEmpty()) {
                              KineticLyrics.KineticLine var24 = lines.get(lines.size() - 1);
                              if (!var24.hasHudAnchor) {
                                 captureLineHudAnchor(var24, var2, var7, var8);
                              }

                              if (var24.hasHudAnchor
                                 && Proj.project(var24.hudAx, var24.hudAy, var24.hudAz, PROJ_BUF)
                                 && Proj.onScreen(PROJ_BUF, Math.max(var4, var5) * 0.75)) {
                                 float var25 = clamp(var24.hudSpawnDist / Math.max(0.6F, (float)PROJ_BUF[2]), 0.45F, 1.85F);
                                 renderParticles2D(var0, var21, (float)PROJ_BUF[0], (float)PROJ_BUF[1], var25, var22);
                                 var23 = true;
                              }
                           }

                           if (noteFade > 0.02F || waitDotsFade > 0.02F) {
                              if (!noteHudInit) {
                                 captureNoteHudAnchor(var2, var7, var8);
                              }

                              if (noteHudInit
                                 && Proj.project(noteHudAx, noteHudAy, noteHudAz, PROJ_BUF)
                                 && Proj.onScreen(PROJ_BUF, Math.max(var4, var5) * 0.75)) {
                                 float var82 = clamp(noteHudSpawnDist / Math.max(0.6F, (float)PROJ_BUF[2]), 0.45F, 1.85F);
                                 if (!var23) {
                                    renderParticles2D(var0, var21, (float)PROJ_BUF[0], (float)PROJ_BUF[1], var82, var22);
                                 }

                                 if (waitDotsFade > 0.02F) {
                                    EtherealSweepRenderer.drawWaitDots2D(
                                       var0,
                                       (float)PROJ_BUF[0],
                                       (float)PROJ_BUF[1],
                                       2.8F * var9 * var82,
                                       10.5F * var9 * var82,
                                       waitDotsProgress,
                                       waitDotsFade * var22,
                                       var16,
                                       var18
                                    );
                                 } else {
                                    renderInstrumentalNotes2D(
                                       var0,
                                       var6,
                                       var21,
                                       (float)PROJ_BUF[0],
                                       (float)PROJ_BUF[1],
                                       var9 * var82,
                                       var10,
                                       noteFade * var22,
                                       var15,
                                       var17,
                                       var18,
                                       var19,
                                       var20
                                    );
                                 }
                              }
                           }
                        }

                        if (!lines.isEmpty() && !(var3 < 0.02F)) {
                           boolean var81 = var10 * 2.2 % 1.0 < 0.55;
                           int var83 = 0;

                           for (int var84 = 0; var84 < lines.size(); var84++) {
                              if (!lines.get(var84).exiting) {
                                 var83++;
                              }
                           }

                           for (int var85 = 0; var85 < lines.size(); var85++) {
                              KineticLyrics.KineticLine var26 = lines.get(var85);
                              float var27 = var3 * var26.slotAlpha;
                              if (!(var27 < 0.02F)) {
                                 float var28 = Math.min(1.0F, var4 * 0.84F / Math.max(1.0F, var26.totalWidth * var9 * var26.slotScale));
                                 float var29 = var9 * var26.slotScale * var28;
                                 float var30 = var7;
                                 float var31 = var8;
                                 float var32 = 1.0F;
                                 if (var2.modernFollowCamera) {
                                    var26.hasHudAnchor = false;
                                 } else {
                                    if (!var26.hasHudAnchor) {
                                       captureLineHudAnchor(var26, var2, var7, var8);
                                    }

                                    if (var26.hasHudAnchor) {
                                       if (!Proj.project(var26.hudAx, var26.hudAy, var26.hudAz, PROJ_BUF)
                                          || !Proj.onScreen(PROJ_BUF, Math.max(var4, var5) * 0.75)) {
                                          continue;
                                       }

                                       var30 = (float)PROJ_BUF[0];
                                       var31 = (float)PROJ_BUF[1];
                                       var32 = clamp(var26.hudSpawnDist / Math.max(0.6F, (float)PROJ_BUF[2]), 0.45F, 1.85F);
                                    }
                                 }

                                 var31 += var26.yOffset * var32;
                                 if (var2.randomPosition) {
                                    float var33 = Math.max(0.0F, var4 * 0.44F - var26.totalWidth * 0.5F * var29);
                                    float var34 = var26.randSide * (0.07F + 0.09F * var26.randHashX) * var4;
                                    var30 += clamp(var34, -var33, var33) * var32;
                                    var31 += (var26.randHashY - 0.5F) * 0.055F * var5 * var32;
                                 }

                                 float var87 = var29 * var32;
                                 int var88 = var26.words.length;
                                 if (var15 == NebulaConfig.KineticColorMode.TERMINAL) {
                                    float var35 = var27 * (var26.exiting ? Anim.clamp01(1.0F - var26.exitAge / 0.45F) : 1.0F);
                                    int var36 = (int)(var35 * 188.0F);
                                    int var37 = (int)(var35 * 115.0F);
                                    if (var36 >= 6) {
                                       float var38 = 12.0F * var87;
                                       float var39 = 5.5F * var87;
                                       float var40 = var26.totalWidth * 0.5F * var87 + var38;
                                       int var41 = Math.round(var30 - var40 - 6.0F * var87);
                                       int var42 = Math.round(var30 + var40 + 4.0F * var87);
                                       int var43 = Math.round(var31 - 5.0F * var87 - var39 * 0.5F);
                                       int var44 = Math.round(var31 + 5.0F * var87 + var39 * 0.5F);
                                       int var45 = var36 << 24 | 330504;
                                       int var46 = var37 << 24 | 2293640;
                                       int var47 = Math.min(255, (int)(var35 * 220.0F)) << 24 | 2293640;
                                       var0.method_25294(var41, var43, var42, var44, var45);
                                       var0.method_25294(var41, var43, var42, var43 + 1, var46);
                                       var0.method_25294(var41, var44 - 1, var42, var44, var46);
                                       var0.method_25294(var41, var43, var41 + 2, var44, var47);
                                       var0.method_25294(var42 - 1, var43, var42, var44, var46);
                                       int var48 = Math.min(255, (int)(var35 * 240.0F));
                                       float var49 = var30 + (-var26.totalWidth * 0.5F - 8.5F) * var87;
                                       var21.pushMatrix();
                                       var21.translate(var49, var31);
                                       var21.scale(var87, var87);
                                       var0.method_51439(var6, TERM_PROMPT_SHORT_TEXT, -2, -4, var48 << 24 | 3462041, true);
                                       var21.popMatrix();
                                    }
                                 }

                                 int var89 = -1;
                                 float var90 = var30;
                                 float var91 = var31;
                                 float var92 = var87;
                                 float var93 = 0.0F;
                                 float var94 = 9.0F / var26.fontH;
                                 int var95 = Math.max(1, Math.round(var26.fontH / 9.0F));
                                 Lyrics.Line var96 = var14 != null && var26.lineIndex >= 0 && var26.lineIndex < var14.lines.size()
                                    ? var14.lines.get(var26.lineIndex)
                                    : null;
                                 float[] var97 = var96 != null ? EtherealSweepRenderer.progressPerLineWord(var14, var96, var12) : null;
                                 boolean var98 = var96 != null && Fonts.isRtl(var96.text);

                                 for (int var99 = 0; var99 < var88; var99++) {
                                    KineticLyrics.KineticWord var101 = var26.words[var99];
                                    float var103 = var99 * 0.02F;
                                    float var105 = Anim.clamp01((var26.enterAge - var103) / 0.26F);
                                    float var106 = Anim.easeOutCubic(var105);
                                    float var50 = (1.0F - var106) * 7.5F;
                                    float var51 = var101.revealed
                                       ? -((float)Math.sin(var101.revealAge * 13.5)) * (float)Math.exp(-5.4 * var101.revealAge) * 5.0F
                                       : 0.0F;
                                    float var52 = var15 == NebulaConfig.KineticColorMode.TERMINAL
                                       ? (float)Math.sin(var10 * 2.4 - var99 * 0.55) * 0.45F
                                       : (float)Math.sin(var10 * 3.0 - var99 * 0.62 + var26.parity * 1.4) * 1.35F;
                                    float var53 = var50 + var51 + var52;
                                    float var54 = 0.0F;
                                    float var55 = var27 * var106;
                                    float var56 = var29;
                                    float var57 = var26.exiting
                                       ? 1.0F
                                       : (
                                          var97 != null && var99 < var97.length
                                             ? var97[var99]
                                             : (
                                                var12 >= var101.endMs
                                                   ? 1.0F
                                                   : (
                                                      var12 > var101.revealMs
                                                         ? EtherealLyricSync.clamp01(
                                                            (float)(var12 - var101.revealMs) / (float)Math.max(40L, var101.endMs - var101.revealMs)
                                                         )
                                                         : 0.0F
                                                   )
                                             )
                                       );
                                    boolean var58 = !var26.exiting && (var57 > 0.0F && var57 < 1.0F || var12 >= var101.revealMs && var12 <= var101.endMs + 90L);
                                    if (var101.revealed) {
                                       var89 = var99;
                                    }

                                    if (var58) {
                                       float var59 = Anim.clamp01(var101.revealAge / 0.22F);
                                       var56 *= 1.0F + 0.075F * (float)Math.sin(var59 * Math.PI * 0.5);
                                    }

                                    if (var26.exiting) {
                                       float var107 = Anim.clamp01((var26.exitAge - var99 * 0.036F) / 0.58F);
                                       if (var107 >= 1.0F) {
                                          continue;
                                       }

                                       float var60 = 1.0F - (1.0F - var107) * (1.0F - var107);
                                       var54 += var101.exitVx * var107 * 0.65F;
                                       var53 += var101.exitVy * var107 * 0.65F - 10.0F * var60;
                                       var55 *= 1.0F - var107 * var107;
                                       var56 *= 1.0F - 0.1F * var107;
                                    }

                                    int var108 = (int)(var55 * 255.0F);
                                    if (var108 >= 6) {
                                       if (var108 > 255) {
                                          var108 = 255;
                                       }

                                       float var109 = var30 + (var101.baseX + var101.width * 0.5F) * var87 + var54 * var32;
                                       float var61 = var31 + var53 * var32;
                                       if (var101.revealed) {
                                          var90 = var109;
                                          var91 = var61;
                                          var92 = var56 * var32;
                                          var93 = var101.width;
                                       }

                                       int var62 = Math.round(-var26.fontH * 0.5F + var26.fontH * var101.yShift);
                                       var21.pushMatrix();
                                       var21.translate(var109, var61);
                                       var21.scale(var56 * var32 * var94, var56 * var32 * var94);
                                       float var63 = -var101.rawEmW * 0.5F;
                                       int var64 = var101.charTexts.length;
                                       if (!var98 && var64 > 0) {
                                          int var110 = var16.unsungArgb();
                                          int var111 = var16.activeArgb();
                                          int var67 = 0;
                                          if (var15 == NebulaConfig.KineticColorMode.PASTEL) {
                                             int var68 = resolvePastelWordColor(var26.parity, var99, var88, var10, var58);
                                             var67 = Col.lerp(var68, var111, 0.26F) & 16777215;
                                          } else if (var15 == NebulaConfig.KineticColorMode.TERMINAL) {
                                             boolean var112 = var83 >= 2 && var85 == 0 && !var26.exiting;
                                             var67 = (var112 ? -15293622 : Col.lerp(var111, -14494738, 0.3F)) & 16777215;
                                          }

                                          int var113 = var20 != 0 ? var20 : var16.glowRgb();

                                          for (int var69 = 0; var69 < var64; var69++) {
                                             int var70 = var101.charGlobalStart + var69;
                                             int var71 = Math.round(var63 + var101.charRelEmX[var69]);
                                             class_5250 var72 = var101.charTexts[var69];
                                             float var73 = var57 <= 0.002F ? 0.0F : (var57 >= 0.995F ? 1.0F : EtherealLyricSync.clamp01(var57 * var64 - var69));
                                             float var75 = 1.0F;
                                             int var74;
                                             if (var15 == NebulaConfig.KineticColorMode.PASTEL || var15 == NebulaConfig.KineticColorMode.TERMINAL) {
                                                var74 = var67;
                                             } else if (var15 == NebulaConfig.KineticColorMode.RAINBOW) {
                                                var74 = resolveRainbowCharColor(var10, var70, var58) & 16777215;
                                             } else if (var15 == NebulaConfig.KineticColorMode.NEON_BLINK) {
                                                float var76 = neonBlinkMultiplier(var10, var70);
                                                var74 = Col.lerp(var17, -1, 0.42F * var76) & 16777215;
                                                var75 = 0.28F + 0.72F * var76;
                                             } else {
                                                float var114 = 0.56F + 0.44F * (float)Math.sin(var10 * 3.0 - var70 * 0.14);
                                                var74 = Col.lerp(var17, -1, 0.38F * var114) & 16777215;
                                                var75 = 0.58F + 0.42F * var114;
                                             }

                                             if (var73 <= 0.002F) {
                                                int var115 = Col.alpha(var110, var55);
                                                if (var115 >>> 24 >= 6) {
                                                   var0.method_51439(var6, var72, var71, var62, var115, true);
                                                }
                                             } else {
                                                int var116 = Col.lerp(var110, 0xFF000000 | var74, var73) & 16777215;
                                                int var77 = Math.max(
                                                   6, Math.min(255, Math.round(var108 * (0.48F + 0.52F * var73) * (1.0F - var73 + var73 * var75)))
                                                );
                                                if (var18 && var19 > 0.02F && var73 > 0.25F) {
                                                   int var78 = var113 != 0 ? var113 : var116;
                                                   int var79 = Math.min(220, (int)(var108 * var73 * (0.2F + 0.28F * var19)));
                                                   if (var79 >= 8) {
                                                      int var80 = var79 << 24 | var78;
                                                      var0.method_51439(var6, var72, var71 - var95, var62 - var95, var80, false);
                                                      var0.method_51439(var6, var72, var71 + var95, var62 + var95, var80, false);
                                                   }
                                                }

                                                var0.method_51439(var6, var72, var71, var62, var77 << 24 | var116, true);
                                             }
                                          }
                                       } else {
                                          int var65 = (
                                                var15 == NebulaConfig.KineticColorMode.TERMINAL
                                                   ? var16.activeArgb()
                                                   : (
                                                      var15 == NebulaConfig.KineticColorMode.PASTEL
                                                         ? Col.lerp(resolvePastelWordColor(var26.parity, var99, var88, var10, var58), var16.activeArgb(), 0.25F)
                                                         : var16.activeArgb()
                                                   )
                                             )
                                             & 16777215;
                                          int var66 = Col.alpha(Col.lerp(var16.unsungArgb(), 0xFF000000 | var65, var57), var55);
                                          var0.method_51439(var6, var101.wordText, Math.round(var63), var62, var66, true);
                                       }

                                       var21.popMatrix();
                                    }
                                 }

                                 if (var15 == NebulaConfig.KineticColorMode.TERMINAL && var81 && !var26.exiting && var85 == lines.size() - 1 && var89 >= 0) {
                                    int var100 = Math.min(255, Math.max(8, (int)(var27 * 240.0F)));
                                    int var102 = var100 << 24 | 2282478;
                                    float var104 = var90 + (var93 * 0.5F + 2.5F) * var92;
                                    var21.pushMatrix();
                                    var21.translate(var104, var91);
                                    var21.scale(var92, var92);
                                    var0.method_51439(var6, TERM_CURSOR_TEXT, 0, -4, var102, true);
                                    var21.popMatrix();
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

   public static void renderWorld(class_4587 var0, class_4597 var1) {
      NebulaConfig var2 = ConfigManager.get();
      if (var2 != null
         && var2.enabled
         && var2.lyricsShown()
         && var2.lyricsStyle == NebulaConfig.LyricsStyle.KINETIC
         && var2.kineticDimension == NebulaConfig.KineticDimension.MODE_3D
         && !Hud.hideForScreenshot) {
         class_310 var3 = class_310.method_1551();
         if (var3 != null && var3.field_1687 != null && var3.field_1724 != null && var3.field_1772 != null) {
            if (lastTickFrameId != Anim.frameId()) {
               tick();
            }

            if (!worldAnchorInit) {
               updateWorldAnchor(var2, 0.016F);
            }

            float var4 = pauseFade * Hud.focusA * clamp(var2.textOpacity, 0.1F, 1.0F);
            if (!(var4 < 0.02F) || !(noteFade < 0.02F) || !(waitDotsFade < 0.02F)) {
               if (var1 == null) {
                  var1 = var3.method_22940().method_23000();
               }

               class_4184 var5 = var3.field_1773.method_19418();
               class_243 var6 = var5.method_71156();
               class_327 var7 = var3.field_1772;
               Matrix4f var8 = var0.method_23760().method_23761();
               float var9 = clamp(var2.lyricsScale, 0.55F, 2.25F) * 1.32F;
               float var10 = 0.021F;
               double var11 = Anim.seconds();
               long var13 = MediaManager.get().position();
               Lyrics var15 = MediaManager.get().lyrics();
               NebulaConfig.KineticColorMode var16 = resolveColorMode(var2);
               EtherealSweepRenderer.SweepPalette var17 = EtherealSweepRenderer.resolveWorldPalette(Themes.current());
               int var18 = resolveNeonArgb(var2);
               boolean var19 = var2.glow && !var2.ultraPerf;
               float var20 = resolveGlowStrength(var2);
               int var21 = resolveCustomGlowRgb(var2);
               if (var2.modernFollowCamera) {
                  noteWorldInit = false;
                  applyLiveWorldMatrix3D(var8, var6);
               } else if (!lines.isEmpty()) {
                  applyLineMatrix3D(var8, var6, lines.get(lines.size() - 1), var2);
               } else {
                  applyNoteMatrix3D(var8, var6, var2);
               }

               renderParticles3D((class_4597)var1, var7, var10, clamp(var2.textOpacity, 0.1F, 1.0F));
               if (waitDotsFade > 0.02F || noteFade > 0.02F) {
                  if (var2.modernFollowCamera) {
                     applyLiveWorldMatrix3D(var8, var6);
                  } else {
                     applyNoteMatrix3D(var8, var6, var2);
                  }

                  if (waitDotsFade > 0.02F) {
                     EtherealSweepRenderer.drawWaitDots3D(
                        (class_4597)var1,
                        var7,
                        LINE_MAT,
                        var9 * var10 * 0.92F,
                        waitDotsProgress,
                        waitDotsFade * clamp(var2.textOpacity, 0.1F, 1.0F),
                        var17,
                        var19
                     );
                  } else {
                     renderInstrumentalNotes3D(
                        (class_4597)var1, var7, var9, var10, var11, noteFade * clamp(var2.textOpacity, 0.1F, 1.0F), var16, var18, var19, var20, var21
                     );
                  }
               }

               if (!lines.isEmpty() && var4 >= 0.02F) {
                  boolean var22 = var11 * 2.2 % 1.0 < 0.55;
                  int var23 = 0;

                  for (int var24 = 0; var24 < lines.size(); var24++) {
                     if (!lines.get(var24).exiting) {
                        var23++;
                     }
                  }

                  for (int var81 = 0; var81 < lines.size(); var81++) {
                     KineticLyrics.KineticLine var25 = lines.get(var81);
                     float var26 = var4 * var25.slotAlpha;
                     if (!(var26 < 0.02F)) {
                        applyLineMatrix3D(var8, var6, var25, var2);
                        float var27 = Math.min(1.0F, 185.0F / Math.max(1.0F, var25.totalWidth * var9 * var25.slotScale));
                        float var28 = var9 * var25.slotScale * var27;
                        float var29 = var2.randomPosition ? var25.randSide * (0.38F + 0.48F * var25.randHashX) : 0.0F;
                        float var30 = var2.randomPosition ? (var25.randHashY - 0.5F) * 0.24F : 0.0F;
                        float var31 = -var25.yOffset * var10 + var30;
                        int var32 = var25.words.length;
                        int var33 = 0;
                        if (var16 == NebulaConfig.KineticColorMode.TERMINAL) {
                           float var34 = var26 * (var25.exiting ? Anim.clamp01(1.0F - var25.exitAge / 0.45F) : 1.0F);
                           int var35 = Math.max(0, Math.min(210, (int)(var34 * 165.0F)));
                           if (var35 >= 8) {
                              var33 = var35 << 24 | 330504;
                              int var36 = Math.min(255, (int)(var34 * 240.0F));
                              if (var36 >= 16) {
                                 float var37 = var29 + (-var25.totalWidth * 0.5F - 10.5F) * var28 * var10;
                                 float var38 = var28 * var10;
                                 WORD_MAT.set(LINE_MAT);
                                 WORD_MAT.translate(var37, var31, 0.0F);
                                 WORD_MAT.scale(var38, -var38, var38);
                                 DRAW_MAT.set(WORD_MAT);
                                 var7.method_27522(
                                    TERM_PROMPT_TEXT,
                                    -4.0F,
                                    -4.0F,
                                    var36 << 24 | 3462041,
                                    true,
                                    DRAW_MAT,
                                    (class_4597)var1,
                                    class_6415.field_33993,
                                    var33,
                                    15728880
                                 );
                              }
                           }
                        }

                        int var82 = -1;
                        float var83 = var29;
                        float var84 = var31;
                        float var85 = var28;
                        float var86 = 0.0F;
                        float var39 = 9.0F / var25.fontH;
                        float var40 = var25.fontH / 9.0F * 0.6F;
                        Lyrics.Line var41 = var15 != null && var25.lineIndex >= 0 && var25.lineIndex < var15.lines.size()
                           ? var15.lines.get(var25.lineIndex)
                           : null;
                        float[] var42 = var41 != null ? EtherealSweepRenderer.progressPerLineWord(var15, var41, var13) : null;
                        boolean var43 = var41 != null && Fonts.isRtl(var41.text);

                        for (int var44 = 0; var44 < var32; var44++) {
                           KineticLyrics.KineticWord var45 = var25.words[var44];
                           float var46 = var44 * 0.02F;
                           float var47 = Anim.clamp01((var25.enterAge - var46) / 0.26F);
                           float var48 = Anim.easeOutCubic(var47);
                           float var49 = (1.0F - var48) * 7.5F;
                           float var50 = var45.revealed ? -((float)Math.sin(var45.revealAge * 13.5)) * (float)Math.exp(-5.4 * var45.revealAge) * 5.0F : 0.0F;
                           float var51 = var16 == NebulaConfig.KineticColorMode.TERMINAL
                              ? (float)Math.sin(var11 * 2.4 - var44 * 0.55) * 0.45F
                              : (float)Math.sin(var11 * 3.0 - var44 * 0.62 + var25.parity * 1.4) * 1.35F;
                           float var52 = var49 + var50 + var51;
                           float var53 = 0.0F;
                           float var54 = var26 * var48;
                           float var55 = var28;
                           float var56 = var25.exiting
                              ? 1.0F
                              : (
                                 var42 != null && var44 < var42.length
                                    ? var42[var44]
                                    : (
                                       var13 >= var45.endMs
                                          ? 1.0F
                                          : (
                                             var13 > var45.revealMs
                                                ? EtherealLyricSync.clamp01(
                                                   (float)(var13 - var45.revealMs) / (float)Math.max(40L, var45.endMs - var45.revealMs)
                                                )
                                                : 0.0F
                                          )
                                    )
                              );
                           boolean var57 = !var25.exiting && (var56 > 0.0F && var56 < 1.0F || var13 >= var45.revealMs && var13 <= var45.endMs + 90L);
                           if (var45.revealed) {
                              var82 = var44;
                           }

                           if (var57) {
                              float var58 = Anim.clamp01(var45.revealAge / 0.22F);
                              var55 *= 1.0F + 0.075F * (float)Math.sin(var58 * Math.PI * 0.5);
                           }

                           if (var25.exiting) {
                              float var91 = Anim.clamp01((var25.exitAge - var44 * 0.036F) / 0.58F);
                              if (var91 >= 1.0F) {
                                 continue;
                              }

                              float var59 = 1.0F - (1.0F - var91) * (1.0F - var91);
                              var53 += var45.exitVx * var91 * 0.65F;
                              var52 += var45.exitVy * var91 * 0.65F - 10.0F * var59;
                              var54 *= 1.0F - var91 * var91;
                              var55 *= 1.0F - 0.1F * var91;
                           }

                           int var92 = (int)(var54 * 255.0F);
                           if (var92 >= 18) {
                              if (var92 > 255) {
                                 var92 = 255;
                              }

                              float var93 = var29 + ((var45.baseX + var45.width * 0.5F) * var28 + var53) * var10;
                              float var60 = -(var25.yOffset + var52) * var10 + var30;
                              float var61 = var55 * var10 * var39;
                              if (var45.revealed) {
                                 var83 = var93;
                                 var84 = var60;
                                 var85 = var55;
                                 var86 = var45.width;
                              }

                              WORD_MAT.set(LINE_MAT);
                              WORD_MAT.translate(var93, var60, 0.0F);
                              WORD_MAT.scale(var61, -var61, var61);
                              float var62 = -var45.rawEmW * 0.5F;
                              float var63 = -var25.fontH * 0.5F + var25.fontH * var45.yShift;
                              int var64 = var45.charTexts.length;
                              if (!var43 && var64 > 0) {
                                 int var94 = var17.unsungArgb();
                                 int var95 = var17.activeArgb();
                                 int var67 = 0;
                                 if (var16 == NebulaConfig.KineticColorMode.PASTEL) {
                                    int var96 = resolvePastelWordColor(var25.parity, var44, var32, var11, var57);
                                    var67 = Col.lerp(var96, var95, 0.26F) & 16777215;
                                 } else if (var16 == NebulaConfig.KineticColorMode.TERMINAL) {
                                    boolean var68 = var23 >= 2 && var81 == 0 && !var25.exiting;
                                    var67 = (var68 ? -15293622 : Col.lerp(var95, -14494738, 0.3F)) & 16777215;
                                 }

                                 int var97 = var21 != 0 ? var21 : var17.glowRgb();

                                 for (int var69 = 0; var69 < var64; var69++) {
                                    int var70 = var45.charGlobalStart + var69;
                                    float var71 = var62 + var45.charRelEmX[var69];
                                    class_5250 var72 = var45.charTexts[var69];
                                    float var73 = var56 <= 0.002F ? 0.0F : (var56 >= 0.995F ? 1.0F : EtherealLyricSync.clamp01(var56 * var64 - var69));
                                    float var75 = 1.0F;
                                    int var74;
                                    if (var16 == NebulaConfig.KineticColorMode.PASTEL || var16 == NebulaConfig.KineticColorMode.TERMINAL) {
                                       var74 = var67;
                                    } else if (var16 == NebulaConfig.KineticColorMode.RAINBOW) {
                                       var74 = resolveRainbowCharColor(var11, var70, var57) & 16777215;
                                    } else if (var16 == NebulaConfig.KineticColorMode.NEON_BLINK) {
                                       float var76 = neonBlinkMultiplier(var11, var70);
                                       var74 = Col.lerp(var18, -1, 0.42F * var76) & 16777215;
                                       var75 = 0.28F + 0.72F * var76;
                                    } else {
                                       float var98 = 0.56F + 0.44F * (float)Math.sin(var11 * 3.0 - var70 * 0.14);
                                       var74 = Col.lerp(var18, -1, 0.38F * var98) & 16777215;
                                       var75 = 0.58F + 0.42F * var98;
                                    }

                                    if (var73 <= 0.002F) {
                                       int var99 = Col.alpha(var94, var54);
                                       if (var99 >>> 24 >= 20) {
                                          DRAW_MAT.set(WORD_MAT);
                                          var7.method_27522(
                                             var72, var71, var63, var99, true, DRAW_MAT, (class_4597)var1, class_6415.field_33993, var33, 15728880
                                          );
                                       }
                                    } else {
                                       int var100 = Col.lerp(var94, 0xFF000000 | var74, var73) & 16777215;
                                       int var77 = Math.max(20, Math.min(255, Math.round(var92 * (0.48F + 0.52F * var73) * (1.0F - var73 + var73 * var75))));
                                       if (var19 && var20 > 0.02F && var73 > 0.25F) {
                                          int var78 = var97 != 0 ? var97 : var100;
                                          int var79 = Math.min(220, (int)(var92 * var73 * (0.24F + 0.3F * var20)));
                                          if (var79 >= 20) {
                                             int var80 = var79 << 24 | var78;
                                             DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
                                             var7.method_27522(
                                                var72,
                                                var71 - var40,
                                                var63 - var40,
                                                var80,
                                                false,
                                                DRAW_MAT,
                                                (class_4597)var1,
                                                class_6415.field_33993,
                                                0,
                                                15728880
                                             );
                                             DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.07F);
                                             var7.method_27522(
                                                var72,
                                                var71 + var40,
                                                var63 + var40,
                                                var80,
                                                false,
                                                DRAW_MAT,
                                                (class_4597)var1,
                                                class_6415.field_33993,
                                                0,
                                                15728880
                                             );
                                          }
                                       }

                                       DRAW_MAT.set(WORD_MAT);
                                       var7.method_27522(
                                          var72, var71, var63, var77 << 24 | var100, true, DRAW_MAT, (class_4597)var1, class_6415.field_33993, var33, 15728880
                                       );
                                    }
                                 }
                              } else {
                                 int var65 = (
                                       var16 == NebulaConfig.KineticColorMode.TERMINAL
                                          ? var17.activeArgb()
                                          : (
                                             var16 == NebulaConfig.KineticColorMode.PASTEL
                                                ? Col.lerp(resolvePastelWordColor(var25.parity, var44, var32, var11, var57), var17.activeArgb(), 0.25F)
                                                : var17.activeArgb()
                                          )
                                    )
                                    & 16777215;
                                 int var66 = Col.alpha(Col.lerp(var17.unsungArgb(), 0xFF000000 | var65, var56), var54);
                                 if (var66 >>> 24 >= 20) {
                                    DRAW_MAT.set(WORD_MAT);
                                    var7.method_27522(
                                       var45.wordText, var62, var63, var66, true, DRAW_MAT, (class_4597)var1, class_6415.field_33993, var33, 15728880
                                    );
                                 }
                              }
                           }
                        }

                        if (var16 == NebulaConfig.KineticColorMode.TERMINAL && var22 && !var25.exiting && var81 == lines.size() - 1 && var82 >= 0) {
                           int var87 = Math.min(255, Math.max(20, (int)(var26 * 240.0F)));
                           int var88 = var87 << 24 | 2282478;
                           float var89 = var83 + (var86 * 0.5F + 3.0F) * var85 * var10;
                           float var90 = var85 * var10;
                           WORD_MAT.set(LINE_MAT);
                           WORD_MAT.translate(var89, var84, 0.0F);
                           WORD_MAT.scale(var90, -var90, var90);
                           DRAW_MAT.set(WORD_MAT);
                           var7.method_27522(TERM_CURSOR_TEXT, 0.0F, -4.0F, var88, true, DRAW_MAT, (class_4597)var1, class_6415.field_33993, var33, 15728880);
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

   private static void captureLineWorldAnchor(KineticLyrics.KineticLine var0, NebulaConfig var1) {
      if (var0 != null && var1 != null) {
         double var2 = clamp(3.6F * var1.lyricsDistance, 2.5F, 6.0F);
         Proj.dir(Proj.yaw, Proj.pitch * 0.55F, DIR_BUF);
         double[] var4 = DIR_BUF;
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

   private static void captureLineHudAnchor(KineticLyrics.KineticLine var0, NebulaConfig var1, float var2, float var3) {
      if (var0 != null && var1 != null && !(Proj.width <= 0.0F) && !(Proj.focal() <= 1.0)) {
         float var4 = clamp(3.6F * var1.lyricsDistance, 2.5F, 6.0F);
         Proj.unproject(var2, var3, var4, UNPROJ_BUF);
         var0.hudAx = Proj.cx + UNPROJ_BUF[0];
         var0.hudAy = Proj.cy + UNPROJ_BUF[1];
         var0.hudAz = Proj.cz + UNPROJ_BUF[2];
         var0.hudSpawnDist = var4;
         var0.hasHudAnchor = true;
      }
   }

   private static void captureNoteWorldAnchor(NebulaConfig var0) {
      if (var0 != null) {
         double var1 = clamp(3.6F * var0.lyricsDistance, 2.5F, 6.0F);
         Proj.dir(Proj.yaw, Proj.pitch * 0.55F, DIR_BUF);
         double[] var3 = DIR_BUF;
         noteAx = Proj.cx + var3[0] * var1;
         noteAy = Proj.cy + 0.25 + var0.floatHeight * 0.35F + var3[1] * var1;
         noteAz = Proj.cz + var3[2] * var1;
         double var4 = Proj.cx - noteAx;
         double var6 = Proj.cy - noteAy;
         double var8 = Proj.cz - noteAz;
         double var10 = Math.sqrt(var4 * var4 + var8 * var8);
         noteFixedYaw = var10 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var4, var8);
         noteFixedPitch = var10 < 1.0E-4 ? 0.0F : clamp((float)Math.atan2(-var6, var10), -0.55F, 0.55F);
         noteWorldInit = true;
      }
   }

   private static void captureNoteHudAnchor(NebulaConfig var0, float var1, float var2) {
      if (var0 != null && !(Proj.width <= 0.0F) && !(Proj.focal() <= 1.0)) {
         float var3 = clamp(3.6F * var0.lyricsDistance, 2.5F, 6.0F);
         Proj.unproject(var1, var2, var3, UNPROJ_BUF);
         noteHudAx = Proj.cx + UNPROJ_BUF[0];
         noteHudAy = Proj.cy + UNPROJ_BUF[1];
         noteHudAz = Proj.cz + UNPROJ_BUF[2];
         noteHudSpawnDist = var3;
         noteHudInit = true;
      }
   }

   private static void applyLiveWorldMatrix3D(Matrix4f var0, class_243 var1) {
      double var2 = var1.field_1352 - worldAnchorX;
      double var4 = var1.field_1351 - worldAnchorY;
      double var6 = var1.field_1350 - worldAnchorZ;
      double var8 = Math.sqrt(var2 * var2 + var6 * var6);
      float var10 = var8 < 1.0E-4 ? (float)Math.toRadians(Proj.yaw + 180.0F) : (float)Math.atan2(var2, var6);
      float var11 = var8 < 1.0E-4 ? 0.0F : clamp((float)Math.atan2(-var4, var8), -0.78F, 0.78F);
      BILLBOARD_Q.rotationYXZ(var10, var11, 0.0F);
      LINE_MAT.set(var0);
      LINE_MAT.translate((float)(worldAnchorX - var1.field_1352), (float)(worldAnchorY - var1.field_1351), (float)(worldAnchorZ - var1.field_1350));
      LINE_MAT.rotate(BILLBOARD_Q);
   }

   private static void applyFixedMatrix3D(Matrix4f var0, class_243 var1, double var2, double var4, double var6, float var8, float var9) {
      double var10 = var1.field_1352 - var2;
      double var12 = var1.field_1350 - var6;
      double var14 = Math.sin(var8) * var10 + Math.cos(var8) * var12;
      float var16 = var14 < 0.0 ? var8 + (float) Math.PI : var8;
      float var17 = var14 < 0.0 ? -var9 : var9;
      BILLBOARD_Q.rotationYXZ(var16, var17, 0.0F);
      LINE_MAT.set(var0);
      LINE_MAT.translate((float)(var2 - var1.field_1352), (float)(var4 - var1.field_1351), (float)(var6 - var1.field_1350));
      LINE_MAT.rotate(BILLBOARD_Q);
   }

   private static void applyLineMatrix3D(Matrix4f var0, class_243 var1, KineticLyrics.KineticLine var2, NebulaConfig var3) {
      if (var3.modernFollowCamera) {
         var2.hasWorldAnchor = false;
         applyLiveWorldMatrix3D(var0, var1);
      } else {
         if (!var2.hasWorldAnchor) {
            captureLineWorldAnchor(var2, var3);
         }

         applyFixedMatrix3D(var0, var1, var2.ax, var2.ay, var2.az, var2.fixedYaw, var2.fixedPitch);
      }
   }

   private static void applyNoteMatrix3D(Matrix4f var0, class_243 var1, NebulaConfig var2) {
      if (var2.modernFollowCamera) {
         noteWorldInit = false;
         applyLiveWorldMatrix3D(var0, var1);
      } else {
         if (!noteWorldInit) {
            captureNoteWorldAnchor(var2);
         }

         applyFixedMatrix3D(var0, var1, noteAx, noteAy, noteAz, noteFixedYaw, noteFixedPitch);
      }
   }

   private static void drawWordGlow2D(class_332 var0, class_327 var1, class_5250 var2, int var3, int var4, int var5, int var6, int var7, float var8) {
      int var9 = Math.min(200, (int)(var7 * (0.14F + 0.24F * var8)));
      if (var9 >= 8) {
         int var10 = var9 << 24 | var6 & 16777215;
         var0.method_51439(var1, var2, var3 - var5, var4 - var5, var10, false);
         var0.method_51439(var1, var2, var3 + var5, var4 - var5, var10, false);
         var0.method_51439(var1, var2, var3 - var5, var4 + var5, var10, false);
         var0.method_51439(var1, var2, var3 + var5, var4 + var5, var10, false);
      }
   }

   private static void drawWordGlow3D(class_327 var0, class_5250 var1, float var2, float var3, float var4, int var5, int var6, float var7, class_4597 var8) {
      int var9 = Math.min(200, (int)(var6 * (0.18F + 0.26F * var7)));
      if (var9 >= 20) {
         int var10 = var9 << 24 | var5 & 16777215;
         DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.09F);
         var0.method_27522(var1, var2 - var4, var3 - var4, var10, false, DRAW_MAT, var8, class_6415.field_33993, 0, 15728880);
         DRAW_MAT.set(WORD_MAT).translate(0.0F, 0.0F, -0.08F);
         var0.method_27522(var1, var2 + var4, var3 + var4, var10, false, DRAW_MAT, var8, class_6415.field_33993, 0, 15728880);
      }
   }

   private static void renderInstrumentalNotes2D(
      class_332 var0,
      class_327 var1,
      Matrix3x2fStack var2,
      float var3,
      float var4,
      float var5,
      double var6,
      float var8,
      NebulaConfig.KineticColorMode var9,
      int var10,
      boolean var11,
      float var12,
      int var13
   ) {
      int var14 = NOTE_ICONS.length;
      float var15 = 18.0F * var5;
      float var16 = var3 - (var14 - 1) * var15 * 0.5F;
      float var17 = var5 * 1.15F;
      if (var9 == NebulaConfig.KineticColorMode.TERMINAL) {
         int var18 = (int)(var8 * 175.0F);
         int var19 = (int)(var8 * 115.0F);
         if (var18 >= 6) {
            float var20 = var14 * var15 * 0.5F + 16.0F * var5;
            int var21 = Math.round(var3 - var20);
            int var22 = Math.round(var3 + var20);
            int var23 = Math.round(var4 - 8.5F * var5);
            int var24 = Math.round(var4 + 8.5F * var5);
            var0.method_25294(var21, var23, var22, var24, var18 << 24 | 330504);
            var0.method_25294(var21, var23, var22, var23 + 1, var19 << 24 | 2293640);
            var0.method_25294(var21, var24 - 1, var22, var24, var19 << 24 | 2293640);
            var0.method_25294(var21, var23, var21 + 2, var24, Math.min(255, (int)(var8 * 220.0F)) << 24 | 2293640);
            int var25 = Math.min(255, (int)(var8 * 235.0F)) << 24 | 3462041;
            var2.pushMatrix();
            var2.translate(var21 + 7.0F * var5, var4);
            var2.scale(var5, var5);
            var0.method_51439(var1, TERM_LBRACKET_TEXT, 0, -4, var25, true);
            var2.popMatrix();
            var2.pushMatrix();
            var2.translate(var22 - 12.0F * var5, var4);
            var2.scale(var5, var5);
            var0.method_51439(var1, var6 * 2.2 % 1.0 < 0.55 ? TERM_RBRACKET_CUR_TEXT : TERM_RBRACKET_TEXT, 0, -4, var25, true);
            var2.popMatrix();
         }
      }

      for (int var29 = 0; var29 < var14; var29++) {
         String var30 = NOTE_ICONS[var29];
         float var31 = (float)(var6 * 3.1 - var29 * 0.85);
         float var32 = (float)Math.sin(var31) * (var9 == NebulaConfig.KineticColorMode.TERMINAL ? 2.2F : 4.5F) * var5;
         float var33 = 0.72F + 0.28F * (float)Math.sin(var31 + 0.8);
         int var34 = (int)(var8 * var33 * 255.0F);
         if (var34 >= 6) {
            if (var34 > 255) {
               var34 = 255;
            }

            int var35 = resolveNoteColor(var9, var10, var6, var29, var33) & 16777215;
            int var36 = var1.method_1727(var30);
            float var26 = var16 + var29 * var15;
            float var27 = var4 + var32;
            var2.pushMatrix();
            var2.translate(var26, var27);
            var2.scale(var17, var17);
            if (var11 && var12 > 0.02F) {
               int var28 = var13 != 0 ? var13 : var35;
               drawWordGlow2D(var0, var1, NOTE_TEXTS[var29], -(var36 >> 1), -4, 1, var28, var34, var12);
            }

            var0.method_51439(var1, NOTE_TEXTS[var29], -(var36 >> 1), -4, var34 << 24 | var35, true);
            var2.popMatrix();
         }
      }
   }

   private static void renderInstrumentalNotes3D(
      class_4597 var0,
      class_327 var1,
      float var2,
      float var3,
      double var4,
      float var6,
      NebulaConfig.KineticColorMode var7,
      int var8,
      boolean var9,
      float var10,
      int var11
   ) {
      int var12 = NOTE_TEXTS.length;
      float var13 = 18.0F * var2 * var3;
      float var14 = -(var12 - 1) * var13 * 0.5F;
      float var15 = var2 * 1.15F * var3;
      int var16 = var7 == NebulaConfig.KineticColorMode.TERMINAL ? Math.max(16, (int)(var6 * 165.0F)) << 24 | 330504 : 0;
      if (var7 == NebulaConfig.KineticColorMode.TERMINAL) {
         int var17 = Math.min(255, Math.max(18, (int)(var6 * 230.0F)));
         int var18 = var17 << 24 | 3462041;
         WORD_MAT.set(LINE_MAT);
         WORD_MAT.translate(var14 - 18.0F * var2 * var3, 0.0F, 0.0F);
         WORD_MAT.scale(var2 * var3, -var2 * var3, var2 * var3);
         DRAW_MAT.set(WORD_MAT);
         var1.method_27522(TERM_LBRACKET_TEXT, -6.0F, -4.0F, var18, true, DRAW_MAT, var0, class_6415.field_33993, var16, 15728880);
         WORD_MAT.set(LINE_MAT);
         WORD_MAT.translate(-var14 + 12.0F * var2 * var3, 0.0F, 0.0F);
         WORD_MAT.scale(var2 * var3, -var2 * var3, var2 * var3);
         DRAW_MAT.set(WORD_MAT);
         var1.method_27522(TERM_RBRACKET_TEXT, 0.0F, -4.0F, var18, true, DRAW_MAT, var0, class_6415.field_33993, var16, 15728880);
      }

      for (int var25 = 0; var25 < var12; var25++) {
         float var26 = (float)(var4 * 3.1 - var25 * 0.85);
         float var19 = (float)Math.sin(var26) * (var7 == NebulaConfig.KineticColorMode.TERMINAL ? 2.2F : 4.5F) * var2 * var3;
         float var20 = 0.72F + 0.28F * (float)Math.sin(var26 + 0.8);
         int var21 = (int)(var6 * var20 * 255.0F);
         if (var21 >= 18) {
            if (var21 > 255) {
               var21 = 255;
            }

            int var22 = resolveNoteColor(var7, var8, var4, var25, var20) & 16777215;
            float var23 = var14 + var25 * var13;
            WORD_MAT.set(LINE_MAT);
            WORD_MAT.translate(var23, var19, 0.0F);
            WORD_MAT.scale(var15, -var15, var15);
            if (var9 && var10 > 0.02F) {
               int var24 = var11 != 0 ? var11 : var22;
               drawWordGlow3D(var1, NOTE_TEXTS[var25], -4.0F, -4.0F, 0.6F, var24, var21, var10, var0);
            }

            DRAW_MAT.set(WORD_MAT);
            var1.method_27522(NOTE_TEXTS[var25], -4.0F, -4.0F, var21 << 24 | var22, true, DRAW_MAT, var0, class_6415.field_33993, var16, 15728880);
         }
      }
   }

   private static void renderParticles2D(class_332 var0, Matrix3x2fStack var1, float var2, float var3, float var4, float var5) {
      for (int var6 = 0; var6 < 42; var6++) {
         KineticLyrics.SparkleParticle var7 = PARTICLES[var6];
         if (var7.active) {
            float var8 = var7.age / var7.life;
            if (var8 >= 1.0F) {
               var7.active = false;
            } else {
               float var9 = (float)Math.sin(var8 * Math.PI) * var5;
               int var10 = (int)(var9 * 255.0F);
               if (var10 >= 6) {
                  if (var10 > 255) {
                     var10 = 255;
                  }

                  float var11 = var2 + var7.relX * var4;
                  float var12 = var3 + var7.relY * var4;
                  if (var7.isStar) {
                     float var13 = var7.size * var4 * (0.65F + 0.35F * (float)Math.sin(var7.age * 11.0F + var7.phase));
                     int var14 = var10 << 24 | 16777215;
                     int var15 = Math.max(6, (int)(var10 * 0.82F)) << 24 | var7.color & 16777215;
                     int var16 = Math.max(4, (int)(var10 * 0.26F)) << 24 | var7.color & 16777215;
                     var1.pushMatrix();
                     var1.translate(var11, var12);
                     var1.scale(var13, var13);
                     var0.method_25294(-1, -1, 2, 2, var16);
                     var0.method_25294(0, -3, 1, 4, var15);
                     var0.method_25294(-3, 0, 4, 1, var15);
                     var0.method_25294(0, 0, 1, 1, var14);
                     var1.popMatrix();
                  } else {
                     int var17 = Math.max(6, (int)(var10 * 0.72F)) << 24 | var7.color & 16777215;
                     int var18 = Math.round(var11);
                     int var19 = Math.round(var12);
                     int var20 = var7.size * var4 > 0.9F ? 2 : 1;
                     var0.method_25294(var18, var19, var18 + var20, var19 + var20, var17);
                  }
               }
            }
         }
      }
   }

   private static void renderParticles3D(class_4597 var0, class_327 var1, float var2, float var3) {
      for (int var4 = 0; var4 < 42; var4++) {
         KineticLyrics.SparkleParticle var5 = PARTICLES[var4];
         if (var5.active) {
            float var6 = var5.age / var5.life;
            if (var6 >= 1.0F) {
               var5.active = false;
            } else {
               float var7 = (float)Math.sin(var6 * Math.PI) * var3;
               int var8 = (int)(var7 * 255.0F);
               if (var8 >= 18) {
                  if (var8 > 255) {
                     var8 = 255;
                  }

                  float var9 = var5.size * var2 * (var5.isStar ? 1.15F : 0.95F);
                  WORD_MAT.set(LINE_MAT);
                  WORD_MAT.translate(var5.relX * var2, -var5.relY * var2, -0.02F);
                  WORD_MAT.scale(var9, -var9, var9);
                  DRAW_MAT.set(WORD_MAT);
                  int var10 = var8 << 24 | var5.color & 16777215;
                  var1.method_27522(
                     var5.isStar ? SYM_SPARKLE_TEXT : SYM_DUST_TEXT, -3.0F, -4.0F, var10, false, DRAW_MAT, var0, class_6415.field_33993, 0, 15728880
                  );
               }
            }
         }
      }
   }

   private static void updateParticles(float var0) {
      for (int var1 = 0; var1 < 42; var1++) {
         KineticLyrics.SparkleParticle var2 = PARTICLES[var1];
         if (var2.active) {
            var2.age += var0;
            if (var2.age >= var2.life) {
               var2.active = false;
            } else {
               var2.relX = var2.relX + var2.vx * var0;
               var2.relY = var2.relY + var2.vy * var0;
               var2.vx *= 0.985F;
            }
         }
      }
   }

   private static void spawnSparkleBurst(float var0, float var1, int var2, int var3, NebulaConfig.KineticColorMode var4, int var5) {
      ThreadLocalRandom var6 = ThreadLocalRandom.current();

      for (int var7 = 0; var7 < var3; var7++) {
         KineticLyrics.SparkleParticle var8 = nextParticleSlot();
         var8.active = true;
         var8.relX = var0 + (var6.nextFloat() - 0.5F) * 20.0F;
         var8.relY = var1 + (var6.nextFloat() - 0.5F) * 8.0F;
         var8.vx = (var6.nextFloat() - 0.5F) * 14.0F;
         var8.vy = -(8.0F + var6.nextFloat() * 14.0F);
         var8.age = 0.0F;
         var8.life = 0.75F + var6.nextFloat() * 0.55F;
         var8.isStar = var4 != NebulaConfig.KineticColorMode.TERMINAL;
         var8.size = 0.75F + var6.nextFloat() * 0.45F;
         var8.phase = var6.nextFloat() * (float) (Math.PI * 2);
         var8.color = pickParticleColor(var2, var4, var5);
      }
   }

   private static void spawnDustParticle(float var0, float var1, int var2, NebulaConfig.KineticColorMode var3, int var4) {
      ThreadLocalRandom var5 = ThreadLocalRandom.current();
      KineticLyrics.SparkleParticle var6 = nextParticleSlot();
      var6.active = true;
      var6.relX = var0 + (var5.nextFloat() - 0.5F) * 16.0F;
      var6.relY = var1 + (var5.nextFloat() - 0.5F) * 6.0F;
      var6.vx = (var5.nextFloat() - 0.5F) * 18.0F;
      var6.vy = -(12.0F + var5.nextFloat() * 14.0F);
      var6.age = 0.0F;
      var6.life = 0.65F + var5.nextFloat() * 0.45F;
      var6.isStar = false;
      var6.size = 0.7F + var5.nextFloat() * 0.5F;
      var6.phase = 0.0F;
      var6.color = pickParticleColor(var2, var3, var4);
   }

   private static void spawnAmbientSparkle(float var0, float var1, int var2, NebulaConfig.KineticColorMode var3, int var4) {
      ThreadLocalRandom var5 = ThreadLocalRandom.current();
      KineticLyrics.SparkleParticle var6 = nextParticleSlot();
      var6.active = true;
      var6.relX = var0;
      var6.relY = var1;
      var6.vx = (var5.nextFloat() - 0.5F) * 8.0F;
      var6.vy = -(7.0F + var5.nextFloat() * 11.0F);
      var6.age = 0.0F;
      var6.life = 0.9F + var5.nextFloat() * 0.65F;
      var6.isStar = var3 != NebulaConfig.KineticColorMode.TERMINAL && var5.nextFloat() < 0.55F;
      var6.size = 0.65F + var5.nextFloat() * 0.45F;
      var6.phase = var5.nextFloat() * (float) (Math.PI * 2);
      var6.color = pickParticleColor(var2, var3, var4);
   }

   private static int pickParticleColor(int var0, NebulaConfig.KineticColorMode var1, int var2) {
      ThreadLocalRandom var3 = ThreadLocalRandom.current();
      if (var1 == NebulaConfig.KineticColorMode.TERMINAL) {
         return var3.nextFloat() < 0.3F ? -14494738 : -14483576;
      }

      if (var1 == NebulaConfig.KineticColorMode.RAINBOW) {
         return Col.hsv(var3.nextFloat(), 0.65F, 1.0F);
      }

      if (var1 != NebulaConfig.KineticColorMode.NEON_BLINK && var1 != NebulaConfig.KineticColorMode.NEON_PULSE) {
         double var4 = var3.nextDouble();
         if (var4 < 0.25) {
            return -1;
         } else {
            return (var0 & 1) == 0 ? (var4 < 0.8 ? -4929796 : -137590) : (var4 < 0.8 ? -137590 : -4929796);
         }
      } else {
         return var3.nextFloat() < 0.25F ? -1 : Col.lerp(var2, -1, 0.25F);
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

   private static NebulaConfig.KineticColorMode resolveColorMode(NebulaConfig var0) {
      return var0 != null && var0.kineticColorMode != null ? var0.kineticColorMode : NebulaConfig.KineticColorMode.PASTEL;
   }

   private static int resolveNeonArgb(NebulaConfig var0) {
      return var0 != null && var0.kineticNeonColor != null ? var0.kineticNeonColor.argb : NebulaConfig.WorldLyricNeonColor.CYAN.argb;
   }

   private static int resolvePastelWordColor(int var0, int var1, int var2, double var3, boolean var5) {
      float var6 = var2 <= 1 ? 0.5F : (float)var1 / (var2 - 1);
      float var7 = 0.5F + 0.5F * (float)Math.sin(var3 * 1.9 + var6 * 2.4 + var0 * 1.1);
      int var8 = (var0 & 1) == 0 ? -4929796 : -137590;
      float var9 = clamp(0.18F + 0.68F * var6 + var7 * 0.14F, 0.0F, 1.0F);
      int var10 = Col.lerp(var8, -1, var9);
      if (var5) {
         int var11 = (var0 & 1) == 0 ? -137590 : -1;
         var10 = Col.lerp(var10, var11, 0.28F);
      }

      return var10;
   }

   private static int resolveRainbowCharColor(double var0, int var2, boolean var3) {
      float var4 = (float)((var0 * 0.44 - var2 * 0.055) % 1.0);
      if (var4 < 0.0F) {
         var4++;
      }

      int var5 = Col.hsv(var4, 0.76F, 1.0F);
      return Col.lerp(var5, -1, var3 ? 0.34F : 0.16F);
   }

   private static int resolveNoteColor(NebulaConfig.KineticColorMode var0, int var1, double var2, int var4, float var5) {
      if (var0 == NebulaConfig.KineticColorMode.TERMINAL) {
         return (var4 & 1) == 0 ? -14483576 : -14494738;
      }

      if (var0 == NebulaConfig.KineticColorMode.RAINBOW) {
         float var9 = (float)((var2 * 0.45 - var4 * 0.12) % 1.0);
         if (var9 < 0.0F) {
            var9++;
         }

         return Col.lerp(Col.hsv(var9, 0.75F, 1.0F), -1, 0.22F);
      } else {
         if (var0 == NebulaConfig.KineticColorMode.NEON_BLINK) {
            float var8 = neonBlinkMultiplier(var2, var4 * 3);
            return Col.lerp(var1, -1, 0.4F * var8);
         }

         if (var0 == NebulaConfig.KineticColorMode.NEON_PULSE) {
            return Col.lerp(var1, -1, 0.36F * var5);
         }

         float var6 = 0.5F + 0.5F * (float)Math.sin(var2 * 1.8 + var4 * 0.75);
         int var7 = Col.lerp(-4929796, -137590, var6);
         return Col.lerp(var7, -1, 0.25F + 0.25F * var5);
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

   private static KineticLyrics.SparkleParticle nextParticleSlot() {
      for (int var0 = 0; var0 < 42; var0++) {
         int var1 = (particleCursor + var0) % 42;
         if (!PARTICLES[var1].active) {
            particleCursor = (var1 + 1) % 42;
            return PARTICLES[var1];
         }
      }

      KineticLyrics.SparkleParticle var2 = PARTICLES[particleCursor];
      particleCursor = (particleCursor + 1) % 42;
      return var2;
   }

   private static boolean isQuiet(Lyrics var0, Lyrics.Line var1, long var2) {
      if (var1 != null && var1.index >= 0 && var2 <= var1.end + 1100L) {
         return false;
      }

      if (var0 != null) {
         for (int var4 = 0; var4 < var0.lines.size(); var4++) {
            Lyrics.Line var5 = var0.lines.get(var4);
            if (var5.start > var2) {
               return var5.start - var2 > 2300L;
            }
         }
      }

      return true;
   }

   private static KineticLyrics.KineticLine createKineticLine(Lyrics.Line var0, int var1, long var2, String var4) {
      class_310 var5 = class_310.method_1551();
      if (var5 != null && var5.field_1772 != null && var0 != null) {
         class_327 var6 = var5.field_1772;
         List var7 = var0.words;
         int var8 = var7 != null ? var7.size() : 0;
         String[] var9 = null;
         if (var8 == 0) {
            String var10 = var0.text != null ? var0.text.trim() : "";
            if (var10.isEmpty()) {
               return null;
            }

            var9 = var10.split("\\s+");
            var8 = var9.length;
         }

         KineticLyrics.KineticWord[] var29 = new KineticLyrics.KineticWord[var8];
         long var11 = var0.start - 50L;
         int var13 = 0;

         for (int var14 = 0; var14 < var8; var14++) {
            String var15;
            long var16;
            long var18;
            if (var7 != null && !var7.isEmpty()) {
               Lyrics.Word var32 = (Lyrics.Word)var7.get(var14);
               var15 = var32.text != null ? var32.text : "";
               var16 = var32.start;
               var18 = var32.end;
            } else {
               var15 = var9[var14];
               long var20 = Math.max(300L, var0.end - var0.start);
               var16 = var0.start + var20 * var14 / Math.max(1, var8);
               var18 = var0.start + var20 * (var14 + 1) / Math.max(1, var8);
            }

            if (var16 <= var11) {
               var16 = var11 + 45L;
            }

            var11 = var16;
            if (var18 < var16 + 80L) {
               var18 = var16 + 80L;
            }

            String var33 = Lyrics.show(var15);
            if (var33 == null) {
               var33 = "";
            }

            int var21 = var33.codePointCount(0, var33.length());
            String[] var22 = new String[var21];
            int var23 = 0;

            for (int var24 = 0; var24 < var21; var24++) {
               int var25 = var33.codePointAt(var23);
               int var26 = Character.charCount(var25);
               var22[var24] = var33.substring(var23, var23 + var26);
               var23 += var26;
            }

            KineticLyrics.KineticWord var34 = new KineticLyrics.KineticWord();
            var34.rawText = var15;
            var34.text = var33;
            var34.charStrs = var22;
            var34.charTexts = new class_5250[var21];
            var34.charRelEmX = new float[var21];
            var34.charGlobalStart = var13;
            var13 += var21 + 1;
            var34.revealMs = var16;
            var34.endMs = var18;
            var34.revealed = var2 >= var16;
            var34.revealAge = var34.revealed ? Math.min(0.45F, Math.max(0.0F, (float)(var2 - var16) / 1000.0F)) : 0.0F;
            long var35 = var0.index * 1315423911L + var14 * 2654435761L + lastSongSeq * 97L;
            float var27 = Anim.hash01(var35);
            float var28 = Anim.hash01(var35 ^ -7046029254386353131L);
            var34.exitVx = (var27 - 0.5F) * 34.0F;
            var34.exitVy = -(18.0F + var28 * 24.0F);
            var29[var14] = var34;
         }

         long var30 = var0.index * 7919L + lastSongSeq * 104729L + var1 * 31L;
         KineticLyrics.KineticLine var31 = new KineticLyrics.KineticLine();
         var31.words = var29;
         var31.lineIndex = var0.index;
         var31.lineEndMs = var0.end;
         var31.parity = var1;
         var31.randSide = (var1 & 1) == 0 ? -1.0F : 1.0F;
         var31.randHashX = Anim.hash01(var30 ^ 5871781006564002453L);
         var31.randHashY = Anim.hash01(var30 ^ -7723592293110705685L);
         measureLineWithFont(var31, var4, var6);
         return var31;
      } else {
         return null;
      }
   }

   private static void measureLineWithFont(KineticLyrics.KineticLine var0, String var1, class_327 var2) {
      if (var0 != null && var0.words != null && var2 != null) {
         float var3 = Math.max(1.0F, Fonts.height(var1));
         var0.fontH = var3;
         float var4 = Math.max(3.0F, Fonts.unitWidth(" ", var1, var2) * 9.0F);
         float var5 = 0.0F;

         for (int var6 = 0; var6 < var0.words.length; var6++) {
            KineticLyrics.KineticWord var7 = var0.words[var6];
            String var8 = Lyrics.show(var7.rawText != null ? var7.rawText : var7.text);
            if (var8 == null) {
               var8 = "";
            }

            var7.text = var8;
            var7.wordText = Fonts.text(var8, var1);
            var7.yShift = Fonts.yShift(var1, Fonts.capsOnly(var8));
            float var9 = Fonts.unitWidth(var8, var1, var2);
            float var10 = Math.max(3.0F, var9 * 9.0F);
            var7.width = var10;
            var7.rawEmW = Math.max(3.0F, var9 * var3);
            int var11 = var8.codePointCount(0, var8.length());
            if (var7.charStrs == null || var7.charStrs.length != var11) {
               var7.charStrs = new String[var11];
               var7.charTexts = new class_5250[var11];
               var7.charRelEmX = new float[var11];
            }

            float var12 = 0.0F;
            int var13 = 0;

            for (int var14 = 0; var14 < var11; var14++) {
               int var15 = var8.codePointAt(var13);
               int var16 = Character.charCount(var15);
               String var17 = var8.substring(var13, var13 + var16);
               var13 += var16;
               var7.charStrs[var14] = var17;
               var7.charTexts[var14] = Fonts.text(var17, var1);
               var7.charRelEmX[var14] = var12;
               var12 += Fonts.unitWidth(var17, var1, var2) * var3;
            }

            var5 += var10;
            if (var6 < var0.words.length - 1) {
               var5 += var4;
            }
         }

         var0.totalWidth = var5;
         float var18 = -var5 * 0.5F;

         for (int var19 = 0; var19 < var0.words.length; var19++) {
            var0.words[var19].baseX = var18;
            var18 += var0.words[var19].width + var4;
         }
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return var0 < var1 ? var1 : (var0 > var2 ? var2 : var0);
   }

   static {
      for (int var0 = 0; var0 < 42; var0++) {
         PARTICLES[var0] = new KineticLyrics.SparkleParticle();
      }
   }

   private static final class KineticLine {
      KineticLyrics.KineticWord[] words;
      int lineIndex = -1;
      float totalWidth;
      float fontH = 9.0F;
      long lineEndMs;
      int parity;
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
      float yOffset = 10.0F;
      float slotScale = 0.96F;
      float slotAlpha = 1.0F;
      float enterAge = 0.0F;
      boolean exiting = false;
      float exitAge = 0.0F;

      void startExit() {
         if (!this.exiting) {
            this.exiting = true;
            this.exitAge = 0.0F;

            for (int var1 = 0; var1 < this.words.length; var1++) {
               if (!this.words[var1].revealed) {
                  this.words[var1].revealed = true;
                  this.words[var1].revealAge = 0.4F;
               }
            }
         }
      }
   }

   private static final class KineticWord {
      String rawText;
      String text;
      class_5250 wordText;
      String[] charStrs;
      class_5250[] charTexts;
      float[] charRelEmX;
      float yShift;
      int charGlobalStart;
      float baseX;
      float width;
      float rawEmW;
      long revealMs;
      long endMs;
      boolean revealed;
      float revealAge;
      float exitVx;
      float exitVy;
      boolean scatterSpawned;
   }

   private static final class SparkleParticle {
      boolean active;
      float relX;
      float relY;
      float vx;
      float vy;
      float age;
      float life;
      boolean isStar;
      float size;
      float phase;
      int color;
   }
}
