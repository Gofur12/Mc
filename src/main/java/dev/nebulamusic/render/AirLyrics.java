package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.mixin.GameRendererAccessor;
import dev.nebulamusicmusic.util.Col;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5250;
import net.minecraft.class_758;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_4597.class_4598;
import net.minecraft.class_758.class_4596;
import org.joml.Matrix4f;

final class AirLyrics {
   private static final float GLYPH = 9.25F;
   private static final int LIGHT = 15728880;
   private static final Random RND = new Random();
   private static long lastNs;
   private static boolean pit;
   private static long pitSince;
   private static long pitCheck;
   private static long lastRender;
   private static long seq = -1L;
   private static AirLyrics.SkyLine active;
   private static final List<AirLyrics.SkyLine> exiting = new ArrayList<>();
   private static Lyrics.Line activeLine;
   private static double lastSide;
   private static final float[][] SLOTS = new float[][]{
      {-22.0F, 7.0F},
      {20.0F, -4.0F},
      {-6.0F, -12.0F},
      {16.0F, 12.0F},
      {-26.0F, -8.0F},
      {8.0F, 4.0F},
      {-14.0F, 14.0F},
      {26.0F, 6.0F},
      {2.0F, -16.0F},
      {-18.0F, 0.0F},
      {12.0F, -10.0F},
      {-8.0F, 9.0F}
   };
   private static final float BLOCKS_PER_UNIT = 0.062F;
   private static final List<AirLyrics.Word> WORDS = new ArrayList<>();
   private static Lyrics.Line fLine;
   private static int fChunk = -1;
   private static int lastSlot = -1;
   private static int prevSlot = -1;
   private static String[] fChunks = new String[0];
   private static int[] fChunkOf = new int[0];

   private AirLyrics() {
   }

   static boolean handles(NebulaConfig var0) {
      return var0.lyricsStyle == NebulaConfig.LyricsStyle.SKY;
   }

   static boolean inPit() {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1687 == null) {
         return false;
      }

      long var2 = System.currentTimeMillis();
      if (var2 - pitCheck < 100L) {
         return pit;
      }

      pitCheck = var2;
      boolean var0 = !var1.field_1687.method_8311(class_2338.method_49637(Proj.cx, Proj.cy, Proj.cz).method_10084());
      if (var0 != pit) {
         if (pitSince == 0L) {
            pitSince = var2;
         }

         if (var2 - pitSince > 1000L) {
            pit = var0;
            pitSince = 0L;
         }
      } else {
         pitSince = 0L;
      }

      return pit;
   }

   static void clear() {
      active = null;
      exiting.clear();
      activeLine = null;
      WORDS.clear();
      fLine = null;
      fChunk = -1;
   }

   static void render(class_4587 var0, class_4597 var1, class_6415 var2) {
      class_310 var3 = class_310.method_1551();
      if (System.currentTimeMillis() - lastRender > 500L) {
         clear();
      }

      lastRender = System.currentTimeMillis();
      NebulaConfig var4 = ConfigManager.get();
      MediaManager var5 = MediaManager.get();
      long var6 = System.nanoTime();
      if (lastNs == 0L) {
         float var10000 = 0.016F;
      } else {
         Math.min(0.1F, (float)(var6 - lastNs) / 1.0E9F);
      }

      lastNs = var6;
      if (var5.songSeq() != seq) {
         seq = var5.songSeq();
         clear();
      }

      Matrix4f var9 = var0.method_23760().method_23761();
      float var10 = Math.max(0.0F, Math.min(1.0F, var4.textOpacity)) * Hud.focusA;
      if (var4.lyricsStyle == NebulaConfig.LyricsStyle.SKY) {
         WORDS.clear();
      } else {
         active = null;
         exiting.clear();
         activeLine = null;
         floating(var3, var4, var5, var1, var9, var2, var10);
      }
   }

   private static String font(NebulaConfig var0) {
      return var0.font != null && !var0.font.isEmpty() ? var0.font : "righteous";
   }

   private static float widthU(String var0, String var1) {
      return Fonts.unitWidth(var0, var1, class_310.method_1551().field_1772) * 9.25F;
   }

   private static void text(Matrix4f var0, String var1, String var2, float var3, float var4, float var5, int var6, float var7, class_4597 var8, class_6415 var9) {
      if (!(var7 <= 0.03F)) {
         float var10 = Fonts.height(var2);
         float var11 = 9.25F / var10;
         Matrix4f var12 = new Matrix4f(var0).translate(var3, var4, var5).scale(var11, var11, var11);
         class_5250 var13 = Fonts.text(var1, var2);
         float var14 = 4.5F / var11 - var10 / 2.0F + var10 * Fonts.yShift(var2, ConfigManager.get().allCaps);
         int var15 = Col.alpha(0xFF000000 | var6 & 16777215, Math.min(1.0F, var7));
         if (var15 >>> 24 >= 8) {
            class_310.method_1551().field_1772.method_27522(var13, 0.0F, var14, var15, false, var12, var8, var9, 0, 15728880);
         }
      }
   }

   private static boolean skyOpen(class_310 var0) {
      return var0.field_1687 == null || var0.field_1687.method_8311(class_2338.method_49637(Proj.cx, Proj.cy, Proj.cz).method_10084());
   }

   private static double skyEl(NebulaConfig var0, boolean var1) {
      double var2 = -Proj.pitch + 3.0F;
      return var0.showUnderground && !var1 ? var2 : Math.max(-6.0, Math.min(60.0, var2));
   }

   private static double degPerUnit(class_310 var0, NebulaConfig var1) {
      double var2 = Math.max(1, var0.method_22683().method_4502());
      double var4 = var2 / 2.0 / Math.tan(Math.toRadians(35.0));
      return Math.toDegrees(1.6 * var1.lyricsScale / var4);
   }

   private static double angDiff(double var0, double var2) {
      return ((var0 - var2) % 360.0 + 540.0) % 360.0 - 180.0;
   }

   private static void sky(class_310 var0, NebulaConfig var1, MediaManager var2, class_4597 var3, Matrix4f var4, class_6415 var5, float var6, float var7) {
      Lyrics var8 = var2.lyrics();
      long var9 = System.currentTimeMillis();
      long var11 = var2.position() + 60L;
      Lyrics.Line var13 = null;
      if (var8 != null
         && var2.isPlaybackReady()
         && var2.position() >= 0L
         && (var13 = var8.lastStartedBefore(var11)) != null
         && (var11 > var13.end + 400L || var13.words.isEmpty() || var13.text.isBlank())) {
         var13 = null;
      }

      String var14 = font(var1);
      double var15 = degPerUnit(var0, var1);
      boolean var17 = skyOpen(var0);
      if (var13 != activeLine) {
         if (active != null) {
            active.exitAt = var9;
            exiting.add(active);
         }

         active = null;
         activeLine = var13;
         if (var13 != null) {
            active = new AirLyrics.SkyLine(var13, Proj.yaw, skyEl(var1, var17), var15, var14);
         }
      }

      exiting.removeIf(var2x -> var9 - var2x.exitAt > 520L);

      while (exiting.size() > 1) {
         exiting.remove(0);
      }

      class_6415 var18 = var1.showUnderground && !var17 ? class_6415.field_33994 : var5;
      double var19 = WorldLyrics.skyDistance() * 0.9;
      GpuBufferSlice var21 = null;

      try {
         var21 = RenderSystem.getShaderFog();
         class_758 var22 = ((GameRendererAccessor)var0.field_1773).nebula$fogRenderer();
         RenderSystem.setShaderFog(var22.method_71109(class_4596.field_60101));
      } catch (Throwable var28) {
         var21 = null;
      }

      try {
         int var31 = Themes.current().main() & 16777215;

         for (AirLyrics.SkyLine var24 : exiting) {
            drawLine(var1, var3, var4, var24, var31, -1, var9, var6, var15, var19, var14, var18, var7, var17);
         }

         if (active != null) {
            drawLine(var1, var3, var4, active, var31, active.line.wordAt(var11), var9, var6, var15, var19, var14, var18, var7, var17);
         }

         if (var3 instanceof class_4598 var32) {
            var32.method_22993();
         }
      } finally {
         if (var21 != null) {
            RenderSystem.setShaderFog(var21);
         }
      }
   }

   private static void drawLine(
      NebulaConfig var0,
      class_4597 var1,
      Matrix4f var2,
      AirLyrics.SkyLine var3,
      int var4,
      int var5,
      long var6,
      float var8,
      double var9,
      double var11,
      String var13,
      class_6415 var14,
      float var15,
      boolean var16
   ) {
      if (!var0.viewLock && var3.exitAt == 0L) {
         double var21 = angDiff(Proj.yaw, var3.baseAz);
         double var23 = 1.0 - Math.exp(-3.0 * var8);
         if (Math.abs(var21) > 26.0) {
            var3.baseAz = var3.baseAz + (var21 - Math.signum(var21) * 26.0) * var23;
         }

         double var19;
         double var25 = 1.0 - Math.exp(-(Math.abs(var19 = skyEl(var0, var16) - var3.baseEl) > 6.0 ? 4.0 : 1.5) * var8);
         var3.baseEl += var19 * var25;
      }

      float var17;
      float var18;
      if (!((var18 = (1.0F - outCubic(var17 = var3.exitAt == 0L ? 0.0F : clamp01((float)(var6 - var3.exitAt) / 480.0F))) * var15) <= 0.01F)) {
         int var95 = var3.line.words.size();
         int var20 = var3.exitAt != 0L ? var95 : var5;
         float var96 = (float)(Math.toRadians(var9) * var11);
         float var22 = widthU(" ", var13);
         int var97 = Col.lerp(0xFF000000 | var4, -16120300, 0.75F) & 16777215;
         long var24 = !exiting.isEmpty() && var3.exitAt == 0L ? 420L : 0L;
         float var26 = var0.beatGlow ? Hud.beat : 0.0F;

         for (AirLyrics.Chunk var28 : var3.chunks) {
            if (var3.exitAt != 0L || var28.from <= var20) {
               float var45 = var96 * var28.size;
               double var46 = Math.toRadians(var3.baseAz + var28.offAz);
               double var48 = Math.toRadians(var3.baseEl + var28.offEl + outCubic(var17) * 3.0F);
               double var50 = -Math.sin(var46) * Math.cos(var48);
               double var52 = Math.sin(var48);
               double var54 = Math.cos(var46) * Math.cos(var48);
               double var56 = -Math.cos(var46);
               double var58 = -Math.sin(var46);
               double var60 = -var58 * var52;
               double var62 = var58 * var50 - var56 * var54;
               double var64 = var56 * var52;
               double var66 = Math.cos(var28.yawTilt);
               double var68 = Math.sin(var28.yawTilt);
               double var70 = var56 * var66 + var50 * var68;
               double var72 = var52 * var68;
               double var74 = var58 * var66 + var54 * var68;
               double var76 = Math.cos(var28.roll);
               double var43;
               double var78 = var72 * var76 + var62 * (var43 = Math.sin(var28.roll));
               double var37;
               double var39;
               double var41;
               double var80 = var78 * (var41 = var64 * var76 - var74 * var43)
                  - (var39 = var74 * var76 + var64 * var43) * (var37 = var62 * var76 - var72 * var43);
               double var29;
               double var31;
               double var33;
               double var35;
               if (var80 * var50
                     + (var35 = var39 * (var33 = var60 * var76 - var70 * var43) - (var31 = var70 * var76 + var60 * var43) * var41) * var52
                     + (var29 = var31 * var37 - var78 * var33) * var54
                  > 0.0) {
                  var80 = -var80;
                  var35 = -var35;
                  var29 = -var29;
               }

               Matrix4f var82 = new Matrix4f(var2)
                  .mul(
                     new Matrix4f(
                        (float)var31 * var45,
                        (float)var78 * var45,
                        (float)var39 * var45,
                        0.0F,
                        (float)(-var33) * var45,
                        (float)(-var37) * var45,
                        (float)(-var41) * var45,
                        0.0F,
                        (float)var80 * var45,
                        (float)var35 * var45,
                        (float)var29 * var45,
                        0.0F,
                        (float)(var50 * var11),
                        (float)(var52 * var11),
                        (float)(var54 * var11),
                        1.0F
                     )
                  );
               float var83 = -var28.widthU / 2.0F;

               for (int var84 = var28.from; var84 < var28.to; var84++) {
                  String var86 = Lyrics.show(var3.line.words.get(var84).text);
                  float var87 = widthU(var86, var13);
                  boolean var85 = var3.exitAt != 0L || var84 <= var20;
                  if (var85 && var3.shown[var84] == 0L) {
                     var3.shown[var84] = Math.max(var6, var3.born + var24);
                  }

                  if (!var85) {
                     var83 += var87 + var22;
                  } else {
                     float var89 = clamp01((float)(var6 - var3.shown[var84]) / 450.0F);
                     float var90 = outCubic(var89);
                     float var91 = var90 * var18;
                     boolean var92 = var3.exitAt == 0L && var84 == var20;
                     Matrix4f var93 = new Matrix4f(var82);
                     if (var92 && var26 > 0.01F) {
                        float var94 = 1.0F + 0.07F * var26;
                        var93.translate(var83 + var87 / 2.0F, 0.0F, 0.0F).scale(var94, var94, 1.0F).translate(-(var83 + var87 / 2.0F), 0.0F, 0.0F);
                     }

                     var93.translate(var83, -4.5F + (1.0F - var90) * 3.0F, 0.0F);
                     text(var93, var86, var13, 0.0F, 0.9F, 0.0F, var97, var91 * 0.55F, var1, var14);
                     if (var0.glow) {
                        float var98 = 5.5F;
                        Halo.draw(
                           var93,
                           -var98,
                           -var98 * 0.8F,
                           var87 + var98,
                           9.0F + var98 * 0.8F,
                           Col.alpha(0xFF000000 | var4, var91 * (var92 ? 0.42F : 0.26F)),
                           var1
                        );
                     }

                     int var99 = Col.lerp(0xFF000000 | var4, -1, var92 ? 0.6F : 0.2F) & 16777215;
                     text(var93, var86, var13, 0.0F, 0.0F, 0.12F, var99, var91, var1, var14);
                     var83 += var87 + var22;
                  }
               }
            }
         }
      }
   }

   private static float sz(NebulaConfig var0) {
      return 1.6F * var0.lyricsScale / 1.7F;
   }

   private static void floating(class_310 var0, NebulaConfig var1, MediaManager var2, class_4597 var3, Matrix4f var4, class_6415 var5, float var6) {
      long var10 = System.currentTimeMillis();
      class_243 var12 = new class_243(Proj.cx, Proj.cy, Proj.cz);
      boolean var13 = false;
      Lyrics var14 = var2.lyrics();
      long var7;
      Lyrics.Line var9;
      if (var14 != null
         && var2.isPlaybackReady()
         && var2.position() >= 0L
         && !var14.lines.isEmpty()
         && (var9 = var14.lastStartedBefore(var7 = var2.position())) != null
         && var7 <= var9.end + 450L) {
         var13 = update(var1, var9, var7, var12, var10);
      }

      if (!var13) {
         for (AirLyrics.Word var16 : WORDS) {
            if (var16.gone == 0L) {
               var16.gone = var10;
            }
         }
      }

      float var17 = 2200.0F;
      WORDS.removeIf(var3x -> var3x.gone != 0L && (float)(var10 - var3x.gone) > var17);
      draw(var1, var3, var4, var12, var10, var17, var5, var6);
   }

   private static boolean update(NebulaConfig var0, Lyrics.Line var1, long var2, class_243 var4, long var5) {
      if (var1.text != null && !var1.text.isBlank() && !var1.words.isEmpty()) {
         int var7 = var1.words.size();
         if (var1 != fLine) {
            fLine = var1;
            fChunk = -1;
            buildChunks(var1);
         }

         if (fChunks.length == 0) {
            return false;
         }

         int var8 = Math.max(0, Math.min(var7 - 1, var1.wordAt(var2)));
         int var9 = Math.max(0, Math.min(fChunks.length - 1, fChunkOf[Math.min(var8, fChunkOf.length - 1)]));
         if (var9 > fChunk) {
            if (var9 - fChunk > 2) {
               fChunk = var9 - 1;
            }

            while (fChunk < var9) {
               spawn(fChunks[++fChunk], var0, var4, var5);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static void buildChunks(Lyrics.Line var0) {
      int var1 = var0.words.size();
      ArrayList<String> var2 = new ArrayList();
      int[] var3 = new int[var1];
      int var4 = 0;

      while (var4 < var1) {
         String var6 = clean(var0.words.get(var4).text);
         if (var6.isEmpty()) {
            var3[var4] = var2.isEmpty() ? 0 : var2.size() - 1;
            var4++;
         } else {
            int var7 = var2.size();
            byte var8 = 1;
            String var9 = var6;
            String var5;
            if (var6.length() <= 3 && var4 + 1 < var1 && !(var5 = clean(var0.words.get(var4 + 1).text)).isEmpty()) {
               var9 = var6 + " " + var5;
               var8 = 2;
               var3[var4 + 1] = var7;
            }

            var3[var4] = var7;
            var2.add(var9);
            var4 += var8;
         }
      }

      fChunks = var2.toArray(new String[0]);
      fChunkOf = var3;
   }

   private static String clean(String var0) {
      if (var0 == null) {
         return "";
      }

      int var2 = var0.length();
      int var1 = 0;

      while (var1 < var2 && !keep(var0.charAt(var1))) {
         var1++;
      }

      while (var2 > var1 && !keep(var0.charAt(var2 - 1))) {
         var2--;
      }

      return var0.substring(var1, var2);
   }

   private static boolean keep(char var0) {
      return Character.isLetterOrDigit(var0) || var0 == '*' || var0 == '\'';
   }

   private static void spawn(String var0, NebulaConfig var1, class_243 var2, long var3) {
      if (var0 != null && !var0.isEmpty()) {
         String var9 = font(var1);
         float var10 = Proj.yaw;
         float var11 = -Proj.pitch + 12.0F;
         String var12 = Lyrics.show(var0);
         float var13 = widthU(var12, var9);
         double var14 = Double.MAX_VALUE;
         double var16 = 0.0;
         double var18 = 0.0;
         double var20 = 8.0;
         double var22 = 1.0;
         double var24 = 1.0;
         double var26 = 1.0;
         int var28 = 0;

         for (int var29 = 0; var29 < 28; var29++) {
            int var33 = 0;

            int var32;
            while ((var32 = RND.nextInt(SLOTS.length)) == lastSlot || var32 == prevSlot) {
               if (++var33 >= 12) {
                  break;
               }
            }

            double var34 = Math.toRadians(var10 + SLOTS[var32][0] + (RND.nextFloat() - 0.5F) * 7.0F);
            double var36 = Math.toRadians(var11 + SLOTS[var32][1] + (RND.nextFloat() - 0.5F) * 6.0F);
            double var38 = 6.5 + RND.nextDouble() * 8.5;
            float var40 = 0.82F + RND.nextFloat() * 0.5F;
            double var41 = var13 * 0.062F * sz(var1) * var40 * 0.5 * 0.95;
            double var30;
            double var43 = overlap(var34, var36, var38, var41, var30 = 0.682F * sz(var1) * var40 * 0.5, var2);
            if (var43 < var14) {
               var14 = var43;
               var16 = var34;
               var18 = var36;
               var20 = var38;
               var22 = var40;
               var24 = var41;
               var26 = var30;
               var28 = var32;
            }

            if (var43 <= 0.0) {
               break;
            }
         }

         prevSlot = lastSlot;
         lastSlot = var28;
         double var48 = -Math.sin(var16) * Math.cos(var18);
         double var31 = Math.sin(var18);
         double var49 = Math.cos(var16) * Math.cos(var18);
         double var35 = var2.field_1352 + var48 * var20;
         double var37 = var2.field_1351 + var31 * var20;
         double var39 = var2.field_1350 + var49 * var20;
         double var50 = Math.sqrt(var48 * var48 + var49 * var49);
         double var5;
         double var7;
         if (var50 < 1.0E-4) {
            double var51 = Math.toRadians(var10);
            var7 = Math.sin(var51);
            var5 = -Math.cos(var51);
         } else {
            var7 = -var48 / var50;
            var5 = -var49 / var50;
         }

         float var52 = (float)Math.toRadians((RND.nextBoolean() ? 1 : -1) * (10.0F + RND.nextFloat() * 22.0F));
         float var44 = (float)Math.toRadians((RND.nextFloat() - 0.5F) * 14.0F);
         float var45 = (float)Math.toRadians((RND.nextFloat() - 0.5F) * 8.0F);

         for (AirLyrics.Word var47 : WORDS) {
            if (var47.gone == 0L) {
               var47.gone = var3;
            }
         }

         WORDS.add(new AirLyrics.Word(var0, var35, var37, var39, var7, var5, var52, var44, var45, (float)var22, (float)var24, (float)var26, var3));

         while (WORDS.size() > 7) {
            WORDS.remove(0);
         }
      }
   }

   private static double overlap(double var0, double var2, double var4, double var6, double var8, class_243 var10) {
      double var11 = 0.0;
      double var13 = var6 / var4;
      double var15 = var8 / var4;

      for (AirLyrics.Word var18 : WORDS) {
         double var19 = var18.x - var10.field_1352;
         double var21 = var18.y - var10.field_1351;
         double var23 = var18.z - var10.field_1350;
         double var25 = Math.sqrt(var19 * var19 + var21 * var21 + var23 * var23);
         if (!(var25 < 0.5)) {
            double var27 = Math.atan2(-var19, var23);
            double var29 = Math.asin(Math.max(-1.0, Math.min(1.0, var21 / var25)));
            double var31 = Math.abs(((var0 - var27) % (Math.PI * 2) + (Math.PI * 3)) % (Math.PI * 2) - Math.PI) * Math.cos(var2);
            double var33 = Math.abs(var2 - var29);
            double var35 = var13 + var18.halfW / var25 + 0.035;
            double var37 = var15 + var18.halfH / var25 + 0.03;
            if (var31 < var35 && var33 < var37) {
               var11 += 1.0 - var31 / var35 + (1.0 - var33 / var37) + 0.5;
            }
         }
      }

      return var11;
   }

   private static void draw(NebulaConfig var0, class_4597 var1, Matrix4f var2, class_243 var3, long var4, float var6, class_6415 var7, float var8) {
      if (!WORDS.isEmpty()) {
         String var9 = font(var0);
         int var10 = Themes.current().main() & 16777215;
         double var11 = Math.toRadians(Proj.yaw);
         double var13 = Math.toRadians(Proj.pitch);
         double var15 = -Math.sin(var11) * Math.cos(var13);
         double var17 = -Math.sin(var13);
         double var19 = Math.cos(var11) * Math.cos(var13);
         float var21 = var0.beatGlow ? Hud.beat : 0.0F;

         for (AirLyrics.Word var23 : WORDS) {
            long var33 = var4 - var23.born;
            float var35 = clamp01((float)var33 / 140.0F) * var8;
            float var36 = 1.0F;
            boolean var32 = var23.gone == 0L;
            if (!var32) {
               float var38 = (float)(var4 - var23.gone) / var6;
               if (var38 >= 1.0F) {
                  continue;
               }

               var35 *= 1.0F - var38 * var38;
               var36 = 1.0F - 0.5F * easeOut(clamp01((float)(var4 - var23.gone) / 240.0F));
            }

            double var24;
            double var28;
            double var30;
            if (!(var35 < 0.03F)
               && !(
                  (var30 = var23.x - var3.field_1352) * var15
                        + (var28 = var23.y + Math.min(var33 / 1000.0 * 0.25, 1.0) - var3.field_1351) * var17
                        + (var24 = var23.z - var3.field_1350) * var19
                     < 0.3
               )) {
               double var99 = Math.cos(var23.tilt);
               double var40 = Math.sin(var23.tilt);
               double var42 = var23.nx * var99 - var23.nz * var40;
               double var44 = var23.nx * var40 + var23.nz * var99;
               double var46 = 0.0;
               double var48 = -var42;
               double var50 = 0.0;
               double var52 = 1.0;
               double var54 = 0.0;
               double var56 = 0.0;
               double var58 = Math.cos(var23.pitch);
               double var60 = Math.sin(var23.pitch);
               double var62 = var50 * var58 + var42 * var60;
               double var64 = var52 * var58 + var56 * var60;
               double var66 = var54 * var58 + var44 * var60;
               double var68 = var42 * var58 - var50 * var60;
               double var70 = var56 * var58 - var52 * var60;
               double var72 = var44 * var58 - var54 * var60;
               double var74 = Math.cos(var23.roll);
               double var76 = Math.sin(var23.roll);
               double var78 = var44 * var74 + var62 * var76;
               double var80 = var46 * var74 + var64 * var76;
               double var82 = var48 * var74 + var66 * var76;
               double var84 = var62 * var74 - var44 * var76;
               double var86 = var64 * var74 - var46 * var76;
               double var88 = var66 * var74 - var48 * var76;
               if (var30 * var68 + var28 * var70 + var24 * var72 > 0.0) {
                  var78 = -var78;
                  var80 = -var80;
                  var82 = -var82;
                  var68 = -var68;
                  var70 = -var70;
                  var72 = -var72;
               }

               float var90 = 1.0F + 0.22F * (1.0F - easeOut(clamp01((float)var33 / 240.0F)));
               float var91 = 0.062F * sz(var0) * var23.size * var90;
               Matrix4f var92 = new Matrix4f(var2)
                  .mul(
                     new Matrix4f(
                        (float)var78 * var91,
                        (float)var80 * var91,
                        (float)var82 * var91,
                        0.0F,
                        (float)(-var84) * var91,
                        (float)(-var86) * var91,
                        (float)(-var88) * var91,
                        0.0F,
                        (float)var68 * var91,
                        (float)var70 * var91,
                        (float)var72 * var91,
                        0.0F,
                        (float)var30,
                        (float)var28,
                        (float)var24,
                        1.0F
                     )
                  );
               String var93 = Lyrics.show(var23.text);
               float var94 = widthU(var93, var9);
               int var95 = Math.max(1, (int)Math.ceil(var93.length() * clamp01((float)var33 / 230.0F)));
               String var96 = var93.substring(0, Math.min(var93.length(), var95));
               if (var32 && var21 > 0.01F) {
                  float var97 = 1.0F + 0.06F * var21;
                  var92.scale(var97, var97, 1.0F);
               }

               var92.translate(-var94 / 2.0F, -4.5F, 0.0F);
               int var100 = Col.lerp(-7566176, 0xFF000000 | var10, var36) & 16777215;
               text(var92, var96, var9, 0.7F, 0.9F, -0.5F, 328716, var35 * 0.55F, var1, var7);
               text(var92, var96, var9, 0.0F, 0.0F, 0.3F, var100, var35, var1, var7);
            }
         }

         if (var1 instanceof class_4598 var98) {
            var98.method_22993();
         }
      }
   }

   private static float clamp01(float var0) {
      return var0 < 0.0F ? 0.0F : Math.min(var0, 1.0F);
   }

   private static float outCubic(float var0) {
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1;
   }

   private static float easeOut(float var0) {
      return outCubic(var0);
   }

   private static final class Chunk {
      int from;
      int to;
      float widthU;
      double offAz;
      double offEl;
      float yawTilt;
      float roll;
      float size = 1.0F;
   }

   private static final class SkyLine {
      final Lyrics.Line line;
      final long[] shown;
      final List<AirLyrics.Chunk> chunks = new ArrayList<>();
      double baseAz;
      double baseEl;
      final long born = System.currentTimeMillis();
      long exitAt;

      SkyLine(Lyrics.Line var1, double var2, double var4, double var6, String var8) {
         byte var9 = 1;
         this.line = var1;
         int var10 = var1.words.size();
         this.shown = new long[var10];
         this.baseAz = var2;
         this.baseEl = var4;
         String[] var11 = new String[var10];

         for (int var12 = 0; var12 < var10; var12++) {
            var11[var12] = Lyrics.show(var1.words.get(var12).text);
         }

         float var45 = AirLyrics.widthU(" ", var8);
         int var13 = 0;

         while (var13 < var10) {
            int var15 = var11[var13].length();

            int var14;
            for (var14 = var13 + 1; var14 < var10 && var14 - var13 < 3 && var15 + var11[var14].length() <= (var14 - var13 == 1 ? 12 : 9); var14++) {
               var15 += var11[var14].length();
            }

            AirLyrics.Chunk var16 = new AirLyrics.Chunk();
            var16.from = var13;
            var16.to = var14;

            for (int var17 = var13; var17 < var14; var17++) {
               var16.widthU = var16.widthU + (AirLyrics.widthU(var11[var17], var8) + (var17 > var13 ? var45 : 0.0F));
            }

            this.chunks.add(var16);
            var13 = var14;
         }

         double var46 = var45 * 2.4 * var6;
         int var47 = this.chunks.size();
         if (var47 != 0) {
            if (var47 <= 2) {
               boolean var10000 = true;
            } else {
               var9 = (byte)(var47 >= 6 && AirLyrics.RND.nextFloat() < 0.35F ? 3 : 2);
            }

            if (var47 == 3 && AirLyrics.RND.nextFloat() < 0.35F) {
               var9 = 1;
            }

            ArrayList var18 = new ArrayList();
            int var19 = 0;

            for (int var20 = 0; var20 < var9; var20++) {
               int var21 = var47 - var19;
               int var22 = var9 - var20;
               int var23 = var22 == 1
                  ? var21
                  : Math.max(1, Math.min(var21 - (var22 - 1), Math.round((float)var21 / var22 + (AirLyrics.RND.nextFloat() - 0.5F) * 1.2F)));
               var18.add(new ArrayList<>(this.chunks.subList(var19, var19 + var23)));
               var19 += var23;
            }

            int var48 = AirLyrics.RND.nextInt(var47);

            for (int var49 = 0; var49 < var47; var49++) {
               this.chunks.get(var49).size = (var49 == var48 ? 1.22F : 0.86F) + AirLyrics.RND.nextFloat() * 0.2F;
            }

            double var50 = 17.0 * var6;
            double var51 = (AirLyrics.RND.nextDouble() * 2.0 - 1.0) * 20.0;
            if (Math.signum(var51) == AirLyrics.lastSide && AirLyrics.RND.nextFloat() < 0.65F) {
               var51 = -var51;
            }

            AirLyrics.lastSide = Math.signum(var51);
            double var25 = 2.5 + AirLyrics.RND.nextDouble() * 6.0;
            double var27 = (AirLyrics.RND.nextBoolean() ? 1 : -1) * (5.0 + AirLyrics.RND.nextDouble() * 8.0);

            for (int var29 = 0; var29 < var18.size(); var29++) {
               List<AirLyrics.Chunk> var30 = (List)var18.get(var29);
               double var31 = -var46;

               for (AirLyrics.Chunk var34 : var30) {
                  var31 += var46 + var34.widthU * var6 * var34.size;
               }

               if (var31 > 58.0) {
                  float var52 = (float)(58.0 / var31);

                  for (AirLyrics.Chunk var35 : var30) {
                     var35.size *= var52;
                  }

                  var31 = 58.0;
               }

               double var53 = var51 + var29 * var27 + (AirLyrics.RND.nextDouble() - 0.5) * 4.0;
               double var56 = Math.max(0.0, 46.0 - var31 / 2.0);
               var53 = Math.max(-var56, Math.min(var56, var53));
               double var37 = var25 + (var18.size() - 1 - var29) * var50 + (AirLyrics.RND.nextDouble() - 0.5) * var50 * 0.15;
               double var39 = var53 - var31 / 2.0;

               for (int var41 = 0; var41 < var30.size(); var41++) {
                  AirLyrics.Chunk var42 = (AirLyrics.Chunk)var30.get(var41);
                  double var43 = var42.widthU * var6 * var42.size;
                  var42.offAz = var39 + var43 / 2.0;
                  var42.offEl = var37 + (var41 % 2 == 0 ? 0.8 : -0.6) + (AirLyrics.RND.nextDouble() - 0.5) * 0.8;
                  var39 += var43 + var46;
                  var42.yawTilt = (float)Math.toRadians((AirLyrics.RND.nextFloat() < 0.5F ? -1 : 1) * (5.0F + AirLyrics.RND.nextFloat() * 14.0F));
                  var42.roll = (float)Math.toRadians((AirLyrics.RND.nextFloat() - 0.5F) * 9.0F);
               }
            }
         }
      }
   }

   private static final class Word {
      final String text;
      final double x;
      final double y;
      final double z;
      final double nx;
      final double nz;
      final float tilt;
      final float pitch;
      final float roll;
      final float size;
      final float halfW;
      final float halfH;
      final long born;
      long gone;

      Word(
         String var1,
         double var2,
         double var4,
         double var6,
         double var8,
         double var10,
         float var12,
         float var13,
         float var14,
         float var15,
         float var16,
         float var17,
         long var18
      ) {
         this.text = var1;
         this.x = var2;
         this.y = var4;
         this.z = var6;
         this.nx = var8;
         this.nz = var10;
         this.tilt = var12;
         this.pitch = var13;
         this.roll = var14;
         this.size = var15;
         this.halfW = var16;
         this.halfH = var17;
         this.born = var18;
      }
   }
}
