package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.HudEditorScreen;
import dev.nebulamusicmusic.gui.NebulaHubScreen;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.gui.UiSounds;
import dev.nebulamusicmusic.gui.theme.DimensionUiFrames;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.Track;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_433;

public final class NebulaBadge {
   public static final float[] BOX = new float[4];
   private static final float[] EQ = new float[]{0.35F, 0.72F, 0.48F};
   private static final float[] TEMP_RECT = new float[5];
   private static float hoverAnim;
   private static float lastRadius = 8.5F;
   private static float cachedFontSize = -1.0F;
   private static float cachedTextW = 11.0F;
   private static boolean lastMcFont;
   private static long lastPauseOverlayFrame = -1L;

   private NebulaBadge() {
   }

   public static void render(class_332 var0, NebulaConfig var1, boolean var2, double var3, double var5) {
      if (var0 != null && var1 != null && var1.nebulaBadgeEnabled) {
         class_310 var7 = class_310.method_1551();
         if (!var2 && var7 != null && var7.field_1755 instanceof NebulaHubScreen) {
            computeAnchorRect(var1, var0.method_51421(), var0.method_51443(), TEMP_RECT);
            BOX[0] = TEMP_RECT[0];
            BOX[1] = TEMP_RECT[1];
            BOX[2] = TEMP_RECT[2];
            BOX[3] = TEMP_RECT[3];
            lastRadius = TEMP_RECT[4];
         } else {
            int var8 = var0.method_51421();
            int var9 = var0.method_51443();
            computeAnchorRect(var1, var8, var9, TEMP_RECT);
            float var10 = TEMP_RECT[0];
            float var11 = TEMP_RECT[1];
            float var12 = TEMP_RECT[2];
            float var13 = TEMP_RECT[3];
            float var14 = TEMP_RECT[4];
            BOX[0] = var10;
            BOX[1] = var11;
            BOX[2] = var12;
            BOX[3] = var13;
            lastRadius = var14;
            boolean var15 = var2 || var7 != null && (var7.field_1755 instanceof class_408 || var7.field_1755 instanceof class_433);
            boolean var16 = var15 && Ui.inside(var3, var5, var10 - 3.0F, var11 - 3.0F, var12 + 6.0F, var13 + 6.0F);
            hoverAnim = Anim.approach(hoverAnim, var16 ? 1.0F : 0.0F, 14.0F);
            drawBadgeShell(var0, var1, var10, var11, var12, var13, var14, hoverAnim, 1.0F);
            drawBadgeContent(var0, var10, var11, var12, var13, 1.0F, hoverAnim);
         }
      } else {
         clearBox();
      }
   }

   public static void renderPauseOverlay(class_332 var0, int var1, int var2) {
      NebulaConfig var3 = ConfigManager.get();
      if (var0 != null && var3 != null && var3.enabled && var3.nebulaBadgeEnabled && !Hud.hideForScreenshot) {
         class_310 var4 = class_310.method_1551();
         if (var4 != null && var4.field_1687 != null && var4.field_1755 instanceof class_433) {
            Anim.frame();
            if (Anim.frameId() != lastPauseOverlayFrame) {
               lastPauseOverlayFrame = Anim.frameId();
               render(var0, var3, false, var1, var2);
            }
         }
      }
   }

   public static boolean handleClick(double var0, double var2, int var4) {
      if (var4 != 0) {
         return false;
      }

      NebulaConfig var5 = ConfigManager.get();
      if (var5 != null && var5.enabled && var5.nebulaBadgeEnabled) {
         class_310 var6 = class_310.method_1551();
         if (var6 == null || var6.field_1755 instanceof HudEditorScreen || var6.field_1755 instanceof NebulaHubScreen) {
            return false;
         }

         if (!(var6.field_1755 instanceof class_408) && !(var6.field_1755 instanceof class_433)) {
            return false;
         }

         if (!(BOX[2] <= 1.0F) && !(BOX[3] <= 1.0F)) {
            if (!Ui.inside(var0, var2, BOX[0] - 3.0F, BOX[1] - 3.0F, BOX[2] + 6.0F, BOX[3] + 6.0F)) {
               return false;
            }

            UiSounds.play(UiSounds.CLICK, 1.08F);
            var6.method_1507(new NebulaHubScreen());

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void getMorphAnchor(int var0, int var1, float[] var2) {
      NebulaConfig var3 = ConfigManager.get();
      if (BOX[2] > 1.0F && BOX[3] > 1.0F && var3 != null && var3.nebulaBadgeEnabled) {
         var2[0] = BOX[0];
         var2[1] = BOX[1];
         var2[2] = BOX[2];
         var2[3] = BOX[3];
         var2[4] = lastRadius;
      } else {
         computeAnchorRect(var3, var0, var1, var2);
      }
   }

   public static void drawBadgeContent(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      if (!(var5 <= 0.02F)) {
         NebulaConfig var7 = ConfigManager.get();
         float var8 = badgeScale(var7);
         String var9 = ExtraHud.font();
         boolean var10 = "minecraft".equals(var9);
         float var11 = (var10 ? 7.0F : 7.3F) * var8;
         measureText(var11, var10);
         UiTheme var12 = ThemeRenderer.getTheme();
         boolean var13 = var12 == UiTheme.TERMINAL;
         int var14 = ThemeRenderer.getAccent();
         int var15 = Col.lerp(ThemeRenderer.getTextPrimary(), var14, var6 * 0.45F);
         if (var13) {
            var15 = Col.lerp(var14, ThemeRenderer.getTextPrimary(), 0.25F + var6 * 0.35F);
         }

         float var16 = 6.2F * var8;
         float var17 = var1 + var16;
         float var18 = var2 + (var4 - var11) * 0.5F - (var10 ? 0.0F : 0.25F * var8);
         Gfx.text(var0, "NB", Ui.FB, var17, var18, var11, Col.alpha(var15, var5));
         MediaManager var19 = MediaManager.get();
         Track var20 = var19.track();
         boolean var21 = var19.isPlaybackReady() || var20 != null && var20.playing;
         boolean var22 = var19.isBuffering();
         float var23 = var1 + var3 - 6.0F * var8;
         float var24 = var2 + var4 * 0.5F;
         if (var21) {
            double var25 = Anim.seconds();
            float var27 = 1.45F * var8;
            float var28 = 1.15F * var8;
            float var29 = 7.4F * var8;
            float var30 = var23 - (var27 * 3.0F + var28 * 2.0F);
            int var31 = ThemeRenderer.getAccentSecondary();

            for (int var32 = 0; var32 < 3; var32++) {
               float var33 = 0.28F + 0.52F * (float)(0.5 + 0.5 * Math.sin(var25 * (4.6 + var32 * 1.9) + var32 * 1.25));
               EQ[var32] = Anim.approach(EQ[var32], Math.min(1.0F, var33), 15.0F);
               float var34 = Math.max(2.0F * var8, EQ[var32] * var29);
               int var35 = Col.lerp(var14, var31, var32 * 0.4F);
               Gfx.round(var0, var30 + var32 * (var27 + var28), var24 - var34 * 0.5F, var27, var34, ExtraHud.rad(var27 * 0.5F), Col.alpha(var35, var5 * 0.95F));
            }
         } else {
            float var36 = (var22 ? 2.1F : 1.75F) * var8;
            float var26 = var22 ? 0.55F + 0.45F * (float)Math.sin(Anim.seconds() * 5.2) : 1.0F;
            int var37 = var22 ? -278748 : (var20 != null ? var14 : ThemeRenderer.getTextMuted());
            float var38 = var23 - var36 - 1.0F * var8;
            if (var22 || var20 != null) {
               Gfx.circle(var0, var38, var24, var36 * 1.55F, Col.alpha(var37, var5 * 0.22F * var26));
            }

            Gfx.circle(var0, var38, var24, var36, Col.alpha(var37, var5 * (var20 != null ? 0.95F : 0.65F) * var26));
         }
      }
   }

   private static void drawBadgeShell(class_332 var0, NebulaConfig var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      if (var1 != null && DimensionUiFrames.isThemed(var1.extraHubFrame())) {
         int var18 = var7 > 0.02F ? Col.lerp(0, DimensionUiFrames.secondaryColor(var1.extraHubFrame()), var7) : 0;
         DimensionUiFrames.drawFramedBox(var0, var1.extraHubFrame(), var2, var3, var4, var5, var6, badgeScale(var1), var8, var18, ExtraHud.round(), false);
      } else {
         UiTheme var9 = ThemeRenderer.getTheme();
         boolean var10 = ExtraHud.round();
         boolean var11 = Gfx.isUltraPerf();
         float var12 = badgeScale(var1);
         int var13 = ThemeRenderer.getAccent();
         boolean var14 = var9 == UiTheme.RE_GLASS || var9 == UiTheme.FOX_GLASS;
         if (!var10) {
            int var20 = var14 ? ThemeRenderer.getPanelBg() : Col.alpha(var9.panelBg, 0.92F);
            Gfx.rect(var0, var2, var3, var4, var5, Col.alpha(var20, var8));
            Gfx.roundOutline(var0, var2, var3, var4, var5, 0.0F, 0.75F, Col.alpha(Col.lerp(ThemeRenderer.getBorder(), var13, var7 * 0.7F), var8));
         } else if (var14) {
            if (var11) {
               Gfx.round(var0, var2, var3, var4, var5, var6, Col.alpha(ThemeRenderer.getPanelBg(), var8));
               Gfx.roundOutline(var0, var2, var3, var4, var5, var6, 0.85F, Col.alpha(Col.lerp(ThemeRenderer.getBorder(), var13, var7 * 0.65F), var8));
            } else {
               if (var7 > 0.03F) {
                  Gfx.glow(var0, var2, var3, var4, var5, var6, 3.0F * var12, Col.alpha(var13, var8 * 0.24F * var7));
               }

               Gfx.roundGradient(
                  var0, var2, var3, var4, var5, var6, Col.alpha(ThemeRenderer.getReGlassPanelTop(), var8), Col.alpha(ThemeRenderer.getReGlassPanelBot(), var8)
               );
               float var19 = Math.min(var5 * 0.45F, 7.5F * var12);
               Gfx.roundGradient(
                  var0,
                  var2 + 0.9F,
                  var3 + 0.7F,
                  var4 - 1.8F,
                  var19,
                  Math.max(2.0F, var6 - 1.0F),
                  Col.alpha(ThemeRenderer.isReGlassLight() ? 1023410175 : 687865855, var8),
                  16777215
               );
               int var16 = Col.lerp(ThemeRenderer.getReGlassRimTL(), var13, var7 * 0.55F);
               int var17 = Col.lerp(ThemeRenderer.getReGlassRimTR(), var13, var7 * 0.65F);
               Gfx.roundOutlineSpecular(
                  var0,
                  var2,
                  var3,
                  var4,
                  var5,
                  var6,
                  0.95F,
                  Col.alpha(var16, var8),
                  Col.alpha(var17, var8),
                  Col.alpha(ThemeRenderer.getReGlassRimBL(), var8),
                  Col.alpha(ThemeRenderer.getReGlassRimBR(), var8)
               );
            }
         } else if (var9 == UiTheme.TERMINAL) {
            Gfx.round(var0, var2, var3, var4, var5, var6, Col.alpha(var9.panelBg, var8 * 0.95F));
            int var15 = Col.lerp(ThemeRenderer.getBorder(), var13, 0.35F + var7 * 0.65F);
            Gfx.roundOutline(var0, var2, var3, var4, var5, var6, 0.85F, Col.alpha(var15, var8));
         } else {
            if (!var11 && var7 > 0.03F) {
               Gfx.glow(var0, var2, var3, var4, var5, var6, 3.0F * var12, Col.alpha(var13, var8 * 0.25F * var7));
            }

            Gfx.roundGradient(var0, var2, var3, var4, var5, var6, Col.alpha(var9.panelBg, var8 * 0.95F), Col.alpha(var9.panelBgBottom, var8 * 0.97F));
            Gfx.roundOutline(var0, var2, var3, var4, var5, var6, 0.8F, Col.alpha(Col.lerp(var9.borderNormal, var13, var7 * 0.7F), var8 * 0.9F));
         }
      }
   }

   private static void computeAnchorRect(NebulaConfig var0, int var1, int var2, float[] var3) {
      float var4 = badgeScale(var0);
      String var5 = ExtraHud.font();
      boolean var6 = "minecraft".equals(var5);
      float var7 = (var6 ? 7.0F : 7.3F) * var4;
      measureText(var7, var6);
      float var8 = 10.5F * var4;
      float var9 = Math.max(34.0F * var4, cachedTextW + 15.0F * var4 + var8);
      float var10 = 17.5F * var4;
      UiTheme var11 = ThemeRenderer.getTheme();
      float var12 = ExtraHud.rad(var11 == UiTheme.TERMINAL ? 2.8F * var4 : var10 * 0.5F);
      float var13 = Math.max(40.0F, var1);
      float var14 = Math.max(40.0F, var2);
      if (var0 != null && var0.nebulaBadgeX >= 0.0F && var0.nebulaBadgeY >= 0.0F) {
         float var21 = Math.max(2.0F, Math.min(var13 - var9 - 2.0F, var0.nebulaBadgeX * var13));
         float var22 = Math.max(2.0F, Math.min(var14 - var10 - 2.0F, var0.nebulaBadgeY * var14));
         var3[0] = var21;
         var3[1] = var22;
         var3[2] = var9;
         var3[3] = var10;
         var3[4] = var12;
      } else {
         NebulaConfig.NebulaBadgeCorner var15 = var0 != null && var0.nebulaBadgeCorner != null ? var0.nebulaBadgeCorner : NebulaConfig.NebulaBadgeCorner.TOP_LEFT;
         float var16;
         float var17;
         switch (var15) {
            case TOP_RIGHT:
               var16 = var13 - var9 - 6.0F;
               var17 = 6.0F;
               break;
            case BOTTOM_LEFT:
               var16 = 8.0F;
               var17 = var14 - var10 - 28.0F;
               break;
            case BOTTOM_RIGHT:
               var16 = var13 - var9 - 8.0F;
               var17 = var14 - var10 - 46.0F;
               break;
            default:
               var16 = 6.0F;
               var17 = 6.0F;
         }

         if (TopBar.lastW > 1.0F
            && TopBar.lastH > 1.0F
            && overlaps(var16, var17, var9, var10, TopBar.lastX - 4.0F, TopBar.lastY - 2.0F, TopBar.lastW + 8.0F, TopBar.lastH + 6.0F)
            && (var15 == NebulaConfig.NebulaBadgeCorner.TOP_LEFT || var15 == NebulaConfig.NebulaBadgeCorner.TOP_RIGHT)) {
            var17 = Math.min(var14 - var10 - 4.0F, TopBar.lastY + TopBar.lastH + 4.0F);
         }

         if (var0 != null) {
            for (int var18 = 2; var18 < 3; var18++) {
               float[] var19 = ExtraHud.BOX[var18];
               if (!(var19[2] <= 1.0F)
                  && !(var19[3] <= 1.0F)
                  && (var18 != 2 || var0.hudPlayer)
                  && overlaps(var16, var17, var9, var10, var19[0] - 2.0F, var19[1] - 2.0F, var19[2] + 4.0F, var19[3] + 4.0F)) {
                  if (var15 == NebulaConfig.NebulaBadgeCorner.TOP_LEFT) {
                     float var20 = var19[0] + var19[2] + 5.0F;
                     if (var20 + var9 < var13 * 0.42F) {
                        var16 = var20;
                     } else {
                        var17 = var19[1] + var19[3] + 4.0F;
                     }
                  } else if (var15 == NebulaConfig.NebulaBadgeCorner.TOP_RIGHT) {
                     float var23 = var19[0] - var9 - 5.0F;
                     if (var23 > var13 * 0.58F) {
                        var16 = var23;
                     } else {
                        var17 = var19[1] + var19[3] + 4.0F;
                     }
                  } else {
                     var17 = Math.max(4.0F, var19[1] - var10 - 4.0F);
                  }
               }
            }
         }

         var3[0] = Math.max(2.0F, Math.min(var13 - var9 - 2.0F, var16));
         var3[1] = Math.max(2.0F, Math.min(var14 - var10 - 2.0F, var17));
         var3[2] = var9;
         var3[3] = var10;
         var3[4] = var12;
      }
   }

   private static boolean overlaps(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      return var0 < var4 + var6 && var0 + var2 > var4 && var1 < var5 + var7 && var1 + var3 > var5;
   }

   private static float badgeScale(NebulaConfig var0) {
      return var0 != null && !Float.isNaN(var0.extraHudScale) && !(var0.extraHudScale <= 0.0F) ? Math.max(0.85F, Math.min(1.45F, var0.extraHudScale)) : 1.0F;
   }

   private static void measureText(float var0, boolean var1) {
      if (Math.abs(var0 - cachedFontSize) > 1.0E-4F || var1 != lastMcFont) {
         cachedFontSize = var0;
         lastMcFont = var1;
         cachedTextW = Gfx.textWidth("NB", Ui.FB, var0);
      }
   }

   private static void clearBox() {
      BOX[0] = 0.0F;
      BOX[1] = 0.0F;
      BOX[2] = 0.0F;
      BOX[3] = 0.0F;
   }
}
