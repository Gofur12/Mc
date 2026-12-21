package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Col;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class Icons {
   private static final Map<String, class_2960> CACHE = new HashMap<>();

   private Icons() {
   }

   private static class_2960 tex(String var0) {
      return CACHE.computeIfAbsent(var0, var0x -> Nebula.id("textures/gui/icons/" + var0x + ".png"));
   }

   public static void draw(class_332 var0, String var1, float var2, float var3, float var4, int var5) {
      if (Col.a(var5) >= 4) {
         if ("stream".equals(var1)) {
            drawStreamVector(var0, var2, var3, var4, var5);
         } else if ("extra_hud".equals(var1)) {
            drawExtraHudVector(var0, var2, var3, var4, var5);
         } else if ("nebula_key".equals(var1)) {
            drawKeyVector(var0, var2, var3, var4, var5);
         } else if ("eye".equals(var1)) {
            drawEyeVector(var0, var2, var3, var4, var5, false);
         } else if ("eye_off".equals(var1)) {
            drawEyeVector(var0, var2, var3, var4, var5, true);
         } else {
            float var8 = Gfx.scale();
            int var9 = Math.max(1, Math.round(var4 * var8));
            class_2960 var10 = tex(var1);
            int var6;
            if (!Gfx.isUltraPerf()
               && ThemeRenderer.isGlassTheme()
               && (var5 >> 16 & 0xFF) + (var5 >> 8 & 0xFF) + (var5 & 0xFF) > 270
               && Col.a(var6 = Col.alpha(1426063360, Col.a(var5) / 255.0F)) >= 4) {
               var0.method_51448().pushMatrix();
               var0.method_51448().translate(var2 + 0.45F, var3 + 0.55F);
               var0.method_51448().scale(1.0F / var8, 1.0F / var8);
               var0.method_25293(class_10799.field_56883, var10, -var9 / 2, -var9 / 2, 0.0F, 0.0F, var9, var9, 64, 64, 64, 64, var6);
               var0.method_51448().popMatrix();
            }

            var0.method_51448().pushMatrix();
            var0.method_51448().translate(var2, var3);
            var0.method_51448().scale(1.0F / var8, 1.0F / var8);
            var0.method_25293(class_10799.field_56883, var10, -var9 / 2, -var9 / 2, 0.0F, 0.0F, var9, var9, 64, 64, 64, 64, var5);
            var0.method_51448().popMatrix();
         }
      }
   }

   private static void drawKeyVector(class_332 var0, float var1, float var2, float var3, int var4) {
      float var5 = Math.max(0.85F, var3 * 0.115F);
      float var6 = Math.max(1.8F, var3 * 0.22F);
      float var7 = var1 - var3 * 0.24F;
      Gfx.roundOutline(var0, var7 - var6, var2 - var6, var6 * 2.0F, var6 * 2.0F, var6, var5, var4);
      float var8 = var7 + var6 * 0.85F;
      float var9 = var1 + var3 * 0.42F;
      Gfx.line(var0, var8, var2, var9, var2, var5, var4);
      Gfx.line(var0, var9 - var3 * 0.14F, var2, var9 - var3 * 0.14F, var2 + var3 * 0.18F, var5, var4);
      Gfx.line(var0, var9, var2, var9, var2 + var3 * 0.22F, var5, var4);
   }

   private static void drawEyeVector(class_332 var0, float var1, float var2, float var3, int var4, boolean var5) {
      float var6 = Math.max(0.8F, var3 * 0.11F);
      float var7 = Math.max(3.2F, var3 * 0.46F);
      float var8 = Math.max(1.8F, var3 * 0.26F);
      int var9 = Col.alpha(var4, Col.a(var4) / 255.0F * 0.85F);
      Gfx.line(var0, var1 - var7, var2, var1, var2 - var8, var6, var9);
      Gfx.line(var0, var1, var2 - var8, var1 + var7, var2, var6, var9);
      Gfx.line(var0, var1 - var7, var2, var1, var2 + var8, var6, var9);
      Gfx.line(var0, var1, var2 + var8, var1 + var7, var2, var6, var9);
      Gfx.circle(var0, var1, var2, Math.max(1.1F, var3 * 0.15F), var4);
      if (var5) {
         Gfx.line(var0, var1 - var7 * 0.9F, var2 + var8 * 1.15F, var1 + var7 * 0.9F, var2 - var8 * 1.15F, var6, var4);
      }
   }

   private static void drawExtraHudVector(class_332 var0, float var1, float var2, float var3, int var4) {
      float var5 = Math.max(7.0F, var3 * 0.96F);
      float var6 = Math.max(6.5F, var3 * 0.86F);
      float var7 = var1 - var5 * 0.5F;
      float var8 = var2 - var6 * 0.5F;
      float var9 = Math.max(0.75F, var3 * 0.095F);
      int var10 = Col.alpha(var4, Col.a(var4) / 255.0F * 0.72F);
      Gfx.roundOutline(var0, var7, var8, var5, var6 * 0.44F, Math.max(1.2F, var3 * 0.16F), var9, var10);
      Gfx.roundOutline(var0, var7, var8 + var6 * 0.54F, var5, var6 * 0.46F, Math.max(1.2F, var3 * 0.16F), var9, var4);
      Gfx.round(var0, var7 + var5 * 0.16F, var8 + var6 * 0.16F, var5 * 0.45F, Math.max(1.0F, var9 * 1.15F), 0.5F, var4);
      Gfx.round(var0, var7 + var5 * 0.18F, var8 + var6 * 0.72F, var5 * 0.64F, Math.max(1.1F, var9 * 1.25F), 0.5F, var4);
   }

   private static void drawStreamVector(class_332 var0, float var1, float var2, float var3, int var4) {
      float var5 = Math.max(3.5F, var3 * 0.5F);
      float var6 = Math.max(0.85F, var3 * 0.11F);
      int var7 = Col.alpha(var4, Col.a(var4) / 255.0F * 0.85F);
      Gfx.circle(var0, var1, var2, Math.max(1.2F, var5 * 0.25F), var4);

      for (byte var8 = -1; var8 <= 1; var8 += 2) {
         float var9 = var5 * 0.58F;
         float var10 = var5 * 0.96F;
         Gfx.line(var0, var1 + var8 * var9 * 0.65F, var2 - var9 * 0.65F, var1 + var8 * var9, var2, var6, var7);
         Gfx.line(var0, var1 + var8 * var9, var2, var1 + var8 * var9 * 0.65F, var2 + var9 * 0.65F, var6, var7);
         Gfx.line(var0, var1 + var8 * var10 * 0.62F, var2 - var10 * 0.82F, var1 + var8 * var10, var2, var6, var4);
         Gfx.line(var0, var1 + var8 * var10, var2, var1 + var8 * var10 * 0.62F, var2 + var10 * 0.82F, var6, var4);
      }
   }
}
