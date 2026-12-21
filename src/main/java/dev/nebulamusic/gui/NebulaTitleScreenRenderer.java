package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.FoxCollabArt;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.lyrics.EtherealLyricSync;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.NativeMusicHub;
import dev.nebulamusicmusic.media.SpotifyWeb;
import dev.nebulamusicmusic.media.Track;
import dev.nebulamusicmusic.render.EtherealSweepRenderer;
import dev.nebulamusicmusic.render.Fonts;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1060;
import net.minecraft.class_1074;
import net.minecraft.class_10799;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_429;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_526;
import net.minecraft.class_4185.class_4241;

public final class NebulaTitleScreenRenderer {
   private static final float INTRO_DURATION_MS = 400.0F;
   private static final String[] DOCK_TITLES = new String[]{"Nebula Hub", "Music Player", "HUD Editor", "Themes"};
   private static final String[] DOCK_SUBS = new String[]{"Pemutar, Playlist & Lirik", "Native, Spotify & YT Music", "Atur Tata Letak HUD", ""};
   private static final String[] DOCK_ICONS = new String[]{"music", "music", "move", "themes"};
   private static final String[] CHANNEL_LABELS = new String[]{"YT Music", "Spotify", "Lokal"};
   private static final NativeMusicHub.Channel[] CHANNELS = new NativeMusicHub.Channel[]{
      NativeMusicHub.Channel.YTMUSIC, NativeMusicHub.Channel.SPOTIFY, NativeMusicHub.Channel.LOCAL
   };
   private static boolean useNebulaBackground = true;
   private static float codeFadeRaw = 0.0F;
   private static float ambientFadeRaw = 0.0F;
   private static long lastCodeFadeNanos = System.nanoTime();
   private static long lastCodeFadeFrameId = -1L;
   private static long openStartNanos = System.nanoTime();
   private static WeakReference<class_442> lastScreenRef = new WeakReference<>(null);
   private static final NebulaTitleScreenRenderer.OverlayInputListener INPUT_LISTENER = new NebulaTitleScreenRenderer.OverlayInputListener();
   private static float bgToggleHover;
   private static float splitToggleHover;
   private static final float[] dockHover = new float[4];
   private static float discordHover;
   private static final float[] vanillaHover = new float[5];
   private static float searchHover;
   private static boolean sidebarExpanded = true;
   private static float sidebarExpandT = 1.0F;
   private static float sidebarToggleHover;
   private static float expandT;
   private static boolean pinExpanded;
   private static boolean hoverSuppressed;
   private static boolean searchMode;
   private static boolean searchFocused;
   private static String searchText = "";
   private static NativeMusicHub.Channel activeChannel;
   private static float searchScroll;
   private static boolean listDragActive;
   private static boolean listDragMoved;
   private static double listDragStartY;
   private static float listDragStartScroll;
   private static float[] transportHover = new float[4];
   private static float lirikBtnHover;
   private static boolean spProgDragActive;
   private static float spProgPreviewFrac;
   private static final float[] spCtrlHover = new float[5];
   private static long lastSplitSongSeq = -1L;
   private static int lastSplitLineIdx = -999;
   private static String lastSplitKeyword = "";
   private static float ctxAnimT = 1.0F;
   private static float pillEqPulse = 0.0F;
   private static float splitCtxSearchT = 0.0F;
   private static float splitScrollOffset = 0.0F;
   private static final int SPLIT_LYRIC_ROW_CAP = 12;
   private static final float[] splitLineHitY0 = new float[12];
   private static final float[] splitLineHitY1 = new float[12];
   private static final long[] splitLineStartMs = new long[12];
   private static int splitLineHitCount = 0;
   private static final int DOT_TILE_PX = 144;
   private static final class_2960 DOT_GRID_TEX_ID = Nebula.id("dynamic/title_dot_grid");
   private static boolean dotGridTexReady;
   private static boolean dotGridTexFailed;
   private static String cachedBgLabel = "";
   private static float cachedBgPillW;
   private static String cachedSpLabel = "";
   private static float cachedSpPillW;
   private static final int VBTN_SINGLE = 0;
   private static final int VBTN_MULTI = 1;
   private static final int VBTN_MODS = 2;
   private static final int VBTN_OPTIONS = 3;
   private static final int VBTN_QUIT = 4;
   private static final Field F_BTN_ONPRESS = findBtnOnPressField();
   private static final Constructor<?> MODS_SCREEN_CTOR = findModsScreenCtor();
   private static class_11909 lastHandledClickRef;
   private static long lastHandledClickNanos;
   private static boolean lastHandledClickResult;
   private static final List<NebulaTitleScreenRenderer.VanillaEntry> vanillaEntries = new ArrayList<>(5);
   private static int lastChildCount = -1;
   private static long cachedPosSec = -1L;
   private static long cachedDurSec = -2L;
   private static String cachedTimeStr = "0:00 / --:--";
   private static final NebulaTitleScreenRenderer.Layout L = new NebulaTitleScreenRenderer.Layout();

   private static Field findBtnOnPressField() {
      for (Class<?> var0 = class_4185.class; var0 != null && var0 != Object.class; var0 = var0.getSuperclass()) {
         try {
            Field var1 = var0.getDeclaredField("field_22767");
            var1.setAccessible(true);
            return var1;
         } catch (Throwable var2) {
         }
      }

      return null;
   }

   private static Constructor<?> findModsScreenCtor() {
      try {
         Class var0 = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen", false, NebulaTitleScreenRenderer.class.getClassLoader());
         Constructor var1 = var0.getConstructor(class_437.class);
         var1.setAccessible(true);
         return var1;
      } catch (Throwable var2) {
         return null;
      }
   }

   private NebulaTitleScreenRenderer() {
   }

   public static boolean isPointInRect(double var0, double var2, float var4, float var5, float var6, float var7) {
      return var6 > 0.0F && var7 > 0.0F && var0 >= var4 && var2 >= var5 && var0 <= var4 + var6 && var2 <= var5 + var7;
   }

   public static boolean isNebulaBackgroundActive() {
      return useNebulaBackground;
   }

   public static void setUseNebulaBackground(boolean var0) {
      useNebulaBackground = var0;
   }

   public static NebulaConfig.CodeLyricsBgMode getCodeLyricsMode() {
      NebulaConfig var0 = ConfigManager.get();
      return var0 != null && var0.codeLyricsBg != null ? var0.codeLyricsBg : NebulaConfig.CodeLyricsBgMode.AUTO;
   }

   public static boolean isAmbientMusicActive() {
      return useNebulaBackground && getCodeLyricsMode() == NebulaConfig.CodeLyricsBgMode.AMBIENT_MUSIC;
   }

   public static boolean isAmbientSplitModeEnabled() {
      NebulaConfig var0 = ConfigManager.get();
      return var0 == null || var0.ambientSplitMode;
   }

   public static boolean isAmbientSplitViewActive() {
      return isAmbientMusicActive() && isAmbientSplitModeEnabled();
   }

   public static boolean isAmbientMenuModeActive() {
      return isAmbientMusicActive() && !isAmbientSplitModeEnabled();
   }

   public static void toggleAmbientSplitMode() {
      NebulaConfig var0 = ConfigManager.get();
      if (var0 != null) {
         var0.ambientSplitMode = !var0.ambientSplitMode;
         ConfigManager.save();
         sidebarExpanded = !var0.ambientSplitMode;
      }

      searchFocused = false;
      spProgDragActive = false;
   }

   public static String getBgPillLabel() {
      if (!useNebulaBackground) {
         return "BG: Panorama";
      } else {
         NebulaConfig.CodeLyricsBgMode var0 = getCodeLyricsMode();
         if (var0 == NebulaConfig.CodeLyricsBgMode.AUTO) {
            return "BG: Code Lyrics (Auto)";
         } else if (var0 == NebulaConfig.CodeLyricsBgMode.ALWAYS) {
            return "BG: Code Lyrics";
         } else {
            return var0 == NebulaConfig.CodeLyricsBgMode.AMBIENT_MUSIC ? "BG: Ambient Music" : "BG: Nebula";
         }
      }
   }

   public static void toggleNebulaBackground() {
      NebulaConfig var0 = ConfigManager.get();
      if (!useNebulaBackground) {
         useNebulaBackground = true;
         if (var0 != null) {
            var0.codeLyricsBg = NebulaConfig.CodeLyricsBgMode.OFF;
            ConfigManager.save();
         }
      } else {
         NebulaConfig.CodeLyricsBgMode var1 = getCodeLyricsMode();
         if (var1 == NebulaConfig.CodeLyricsBgMode.OFF) {
            if (var0 != null) {
               var0.codeLyricsBg = NebulaConfig.CodeLyricsBgMode.AUTO;
               ConfigManager.save();
            }
         } else if (var1 == NebulaConfig.CodeLyricsBgMode.AUTO) {
            if (var0 != null) {
               var0.codeLyricsBg = NebulaConfig.CodeLyricsBgMode.ALWAYS;
               ConfigManager.save();
            }
         } else if (var1 == NebulaConfig.CodeLyricsBgMode.ALWAYS) {
            if (var0 != null) {
               var0.codeLyricsBg = NebulaConfig.CodeLyricsBgMode.AMBIENT_MUSIC;
               ConfigManager.save();
            }

            sidebarExpanded = !isAmbientSplitModeEnabled();
         } else {
            useNebulaBackground = false;
         }
      }
   }

   public static void onInit(class_442 var0) {
      if (var0 != null) {
         openStartNanos = System.nanoTime();
         lastScreenRef = new WeakReference<>(var0);
         lastChildCount = -1;
         vanillaEntries.clear();
         searchFocused = false;
         hoverSuppressed = false;
         listDragActive = false;
         if (isAmbientSplitViewActive()) {
            sidebarExpanded = false;
            sidebarExpandT = 0.0F;
         } else {
            sidebarExpanded = true;
            sidebarExpandT = 1.0F;
         }

         splitCtxSearchT = searchMode && isAmbientSplitViewActive() ? 1.0F : 0.0F;
         listDragMoved = false;
         spProgDragActive = false;
         ensureInputListener(var0);
         refreshVanillaEntries(var0);
      }
   }

   private static void ensureInputListener(class_442 var0) {
      if (var0 != null) {
         List var1 = var0.method_25396();
         if (var1 != null && !var1.contains(INPUT_LISTENER)) {
            var1.add(INPUT_LISTENER);
         }
      }
   }

   private static void ensureChannel() {
      if (activeChannel == null) {
         NebulaConfig var0 = ConfigManager.get();
         if (var0 != null && var0.source == NebulaConfig.Source.SPOTIFY) {
            activeChannel = NativeMusicHub.Channel.SPOTIFY;
         } else {
            activeChannel = NativeMusicHub.Channel.YTMUSIC;
         }
      }
   }

   private static void refreshVanillaEntries(class_442 var0) {
      if (var0 != null) {
         List<? extends class_364> var1 = var0.method_25396();
         int var2 = var1 == null ? 0 : var1.size();
         if (var2 != lastChildCount || vanillaEntries.isEmpty()) {
            lastChildCount = var2;
            vanillaEntries.clear();
            String var3 = safeTr("menu.singleplayer");
            String var4 = safeTr("menu.multiplayer");
            String var5 = safeTr("modmenu.title");
            String var6 = safeTr("menu.options");
            String var7 = safeTr("menu.quit");
            class_339 var8 = null;
            class_339 var9 = null;
            class_339 var10 = null;
            class_339 var11 = null;
            class_339 var12 = null;
            if (var1 != null) {
               for (class_364 var14 : var1) {
                  if (var14 instanceof class_339 var15) {
                     class_2561 var16 = var15.method_25369();
                     String var17 = var16 == null ? "" : var16.getString();
                     if (var17 != null && !var17.isEmpty()) {
                        String var18 = var17.toLowerCase(Locale.ROOT);
                        if (var8 != null || !var17.equals(var3) && !var17.equalsIgnoreCase("Singleplayer")) {
                           if (var9 != null || !var17.equals(var4) && !var17.equalsIgnoreCase("Multiplayer")) {
                              if (var10 != null
                                 || !var17.equals(var5) && !var17.equalsIgnoreCase("Mods") && !var17.equalsIgnoreCase("Mod") && !var18.startsWith("mods")) {
                                 if (var11 != null || !var17.equals(var6) && !var17.equalsIgnoreCase("Options...") && !var17.equalsIgnoreCase("Options")) {
                                    if (var12 == null && (var17.equals(var7) || var17.equalsIgnoreCase("Quit Game") || var17.equalsIgnoreCase("Quit"))) {
                                       var12 = var15;
                                    }
                                 } else {
                                    var11 = var15;
                                 }
                              } else {
                                 var10 = var15;
                              }
                           } else {
                              var9 = var15;
                           }
                        } else {
                           var8 = var15;
                        }
                     }
                  }
               }
            }

            vanillaEntries.add(new NebulaTitleScreenRenderer.VanillaEntry(0, "Single", var8));
            vanillaEntries.add(new NebulaTitleScreenRenderer.VanillaEntry(1, "Multi", var9));
            if (var10 != null || MODS_SCREEN_CTOR != null) {
               vanillaEntries.add(new NebulaTitleScreenRenderer.VanillaEntry(2, "Mods", var10));
            }

            vanillaEntries.add(new NebulaTitleScreenRenderer.VanillaEntry(3, "Options", var11));
            vanillaEntries.add(new NebulaTitleScreenRenderer.VanillaEntry(4, "Quit", var12));
         }
      }
   }

   private static String safeTr(String var0) {
      try {
         return class_1074.method_4662(var0, new Object[0]);
      } catch (Throwable var2) {
         return var0;
      }
   }

   private static float stagger(long var0) {
      double var2 = (System.nanoTime() - openStartNanos) / 1000000.0;
      float var4 = (float)((var2 - var0) / 400.0);
      return Anim.easeOutCubic(Anim.clamp01(var4));
   }

   private static void tickCodeLyricsFade() {
      long var0 = Anim.frameId();
      if (var0 != lastCodeFadeFrameId) {
         lastCodeFadeFrameId = var0;
         long var2 = System.nanoTime();
         float var4 = Math.min(0.1F, Math.max(0.0F, (float)(var2 - lastCodeFadeNanos) / 1.0E9F));
         lastCodeFadeNanos = var2;
         boolean var5 = false;
         boolean var6 = false;
         if (useNebulaBackground) {
            NebulaConfig.CodeLyricsBgMode var7 = getCodeLyricsMode();
            if (var7 == NebulaConfig.CodeLyricsBgMode.ALWAYS) {
               var5 = true;
            } else if (var7 == NebulaConfig.CodeLyricsBgMode.AUTO) {
               var5 = MediaManager.get().isPlaying();
            } else if (var7 == NebulaConfig.CodeLyricsBgMode.AMBIENT_MUSIC) {
               var6 = true;
            }
         }

         float var8 = var4 / 0.5F;
         codeFadeRaw = var5 ? Math.min(1.0F, codeFadeRaw + var8) : Math.max(0.0F, codeFadeRaw - var8);
         ambientFadeRaw = var6 ? Math.min(1.0F, ambientFadeRaw + var8) : Math.max(0.0F, ambientFadeRaw - var8);
      }
   }

   private static void drawActiveTitleBackdrop(class_332 var0, int var1, int var2, float var3, UiTheme var4, boolean var5) {
      float var6 = Anim.easeInOut(codeFadeRaw);
      float var7 = Anim.easeInOut(ambientFadeRaw);
      float var8;
      float var9;
      float var10;
      if (isAmbientMenuModeActive()) {
         var8 = Math.max(12.0F, var1 * 0.032F);
         var9 = L.sw == var1 ? Math.min(L.bgPillX, L.sbX - 10.0F) : var1 - 120.0F;
         var10 = L.sw == var1 ? Math.max(70.0F, L.playerY - 8.0F) : var2 - 70.0F;
      } else {
         var8 = L.sw == var1 ? L.dockX + L.dockW : 12.0F + Math.min(182.0F, Math.max(134.0F, var1 * 0.28F));
         var9 = L.sw == var1 ? L.bgPillX : var1 - 120.0F;
         float var11 = var2 - 86.0F;
         var10 = L.sw == var1 && L.vBarY > 0.0F ? Math.min(var11 - 4.0F, L.vBarY - 6.0F) : var11 - 4.0F;
      }

      float var13 = Math.min(1.0F, var6 + var7);
      if (var13 < 0.998F) {
         drawThemeBackdrop(var0, var1, var2, var3, var4);
      }

      if (var7 > 0.002F) {
         AmbientMusicBackground.render(var0, var1, var2, var3 * var7);
         if (!Gfx.isUltraPerf() && isAmbientSplitModeEnabled()) {
            drawAmbientBokehParticles(var0, var1, var2, var3 * var7);
         }
      }

      if (var13 >= 0.998F && var4 == UiTheme.FOX_GLASS && !Gfx.isUltraPerf()) {
         FoxCollabArt.renderSnowParticles(var0, var1, var2, var3);
         FoxCollabArt.drawFoxCornerTail(var0, var1, var2, var3);
      }

      if (var6 > 0.002F) {
         CodeLyricsBackground.render(var0, var1, var2, var3 * var6, var4, var8, var9, var10);
      }

      if (var5 && !isAmbientSplitViewActive()) {
         float var12 = Math.max(0.0F, 1.0F - var6 - var7 * 0.72F);
         if (var12 > 0.01F) {
            drawWatermark(var0, var1, var2, var4, var12);
         }
      }
   }

   public static void renderNebulaBackground(class_442 var0, class_332 var1) {
      if (var0 != null && var1 != null) {
         Anim.frame();
         tickCodeLyricsFade();
         float var2 = stagger(0L);
         UiTheme var3 = ThemeRenderer.getTheme();
         computeLayout(var0.field_22789, var0.field_22790, true);
         drawActiveTitleBackdrop(var1, var0.field_22789, var0.field_22790, Math.max(0.35F, var2), var3, false);
      }
   }

   public static void drawThemeBackdrop(class_332 var0, int var1, int var2, float var3, UiTheme var4) {
      if (var0 != null && var1 > 0 && var2 > 0) {
         if (var4 == null) {
            var4 = UiTheme.OBSIDIAN_GOLD;
         }

         int var5;
         int var6;
         if (var4 == UiTheme.FOX_GLASS) {
            var5 = -38118;
            var6 = -460036;
         } else if (var4 == UiTheme.RE_GLASS) {
            var5 = 0xFF000000 | ThemeRenderer.getReGlassEffectiveAccentRgb();
            var6 = ThemeRenderer.getAccentSecondary();
         } else if (var4 == UiTheme.OBSIDIAN_GOLD) {
            var5 = -673470;
            var6 = -2846166;
         } else if (var4 == UiTheme.TERMINAL) {
            var5 = -14490264;
            var6 = -15681151;
         } else {
            var5 = -10193781;
            var6 = -7035976;
         }

         int var7 = Col.alpha(var4 == UiTheme.FOX_GLASS ? -16249059 : -16315630, var3);
         int var8 = Col.alpha(Col.lerp(var4 == UiTheme.FOX_GLASS ? -15853782 : -15920094, var5, var4 == UiTheme.FOX_GLASS ? 0.11F : 0.08F), var3);
         var0.method_25296(0, 0, var1, var2, var7, var8);
         boolean var9 = Gfx.isUltraPerf();
         if (!var9) {
            int var10 = Col.alpha(Col.lerp(-1, var6, 0.35F), var3 * 0.085F);
            if (Col.a(var10) >= 4) {
               if (ensureDotGridTex()) {
                  for (short var19 = 0; var19 < var2; var19 += 144) {
                     int var21 = Math.min(144, var2 - var19);

                     for (short var23 = 0; var23 < var1; var23 += 144) {
                        int var14 = Math.min(144, var1 - var23);
                        var0.method_25293(class_10799.field_56883, DOT_GRID_TEX_ID, var23, var19, 0.0F, 0.0F, var14, var21, var14, var21, 144, 144, var10);
                     }
                  }
               } else {
                  byte var11 = 18;

                  for (byte var12 = 9; var12 < var2; var12 += var11) {
                     for (byte var13 = 9; var13 < var1; var13 += var11) {
                        var0.method_25294(var13, var12, var13 + 1, var12 + 1, var10);
                     }
                  }
               }
            }

            float var20 = Math.max(60.0F, var2 * 0.34F);
            float var22 = var1 * 1.24F;
            float var24 = (var1 - var22) * 0.5F;
            float var25 = var2 - var20 * 0.62F;
            float var15 = var22 * 0.46F;
            var0.method_44379(0, Math.max(0, (int)(var2 - var20)), var1, var2);

            try {
               Gfx.blob(var0, var1 * 0.5F, var2 + var20 * 0.12F, var1 * 0.48F, Col.alpha(var5, var3 * 0.16F));
               Gfx.blob(var0, var1 * 0.5F, var2 + var20 * 0.04F, var1 * 0.32F, Col.alpha(var6, var3 * 0.13F));
               Gfx.roundGradient(var0, var24, var25, var22, var20 * 1.4F, var15, Col.alpha(var5, var3 * 0.14F), Col.alpha(var6, 0.0F));
               Gfx.roundOutline(var0, var24, var25, var22, var20 * 1.4F, var15, 1.1F, Col.alpha(var6, var3 * 0.28F));
            } finally {
               var0.method_44380();
            }

            if (var4 == UiTheme.FOX_GLASS) {
               FoxCollabArt.renderSnowParticles(var0, var1, var2, var3);
               FoxCollabArt.drawFoxCornerTail(var0, var1, var2, var3);
            }
         }
      }
   }

   private static boolean ensureDotGridTex() {
      if (dotGridTexReady) {
         return true;
      }

      if (dotGridTexFailed) {
         return false;
      }

      class_310 var0 = class_310.method_1551();
      if (var0 == null) {
         return false;
      }

      class_1060 var1 = var0.method_1531();
      if (var1 == null) {
         return false;
      }

      try {
         class_1011 var2 = new class_1011(144, 144, false);

         for (int var3 = 0; var3 < 144; var3++) {
            boolean var4 = var3 % 18 == 9;

            for (int var5 = 0; var5 < 144; var5++) {
               var2.method_61941(var5, var3, var4 && var5 % 18 == 9 ? -1 : 0);
            }
         }

         class_1043 var7 = new class_1043(() -> "nebula_title_dot_grid", var2);
         var1.method_4616(DOT_GRID_TEX_ID, var7);
         var7.method_4524();
         dotGridTexReady = true;
         return true;
      } catch (Throwable var6) {
         dotGridTexFailed = true;
         return false;
      }
   }

   public static void renderFullDashboard(class_442 var0, class_332 var1, int var2, int var3, float var4) {
      if (var0 != null && var1 != null) {
         Anim.frame();
         tickCodeLyricsFade();
         ensureChannel();
         ensureInputListener(var0);
         refreshVanillaEntries(var0);
         int var5 = var0.field_22789;
         int var6 = var0.field_22790;
         UiTheme var7 = ThemeRenderer.getTheme();
         splitCtxSearchT = Anim.approach(splitCtxSearchT, searchMode && isAmbientSplitViewActive() ? 1.0F : 0.0F, 12.0F);
         computeLayout(var5, var6, true);
         drawActiveTitleBackdrop(var1, var5, var6, 1.0F, var7, true);
         drawBgTogglePill(var1, var2, var3, var7);
         if (isAmbientMusicActive()) {
            drawSplitTogglePill(var1, var2, var3, var7);
         }

         if (isAmbientSplitViewActive()) {
            drawAmbientSplitScreen(var1, var2, var3, var7);
            drawGlassyRightSidebar(var1, var2, var3, var7, true);
         } else if (isAmbientMenuModeActive()) {
            drawBottomLeftPlayer(var1, var2, var3, var7);
            drawGlassyRightSidebar(var1, var2, var3, var7, true);
         } else {
            drawLeftDock(var1, var2, var3, var7, true);
            drawCompactVanillaBar(var1, var2, var3, var7);
            drawRightPlayerAndSearch(var1, var2, var3, var7);
         }

         if (var7 == UiTheme.FOX_GLASS) {
            float var8 = FoxCollabArt.measureCollabBadgeW("Nebula × Ozy");
            if (!isAmbientSplitViewActive() || L.dynPillX > var8 + 22.0F) {
               FoxCollabArt.drawCollabBadge(var1, 12.0F, 10.0F, 15.0F, "Nebula × Ozy", stagger(40L));
            }
         }
      }
   }

   public static void renderPanoramaOverlay(class_442 var0, class_332 var1, int var2, int var3, float var4) {
      if (var0 != null && var1 != null) {
         Anim.frame();
         ensureChannel();
         ensureInputListener(var0);
         int var5 = var0.field_22789;
         int var6 = var0.field_22790;
         UiTheme var7 = ThemeRenderer.getTheme();
         computeLayout(var5, var6, false);
         drawBgTogglePill(var1, var2, var3, var7);
         drawLeftDock(var1, var2, var3, var7, false);
         drawRightPlayerAndSearch(var1, var2, var3, var7);
         if (var7 == UiTheme.FOX_GLASS) {
            FoxCollabArt.drawCollabBadge(var1, 12.0F, 10.0F, 15.0F, "Nebula × Ozy", stagger(40L));
         }
      }
   }

   private static void drawWatermark(class_332 var0, int var1, int var2, UiTheme var3, float var4) {
      float var5 = stagger(0L) * var4;
      if (!(var5 <= 0.01F)) {
         float var6 = (1.0F - stagger(0L)) * 18.0F;
         float var7;
         float var8;
         float var9;
         if (isAmbientMenuModeActive()) {
            float var10 = Math.max(140.0F, L.sbX - 12.0F);
            var7 = Math.min(44.0F, Math.max(20.0F, var10 * 0.088F));
            var8 = var10 * 0.5F;
            var9 = Math.max(28.0F, var2 * 0.34F - var7 * 0.5F) + var6;
         } else {
            var7 = Math.min(46.0F, Math.max(22.0F, var1 * 0.082F));
            var8 = var1 * 0.54F;
            var9 = var2 * 0.42F - var7 * 0.5F + var6;
         }

         String var12 = resolveNebulaFont();
         if (!Gfx.isUltraPerf()) {
            Gfx.textCentered(var0, "NEBULA", var12, var8 + 1.0F, var9 + 1.2F, var7, Col.alpha(ThemeRenderer.getAccent(), var5 * 0.07F));
         }

         Gfx.textCentered(var0, "NEBULA", var12, var8, var9, var7, Col.alpha(ThemeRenderer.getTextPrimary(), var5 * 0.11F));
         float var11 = stagger(80L) * var4;
         if (var11 > 0.01F) {
            Gfx.textCentered(var0, "MOBILE EDITION  •  by EBYmc", Ui.F, var8, var9 + var7 + 5.0F, 6.8F, Col.alpha(ThemeRenderer.getTextMuted(), var11 * 0.34F));
         }
      }
   }

   private static void computeLayout(int var0, int var1, boolean var2) {
      L.sw = var0;
      L.sh = var1;
      String var3 = getBgPillLabel();
      if (!var3.equals(cachedBgLabel)) {
         cachedBgLabel = var3;
         cachedBgPillW = Math.max(62.0F, Gfx.textWidth(var3, Ui.FB, 6.6F) + 16.0F);
      }

      L.bgPillW = cachedBgPillW;
      L.bgPillH = 18.0F;
      L.bgPillX = var0 - 12.0F - L.bgPillW;
      L.bgPillY = 10.0F;
      L.bgPillHitY = L.bgPillY;
      String var4 = isAmbientSplitModeEnabled() ? "Menu Utama" : "Split Lirik";
      if (!var4.equals(cachedSpLabel)) {
         cachedSpLabel = var4;
         cachedSpPillW = Math.max(58.0F, Gfx.textWidth(var4, Ui.FB, 6.4F) + 24.0F);
      }

      L.splitPillW = cachedSpPillW;
      L.splitPillH = 18.0F;
      L.splitPillX = L.bgPillX - 6.0F - L.splitPillW;
      L.splitPillY = 10.0F;
      L.splitPillHitY = L.splitPillY;
      computeAmbientSplitLayout(var0, var1);
      boolean var5 = var2 && isAmbientMenuModeActive();
      L.wasAmbientMenu = var5;
      if (var2 && isAmbientMusicActive()) {
         computeSidebarGeometry(var0, var1, var2);
         if (var5) {
            computeAmbientMenuPlayerLayout(var0, var1);
         }
      } else {
         computeClassicLayout(var0, var1, var2);
      }
   }

   private static void computeSidebarGeometry(int var0, int var1, boolean var2) {
      float var3 = 38.0F;
      float var4 = Math.min(184.0F, Math.max(165.0F, var0 * 0.32F));
      if (var4 > var0 * 0.48F) {
         var4 = Math.max(148.0F, var0 * 0.46F);
      }

      L.sbW = Anim.lerp(var3, var4, sidebarExpandT);
      L.sbX = var0 - 10.0F - L.sbW;
      float var5 = L.bgPillY + L.bgPillH + 7.0F;
      float var6 = 10.0F;
      float var7 = Math.max(140.0F, var1 - var5 - var6);
      int var8 = var2 ? Math.min(5, vanillaEntries.size()) : 0;
      L.vBtnCount = var8;
      boolean var9 = var8 > 0;
      float var10 = 6.0F;
      float var11 = 6.0F;
      float var12 = Math.max(120.0F, var7 - var10 - var11);
      float var13 = var12 < 205.0F ? 1.8F : 2.5F;
      L.sbHdrH = Math.max(18.0F, Math.min(26.0F, var12 * 0.105F));
      L.searchH = Math.max(17.0F, Math.min(22.0F, var12 * 0.085F));
      float var14 = 3.5F;
      float var15 = 4.0F;
      L.sbDivH = var9 ? Math.max(10.0F, Math.min(14.0F, var12 * 0.056F)) : 0.0F;
      float var16 = var9 ? 2.5F : 0.0F;
      byte var17 = 3;
      int var18 = var9 ? var8 - 1 : 0;
      float var19 = L.sbHdrH + var14 + L.searchH + var15 + L.sbDivH + var16 + (var17 + var18) * var13;
      float var20 = Math.max(70.0F, var12 - var19);
      float var21 = var9 ? 1.15F : 1.0F;
      float var22 = 4.0F * var21 + (var9 ? var8 : 0.0F);
      float var23 = var20 / Math.max(1.0F, var22);
      float var24 = Math.min(25.0F, Math.max(13.5F, var23 * var21));
      float var25 = var9 ? Math.min(20.0F, Math.max(12.5F, var23)) : 0.0F;
      float var26 = var19 + 4.0F * var24 + (var9 ? var8 * var25 : 0.0F);
      L.sbH = Math.min(var7, var26 + var10 + var11);
      L.sbY = var5 + Math.max(0.0F, (var7 - L.sbH) * 0.35F);
      L.sbHitY = L.sbY;
      L.sbToggleCx = L.sbX;
      L.sbToggleCy = L.sbY + L.sbH * 0.5F;
      L.sbToggleHitSize = 26.0F;
      L.sbToggleHitX = L.sbToggleCx - L.sbToggleHitSize * 0.5F;
      L.sbToggleHitY = L.sbToggleCy - L.sbToggleHitSize * 0.5F;
      float var27 = 6.0F;
      float var28 = L.sbX + var27;
      float var29 = Math.max(22.0F, L.sbW - var27 * 2.0F);
      float var30 = L.sbY + var10 + L.sbHdrH + var14;
      L.searchX = var28;
      L.searchY = var30;
      L.searchW = var29;
      L.searchHitY = L.searchY;
      L.searchSubmitW = 26.0F;
      L.searchSubmitH = Math.max(12.0F, L.searchH - 5.0F);
      L.searchSubmitX = L.searchX + L.searchW - L.searchSubmitW - 2.5F;
      L.searchSubmitY = L.searchY + (L.searchH - L.searchSubmitH) * 0.5F;
      var30 += L.searchH + var15;

      for (int var31 = 0; var31 < 4; var31++) {
         L.dockBtnX[var31] = var28;
         L.dockBtnY[var31] = var30;
         L.dockBtnW[var31] = var29;
         L.dockBtnH[var31] = var24;
         var30 += var24 + (var31 < 3 ? var13 : 0.0F);
      }

      L.dcW = 22.0F;
      L.dcH = Math.min(13.0F, Math.max(10.5F, var24 - 5.0F));
      L.dcX = L.dockBtnX[3] + L.dockBtnW[3] - L.dcW - 3.0F;
      L.dcHitX = L.dcX;
      L.dcY = L.dockBtnY[3] + (var24 - L.dcH) * 0.5F;
      L.dcHitY = L.dcY;
      if (var9) {
         var30 += 3.5F;
         L.sbDivY = var30;
         var30 += L.sbDivH + var16 - 3.5F;

         for (int var36 = 0; var36 < var8; var36++) {
            NebulaTitleScreenRenderer.VanillaEntry var32 = vanillaEntries.get(var36);
            L.vBtnX[var36] = var28;
            L.vBtnY[var36] = var30;
            L.vBtnW[var36] = var29;
            L.vBtnH[var36] = var25;
            L.vBtnType[var36] = var32.type;
            L.vBtnLabels[var36] = var32.label;
            L.vBtnWidgets[var36] = var32.widget;
            var30 += var25 + var13;
         }
      }
   }

   private static void computeAmbientMenuPlayerLayout(int var0, int var1) {
      L.playerX = Math.max(12.0F, var0 * 0.032F);
      float var2 = Math.max(L.playerX + 132.0F, L.sbX - 20.0F);
      L.playerW = Math.min(220.0F, Math.max(132.0F, Math.min(var0 * 0.36F, var2 - L.playerX)));
      float var3 = 44.0F;
      float var4 = Math.max(114.0F, Math.min(168.0F, var1 - 56.0F));
      float var5 = Math.min(var4, Math.max(114.0F, var1 * 0.45F));
      L.playerH = Anim.lerp(var3, var5, expandT);
      float var6 = Math.max(12.0F, var1 * 0.036F);
      L.playerY = var1 - var6 - L.playerH;
      L.playerHitY = L.playerY;
      computePlayerInnerLayout();
   }

   private static void computeClassicLayout(int var0, int var1, boolean var2) {
      L.playerW = Math.min(224.0F, Math.max(166.0F, var0 * 0.34F));
      L.playerX = Math.max(12.0F, var0 - 60.0F - L.playerW);
      float var3 = 44.0F;
      float var4 = Math.max(114.0F, Math.min(168.0F, var1 - 56.0F));
      float var5 = Math.min(var4, Math.max(114.0F, var1 * 0.45F));
      L.playerH = Anim.lerp(var3, var5, expandT);
      L.playerY = var1 - 12.0F - L.playerH;
      L.playerHitY = L.playerY;
      L.searchH = 22.0F;
      L.searchW = L.playerW;
      L.searchX = L.playerX;
      L.searchY = L.playerY - 6.0F - L.searchH;
      L.searchHitY = L.searchY;
      L.searchSubmitW = 30.0F;
      L.searchSubmitX = L.searchX + L.searchW - L.searchSubmitW - 3.0F;
      L.searchSubmitY = L.searchY + 3.0F;
      L.searchSubmitH = L.searchH - 6.0F;
      computePlayerInnerLayout();
      if (var2) {
         L.dockX = 12.0F;
         float var6 = Math.max(124.0F, L.playerX - L.dockX - 14.0F);
         L.dockW = Math.min(182.0F, Math.min(var6, Math.max(134.0F, var0 * 0.28F)));
         L.cardGap = 5.0F;
         L.vBarH = 22.0F;
         float var7 = 8.0F;
         float var8 = var1 - 24.0F - L.vBarH - var7;
         L.cardH = Math.min(34.0F, Math.max(22.0F, (var8 - 3.0F * L.cardGap) / 4.0F));
         float var9 = 4.0F * L.cardH + 3.0F * L.cardGap + var7 + L.vBarH;
         L.dockY = Math.max(12.0F, (var1 - var9) * 0.5F);
         L.dcW = 28.0F;
         L.dcH = Math.max(16.0F, L.cardH - 8.0F);
         L.dcX = L.dockX + L.dockW - L.dcW - 6.0F;
         L.dcHitX = L.dcX;
         L.dcY = L.dockY + 3.0F * (L.cardH + L.cardGap) + (L.cardH - L.dcH) * 0.5F;
         L.dcHitY = L.dcY;
         L.vBarX = L.dockX;
         L.vBarY = L.dockY + 4.0F * L.cardH + 3.0F * L.cardGap + var7;
         L.vBarW = Math.min(244.0F, Math.max(L.dockW, L.playerX - L.dockX - 10.0F));
         int var10 = Math.min(5, vanillaEntries.size());
         L.vBtnCount = var10;
         if (var10 > 0) {
            float var11 = 4.0F;
            float var12 = (L.vBarW - (var10 - 1) * var11) / var10;

            for (int var13 = 0; var13 < var10; var13++) {
               NebulaTitleScreenRenderer.VanillaEntry var14 = vanillaEntries.get(var13);
               L.vBtnX[var13] = L.vBarX + var13 * (var12 + var11);
               L.vBtnY[var13] = L.vBarY;
               L.vBtnW[var13] = var12;
               L.vBtnH[var13] = L.vBarH;
               L.vBtnType[var13] = var14.type;
               L.vBtnLabels[var13] = var14.label;
               L.vBtnWidgets[var13] = var14.widget;
            }
         }
      } else {
         L.dockX = 10.0F;
         L.dockW = Math.min(126.0F, Math.max(102.0F, var0 * 0.22F));
         L.cardGap = 4.0F;
         L.cardH = 24.0F;
         float var15 = 4.0F * L.cardH + 3.0F * L.cardGap;
         L.dockY = Math.max(10.0F, (var1 - var15) * 0.5F);
         L.dcW = 24.0F;
         L.dcH = 16.0F;
         L.dcX = L.dockX + L.dockW - L.dcW - 4.0F;
         L.dcHitX = L.dcX;
         L.dcY = L.dockY + 3.0F * (L.cardH + L.cardGap) + (L.cardH - L.dcH) * 0.5F;
         L.dcHitY = L.dcY;
         L.vBtnCount = 0;
      }

      for (int var16 = 0; var16 < 4; var16++) {
         L.dockBtnX[var16] = L.dockX;
         L.dockBtnY[var16] = L.dockY + var16 * (L.cardH + L.cardGap);
         L.dockBtnW[var16] = L.dockW;
         L.dockBtnH[var16] = L.cardH;
      }
   }

   private static void computePlayerInnerLayout() {
      L.playBtnSize = 22.0F;
      L.toggleBtnSize = 18.0F;
      L.toggleBtnX = L.playerX + L.playerW - 8.0F - L.toggleBtnSize;
      L.toggleBtnY = L.playerY + 10.0F;
      L.toggleBtnHitY = L.toggleBtnY;
      L.playBtnX = L.toggleBtnX - 5.0F - L.playBtnSize;
      L.playBtnY = L.playerY + 8.0F;
      L.playBtnHitY = L.playBtnY;
      L.trSize = 18.0F;
      L.trY = L.playerY + 42.0F;
      L.trHitY = L.trY;
      float var0 = L.playerX + L.playerW * 0.5F;
      L.trPlayX = var0 - L.trSize * 0.5F;
      L.trPrevX = L.trPlayX - 6.0F - L.trSize;
      L.trNextX = L.trPlayX + L.trSize + 6.0F;
      L.lirikW = 36.0F;
      L.lirikH = 14.0F;
      L.lirikX = L.playerX + L.playerW - 8.0F - L.lirikW;
      L.lirikY = L.playerY + 44.0F;
      L.lirikHitY = L.lirikY;
      L.chTabH = 14.0F;
      L.chTabY = L.playerY + 64.0F;
      L.chTabHitY = L.chTabY;
      L.listX = L.playerX + 8.0F;
      L.listW = L.playerW - 16.0F;
      L.listY = searchMode ? L.chTabY + L.chTabH + 4.0F : L.playerY + 65.0F;
      L.listHitY = L.listY;
      L.listH = Math.max(20.0F, L.playerY + L.playerH - 8.0F - L.listY);
      L.chTabW = (L.listW - 8.0F) / 3.0F;

      for (int var1 = 0; var1 < 3; var1++) {
         L.chTabX[var1] = L.listX + var1 * (L.chTabW + 4.0F);
      }
   }

   private static void drawBgTogglePill(class_332 var0, int var1, int var2, UiTheme var3) {
      float var4 = stagger(40L);
      if (!(var4 <= 0.01F)) {
         float var5 = (1.0F - var4) * -6.0F;
         float var6 = L.bgPillX;
         float var7 = L.bgPillY + var5;
         L.bgPillHitY = var7;
         boolean var8 = isPointInRect(var1, var2, var6, var7, L.bgPillW, L.bgPillH);
         bgToggleHover = Anim.approach(bgToggleHover, var8 ? 1.0F : 0.0F, 14.0F);
         ThemeRenderer.drawPill(var0, var6, var7, L.bgPillW, L.bgPillH, ThemeRenderer.radius(L.bgPillH * 0.5F, 3.0F), false, var8, var4);
         String var9 = getBgPillLabel();
         Gfx.textCentered(
            var0,
            var9,
            Ui.FB,
            var6 + L.bgPillW * 0.5F,
            var7 + (L.bgPillH - 6.6F) * 0.5F - 0.2F,
            6.6F,
            Col.alpha(var8 ? ThemeRenderer.getAccent() : ThemeRenderer.getTextPrimary(), var4)
         );
      }
   }

   private static void drawSplitTogglePill(class_332 var0, int var1, int var2, UiTheme var3) {
      float var4 = stagger(55L);
      if (!(var4 <= 0.01F)) {
         float var5 = (1.0F - var4) * -6.0F;
         float var6 = L.splitPillX;
         float var7 = L.splitPillY + var5;
         L.splitPillHitY = var7;
         boolean var8 = isAmbientSplitModeEnabled();
         boolean var9 = isPointInRect(var1, var2, var6, var7, L.splitPillW, L.splitPillH);
         splitToggleHover = Anim.approach(splitToggleHover, var9 ? 1.0F : 0.0F, 14.0F);
         int var10 = Col.brighten(AmbientMusicBackground.currentPrimary(), 0.28F);
         ThemeRenderer.drawGlassActionPill(
            var0, var6, var7, L.splitPillW, L.splitPillH, ThemeRenderer.radius(L.splitPillH * 0.5F, 3.0F), var8, var9, false, var10, var4
         );
         float var11 = var6 + 7.5F;
         float var12 = var7 + L.splitPillH * 0.5F - 3.2F;
         int var13 = ThemeRenderer.getTextPrimary();
         int var14 = Col.alpha(var8 ? -1 : (var9 ? var10 : var13), var4);
         Gfx.round(var0, var11, var12, 3.2F, 6.4F, 0.8F, var14);
         Gfx.round(var0, var11 + 4.2F, var12, 4.4F, 6.4F, 0.8F, Col.alpha(var14, 0.68F));
         String var15 = var8 ? "Menu Utama" : "Split Lirik";
         float var16 = var11 + 11.5F;
         Gfx.text(
            var0,
            var15,
            Ui.FB,
            var16,
            var7 + (L.splitPillH - 6.3F) * 0.5F - 0.2F,
            6.3F,
            Col.alpha(var8 ? -1 : (var9 ? ThemeRenderer.getAccent() : var13), var4)
         );
      }
   }

   private static void computeAmbientSplitLayout(int var0, int var1) {
      float var2 = Math.max(12.0F, var0 * 0.032F);
      float var3 = 10.0F;
      float var4 = Math.max(36.0F, var3 + 20.0F + 10.0F);
      float var5 = Math.max(12.0F, var1 * 0.036F);
      float var6 = Math.max(180.0F, var0 - var2 - Math.max(var2, 58.0F));
      float var7 = Math.max(140.0F, var1 - var4 - var5);
      float var8 = Math.max(10.0F, var0 * 0.022F);
      L.spLeftX = var2;
      L.spLeftW = Math.min(254.0F, Math.max(122.0F, var6 * 0.385F));
      L.spRightX = L.spLeftX + L.spLeftW + var8;
      float var9 = Math.max(var2, 58.0F);
      L.spRightW = Math.max(124.0F, var0 - var9 - L.spRightX);
      L.spRightY = var4;
      L.spRightH = var7;
      float var10 = Math.max(7.0F, Math.min(12.0F, var7 * 0.038F));
      L.spNpY = var4;
      float var11 = Math.max(52.0F, Math.min(92.0F, var7 * 0.31F));
      float var12 = Math.max(88.0F, Math.min(144.0F, var7 * 0.48F));
      float var13 = Math.max(var11, var7 - 86.0F - var10);
      float var14 = Math.min(var12, var13);
      float var15 = Anim.lerp(var11, var14, splitCtxSearchT);
      L.spNpH = Math.max(86.0F, var7 - var15 - var10);
      L.spCtxY = L.spNpY + L.spNpH + var10;
      L.spCtxH = Math.max(46.0F, var4 + var7 - L.spCtxY);
      if (isAmbientSplitViewActive() && searchMode) {
         float var16 = Math.max(7.5F, L.spLeftW * 0.052F);
         float var17 = L.spCtxY + var16 * 0.65F;
         L.lirikW = 34.0F;
         L.lirikH = 13.0F;
         L.lirikX = L.spLeftX + L.spLeftW - var16 - L.lirikW;
         L.lirikY = var17 - 1.5F;
         L.lirikHitY = L.lirikY;
         L.chTabH = 13.5F;
         L.chTabY = L.lirikY + L.lirikH + 4.0F;
         L.chTabHitY = L.chTabY;
         L.listX = L.spLeftX + var16;
         L.listW = Math.max(40.0F, L.spLeftW - var16 * 2.0F);
         L.chTabW = (L.listW - 6.0F) / 3.0F;

         for (int var18 = 0; var18 < 3; var18++) {
            L.chTabX[var18] = L.listX + var18 * (L.chTabW + 3.0F);
         }

         L.listY = L.chTabY + L.chTabH + 4.0F;
         L.listHitY = L.listY;
         L.listH = Math.max(20.0F, L.spCtxY + L.spCtxH - var16 * 0.6F - L.listY);
      }

      L.dynPillH = 20.0F;
      L.dynPillY = 9.0F;
      float var19 = Math.min(210.0F, Math.max(118.0F, var0 * 0.34F));
      float var20 = L.splitPillX - 8.0F;
      float var21 = Math.max(48.0F, var20 - var0 * 0.5F);
      L.dynPillW = Math.min(var19, var21 * 2.0F);
      L.dynPillX = (var0 - L.dynPillW) * 0.5F;
      if (L.dynPillX + L.dynPillW > var20) {
         L.dynPillX = Math.max(10.0F, var20 - L.dynPillW);
         L.dynPillW = Math.max(80.0F, var20 - L.dynPillX);
      }

      L.spLyrViewX = L.spRightX + 4.0F;
      L.spLyrViewY = L.spRightY + 26.0F;
      L.spLyrViewW = Math.max(100.0F, L.spRightW - 8.0F);
      L.spLyrViewH = Math.max(60.0F, L.spRightH - 30.0F);
   }

   private static void drawAmbientBokehParticles(class_332 var0, int var1, int var2, float var3) {
      if (!(var3 <= 0.01F)) {
         int var4 = Col.brighten(AmbientMusicBackground.currentPrimary(), 0.25F);
         int var5 = Col.brighten(AmbientMusicBackground.currentSecondary(), 0.22F);
         double var6 = Anim.seconds();
         float var8 = Math.min((float)var1, (float)var2);
         var0.method_44379(0, 0, var1, var2);

         try {
            for (int var9 = 0; var9 < 15; var9++) {
               float var10 = Anim.hash01(101L + var9 * 17L);
               float var11 = Anim.hash01(307L + var9 * 31L);
               float var12 = Anim.hash01(503L + var9 * 43L);
               float var13 = 0.14F + Anim.hash01(709L + var9 * 59L) * 0.24F;
               float var14 = Anim.hash01(911L + var9 * 73L) * 6.28318F;
               float var15 = var1 * (0.04F + 0.92F * var10) + (float)Math.sin(var6 * var13 + var14) * (var1 * 0.045F);
               float var16 = var2 * (0.06F + 0.88F * var11) + (float)Math.cos(var6 * (var13 * 0.85F) + var14 * 1.3F) * (var2 * 0.055F);
               float var17 = var8 * (0.032F + var12 * 0.068F);
               float var18 = 0.65F + 0.35F * (float)Math.sin(var6 * (0.6F + var12 * 0.7F) + var14);
               int var19 = Col.lerp(var4, var5, var9 % 5 * 0.25F);
               Gfx.blob(var0, var15, var16, var17 * 1.35F, Col.alpha(var19, var3 * 0.11F * var18));
               Gfx.circle(var0, var15, var16, var17 * 0.36F, Col.alpha(Col.brighten(var19, 0.35F), var3 * 0.065F * var18));
            }
         } finally {
            var0.method_44380();
         }
      }
   }

   private static void drawAmbientSplitScreen(class_332 var0, int var1, int var2, UiTheme var3) {
      float var4 = stagger(60L);
      if (!(var4 <= 0.01F)) {
         MediaManager var5 = MediaManager.get();
         Track var6 = var5.track();
         long var7 = Math.max(0L, var5.position());
         Lyrics var9 = var5.lyrics();
         List var10 = var9 != null ? var9.lines : null;
         EtherealLyricSync.SyncState var11 = var10 != null && !var10.isEmpty() && var7 >= 0L ? var9.syncStateAt(var7) : null;
         int var12 = var11 != null ? var11.activeLineIdx() : -1;
         int var13 = var11 != null ? var11.focusLineIdx() : -1;
         Lyrics.Line var14 = var12 >= 0 && var10 != null && var12 < var10.size()
            ? (Lyrics.Line)var10.get(var12)
            : (var13 >= 0 && var10 != null && var13 < var10.size() ? (Lyrics.Line)var10.get(var13) : null);
         String var15 = var14 != null ? Lyrics.show(var14.text) : "";
         if (var15 == null) {
            var15 = "";
         }

         String var16 = extractMainKeyword(var15);
         if (var16.isEmpty() && var6 != null && var6.title != null && !var6.title.isEmpty()) {
            var16 = extractMainKeyword(var6.title);
         }

         long var17 = var5.songSeq();
         if (var17 != lastSplitSongSeq) {
            lastSplitSongSeq = var17;
            lastSplitLineIdx = -999;
            lastSplitKeyword = "";
            ctxAnimT = 0.0F;
            pillEqPulse = 1.0F;
            splitScrollOffset = 0.0F;
         }

         int var19 = var12 >= 0 ? var12 : var13;
         if (var19 != lastSplitLineIdx) {
            lastSplitLineIdx = var19;
            ctxAnimT = 0.0F;
            if (!var16.isEmpty() && !var16.equalsIgnoreCase(lastSplitKeyword)) {
               lastSplitKeyword = var16;
               pillEqPulse = 1.0F;
            }
         }

         ctxAnimT = Math.min(1.0F, ctxAnimT + Anim.dt() / 0.34F);
         pillEqPulse = Anim.approach(pillEqPulse, 0.0F, 5.2F);
         int var20 = Col.brighten(AmbientMusicBackground.currentPrimary(), 0.28F);
         int var21 = Col.brighten(AmbientMusicBackground.currentSecondary(), 0.25F);
         drawTopDynamicPill(var0, var6, var20, var4);
         drawSplitNowPlayingCard(var0, var1, var2, var3, var5, var6, var7, var20, var4);
         drawSplitDynamicContextCard(var0, var1, var2, var3, var5, var6, var9, var14, var12 >= 0 ? var12 : var13, var15, var16, var7, var20, var21, var4);
         drawSplitKineticLyrics(var0, var1, var2, var5, var9, var11, var16, var7, var20, var21, var4);
      }
   }

   private static void drawTopDynamicPill(class_332 var0, Track var1, int var2, float var3) {
      float var4 = L.dynPillX;
      float var5 = L.dynPillY - (1.0F - var3) * 8.0F;
      float var6 = L.dynPillW;
      float var7 = L.dynPillH;
      float var8 = var7 * 0.5F;
      float var9 = pillEqPulse * 8.0F;
      float var10 = var4 - var9 * 0.5F;
      float var11 = var6 + var9;
      Gfx.round(var0, var10, var5, var11, var7, var8, Col.alpha(-905574127, var3));
      Gfx.roundOutline(var0, var10, var5, var11, var7, var8, 0.75F, Col.alpha(Col.lerp(1191182335, var2, 0.32F + pillEqPulse * 0.45F), var3));
      float var12 = var7 - 6.0F;
      float var13 = var10 + 4.0F;
      float var14 = var5 + 3.0F;
      if (CoverArt.ready()) {
         CoverArt.draw(var0, var13, var14, var12, var3);
         Gfx.roundOutline(var0, var13, var14, var12, var12, 3.0F, 0.5F, Col.alpha(1442840575, var3));
      } else if (ThemeRenderer.isFoxGlass()) {
         FoxCollabArt.drawSleepingFoxCover(var0, var13, var14, var12, 3.5F, var3, var1 != null && var1.playing);
      } else {
         Gfx.round(var0, var13, var14, var12, var12, 3.5F, Col.alpha(687865855, var3));
         Icons.draw(var0, "music", var13 + var12 * 0.5F, var14 + var12 * 0.5F, 7.2F, Col.alpha(var2, var3));
      }

      float var15 = 1.6F;
      float var16 = 1.6F + pillEqPulse * 0.85F;
      float var17 = 4.0F * var16 + 3.0F * var15;
      float var18 = var10 + var11 - var17 - 6.5F;
      boolean var19 = var1 != null && var1.playing;
      double var20 = Anim.seconds();
      float var22 = var7 - 8.5F;

      for (int var23 = 0; var23 < 4; var23++) {
         float var24 = var19 ? 0.35F + 0.65F * (0.5F + 0.5F * (float)Math.sin(var20 * (5.2 + var23 * 1.4) + var23 * 1.3)) : 0.24F;
         float var25 = Math.max(2.6F, var22 * Math.min(1.0F, var24 + pillEqPulse * 0.35F));
         float var26 = var18 + var23 * (var16 + var15);
         float var27 = var5 + (var7 - var25) * 0.5F;
         int var28 = Col.lerp(-1, var2, 0.35F + pillEqPulse * 0.65F);
         Gfx.round(var0, var26, var27, var16, var25, var16 * 0.5F, Col.alpha(var28, var3 * 0.92F));
      }

      String var29 = var1 != null && var1.title != null && !var1.title.isEmpty() ? var1.title : "Ambient Music";
      float var30 = var13 + var12 + 5.5F;
      float var31 = Math.max(24.0F, var18 - var30 - 5.0F);
      String var32 = Gfx.ellipsize(var29, Ui.FB, 6.4F, var31);
      Gfx.text(var0, var32, Ui.FB, var30, var5 + (var7 - 6.4F) * 0.5F - 0.2F, 6.4F, Col.alpha(-460036, var3));
   }

   private static void drawSplitNowPlayingCard(class_332 var0, int var1, int var2, UiTheme var3, MediaManager var4, Track var5, long var6, int var8, float var9) {
      float var10 = L.spLeftX;
      float var11 = L.spNpY + (1.0F - var9) * 10.0F;
      float var12 = L.spLeftW;
      float var13 = L.spNpH;
      float var14 = 14.0F;
      ThemeRenderer.drawReGlassPanel(var0, var10, var11, var12, var13, var14, var9 * 0.96F);
      Gfx.round(var0, var10 + 1.0F, var11 + 1.0F, var12 - 2.0F, var13 - 2.0F, var14 - 1.0F, Col.alpha(671418385, var9));
      if (var3 == UiTheme.FOX_GLASS) {
         FoxCollabArt.drawFoxPanelEars(var0, var10, var11, var12, var9 * 0.96F);
      }

      float var15 = Math.max(9.0F, var12 * 0.062F);
      boolean var16 = var5 != null && var5.playing;
      boolean var17 = var4.isBuffering();
      float var18 = var11 + var15 * 0.78F;
      float var19 = var10 + var15 + 2.8F;
      float var20 = var18 + 3.3F;
      if (var16 && !Gfx.isUltraPerf()) {
         Gfx.blob(var0, var19, var20, 6.0F, Col.alpha(var8, var9 * 0.48F));
      }

      Gfx.circle(var0, var19, var20, 2.3F, Col.alpha(var8, var9));
      Gfx.text(var0, "Now playing", Ui.FB, var19 + 6.5F, var18, 6.2F, Col.alpha(-1906448, var9));
      float var21 = Math.max(15.0F, Math.min(22.0F, var13 * 0.13F));
      float var22 = var11 + var13 - var15 * 0.8F - var21;
      float var23 = var22 - 19.0F;
      float var24 = var23 - 26.0F;
      float var25 = var18 + 12.0F;
      float var26 = var24 - var25 - 7.0F;
      float var27 = Math.max(30.0F, var12 - var15 * 2.0F);
      String var28 = var5 != null && var5.title != null && !var5.title.isEmpty() ? var5.title : "Tidak ada lagu";
      String var29;
      if (var5 != null) {
         if (var17) {
            String var30 = var4.connectingSource();
            var29 = var30 != null && !var30.isEmpty() ? "Memuat " + var30 + "..." : "Buffering...";
         } else {
            var29 = var5.artist != null && !var5.artist.isEmpty() ? var5.artist : (var5.sourceApp != null ? var5.sourceApp : "Sedang diputar");
         }
      } else {
         var29 = "Putar musik dari Spotify / Hub";
      }

      long var57 = var5 != null ? Math.max(0L, var5.durationMs) : 0L;
      if (var26 >= 34.0F) {
         float var32 = Math.min(var26, var27 * 0.84F);
         float var33 = var10 + (var12 - var32) * 0.5F;
         float var34 = var25 + Math.max(0.0F, (var26 - var32) * 0.45F);
         if (!Gfx.isUltraPerf() && CoverArt.ready()) {
            Gfx.shadow(var0, var33, var34, var32, var32, 10.0F, 8.0F, Col.alpha(-16777216, var9 * 0.45F));
         }

         if (CoverArt.ready()) {
            CoverArt.draw(var0, var33, var34, var32, var9);
         } else if (var3 == UiTheme.FOX_GLASS) {
            FoxCollabArt.drawSleepingFoxCover(var0, var33, var34, var32, 8.0F, var9, var16);
         } else {
            Gfx.roundGradient(var0, var33, var34, var32, var32, 9.0F, Col.alpha(1142827323, var9), Col.alpha(1427052330, var9));
            Icons.draw(var0, "music", var33 + var32 * 0.5F, var34 + var32 * 0.5F, Math.max(14.0F, var32 * 0.34F), Col.alpha(var8, var9));
         }

         Gfx.roundOutline(var0, var33, var34, var32, var32, 8.0F, 0.8F, Col.alpha(1291845631, var9));
         String var35 = var57 > 0L ? Gfx.formatTime(var57) : (var16 ? "LIVE" : "--:--");
         float var36 = Math.max(24.0F, Gfx.textWidth(var35, Ui.FB, 5.4F) + 8.0F);
         float var37 = 11.5F;
         float var38 = var33 + var32 - var36 - 4.0F;
         float var39 = var34 + var32 - var37 - 4.0F;
         Gfx.round(var0, var38, var39, var36, var37, 3.5F, Col.alpha(-1107032307, var9));
         Gfx.roundOutline(var0, var38, var39, var36, var37, 3.5F, 0.5F, Col.alpha(1157627903, var9));
         Gfx.textCentered(var0, var35, Ui.FB, var38 + var36 * 0.5F, var39 + (var37 - 5.4F) * 0.5F - 0.1F, 5.4F, Col.alpha(-460036, var9));
         float var40 = var12 - var15 * 2.0F;
         Gfx.text(var0, Gfx.ellipsize(var28, Ui.FB, 8.4F, var40), Ui.FB, var10 + var15, var24, 8.4F, Col.alpha(-1, var9));
         Gfx.text(var0, Gfx.ellipsize(var29, Ui.F, 6.4F, var40), Ui.F, var10 + var15, var24 + 11.5F, 6.4F, Col.alpha(var17 ? var8 : -3089688, var9));
      } else {
         float var58 = var18 + 10.5F;
         float var60 = Math.max(20.0F, var23 - var58 - 4.0F);
         float var62 = Math.max(20.0F, Math.min(34.0F, var60));
         float var64 = var10 + var15;
         float var66 = var58 + Math.max(0.0F, (var60 - var62) * 0.5F);
         if (CoverArt.ready()) {
            CoverArt.draw(var0, var64, var66, var62, var9);
         } else if (var3 == UiTheme.FOX_GLASS) {
            FoxCollabArt.drawSleepingFoxCover(var0, var64, var66, var62, 5.5F, var9, var16);
         } else {
            Gfx.roundGradient(var0, var64, var66, var62, var62, 6.0F, Col.alpha(1142827323, var9), Col.alpha(1427052330, var9));
            Icons.draw(var0, "music", var64 + var62 * 0.5F, var66 + var62 * 0.5F, Math.max(9.0F, var62 * 0.42F), Col.alpha(var8, var9));
         }

         Gfx.roundOutline(var0, var64, var66, var62, var62, 5.5F, 0.7F, Col.alpha(1291845631, var9));
         float var68 = var64 + var62 + 7.0F;
         float var70 = Math.max(24.0F, var10 + var12 - var15 - var68);
         float var74 = var66 + var62 * 0.5F;
         Gfx.text(var0, Gfx.ellipsize(var28, Ui.FB, 7.6F, var70), Ui.FB, var68, var74 - 9.2F, 7.6F, Col.alpha(-1, var9));
         Gfx.text(var0, Gfx.ellipsize(var29, Ui.F, 6.0F, var70), Ui.F, var68, var74 + 1.2F, 6.0F, Col.alpha(var17 ? var8 : -3089688, var9));
      }

      float var59 = var10 + var15;
      float var61 = var12 - var15 * 2.0F;
      float var63 = var23 + 2.0F;
      float var65 = 2.6F;
      L.spProgX = var59;
      L.spProgY = var63 - 4.0F;
      L.spProgW = var61;
      L.spProgH = 11.0F;
      boolean var67 = isPointInRect(var1, var2, L.spProgX, L.spProgY, L.spProgW, L.spProgH) || spProgDragActive;
      float var69 = 0.0F;
      if (spProgDragActive) {
         var69 = spProgPreviewFrac;
      } else if (var57 > 0L) {
         var69 = Anim.clamp01((float)var6 / (float)var57);
      }

      Gfx.round(var0, var59, var63, var61, var65, var65 * 0.5F, Col.alpha(922746879, var9));
      if (var57 > 0L && var69 > 0.004F) {
         float var72 = Math.max(var65, var61 * var69);
         Gfx.round(var0, var59, var63, var72, var65, var65 * 0.5F, Col.alpha(Col.lerp(-1, var8, 0.55F), var9));
         if (var67) {
            Gfx.circle(var0, var59 + var72, var63 + var65 * 0.5F, 3.2F, Col.alpha(-1, var9));
         }
      } else if (var17) {
         float var71 = 0.5F + 0.5F * (float)Math.sin(Anim.seconds() * 4.5);
         float var75 = var61 * 0.3F;
         Gfx.round(var0, var59 + (var61 - var75) * var71, var63, var75, var65, var65 * 0.5F, Col.alpha(var8, var9 * 0.85F));
      }

      long var73 = spProgDragActive && var57 > 0L ? (long)(spProgPreviewFrac * (float)var57) : var6;
      String var76 = Gfx.formatTime(Math.max(0L, var73));
      String var41 = var57 > 0L ? "-" + Gfx.formatTime(Math.max(0L, var57 - var73)) : "--:--";
      Gfx.text(var0, var76, Ui.F, var59, var63 + 5.5F, 5.6F, Col.alpha(-3418655, var9));
      float var42 = Gfx.textWidth(var41, Ui.F, 5.6F);
      Gfx.text(var0, var41, Ui.F, var59 + var61 - var42, var63 + 5.5F, 5.6F, Col.alpha(-3418655, var9));
      L.spCtrlY = var22;
      L.spCtrlSize = var21;
      float var43 = var12 - var15 * 2.0F;
      float var44 = var21 + 3.0F;
      float var45 = (var43 - var21 * 5.0F) / 4.0F;

      for (int var46 = 0; var46 < 5; var46++) {
         L.spCtrlX[var46] = var10 + var15 + var46 * (var21 + var45);
      }

      boolean var77 = isSplitShuffleActive();
      int var47 = var4.repeat();

      for (int var48 = 0; var48 < 5; var48++) {
         float var49 = L.spCtrlX[var48];
         float var50 = var22;
         float var51 = var48 == 2 ? var44 : var21;
         if (var48 == 2) {
            var49 -= 1.5F;
            var50 -= 1.5F;
         }

         boolean var52 = isPointInRect(var1, var2, var49, var50, var51, var51);
         spCtrlHover[var48] = Anim.approach(spCtrlHover[var48], var52 ? 1.0F : 0.0F, 14.0F);
         float var53 = var49 + var51 * 0.5F;
         float var54 = var50 + var51 * 0.5F;
         if (var48 == 2) {
            int var55 = !var16 && !var52 ? -654311425 : -1;
            Gfx.round(var0, var49, var50, var51, var51, var51 * 0.5F, Col.alpha(var55, var9));
            if (!Gfx.isUltraPerf() && var52) {
               Gfx.blob(var0, var53, var54, var51 * 0.72F, Col.alpha(var8, var9 * 0.25F));
            }

            Icons.draw(var0, var16 ? "pause" : "play", var53 + (var16 ? 0.0F : 0.6F), var54, var51 * 0.44F, Col.alpha(-16117990, var9));
         } else {
            boolean var78 = var48 == 0 && var77 || var48 == 4 && var47 != 0;
            if (var52 || var78) {
               Gfx.round(var0, var49, var50, var51, var51, var51 * 0.5F, Col.alpha(var78 ? Col.alpha(var8, 0.28F) : 654311423, var9));
            }

            int var56 = Col.alpha(var78 ? var8 : (var52 ? -1 : -1906448), var9);
            if (var48 == 0) {
               drawShuffleIcon2D(var0, var53, var54, var51 * 0.46F, var56);
            } else if (var48 == 1) {
               Icons.draw(var0, "prev", var53, var54, var51 * 0.46F, var56);
            } else if (var48 == 3) {
               Icons.draw(var0, "next", var53, var54, var51 * 0.46F, var56);
            } else {
               Icons.draw(var0, var47 == 1 ? "repeat_one" : "repeat", var53, var54, var51 * 0.46F, var56);
            }

            if (var78) {
               Gfx.circle(var0, var53, var50 + var51 - 1.5F, 1.1F, Col.alpha(var8, var9));
            }
         }
      }
   }

   private static void drawShuffleIcon2D(class_332 var0, float var1, float var2, float var3, int var4) {
      float var5 = var3 * 0.44F;
      float var6 = var3 * 0.54F;
      Gfx.line(var0, var1 - var6, var2 + var5 * 0.65F, var1 + var6 * 0.85F, var2 - var5 * 0.65F, 1.1F, var4);
      Gfx.line(var0, var1 - var6, var2 - var5 * 0.65F, var1 + var6 * 0.85F, var2 + var5 * 0.65F, 1.1F, var4);
      Gfx.line(var0, var1 + var6 * 0.45F, var2 - var5 * 0.65F, var1 + var6 * 0.9F, var2 - var5 * 0.65F, 1.0F, var4);
      Gfx.line(var0, var1 + var6 * 0.9F, var2 - var5 * 0.65F, var1 + var6 * 0.9F, var2 - var5 * 0.15F, 1.0F, var4);
      Gfx.line(var0, var1 + var6 * 0.45F, var2 + var5 * 0.65F, var1 + var6 * 0.9F, var2 + var5 * 0.65F, 1.0F, var4);
      Gfx.line(var0, var1 + var6 * 0.9F, var2 + var5 * 0.65F, var1 + var6 * 0.9F, var2 + var5 * 0.15F, 1.0F, var4);
   }

   private static void drawSplitDynamicContextCard(
      class_332 var0,
      int var1,
      int var2,
      UiTheme var3,
      MediaManager var4,
      Track var5,
      Lyrics var6,
      Lyrics.Line var7,
      int var8,
      String var9,
      String var10,
      long var11,
      int var13,
      int var14,
      float var15
   ) {
      float var16 = (1.0F - var15) * 12.0F;
      float var17 = L.spLeftX;
      float var18 = L.spCtxY + var16;
      float var19 = L.spLeftW;
      float var20 = L.spCtxH;
      float var21 = 14.0F;
      ThemeRenderer.drawReGlassPanel(var0, var17, var18, var19, var20, var21, var15 * 0.95F);
      Gfx.round(var0, var17 + 1.0F, var18 + 1.0F, var19 - 2.0F, var20 - 2.0F, var21 - 1.0F, Col.alpha(671418385, var15));
      if (searchMode) {
         drawSplitSearchCardBody(var0, var1, var2, var3, var5, var13, var15, var16, var17, var18, var19, var20);
      } else {
         float var22 = Anim.easeOutCubic(ctxAnimT);
         float var23 = (1.0F - var22) * 6.0F;
         float var24 = var15 * (0.25F + 0.75F * var22);
         float var25 = Math.max(8.5F, var19 * 0.058F);
         boolean var26 = var7 != null && !var9.isEmpty();
         boolean var27 = var26 && isClimaxSection(var6, var8, var9);
         float var28 = 0.0F;
         if (var26) {
            long var29 = Math.max(200L, var7.end - var7.start);
            var28 = Anim.clamp01((float)(var11 - var7.start) / (float)var29);
         }

         var0.method_44379((int)var17, (int)var18, (int)(var17 + var19), (int)(var18 + var20));

         try {
            float var53 = var18 + var25 * 0.72F + var23 * 0.5F;
            float var30 = var17 + var25 + 3.8F;
            float var31 = var53 + 3.2F;
            drawSparkle2D(var0, var30, var31, 3.6F, Col.alpha(var13, var24));
            String var32 = !var26 ? (var5 == null ? "Standby" : "Menunggu") : (var27 ? "Chorus Ring" : "Live Sync");
            float var33 = Gfx.textWidth(var32, Ui.F, 5.5F);
            Gfx.text(var0, var32, Ui.F, var17 + var19 - var25 - var33, var53 + 0.5F, 5.5F, Col.alpha(-7035976, var24));
            String var34 = !var10.isEmpty() ? var10 : (var26 ? "Lirik" : "Musik");
            float var35 = Math.max(24.0F, var17 + var19 - var25 - var33 - (var30 + 7.5F) - 6.0F);
            Gfx.text(var0, Gfx.ellipsize(var34, Ui.FB, 6.6F, var35), Ui.FB, var30 + 7.5F, var53, 6.6F, Col.alpha(var13, var24));
            float var36 = var53 + 11.5F;
            float var37 = Math.max(18.0F, var18 + var20 - var25 * 0.65F - var36);
            float var38 = Math.min(28.0F, var37 - 2.0F);
            float var39 = var17 + var25 + var38 * 0.5F;
            float var40 = var36 + var37 * 0.5F + var23 * 0.4F;
            if (var27) {
               drawCircularProgressRing2D(var0, var39, var40, var38 * 0.44F, var28, var13, var14, var24);
            } else {
               drawDynamicVectorSymbol2D(var0, var39, var40, var38 * 0.44F, var5 != null && var5.playing, var13, var14, var24);
            }

            float var41 = var17 + var25 + var38 + 8.0F;
            float var42 = Math.max(30.0F, var17 + var19 - var25 - var41);
            String var43 = var26 ? var9 : (var5 != null ? "Menyelaraskan baris lirik..." : "Putar lagu untuk lirik dinamis");
            List var44 = Ui.wrap(var43, Ui.F, 6.1F, var42);
            int var45 = Math.max(1, Math.min(2, (int)(var37 / 8.5F)));
            float var46 = Math.min(var44.size(), var45) * 8.5F;
            float var47 = var36 + Math.max(0.0F, (var37 - var46) * 0.5F) + var23 * 0.4F;

            for (int var48 = 0; var48 < var45 && var48 < var44.size(); var48++) {
               String var49 = (String)var44.get(var48);
               if (var48 == var45 - 1 && var44.size() > var45) {
                  var49 = Gfx.ellipsize(var49 + " ...", Ui.F, 6.1F, var42);
               }

               Gfx.text(var0, var49, Ui.F, var41, var47 + var48 * 8.5F, 6.1F, Col.alpha(var26 ? -920071 : -7035976, var24));
            }
         } finally {
            var0.method_44380();
         }
      }
   }

   private static void drawSplitSearchCardBody(
      class_332 var0, int var1, int var2, UiTheme var3, Track var4, int var5, float var6, float var7, float var8, float var9, float var10, float var11
   ) {
      L.lirikHitY = L.lirikY + var7;
      L.chTabHitY = L.chTabY + var7;
      L.listHitY = L.listY + var7;
      float var12 = Math.max(7.5F, var10 * 0.052F);
      float var13 = var9 + var12 * 0.65F;
      float var14 = var8 + var12 + 4.0F;
      float var15 = var13 + 4.2F;
      Gfx.roundOutline(var0, var14 - 2.6F, var15 - 2.6F, 5.2F, 5.2F, 2.6F, 1.05F, Col.alpha(var5, var6));
      Gfx.line(var0, var14 + 1.8F, var15 + 1.8F, var14 + 3.6F, var15 + 3.6F, 1.1F, Col.alpha(var5, var6));
      String var16 = searchText == null ? "" : searchText.trim();
      String var17 = var16.isEmpty() ? "Hasil Pencarian" : "Cari: " + var16;
      float var18 = Math.max(24.0F, L.lirikX - (var14 + 7.5F) - 6.0F);
      Gfx.text(var0, Gfx.ellipsize(var17, Ui.FB, 6.3F, var18), Ui.FB, var14 + 7.5F, var13 + 1.2F, 6.3F, Col.alpha(-460036, var6));
      boolean var19 = isPointInRect(var1, var2, L.lirikX, L.lirikHitY, L.lirikW, L.lirikH);
      lirikBtnHover = Anim.approach(lirikBtnHover, var19 ? 1.0F : 0.0F, 14.0F);
      ThemeRenderer.drawGlassActionPill(var0, L.lirikX, L.lirikHitY, L.lirikW, L.lirikH, L.lirikH * 0.5F, false, var19, false, var5, var6);
      Gfx.textCentered(
         var0, "Lirik", Ui.FB, L.lirikX + L.lirikW * 0.5F, L.lirikHitY + (L.lirikH - 5.4F) * 0.5F - 0.1F, 5.4F, Col.alpha(var19 ? var5 : -1906448, var6)
      );
      float var20 = L.chTabW;
      float var21 = L.chTabHitY;

      for (int var22 = 0; var22 < 3; var22++) {
         float var23 = L.chTabX[var22];
         boolean var24 = CHANNELS[var22] == activeChannel;
         boolean var25 = isPointInRect(var1, var2, var23, var21, var20, L.chTabH);
         ThemeRenderer.drawGlassActionPill(var0, var23, var21, var20, L.chTabH, L.chTabH * 0.5F, var24, var25, false, var5, var6);
         Gfx.textCentered(
            var0,
            CHANNEL_LABELS[var22],
            Ui.FB,
            var23 + var20 * 0.5F,
            var21 + (L.chTabH - 5.4F) * 0.5F - 0.1F,
            5.4F,
            Col.alpha(var24 ? -1 : (var25 ? var5 : -1906448), var6)
         );
      }

      float var48 = L.listX;
      float var49 = L.listHitY;
      float var50 = L.listW;
      float var51 = L.listH;
      if (!(var51 < 14.0F)) {
         Gfx.round(var0, var48, var49, var50, var51, 7.5F, Col.alpha(772147732, var6));
         Gfx.roundOutline(var0, var48, var49, var50, var51, 7.5F, 0.55F, Col.alpha(654311423, var6));
         List var26 = NativeMusicHub.tracks(activeChannel);
         boolean var27 = NativeMusicHub.loading();
         float var28 = 22.0F;
         float var29 = 24.0F;
         float var30 = Math.max(0.0F, var26.size() * var29 - var51 + 4.0F);
         searchScroll = Math.max(0.0F, Math.min(var30, searchScroll));
         HubThumbCache.beginFrame();
         var0.method_44379((int)var48, (int)var49, (int)(var48 + var50), (int)(var49 + var51));

         try {
            if (var27 && var26.isEmpty()) {
               Gfx.textCentered(var0, "Mencari musik...", Ui.F, var48 + var50 * 0.5F, var49 + (var51 - 6.2F) * 0.5F, 6.2F, Col.alpha(var5, var6));
               return;
            }

            if (!var26.isEmpty()) {
               int var52 = Math.max(0, (int)Math.floor(searchScroll / var29) - 1);
               int var53 = Math.min(var26.size() - 1, (int)Math.ceil((searchScroll + var51) / var29) + 1);
               boolean var33 = !listDragMoved && isPointInRect(var1, var2, L.listX, L.listHitY, L.listW, L.listH);

               for (int var34 = var52; var34 <= var53; var34++) {
                  NativeAudioPlayer.NativeTrack var35 = (NativeAudioPlayer.NativeTrack)var26.get(var34);
                  float var36 = var49 + 2.0F + var34 * var29 - searchScroll;
                  if (!(var36 + var28 < var49) && !(var36 > var49 + var51)) {
                     boolean var37 = var4 != null
                        && var35.title != null
                        && var35.title.equals(var4.title)
                        && (var35.artist == null || var4.artist == null || var35.artist.equals(var4.artist));
                     boolean var38 = var33 && isPointInRect(var1, var2, var48 + 2.0F, var36, var50 - 4.0F, var28);
                     ThemeRenderer.drawGlassRowCard(var0, var48 + 2.0F, var36, var50 - 4.0F, var28, 5.5F, var37, var38, var5, var6);
                     float var39 = 16.0F;
                     float var40 = var48 + 5.0F;
                     float var41 = var36 + (var28 - var39) * 0.5F;
                     if (var35.coverUrl != null && !var35.coverUrl.isEmpty()) {
                        HubThumbCache.drawOrRequest(var0, var35.coverUrl, var40, var41, var39, var6);
                     } else {
                        Gfx.round(var0, var40, var41, var39, var39, 3.0F, Col.alpha(687865855, var6));
                        Icons.draw(var0, "music", var40 + var39 * 0.5F, var41 + var39 * 0.5F, 7.5F, Col.alpha(var5, var6));
                     }

                     float var42 = var40 + var39 + 5.0F;
                     float var43 = Math.max(20.0F, var50 - (var42 - var48) - 7.0F);
                     int var44 = var37 ? var5 : (var38 ? -1 : -920071);
                     Gfx.text(var0, Gfx.ellipsize(var35.title, Ui.FB, 6.2F, var43), Ui.FB, var42, var36 + 3.5F, 6.2F, Col.alpha(var44, var6));
                     Gfx.text(var0, Gfx.ellipsize(var35.artist, Ui.F, 5.3F, var43), Ui.F, var42, var36 + 12.2F, 5.3F, Col.alpha(-7035976, var6));
                  }
               }

               if (var30 > 1.0F) {
                  float var54 = Math.max(8.0F, var51 - 8.0F);
                  float var55 = Math.max(8.0F, var54 * (var51 / (var51 + var30)));
                  float var56 = var49 + 4.0F + (var54 - var55) * (searchScroll / var30);
                  Gfx.round(var0, var48 + var50 - 3.0F, var56, 1.6F, var55, 0.8F, Col.alpha(1392508927, var6));
               }

               return;
            }

            String var31 = NativeMusicHub.status();
            String var32 = var31 != null && !var31.isEmpty() ? var31 : "Tidak ada hasil";
            Gfx.textCentered(
               var0,
               Gfx.ellipsize(var32, Ui.F, 6.0F, var50 - 12.0F),
               Ui.F,
               var48 + var50 * 0.5F,
               var49 + (var51 - 6.0F) * 0.5F,
               6.0F,
               Col.alpha(-7035976, var6)
            );
         } finally {
            var0.method_44380();
         }
      }
   }

   private static void drawCircularProgressRing2D(class_332 var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7) {
      byte var8 = 24;
      float var9 = 2.0F;
      int var10 = Col.alpha(922746879, var7);

      for (int var11 = 0; var11 < var8; var11++) {
         double var12 = (-Math.PI / 2) + (Math.PI * 2) * var11 / var8;
         double var14 = (-Math.PI / 2) + (Math.PI * 2) * (var11 + 1) / var8;
         Gfx.line(
            var0,
            var1 + (float)Math.cos(var12) * var3,
            var2 + (float)Math.sin(var12) * var3,
            var1 + (float)Math.cos(var14) * var3,
            var2 + (float)Math.sin(var14) * var3,
            var9,
            var10
         );
      }

      int var18 = Math.max(1, Math.round(var8 * Anim.clamp01(var4)));

      for (int var19 = 0; var19 < var18; var19++) {
         double var13 = (-Math.PI / 2) + (Math.PI * 2) * var19 / var8;
         double var15 = (-Math.PI / 2) + (Math.PI * 2) * (var19 + 1) / var8;
         int var17 = Col.alpha(Col.lerp(var5, var6, (float)var19 / var8), var7);
         Gfx.line(
            var0,
            var1 + (float)Math.cos(var13) * var3,
            var2 + (float)Math.sin(var13) * var3,
            var1 + (float)Math.cos(var15) * var3,
            var2 + (float)Math.sin(var15) * var3,
            var9 + 0.35F,
            var17
         );
      }

      String var20 = Math.round(Anim.clamp01(var4) * 100.0F) + "%";
      Gfx.textCentered(var0, var20, Ui.FB, var1, var2 - 2.6F, 5.2F, Col.alpha(-1, var7));
   }

   private static void drawDynamicVectorSymbol2D(class_332 var0, float var1, float var2, float var3, boolean var4, int var5, int var6, float var7) {
      Gfx.circle(var0, var1, var2, var3 * 1.05F, Col.alpha(520093695, var7));
      double var8 = Anim.seconds();
      float var10 = Math.max(2.6F, var3 * 0.42F);

      for (int var11 = -1; var11 <= 1; var11++) {
         float var12 = var4 ? 0.45F + 0.55F * (0.5F + 0.5F * (float)Math.sin(var8 * 4.6 + var11 * 1.25)) : 0.45F;
         float var13 = Math.max(2.0F, var3 * 0.62F * var12);
         float var14 = var1 + var11 * var10;
         int var15 = Col.alpha(var11 == 0 ? -1 : Col.lerp(var5, var6, var11 < 0 ? 0.0F : 1.0F), var7);
         Gfx.line(var0, var14, var2 - var13, var14, var2 + var13, 1.9F, var15);
      }
   }

   private static void drawSparkle2D(class_332 var0, float var1, float var2, float var3, int var4) {
      if (Col.a(var4) >= 4) {
         Gfx.line(var0, var1 - var3, var2, var1 + var3, var2, 0.9F, var4);
         Gfx.line(var0, var1, var2 - var3, var1, var2 + var3, 0.9F, var4);
         Gfx.circle(var0, var1, var2, Math.max(0.8F, var3 * 0.28F), var4);
      }
   }

   private static void drawSplitKineticLyrics(
      class_332 var0,
      int var1,
      int var2,
      MediaManager var3,
      Lyrics var4,
      EtherealLyricSync.SyncState var5,
      String var6,
      long var7,
      int var9,
      int var10,
      float var11
   ) {
      float var12 = L.spRightX;
      float var13 = L.spRightY + (1.0F - var11) * 10.0F;
      float var14 = L.spRightW;
      float var15 = L.spRightH;
      float var16 = var12 + 4.0F;
      float var17 = var13 + 3.0F;
      Gfx.text(var0, "Lyrics", Ui.FB, var16, var17, 10.5F, Col.alpha(-1, var11));
      float var18 = Gfx.textWidth("Lyrics", Ui.FB, 10.5F);
      float var19 = var16 + var18 + 7.0F;
      float var20 = var17 + 0.8F;
      float var21 = 24.0F;
      float var22 = 10.0F;
      Gfx.round(var0, var19, var20, var21, var22, 2.5F, Col.alpha(Col.alpha(var9, 0.28F), var11));
      Gfx.roundOutline(var0, var19, var20, var21, var22, 2.5F, 0.65F, Col.alpha(var9, var11 * 0.9F));
      Gfx.textCentered(var0, "LIVE", Ui.FB, var19 + var21 * 0.5F, var20 + (var22 - 5.4F) * 0.5F - 0.1F, 5.4F, Col.alpha(-1, var11));
      float var23 = L.spLyrViewX;
      float var24 = L.spLyrViewY;
      float var25 = L.spLyrViewW;
      float var26 = L.spLyrViewH;
      splitLineHitCount = 0;
      var0.method_44379((int)var23, (int)var24, (int)(var23 + var25), (int)(var24 + var26));

      try {
         if (var4 == null || var4.lines == null || var4.lines.isEmpty()) {
            String var55 = var3.track() == null ? "Putar musik untuk menampilkan Kinetic Lyrics" : "Menunggu sinkronisasi lirik...";
            Gfx.text(var0, Gfx.ellipsize(var55, Ui.F, 9.0F, var25 - 12.0F), Ui.F, var23 + 4.0F, var24 + var26 * 0.42F, 9.0F, Col.alpha(-1906448, var11 * 0.55F));
            return;
         }

         List var27 = var4.lines;
         int var28 = var5 != null ? var5.activeLineIdx() : -1;
         int var29 = var5 != null ? var5.focusLineIdx() : 0;
         int var30 = var29 >= 0 ? var29 : 0;
         if (var30 >= var27.size()) {
            var30 = var27.size() - 1;
         }

         int var31 = Math.max(0, var30 - 1);
         int var32 = Math.min(var27.size() - 1, var30 + 2);
         String var33 = resolveNebulaFont();
         float var34 = Math.max(12.5F, Math.min(18.5F, var25 * 0.068F));
         float var35 = Math.max(9.2F, var34 * 0.64F);
         float var36 = Math.max(10.0F, var26 * 0.055F);
         float var37 = Anim.easeOutCubic(ctxAnimT);
         float var38 = (1.0F - var37) * 14.0F;
         float var39 = var24 + Math.max(10.0F, var26 * 0.12F) + var38;
         float var40 = Math.max(60.0F, var25 - 12.0F);
         EtherealSweepRenderer.SweepPalette var41 = EtherealSweepRenderer.resolvePalette(true);
         if (var5 != null && var5.showWaitDots()) {
            EtherealSweepRenderer.drawWaitDots2D(var0, var23 + 18.0F, var39 + 5.0F, 2.5F, 8.8F, var5.waitProgress(var7), var11, var41, true);
            var39 += 18.0F;
         }

         for (int var42 = var31; var42 <= var32; var42++) {
            Lyrics.Line var43 = (Lyrics.Line)var27.get(var42);
            boolean var44 = var42 == var28;
            float var45;
            if (var42 < var30) {
               var45 = var11 * 0.25F;
            } else if (var44) {
               var45 = var11;
            } else if (var42 != var30 + 1 && (var28 >= 0 || var42 != var30)) {
               var45 = var11 * 0.26F;
            } else {
               var45 = var11 * 0.42F;
            }

            float var46 = var39;
            if (var44) {
               var39 = drawKineticSweptLine(var0, var4, var43, var33, var23 + 4.0F, var39, var40, var34, var7, var41, var45);
            } else {
               String var47 = Lyrics.show(var43.text);
               if (var47 == null || var47.isEmpty()) {
                  var47 = "♪";
               }

               List var48 = Ui.wrap(var47, var33, var35, var40);
               float var49 = var35 * 1.25F;
               int var50 = Math.min(var48.size(), 2);

               for (int var51 = 0; var51 < var50; var51++) {
                  if (var39 + var35 > var24 && var39 < var24 + var26) {
                     Gfx.text(var0, (String)var48.get(var51), var33, var23 + 4.0F, var39, var35, Col.alpha(-1, var45));
                  }

                  var39 += var49;
               }
            }

            if (splitLineHitCount < 12) {
               splitLineHitY0[splitLineHitCount] = var46 - 3.0F;
               splitLineHitY1[splitLineHitCount] = var39 + 3.0F;
               splitLineStartMs[splitLineHitCount] = var43.start;
               splitLineHitCount++;
            }

            var39 += var36;
         }
      } finally {
         var0.method_44380();
      }
   }

   private static float drawKineticSweptLine(
      class_332 var0,
      Lyrics var1,
      Lyrics.Line var2,
      String var3,
      float var4,
      float var5,
      float var6,
      float var7,
      long var8,
      EtherealSweepRenderer.SweepPalette var10,
      float var11
   ) {
      EtherealLyricSync.WordTimeline var12 = var1.timelineAt(var2.index);
      String var13 = var12 != null && !var12.text.isEmpty() ? var12.text : var2.text;
      if (var13 == null || var13.isEmpty()) {
         var13 = "♪";
      }

      List var14 = EtherealSweepRenderer.wrapAlignedRows(var13, var3, var7, var6);
      float var15 = var7 * 1.28F;
      int var16 = Math.max(1, var13.length());
      boolean var17 = var12 != null && Fonts.isRtl(var12.text);
      boolean var18 = !Gfx.isUltraPerf();

      for (int var19 = 0; var19 < var14.size(); var19++) {
         EtherealSweepRenderer.AlignedRow var20 = (EtherealSweepRenderer.AlignedRow)var14.get(var19);
         EtherealSweepRenderer.drawSweptRow2D(var0, var20.text(), var12, var20.offset(), var16, var8, var3, var4, var5, var7, var10, var11, var18, true, var17);
         var5 += var15;
      }

      return var5;
   }

   private static String extractMainKeyword(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String[] var1 = var0.trim().split("\\s+");
         String var2 = "";
         int var3 = -1;

         for (String var7 : var1) {
            String var8 = var7.replaceAll("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$", "");
            if (var8.length() >= 2) {
               String var9 = var8.toLowerCase(Locale.ROOT);
               int var10 = var8.length();
               if (isStopWord(var9)) {
                  var10 = Math.max(1, var10 - 5);
               }

               if (var10 > var3) {
                  var3 = var10;
                  var2 = var8;
               }
            }
         }

         return var2;
      } else {
         return "";
      }
   }

   private static boolean isStopWord(String var0) {
      return "the".equals(var0)
         || "and".equals(var0)
         || "for".equals(var0)
         || "you".equals(var0)
         || "that".equals(var0)
         || "this".equals(var0)
         || "with".equals(var0)
         || "from".equals(var0)
         || "your".equals(var0)
         || "when".equals(var0)
         || "what".equals(var0)
         || "will".equals(var0)
         || "have".equals(var0)
         || "are".equals(var0)
         || "was".equals(var0)
         || "dan".equals(var0)
         || "yang".equals(var0)
         || "untuk".equals(var0)
         || "dari".equals(var0)
         || "ini".equals(var0)
         || "itu".equals(var0)
         || "aku".equals(var0)
         || "kau".equals(var0)
         || "kamu".equals(var0)
         || "kita".equals(var0)
         || "akan".equals(var0)
         || "tak".equals(var0);
   }

   private static boolean isLyricKeyword(String var0, String var1) {
      if (var0 != null && !var0.isEmpty()) {
         String var2 = var0.replaceAll("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$", "");
         if (var2.length() < 3) {
            return false;
         } else {
            return var1 != null && !var1.isEmpty() && var2.equalsIgnoreCase(var1) ? true : var2.length() >= 7 && !isStopWord(var2.toLowerCase(Locale.ROOT));
         }
      } else {
         return false;
      }
   }

   private static boolean isClimaxSection(Lyrics var0, int var1, String var2) {
      if (var2 == null || !var2.contains("!") && var2.length() < 38) {
         if (var0 != null && var0.lines != null && var1 >= 0 && var1 < var0.lines.size()) {
            String var3 = var2 == null ? "" : var2.trim().toLowerCase(Locale.ROOT);
            if (var3.length() >= 8) {
               int var4 = 0;

               for (Lyrics.Line var6 : var0.lines) {
                  if (var6.text != null && var6.text.trim().equalsIgnoreCase(var3)) {
                     if (++var4 >= 2) {
                        return true;
                     }
                  }
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   private static boolean isSplitShuffleActive() {
      return NativeAudioPlayer.get().isActive() ? NativeAudioPlayer.get().shuffle() : SpotifyWeb.shuffle();
   }

   private static void toggleSplitShuffle() {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().toggleShuffle();
      } else {
         SpotifyWeb.toggleShuffle(null);
      }
   }

   private static int getMcIndicatorColor(int var0) {
      switch (var0) {
         case 0:
            return -13315175;
         case 1:
            return -13058568;
         case 2:
            return -278748;
         case 3:
            return -5796870;
         case 4:
            return -495247;
         default:
            return -7035976;
      }
   }

   private static String getMcFullLabel(int var0, String var1) {
      switch (var0) {
         case 0:
            return "Singleplayer";
         case 1:
            return "Multiplayer";
         case 2:
            return "Mods";
         case 3:
            return "Options";
         case 4:
            return "Quit";
         default:
            return var1 != null ? var1 : "";
      }
   }

   private static String getShortBgTag() {
      if (!useNebulaBackground) {
         return "BG: Panorama";
      } else {
         NebulaConfig.CodeLyricsBgMode var0 = getCodeLyricsMode();
         if (var0 == NebulaConfig.CodeLyricsBgMode.AUTO) {
            return "BG: Auto";
         } else if (var0 == NebulaConfig.CodeLyricsBgMode.ALWAYS) {
            return "BG: Code";
         } else {
            return var0 == NebulaConfig.CodeLyricsBgMode.AMBIENT_MUSIC ? "BG: Ambient" : "BG: Nebula";
         }
      }
   }

   private static void drawGlassyRightSidebar(class_332 var0, int var1, int var2, UiTheme var3, boolean var4) {
      float var5 = stagger(60L);
      if (!(var5 <= 0.01F)) {
         sidebarExpandT = Anim.approach(sidebarExpandT, sidebarExpanded ? 1.0F : 0.0F, 13.0F);
         float var6 = (1.0F - var5) * 14.0F;
         float var7 = L.sbX + var6;
         float var8 = L.sbY;
         float var9 = L.sbW;
         float var10 = L.sbH;
         float var11 = Math.min(16.0F, var9 * 0.44F);
         L.sbHitY = var8;
         int var12 = ThemeRenderer.getAccent();
         int var13 = ThemeRenderer.getTextPrimary();
         int var14 = ThemeRenderer.getTextMuted();
         int var15 = ThemeRenderer.getBorder();
         boolean var16 = ThemeRenderer.isGlassTheme() && ThemeRenderer.isReGlassLight();
         ThemeRenderer.drawReGlassPanel(var0, var7, var8, var9, var10, var11, var5 * 0.96F);
         float var17 = isAmbientSplitViewActive() ? Anim.lerp(0.26F, 0.72F, sidebarExpandT) : 0.28F;
         Gfx.round(
            var0,
            var7 + 0.8F,
            var8 + 0.8F,
            var9 - 1.6F,
            var10 - 1.6F,
            Math.max(2.0F, var11 - 0.8F),
            Col.alpha(ThemeRenderer.isGlassTheme() ? ThemeRenderer.getPanelBg() : -16381420, var5 * var17)
         );
         Gfx.roundOutline(var0, var7, var8, var9, var10, var11, 0.8F, Col.alpha(var15, var5));
         if (var3 == UiTheme.FOX_GLASS) {
            FoxCollabArt.drawFoxPanelEars(var0, var7, var8, var9, var5 * 0.94F);
         }

         float var18 = Anim.clamp01((sidebarExpandT - 0.25F) / 0.65F);
         boolean var19 = sidebarExpandT < 0.28F;
         float var20 = -1.0F;
         float var21 = 18.0F;
         String var22 = null;
         int var23 = var12;
         var0.method_44379((int)var7, (int)var8, (int)(var7 + var9), (int)(var8 + var10));

         try {
            float var24 = var8 + 6.0F;
            float var25 = Math.min(14.0F, L.sbHdrH - 4.0F);
            float var26 = var19 ? var7 + var9 * 0.5F : var7 + 15.0F;
            float var27 = var24 + L.sbHdrH * 0.5F;
            Gfx.circle(var0, var26, var27, var25 * 0.56F, Col.alpha(var12, var5 * 0.2F));
            Icons.draw(var0, "music", var26, var27, var25 * 0.68F, Col.alpha(var12, var5));
            if (var18 > 0.02F) {
               float var28 = var7 + 27.0F;
               float var29 = Math.max(20.0F, var7 + var9 - var28 - 8.0F);
               Gfx.text(var0, Gfx.ellipsize("Nebula", Ui.FB, 7.6F, var29), Ui.FB, var28, var24 + 1.5F, 7.6F, Col.alpha(var13, var5 * var18));
               if (L.sbHdrH >= 20.0F) {
                  Gfx.text(var0, Gfx.ellipsize("v1.6 Mobile", Ui.F, 5.4F, var29), Ui.F, var28, var24 + 11.2F, 5.4F, Col.alpha(var14, var5 * var18));
               }
            }

            float var69 = L.searchX + var6;
            float var71 = L.searchY;
            float var30 = L.searchW;
            float var31 = L.searchH;
            L.searchHitY = var71;
            L.searchSubmitX = var69 + var30 - L.searchSubmitW - 2.5F;
            L.searchSubmitY = var71 + (var31 - L.searchSubmitH) * 0.5F;
            boolean var32 = isPointInRect(var1, var2, var69, var71, var30, var31);
            searchHover = Anim.approach(searchHover, !var32 && !searchFocused ? 0.0F : 1.0F, 14.0F);
            float var33 = Math.min(var31 * 0.5F, 9.0F);
            Gfx.round(var0, var69, var71, var30, var31, var33, Col.alpha(searchFocused ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getInputBg(), var5));
            int var34 = searchFocused ? var12 : (var32 ? ThemeRenderer.getBorderHover() : var15);
            Gfx.roundOutline(var0, var69, var71, var30, var31, var33, searchFocused ? 0.9F : 0.6F, Col.alpha(var34, var5));
            float var35 = var19 ? var69 + var30 * 0.5F - 0.8F : var69 + 10.5F;
            float var36 = var71 + var31 * 0.5F - 0.6F;
            int var37 = Col.alpha(!searchFocused && !var32 ? var13 : var12, var5);
            Gfx.roundOutline(var0, var35 - 2.8F, var36 - 2.8F, 5.6F, 5.6F, 2.8F, 1.1F, var37);
            Gfx.line(var0, var35 + 1.9F, var36 + 1.9F, var35 + 4.0F, var36 + 4.0F, 1.15F, var37);
            if (var19 && var32) {
               var20 = var71;
               var21 = var31;
               var22 = "Cari Musik";
               var23 = var12;
            }

            if (var18 > 0.02F) {
               float var38 = L.searchSubmitW;
               float var39 = L.searchSubmitX;
               float var40 = L.searchSubmitY;
               float var41 = L.searchSubmitH;
               boolean var42 = isPointInRect(var1, var2, var39, var40, var38, var41);
               ThemeRenderer.drawPill(var0, var39, var40, var38, var41, var41 * 0.5F, !searchText.isEmpty(), var42, var5 * var18);
               Gfx.textCentered(
                  var0,
                  "Cari",
                  Ui.FB,
                  var39 + var38 * 0.5F,
                  var40 + (var41 - 5.4F) * 0.5F - 0.1F,
                  5.4F,
                  Col.alpha(!searchText.isEmpty() ? ThemeRenderer.getOnAccentText() : var13, var5 * var18)
               );
               float var43 = var69 + 18.5F;
               float var44 = Math.max(16.0F, var39 - var43 - 3.0F);
               boolean var45 = searchText.isEmpty();
               String var46 = var45 ? "Cari musik..." : searchText;
               float var47 = Gfx.textWidth(var46, Ui.F, 6.2F);
               float var48 = var45 ? 0.0F : Math.max(0.0F, var47 - var44 + 3.0F);
               var0.method_44379((int)var43, (int)var71, (int)(var39 - 2.0F), (int)(var71 + var31));

               try {
                  Gfx.text(var0, var46, Ui.F, var43 - var48, var71 + (var31 - 6.2F) * 0.5F - 0.2F, 6.2F, Col.alpha(var45 ? var14 : var13, var5 * var18));
                  if (searchFocused && System.currentTimeMillis() / 500L % 2L == 0L) {
                     float var49 = var43 - var48 + (var45 ? 0.0F : var47) + 0.8F;
                     Gfx.rect(var0, var49, var71 + 4.5F, 0.9F, var31 - 9.0F, Col.alpha(var12, var5 * var18));
                  }
               } finally {
                  var0.method_44380();
               }
            }

            for (int var74 = 0; var74 < 4; var74++) {
               float var76 = L.dockBtnX[var74] + var6;
               float var78 = L.dockBtnY[var74];
               float var80 = L.dockBtnW[var74];
               float var82 = L.dockBtnH[var74];
               L.dockBtnX[var74] = var76;
               if (var74 == 3) {
                  L.dcHitX = L.dcX + var6;
                  L.dcHitY = L.dcY;
               }

               boolean var84 = var74 == 3 && !var19 && var18 > 0.3F && isPointInRect(var1, var2, L.dcHitX, L.dcHitY, L.dcW, L.dcH);
               boolean var86 = !var84 && isPointInRect(var1, var2, var76, var78, var80, var82);
               dockHover[var74] = Anim.approach(dockHover[var74], var86 ? 1.0F : 0.0F, 14.0F);
               float var88 = Math.min(8.0F, var82 * 0.45F);
               if (dockHover[var74] > 0.02F) {
                  Gfx.round(
                     var0, var76, var78, var80, var82, var88, Col.alpha(Col.lerp(ThemeRenderer.getSurfaceHoverBg(), var12, 0.26F), var5 * dockHover[var74])
                  );
                  Gfx.roundOutline(var0, var76, var78, var80, var82, var88, 0.6F, Col.alpha(var12, var5 * dockHover[var74] * 0.55F));
               }

               float var90 = Anim.lerp(var76 + var80 * 0.5F, var76 + 11.5F, sidebarExpandT);
               float var92 = var78 + var82 * 0.5F;
               float var94 = Math.min(10.0F, var82 * 0.54F);
               int var96 = Col.alpha(var86 ? var12 : var13, var5);
               Icons.draw(var0, DOCK_ICONS[var74], var90, var92, var94, var96);
               if (var19 && var86) {
                  var20 = var78;
                  var21 = var82;
                  var22 = var74 == 3 ? "Themes (" + getShortBgTag() + ")" : DOCK_TITLES[var74];
                  var23 = var12;
               }

               if (var18 > 0.02F) {
                  float var50 = var76 + 22.0F;
                  float var51 = var74 == 3 ? Math.max(18.0F, L.dcHitX - var50 - 4.0F) : Math.max(18.0F, var76 + var80 - var50 - 5.0F);
                  if (var74 == 3 && var82 >= 20.0F) {
                     Gfx.text(
                        var0,
                        Gfx.ellipsize(DOCK_TITLES[var74], Ui.FB, 6.7F, var51),
                        Ui.FB,
                        var50,
                        var78 + 2.6F,
                        6.7F,
                        Col.alpha(var86 ? var12 : var13, var5 * var18)
                     );
                     String var100 = getShortBgTag() + " • " + var3.displayName;
                     Gfx.text(var0, Gfx.ellipsize(var100, Ui.F, 5.1F, var51), Ui.F, var50, var78 + 11.8F, 5.1F, Col.alpha(var12, var5 * var18 * 0.92F));
                  } else if (var74 == 3) {
                     String var52 = DOCK_TITLES[var74] + " (" + getShortBgTag() + ")";
                     Gfx.text(
                        var0,
                        Gfx.ellipsize(var52, Ui.FB, 6.5F, var51),
                        Ui.FB,
                        var50,
                        var78 + (var82 - 6.5F) * 0.5F - 0.2F,
                        6.5F,
                        Col.alpha(var86 ? var12 : var13, var5 * var18)
                     );
                  } else {
                     Gfx.text(
                        var0,
                        Gfx.ellipsize(DOCK_TITLES[var74], Ui.FB, 6.8F, var51),
                        Ui.FB,
                        var50,
                        var78 + (var82 - 6.8F) * 0.5F - 0.2F,
                        6.8F,
                        Col.alpha(var86 ? var12 : var13, var5 * var18)
                     );
                  }

                  if (var74 == 3) {
                     discordHover = Anim.approach(discordHover, var84 ? 1.0F : 0.0F, 14.0F);
                     ThemeRenderer.drawPill(var0, L.dcHitX, L.dcY, L.dcW, L.dcH, L.dcH * 0.5F, false, var84, var5 * var18);
                     Gfx.textCentered(
                        var0, "DC", Ui.FB, L.dcHitX + L.dcW * 0.5F, L.dcY + (L.dcH - 5.2F) * 0.5F - 0.1F, 5.2F, Col.alpha(var84 ? var12 : var14, var5 * var18)
                     );
                  }
               }
            }

            int var75 = var4 ? Math.min(5, L.vBtnCount) : 0;
            if (var75 > 0) {
               float var77 = var7 + 8.0F;
               float var79 = Math.max(10.0F, var9 - 16.0F);
               Gfx.rect(var0, var77, L.sbDivY, var79, 0.6F, Col.alpha(ThemeRenderer.getDividerColor(), var5));
               if (var18 > 0.02F) {
                  Gfx.text(var0, "MINECRAFT", Ui.FB, var7 + 9.0F, L.sbDivY + 3.0F, 5.0F, Col.alpha(var14, var5 * var18 * 0.88F));
               }

               for (int var81 = 0; var81 < var75; var81++) {
                  float var83 = L.vBtnX[var81] + var6;
                  float var85 = L.vBtnY[var81];
                  float var87 = L.vBtnW[var81];
                  float var89 = L.vBtnH[var81];
                  L.vBtnX[var81] = var83;
                  class_339 var91 = L.vBtnWidgets[var81];
                  boolean var93 = var91 == null || var91.field_22763;
                  boolean var95 = var93 && isPointInRect(var1, var2, var83, var85, var87, var89);
                  vanillaHover[var81] = Anim.approach(vanillaHover[var81], var95 ? 1.0F : 0.0F, 14.0F);
                  int var97 = getMcIndicatorColor(L.vBtnType[var81]);
                  String var98 = getMcFullLabel(L.vBtnType[var81], L.vBtnLabels[var81]);
                  float var99 = Math.min(7.5F, var89 * 0.45F);
                  if (vanillaHover[var81] > 0.02F) {
                     Gfx.round(
                        var0,
                        var83,
                        var85,
                        var87,
                        var89,
                        var99,
                        Col.alpha(Col.lerp(ThemeRenderer.getSurfaceHoverBg(), var97, 0.24F), var5 * vanillaHover[var81])
                     );
                     Gfx.roundOutline(var0, var83, var85, var87, var89, var99, 0.55F, Col.alpha(var97, var5 * vanillaHover[var81] * 0.5F));
                  }

                  float var101 = Anim.lerp(var83 + var87 * 0.5F, var83 + 11.0F, sidebarExpandT);
                  float var53 = var85 + var89 * 0.5F;
                  float var54 = var19 ? 3.0F : 2.3F;
                  if (var95 && !Gfx.isUltraPerf()) {
                     Gfx.blob(var0, var101, var53, var54 * 2.2F, Col.alpha(var97, var5 * 0.42F));
                  }

                  if (var19) {
                     Gfx.roundOutline(
                        var0, var101 - 5.2F, var53 - 5.2F, 10.4F, 10.4F, 3.2F, 0.65F, Col.alpha(var95 ? var97 : var15, var5 * (var93 ? 1.0F : 0.45F))
                     );
                  }

                  Gfx.circle(var0, var101, var53, var54, Col.alpha(var93 ? var97 : var14, var5));
                  if (var19 && var95) {
                     var20 = var85;
                     var21 = var89;
                     var22 = var98;
                     var23 = var97;
                  }

                  if (var18 > 0.02F) {
                     float var55 = var83 + 20.0F;
                     float var56 = Math.max(18.0F, var83 + var87 - var55 - 5.0F);
                     int var57 = !var93 ? var14 : (var95 ? (var16 ? Col.darken(var97, 0.22F) : Col.brighten(var97, 0.25F)) : var13);
                     Gfx.text(
                        var0,
                        Gfx.ellipsize(var98, Ui.FB, 6.4F, var56),
                        Ui.FB,
                        var55,
                        var85 + (var89 - 6.4F) * 0.5F - 0.2F,
                        6.4F,
                        Col.alpha(var57, var5 * var18)
                     );
                  }
               }
            }
         } finally {
            var0.method_44380();
         }

         float var65 = var7;
         float var66 = L.sbToggleCy;
         float var67 = 9.5F;
         L.sbToggleCx = var65;
         L.sbToggleHitX = var65 - L.sbToggleHitSize * 0.5F;
         L.sbToggleHitY = var66 - L.sbToggleHitSize * 0.5F;
         boolean var68 = isPointInRect(var1, var2, L.sbToggleHitX, L.sbToggleHitY, L.sbToggleHitSize, L.sbToggleHitSize);
         sidebarToggleHover = Anim.approach(sidebarToggleHover, var68 ? 1.0F : 0.0F, 14.0F);
         if (var19 && !var68 && var22 != null) {
            drawSidebarTooltip(var0, var7, var20, var21, var22, var23, var5);
         }

         Gfx.round(
            var0,
            var65 - var67,
            var66 - var67,
            var67 * 2.0F,
            var67 * 2.0F,
            var67,
            Col.alpha(var68 ? ThemeRenderer.getCardBgHover() : ThemeRenderer.getPanelBg(), var5 * 0.94F)
         );
         Gfx.roundOutline(var0, var65 - var67, var66 - var67, var67 * 2.0F, var67 * 2.0F, var67, 0.85F, Col.alpha(var68 ? var12 : var15, var5));
         int var70 = Col.alpha(var68 ? var12 : var13, var5);
         float var72 = 2.6F;
         float var73 = 3.6F;
         if (sidebarExpanded) {
            Gfx.line(var0, var65 - var72 * 0.45F, var66 - var73, var65 + var72 * 0.65F, var66, 1.35F, var70);
            Gfx.line(var0, var65 + var72 * 0.65F, var66, var65 - var72 * 0.45F, var66 + var73, 1.35F, var70);
         } else {
            Gfx.line(var0, var65 + var72 * 0.45F, var66 - var73, var65 - var72 * 0.65F, var66, 1.35F, var70);
            Gfx.line(var0, var65 - var72 * 0.65F, var66, var65 + var72 * 0.45F, var66 + var73, 1.35F, var70);
         }
      }
   }

   private static void drawSidebarTooltip(class_332 var0, float var1, float var2, float var3, String var4, int var5, float var6) {
      float var7 = Math.max(46.0F, Gfx.textWidth(var4, Ui.FB, 6.2F) + 14.0F);
      float var8 = 16.0F;
      float var9 = Math.max(6.0F, var1 - 15.0F - var7);
      float var10 = var2 + (var3 - var8) * 0.5F;
      Gfx.round(var0, var9, var10, var7, var8, 6.0F, Col.alpha(ThemeRenderer.getPanelBg(), var6 * 0.95F));
      Gfx.roundOutline(var0, var9, var10, var7, var8, 6.0F, 0.75F, Col.alpha(Col.lerp(ThemeRenderer.getBorder(), var5, 0.45F), var6));
      Gfx.textCentered(var0, var4, Ui.FB, var9 + var7 * 0.5F, var10 + (var8 - 6.2F) * 0.5F - 0.2F, 6.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var6));
   }

   private static void drawBottomLeftPlayer(class_332 var0, int var1, int var2, UiTheme var3) {
      float var4 = stagger(120L);
      if (!(var4 <= 0.01F)) {
         boolean var5 = isPointInRect(var1, var2, L.playerX, L.playerHitY, L.playerW, L.playerH);
         if (!var5) {
            hoverSuppressed = false;
         }

         boolean var6 = pinExpanded || searchMode || !hoverSuppressed && var5;
         expandT = Anim.approach(expandT, var6 ? 1.0F : 0.0F, 12.0F);
         float var7 = (1.0F - var4) * 12.0F;
         L.playerHitY = L.playerY + var7;
         L.playBtnHitY = L.playBtnY + var7;
         L.toggleBtnHitY = L.toggleBtnY + var7;
         L.trHitY = L.trY + var7;
         L.lirikHitY = L.lirikY + var7;
         L.chTabHitY = L.chTabY + var7;
         L.listHitY = L.listY + var7;
         drawMusicPlayerCard(var0, var1, var2, var3, var4, var7);
      }
   }

   private static void drawLeftDock(class_332 var0, int var1, int var2, UiTheme var3, boolean var4) {
      for (int var5 = 0; var5 < 4; var5++) {
         float var6 = stagger(60L + var5 * 45L);
         if (!(var6 <= 0.01F)) {
            float var7 = (1.0F - var6) * -12.0F;
            float var8 = L.dockX + var7;
            float var9 = L.dockY + var5 * (L.cardH + L.cardGap);
            L.dockBtnX[var5] = var8;
            L.dockBtnY[var5] = var9;
            L.dockBtnW[var5] = L.dockW;
            L.dockBtnH[var5] = L.cardH;
            if (var5 == 3) {
               L.dcHitX = L.dcX + var7;
               L.dcHitY = L.dcY;
            }

            boolean var10 = var5 == 3 && isPointInRect(var1, var2, L.dcHitX, L.dcY, L.dcW, L.dcH);
            boolean var11 = !var10 && isPointInRect(var1, var2, var8, var9, L.dockW, L.cardH);
            dockHover[var5] = Anim.approach(dockHover[var5], var11 ? 1.0F : 0.0F, 14.0F);
            int var12 = ThemeRenderer.getAccent();
            int var13 = ThemeRenderer.getTextPrimary();
            int var14 = ThemeRenderer.getTextMuted();
            float var15 = ThemeRenderer.radius(10.0F, 3.0F);
            ThemeRenderer.drawCard(var0, var8, var9, L.dockW, L.cardH, var15, var11, var6);
            if (dockHover[var5] > 0.02F) {
               float var16 = Math.max(8.0F, (L.cardH - 10.0F) * dockHover[var5]);
               Gfx.round(var0, var8 + 2.0F, var9 + (L.cardH - var16) * 0.5F, 2.2F, var16, 1.1F, Col.alpha(var12, var6 * dockHover[var5]));
            }

            float var24 = var4 ? 11.0F : 9.0F;
            float var17 = var8 + 15.0F;
            float var18 = var9 + L.cardH * 0.5F;
            int var19 = Col.alpha(var11 ? var12 : var13, var6);
            Icons.draw(var0, DOCK_ICONS[var5], var17, var18, var24, var19);
            float var20 = var8 + 27.0F;
            float var21 = var5 == 3 ? L.dcHitX - var20 - 4.0F : var8 + L.dockW - var20 - 8.0F;
            String var22 = Gfx.ellipsize(DOCK_TITLES[var5], Ui.FB, var4 ? 7.8F : 6.9F, var21);
            if (var4 && L.cardH >= 27.0F) {
               String var25 = var5 == 3 ? "Tema: " + var3.displayName : DOCK_SUBS[var5];
               Gfx.text(var0, var22, Ui.FB, var20, var9 + 6.0F, 7.8F, Col.alpha(var13, var6));
               Gfx.text(var0, Gfx.ellipsize(var25, Ui.F, 5.9F, var21), Ui.F, var20, var9 + 17.5F, 5.9F, Col.alpha(var14, var6 * 0.92F));
            } else {
               float var23 = var4 ? 7.6F : 6.9F;
               Gfx.text(var0, var22, Ui.FB, var20, var9 + (L.cardH - var23) * 0.5F - 0.3F, var23, Col.alpha(var13, var6));
            }

            if (var5 == 3) {
               discordHover = Anim.approach(discordHover, var10 ? 1.0F : 0.0F, 14.0F);
               float var26 = L.dcHitX;
               ThemeRenderer.drawPill(var0, var26, L.dcY, L.dcW, L.dcH, ThemeRenderer.radius(L.dcH * 0.5F, 2.5F), false, var10, var6);
               Gfx.textCentered(var0, "DC", Ui.FB, var26 + L.dcW * 0.5F, L.dcY + (L.dcH - 6.2F) * 0.5F - 0.2F, 6.2F, Col.alpha(var10 ? var12 : var14, var6));
            }
         }
      }
   }

   private static void drawCompactVanillaBar(class_332 var0, int var1, int var2, UiTheme var3) {
      if (L.vBtnCount > 0) {
         float var4 = stagger(240L);
         if (!(var4 <= 0.01F)) {
            float var5 = (1.0F - var4) * 8.0F;
            int var6 = Math.min(5, L.vBtnCount);
            int var7 = ThemeRenderer.getAccent();
            int var8 = ThemeRenderer.getTextPrimary();
            int var9 = ThemeRenderer.getTextMuted();

            for (int var10 = 0; var10 < var6; var10++) {
               float var11 = L.vBtnX[var10];
               float var12 = L.vBarY + var5;
               float var13 = L.vBtnW[var10];
               float var14 = L.vBtnH[var10];
               L.vBtnY[var10] = var12;
               class_339 var15 = L.vBtnWidgets[var10];
               boolean var16 = var15 == null || var15.field_22763;
               boolean var17 = var16 && isPointInRect(var1, var2, var11, var12, var13, var14);
               vanillaHover[var10] = Anim.approach(vanillaHover[var10], var17 ? 1.0F : 0.0F, 14.0F);
               boolean var18 = L.vBtnType[var10] == 4;
               ThemeRenderer.drawGlassActionPill(
                  var0, var11, var12, var13, var14, ThemeRenderer.radius(var14 * 0.5F, 3.0F), false, var17, var18 && var17, var7, var4 * (var16 ? 1.0F : 0.5F)
               );
               int var19 = !var16 ? var9 : (var17 ? (var18 ? -219739 : var7) : var8);
               Gfx.textCentered(
                  var0,
                  Gfx.ellipsize(L.vBtnLabels[var10], Ui.FB, 6.5F, var13 - 4.0F),
                  Ui.FB,
                  var11 + var13 * 0.5F,
                  var12 + (var14 - 6.5F) * 0.5F - 0.2F,
                  6.5F,
                  Col.alpha(var19, var4)
               );
            }
         }
      }
   }

   private static void drawRightPlayerAndSearch(class_332 var0, int var1, int var2, UiTheme var3) {
      float var4 = stagger(120L);
      if (!(var4 <= 0.01F)) {
         boolean var5 = isPointInRect(var1, var2, L.playerX, L.playerHitY, L.playerW, L.playerH)
            || isPointInRect(var1, var2, L.searchX, L.searchHitY, L.searchW, L.searchH);
         if (!var5) {
            hoverSuppressed = false;
         }

         boolean var6 = pinExpanded || searchMode || searchFocused || !hoverSuppressed && var5;
         expandT = Anim.approach(expandT, var6 ? 1.0F : 0.0F, 12.0F);
         float var7 = (1.0F - var4) * 12.0F;
         L.playerHitY = L.playerY + var7;
         L.searchHitY = L.searchY + var7;
         L.searchSubmitY = L.searchHitY + 3.0F;
         L.playBtnHitY = L.playBtnY + var7;
         L.toggleBtnHitY = L.toggleBtnY + var7;
         L.trHitY = L.trY + var7;
         L.lirikHitY = L.lirikY + var7;
         L.chTabHitY = L.chTabY + var7;
         L.listHitY = L.listY + var7;
         drawFloatingSearchBar(var0, var1, var2, var3, var4, var7);
         drawMusicPlayerCard(var0, var1, var2, var3, var4, var7);
      }
   }

   private static void drawFloatingSearchBar(class_332 var0, int var1, int var2, UiTheme var3, float var4, float var5) {
      float var6 = L.searchX;
      float var7 = L.searchHitY;
      float var8 = L.searchW;
      float var9 = L.searchH;
      boolean var10 = isPointInRect(var1, var2, var6, var7, var8, var9);
      searchHover = Anim.approach(searchHover, !var10 && !searchFocused ? 0.0F : 1.0F, 14.0F);
      int var11 = ThemeRenderer.getAccent();
      int var12 = ThemeRenderer.getTextPrimary();
      int var13 = ThemeRenderer.getTextMuted();
      float var14 = ThemeRenderer.radius(var9 * 0.5F, 3.0F);
      Gfx.round(var0, var6, var7, var8, var9, var14, Col.alpha(ThemeRenderer.getInputBg(), var4 * 0.94F));
      int var15 = searchFocused ? var11 : (var10 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getBorder());
      Gfx.roundOutline(var0, var6, var7, var8, var9, var14, searchFocused ? 1.0F : 0.65F, Col.alpha(var15, var4));
      float var16 = var6 + 11.5F;
      float var17 = var7 + var9 * 0.5F - 0.5F;
      int var18 = Col.alpha(searchFocused ? var11 : var13, var4);
      Gfx.circle(var0, var16, var17, 3.2F, var18);
      Gfx.circle(var0, var16, var17, 2.0F, Col.alpha(ThemeRenderer.getInputBg(), var4));
      Gfx.line(var0, var16 + 2.1F, var17 + 2.1F, var16 + 4.4F, var17 + 4.4F, 1.2F, var18);
      float var19 = L.searchSubmitX;
      float var20 = L.searchSubmitY;
      float var21 = L.searchSubmitH;
      boolean var22 = isPointInRect(var1, var2, var19, var20, L.searchSubmitW, var21);
      ThemeRenderer.drawPill(var0, var19, var20, L.searchSubmitW, var21, ThemeRenderer.radius(var21 * 0.5F, 2.0F), !searchText.isEmpty(), var22, var4);
      Gfx.textCentered(
         var0,
         "Cari",
         Ui.FB,
         var19 + L.searchSubmitW * 0.5F,
         var20 + (var21 - 6.0F) * 0.5F - 0.2F,
         6.0F,
         Col.alpha(!searchText.isEmpty() ? ThemeRenderer.getOnAccentText() : var12, var4)
      );
      float var23 = var6 + 20.0F;
      float var24 = Math.max(20.0F, var19 - var23 - 4.0F);
      boolean var25 = searchText.isEmpty();
      String var26 = var25 ? "Cari musik..." : searchText;
      float var27 = Gfx.textWidth(var26, Ui.F, 7.0F);
      float var28 = var25 ? 0.0F : Math.max(0.0F, var27 - var24 + 4.0F);
      var0.method_44379((int)var23, (int)var7, (int)(var19 - 2.0F), (int)(var7 + var9));

      try {
         Gfx.text(var0, var26, Ui.F, var23 - var28, var7 + (var9 - 7.0F) * 0.5F - 0.2F, 7.0F, Col.alpha(var25 ? var13 : var12, var4));
         if (searchFocused && System.currentTimeMillis() / 500L % 2L == 0L) {
            float var29 = var23 - var28 + (var25 ? 0.0F : var27) + 0.8F;
            Gfx.rect(var0, var29, var7 + 5.5F, 0.9F, var9 - 11.0F, Col.alpha(var11, var4));
         }
      } finally {
         var0.method_44380();
      }
   }

   private static void drawMusicPlayerCard(class_332 var0, int var1, int var2, UiTheme var3, float var4, float var5) {
      float var6 = L.playerX;
      float var7 = L.playerY + var5;
      float var8 = L.playerW;
      float var9 = L.playerH;
      float var10 = ThemeRenderer.radius(12.0F, 3.5F);
      int var11 = ThemeRenderer.getAccent();
      int var12 = ThemeRenderer.getTextPrimary();
      int var13 = ThemeRenderer.getTextMuted();
      boolean var14 = ThemeRenderer.isGlassTheme() && ThemeRenderer.isReGlassLight();
      boolean var15 = isAmbientMusicActive() || ambientFadeRaw > 0.25F;
      if (var15) {
         ThemeRenderer.drawReGlassPanel(var0, var6, var7, var8, var9, Math.max(var10, 14.0F), var4 * 0.94F);
      } else {
         ThemeRenderer.drawPanel(var0, var6, var7, var8, var9, var10, var4 * 0.96F);
      }

      if (var3 == UiTheme.FOX_GLASS) {
         FoxCollabArt.drawFoxPanelEars(var0, var6, var7, var8, var4 * 0.94F);
      }

      MediaManager var16 = MediaManager.get();
      Track var17 = var16.track();
      boolean var18 = var17 != null && var17.playing;
      boolean var19 = var16.isBuffering();
      float var20 = 26.0F;
      float var21 = var6 + 8.0F;
      float var22 = var7 + 8.0F;
      if (CoverArt.ready()) {
         CoverArt.draw(var0, var21, var22, var20, var4);
      } else if (var3 == UiTheme.FOX_GLASS) {
         FoxCollabArt.drawSleepingFoxCover(var0, var21, var22, var20, ThemeRenderer.radius(6.0F, 2.0F), var4, var18);
      } else {
         Gfx.round(
            var0, var21, var22, var20, var20, ThemeRenderer.radius(6.0F, 2.0F), Col.alpha(var15 && !var14 ? 872415231 : ThemeRenderer.getSurfaceBg(), var4)
         );
         Gfx.roundOutline(
            var0, var21, var22, var20, var20, ThemeRenderer.radius(6.0F, 2.0F), 0.6F, Col.alpha(var15 && !var14 ? 1442840575 : ThemeRenderer.getBorder(), var4)
         );
         Icons.draw(var0, "music", var21 + var20 * 0.5F, var22 + var20 * 0.5F, 11.0F, Col.alpha(var15 && !var14 ? -1 : var11, var4));
      }

      float var23 = var21 + var20 + 7.0F;
      float var24 = Math.max(30.0F, L.playBtnX - var23 - 6.0F);
      String var25 = var17 != null && var17.title != null && !var17.title.isEmpty() ? var17.title : "Tidak ada musik";
      String var26;
      if (var17 != null) {
         if (var19) {
            String var27 = var16.connectingSource();
            var26 = var27 != null && !var27.isEmpty() ? "Memuat " + var27 + "..." : "Buffering...";
         } else {
            var26 = var17.artist != null && !var17.artist.isEmpty() ? var17.artist : (var17.sourceApp != null ? var17.sourceApp : "Sedang diputar");
         }
      } else {
         var26 = "Cari lagu atau buka Hub";
      }

      int var42 = var15 && !var14 ? -1 : var12;
      int var28 = var19 ? (var15 && !var14 ? -7092739 : var11) : (var15 && !var14 ? -2628879 : var13);
      Gfx.text(var0, Gfx.ellipsize(var25, Ui.FB, 7.2F, var24), Ui.FB, var23, var7 + 9.5F, 7.2F, Col.alpha(var42, var4));
      Gfx.text(var0, Gfx.ellipsize(var26, Ui.F, 5.9F, var24), Ui.F, var23, var7 + 20.5F, 5.9F, Col.alpha(var28, var4));
      boolean var29 = isPointInRect(var1, var2, L.playBtnX, L.playBtnHitY, L.playBtnSize, L.playBtnSize);
      transportHover[1] = Anim.approach(transportHover[1], var29 ? 1.0F : 0.0F, 14.0F);
      ThemeRenderer.drawPill(var0, L.playBtnX, L.playBtnHitY, L.playBtnSize, L.playBtnSize, L.playBtnSize * 0.5F, var18 || var29, var29, var4);
      Icons.draw(
         var0,
         var18 ? "pause" : "play",
         L.playBtnX + L.playBtnSize * 0.5F,
         L.playBtnHitY + L.playBtnSize * 0.5F,
         8.5F,
         Col.alpha(!var18 && !var29 ? var12 : ThemeRenderer.getOnAccentText(), var4)
      );
      boolean var30 = isPointInRect(var1, var2, L.toggleBtnX, L.toggleBtnHitY, L.toggleBtnSize, L.toggleBtnSize);
      transportHover[3] = Anim.approach(transportHover[3], var30 ? 1.0F : 0.0F, 14.0F);
      ThemeRenderer.drawGlassActionPill(
         var0,
         L.toggleBtnX,
         L.toggleBtnY + var5,
         L.toggleBtnSize,
         L.toggleBtnSize,
         ThemeRenderer.radius(L.toggleBtnSize * 0.5F, 2.5F),
         expandT > 0.5F,
         var30,
         false,
         var11,
         var4
      );
      int var31 = expandT > 0.5F ? ThemeRenderer.getOnAccentText() : (var30 ? var11 : var12);
      Gfx.textCentered(
         var0,
         expandT > 0.5F ? "v" : "^",
         Ui.FB,
         L.toggleBtnX + L.toggleBtnSize * 0.5F,
         L.toggleBtnY + var5 + (L.toggleBtnSize - 6.5F) * 0.5F - 0.3F,
         6.5F,
         Col.alpha(var31, var4)
      );
      float var32 = var6 + 8.0F;
      float var33 = var7 + 37.5F;
      float var34 = var8 - 16.0F;
      Gfx.round(var0, var32, var33, var34, 2.2F, 1.1F, Col.alpha(ThemeRenderer.getTrackBg(), var4));
      long var35 = Math.max(0L, var16.position());
      long var37 = var17 != null ? Math.max(0L, var17.durationMs) : 0L;
      if (var37 > 0L) {
         float var39 = Anim.clamp01((float)var35 / (float)var37);
         if (var39 > 0.005F) {
            Gfx.round(var0, var32, var33, Math.max(2.5F, var34 * var39), 2.2F, 1.1F, Col.alpha(var11, var4));
         }
      } else if (var19) {
         float var43 = 0.5F + 0.5F * (float)Math.sin(Anim.seconds() * 4.5);
         float var40 = var34 * 0.32F;
         float var41 = var32 + (var34 - var40) * var43;
         Gfx.round(var0, var41, var33, var40, 2.2F, 1.1F, Col.alpha(var11, var4 * 0.85F));
      }

      if (expandT > 0.14F) {
         float var44 = var4 * Anim.clamp01((expandT - 0.14F) / 0.86F);
         drawExpandedBody(var0, var1, var2, var3, var44, var5, var16, var17, var35, var37);
      }
   }

   private static void drawExpandedBody(
      class_332 var0, int var1, int var2, UiTheme var3, float var4, float var5, MediaManager var6, Track var7, long var8, long var10
   ) {
      float var12 = L.playerX;
      float var13 = L.playerW;
      float var14 = L.trY + var5;
      Gfx.rect(var0, var12 + 8.0F, var14 - 1.5F, var13 - 16.0F, 0.6F, Col.alpha(ThemeRenderer.getDividerColor(), var4));
      boolean var15 = isPointInRect(var1, var2, L.trPrevX, L.trHitY, L.trSize, L.trSize);
      boolean var16 = isPointInRect(var1, var2, L.trNextX, L.trHitY, L.trSize, L.trSize);
      transportHover[0] = Anim.approach(transportHover[0], var15 ? 1.0F : 0.0F, 14.0F);
      transportHover[2] = Anim.approach(transportHover[2], var16 ? 1.0F : 0.0F, 14.0F);
      int var17 = ThemeRenderer.getAccent();
      int var18 = ThemeRenderer.getTextPrimary();
      int var19 = ThemeRenderer.getTextMuted();
      ThemeRenderer.drawGlassActionPill(
         var0, L.trPrevX, var14, L.trSize, L.trSize, ThemeRenderer.radius(L.trSize * 0.5F, 2.5F), false, var15, false, var17, var4
      );
      Icons.draw(var0, "prev", L.trPrevX + L.trSize * 0.5F, var14 + L.trSize * 0.5F, 7.5F, Col.alpha(var15 ? var17 : var18, var4));
      boolean var20 = var7 != null && var7.playing;
      boolean var21 = isPointInRect(var1, var2, L.trPlayX, L.trHitY, L.trSize, L.trSize);
      ThemeRenderer.drawPill(var0, L.trPlayX, var14, L.trSize, L.trSize, L.trSize * 0.5F, var20 || var21, var21, var4);
      Icons.draw(
         var0,
         var20 ? "pause" : "play",
         L.trPlayX + L.trSize * 0.5F,
         var14 + L.trSize * 0.5F,
         7.8F,
         Col.alpha(!var20 && !var21 ? var18 : ThemeRenderer.getOnAccentText(), var4)
      );
      ThemeRenderer.drawGlassActionPill(
         var0, L.trNextX, var14, L.trSize, L.trSize, ThemeRenderer.radius(L.trSize * 0.5F, 2.5F), false, var16, false, var17, var4
      );
      Icons.draw(var0, "next", L.trNextX + L.trSize * 0.5F, var14 + L.trSize * 0.5F, 7.5F, Col.alpha(var16 ? var17 : var18, var4));
      long var22 = var8 / 1000L;
      long var24 = var10 > 0L ? var10 / 1000L : -1L;
      if (var22 != cachedPosSec || var24 != cachedDurSec) {
         cachedPosSec = var22;
         cachedDurSec = var24;
         String var26 = Gfx.formatTime(var8);
         String var27 = var10 > 0L ? Gfx.formatTime(var10) : "--:--";
         cachedTimeStr = var26 + " / " + var27;
      }

      Gfx.text(var0, cachedTimeStr, Ui.F, var12 + 8.0F, var14 + 5.5F, 5.8F, Col.alpha(var19, var4));
      if (searchMode) {
         boolean var28 = isPointInRect(var1, var2, L.lirikX, L.lirikHitY, L.lirikW, L.lirikH);
         lirikBtnHover = Anim.approach(lirikBtnHover, var28 ? 1.0F : 0.0F, 14.0F);
         ThemeRenderer.drawPill(var0, L.lirikX, L.lirikHitY, L.lirikW, L.lirikH, ThemeRenderer.radius(L.lirikH * 0.5F, 2.5F), false, var28, var4);
         Gfx.textCentered(
            var0, "Lirik", Ui.FB, L.lirikX + L.lirikW * 0.5F, L.lirikHitY + (L.lirikH - 5.8F) * 0.5F - 0.2F, 5.8F, Col.alpha(var28 ? var17 : var18, var4)
         );
         drawSearchResultsViewport(var0, var1, var2, var3, var4, var5);
      } else {
         drawLyricsViewport(var0, var3, var4, var5, var6, var8);
      }
   }

   private static void drawLyricsViewport(class_332 var0, UiTheme var1, float var2, float var3, MediaManager var4, long var5) {
      float var7 = L.listX;
      float var8 = L.listY + var3;
      float var9 = L.listW;
      float var10 = L.listH;
      if (!(var10 < 14.0F)) {
         int var11 = ThemeRenderer.getAccent();
         int var12 = ThemeRenderer.getTextPrimary();
         int var13 = ThemeRenderer.getTextMuted();
         boolean var14 = ThemeRenderer.isGlassTheme() && ThemeRenderer.isReGlassLight();
         boolean var15 = isAmbientMusicActive() || ambientFadeRaw > 0.25F;
         if (var15 && !var14) {
            Gfx.round(var0, var7, var8, var9, var10, Math.max(ThemeRenderer.radius(7.0F, 2.5F), 8.0F), Col.alpha(906365460, var2));
            Gfx.roundOutline(var0, var7, var8, var9, var10, Math.max(ThemeRenderer.radius(7.0F, 2.5F), 8.0F), 0.7F, Col.alpha(956301311, var2));
         } else {
            Gfx.round(var0, var7, var8, var9, var10, ThemeRenderer.radius(7.0F, 2.5F), Col.alpha(ThemeRenderer.getSubPanelBg(), var2 * 0.72F));
         }

         var0.method_44379((int)var7, (int)var8, (int)(var7 + var9), (int)(var8 + var10));

         try {
            Lyrics var16 = var4.lyrics();
            if (var16 == null || var16.lines == null || var16.lines.isEmpty()) {
               String var48 = var4.track() == null ? "Putar lagu untuk melihat lirik" : "Lirik belum tersedia";
               Gfx.textCentered(
                  var0,
                  Gfx.ellipsize(var48, Ui.F, 6.4F, var9 - 12.0F),
                  Ui.F,
                  var7 + var9 * 0.5F,
                  var8 + (var10 - 6.4F) * 0.5F,
                  6.4F,
                  Col.alpha(var15 && !var14 ? -1906448 : var13, var2)
               );
               return;
            }

            List var17 = var16.lines;
            EtherealLyricSync.SyncState var18 = var5 >= 0L ? var16.syncStateAt(var5) : null;
            int var19 = var18 != null ? var18.activeLineIdx() : -1;
            int var20 = var18 != null ? var18.focusLineIdx() : 0;
            int var21 = var20 >= 0 ? var20 : 0;
            if (var21 >= var17.size()) {
               var21 = var17.size() - 1;
            }

            boolean var22 = var5 >= 0L && var18 != null && var18.showWaitDots();
            int var23 = var22 ? Math.max(0, var21) : Math.max(0, var21 - 1);
            int var24 = Math.min(var17.size() - 1, var23 + (var22 ? 1 : 2));
            if (!var22 && var24 - var23 < 2 && var23 > 0) {
               var23 = Math.max(0, var24 - 2);
            }

            int var25 = Math.max(0, var24 - var23 + 1);
            int var26 = var25 + (var22 ? 1 : 0);
            float var27 = Math.min(16.0F, Math.max(11.0F, (var10 - 6.0F) / Math.max(1, var26)));
            float var28 = var8 + (var10 - var26 * var27) * 0.5F;
            String var29 = resolveNebulaFont();
            EtherealSweepRenderer.SweepPalette var30 = EtherealSweepRenderer.resolvePalette(var15 && !var14);
            byte var31 = 0;
            if (var22) {
               int var32 = var15 && !var14 ? 587202559 : var11;
               Gfx.round(
                  var0,
                  var7 + 3.0F,
                  var28 - 0.5F,
                  var9 - 6.0F,
                  var27 - 1.0F,
                  ThemeRenderer.radius(4.0F, 1.5F),
                  Col.alpha(var32, var2 * (var15 && !var14 ? 0.9F : 0.14F))
               );
               EtherealSweepRenderer.drawWaitDots2D(
                  var0, var7 + var9 * 0.5F, var28 + var27 * 0.5F - 0.4F, 1.6F, 6.4F, var18.waitProgress(var5), var2, var30, !Gfx.isUltraPerf()
               );
               var31 = 1;
            }

            for (int var49 = var23; var49 <= var24; var49++) {
               int var33 = var49 - var23 + var31;
               float var34 = var28 + var33 * var27;
               boolean var35 = var49 == var19;
               String var36 = Lyrics.show(((Lyrics.Line)var17.get(var49)).text);
               if (var36 == null || var36.isEmpty()) {
                  var36 = "♪";
               }

               if (var35) {
                  int var37 = var15 && !var14 ? 654311423 : var11;
                  Gfx.round(
                     var0,
                     var7 + 3.0F,
                     var34 - 0.5F,
                     var9 - 6.0F,
                     var27 - 1.0F,
                     ThemeRenderer.radius(4.0F, 1.5F),
                     Col.alpha(var37, var2 * (var15 && !var14 ? 0.95F : 0.16F))
                  );
               }

               float var50 = var35 ? 6.8F : 5.9F;
               int var38 = var15 && !var14 ? (var35 ? -1 : -1906448) : (var35 ? var12 : var13);
               float var39 = var2 * (var35 ? 1.0F : (var15 && !var14 ? 0.78F : 0.72F));
               float var40 = var34 + (var27 - var50) * 0.5F - 0.3F;
               if (var35) {
                  EtherealLyricSync.WordTimeline var41 = var16.timelineAt(var49);
                  String var42 = var41 != null && !var41.text.isEmpty() ? var41.text : ((Lyrics.Line)var17.get(var49)).text;
                  String var43 = var42;
                  float var44 = var9 - 12.0F;
                  if (Gfx.textWidth(Lyrics.show(var42), var29, var50) > var44) {
                     var43 = Gfx.ellipsize(var42, var29, var50, var44);
                  }

                  EtherealSweepRenderer.drawSweptRowCentered2D(
                     var0, var43, var41, 0, Math.max(1, var42.length()), var5, var29, var7 + var9 * 0.5F, var40, var50, var30, var39, !Gfx.isUltraPerf(), true
                  );
               } else {
                  String var51 = Gfx.ellipsize(var36, var29, var50, var9 - 12.0F);
                  Gfx.textCentered(var0, var51, var29, var7 + var9 * 0.5F, var40, var50, Col.alpha(var38, var39));
               }
            }
         } finally {
            var0.method_44380();
         }
      }
   }

   private static void drawSearchResultsViewport(class_332 var0, int var1, int var2, UiTheme var3, float var4, float var5) {
      int var6 = ThemeRenderer.getAccent();
      int var7 = ThemeRenderer.getTextPrimary();
      int var8 = ThemeRenderer.getTextMuted();
      float var9 = L.chTabW;
      float var10 = L.chTabHitY;

      for (int var11 = 0; var11 < 3; var11++) {
         float var12 = L.chTabX[var11];
         boolean var13 = CHANNELS[var11] == activeChannel;
         boolean var14 = isPointInRect(var1, var2, var12, var10, var9, L.chTabH);
         ThemeRenderer.drawPill(var0, var12, var10, var9, L.chTabH, ThemeRenderer.radius(L.chTabH * 0.5F, 2.0F), var13, var14, var4);
         Gfx.textCentered(
            var0,
            CHANNEL_LABELS[var11],
            Ui.FB,
            var12 + var9 * 0.5F,
            var10 + (L.chTabH - 5.6F) * 0.5F - 0.2F,
            5.6F,
            Col.alpha(var13 ? ThemeRenderer.getOnAccentText() : var7, var4)
         );
      }

      float var35 = L.listX;
      float var36 = L.listHitY;
      float var37 = L.listW;
      float var38 = L.listH;
      if (!(var38 < 14.0F)) {
         Gfx.round(var0, var35, var36, var37, var38, ThemeRenderer.radius(7.0F, 2.5F), Col.alpha(ThemeRenderer.getSubPanelBg(), var4 * 0.72F));
         List var15 = NativeMusicHub.tracks(activeChannel);
         boolean var16 = NativeMusicHub.loading();
         float var17 = 22.0F;
         float var18 = 24.0F;
         float var19 = Math.max(0.0F, var15.size() * var18 - var38 + 4.0F);
         searchScroll = Math.max(0.0F, Math.min(var19, searchScroll));
         HubThumbCache.beginFrame();
         var0.method_44379((int)var35, (int)var36, (int)(var35 + var37), (int)(var36 + var38));

         try {
            if (var16 && var15.isEmpty()) {
               Gfx.textCentered(var0, "Mencari musik...", Ui.F, var35 + var37 * 0.5F, var36 + (var38 - 6.4F) * 0.5F, 6.4F, Col.alpha(var6, var4));
               return;
            }

            if (var15.isEmpty()) {
               String var39 = NativeMusicHub.status();
               String var40 = var39 != null && !var39.isEmpty() ? var39 : "Tidak ada hasil";
               Gfx.textCentered(
                  var0, Gfx.ellipsize(var40, Ui.F, 6.2F, var37 - 12.0F), Ui.F, var35 + var37 * 0.5F, var36 + (var38 - 6.2F) * 0.5F, 6.2F, Col.alpha(var8, var4)
               );
               return;
            }

            int var20 = Math.max(0, (int)Math.floor(searchScroll / var18) - 1);
            int var21 = Math.min(var15.size() - 1, (int)Math.ceil((searchScroll + var38) / var18) + 1);
            boolean var22 = !listDragMoved && isPointInRect(var1, var2, L.listX, L.listHitY, L.listW, L.listH);

            for (int var23 = var20; var23 <= var21; var23++) {
               NativeAudioPlayer.NativeTrack var24 = (NativeAudioPlayer.NativeTrack)var15.get(var23);
               float var25 = var36 + 2.0F + var23 * var18 - searchScroll;
               if (!(var25 + var17 < var36) && !(var25 > var36 + var38)) {
                  boolean var26 = var22 && isPointInRect(var1, var2, L.listX + 2.0F, var25, var37 - 4.0F, var17);
                  ThemeRenderer.drawGlassRowCard(var0, var35 + 2.0F, var25, var37 - 4.0F, var17, ThemeRenderer.radius(5.5F, 2.0F), false, var26, var6, var4);
                  float var27 = 16.0F;
                  float var28 = var35 + 5.0F;
                  float var29 = var25 + (var17 - var27) * 0.5F;
                  if (var24.coverUrl != null && !var24.coverUrl.isEmpty()) {
                     HubThumbCache.drawOrRequest(var0, var24.coverUrl, var28, var29, var27, var4);
                  } else {
                     Gfx.round(var0, var28, var29, var27, var27, 3.0F, Col.alpha(ThemeRenderer.getSurfaceBg(), var4));
                     Icons.draw(var0, "music", var28 + var27 * 0.5F, var29 + var27 * 0.5F, 7.5F, Col.alpha(var6, var4));
                  }

                  float var30 = var28 + var27 + 5.0F;
                  float var31 = Math.max(20.0F, var37 - (var30 - var35) - 6.0F);
                  Gfx.text(var0, Gfx.ellipsize(var24.title, Ui.FB, 6.3F, var31), Ui.FB, var30, var25 + 3.5F, 6.3F, Col.alpha(var26 ? var6 : var7, var4));
                  Gfx.text(var0, Gfx.ellipsize(var24.artist, Ui.F, 5.4F, var31), Ui.F, var30, var25 + 12.2F, 5.4F, Col.alpha(var8, var4));
               }
            }
         } finally {
            var0.method_44380();
         }
      }
   }

   private static void performSearch(String var0) {
      ensureChannel();
      String var1 = var0 == null ? "" : var0.trim();
      searchMode = true;
      if (isAmbientSplitViewActive()) {
         sidebarExpanded = false;
         spProgDragActive = false;
         listDragActive = false;
         listDragMoved = false;
      } else {
         pinExpanded = true;
         hoverSuppressed = false;
      }

      searchScroll = 0.0F;
      searchFocused = false;
      NativeMusicHub.search(activeChannel, var1, null);
   }

   public static boolean onMouseClicked(class_442 var0, class_11909 var1, boolean var2) {
      return var0 != null && var1 != null ? handleMouseClicked(var0, var1.comp_4798(), var1.comp_4799(), var1.method_74245(), var1) : false;
   }

   public static boolean handleMouseClicked(class_442 var0, double var1, double var3, int var5) {
      return handleMouseClicked(var0, var1, var3, var5, null);
   }

   public static boolean handleMouseClicked(class_442 var0, double var1, double var3, int var5, class_11909 var6) {
      if (var0 != null && var5 == 0) {
         long var7 = System.nanoTime();
         if (var6 != null && var6 == lastHandledClickRef && var7 - lastHandledClickNanos < 50000000L) {
            return lastHandledClickResult;
         }

         boolean var9 = dispatchMouseClicked(var0, var1, var3);
         if (var6 != null) {
            lastHandledClickRef = var6;
            lastHandledClickNanos = var7;
            lastHandledClickResult = var9;
         }

         return var9;
      } else {
         return false;
      }
   }

   private static boolean dispatchMouseClicked(class_442 var0, double var1, double var3) {
      ensureChannel();
      refreshVanillaEntries(var0);
      boolean var5 = useNebulaBackground && isAmbientMenuModeActive();
      if (L.sw != var0.field_22789
         || L.sh != var0.field_22790
         || L.wasAmbientMenu != var5
         || useNebulaBackground && L.vBtnCount != Math.min(5, vanillaEntries.size())) {
         computeLayout(var0.field_22789, var0.field_22790, useNebulaBackground);
      }

      if (isPointInRect(var1, var3, L.bgPillX, L.bgPillHitY, L.bgPillW, L.bgPillH)) {
         UiSounds.play(UiSounds.TAB, 1.1F);
         toggleNebulaBackground();
         searchFocused = false;
         return true;
      }

      if (isAmbientMusicActive() && isPointInRect(var1, var3, L.splitPillX, L.splitPillHitY, L.splitPillW, L.splitPillH)) {
         UiSounds.play(UiSounds.TAB, 1.1F);
         toggleAmbientSplitMode();
         return true;
      }

      if (isAmbientMusicActive()) {
         if (isPointInRect(var1, var3, L.sbToggleHitX, L.sbToggleHitY, L.sbToggleHitSize, L.sbToggleHitSize)) {
            UiSounds.play(UiSounds.TAB, 1.08F);
            sidebarExpanded = !sidebarExpanded;
            if (!sidebarExpanded) {
               searchFocused = false;
            }

            return true;
         }

         if (isPointInRect(var1, var3, L.sbX, L.sbHitY, L.sbW, L.sbH)) {
            if (isPointInRect(var1, var3, L.searchX, L.searchHitY, L.searchW, L.searchH)) {
               if (sidebarExpanded && !(sidebarExpandT < 0.5F)) {
                  if (isPointInRect(var1, var3, L.searchSubmitX, L.searchSubmitY, L.searchSubmitW, L.searchSubmitH)) {
                     UiSounds.play(UiSounds.CLICK, 1.1F);
                     performSearch(searchText);
                     return true;
                  }

                  UiSounds.play(UiSounds.CLICK, 1.15F);
                  searchFocused = true;
                  var0.method_25395(INPUT_LISTENER);
                  return true;
               }

               UiSounds.play(UiSounds.CLICK, 1.1F);
               sidebarExpanded = true;
               searchFocused = true;
               var0.method_25395(INPUT_LISTENER);
               return true;
            }

            searchFocused = false;
            if (sidebarExpandT >= 0.45F && isPointInRect(var1, var3, L.dcHitX, L.dcHitY, L.dcW, L.dcH)) {
               UiSounds.play(UiSounds.CLICK, 1.1F);
               class_156.method_668().method_670("https://github.com/Gofur12/nebula");
               return true;
            }

            for (int var15 = 0; var15 < 4; var15++) {
               if (isPointInRect(var1, var3, L.dockBtnX[var15], L.dockBtnY[var15], L.dockBtnW[var15], L.dockBtnH[var15])) {
                  triggerDockAction(var0, var15);
                  return true;
               }
            }

            int var16 = Math.min(5, L.vBtnCount);

            for (int var18 = 0; var18 < var16; var18++) {
               if (isPointInRect(var1, var3, L.vBtnX[var18], L.vBtnY[var18], L.vBtnW[var18], L.vBtnH[var18])) {
                  class_339 var20 = L.vBtnWidgets[var18];
                  if (var20 == null || var20.field_22763) {
                     UiSounds.play(UiSounds.CLICK, 1.0F);
                     triggerBottomButton(var0, L.vBtnType[var18], var20);
                  }

                  return true;
               }
            }

            return true;
         }
      }

      searchFocused = false;
      if (isAmbientSplitViewActive()) {
         if (isPointInRect(var1, var3, L.spProgX, L.spProgY, L.spProgW, L.spProgH)) {
            Track var14 = MediaManager.get().track();
            if (var14 != null && var14.durationMs > 0L) {
               spProgDragActive = true;
               spProgPreviewFrac = Anim.clamp01((float)(var1 - L.spProgX) / Math.max(1.0F, L.spProgW));
               var0.method_25395(INPUT_LISTENER);
               var0.method_25398(true);
            }

            return true;
         } else {
            for (int var11 = 0; var11 < 5; var11++) {
               float var17 = var11 == 2 ? L.spCtrlSize + 3.0F : L.spCtrlSize;
               float var19 = L.spCtrlX[var11] - (var11 == 2 ? 1.5F : 0.0F);
               float var9 = L.spCtrlY - (var11 == 2 ? 1.5F : 0.0F);
               if (isPointInRect(var1, var3, var19, var9, var17, var17)) {
                  UiSounds.play(UiSounds.CLICK, 1.08F);
                  if (var11 == 0) {
                     toggleSplitShuffle();
                  } else if (var11 == 1) {
                     MediaManager.get().previous();
                  } else if (var11 == 2) {
                     MediaManager.get().playPause();
                  } else if (var11 == 3) {
                     MediaManager.get().next();
                  } else {
                     MediaManager.get().cycleRepeat();
                  }

                  return true;
               }
            }

            if (searchMode && isPointInRect(var1, var3, L.spLeftX, L.spCtxY, L.spLeftW, L.spCtxH)) {
               if (isPointInRect(var1, var3, L.lirikX, L.lirikHitY, L.lirikW, L.lirikH)) {
                  UiSounds.play(UiSounds.TAB, 1.05F);
                  searchMode = false;
                  listDragActive = false;
                  listDragMoved = false;
                  return true;
               }

               for (int var13 = 0; var13 < 3; var13++) {
                  if (isPointInRect(var1, var3, L.chTabX[var13], L.chTabHitY, L.chTabW, L.chTabH)) {
                     UiSounds.play(UiSounds.TAB, 1.1F);
                     activeChannel = CHANNELS[var13];
                     searchScroll = 0.0F;
                     NativeMusicHub.ensureInitial(activeChannel, null);
                     if (!searchText.trim().isEmpty()) {
                        NativeMusicHub.search(activeChannel, searchText.trim(), null);
                     }

                     return true;
                  }
               }

               if (isPointInRect(var1, var3, L.listX, L.listHitY, L.listW, L.listH)) {
                  listDragActive = true;
                  listDragMoved = false;
                  listDragStartY = var3;
                  listDragStartScroll = searchScroll;
                  var0.method_25395(INPUT_LISTENER);
                  var0.method_25398(true);
                  return true;
               } else {
                  return true;
               }
            } else {
               if (isPointInRect(var1, var3, L.spLyrViewX, L.spLyrViewY, L.spLyrViewW, L.spLyrViewH)) {
                  for (int var12 = 0; var12 < splitLineHitCount; var12++) {
                     if (var3 >= splitLineHitY0[var12] && var3 <= splitLineHitY1[var12]) {
                        UiSounds.play(UiSounds.CLICK, 1.0F);
                        MediaManager.get().seek(Math.max(0L, splitLineStartMs[var12]));
                        return true;
                     }
                  }
               }

               return true;
            }
         }
      } else {
         if (isAmbientMenuModeActive()) {
            handlePlayerCardClick(var0, var1, var3);
            return true;
         }

         if (isPointInRect(var1, var3, L.searchX, L.searchHitY, L.searchW, L.searchH)) {
            if (isPointInRect(var1, var3, L.searchSubmitX, L.searchSubmitY, L.searchSubmitW, L.searchSubmitH)) {
               UiSounds.play(UiSounds.CLICK, 1.1F);
               performSearch(searchText);
               return true;
            } else {
               UiSounds.play(UiSounds.CLICK, 1.15F);
               searchFocused = true;
               var0.method_25395(INPUT_LISTENER);
               return true;
            }
         } else {
            searchFocused = false;
            if (handlePlayerCardClick(var0, var1, var3)) {
               return true;
            }

            if (isPointInRect(var1, var3, L.dcHitX, L.dcY, L.dcW, L.dcH)) {
               UiSounds.play(UiSounds.CLICK, 1.1F);
               class_156.method_668().method_670("https://github.com/Gofur12/nebula");
               return true;
            }

            for (int var6 = 0; var6 < 4; var6++) {
               if (isPointInRect(var1, var3, L.dockBtnX[var6], L.dockBtnY[var6], L.dockBtnW[var6], L.dockBtnH[var6])) {
                  triggerDockAction(var0, var6);
                  return true;
               }
            }

            if (!useNebulaBackground) {
               return false;
            }

            int var10 = Math.min(5, L.vBtnCount);

            for (int var7 = 0; var7 < var10; var7++) {
               if (isPointInRect(var1, var3, L.vBtnX[var7], L.vBtnY[var7], L.vBtnW[var7], L.vBtnH[var7])) {
                  class_339 var8 = L.vBtnWidgets[var7];
                  if (var8 == null || var8.field_22763) {
                     UiSounds.play(UiSounds.CLICK, 1.0F);
                     triggerBottomButton(var0, L.vBtnType[var7], var8);
                  }

                  return true;
               }
            }

            return true;
         }
      }
   }

   private static void triggerDockAction(class_442 var0, int var1) {
      class_310 var2 = class_310.method_1551();
      if (var1 == 0) {
         UiSounds.play(UiSounds.CLICK, 1.1F);
         if (var2 != null) {
            var2.method_1507(new NebulaHubScreen(var0));
         }
      } else if (var1 == 1) {
         UiSounds.play(UiSounds.CLICK, 1.1F);
         if (var2 != null) {
            var2.method_1507(new PlayerScreen());
         }
      } else if (var1 == 2) {
         UiSounds.play(UiSounds.CLICK, 1.1F);
         if (var2 != null) {
            var2.method_1507(new HudEditorScreen(var0));
         }
      } else {
         UiSounds.play(UiSounds.TAB, 1.1F);
         NebulaConfig var3 = ConfigManager.get();
         if (var3 != null) {
            var3.uiTheme = ThemeRenderer.getTheme().next();
            ThemeRenderer.syncReGlassCache();
            ConfigManager.save();
         }
      }
   }

   private static boolean handlePlayerCardClick(class_442 var0, double var1, double var3) {
      if (!isPointInRect(var1, var3, L.playerX, L.playerHitY, L.playerW, L.playerH)) {
         return false;
      }

      if (isPointInRect(var1, var3, L.toggleBtnX, L.toggleBtnHitY, L.toggleBtnSize, L.toggleBtnSize)) {
         UiSounds.play(UiSounds.CLICK, 1.05F);
         if (expandT > 0.5F) {
            pinExpanded = false;
            searchMode = false;
            hoverSuppressed = true;
         } else {
            pinExpanded = true;
            hoverSuppressed = false;
         }

         return true;
      } else {
         if (isPointInRect(var1, var3, L.playBtnX, L.playBtnHitY, L.playBtnSize, L.playBtnSize)) {
            UiSounds.play(UiSounds.CLICK, 1.1F);
            MediaManager.get().playPause();
            return true;
         }

         if (expandT > 0.45F) {
            if (isPointInRect(var1, var3, L.trPrevX, L.trHitY, L.trSize, L.trSize)) {
               UiSounds.play(UiSounds.CLICK, 1.0F);
               MediaManager.get().previous();
               return true;
            }

            if (isPointInRect(var1, var3, L.trPlayX, L.trHitY, L.trSize, L.trSize)) {
               UiSounds.play(UiSounds.CLICK, 1.1F);
               MediaManager.get().playPause();
               return true;
            }

            if (isPointInRect(var1, var3, L.trNextX, L.trHitY, L.trSize, L.trSize)) {
               UiSounds.play(UiSounds.CLICK, 1.0F);
               MediaManager.get().next();
               return true;
            }

            if (searchMode) {
               if (isPointInRect(var1, var3, L.lirikX, L.lirikHitY, L.lirikW, L.lirikH)) {
                  UiSounds.play(UiSounds.TAB, 1.05F);
                  searchMode = false;
                  return true;
               }

               for (int var5 = 0; var5 < 3; var5++) {
                  if (isPointInRect(var1, var3, L.chTabX[var5], L.chTabHitY, L.chTabW, L.chTabH)) {
                     UiSounds.play(UiSounds.TAB, 1.05F);
                     activeChannel = CHANNELS[var5];
                     searchScroll = 0.0F;
                     if (searchText.trim().isEmpty()) {
                        NativeMusicHub.ensureInitial(activeChannel, null);
                     } else {
                        NativeMusicHub.search(activeChannel, searchText, null);
                     }

                     return true;
                  }
               }

               if (isPointInRect(var1, var3, L.listX, L.listHitY, L.listW, L.listH)) {
                  listDragActive = true;
                  listDragMoved = false;
                  listDragStartY = var3;
                  listDragStartScroll = searchScroll;
                  var0.method_25395(INPUT_LISTENER);
                  var0.method_25398(true);
                  return true;
               }
            }
         } else {
            pinExpanded = true;
            hoverSuppressed = false;
         }

         return true;
      }
   }

   private static void triggerBottomButton(class_442 var0, int var1, class_339 var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null) {
         switch (var1) {
            case 0:
               var3.method_1507(new class_526(var0));
               break;
            case 1:
               var3.method_1507(new class_500(var0));
               break;
            case 2:
               openModsScreen(var0, var2);
               break;
            case 3:
               var3.method_1507(new class_429(var0, var3.field_1690));
               break;
            case 4:
               var3.method_1592();
         }
      }
   }

   private static void openModsScreen(class_442 var0, class_339 var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 != null) {
         class_339 var3 = var1 != null ? var1 : findModsWidget(var0);
         if (var3 == null || !triggerButtonDirect(var3) || var2.field_1755 == var0) {
            if (MODS_SCREEN_CTOR != null) {
               try {
                  Object var4 = MODS_SCREEN_CTOR.newInstance(var0);
                  if (var4 instanceof class_437) {
                     var2.method_1507((class_437)var4);
                  }
               } catch (Throwable var5) {
               }
            }
         }
      }
   }

   private static class_339 findModsWidget(class_442 var0) {
      if (var0 == null) {
         return null;
      }

      List<? extends class_364> var1 = var0.method_25396();
      if (var1 == null) {
         return null;
      }

      String var2 = safeTr("modmenu.title");

      for (class_364 var4 : var1) {
         if (var4 instanceof class_339 var5) {
            class_2561 var6 = var5.method_25369();
            String var7 = var6 == null ? "" : var6.getString();
            if (var7 != null && !var7.isEmpty()) {
               String var8 = var7.toLowerCase(Locale.ROOT);
               if (var7.equals(var2) || var7.equalsIgnoreCase("Mods") || var7.equalsIgnoreCase("Mod") || var8.startsWith("mods")) {
                  return var5;
               }
            }
         }
      }

      return null;
   }

   private static boolean triggerButtonDirect(class_339 var0) {
      if (var0 instanceof class_4185 && F_BTN_ONPRESS != null) {
         try {
            Object var1 = F_BTN_ONPRESS.get(var0);
            if (var1 instanceof class_4241) {
               ((class_4241)var1).onPress((class_4185)var0);
               return true;
            }
         } catch (Throwable var2) {
         }
      }

      return false;
   }

   private static boolean handleTrackTap(double var0, double var2) {
      if (searchMode && isPointInRect(var0, var2, L.listX, L.listHitY, L.listW, L.listH)) {
         List var4 = NativeMusicHub.tracks(activeChannel);
         if (var4.isEmpty()) {
            return true;
         }

         float var5 = 24.0F;
         float var6 = 22.0F;
         int var7 = (int)Math.floor((var2 - (L.listHitY + 2.0F) + searchScroll) / var5);
         if (var7 >= 0 && var7 < var4.size()) {
            float var8 = L.listHitY + 2.0F + var7 * var5 - searchScroll;
            if (var2 >= var8 && var2 <= var8 + var6) {
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
               NativeMusicHub.play((NativeAudioPlayer.NativeTrack)var4.get(var7), activeChannel);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static String resolveNebulaFont() {
      NebulaConfig var0 = ConfigManager.get();
      return var0 != null && var0.font != null && !var0.font.isEmpty() ? var0.font : Ui.FB;
   }

   public static boolean onMouseScrolled(double var0, double var2, double var4, double var6) {
      if (searchMode && (isAmbientSplitViewActive() || expandT > 0.45F) && isPointInRect(var0, var2, L.listX, L.listHitY, L.listW, L.listH)) {
         List var8 = NativeMusicHub.tracks(activeChannel);
         float var9 = Math.max(0.0F, var8.size() * 24.0F - L.listH + 4.0F);
         searchScroll = Math.max(0.0F, Math.min(var9, searchScroll - (float)var6 * 22.0F));
         return true;
      } else {
         return false;
      }
   }

   public static boolean onMouseDragged(class_11909 var0, double var1, double var3) {
      if (spProgDragActive && var0 != null) {
         spProgPreviewFrac = Anim.clamp01((float)(var0.comp_4798() - L.spProgX) / Math.max(1.0F, L.spProgW));
         return true;
      }

      if (listDragActive && var0 != null) {
         double var5 = var0.comp_4799();
         if (Math.abs(var5 - listDragStartY) > 4.0) {
            listDragMoved = true;
         }

         if (listDragMoved) {
            List var7 = NativeMusicHub.tracks(activeChannel);
            float var8 = Math.max(0.0F, var7.size() * 24.0F - L.listH + 4.0F);
            searchScroll = Math.max(0.0F, Math.min(var8, listDragStartScroll - (float)(var5 - listDragStartY)));
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean onMouseReleased(class_11909 var0) {
      if (spProgDragActive) {
         spProgDragActive = false;
         class_442 var4 = lastScreenRef.get();
         if (var4 != null) {
            var4.method_25398(false);
         }

         if (var0 != null) {
            float var5 = Anim.clamp01((float)(var0.comp_4798() - L.spProgX) / Math.max(1.0F, L.spProgW));
            Track var3 = MediaManager.get().track();
            if (var3 != null && var3.durationMs > 0L) {
               MediaManager.get().seek(Math.round((double)var5 * var3.durationMs));
            }
         }

         return true;
      } else {
         if (!listDragActive) {
            return false;
         }

         boolean var1 = listDragMoved;
         listDragActive = false;
         listDragMoved = false;
         class_442 var2 = lastScreenRef.get();
         if (var2 != null) {
            var2.method_25398(false);
         }

         return !var1 && var0 != null ? handleTrackTap(var0.comp_4798(), var0.comp_4799()) : true;
      }
   }

   private static final class Layout {
      int sw;
      int sh;
      float bgPillX;
      float bgPillY;
      float bgPillW;
      float bgPillH;
      float bgPillHitY;
      boolean wasAmbientMenu;
      float sbX;
      float sbY;
      float sbW;
      float sbH;
      float sbHitY;
      float sbToggleCx;
      float sbToggleCy;
      float sbToggleHitX;
      float sbToggleHitY;
      float sbToggleHitSize;
      float sbHdrH;
      float sbDivY;
      float sbDivH;
      float dockX;
      float dockY;
      float dockW;
      float cardH;
      float cardGap;
      final float[] dockBtnX = new float[4];
      final float[] dockBtnY = new float[4];
      final float[] dockBtnW = new float[4];
      final float[] dockBtnH = new float[4];
      float dcX;
      float dcY;
      float dcW;
      float dcH;
      float dcHitX;
      float dcHitY;
      float vBarX;
      float vBarY;
      float vBarW;
      float vBarH;
      int vBtnCount;
      final float[] vBtnX = new float[5];
      final float[] vBtnY = new float[5];
      final float[] vBtnW = new float[5];
      final float[] vBtnH = new float[5];
      final int[] vBtnType = new int[5];
      final String[] vBtnLabels = new String[5];
      final class_339[] vBtnWidgets = new class_339[5];
      float playerX;
      float playerY;
      float playerW;
      float playerH;
      float playerHitY;
      float searchX;
      float searchY;
      float searchW;
      float searchH;
      float searchHitY;
      float searchSubmitX;
      float searchSubmitY;
      float searchSubmitW;
      float searchSubmitH;
      float playBtnX;
      float playBtnY;
      float playBtnSize;
      float playBtnHitY;
      float toggleBtnX;
      float toggleBtnY;
      float toggleBtnSize;
      float toggleBtnHitY;
      float trY;
      float trHitY;
      float trSize;
      float trPrevX;
      float trPlayX;
      float trNextX;
      float lirikX;
      float lirikY;
      float lirikHitY;
      float lirikW;
      float lirikH;
      float listX;
      float listY;
      float listHitY;
      float listW;
      float listH;
      float chTabY;
      float chTabHitY;
      float chTabH;
      float chTabW;
      final float[] chTabX = new float[3];
      float splitPillX;
      float splitPillY;
      float splitPillW;
      float splitPillH;
      float splitPillHitY;
      float dynPillX;
      float dynPillY;
      float dynPillW;
      float dynPillH;
      float spLeftX;
      float spLeftW;
      float spRightX;
      float spRightY;
      float spRightW;
      float spRightH;
      float spNpY;
      float spNpH;
      float spCtxY;
      float spCtxH;
      float spProgX;
      float spProgY;
      float spProgW;
      float spProgH;
      float spCtrlY;
      float spCtrlSize;
      final float[] spCtrlX = new float[5];
      float spLyrViewX;
      float spLyrViewY;
      float spLyrViewW;
      float spLyrViewH;
   }

   private static final class OverlayInputListener implements class_364 {
      private boolean focused;

      public boolean method_25405(double var1, double var3) {
         if (NebulaTitleScreenRenderer.isAmbientSplitViewActive()) {
            return true;
         } else {
            return NebulaTitleScreenRenderer.isAmbientMenuModeActive()
               ? NebulaTitleScreenRenderer.isPointInRect(
                     var1,
                     var3,
                     NebulaTitleScreenRenderer.L.sbToggleHitX,
                     NebulaTitleScreenRenderer.L.sbToggleHitY,
                     NebulaTitleScreenRenderer.L.sbToggleHitSize,
                     NebulaTitleScreenRenderer.L.sbToggleHitSize
                  )
                  || NebulaTitleScreenRenderer.isPointInRect(
                     var1, var3, NebulaTitleScreenRenderer.L.sbX, NebulaTitleScreenRenderer.L.sbHitY, NebulaTitleScreenRenderer.L.sbW, NebulaTitleScreenRenderer.L.sbH
                  )
                  || NebulaTitleScreenRenderer.isPointInRect(
                     var1,
                     var3,
                     NebulaTitleScreenRenderer.L.playerX,
                     NebulaTitleScreenRenderer.L.playerHitY,
                     NebulaTitleScreenRenderer.L.playerW,
                     NebulaTitleScreenRenderer.L.playerH
                  )
               : NebulaTitleScreenRenderer.isPointInRect(
                     var1,
                     var3,
                     NebulaTitleScreenRenderer.L.searchX,
                     NebulaTitleScreenRenderer.L.searchHitY,
                     NebulaTitleScreenRenderer.L.searchW,
                     NebulaTitleScreenRenderer.L.searchH
                  )
                  || NebulaTitleScreenRenderer.isPointInRect(
                     var1,
                     var3,
                     NebulaTitleScreenRenderer.L.playerX,
                     NebulaTitleScreenRenderer.L.playerHitY,
                     NebulaTitleScreenRenderer.L.playerW,
                     NebulaTitleScreenRenderer.L.playerH
                  );
         }
      }

      public boolean method_25401(double var1, double var3, double var5, double var7) {
         return NebulaTitleScreenRenderer.onMouseScrolled(var1, var3, var5, var7);
      }

      public boolean method_25403(class_11909 var1, double var2, double var4) {
         return NebulaTitleScreenRenderer.onMouseDragged(var1, var2, var4);
      }

      public boolean method_25406(class_11909 var1) {
         return NebulaTitleScreenRenderer.onMouseReleased(var1);
      }

      public boolean method_25404(class_11908 var1) {
         if (var1 == null) {
            return false;
         }

         int var2 = var1.comp_4795();
         if (!NebulaTitleScreenRenderer.searchFocused) {
            if (var2 == 256 && NebulaTitleScreenRenderer.isAmbientSplitViewActive()) {
               UiSounds.play(UiSounds.TAB, 1.05F);
               NebulaTitleScreenRenderer.toggleAmbientSplitMode();
               return true;
            } else {
               return false;
            }
         } else {
            boolean var3 = (var1.comp_4797() & 10) != 0;
            if (var2 == 257 || var2 == 335) {
               NebulaTitleScreenRenderer.performSearch(NebulaTitleScreenRenderer.searchText);
               return true;
            }

            if (var2 == 86 && var3) {
               class_310 var4 = class_310.method_1551();
               if (var4 != null && var4.field_1774 != null) {
                  String var5 = var4.field_1774.method_1460();
                  if (var5 != null) {
                     String var6 = (NebulaTitleScreenRenderer.searchText + var5.trim()).replaceAll("[\\r\\n]", "");
                     NebulaTitleScreenRenderer.searchText = var6.length() > 80 ? var6.substring(0, 80) : var6;
                  }
               }

               return true;
            } else if (var2 == 259) {
               if (var3) {
                  NebulaTitleScreenRenderer.searchText = "";
               } else if (!NebulaTitleScreenRenderer.searchText.isEmpty()) {
                  NebulaTitleScreenRenderer.searchText = NebulaTitleScreenRenderer.searchText.substring(0, NebulaTitleScreenRenderer.searchText.length() - 1);
               }

               return true;
            } else if (var2 == 256) {
               NebulaTitleScreenRenderer.searchFocused = false;
               return true;
            } else {
               return true;
            }
         }
      }

      public boolean method_25400(class_11905 var1) {
         if (NebulaTitleScreenRenderer.searchFocused && var1 != null) {
            String var2 = var1.method_74226();
            if (var2 != null && !var2.isEmpty() && !Character.isISOControl(var2.charAt(0)) && NebulaTitleScreenRenderer.searchText.length() < 80) {
               NebulaTitleScreenRenderer.searchText = NebulaTitleScreenRenderer.searchText + var2;
            }

            return true;
         } else {
            return false;
         }
      }

      public void method_25365(boolean var1) {
         this.focused = var1;
         if (!var1) {
            NebulaTitleScreenRenderer.searchFocused = false;
         }
      }

      public boolean method_25370() {
         return this.focused;
      }
   }

   private static final class VanillaEntry {
      final int type;
      final String label;
      final class_339 widget;

      VanillaEntry(int var1, String var2, class_339 var3) {
         this.type = var1;
         this.label = var2;
         this.widget = var3;
      }
   }
}
