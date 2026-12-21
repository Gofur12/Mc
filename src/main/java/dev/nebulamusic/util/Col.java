package dev.nebulamusicmusic.util;

public final class Col {
   private Col() {
   }

   public static int a(int var0) {
      return var0 >>> 24;
   }

   public static int r(int var0) {
      return var0 >> 16 & 0xFF;
   }

   public static int g(int var0) {
      return var0 >> 8 & 0xFF;
   }

   public static int b(int var0) {
      return var0 & 0xFF;
   }

   public static int argb(int var0, int var1, int var2, int var3) {
      return clamp(var0) << 24 | clamp(var1) << 16 | clamp(var2) << 8 | clamp(var3);
   }

   private static int clamp(int var0) {
      return var0 < 0 ? 0 : (var0 > 255 ? 255 : var0);
   }

   public static int alpha(int var0, float var1) {
      if (var1 >= 1.0F) {
         return var0;
      } else {
         return var1 <= 0.0F ? var0 & 16777215 : (int)((var0 >>> 24) * var1) << 24 | var0 & 16777215;
      }
   }

   public static int withAlpha(int var0, int var1) {
      return clamp(var1) << 24 | var0 & 16777215;
   }

   public static int lerp(int var0, int var1, float var2) {
      if (var2 <= 0.0F) {
         return var0;
      }

      if (var2 >= 1.0F) {
         return var1;
      }

      int var3 = var0 >>> 24;
      int var4 = var0 >> 16 & 0xFF;
      int var5 = var0 >> 8 & 0xFF;
      int var6 = var0 & 0xFF;
      int var7 = clamp((int)(var3 + ((var1 >>> 24) - var3) * var2));
      int var8 = clamp((int)(var4 + ((var1 >> 16 & 0xFF) - var4) * var2));
      int var9 = clamp((int)(var5 + ((var1 >> 8 & 0xFF) - var5) * var2));
      int var10 = clamp((int)(var6 + ((var1 & 0xFF) - var6) * var2));
      return var7 << 24 | var8 << 16 | var9 << 8 | var10;
   }

   public static int brighten(int var0, float var1) {
      return lerp(var0, var0 & 0xFF000000 | 16777215, var1);
   }

   public static int darken(int var0, float var1) {
      return lerp(var0, var0 & 0xFF000000, var1);
   }

   public static int hsv(float var0, float var1, float var2) {
      int var3 = 0;
      int var4 = 0;
      int var5 = 0;
      if (var1 == 0.0F) {
         var3 = var4 = var5 = (int)(var2 * 255.0F + 0.5F);
      } else {
         float var6 = (var0 - (float)Math.floor(var0)) * 6.0F;
         float var7 = var6 - (float)Math.floor(var6);
         float var8 = var2 * (1.0F - var1);
         float var9 = var2 * (1.0F - var1 * var7);
         float var10 = var2 * (1.0F - var1 * (1.0F - var7));
         switch ((int)var6) {
            case 0:
               var3 = (int)(var2 * 255.0F + 0.5F);
               var4 = (int)(var10 * 255.0F + 0.5F);
               var5 = (int)(var8 * 255.0F + 0.5F);
               break;
            case 1:
               var3 = (int)(var9 * 255.0F + 0.5F);
               var4 = (int)(var2 * 255.0F + 0.5F);
               var5 = (int)(var8 * 255.0F + 0.5F);
               break;
            case 2:
               var3 = (int)(var8 * 255.0F + 0.5F);
               var4 = (int)(var2 * 255.0F + 0.5F);
               var5 = (int)(var10 * 255.0F + 0.5F);
               break;
            case 3:
               var3 = (int)(var8 * 255.0F + 0.5F);
               var4 = (int)(var9 * 255.0F + 0.5F);
               var5 = (int)(var2 * 255.0F + 0.5F);
               break;
            case 4:
               var3 = (int)(var10 * 255.0F + 0.5F);
               var4 = (int)(var8 * 255.0F + 0.5F);
               var5 = (int)(var2 * 255.0F + 0.5F);
               break;
            case 5:
               var3 = (int)(var2 * 255.0F + 0.5F);
               var4 = (int)(var8 * 255.0F + 0.5F);
               var5 = (int)(var9 * 255.0F + 0.5F);
         }
      }

      return 0xFF000000 | (var3 & 0xFF) << 16 | (var4 & 0xFF) << 8 | var5 & 0xFF;
   }

   public static float[] toHsv(int var0) {
      int var1 = var0 >> 16 & 0xFF;
      int var2 = var0 >> 8 & 0xFF;
      int var3 = var0 & 0xFF;
      int var4 = var1 > var2 ? var1 : var2;
      if (var3 > var4) {
         var4 = var3;
      }

      int var5 = var1 < var2 ? var1 : var2;
      if (var3 < var5) {
         var5 = var3;
      }

      float var6 = var4 / 255.0F;
      float var7 = var4 != 0 ? (float)(var4 - var5) / var4 : 0.0F;
      float var8;
      if (var7 == 0.0F) {
         var8 = 0.0F;
      } else {
         float var9 = (float)(var4 - var1) / (var4 - var5);
         float var10 = (float)(var4 - var2) / (var4 - var5);
         float var11 = (float)(var4 - var3) / (var4 - var5);
         if (var1 == var4) {
            var8 = var11 - var10;
         } else if (var2 == var4) {
            var8 = 2.0F + var9 - var11;
         } else {
            var8 = 4.0F + var10 - var9;
         }

         var8 /= 6.0F;
         if (var8 < 0.0F) {
            var8++;
         }
      }

      return new float[]{var8, var7, var6};
   }
}
