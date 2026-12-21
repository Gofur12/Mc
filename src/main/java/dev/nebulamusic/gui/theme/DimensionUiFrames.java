package dev.nebulamusicmusic.gui.theme;

import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_5321;
import net.minecraft.class_638;

public final class DimensionUiFrames {
   public static final int OW_BG_TOP = -569368038;
   public static final int OW_BG_BOT = -367912425;
   public static final int OW_EMERALD = -11870592;
   public static final int OW_MOSS = -14498466;
   public static final int OW_SKY = -13058568;
   public static final int OW_OAK_AMBER = -278748;
   public static final int OW_STONE_BOT = -14731220;
   public static final int NT_BG_TOP = -501151217;
   public static final int NT_BG_BOT = -334297848;
   public static final int NT_CRIMSON = -298619;
   public static final int NT_MAGMA = -1096636;
   public static final int NT_GOLD = -680437;
   public static final int NT_GOLD_BRIGHT = -139193;
   public static final int NT_ASH_BOT = -10742497;
   public static final int ED_BG_TOP = -468580061;
   public static final int ED_BG_BOT = -301530350;
   public static final int ED_PURPUR = -4160260;
   public static final int ED_MAGENTA = -1541639;
   public static final int ED_ENDER_CYAN = -9967367;
   public static final int ED_END_STONE = -1383753;
   public static final int ED_VOID_BOT = -12903837;

   private DimensionUiFrames() {
   }

   public static boolean isThemed(NebulaConfig.UiFrameTheme var0) {
      return var0 != null && var0 != NebulaConfig.UiFrameTheme.DEFAULT;
   }

   public static NebulaConfig.UiFrameTheme resolveActive(NebulaConfig.UiFrameTheme var0) {
      if (var0 == null || var0 == NebulaConfig.UiFrameTheme.DEFAULT) {
         return NebulaConfig.UiFrameTheme.DEFAULT;
      }

      if (var0 != NebulaConfig.UiFrameTheme.AUTO) {
         return var0;
      }

      try {
         class_310 var1 = class_310.method_1551();
         class_638 var2 = var1 != null ? var1.field_1687 : null;
         if (var2 != null) {
            class_5321 var3 = var2.method_27983();
            if (var3 == class_1937.field_25180) {
               return NebulaConfig.UiFrameTheme.NETHER;
            }

            if (var3 == class_1937.field_25181) {
               return NebulaConfig.UiFrameTheme.END;
            }
         }
      } catch (Throwable var4) {
      }

      return NebulaConfig.UiFrameTheme.OVERWORLD;
   }

   public static String label(NebulaConfig.UiFrameTheme var0) {
      NebulaConfig.UiFrameTheme var1 = var0 == null ? NebulaConfig.UiFrameTheme.DEFAULT : var0;
      return Ui.tr(var1.langKey);
   }

   public static String shortLabel(NebulaConfig.UiFrameTheme var0) {
      NebulaConfig.UiFrameTheme var1 = resolveActive(var0);
      if (var0 == NebulaConfig.UiFrameTheme.AUTO) {
         return switch (var1) {
            case NETHER -> "Auto (Nether)";
            case END -> "Auto (End)";
            default -> "Auto (Overworld)";
         };
      } else {
         return label(var1);
      }
   }

   public static int accentColor(NebulaConfig.UiFrameTheme var0) {
      NebulaConfig.UiFrameTheme var1 = resolveActive(var0);

      return switch (var1) {
         case NETHER -> -298619;
         case END -> -4160260;
         case OVERWORLD -> -11870592;
         default -> ThemeRenderer.getAccent();
      };
   }

   public static int secondaryColor(NebulaConfig.UiFrameTheme var0) {
      NebulaConfig.UiFrameTheme var1 = resolveActive(var0);

      return switch (var1) {
         case NETHER -> -680437;
         case END -> -9967367;
         case OVERWORLD -> -13058568;
         default -> ThemeRenderer.getAccentSecondary();
      };
   }

   public static void drawFramedBox(
      class_332 var0,
      NebulaConfig.UiFrameTheme var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      int var9,
      boolean var10,
      boolean var11
   ) {
      if (var0 != null && !(var4 <= 0.5F) && !(var5 <= 0.5F) && !(var8 <= 0.01F)) {
         NebulaConfig.UiFrameTheme var12 = resolveActive(var1);
         if (var12 == NebulaConfig.UiFrameTheme.DEFAULT) {
            ThemeRenderer.drawPanel(var0, var2, var3, var4, var5, var10 ? var6 : 0.0F, var8);
         } else {
            float var13 = var10 ? var6 : 0.0F;
            float var14 = Math.max(0.55F, Math.min(2.0F, var7));
            boolean var15 = Gfx.isUltraPerf();
            int var16;
            int var17;
            int var18;
            int var19;
            int var20;
            int var21;
            switch (var12) {
               case NETHER:
                  var16 = -501151217;
                  var17 = -334297848;
                  var18 = -298619;
                  var19 = -680437;
                  var20 = -1096636;
                  var21 = -10742497;
                  break;
               case OVERWORLD:
                  var16 = -569368038;
                  var17 = -367912425;
                  var18 = -11870592;
                  var19 = -13058568;
                  var20 = -14498466;
                  var21 = -14731220;
                  break;
               default:
                  var16 = -468580061;
                  var17 = -301530350;
                  var18 = -4160260;
                  var19 = -9967367;
                  var20 = -1541639;
                  var21 = -12903837;
            }

            if (var9 != 0) {
               var19 = Col.lerp(var19, var9, 0.45F);
               var18 = Col.lerp(var18, var9, 0.25F);
            }

            if (!var15 && var10 && var4 >= 40.0F && var5 >= 14.0F) {
               float var22 = var11 ? 0.14F : 0.17F;
               Gfx.glow(var0, var2, var3, var4, var5, var13, (var11 ? 5.0F : 3.2F) * var14, Col.alpha(var18, var8 * var22));
            }

            if (var13 < 0.4F) {
               if (var15) {
                  Gfx.rect(var0, var2, var3, var4, var5, Col.alpha(var16, var8));
               } else {
                  Gfx.gradientV(var0, var2, var3, var4, var5, Col.alpha(var16, var8), Col.alpha(var17, var8));
               }
            } else {
               Gfx.roundGradient(var0, var2, var3, var4, var5, var13, Col.alpha(var16, var8), Col.alpha(var17, var8));
            }

            if (!var15 && var4 > 20.0F && var5 > 12.0F) {
               float var25 = Math.min(var5 * 0.42F, (var11 ? 26.0F : 12.0F) * var14);
               float var23 = Math.max(1.0F, 1.2F * var14);
               float var24 = var13 > 1.0F ? Math.max(1.5F, var13 - 1.0F) : 0.0F;
               if (var12 == NebulaConfig.UiFrameTheme.OVERWORLD) {
                  Gfx.roundGradient(var0, var2 + var23, var3 + 0.8F, var4 - var23 * 2.0F, var25, var24, Col.alpha(-11870592, var8 * 0.16F), 16777215);
               } else if (var12 == NebulaConfig.UiFrameTheme.NETHER) {
                  Gfx.roundGradient(
                     var0, var2 + var23, var3 + var5 - var25 - 0.8F, var4 - var23 * 2.0F, var25, var24, 16777215, Col.alpha(-1096636, var8 * 0.2F)
                  );
               } else {
                  Gfx.roundGradient(var0, var2 + var23, var3 + 0.8F, var4 - var23 * 2.0F, var25, var24, Col.alpha(-4160260, var8 * 0.15F), 16777215);
               }
            }

            drawDecorations(var0, var12, var2, var3, var4, var5, var13, var14, var8, var18, var19, var20, var21, var15, var11);
         }
      }
   }

   public static void drawFrameOverlay(
      class_332 var0,
      NebulaConfig.UiFrameTheme var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      int var9,
      boolean var10,
      boolean var11
   ) {
      if (var0 != null && !(var4 <= 0.5F) && !(var5 <= 0.5F) && !(var8 <= 0.01F)) {
         NebulaConfig.UiFrameTheme var12 = resolveActive(var1);
         if (var12 != NebulaConfig.UiFrameTheme.DEFAULT) {
            float var13 = var10 ? var6 : 0.0F;
            float var14 = Math.max(0.55F, Math.min(2.0F, var7));
            boolean var15 = Gfx.isUltraPerf();
            int var16;
            int var17;
            int var18;
            int var19;
            switch (var12) {
               case NETHER:
                  var16 = -298619;
                  var17 = -680437;
                  var18 = -1096636;
                  var19 = -298619;
                  break;
               case OVERWORLD:
                  var16 = -11870592;
                  var17 = -13058568;
                  var18 = -14498466;
                  var19 = -278748;
                  break;
               default:
                  var16 = -4160260;
                  var17 = -9967367;
                  var18 = -1541639;
                  var19 = -9967367;
            }

            if (var9 != 0) {
               var17 = Col.lerp(var17, var9, 0.45F);
            }

            if (!var15 && var4 > 24.0F && var5 > 14.0F) {
               float var20 = Math.min(var5 * 0.25F, (var11 ? 18.0F : 9.0F) * var14);
               float var21 = Math.max(1.2F, 1.4F * var14);
               float var22 = var13 > 1.2F ? Math.max(1.0F, var13 - 1.0F) : 0.0F;
               if (var12 == NebulaConfig.UiFrameTheme.OVERWORLD) {
                  Gfx.roundGradient(var0, var2 + var21, var3 + 1.0F, var4 - var21 * 2.0F, var20, var22, Col.alpha(-11870592, var8 * 0.14F), 16777215);
               } else if (var12 == NebulaConfig.UiFrameTheme.NETHER) {
                  Gfx.roundGradient(
                     var0, var2 + var21, var3 + var5 - var20 - 1.0F, var4 - var21 * 2.0F, var20, var22, 16777215, Col.alpha(-1096636, var8 * 0.16F)
                  );
               } else {
                  Gfx.roundGradient(var0, var2 + var21, var3 + 1.0F, var4 - var21 * 2.0F, var20, var22, Col.alpha(-4160260, var8 * 0.13F), 16777215);
               }
            }

            drawDecorations(var0, var12, var2, var3, var4, var5, var13, var14, var8, var16, var17, var18, var19, var15, var11);
         }
      }
   }

   private static void drawDecorations(
      class_332 var0,
      NebulaConfig.UiFrameTheme var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      int var9,
      int var10,
      int var11,
      int var12,
      boolean var13,
      boolean var14
   ) {
      float var15 = (var14 ? 1.15F : 0.95F) * Math.min(1.35F, Math.max(0.75F, var7));
      if (!var13 && !(var6 < 0.4F) && !Gfx.inWorld()) {
         Gfx.roundOutlineSpecular(
            var0,
            var2,
            var3,
            var4,
            var5,
            var6,
            var15,
            Col.alpha(var9, var8 * 0.95F),
            Col.alpha(var10, var8 * 0.92F),
            Col.alpha(var11, var8 * 0.85F),
            Col.alpha(var12, var8 * 0.82F)
         );
      } else {
         Gfx.roundOutline(var0, var2, var3, var4, var5, var6, var15, Col.alpha(var9, var8 * 0.92F));
      }

      if (!(var4 < 24.0F) && !(var5 < 12.0F)) {
         switch (var1) {
            case NETHER:
               drawNetherOrnaments(var0, var2, var3, var4, var5, var6, var7, var8, var13, var14);
               break;
            case END:
               drawEndOrnaments(var0, var2, var3, var4, var5, var6, var7, var8, var13, var14);
               break;
            case OVERWORLD:
               drawOverworldOrnaments(var0, var2, var3, var4, var5, var6, var7, var8, var13, var14);
         }
      }
   }

   private static void drawOverworldOrnaments(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8, boolean var9
   ) {
      float var10 = Math.max(3.5F * var6, Math.min(var3 * 0.18F, var5 * 0.72F + 2.5F * var6));
      float var11 = var3 - var10 * 2.0F;
      float var12 = Math.max(1.0F, 1.35F * var6);
      if (var11 > 8.0F) {
         Gfx.gradientH(var0, var1 + var10, var2 + 0.8F, var11, var12, Col.alpha(-11870592, var7 * 0.88F), Col.alpha(-13058568, var7 * 0.75F));
         if (!var8 && var11 > 34.0F) {
            float var13 = Math.max(1.2F, 1.5F * var6);
            Gfx.rect(var0, var1 + var10 + 4.0F * var6, var2 + 0.8F + var12, var13 * 1.4F, var13, Col.alpha(-11870592, var7 * 0.62F));
            Gfx.rect(var0, var1 + var3 - var10 - 8.0F * var6, var2 + 0.8F + var12, var13 * 1.4F, var13, Col.alpha(-13058568, var7 * 0.56F));
            if (var9 && var11 > 96.0F) {
               Gfx.rect(var0, var1 + var3 * 0.5F - var13, var2 + 0.8F + var12, var13 * 2.0F, var13 * 0.9F, Col.alpha(-11870592, var7 * 0.5F));
            }
         }
      }

      float var17 = Math.max(1.4F, (var9 ? 2.4F : 1.7F) * var6);
      float var14 = Math.max(2.0F * var6, Math.min(var5 * 0.42F + 1.4F * var6, 6.5F * var6));
      if (var3 > var14 * 2.0F + 10.0F && var4 > var14 * 2.0F + 4.0F) {
         int var15 = Col.alpha(-278748, var7 * 0.92F);
         int var16 = Col.alpha(-11870592, var7 * 0.92F);
         Gfx.rect(var0, var1 + var14, var2 + var14, var17, var17, var15);
         Gfx.rect(var0, var1 + var3 - var14 - var17, var2 + var14, var17, var17, var16);
         Gfx.rect(var0, var1 + var14, var2 + var4 - var14 - var17, var17, var17, Col.alpha(-14498466, var7 * 0.78F));
         Gfx.rect(var0, var1 + var3 - var14 - var17, var2 + var4 - var14 - var17, var17, var17, var15);
      }
   }

   private static void drawNetherOrnaments(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8, boolean var9
   ) {
      float var10 = Math.max(1.0F, (var9 ? 1.5F : 1.15F) * var6);
      float var11 = Math.min(var9 ? 12.0F * var6 : 7.0F * var6, Math.min(var3 * 0.18F, var4 * 0.34F));
      float var12 = Math.max(1.4F, Math.min(var5 * 0.36F + 1.0F, 5.2F * var6));
      int var13 = Col.alpha(-680437, var7 * 0.94F);
      int var14 = Col.alpha(-298619, var7 * 0.88F);
      if (var11 >= 2.5F && var3 > var12 * 2.0F + var11 * 2.0F && var4 > var12 * 2.0F + var11) {
         Gfx.rect(var0, var1 + var12, var2 + var12, var11, var10, var13);
         Gfx.rect(var0, var1 + var12, var2 + var12, var10, var11, var13);
         Gfx.rect(var0, var1 + var3 - var12 - var11, var2 + var12, var11, var10, var13);
         Gfx.rect(var0, var1 + var3 - var12 - var10, var2 + var12, var10, var11, var13);
         Gfx.rect(var0, var1 + var12, var2 + var4 - var12 - var10, var11, var10, var14);
         Gfx.rect(var0, var1 + var12, var2 + var4 - var12 - var11, var10, var11, var14);
         Gfx.rect(var0, var1 + var3 - var12 - var11, var2 + var4 - var12 - var10, var11, var10, var14);
         Gfx.rect(var0, var1 + var3 - var12 - var10, var2 + var4 - var12 - var11, var10, var11, var14);
      }

      float var15 = Math.max(4.5F * var6, var5 * 0.72F + 2.5F * var6);
      float var16 = var3 - var15 * 2.0F;
      if (var16 > 10.0F) {
         float var17 = var8 ? 0.78F : 0.62F + 0.3F * (float)Math.sin(Anim.seconds() * 3.1);
         Gfx.gradientH(var0, var1 + var15, var2 + var4 - var10 - 0.7F, var16, var10, Col.alpha(-1096636, var7 * var17), Col.alpha(-680437, var7 * var17));
      }

      if (!var8 && var4 >= 18.0F && var3 >= 64.0F) {
         double var25 = Anim.seconds();
         float var19 = Math.max(1.2F, 1.45F * var6);

         for (int var20 = 0; var20 < (var9 ? 3 : 2); var20++) {
            float var21 = (float)((var25 * (0.42 + var20 * 0.13) + var20 * 0.37) % 1.0);
            float var22 = var20 % 2 == 0 ? var1 + 1.8F * var6 : var1 + var3 - 1.8F * var6 - var19;
            float var23 = var2 + var4 - 4.0F * var6 - var21 * Math.max(6.0F, var4 - 8.0F * var6);
            float var24 = (float)Math.sin(var21 * Math.PI) * 0.85F * var7;
            if (var24 > 0.05F) {
               Gfx.rect(var0, var22, var23, var19, var19, Col.alpha(var20 == 1 ? -139193 : -298619, var24));
            }
         }
      }
   }

   private static void drawEndOrnaments(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8, boolean var9
   ) {
      float var10 = Math.max(1.6F, (var9 ? 2.8F : 2.0F) * var6);
      float var11 = Math.max(0.9F, var10 * 0.52F);
      float var12 = Math.max(1.8F * var6, Math.min(var5 * 0.4F + 1.2F * var6, 6.2F * var6));
      if (var3 > var12 * 2.0F + 10.0F && var4 > var12 * 2.0F + 4.0F) {
         int var13 = Col.alpha(-4160260, var7 * 0.95F);
         int var14 = Col.alpha(-9967367, var7 * 0.95F);
         drawCrystalCorner(var0, var1 + var12, var2 + var12, var10, var11, var13, var14);
         drawCrystalCorner(var0, var1 + var3 - var12 - var10, var2 + var12, var10, var11, var13, var14);
         drawCrystalCorner(var0, var1 + var12, var2 + var4 - var12 - var10, var10, var11, var13, var14);
         drawCrystalCorner(var0, var1 + var3 - var12 - var10, var2 + var4 - var12 - var10, var10, var11, var13, var14);
      }

      float var19 = Math.max(5.0F * var6, var5 * 0.72F + 3.0F * var6);
      float var20 = var3 - var19 * 2.0F;
      float var15 = Math.max(0.95F, 1.15F * var6);
      if (var20 > 12.0F) {
         float var16 = Math.min(var20 * 0.34F, (var9 ? 36.0F : 18.0F) * var6);
         float var17 = var1 + var3 * 0.5F - var16 * 0.5F;
         float var18 = var8 ? 0.8F : 0.58F + 0.34F * (float)Math.sin(Anim.seconds() * 2.4);
         Gfx.gradientH(var0, var17, var2 + 0.8F, var16, var15, Col.alpha(-4160260, var7 * var18), Col.alpha(-9967367, var7 * var18));
         if (var4 > 22.0F) {
            Gfx.gradientH(
               var0, var17, var2 + var4 - var15 - 0.8F, var16, var15, Col.alpha(-9967367, var7 * var18 * 0.85F), Col.alpha(-1541639, var7 * var18 * 0.85F)
            );
         }
      }

      if (!var8 && var4 >= 28.0F && var3 >= 64.0F) {
         float var21 = Math.min(var4 * 0.28F, (var9 ? 18.0F : 9.0F) * var6);
         float var22 = var2 + (var4 - var21) * 0.5F;
         float var23 = Math.max(1.0F, 1.25F * var6);
         Gfx.rect(var0, var1 + 0.9F, var22, var23, var21, Col.alpha(-1541639, var7 * 0.58F));
         Gfx.rect(var0, var1 + var3 - 0.9F - var23, var22, var23, var21, Col.alpha(-9967367, var7 * 0.58F));
      }
   }

   private static void drawCrystalCorner(class_332 var0, float var1, float var2, float var3, float var4, int var5, int var6) {
      Gfx.rect(var0, var1, var2, var3, var3, var5);
      float var7 = (var3 - var4) * 0.5F;
      Gfx.rect(var0, var1 + var7, var2 + var7, var4, var4, var6);
   }

   public static void drawSettingsPreview(class_332 var0, NebulaConfig.UiFrameTheme var1, String var2, float var3, float var4, float var5, float var6, float var7) {
      if (var0 != null && !(var5 < 24.0F) && !(var6 < 18.0F) && !(var7 <= 0.02F)) {
         NebulaConfig.UiFrameTheme var8 = resolveActive(var1);
         float var9 = ThemeRenderer.radius(8.0F, 2.5F);
         if (isThemed(var1)) {
            drawFramedBox(var0, var1, var3, var4, var5, var6, var9, 1.0F, var7, 0, true, false);
         } else {
            ThemeRenderer.drawPanel(var0, var3, var4, var5, var6, var9, var7);
         }

         int var10 = accentColor(var1);
         int var11 = secondaryColor(var1);
         String var12 = var2 + " · " + shortLabel(var1);
         Gfx.circle(var0, var3 + 11.0F, var4 + 10.5F, 3.0F, Col.alpha(var10, var7));
         Gfx.text(
            var0, Gfx.ellipsize(var12, Ui.FB, 6.8F, var5 - 76.0F), Ui.FB, var3 + 18.0F, var4 + 7.2F, 6.8F, Col.alpha(ThemeRenderer.getTextPrimary(), var7)
         );

         String var13 = switch (var8) {
            case NETHER -> "NETHER";
            case END -> "THE END";
            case OVERWORLD -> "OPEN WORLD";
            default -> "THEME";
         };
         float var14 = Math.max(40.0F, Gfx.textWidth(var13, Ui.FB, 5.4F) + 10.0F);
         float var15 = var3 + var5 - var14 - 8.0F;
         Gfx.round(var0, var15, var4 + 6.0F, var14, 10.0F, ThemeRenderer.radius(5.0F, 2.0F), Col.alpha(var10, var7 * 0.22F));
         Gfx.roundOutline(var0, var15, var4 + 6.0F, var14, 10.0F, ThemeRenderer.radius(5.0F, 2.0F), 0.6F, Col.alpha(var11, var7 * 0.85F));
         Gfx.textCentered(var0, var13, Ui.FB, var15 + var14 * 0.5F, var4 + 8.0F, 5.4F, Col.alpha(var10, var7));
         String var16 = "XYZ 128, 64, -240  ·  HP 20/20  ·  !sr Lagu Favorit";
         Gfx.text(
            var0,
            Gfx.ellipsize(var16, Ui.F, 6.2F, var5 - 18.0F),
            Ui.F,
            var3 + 10.0F,
            var4 + var6 - 13.0F,
            6.2F,
            Col.alpha(ThemeRenderer.getTextMuted(), var7 * 0.92F)
         );
      }
   }
}
