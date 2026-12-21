package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.render.ExtraHud;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.render.TopBar;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class HudEditorScreen extends class_437 {
   private static final String HEADER_TEXT = "Tata letak lirik 2D  ·  seret untuk memindahkan";
   private static final String HINT_TOP = "Geser dan atur ukurannya di sini";
   private static final String SAMPLE_LINE = "Baris berikutnya muncul di bawah";
   private static final String HINT_BOTTOM = "Selesai";
   private static final String LABEL_SIZE = "Ukuran";
   private static final String[] PRESETS = new String[]{"Bawah", "Atas", "Kiri bawah", "Kanan bawah"};
   private static final float[] PRESET_X = new float[]{0.5F, 0.5F, 0.22F, 0.78F};
   private static final float[] PRESET_Y = new float[]{0.76F, 0.22F, 0.76F, 0.76F};
   private static final int C_DOCK_TOP = -334819042;
   private static final int C_DOCK_BOT = -267512281;
   private static final int C_BORDER = -868528012;
   private static final int C_MINT = -9964072;
   private static final int C_MINT_BRIGHT = -8521246;
   private static final int C_MINT_DEEP = -11871292;
   private static final int C_GOLD = -7542;
   private static final int C_ICE = -1116673;
   private static final int C_TEXT_MUTED = -6311215;
   private final class_437 parent;
   private int dragging;
   private double grabDx;
   private double grabDy;
   private float barHover;
   private float lyrHover;
   private final float[] btnHover = new float[5];
   private float guideX;
   private float guideY;
   private float openT;
   private float sliderT = -1.0F;
   public HudEditorScreen(class_437 var1) {
      super(class_2561.method_43471("nebula.editor.title"));
      this.parent = var1;
   }

   protected void method_25426() {
      UiSounds.play(UiSounds.OPEN, 1.15F);
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
   }

   private float dockW() {
      return Math.min(this.field_22789 - 20.0F, 412.0F);
   }

   private float dockH() {
      return 56.0F;
   }

   private float dockX() {
      return (this.field_22789 - this.dockW()) * 0.5F;
   }

   private float dockY() {
      return this.field_22790 - this.dockH() - 12.0F;
   }

   private boolean inDock(double var1, double var3) {
      return Ui.inside(var1, var3, this.dockX(), this.dockY(), this.dockW(), this.dockH());
   }

   private float lyrFontSize() {
      return Math.max(7.5F, 10.5F * ConfigManager.get().lyricsScale);
   }

   private float lyrPillW() {
      return Math.max(120.0F, Gfx.textWidth("Baris berikutnya muncul di bawah", Ui.FB, this.lyrFontSize()) + 22.0F);
   }

   private float lyrPillH() {
      return Math.max(18.0F, this.lyrFontSize() + 8.0F);
   }

   private float lyrBoxW() {
      float var1 = Gfx.textWidth("Geser dan atur ukurannya di sini", Ui.F, 6.4F) + 24.0F;
      return Math.max(var1, this.lyrPillW() + 18.0F);
   }

   private float lyrBoxH() {
      return this.lyrPillH() + 28.0F;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      Anim.frame();
      this.openT = Anim.approach(this.openT, 1.0F, 9.0F);
      float var5 = Anim.easeOutCubic(this.openT);
      NebulaConfig var6 = ConfigManager.get();
      Gfx.rect(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(1677985552, var5));
      float var7 = this.field_22789 * 0.5F;
      float var8 = this.field_22790 * 0.5F;
      boolean var9 = this.dragging != 0 && Math.abs(this.centerX(this.dragging) - var7) < 6.0F;
      boolean var10 = this.dragging != 0 && Math.abs(this.centerY(this.dragging) - var8) < 6.0F;
      this.guideX = Anim.approach(this.guideX, var9 ? 1.0F : 0.0F, 14.0F);
      this.guideY = Anim.approach(this.guideY, var10 ? 1.0F : 0.0F, 14.0F);
      int var11 = Col.alpha(Col.lerp(922746879, -9964072, this.guideX), var5);
      int var12 = Col.alpha(Col.lerp(922746879, -9964072, this.guideY), var5);

      for (float var13 = 2.0F; var13 < this.field_22790; var13 += 8.0F) {
         Gfx.rect(var1, var7 - 0.4F, var13, 0.8F, Math.min(4.0F, this.field_22790 - var13), var11);
      }

      for (float var74 = 2.0F; var74 < this.field_22789; var74 += 8.0F) {
         Gfx.rect(var1, var74, var8 - 0.4F, Math.min(4.0F, this.field_22789 - var74), 0.8F, var12);
      }

      ExtraHud.renderPreview(var1, var2, var3);
      TopBar.render(var1, true);
      boolean var75 = !this.inDock(var2, var3) && Ui.inside(var2, var3, TopBar.lastX, TopBar.lastY, TopBar.lastW, TopBar.lastH);
      this.barHover = Anim.approach(this.barHover, !var75 && this.dragging != 1 ? 0.0F : 1.0F, 14.0F);
      if (this.barHover > 0.02F) {
         Gfx.roundOutline(
            var1,
            TopBar.lastX - 2.5F,
            TopBar.lastY - 2.5F,
            TopBar.lastW + 5.0F,
            TopBar.lastH + 5.0F,
            TopBar.lastH * 0.5F + 2.5F,
            0.9F,
            Col.alpha(-9964072, var5 * this.barHover)
         );
      }

      int var14 = ThemeRenderer.getAccent();


      float var76 = 16.0F;
      float var77 = Gfx.textWidth("Tata letak lirik 2D  ·  seret untuk memindahkan", Ui.FB, 7.0F) + 20.0F;
      float var78 = 8.0F;
      float var18 = 22.0F;
      Gfx.roundGradient(var1, var78, var18, var77, var76, 8.0F, Col.alpha(-334819042, var5), Col.alpha(-267512281, var5));
      Gfx.roundOutline(var1, var78, var18, var77, var76, 8.0F, 0.75F, Col.alpha(-868528012, var5));
      Gfx.text(
         var1, "Tata letak lirik 2D  ·  seret untuk memindahkan", Ui.FB, var78 + 10.0F, var18 + (var76 - 7.0F) * 0.5F - 0.2F, 7.0F, Col.alpha(-2299905, var5)
      );
      float var24 = clamp(var6.screenLyricsX, 0.05F, 0.95F) * this.field_22789;
      float var25 = clamp(var6.screenLyricsY, 0.05F, 0.95F) * this.field_22790;
      float var26 = this.lyrBoxW();
      float var27 = this.lyrBoxH();
      float var28 = var24 - var26 * 0.5F;
      float var29 = var25 - var27 * 0.5F;
      boolean var30 = !this.inDock(var2, var3) && Ui.inside(var2, var3, var28, var29, var26, var27);
      this.lyrHover = Anim.approach(this.lyrHover, !var30 && this.dragging != 2 ? 0.0F : 1.0F, 14.0F);
      Gfx.textCentered(var1, "Geser dan atur ukurannya di sini", Ui.F, var24, var29 + 2.5F, 6.4F, Col.alpha(-4536353, var5));
      float var31 = this.lyrPillW();
      float var32 = this.lyrPillH();
      float var33 = var24 - var31 * 0.5F;
      float var34 = var25 - var32 * 0.5F;
      float var35 = this.lyrFontSize();
      Gfx.round(var1, var33, var34, var31, var32, 6.0F, Col.alpha(-1475669987, var5));
      float var36 = Gfx.textWidth("Baris berikutnya muncul di bawah", Ui.FB, var35);
      float var37 = var24 - var36 * 0.5F;
      float var38 = var34 + (var32 - var35) * 0.5F - 0.3F;
      Gfx.text(var1, "Baris berikutnya muncul di bawah", Ui.FB, var37, var38, var35, Col.alpha(-1116673, var5 * 0.92F));
      float var39 = (float)(System.currentTimeMillis() % 3200L) / 3200.0F;
      float var40 = Math.max(0.18F, Math.min(0.95F, var39 * 1.1F));
      float var41 = var36 * var40;
      int var42 = (int)Math.floor(var37 - 1.0F);
      int var43 = (int)Math.floor(var34);
      int var44 = (int)Math.ceil(var37 + var41);
      int var45 = (int)Math.ceil(var34 + var32);
      if (var44 > var42 && var45 > var43) {
         var1.method_44379(var42, var43, var44, var45);
         Gfx.text(var1, "Baris berikutnya muncul di bawah", Ui.FB, var37, var38, var35, Col.alpha(-7542, var5));
         Gfx.rect(var1, var37, var38 + var35 + 1.1F, var41, 1.1F, Col.alpha(-7542, var5 * 0.95F));
         var1.method_44380();
      }

      Gfx.textCentered(var1, "Selesai", Ui.F, var24, var29 + var27 - 9.0F, 6.2F, Col.alpha(-6311215, var5));
      int var46 = Col.alpha(Col.lerp(-8521246, -1, this.lyrHover * 0.25F), var5);
      this.drawCornerBrackets(var1, var28, var29, var26, var27, 8.5F, 1.5F, var46);
      float var47 = this.dockW();
      float var48 = this.dockH();
      float var49 = this.dockX();
      float var50 = this.dockY();
      String var51 = "X " + Math.round(var6.screenLyricsX * 100.0F) + "%  ·  Y " + Math.round(var6.screenLyricsY * 100.0F) + "%";
      float var52 = Gfx.textWidth(var51, Ui.F, 6.8F);
      Gfx.text(var1, var51, Ui.F, var49 + var47 - 4.0F - var52, var50 - 11.0F, 6.8F, Col.alpha(-6311215, var5));
      Gfx.shadow(var1, var49, var50, var47, var48, 11.0F, 7.0F, Col.alpha(1879048192, var5));
      Gfx.roundGradient(var1, var49, var50, var47, var48, 11.0F, Col.alpha(-334819042, var5), Col.alpha(-267512281, var5));
      Gfx.roundOutline(var1, var49, var50, var47, var48, 11.0F, 0.85F, Col.alpha(-868528012, var5));
      float var53 = var49 + 10.0F;
      float var54 = var47 - 20.0F;
      Gfx.text(var1, "Ukuran", Ui.FB, var53, var50 + 8.5F, 7.2F, Col.alpha(-1774081, var5));
      String var55 = Math.round(var6.lyricsScale * 100.0F) + "%";
      float var56 = Gfx.textWidth(var55, Ui.FB, 7.2F);
      Gfx.text(var1, var55, Ui.FB, var53 + var54 - var56, var50 + 8.5F, 7.2F, Col.alpha(-6309652, var5));
      float var57 = (clamp(var6.lyricsScale, 0.4F, 2.5F) - 0.4F) / 2.1F;
      if (this.sliderT < 0.0F) {
         this.sliderT = var57;
      }

      this.sliderT = Anim.approach(this.sliderT, var57, this.dragging == 3 ? 30.0F : 16.0F);
      float var58 = var50 + 20.5F;
      float var59 = 2.6F;
      Gfx.round(var1, var53, var58, var54, var59, 1.3F, Col.alpha(-14536629, var5));
      float var60 = Math.max(3.0F, var54 * this.sliderT);
      Gfx.gradientH(var1, var53, var58, var60, var59, Col.alpha(-8521246, var5), Col.alpha(-11871292, var5));
      float var61 = var53 + var54 * this.sliderT;
      Gfx.round(var1, var61 - 1.4F, var58 - 2.7F, 2.8F, 8.0F, 1.4F, Col.alpha(-1116673, var5));
      float var62 = 6.0F;
      float var63 = (var54 - var62 * 4.0F) / 5.0F;
      float var64 = 18.0F;
      float var65 = var50 + 30.0F;

      for (int var66 = 0; var66 < 5; var66++) {
         float var67 = var53 + var66 * (var63 + var62);
         boolean var68 = Ui.inside(var2, var3, var67, var65, var63, var64);
         this.btnHover[var66] = Anim.approach(this.btnHover[var66], var68 ? 1.0F : 0.0F, 15.0F);
         float var69 = this.btnHover[var66];
         if (var66 < 4) {
            boolean var70 = Math.abs(var6.screenLyricsX - PRESET_X[var66]) < 0.03F && Math.abs(var6.screenLyricsY - PRESET_Y[var66]) < 0.03F;
            int var71 = Col.lerp(var70 ? -15261128 : -15590869, -14865852, var69);
            int var72 = var70 ? Col.lerp(-11871292, -8521246, var69) : Col.lerp(-1724561302, -866815842, var69);
            Gfx.round(var1, var67, var65, var63, var64, 7.0F, Col.alpha(var71, var5));
            Gfx.roundOutline(var1, var67, var65, var63, var64, 7.0F, var70 ? 0.9F : 0.7F, Col.alpha(var72, var5));
            int var73 = var70 ? -8521246 : Col.lerp(-2957838, -1116673, var69);
            Gfx.textCentered(var1, PRESETS[var66], Ui.FB, var67 + var63 * 0.5F, var65 + (var64 - 6.8F) * 0.5F - 0.2F, 6.8F, Col.alpha(var73, var5));
         } else {
            int var79 = Col.lerp(-1051137, -1, var69);
            Gfx.round(var1, var67, var65, var63, var64, 7.5F, Col.alpha(var79, var5));
            Gfx.textCentered(var1, "Selesai", Ui.FB, var67 + var63 * 0.5F, var65 + (var64 - 7.2F) * 0.5F - 0.2F, 7.2F, Col.alpha(-16117989, var5));
         }
      }
   }

   private void drawCornerBrackets(class_332 var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
      Gfx.rect(var1, var2, var3, var6, var7, var8);
      Gfx.rect(var1, var2, var3, var7, var6, var8);
      Gfx.rect(var1, var2 + var4 - var6, var3, var6, var7, var8);
      Gfx.rect(var1, var2 + var4 - var7, var3, var7, var6, var8);
      Gfx.rect(var1, var2, var3 + var5 - var7, var6, var7, var8);
      Gfx.rect(var1, var2, var3 + var5 - var6, var7, var6, var8);
      Gfx.rect(var1, var2 + var4 - var6, var3 + var5 - var7, var6, var7, var8);
      Gfx.rect(var1, var2 + var4 - var7, var3 + var5 - var6, var7, var6, var8);
   }

   private float centerX(int var1) {
      return var1 == 1 ? TopBar.lastX + TopBar.lastW * 0.5F : ConfigManager.get().screenLyricsX * this.field_22789;
   }

   private float centerY(int var1) {
      return var1 == 1 ? TopBar.lastY + TopBar.lastH * 0.5F : ConfigManager.get().screenLyricsY * this.field_22790;
   }

   private void applyScaleFromMouse(double var1) {
      float var3 = this.dockX() + 10.0F;
      float var4 = this.dockW() - 20.0F;
      double var5 = Math.max(0.0, Math.min(1.0, (var1 - var3) / var4));
      ConfigManager.get().lyricsScale = (float)(0.4 + var5 * 2.1);
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      double var3 = var1.comp_4798();
      double var5 = var1.comp_4799();
      NebulaConfig var7 = ConfigManager.get();
      if (this.inDock(var3, var5)) {
         float var17 = this.dockX() + 10.0F;
         float var18 = this.dockW() - 20.0F;
         float var19 = this.dockY();
         if (Ui.inside(var3, var5, var17 - 6.0F, var19 + 13.0F, var18 + 12.0F, 14.0F)) {
            this.dragging = 3;
            this.applyScaleFromMouse(var3);
            UiSounds.play(UiSounds.SLIDER, 1.0F);
            return true;
         }

         float var21 = 6.0F;
         float var22 = (var18 - var21 * 4.0F) / 5.0F;
         float var23 = 18.0F;
         float var24 = var19 + 30.0F;

         for (int var15 = 0; var15 < 5; var15++) {
            float var16 = var17 + var15 * (var22 + var21);
            if (Ui.inside(var3, var5, var16, var24, var22, var23)) {
               if (var15 < 4) {
                  var7.screenLyricsX = PRESET_X[var15];
                  var7.screenLyricsY = PRESET_Y[var15];
                  ConfigManager.save();
                  UiSounds.play(UiSounds.CLICK, 1.05F + var15 * 0.04F);
               } else {
                  this.method_25419();
               }

               return true;
            }
         }

         return true;
      } else {
         if (ExtraHud.press(var3, var5, var1.method_74245())) {
            return true;
         } else if (Ui.inside(var3, var5, TopBar.lastX, TopBar.lastY, TopBar.lastW, TopBar.lastH)) {
            this.dragging = 1;
            this.grabDx = var3 - var7.topBarX * this.field_22789;
            this.grabDy = var5 - var7.topBarY * this.field_22790;
            UiSounds.play(UiSounds.CLICK, 1.2F);
            return true;
         } else {
            float var11 = clamp(var7.screenLyricsX, 0.05F, 0.95F) * this.field_22789;
            float var12 = clamp(var7.screenLyricsY, 0.05F, 0.95F) * this.field_22790;
            float var13 = this.lyrBoxW();
            float var14 = this.lyrBoxH();
            if (Ui.inside(var3, var5, var11 - var13 * 0.5F, var12 - var14 * 0.5F, var13, var14)) {
               this.dragging = 2;
               this.grabDx = var3 - var11;
               this.grabDy = var5 - var12;
               UiSounds.play(UiSounds.CLICK, 1.2F);
               return true;
            } else {
               this.dragging = 2;
               this.grabDx = 0.0;
               this.grabDy = 0.0;
               var7.screenLyricsX = (float)Math.max(0.05, Math.min(0.95, var3 / this.field_22789));
               var7.screenLyricsY = (float)Math.max(0.05, Math.min(0.95, var5 / this.field_22790));
               UiSounds.play(UiSounds.CLICK, 1.15F);
               return true;
            }
         }
      }
   }

   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (this.dragging == 3) {
         this.applyScaleFromMouse(var1.comp_4798());
         return true;
      }

      if (ExtraHud.drag(var1.comp_4798(), var1.comp_4799())) {
         return true;
      }

      NebulaConfig var6 = ConfigManager.get();
      double var7 = var1.comp_4798() - this.grabDx;
      double var9 = var1.comp_4799() - this.grabDy;
      if (this.dragging == 1) {
         if (Math.abs(var7 - this.field_22789 * 0.5) < 6.0) {
            var7 = this.field_22789 * 0.5;
         }

         var6.topBarX = (float)Math.max(0.0, Math.min(1.0, var7 / this.field_22789));
         var6.topBarY = (float)Math.max(0.0, Math.min(0.95, var9 / this.field_22790));
      } else if (this.dragging == 2) {
         if (Math.abs(var7 - this.field_22789 * 0.5) < 6.0) {
            var7 = this.field_22789 * 0.5;
         }

         if (Math.abs(var9 - this.field_22790 * 0.5) < 6.0) {
            var9 = this.field_22790 * 0.5;
         }

         var6.screenLyricsX = (float)Math.max(0.05, Math.min(0.95, var7 / this.field_22789));
         var6.screenLyricsY = (float)Math.max(0.05, Math.min(0.95, var9 / this.field_22790));
      }

      return true;
   }

   public boolean method_25406(class_11909 var1) {
      if (ExtraHud.release()) {
         return true;
      }

      if (this.dragging != 0) {
         this.dragging = 0;
         ConfigManager.save();
         UiSounds.play(UiSounds.TOGGLE_ON, 1.0F);
      }

      return true;
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (ExtraHud.scroll(var1, var3, var7)) {
         UiSounds.play(UiSounds.SLIDER, 1.0F);
         return true;
      }

      NebulaConfig var9 = ConfigManager.get();
      if (!this.inDock(var1, var3) && Ui.inside(var1, var3, TopBar.lastX, TopBar.lastY, TopBar.lastW, TopBar.lastH)) {
         var9.topBarScale = (float)Math.max(0.6, Math.min(1.8, var9.topBarScale + var7 * 0.05));
      } else {
         var9.lyricsScale = (float)Math.max(0.4, Math.min(2.5, var9.lyricsScale + var7 * 0.05));
      }

      UiSounds.play(UiSounds.SLIDER, 1.0F);
      ConfigManager.save();
      return true;
   }

   public boolean method_25404(class_11908 var1) {
      if (var1.comp_4795() != 256 && var1.comp_4795() != 257) {
         return super.method_25404(var1);
      }

      this.method_25419();
      return true;
   }

   public void method_25419() {
      ConfigManager.save();
      UiSounds.play(UiSounds.CLOSE, 1.1F);
      this.field_22787.method_1507(this.parent instanceof NebulaHubScreen ? new NebulaHubScreen() : this.parent);
   }
}
