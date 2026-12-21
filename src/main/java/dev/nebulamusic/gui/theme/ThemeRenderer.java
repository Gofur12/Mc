package dev.nebulamusicmusic.gui.theme;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.Icons;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Col;
import java.util.Locale;
import net.minecraft.class_332;

public final class ThemeRenderer {
   public static final String DEFAULT_TINT_HEX = "#0F172A";
   public static final float DEFAULT_GLASS_ALPHA = 0.55F;
   public static final String DEFAULT_ACCENT_HEX = "#38BDF8";
   public static final float DEFAULT_ACCENT_ALPHA = 0.78F;
   public static final boolean DEFAULT_SYNC_ACCENT = true;
   public static final ThemeRenderer.ReGlassPreset[] RE_GLASS_PRESETS = new ThemeRenderer.ReGlassPreset[]{
      new ThemeRenderer.ReGlassPreset("obsidian_clear", "Obsidian Clear", "#0F172A", 0.55F, "#38BDF8", 0.78F, true),
      new ThemeRenderer.ReGlassPreset("cyber_cyan", "Cyber Cyan", "#062B38", 0.52F, "#22D3EE", 0.85F, false),
      new ThemeRenderer.ReGlassPreset("sakura_pink", "Sakura Pink", "#3B0F26", 0.54F, "#F472B6", 0.82F, false),
      new ThemeRenderer.ReGlassPreset("emerald_mint", "Emerald Mint", "#072E24", 0.54F, "#34D399", 0.82F, false),
      new ThemeRenderer.ReGlassPreset("royal_violet", "Royal Violet", "#231142", 0.56F, "#A78BFA", 0.84F, false),
      new ThemeRenderer.ReGlassPreset("amber_gold", "Amber Gold", "#2D1C08", 0.55F, "#FBBF24", 0.84F, false),
      new ThemeRenderer.ReGlassPreset("pure_frost", "Pure Frost", "#F1F5F9", 0.62F, "#0EA5E9", 0.88F, false)
   };
   private static final int BLACK = -16777216;
   private static final int WHITE = -1;
   private static final int DARK_TEXT = -16052457;
   private static final int LIGHT_SURFACE_TEXT_PRIMARY = -15788246;
   private static final int LIGHT_SURFACE_TEXT_MUTED = -12102295;
   private static final int DARK_SURFACE_TEXT_PRIMARY = -460036;
   private static final int DARK_SURFACE_TEXT_MUTED = -3418655;
   private static final int LG_DANGER_TOP = 1492075588;
   private static final int LG_DANGER_BOT = 1018764316;
   private static final int LG_DANGER_HOV_TOP = 2096055364;
   private static final int LG_DANGER_HOV_BOT = 1524377126;
   private static final int LG_DANGER_RIM_TL = -855638017;
   private static final int LG_DANGER_RIM_TR = 2029823397;
   private static final int TERM_INPUT_BG = -335345659;
   private static final int TERM_SUB_PANEL_BG = -738064892;
   private static final int TERM_SURFACE_BG = -435743987;
   private static final int TERM_SURFACE_HOV = -301194729;
   private static final int TERM_SURFACE_ALT = -435611375;
   private static final int TERM_ROW_ACT_TOP = -301258214;
   private static final int TERM_ROW_ACT_BOT = -301524207;
   private static final int TERM_DARK_TEXT = -16575990;
   private static final int TERM_DIVIDER = 975372168;
   private static final int TERM_TRACK_BG = 908263304;
   private static final int TERM_DANGER_BG = -668333297;
   private static final int TERM_DANGER_HOV = -293988060;
   private static final int TERM_DANGER_BORDER = -855683731;
   private static boolean cacheInitialized = false;
   private static String cachedRawTintStr = null;
   private static String cachedRawAccStr = null;
   private static int cachedRawGlassBits = 0;
   private static int cachedRawAccBits = 0;
   private static int cachedKeyTint = -1;
   private static int cachedKeyAlpha = -1;
   private static int cachedKeyAccent = -1;
   private static int cachedKeyAccentAlpha = -1;
   private static boolean cachedKeySync = true;
   private static boolean cachedKeyFox = false;
   private static int cTintRgb = 988970;
   private static float cGlassAlpha = 0.55F;
   private static float cAccentAlpha = 0.78F;
   private static int cAccentRgb = 3718648;
   private static boolean cLightSurface = false;
   private static int cAccentPrimary = -13058568;
   private static int cAccentSecondary = -8530948;
   private static int cOnAccentText = -16117989;
   private static int cTextPrimary = -460036;
   private static int cTextMuted = -3418655;
   private static int cSpecularRim = -952582664;
   private static int cGlowColor = 607698424;
   private static int cPanelTop = -1945168086;
   private static int cPanelBot = -1559687654;
   private static int cCardTop = 1645946427;
   private static int cCardBot = 1376852267;
   private static int cCardHovTop = -2111556530;
   private static int cCardHovBot = 1847075896;
   private static int cBorderNormal = -939524097;
   private static int cBorderHover = -1;
   private static int cRimTL = -757533953;
   private static int cRimTR = -1724334600;
   private static int cRimBL = 1480113656;
   private static int cRimBR = 574143992;
   private static int cCardRimTL = -1193085697;
   private static int cCardRimTR = 2050539000;
   private static int cCardRimTLHov = -251658241;
   private static int cCardRimTRHov = -1204240904;
   private static int cSheenTop = 553648127;
   private static int cLipLeft = 1023410175;
   private static int cLipRight = 372817400;
   private static int cContTop = 1008412219;
   private static int cContBot = 739318059;
   private static int cRowTop = 1277045568;
   private static int cRowBot = 940776492;
   private static int cRowHovTop = 1747532374;
   private static int cRowHovBot = 1343956538;
   private static int cRowActTop = -2010879852;
   private static int cRowActBot = 1779845227;
   private static int cSurfaceBg = 975055163;
   private static int cSurfaceHoverBg = 1412317019;
   private static int cSurfaceAltBg = 1143222856;
   private static int cSubPanelBg = 1913196317;
   private static int cInputBg = 1712001568;
   private static int cTrackBg = 956301311;
   private static int cDivider = 809025016;
   private static int cPillIdleBg = 1209936187;
   private static int cPillHoverBg = 1781415771;
   private static int cPillActBg = -667369992;
   private static int cPillActHoverBg = -329200390;
   private static int cCapsuleTop = -1475406038;
   private static int cCapsuleBot = -1173811686;
   private static int cNotchTop = -1274079446;
   private static int cNotchBot = -972485094;

   private ThemeRenderer() {
   }

   public static UiTheme getTheme() {
      NebulaConfig var0 = ConfigManager.get();
      return var0 != null && var0.uiTheme != null ? var0.uiTheme : UiTheme.RE_GLASS;
   }

   public static boolean isReGlass() {
      return getTheme() == UiTheme.RE_GLASS;
   }

   public static boolean isFoxGlass() {
      return getTheme() == UiTheme.FOX_GLASS;
   }

   public static boolean isGlassTheme() {
      UiTheme var0 = getTheme();
      return var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS;
   }

   @Deprecated
   public static boolean isLiquidGlass() {
      return isGlassTheme();
   }

   public static boolean isTerminal() {
      return getTheme() == UiTheme.TERMINAL;
   }

   public static boolean isFrostedCyan() {
      return getTheme() == UiTheme.FROSTED_CYAN;
   }

   public static boolean isReGlassLight() {
      ensureReGlassCache();
      return !isFoxGlass() && isReGlass() && cLightSurface;
   }

   public static float radius(float var0, float var1) {
      return isTerminal() ? var1 : var0;
   }

   public static String normalizeHex(String var0, String var1) {
      String var2 = var1 != null && isValidHex(var1) ? "#" + stripHash(var1).toUpperCase(Locale.ROOT) : "#0F172A";
      if (var0 == null) {
         return var2;
      }

      String var3 = stripHash(var0);
      if (var3.length() == 8 && isHexDigits(var3)) {
         var3 = var3.substring(2);
      }

      return var3.length() == 6 && isHexDigits(var3) ? "#" + var3.toUpperCase(Locale.ROOT) : var2;
   }

   public static boolean isValidHex(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = stripHash(var0);
      return var1.length() == 6 && isHexDigits(var1);
   }

   private static String stripHash(String var0) {
      String var1 = var0.trim();
      if (var1.startsWith("#")) {
         var1 = var1.substring(1).trim();
      }

      return var1;
   }

   private static boolean isHexDigits(String var0) {
      for (int var1 = 0; var1 < var0.length(); var1++) {
         char var2 = var0.charAt(var1);
         boolean var3 = var2 >= '0' && var2 <= '9' || var2 >= 'a' && var2 <= 'f' || var2 >= 'A' && var2 <= 'F';
         if (!var3) {
            return false;
         }
      }

      return true;
   }

   public static int parseRgb(String var0, int var1) {
      if (var0 == null) {
         return var1 & 16777215;
      }

      String var2 = stripHash(var0);
      if (var2.length() == 8) {
         var2 = var2.substring(2);
      }

      if (var2.length() == 6 && isHexDigits(var2)) {
         try {
            return Integer.parseInt(var2, 16) & 16777215;
         } catch (NumberFormatException var4) {
            return var1 & 16777215;
         }
      } else {
         return var1 & 16777215;
      }
   }

   public static String formatHex(int var0) {
      return String.format(Locale.ROOT, "#%06X", var0 & 16777215);
   }

   public static float relativeLuminance(int var0) {
      float var1 = linearChannel(var0 >> 16 & 0xFF);
      float var2 = linearChannel(var0 >> 8 & 0xFF);
      float var3 = linearChannel(var0 & 0xFF);
      return 0.2126F * var1 + 0.7152F * var2 + 0.0722F * var3;
   }

   private static float linearChannel(int var0) {
      float var1 = var0 / 255.0F;
      return var1 <= 0.04045F ? var1 / 12.92F : (float)Math.pow((var1 + 0.055F) / 1.055F, 2.4);
   }

   public static int deriveSyncedAccentRgb(int var0) {
      int var1 = var0 >> 16 & 0xFF;
      int var2 = var0 >> 8 & 0xFF;
      int var3 = var0 & 0xFF;
      float[] var4 = Col.toHsv(0xFF000000 | var0 & 16777215);
      float var5 = var4[0];
      float var6 = var4[1];
      float var7 = var4[2];
      if (var6 < 0.14F) {
         return var7 > 0.65F ? 959977 : 3718648;
      }

      if (var1 <= 24 && var2 <= 32 && var3 >= 34 && var3 <= 56) {
         return 3718648;
      }

      float var8;
      float var9;
      if (var7 > 0.72F) {
         var8 = Math.max(0.68F, var6);
         var9 = 0.8F;
      } else {
         var8 = Math.min(0.88F, Math.max(0.58F, var6 * 0.92F));
         var9 = 0.96F;
      }

      return Col.hsv(var5, var8, var9) & 16777215;
   }

   public static void syncReGlassCache() {
      cacheInitialized = false;
      ensureReGlassCache();
   }

   private static void ensureReGlassCache() {
      boolean var0 = isFoxGlass();
      NebulaConfig var1 = ConfigManager.get();
      String var2 = var0 ? "#09111E" : (var1 != null ? var1.reGlassTintHex : "#0F172A");
      float var3 = var0 ? 0.38F : (var1 != null ? var1.reGlassAlpha : 0.55F);
      String var4 = var0 ? "#FF6B1A" : (var1 != null ? var1.reGlassAccentHex : "#38BDF8");
      float var5 = var0 ? 0.92F : (var1 != null ? var1.reGlassAccentAlpha : 0.78F);
      boolean var6 = !var0 && (var1 == null || var1.reGlassSyncAccent);
      int var7 = Float.floatToRawIntBits(var3);
      int var8 = Float.floatToRawIntBits(var5);
      if (!cacheInitialized
         || var0 != cachedKeyFox
         || var6 != cachedKeySync
         || var7 != cachedRawGlassBits
         || var8 != cachedRawAccBits
         || var2 != cachedRawTintStr && (var2 == null || !var2.equals(cachedRawTintStr))
         || var4 != cachedRawAccStr && (var4 == null || !var4.equals(cachedRawAccStr))) {
         int var9 = var0 ? 594206 : parseRgb(var2, 988970);
         float var10 = var0 ? 0.38F : clampf(!Float.isNaN(var3) && !(var3 <= 0.0F) ? var3 : 0.55F, 0.1F, 0.9F);
         int var11 = var0 ? 16739098 : parseRgb(var4, 3718648);
         float var12 = var0 ? 0.92F : clampf(!Float.isNaN(var5) && !(var5 <= 0.0F) ? var5 : 0.78F, 0.1F, 1.0F);
         cachedRawTintStr = var2;
         cachedRawAccStr = var4;
         cachedRawGlassBits = var7;
         cachedRawAccBits = var8;
         int var13 = Math.round(var10 * 1000.0F);
         int var14 = Math.round(var12 * 1000.0F);
         if (!cacheInitialized
            || var0 != cachedKeyFox
            || var9 != cachedKeyTint
            || var13 != cachedKeyAlpha
            || var11 != cachedKeyAccent
            || var14 != cachedKeyAccentAlpha
            || var6 != cachedKeySync) {
            cacheInitialized = true;
            cachedKeyFox = var0;
            cachedKeyTint = var9;
            cachedKeyAlpha = var13;
            cachedKeyAccent = var11;
            cachedKeyAccentAlpha = var14;
            cachedKeySync = var6;
            cTintRgb = var9;
            cGlassAlpha = var10;
            cAccentAlpha = var12;
            cAccentRgb = var6 ? deriveSyncedAccentRgb(var9) : var11;
            int var15 = 0xFF000000 | cTintRgb;
            int var16 = 0xFF000000 | cAccentRgb;
            float var17 = relativeLuminance(cTintRgb);
            float var18 = relativeLuminance(cAccentRgb);
            cLightSurface = !var0 && var17 > 0.42F && var10 >= 0.35F;
            if (var0) {
               cAccentPrimary = -38118;
               cAccentSecondary = -460036;
               cOnAccentText = -16117989;
               cTextPrimary = -460036;
               cTextMuted = -3418655;
            } else {
               cAccentPrimary = var16;
               cAccentSecondary = var18 > 0.72F ? Col.darken(var16, 0.18F) : Col.brighten(var16, 0.24F);
               cOnAccentText = var18 > 0.56F ? -16117989 : -1;
               cTextPrimary = cLightSurface ? -15788246 : -460036;
               cTextMuted = cLightSurface ? -12102295 : -3418655;
            }

            int var19 = cLightSurface ? Col.lerp(var15, -1, 0.1F) & 16777215 : cTintRgb & 16777215;
            int var20 = (cLightSurface ? Col.darken(var15, 0.08F) : Col.darken(var15, 0.26F)) & 16777215;
            cPanelTop = withAlphaFloat(var19, var10);
            cPanelBot = withAlphaFloat(var20, clampf(var10 + 0.09F, 0.14F, 0.94F));
            int var21 = cLightSurface ? Col.lerp(var15, -1, 0.28F) : Col.lerp(var15, -1, 0.08F);
            int var22 = cLightSurface ? Col.darken(var21, 0.06F) : Col.darken(var15, 0.16F);
            int var23 = cLightSurface ? Col.lerp(var15, -1, 0.46F) : Col.lerp(var21, var16, 0.14F);
            int var24 = cLightSurface ? Col.darken(var23, 0.05F) : Col.lerp(var22, -1, 0.08F);
            float var25 = clampf(var10 * 0.68F + 0.08F, 0.16F, 0.78F);
            float var26 = clampf(var10 * 0.58F + 0.06F, 0.13F, 0.7F);
            float var27 = clampf(var25 + 0.12F, 0.22F, 0.86F);
            float var28 = clampf(var26 + 0.1F, 0.18F, 0.8F);
            cCardTop = withAlphaFloat(var21, var25);
            cCardBot = withAlphaFloat(var22, var26);
            cCardHovTop = withAlphaFloat(var23, var27);
            cCardHovBot = withAlphaFloat(var24, var28);
            int var29 = cLightSurface ? Col.lerp(-1, var16, 0.36F) : Col.lerp(-1, var16, 0.28F);
            int var30 = Col.lerp(-1, var16, 0.62F);
            int var31 = cLightSurface ? Col.lerp(var16, -10193781, 0.45F) : Col.lerp(var16, -15788246, 0.3F);
            if (var0) {
               cRimTL = -285250790;
               cRimTR = -587662596;
               cRimBL = -1711314150;
               cRimBR = 2063137532;
               cCardRimTL = -822121702;
               cCardRimTR = -1191642372;
               cCardRimTLHov = -38118;
               cCardRimTRHov = -460036;
               cBorderNormal = -822121702;
               cBorderHover = -460036;
               cSpecularRim = -419468518;
               cGlowColor = 956263194;
               cSheenTop = 520093695;
               cLipLeft = -1996526822;
               cLipRight = 1928919804;
            } else {
               cRimTL = withAlphaFloat(var29, clampf(var12 * 0.96F, 0.1F, 0.98F));
               cRimTR = withAlphaFloat(var30, clampf(var12 * 0.72F, 0.08F, 0.86F));
               cRimBL = withAlphaFloat(var31, clampf(var12 * 0.42F, 0.05F, 0.58F));
               cRimBR = withAlphaFloat(var16, clampf(var12 * 0.18F, 0.02F, 0.3F));
               cCardRimTL = withAlphaFloat(var29, clampf(var12 * 0.78F, 0.1F, 0.88F));
               cCardRimTR = withAlphaFloat(var16, clampf(var12 * 0.56F, 0.08F, 0.72F));
               cCardRimTLHov = withAlphaFloat(-1, clampf(var12 * 0.95F, 0.18F, 0.98F));
               cCardRimTRHov = withAlphaFloat(var16, clampf(var12 * 0.84F, 0.14F, 0.94F));
               cBorderNormal = cRimTR;
               cBorderHover = cRimTL;
               cSpecularRim = withAlphaFloat(var16, clampf(var12 * 0.82F, 0.12F, 0.92F));
               cGlowColor = withAlphaFloat(var16, clampf(var12 * 0.24F, 0.06F, 0.34F));
               cSheenTop = withAlphaFloat(-1, cLightSurface ? 0.3F : 0.14F);
               cLipLeft = withAlphaFloat(var29, clampf(var12 * 0.42F, 0.08F, 0.56F));
               cLipRight = withAlphaFloat(var16, clampf(var12 * 0.16F, 0.04F, 0.24F));
            }

            cContTop = withAlphaFloat(var21, clampf(var10 * 0.54F, 0.12F, 0.64F));
            cContBot = withAlphaFloat(var22, clampf(var10 * 0.44F, 0.1F, 0.54F));
            cRowTop = cCardTop;
            cRowBot = cCardBot;
            cRowHovTop = cCardHovTop;
            cRowHovBot = cCardHovBot;
            int var32 = cLightSurface ? Col.lerp(var15, var16, 0.24F) : Col.lerp(var15, var16, 0.46F);
            int var33 = cLightSurface ? Col.lerp(var15, var16, 0.14F) : Col.lerp(Col.darken(var15, 0.16F), var16, 0.3F);
            cRowActTop = withAlphaFloat(var32, clampf(var10 * 0.78F + 0.16F, 0.3F, 0.88F));
            cRowActBot = withAlphaFloat(var33, clampf(var10 * 0.68F + 0.1F, 0.22F, 0.78F));
            cSurfaceBg = withAlphaFloat(cLightSurface ? Col.lerp(var15, -1, 0.35F) : Col.lerp(var15, -1, 0.11F), clampf(var10 * 0.65F + 0.08F, 0.18F, 0.76F));
            cSurfaceHoverBg = withAlphaFloat(cLightSurface ? -1 : Col.lerp(var15, var16, 0.22F), clampf(var10 * 0.75F + 0.16F, 0.28F, 0.88F));
            cSurfaceAltBg = withAlphaFloat(cLightSurface ? Col.darken(var15, 0.06F) : Col.lerp(var15, -1, 0.16F), clampf(var10 * 0.7F + 0.1F, 0.22F, 0.82F));
            cSubPanelBg = withAlphaFloat(cLightSurface ? Col.darken(var15, 0.08F) : Col.darken(var15, 0.28F), clampf(var10 * 0.82F + 0.1F, 0.2F, 0.84F));
            cInputBg = withAlphaFloat(cLightSurface ? -1 : Col.darken(var15, 0.24F), clampf(var10 * 0.85F + 0.12F, 0.24F, 0.88F));
            cTrackBg = cLightSurface ? 906958634 : 956301311;
            cDivider = cLightSurface ? 638523178 : withAlphaFloat(var16, clampf(var12 * 0.3F, 0.12F, 0.38F));
            cPillIdleBg = cSurfaceBg;
            cPillHoverBg = cSurfaceHoverBg;
            cPillActBg = withAlphaFloat(var16, clampf(Math.max(0.76F, var10 + 0.22F), 0.76F, 0.96F));
            cPillActHoverBg = withAlphaFloat(Col.brighten(var16, 0.14F), clampf(Math.max(0.84F, var10 + 0.28F), 0.84F, 0.98F));
            float var34 = clampf(var10 + 0.14F, 0.24F, 0.92F);
            float var35 = clampf(var10 + 0.22F, 0.3F, 0.95F);
            cCapsuleTop = withAlphaFloat(var19, var34);
            cCapsuleBot = withAlphaFloat(var20, var35);
            cNotchTop = withAlphaFloat(var19, clampf(var34 + 0.05F, 0.3F, 0.95F));
            cNotchBot = withAlphaFloat(var20, clampf(var35 + 0.04F, 0.34F, 0.96F));
         }
      }
   }

   private static float clampf(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static int withAlphaFloat(int var0, float var1) {
      int var2 = Math.max(0, Math.min(255, Math.round(var1 * 255.0F)));
      return var2 << 24 | var0 & 16777215;
   }

   public static void setTintRgb(int var0, int var1, int var2) {
      NebulaConfig var3 = ConfigManager.get();
      if (var3 != null) {
         int var4 = (Math.max(0, Math.min(255, var0)) & 0xFF) << 16 | (Math.max(0, Math.min(255, var1)) & 0xFF) << 8 | Math.max(0, Math.min(255, var2)) & 0xFF;
         var3.uiTheme = UiTheme.RE_GLASS;
         var3.reGlassTintHex = formatHex(var4);
         syncReGlassCache();
      }
   }

   public static void setAccentRgb(int var0, int var1, int var2) {
      NebulaConfig var3 = ConfigManager.get();
      if (var3 != null) {
         int var4 = (Math.max(0, Math.min(255, var0)) & 0xFF) << 16 | (Math.max(0, Math.min(255, var1)) & 0xFF) << 8 | Math.max(0, Math.min(255, var2)) & 0xFF;
         var3.uiTheme = UiTheme.RE_GLASS;
         var3.reGlassSyncAccent = false;
         var3.reGlassAccentHex = formatHex(var4);
         syncReGlassCache();
      }
   }

   public static void applyReGlassPreset(ThemeRenderer.ReGlassPreset var0) {
      NebulaConfig var1 = ConfigManager.get();
      if (var1 != null && var0 != null) {
         var1.uiTheme = UiTheme.RE_GLASS;
         var1.reGlassTintHex = var0.tintHex;
         var1.reGlassAlpha = var0.glassAlpha;
         var1.reGlassAccentHex = var0.accentHex;
         var1.reGlassAccentAlpha = var0.accentAlpha;
         var1.reGlassSyncAccent = var0.syncAccent;
         syncReGlassCache();
      }
   }

   public static void resetReGlassDefaults() {
      applyReGlassPreset(RE_GLASS_PRESETS[0]);
   }

   public static int getReGlassTintRgb() {
      ensureReGlassCache();
      return cTintRgb;
   }

   public static int getReGlassEffectiveAccentRgb() {
      ensureReGlassCache();
      return cAccentRgb;
   }

   public static int getReGlassAccentPrimary() {
      ensureReGlassCache();
      return cAccentPrimary;
   }

   public static int getReGlassTextPrimary() {
      ensureReGlassCache();
      return cTextPrimary;
   }

   public static int getReGlassTextMuted() {
      ensureReGlassCache();
      return cTextMuted;
   }

   public static int getReGlassPillText(boolean var0) {
      ensureReGlassCache();
      return var0 ? cOnAccentText : cTextPrimary;
   }

   public static int getReGlassPanelTop() {
      ensureReGlassCache();
      return cPanelTop;
   }

   public static int getReGlassPanelBot() {
      ensureReGlassCache();
      return cPanelBot;
   }

   public static int getReGlassRimTL() {
      ensureReGlassCache();
      return cRimTL;
   }

   public static int getReGlassRimTR() {
      ensureReGlassCache();
      return cRimTR;
   }

   public static int getReGlassRimBL() {
      ensureReGlassCache();
      return cRimBL;
   }

   public static int getReGlassRimBR() {
      ensureReGlassCache();
      return cRimBR;
   }

   public static int getReGlassCardRimTL(boolean var0) {
      ensureReGlassCache();
      return var0 ? cCardRimTLHov : cCardRimTL;
   }

   public static int getReGlassCardRimTR(boolean var0) {
      ensureReGlassCache();
      return var0 ? cCardRimTRHov : cCardRimTR;
   }

   public static int getReGlassCapsuleTop() {
      ensureReGlassCache();
      return cCapsuleTop;
   }

   public static int getReGlassCapsuleBot() {
      ensureReGlassCache();
      return cCapsuleBot;
   }

   public static int getReGlassNotchTop() {
      ensureReGlassCache();
      return cNotchTop;
   }

   public static int getReGlassNotchBot() {
      ensureReGlassCache();
      return cNotchBot;
   }

   public static int getReGlassRowActTop() {
      ensureReGlassCache();
      return cRowActTop;
   }

   public static int getReGlassRowActBot() {
      ensureReGlassCache();
      return cRowActBot;
   }

   public static int getAccent() {
      int nebulaAccent = NebulaThemeBridge.accent(0);
      if (nebulaAccent != 0) return nebulaAccent;
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cAccentPrimary;
      } else {
         return getTheme().accentPrimary;
      }
   }

   public static int getAccentSecondary() {
      int nebulaAccent2 = NebulaThemeBridge.accent2(0);
      if (nebulaAccent2 != 0) return nebulaAccent2;
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cAccentSecondary;
      } else {
         return getTheme().accentSecondary;
      }
   }

   public static int getPanelBg() {
      int nebulaBg = NebulaThemeBridge.bgTop(0);
      if (nebulaBg != 0) return nebulaBg;
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cPanelTop;
      } else {
         return getTheme().panelBg;
      }
   }

   public static int getPanelBgBottom() {
      int nebulaBg = NebulaThemeBridge.bgBottom(0);
      if (nebulaBg != 0) return nebulaBg;
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cPanelBot;
      } else {
         return getTheme().panelBgBottom;
      }
   }

   public static int getCardBg() {
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cCardTop;
      } else {
         return getTheme().cardBg;
      }
   }

   public static int getCardBgHover() {
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cCardHovTop;
      } else {
         return getTheme().cardBgHover;
      }
   }

   public static int getBorder() {
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cBorderNormal;
      } else {
         return getTheme().borderNormal;
      }
   }

   public static int getBorderHover() {
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cBorderHover;
      } else {
         return getTheme().borderHover;
      }
   }

   public static int getTextPrimary() {
      int nebulaText = NebulaThemeBridge.text(0);
      if (nebulaText != 0) return nebulaText;
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cTextPrimary;
      } else {
         return getTheme().textPrimary;
      }
   }

   public static int getTextMuted() {
      int nebulaText = NebulaThemeBridge.textDim(0);
      if (nebulaText != 0) return nebulaText;
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cTextMuted;
      } else {
         return getTheme().textMuted;
      }
   }

   public static int getSpecularRim() {
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cSpecularRim;
      } else {
         return getTheme().specularRim;
      }
   }

   public static int getGlowColor() {
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cGlowColor;
      } else {
         return getTheme().glowColor;
      }
   }

   public static int getOnAccentText() {
      UiTheme var0 = getTheme();
      if (var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS) {
         ensureReGlassCache();
         return cOnAccentText;
      } else if (var0 == UiTheme.TERMINAL) {
         return -16575990;
      } else {
         return var0 == UiTheme.FROSTED_CYAN ? -16117989 : -16052457;
      }
   }

   public static int getSurfaceBg() {
      UiTheme var0 = getTheme();
      if (var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS) {
         ensureReGlassCache();
         return cSurfaceBg;
      } else if (var0 == UiTheme.TERMINAL) {
         return -435743987;
      } else {
         return var0 == UiTheme.FROSTED_CYAN ? -669902034 : -15396322;
      }
   }

   public static int getSurfaceHoverBg() {
      UiTheme var0 = getTheme();
      if (var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS) {
         ensureReGlassCache();
         return cSurfaceHoverBg;
      } else if (var0 == UiTheme.TERMINAL) {
         return -301194729;
      } else {
         return var0 == UiTheme.FROSTED_CYAN ? -400939198 : -13684665;
      }
   }

   public static int getSurfaceAltBg() {
      UiTheme var0 = getTheme();
      if (var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS) {
         ensureReGlassCache();
         return cSurfaceAltBg;
      } else if (var0 == UiTheme.TERMINAL) {
         return -435611375;
      } else {
         return var0 == UiTheme.FROSTED_CYAN ? -552197832 : -14541264;
      }
   }

   public static int getSubPanelBg() {
      UiTheme var0 = getTheme();
      if (var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS) {
         ensureReGlassCache();
         return cSubPanelBg;
      } else if (var0 == UiTheme.TERMINAL) {
         return -738064892;
      } else {
         return var0 == UiTheme.FROSTED_CYAN ? -603188446 : 905969664;
      }
   }

   public static int getTrackBg() {
      if (isGlassTheme()) {
         ensureReGlassCache();
         return cTrackBg;
      } else if (isTerminal()) {
         return 908263304;
      } else {
         return isFrostedCyan() ? -14536629 : 822083583;
      }
   }

   public static int getDangerBg(boolean var0) {
      UiTheme var1 = getTheme();
      if (var1 == UiTheme.TERMINAL) {
         return var0 ? -293988060 : -668333297;
      } else if (var1 != UiTheme.RE_GLASS && var1 != UiTheme.FOX_GLASS) {
         return var0 ? -2349530 : -14541264;
      } else {
         return var0 ? 2096055364 : 1492075588;
      }
   }

   public static int getDangerBorder() {
      return isTerminal() ? -855683731 : -1996534419;
   }

   public static int getPillBg(boolean var0, boolean var1) {
      UiTheme var2 = getTheme();
      if (var2 == UiTheme.FROSTED_CYAN) {
         return var0 ? (var1 ? -1 : -1116673) : (var1 ? -350475707 : -535618512);
      } else if (var2 == UiTheme.RE_GLASS || var2 == UiTheme.FOX_GLASS) {
         ensureReGlassCache();
         return var0 ? (var1 ? cPillActHoverBg : cPillActBg) : (var1 ? cPillHoverBg : cPillIdleBg);
      } else if (var2 == UiTheme.TERMINAL) {
         return var0 ? var2.accentPrimary : (var1 ? -301194729 : -435743987);
      } else {
         return var0 ? var2.accentPrimary : (var1 ? var2.cardBgHover : var2.cardBg);
      }
   }

   public static int getPillText(boolean var0) {
      UiTheme var1 = getTheme();
      if (var1 == UiTheme.FROSTED_CYAN) {
         return var0 ? -16117989 : -2299905;
      } else if (var1 == UiTheme.RE_GLASS || var1 == UiTheme.FOX_GLASS) {
         ensureReGlassCache();
         return var0 ? cOnAccentText : cTextPrimary;
      } else if (var1 == UiTheme.TERMINAL) {
         return var0 ? -16575990 : var1.textPrimary;
      } else {
         return var0 ? -16052457 : var1.textMuted;
      }
   }

   public static int getInputBg() {
      UiTheme var0 = getTheme();
      if (var0 == UiTheme.FROSTED_CYAN) {
         return -351398361;
      } else if (var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS) {
         ensureReGlassCache();
         return cInputBg;
      } else {
         return var0 == UiTheme.TERMINAL ? -335345659 : -15658472;
      }
   }

   public static int getDividerColor() {
      UiTheme var0 = getTheme();
      if (var0 == UiTheme.FROSTED_CYAN) {
         return 2000375924;
      } else if (var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS) {
         ensureReGlassCache();
         return cDivider;
      } else {
         return var0 == UiTheme.TERMINAL ? 975372168 : 869576503;
      }
   }

   public static void drawReGlassPanel(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      ensureReGlassCache();
      float var7 = Math.max(var5, 13.0F);
      if (Gfx.isUltraPerf()) {
         Gfx.round(var0, var1, var2, var3, var4, Math.min(var7, 10.0F), Col.alpha(cPanelTop, var6));
         Gfx.roundOutline(var0, var1, var2, var3, var4, Math.min(var7, 10.0F), 0.9F, Col.alpha(cRimTL, var6));
      } else {
         Gfx.shadow(var0, var1, var2, var3, var4, var7, 9.0F, Col.alpha(-16777216, var6 * (cLightSurface ? 0.24F : 0.42F)));
         Gfx.roundGradient(var0, var1, var2, var3, var4, var7, Col.alpha(cPanelTop, var6), Col.alpha(cPanelBot, var6));
         float var8 = Math.min(var4 * 0.3F, 38.0F);
         if (var8 > 10.0F && var3 > 12.0F) {
            Gfx.roundGradient(var0, var1 + 1.2F, var2 + 1.2F, var3 - 2.4F, var8, Math.max(6.0F, var7 - 1.2F), Col.alpha(cSheenTop, var6), 16777215);
         }

         if (var3 > var7 * 2.0F + 8.0F) {
            Gfx.gradientH(var0, var1 + var7, var2 + 1.0F, var3 - var7 * 2.0F, 1.0F, Col.alpha(cLipLeft, var6), Col.alpha(cLipRight, var6));
         }

         if (var4 > var7 * 2.0F + 8.0F) {
            Gfx.rect(var0, var1 + 1.0F, var2 + var7, 0.9F, var4 - var7 * 2.0F, Col.alpha(cLipLeft, var6 * 0.55F));
         }

         Gfx.roundOutlineSpecular(
            var0, var1, var2, var3, var4, var7, 1.05F, Col.alpha(cRimTL, var6), Col.alpha(cRimTR, var6), Col.alpha(cRimBL, var6), Col.alpha(cRimBR, var6)
         );
      }
   }

   @Deprecated
   public static void drawLiquidGlassPanel(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      drawReGlassPanel(var0, var1, var2, var3, var4, var5, var6);
   }

   public static void drawPanel(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      UiTheme var7 = getTheme();
      boolean var8 = Gfx.isUltraPerf();
      if (var8 && var7 != UiTheme.TERMINAL) {
         Gfx.round(var0, var1, var2, var3, var4, Math.min(var5, 8.0F), Col.alpha(getPanelBg(), var6));
         Gfx.roundOutline(var0, var1, var2, var3, var4, Math.min(var5, 8.0F), 0.8F, Col.alpha(getBorder(), var6));
      } else {
         switch (var7) {
            case RE_GLASS:
            case FOX_GLASS:
               drawReGlassPanel(var0, var1, var2, var3, var4, var5, var6);
               break;
            case TERMINAL:
               float var11 = Math.min(var5, 3.5F);
               if (!var8) {
                  Gfx.glow(var0, var1, var2, var3, var4, var11, 5.0F, Col.alpha(var7.glowColor, var6 * 0.28F));
               }

               Gfx.roundGradient(var0, var1, var2, var3, var4, var11, Col.alpha(var7.panelBg, var6), Col.alpha(var7.panelBgBottom, var6));
               if (!var8 && var3 > 24.0F) {
                  Gfx.gradientH(
                     var0,
                     var1 + 2.0F,
                     var2 + 1.0F,
                     var3 - 4.0F,
                     1.4F,
                     Col.alpha(var7.accentPrimary, var6 * 0.85F),
                     Col.alpha(var7.accentSecondary, var6 * 0.45F)
                  );
               }

               Gfx.roundOutline(var0, var1, var2, var3, var4, var11, 0.95F, Col.alpha(var7.borderNormal, var6));
               if (!var8 && var3 > 20.0F && var4 > 20.0F) {
                  int var10 = Col.alpha(var7.accentPrimary, var6 * 0.9F);
                  Gfx.rect(var0, var1, var2, 8.0F, 1.2F, var10);
                  Gfx.rect(var0, var1, var2, 1.2F, 8.0F, var10);
                  Gfx.rect(var0, var1 + var3 - 8.0F, var2, 8.0F, 1.2F, var10);
                  Gfx.rect(var0, var1 + var3 - 1.2F, var2, 1.2F, 8.0F, var10);
                  Gfx.rect(var0, var1, var2 + var4 - 1.2F, 8.0F, 1.2F, var10);
                  Gfx.rect(var0, var1, var2 + var4 - 8.0F, 1.2F, 8.0F, var10);
                  Gfx.rect(var0, var1 + var3 - 8.0F, var2 + var4 - 1.2F, 8.0F, 1.2F, var10);
                  Gfx.rect(var0, var1 + var3 - 1.2F, var2 + var4 - 8.0F, 1.2F, 8.0F, var10);
               }
               break;
            case FROSTED_CYAN:
               float var9 = Math.max(var5, 11.0F);
               Gfx.shadow(var0, var1, var2, var3, var4, var9, 10.0F, Col.alpha(-16777216, var6 * 0.52F));
               Gfx.roundGradient(var0, var1, var2, var3, var4, var9, Col.alpha(var7.panelBg, var6), Col.alpha(var7.panelBgBottom, var6));
               if (var3 > var9 * 2.0F + 8.0F) {
                  Gfx.gradientH(var0, var1 + var9, var2 + 0.9F, var3 - var9 * 2.0F, 0.9F, Col.alpha(687865855, var6), Col.alpha(285212671, var6));
               }

               Gfx.roundOutline(var0, var1, var2, var3, var4, var9, 0.95F, Col.alpha(var7.borderNormal, var6));
               break;
            case MINIMALIST_LITE:
               Gfx.round(var0, var1, var2, var3, var4, 10.0F, Col.alpha(var7.panelBg, var6));
               Gfx.roundOutline(var0, var1, var2, var3, var4, 10.0F, 0.7F, Col.alpha(var7.borderNormal, var6));
               break;
            default:
               Gfx.shadow(var0, var1, var2, var3, var4, var5, 15.0F, Col.alpha(-16777216, var6 * 0.68F));
               Gfx.glow(var0, var1, var2, var3, var4, var5, 6.0F, Col.alpha(var7.glowColor, var6 * 0.28F));
               Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(var7.panelBg, var6), Col.alpha(var7.panelBgBottom, var6));
               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 1.1F, Col.alpha(var7.borderNormal, var6 * 0.92F));
         }
      }
   }

   public static void drawCard(class_332 var0, float var1, float var2, float var3, float var4, boolean var5, float var6) {
      drawCard(var0, var1, var2, var3, var4, 8.0F, var5, var6);
   }

   public static void drawCard(class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, float var7) {
      UiTheme var9 = getTheme();
      int var10 = var6 ? getCardBgHover() : getCardBg();
      int var11 = var6 ? getBorderHover() : getBorder();
      boolean var8 = Gfx.isUltraPerf() || var9.isFlat;
      if (var9 == UiTheme.TERMINAL) {
         float var19 = Math.min(var5, 2.5F);
         Gfx.round(var0, var1, var2, var3, var4, var19, Col.alpha(var10, var7));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var19, var6 ? 0.85F : 0.6F, Col.alpha(var11, var7));
         if (var4 > 10.0F) {
            Gfx.rect(var0, var1 + 0.5F, var2 + 3.0F, 1.5F, Math.max(4.0F, var4 - 6.0F), Col.alpha(var6 ? var9.accentPrimary : var9.borderNormal, var7 * 0.9F));
         }
      } else if (var8) {
         Gfx.round(var0, var1, var2, var3, var4, Math.min(var5, 6.0F), Col.alpha(var10, var7));
         Gfx.roundOutline(var0, var1, var2, var3, var4, Math.min(var5, 6.0F), 0.6F, Col.alpha(var11, var7));
      } else {
         switch (var9) {
            case RE_GLASS:
            case FOX_GLASS:
               ensureReGlassCache();
               float var18 = Math.min(Math.max(var5, 11.0F), Math.min(var3, var4) * 0.48F);
               int var14 = var6 ? cCardHovTop : cCardTop;
               int var15 = var6 ? cCardHovBot : cCardBot;
               Gfx.roundGradient(var0, var1, var2, var3, var4, var18, Col.alpha(var14, var7), Col.alpha(var15, var7));
               float var16 = Math.min(var4 * 0.34F, 24.0F);
               if (var16 > 6.0F && var3 > 10.0F) {
                  int var17 = withAlphaFloat(-1, var6 ? (cLightSurface ? 0.34F : 0.16F) : (cLightSurface ? 0.24F : 0.1F));
                  Gfx.roundGradient(var0, var1 + 1.0F, var2 + 1.0F, var3 - 2.0F, var16, Math.max(4.0F, var18 - 1.0F), Col.alpha(var17, var7), 16777215);
               }

               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var18,
                  0.95F,
                  Col.alpha(var6 ? cCardRimTLHov : cCardRimTL, var7),
                  Col.alpha(var6 ? cCardRimTRHov : cCardRimTR, var7),
                  Col.alpha(cRimBL, var7),
                  Col.alpha(cRimBR, var7)
               );
               break;
            case TERMINAL:
            default:
               Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(var10, var7), Col.alpha(Col.darken(var10, 0.14F), var7));
               if (var6) {
                  Gfx.glow(var0, var1, var2, var3, var4, var5, 3.0F, Col.alpha(var9.glowColor, var7 * 0.24F));
               }

               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, var6 ? 0.9F : 0.55F, Col.alpha(var11, var7));
               break;
            case FROSTED_CYAN:
               float var13 = Math.min(Math.max(var5, 8.0F), Math.min(var3, var4) * 0.48F);
               Gfx.roundGradient(var0, var1, var2, var3, var4, var13, Col.alpha(var10, var7), Col.alpha(Col.darken(var10, 0.12F), var7));
               Gfx.roundOutline(var0, var1, var2, var3, var4, var13, var6 ? 0.9F : 0.7F, Col.alpha(var6 ? var9.borderHover : var9.borderNormal, var7));
               break;
            case MINIMALIST_LITE:
               Gfx.round(var0, var1, var2, var3, var4, 6.0F, Col.alpha(var10, var7));
               Gfx.roundOutline(var0, var1, var2, var3, var4, 6.0F, 0.6F, Col.alpha(var11, var7));
         }
      }
   }

   public static void drawPill(class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, boolean var7, float var8) {
      UiTheme var10 = getTheme();
      boolean var9 = Gfx.isUltraPerf() || var10.isFlat;
      if (var10 == UiTheme.TERMINAL) {
         float var15 = Math.min(var5, 2.5F);
         int var16 = var6 ? (var7 ? Col.brighten(var10.accentPrimary, 0.08F) : var10.accentPrimary) : (var7 ? -301194729 : -435743987);
         if (!var9 && var6) {
            Gfx.glow(var0, var1, var2, var3, var4, var15, 2.5F, Col.alpha(var10.accentPrimary, var8 * 0.28F));
         }

         Gfx.round(var0, var1, var2, var3, var4, var15, Col.alpha(var16, var8));
         Gfx.roundOutline(
            var0,
            var1,
            var2,
            var3,
            var4,
            var15,
            !var6 && !var7 ? 0.55F : 0.8F,
            Col.alpha(var6 ? var10.accentPrimary : (var7 ? var10.borderHover : var10.borderNormal), var8)
         );
      } else if (var10 == UiTheme.FROSTED_CYAN) {
         int var14 = getPillBg(var6, var7);
         int var13 = var6 ? -1 : (var7 ? var10.borderHover : var10.borderNormal);
         Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var14, var8));
         if (!var6) {
            Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.75F, Col.alpha(var13, var8));
         }
      } else if (var9 || var10 != UiTheme.RE_GLASS && var10 != UiTheme.FOX_GLASS) {
         int var12 = var6 ? getAccent() : (var7 ? getCardBgHover() : getCardBg());
         Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var12, var8));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.55F, Col.alpha(var6 ? getAccent() : (var7 ? getBorderHover() : getBorder()), var8));
      } else {
         drawReGlassPill(var0, var1, var2, var3, var4, var5, var6, var7, var8);
      }
   }

   public static void drawReGlassPill(class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, boolean var7, float var8) {
      ensureReGlassCache();
      if (Gfx.isUltraPerf()) {
         int var12 = var6 ? cPillActBg : (var7 ? cPillHoverBg : cPillIdleBg);
         Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var12, var8));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.65F, Col.alpha(var6 ? cAccentPrimary : (var7 ? cCardRimTLHov : cCardRimTL), var8));
      } else {
         if (var6) {
            int var9 = var7 ? cPillActHoverBg : cPillActBg;
            int var10 = Col.darken(var9, 0.22F);
            Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(var9, var8), Col.alpha(var10, var8));
            Gfx.roundOutlineSpecular(
               var0,
               var1,
               var2,
               var3,
               var4,
               var5,
               0.9F,
               Col.alpha(cCardRimTLHov, var8),
               Col.alpha(cCardRimTRHov, var8),
               Col.alpha(cRimBL, var8),
               Col.alpha(cRimBR, var8)
            );
         } else {
            int var11 = var7 ? cPillHoverBg : cPillIdleBg;
            int var13 = Col.darken(var11, cLightSurface ? 0.06F : 0.16F);
            Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(var11, var8), Col.alpha(var13, var8));
            Gfx.roundOutlineSpecular(
               var0,
               var1,
               var2,
               var3,
               var4,
               var5,
               0.85F,
               Col.alpha(var7 ? cCardRimTLHov : cCardRimTL, var8),
               Col.alpha(var7 ? cCardRimTRHov : cCardRimTR, var8),
               Col.alpha(cRimBL, var8),
               0
            );
         }
      }
   }

   public static void drawGlassContainer(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      UiTheme var7 = getTheme();
      if (var7 == UiTheme.TERMINAL) {
         float var10 = Math.min(var5, 3.0F);
         Gfx.round(var0, var1, var2, var3, var4, var10, Col.alpha(-738064892, var6));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var10, 0.8F, Col.alpha(var7.borderNormal, var6 * 0.9F));
         if (var3 > 16.0F) {
            Gfx.gradientH(
               var0, var1 + 2.0F, var2 + 1.0F, var3 - 4.0F, 1.0F, Col.alpha(var7.accentPrimary, var6 * 0.55F), Col.alpha(var7.accentSecondary, var6 * 0.25F)
            );
         }
      } else if (var7 != UiTheme.RE_GLASS && var7 != UiTheme.FOX_GLASS) {
         drawCard(var0, var1, var2, var3, var4, var5, false, var6);
      } else {
         ensureReGlassCache();
         float var8 = Math.min(Math.max(var5, 11.0F), Math.min(var3, var4) * 0.48F);
         if (Gfx.isUltraPerf()) {
            Gfx.round(var0, var1, var2, var3, var4, var8, Col.alpha(cContTop, var6));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var8, 0.75F, Col.alpha(cCardRimTL, var6));
         } else {
            Gfx.roundGradient(var0, var1, var2, var3, var4, var8, Col.alpha(cContTop, var6), Col.alpha(cContBot, var6));
            float var9 = Math.min(var4 * 0.14F, 24.0F);
            if (var9 > 6.0F && var3 > 12.0F) {
               Gfx.roundGradient(
                  var0,
                  var1 + 1.0F,
                  var2 + 1.0F,
                  var3 - 2.0F,
                  var9,
                  Math.max(4.0F, var8 - 1.0F),
                  Col.alpha(withAlphaFloat(-1, cLightSurface ? 0.22F : 0.08F), var6),
                  16777215
               );
            }

            Gfx.roundOutlineSpecular(
               var0,
               var1,
               var2,
               var3,
               var4,
               var8,
               0.95F,
               Col.alpha(cCardRimTL, var6),
               Col.alpha(cCardRimTR, var6),
               Col.alpha(cRimBL, var6),
               Col.alpha(cRimBR, var6)
            );
         }
      }
   }

   public static void drawGlassRowCard(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, boolean var7, int var8, float var9
   ) {
      UiTheme var10 = getTheme();
      if (var10 == UiTheme.TERMINAL) {
         float var17 = Math.min(var5, 2.0F);
         if (var6) {
            Gfx.roundGradient(var0, var1, var2, var3, var4, var17, Col.alpha(-301258214, var9), Col.alpha(-301524207, var9));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var17, 0.85F, Col.alpha(var8 != 0 ? var8 : var10.accentPrimary, var9 * 0.95F));
            Gfx.rect(var0, var1 + 0.6F, var2 + 2.5F, 2.0F, Math.max(4.0F, var4 - 5.0F), Col.alpha(var8 != 0 ? var8 : var10.accentPrimary, var9));
         } else {
            Gfx.round(var0, var1, var2, var3, var4, var17, Col.alpha(var7 ? -301194729 : -435743987, var9));
            Gfx.roundOutline(
               var0,
               var1,
               var2,
               var3,
               var4,
               var17,
               var7 ? 0.75F : 0.45F,
               Col.alpha(var7 ? var10.borderHover : var10.borderNormal, var9 * (var7 ? 0.9F : 0.55F))
            );
         }
      } else if (var10 != UiTheme.RE_GLASS && var10 != UiTheme.FOX_GLASS) {
         int var16 = var10.cardBg;
         int var20 = var6 ? Col.lerp(var16, var8, 0.25F) : (var7 ? var10.cardBgHover : var16);
         Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var20, var9));
         if (var6) {
            Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.8F, Col.alpha(var8, var9));
         } else {
            Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.5F, Col.alpha(var7 ? var10.borderHover : var10.borderNormal, var9));
         }
      } else {
         ensureReGlassCache();
         float var11 = Math.min(Math.max(var5, 7.0F), Math.min(var3, var4) * 0.45F);
         if (Gfx.isUltraPerf()) {
            int var19 = var6 ? cRowActTop : (var7 ? cRowHovTop : cRowTop);
            Gfx.round(var0, var1, var2, var3, var4, var11, Col.alpha(var19, var9));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var11, var6 ? 0.9F : 0.7F, Col.alpha(var6 ? cRimTL : cCardRimTL, var9));
         } else {
            if (var6) {
               int var12 = var8 != 0 && (var8 & 16777215) != cAccentRgb ? var8 : cAccentPrimary;
               int var13 = var8 != 0 && (var8 & 16777215) != cAccentRgb
                  ? withAlphaFloat(Col.lerp(0xFF000000 | cTintRgb, var12, cLightSurface ? 0.26F : 0.46F), clampf(cGlassAlpha * 0.78F + 0.16F, 0.3F, 0.88F))
                  : cRowActTop;
               int var14 = var8 != 0 && (var8 & 16777215) != cAccentRgb
                  ? withAlphaFloat(Col.lerp(0xFF000000 | cTintRgb, var12, cLightSurface ? 0.14F : 0.3F), clampf(cGlassAlpha * 0.68F + 0.1F, 0.22F, 0.78F))
                  : cRowActBot;
               Gfx.roundGradient(var0, var1, var2, var3, var4, var11, Col.alpha(var13, var9), Col.alpha(var14, var9));
               float var15 = Math.min(var4 * 0.44F, 14.0F);
               if (var15 > 4.0F && var3 > 8.0F) {
                  Gfx.roundGradient(var0, var1 + 0.8F, var2 + 0.8F, var3 - 1.6F, var15, Math.max(3.0F, var11 - 1.0F), Col.alpha(cSheenTop, var9), 16777215);
               }

               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var11,
                  0.95F,
                  Col.alpha(cCardRimTLHov, var9),
                  Col.alpha(withAlphaFloat(var12, cAccentAlpha), var9),
                  Col.alpha(cRimBL, var9),
                  Col.alpha(cRimBR, var9)
               );
            } else {
               int var18 = var7 ? cRowHovTop : cRowTop;
               int var21 = var7 ? cRowHovBot : cRowBot;
               Gfx.roundGradient(var0, var1, var2, var3, var4, var11, Col.alpha(var18, var9), Col.alpha(var21, var9));
               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var11,
                  0.85F,
                  Col.alpha(var7 ? cCardRimTLHov : cCardRimTL, var9),
                  Col.alpha(var7 ? cCardRimTRHov : cCardRimTR, var9),
                  Col.alpha(cRimBL, var9),
                  0
               );
            }
         }
      }
   }

   public static void drawGlassActionPill(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6, boolean var7, boolean var8, int var9, float var10
   ) {
      UiTheme var11 = getTheme();
      if (var11 == UiTheme.TERMINAL) {
         float var23 = Math.min(var5, 2.0F);
         int var18;
         int var21;
         if (var8) {
            var21 = var7 ? -293988060 : -668333297;
            var18 = -855683731;
         } else if (var6) {
            var21 = var7 ? Col.brighten(var9, 0.1F) : var9;
            var18 = var9;
         } else {
            var21 = var7 ? -301194729 : -435743987;
            var18 = var7 ? var11.borderHover : var11.borderNormal;
         }

         Gfx.round(var0, var1, var2, var3, var4, var23, Col.alpha(var21, var10));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var23, !var6 && !var7 && !var8 ? 0.5F : 0.75F, Col.alpha(var18, var10));
      } else if (var11 != UiTheme.RE_GLASS && var11 != UiTheme.FOX_GLASS) {
         int var17 = var8
            ? (var6 ? (var7 ? -1096636 : -4645860) : (var7 ? -2349530 : var11.cardBg))
            : (var6 ? (var7 ? Col.brighten(var9, 0.1F) : var9) : (var7 ? var11.cardBgHover : var11.cardBg));
         Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var17, var10));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.55F, Col.alpha(var6 ? var9 : (var7 ? var11.borderHover : var11.borderNormal), var10));
      } else {
         ensureReGlassCache();
         float var12 = Math.min(var5, Math.min(var3, var4) * 0.48F);
         if (Gfx.isUltraPerf()) {
            int var20 = var8 && (var6 || var7)
               ? (var7 ? 2096055364 : 1492075588)
               : (var6 ? (var9 != 0 ? withAlphaFloat(var9, 0.85F) : cPillActBg) : (var7 ? cPillHoverBg : cPillIdleBg));
            Gfx.round(var0, var1, var2, var3, var4, var12, Col.alpha(var20, var10));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var12, 0.75F, Col.alpha(var6 ? cRimTL : cCardRimTL, var10));
         } else {
            if (var8 && (var6 || var7)) {
               Gfx.roundGradient(
                  var0, var1, var2, var3, var4, var12, Col.alpha(var7 ? 2096055364 : 1492075588, var10), Col.alpha(var7 ? 1524377126 : 1018764316, var10)
               );
               Gfx.roundOutlineSpecular(
                  var0, var1, var2, var3, var4, var12, 0.9F, Col.alpha(-855638017, var10), Col.alpha(2029823397, var10), Col.alpha(687646117, var10), 0
               );
            } else if (var6) {
               int var13 = var9 != 0 ? var9 : cAccentPrimary;
               int var14 = withAlphaFloat(var7 ? Col.brighten(var13, 0.14F) : var13, clampf(Math.max(0.76F, cGlassAlpha + 0.2F), 0.76F, 0.96F));
               int var15 = withAlphaFloat(Col.darken(var13, 0.2F), clampf(Math.max(0.68F, cGlassAlpha + 0.12F), 0.68F, 0.9F));
               Gfx.roundGradient(var0, var1, var2, var3, var4, var12, Col.alpha(var14, var10), Col.alpha(var15, var10));
               if (var3 >= 36.0F) {
                  float var16 = Math.min(var4 * 0.44F, 8.0F);
                  if (var16 > 3.0F) {
                     Gfx.roundGradient(var0, var1 + 0.8F, var2 + 0.8F, var3 - 1.6F, var16, Math.max(2.0F, var12 - 1.0F), Col.alpha(687865855, var10), 16777215);
                  }
               }

               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var12,
                  0.95F,
                  Col.alpha(cCardRimTLHov, var10),
                  Col.alpha(withAlphaFloat(var13, cAccentAlpha), var10),
                  Col.alpha(cRimBL, var10),
                  Col.alpha(cRimBR, var10)
               );
            } else {
               int var19 = var7 ? cPillHoverBg : cPillIdleBg;
               int var22 = Col.darken(var19, cLightSurface ? 0.06F : 0.16F);
               Gfx.roundGradient(var0, var1, var2, var3, var4, var12, Col.alpha(var19, var10), Col.alpha(var22, var10));
               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var12,
                  0.85F,
                  Col.alpha(var7 ? cCardRimTLHov : cCardRimTL, var10),
                  Col.alpha(var7 ? cCardRimTRHov : cCardRimTR, var10),
                  Col.alpha(cRimBL, var10),
                  0
               );
            }
         }
      }
   }

   public static void drawButton(
      class_332 var0, float var1, float var2, float var3, float var4, String var5, String var6, boolean var7, boolean var8, float var9, float var10
   ) {
      UiTheme var14 = getTheme();
      boolean var13 = Gfx.isUltraPerf() || var14.isFlat;
      float var16 = var13 ? 1.0F : 1.0F - var9 * 0.06F + (var8 ? 0.02F : 0.0F);
      float var17 = var3 * var16;
      float var18 = var4 * var16;
      float var19 = var1 + (var3 - var17) / 2.0F;
      float var20 = var2 + (var4 - var18) / 2.0F;
      float var12 = var14 == UiTheme.TERMINAL ? 2.5F : (var14 == UiTheme.FROSTED_CYAN ? Math.min(6.0F, var18 / 2.0F) : var18 / 2.0F);
      if (var14 != UiTheme.FROSTED_CYAN && (var13 || var14 != UiTheme.RE_GLASS && var14 != UiTheme.FOX_GLASS)) {
         int var26 = var7 ? getAccent() : (var14 == UiTheme.TERMINAL ? -435743987 : getCardBg());
         int var11 = var8 ? Col.brighten(var26, 0.12F) : var26;
         if (!var13 && var7 && (var8 || var14 == UiTheme.TERMINAL)) {
            Gfx.glow(var0, var19, var20, var17, var18, var12, var14 == UiTheme.TERMINAL ? 2.5F : 3.5F, Col.alpha(getAccent(), var10 * (var8 ? 0.4F : 0.2F)));
         }

         if (!var13 && var7 && var14 != UiTheme.MINIMALIST_LITE && var14 != UiTheme.TERMINAL) {
            Gfx.roundGradient(var0, var19, var20, var17, var18, var12, Col.alpha(var11, var10), Col.alpha(getAccentSecondary(), var10));
         } else {
            Gfx.round(var0, var19, var20, var17, var18, var12, Col.alpha(var11, var10));
         }

         if (!var7 || var14 == UiTheme.TERMINAL) {
            Gfx.roundOutline(
               var0,
               var19,
               var20,
               var17,
               var18,
               var12,
               var14 == UiTheme.TERMINAL ? 0.75F : 0.65F,
               Col.alpha(var7 ? getAccent() : (var8 ? getBorderHover() : getBorder()), var10)
            );
         }

         int var24 = var7 ? getOnAccentText() : getTextPrimary();
         float var25 = var19 + 8.0F;
         if (var6 != null) {
            Icons.draw(var0, var6, var19 + 10.0F, var20 + var18 / 2.0F, 8.0F, Col.alpha(var24, var10));
            var25 += 10.0F;
         }

         if (var5 != null) {
            Gfx.text(var0, var5, Ui.FB, var25, var20 + (var18 - 7.4F) / 2.0F - 0.3F, 7.4F, Col.alpha(var24, var10));
         }
      } else {
         drawPill(var0, var19, var20, var17, var18, var12, var7, var8, var10);
         int var22 = getPillText(var7);
         float var23 = var19 + 8.0F;
         if (var6 != null) {
            Icons.draw(var0, var6, var19 + 10.0F, var20 + var18 / 2.0F, 8.0F, Col.alpha(var22, var10));
            var23 += 10.0F;
         }

         if (var5 != null) {
            Gfx.text(var0, var5, Ui.FB, var23, var20 + (var18 - 7.4F) / 2.0F - 0.3F, 7.4F, Col.alpha(var22, var10));
         }
      }
   }

   public static void drawRipple(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, double var9, float var11) {
      UiTheme var12 = getTheme();
      if (var12.supportsRipple && !Gfx.isUltraPerf() && !(var9 < 0.0) && !(var9 >= 0.55)) {
         float var13 = (float)(var9 / 0.55);
         float var14 = 6.0F + var13 * (Math.max(var3, var4) * 1.15F);
         float var15 = 1.0F - var13;
         var0.method_44379((int)var1, (int)var2, (int)Math.ceil(var1 + var3), (int)Math.ceil(var2 + var4));
         Gfx.circle(var0, (float)var5, (float)var7, var14, Col.alpha(getAccent(), var11 * 0.22F * var15));
         int var16 = getSpecularRim();
         if (var16 != 0) {
            Gfx.circle(var0, (float)var5, (float)var7, Math.max(1.0F, var14 - 3.5F), Col.alpha(var16, var11 * 0.18F * var15));
         }

         var0.method_44380();
      }
   }

   public static void drawThemeBadge(class_332 var0, float var1, float var2, float var3, float var4, boolean var5, float var6) {
      UiTheme var8 = getTheme();
      boolean var9 = Gfx.isUltraPerf() || var8.isFlat;
      float var7 = var8 == UiTheme.TERMINAL ? 2.5F : var4 / 2.0F;
      if (var9 || var8 != UiTheme.RE_GLASS && var8 != UiTheme.FOX_GLASS) {
         int var11 = var5 ? getCardBgHover() : getCardBg();
         int var12 = var5 ? getBorderHover() : getBorder();
         Gfx.round(var0, var1, var2, var3, var4, var7, Col.alpha(var11, var6));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var7, 0.7F, Col.alpha(var12, var6));
      } else {
         drawPill(var0, var1, var2, var3, var4, var7, false, var5, var6);
      }

      float var16 = 2.7F;
      float var17 = var1 + 8.0F;
      float var13 = var2 + var4 / 2.0F;
      int var14 = getAccent();
      int var15 = getAccentSecondary();
      if (var8 == UiTheme.FOX_GLASS) {
         FoxCollabArt.drawFoxHeadIcon(var0, var17 + 1.2F, var13, 7.6F, 0.14F, -38118, var6);
      } else if (var8 == UiTheme.TERMINAL) {
         Gfx.round(var0, var17 - 2.5F, var13 - 2.5F, 5.0F, 5.0F, 1.0F, Col.alpha(var14, var6));
         Gfx.round(var0, var17 + 1.5F, var13 - 1.8F, 3.6F, 3.6F, 0.8F, Col.alpha(var15, var6 * 0.9F));
      } else {
         Gfx.circle(var0, var17, var13, var16, Col.alpha(var14, var6));
         if (var15 != var14 && !var9) {
            Gfx.circle(var0, var17 + 3.4F, var13, var16 * 0.72F, Col.alpha(var15, var6 * 0.88F));
         }
      }

      Gfx.text(var0, var8.displayName, Ui.FB, var1 + 16.5F, var2 + (var4 - 6.0F) / 2.0F - 0.2F, 6.0F, Col.alpha(getTextPrimary(), var6));
   }

   public static final class ReGlassPreset {
      public final String id;
      public final String name;
      public final String tintHex;
      public final float glassAlpha;
      public final String accentHex;
      public final float accentAlpha;
      public final boolean syncAccent;
      public final int tintRgb;
      public final int accentRgb;

      public ReGlassPreset(String var1, String var2, String var3, float var4, String var5, float var6, boolean var7) {
         this.id = var1;
         this.name = var2;
         this.tintHex = var3;
         this.glassAlpha = var4;
         this.accentHex = var5;
         this.accentAlpha = var6;
         this.syncAccent = var7;
         this.tintRgb = ThemeRenderer.parseRgb(var3, 988970);
         this.accentRgb = ThemeRenderer.parseRgb(var5, 3718648);
      }
   }
}
