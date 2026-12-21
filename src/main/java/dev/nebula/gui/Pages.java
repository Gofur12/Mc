package dev.nebula.gui;

import dev.nebula.Keys;
import dev.nebula.config.ConfigManager;
import dev.nebula.config.NebulaConfig;
import dev.nebula.gui.theme.DimensionUiFrames;
import dev.nebula.gui.theme.ThemeRenderer;
import dev.nebula.gui.theme.UiTheme;
import dev.nebula.media.AppVolume;
import dev.nebula.media.MediaManager;
import dev.nebula.media.SpotifyWeb;
import dev.nebula.media.Track;
import dev.nebula.render.Chroma;
import dev.nebula.render.CollagePopLyrics;
import dev.nebula.render.ExtraHud;
import dev.nebula.render.Fonts;
import dev.nebula.render.Gfx;
import dev.nebula.render.KineticLyrics;
import dev.nebula.render.SparkleDriftLyrics;
import dev.nebula.render.StickerPulseLyrics;
import dev.nebula.render.Themes;
import dev.nebula.render.WorldLyrics;
import dev.nebula.util.Anim;
import dev.nebula.util.Col;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_332;
import net.minecraft.class_4063;
import net.minecraft.class_4066;

final class Pages {
   private static int skyPage;
   private static final int[] DARK;
   private static final int[] BRIGHT;
   private static final int[] PLAIN_PALETTE;
   private static final int[] SKY_PALETTE;
   private static final int[] AURORA_PALETTE;
   private static int cosSlot;
   private static String pasteStatus;
   private static final int[] TARGETS;
   private static int cachedPerfFps = -1;
   private static String cachedPerfFpsStr = "0";
   private static long cachedPerfCostDeci = -1L;
   private static String cachedPerfCostStr = "";
   private static int cachedPerfLevel = -2;
   private static boolean cachedPerfAuto = false;
   private static String cachedPerfLevelStr = "";
   private static final String[] INT_0_255 = new String[256];
   private static final String[] PCT_0_100;
   private static String reGlassTintDraft;
   private static String reGlassTintLastHex;
   private static String reGlassAccentDraft;
   private static String reGlassAccentLastHex;
   private static int cachedReGlassPreviewTint = -1;
   private static int cachedReGlassPreviewAcc = -1;
   private static int cachedReGlassPreviewGlassPct = -1;
   private static int cachedReGlassPreviewRimPct = -1;
   private static boolean cachedReGlassPreviewSync;
   private static String cachedReGlassPreviewMeta = "";
   private static String nebulaKeyNotice = "";
   private static boolean nebulaKeyNoticeErr;
   private static final String[] STYLE_KEYS = new String[]{
      "lyricsnebula.style.floating",
      "lyricsnebula.style.world_3d",
      "lyricsnebula.style.kinetic",
      "lyricsnebula.style.collage_pop",
      "lyricsnebula.style.sticker_pulse",
      "lyricsnebula.style.sparkle_drift"
   };

   private Pages() {
   }

   private static NebulaConfig c() {
      return ConfigManager.get();
   }

   private static String pct(double var0) {
      return Math.round(var0 * 100.0) + "%";
   }

   private static String ms(double var0) {
      long var2 = Math.round(var0);
      return var2 == 0L ? "0 ms" : (var2 > 0L ? "+" : "") + String.format(Locale.ROOT, "%.2f s", var2 / 1000.0);
   }

   private static String mult(double var0) {
      return String.format(Locale.ROOT, "%.2fx", var0);
   }

   static List<Ui.Widget> build(NebulaHubScreen.Tab var0, NebulaHubScreen var1, boolean var2) {
      ArrayList var3 = new ArrayList();
      switch (var0) {
         case NOW:
            now(var3, var2, var1);
            break;
         case LYRICS:
            lyrics(var3, var1);
            break;
         case STYLE:
            style(var3, var1);
            break;
         case DISPLAY:
            display(var3, var1);
            break;
         case EXTRA:
            extra(var3, var1);
            break;
         case SAVED:
            saved(var3, var1);
      }

      var3.add(new Ui.Spacer(8.0F));
      return var3;
   }

   private static void now(List<Ui.Widget> var0, boolean var1, NebulaHubScreen var2) {
      if (!var1) {
         var0.add(
            new Ui.Custom(
               var0x -> NowPlaying.height(var0x),
               (var0x, var1x, var2x, var3x, var4, var5, var7, var9) -> NowPlaying.renderHero(var0x, var1x, var2x, var3x, var4, var5, var7, var9),
               (var0x, var2x, var4, var5, var6, var7) -> {
                  if (!Ui.inside(var0x, var2x, var4, var5, var6, var7)) {
                     return false;
                  }

                  NowPlaying.click(var0x, var2x);
                  return true;
               }
            )
         );
      }

      var0.add(
         new Ui.Card()
            .add(
               new Ui.Button(
                  "lyricsnebula.opt.open_player",
                  "lyricsnebula.opt.open_player.desc",
                  () -> Ui.tr("lyricsnebula.button.open"),
                  "music",
                  true,
                  () -> class_310.method_1551().method_1507(new PlayerScreen())
               )
            )
      );
      var0.add(new Ui.Section("lyricsnebula.section.quick"));
      Ui.Card var3 = new Ui.Card()
         .add(new Ui.Toggle("lyricsnebula.opt.enabled", "lyricsnebula.opt.enabled.desc", () -> c().enabled, var0x -> c().enabled = var0x))
         .add(new Ui.Toggle("lyricsnebula.opt.lyrics_on", "lyricsnebula.opt.lyrics_on.desc", () -> c().lyricsOn, var0x -> {
            c().lyricsOn = var0x;
            WorldLyrics.clear();
            KineticLyrics.clear();
            CollagePopLyrics.clear();
            StickerPulseLyrics.clear();
            SparkleDriftLyrics.clear();
         }))
         .add(styleSelector(var2, false))
         .add(new Ui.Toggle("lyricsnebula.opt.sky_follow", "lyricsnebula.opt.sky_follow.desc", () -> c().skyFollow, var0x -> c().skyFollow = var0x));
      if (c().lyricsStyle == NebulaConfig.LyricsStyle.WORLD_3D) {
         addWorld3dOptions(var3, var2);
      } else if (c().lyricsStyle == NebulaConfig.LyricsStyle.KINETIC) {
         addKineticOptions(var3, var2);
      } else if (c().lyricsStyle == NebulaConfig.LyricsStyle.COLLAGE_POP) {
         addCollagePopOptions(var3, var2);
      } else if (c().lyricsStyle == NebulaConfig.LyricsStyle.STICKER_PULSE) {
         addStickerPulseOptions(var3, var2);
      } else if (c().lyricsStyle == NebulaConfig.LyricsStyle.SPARKLE_DRIFT) {
         addSparkleDriftOptions(var3, var2);
      }

      var0.add(
         var3.add(new Ui.Slider("lyricsnebula.opt.scale", 0.4, 2.5, 0.05, () -> c().lyricsScale, var0x -> c().lyricsScale = (float)var0x, Pages::mult))
            .add(new Ui.Toggle("lyricsnebula.opt.top_bar", "lyricsnebula.opt.top_bar.desc", () -> c().showTopBar || c().showTopbarIsland, var0x -> {
               c().showTopBar = var0x;
               c().showTopbarIsland = var0x;
            }))
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.top_bar_shape",
                  "lyricsnebula.opt.top_bar_shape.desc",
                  new String[]{"lyricsnebula.topbar.shape.island", "lyricsnebula.topbar.shape.notch"},
                  () -> c().topBarShape.ordinal(),
                  var0x -> c().topBarShape = NebulaConfig.TopBarShape.values()[var0x]
               )
            )
            .add(new Ui.Toggle("lyricsnebula.opt.chroma", "lyricsnebula.opt.chroma.desc", () -> c().chroma, var0x -> c().chroma = var0x))
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.chroma_color",
                  null,
                  Arrays.stream(Chroma.COLORS).map(var0x -> "lyricsnebula.chroma." + var0x).toArray(String[]::new),
                  () -> c().chromaColor,
                  var0x -> c().chromaColor = var0x
               )
            )
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.music_volume",
                  0.0,
                  1.0,
                  0.01,
                  () -> Math.max(0.0F, AppVolume.get()),
                  var0x -> AppVolume.set((float)var0x),
                  var0x -> AppVolume.get() < 0.0F ? "—" : Math.round(var0x * 100.0) + "%"
               )
            )
      );
      source(var0, var2);
   }

   private static void lyrics(List<Ui.Widget> var0, NebulaHubScreen var1) {
      var0.add(new Ui.Section("lyricsnebula.section.general"));
      var0.add(new Ui.Card().add(new Ui.Toggle("lyricsnebula.opt.lyrics_on", "lyricsnebula.opt.lyrics_on.desc", () -> c().lyricsOn, var0x -> {
         c().lyricsOn = var0x;
         WorldLyrics.clear();
         KineticLyrics.clear();
         CollagePopLyrics.clear();
         StickerPulseLyrics.clear();
         SparkleDriftLyrics.clear();
      })).add(styleSelector(var1, true)));
      var0.add(new Ui.Section("lyricsnebula.section.size"));
      Ui.Card var2 = new Ui.Card()
         .add(
            new Ui.Button(
               "lyricsnebula.opt.hud_move_2d",
               "lyricsnebula.opt.hud_move_2d.desc",
               () -> Ui.tr("lyricsnebula.button.open"),
               "move",
               true,
               () -> class_310.method_1551().method_1507(new HudEditorScreen(var1))
            )
         )
         .add(new Ui.Slider("lyricsnebula.opt.scale", 0.4, 2.5, 0.05, () -> c().lyricsScale, var0x -> c().lyricsScale = (float)var0x, Pages::mult));
      if (c().lyricsStyle == NebulaConfig.LyricsStyle.FLOATING) {
         var2.add(new Ui.Slider("lyricsnebula.opt.distance", 0.4, 2.0, 0.05, () -> c().lyricsDistance, var0x -> c().lyricsDistance = (float)var0x, Pages::mult))
            .add(new Ui.Toggle("lyricsnebula.opt.follow_view", "lyricsnebula.opt.follow_view.desc", () -> c().followView, var0x -> c().followView = var0x))
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.float_height",
                  -1.0,
                  4.0,
                  0.25,
                  () -> c().floatHeight,
                  var0x -> c().floatHeight = (float)var0x,
                  var0x -> (var0x > 0.0 ? "+" : "") + String.format(Locale.ROOT, "%.2f", var0x).replaceAll("0+$", "").replaceAll("\\.$", "")
               )
            );
      }

      if (c().lyricsStyle == NebulaConfig.LyricsStyle.SKY) {
         var2.add(
               new Ui.Slider(
                  "lyricsnebula.opt.distance",
                  30.0,
                  300.0,
                  10.0,
                  () -> c().skyDistance,
                  var0x -> c().skyDistance = (float)var0x,
                  var0x -> Math.round(var0x) + "m"
               )
            )
            .add(new Ui.Toggle("lyricsnebula.opt.sky_words", "lyricsnebula.opt.sky_words.desc", () -> c().skyWords, var0x -> c().skyWords = var0x));
      }

      if (c().lyricsStyle == NebulaConfig.LyricsStyle.WORLD_3D) {
         addWorld3dOptions(var2, var1);
      } else if (c().lyricsStyle == NebulaConfig.LyricsStyle.KINETIC) {
         addKineticOptions(var2, var1);
      } else if (c().lyricsStyle == NebulaConfig.LyricsStyle.COLLAGE_POP) {
         addCollagePopOptions(var2, var1);
      } else if (c().lyricsStyle == NebulaConfig.LyricsStyle.STICKER_PULSE) {
         addStickerPulseOptions(var2, var1);
      } else if (c().lyricsStyle == NebulaConfig.LyricsStyle.SPARKLE_DRIFT) {
         addSparkleDriftOptions(var2, var1);
      }

      var0.add(
         var2.add(new Ui.Slider("lyricsnebula.opt.opacity", 0.2, 1.0, 0.05, () -> c().textOpacity, var0x -> c().textOpacity = (float)var0x, Pages::pct))
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.max_lines",
                  1.0,
                  3.0,
                  1.0,
                  () -> c().maxLines,
                  var0x -> c().maxLines = (int)Math.round(var0x),
                  var0x -> String.valueOf((int)Math.round(var0x))
               )
            )
      );
      var0.add(new Ui.Section("lyricsnebula.section.animation"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.enter",
                  null,
                  new String[]{"lyricsnebula.enter.word", "lyricsnebula.enter.fade", "lyricsnebula.enter.rise", "lyricsnebula.enter.neon"},
                  () -> c().enterAnim.ordinal(),
                  var0x -> c().enterAnim = NebulaConfig.EnterAnim.values()[var0x]
               )
            )
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.exit",
                  null,
                  new String[]{"lyricsnebula.exit.float_up", "lyricsnebula.exit.drift", "lyricsnebula.exit.fade"},
                  () -> c().exitAnim.ordinal(),
                  var0x -> c().exitAnim = NebulaConfig.ExitAnim.values()[var0x]
               )
            )
            .add(new Ui.Slider("lyricsnebula.opt.anim_speed", 0.5, 2.0, 0.05, () -> c().animSpeed, var0x -> c().animSpeed = (float)var0x, Pages::mult))
      );
      var0.add(new Ui.Section("Sync Offset Lirik"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Custom(
                  var0x -> 34.0F,
                  (var0x, var1x, var2x, var3, var4, var5, var7, var9) -> {
                     int var10 = c().lyricOffsetMs;
                     Gfx.text(var0x, "Geser Waktu Lirik", Ui.FB, var1x + 4.0F, var2x + 3.0F, 7.0F, Col.alpha(-856070, var9));
                     float var11 = Math.min(48.0F, (var3 - 28.0F) / 6.0F);
                     float var12 = 4.0F;
                     float var13 = var1x + 4.0F;
                     float var14 = var2x + 14.0F;
                     String[] var15 = new String[]{"-100ms", "-25ms", (var10 > 0 ? "+" : "") + var10 + "ms", "+25ms", "+100ms", "Reset"};

                     for (int var16 = 0; var16 < var15.length; var16++) {
                        float var18 = var13 + var16 * (var11 + var12);
                        boolean var17 = var16 != 2 && Ui.inside(var5, var7, var18, var14, var11, 16.0F);
                        int var20 = var16 == 2
                           ? Col.alpha(ThemeRenderer.getSurfaceAltBg(), var9)
                           : (var17 ? Col.alpha(Themes.accent(), var9) : Col.alpha(ThemeRenderer.getSurfaceBg(), var9));
                        Gfx.round(var0x, var18, var14, var11, 16.0F, ThemeRenderer.radius(5.0F, 2.0F), var20);
                        if (ThemeRenderer.isTerminal()) {
                           Gfx.roundOutline(var0x, var18, var14, var11, 16.0F, 2.0F, 0.5F, Col.alpha(var17 ? Themes.accent() : ThemeRenderer.getBorder(), var9));
                        }

                        Gfx.textCentered(
                           var0x, var15[var16], Ui.FB, var18 + var11 / 2.0F, var14 + 4.5F, 5.8F, Col.alpha(var16 == 2 ? Themes.accent() : -1, var9)
                        );
                     }
                  },
                  (var0x, var2x, var4, var5, var6, var7) -> {
                     float var8 = Math.min(48.0F, (var6 - 28.0F) / 6.0F);
                     float var9 = 4.0F;
                     float var10 = var4 + 4.0F;
                     float var11 = var5 + 14.0F;
                     int[] var12 = new int[]{-100, -25, 0, 25, 100, 999999};

                     for (int var13 = 0; var13 < var12.length; var13++) {
                        float var14;
                        if (var13 != 2 && Ui.inside(var0x, var2x, var14 = var10 + var13 * (var8 + var9), var11, var8, 16.0F)) {
                           NebulaConfig var15 = c();
                           var15.lyricOffsetMs = var12[var13] == 999999 ? 0 : Math.max(-10000, Math.min(10000, var15.lyricOffsetMs + var12[var13]));
                           ConfigManager.save();
                           UiSounds.play(UiSounds.CLICK, 1.1F);
                           return true;
                        }
                     }

                     return false;
                  }
               )
            )
      );
      var0.add(new Ui.Section("lyricsnebula.section.advanced"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Toggle("lyricsnebula.opt.underground", "lyricsnebula.opt.underground.desc", () -> c().showUnderground, var0x -> c().showUnderground = var0x)
            )
            .add(new Ui.Toggle("lyricsnebula.opt.music_notes", "lyricsnebula.opt.music_notes.desc", () -> c().musicNotes, var0x -> c().musicNotes = var0x))
      );
   }

   private static void style(List<Ui.Widget> var0, NebulaHubScreen var1) {
      var0.add(new Ui.Section("lyricsnebula.section.font"));
      List<Fonts.LyricFont> var2 = Fonts.lyricsAll();
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Chips(
                     "lyricsnebula.section.font",
                     null,
                     var2.stream().map(Fonts.LyricFont::name).toArray(String[]::new),
                     () -> Math.max(0, indexOf(var2, c().font)),
                     var1x -> {
                        c().font = ((Fonts.LyricFont)var2.get(var1x)).id();
                        clearLyricRenderers();
                     }
                  )
                  .fonts(var2.stream().map(Fonts.LyricFont::id).toArray(String[]::new))
                  .reset(() -> {
                     c().font = (new NebulaConfig()).font;
                     clearLyricRenderers();
                  })
            )
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.text_shadow",
                  null,
                  new String[]{"lyricsnebula.shadow.off", "lyricsnebula.shadow.soft", "lyricsnebula.shadow.strong"},
                  () -> c().textShadow,
                  var0x -> c().textShadow = var0x
               )
            )
            .add(new Ui.Toggle("lyricsnebula.opt.all_caps", null, () -> c().allCaps, var0x -> {
               c().allCaps = var0x;
               clearLyricRenderers();
            }))
      );
      var0.add(new Ui.Section("lyricsnebula.section.look"));
      Ui.Card var3 = new Ui.Card()
         .add(new Ui.Colors("lyricsnebula.opt.colour", "lyricsnebula.opt.colour.desc", () -> c().singleColor, var0x -> c().singleColor = var0x))
         .add(new Ui.Toggle("lyricsnebula.opt.glow", "lyricsnebula.opt.glow.desc", () -> c().glow, var1x -> {
            c().glow = var1x;
            var1.rebuildSoon();
         }));
      if (c().glow) {
         var3.add(
               new Ui.Slider("lyricsnebula.style.glowstrength", 0.1, 1.5, 0.05, () -> c().glowIntensity, var0x -> c().glowIntensity = (float)var0x, Pages::pct)
            )
            .add(new Ui.Colors("lyricsnebula.style.glowcolor", "lyricsnebula.opt.glow_color.desc", () -> c().glowColor, var0x -> c().glowColor = var0x));
      }

      var3.add(new Ui.Toggle("lyricsnebula.opt.beat_glow", "lyricsnebula.opt.beat_glow.desc", () -> c().beatGlow, var0x -> c().beatGlow = var0x));
      var0.add(var3);
      themeGrid(var0);
   }

   private static void themeGrid(List<Ui.Widget> var0) {
      var0.add(new Ui.Section("lyricsnebula.section.text_color"));
      List<Themes.Theme> var1 = Themes.ALL;
      IntSupplier var2 = () -> {
         for (int var1x = 0; var1x < var1.size(); var1x++) {
            if (((Themes.Theme)var1.get(var1x)).id().equals(c().theme)) {
               return var1x;
            }
         }

         return 0;
      };
      IntConsumer var3 = var1x -> {
         c().theme = ((Themes.Theme)var1.get(Math.floorMod(var1x, var1.size()))).id();
         c().customTheme = false;
         c().singleColor = 0;
      };
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Chips(
                     "lyricsnebula.section.text_color",
                     null,
                     var1.stream().map(Themes.Theme::key).toArray(String[]::new),
                     () -> !c().customTheme && c().singleColor == 0 ? var2.getAsInt() : -1,
                     var3
                  )
                  .dots(var1.stream().mapToInt(Themes.Theme::a).toArray())
                  .reset(() -> {
                     NebulaConfig var0x = new NebulaConfig();
                     c().theme = var0x.theme;
                     c().customTheme = false;
                     c().singleColor = 0;
                  })
            )
      );
      Ui.Card var4 = new Ui.Card();
      var4.add(new Ui.Toggle("lyricsnebula.opt.custom_theme", "lyricsnebula.opt.custom_theme.desc", () -> c().customTheme, var0x -> {
         c().customTheme = var0x;
         if (var0x) {
            Themes.Theme var1x = Themes.byId(c().theme);
            c().customMain = var1x.main();
            c().customA = var1x.a();
            c().customB = var1x.b();
         }
      }));
      var4.add(hueSlider("lyricsnebula.opt.custom_main", () -> c().customMain, var0x -> c().customMain = var0x, 0.12F, 1.0F));
      var4.add(hueSlider("lyricsnebula.opt.custom_a", () -> c().customA, var0x -> c().customA = var0x, 0.7F, 1.0F));
      var4.add(hueSlider("lyricsnebula.opt.custom_b", () -> c().customB, var0x -> c().customB = var0x, 0.6F, 1.0F));
      var0.add(var4);
   }

   private static Ui.Widget hueSlider(String var0, final IntSupplier var1, IntConsumer var2, float var3, float var4) {
      return new Ui.Slider(var0, 0.0, 358.0, 2.0, () -> Math.min(358, Math.round(Col.toHsv(var1.getAsInt())[0] * 360.0F)), var3x -> {
         var2.accept(Col.hsv((float)(var3x / 360.0), var3, var4));
         c().customTheme = true;
      }, var0x -> Math.round(var0x) + "°") {
         @Override
         public void render(class_332 var1x, float var2x, float var3x, double var4x, double var6, float var8) {
            super.render(var1x, var2x, var3x, var4x, var6, var8);
            Gfx.circle(
               var1x, var2x + this.x + Gfx.textWidth(Ui.tr(this.label), Ui.FB, 8.4F) + 10.0F, var3x + this.y + 9.5F, 3.6F, Col.alpha(var1.getAsInt(), var8)
            );
         }
      };
   }

   private static Ui.Widget fontGrid() {
      List var0 = Fonts.lyricsAll();
      float[] var1 = new float[var0.size()];
      float var2 = 34.0F;
      return new Ui.Custom(
         var2x -> (float)Math.ceil(var0.size() / 2.0) * (var2 + 6.0F) + 4.0F,
         (var3, var4, var5, var6, var7, var8, var10, var12) -> {
            float var13 = (var6 - 6.0F) / 2.0F;
            Themes.Theme var14 = Themes.current();

            for (int var15 = 0; var15 < var0.size(); var15++) {
               Fonts.LyricFont var16 = (Fonts.LyricFont)var0.get(var15);
               float var17 = var4 + var15 % 2 * (var13 + 6.0F);
               float var18 = var5 + var15 / 2 * (var2 + 6.0F);
               boolean var19 = c().font.equals(var16.id());
               boolean var20 = Ui.inside(var8, var10, var17, var18, var13, var2);
               if (var20 && var1[var15] < 0.05F) {
                  UiSounds.play(UiSounds.HOVER, 1.2F);
               }

               var1[var15] = Anim.approach(var1[var15], var20 ? 1.0F : 0.0F, 14.0F);
               float var21 = -var1[var15] * 1.2F;
               if (var19) {
                  Gfx.glow(var3, var17, var18 + var21, var13, var2, 8.0F, 4.0F, Col.alpha(Themes.accent(), var12 * 0.35F));
               }

               float var22 = ThemeRenderer.radius(8.0F, 2.5F);
               Gfx.round(
                  var3,
                  var17,
                  var18 + var21,
                  var13,
                  var2,
                  var22,
                  Col.alpha(Col.lerp(ThemeRenderer.getSurfaceBg(), ThemeRenderer.getSurfaceHoverBg(), var1[var15]), var12)
               );
               Gfx.roundOutline(
                  var3,
                  var17,
                  var18 + var21,
                  var13,
                  var2,
                  var22,
                  var19 ? 1.2F : 0.55F,
                  Col.alpha(var19 ? Themes.accent() : (ThemeRenderer.isTerminal() ? ThemeRenderer.getBorder() : 352321535), var12)
               );
               float var23 = 14.5F;
               String var24 = Gfx.ellipsize(var16.name(), var16.id(), var23, var13 - 24.0F);
               if (var19) {
                  Gfx.neon(
                     var3,
                     var24,
                     var16.id(),
                     var17 + var13 / 2.0F - 4.0F,
                     var18 + var21 + (var2 - var23) / 2.0F - 1.0F,
                     var23,
                     var14.main(),
                     var14.a(),
                     var14.b(),
                     var12,
                     true,
                     0.4F
                  );
                  Gfx.circle(var3, var17 + var13 - 10.0F, var18 + var21 + 10.0F, 5.0F, Col.alpha(Themes.accent(), var12));
                  Icons.draw(var3, "check", var17 + var13 - 10.0F, var18 + var21 + 10.0F, 6.5F, Col.alpha(-1, var12));
               } else {
                  Gfx.textCentered(
                     var3,
                     var24,
                     var16.id(),
                     var17 + var13 / 2.0F - 4.0F,
                     var18 + var21 + (var2 - var23) / 2.0F - 1.0F,
                     var23,
                     Col.alpha(Col.lerp(-6515020, -856070, var1[var15]), var12)
                  );
               }
            }
         },
         (var2x, var4, var6, var7, var8, var9) -> {
            float var10 = (var8 - 6.0F) / 2.0F;

            for (int var11 = 0; var11 < var0.size(); var11++) {
               float var12 = var6 + var11 % 2 * (var10 + 6.0F);
               float var13 = var7 + var11 / 2 * (var2 + 6.0F);
               if (Ui.inside(var2x, var4, var12, var13, var10, var2)) {
                  c().font = ((Fonts.LyricFont)var0.get(var11)).id();
                  ConfigManager.save();
                  clearLyricRenderers();
                  UiSounds.play(UiSounds.TOGGLE_ON, 0.9F + var11 * 0.02F);
                  return true;
               }
            }

            return false;
         }
      );
   }

   private static int[] argb(int[] var0) {
      int[] var1 = new int[var0.length];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2] = 0xFF000000 | var0[var2];
      }

      return var1;
   }

   private static void display(List<Ui.Widget> var0, NebulaHubScreen var1) {
      var0.add(new Ui.Section("lyricsnebula.ui.display.menu"));
      Ui.Card var3 = new Ui.Card()
         .add(new Ui.Toggle("lyricsnebula.opt.lz_corner_badge", "lyricsnebula.opt.lz_corner_badge.desc", () -> c().lzCornerBadge, var1x -> {
            c().lzCornerBadge = var1x;
            ConfigManager.save();
            var1.rebuildSoon();
         }));
      if (c().lzCornerBadge) {
         var3.add(
            new Ui.Choice(
               "lyricsnebula.opt.lz_badge_corner",
               "lyricsnebula.opt.lz_badge_corner.desc",
               new String[]{"lyricsnebula.corner.top_left", "lyricsnebula.corner.top_right", "lyricsnebula.corner.bottom_left", "lyricsnebula.corner.bottom_right"},
               () -> c().lzBadgeCorner != null ? c().lzBadgeCorner.ordinal() : 0,
               var0x -> {
                  NebulaConfig.LzBadgeCorner[] var1x = NebulaConfig.LzBadgeCorner.values();
                  c().lzBadgeCorner = var1x[Math.max(0, Math.min(var1x.length - 1, var0x))];
                  c().lzBadgeX = -1.0F;
                  c().lzBadgeY = -1.0F;
                  ConfigManager.save();
               }
            )
         );
      }

      var3.add(new Ui.Toggle("lyricsnebula.opt.nebula_morph_anim", "lyricsnebula.opt.nebula_morph_anim.desc", () -> c().nebulaHubMorphAnim, var0x -> {
            c().nebulaHubMorphAnim = var0x;
            ConfigManager.save();
         }))
         .add(
            new Ui.Toggle(
               "lyricsnebula.opt.global_vanilla_theme",
               "lyricsnebula.opt.global_vanilla_theme.desc",
               () -> c().enableGlobalVanillaTheme,
               var0x -> c().enableGlobalVanillaTheme = var0x
            )
         )
         .add(
            new Ui.Choice(
               "lyricsnebula.opt.code_lyrics_bg",
               "lyricsnebula.opt.code_lyrics_bg.desc",
               new String[]{"lyricsnebula.code_lyrics.auto", "lyricsnebula.code_lyrics.always", "lyricsnebula.code_lyrics.off", "lyricsnebula.code_lyrics.ambient"},
               () -> c().codeLyricsBg != null ? c().codeLyricsBg.ordinal() : 0,
               var0x -> {
                  NebulaConfig.CodeLyricsBgMode var1x = NebulaConfig.CodeLyricsBgMode.values()[var0x];
                  c().codeLyricsBg = var1x;
                  if (var1x != NebulaConfig.CodeLyricsBgMode.OFF) {
                     NebulaTitleScreenRenderer.setUseNebulaBackground(true);
                  }

                  ConfigManager.save();
               }
            )
         )
         .add(new Ui.Toggle("lyricsnebula.opt.fox_tail_visualizer", "lyricsnebula.opt.fox_tail_visualizer.desc", () -> c().foxTailVisualizer, var0x -> {
            c().foxTailVisualizer = var0x;
            ConfigManager.save();
         }))
         .add(
            new Ui.Button(
               "lyricsnebula.opt.hud_move_2d",
               "lyricsnebula.opt.hud_move_2d.desc",
               () -> Ui.tr("lyricsnebula.button.open"),
               "move",
               true,
               () -> class_310.method_1551().method_1507(new HudEditorScreen(var1))
            )
         );
      var0.add(var3);
      var0.add(new Ui.Section("lyricsnebula.section.top_bar"));
      String[] var4 = Fonts.UI.stream().map(var0x -> "lyricsnebula.uifont." + var0x.id()).toArray(String[]::new);
      var0.add(
         new Ui.Card()
            .add(new Ui.Toggle("lyricsnebula.opt.top_bar", "lyricsnebula.opt.top_bar.desc", () -> c().showTopBar || c().showTopbarIsland, var0x -> {
               c().showTopBar = var0x;
               c().showTopbarIsland = var0x;
            }))
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.top_bar_shape",
                  "lyricsnebula.opt.top_bar_shape.desc",
                  new String[]{"lyricsnebula.topbar.shape.island", "lyricsnebula.topbar.shape.notch"},
                  () -> c().topBarShape.ordinal(),
                  var0x -> c().topBarShape = NebulaConfig.TopBarShape.values()[var0x]
               )
            )
            .add(new Ui.Toggle("lyricsnebula.opt.custom_hotbar", "lyricsnebula.opt.custom_hotbar.desc", () -> c().customHotbar, var0x -> c().customHotbar = var0x))
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.top_bar_style",
                  "lyricsnebula.opt.top_bar_style.desc",
                  new String[]{"lyricsnebula.topbar.karaoke", "lyricsnebula.topbar.simple"},
                  () -> c().topBarStyle.ordinal(),
                  var0x -> c().topBarStyle = NebulaConfig.TopBarStyle.values()[var0x]
               )
            )
            .add(new Ui.Slider("lyricsnebula.opt.top_bar_scale", 0.6, 1.8, 0.05, () -> c().topBarScale, var0x -> c().topBarScale = (float)var0x, Pages::mult))
            .add(new Ui.Toggle("lyricsnebula.opt.clock", null, () -> c().clock, var0x -> c().clock = var0x))
            .add(new Ui.Toggle("lyricsnebula.opt.ping", null, () -> c().ping, var0x -> c().ping = var0x))
            .add(new Ui.Toggle("lyricsnebula.opt.fps", null, () -> c().fps, var0x -> c().fps = var0x))
      );
      var0.add(new Ui.Section("lyricsnebula.section.behaviour"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Toggle(
                  "lyricsnebula.opt.only_playing", "lyricsnebula.opt.only_playing.desc", () -> c().showOnlyWhenPlaying, var0x -> c().showOnlyWhenPlaying = var0x
               )
            )
            .add(
               new Ui.Toggle("lyricsnebula.opt.hide_paused", "lyricsnebula.opt.hide_paused.desc", () -> c().hideWhenStopped, var0x -> c().hideWhenStopped = var0x)
            )
            .add(new Ui.Toggle("lyricsnebula.opt.dim_idle", "lyricsnebula.opt.dim_idle.desc", () -> c().dimWhenIdle, var0x -> c().dimWhenIdle = var0x))
            .add(new Ui.Toggle("lyricsnebula.opt.song_chime", "lyricsnebula.opt.song_chime.desc", () -> c().songChime, var0x -> c().songChime = var0x))
      );
   }

   private static int indexOf(List<Fonts.LyricFont> var0, String var1) {
      for (int var2 = 0; var2 < var0.size(); var2++) {
         if (((Fonts.LyricFont)var0.get(var2)).id().equals(var1)) {
            return var2;
         }
      }

      return -1;
   }

   private static void source(List<Ui.Widget> var0, NebulaHubScreen var1) {
      MediaManager var2 = MediaManager.get();
      var0.add(new Ui.Section("lyricsnebula.section.status"));
      var0.add(new Ui.Card().add(new Ui.Status(() -> Ui.tr(var2.statusKey()), () -> {
         Track var1x = var2.track();
         return var1x == null ? Ui.tr("lyricsnebula.status.hint") : var1x.title + "  ·  " + var1x.artist;
      }, () -> {
         Track var1x = var2.track();
         return var1x == null ? -9541498 : (var1x.playing ? -11870592 : -11414);
      })));
      var0.add(new Ui.Section("lyricsnebula.section.connection"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.source",
                  "lyricsnebula.opt.source.desc",
                  new String[]{"lyricsnebula.source.spotify", "lyricsnebula.source.youtube", "lyricsnebula.source.ytmusic"},
                  () -> {
                     return switch (c().source) {
                        case YOUTUBE -> 1;
                        case YTMUSIC -> 2;
                        default -> 0;
                     };
                  },
                  var1x -> {
                     c().source = new NebulaConfig.Source[]{NebulaConfig.Source.SPOTIFY, NebulaConfig.Source.YOUTUBE, NebulaConfig.Source.YTMUSIC}[var1x];
                     var2.reconnect();
                  }
               )
            )
            .add(new Ui.Button("lyricsnebula.opt.reconnect", null, () -> Ui.tr("lyricsnebula.button.reconnect"), "refresh", false, var2::reconnect))
      );
      var0.add(new Ui.Info(() -> Ui.tr("lyricsnebula.info.automatic")));
      SpotifyUi.addDirectSpotifySection(var0, var1, var1::rebuildSoon);
      var0.add(new Ui.Section("lyricsnebula.section.spotify_exact"));
      Ui.Card var3 = new Ui.Card()
         .add(
            new Ui.Status(
               () -> Ui.tr("lyricsnebula.spotify.state." + SpotifyWeb.state()),
               () -> {
                  String var0x = SpotifyWeb.error();
                  return "error".equals(SpotifyWeb.state()) && !var0x.isEmpty()
                     ? Ui.tr("lyricsnebula.spotify.err." + var0x)
                     : Ui.tr("lyricsnebula.spotify.redirect", "http://127.0.0.1:8789/callback");
               },
               () -> {
                  return switch (SpotifyWeb.state()) {
                     case "on" -> -11870592;
                     case "waiting" -> -11414;
                     case "error" -> -495247;
                     default -> -9541498;
                  };
               }
            )
         )
         .add(
            new Ui.Button(
               "lyricsnebula.opt.spotify_dashboard",
               "lyricsnebula.opt.spotify_dashboard.desc",
               () -> Ui.tr("lyricsnebula.button.open"),
               "music",
               false,
               () -> class_156.method_668().method_670("https://developer.spotify.com/dashboard")
            )
         )
         .add(
            new Ui.Button(
               "lyricsnebula.opt.spotify_copy_redirect",
               "lyricsnebula.opt.spotify_copy_redirect.desc",
               () -> Ui.tr("lyricsnebula.button.copy"),
               "copy",
               false,
               () -> {
                  class_310.method_1551().field_1774.method_1455("http://127.0.0.1:8789/callback");
                  note("lyricsnebula.opt.spotify_copied");
               }
            )
         )
         .add(
            new Ui.TextField(
               "lyricsnebula.opt.spotify_client",
               "lyricsnebula.opt.spotify_client.desc",
               "lyricsnebula.opt.spotify_client.hint",
               SpotifyWeb::clientId,
               SpotifyWeb::setClientId
            )
         )
         .add(
            new Ui.Button(
               "lyricsnebula.opt.spotify_login",
               null,
               () -> Ui.tr(SpotifyWeb.connected() ? "lyricsnebula.button.disconnect" : "lyricsnebula.button.connect"),
               "refresh",
               !SpotifyWeb.connected(),
               () -> {
                  if (SpotifyWeb.connected()) {
                     SpotifyWeb.disconnect();
                  } else {
                     SpotifyWeb.login();
                  }

                  var1.rebuildSoon();
               }
            )
         );
      SpotifyUi.addLoginHelpers(var3, var1::rebuildSoon);
      var0.add(var3);
      var0.add(new Ui.Info(() -> Ui.tr("lyricsnebula.info.spotify_exact")));
      var0.add(new Ui.Section("lyricsnebula.section.playback"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.sync_offset", -2000.0, 2000.0, 50.0, () -> c().syncOffsetMs, var0x -> c().syncOffsetMs = (int)Math.round(var0x), Pages::ms
               )
            )
            .add(
               new Ui.Button("lyricsnebula.opt.refetch", "lyricsnebula.opt.refetch.desc", () -> Ui.tr("lyricsnebula.button.retry"), "refresh", false, var2::refetch)
            )
      );
      var0.add(new Ui.Info(() -> Ui.tr("lyricsnebula.info.sync_offset")));
   }

   private static void extra(List<Ui.Widget> var0, NebulaHubScreen var1) {
      var0.add(new Ui.Section("lyricsnebula.section.extra_hud"));
      var0.add(
         new Ui.Card()
            .add(new Ui.Toggle("lyricsnebula.opt.hud_player", "lyricsnebula.opt.hud_player.desc", () -> c().hudPlayer, var1x -> {
               c().hudPlayer = var1x;
               var1.rebuildSoon();
            }))
      );
      if (c().hudPlayer) {
         var0.add(
            new Ui.Card()
               .add(
                  new Ui.Toggle(
                     "lyricsnebula.opt.hud_player_lyrics",
                     "lyricsnebula.opt.hud_player_lyrics.desc",
                     () -> c().hudPlayerLyrics,
                     var0x -> c().hudPlayerLyrics = var0x
                  )
               )
         );
      }

      var0.add(new Ui.Section("lyricsnebula.section.extra_look"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.hud_color",
                  "lyricsnebula.opt.hud_color.desc",
                  new String[]{"lyricsnebula.hud_color.font", "lyricsnebula.hud_color.cover"},
                  () -> c().hudColorMode,
                  var0x -> c().hudColorMode = var0x
               )
            )
            .add(
               new Ui.Choice(
                  "lyricsnebula.opt.hud_style",
                  "lyricsnebula.opt.hud_style.desc",
                  new String[]{"lyricsnebula.hud_style.round", "lyricsnebula.hud_style.minecraft"},
                  () -> c().hudRound ? 0 : 1,
                  var0x -> c().hudRound = var0x == 0
               )
            )
            .add(
               new Ui.Picker(
                     "lyricsnebula.opt.extra_hud_frame",
                     "lyricsnebula.opt.extra_hud_frame.desc",
                     () -> DimensionUiFrames.shortLabel(c().extraHubFrame()),
                     () -> Ui.FB,
                     () -> DimensionUiFrames.accentColor(c().extraHubFrame()),
                     () -> {
                        c().extraHubUiFrame = c().extraHubFrame().prev();
                        ConfigManager.save();
                     },
                     () -> {
                        c().extraHubUiFrame = c().extraHubFrame().next();
                        ConfigManager.save();
                     }
                  )
                  .reset(() -> {
                     c().extraHubUiFrame = NebulaConfig.UiFrameTheme.DEFAULT;
                     ConfigManager.save();
                  })
            )
            .add(
               new Ui.Button(
                  "lyricsnebula.opt.hud_move",
                  "lyricsnebula.opt.hud_move.desc",
                  () -> Ui.tr("lyricsnebula.button.open"),
                  "move",
                  true,
                  () -> class_310.method_1551().method_1507(new HudEditorScreen(var1))
               )
            )
            .add(new Ui.Button("lyricsnebula.opt.hud_reset", null, () -> Ui.tr("lyricsnebula.button.reset"), "refresh", false, () -> {
               ExtraHud.resetPositions();
               ConfigManager.save();
            }))
      );
      var0.add(new Ui.Info(() -> Ui.tr("lyricsnebula.info.hud_chat")));
      var0.add(new Ui.Section("lyricsnebula.section.hotbar"));
      Ui.Card var2 = new Ui.Card().add(new Ui.Toggle("lyricsnebula.opt.custom_hotbar", "lyricsnebula.opt.custom_hotbar.desc", () -> c().customHotbar, var1x -> {
         c().customHotbar = var1x;
         var1.rebuildSoon();
      }));
      if (c().customHotbar) {
         var2.add(new Ui.Colors("lyricsnebula.opt.hotbar_color", "lyricsnebula.opt.hotbar_color.desc", () -> c().hotbarColor, var0x -> c().hotbarColor = var0x))
            .add(
               new Ui.Colors(
                  "lyricsnebula.opt.hotbar_bar_color", "lyricsnebula.opt.hotbar_bar_color.desc", () -> c().hotbarBarColor, var0x -> c().hotbarBarColor = var0x
               )
            );
      }

      var0.add(var2);
   }

   private static void saved(List<Ui.Widget> var0, NebulaHubScreen var1) {
      MediaManager var2 = MediaManager.get();
      var0.add(new Ui.Section("lyricsnebula.section.timing"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.sync_offset", -2000.0, 2000.0, 50.0, () -> c().syncOffsetMs, var0x -> c().syncOffsetMs = (int)Math.round(var0x), Pages::ms
               )
            )
            .add(
               new Ui.Button(
                  "lyricsnebula.opt.clear_song_offsets",
                  "lyricsnebula.opt.clear_song_offsets.desc",
                  () -> Ui.tr("lyricsnebula.button.clear_n", c().songOffsets.size()),
                  "trash",
                  false,
                  () -> {
                     c().songOffsets.clear();
                     ConfigManager.save();
                     var1.rebuildSoon();
                  }
               )
            )
            .add(
               new Ui.Button("lyricsnebula.opt.refetch", "lyricsnebula.opt.refetch.desc", () -> Ui.tr("lyricsnebula.button.retry"), "refresh", false, var2::refetch)
            )
            .add(new Ui.Button("lyricsnebula.opt.reconnect", null, () -> Ui.tr("lyricsnebula.button.reconnect"), "refresh", false, var2::reconnect))
      );
      var0.add(new Ui.Section("lyricsnebula.section.profiles"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Button(
                  "lyricsnebula.opt.save_profile", "lyricsnebula.opt.save_profile.desc", () -> Ui.tr("lyricsnebula.button.save"), "download", true, () -> {
                     c().profiles.put(freeName("lyricsnebula.profile.name"), ConfigManager.snapshot());
                     ConfigManager.save();
                     var1.rebuildSoon();
                  }
               )
            )
            .add(
               new Ui.Button(
                  "lyricsnebula.opt.paste_profile", "lyricsnebula.opt.paste_profile.desc", () -> Ui.tr("lyricsnebula.button.paste"), "paste", false, () -> {
                     String var1x = ConfigManager.importCode(class_310.method_1551().field_1774.method_1460());
                     if (var1x == null) {
                        pasteStatus = Ui.tr("lyricsnebula.profile.paste_bad");
                        UiSounds.play(UiSounds.TOGGLE_OFF, 0.8F);
                     } else {
                        String var2x = freeName("lyricsnebula.profile.pasted");
                        c().profiles.put(var2x, var1x);
                        ConfigManager.save();
                        pasteStatus = Ui.tr("lyricsnebula.profile.paste_ok", var2x);
                        UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                     }

                     var1.rebuildSoon();
                  }
               )
            )
      );
      if (pasteStatus != null) {
         String var3 = pasteStatus;
         var0.add(new Ui.Info(() -> var3));
      }

      if (c().profiles.isEmpty()) {
         var0.add(new Ui.Info(() -> Ui.tr("lyricsnebula.info.no_profiles")));
      } else {
         for (Entry var4 : new ArrayList<>(c().profiles.entrySet())) {
            String[] var5 = new String[]{(String)var4.getKey()};
            String[] var6 = new String[]{(String)var4.getKey()};
            Ui.Card var7 = new Ui.Card();
            var7.add(new Ui.TextField("lyricsnebula.opt.profile_name", null, "lyricsnebula.profile.name_hint", () -> var6[0], var2x -> {
               var5[0] = var2x;
               String var3x = var2x.trim();
               if (!var3x.isEmpty() && !var3x.equals(var5[0]) && !c().profiles.containsKey(var3x)) {
                  renameProfile(var5[0], var3x);
                  var6[0] = var3x;
               }
            }));
            var7.add(new Ui.Button("lyricsnebula.opt.load_profile", null, () -> Ui.tr("lyricsnebula.button.load"), "check", true, () -> {
               ConfigManager.applySnapshot(c().profiles.get(var5[0]));
               clearLyricRenderers();
               var1.rebuildSoon();
            }));
            var7.add(
               new Ui.Button("lyricsnebula.opt.copy_profile", "lyricsnebula.opt.copy_profile.desc", () -> Ui.tr("lyricsnebula.button.copy"), "copy", false, () -> {
                  String var2x = c().profiles.get(var5[0]);
                  if (var2x != null) {
                     class_310.method_1551().field_1774.method_1455(ConfigManager.exportCode(var2x));
                     pasteStatus = Ui.tr("lyricsnebula.profile.copied", var5[0]);
                     var1.rebuildSoon();
                  }
               })
            );
            var7.add(new Ui.Button("lyricsnebula.opt.delete_profile", null, () -> Ui.tr("lyricsnebula.button.delete"), "trash", false, () -> {
               c().profiles.remove(var5[0]);
               ConfigManager.save();
               var1.rebuildSoon();
            }));
            var0.add(var7);
            var0.add(new Ui.Spacer(4.0F));
         }
      }

      var0.add(new Ui.Section("lyricsnebula.section.reset"));
      var0.add(
         new Ui.Card()
            .add(new Ui.Button("lyricsnebula.opt.reset_all", "lyricsnebula.opt.reset_all.desc", () -> Ui.tr("lyricsnebula.button.reset"), "refresh", false, () -> {
               ConfigManager.reset();
               WorldLyrics.clear();
               KineticLyrics.clear();
               CollagePopLyrics.clear();
               StickerPulseLyrics.clear();
               Fonts.clearCaches();
               Ui.syncFont();
               note("lyricsnebula.opt.reset_all.done");
               var1.rebuildSoon();
            }))
      );
   }

   private static String freeName(String var0) {
      int var1 = c().profiles.size() + 1;
      String var2 = Ui.tr(var0, var1);

      while (c().profiles.containsKey(var2)) {
         var2 = Ui.tr(var0, ++var1);
      }

      return var2;
   }

   private static void renameProfile(String var0, String var1) {
      LinkedHashMap var2 = new LinkedHashMap();

      for (Entry var4 : c().profiles.entrySet()) {
         var2.put(((String)var4.getKey()).equals(var0) ? var1 : (String)var4.getKey(), (String)var4.getValue());
      }

      c().profiles.clear();
      c().profiles.putAll(var2);
      ConfigManager.save();
   }

   private static void note(String var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1705 != null) {
         var1.field_1705.method_1758(class_2561.method_43470(Ui.tr(var0)), false);
      }
   }

   private static void presets(List<Ui.Widget> var0, NebulaHubScreen var1) {
      var0.add(new Ui.Section("lyricsnebula.section.ui_theme"));
      Ui.Card var2 = new Ui.Card();

      class PresetItem {
         final String id;
         final String name;
         final String desc;
         final NebulaConfig.TextStyle style;
         final NebulaConfig.EnterAnim anim;
         final boolean glow;
         final boolean twoColor;
         final String theme;

         PresetItem(String var1, String var2, String var3, NebulaConfig.TextStyle var4, NebulaConfig.EnterAnim var5, boolean var6, boolean var7, String var8) {
            this.id = var1;
            this.name = var2;
            this.desc = var3;
            this.style = var4;
            this.anim = var5;
            this.glow = var6;
            this.twoColor = var7;
            this.theme = var8;
         }
      }

      for (UiTheme var6 : UiTheme.values()) {
         boolean var7 = ThemeRenderer.getTheme() == var6;
         var2.add(new Ui.Button(var6.displayName, var6.description, () -> var7 ? "ACTIVE" : "PILIH", "themes", var7, () -> applyUiTheme(var6, var1)));
      }

      var2.add(
            new Ui.Toggle(
               "lyricsnebula.opt.global_vanilla_theme",
               "lyricsnebula.opt.global_vanilla_theme.desc",
               () -> c().enableGlobalVanillaTheme,
               var0x -> c().enableGlobalVanillaTheme = var0x
            )
         )
         .add(
            new Ui.Choice(
               "lyricsnebula.opt.code_lyrics_bg",
               "lyricsnebula.opt.code_lyrics_bg.desc",
               new String[]{"lyricsnebula.code_lyrics.auto", "lyricsnebula.code_lyrics.always", "lyricsnebula.code_lyrics.off", "lyricsnebula.code_lyrics.ambient"},
               () -> c().codeLyricsBg != null ? c().codeLyricsBg.ordinal() : 0,
               var0x -> {
                  NebulaConfig.CodeLyricsBgMode var1x = NebulaConfig.CodeLyricsBgMode.values()[var0x];
                  c().codeLyricsBg = var1x;
                  if (var1x != NebulaConfig.CodeLyricsBgMode.OFF) {
                     NebulaTitleScreenRenderer.setUseNebulaBackground(true);
                  }

                  ConfigManager.save();
               }
            )
         );
      var0.add(var2);
      var0.add(new Ui.Custom(var0x -> 48.0F, (var0x, var1x, var2x, var3, var4, var5, var7x, var9x) -> {
         UiTheme var10x = ThemeRenderer.getTheme();
         ThemeRenderer.drawCard(var0x, var1x, var2x, var3, var4, 12.0F, false, var9x);
         Gfx.circle(var0x, var1x + 18.0F, var2x + var4 / 2.0F, 6.0F, Col.alpha(ThemeRenderer.getAccent(), var9x));
         Gfx.circle(var0x, var1x + 28.0F, var2x + var4 / 2.0F, 4.5F, Col.alpha(ThemeRenderer.getAccentSecondary(), var9x));
         Gfx.text(var0x, "Active UI Theme: " + var10x.displayName, Ui.FB, var1x + 42.0F, var2x + 12.0F, 8.5F, Col.alpha(ThemeRenderer.getTextPrimary(), var9x));
         Gfx.text(var0x, var10x.description, Ui.F, var1x + 42.0F, var2x + 25.0F, 6.2F, Col.alpha(ThemeRenderer.getTextMuted(), var9x));
      }, null));
      var0.add(new Ui.Section("lyricsnebula.section.re_glass_custom"));
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Custom(
                  var0x -> 96.0F,
                  (var0x, var1x, var2x, var3, var4, var5, var7x, var9x) -> {
                     float var10x = ThemeRenderer.radius(10.0F, 3.0F);
                     float var11 = var3 * 0.5F;
                     Gfx.roundGradient(var0x, var1x, var2x, var11 + 4.0F, var4, var10x, Col.alpha(-16051936, var9x), Col.alpha(-15326664, var9x));
                     Gfx.roundGradient(
                        var0x, var1x + var11 - 4.0F, var2x, var3 - var11 + 4.0F, var4, var10x, Col.alpha(-1906448, var9x), Col.alpha(-3418655, var9x)
                     );
                     Gfx.rect(var0x, var1x + var11 - 1.0F, var2x, 2.0F, var4, Col.alpha(1150591928, var9x));
                     int var12x = ThemeRenderer.getReGlassEffectiveAccentRgb();
                     int var13x = ThemeRenderer.getReGlassTintRgb();
                     Gfx.circle(var0x, var1x + 28.0F, var2x + 26.0F, 18.0F, Col.alpha(1207959552 | var12x, var9x));
                     Gfx.circle(var0x, var1x + var3 - 28.0F, var2x + var4 - 24.0F, 20.0F, Col.alpha(1375731712 | var13x, var9x));
                     Gfx.roundOutline(var0x, var1x, var2x, var3, var4, var10x, 0.7F, Col.alpha(ThemeRenderer.getBorder(), var9x));
                     float var14 = Math.min(18.0F, Math.max(8.0F, var3 * 0.045F));
                     float var15 = 10.0F;
                     float var16 = var1x + var14;
                     float var17 = var2x + var15;
                     float var18 = var3 - var14 * 2.0F;
                     float var19 = var4 - var15 * 2.0F;
                     ThemeRenderer.drawReGlassPanel(var0x, var16, var17, var18, var19, 13.0F, var9x);
                     int var20 = ThemeRenderer.getReGlassTextPrimary();
                     int var21 = ThemeRenderer.getReGlassTextMuted();
                     int var22 = ThemeRenderer.getReGlassAccentPrimary();
                     Gfx.circle(var0x, var16 + 15.0F, var17 + 15.5F, 5.2F, Col.alpha(0xFF000000 | var13x, var9x));
                     Gfx.circle(var0x, var16 + 22.0F, var17 + 15.5F, 4.2F, Col.alpha(var22, var9x));
                     Gfx.text(var0x, Ui.tr("lyricsnebula.re_glass.preview_title"), Ui.FB, var16 + 32.0F, var17 + 10.5F, 8.2F, Col.alpha(var20, var9x));
                     String var23 = getReGlassPreviewMeta();
                     Gfx.text(
                        var0x,
                        Gfx.ellipsize(var23, Ui.F, 6.2F, Math.max(40.0F, var18 - 42.0F)),
                        Ui.F,
                        var16 + 32.0F,
                        var17 + 22.0F,
                        6.2F,
                        Col.alpha(var21, var9x)
                     );
                     float var24 = var17 + var19 - 25.0F;
                     float var25 = 16.5F;
                     float var26 = Math.min(82.0F, (var18 - 28.0F) * 0.45F);
                     float var27 = Math.min(72.0F, (var18 - 28.0F) * 0.4F);
                     ThemeRenderer.drawReGlassPill(var0x, var16 + 12.0F, var24, var26, var25, 8.0F, true, false, var9x);
                     Gfx.textCentered(
                        var0x,
                        Ui.tr("lyricsnebula.re_glass.preview_active"),
                        Ui.FB,
                        var16 + 12.0F + var26 * 0.5F,
                        var24 + 4.4F,
                        6.5F,
                        Col.alpha(ThemeRenderer.getReGlassPillText(true), var9x)
                     );
                     ThemeRenderer.drawReGlassPill(var0x, var16 + 18.0F + var26, var24, var27, var25, 8.0F, false, false, var9x);
                     Gfx.textCentered(
                        var0x,
                        Ui.tr("lyricsnebula.re_glass.preview_idle"),
                        Ui.FB,
                        var16 + 18.0F + var26 + var27 * 0.5F,
                        var24 + 4.4F,
                        6.5F,
                        Col.alpha(ThemeRenderer.getReGlassPillText(false), var9x)
                     );
                  },
                  null
               )
            )
            .add(
               new Ui.Custom(
                  var0x -> 72.0F,
                  (var0x, var1x, var2x, var3, var4, var5, var7x, var9x) -> {
                     NebulaConfig var10x = c();
                     byte var11 = 4;
                     float var12x = 5.0F;
                     float var13x = (var3 - var12x * (var11 - 1)) / var11;
                     float var14 = 28.0F;
                     float var15 = var2x + 5.0F;
                     int var16 = findMatchingReGlassPreset(var10x);

                     for (int var17 = 0; var17 < 8; var17++) {
                        int var18 = var17 % var11;
                        int var19 = var17 / var11;
                        float var20 = var1x + var18 * (var13x + var12x);
                        float var21 = var15 + var19 * (var14 + var12x);
                        boolean var22 = Ui.inside(var5, var7x, var20, var21, var13x, var14);
                        if (var17 < ThemeRenderer.RE_GLASS_PRESETS.length) {
                           ThemeRenderer.ReGlassPreset var23 = ThemeRenderer.RE_GLASS_PRESETS[var17];
                           boolean var24 = var17 == var16;
                           int var25 = var24
                              ? Col.alpha(0xFF000000 | var23.accentRgb, 0.24F)
                              : (var22 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg());
                           int var26 = var24 ? 0xFF000000 | var23.accentRgb : (var22 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getBorder());
                           Gfx.round(var0x, var20, var21, var13x, var14, ThemeRenderer.radius(7.0F, 2.5F), Col.alpha(var25, var9x));
                           Gfx.roundOutline(var0x, var20, var21, var13x, var14, ThemeRenderer.radius(7.0F, 2.5F), var24 ? 1.05F : 0.6F, Col.alpha(var26, var9x));
                           Gfx.circle(var0x, var20 + 11.0F, var21 + var14 * 0.5F, 5.2F, Col.alpha(0xFF000000 | var23.tintRgb, var9x));
                           Gfx.circle(var0x, var20 + 16.0F, var21 + var14 * 0.5F, 3.8F, Col.alpha(0xFF000000 | var23.accentRgb, var9x));
                           Gfx.text(
                              var0x,
                              Gfx.ellipsize(var23.name, Ui.FB, 6.4F, Math.max(18.0F, var13x - 25.0F)),
                              Ui.FB,
                              var20 + 22.5F,
                              var21 + 10.2F,
                              6.4F,
                              Col.alpha(ThemeRenderer.getTextPrimary(), var9x)
                           );
                        } else {
                           int var27 = var22 ? ThemeRenderer.getDangerBg(true) : ThemeRenderer.getSurfaceAltBg();
                           int var28 = var22 ? ThemeRenderer.getDangerBorder() : ThemeRenderer.getBorder();
                           Gfx.round(var0x, var20, var21, var13x, var14, ThemeRenderer.radius(7.0F, 2.5F), Col.alpha(var27, var9x));
                           Gfx.roundOutline(var0x, var20, var21, var13x, var14, ThemeRenderer.radius(7.0F, 2.5F), var22 ? 0.95F : 0.6F, Col.alpha(var28, var9x));
                           Gfx.textCentered(
                              var0x,
                              Gfx.ellipsize(Ui.tr("lyricsnebula.re_glass.reset"), Ui.FB, 6.6F, Math.max(20.0F, var13x - 8.0F)),
                              Ui.FB,
                              var20 + var13x * 0.5F,
                              var21 + 10.2F,
                              6.6F,
                              Col.alpha(ThemeRenderer.getTextPrimary(), var9x)
                           );
                        }
                     }
                  },
                  (var1x, var3, var5, var6x, var7x, var8x) -> {
                     byte var9x = 4;
                     float var10x = 5.0F;
                     float var11 = (var7x - var10x * (var9x - 1)) / var9x;
                     float var12x = 28.0F;
                     float var13x = var6x + 5.0F;

                     for (int var14 = 0; var14 < 8; var14++) {
                        int var15 = var14 % var9x;
                        int var16 = var14 / var9x;
                        float var17 = var5 + var15 * (var11 + var10x);
                        float var18 = var13x + var16 * (var12x + var10x);
                        if (Ui.inside(var1x, var3, var17, var18, var11, var12x)) {
                           boolean var19 = ThemeRenderer.isReGlass();
                           if (var14 < ThemeRenderer.RE_GLASS_PRESETS.length) {
                              ThemeRenderer.applyReGlassPreset(ThemeRenderer.RE_GLASS_PRESETS[var14]);
                              syncReGlassDrafts();
                              Ui.save();
                              UiSounds.play(UiSounds.TOGGLE_ON, 1.12F);
                           } else {
                              ThemeRenderer.resetReGlassDefaults();
                              syncReGlassDrafts();
                              Ui.save();
                              UiSounds.play(UiSounds.CLICK, 1.0F);
                           }

                           if (!var19) {
                              var1.rebuildSoon();
                           }

                           return true;
                        }
                     }

                     return false;
                  }
               )
            )
      );
      var0.add(
         new Ui.Card()
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.re_glass_tint_r",
                  0.0,
                  255.0,
                  1.0,
                  () -> getReGlassTintChannel(16),
                  var0x -> setReGlassTintChannel(16, (int)Math.round(var0x)),
                  Pages::formatInt255
               )
            )
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.re_glass_tint_g",
                  0.0,
                  255.0,
                  1.0,
                  () -> getReGlassTintChannel(8),
                  var0x -> setReGlassTintChannel(8, (int)Math.round(var0x)),
                  Pages::formatInt255
               )
            )
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.re_glass_tint_b",
                  0.0,
                  255.0,
                  1.0,
                  () -> getReGlassTintChannel(0),
                  var0x -> setReGlassTintChannel(0, (int)Math.round(var0x)),
                  Pages::formatInt255
               )
            )
            .add(
               new Ui.TextField(
                  "lyricsnebula.opt.re_glass_tint_hex",
                  "lyricsnebula.opt.re_glass_tint_hex.desc",
                  "lyricsnebula.opt.re_glass_hex.placeholder",
                  Pages::getReGlassTintDraft,
                  Pages::setReGlassTintDraft
               )
            )
            .add(new Ui.Slider("lyricsnebula.opt.re_glass_opacity", 0.1, 0.9, 0.01, () -> c().reGlassAlpha, var0x -> {
               c().uiTheme = UiTheme.RE_GLASS;
               c().reGlassAlpha = Math.max(0.1F, Math.min(0.9F, (float)var0x));
               ThemeRenderer.syncReGlassCache();
            }, Pages::formatPct100))
      );
      var0.add(
         new Ui.Card()
            .add(new Ui.Toggle("lyricsnebula.opt.re_glass_sync_accent", "lyricsnebula.opt.re_glass_sync_accent.desc", () -> c().reGlassSyncAccent, var0x -> {
               c().uiTheme = UiTheme.RE_GLASS;
               c().reGlassSyncAccent = var0x;
               ThemeRenderer.syncReGlassCache();
               syncReGlassDrafts();
            }))
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.re_glass_accent_r",
                  0.0,
                  255.0,
                  1.0,
                  () -> getReGlassAccentChannel(16),
                  var0x -> setReGlassAccentChannel(16, (int)Math.round(var0x)),
                  Pages::formatInt255
               )
            )
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.re_glass_accent_g",
                  0.0,
                  255.0,
                  1.0,
                  () -> getReGlassAccentChannel(8),
                  var0x -> setReGlassAccentChannel(8, (int)Math.round(var0x)),
                  Pages::formatInt255
               )
            )
            .add(
               new Ui.Slider(
                  "lyricsnebula.opt.re_glass_accent_b",
                  0.0,
                  255.0,
                  1.0,
                  () -> getReGlassAccentChannel(0),
                  var0x -> setReGlassAccentChannel(0, (int)Math.round(var0x)),
                  Pages::formatInt255
               )
            )
            .add(
               new Ui.TextField(
                  "lyricsnebula.opt.re_glass_accent_hex",
                  "lyricsnebula.opt.re_glass_accent_hex.desc",
                  "lyricsnebula.opt.re_glass_hex.placeholder",
                  Pages::getReGlassAccentDraft,
                  Pages::setReGlassAccentDraft
               )
            )
            .add(new Ui.Slider("lyricsnebula.opt.re_glass_border_opacity", 0.1, 1.0, 0.01, () -> c().reGlassAccentAlpha, var0x -> {
               c().uiTheme = UiTheme.RE_GLASS;
               c().reGlassAccentAlpha = Math.max(0.1F, Math.min(1.0F, (float)var0x));
               ThemeRenderer.syncReGlassCache();
            }, Pages::formatPct100))
      );
      var0.add(new Ui.Section("lyricsnebula.section.presets"));
      List<PresetItem> var9 = List.of(
         new PresetItem(
            "slate_gold",
            "Slate & Gold (Nebula)",
            "Signature futuristic slate & luxurious gold aesthetic",
            NebulaConfig.TextStyle.NEON,
            NebulaConfig.EnterAnim.WORD,
            true,
            true,
            "slate_gold"
         ),
         new PresetItem(
            "clean", "Clean", "Minimalist crisp text with subtle slate shadow", NebulaConfig.TextStyle.CLEAN, NebulaConfig.EnterAnim.FADE, false, false, "minecraft"
         ),
         new PresetItem(
            "neon", "Neon", "Vibrant glowing neon aesthetic with crisp highlights", NebulaConfig.TextStyle.NEON, NebulaConfig.EnterAnim.NEON, true, true, "neon_pink"
         ),
         new PresetItem(
            "music_video",
            "Music Video",
            "Cinematic typewriter entry & ambient beat glow",
            NebulaConfig.TextStyle.NEON,
            NebulaConfig.EnterAnim.WORD,
            true,
            true,
            "ice_blue"
         ),
         new PresetItem(
            "rainbow",
            "Rainbow Wave",
            "Dynamic multi-color aura with smooth floating rise",
            NebulaConfig.TextStyle.NEON,
            NebulaConfig.EnterAnim.RISE,
            true,
            true,
            "vaporwave"
         ),
         new PresetItem(
            "karaoke", "Karaoke", "Classic sync mode with active word progression", NebulaConfig.TextStyle.NEON, NebulaConfig.EnterAnim.WORD, true, false, "lavender"
         ),
         new PresetItem(
            "sunset", "Sunset", "Warm amber-rose tones with soft twilight glow", NebulaConfig.TextStyle.NEON, NebulaConfig.EnterAnim.FADE, true, true, "sunset"
         ),
         new PresetItem(
            "retro", "RETRO", "80s cyberpunk synth grid & glowing cyan-emerald text", NebulaConfig.TextStyle.NEON, NebulaConfig.EnterAnim.NEON, true, true, "matrix"
         ),
         new PresetItem(
            "elegant", "Elegant", "Refined champagne gold lettering with smooth fade", NebulaConfig.TextStyle.CLEAN, NebulaConfig.EnterAnim.FADE, false, false, "gold"
         ),
         new PresetItem(
            "cyberpunk", "Cyberpunk", "High-contrast crimson & gold tactical HUD style", NebulaConfig.TextStyle.NEON, NebulaConfig.EnterAnim.RISE, true, true, "nether"
         ),
         new PresetItem(
            "lofi", "Lo-Fi Chill", "Relaxed deep galaxy hues for late-night sessions", NebulaConfig.TextStyle.NEON, NebulaConfig.EnterAnim.FADE, true, false, "galaxy"
         ),
         new PresetItem(
            "aurora", "Aurora", "Northern lights emerald-cyan ambient shimmer", NebulaConfig.TextStyle.NEON, NebulaConfig.EnterAnim.NEON, true, true, "aurora"
         )
      );
      Ui.Card var10 = new Ui.Card();

      for (PresetItem var12 : var9) {
         PresetItem var13 = var12;
         boolean var8 = c().theme.equals(var13.theme) && c().textStyle == var13.style;
         var10.add(new Ui.Button(var13.name, var13.desc, () -> var8 ? "ACTIVE" : "APPLY", "themes", var8, () -> {
            NebulaConfig var2x = c();
            var2x.textStyle = var13.style;
            var2x.enterAnim = var13.anim;
            var2x.glow = var13.glow;
            var2x.twoColor = var13.twoColor;
            var2x.theme = var13.theme;
            var2x.customTheme = false;
            var2x.singleColor = 0;
            var2x.maxLines = 1;
            ConfigManager.save();
            clearLyricRenderers();
            var1.rebuildSoon();
            UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
         }));
      }

      var0.add(var10);
      var0.add(new Ui.Section("PREVIEW"));
      var0.add(new Ui.Card().add(new Ui.Custom(var0x -> 56.0F, (var0x, var1x, var2x, var3, var4, var5, var7x, var9x) -> {
         ThemeRenderer.drawCard(var0x, var1x, var2x, var3, var4, 10.0F, false, var9x);
         Themes.Theme var10x = Themes.current();
         Gfx.textCentered(var0x, "LYRICS ZYMU", "righteous", var1x + var3 / 2.0F, var2x + 10.0F, 10.5F, Col.alpha(var10x.main(), var9x));
         Gfx.textCentered(var0x, "YOUR VOICE ECHOES THROUGH THE BLOCKS", "poppins", var1x + var3 / 2.0F, var2x + 29.0F, 6.4F, Col.alpha(-658970, var9x));
      }, null)));
   }

   private static void addWorld3dOptions(Ui.Card var0, NebulaHubScreen var1) {
      var0.add(
            new Ui.Toggle(
               "lyricsnebula.opt.world3d_follow", "lyricsnebula.opt.world3d_follow.desc", () -> c().world3dFollowCamera, var0x -> c().world3dFollowCamera = var0x
            )
         )
         .add(
            new Ui.Choice(
               "lyricsnebula.opt.world3d_layout",
               "lyricsnebula.opt.world3d_layout.desc",
               new String[]{"lyricsnebula.world3d.layout.stacked", "lyricsnebula.world3d.layout.single_line"},
               () -> c().world3dLayout.ordinal(),
               var0x -> {
                  c().world3dLayout = NebulaConfig.WorldLyricLayout.values()[var0x];
                  WorldLyrics.clear();
               }
            )
         )
         .add(
            new Ui.Choice(
               "lyricsnebula.opt.world3d_color_mode",
               "lyricsnebula.opt.world3d_color_mode.desc",
               new String[]{
                  "lyricsnebula.world3d.color.theme_sync",
                  "lyricsnebula.world3d.color.rainbow",
                  "lyricsnebula.world3d.color.neon_blink",
                  "lyricsnebula.world3d.color.neon_pulse",
                  "lyricsnebula.world3d.color.fox_amber"
               },
               () -> c().world3dColorMode.ordinal(),
               var1x -> {
                  c().world3dColorMode = NebulaConfig.WorldLyricColorMode.values()[var1x];
                  var1.rebuildSoon();
               }
            )
         );
      if (c().world3dColorMode == NebulaConfig.WorldLyricColorMode.NEON_BLINK || c().world3dColorMode == NebulaConfig.WorldLyricColorMode.NEON_PULSE) {
         var0.add(
            new Ui.Picker(
               "lyricsnebula.opt.world3d_neon_color",
               "lyricsnebula.opt.world3d_neon_color.desc",
               () -> Ui.tr("lyricsnebula.world3d.neon." + c().world3dNeonColor.name().toLowerCase(Locale.ROOT)),
               null,
               () -> c().world3dNeonColor.argb,
               () -> cycleNeonColor(-1),
               () -> cycleNeonColor(1)
            )
         );
      }

      var0.add(
            new Ui.Toggle(
               "lyricsnebula.opt.world3d_fox_wisps", "lyricsnebula.opt.world3d_fox_wisps.desc", () -> c().world3dFoxWisps, var0x -> c().world3dFoxWisps = var0x
            )
         )
         .add(
            new Ui.Choice(
               "lyricsnebula.opt.world3d_exit_mode",
               "lyricsnebula.opt.world3d_exit_mode.desc",
               new String[]{"lyricsnebula.world3d.exit.default_fade", "lyricsnebula.world3d.exit.cascade_fall"},
               () -> c().world3dExitMode.ordinal(),
               var0x -> c().world3dExitMode = NebulaConfig.WorldLyricExitMode.values()[var0x]
            )
         );
   }

   private static void cycleNeonColor(int var0) {
      NebulaConfig.WorldLyricNeonColor[] var1 = NebulaConfig.WorldLyricNeonColor.values();
      int var2 = Math.floorMod(c().world3dNeonColor.ordinal() + var0, var1.length);
      c().world3dNeonColor = var1[var2];
   }

   private static void addKineticOptions(Ui.Card var0, NebulaHubScreen var1) {
      var0.add(
            new Ui.Choice(
               "lyricsnebula.opt.kinetic_dimension",
               "lyricsnebula.opt.kinetic_dimension.desc",
               new String[]{"lyricsnebula.kinetic.dim.2d", "lyricsnebula.kinetic.dim.3d"},
               () -> c().kineticDimension != null ? c().kineticDimension.ordinal() : 0,
               var1x -> {
                  c().kineticDimension = NebulaConfig.KineticDimension.values()[var1x];
                  KineticLyrics.clear();
                  var1.rebuildSoon();
               }
            )
         )
         .add(
            new Ui.Choice(
               "lyricsnebula.opt.kinetic_color_mode",
               "lyricsnebula.opt.kinetic_color_mode.desc",
               new String[]{
                  "lyricsnebula.kinetic.color.pastel",
                  "lyricsnebula.kinetic.color.rainbow",
                  "lyricsnebula.kinetic.color.neon_blink",
                  "lyricsnebula.kinetic.color.neon_pulse",
                  "lyricsnebula.kinetic.color.terminal"
               },
               () -> c().kineticColorMode != null ? c().kineticColorMode.ordinal() : 0,
               var1x -> {
                  c().kineticColorMode = NebulaConfig.KineticColorMode.values()[var1x];
                  var1.rebuildSoon();
               }
            )
         );
      if (c().kineticColorMode == NebulaConfig.KineticColorMode.NEON_BLINK || c().kineticColorMode == NebulaConfig.KineticColorMode.NEON_PULSE) {
         var0.add(
            new Ui.Picker(
               "lyricsnebula.opt.kinetic_neon_color",
               "lyricsnebula.opt.kinetic_neon_color.desc",
               () -> Ui.tr(
                  "lyricsnebula.world3d.neon."
                     + (c().kineticNeonColor != null ? c().kineticNeonColor : NebulaConfig.WorldLyricNeonColor.CYAN).name().toLowerCase(Locale.ROOT)
               ),
               null,
               () -> (c().kineticNeonColor != null ? c().kineticNeonColor : NebulaConfig.WorldLyricNeonColor.CYAN).argb,
               () -> cycleKineticNeonColor(-1),
               () -> cycleKineticNeonColor(1)
            )
         );
      }

      if (c().kineticDimension == NebulaConfig.KineticDimension.MODE_3D) {
         var0.add(new Ui.Slider("lyricsnebula.opt.distance", 0.5, 2.0, 0.05, () -> c().lyricsDistance, var0x -> c().lyricsDistance = (float)var0x, Pages::mult));
      }

      addModernLyricsOptions(var0, var1);
   }

   private static void addCollagePopOptions(Ui.Card var0, NebulaHubScreen var1) {
      var0.add(
         new Ui.Choice(
            "lyricsnebula.opt.collage_dimension",
            "lyricsnebula.opt.collage_dimension.desc",
            new String[]{"lyricsnebula.kinetic.dim.2d", "lyricsnebula.kinetic.dim.3d"},
            () -> c().collagePopDimension != null ? c().collagePopDimension.ordinal() : 0,
            var1x -> {
               c().collagePopDimension = NebulaConfig.KineticDimension.values()[var1x];
               CollagePopLyrics.clear();
               var1.rebuildSoon();
            }
         )
      );
      if (c().collagePopDimension == NebulaConfig.KineticDimension.MODE_3D) {
         var0.add(new Ui.Slider("lyricsnebula.opt.distance", 0.5, 2.0, 0.05, () -> c().lyricsDistance, var0x -> c().lyricsDistance = (float)var0x, Pages::mult));
      }

      addModernLyricsOptions(var0, var1);
   }

   private static void addStickerPulseOptions(Ui.Card var0, NebulaHubScreen var1) {
      var0.add(
         new Ui.Choice(
            "lyricsnebula.opt.sticker_dimension",
            "lyricsnebula.opt.sticker_dimension.desc",
            new String[]{"lyricsnebula.kinetic.dim.2d", "lyricsnebula.kinetic.dim.3d"},
            () -> c().stickerPulseDimension != null ? c().stickerPulseDimension.ordinal() : 0,
            var1x -> {
               c().stickerPulseDimension = NebulaConfig.KineticDimension.values()[var1x];
               StickerPulseLyrics.clear();
               var1.rebuildSoon();
            }
         )
      );
      if (c().stickerPulseDimension == NebulaConfig.KineticDimension.MODE_3D) {
         var0.add(new Ui.Slider("lyricsnebula.opt.distance", 0.5, 2.0, 0.05, () -> c().lyricsDistance, var0x -> c().lyricsDistance = (float)var0x, Pages::mult));
      }

      addModernLyricsOptions(var0, var1);
   }

   private static void addSparkleDriftOptions(Ui.Card var0, NebulaHubScreen var1) {
      var0.add(
            new Ui.Toggle(
               "lyricsnebula.opt.sparkle_theme_accent",
               "lyricsnebula.opt.sparkle_theme_accent.desc",
               () -> c().sparkleDriftThemeAccent,
               var0x -> c().sparkleDriftThemeAccent = var0x
            )
         )
         .add(
            new Ui.Toggle(
               "lyricsnebula.opt.modern_follow_camera",
               "lyricsnebula.opt.modern_follow_camera.desc",
               () -> c().modernFollowCamera,
               var0x -> c().modernFollowCamera = var0x
            )
         )
         .add(new Ui.Slider("lyricsnebula.opt.distance", 0.6, 1.8, 0.05, () -> c().lyricsDistance, var0x -> c().lyricsDistance = (float)var0x, Pages::mult))
         .add(new Ui.Toggle("lyricsnebula.opt.glow", "lyricsnebula.opt.glow.desc", () -> c().glow, var0x -> c().glow = var0x))
         .add(new Ui.Toggle("lyricsnebula.opt.beat_glow", "lyricsnebula.opt.beat_glow.desc", () -> c().beatGlow, var0x -> c().beatGlow = var0x));
   }

   private static void addModernLyricsOptions(Ui.Card var0, NebulaHubScreen var1) {
      var0.add(
            new Ui.Toggle(
               "lyricsnebula.opt.modern_follow_camera",
               "lyricsnebula.opt.modern_follow_camera.desc",
               () -> c().modernFollowCamera,
               var0x -> c().modernFollowCamera = var0x
            )
         )
         .add(
            new Ui.Toggle(
               "lyricsnebula.opt.random_position", "lyricsnebula.opt.random_position.desc", () -> c().randomPosition, var0x -> c().randomPosition = var0x
            )
         )
         .add(new Ui.Toggle("lyricsnebula.opt.glow", "lyricsnebula.opt.glow.desc", () -> c().glow, var1x -> {
            c().glow = var1x;
            var1.rebuildSoon();
         }));
      if (c().glow) {
         var0.add(
               new Ui.Slider("lyricsnebula.style.glowstrength", 0.1, 1.5, 0.05, () -> c().glowIntensity, var0x -> c().glowIntensity = (float)var0x, Pages::pct)
            )
            .add(new Ui.Colors("lyricsnebula.style.glowcolor", "lyricsnebula.opt.glow_color.desc", () -> c().glowColor, var0x -> c().glowColor = var0x));
      }

      var0.add(new Ui.Toggle("lyricsnebula.opt.beat_glow", "lyricsnebula.opt.beat_glow.desc", () -> c().beatGlow, var0x -> c().beatGlow = var0x));
   }

   private static void clearLyricRenderers() {
      WorldLyrics.clear();
      KineticLyrics.clear();
      CollagePopLyrics.clear();
      StickerPulseLyrics.clear();
      SparkleDriftLyrics.clear();
   }

   private static void cycleKineticNeonColor(int var0) {
      NebulaConfig.WorldLyricNeonColor[] var1 = NebulaConfig.WorldLyricNeonColor.values();
      NebulaConfig.WorldLyricNeonColor var2 = c().kineticNeonColor != null ? c().kineticNeonColor : NebulaConfig.WorldLyricNeonColor.CYAN;
      c().kineticNeonColor = var1[Math.floorMod(var2.ordinal() + var0, var1.length)];
   }

   private static Ui.Widget styleSelector(NebulaHubScreen var0, boolean var1) {
      float var2 = var1 ? 33.0F : 24.0F;
      int var3 = (STYLE_KEYS.length + 2) / 3;
      float var4 = var2 + 20.0F * var3 + 5.0F * Math.max(0, var3 - 1) + 4.0F;
      return new Ui.Custom(
         var1x -> var4,
         (var3x, var4x, var5, var6, var7, var8, var10, var12) -> {
            int var13 = styleToChoice(c().lyricsStyle);
            String var14 = Ui.tr(STYLE_KEYS[var13]);
            float var15 = 16.0F;
            float var16 = 17.0F;
            float var17 = Math.max(78.0F, Math.min(116.0F, Gfx.textWidth(var14, Ui.FB, 7.1F) + 14.0F));
            float var18 = var16 * 2.0F + var17 + 4.0F;
            float var19 = var4x + var6 - var18 - 2.0F;
            float var20 = var5 + 3.0F;
            float var21 = Math.max(40.0F, var19 - (var4x + 2.0F) - 10.0F);
            Gfx.text(
               var3x,
               Gfx.ellipsize(Ui.tr("lyricsnebula.opt.lyrics_style"), Ui.FB, 8.4F, var21),
               Ui.FB,
               var4x + 2.0F,
               var5 + 4.5F,
               8.4F,
               Col.alpha(ThemeRenderer.getTextPrimary(), var12)
            );
            if (var1) {
               Gfx.text(
                  var3x,
                  Gfx.ellipsize(Ui.tr("lyricsnebula.opt.lyrics_style.desc"), Ui.F, 6.8F, var21),
                  Ui.F,
                  var4x + 2.0F,
                  var5 + 16.0F,
                  6.8F,
                  Col.alpha(ThemeRenderer.getTextMuted(), var12)
               );
            }

            float var22 = ThemeRenderer.radius(5.0F, 2.5F);
            Gfx.round(var3x, var19, var20, var18, var15, var22, Col.alpha(ThemeRenderer.getInputBg(), var12));
            if (ThemeRenderer.isTerminal()) {
               Gfx.roundOutline(var3x, var19, var20, var18, var15, var22, 0.6F, Col.alpha(ThemeRenderer.getBorder(), var12));
            }

            boolean var23 = Ui.inside(var8, var10, var19, var20, var16, var15);
            boolean var24 = Ui.inside(var8, var10, var19 + var18 - var16, var20, var16, var15);
            boolean var25 = Ui.inside(var8, var10, var19 + var16, var20, var17 + 4.0F, var15);
            if (var23) {
               Gfx.round(
                  var3x,
                  var19 + 1.0F,
                  var20 + 1.0F,
                  var16 - 1.0F,
                  var15 - 2.0F,
                  Math.max(2.0F, var22 - 1.0F),
                  Col.alpha(ThemeRenderer.getAccent(), var12 * 0.25F)
               );
            }

            if (var24) {
               Gfx.round(
                  var3x,
                  var19 + var18 - var16,
                  var20 + 1.0F,
                  var16 - 1.0F,
                  var15 - 2.0F,
                  Math.max(2.0F, var22 - 1.0F),
                  Col.alpha(ThemeRenderer.getAccent(), var12 * 0.25F)
               );
            }

            Gfx.textCentered(
               var3x,
               "<",
               Ui.FB,
               var19 + var16 * 0.5F,
               var20 + 4.2F,
               7.4F,
               Col.alpha(var23 ? ThemeRenderer.getAccent() : ThemeRenderer.getTextPrimary(), var12)
            );
            Gfx.textCentered(
               var3x,
               Gfx.ellipsize(var14, Ui.FB, 7.1F, var17),
               Ui.FB,
               var19 + var16 + (var17 + 4.0F) * 0.5F,
               var20 + 4.4F,
               7.1F,
               Col.alpha(var25 ? ThemeRenderer.getAccent() : ThemeRenderer.getTextPrimary(), var12)
            );
            Gfx.textCentered(
               var3x,
               ">",
               Ui.FB,
               var19 + var18 - var16 * 0.5F,
               var20 + 4.2F,
               7.4F,
               Col.alpha(var24 ? ThemeRenderer.getAccent() : ThemeRenderer.getTextPrimary(), var12)
            );
            float var26 = var5 + var2;
            float var27 = (var6 - 4.0F - 10.0F) / 3.0F;
            float var28 = ThemeRenderer.radius(6.0F, 2.5F);

            for (int var29 = 0; var29 < STYLE_KEYS.length; var29++) {
               int var30 = var29 % 3;
               int var31 = var29 / 3;
               boolean var32 = var31 == var3 - 1 && STYLE_KEYS.length % 3 == 1 && var29 == STYLE_KEYS.length - 1;
               float var33 = var32 ? Math.min(var6 - 4.0F, var27 * 1.48F) : var27;
               float var34 = var32 ? var4x + (var6 - var33) * 0.5F : var4x + 2.0F + var30 * (var27 + 5.0F);
               float var35 = var26 + var31 * 25.0F;
               boolean var36 = var29 == var13;
               boolean var37 = Ui.inside(var8, var10, var34, var35, var33, 20.0F);
               ThemeRenderer.drawPill(var3x, var34, var35, var33, 20.0F, var28, var36, var37, var12);
               if (!var36 && !var37 && ThemeRenderer.isTerminal()) {
                  Gfx.roundOutline(var3x, var34, var35, var33, 20.0F, var28, 0.55F, Col.alpha(ThemeRenderer.getBorder(), var12 * 0.7F));
               }

               int var38 = var36 ? ThemeRenderer.getPillText(true) : (var37 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getPillText(false));
               String var39 = Gfx.ellipsize(Ui.tr(STYLE_KEYS[var29]), Ui.FB, 7.0F, var33 - 8.0F);
               Gfx.textCentered(var3x, var39, Ui.FB, var34 + var33 * 0.5F, var35 + 6.5F - 0.3F, 7.0F, Col.alpha(var38, var12));
            }
         },
         (var3x, var5, var7, var8, var9, var10) -> {
            if (!Ui.inside(var3x, var5, var7, var8, var9, var10)) {
               return false;
            }

            int var11 = styleToChoice(c().lyricsStyle);
            String var12 = Ui.tr(STYLE_KEYS[var11]);
            float var13 = 16.0F;
            float var14 = 17.0F;
            float var15 = Math.max(78.0F, Math.min(116.0F, Gfx.textWidth(var12, Ui.FB, 7.1F) + 14.0F));
            float var16 = var14 * 2.0F + var15 + 4.0F;
            float var17 = var7 + var9 - var16 - 2.0F;
            float var18 = var8 + 3.0F;
            if (Ui.inside(var3x, var5, var17, var18 - 2.0F, var14, var13 + 4.0F)) {
               applyLyricsStyle(Math.floorMod(var11 - 1, STYLE_KEYS.length), var0);
               return true;
            }

            if (Ui.inside(var3x, var5, var17 + var14, var18 - 2.0F, var15 + 4.0F + var14, var13 + 4.0F)) {
               applyLyricsStyle(Math.floorMod(var11 + 1, STYLE_KEYS.length), var0);
               return true;
            }

            float var19 = var8 + var2;
            float var20 = (var9 - 4.0F - 10.0F) / 3.0F;

            for (int var21 = 0; var21 < STYLE_KEYS.length; var21++) {
               int var22 = var21 % 3;
               int var23 = var21 / 3;
               boolean var24 = var23 == var3 - 1 && STYLE_KEYS.length % 3 == 1 && var21 == STYLE_KEYS.length - 1;
               float var25 = var24 ? Math.min(var9 - 4.0F, var20 * 1.48F) : var20;
               float var26 = var24 ? var7 + (var9 - var25) * 0.5F : var7 + 2.0F + var22 * (var20 + 5.0F);
               float var27 = var19 + var23 * 25.0F;
               if (Ui.inside(var3x, var5, var26, var27, var25, 20.0F)) {
                  applyLyricsStyle(var21, var0);
                  return true;
               }
            }

            return false;
         }
      );
   }

   private static void applyLyricsStyle(int var0, NebulaHubScreen var1) {
      c().lyricsStyle = choiceToStyle(var0);
      WorldLyrics.clear();
      KineticLyrics.clear();
      CollagePopLyrics.clear();
      StickerPulseLyrics.clear();
      SparkleDriftLyrics.clear();
      Ui.save();
      UiSounds.play(UiSounds.CLICK, 1.05F + var0 * 0.04F);
      var1.rebuildSoon();
   }

   private static int styleToChoice(NebulaConfig.LyricsStyle style) {
      if (style == NebulaConfig.LyricsStyle.WORLD_3D) return 1;
      if (style == NebulaConfig.LyricsStyle.KINETIC) return 2;
      if (style == NebulaConfig.LyricsStyle.COLLAGE_POP) return 3;
      if (style == NebulaConfig.LyricsStyle.STICKER_PULSE) return 4;
      if (style == NebulaConfig.LyricsStyle.SPARKLE_DRIFT) return 5;
      return 0;
   }

   private static NebulaConfig.LyricsStyle choiceToStyle(int choice) {
      return switch (choice) {
         case 1 -> NebulaConfig.LyricsStyle.WORLD_3D;
         case 2 -> NebulaConfig.LyricsStyle.KINETIC;
         case 3 -> NebulaConfig.LyricsStyle.COLLAGE_POP;
         case 4 -> NebulaConfig.LyricsStyle.STICKER_PULSE;
         case 5 -> NebulaConfig.LyricsStyle.SPARKLE_DRIFT;
         default -> NebulaConfig.LyricsStyle.FLOATING;
      };
   }

   private static String formatInt255(double var0) {
      int var2 = (int)Math.max(0L, Math.min(255L, Math.round(var0)));
      return INT_0_255[var2];
   }

   private static String formatPct100(double var0) {
      int var2 = (int)Math.max(0L, Math.min(100L, Math.round(var0 * 100.0)));
      return PCT_0_100[var2];
   }

   private static int getReGlassTintChannel(int var0) {
      int var1 = ThemeRenderer.parseRgb(c().reGlassTintHex, 988970);
      return var1 >> var0 & 0xFF;
   }

   private static void setReGlassTintChannel(int var0, int var1) {
      int var2 = Math.max(0, Math.min(255, var1));
      int var3 = ThemeRenderer.parseRgb(c().reGlassTintHex, 988970);
      int var4 = 255 << var0;
      var3 = var3 & ~var4 | var2 << var0;
      ThemeRenderer.setTintRgb(var3 >> 16 & 0xFF, var3 >> 8 & 0xFF, var3 & 0xFF);
      reGlassTintLastHex = c().reGlassTintHex;
      reGlassTintDraft = reGlassTintLastHex;
      if (c().reGlassSyncAccent) {
         reGlassAccentLastHex = ThemeRenderer.formatHex(ThemeRenderer.getReGlassEffectiveAccentRgb());
         reGlassAccentDraft = reGlassAccentLastHex;
      }
   }

   private static int getReGlassAccentChannel(int var0) {
      int var1 = c().reGlassSyncAccent ? ThemeRenderer.getReGlassEffectiveAccentRgb() : ThemeRenderer.parseRgb(c().reGlassAccentHex, 3718648);
      return var1 >> var0 & 0xFF;
   }

   private static void setReGlassAccentChannel(int var0, int var1) {
      int var2 = Math.max(0, Math.min(255, var1));
      int var3 = c().reGlassSyncAccent ? ThemeRenderer.getReGlassEffectiveAccentRgb() : ThemeRenderer.parseRgb(c().reGlassAccentHex, 3718648);
      int var4 = 255 << var0;
      var3 = var3 & ~var4 | var2 << var0;
      ThemeRenderer.setAccentRgb(var3 >> 16 & 0xFF, var3 >> 8 & 0xFF, var3 & 0xFF);
      reGlassAccentLastHex = c().reGlassAccentHex;
      reGlassAccentDraft = reGlassAccentLastHex;
   }

   private static void syncReGlassDrafts() {
      reGlassTintLastHex = ThemeRenderer.normalizeHex(c().reGlassTintHex, "#0F172A");
      reGlassTintDraft = reGlassTintLastHex;
      reGlassAccentLastHex = c().reGlassSyncAccent
         ? ThemeRenderer.formatHex(ThemeRenderer.getReGlassEffectiveAccentRgb())
         : ThemeRenderer.normalizeHex(c().reGlassAccentHex, "#38BDF8");
      reGlassAccentDraft = reGlassAccentLastHex;
   }

   private static String getReGlassTintDraft() {
      String var0 = ThemeRenderer.normalizeHex(c().reGlassTintHex, "#0F172A");
      if (reGlassTintDraft == null || !var0.equals(reGlassTintLastHex)) {
         reGlassTintLastHex = var0;
         reGlassTintDraft = var0;
      }

      return reGlassTintDraft;
   }

   private static void setReGlassTintDraft(String var0) {
      String var1 = var0 == null ? "" : var0.trim();
      reGlassTintDraft = var1.length() > 9 ? var1.substring(0, 9) : var1;
      if (ThemeRenderer.isValidHex(reGlassTintDraft)) {
         String var2 = ThemeRenderer.normalizeHex(reGlassTintDraft, "#0F172A");
         c().uiTheme = UiTheme.RE_GLASS;
         c().reGlassTintHex = var2;
         reGlassTintLastHex = var2;
         ThemeRenderer.syncReGlassCache();
         if (c().reGlassSyncAccent) {
            reGlassAccentLastHex = ThemeRenderer.formatHex(ThemeRenderer.getReGlassEffectiveAccentRgb());
            reGlassAccentDraft = reGlassAccentLastHex;
         }
      }
   }

   private static String getReGlassAccentDraft() {
      String var0 = c().reGlassSyncAccent
         ? ThemeRenderer.formatHex(ThemeRenderer.getReGlassEffectiveAccentRgb())
         : ThemeRenderer.normalizeHex(c().reGlassAccentHex, "#38BDF8");
      if (reGlassAccentDraft == null || !var0.equals(reGlassAccentLastHex)) {
         reGlassAccentLastHex = var0;
         reGlassAccentDraft = var0;
      }

      return reGlassAccentDraft;
   }

   private static void setReGlassAccentDraft(String var0) {
      String var1 = var0 == null ? "" : var0.trim();
      reGlassAccentDraft = var1.length() > 9 ? var1.substring(0, 9) : var1;
      if (ThemeRenderer.isValidHex(reGlassAccentDraft)) {
         String var2 = ThemeRenderer.normalizeHex(reGlassAccentDraft, "#38BDF8");
         c().uiTheme = UiTheme.RE_GLASS;
         c().reGlassSyncAccent = false;
         c().reGlassAccentHex = var2;
         reGlassAccentLastHex = var2;
         ThemeRenderer.syncReGlassCache();
      }
   }

   private static int findMatchingReGlassPreset(NebulaConfig var0) {
      if (ThemeRenderer.isReGlass() && var0 != null) {
         int var1 = ThemeRenderer.parseRgb(var0.reGlassTintHex, -1);
         int var2 = ThemeRenderer.parseRgb(var0.reGlassAccentHex, -1);

         for (int var3 = 0; var3 < ThemeRenderer.RE_GLASS_PRESETS.length; var3++) {
            ThemeRenderer.ReGlassPreset var4 = ThemeRenderer.RE_GLASS_PRESETS[var3];
            if (var0.reGlassSyncAccent == var4.syncAccent
               && Math.abs(var0.reGlassAlpha - var4.glassAlpha) < 0.02F
               && Math.abs(var0.reGlassAccentAlpha - var4.accentAlpha) < 0.02F
               && var1 == var4.tintRgb
               && (var4.syncAccent || var2 == var4.accentRgb)) {
               return var3;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private static String getReGlassPreviewMeta() {
      NebulaConfig var0 = c();
      int var1 = ThemeRenderer.getReGlassTintRgb();
      int var2 = ThemeRenderer.getReGlassEffectiveAccentRgb();
      int var3 = Math.round(Math.max(0.1F, Math.min(0.9F, var0.reGlassAlpha)) * 100.0F);
      int var4 = Math.round(Math.max(0.1F, Math.min(1.0F, var0.reGlassAccentAlpha)) * 100.0F);
      boolean var5 = var0.reGlassSyncAccent;
      if (var1 != cachedReGlassPreviewTint
         || var2 != cachedReGlassPreviewAcc
         || var3 != cachedReGlassPreviewGlassPct
         || var4 != cachedReGlassPreviewRimPct
         || var5 != cachedReGlassPreviewSync) {
         cachedReGlassPreviewTint = var1;
         cachedReGlassPreviewAcc = var2;
         cachedReGlassPreviewGlassPct = var3;
         cachedReGlassPreviewRimPct = var4;
         cachedReGlassPreviewSync = var5;
         cachedReGlassPreviewMeta = ThemeRenderer.formatHex(var1)
            + " ("
            + var3
            + "%) • Rim "
            + ThemeRenderer.formatHex(var2)
            + " ("
            + var4
            + "%)"
            + (var5 ? " Sync" : "");
      }

      return cachedReGlassPreviewMeta;
   }

   private static void applyUiTheme(UiTheme var0, NebulaHubScreen var1) {
      c().uiTheme = var0;
      ThemeRenderer.syncReGlassCache();
      syncReGlassDrafts();
      ConfigManager.save();
      var1.rebuildSoon();
      UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
   }

   static {
      for (int var0 = 0; var0 < INT_0_255.length; var0++) {
         INT_0_255[var0] = Integer.toString(var0);
      }

      PCT_0_100 = new String[101];

      for (int var1 = 0; var1 < PCT_0_100.length; var1++) {
         PCT_0_100[var1] = var1 + "%";
      }

      DARK = argb(new int[]{131848, 460058, 656920, 1378328, 201240, 1053982, 1839672, 2758216, 4068404, 668480, 1784412, 4852242});
      BRIGHT = argb(new int[]{10719743, 13127912, 15757496, 15756906, 16296026, 16310384, 5957792, 3856584, 8046840, 5929200, 15263984, 16777215});
      PLAIN_PALETTE = new int[]{-2084816, -1013212, -863174, -12793766, -12793640, -12948240, -7451928, -1021264, -855310, -16119286};
      SKY_PALETTE = new int[]{
         -16777216, -16053473, -15592914, -14020560, -16045520, -15459284, -14017974, -11916694, -10870704, -15050134, -14005622, -9826280
      };
      AURORA_PALETTE = new int[]{-5726977, -3649304, -1019720, -1021334, -481190, -466832, -10819424, -12920632, -8730376, -10848016, -1513232, -1};
      TARGETS = new int[]{0, 60, 90, 120, 144, 240};
   }
}
