package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.CoverArt;
import dev.nebulamusicmusic.gui.HudEditorScreen;
import dev.nebulamusicmusic.gui.Icons;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.gui.UiSounds;
import dev.nebulamusicmusic.gui.theme.DimensionUiFrames;
import dev.nebulamusicmusic.gui.theme.FoxCollabArt;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.lyrics.EtherealLyricSync;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.AppVolume;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.Track;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterRender;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseClick;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseDrag;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseRelease;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseScroll;
import net.minecraft.class_1074;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_408;
import net.minecraft.class_433;
import net.minecraft.class_9779;

public final class ExtraHud {
   public static final int PLAYER = 2;
   public static final int NEBULA_BADGE = 9;
   static final float[][] BOX = new float[3][4];
   private static float barAnim;
   private static final float[] EQ;
   private static final float[] SEEK;
   private static final float[] VOL;
   private static final float[][] BTN;
   private static final Object[] NO_ARGS = new Object[0];
   private static long cachedPlayerCurSec = -1L;
   private static long cachedPlayerDurSec = -1L;
   private static String cachedPlayerTimeStr = "0:00 / --:--";
   private static String cachedPlayerTimeFont = "";
   private static float cachedPlayerTimeSize = -1.0F;
   private static float cachedPlayerTimeW;
   static int dragging;
   private static double grabX;
   private static double grabY;
   private static boolean volDrag;
   private static long lastExtraHudFrame = -1L;
   private static String cachedRowText = "";
   private static String cachedRowFont = "";
   private static float cachedRowSize = -1.0F;
   private static float cachedRowTotalW;
   private static float[] cachedRowTokW = new float[0];

   private ExtraHud() {
   }

   static boolean round() {
      return ConfigManager.get().hudRound;
   }

   static String font() {
      NebulaConfig var0 = ConfigManager.get();
      if (!var0.hudRound) {
         return "minecraft";
      } else {
         return var0.font != null && !var0.font.isEmpty() ? var0.font : "righteous";
      }
   }

   static int color() {
      NebulaConfig var1 = ConfigManager.get();
      int var0;
      return var1.hudColorMode == 1 && (var0 = CoverArt.vivid()) != 0 ? var0 | 0xFF000000 : ThemeRenderer.getAccent() | 0xFF000000;
   }

   static int bg() {
      if (!round()) {
         return -1879048192;
      } else {
         UiTheme var0 = ThemeRenderer.getTheme();
         if (var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS) {
            return ThemeRenderer.getPanelBg();
         } else {
            return var0 == UiTheme.MINIMALIST_LITE ? Col.alpha(var0.panelBg, 0.92F) : Col.alpha(var0.panelBg, 0.94F);
         }
      }
   }

   static float rad(float var0) {
      return round() ? var0 : 0.0F;
   }

   static int onColor(int var0) {
      float var1 = (0.299F * (var0 >> 16 & 0xFF) + 0.587F * (var0 >> 8 & 0xFF) + 0.114F * (var0 & 0xFF)) / 255.0F;
      return var1 > 0.6F ? -15593448 : -1;
   }

   static void drawSurface(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      NebulaConfig var7 = ConfigManager.get();
      if (var7 != null && DimensionUiFrames.isThemed(var7.extraHubFrame())) {
         DimensionUiFrames.drawFramedBox(var0, var7.extraHubFrame(), var1, var2, var3, var4, var5, var6, 1.0F, 0, round(), false);
      } else {
         UiTheme var8 = ThemeRenderer.getTheme();
         boolean var9 = round();
         boolean var10 = Gfx.isUltraPerf();
         boolean var11 = var8 == UiTheme.RE_GLASS || var8 == UiTheme.FOX_GLASS;
         if (!var9) {
            int var14 = var11 ? ThemeRenderer.getPanelBg() : (var8 == UiTheme.MINIMALIST_LITE ? Col.alpha(var8.panelBg, 0.92F) : -1879048192);
            Gfx.rect(var0, var1, var2, var3, var4, var14);
            if (var11 || var8 == UiTheme.MINIMALIST_LITE) {
               Gfx.roundOutline(var0, var1, var2, var3, var4, 0.0F, 0.7F, var11 ? ThemeRenderer.getBorder() : var8.borderNormal);
            }
         } else if (var11) {
            if (var10) {
               Gfx.round(var0, var1, var2, var3, var4, var5, ThemeRenderer.getPanelBg());
               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.8F, ThemeRenderer.getBorder());
            } else {
               Gfx.roundGradient(var0, var1, var2, var3, var4, var5, ThemeRenderer.getReGlassPanelTop(), ThemeRenderer.getReGlassPanelBot());
               float var13 = Math.min(var4 * 0.42F, 14.0F * Math.max(0.6F, var6));
               if (var3 > 12.0F && var13 > 3.0F) {
                  Gfx.roundGradient(
                     var0,
                     var1 + 0.9F,
                     var2 + 0.7F,
                     var3 - 1.8F,
                     var13,
                     Math.max(2.0F, var5 - 1.0F),
                     ThemeRenderer.isReGlassLight() ? 956301311 : 654311423,
                     16777215
                  );
               }

               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var5,
                  0.95F,
                  ThemeRenderer.getReGlassRimTL(),
                  ThemeRenderer.getReGlassRimTR(),
                  ThemeRenderer.getReGlassRimBL(),
                  ThemeRenderer.getReGlassRimBR()
               );
            }
         } else if (var8 == UiTheme.MINIMALIST_LITE) {
            float var12 = Math.min(var5, 4.0F * var6);
            Gfx.round(var0, var1, var2, var3, var4, var12, Col.alpha(var8.panelBg, 0.92F));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var12, 0.65F, var8.borderNormal);
         } else {
            if (var10) {
               Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var8.panelBg, 0.94F));
               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.7F, Col.alpha(var8.borderNormal, 0.85F));
            } else {
               Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(var8.panelBg, 0.94F), Col.alpha(var8.panelBgBottom, 0.96F));
               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.75F, Col.alpha(var8.borderNormal, 0.85F));
            }
         }
      }
   }

   static boolean chatOpen() {
      return class_310.method_1551().field_1755 instanceof class_408;
   }

   public static void render(class_332 var0, class_9779 var1) {
      class_310 var2 = class_310.method_1551();
      NebulaConfig var3 = ConfigManager.get();
      if (var3.enabled && var2.field_1687 != null && var2.field_1724 != null && !var2.field_1690.field_1842 && !Hud.hideForScreenshot) {
         boolean var4 = chatOpen();
         if (!var3.hudPlayer && !var3.nebulaBadgeEnabled) {
            NebulaBadge.BOX[2] = 0.0F;
            NebulaBadge.BOX[3] = 0.0F;
         } else {
            Anim.frame();
            if (Anim.frameId() != lastExtraHudFrame) {
               lastExtraHudFrame = Anim.frameId();
               double var12 = var2.field_1729.method_68879(var2.method_22683());
               double var14 = var2.field_1729.method_68883(var2.method_22683());
               if (var3.hudPlayer) {
                  player(var0, var3, var4, var12, var14);
               }

               if (var3.nebulaBadgeEnabled) {
                  NebulaBadge.render(var0, var3, false, var12, var14);
               } else {
                  NebulaBadge.BOX[2] = 0.0F;
                  NebulaBadge.BOX[3] = 0.0F;
               }

               if (var4) {
                  boolean var16 = ThemeRenderer.isGlassTheme();

                  for (int var17 = 2; var17 <= 2; var17++) {
                     if (on(var3, var17)) {
                        float[] var19 = boxAt(var17);
                        if (!(var19[2] <= 1.0F) && !(var19[3] <= 1.0F)) {
                           boolean var20 = Gfx_inside(var12, var14, var19);
                           int var21 = var16 ? Col.alpha(ThemeRenderer.getBorderHover(), 0.78F) : 1442840575;
                           Gfx.roundOutline(
                              var0,
                              var19[0] - 2.0F,
                              var19[1] - 2.0F,
                              var19[2] + 4.0F,
                              var19[3] + 4.0F,
                              rad(6.0F),
                              0.8F,
                              Col.alpha(!var20 && dragging != var17 ? var21 : color(), 1.0F)
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void renderPreview(class_332 var0, double var1, double var3) {
      NebulaConfig var5 = ConfigManager.get();
      player(var0, var5, true, var1, var3);
      NebulaBadge.render(var0, var5, true, var1, var3);

      for (int var6 = 2; var6 <= 9; var6++) {
         if (var6 != 2 && var6 != 9) {
            continue;
         }

         if (on(var5, var6)) {
            float[] var7 = boxAt(var6);
            if (!(var7[2] <= 1.0F) && !(var7[3] <= 1.0F)) {
               boolean var8 = Gfx_inside(var1, var3, var7) || dragging == var6;
               if (var8) {
                  Gfx.roundOutline(var0, var7[0] - 2.0F, var7[1] - 2.0F, var7[2] + 4.0F, var7[3] + 4.0F, rad(6.0F), 0.9F, color());
               }
            }
         }
      }
   }

   static boolean on(NebulaConfig var0, int var1) {
      return switch (var1) {
         case 2 -> var0.hudPlayer;
         case 9 -> var0.nebulaBadgeEnabled;
         default -> false;
      };
   }

   private static float[] boxAt(int var0) {
      return var0 == 9 ? NebulaBadge.BOX : BOX[2];
   }

   static boolean Gfx_inside(double var0, double var2, float[] var4) {
      return var0 >= var4[0] && var0 < var4[0] + var4[2] && var2 >= var4[1] && var2 < var4[1] + var4[3];
   }

   private static float place(float var0, float var1, float var2, float var3) {
      float var4 = var0 < 0.0F ? var1 : var0 * var3;
      return Math.max(1.0F, Math.min(var3 - var2 - 1.0F, var4));
   }

   static void player(class_332 var0, NebulaConfig var1, boolean var2, double var3, double var5) {
      MediaManager var15 = MediaManager.get();
      Track var16 = var15.track();
      float var17 = var1.playerScale;
      String var18 = font();
      boolean var19 = var18.equals("minecraft");
      float var20 = 190.0F * var17;
      float var21 = 56.0F * var17;
      Lyrics var22 = var15.lyrics();
      long var23 = var15.position();
      boolean var25 = var1.hudPlayerLyrics && var22 != null && var1.lyricsOn;
      float var26 = 11.0F * var17;
      float var27 = var25 ? var26 * 3.0F + 10.0F * var17 : 0.0F;
      float var28 = var2 ? 20.0F * var17 : 0.0F;
      float var29 = var21 + (var25 ? 4.0F * var17 + var27 : 0.0F) + (var2 ? 4.0F * var17 + var28 : 0.0F);
      float var30 = place(var1.playerX, var0.method_51421() - var20 - 4.0F, var20, var0.method_51421());
      float var31 = place(var1.playerY, 4.0F, var29, var0.method_51443());
      BOX[2][0] = var30;
      BOX[2][1] = var31;
      BOX[2][2] = var20;
      BOX[2][3] = var29;
      UiTheme var32 = ThemeRenderer.getTheme();
      boolean var33 = var32 == UiTheme.RE_GLASS || var32 == UiTheme.FOX_GLASS;
      boolean var34 = var32.isFlat;
      boolean var35 = round();
      int var36 = color();
      int var37 = ThemeRenderer.getAccentSecondary();
      float var38 = rad((var33 ? 8.0F : (var34 ? 4.0F : 6.0F)) * var17);
      drawSurface(var0, var30, var31, var20, var21, var38, var17);
      float var39 = var35 ? var38 * 0.6F : 0.0F;
      Gfx.round(var0, var30, var31 + var39, 2.0F * var17, var21 - var39 * 2.0F, rad(1.0F * var17), var36);
      float var40 = 42.0F * var17;
      float var41 = var30 + 8.0F * var17;
      float var42 = var31 + (var21 - var40) / 2.0F;
      if (var16 != null && CoverArt.ready()) {
         CoverArt.draw(var0, var41, var42, var40, 1.0F);
      } else if (ThemeRenderer.isFoxGlass()) {
         float var14 = rad(5.0F * var17);
         FoxCollabArt.drawSleepingFoxCover(var0, var41, var42, var40, var14, 1.0F, var16 != null && var16.playing);
      } else {
         float var94 = rad((var33 ? 5.0F : 4.0F) * var17);
         Gfx.round(var0, var41, var42, var40, var40, var94, var33 ? ThemeRenderer.getSurfaceBg() : Col.alpha(var32.cardBgHover, 0.95F));
         if (var35) {
            Gfx.roundOutline(var0, var41, var42, var40, var40, var94, 0.6F, var33 ? ThemeRenderer.getBorder() : Col.alpha(var32.borderNormal, 0.7F));
         }

         Icons.draw(var0, "music", var41 + var40 / 2.0F, var42 + var40 / 2.0F, var40 * 0.4F, var33 ? var37 : ThemeRenderer.getTextMuted());
      }

      float var95 = var41 + var40 + 8.0F * var17;
      float var43 = var30 + var20 - 8.0F * var17 - var95;
      String var44 = var16 != null ? var16.title : Ui_tr("nebula.hud.nothing");
      String var45 = var16 != null ? var16.artist : "Nebula";
      float var46 = var19 ? 0.6F * var17 : 0.0F;
      Gfx.text(
         var0,
         Gfx.ellipsize(var44, var18, 8.4F * var17, var43 - 16.0F * var17),
         var18,
         var95,
         var42 + 1.0F * var17 + var46,
         8.4F * var17,
         ThemeRenderer.getTextPrimary()
      );
      Gfx.text(
         var0, Gfx.ellipsize(var45, var18, 7.0F * var17, var43 * 0.6F), var18, var95, var42 + 14.0F * var17 + var46, 7.0F * var17, ThemeRenderer.getTextMuted()
      );
      long var47 = var16 != null ? var16.durationMs : 0L;
      long var49 = Math.max(0L, Math.min(var47, var23));
      long var51 = Math.max(0L, var49 / 1000L);
      long var53 = var47 > 0L ? Math.max(0L, var47 / 1000L) : -1L;
      float var55 = 6.6F * var17;
      if (var51 != cachedPlayerCurSec || var53 != cachedPlayerDurSec || !var18.equals(cachedPlayerTimeFont) || Math.abs(var55 - cachedPlayerTimeSize) > 1.0E-4F
         )
       {
         if (var51 != cachedPlayerCurSec || var53 != cachedPlayerDurSec) {
            cachedPlayerCurSec = var51;
            cachedPlayerDurSec = var53;
            cachedPlayerTimeStr = fmtSec(var51) + " / " + (var53 >= 0L ? fmtSec(var53) : "--:--");
         }

         cachedPlayerTimeFont = var18;
         cachedPlayerTimeSize = var55;
         cachedPlayerTimeW = Gfx.textWidth(cachedPlayerTimeStr, var18, var55);
      }

      Gfx.text(
         var0, cachedPlayerTimeStr, var18, var30 + var20 - 8.0F * var17 - cachedPlayerTimeW, var42 + 14.4F * var17 + var46, var55, ThemeRenderer.getTextMuted()
      );
      boolean var56 = var16 != null && var16.playing;
      double var57 = Anim.seconds();

      for (int var59 = 0; var59 < 3; var59++) {
         float var13 = var56 ? 0.3F + 0.7F * (float)Math.abs(Math.sin(var57 * (3.3 + var59 * 1.9) + var59)) : 0.2F;
         EQ[var59] = Anim.approach(EQ[var59], var13, 12.0F);
         float var12 = Math.max(1.5F * var17, EQ[var59] * 7.0F * var17);
         int var60 = var33 ? Col.lerp(var36, var37, var59 / 2.0F) : var36;
         Gfx.round(var0, var30 + var20 - 15.0F * var17 + var59 * 3.0F * var17, var42 + 8.0F * var17 - var12, 2.0F * var17, var12, rad(1.0F * var17), var60);
      }

      float var96 = var95;
      float var93 = var30 + var20 - 8.0F * var17 - var95;
      float var92 = var42 + var40 - 5.0F * var17;
      float var97 = var47 > 0L ? (float)var49 / (float)var47 : 0.0F;
      barAnim = Anim.approach(barAnim, var97, 10.0F);
      int var61 = var33 ? ThemeRenderer.getTrackBg() : 1090519039;
      Gfx.round(var0, var96, var92, var93, 2.4F * var17, rad(1.2F * var17), var61);
      Gfx.round(var0, var96, var92, var93 * barAnim, 2.4F * var17, rad(1.2F * var17), var36);
      Gfx.round(var0, var96 + var93 * barAnim - 2.0F * var17, var92 - 0.8F * var17, 4.0F * var17, 4.0F * var17, rad(2.0F * var17), var33 ? var37 : var36);
      SEEK[0] = var96;
      SEEK[1] = var92 - 4.0F * var17;
      SEEK[2] = var93;
      SEEK[3] = 10.0F * var17;
      float var62 = var31 + var21 + 4.0F * var17;
      if (var25) {
         drawSurface(var0, var30, var62, var20, var27, var38, var17);
         Gfx.round(var0, var30, var62 + var39, 2.0F * var17, var27 - var39 * 2.0F, rad(1.0F * var17), var36);
         EtherealLyricSync.SyncState var63 = var22.syncStateAt(var23);
         int var64 = var63.activeLineIdx();
         int var65 = var63.focusLineIdx();
         boolean var66 = var23 >= 0L && var63.showWaitDots();
         EtherealSweepRenderer.SweepPalette var67 = EtherealSweepRenderer.resolvePalette();
         int var10 = var33 && var1.hudColorMode == 0 ? var37 : var36;
         int var9 = ThemeRenderer.getTextMuted();
         float var7 = 7.2F * var17;
         float var68 = var30 + 8.0F * var17;
         float var69 = var20 - 16.0F * var17;
         if (var66) {
            EtherealSweepRenderer.drawWaitDots2D(
               var0,
               var68 + 14.0F * var17,
               var62 + 5.0F * var17 + var46 + 3.4F * var17,
               1.55F * var17,
               6.2F * var17,
               var63.waitProgress(var23),
               1.0F,
               var67,
               var1.glow
            );
            int var110 = Math.max(0, var65);

            for (int var88 = 1; var88 < 3; var88++) {
               Lyrics.Line var112 = lineAt(var22, var110 + (var88 - 1));
               if (var112 != null) {
                  String var113 = Lyrics.show(var112.text);
                  Gfx.text(var0, Gfx.ellipsize(var113, var18, var7, var69), var18, var68, var62 + 5.0F * var17 + var88 * var26 + var46, var7, var9);
               }
            }
         } else {
            int var70 = var64 >= 0 ? var64 : Math.max(0, var65);

            for (int var8 = 0; var8 < 3; var8++) {
               Lyrics.Line var71 = lineAt(var22, var70 + var8);
               if (var71 != null) {
                  float var72 = var62 + 5.0F * var17 + var8 * var26 + var46;
                  if (var8 == 0 && var64 >= 0 && var71.index == var64) {
                     EtherealLyricSync.WordTimeline var114 = var22.timelineAt(var71.index);
                     String var74 = var114 != null && !var114.text.isEmpty() ? var114.text : var71.text;
                     if (!var74.equals(cachedRowText) || !var18.equals(cachedRowFont) || Math.abs(var7 - cachedRowSize) > 1.0E-4F) {
                        cachedRowText = var74;
                        cachedRowFont = var18;
                        cachedRowSize = var7;
                        cachedRowTotalW = Gfx.textWidth(Lyrics.show(var74), var18, var7);
                        List var75 = EtherealSweepRenderer.cachedTokens(var74, var114, 0);
                        int var76 = var75.size();
                        if (cachedRowTokW.length != var76) {
                           cachedRowTokW = new float[var76];
                        }

                        for (int var77 = 0; var77 < var76; var77++) {
                           cachedRowTokW[var77] = Gfx.textWidth(Lyrics.show((String)var75.get(var77)), var18, var7);
                        }
                     }

                     float var115 = cachedRowTotalW;
                     float var116 = var68;
                     if (var115 > var69) {
                        float[] var117 = EtherealSweepRenderer.computeLineTokenProgress(var22, var71.index, var23);
                        float var78 = 0.0F;
                        float var79 = 0.0F;
                        int var80 = cachedRowTokW.length;

                        for (int var81 = 0; var81 < var80; var81++) {
                           float var82 = cachedRowTokW[var81];
                           if (var81 < var117.length && var117[var81] > 0.01F) {
                              var79 = var78 + var82 * Math.min(1.0F, var117[var81]);
                           }

                           var78 += var82;
                        }

                        float var122 = Math.max(0.0F, Math.min(var115 - var69, var79 - var69 * 0.55F));
                        var116 = var68 - var122;
                     }

                     int var118 = (int)Math.floor(var68 - 1.0F);
                     int var119 = (int)Math.floor(var72 - 2.0F);
                     int var120 = (int)Math.ceil(var68 + var69 + 1.0F);
                     int var121 = (int)Math.ceil(var72 + var7 + 3.0F);
                     if (var120 > var118 && var121 > var119) {
                        var0.method_44379(var118, var119, var120, var121);

                        try {
                           EtherealSweepRenderer.drawSweptRow2D(
                              var0,
                              var74,
                              var114,
                              0,
                              Math.max(1, var74.length()),
                              var23,
                              var18,
                              var116,
                              var72,
                              var7,
                              var67,
                              1.0F,
                              var1.glow,
                              true,
                              Fonts.isRtl(var74)
                           );
                        } finally {
                           var0.method_44380();
                        }
                     }
                  } else {
                     String var73 = Lyrics.show(var71.text);
                     Gfx.text(var0, Gfx.ellipsize(var73, var18, var7, var69), var18, var68, var72, var7, var8 == 0 ? var10 : var9);
                  }
               }
            }
         }

         var62 += var27 + 4.0F * var17;
      }

      if (var2) {
         drawSurface(var0, var30, var62, var20, var28, var38, var17);
         boolean var11 = var1.hudColorMode == 0 || CoverArt.vivid() == 0;
         int var91 = var36;
         int var90 = var33 && var11 ? ThemeRenderer.getOnAccentText() : onColor(var91);
         int var98 = var15.repeat();

         for (int var89 = 0; var89 < 4; var89++) {
            float var106 = var30 + 8.0F * var17 + var89 * 18.0F * var17;
            float var108 = var62 + 2.0F * var17;
            float var86 = 16.0F * var17;
            boolean var109 = var3 >= var106 && var3 < var106 + var86 && var5 >= var108 && var5 < var108 + var86;
            boolean var103 = var89 == 3 && var98 != 0;
            if (var109 || var89 == 1 || var103) {
               int var99 = var89 == 1 ? var91 : (var103 ? Col.alpha(var36, 0.28F) : (var33 ? ThemeRenderer.getSurfaceHoverBg() : 822083583));
               Gfx.round(var0, var106, var108, var86, var86, rad(8.0F * var17), var99);
               if (var33 && var35 && var89 == 1) {
                  Gfx.roundOutline(var0, var106, var108, var86, var86, rad(8.0F * var17), 0.6F, ThemeRenderer.getReGlassCardRimTL(true));
               }
            }

            int var100 = var89 == 1 ? var90 : (var103 ? var36 : ThemeRenderer.getTextPrimary());
            String var111 = var89 == 0 ? "prev" : (var89 == 1 ? (var56 ? "pause" : "play") : (var89 == 2 ? "next" : (var98 == 1 ? "repeat_one" : "repeat")));
            Icons.draw(var0, var111, var106 + var86 / 2.0F, var108 + var86 / 2.0F, 7.0F * var17, var100);
            BTN[var89][0] = var106;
            BTN[var89][1] = var108;
            BTN[var89][2] = var86;
            BTN[var89][3] = var86;
         }

         float var101 = var30 + 8.0F * var17 + 72.0F * var17 + 6.0F * var17;
         float var104 = var30 + var20 - 10.0F * var17 - var101;
         float var107 = var62 + var28 / 2.0F - 1.2F * var17;
         Icons.draw(var0, "volume", var101 + 4.0F * var17, var107 + 1.2F * var17, 6.0F * var17, ThemeRenderer.getTextMuted());
         float var87 = AppVolume.get();
         float var102;
         float var105;
         Gfx.round(var0, var102 = var101 + 11.0F * var17, var107, var105 = var104 - 11.0F * var17, 2.4F * var17, rad(1.2F * var17), var61);
         if (var87 >= 0.0F) {
            Gfx.round(var0, var102, var107, var105 * var87, 2.4F * var17, rad(1.2F * var17), var36);
         }

         VOL[0] = var102;
         VOL[1] = var107 - 5.0F * var17;
         VOL[2] = var105;
         VOL[3] = 12.0F * var17;
      }
   }

   private static Lyrics.Line lineAt(Lyrics var0, int var1) {
      return var1 >= 0 && var0.lines != null && var1 < var0.lines.size() ? var0.lines.get(var1) : null;
   }

   private static String fmtSec(long var0) {
      long var2 = var0 % 60L;
      return var0 / 60L + (var2 < 10L ? ":0" : ":") + var2;
   }

   private static String Ui_tr(String var0) {
      return class_1074.method_4662(var0, NO_ARGS);
   }

   public static boolean press(double var0, double var2, int var4) {
      NebulaConfig var5 = ConfigManager.get();
      if (var5.enabled && var4 == 0) {
         MediaManager var6 = MediaManager.get();
         if (var5.hudPlayer) {
            for (int var7 = 0; var7 < 4; var7++) {
               if (Gfx_inside(var0, var2, BTN[var7])) {
                  switch (var7) {
                     case 0:
                        var6.previous();
                        break;
                     case 1:
                        var6.playPause();
                        break;
                     case 2:
                        var6.next();
                        break;
                     default:
                        var6.cycleRepeat();
                  }

                  UiSounds.play(UiSounds.CLICK, 1.0F);
                  return true;
               }
            }

            Track var11 = var6.track();
            if (var11 != null && var11.durationMs > 0L && Gfx_inside(var0, var2, SEEK)) {
               var6.seek((long)(Math.max(0.0, Math.min(1.0, (var0 - SEEK[0]) / SEEK[2])) * var11.durationMs));
               return true;
            }

            if (Gfx_inside(var0, var2, VOL)) {
               volDrag = true;
               AppVolume.set((float)Math.max(0.0, Math.min(1.0, (var0 - VOL[0]) / VOL[2])));
               return true;
            }
         }

         if (NebulaBadge.handleClick(var0, var2, var4)) {
            return true;
         }

         boolean var12 = class_310.method_1551().field_1755 instanceof HudEditorScreen;

         for (int var8 = 9; var8 >= 2; var8 -= 7) {
            float[] var10 = boxAt(var8);
            if (!(var10[2] <= 1.0F) && !(var10[3] <= 1.0F) && (on(var5, var8) || var12) && Gfx_inside(var0, var2, var10)) {
               dragging = var8;
               grabX = var0 - var10[0];
               grabY = var2 - var10[1];
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean drag(double var0, double var2) {
      if (volDrag) {
         AppVolume.set((float)Math.max(0.0, Math.min(1.0, (var0 - VOL[0]) / VOL[2])));
         return true;
      }

      if (dragging < 0) {
         return false;
      }

      class_310 var4 = class_310.method_1551();
      float var5 = var4.method_22683().method_4486();
      float var6 = var4.method_22683().method_4502();
      float[] var7 = boxAt(dragging);
      double var8 = var0 - grabX;
      double var10 = var2 - grabY;
      if (Math.abs(var8 + var7[2] / 2.0F - var5 / 2.0F) < 5.0) {
         var8 = var5 / 2.0F - var7[2] / 2.0F;
      }

      float var12 = (float)Math.max(0.0, Math.min(1.0, var8 / var5));
      float var13 = (float)Math.max(0.0, Math.min(1.0, var10 / var6));
      NebulaConfig var14 = ConfigManager.get();
      if (dragging == 9) {
         var14.nebulaBadgeX = var12;
         var14.nebulaBadgeY = var13;
      } else {
         var14.playerX = var12;
         var14.playerY = var13;
      }

      return true;
   }

   public static boolean release() {
      boolean var0 = dragging >= 0 || volDrag;
      dragging = -1;
      volDrag = false;
      if (var0) {
         ConfigManager.save();
      }

      return var0;
   }

   public static boolean scroll(double var0, double var2, double var4) {
      NebulaConfig var6 = ConfigManager.get();
      boolean var7 = class_310.method_1551().field_1755 instanceof HudEditorScreen;

      for (int var8 = 9; var8 >= 2; var8 -= 7) {
         float[] var9 = boxAt(var8);
         if (!(var9[2] <= 1.0F) && !(var9[3] <= 1.0F) && (on(var6, var8) || var7) && Gfx_inside(var0, var2, var9)) {
            float var10 = (float)var4 * 0.05F;
            if (var8 == 2) {
               var6.playerScale = Math.max(0.5F, Math.min(2.0F, var6.playerScale + var10));
            } else {
               var6.extraHudScale = Math.max(0.5F, Math.min(2.0F, var6.extraHudScale + var10));
            }

            ConfigManager.save();
            return true;
         }
      }

      return false;
   }

   public static void resetPositions() {
      NebulaConfig var0 = ConfigManager.get();
      NebulaConfig var1 = new NebulaConfig();
      var0.playerX = var1.playerX;
      var0.playerY = var1.playerY;
      var0.playerScale = var1.playerScale;
      var0.extraHudScale = var1.extraHudScale;
      var0.nebulaBadgeX = var1.nebulaBadgeX;
      var0.nebulaBadgeY = var1.nebulaBadgeY;
   }

   public static void init() {
      ScreenEvents.AFTER_INIT
         .register(
            (AfterInit)(var0, var1, var2, var3) -> {
               if (var1 instanceof class_433) {
                  ScreenEvents.afterRender(var1)
                     .register((AfterRender)(var0x, var1x, var2x, var3x, var4) -> NebulaBadge.renderPauseOverlay(var1x, var2x, var3x));
                  ScreenMouseEvents.allowMouseClick(var1)
                     .register((AllowMouseClick)(var0x, var1x) -> !NebulaBadge.handleClick(var1x.comp_4798(), var1x.comp_4799(), var1x.method_74245()));
               } else if (var1 instanceof class_408) {
                  ScreenMouseEvents.allowMouseClick(var1)
                     .register((AllowMouseClick)(var0x, var1x) -> !press(var1x.comp_4798(), var1x.comp_4799(), var1x.method_74245()));
                  ScreenMouseEvents.allowMouseDrag(var1).register((AllowMouseDrag)(var0x, var1x, var2x, var4) -> !drag(var1x.comp_4798(), var1x.comp_4799()));
                  ScreenMouseEvents.allowMouseRelease(var1).register((AllowMouseRelease)(var0x, var1x) -> !release());
                  ScreenMouseEvents.allowMouseScroll(var1).register((AllowMouseScroll)(var0x, var1x, var3x, var5, var7) -> !scroll(var1x, var3x, var7));
               }
            }
         );
   }

   static {
      EQ = new float[3];
      SEEK = new float[4];
      VOL = new float[4];
      BTN = new float[4][4];
      dragging = -1;
   }
}
