package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.FoxCollabArt;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.lyrics.EtherealLyricSync;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.AppVolume;
import dev.nebulamusicmusic.media.NebulaDownloader;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.PlaylistManager;
import dev.nebulamusicmusic.media.Track;
import dev.nebulamusicmusic.render.EtherealSweepRenderer;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.render.Themes;
import dev.nebulamusicmusic.render.TopBar;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_332;

public final class NowPlaying {
   private static final float[] btnHover = new float[7];
   private static final float[] btnPress = new float[7];
   private static final float[][] btn = new float[7][4];
   private static int cachedLineIdx = -2;
   private static String cachedLineText = "";
   private static String cachedLineFont = "";
   private static float cachedLineW = -1.0F;
   private static List<EtherealSweepRenderer.AlignedRow> cachedRows = List.of();
   private static float playMorph = -1.0F;
   private static float barX;
   private static float barY;
   private static float barW;
   private static float barHover;
   private static float dragFrac = -1.0F;
   private static boolean barOn;
   private static boolean barDrag;
   private static long dragSentAt;
   private static float volX;
   private static float volY;
   private static float volW;
   private static float volIconX;
   private static float volHover;
   private static float volFrac;
   private static boolean volOn;
   private static boolean volDrag;

   public static boolean pressBar(double var0, double var2) {
      if (Ui.inside(var0, var2, volIconX - 6.0F, volY - 6.0F, 12.0F, 12.0F)) {
         AppVolume.toggleMute();
         UiSounds.play(UiSounds.CLICK, 1.1F);
         return true;
      } else if (volOn && Ui.inside(var0, var2, volX - 3.0F, volY - 5.0F, volW + 6.0F, 10.0F)) {
         volDrag = true;
         volFrac = (float)Math.max(0.0, Math.min(1.0, (var0 - volX) / volW));
         AppVolume.set(volFrac);
         UiSounds.play(UiSounds.SLIDER, 1.0F);
         return true;
      } else if (barOn && Ui.inside(var0, var2, barX - 3.0F, barY - 5.0F, barW + 6.0F, 13.0F)) {
         barDrag = true;
         dragFrac = (float)Math.max(0.0, Math.min(1.0, (var0 - barX) / barW));
         UiSounds.play(UiSounds.CLICK, 1.2F);
         return true;
      } else {
         return false;
      }
   }

   public static boolean dragging() {
      return barDrag || volDrag;
   }

   public static void dragBar(double var0) {
      if (volDrag) {
         float var3 = (float)Math.max(0.0, Math.min(1.0, (var0 - volX) / volW));
         if (Math.abs(var3 - volFrac) > 0.01F) {
            volFrac = var3;
            AppVolume.set(var3);
         }
      } else if (barDrag) {
         float var2 = (float)Math.max(0.0, Math.min(1.0, (var0 - barX) / barW));
         if (Math.abs(var2 - dragFrac) > 0.004F) {
            UiSounds.play(UiSounds.SLIDER, 0.9F + var2 * 0.4F);
         }

         dragFrac = var2;
      }
   }

   public static void releaseBar() {
      volDrag = false;
      if (barDrag) {
         barDrag = false;
         Track var0 = MediaManager.get().track();
         if (var0 != null && var0.durationMs > 0L) {
            MediaManager.get().seek((long)(dragFrac * (float)var0.durationMs));
            dragSentAt = System.currentTimeMillis();
         }
      }
   }

   private NowPlaying() {
   }

   private static float coverH(float var0) {
      return var0 - 24.0F;
   }

   public static float height(float var0) {
      return 36.0F + coverH(var0) + 10.0F + 13.0F + 11.0F + 10.0F + 18.0F + 16.0F + 30.0F + 10.0F + 13.0F + 16.0F;
   }

   public static void renderHero(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, float var9) {
      String var16 = "";
      Themes.Theme var17 = Themes.current();
      MediaManager var18 = MediaManager.get();
      Track var19 = var18.track();
      NebulaConfig var20 = ConfigManager.get();
      if (NebulaTitleScreenRenderer.isAmbientMusicActive()) {
         ThemeRenderer.drawReGlassPanel(var0, var1, var2, var3, var4, Math.max(ThemeRenderer.radius(14.0F, 3.5F), 16.0F), var9);
      } else {
         ThemeRenderer.drawPanel(var0, var1, var2, var3, var4, ThemeRenderer.radius(14.0F, 3.5F), var9);
      }

      float var21 = 12.0F;
      float var22 = var1 + var21;
      float var23 = var3 - var21 * 2.0F;
      float var24 = var2 + 12.0F;
      boolean var25 = var18.isBuffering();
      boolean var26 = var18.isPlaybackReady();
      String var27 = var19 != null && var19.sourceApp != null && !var19.sourceApp.isEmpty() ? var19.sourceApp : var18.connectingSource();
      boolean var28 = "Spotify".equals(var27);
      String var29 = "Browser".equals(var27) ? "YouTube" : var27;
      int var31 = var28 ? -14756000 : ("YouTube".equals(var29) ? -45499 : ("YT Music".equals(var29) ? -65485 : ThemeRenderer.getAccent()));
      boolean var32 = "YouTube".equals(var29);
      boolean var33 = "YT Music".equals(var29);
      if (var25) {
         TopBar.drawConnectingRing(var0, var22 + 7.0F, var24 + 7.0F, 9.2F, var31, var9);
      }

      if (!var28 && !var32 && !var33) {
         Gfx.circle(var0, var22 + 7.0F, var24 + 7.0F, 7.0F, Col.alpha(var31, var9));
         Icons.draw(var0, "play", var22 + 7.6F, var24 + 7.0F, 7.0F, Col.alpha(-1, var9));
      } else {
         Gfx.image(
            var0,
            Nebula.id(var28 ? "textures/gui/logos/spotify.png" : (var33 ? "textures/gui/logos/ytmusic.png" : "textures/gui/logos/youtube.png")),
            128,
            128,
            var22,
            var24,
            14.0F,
            14.0F,
            Col.alpha(-1, var9)
         );
      }

      Gfx.text(var0, var29, Ui.FB, var22 + 18.0F, var24 + 0.5F, 7.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var9));
      if (var25) {
         Gfx.text(var0, "Connecting " + var29 + "...", Ui.F, var22 + 18.0F, var24 + 9.4F, 5.6F, Col.alpha(-10496, var9));
      } else {
         Gfx.text(var0, Ui.tr("nebula.hero.now_playing"), Ui.F, var22 + 18.0F, var24 + 9.4F, 5.6F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      }

      float var34 = var22 + var23 - 11.0F;
      float var35 = var24 + 7.0F;
      boolean var36 = Ui.inside(var5, var7, var34 - 11.0F, var35 - 6.5F, 22.0F, 13.0F);
      btnHover[6] = Anim.approach(btnHover[6], var36 ? 1.0F : 0.0F, 14.0F);
      btnPress[6] = Anim.approach(btnPress[6], 0.0F, 9.0F);
      btn[6][0] = var34;
      btn[6][1] = var35;
      btn[6][2] = 9.0F;
      ThemeRenderer.drawPill(var0, var34 - 11.0F, var35 - 6.0F, 22.0F, 12.0F, ThemeRenderer.radius(5.0F, 2.0F), var36, var36, var9);
      Gfx.textCentered(var0, "+PL", Ui.FB, var34, var35 - 2.6F, 5.4F, Col.alpha(var36 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextPrimary(), var9));
      boolean var37 = var26;
      if (var25 || var37) {
         double var38 = Anim.seconds();

         for (int var40 = 0; var40 < 3; var40++) {
            float var41 = var25
               ? 2.2F + 4.8F * (float)(0.5 + 0.5 * Math.sin(var38 * 6.5 - var40 * 0.9))
               : 2.5F + 5.0F * (float)(0.5 + 0.5 * Math.sin(var38 * (7.0 + var40 * 2.3) + var40));
            int var15 = var25 ? Col.lerp(-10496, var31, var40 / 2.0F) : var31;
            Gfx.round(var0, var22 + var23 - 37.0F + var40 * 4, var24 + 11.0F - var41, 2.4F, var41, 1.2F, Col.alpha(var15, var9));
         }
      }

      var24 += 24.0F;
      float var73 = coverH(var3);
      boolean var39 = CoverArt.ready();
      if (var39) {
         if (!Gfx.isUltraPerf()) {
            Gfx.shadow(var0, var22, var24, var23, var73, 6.0F, 6.0F, Col.alpha(-16777216, var9 * 0.5F));
         }

         CoverArt.draw(var0, var22, var24, var23, var9);
         Gfx.roundOutline(var0, var22, var24, var23, var73, 4.0F, 0.5F, Col.alpha(822083583, var9));
         Gfx.gradientV(var0, var22, var24 + var73 * 0.55F, var23, var73 * 0.45F, Col.alpha(0, var9), Col.alpha(-1073741824, var9));
         var0.method_44379((int)var22, (int)(var24 + var73 * 0.5F), (int)Math.ceil(var22 + var23), (int)Math.ceil(var24 + var73));
         previewLyrics(var0, var22, var24 + var73 * 0.5F, var23, var73 * 0.5F, var9, var17, var20);
         var0.method_44380();
      } else {
         if (ThemeRenderer.isFoxGlass()) {
            FoxCollabArt.drawSleepingFoxCover(var0, var22, var24, var23, 10.0F, var9, var26);
         } else {
            Gfx.roundGradient(var0, var22, var24, var23, var73, 10.0F, Col.alpha(var17.skyTop(), var9), Col.alpha(var17.skyBottom(), var9));
            if (!Gfx.isUltraPerf()) {
               double var74 = Anim.seconds();

               for (int var63 = 0; var63 < 20; var63++) {
                  float var42 = var22 + 6.0F + Anim.hash01(var63 * 13L) * (var23 - 12.0F);
                  float var43 = var24 + 5.0F + Anim.hash01(var63 * 29L + 7L) * (var73 * 0.55F);
                  float var44 = 0.35F + 0.65F * (float)(0.5 + 0.5 * Math.sin(var74 * (1.0F + Anim.hash01(var63) * 2.0F) + var63));
                  Gfx.circle(var0, var42, var43, 0.5F + Anim.hash01(var63 * 7L) * 0.5F, Col.alpha(-1, var9 * var44 * 0.8F));
               }
            }
         }

         var0.method_44379((int)var22, (int)var24, (int)Math.ceil(var22 + var23), (int)Math.ceil(var24 + var73));
         previewLyrics(var0, var22, var24, var23, var73, var9, var17, var20);
         var0.method_44380();
      }

      String var75 = var19 == null ? Ui.tr("nebula.hero.nothing_title") : var19.title;
      String var76 = var19 == null ? Ui.tr("nebula.hero.nothing_sub") : var19.artist;
      float var67;
      Gfx.text(
         var0, Gfx.ellipsize(var75, Ui.FB, 10.5F, var23), Ui.FB, var22, var67 = var24 + (var73 + 10.0F), 10.5F, Col.alpha(ThemeRenderer.getTextPrimary(), var9)
      );
      Gfx.text(var0, Gfx.ellipsize(var76, Ui.F, 7.4F, var23), Ui.F, var22, var24 = var67 + 13.0F, 7.4F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      var24 += 21.0F;
      long var77 = Math.max(0L, var18.positionRaw());
      long var78 = var19 == null ? 0L : var19.durationMs;
      float var14 = var78 > 0L ? Math.min(1.0F, (float)var77 / (float)var78) : 0.0F;
      if (barDrag) {
         var14 = dragFrac;
      } else if (dragFrac >= 0.0F && System.currentTimeMillis() - dragSentAt < 900L) {
         var14 = dragFrac;
      } else {
         dragFrac = -1.0F;
      }

      barX = var22;
      barY = var24;
      barW = var23;
      barOn = var78 > 0L;
      boolean var47 = barOn && Ui.inside(var5, var7, var22 - 3.0F, var24 - 5.0F, var23 + 6.0F, 13.0F);
      barHover = Anim.approach(barHover, !var47 && !barDrag ? 0.0F : 1.0F, 14.0F);
      float var48 = 3.0F + barHover * 1.2F;
      int var49 = var28 ? -14756000 : ThemeRenderer.getAccent();
      Gfx.round(var0, var22, var24 + 1.5F - var48 / 2.0F, var23, var48, var48 / 2.0F, Col.alpha(ThemeRenderer.getTrackBg(), var9));
      if (var14 > 0.0F) {
         Gfx.round(
            var0,
            var22,
            var24 + 1.5F - var48 / 2.0F,
            Math.max(var48, var23 * var14),
            var48,
            var48 / 2.0F,
            Col.alpha(!(barHover > 0.05F) && (!ThemeRenderer.isGlassTheme() || !ThemeRenderer.isReGlassLight()) ? -1 : var49, var9)
         );
      }

      Gfx.circle(
         var0, var22 + var23 * var14, var24 + 1.5F, 2.6F + barHover * 1.4F, Col.alpha(ThemeRenderer.isGlassTheme() ? ThemeRenderer.getTextPrimary() : -1, var9)
      );
      Gfx.text(
         var0,
         fmt(var19 == null ? 0L : (var78 > 0L ? (long)(var14 * (float)var78) : var77)),
         Ui.F,
         var22,
         var24 + 6.0F,
         5.6F,
         Col.alpha(barDrag ? (ThemeRenderer.isGlassTheme() ? ThemeRenderer.getTextPrimary() : -856070) : ThemeRenderer.getTextMuted(), var9)
      );
      String var50 = var78 > 0L ? fmt(var78) : "--:--";
      Gfx.text(var0, var50, Ui.F, var22 + var23 - Gfx.textWidth(var50, Ui.F, 5.6F), var24 + 6.0F, 5.6F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      var24 += 18.0F;
      float var51 = AppVolume.get();
      if (volDrag) {
         var51 = volFrac;
      }

      boolean var52 = AppVolume.muted();
      volIconX = var22 + 4.0F;
      volX = var22 + 14.0F;
      volY = var24 + 4.0F;
      volW = var23 - 40.0F;
      volOn = var51 >= 0.0F;
      boolean var53 = volOn && Ui.inside(var5, var7, volX - 3.0F, volY - 5.0F, volW + 6.0F, 10.0F);
      volHover = Anim.approach(volHover, !var53 && !volDrag ? 0.0F : 1.0F, 14.0F);
      Icons.draw(
         var0,
         !var52 && (!volOn || !(var51 < 0.01F)) ? "volume" : "mute",
         volIconX,
         volY,
         8.0F,
         Col.alpha(volOn ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var9)
      );
      if (volOn) {
         float var13 = var52 ? 0.0F : var51;
         float var12 = 2.5F + volHover;
         Gfx.round(var0, volX, volY - var12 / 2.0F, volW, var12, var12 / 2.0F, Col.alpha(ThemeRenderer.getTrackBg(), var9));
         if (var13 > 0.0F) {
            Gfx.round(
               var0,
               volX,
               volY - var12 / 2.0F,
               Math.max(var12, volW * var13),
               var12,
               var12 / 2.0F,
               Col.alpha(!(volHover > 0.05F) && (!ThemeRenderer.isGlassTheme() || !ThemeRenderer.isReGlassLight()) ? -1 : var49, var9)
            );
         }

         Gfx.circle(
            var0, volX + volW * var13, volY, 2.4F + volHover * 1.2F, Col.alpha(ThemeRenderer.isGlassTheme() ? ThemeRenderer.getTextPrimary() : -1, var9)
         );
         Gfx.text(var0, Math.round(var13 * 100.0F) + "%", Ui.F, volX + volW + 5.0F, volY - 2.8F, 5.6F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      } else {
         Gfx.text(
            var0,
            Gfx.ellipsize(Ui.tr("nebula.player.volume_none"), Ui.F, 5.6F, var23 - 18.0F),
            Ui.F,
            volX,
            volY - 2.8F,
            5.6F,
            Col.alpha(ThemeRenderer.getTextMuted(), var9)
         );
      }

      float var71;
      float var62 = (var71 = var24 + 16.0F) + 13.0F;
      float var61 = var1 + var3 / 2.0F;
      drawButton(var0, 0, var61 - 34.0F, var62, 10.0F, "prev", var5, var7, var9, false);
      boolean var11 = var19 != null && var19.playing;
      if (playMorph < 0.0F) {
         playMorph = var11 ? 1.0F : 0.0F;
      }

      playMorph = Anim.approach(playMorph, var11 ? 1.0F : 0.0F, 12.0F);
      drawButton(var0, 1, var61, var62, 13.0F, var11 ? "pause" : "play", var5, var7, var9, true);
      drawButton(var0, 2, var61 + 34.0F, var62, 10.0F, "next", var5, var7, var9, false);
      drawDownloadBtn(var0, 5, var61 - 62.0F, var62, 7.5F, var5, var7, var9, var19);
      drawRepeat(var0, 4, var61 + 62.0F, var62, 7.5F, var5, var7, var9, -14756000);
      var24 = var71 + 40.0F;
      MediaManager.LyricsState var55 = var18.lyricsState();
      Lyrics var56 = var18.lyrics();
      int var10;
      if (var25) {
         var16 = var19 == null ? "Connecting " + var29 + "..." : "Buffering " + var29 + " (> 0ms)...";
         var10 = -10496;
      } else if (var19 == null) {
         var16 = Ui.tr(var18.statusKey());
         var10 = -9541498;
      } else if (var55 == MediaManager.LyricsState.SEARCHING) {
         var16 = Ui.tr("nebula.lyrics.searching");
         var10 = -11414;
      } else if (var55 == MediaManager.LyricsState.NOT_FOUND) {
         var16 = Ui.tr("nebula.lyrics.not_found");
         var10 = -34182;
      } else if (var56 != null && !var56.synced) {
         var16 = Ui.tr("nebula.lyrics.estimated");
         var10 = -18326;
      } else {
         var16 = Ui.tr("nebula.lyrics.synced");
         var10 = -11870592;
      }

      float var57 = var24;
      var16 = Gfx.ellipsize(var16, Ui.F, 6.4F, var23 - 36.0F);
      float var58 = Gfx.textWidth(var16, Ui.F, 6.4F) + 18.0F + (var19 != null ? 14 : 0);
      float var59 = var61 - var58 / 2.0F;
      Gfx.round(var0, var59, var57, var58, 13.0F, ThemeRenderer.radius(6.5F, 2.5F), Col.alpha(ThemeRenderer.getSubPanelBg(), var9));
      if (ThemeRenderer.isTerminal()) {
         Gfx.roundOutline(var0, var59, var57, var58, 13.0F, 2.5F, 0.55F, Col.alpha(ThemeRenderer.getBorder(), var9));
      }

      Gfx.circle(var0, var59 + 7.0F, var57 + 6.5F, 2.4F, Col.alpha(var10, var9));
      Gfx.text(var0, var16, Ui.F, var59 + 12.0F, var57 + 3.3F, 6.4F, Col.alpha(ThemeRenderer.getTextPrimary(), var9));
      if (var19 != null) {
         boolean var60 = Ui.inside(var5, var7, var59 + var58 - 15.0F, var57, 15.0F, 13.0F);
         btnHover[3] = Anim.approach(btnHover[3], var60 ? 1.0F : 0.0F, 14.0F);
         btn[3][0] = var59 + var58 - 8.0F;
         btn[3][1] = var57 + 6.5F;
         btn[3][2] = 7.0F;
         var0.method_51448().pushMatrix();
         var0.method_51448().translate(btn[3][0], btn[3][1]);
         var0.method_51448().rotate(btnHover[3] * 1.2F);
         Icons.draw(var0, "refresh", 0.0F, 0.0F, 7.0F, Col.alpha(Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), btnHover[3]), var9));
         var0.method_51448().popMatrix();
      } else {
         btn[3][2] = 0.0F;
      }

      if (var19 != null && var56 != null) {
         Gfx.textCentered(
            var0,
            Ui.tr("nebula.hero.source", sourceName(var56.source)),
            Ui.F,
            var61,
            var2 + var4 - 9.5F,
            5.4F,
            Col.alpha(ThemeRenderer.getTextMuted(), var9)
         );
      }
   }

   static String sourceName(String var0) {
      String var1 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT);
      String var2 = var1.contains("musixmatch")
         ? "Musixmatch"
         : (var1.contains("netease") ? "NetEase" : (var1.contains("lrclib") ? "LRCLIB" : (var0 != null && !var0.isBlank() ? var0 : "?")));
      if (var1.contains("word")) {
         var2 = var2 + " · " + Ui.tr("nebula.hero.word_by_word");
      }

      return var2;
   }

   private static String fmt(long var0) {
      return Gfx.formatTime(var0);
   }

   private static void drawButton(
      class_332 var0, int var1, float var2, float var3, float var4, String var5, double var6, double var8, float var10, boolean var11
   ) {
      boolean var12 = Ui.inside(var6, var8, var2 - var4, var3 - var4, var4 * 2.0F, var4 * 2.0F);
      if (var12 && btnHover[var1] < 0.05F) {
         UiSounds.play(UiSounds.HOVER, 1.25F);
      }

      btnHover[var1] = Anim.approach(btnHover[var1], var12 ? 1.0F : 0.0F, 14.0F);
      btnPress[var1] = Anim.approach(btnPress[var1], 0.0F, 9.0F);
      btn[var1][0] = var2;
      btn[var1][1] = var3;
      btn[var1][2] = var4;
      float var13 = var4 * (1.0F + btnHover[var1] * 0.07F - btnPress[var1] * 0.12F);
      boolean var14 = ThemeRenderer.isTerminal();
      if (var11) {
         Gfx.glow(
            var0,
            var2 - var13,
            var3 - var13,
            var13 * 2.0F,
            var13 * 2.0F,
            var14 ? 3.0F : var13,
            5.0F,
            Col.alpha(ThemeRenderer.getAccent(), var10 * (0.25F + 0.3F * btnHover[var1]))
         );
         if (var14) {
            Gfx.round(var0, var2 - var13, var3 - var13, var13 * 2.0F, var13 * 2.0F, 3.0F, Col.alpha(ThemeRenderer.getAccent(), var10));
            Icons.draw(var0, var5, var2 + (var5.equals("play") ? 1.0F : 0.0F), var3, var13 * 0.95F, Col.alpha(ThemeRenderer.getOnAccentText(), var10));
         } else {
            boolean var15 = ThemeRenderer.isGlassTheme() && ThemeRenderer.isReGlassLight();
            Gfx.circle(var0, var2, var3, var13, Col.alpha(var15 ? ThemeRenderer.getAccent() : -1, var10));
            Icons.draw(
               var0,
               var5,
               var2 + (var5.equals("play") ? 1.0F : 0.0F),
               var3,
               var13 * 0.95F,
               Col.alpha(var15 ? ThemeRenderer.getOnAccentText() : -15330529, var10)
            );
         }
      } else if (var14) {
         Gfx.round(
            var0,
            var2 - var13,
            var3 - var13,
            var13 * 2.0F,
            var13 * 2.0F,
            2.5F,
            Col.alpha(Col.lerp(ThemeRenderer.getSurfaceBg(), ThemeRenderer.getSurfaceHoverBg(), btnHover[var1]), var10)
         );
         Gfx.roundOutline(
            var0,
            var2 - var13,
            var3 - var13,
            var13 * 2.0F,
            var13 * 2.0F,
            2.5F,
            0.6F,
            Col.alpha(Col.lerp(ThemeRenderer.getBorder(), ThemeRenderer.getBorderHover(), btnHover[var1]), var10)
         );
         Icons.draw(var0, var5, var2, var3, var13 * 0.95F, Col.alpha(ThemeRenderer.getTextPrimary(), var10));
      } else {
         Gfx.circle(
            var0,
            var2,
            var3,
            var13,
            Col.alpha(
               Col.lerp(
                  ThemeRenderer.isGlassTheme() ? ThemeRenderer.getSurfaceBg() : 553648127,
                  ThemeRenderer.isGlassTheme() ? ThemeRenderer.getSurfaceHoverBg() : 956301311,
                  btnHover[var1]
               ),
               var10
            )
         );
         Icons.draw(var0, var5, var2, var3, var13 * 0.95F, Col.alpha(ThemeRenderer.isGlassTheme() ? ThemeRenderer.getTextPrimary() : -1, var10));
      }
   }

   private static void drawDownloadBtn(class_332 var0, int var1, float var2, float var3, float var4, double var5, double var7, float var9, Track var10) {
      if (var10 == null) {
         btn[var1][2] = 0.0F;
      } else {
         NativeAudioPlayer.NativeTrack var11 = NativeAudioPlayer.get().activeTrack();
         NativeAudioPlayer.NativeTrack var12 = var11 != null
            ? var11
            : new NativeAudioPlayer.NativeTrack("", var10.sourceApp, var10.title, var10.artist, var10.album, var10.durationMs, "", null, "", "", "", "", false);
         boolean var13 = Ui.inside(var5, var7, var2 - var4, var3 - var4, var4 * 2.0F, var4 * 2.0F);
         if (var13 && btnHover[var1] < 0.05F) {
            UiSounds.play(UiSounds.HOVER, 1.25F);
         }

         btnHover[var1] = Anim.approach(btnHover[var1], var13 ? 1.0F : 0.0F, 14.0F);
         btnPress[var1] = Anim.approach(btnPress[var1], 0.0F, 9.0F);
         btn[var1][0] = var2;
         btn[var1][1] = var3;
         btn[var1][2] = var4;
         float var14 = var4 * (1.0F + btnHover[var1] * 0.07F - btnPress[var1] * 0.12F);
         boolean var15 = NebulaDownloader.isDownloading(var12);
         boolean var16 = NebulaDownloader.isDownloaded(var12);
         int var17 = var16
            ? -11870592
            : (var15 ? ThemeRenderer.getAccent() : Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), btnHover[var1]));
         Icons.draw(var0, "download", var2, var3, var14 * 1.25F, Col.alpha(var17, var9));
         if (var16 || var15) {
            Gfx.circle(var0, var2, var3 + var14 + 1.6F, 1.3F, Col.alpha(var17, var9));
         }
      }
   }

   static void drawRepeat(class_332 var0, int var1, float var2, float var3, float var4, double var5, double var7, float var9, int var10) {
      int var11 = MediaManager.get().repeat();
      boolean var12 = Ui.inside(var5, var7, var2 - var4, var3 - var4, var4 * 2.0F, var4 * 2.0F);
      if (var12 && btnHover[var1] < 0.05F) {
         UiSounds.play(UiSounds.HOVER, 1.25F);
      }

      btnHover[var1] = Anim.approach(btnHover[var1], var12 ? 1.0F : 0.0F, 14.0F);
      btnPress[var1] = Anim.approach(btnPress[var1], 0.0F, 9.0F);
      btn[var1][0] = var2;
      btn[var1][1] = var3;
      btn[var1][2] = var4;
      float var13 = var4 * (1.0F + btnHover[var1] * 0.07F - btnPress[var1] * 0.12F);
      int var14 = var11 == 0 ? Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), btnHover[var1]) : var10;
      Icons.draw(var0, var11 == 1 ? "repeat_one" : "repeat", var2, var3 - 0.5F, var13 * 1.35F, Col.alpha(var14, var9));
      if (var11 != 0) {
         Gfx.circle(var0, var2, var3 + var13 + 1.6F, 1.3F, Col.alpha(var10, var9));
      }
   }

   public static void click(double var0, double var2) {
      MediaManager var4 = MediaManager.get();
      if (pressBar(var0, var2)) {
         if (!volDrag) {
            releaseBar();
         } else {
            volDrag = false;
         }
      } else {
         for (int var5 = 0; var5 < 7; var5++) {
            float[] var10 = btn[var5];
            double var6;
            double var8;
            if (!(var10[2] <= 0.0F) && (var8 = var0 - var10[0]) * var8 + (var6 = var2 - var10[1]) * var6 <= (var10[2] + 2.0F) * (var10[2] + 2.0F)) {
               btnPress[var5] = 1.0F;
               UiSounds.play(UiSounds.CLICK, var5 == 1 ? 1.0F : 1.15F);
               switch (var5) {
                  case 0:
                     var4.previous();
                     break;
                  case 1:
                     var4.playPause();
                     break;
                  case 2:
                     var4.next();
                     break;
                  case 3:
                     var4.refetch();
                     break;
                  case 4:
                     var4.cycleRepeat();
                     break;
                  case 5:
                     Track var11 = var4.track();
                     NativeAudioPlayer.NativeTrack var12 = NativeAudioPlayer.get().activeTrack();
                     if (var12 == null && var11 != null) {
                        var12 = new NativeAudioPlayer.NativeTrack(
                           "", var11.sourceApp, var11.title, var11.artist, var11.album, var11.durationMs, "", null, "", "", "", "", false
                        );
                     }

                     if (var12 != null) {
                        NebulaDownloader.download(var12);
                     }
                     break;
                  case 6:
                     PlaylistManager.get().addCurrentTrack(null);
               }

               return;
            }
         }
      }
   }

   private static void previewLyrics(class_332 var0, float var1, float var2, float var3, float var4, float var5, Themes.Theme var6, NebulaConfig var7) {
      MediaManager var8 = MediaManager.get();
      Lyrics var9 = var8.lyrics();
      long var10 = var8.position();
      boolean var12 = var8.isPlaybackReady();
      boolean var13 = var8.isBuffering();
      String var14 = var7.font;
      if (var9 != null && var10 >= 0L && var12) {
         EtherealLyricSync.SyncState var27 = var9.syncStateAt(var10);
         EtherealSweepRenderer.SweepPalette var28 = EtherealSweepRenderer.resolvePalette(true);
         if (var27.activeLineIdx() < 0) {
            if (var27.showWaitDots()) {
               var0.method_51448().pushMatrix();
               var0.method_51448().translate(var1 + var3 / 2.0F, var2 + var4 / 2.0F);
               var0.method_51448().rotate((float)Math.toRadians(-4.0));
               var0.method_51448().translate(-(var1 + var3 / 2.0F), -(var2 + var4 / 2.0F));
               EtherealSweepRenderer.drawWaitDots2D(
                  var0, var1 + var3 * 0.5F, var2 + var4 * 0.5F, 3.0F, 11.0F, var27.waitProgress(var10), var5, var28, var7.glow
               );
               var0.method_51448().popMatrix();
            }
         } else {
            Lyrics.Line var29 = var9.lines.get(var27.activeLineIdx());
            EtherealLyricSync.WordTimeline var30 = var9.timelineAt(var29.index);
            String var19 = var30 != null && !var30.text.isEmpty() ? var30.text : var29.text;
            float var20 = 13.0F;
            if (cachedLineIdx != var29.index || !var19.equals(cachedLineText) || !var14.equals(cachedLineFont) || Math.abs(cachedLineW - var3) > 0.5F) {
               cachedLineIdx = var29.index;
               cachedLineText = var19;
               cachedLineFont = var14;
               cachedLineW = var3;
               cachedRows = EtherealSweepRenderer.wrapAlignedRows(var19, var14, var20, Math.max(40.0F, var3 - 18.0F));
            }

            List var21 = cachedRows;
            float var22 = var20 * 1.25F;
            float var23 = var2 + var4 * 0.5F - var21.size() * var22 / 2.0F;
            int var24 = Math.max(1, var19.length());
            var0.method_51448().pushMatrix();
            var0.method_51448().translate(var1 + var3 / 2.0F, var2 + var4 / 2.0F);
            var0.method_51448().rotate((float)Math.toRadians(-4.0));
            var0.method_51448().translate(-(var1 + var3 / 2.0F), -(var2 + var4 / 2.0F));

            for (int var25 = 0; var25 < var21.size(); var25++) {
               EtherealSweepRenderer.AlignedRow var26 = (EtherealSweepRenderer.AlignedRow)var21.get(var25);
               EtherealSweepRenderer.drawSweptRowCentered2D(
                  var0,
                  var26.text(),
                  var30,
                  var26.offset(),
                  var24,
                  var10,
                  var14,
                  var1 + var3 * 0.5F,
                  var23 + var25 * var22,
                  var20,
                  var28,
                  var5,
                  var7.glow,
                  false
               );
            }

            var0.method_51448().popMatrix();
         }
      } else {
         String var15 = var13
            ? "Connecting " + var8.connectingSource() + "..."
            : (
               var8.track() != null && !var8.hasPlaybackStarted()
                  ? "Menunggu audio (> 0ms)..."
                  : (var8.track() == null ? Ui.tr("nebula.hero.preview_idle") : Ui.tr("nebula.hero.preview_wait"))
            );
         float var16 = 12.0F;
         boolean var17 = NebulaTitleScreenRenderer.isAmbientMusicActive();
         int var18 = var13 ? -10496 : (var17 ? -1 : var6.main());
         Gfx.neon(
            var0,
            Gfx.ellipsize(var15, var14, var16, var3 - 16.0F),
            var14,
            var1 + var3 / 2.0F,
            var2 + var4 / 2.0F - var16 / 2.0F - 4.0F,
            var16,
            var18,
            var17 ? -1 : var6.a(),
            var17 ? -2130706433 : var6.b(),
            var5 * (var17 ? 0.96F : 0.85F),
            false,
            var7.glow ? 0.6F : 0.0F
         );
      }
   }
}
