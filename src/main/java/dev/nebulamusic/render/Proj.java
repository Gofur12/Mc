package dev.nebulamusicmusic.render;

import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import org.joml.Vector3fc;

public final class Proj {
   public static volatile float fovFromRenderer = Float.NaN;
   public static double cx;
   public static double cy;
   public static double cz;
   public static float yaw;
   public static float pitch;
   public static float width;
   public static float height;
   private static double fx;
   private static double fy;
   private static double fz;
   private static double rx;
   private static double ry;
   private static double rz;
   private static double ux;
   private static double uy;
   private static double uz;
   private static double focal;
   private static double focalBase = 1.0;

   private Proj() {
   }

   public static void update(float var0, float var1) {
      class_310 var2 = class_310.method_1551();
      class_4184 var3 = var2.field_1773.method_19418();
      class_243 var4 = var3.method_71156();
      cx = var4.field_1352;
      cy = var4.field_1351;
      cz = var4.field_1350;
      yaw = var3.method_19330();
      pitch = var3.method_19329();
      width = var0;
      height = var1;
      Vector3fc var5 = var3.method_19335();
      Vector3fc var6 = var3.method_19336();
      Vector3fc var7 = var3.method_35689();
      fx = var5.x();
      fy = var5.y();
      fz = var5.z();
      ux = var6.x();
      uy = var6.y();
      uz = var6.z();
      rx = -var7.x();
      ry = -var7.y();
      rz = -var7.z();
      float var8 = fovFromRenderer;
      if (Float.isNaN(var8) || var8 < 1.0F || var8 > 179.0F) {
         var8 = ((Integer)var2.field_1690.method_41808().method_41753()).intValue();
      }

      focal = var1 / 2.0 / Math.tan(Math.toRadians(var8) / 2.0);
      focalBase = var1 / 2.0 / Math.tan(Math.toRadians(((Integer)var2.field_1690.method_41808().method_41753()).intValue()) / 2.0);
   }

   public static double focal() {
      return focal;
   }

   public static double zoomComp() {
      return focal <= 0.0 ? 1.0 : Math.pow(focalBase / focal, 0.85);
   }

   public static double[] dir(float var0, float var1) {
      double[] var2 = new double[3];
      dir(var0, var1, var2);
      return var2;
   }

   public static void dir(float var0, float var1, double[] var2) {
      double var3 = Math.toRadians(var0);
      double var5 = Math.toRadians(var1);
      double var7 = Math.cos(var5);
      var2[0] = -Math.sin(var3) * var7;
      var2[1] = -Math.sin(var5);
      var2[2] = Math.cos(var3) * var7;
   }

   public static boolean projectRel(double var0, double var2, double var4, double[] var6) {
      double var7 = var0 * fx + var2 * fy + var4 * fz;
      if (var7 < 0.05) {
         return false;
      }

      double var9 = var0 * rx + var2 * ry + var4 * rz;
      double var11 = var0 * ux + var2 * uy + var4 * uz;
      double var13 = focal / var7;
      var6[0] = width / 2.0 + var9 * var13;
      var6[1] = height / 2.0 - var11 * var13;
      var6[2] = var7;
      var6[3] = var13;
      return true;
   }

   public static void unproject(float var0, float var1, float var2, float[] var3) {
      double var4 = (var0 - width / 2.0) / focal;
      double var6 = -(var1 - height / 2.0) / focal;
      var3[0] = (float)((fx + var4 * rx + var6 * ux) * var2);
      var3[1] = (float)((fy + var4 * ry + var6 * uy) * var2);
      var3[2] = (float)((fz + var4 * rz + var6 * uz) * var2);
   }

   public static boolean project(double var0, double var2, double var4, double[] var6) {
      return projectRel(var0 - cx, var2 - cy, var4 - cz, var6);
   }

   public static boolean onScreen(double[] var0, double var1) {
      return var0[0] > -var1 && var0[0] < width + var1 && var0[1] > -var1 && var0[1] < height + var1;
   }
}
