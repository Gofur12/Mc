package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.UiSounds;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.util.Anim;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_9779;

public final class Hud {
   public static float beat;
   public static float intensity;
   public static float skyIntensity;
   public static float focusA = 1.0F;
   private static boolean wasActive = true;
   private static long backAt = -1L;
   public static volatile boolean hideForScreenshot;
   private static int lastWordKey = Integer.MIN_VALUE;
   private static long lastFrame = -1L;
   private static long lastWorldLayerFrame = -1L;
   private static long lastTopLayerFrame = -1L;
   private static NebulaConfig.LyricsStyle lastLyricsStyle;

   private Hud() {
   }

   public static void frame() {
      Anim.frame();
      class_310 var2 = class_310.method_1551();
      Proj.update(var2.method_22683().method_4486(), var2.method_22683().method_4502());
      if (Anim.frameId() != lastFrame) {
         lastFrame = Anim.frameId();
         MediaManager var3 = MediaManager.get();

         MediaManager.Event var1;
         while ((var1 = var3.pollEvent()) != null) {
            TopBar.onEvent(var1);
            WorldLyrics.onEvent(var1);
            KineticLyrics.onEvent(var1);
            CollagePopLyrics.onEvent(var1);
            StickerPulseLyrics.onEvent(var1);
            SparkleDriftLyrics.onEvent(var1);
            if (var1.type() == MediaManager.EventType.SONG && ConfigManager.get().enabled && ConfigManager.get().lyricsOn && ConfigManager.get().songChime) {
               UiSounds.play(UiSounds.SONG, 1.0F);
            }
         }

         boolean var4 = var2.method_1569();
         if (var4 && !wasActive) {
            var3.resync();
            backAt = System.nanoTime();
         }

         wasActive = var4;
         boolean var5 = backAt > 0L && System.nanoTime() - backAt < 450000000L;
         if (!var5) {
            backAt = -1L;
         }

         focusA = 1.0F;
         NebulaConfig var7 = ConfigManager.get();
         if (var7.lyricsStyle != lastLyricsStyle) {
            lastLyricsStyle = var7.lyricsStyle;
            WorldLyrics.clear();
            KineticLyrics.clear();
            CollagePopLyrics.clear();
            StickerPulseLyrics.clear();
            SparkleDriftLyrics.clear();
         }

         boolean var8 = var3.isPlaybackReady();
         boolean var9 = var7.enabled && var8;
         intensity = Anim.approach(intensity, var9 ? 1.0F : 0.0F, var9 ? 2.2F : 1.2F);
         boolean var10 = var7.enabled && (var8 || var7.skyAlways);
         skyIntensity = Anim.approach(skyIntensity, var10 ? 1.0F : 0.0F, var10 ? 2.2F : 1.2F);
         Lyrics var11 = var3.lyrics();
         long var12 = var3.position();
         Lyrics.Line var0;
         if (var11 != null && var12 >= 0L && var8 && (var0 = var11.lineAt(var12)) != null) {
            int var14 = var0.wordAt(var12);
            int var15 = var0.index * 1000 + var14;
            if (var14 >= 0 && var15 != lastWordKey) {
               lastWordKey = var15;
               beat = 1.0F;
            }
         }

         beat = Math.max(0.0F, beat - Anim.dt() * 3.2F);
      }
   }

   public static void renderWorldSky(class_4587 var0, class_4597 var1) {
      renderWorldFx(var0, var1, false);
   }

   public static void renderFarSky() {
      renderWorldFx(new class_4587(), null, true);
   }

   private static void renderWorldFx(class_4587 var0, class_4597 var1, boolean var2) {

      try {
         renderWorldFx0(var0, var1, var2);
      } finally {
      }
   }

   private static void renderWorldFx0(class_4587 var0, class_4597 var1, boolean var2) {
      class_310 var3 = class_310.method_1551();
      if (var3.field_1687 != null && var3.field_1724 != null && ConfigManager.get().enabled) {
         frame();
         NebulaConfig var4 = ConfigManager.get();
         if (!var2 && var4.enabled && var4.lyricsShown()) {
            if (var4.lyricsStyle == NebulaConfig.LyricsStyle.KINETIC) {
               KineticLyrics.tick();
            } else if (var4.lyricsStyle == NebulaConfig.LyricsStyle.COLLAGE_POP) {
               CollagePopLyrics.tick();
            } else if (var4.lyricsStyle == NebulaConfig.LyricsStyle.STICKER_PULSE) {
               StickerPulseLyrics.tick();
            } else if (var4.lyricsStyle == NebulaConfig.LyricsStyle.SPARKLE_DRIFT) {
               SparkleDriftLyrics.tick();
            } else {
               WorldLyrics.tick();
            }
         }

         if (!hideForScreenshot && var4.enabled) {
            if (var1 == null) {
               var1 = var3.method_22940().method_23000();
            }

            if (!var2 && var4.lyricsShown()) {
               if (var4.lyricsStyle == NebulaConfig.LyricsStyle.KINETIC && var4.kineticDimension == NebulaConfig.KineticDimension.MODE_3D) {
                  KineticLyrics.renderWorld(var0, (class_4597)var1);
               } else if (var4.lyricsStyle == NebulaConfig.LyricsStyle.COLLAGE_POP && var4.collagePopDimension == NebulaConfig.KineticDimension.MODE_3D) {
                  CollagePopLyrics.renderWorld(var0, (class_4597)var1);
               } else if (var4.lyricsStyle == NebulaConfig.LyricsStyle.STICKER_PULSE && var4.stickerPulseDimension == NebulaConfig.KineticDimension.MODE_3D) {
                  StickerPulseLyrics.renderWorld(var0, (class_4597)var1);
               } else if (var4.lyricsStyle == NebulaConfig.LyricsStyle.SPARKLE_DRIFT) {
                  SparkleDriftLyrics.renderWorld(var0, (class_4597)var1);
               }
            }

         }
      }
   }

   public static void renderWorldLayer(class_332 var0, class_9779 var1) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 != null && var2.field_1724 != null && ConfigManager.get().enabled) {
         if (var2.field_1690 == null || !var2.field_1690.field_1842) {
            frame();
            if (Anim.frameId() != lastWorldLayerFrame) {
               lastWorldLayerFrame = Anim.frameId();
               if (!hideForScreenshot) {
                  NebulaConfig var3 = ConfigManager.get();
                  if (var3.enabled) {
                     if (var3.lyricsShown()) {
                        if (var3.lyricsStyle == NebulaConfig.LyricsStyle.KINETIC) {
                           if (var3.kineticDimension != NebulaConfig.KineticDimension.MODE_3D) {
                              KineticLyrics.render(var0);
                           }
                        } else if (var3.lyricsStyle == NebulaConfig.LyricsStyle.COLLAGE_POP) {
                           if (var3.collagePopDimension != NebulaConfig.KineticDimension.MODE_3D) {
                              CollagePopLyrics.render(var0);
                           }
                        } else if (var3.lyricsStyle == NebulaConfig.LyricsStyle.STICKER_PULSE) {
                           if (var3.stickerPulseDimension != NebulaConfig.KineticDimension.MODE_3D) {
                              StickerPulseLyrics.render(var0);
                           }
                        } else if (var3.lyricsStyle != NebulaConfig.LyricsStyle.SPARKLE_DRIFT) {
                           WorldLyrics.render(var0);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void renderTopLayer(class_332 var0, class_9779 var1) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 != null && var2.field_1724 != null && !hideForScreenshot) {
         if (var2.field_1690 == null || !var2.field_1690.field_1842) {
            frame();
            if (Anim.frameId() != lastTopLayerFrame) {
               lastTopLayerFrame = Anim.frameId();
               {
                  if (!(var2.field_1755 instanceof class_408) || !TopBar.isChatHookActive()) {
                     NebulaConfig var3 = ConfigManager.get();
                     if (var3.enabled && (var3.showTopBar || var3.showTopbarIsland)) {

                        try {
                           TopBar.render(var0, false);
                        } finally {
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
