package dev.nebulamusicmusic.gui.theme;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_347;
import net.minecraft.class_4286;
import net.minecraft.class_437;
import net.minecraft.class_7077;
import net.minecraft.class_8209;

public final class NebulaVanillaThemeRenderer {
   private static final int OB_FILL_IDLE = -871757298;
   private static final int OB_FILL_HOVER = -585886692;
   private static final int OB_FILL_DISABLED = -2147023094;
   private static final int OB_FILL_BOT_IDLE = -670693879;
   private static final int OB_FILL_BOT_HOVER = -435352300;
   private static final int OB_BORDER_IDLE = -1428902089;
   private static final int OB_BORDER_HOVER = -10496;
   private static final int OB_BORDER_DISABLED = 1148082728;
   private static final int OB_TOP_EDGE_IDLE = 953462583;
   private static final int OB_TOP_EDGE_HOVER = 1728047237;
   private static final int OB_SHEEN_IDLE = 315928375;
   private static final int OB_SHEEN_HOVER = 553637632;
   private static final int OB_SLIDER_FILL_IDLE = 1725214519;
   private static final int OB_SLIDER_FILL_HOVER = -1996499200;
   private static final int OB_SLIDER_THUMB_IDLE = -288051401;
   private static final int OB_SLIDER_THUMB_HOVER = -10496;
   private static final int OB_TITLE_TOP = 1141311242;
   private static final int OB_TITLE_BOT = 1779042830;
   private static final int OB_PAUSE_TOP = 1443366924;
   private static final int OB_PAUSE_BOT = 1980369422;
   private static final int OB_SCREEN_RIM = 1725214519;
   private static final int SHADOW_BOTTOM = 1140850688;
   private static final int TEXT_ACTIVE = -1;
   private static final int TEXT_HOVER_GOLD = -3132;
   private static final int TEXT_DISABLED = -6250336;
   private static final int HOVER_SLOTS = 128;
   private static final int HOVER_MASK = 127;
   private static final int[] HOVER_KEYS = new int[128];
   private static final float[] HOVER_VALS = new float[128];
   private static final long[] HOVER_EPOCHS = new long[128];
   private static long lastFrameNanos = 0L;
   private static long frameEpoch = 0L;
   private static float frameStep = 0.22F;
   private static Class<?> cachedScreenClass;
   private static boolean cachedScreenIncompatible;
   private static Class<?> cachedWidgetClass;
   private static boolean cachedWidgetIncompatible;

   private NebulaVanillaThemeRenderer() {
   }

   public static boolean isEnabled() {
      NebulaConfig var0 = ConfigManager.get();
      return var0 != null && var0.enabled && var0.enableGlobalVanillaTheme;
   }

   public static boolean shouldStyleWidget(class_339 var0) {
      if (var0 != null && isEnabled()) {
         if (var0.field_22764 && !(var0.method_75798() <= 0.02F)) {
            int var1 = var0.method_25368();
            int var2 = var0.method_25364();
            if (var1 < 10 || var2 < 10) {
               return false;
            }

            if (var0 instanceof class_7077 || var0 instanceof class_8209 || var0 instanceof class_347 || var0 instanceof class_4286) {
               return false;
            }

            if (isIncompatibleWidgetClass(var0.getClass())) {
               return false;
            }

            class_310 var3 = class_310.method_1551();
            return var3 == null || !isIncompatibleScreen(var3.field_1755);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isIncompatibleScreen(class_437 var0) {
      if (var0 == null) {
         return false;
      }

      Class var1 = var0.getClass();
      if (var1 == cachedScreenClass) {
         return cachedScreenIncompatible;
      }

      String var2 = var1.getName();
      boolean var3 = var2.startsWith("dev.nebulamusicmusic.")
         || var2.startsWith("me.jellysquid.")
         || var2.startsWith("net.caffeinemc.")
         || var2.startsWith("me.flashyreese.")
         || var2.startsWith("com.terraformersmc.")
         || var2.startsWith("net.irisshaders.")
         || var2.startsWith("dev.isxander.")
         || var2.startsWith("me.shedaniel.");
      cachedScreenClass = var1;
      cachedScreenIncompatible = var3;
      return var3;
   }

   private static boolean isIncompatibleWidgetClass(Class<?> var0) {
      if (var0 == cachedWidgetClass) {
         return cachedWidgetIncompatible;
      }

      String var1 = var0.getName();
      boolean var2 = var1.startsWith("dev.nebulamusicmusic.")
         || var1.startsWith("me.jellysquid.")
         || var1.startsWith("net.caffeinemc.")
         || var1.startsWith("me.flashyreese.")
         || var1.startsWith("com.terraformersmc.")
         || var1.startsWith("net.irisshaders.")
         || var1.startsWith("dev.isxander.")
         || var1.startsWith("me.shedaniel.");
      cachedWidgetClass = var0;
      cachedWidgetIncompatible = var2;
      return var2;
   }

   public static void drawButton(class_332 var0, class_339 var1) {
      if (var0 != null && var1 != null) {
         int var2 = var1.method_46426();
         int var3 = var1.method_46427();
         int var4 = var1.method_25368();
         int var5 = var1.method_25364();
         if (var4 >= 4 && var5 >= 4) {
            boolean var6 = var1.field_22763;
            boolean var7 = var6 && (var1.method_49606() || var1.method_25367());
            float var8 = var6 ? updateHover(var1, var7) : 0.0F;
            float var9 = clamp01(var1.method_75798());
            boolean var10 = ThemeRenderer.isGlassTheme();
            drawGlassPanel(var0, var2, var3, var4, var5, var6, var8, var9, var10);
         }
      }
   }

   public static void renderTextFieldBg(class_332 var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6) {
      if (var0 != null && var3 >= 6 && var4 >= 6) {
         UiTheme var7 = ThemeRenderer.getTheme();
         int var8;
         int var9;
         if (var7 == UiTheme.TERMINAL) {
            var8 = var6 ? -335345659 : -536473333;
            var9 = var5 ? ThemeRenderer.getAccent() : ThemeRenderer.getBorder();
         } else if (var7 != UiTheme.RE_GLASS && var7 != UiTheme.FOX_GLASS) {
            var8 = var6 ? ThemeRenderer.getInputBg() : var7.cardBg;
            var9 = var5 ? ThemeRenderer.getAccent() : ThemeRenderer.getBorder();
         } else {
            var8 = var5 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getInputBg();
            var9 = var5 ? ThemeRenderer.getAccent() : ThemeRenderer.getReGlassCardRimTL(false);
         }

         var0.method_25294(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + var4 - 1, var8);
         var0.method_25294(var1 + 1, var2, var1 + var3 - 1, var2 + 1, var9);
         var0.method_25294(var1 + 1, var2 + var4 - 1, var1 + var3 - 1, var2 + var4, var9);
         var0.method_25294(var1, var2 + 1, var1 + 1, var2 + var4 - 1, var9);
         var0.method_25294(var1 + var3 - 1, var2 + 1, var1 + var3, var2 + var4 - 1, var9);
         if (var5 && var3 > 8) {
            var0.method_25294(var1 + 2, var2 + var4 - 2, var1 + var3 - 2, var2 + var4 - 1, ThemeRenderer.getAccent());
         }
      }
   }

   public static boolean renderSlider(class_332 var0, class_339 var1, double var2) {
      if (var0 != null && var1 != null) {
         int var6 = var1.method_46426();
         int var7 = var1.method_46427();
         int var8 = var1.method_25368();
         int var9 = var1.method_25364();
         if (var8 >= 10 && var9 >= 8) {
            boolean var10 = var1.field_22763;
            boolean var11 = var10 && (var1.method_49606() || var1.method_25367());
            float var12 = var10 ? updateHover(var1, var11) : 0.0F;
            float var13 = clamp01(var1.method_75798());
            boolean var14 = ThemeRenderer.isGlassTheme();
            boolean var15 = ThemeRenderer.isTerminal();
            drawGlassPanel(var0, var6, var7, var8, var9, var10, var12, var13, var14);
            double var16 = var2 < 0.0 ? 0.0 : (var2 > 1.0 ? 1.0 : var2);
            int var18 = var6 + 2;
            int var19 = var8 - 4;
            if (var19 > 6) {
               int var23 = (int)Math.round(var19 * var16);
               if (var23 > 0) {
                  int var24 = ThemeRenderer.getAccent();
                  int var22 = var15
                     ? lerpArgb(1428350312, -2010978968, var12)
                     : (var14 ? lerpArgb(Col.alpha(var24, 0.56F), Col.alpha(var24, 0.84F), var12) : lerpArgb(1725214519, -1996499200, var12));
                  if (!var10) {
                     var22 = var22 & 16777215 | 637534208;
                  }

                  int var20;
                  if ((var20 = scaleAlpha(var22, var13)) >>> 24 > 0) {
                     var0.method_25294(var18, var7 + 2, var18 + var23, var7 + var9 - 2, var20);
                  }
               }

               byte var34 = 6;
               int var31 = var8 - 4 - 6;
               if (var31 > 0) {
                  int var5 = var6 + 2 + (int)Math.round(var31 * var16);
                  int var4 = var7 + 2;
                  int var21 = var7 + var9 - 2;
                  int var36 = ThemeRenderer.getAccent();
                  int var25 = ThemeRenderer.getAccentSecondary();
                  int var26 = var10
                     ? (var15 ? lerpArgb(-870128280, -12976248, var12) : (var14 ? lerpArgb(var25, var36, var12) : lerpArgb(-288051401, -10496, var12)))
                     : 1719697536;
                  int var27 = scaleAlpha(var26, var13);
                  if (var27 >>> 24 > 0) {
                     var0.method_25294(var5, var4, var5 + var34, var21, var27);
                     int var28 = scaleAlpha(var15 ? -1433997396 : (var14 ? ThemeRenderer.getReGlassCardRimTL(true) : -1426067277), var13);
                     var0.method_25294(var5, var4, var5 + var34, var4 + 1, var28);
                  }
               }
            }

            class_310 var32 = class_310.method_1551();
            class_2561 var33 = var1.method_25369();
            if (var32 != null && var32.field_1772 != null && var33 != null) {
               class_327 var35 = var32.field_1772;
               int var30 = var10 ? (var14 ? ThemeRenderer.getTextPrimary() : (var12 > 0.35F ? (var15 ? -4194344 : -3132) : -1)) : -6250336;
               int var29 = scaleAlpha(var30, var13);
               if (var29 >>> 24 > 2) {
                  var0.method_27534(var35, var33, var6 + (var8 >> 1), var7 + (var9 - 8 >> 1), var29);
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void renderTitleBackdrop(class_332 var0, int var1, int var2) {
      if (var0 != null && var1 > 0 && var2 > 0 && isEnabled()) {
         boolean var3 = ThemeRenderer.isFoxGlass();
         boolean var4 = ThemeRenderer.isGlassTheme();
         boolean var5 = ThemeRenderer.isTerminal();
         int var6 = var3 ? 1443434782 : (var5 ? 973542413 : (var4 ? Col.alpha(ThemeRenderer.getReGlassPanelTop(), 0.56F) : 1141311242));
         int var7 = var3 ? 1795624216 : (var5 ? 1644962069 : (var4 ? Col.alpha(ThemeRenderer.getReGlassPanelBot(), 0.72F) : 1779042830));
         var0.method_25296(0, 0, var1, var2, var6, var7);
         if (var3) {
            Gfx.gradientH(var0, 0.0F, 0.0F, var1, 1.0F, -285250790, -587662596);
            Gfx.gradientH(var0, 0.0F, var2 - 1, var1, 1.0F, -1426101478, -1711736068);
            FoxCollabArt.renderSnowParticles(var0, var1, var2, 0.92F);
            FoxCollabArt.drawFoxCornerTail(var0, var1, var2, 0.88F);
         } else {
            int var8 = var5 ? 1713562984 : (var4 ? ThemeRenderer.getReGlassRimTL() : 1725214519);
            var0.method_25294(0, 0, var1, 1, var8);
            var0.method_25294(0, var2 - 1, var1, var2, var8);
         }
      }
   }

   public static void renderGameMenuBackdrop(class_332 var0, int var1, int var2) {
      if (var0 != null && var1 > 0 && var2 > 0 && isEnabled()) {
         boolean var3 = ThemeRenderer.isFoxGlass();
         boolean var4 = ThemeRenderer.isGlassTheme();
         boolean var5 = ThemeRenderer.isTerminal();
         int var6 = var3 ? 1627984158 : (var5 ? 1376195597 : (var4 ? Col.alpha(ThemeRenderer.getReGlassPanelTop(), 0.72F) : 1443366924));
         int var7 = var3 ? 2047282456 : (var5 ? 1980506389 : (var4 ? Col.alpha(ThemeRenderer.getReGlassPanelBot(), 0.85F) : 1980369422));
         var0.method_25296(0, 0, var1, var2, var6, var7);
         if (var3) {
            Gfx.gradientH(var0, 12.0F, 8.0F, Math.max(4, var1 - 24), 1.0F, -285250790, -587662596);
            Gfx.gradientH(var0, 12.0F, var2 - 9, Math.max(4, var1 - 24), 1.0F, -1426101478, -1711736068);
            FoxCollabArt.renderSnowParticles(var0, var1, var2, 0.78F);
            FoxCollabArt.drawFoxCornerTail(var0, var1, var2, 0.78F);
         } else {
            int var8 = var5 ? 1998775656 : (var4 ? ThemeRenderer.getReGlassRimTL() : 1725214519);
            var0.method_25294(12, 8, var1 - 12, 9, var8);
            var0.method_25294(12, var2 - 9, var1 - 12, var2 - 8, var8);
         }
      }
   }

   private static void drawGlassPanel(class_332 var0, int var1, int var2, int var3, int var4, boolean var5, float var6, float var7, boolean var8) {
      int var14 = 0;
      int var15 = 0;
      boolean var16 = ThemeRenderer.isTerminal();
      int var11;
      int var12;
      int var13;
      if (!var5) {
         var13 = var16 ? -1979050993 : (var8 ? Col.alpha(ThemeRenderer.getCardBg(), 0.75F) : -2147023094);
         var12 = var13;
         var11 = var16 ? 1143137640 : (var8 ? ThemeRenderer.getDividerColor() : 1148082728);
      } else if (var16) {
         var13 = lerpArgb(-871687662, -435082724, var6);
         var12 = lerpArgb(-871951860, -435347178, var6);
         var11 = lerpArgb(-2010978968, -12976248, var6);
         var14 = lerpArgb(1428350312, -1439039608, var6);
         var15 = lerpArgb(371385704, 641335176, var6);
      } else if (var8) {
         var13 = lerpArgb(ThemeRenderer.getCardBg(), ThemeRenderer.getCardBgHover(), var6);
         var12 = lerpArgb(ThemeRenderer.getPanelBg(), ThemeRenderer.getPanelBgBottom(), var6);
         var11 = lerpArgb(ThemeRenderer.getReGlassCardRimTL(false), ThemeRenderer.getReGlassCardRimTL(true), var6);
         var14 = lerpArgb(ThemeRenderer.getReGlassRimTR(), ThemeRenderer.getAccent(), var6);
         var15 = ThemeRenderer.isReGlassLight() ? 654311423 : 385875967;
      } else {
         var13 = lerpArgb(-871757298, -585886692, var6);
         var12 = lerpArgb(-670693879, -435352300, var6);
         var11 = lerpArgb(-1428902089, -10496, var6);
         var14 = lerpArgb(953462583, 1728047237, var6);
         var15 = lerpArgb(315928375, 553637632, var6);
      }

      int var17 = scaleAlpha(var13, var7);
      int var18 = scaleAlpha(var12, var7);
      int var19 = scaleAlpha(var11, var7);
      if (var17 >>> 24 > 0 || var18 >>> 24 > 0) {
         var0.method_25296(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + var4 - 1, var17, var18);
      }

      int var10;
      if (var5 && var4 >= 12 && (var10 = scaleAlpha(var15, var7)) >>> 24 > 0) {
         int var9 = var2 + Math.max(4, var4 * 45 / 100);
         var0.method_25296(var1 + 1, var2 + 1, var1 + var3 - 1, var9, var10, var10 & 16777215);
      }

      if (var5 && var3 > 4) {
         if (var8 && ThemeRenderer.isFoxGlass()) {
            Gfx.gradientH(var0, var1 + 2, var2 + 1, var3 - 4, 1.0F, scaleAlpha(-285250790, var7), scaleAlpha(-587662596, var7));
         } else {
            var10 = scaleAlpha(var14, var7);
            if (var10 >>> 24 > 0) {
               var0.method_25294(var1 + 2, var2 + 1, var1 + var3 - 2, var2 + 2, var10);
            }
         }

         int var20;
         if ((var20 = scaleAlpha(1140850688, var7)) >>> 24 > 0 && var4 > 6) {
            var0.method_25294(var1 + 2, var2 + var4 - 2, var1 + var3 - 2, var2 + var4 - 1, var20);
         }
      }

      if (var19 >>> 24 > 0) {
         var0.method_25294(var1 + 1, var2, var1 + var3 - 1, var2 + 1, var19);
         var0.method_25294(var1 + 1, var2 + var4 - 1, var1 + var3 - 1, var2 + var4, var19);
         var0.method_25294(var1, var2 + 1, var1 + 1, var2 + var4 - 1, var19);
         var0.method_25294(var1 + var3 - 1, var2 + 1, var1 + var3, var2 + var4 - 1, var19);
      }
   }

   private static float updateHover(class_339 var0, boolean var1) {
      long var2 = System.nanoTime();
      if (lastFrameNanos == 0L) {
         lastFrameNanos = var2;
         frameEpoch = 1L;
         frameStep = 0.25F;
      } else {
         long var4 = var2 - lastFrameNanos;
         if (var4 > 2000000L) {
            float var6 = (float)var4 * 1.0E-9F;
            if (var6 > 0.05F) {
               var6 = 0.05F;
            }

            frameStep = clamp01(var6 * 14.0F);
            lastFrameNanos = var2;
            frameEpoch++;
         }
      }

      int var9 = System.identityHashCode(var0);
      if (var9 == 0) {
         var9 = 1;
      }

      int var5 = (var9 ^ var9 >>> 16) & 127;
      int var10 = -1;

      for (int var7 = 0; var7 < 8; var7++) {
         int var8 = var5 + var7 & 127;
         if (HOVER_KEYS[var8] == var9) {
            var10 = var8;
            break;
         }

         if (HOVER_KEYS[var8] == 0 || frameEpoch - HOVER_EPOCHS[var8] > 180L) {
            var10 = var8;
            break;
         }
      }

      if (var10 < 0) {
         var10 = var5;
      }

      if (HOVER_KEYS[var10] != var9) {
         HOVER_KEYS[var10] = var9;
         HOVER_VALS[var10] = var1 ? 1.0F : 0.0F;
      } else {
         float var11 = var1 ? 1.0F : 0.0F;
         float var12 = HOVER_VALS[var10];
         var12 += (var11 - var12) * frameStep;
         if (Math.abs(var11 - var12) < 0.005F) {
            var12 = var11;
         }

         HOVER_VALS[var10] = var12;
      }

      HOVER_EPOCHS[var10] = frameEpoch;
      return HOVER_VALS[var10];
   }

   private static float clamp01(float var0) {
      return var0 < 0.0F ? 0.0F : (var0 > 1.0F ? 1.0F : var0);
   }

   private static int scaleAlpha(int var0, float var1) {
      if (var1 >= 0.999F) {
         return var0;
      }

      if (var1 <= 0.001F) {
         return var0 & 16777215;
      }

      int var2 = (int)((var0 >>> 24 & 0xFF) * var1);
      if (var2 < 0) {
         var2 = 0;
      } else if (var2 > 255) {
         var2 = 255;
      }

      return var2 << 24 | var0 & 16777215;
   }

   private static int lerpArgb(int var0, int var1, float var2) {
      if (var2 <= 0.001F) {
         return var0;
      }

      if (var2 >= 0.999F) {
         return var1;
      }

      int var3 = var0 >>> 24 & 0xFF;
      int var4 = var0 >>> 16 & 0xFF;
      int var5 = var0 >>> 8 & 0xFF;
      int var6 = var0 & 0xFF;
      int var7 = var1 >>> 24 & 0xFF;
      int var8 = var1 >>> 16 & 0xFF;
      int var9 = var1 >>> 8 & 0xFF;
      int var10 = var1 & 0xFF;
      int var11 = var3 + (int)((var7 - var3) * var2);
      int var12 = var4 + (int)((var8 - var4) * var2);
      int var13 = var5 + (int)((var9 - var5) * var2);
      int var14 = var6 + (int)((var10 - var6) * var2);
      return var11 << 24 | var12 << 16 | var13 << 8 | var14;
   }
}
