package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class HotbarStyle {
   private static float selX = Float.NaN;

   private HotbarStyle() {
   }

   private static void drawBar(class_332 var0, float var1, float var2, float var3, float var4, int var5, UiTheme var6) {
      if (var5 != 0) {
         int var8 = -671088640 | var5 & 16777215;
         Gfx.round(var0, var1, var2, var3, var4, 5.5F, var8);
      } else {
         boolean var7 = Gfx.isUltraPerf();
         if (var6 != UiTheme.RE_GLASS && var6 != UiTheme.FOX_GLASS) {
            if (var6 == UiTheme.MINIMALIST_LITE) {
               Gfx.round(var0, var1, var2, var3, var4, 3.5F, Col.alpha(var6.panelBg, 0.9F));
               Gfx.roundOutline(var0, var1, var2, var3, var4, 3.5F, 0.65F, Col.alpha(var6.borderNormal, 0.7F));
            } else {
               Gfx.round(var0, var1, var2, var3, var4, 5.5F, Col.alpha(var6.panelBg, 0.9F));
               Gfx.roundOutline(var0, var1, var2, var3, var4, 5.5F, 0.6F, Col.alpha(var6.borderNormal, 0.55F));
            }
         } else {
            if (var7) {
               Gfx.round(var0, var1, var2, var3, var4, 6.5F, ThemeRenderer.getPanelBg());
               Gfx.roundOutline(var0, var1, var2, var3, var4, 6.5F, 0.8F, ThemeRenderer.getBorder());
            } else {
               Gfx.roundGradient(var0, var1, var2, var3, var4, 6.5F, ThemeRenderer.getReGlassPanelTop(), ThemeRenderer.getReGlassPanelBot());
               Gfx.roundGradient(
                  var0,
                  var1 + 1.0F,
                  var2 + 0.7F,
                  var3 - 2.0F,
                  Math.min(var4 * 0.42F, 9.0F),
                  5.5F,
                  ThemeRenderer.isReGlassLight() ? 989855743 : 620756991,
                  16777215
               );
               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  6.5F,
                  0.9F,
                  ThemeRenderer.getReGlassRimTL(),
                  ThemeRenderer.getReGlassRimTR(),
                  ThemeRenderer.getReGlassRimBL(),
                  ThemeRenderer.getReGlassRimBR()
               );
            }
         }
      }
   }

   public static boolean draw(class_332 var0, class_2960 var1, int var2, int var3, int var4, int var5) {
      NebulaConfig var6 = ConfigManager.get();
      if (var6.enabled && var6.customHotbar && "minecraft".equals(var1.method_12836())) {
         String var7 = var1.method_12832();
         UiTheme var8 = ThemeRenderer.getTheme();
         int var9 = var6.hotbarColor;
         int var10 = var9 != 0 ? var9 | 0xFF000000 : ThemeRenderer.getAccent() | 0xFF000000;
         int var11 = var6.hotbarBarColor;
         switch (var7) {
            case "hud/hotbar":
               drawBar(var0, var2, var3, var4, var5, var11, var8);
               return true;
            case "hud/hotbar_selection":
               float var19 = var2 + 3.0F;
               float var20 = var3 + 3.0F;
               float var16 = 18.0F;
               boolean var17 = var8 == UiTheme.RE_GLASS || var8 == UiTheme.FOX_GLASS;
               float var18 = var17 ? 4.0F : (var8 == UiTheme.MINIMALIST_LITE ? 2.0F : 3.0F);
               Gfx.round(var0, var19, var20, var16, var16, var18, Col.alpha(var10, var17 ? 0.28F : 0.22F));
               if (var17 && !Gfx.isUltraPerf()) {
                  Gfx.roundOutlineSpecular(
                     var0,
                     var19,
                     var20,
                     var16,
                     var16,
                     var18,
                     1.0F,
                     ThemeRenderer.getReGlassCardRimTL(true),
                     Col.alpha(var10, 0.95F),
                     Col.alpha(ThemeRenderer.getAccentSecondary(), 0.65F),
                     Col.alpha(var10, 0.45F)
                  );
               } else {
                  Gfx.roundOutline(var0, var19, var20, var16, var16, var18, 1.0F, Col.alpha(var10, 0.95F));
               }

               return true;
            case "hud/hotbar_offhand_left":
            case "hud/hotbar_offhand_right":
               float var14 = var7.endsWith("left") ? var2 : var2 + var4 - 22;
               float var15 = var3 + 1.0F;
               drawBar(var0, var14, var15 - 1.0F, 22.0F, 22.0F, var11, var8);
               return true;
            default:
               return false;
         }
      } else {
         return false;
      }
   }
}
