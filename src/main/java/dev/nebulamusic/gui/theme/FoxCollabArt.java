package dev.nebulamusicmusic.gui.theme;

import dev.nebulamusicmusic.gui.Ui;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class FoxCollabArt {
   public static final int FOX_ORANGE = -38118;
   public static final int FOX_ORANGE_WARM = -290244;
   public static final int FOX_AMBER = -278748;
   public static final int SNOW_WHITE = -460036;
   public static final int DARK_SLATE = -14800581;
   public static final int DEEP_SLATE = -15788246;
   private static final class_2960 VANILLA_FOX_TEX = class_2960.method_60656("textures/entity/fox/fox.png");
   private static final class_2960 VANILLA_FOX_SLEEP_TEX = class_2960.method_60656("textures/entity/fox/fox_sleep.png");
   private static final int FOX_TEX_W = 48;
   private static final int FOX_TEX_H = 32;
   private static final int SNOW_COUNT = 26;

   private FoxCollabArt() {
   }

   private static void drawSubTexPx(class_332 var0, class_2960 var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10) {
      if (var0 != null && var4 > 0 && var5 > 0 && Col.a(var10) > 0) {
         float var11 = Gfx.scale();
         var0.method_51448().pushMatrix();

         try {
            var0.method_51448().scale(1.0F / var11, 1.0F / var11);
            var0.method_25293(class_10799.field_56883, var1, var2, var3, var6, var7, var4, var5, var8, var9, 48, 32, var10);
         } finally {
            var0.method_51448().popMatrix();
         }
      }
   }

   private static void drawVanillaFoxHead(class_332 var0, class_2960 var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      if (var0 != null && !(var4 <= 2.0F) && !(var7 <= 0.02F)) {
         float var8 = Gfx.scale();
         int var9 = Math.max(8, Math.round(var4 * var8));
         int var10 = Math.round(var2 * var8) - var9 / 2;
         int var11 = Math.round(var3 * var8) - var9 / 2;
         int var12 = var10;
         int var13 = var10 + Math.round(var9 * 2.0F / 8.0F);
         int var14 = var10 + Math.round(var9 * 6.0F / 8.0F);
         int var15 = var10 + var9;
         int var16 = var11;
         int var17 = var11 + Math.round(var9 * 2.0F / 8.0F);
         int var18 = var11 + Math.round(var9 * 6.0F / 8.0F);
         int var19 = var11 + var9;
         int var20 = Math.round(var5 * var8);
         int var21 = Math.round(var6 * var8);
         int var22 = Col.alpha(-1, var7);
         drawSubTexPx(var0, var1, var12, var16 - var20, Math.max(1, var13 - var12), Math.max(1, var17 - var16), 8, 1, 2, 2, var22);
         drawSubTexPx(var0, var1, var14, var16 - var21, Math.max(1, var15 - var14), Math.max(1, var17 - var16), 15, 1, 2, 2, var22);
         drawSubTexPx(var0, var1, var12, var17, Math.max(1, var15 - var12), Math.max(1, var19 - var17), 8, 11, 8, 6, var22);
         drawSubTexPx(var0, var1, var13, var18, Math.max(1, var14 - var13), Math.max(1, var19 - var18), 10, 21, 4, 2, var22);
      }
   }

   public static void renderSnowParticles(class_332 var0, float var1, float var2, float var3) {
      if (var0 != null && !(var1 <= 0.0F) && !(var2 <= 0.0F) && !(var3 <= 0.02F) && !Gfx.isUltraPerf()) {
         double var4 = Anim.seconds();

         for (int var6 = 0; var6 < 26; var6++) {
            float var7 = Anim.hash01(var6 * 31L + 7L);
            float var8 = Anim.hash01(var6 * 67L + 13L);
            float var9 = Anim.hash01(var6 * 97L + 29L);
            float var10 = 0.024F + var7 * 0.028F;
            float var11 = (float)(((var8 + var4 * var10) % 1.0 + 1.0) % 1.0);
            float var12 = (float)Math.sin(var4 * (0.65 + var9 * 0.9) + var6 * 1.7) * (6.0F + var7 * 10.0F);
            float var13 = ((var7 * var1 + var12) % var1 + var1) % var1;
            float var14 = var11 * var2;
            float var15 = Math.max(1.0F, 1.1F + var9 * 1.2F);
            float var16 = Math.min(1.0F, Math.min(var11 * 6.0F, (1.0F - var11) * 6.0F));
            float var17 = var3 * var16 * (0.14F + var8 * 0.2F);
            if (!(var17 <= 0.015F)) {
               Gfx.rect(var0, var13 - var15 * 0.5F, var14 - var15 * 0.5F, var15, var15, Col.alpha(-460036, var17));
            }
         }
      }
   }

   public static void drawFoxPanelEars(class_332 var0, float var1, float var2, float var3, float var4) {
      if (var0 != null && !(var4 <= 0.02F) && !(var3 < 54.0F)) {
         float var5 = Math.min(18.0F, Math.max(10.0F, var3 * 0.075F));
         float var6 = var3 >= 180.0F ? 6.0F : 5.0F;
         float var7 = Gfx.scale();
         int var8 = Math.max(2, Math.round(var6 * var7));
         int var9 = Col.alpha(-1, var4 * 0.96F);
         int var10 = Math.round((var1 + var5) * var7);
         int var11 = Math.round((var1 + var3 - var5 - var6) * var7);
         int var12 = Math.round((var2 - var6 + 0.5F) * var7);
         drawSubTexPx(var0, VANILLA_FOX_TEX, var10, var12, var8, var8, 8, 1, 2, 2, var9);
         drawSubTexPx(var0, VANILLA_FOX_TEX, var11, var12, var8, var8, 15, 1, 2, 2, var9);
      }
   }

   public static void drawFoxCornerTail(class_332 var0, float var1, float var2, float var3) {
      if (var0 != null && !(var1 < 140.0F) && !(var2 < 100.0F) && !(var3 <= 0.02F)) {
         float var4 = Math.max(12.0F, Math.min(16.0F, Math.min(var1, var2) * 0.048F));
         float var5 = var1 - var4 * 0.5F - 10.0F;
         float var6 = var2 - var4 * 0.5F - 9.0F;
         drawVanillaFoxHead(var0, VANILLA_FOX_TEX, var5, var6, var4, 0.0F, 0.0F, var3 * 0.55F);
      }
   }

   public static void drawFoxHeadIcon(class_332 var0, float var1, float var2, float var3, float var4, int var5, float var6) {
      if (var0 != null && !(var3 <= 2.0F) && !(var6 <= 0.02F)) {
         float var7 = 0.0F;
         float var8 = 0.0F;
         if (var4 > 0.12F) {
            float var9 = Math.min(1.0F, (var4 - 0.12F) / 0.88F);
            double var10 = Anim.seconds();
            float var12 = Math.max(0.55F, var3 * 0.11F) * var9;
            var7 = var12 * (float)(0.5 + 0.5 * Math.sin(var10 * 18.0));
            var8 = var12 * (float)(0.5 + 0.5 * Math.sin(var10 * 18.0 + 1.05));
            if (!Gfx.isUltraPerf()) {
               int var13 = var5 != 0 ? var5 : -38118;
               Gfx.roundOutline(var0, var1 - var3 * 0.58F, var2 - var3 * 0.6F, var3 * 1.16F, var3 * 1.16F, 2.0F, 0.8F, Col.alpha(var13, var6 * 0.42F * var9));
            }
         }

         drawVanillaFoxHead(var0, VANILLA_FOX_TEX, var1, var2, var3, var7, var8, var6);
      }
   }

   public static void drawSleepingFoxCover(class_332 var0, float var1, float var2, float var3, float var4, float var5, boolean var6) {
      if (var0 != null && !(var3 <= 4.0F) && !(var5 <= 0.02F)) {
         Gfx.roundGradient(var0, var1, var2, var3, var3, var4, Col.alpha(2014254890, var5), Col.alpha(-1744236258, var5));
         Gfx.roundOutlineSpecular(
            var0,
            var1,
            var2,
            var3,
            var3,
            var4,
            0.9F,
            Col.alpha(-38118, var5 * 0.88F),
            Col.alpha(-460036, var5 * 0.82F),
            Col.alpha(-38118, var5 * 0.48F),
            Col.alpha(-460036, var5 * 0.38F)
         );
         float var7 = var1 + var3 * 0.5F;
         float var8 = var6 && !Gfx.isUltraPerf() ? (float)Math.sin(Anim.seconds() * 2.2) * Math.max(0.25F, var3 * 0.012F) : 0.0F;
         float var9 = var2 + var3 * 0.52F + var8;
         float var10 = Math.max(8.0F, var3 * 0.68F);
         drawVanillaFoxHead(var0, VANILLA_FOX_SLEEP_TEX, var7, var9, var10, 0.0F, 0.0F, var5);
         if (var6 && var3 >= 34.0F) {
            float var11 = var3 / 48.0F;
            float var12 = (float)Math.sin(Anim.seconds() * 2.2) * 1.2F * var11;
            Gfx.text(var0, "z", Ui.FB, var1 + var3 * 0.78F, var2 + var3 * 0.14F + var12, Math.max(4.8F, 5.8F * var11), Col.alpha(-460036, var5 * 0.78F));
         }
      }
   }

   public static void drawFoxTailVisualizer(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, boolean var7, float var8) {
      if (var0 != null && !(var3 < 24.0F) && !(var4 < 8.0F) && !(var8 <= 0.02F)) {
         byte var9 = 18;
         float var10 = 1.6F;
         float var11 = Math.max(1.8F, (var3 - var10 * (var9 - 1)) / var9);
         double var12 = Anim.seconds();
         float var14 = var7 ? Math.max(0.14F, Math.min(1.0F, var5 * 1.65F + var6 * 0.65F)) : 0.08F;

         for (int var15 = 0; var15 < var9; var15++) {
            float var16 = (float)var15 / (var9 - 1);
            float var17 = (float)Math.sin(var16 * Math.PI) * (0.68F + 0.32F * (1.0F - var16));
            float var18 = var7
               ? (float)(0.5 + 0.5 * Math.sin(var12 * 9.5 - var16 * 5.8 + var15 * 0.35))
               : (float)(0.5 + 0.5 * Math.sin(var12 * 2.0 - var16 * 3.0));
            float var19 = var16 < 0.45F ? var6 * 0.55F : var5 * 0.55F;
            float var20 = Math.max(0.12F, Math.min(1.0F, 0.16F + var17 * (0.42F + var18 * 0.45F) * var14 + var19 * var17));
            float var21 = Math.max(2.2F, var4 * var20);
            float var22 = var1 + var15 * (var11 + var10);
            float var23 = (float)Math.sin(var16 * Math.PI * 1.15) * (var4 * 0.16F);
            float var24 = var2 + var4 - var21 - var23 * 0.45F;
            int var25;
            if (var16 < 0.52F) {
               var25 = Col.lerp(-38118, -278748, var16 / 0.52F);
            } else {
               var25 = Col.lerp(-278748, -460036, (var16 - 0.52F) / 0.48F);
            }

            Gfx.round(var0, var22, var24, var11, var21, 1.0F, Col.alpha(var25, var8 * (var7 ? 0.94F : 0.52F)));
         }
      }
   }

   public static float measureCollabBadgeW(String var0) {
      String var1 = var0 == null ? "Nebula × Ozy" : var0;
      return Gfx.textWidth(var1, Ui.FB, 5.8F) + 21.0F;
   }

   public static void drawCollabBadge(class_332 var0, float var1, float var2, float var3, String var4, float var5) {
      if (var0 != null && !(var5 <= 0.02F)) {
         String var6 = var4 == null ? "Nebula × Ozy" : var4;
         float var7 = measureCollabBadgeW(var6);
         float var8 = Math.min(var3 * 0.5F, 7.5F);
         Gfx.roundGradient(var0, var1, var2, var7, var3, var8, Col.alpha(1947146026, var5), Col.alpha(-2012671714, var5));
         Gfx.roundOutlineSpecular(
            var0,
            var1,
            var2,
            var7,
            var3,
            var8,
            0.85F,
            Col.alpha(-38118, var5 * 0.92F),
            Col.alpha(-460036, var5 * 0.86F),
            Col.alpha(-38118, var5 * 0.45F),
            Col.alpha(-460036, var5 * 0.35F)
         );
         drawFoxHeadIcon(var0, var1 + 8.5F, var2 + var3 * 0.5F, Math.min(9.5F, var3 * 0.68F), 0.0F, -38118, var5);
         Gfx.text(var0, var6, Ui.FB, var1 + 15.5F, var2 + (var3 - 5.8F) * 0.5F - 0.2F, 5.8F, Col.alpha(-460036, var5));
      }
   }
}
