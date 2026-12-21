package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_332;

public final class AmbientMusicBackground {
   private static final float TRANSITION_SECONDS = 0.8F;
   private static final int GRADIENT_STRIPS = 16;
   private static int fromPrimary = -14796150;
   private static int fromSecondary = -13418155;
   private static int fromBase = -16315886;
   private static int targetPrimary = -14796150;
   private static int targetSecondary = -13418155;
   private static int targetBase = -16315886;
   private static int curPrimary = -14796150;
   private static int curSecondary = -13418155;
   private static int curBase = -16315886;
   private static float lerpElapsed = 0.8F;
   private static float driftTime = 0.0F;
   private static float beatGlow = 0.0F;
   private static long lastTickNanos = System.nanoTime();
   private static long lastTickFrameId = -1L;

   private AmbientMusicBackground() {
   }

   public static void tickPalette() {
      long var0 = Anim.frameId();
      if (var0 != lastTickFrameId) {
         lastTickFrameId = var0;
         long var2 = System.nanoTime();
         float var4 = Math.min(0.1F, Math.max(0.0F, (float)(var2 - lastTickNanos) / 1.0E9F));
         lastTickNanos = var2;
         CoverArt.ready();
         int var5 = CoverArt.adaptivePrimary();
         int var6 = CoverArt.adaptiveSecondary();
         int var7 = CoverArt.adaptiveBase();
         if (var5 != targetPrimary || var6 != targetSecondary || var7 != targetBase) {
            fromPrimary = curPrimary;
            fromSecondary = curSecondary;
            fromBase = curBase;
            targetPrimary = var5;
            targetSecondary = var6;
            targetBase = var7;
            lerpElapsed = 0.0F;
         }

         if (lerpElapsed < 0.8F) {
            lerpElapsed = Math.min(0.8F, lerpElapsed + var4);
            float var8 = lerpElapsed / 0.8F;
            curPrimary = Col.lerp(fromPrimary, targetPrimary, var8);
            curSecondary = Col.lerp(fromSecondary, targetSecondary, var8);
            curBase = Col.lerp(fromBase, targetBase, var8);
         } else {
            curPrimary = targetPrimary;
            curSecondary = targetSecondary;
            curBase = targetBase;
         }

         boolean var11 = MediaManager.get().isPlaying();
         driftTime += var4 * (var11 ? 1.0F : 0.42F);
         float var9 = var11 ? 1.0F : 0.0F;
         float var10 = 1.0F - (float)Math.exp(-var4 * 4.0F);
         beatGlow = beatGlow + (var9 - beatGlow) * var10;
      }
   }

   public static int currentPrimary() {
      return curPrimary;
   }

   public static int currentSecondary() {
      return curSecondary;
   }

   public static int currentBase() {
      return curBase;
   }

   public static void render(class_332 var0, int var1, int var2, float var3) {
      if (var0 != null && var1 > 0 && var2 > 0 && !(var3 <= 0.005F)) {
         tickPalette();
         boolean var4 = Gfx.isUltraPerf();
         int var5 = curBase;
         int var6 = curPrimary;
         int var7 = curSecondary;
         if (var4) {
            int var35 = Col.alpha(Col.lerp(var5, var6, 0.36F), var3);
            int var36 = Col.alpha(Col.lerp(var5, var7, 0.24F), var3);
            int var37 = Col.alpha(var5, var3);
            int var38 = var2 / 2;
            var0.method_25296(0, 0, var1, var38, var35, var36);
            var0.method_25296(0, var38, var1, var2, var36, var37);
            int var39 = Col.alpha(-16513525, var3 * 0.36F);
            int var40 = Col.alpha(-16579319, var3 * 0.44F);
            var0.method_25296(0, 0, var1, var2, var39, var40);
         } else {
            int var8 = Col.alpha(Col.lerp(var5, var6, 0.46F), var3);
            int var9 = Col.alpha(Col.lerp(var5, var7, 0.34F), var3);
            int var10 = Col.alpha(Col.lerp(var5, var7, 0.28F), var3);
            int var11 = Col.alpha(Col.lerp(var5, var6, 0.38F), var3);
            int var12 = Col.alpha(Col.lerp(var5, var7, 0.22F), var3);
            int var13 = Col.alpha(Col.lerp(var5, var6, 0.18F), var3);
            int var14 = Math.round(var2 * 0.52F);

            for (int var15 = 0; var15 < 16; var15++) {
               int var16 = var1 * var15 / 16;
               int var17 = var1 * (var15 + 1) / 16;
               if (var17 > var16) {
                  float var18 = (var15 + 0.5F) / 16.0F;
                  int var19 = Col.lerp(var8, var9, var18);
                  int var20 = Col.lerp(var10, var11, var18);
                  int var21 = Col.lerp(var12, var13, var18);
                  var0.method_25296(var16, 0, var17, var14, var19, var20);
                  var0.method_25296(var16, var14, var17, var2, var20, var21);
               }
            }

            float var41 = Math.max((float)var1, (float)var2);
            float var42 = driftTime;
            float var43 = 0.5F + 0.5F * (float)Math.sin(var42 * 1.45F);
            float var44 = var1 * (0.68F + 0.16F * (float)Math.sin(var42 * 0.27F));
            float var45 = var2 * (0.34F + 0.18F * (float)Math.cos(var42 * 0.21F));
            float var46 = var41 * (0.46F + 0.03F * var43 * beatGlow);
            float var47 = var1 * (0.28F + 0.16F * (float)Math.cos(var42 * 0.23F + 1.2F));
            float var22 = var2 * (0.66F + 0.16F * (float)Math.sin(var42 * 0.19F + 0.7F));
            float var23 = var41 * (0.42F + 0.025F * (1.0F - var43) * beatGlow);
            float var24 = var1 * (0.5F + 0.2F * (float)Math.sin(var42 * 0.34F + 2.4F));
            float var25 = var2 * (0.48F + 0.2F * (float)Math.cos(var42 * 0.29F + 1.9F));
            float var26 = var41 * 0.3F;
            var0.method_44379(0, 0, var1, var2);

            try {
               Gfx.blob(var0, var44, var45, var46, Col.alpha(var6, var3 * (0.24F + 0.06F * beatGlow)));
               Gfx.blob(var0, var47, var22, var23, Col.alpha(var7, var3 * (0.21F + 0.05F * beatGlow)));
               int var27 = Col.lerp(var6, var7, 0.5F);
               Gfx.blob(var0, var24, var25, var26, Col.alpha(Col.brighten(var27, 0.18F), var3 * (0.14F + 0.05F * var43 * beatGlow)));
            } finally {
               var0.method_44380();
            }

            int var48 = Col.alpha(-16513525, var3 * 0.37F);
            int var28 = Col.alpha(-16447474, var3 * 0.34F);
            int var29 = Col.alpha(-16579319, var3 * 0.44F);
            var0.method_25296(0, 0, var1, var14, var48, var28);
            var0.method_25296(0, var14, var1, var2, var28, var29);
            int var30 = Col.alpha(-16645112, var3 * 0.22F);
            int var31 = Col.alpha(-16645112, 0.0F);
            int var32 = Math.max(24, var2 / 5);
            var0.method_25296(0, 0, var1, var32, var30, var31);
            var0.method_25296(0, var2 - var32, var1, var2, var31, var30);
         }
      }
   }
}
