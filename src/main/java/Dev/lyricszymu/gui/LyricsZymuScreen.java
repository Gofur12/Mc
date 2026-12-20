package Dev.lyricszymu.gui;

import Dev.lyricszymu.Keys;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.theme.DimensionUiFrames;
import Dev.lyricszymu.gui.theme.FoxCollabArt;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.render.CornerLzBadge;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class LyricsZymuScreen extends class_437 {
   private static final int SLATE_SCREEN_TOP = -183495392;
   private static final int SLATE_SCREEN_BOT = -183890667;
   private static final float MORPH_OPEN_MS = 240.0F;
   private static final float MORPH_CLOSE_MS = 220.0F;
   private static LyricsZymuScreen.Tab lastTab = LyricsZymuScreen.Tab.LYRICS;
   private LyricsZymuScreen.Tab tab = lastTab;
   private final List<Ui.Widget> widgets = new ArrayList<>();
   private float openT;
   private boolean closing;
   private final long openedAt = System.currentTimeMillis();
   private long closedAt = -1L;
   private float tabT = 1.0F;
   private float railY = -1.0F;
   private final float[] railHover = new float[LyricsZymuScreen.Tab.values().length];
   private float scroll;
   private float scrollTarget;
   private float contentH;
   private float barX;
   private float barY;
   private float barH;
   private float barMax;
   private float barHover;
   private boolean barDrag;
   private float barGrab;
   private float closeHover;
   private Ui.Widget dragging;
   private boolean rebuild = true;
   private boolean heroVisible;
   private float px;
   private float py;
   private float pw;
   private float ph;
   private float hx;
   private float hy;
   private float hw;
   private float hh;
   private float railW;
   private float contentX;
   private float contentY;
   private float contentW;
   private float contentHgt;
   private final class_437 parent;
   private float fit = 1.0F;
   private double lastMx;
   private double lastMy;
   private static final LyricsZymuScreen.Tab[] TABS = LyricsZymuScreen.Tab.values();
   private final float[] modeHover = new float[2];
   private float modePill = -1.0F;
   private final float[] modeBoxCache = new float[6];
   private final float[] themeBoxCache = new float[4];
   private float themeHover;
   private String[] cachedModeLabels;
   private final float[] morphAnchor = new float[5];
   private String cachedHeroHeaderWStr;

   public LyricsZymuScreen() {
      this(null);
   }

   public LyricsZymuScreen(class_437 var1) {
      super(class_2561.method_43470("Lyrics Zymu"));
      this.parent = var1;
   }

   public void rebuildSoon() {
      this.rebuild = true;
   }

   public void method_25426() {
      UiSounds.play(UiSounds.OPEN, 1.0F);
      this.rebuild = true;
   }

   public boolean method_25421() {
      return false;
   }

   private static float easeOutQuint(float var0) {
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1 * var1 * var1;
   }

   private static float easeMorph(float var0) {
      float var1 = Math.max(0.0F, Math.min(1.0F, var0));
      float var2 = 1.0F - var1;
      return 1.0F - var2 * var2 * var2;
   }

   private static float lerp(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   private void computeFit() {
      float var1 = Math.min(this.field_22789 / 820.0F, this.field_22790 / 436.0F);
      this.fit = Math.max(0.7F, Math.min(1.48F, var1 * 0.96F));
   }

   private void layout() {
      float var1 = this.field_22789 / this.fit;
      float var2 = this.field_22790 / this.fit;
      this.heroVisible = var1 >= 630.0F;
      this.hw = this.heroVisible ? Math.min(160.0F, var1 * 0.22F) : 0.0F;
      float var3 = this.heroVisible ? 12.0F : 0.0F;
      this.pw = Math.min(532.0F, var1 - 40.0F - this.hw - var3);
      this.ph = Math.min(364.0F, var2 - 36.0F);
      float var4 = this.hw + var3 + this.pw;
      this.hx = (var1 - var4) * 0.5F;
      this.px = this.hx + this.hw + var3;
      this.py = (var2 - this.ph) * 0.5F;
      this.hh = Math.min(this.ph, NowPlaying.height(this.hw));
      this.hy = this.py + (this.ph - this.hh) * 0.5F;
      this.railW = 86.0F;
      this.contentX = this.px + this.railW + 14.0F;
      this.contentY = this.py + 50.0F;
      this.contentW = this.pw - this.railW - 28.0F;
      this.contentHgt = this.ph - 50.0F - 14.0F;
   }

   private void build() {
      this.widgets.clear();
      this.widgets.addAll(Pages.build(this.tab, this, this.heroVisible));
      float var1 = 0.0F;

      for (Ui.Widget var3 : this.widgets) {
         var1 += var3.layout(0.0F, var1, this.contentW);
      }

      this.contentH = var1;
      this.rebuild = false;
   }

   public void openTab(LyricsZymuScreen.Tab var1) {
      if (var1 != null) {
         this.switchTab(var1);
      }
   }

   private void switchTab(LyricsZymuScreen.Tab var1) {
      if (var1 != this.tab) {
         this.tab = var1;
         lastTab = var1;
         this.tabT = 0.0F;
         this.scrollTarget = 0.0F;
         this.scroll = 0.0F;
         this.rebuild = true;
         UiSounds.play(UiSounds.TAB, 0.95F + var1.ordinal() * 0.03F);
      }
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      if (this.parent != null || this.field_22787 == null || this.field_22787.field_1687 == null) {
         super.method_25420(var1, var2, var3, var4);
      }
   }

   private void renderBackdrop(class_332 var1, float var2, boolean var3) {
      boolean var4 = ZymuTitleScreenRenderer.isAmbientMusicActive();
      boolean var5 = this.field_22787 != null && this.field_22787.field_1687 != null;
      if (var4) {
         float var6 = var5 ? var2 * 0.72F : var2;
         AmbientMusicBackground.render(var1, this.field_22789, this.field_22790, var6);
      } else if (var3) {
         Gfx.rect(
            var1,
            0.0F,
            0.0F,
            this.field_22789,
            this.field_22790,
            Col.alpha(ThemeRenderer.isTerminal() ? -587069948 : (ThemeRenderer.isFrostedCyan() ? -1878520552 : -1442379506), var2 * (var5 ? 0.85F : 1.0F))
         );
      } else if (ThemeRenderer.isFrostedCyan()) {
         Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(1342573076, var2), Col.alpha(1879707936, var2));
      } else if (ThemeRenderer.isGlassTheme()) {
         int var9 = 0xFF000000 | ThemeRenderer.getReGlassTintRgb();
         float var7 = var5 ? 0.24F : 0.28F;
         float var8 = var5 ? 0.36F : 0.42F;
         Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(var9, var2 * var7), Col.alpha(Col.darken(var9, 0.35F), var2 * var8));
         if (ThemeRenderer.isFoxGlass()) {
            FoxCollabArt.renderSnowParticles(var1, this.field_22789, this.field_22790, var2);
            FoxCollabArt.drawFoxCornerTail(var1, this.field_22789, this.field_22790, var2);
         }
      } else if (ThemeRenderer.isTerminal()) {
         Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(-570292732, var2), Col.alpha(-335278840, var2));
      } else {
         Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(-1442379506, var2), Col.alpha(-670363881, var2));
      }
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      Anim.frame();
      String var5 = Ui.F;
      Ui.syncFont();
      if (!var5.equals(Ui.F)) {
         this.rebuild = true;
      }

      float var6 = this.fit;
      this.computeFit();
      if (Math.abs(var6 - this.fit) > 0.001F) {
         this.rebuild = true;
      }

      this.layout();
      if (this.rebuild) {
         this.build();
      }

      long var7 = System.currentTimeMillis();
      if (this.closing && this.closedAt < 0L) {
         this.closedAt = var7;
      }

      boolean var9 = Gfx.isUltraPerf();
      boolean var10 = this.field_22787 != null && this.field_22787.field_1687 != null;
      boolean var11 = this.parent == null && var10 && ConfigManager.get().zymuHubMorphAnim && !var9;
      if (var11) {
         this.renderWithMorph(var1, var2, var3, var7);
      } else {
         float var12 = this.closing ? 1.0F - Anim.easeOutCubic(Math.min(1.0F, (float)(var7 - this.closedAt) / 180.0F)) : 1.0F;
         this.openT = var12;
         if (this.closing && var12 < 0.02F) {
            this.finishClose();
         } else {
            this.tabT = Anim.approach(this.tabT, 1.0F, 10.0F);
            float var13 = (float)(var7 - this.openedAt) / 1000.0F;
            float var14 = Anim.easeOutCubic(Math.min(1.0F, var13 / 0.24F)) * var12;
            float var15 = easeOutQuint(Math.max(0.0F, Math.min(1.0F, (var13 - 0.02F) / 0.4F)));
            float var16 = easeOutQuint(Math.max(0.0F, Math.min(1.0F, var13 / 0.38F)));
            float var17 = 1.0F - var12;
            this.renderBackdrop(var1, var14, var9);
            float var18 = (1.0F - var16) * 42.0F + var17 * 30.0F;
            float var19 = (0.9F + 0.1F * var16) * (1.0F - 0.06F * var17);
            var1.method_51448().pushMatrix();
            var1.method_51448().scale(this.fit, this.fit);
            float var20 = this.field_22789 / this.fit / 2.0F;
            float var21 = this.field_22790 / this.fit / 2.0F;
            var1.method_51448().translate(var20, var21 + var18);
            var1.method_51448().scale(var19, var19);
            var1.method_51448().translate(-var20, -var21);
            double var22 = var2 / this.fit;
            double var24 = var3 / this.fit;
            double var26 = (var22 - var20) / var19 + var20;
            double var28 = (var24 - (var21 + var18)) / var19 + var21;
            this.lastMx = var26;
            this.lastMy = var28;
            float var30 = Math.min(1.0F, var15 * 1.4F) * var12;
            float var31 = Math.min(1.0F, var16 * 1.5F) * var12;
            if (this.heroVisible) {
               float var32 = 0.95F + 0.05F * var15;
               var1.method_51448().pushMatrix();
               var1.method_51448().translate(this.hx + this.hw / 2.0F - (1.0F - var15) * 20.0F, this.hy + this.hh / 2.0F);
               var1.method_51448().scale(var32, var32);
               var1.method_51448().translate(-(this.hx + this.hw / 2.0F), -(this.hy + this.hh / 2.0F));
               NowPlaying.renderHero(var1, this.hx, this.hy, this.hw, this.hh, var26, var28, var30);
               var1.method_51448().popMatrix();
            }

            var1.method_51448().pushMatrix();
            this.renderHubPanel(var1, var26, var28, var31, var7, false);
            var1.method_51448().popMatrix();
            var1.method_51448().popMatrix();
         }
      }
   }

   private void renderWithMorph(class_332 var1, int var2, int var3, long var4) {
      CornerLzBadge.getMorphAnchor(this.field_22789, this.field_22790, this.morphAnchor);
      float var6;
      if (this.closing) {
         float var7 = (float)(var4 - this.closedAt) / 220.0F;
         if (var7 >= 1.0F) {
            this.finishClose();
            return;
         }

         var6 = 1.0F - easeMorph(var7);
      } else {
         float var32 = Math.min(1.0F, (float)(var4 - this.openedAt) / 240.0F);
         var6 = easeMorph(var32);
      }

      this.openT = var6;
      this.tabT = Anim.approach(this.tabT, 1.0F, 10.0F);
      this.renderBackdrop(var1, var6, false);
      double var33 = (double)var2 / this.fit;
      double var9 = (double)var3 / this.fit;
      this.lastMx = var33;
      this.lastMy = var9;
      if (var6 >= 0.998F) {
         var1.method_51448().pushMatrix();
         var1.method_51448().scale(this.fit, this.fit);
         if (this.heroVisible) {
            NowPlaying.renderHero(var1, this.hx, this.hy, this.hw, this.hh, var33, var9, 1.0F);
         }

         this.renderHubPanel(var1, var33, var9, 1.0F, var4, false);
         var1.method_51448().popMatrix();
      } else {
         float var11 = this.px * this.fit;
         float var12 = this.py * this.fit;
         float var13 = this.pw * this.fit;
         float var14 = this.ph * this.fit;
         UiTheme var15 = ThemeRenderer.getTheme();
         float var16 = (var15 == UiTheme.TERMINAL ? 4.0F : (var15 == UiTheme.FROSTED_CYAN ? 11.0F : 14.0F)) * this.fit;
         float var17 = lerp(this.morphAnchor[0], var11, var6);
         float var18 = lerp(this.morphAnchor[1], var12, var6);
         float var19 = lerp(this.morphAnchor[2], var13, var6);
         float var20 = lerp(this.morphAnchor[3], var14, var6);
         float var21 = lerp(this.morphAnchor[4], var16, var6);
         if (this.heroVisible && var6 > 0.55F) {
            float var22 = Anim.easeOutCubic(Math.min(1.0F, (var6 - 0.55F) / 0.45F));
            var1.method_51448().pushMatrix();
            var1.method_51448().scale(this.fit, this.fit);
            var1.method_51448().translate((1.0F - var22) * 16.0F, 0.0F);
            NowPlaying.renderHero(var1, this.hx, this.hy, this.hw, this.hh, var33, var9, var22);
            var1.method_51448().popMatrix();
         }

         float var34 = Math.min(1.0F, 0.72F + 0.28F * var6);
         if (var15 != UiTheme.RE_GLASS && var15 != UiTheme.FOX_GLASS && !ZymuTitleScreenRenderer.isAmbientMusicActive()) {
            ThemeRenderer.drawPanel(var1, var17, var18, var19, var20, var21, var34);
         } else {
            ThemeRenderer.drawReGlassPanel(var1, var17, var18, var19, var20, var21, var34);
         }

         LZConfig.UiFrameTheme var23 = this.activeTabFrameTheme();
         if (DimensionUiFrames.isThemed(var23)) {
            DimensionUiFrames.drawFrameOverlay(var1, var23, var17, var18, var19, var20, var21, 1.0F, var34, 0, true, true);
         }

         if (var6 < 0.55F) {
            float var35 = 1.0F - Math.min(1.0F, var6 / 0.48F);
            if (var35 > 0.02F) {
               float var36 = Math.min(var19, this.morphAnchor[2] * (1.0F + var6 * 0.25F));
               float var37 = Math.min(var20, this.morphAnchor[3] * (1.0F + var6 * 0.15F));
               CornerLzBadge.drawBadgeContent(var1, var17 + (var19 - var36) * 0.5F, var18 + (var20 - var37) * 0.5F, var36, var37, var35, 0.35F);
            }
         } else {
            float var24 = Anim.easeOutCubic(Math.min(1.0F, (var6 - 0.55F) / 0.45F));
            int var25 = (int)Math.floor(var17 + 1.0F);
            int var26 = (int)Math.floor(var18 + 1.0F);
            int var27 = (int)Math.ceil(var17 + var19 - 1.0F);
            int var28 = (int)Math.ceil(var18 + var20 - 1.0F);
            if (var27 > var25 && var28 > var26) {
               var1.method_44379(var25, var26, var27, var28);

               try {
                  var1.method_51448().pushMatrix();
                  var1.method_51448().scale(this.fit, this.fit);
                  this.renderHubPanel(var1, var33, var9, var24, var4, true);
                  var1.method_51448().popMatrix();
               } finally {
                  var1.method_44380();
               }
            }
         }
      }
   }

   private void finishClose() {
      if (this.parent != null && this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      } else {
         super.method_25419();
      }
   }

   private LZConfig.UiFrameTheme activeTabFrameTheme() {
      LZConfig var1 = ConfigManager.get();
      if (var1 == null) {
         return LZConfig.UiFrameTheme.DEFAULT;
      } else {
         return this.tab != LyricsZymuScreen.Tab.EXTRA ? LZConfig.UiFrameTheme.DEFAULT : var1.extraHubFrame();
      }
   }

   private void renderHubPanel(class_332 var1, double var2, double var4, float var6, long var7, boolean var9) {
      boolean var10 = Gfx.isUltraPerf();
      UiTheme var11 = ThemeRenderer.getTheme();
      int var12 = ThemeRenderer.getAccent();
      int var13 = ThemeRenderer.getAccentSecondary();
      boolean var14 = var11 == UiTheme.TERMINAL;
      boolean var15 = var11 == UiTheme.RE_GLASS || var11 == UiTheme.FOX_GLASS;
      boolean var16 = var11 == UiTheme.FOX_GLASS;
      boolean var17 = var11 == UiTheme.FROSTED_CYAN;
      float var18 = var14 ? 4.0F : (var17 ? 11.0F : 14.0F);
      if (!var9) {
         if (!var10 && !var15 && !var11.isFlat) {
            Gfx.shadow(var1, this.px, this.py, this.pw, this.ph, var18, 10.0F, Col.alpha(2013265920, var6));
         }

         if (ZymuTitleScreenRenderer.isAmbientMusicActive()) {
            ThemeRenderer.drawReGlassPanel(var1, this.px, this.py, this.pw, this.ph, Math.max(var18, 16.0F), var6);
         } else {
            ThemeRenderer.drawPanel(var1, this.px, this.py, this.pw, this.ph, var18, var6);
         }

         if (var16) {
            FoxCollabArt.drawFoxPanelEars(var1, this.px, this.py, this.pw, var6);
         }

         LZConfig.UiFrameTheme var19 = this.activeTabFrameTheme();
         if (DimensionUiFrames.isThemed(var19)) {
            DimensionUiFrames.drawFrameOverlay(var1, var19, this.px, this.py, this.pw, this.ph, var18, 1.0F, var6, 0, true, true);
         }
      }

      if (!var10) {
         int var52 = var15
            ? Col.alpha(ThemeRenderer.getSurfaceBg(), var6 * 0.42F)
            : (var14 ? Col.alpha(var11.cardBg, var6 * 0.35F) : Col.alpha(369098752, var6));
         Gfx.round(var1, this.px + 2.0F, this.py + 2.0F, this.railW - 1.0F, this.ph - 4.0F, Math.max(2.0F, var18 - 2.0F), var52);
      }

      int var53 = ThemeRenderer.getDividerColor();
      Gfx.rect(var1, this.px + this.railW + 2.0F, this.py + 8.0F, 0.6F, this.ph - 16.0F, Col.alpha(var53, var6 * 0.9F));
      if (var14) {
         Gfx.round(var1, this.px + 9.0F, this.py + 10.5F, 4.0F, 4.0F, 1.0F, Col.alpha(var12, var6));
         Gfx.text(var1, ">ZYMU HUB", Ui.FB, this.px + 16.0F, this.py + 9.2F, 7.2F, Col.alpha(var12, var6));
      } else {
         Gfx.circle(var1, this.px + 12.5F, this.py + 12.8F, 3.0F, Col.alpha(var12, var6));
         Gfx.circle(var1, this.px + 12.5F, this.py + 12.8F, 5.2F, Col.alpha(var12, var6 * 0.22F));
         Gfx.text(var1, "ZYMU HUB", Ui.FB, this.px + 19.5F, this.py + 9.3F, 7.5F, Col.alpha(ThemeRenderer.getTextPrimary(), var6));
      }

      Gfx.rect(var1, this.px + 8.0F, this.py + 23.0F, this.railW - 14.0F, 0.6F, Col.alpha(var53, var6 * 0.7F));
      LyricsZymuScreen.Tab[] var20 = TABS;
      float var21 = this.py + 27.0F;
      float var22 = this.py + this.ph - 17.0F;
      float var23 = Math.min(24.0F, (var22 - var21) / var20.length);
      float var24 = var21 + Math.max(0.0F, (var22 - var21 - var23 * var20.length) * 0.5F);
      float var25 = var24 + this.tab.ordinal() * var23;
      if (this.railY < 0.0F) {
         this.railY = var25;
      }

      this.railY = Anim.approach(this.railY, var25, 15.0F);
      float var26 = this.px + 6.0F;
      float var27 = this.railW - 10.0F;
      float var28 = 1.4F;
      float var29 = var23 - var28 * 2.0F;
      float var30 = var14 ? 2.5F : (var17 ? 6.0F : 6.5F);
      if (var15 || var17) {
         ThemeRenderer.drawPill(var1, var26, this.railY + var28, var27, var29, var30, true, false, var6);
      } else if (var14) {
         ThemeRenderer.drawPill(var1, var26, this.railY + var28, var27, var29, var30, true, false, var6);
      } else {
         Gfx.glow(var1, var26, this.railY + var28, var27, var29, var30, 3.5F, Col.alpha(var12, var6 * 0.3F));
         Gfx.roundGradient(var1, var26, this.railY + var28, var27, var29, var30, Col.alpha(var13, var6), Col.alpha(var12, var6));
      }

      float var31 = Math.max(6.0F, var29 * 0.56F);
      Gfx.round(
         var1,
         var26 + 2.0F,
         this.railY + var28 + (var29 - var31) * 0.5F,
         2.0F,
         var31,
         1.0F,
         Col.alpha(!var15 && !var17 ? var13 : ThemeRenderer.getOnAccentText(), var6 * 0.92F)
      );
      boolean var32 = var27 >= 54.0F && var23 >= 17.0F;

      for (int var33 = 0; var33 < var20.length; var33++) {
         LyricsZymuScreen.Tab var34 = var20[var33];
         float var35 = var24 + var33 * var23;
         boolean var36 = Ui.inside(var2, var4, var26, var35 + var28, var27, var29);
         if (var36 && this.railHover[var33] < 0.05F && var34 != this.tab) {
            UiSounds.play(UiSounds.HOVER, 1.3F);
         }

         this.railHover[var33] = Anim.approach(this.railHover[var33], var36 ? 1.0F : 0.0F, 14.0F);
         float var37 = 1.0F - Math.min(1.0F, Math.abs(this.railY - var35) / Math.max(1.0F, var23));
         if (this.railHover[var33] > 0.01F && var34 != this.tab) {
            int var38 = var15 ? ThemeRenderer.getSurfaceHoverBg() : (var17 ? 577238488 : (var14 ? 639827848 : 450146103));
            Gfx.round(var1, var26, var35 + var28, var27, var29, var30, Col.alpha(var38, var6 * this.railHover[var33]));
         }

         int var62 = ThemeRenderer.getOnAccentText();
         int var39 = Col.lerp(Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), this.railHover[var33]), var62, var37);
         float var40 = var35 + var23 * 0.5F;
         if (var32) {
            Icons.draw(var1, var34.icon, var26 + 11.5F, var40, 8.6F, Col.alpha(var39, var6));
            float var41 = Math.max(20.0F, var27 - 22.0F);
            Gfx.text(var1, Gfx.ellipsize(var34.title(), Ui.FB, 6.2F, var41), Ui.FB, var26 + 19.5F, var40 - 3.0F, 6.2F, Col.alpha(var39, var6));
         } else {
            Icons.draw(var1, var34.icon, var26 + var27 * 0.5F, var40, 9.5F, Col.alpha(var39, var6));
         }
      }

      if (var16) {
         float var54 = this.py + this.ph - 24.0F;
         float var56 = this.railW - 10.0F;
         float var58 = this.px + 5.0F;
         Gfx.round(var1, var58, var54, var56, 10.0F, 5.0F, Col.alpha(1124035354, var6));
         Gfx.roundOutline(var1, var58, var54, var56, 10.0F, 5.0F, 0.55F, Col.alpha(-855676134, var6));
         Gfx.textCentered(var1, "LyricsZymu × Ozy", Ui.FB, this.px + this.railW * 0.5F, var54 + 2.4F, 4.8F, Col.alpha(-460036, var6));
      }

      Gfx.textCentered(
         var1, "LyricsZymu v1.6", Ui.F, this.px + this.railW * 0.5F, this.py + this.ph - 12.0F, 5.4F, Col.alpha(ThemeRenderer.getTextMuted(), var6 * 0.78F)
      );
      float var55 = 8.0F;
      float var57 = this.px + this.pw - 17.5F;
      float var59 = this.py + 18.0F;
      boolean var60 = Ui.inside(var2, var4, var57 - var55, var59 - var55, var55 * 2.0F, var55 * 2.0F);
      this.closeHover = Anim.approach(this.closeHover, var60 ? 1.0F : 0.0F, 14.0F);
      int var61 = !var15 && !var14 && !var17 ? -15065043 : ThemeRenderer.getSurfaceBg();
      if (var14) {
         float var63 = var55 + this.closeHover * 0.6F;
         Gfx.round(var1, var57 - var63, var59 - var63, var63 * 2.0F, var63 * 2.0F, 2.5F, Col.alpha(Col.lerp(var61, -293988060, this.closeHover * 0.9F), var6));
         Gfx.roundOutline(
            var1, var57 - var63, var59 - var63, var63 * 2.0F, var63 * 2.0F, 2.5F, 0.8F, Col.alpha(Col.lerp(var12, -45715, this.closeHover), var6 * 0.85F)
         );
      } else {
         Gfx.circle(var1, var57, var59, var55 + this.closeHover * 0.9F, Col.alpha(Col.lerp(var61, -4705742, this.closeHover * 0.85F), var6));
         if (var15) {
            Gfx.roundOutlineSpecular(
               var1,
               var57 - var55,
               var59 - var55,
               var55 * 2.0F,
               var55 * 2.0F,
               var55,
               0.8F,
               Col.alpha(ThemeRenderer.getReGlassCardRimTL(false), var6),
               Col.alpha(ThemeRenderer.getReGlassCardRimTR(false), var6),
               Col.alpha(ThemeRenderer.getReGlassRimBL(), var6),
               0
            );
         } else {
            Gfx.roundOutline(
               var1,
               var57 - var55,
               var59 - var55,
               var55 * 2.0F,
               var55 * 2.0F,
               var55,
               0.8F,
               Col.alpha(var17 ? var11.borderNormal : var12, var6 * (var17 ? 0.9F : 0.6F))
            );
         }
      }

      var1.method_51448().pushMatrix();
      var1.method_51448().translate(var57, var59);
      var1.method_51448().rotate(this.closeHover * (float) Math.PI / 2.0F);
      Icons.draw(var1, "close", 0.0F, 0.0F, 7.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var6));
      var1.method_51448().popMatrix();
      this.drawThemeSwitch(var1, var2, var4, var6);
      float var64 = var6 * Anim.easeOutCubic(this.tabT);
      float var65 = (1.0F - Anim.easeOutCubic(this.tabT)) * 8.0F;
      float var66 = this.contentX + 2.0F + var65;
      float var67 = this.themeBox()[0];
      float var42 = Math.max(48.0F, var67 - var66 - 10.0F);
      Gfx.text(
         var1, Gfx.ellipsize(this.tab.title(), Ui.FB, 13.0F, var42), Ui.FB, var66, this.py + 9.5F, 13.0F, Col.alpha(ThemeRenderer.getTextPrimary(), var64)
      );
      Gfx.text(
         var1,
         Gfx.ellipsize(this.tab.subtitle(), Ui.F, 6.4F, Math.max(40.0F, this.contentW - 4.0F)),
         Ui.F,
         var66,
         this.py + 27.5F,
         6.4F,
         Col.alpha(ThemeRenderer.getTextMuted(), var64 * 0.92F)
      );
      Gfx.rect(var1, this.contentX, this.py + 42.5F, this.contentW, 0.6F, Col.alpha(var53, var6 * 0.85F));
      float var43 = Math.max(0.0F, this.contentH - this.contentHgt);
      this.scrollTarget = Math.max(0.0F, Math.min(var43, this.scrollTarget));
      this.scroll = Anim.approach(this.scroll, this.scrollTarget, 16.0F);
      var1.method_44379(
         (int)this.contentX - 10, (int)this.contentY, (int)Math.ceil(this.contentX + this.contentW + 10.0F), (int)Math.ceil(this.contentY + this.contentHgt)
      );
      Ui.setClipBounds(this.contentY, this.contentY + this.contentHgt);

      try {
         float var44 = this.contentX;
         float var45 = this.contentY - this.scroll + var65 * 1.4F;
         boolean var46 = var4 >= this.contentY && var4 <= this.contentY + this.contentHgt;

         for (Ui.Widget var48 : this.widgets) {
            if (!(var45 + var48.y + var48.h < this.contentY - 20.0F) && !(var45 + var48.y > this.contentY + this.contentHgt + 20.0F)) {
               var48.render(var1, var44, var45, var46 ? var2 : -9999.0, var46 ? var4 : -9999.0, var64);
            }
         }
      } finally {
         Ui.clearClipBounds();
         var1.method_44380();
      }

      if (!var15 && !var17) {
         int var68 = var14 ? var11.panelBg : -183495392;
         int var70 = var14 ? var11.panelBgBottom : -183890667;
         if (this.scroll > 1.0F) {
            Gfx.gradientV(var1, this.contentX - 10.0F, this.contentY, this.contentW + 20.0F, 10.0F, Col.alpha(var68, var6), Col.alpha(var68, 0.0F));
         }

         if (this.scroll < var43 - 1.0F) {
            Gfx.gradientV(
               var1,
               this.contentX - 10.0F,
               this.contentY + this.contentHgt - 10.0F,
               this.contentW + 20.0F,
               10.0F,
               Col.alpha(var70, 0.0F),
               Col.alpha(var70, var6)
            );
         }
      }

      this.barMax = var43;
      if (var43 > 0.0F) {
         this.barH = Math.max(18.0F, this.contentHgt * this.contentHgt / this.contentH);
         this.barY = this.contentY + (this.contentHgt - this.barH) * (this.scroll / var43);
         this.barX = this.px + this.pw - 7.0F;
         boolean var69 = this.barDrag || Ui.inside(var2, var4, this.barX - 6.0F, this.barY, 12.0F, this.barH);
         this.barHover = Anim.approach(this.barHover, var69 ? 1.0F : 0.0F, 14.0F);
         Gfx.round(var1, this.barX + 0.25F, this.contentY, 2.0F, this.contentHgt, 1.0F, Col.alpha(var53, var6 * 0.28F));
         float var71 = 2.6F + this.barHover * 1.4F;
         int var72 = var16
            ? Col.lerp(-38118, -460036, 0.25F + this.barHover * 0.75F)
            : (
               var15
                  ? Col.lerp(var53, var12, 0.4F + this.barHover * 0.6F)
                  : (
                     var17
                        ? Col.lerp(2000375924, var11.accentPrimary, this.barHover)
                        : (var14 ? Col.lerp(1998782344, -14483576, this.barHover) : Col.lerp(1440001847, -8333, this.barHover))
                  )
            );
         Gfx.round(var1, this.barX + 1.25F - var71 * 0.5F, this.barY, var71, this.barH, var14 ? 1.0F : var71 * 0.5F, Col.alpha(var72, var6));
      }
   }

   private float[] modeBox() {
      float var1 = 15.0F;
      String[] var2 = this.getModeLabels();
      float var3 = Gfx.textWidth(var2[0], Ui.FB, 6.2F) + 13.0F;
      float var4 = Gfx.textWidth(var2[1], Ui.FB, 6.2F) + 13.0F;
      float var5 = var3 + var4;
      float var6 = this.px + this.pw - 32.0F - var5;
      float var7 = this.py + 10.5F;
      this.modeBoxCache[0] = var6;
      this.modeBoxCache[1] = var7;
      this.modeBoxCache[2] = var5;
      this.modeBoxCache[3] = var1;
      this.modeBoxCache[4] = var3;
      this.modeBoxCache[5] = var4;
      return this.modeBoxCache;
   }

   private String[] getModeLabels() {
      if (this.cachedModeLabels == null) {
         this.cachedModeLabels = new String[]{Ui.tr("lyricszymu.ui.menu.normal"), Ui.tr("lyricszymu.ui.menu.world")};
      }

      return this.cachedModeLabels;
   }

   private float[] themeBox() {
      float[] var1 = this.modeBox();
      UiTheme var2 = ThemeRenderer.getTheme();
      float var3 = Gfx.textWidth(var2.displayName, Ui.FB, 6.0F) + 22.0F;
      float var4 = 15.0F;
      float var5 = var1[0] + var1[2] - var3;
      float var6 = this.py + 10.5F;
      this.themeBoxCache[0] = var5;
      this.themeBoxCache[1] = var6;
      this.themeBoxCache[2] = var3;
      this.themeBoxCache[3] = var4;
      return this.themeBoxCache;
   }

   private void drawThemeSwitch(class_332 var1, double var2, double var4, float var6) {
      float[] var7 = this.themeBox();
      boolean var8 = Ui.inside(var2, var4, var7[0], var7[1], var7[2], var7[3]);
      this.themeHover = Anim.approach(this.themeHover, var8 ? 1.0F : 0.0F, 14.0F);
      ThemeRenderer.drawThemeBadge(var1, var7[0], var7[1], var7[2], var7[3], var8, var6);
   }

   private boolean clickThemeSwitch(double var1, double var3) {
      float[] var6 = this.themeBox();
      if (!Ui.inside(var1, var3, var6[0], var6[1], var6[2], var6[3])) {
         return false;
      }

      ConfigManager.get().uiTheme = ThemeRenderer.getTheme().next();
      ThemeRenderer.syncReGlassCache();
      ConfigManager.save();
      UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
      this.rebuild = true;
      return true;
   }

   private float ox() {
      return this.contentX;
   }

   private float oy() {
      return this.contentY - this.scroll;
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      if (this.closing) {
         return true;
      }

      double var3 = this.lastMx;
      double var5 = this.lastMy;
      if (var1.method_74245() != 0) {
         return super.method_25402(var1, var2);
      }

      if (Ui.inside(var3, var5, this.px + this.pw - 26.5F, this.py + 9.0F, 18.0F, 18.0F)) {
         this.method_25419();
         return true;
      }

      if (this.clickThemeSwitch(var3, var5)) {
         return true;
      }

      if (this.heroVisible && Ui.inside(var3, var5, this.hx, this.hy, this.hw, this.hh)) {
         if (!NowPlaying.pressBar(var3, var5)) {
            NowPlaying.click(var3, var5);
         }

         return true;
      } else {
         LyricsZymuScreen.Tab[] var7 = TABS;
         float var8 = this.py + 27.0F;
         float var9 = this.py + this.ph - 17.0F;
         float var10 = Math.min(24.0F, (var9 - var8) / var7.length);
         float var11 = var8 + Math.max(0.0F, (var9 - var8 - var10 * var7.length) * 0.5F);
         float var12 = this.px + 6.0F;
         float var13 = this.railW - 10.0F;

         for (int var14 = 0; var14 < var7.length; var14++) {
            if (Ui.inside(var3, var5, var12, var11 + var14 * var10, var13, var10)) {
               this.switchTab(var7[var14]);
               return true;
            }
         }

         if (this.barMax > 0.0F && Ui.inside(var3, var5, this.barX - 6.0F, this.barY, 12.0F, this.barH)) {
            this.barGrab = (float)(var5 - this.barY);
            this.barDrag = true;
            return true;
         }

         if (Ui.inside(var3, var5, this.contentX - 10.0F, this.contentY, this.contentW + 20.0F, this.contentHgt)) {
            for (Ui.Widget var15 : this.widgets) {
               if (var15.click(var3, var5, this.ox(), this.oy())) {
                  this.dragging = var15;
                  return true;
               }
            }
         }

         return super.method_25402(var1, var2);
      }
   }

   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (this.barDrag) {
         this.dragBar(this.lastMy);
         return true;
      }

      if (NowPlaying.dragging()) {
         NowPlaying.dragBar(this.lastMx);
         return true;
      }

      if (this.dragging != null) {
         this.dragging.drag(this.lastMx, this.lastMy, this.ox(), this.oy());
      }

      return true;
   }

   public void method_16014(double var1, double var3) {
      if (this.barDrag) {
         this.dragBar(this.lastMy);
      } else {
         if (NowPlaying.dragging()) {
            NowPlaying.dragBar(this.lastMx);
         }

         if (this.dragging != null) {
            this.dragging.drag(this.lastMx, this.lastMy, this.ox(), this.oy());
         }
      }
   }

   public boolean method_25406(class_11909 var1) {
      this.barDrag = false;
      NowPlaying.releaseBar();
      if (this.dragging != null) {
         this.dragging.release();
         this.dragging = null;
      }

      return true;
   }

   private void dragBar(double var1) {
      float var3 = this.contentHgt - this.barH;
      if (!(var3 <= 0.0F)) {
         float var4 = (float)Math.max(0.0, Math.min(1.0, (var1 - this.barGrab - this.contentY) / var3));
         this.scroll = this.scrollTarget = var4 * this.barMax;
      }
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      this.scrollTarget -= (float)var7 * 28.0F;
      return true;
   }

   private boolean anyCapturing() {
      for (Ui.Widget var2 : this.widgets) {
         if (var2.capturesKeys()) {
            return true;
         }
      }

      return false;
   }

   public boolean method_25404(class_11908 var1) {
      for (Ui.Widget var3 : this.widgets) {
         if (var3.capturesKeys() && var3.key(var1)) {
            return true;
         }
      }

      if (!this.anyCapturing() && Keys.openMenu != null && Keys.openMenu.method_1417(var1)) {
         this.method_25419();
         return true;
      }

      if (var1.comp_4795() == 256) {
         this.method_25419();
         return true;
      }

      if (var1.comp_4795() != 264 && var1.comp_4795() != 265) {
         return super.method_25404(var1);
      }

      int var4 = var1.comp_4795() == 264 ? 1 : -1;
      LyricsZymuScreen.Tab[] var5 = TABS;
      this.switchTab(var5[(this.tab.ordinal() + var4 + var5.length) % var5.length]);
      return true;
   }

   public boolean method_25400(class_11905 var1) {
      for (Ui.Widget var3 : this.widgets) {
         if (var3.chr(var1)) {
            return true;
         }
      }

      return super.method_25400(var1);
   }

   public void method_25419() {
      if (!this.closing) {
         this.closing = true;
         ConfigManager.save();
         UiSounds.play(UiSounds.CLOSE, 1.0F);
      }
   }

   public boolean method_25422() {
      return false;
   }

   public enum Tab {
      NOW("now", "music"),
      PRESETS("presets", "themes"),
      LYRICS("lyrics", "lyrics"),
      STYLE("style", "style"),
      DISPLAY("display", "display"),
      EXTRA("extra", "move"),
      SAVED("saved", "saved");

      final String id;
      final String icon;
      private String cachedTitle;
      private String cachedSubtitle;

      Tab(String nullxx, String nullxxx) {
         this.id = nullxx;
         this.icon = nullxxx;
      }

      String title() {
         if (this.cachedTitle == null) {
            this.cachedTitle = Ui.tr("lyricszymu.tab." + this.id);
         }

         return this.cachedTitle;
      }

      String subtitle() {
         if (this.cachedSubtitle == null) {
            this.cachedSubtitle = Ui.tr("lyricszymu.tab." + this.id + ".desc");
         }

         return this.cachedSubtitle;
      }
   }
}
