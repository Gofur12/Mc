package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.Keys;
import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.gui.theme.FoxCollabArt;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.lyrics.EtherealLyricSync;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.AppVolume;
import dev.nebulamusicmusic.media.NebulaDownloader;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.NativeMusicHub;
import dev.nebulamusicmusic.media.PlaylistManager;
import dev.nebulamusicmusic.media.SpotifyWeb;
import dev.nebulamusicmusic.media.TitleCleaner;
import dev.nebulamusicmusic.media.Track;
import dev.nebulamusicmusic.render.EtherealSweepRenderer;
import dev.nebulamusicmusic.render.Fonts;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.render.Hud;
import dev.nebulamusicmusic.render.Themes;
import dev.nebulamusicmusic.render.TopBar;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class PlayerScreen extends class_437 {
   private static final int PAGE_SIZE = 5;
   private static final float LYRICS_SYNC_BAR_H = 20.0F;
   private static final String[] YTM_SUB_LABELS = new String[]{"Top Hits YT Music", "Buka App YT Music"};
   private static final String[] SP_SUB_CONN = new String[]{"Populer / Katalog", "Akun Premium", "Buka App Spotify"};
   private static final String[] SP_SUB_ANON = new String[]{"Top Chart / Populer", "Buka App Spotify"};
   private static final String[] SP_ACC_KEYS = new String[]{"back", "liked", "playlists", "recent", "devices"};
   private static final String[] SP_ACC_LABELS = new String[]{"< Katalog", "Liked", "Playlists", "Recent", "Devices"};
   private final class_437 parent;
   private final boolean blur;
   private final float[] btnHover = new float[5];
   private final float[] btnPress = new float[5];
   private final float[][] transportCoords = new float[][]{{0.0F, 12.0F}, {0.0F, 17.0F}, {0.0F, 12.0F}};
   private final String[] rightTabLabels = new String[]{"Lirik", "Spotify", "YT Music", "Musik HP", "Q (0)"};
   private final int[] rightTabColors = new int[5];
   private float openT;
   private boolean closing;
   private float scroll = -1.0F;
   private float userScroll;
   private double lastUserScroll = -10.0;
   private float[] lineY = new float[0];
   private Lyrics cachedWrapLyrics;
   private float cachedWrapW = -1.0F;
   private float cachedTotalH;
   private List<List<EtherealSweepRenderer.AlignedRow>> cachedWrapped = List.of();
   private float px;
   private float py;
   private float pw;
   private float ph;
   private float lx;
   private float lw;
   private float ly;
   private float lh;
   private float barX;
   private float barY;
   private float barW;
   private boolean seeking;
   private float seekFrac = -1.0F;
   private float barHover;
   private long seekSentAt;
   private boolean editing;
   private String timeText = "";
   private float tbX;
   private float tbY;
   private float tbW;
   private float tbH;
   private float mX;
   private float pX;
   private float jW;
   private float timeHover;
   private float vX;
   private float vY;
   private float vW;
   private float iconX;
   private boolean volDrag;
   private float volHover;
   private float volShown = -1.0F;
   private float ctlMid;
   private float ctlY;
   private int panelTab = 0;
   private boolean spotifyAccountSubmode = false;
   private boolean searchFocused = false;
   private String searchText = "";
   private int listPage = 0;
   private float hubScroll = 0.0F;
   private float queueScroll = 0.0F;
   private float spotifySubScroll = 0.0F;
   private boolean hubDragActive = false;
   private boolean hubDragMoved = false;
   private int hubDragPanel = -1;
   private double hubDragStartX = 0.0;
   private double hubDragStartY = 0.0;
   private float hubDragLastScroll = 0.0F;
   private int hubLastChannelIdx = -1;
   private String hubLastQueryKey = "";
   private int leftTab = 0;
   private boolean pickPlaylistOpen = false;
   private boolean plNameFocused = false;
   private String plNewName = "";
   private float plListScroll = 0.0F;
   private float plTrackScroll = 0.0F;
   private float plPickScroll = 0.0F;
   private int hubGenreIdx = 0;
   private String hubDiscoveryQuery = "";
   private int plGenreIdx = 0;
   private int spotifySubGenreIdx = 0;
   private int cachedQSize = -1;
   private long lastQCheckMs = 0L;
   private final IdentityHashMap<NativeAudioPlayer.NativeTrack, String> subTitleCache = new IdentityHashMap<>(32);
   private int cachedPlCount = -1;
   private String cachedPlTabLabel = "Playlist";
   private long cachedPosSec = -1L;
   private long cachedDurSec = -2L;
   private String cachedPosStr = "0:00";
   private String cachedDurStr = "--:--";
   private String cachedCombinedStr = "0:00 / --:--";
   private int cachedVolPct = -1;
   private String cachedVolStr = "";
   private String cachedHintStr;
   private String cachedNothingTitle;
   private String cachedNothingSub;
   private String cachedVolNone;
   private String cachedLyricsIdle;
   private String cachedLyricsSearch;
   private String cachedLyricsNotFound;

   public PlayerScreen() {
      this(null, false, 0);
   }

   public PlayerScreen(class_437 var1, boolean var2) {
      this(var1, var2, 0);
   }

   public PlayerScreen(class_437 var1, boolean var2, int var3) {
      super(class_2561.method_43471("nebula.player.title"));
      this.parent = var1;
      this.blur = var2;
      this.panelTab = Math.max(0, Math.min(4, var3));
      if (this.panelTab == 1) {
         NativeMusicHub.ensureInitial(NativeMusicHub.Channel.SPOTIFY, null);
         NebulaDownloader.warmIndexAsync();
      } else if (this.panelTab == 2) {
         NativeMusicHub.ensureInitial(NativeMusicHub.Channel.YTMUSIC, null);
         NebulaDownloader.warmIndexAsync();
      } else if (this.panelTab == 3) {
         NativeMusicHub.ensureInitial(NativeMusicHub.Channel.LOCAL, null);
      }
   }

   public static void openTab(class_437 var0, int var1) {
      class_310.method_1551().method_1507(new PlayerScreen(var0, false, var1));
   }

   public void method_25426() {
      UiSounds.play(UiSounds.OPEN, 0.9F);
      this.cachedHintStr = Ui.tr("nebula.player.hint");
      this.cachedNothingTitle = Ui.tr("nebula.hero.nothing_title");
      this.cachedNothingSub = Ui.tr("nebula.hero.nothing_sub");
      this.cachedVolNone = Ui.tr("nebula.player.volume_none");
      this.cachedLyricsIdle = Ui.tr("nebula.hero.preview_idle");
      this.cachedLyricsSearch = Ui.tr("nebula.lyrics.searching");
      this.cachedLyricsNotFound = Ui.tr("nebula.lyrics.not_found");
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      if (this.blur && !Gfx.isUltraPerf()) {
         this.method_57734(var1);
      }
   }

   private float leftW() {
      return Math.min(230.0F, this.pw * 0.38F);
   }

   private boolean showTailVisualizer() {
      return ConfigManager.get().foxTailVisualizer || ThemeRenderer.isFoxGlass();
   }

   private float playlistRowY() {
      return this.vY + (this.showTailVisualizer() ? 23.0F : 10.0F);
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      Anim.frame();
      this.openT = Anim.approach(this.openT, this.closing ? 0.0F : 1.0F, this.closing ? 16.0F : 9.0F);
      if (this.closing && this.openT < 0.02F) {
         this.finish();
      } else {
         float var5 = Anim.easeOutCubic(this.openT);
         boolean var6 = Gfx.isUltraPerf();
         Themes.Theme var7 = Themes.current();
         MediaManager var8 = MediaManager.get();
         Track var9 = var8.track();
         Lyrics var10 = var8.lyrics();
         long var11 = var8.positionRaw();
         if (var6) {
            Gfx.rect(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(ThemeRenderer.isTerminal() ? -587069948 : -267778032, var5));
         } else if (ThemeRenderer.isFoxGlass()) {
            Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(1376325918, var5), Col.alpha(1678183704, var5));
            FoxCollabArt.renderSnowParticles(var1, this.field_22789, this.field_22790, var5);
            FoxCollabArt.drawFoxCornerTail(var1, this.field_22789, this.field_22790, var5);
         } else if (ThemeRenderer.isGlassTheme()) {
            int var13 = 0xFF000000 | ThemeRenderer.getReGlassTintRgb();
            Gfx.gradientV(
               var1,
               0.0F,
               0.0F,
               this.field_22789,
               this.field_22790,
               Col.alpha(Col.withAlpha(Col.darken(var13, 0.35F), 130), var5),
               Col.alpha(Col.withAlpha(Col.darken(var13, 0.55F), 158), var5)
            );
         } else if (ThemeRenderer.isTerminal()) {
            Gfx.gradientV(var1, 0.0F, 0.0F, this.field_22789, this.field_22790, Col.alpha(-570292732, var5), Col.alpha(-335278840, var5));
         } else {
            Gfx.gradientV(
               var1,
               0.0F,
               0.0F,
               this.field_22789,
               this.field_22790,
               Col.alpha(Col.withAlpha(Col.darken(var7.skyTop(), 0.3F), 224), var5),
               Col.alpha(-267778032, var5)
            );
         }

         this.pw = Math.min(680, this.field_22789 - 30);
         this.ph = Math.min(380, this.field_22790 - 30);
         this.px = (this.field_22789 - this.pw) / 2.0F;
         this.py = (this.field_22790 - this.ph) / 2.0F + (1.0F - var5) * 12.0F;
         ThemeRenderer.drawPanel(var1, this.px, this.py, this.pw, this.ph, ThemeRenderer.radius(16.0F, 3.5F), var5);
         if (ThemeRenderer.isFoxGlass()) {
            FoxCollabArt.drawFoxPanelEars(var1, this.px, this.py, this.pw, var5);
         }

         float var25 = this.leftW();
         this.drawLeftPanelTabs(var1, var25, var2, var3, var5);
         if (this.leftTab == 0) {
            this.drawLeftPlayer(var1, var25, var8, var9, var11, var2, var3, var5, var6, var7);
         } else {
            this.drawLeftPlaylists(var1, var25, var8, var9, var2, var3, var5, var7);
         }

         this.lx = this.px + var25 + 16.0F;
         this.lw = this.pw - var25 - 32.0F;
         this.ly = this.py + 16.0F;
         this.lh = this.ph - 32.0F;
         ThemeRenderer.drawGlassContainer(var1, this.lx, this.ly, this.lw, this.lh, ThemeRenderer.radius(12.0F, 3.0F), var5);
         float var14 = 26.0F;
         this.drawPanelTabs(var1, var2, var3, var5);
         float var15 = this.ly + var14;
         float var16 = this.lh - var14;
         var1.method_44379((int)this.lx, (int)var15, (int)Math.ceil(this.lx + this.lw), (int)Math.ceil(this.ly + this.lh));
         if (this.panelTab == 0) {
            this.drawLyricsSyncBar(var1, var8, var9, var15, var2, var3, var5);
            float var17 = var15 + 20.0F;
            float var18 = Math.max(24.0F, var16 - 20.0F);
            var1.method_44379((int)this.lx, (int)var17, (int)Math.ceil(this.lx + this.lw), (int)Math.ceil(this.ly + this.lh));

            try {
               if (var10 != null && !var10.lines.isEmpty()) {
                  boolean var28 = var8.isPlaybackReady();
                  long var20 = !var28 && !var8.hasPlaybackStarted() ? -1L : var8.position();
                  this.drawLyrics(var1, var10, var20, var2, var3, var5, var7, var17, var18, var6);
               } else {
                  String var19 = var9 == null
                     ? this.cachedLyricsIdle
                     : (var8.lyricsState() == MediaManager.LyricsState.SEARCHING ? this.cachedLyricsSearch : this.cachedLyricsNotFound);
                  Gfx.textCentered(
                     var1,
                     var19 != null ? var19 : "",
                     Ui.FB,
                     this.lx + this.lw / 2.0F,
                     var17 + var18 / 2.0F - 5.0F,
                     10.0F,
                     Col.alpha(ThemeRenderer.getTextMuted(), var5)
                  );
               }
            } finally {
               var1.method_44380();
            }
         } else if (this.panelTab == 1 && this.spotifyAccountSubmode) {
            this.drawSpotifyWebSubPanel(var1, var15, var16, var2, var3, var5);
         } else if (this.panelTab == 4) {
            this.drawQueuePanel(var1, var15, var16, var2, var3, var5);
         } else {
            this.drawNativeHubPanel(var1, var15, var16, var2, var3, var5, this.channelForTab());
         }

         var1.method_44380();
         if (this.panelTab == 0 && !var6 && !ThemeRenderer.isGlassTheme()) {
            Gfx.gradientV(var1, this.lx, var15 + 20.0F, this.lw, 12.0F, Col.alpha(1610612736, var5), 0);
            Gfx.gradientV(var1, this.lx, this.ly + this.lh - 12.0F, this.lw, 12.0F, 0, Col.alpha(1610612736, var5));
         }

         Gfx.text(
            var1,
            this.cachedHintStr != null ? this.cachedHintStr : "",
            Ui.F,
            this.px + 14.0F,
            this.py + this.ph - 11.0F,
            5.6F,
            Col.alpha(ThemeRenderer.getTextMuted(), var5)
         );
         float var26 = Gfx.textWidth(ThemeRenderer.getTheme().displayName, Ui.FB, 6.0F) + 23.0F;
         float var27 = this.px + this.pw - var26 - 14.0F;
         float var29 = this.py + this.ph - 14.0F;
         ThemeRenderer.drawThemeBadge(var1, var27, var29, var26, 12.0F, Ui.inside(var2, var3, var27, var29, var26, 12.0F), var5);
      }
   }

   private void drawLeftPanelTabs(class_332 var1, float var2, double var3, double var5, float var7) {
      int var8 = PlaylistManager.get().playlists().size();
      if (var8 != this.cachedPlCount) {
         this.cachedPlCount = var8;
         this.cachedPlTabLabel = var8 > 0 ? "Playlist (" + var8 + ")" : "Playlist";
      }

      float var9 = this.px + 10.0F;
      float var10 = this.py + 12.0F;
      float var11 = var2 - 12.0F;
      float var12 = (var11 - 4.0F) / 2.0F;
      float var13 = 15.0F;
      int var14 = ThemeRenderer.getAccent();

      for (int var15 = 0; var15 < 2; var15++) {
         float var16 = var9 + var15 * (var12 + 4.0F);
         boolean var17 = this.leftTab == var15;
         boolean var18 = Ui.inside(var3, var5, var16, var10, var12, var13);
         ThemeRenderer.drawPill(var1, var16, var10, var12, var13, 7.0F, var17, var18, var7);
         String var19 = var15 == 0 ? "Pemutar" : this.cachedPlTabLabel;
         Gfx.textCentered(var1, var19, Ui.FB, var16 + var12 / 2.0F, var10 + 4.2F, 6.0F, Col.alpha(ThemeRenderer.getPillText(var17), var7));
      }
   }

   private void drawLeftPlayer(
      class_332 var1, float var2, MediaManager var3, Track var4, long var5, double var7, double var9, float var11, boolean var12, Themes.Theme var13
   ) {
      float var25 = this.py + 31.0F;
      float var26 = Math.max(48.0F, Math.min(var2 - 50.0F, this.ph - 236.0F));
      float var27 = this.px + (var2 - var26) / 2.0F + 4.0F;
      float var28 = var25;
      float var29 = this.px + var2 / 2.0F + 4.0F;
      if (!var12) {
         Gfx.glow(var1, var27, var28, var26, var26, 14.0F, 8.0F, Col.alpha(var13.a(), var11 * (0.25F + 0.25F * Hud.beat)));
      }

      if (CoverArt.ready()) {
         CoverArt.draw(var1, var27, var28, var26, var11);
         Gfx.roundOutline(var1, var27, var28, var26, var26, 6.0F, 0.6F, Col.alpha(822083583, var11));
      } else if (ThemeRenderer.isFoxGlass()) {
         FoxCollabArt.drawSleepingFoxCover(var1, var27, var28, var26, 12.0F, var11, var4 != null && var4.playing);
      } else {
         if (var12) {
            Gfx.round(var1, var27, var28, var26, var26, 12.0F, Col.alpha(var13.skyTop(), var11));
         } else {
            Gfx.roundGradient(var1, var27, var28, var26, var26, 14.0F, Col.alpha(var13.skyTop(), var11), Col.alpha(var13.skyBottom(), var11));
         }

         float var30 = var26 * 0.33F;
         double var31 = Anim.seconds() * (var4 != null && var4.playing ? 1.4 : 0.0);
         Gfx.circle(var1, var27 + var26 / 2.0F, var28 + var26 / 2.0F, var30, Col.alpha(ThemeRenderer.getSurfaceBg(), var11));
         Gfx.circle(var1, var27 + var26 / 2.0F, var28 + var26 / 2.0F, var30 * 0.72F, Col.alpha(ThemeRenderer.getSurfaceAltBg(), var11));
         Gfx.circle(
            var1,
            var27 + var26 / 2.0F + (float)Math.cos(var31) * var30 * 0.5F,
            var28 + var26 / 2.0F + (float)Math.sin(var31) * var30 * 0.5F,
            var30 * 0.08F,
            Col.alpha(-2130706433, var11)
         );
         Gfx.circle(var1, var27 + var26 / 2.0F, var28 + var26 / 2.0F, var30 * 0.25F, Col.alpha(var13.a(), var11));
      }

      boolean var76 = var3.isBuffering();
      boolean var77 = var3.isPlaybackReady();
      String var32 = var4 != null && var4.sourceApp != null && !var4.sourceApp.isEmpty() ? var4.sourceApp : var3.connectingSource();
      boolean var33 = "Spotify".equals(var32);
      boolean var34 = "YT Music".equals(var32);
      boolean var24 = "Browser".equals(var32) || "YouTube".equals(var32);
      int var36 = var33 ? -14756000 : (var34 ? -65485 : (var24 ? -45499 : ThemeRenderer.getAccent()));
      int var23 = var36;
      if (NativeAudioPlayer.get().isActive() || var76 || var4 != null) {
         NativeAudioPlayer.NativeTrack var22 = NativeAudioPlayer.get().activeTrack();
         String var21;
         int var37;
         if (var76) {
            var21 = NativeAudioPlayer.get().isActive() ? "Memuat audio..." : "Connecting " + (var24 ? "YouTube" : var32) + "...";
            var37 = -10496;
         } else if (NativeAudioPlayer.get().isActive()) {
            var21 = (var22 != null ? var22.platform : "Native") + (var22 != null && var22.preview ? " • Preview" : " • Full");
            var37 = ThemeRenderer.getAccent();
         } else {
            var21 = (var24 ? "YouTube" : var32) + (var77 ? " • Live" : " • Paused");
            var37 = var23;
         }

         boolean var38 = var33 || var34 || var24;
         float var39 = var38 ? 14.0F : 0.0F;
         float var40 = Math.min(var26 - 8.0F, Gfx.textWidth(var21, Ui.FB, 5.4F) + 10.0F + var39);
         Gfx.round(var1, var27 + 4.0F, var28 + 4.0F, var40, 13.0F, 6.0F, Col.alpha(-938535126, var11));
         if (var76) {
            Gfx.roundOutline(var1, var27 + 4.0F, var28 + 4.0F, var40, 13.0F, 6.0F, 0.5F, Col.alpha(-10496, var11 * 0.6F));
         }

         if (var38) {
            float var20 = var27 + 11.5F;
            float var19 = var28 + 10.5F;
            if (var76) {
               TopBar.drawConnectingRing(var1, var20, var19, 5.2F, var23, var11);
            }

            Gfx.image(
               var1,
               Nebula.id(var33 ? "textures/gui/logos/spotify.png" : (var34 ? "textures/gui/logos/ytmusic.png" : "textures/gui/logos/youtube.png")),
               128,
               128,
               var20 - 4.0F,
               var19 - 4.0F,
               8.0F,
               8.0F,
               Col.alpha(-1, var11)
            );
         }

         Gfx.text(
            var1,
            Gfx.ellipsize(var21, Ui.FB, 5.4F, var40 - var39 - 6.0F),
            Ui.FB,
            var27 + 4.0F + (var38 ? 17.5F : 5.0F),
            var28 + 7.5F,
            5.4F,
            Col.alpha(var37, var11)
         );
      }

      if (var4 != null && !this.pickPlaylistOpen) {
         String var78 = TitleCleaner.normalizeGenreOrDefault(var4.genre);
         String var80 = TitleCleaner.shortGenreLabel(var78);
         int var82 = TitleCleaner.genreAccentColor(var78);
         float var84 = Math.min(var26 - 8.0F, Math.max(22.0F, Gfx.textWidth(var80, Ui.FB, 5.0F) + 9.0F));
         float var41 = 11.5F;
         float var42 = var27 + var26 - var84 - 4.0F;
         float var43 = var28 + var26 - var41 - 4.0F;
         boolean var44 = Ui.inside(var7, var9, var42, var43, var84, var41);
         ThemeRenderer.drawGlassActionPill(var1, var42, var43, var84, var41, 5.0F, true, var44, false, var82, var11);
         Gfx.textCentered(var1, var80, Ui.FB, var42 + var84 / 2.0F, var43 + 3.1F, 5.0F, Col.alpha(-1, var11));
      }

      if (this.pickPlaylistOpen) {
         this.drawPlaylistPickerOverlay(var1, this.px + 10.0F, var28, var2 - 12.0F, var26 + 24.0F, var7, var9, var11);
      }

      float var79 = var28 + var26 + 7.0F;
      String var81 = var4 == null ? (this.cachedNothingTitle != null ? this.cachedNothingTitle : "Tidak ada musik") : var4.title;
      String var75 = var4 == null ? (this.cachedNothingSub != null ? this.cachedNothingSub : "") : var4.artist;
      Gfx.textCentered(var1, Gfx.ellipsize(var81, Ui.FB, 11.2F, var2 - 18.0F), Ui.FB, var29, var79, 11.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var11));
      Gfx.textCentered(var1, Gfx.ellipsize(var75, Ui.F, 7.6F, var2 - 18.0F), Ui.F, var29, var79 + 13.5F, 7.6F, Col.alpha(ThemeRenderer.getTextMuted(), var11));
      this.barW = var2 - 34.0F;
      this.barX = var29 - this.barW / 2.0F;
      this.barY = var79 + 26.5F;
      long var83 = var4 == null ? 0L : var4.durationMs;
      boolean var85 = var83 > 0L && Ui.inside(var7, var9, this.barX - 4.0F, this.barY - 6.0F, this.barW + 8.0F, 12.0F);
      this.barHover = Anim.approach(this.barHover, !var85 && !this.seeking ? 0.0F : 1.0F, 14.0F);
      float var74 = var83 > 0L ? Math.max(0.0F, Math.min(1.0F, (float)var5 / (float)var83)) : 0.0F;
      if (this.seeking) {
         var74 = this.seekFrac;
      } else if (this.seekFrac >= 0.0F && System.currentTimeMillis() - this.seekSentAt < 900L) {
         var74 = this.seekFrac;
      } else {
         this.seekFrac = -1.0F;
      }

      float var73 = 3.0F + this.barHover * 1.2F;
      Gfx.round(var1, this.barX, this.barY - var73 / 2.0F, this.barW, var73, var73 / 2.0F, Col.alpha(ThemeRenderer.getTrackBg(), var11));
      if (var74 > 0.0F) {
         if (var12) {
            Gfx.round(var1, this.barX, this.barY - var73 / 2.0F, Math.max(var73, this.barW * var74), var73, var73 / 2.0F, Col.alpha(var13.a(), var11));
         } else {
            Gfx.roundGradient(
               var1,
               this.barX,
               this.barY - var73 / 2.0F,
               Math.max(var73, this.barW * var74),
               var73,
               var73 / 2.0F,
               Col.alpha(var13.a(), var11),
               Col.alpha(var13.b(), var11)
            );
         }
      }

      float var86 = 3.2F + this.barHover * 1.6F;
      if (!var12 && this.barHover > 0.02F) {
         Gfx.glow(
            var1,
            this.barX + this.barW * var74 - var86,
            this.barY - var86,
            var86 * 2.0F,
            var86 * 2.0F,
            var86,
            3.0F,
            Col.alpha(var13.a(), var11 * 0.4F * this.barHover)
         );
      }

      Gfx.circle(
         var1,
         this.barX + this.barW * var74,
         this.barY,
         var86,
         Col.alpha(ThemeRenderer.isGlassTheme() ? ThemeRenderer.getTextPrimary() : -1, var11 * (0.6F + 0.4F * this.barHover))
      );
      long var87 = var83 > 0L ? (long)(var74 * (float)var83) : Math.max(0L, var5);
      long var46 = Math.max(0L, var87 / 1000L);
      long var17 = var83 > 0L ? var83 / 1000L : -1L;
      if (var46 != this.cachedPosSec || var17 != this.cachedDurSec) {
         this.cachedPosSec = var46;
         this.cachedDurSec = var17;
         this.cachedPosStr = Gfx.formatTime(var87);
         this.cachedDurStr = var83 > 0L ? Gfx.formatTime(var83) : "--:--";
         this.cachedCombinedStr = this.cachedPosStr + " / " + this.cachedDurStr;
      }

      Gfx.text(
         var1,
         this.cachedPosStr,
         Ui.F,
         this.barX,
         this.barY + 5.0F,
         6.2F,
         Col.alpha(this.seeking ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var11)
      );
      Gfx.text(
         var1,
         this.cachedDurStr,
         Ui.F,
         this.barX + this.barW - Gfx.textWidth(this.cachedDurStr, Ui.F, 6.2F),
         this.barY + 5.0F,
         6.2F,
         Col.alpha(ThemeRenderer.getTextMuted(), var11)
      );
      this.tbH = 12.5F;
      this.tbY = this.barY + 14.0F;
      String var50 = this.editing ? this.timeText + (System.currentTimeMillis() / 450L % 2L == 0L ? "|" : " ") : this.cachedCombinedStr;
      this.tbW = Math.max(62.0F, Gfx.textWidth(var50, Ui.FB, 6.6F) + 16.0F);
      this.tbX = var29 - this.tbW / 2.0F;
      this.jW = 24.0F;
      this.mX = this.tbX - this.jW - 5.0F;
      this.pX = this.tbX + this.tbW + 5.0F;
      boolean var51 = Ui.inside(var7, var9, this.tbX, this.tbY, this.tbW, this.tbH);
      this.timeHover = Anim.approach(this.timeHover, !var51 && !this.editing ? 0.0F : 1.0F, 14.0F);
      Gfx.round(
         var1,
         this.tbX,
         this.tbY,
         this.tbW,
         this.tbH,
         6.0F,
         Col.alpha(Col.lerp(ThemeRenderer.getSurfaceBg(), ThemeRenderer.getSurfaceHoverBg(), this.timeHover), var11)
      );
      Gfx.roundOutline(
         var1,
         this.tbX,
         this.tbY,
         this.tbW,
         this.tbH,
         6.0F,
         this.editing ? 1.0F : 0.5F,
         Col.alpha(this.editing ? ThemeRenderer.getAccent() : ThemeRenderer.getBorder(), var11)
      );
      Gfx.textCentered(
         var1,
         var50,
         Ui.FB,
         var29,
         this.tbY + (this.tbH - 6.6F) / 2.0F,
         6.6F,
         Col.alpha(this.editing ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var11)
      );

      for (int var52 = 0; var52 < 2; var52++) {
         float var53 = var52 == 0 ? this.mX : this.pX;
         boolean var16 = Ui.inside(var7, var9, var53, this.tbY, this.jW, this.tbH);
         Gfx.round(var1, var53, this.tbY, this.jW, this.tbH, 6.0F, Col.alpha(var16 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg(), var11));
         Gfx.textCentered(
            var1,
            var52 == 0 ? "-10" : "+10",
            Ui.FB,
            var53 + this.jW / 2.0F,
            this.tbY + (this.tbH - 6.2F) / 2.0F,
            6.2F,
            Col.alpha(ThemeRenderer.getTextMuted(), var11)
         );
      }

      float var88 = Math.min(this.py + this.ph - (this.showTailVisualizer() ? 74.0F : 62.0F), this.tbY + this.tbH + 21.0F);
      this.ctlMid = var29;
      this.ctlY = var88;
      boolean var89 = NativeAudioPlayer.get().isActive() ? NativeAudioPlayer.get().shuffle() : SpotifyWeb.shuffle();
      boolean var72 = Ui.inside(var7, var9, var29 - 72.0F - 10.0F, var88 - 10.0F, 20.0F, 20.0F);
      this.btnHover[4] = Anim.approach(this.btnHover[4], var72 ? 1.0F : 0.0F, 14.0F);
      this.btnPress[4] = Anim.approach(this.btnPress[4], 0.0F, 9.0F);
      int var54 = var89 ? -14756000 : Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), this.btnHover[4]);
      Gfx.circle(var1, var29 - 72.0F, var88, 9.5F, Col.alpha(var72 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg(), var11));
      Gfx.textCentered(var1, "SHF", Ui.FB, var29 - 72.0F, var88 - 2.8F, 5.4F, Col.alpha(var54, var11));
      if (var89) {
         Gfx.circle(var1, var29 - 72.0F, var88 + 10.5F, 1.2F, Col.alpha(-14756000, var11));
      }

      this.button(var1, 0, var29 - 40.0F, var88, 12.0F, "prev", false, var7, var9, var11, var12);
      this.button(var1, 1, var29, var88, 16.5F, !var77 && (var4 == null || !var4.playing) ? "play" : "pause", true, var7, var9, var11, var12);
      this.button(var1, 2, var29 + 40.0F, var88, 12.0F, "next", false, var7, var9, var11, var12);
      int var55 = var3.repeat();
      int var56 = -14756000;
      boolean var57 = Ui.inside(var7, var9, var29 + 72.0F - 9.0F, var88 - 9.0F, 18.0F, 18.0F);
      if (var57 && this.btnHover[3] < 0.05F) {
         UiSounds.play(UiSounds.HOVER, 1.2F);
      }

      this.btnHover[3] = Anim.approach(this.btnHover[3], var57 ? 1.0F : 0.0F, 14.0F);
      this.btnPress[3] = Anim.approach(this.btnPress[3], 0.0F, 9.0F);
      float var58 = 9.0F * (1.0F + this.btnHover[3] * 0.08F - this.btnPress[3] * 0.14F);
      int var59 = var55 == 0 ? Col.lerp(ThemeRenderer.getTextMuted(), ThemeRenderer.getTextPrimary(), this.btnHover[3]) : var56;
      Icons.draw(var1, var55 == 1 ? "repeat_one" : "repeat", var29 + 72.0F, var88 - 0.5F, var58 * 1.3F, Col.alpha(var59, var11));
      if (var55 != 0) {
         Gfx.circle(var1, var29 + 72.0F, var88 + var58 + 1.5F, 1.2F, Col.alpha(var56, var11));
      }

      this.vY = var88 + 23.0F;
      this.vW = var2 - 70.0F;
      this.vX = var29 - this.vW / 2.0F + 8.0F;
      this.iconX = this.vX - 14.0F;
      float var60 = AppVolume.get();
      if (!this.volDrag) {
         this.volShown = var60;
      }

      boolean var61 = this.volShown >= 0.0F;
      boolean var62 = var61 && Ui.inside(var7, var9, this.vX - 4.0F, this.vY - 6.0F, this.vW + 8.0F, 12.0F);
      this.volHover = Anim.approach(this.volHover, !var62 && !this.volDrag ? 0.0F : 1.0F, 14.0F);
      boolean var63 = AppVolume.muted();
      Icons.draw(
         var1,
         !var63 && (!var61 || !(this.volShown < 0.01F)) ? "volume" : "mute",
         this.iconX,
         this.vY,
         9.0F,
         Col.alpha(var61 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var11)
      );
      if (var61) {
         float var15 = 3.0F + this.volHover * 1.2F;
         float var14 = var63 ? 0.0F : this.volShown;
         Gfx.round(var1, this.vX, this.vY - var15 / 2.0F, this.vW, var15, var15 / 2.0F, Col.alpha(ThemeRenderer.getTrackBg(), var11));
         if (var14 > 0.0F) {
            Gfx.round(
               var1,
               this.vX,
               this.vY - var15 / 2.0F,
               Math.max(var15, this.vW * var14),
               var15,
               var15 / 2.0F,
               Col.alpha(ThemeRenderer.isGlassTheme() && ThemeRenderer.isReGlassLight() ? ThemeRenderer.getAccent() : -1, var11 * 0.85F)
            );
         }

         Gfx.circle(
            var1,
            this.vX + this.vW * var14,
            this.vY,
            3.0F + this.volHover * 1.4F,
            Col.alpha(ThemeRenderer.isGlassTheme() ? ThemeRenderer.getTextPrimary() : -1, var11)
         );
         int var64 = Math.round(var14 * 100.0F);
         if (var64 != this.cachedVolPct) {
            this.cachedVolPct = var64;
            this.cachedVolStr = var64 + "%";
         }

         Gfx.text(var1, this.cachedVolStr, Ui.F, this.vX + this.vW + 6.0F, this.vY - 3.1F, 6.2F, Col.alpha(ThemeRenderer.getTextMuted(), var11));
      } else {
         Gfx.text(
            var1, this.cachedVolNone != null ? this.cachedVolNone : "", Ui.F, this.vX, this.vY - 3.1F, 6.2F, Col.alpha(ThemeRenderer.getTextMuted(), var11)
         );
      }

      float var70 = this.px + 14.0F;
      float var90 = var2 - 20.0F;
      if (this.showTailVisualizer()) {
         float var65 = NativeAudioPlayer.get().liveAmplitude();
         float var66 = NativeAudioPlayer.get().liveBass();
         boolean var67 = var77 || var4 != null && var4.playing;
         FoxCollabArt.drawFoxTailVisualizer(var1, var70 + 2.0F, this.vY + 9.0F, var90 - 4.0F, 11.0F, var65, var66, var67, var11);
      }

      float var71 = this.playlistRowY();
      float var91 = Math.min(48.0F, var90 * 0.3F);
      float var92 = var90 - var91 - 4.0F;
      boolean var93 = Ui.inside(var7, var9, var70, var71, var92, 14.5F);
      boolean var68 = Ui.inside(var7, var9, var70 + var92 + 4.0F, var71, var91, 14.5F);
      int var69 = ThemeRenderer.getAccent();
      Gfx.round(
         var1,
         var70,
         var71,
         var92,
         14.5F,
         6.5F,
         Col.alpha(this.pickPlaylistOpen ? var69 : (var93 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()), var11)
      );
      Gfx.roundOutline(var1, var70, var71, var92, 14.5F, 6.5F, 0.5F, Col.alpha(this.pickPlaylistOpen ? var69 : ThemeRenderer.getBorder(), var11));
      Gfx.textCentered(
         var1,
         this.pickPlaylistOpen ? "Tutup Pilihan" : "+ Add to Playlist",
         Ui.FB,
         var70 + var92 / 2.0F,
         var71 + 4.0F,
         5.8F,
         Col.alpha(this.pickPlaylistOpen ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextPrimary(), var11)
      );
      Gfx.round(var1, var70 + var92 + 4.0F, var71, var91, 14.5F, 6.5F, Col.alpha(var68 ? var69 : ThemeRenderer.getSurfaceAltBg(), var11));
      Gfx.textCentered(
         var1,
         "+ Cepat",
         Ui.FB,
         var70 + var92 + 4.0F + var91 / 2.0F,
         var71 + 4.0F,
         5.8F,
         Col.alpha(var68 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextMuted(), var11)
      );
   }

   private void drawPlaylistPickerOverlay(class_332 var1, float var2, float var3, float var4, float var5, double var6, double var8, float var10) {
      Gfx.round(
         var1, var2, var3, var4, var5, 8.0F, Col.alpha(ThemeRenderer.isGlassTheme() ? ThemeRenderer.getPanelBg() : -15593447, Math.min(1.0F, var10 * 0.96F))
      );
      Gfx.roundOutline(var1, var2, var3, var4, var5, 8.0F, 0.8F, Col.alpha(ThemeRenderer.getAccent(), var10 * 0.85F));
      Gfx.text(var1, "Pilih Playlist Target", Ui.FB, var2 + 7.0F, var3 + 6.0F, 6.4F, Col.alpha(ThemeRenderer.getTextPrimary(), var10));
      boolean var12 = Ui.inside(var6, var8, var2 + var4 - 18.0F, var3 + 3.0F, 15.0F, 13.0F);
      Gfx.round(var1, var2 + var4 - 18.0F, var3 + 3.0F, 15.0F, 13.0F, 4.0F, Col.alpha(var12 ? -2349530 : ThemeRenderer.getSurfaceBg(), var10));
      Gfx.textCentered(var1, "X", Ui.FB, var2 + var4 - 10.5F, var3 + 6.0F, 6.0F, Col.alpha(var12 ? -1 : ThemeRenderer.getTextPrimary(), var10));
      List var13 = PlaylistManager.get().playlists();
      float var14 = var3 + 20.0F;
      float var15 = Math.max(24.0F, var5 - 42.0F);
      var1.method_44379((int)var2 + 4, (int)var14, (int)Math.ceil(var2 + var4 - 4.0F), (int)Math.ceil(var14 + var15));
      if (var13.isEmpty()) {
         Gfx.textCentered(
            var1, "Belum ada playlist", Ui.F, var2 + var4 / 2.0F, var14 + var15 / 2.0F - 3.0F, 6.0F, Col.alpha(ThemeRenderer.getTextMuted(), var10)
         );
      } else {
         float var11 = 16.0F;
         float var16 = Math.max(0.0F, var13.size() * (var11 + 2.0F) - var15);
         this.plPickScroll = Math.max(0.0F, Math.min(var16, this.plPickScroll));

         for (int var17 = 0; var17 < var13.size(); var17++) {
            float var18 = var14 + var17 * (var11 + 2.0F) - this.plPickScroll;
            if (!(var18 + var11 < var14) && !(var18 > var14 + var15)) {
               PlaylistManager.Playlist var19 = (PlaylistManager.Playlist)var13.get(var17);
               boolean var20 = Ui.inside(var6, var8, var2 + 5.0F, var18, var4 - 10.0F, var11);
               Gfx.round(
                  var1,
                  var2 + 5.0F,
                  var18,
                  var4 - 10.0F,
                  var11,
                  5.0F,
                  Col.alpha(var20 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg(), var10)
               );
               Gfx.text(
                  var1,
                  Gfx.ellipsize(var19.name, Ui.FB, 6.2F, var4 - 42.0F),
                  Ui.FB,
                  var2 + 10.0F,
                  var18 + 4.8F,
                  6.2F,
                  Col.alpha(ThemeRenderer.getTextPrimary(), var10)
               );
               Gfx.text(var1, "+" + var19.tracks.size(), Ui.F, var2 + var4 - 26.0F, var18 + 4.8F, 5.8F, Col.alpha(ThemeRenderer.getAccent(), var10));
            }
         }
      }

      var1.method_44380();
      float var21 = var3 + var5 - 18.0F;
      boolean var22 = Ui.inside(var6, var8, var2 + 5.0F, var21, var4 - 10.0F, 14.0F);
      Gfx.round(
         var1,
         var2 + 5.0F,
         var21,
         var4 - 10.0F,
         14.0F,
         5.0F,
         Col.alpha(var22 ? Col.brighten(ThemeRenderer.getAccent(), 0.1F) : ThemeRenderer.getAccent(), var10)
      );
      Gfx.textCentered(var1, "+ Buat Baru & Simpan", Ui.FB, var2 + var4 / 2.0F, var21 + 3.8F, 5.8F, Col.alpha(ThemeRenderer.getOnAccentText(), var10));
   }

   private void drawLeftPlaylists(class_332 var1, float var2, MediaManager var3, Track var4, double var5, double var7, float var9, Themes.Theme var10) {
      float var20 = this.px + 10.0F;
      float var21 = this.py + 31.0F;
      float var22 = var2 - 12.0F;
      float var23 = this.ph - 49.0F;
      int var24 = ThemeRenderer.getAccent();
      PlaylistManager var25 = PlaylistManager.get();
      var1.method_44379((int)var20 - 2, (int)var21 - 1, (int)Math.ceil(var20 + var22 + 2.0F), (int)Math.ceil(var21 + var23 + 1.0F));
      float var26 = 38.0F;
      float var27 = var22 - var26 - 4.0F;
      Gfx.round(var1, var20, var21, var27, 16.0F, 5.5F, Col.alpha(ThemeRenderer.getInputBg(), var9));
      Gfx.roundOutline(
         var1, var20, var21, var27, 16.0F, 5.5F, this.plNameFocused ? 1.0F : 0.5F, Col.alpha(this.plNameFocused ? var24 : ThemeRenderer.getBorder(), var9)
      );
      String var28 = this.plNewName.isEmpty() && !this.plNameFocused
         ? "Nama playlist baru..."
         : this.plNewName + (this.plNameFocused && System.currentTimeMillis() / 450L % 2L == 0L ? "|" : "");
      Gfx.text(
         var1,
         Gfx.ellipsize(var28, Ui.F, 6.0F, var27 - 8.0F),
         Ui.F,
         var20 + 5.0F,
         var21 + 5.0F,
         6.0F,
         Col.alpha(this.plNewName.isEmpty() && !this.plNameFocused ? ThemeRenderer.getTextMuted() : ThemeRenderer.getTextPrimary(), var9)
      );
      boolean var29 = Ui.inside(var5, var7, var20 + var27 + 4.0F, var21, var26, 16.0F);
      Gfx.round(var1, var20 + var27 + 4.0F, var21, var26, 16.0F, 5.5F, Col.alpha(var29 ? Col.brighten(var24, 0.1F) : var24, var9));
      Gfx.textCentered(var1, "+ Buat", Ui.FB, var20 + var27 + 4.0F + var26 / 2.0F, var21 + 4.8F, 6.0F, Col.alpha(ThemeRenderer.getOnAccentText(), var9));
      String var30 = this.currentFilterChip(this.plGenreIdx);
      float var31 = var21 + 18.0F;
      this.drawGenreFilterStrip(var1, var20, var31, var22, 13.0F, this.plGenreIdx, 4.7F, var24, var5, var7, var9);
      List var32 = var25.playlists();
      List var33 = this.filteredPlaylists(var32);
      PlaylistManager.Playlist var34 = var25.selectedPlaylist();
      float var35 = var21 + 33.0F;
      float var36 = 42.0F;
      Gfx.round(var1, var20, var35, var22, var36, 7.0F, Col.alpha(ThemeRenderer.getSubPanelBg(), var9));
      var1.method_44379((int)var20 + 2, (int)var35 + 2, (int)Math.ceil(var20 + var22 - 2.0F), (int)Math.ceil(var35 + var36 - 2.0F));
      if (var33.isEmpty()) {
         String var37 = var32.isEmpty() ? "Kosong — ketik nama & + Buat" : "Tidak ada playlist genre " + TitleCleaner.shortGenreLabel(var30);
         Gfx.textCentered(var1, var37, Ui.F, var20 + var22 / 2.0F, var35 + 17.0F, 5.6F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      } else {
         float var19 = 15.5F;
         float var18 = Math.max(0.0F, var33.size() * (var19 + 2.0F) - (var36 - 4.0F));
         this.plListScroll = Math.max(0.0F, Math.min(var18, this.plListScroll));

         for (int var72 = 0; var72 < var33.size(); var72++) {
            float var17 = var35 + 3.0F + var72 * (var19 + 2.0F) - this.plListScroll;
            if (!(var17 + var19 < var35) && !(var17 > var35 + var36)) {
               PlaylistManager.Playlist var38 = (PlaylistManager.Playlist)var33.get(var72);
               boolean var16 = var34 != null && var34.id.equals(var38.id);
               boolean var15 = var38.id.equals(NativeAudioPlayer.get().activePlaylistId()) && NativeAudioPlayer.get().isActive();
               float var39 = 14.0F;
               float var40 = var22 - var39 - 8.0F;
               String var41 = TitleCleaner.normalizeGenreOrDefault(var38.genre);
               String var42 = TitleCleaner.shortGenreLabel(var41);
               int var43 = TitleCleaner.genreAccentColor(var41);
               float var44 = 26.0F;
               float var45 = var20 + var40 - var44 - 2.0F;
               boolean var46 = Ui.inside(var5, var7, var20 + 3.0F, var17, var40, var19);
               boolean var47 = Ui.inside(var5, var7, var45, var17 + 1.5F, var44, var19 - 3.0F);
               boolean var14 = Ui.inside(var5, var7, var20 + 5.0F + var40, var17, var39, var19);
               Gfx.round(
                  var1,
                  var20 + 3.0F,
                  var17,
                  var40,
                  var19,
                  4.5F,
                  Col.alpha(
                     var16 ? Col.lerp(ThemeRenderer.getSurfaceBg(), var24, 0.25F) : (var46 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()),
                     var9
                  )
               );
               if (var16) {
                  Gfx.roundOutline(var1, var20 + 3.0F, var17, var40, var19, 4.5F, 0.7F, Col.alpha(var24, var9));
               }

               Gfx.text(
                  var1,
                  Gfx.ellipsize(var38.name, Ui.FB, 5.8F, Math.max(24.0F, var40 - var44 - 28.0F)),
                  Ui.FB,
                  var20 + 7.0F,
                  var17 + 4.5F,
                  5.8F,
                  Col.alpha(var15 ? var24 : ThemeRenderer.getTextPrimary(), var9)
               );
               Gfx.text(var1, var38.tracks.size() + " lg", Ui.F, var45 - 20.0F, var17 + 4.5F, 5.2F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
               ThemeRenderer.drawGlassActionPill(var1, var45, var17 + 2.0F, var44, var19 - 4.0F, 4.0F, true, var47, false, var43, var9);
               Gfx.textCentered(var1, var42, Ui.FB, var45 + var44 / 2.0F, var17 + 4.6F, 4.7F, Col.alpha(-1, var9));
               Gfx.round(var1, var20 + 5.0F + var40, var17, var39, var19, 4.5F, Col.alpha(var14 ? -2349530 : ThemeRenderer.getSurfaceAltBg(), var9));
               Gfx.textCentered(
                  var1, "X", Ui.FB, var20 + 5.0F + var40 + var39 / 2.0F, var17 + 4.5F, 5.4F, Col.alpha(var14 ? -1 : ThemeRenderer.getTextPrimary(), var9)
               );
            }
         }
      }

      var1.method_44380();
      float var71 = var35 + var36 + 3.0F;
      float var70 = 15.5F;
      float var73 = var22 * 0.44F;
      float var69 = 28.0F;
      float var74 = var22 - var73 - var69 - 6.0F;
      boolean var68 = Ui.inside(var5, var7, var20, var71, var73, var70);
      Gfx.round(var1, var20, var71, var73, var70, 5.5F, Col.alpha(var68 ? Col.brighten(var24, 0.1F) : var24, var9));
      Gfx.textCentered(var1, "Putar Playlist", Ui.FB, var20 + var73 / 2.0F, var71 + 4.5F, 5.8F, Col.alpha(ThemeRenderer.getOnAccentText(), var9));
      boolean var67 = NativeAudioPlayer.get().isActive() ? NativeAudioPlayer.get().shuffle() : SpotifyWeb.shuffle();
      boolean var75 = Ui.inside(var5, var7, var20 + var73 + 3.0F, var71, var69, var70);
      Gfx.round(
         var1,
         var20 + var73 + 3.0F,
         var71,
         var69,
         var70,
         5.5F,
         Col.alpha(var67 ? -14756000 : (var75 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()), var9)
      );
      Gfx.textCentered(var1, "SHF", Ui.FB, var20 + var73 + 3.0F + var69 / 2.0F, var71 + 4.5F, 5.6F, Col.alpha(var67 ? -1 : ThemeRenderer.getTextMuted(), var9));
      int var76 = var3.repeat();
      String var77 = var76 == 1 ? "RPT:1" : (var76 == 2 ? "RPT:All" : "RPT:Off");
      boolean var66 = Ui.inside(var5, var7, var20 + var73 + var69 + 6.0F, var71, var74, var70);
      Gfx.round(
         var1,
         var20 + var73 + var69 + 6.0F,
         var71,
         var74,
         var70,
         5.5F,
         Col.alpha(var76 != 0 ? -14756000 : (var66 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()), var9)
      );
      Gfx.textCentered(
         var1, var77, Ui.FB, var20 + var73 + var69 + 6.0F + var74 / 2.0F, var71 + 4.5F, 5.6F, Col.alpha(var76 != 0 ? -1 : ThemeRenderer.getTextMuted(), var9)
      );
      float var78 = var71 + var70 + 4.0F;
      if (var34 != null) {
         String var79 = TitleCleaner.normalizeGenreOrDefault(var34.genre);
         String var81 = TitleCleaner.shortGenreLabel(var79);
         int var83 = TitleCleaner.genreAccentColor(var79);
         float var85 = 30.0F;
         float var87 = var20 + var22 - var85;
         boolean var48 = Ui.inside(var5, var7, var87, var78 - 1.5F, var85, 10.5F);
         String var49 = Gfx.ellipsize(var34.name + " (" + var34.tracks.size() + ")", Ui.FB, 5.8F, var22 - var85 - 6.0F);
         Gfx.text(var1, var49, Ui.FB, var20 + 2.0F, var78, 5.8F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
         ThemeRenderer.drawGlassActionPill(var1, var87, var78 - 1.5F, var85, 10.0F, 4.0F, true, var48, false, var83, var9);
         Gfx.textCentered(var1, var81, Ui.FB, var87 + var85 / 2.0F, var78 + 0.6F, 4.6F, Col.alpha(-1, var9));
      } else {
         Gfx.text(var1, "Belum ada playlist", Ui.FB, var20 + 2.0F, var78, 5.8F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      }

      float var80 = var78 + 10.5F;
      float var82 = var21 + var23 - 25.0F;
      float var84 = Math.max(30.0F, var82 - var80 - 3.0F);
      Gfx.round(var1, var20, var80, var22, var84, 7.0F, Col.alpha(ThemeRenderer.getSubPanelBg(), var9));
      var1.method_44379((int)var20 + 2, (int)var80 + 2, (int)Math.ceil(var20 + var22 - 2.0F), (int)Math.ceil(var80 + var84 - 2.0F));
      List var86 = var34 != null ? this.filteredPlaylistTrackIndices(var34) : List.of();
      if (var34 == null || var34.tracks.isEmpty()) {
         Gfx.textCentered(
            var1,
            "Ketuk +PL atau + Add to Playlist",
            Ui.F,
            var20 + var22 / 2.0F,
            var80 + var84 / 2.0F - 3.0F,
            5.6F,
            Col.alpha(ThemeRenderer.getTextMuted(), var9)
         );
      } else if (var86.isEmpty()) {
         Gfx.textCentered(
            var1,
            "Tidak ada lagu genre " + TitleCleaner.shortGenreLabel(var30),
            Ui.F,
            var20 + var22 / 2.0F,
            var80 + var84 / 2.0F - 3.0F,
            5.6F,
            Col.alpha(ThemeRenderer.getTextMuted(), var9)
         );
      } else {
         float var13 = 21.0F;
         float var88 = Math.max(0.0F, var86.size() * (var13 + 2.0F) - (var84 - 4.0F));
         this.plTrackScroll = Math.max(0.0F, Math.min(var88, this.plTrackScroll));
         NativeAudioPlayer.NativeTrack var90 = NativeAudioPlayer.get().activeTrack();
         boolean var93 = var34.id.equals(NativeAudioPlayer.get().activePlaylistId()) && NativeAudioPlayer.get().isActive();

         for (int var12 = 0; var12 < var86.size(); var12++) {
            int var50 = (Integer)var86.get(var12);
            float var11 = var80 + 3.0F + var12 * (var13 + 2.0F) - this.plTrackScroll;
            if (!(var11 + var13 < var80) && !(var11 > var80 + var84)) {
               PlaylistManager.PlaylistTrack var51 = var34.tracks.get(var50);
               boolean var52 = var93 && var90 != null && var90.key().equals(var51.key());
               float var53 = 14.0F;
               float var54 = var22 - var53 - 8.0F;
               String var55 = TitleCleaner.normalizeGenreOrDefault(var51.genre);
               String var56 = TitleCleaner.shortGenreLabel(var55);
               int var57 = TitleCleaner.genreAccentColor(var55);
               float var58 = 25.0F;
               float var59 = var20 + 3.0F + var54 - var58 - 2.0F;
               boolean var60 = Ui.inside(var5, var7, var20 + 3.0F, var11, var54, var13);
               boolean var61 = Ui.inside(var5, var7, var59, var11 + 4.5F, var58, 12.0F);
               boolean var62 = Ui.inside(var5, var7, var20 + 5.0F + var54, var11, var53, var13);
               Gfx.round(
                  var1,
                  var20 + 3.0F,
                  var11,
                  var54,
                  var13,
                  4.5F,
                  Col.alpha(
                     var52 ? Col.lerp(ThemeRenderer.getSurfaceBg(), var24, 0.3F) : (var60 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()),
                     var9
                  )
               );
               Gfx.text(
                  var1,
                  Gfx.ellipsize(var50 + 1 + ". " + var51.title, Ui.FB, 5.8F, Math.max(24.0F, var54 - var58 - 10.0F)),
                  Ui.FB,
                  var20 + 6.0F,
                  var11 + 3.2F,
                  5.8F,
                  Col.alpha(var52 ? var24 : ThemeRenderer.getTextPrimary(), var9)
               );
               Gfx.text(
                  var1,
                  Gfx.ellipsize(var51.artist + " • " + var51.platform, Ui.F, 5.2F, Math.max(24.0F, var54 - var58 - 10.0F)),
                  Ui.F,
                  var20 + 6.0F,
                  var11 + 11.8F,
                  5.2F,
                  Col.alpha(ThemeRenderer.getTextMuted(), var9)
               );
               ThemeRenderer.drawGlassActionPill(var1, var59, var11 + 4.5F, var58, 12.0F, 4.0F, true, var61, false, var57, var9);
               Gfx.textCentered(var1, var56, Ui.FB, var59 + var58 / 2.0F, var11 + 7.6F, 4.6F, Col.alpha(-1, var9));
               Gfx.round(var1, var20 + 5.0F + var54, var11, var53, var13, 4.5F, Col.alpha(var62 ? -2349530 : ThemeRenderer.getSurfaceAltBg(), var9));
               Gfx.textCentered(
                  var1, "X", Ui.FB, var20 + 5.0F + var54 + var53 / 2.0F, var11 + 7.2F, 5.4F, Col.alpha(var62 ? -1 : ThemeRenderer.getTextPrimary(), var9)
               );
            }
         }
      }

      var1.method_44380();
      float var65 = (var22 - 9.0F) / 4.0F;
      boolean var89 = NativeAudioPlayer.get().isPlaying() || var4 != null && var4.playing;

      for (int var91 = 0; var91 < 4; var91++) {
         float var63 = var20 + var91 * (var65 + 3.0F);
         boolean var64 = Ui.inside(var5, var7, var63, var82, var65, 13.5F);
         String var94 = var91 == 0 ? "< Prev" : (var91 == 1 ? (var89 ? "Pause" : "Play") : (var91 == 2 ? "Next >" : "+ Aktif"));
         Gfx.round(
            var1,
            var63,
            var82,
            var65,
            13.5F,
            4.5F,
            Col.alpha(
               var91 == 3
                  ? (var64 ? Col.brighten(var24, 0.1F) : ThemeRenderer.getSurfaceAltBg())
                  : (var64 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()),
               var9
            )
         );
         Gfx.textCentered(var1, var94, Ui.FB, var63 + var65 / 2.0F, var82 + 3.5F, 5.4F, Col.alpha(var91 == 3 ? var24 : ThemeRenderer.getTextPrimary(), var9));
      }

      String var92 = null;
      if (!NativeMusicHub.isResolvingPlayback() && NativeMusicHub.lastErrorMessage().isEmpty()) {
         if (NativeAudioPlayer.get().isActive() || NativeAudioPlayer.get().statusMessage().startsWith("Gagal")) {
            var92 = NativeAudioPlayer.get().statusMessage();
         }
      } else {
         var92 = NativeMusicHub.status();
      }

      if (var92 == null || var92.isEmpty()) {
         var92 = var25.statusNotice();
      }

      if (var92 == null || var92.isEmpty()) {
         var92 = NativeMusicHub.status();
      }

      if (var92 == null || var92.isEmpty()) {
         var92 = "Ketuk lagu untuk memutar penuh dari 00:00";
      }

      int var95 = var92.startsWith("Gagal") ? -41364 : var24;
      Gfx.text(var1, Gfx.ellipsize(var92, Ui.F, 5.4F, var22), Ui.F, var20 + 1.0F, var21 + var23 - 8.5F, 5.4F, Col.alpha(var95, var9));
      var1.method_44380();
   }

   private NativeMusicHub.Channel channelForTab() {
      return switch (this.panelTab) {
         case 2 -> NativeMusicHub.Channel.YTMUSIC;
         case 3 -> NativeMusicHub.Channel.LOCAL;
         default -> NativeMusicHub.Channel.SPOTIFY;
      };
   }

   private void drawPanelTabs(class_332 var1, double var2, double var4, float var6) {
      boolean var9 = ThemeRenderer.isGlassTheme();
      int var10 = ThemeRenderer.getAccent();
      float var11 = 8.0F;
      float var12 = this.ly + 6.0F;
      float var13 = 16.0F;
      float var14 = 50.0F;
      float var15 = this.lw - var11 * 2.0F - var14 - 6.0F;
      long var16 = System.currentTimeMillis();
      if (this.cachedQSize < 0 || this.panelTab == 4 || var16 - this.lastQCheckMs >= 200L) {
         this.lastQCheckMs = var16;
         int var18 = NativeAudioPlayer.get().queue().size();
         if (var18 != this.cachedQSize) {
            this.cachedQSize = var18;
            this.rightTabLabels[4] = "Q (" + var18 + ")";
         }
      }

      this.rightTabColors[0] = var10;
      this.rightTabColors[1] = -14829228;
      this.rightTabColors[2] = -1754827;
      this.rightTabColors[3] = -16337196;
      this.rightTabColors[4] = var10;
      float var30 = Math.min(64.0F, (var15 - 12.0F) / 5.0F);
      MediaManager var19 = MediaManager.get();
      boolean var20 = var19.isBuffering();
      String var21 = var19.connectingSource();

      for (int var22 = 0; var22 < 5; var22++) {
         float var23 = this.lx + var11 + var22 * (var30 + 3.0F);
         boolean var8 = this.panelTab == var22;
         boolean var24 = Ui.inside(var2, var4, var23, var12, var30, var13);
         ThemeRenderer.drawGlassActionPill(var1, var23, var12, var30, var13, 7.0F, var8, var24, false, this.rightTabColors[var22], var6);
         int var25 = var8
            ? (var22 != 0 && var22 != 3 && var22 != 4 ? -1 : ThemeRenderer.getOnAccentText())
            : (var24 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted());
         Gfx.textCentered(
            var1, Gfx.ellipsize(this.rightTabLabels[var22], Ui.FB, 6.2F, var30 - 6.0F), Ui.FB, var23 + var30 / 2.0F, var12 + 4.5F, 6.2F, Col.alpha(var25, var6)
         );
         boolean var7 = var22 == 1 && (SpotifyWeb.busy() || var20 && "Spotify".equals(var21))
            || var22 == 2 && (NativeMusicHub.loading() || var20 && ("YT Music".equals(var21) || "YouTube".equals(var21)));
         if (var7) {
            float var27 = 0.55F + 0.45F * (float)Math.sin(Anim.seconds() * 5.2);
            Gfx.circle(var1, var23 + var30 - 5.5F, var12 + 5.0F, 2.0F, Col.alpha(var9 ? ThemeRenderer.getAccentSecondary() : -10496, var6 * var27));
         }
      }

      float var31 = this.lx + this.lw - var14 - var11;
      boolean var28 = NativeAudioPlayer.get().isActive();
      boolean var29 = Ui.inside(var2, var4, var31, var12, var14, var13);
      ThemeRenderer.drawGlassActionPill(var1, var31, var12, var14, var13, 7.0F, var28, var29, var28, var28 ? -4645860 : ThemeRenderer.getSurfaceHoverBg(), var6);
      Gfx.textCentered(
         var1, var28 ? "Stop" : "App", Ui.FB, var31 + var14 / 2.0F, var12 + 4.5F, 6.2F, Col.alpha(var28 ? -1 : ThemeRenderer.getTextPrimary(), var6)
      );
   }

   private String currentFilterChip(int var1) {
      String[] var2 = TitleCleaner.GENRE_FILTER_CHIPS;
      return var2[Math.max(0, Math.min(var2.length - 1, var1))];
   }

   private float[][] genreChipBounds(float var1, float var2, float var3) {
      String[] var4 = TitleCleaner.GENRE_FILTER_SHORT_LABELS;
      int var5 = var4.length;
      float var6 = 2.0F;
      float var7 = Math.max(40.0F, var2 - (var5 - 1) * var6);
      float[] var8 = new float[var5];
      float var9 = 0.0F;

      for (int var10 = 0; var10 < var5; var10++) {
         float var11 = Math.max(12.0F, Gfx.textWidth(var4[var10], Ui.FB, var3) + 6.0F);
         var8[var10] = var11;
         var9 += var11;
      }

      float[][] var14 = new float[var5][2];
      float var15 = var1;

      for (int var12 = 0; var12 < var5; var12++) {
         float var13 = var12 == var5 - 1 ? Math.max(10.0F, var1 + var2 - var15) : var7 * (var8[var12] / var9);
         var14[var12][0] = var15;
         var14[var12][1] = var13;
         var15 += var13 + var6;
      }

      return var14;
   }

   private void drawGenreFilterStrip(
      class_332 var1, float var2, float var3, float var4, float var5, int var6, float var7, int var8, double var9, double var11, float var13
   ) {
      String[] var14 = TitleCleaner.GENRE_FILTER_CHIPS;
      String[] var15 = TitleCleaner.GENRE_FILTER_SHORT_LABELS;
      float[][] var16 = this.genreChipBounds(var2, var4, var7);

      for (int var17 = 0; var17 < var14.length; var17++) {
         float var18 = var16[var17][0];
         float var19 = var16[var17][1];
         boolean var20 = var6 == var17;
         boolean var21 = Ui.inside(var9, var11, var18, var3, var19, var5);
         int var22 = var17 == 0 ? var8 : TitleCleaner.genreAccentColor(var14[var17]);
         ThemeRenderer.drawGlassActionPill(var1, var18, var3, var19, var5, 4.5F, var20, var21, false, var22, var13);
         int var23 = var20 ? -1 : (var21 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted());
         Gfx.textCentered(
            var1,
            Gfx.ellipsize(var15[var17], Ui.FB, var7, Math.max(8.0F, var19 - 3.0F)),
            Ui.FB,
            var18 + var19 / 2.0F,
            var3 + (var5 - var7) / 2.0F,
            var7,
            Col.alpha(var23, var13)
         );
      }
   }

   private int hitGenreStrip(double var1, double var3, float var5, float var6, float var7, float var8, float var9) {
      if (!Ui.inside(var1, var3, var5, var6, var7, var8)) {
         return -1;
      }

      float[][] var10 = this.genreChipBounds(var5, var7, var9);

      for (int var11 = 0; var11 < var10.length; var11++) {
         if (Ui.inside(var1, var3, var10[var11][0], var6, var10[var11][1], var8)) {
            return var11;
         }
      }

      return -1;
   }

   private List<NativeAudioPlayer.NativeTrack> filteredHubTracks(NativeMusicHub.Channel var1) {
      List<NativeAudioPlayer.NativeTrack> var2 = NativeMusicHub.tracks(var1);
      if (this.hubGenreIdx > 0 && !var2.isEmpty()) {
         String var3 = this.currentFilterChip(this.hubGenreIdx);
         ArrayList var4 = new ArrayList();

         for (NativeAudioPlayer.NativeTrack var6 : var2) {
            if (var6 != null && TitleCleaner.matchesGenreFilter(var6.genre, var3)) {
               var4.add(var6);
            }
         }

         return var4.isEmpty()
               && var1 != NativeMusicHub.Channel.LOCAL
               && !this.hubDiscoveryQuery.isEmpty()
               && this.hubDiscoveryQuery.equalsIgnoreCase(NativeMusicHub.lastQuery(var1))
            ? var2
            : var4;
      } else {
         return var2;
      }
   }

   private List<SpotifyWeb.Item> filteredSpotifySubItems() {
      List<SpotifyWeb.Item> var1 = SpotifyWeb.items();
      if (this.spotifySubGenreIdx > 0 && !var1.isEmpty()) {
         String var2 = this.currentFilterChip(this.spotifySubGenreIdx);
         ArrayList var3 = new ArrayList();

         for (SpotifyWeb.Item var5 : var1) {
            if (var5 != null && TitleCleaner.matchesGenreFilter(var5.genre, var2)) {
               var3.add(var5);
            }
         }

         return var3;
      } else {
         return var1;
      }
   }

   private List<PlaylistManager.Playlist> filteredPlaylists(List<PlaylistManager.Playlist> var1) {
      if (this.plGenreIdx > 0 && !var1.isEmpty()) {
         String var2 = this.currentFilterChip(this.plGenreIdx);
         ArrayList var3 = new ArrayList();

         for (PlaylistManager.Playlist var5 : var1) {
            if (var5 != null) {
               if (TitleCleaner.matchesGenreFilter(var5.genre, var2)) {
                  var3.add(var5);
               } else {
                  boolean var6 = false;
                  if (var5.tracks != null) {
                     for (PlaylistManager.PlaylistTrack var8 : var5.tracks) {
                        if (var8 != null && TitleCleaner.matchesGenreFilter(var8.genre, var2)) {
                           var6 = true;
                           break;
                        }
                     }
                  }

                  if (var6) {
                     var3.add(var5);
                  }
               }
            }
         }

         return var3;
      } else {
         return var1;
      }
   }

   private List<Integer> filteredPlaylistTrackIndices(PlaylistManager.Playlist var1) {
      if (var1 != null && var1.tracks != null && !var1.tracks.isEmpty()) {
         String var2 = this.currentFilterChip(this.plGenreIdx);
         ArrayList var3 = new ArrayList(var1.tracks.size());

         for (int var4 = 0; var4 < var1.tracks.size(); var4++) {
            PlaylistManager.PlaylistTrack var5 = var1.tracks.get(var4);
            if (var5 != null && (this.plGenreIdx <= 0 || TitleCleaner.matchesGenreFilter(var5.genre, var2))) {
               var3.add(var4);
            }
         }

         return var3;
      } else {
         return List.of();
      }
   }

   private float hubListTop() {
      return this.ly + 91.0F;
   }

   private float queueListTop() {
      return this.ly + 52.0F;
   }

   private float spotifySubListTop() {
      return this.ly + 68.0F;
   }

   private float rightListBottom() {
      return this.ly + this.lh - 18.0F;
   }

   private float getHubMaxScroll(NativeMusicHub.Channel var1, float var2) {
      List var3 = this.filteredHubTracks(var1);
      if (var3.isEmpty()) {
         return 0.0F;
      }

      float var4 = 29.0F;
      boolean var5 = var1 != NativeMusicHub.Channel.LOCAL && this.hubGenreIdx == 0 && (NativeMusicHub.hasMore(var1) || NativeMusicHub.loadingMore(var1));
      float var6 = var5 ? 24.0F : 0.0F;
      float var7 = var3.size() * var4 - 3.0F + var6;
      return Math.max(0.0F, var7 - var2);
   }

   private float getQueueMaxScroll(float var1) {
      List var2 = NativeAudioPlayer.get().queue();
      if (var2.isEmpty()) {
         return 0.0F;
      }

      float var3 = 29.0F;
      float var4 = var2.size() * var3 - 3.0F;
      return Math.max(0.0F, var4 - var1);
   }

   private float getSpotifySubMaxScroll(float var1) {
      if ("devices".equals(SpotifyWeb.activeView())) {
         List var3 = SpotifyWeb.devices();
         return var3.isEmpty() ? 0.0F : Math.max(0.0F, var3.size() * 27.0F - 3.0F - var1);
      } else {
         List var2 = this.filteredSpotifySubItems();
         return var2.isEmpty() ? 0.0F : Math.max(0.0F, var2.size() * 28.0F - 3.0F - var1);
      }
   }

   private void drawRightScrollbar(class_332 var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9) {
      if (!(var7 <= 1.0F) && !(var5 <= 16.0F)) {
         float var10 = var2 + var4 - 2.5F;
         float var11 = var5 + var7;
         float var12 = Math.max(16.0F, var5 * (var5 / var11));
         float var13 = Math.max(0.0F, Math.min(1.0F, var6 / var7));
         float var14 = var3 + var13 * (var5 - var12);
         Gfx.round(var1, var10, var3, 2.0F, var5, 1.0F, Col.alpha(ThemeRenderer.getTrackBg(), var9));
         if (ThemeRenderer.isFoxGlass()) {
            Gfx.roundGradient(var1, var10, var14, 2.0F, var12, 1.0F, Col.alpha(-38118, var9 * 0.92F), Col.alpha(-460036, var9 * 0.9F));
         } else {
            Gfx.round(var1, var10, var14, 2.0F, var12, 1.0F, Col.alpha(var8, var9 * 0.78F));
         }
      }
   }

   private void drawNativeHubPanel(class_332 var1, float var2, float var3, double var4, double var6, float var8, NativeMusicHub.Channel var9) {
      boolean var12 = ThemeRenderer.isGlassTheme();
      int var13 = var9 == NativeMusicHub.Channel.SPOTIFY ? -14829228 : (var9 == NativeMusicHub.Channel.YTMUSIC ? -1754827 : ThemeRenderer.getAccent());
      float var14 = this.lx + 10.0F;
      float var15 = this.lw - 20.0F;
      float var16 = var2 + 4.0F;
      float var17 = 38.0F;
      float var18 = 44.0F;
      float var19 = Math.max(60.0F, var15 - var17 - var18 - 8.0F);
      float var20 = 19.0F;
      if (var12) {
         if (Gfx.isUltraPerf()) {
            Gfx.round(var1, var14, var16, var19, var20, 6.0F, Col.alpha(ThemeRenderer.getInputBg(), var8));
            Gfx.roundOutline(
               var1,
               var14,
               var16,
               var19,
               var20,
               6.0F,
               this.searchFocused ? 1.0F : 0.65F,
               Col.alpha(this.searchFocused ? var13 : ThemeRenderer.getBorder(), var8)
            );
         } else {
            Gfx.roundGradient(
               var1, var14, var16, var19, var20, 6.0F, Col.alpha(ThemeRenderer.getInputBg(), var8), Col.alpha(ThemeRenderer.getSubPanelBg(), var8)
            );
            Gfx.roundOutlineSpecular(
               var1,
               var14,
               var16,
               var19,
               var20,
               6.0F,
               this.searchFocused ? 1.05F : 0.85F,
               Col.alpha(this.searchFocused ? var13 : ThemeRenderer.getReGlassCardRimTL(false), var8),
               Col.alpha(this.searchFocused ? ThemeRenderer.getAccentSecondary() : ThemeRenderer.getReGlassCardRimTR(false), var8),
               Col.alpha(ThemeRenderer.getBorder(), var8),
               0
            );
         }
      } else {
         Gfx.round(var1, var14, var16, var19, var20, 6.0F, Col.alpha(ThemeRenderer.getInputBg(), var8));
         Gfx.roundOutline(
            var1, var14, var16, var19, var20, 6.0F, this.searchFocused ? 1.0F : 0.5F, Col.alpha(this.searchFocused ? var13 : ThemeRenderer.getBorder(), var8)
         );
      }

      String var21 = this.searchText.isEmpty()
         ? (
            var9 == NativeMusicHub.Channel.SPOTIFY
               ? "Cari lagu atau artis di Spotify..."
               : (var9 == NativeMusicHub.Channel.YTMUSIC ? "Cari lagu di YouTube Music..." : "Filter lagu HP (.mp3/.m4a/.ogg)...")
         )
         : this.searchText + (this.searchFocused && System.currentTimeMillis() / 450L % 2L == 0L ? "|" : "");
      Gfx.text(
         var1,
         Gfx.ellipsize(var21, Ui.F, 6.8F, var19 - 10.0F),
         Ui.F,
         var14 + 6.0F,
         var16 + 6.0F,
         6.8F,
         Col.alpha(this.searchText.isEmpty() ? ThemeRenderer.getTextMuted() : ThemeRenderer.getTextPrimary(), var8)
      );
      float var22 = var14 + var19 + 4.0F;
      boolean var23 = Ui.inside(var4, var6, var22, var16, var17, var20);
      ThemeRenderer.drawGlassActionPill(var1, var22, var16, var17, var20, 6.0F, true, var23, false, var13, var8);
      Gfx.textCentered(
         var1,
         "Cari",
         Ui.FB,
         var22 + var17 / 2.0F,
         var16 + 5.8F,
         6.8F,
         Col.alpha(var9 == NativeMusicHub.Channel.LOCAL ? ThemeRenderer.getOnAccentText() : -1, var8)
      );
      float var24 = var22 + var17 + 4.0F;
      boolean var25 = Ui.inside(var4, var6, var24, var16, var18, var20);
      ThemeRenderer.drawGlassActionPill(var1, var24, var16, var18, var20, 6.0F, false, var25, false, ThemeRenderer.getSurfaceAltBg(), var8);
      Gfx.textCentered(var1, "Tempel", Ui.FB, var24 + var18 / 2.0F, var16 + 5.8F, 6.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var8));
      var16 += var20 + 5.0F;
      float var26 = 15.0F;
      if (var9 == NativeMusicHub.Channel.SPOTIFY) {
         boolean var27 = SpotifyWeb.connected();
         String[] var28 = var27 ? SP_SUB_CONN : SP_SUB_ANON;
         int var29 = var28.length;
         float var30 = (var15 - (var29 - 1) * 4.0F) / var29;

         for (int var31 = 0; var31 < var29; var31++) {
            float var11 = var14 + var31 * (var30 + 4.0F);
            boolean var32 = var31 == 0 && !this.spotifyAccountSubmode;
            boolean var10 = Ui.inside(var4, var6, var11, var16, var30, var26);
            ThemeRenderer.drawGlassActionPill(var1, var11, var16, var30, var26, 7.0F, var32, var10, false, var13, var8);
            Gfx.textCentered(
               var1,
               var28[var31],
               Ui.FB,
               var11 + var30 / 2.0F,
               var16 + 4.2F,
               6.0F,
               Col.alpha(var32 ? -1 : (var10 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted()), var8)
            );
         }
      } else if (var9 == NativeMusicHub.Channel.YTMUSIC) {
         float var94 = (var15 - 4.0F) / 2.0F;

         for (int var97 = 0; var97 < 2; var97++) {
            float var99 = var14 + var97 * (var94 + 4.0F);
            boolean var101 = Ui.inside(var4, var6, var99, var16, var94, var26);
            ThemeRenderer.drawGlassActionPill(var1, var99, var16, var94, var26, 7.0F, var97 == 0, var101, false, var13, var8);
            Gfx.textCentered(
               var1,
               YTM_SUB_LABELS[var97],
               Ui.FB,
               var99 + var94 / 2.0F,
               var16 + 4.2F,
               6.0F,
               Col.alpha(var97 == 0 ? -1 : (var101 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted()), var8)
            );
         }
      } else {
         boolean var95 = Ui.inside(var4, var6, var14, var16, var15, var26);
         ThemeRenderer.drawGlassActionPill(var1, var14, var16, var15, var26, 7.0F, false, var95, false, var13, var8);
         Gfx.textCentered(
            var1,
            "Scan Ulang Folder (/sdcard/Music & Download)",
            Ui.FB,
            var14 + var15 / 2.0F,
            var16 + 4.2F,
            6.0F,
            Col.alpha(var95 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var8)
         );
      }

      var16 += var26 + 3.0F;
      this.drawGenreFilterStrip(var1, var14, var16, var15, 14.0F, this.hubGenreIdx, 5.1F, var13, var4, var6, var8);
      var16 += 19.0F;
      float var96 = this.rightListBottom();
      float var98 = Math.max(24.0F, var96 - var16);
      String var100 = var9.ordinal() + "|" + NativeMusicHub.lastQuery(var9);
      if (this.hubLastChannelIdx != var9.ordinal() || !var100.equals(this.hubLastQueryKey)) {
         this.hubLastChannelIdx = var9.ordinal();
         this.hubLastQueryKey = var100;
         this.hubScroll = 0.0F;
      }

      List var102 = NativeMusicHub.tracks(var9);
      List var103 = this.filteredHubTracks(var9);
      if (NativeMusicHub.loading()) {
         Gfx.textCentered(
            var1,
            "Memuat katalog " + var9.label + "...",
            Ui.FB,
            var14 + var15 / 2.0F,
            var16 + var98 / 2.0F - 4.0F,
            8.2F,
            Col.alpha(ThemeRenderer.getTextMuted(), var8)
         );
      } else if (var102.isEmpty()) {
         String var104 = var9 == NativeMusicHub.Channel.LOCAL
            ? "Belum ada file .mp3 / .m4a / .ogg di folder Music / Download HP."
            : "Ketik judul lagu di atas lalu tekan Cari, atau ketuk chip genre.";
         Gfx.textCentered(
            var1,
            Gfx.ellipsize(var104, Ui.F, 7.0F, var15 - 10.0F),
            Ui.F,
            var14 + var15 / 2.0F,
            var16 + var98 / 2.0F - 4.0F,
            7.0F,
            Col.alpha(ThemeRenderer.getTextMuted(), var8)
         );
      } else if (var103.isEmpty()) {
         Gfx.textCentered(
            var1,
            Gfx.ellipsize(
               "Tidak ada lagu bergenre " + TitleCleaner.shortGenreLabel(this.currentFilterChip(this.hubGenreIdx)) + " di hasil saat ini.",
               Ui.F,
               7.0F,
               var15 - 10.0F
            ),
            Ui.F,
            var14 + var15 / 2.0F,
            var16 + var98 / 2.0F - 4.0F,
            7.0F,
            Col.alpha(ThemeRenderer.getTextMuted(), var8)
         );
      } else {
         float var105 = 26.0F;
         float var90 = 3.0F;
         float var33 = var105 + var90;
         boolean var89 = var9 != NativeMusicHub.Channel.LOCAL && this.hubGenreIdx == 0 && NativeMusicHub.hasMore(var9);
         boolean var34 = var9 != NativeMusicHub.Channel.LOCAL && this.hubGenreIdx == 0 && NativeMusicHub.loadingMore(var9);
         float var35 = this.getHubMaxScroll(var9, var98);
         this.hubScroll = Math.max(0.0F, Math.min(var35, this.hubScroll));
         if (var89 && !var34 && var35 > 0.0F && this.hubScroll >= var35 - var33 * 3.0F) {
            NativeMusicHub.loadMore(var9, null);
         }

         HubThumbCache.beginFrame();
         NativeAudioPlayer var36 = NativeAudioPlayer.get();
         NativeAudioPlayer.NativeTrack var37 = var36.activeTrack();
         boolean var38 = var36.isActive();
         String var39 = var38 && var37 != null ? var37.key() : null;
         int var40 = ThemeRenderer.getAccent();
         String var41 = var9 == NativeMusicHub.Channel.SPOTIFY ? "SP" : (var9 == NativeMusicHub.Channel.YTMUSIC ? "YT" : "HP");
         boolean var42 = var9 != NativeMusicHub.Channel.LOCAL;
         float var43 = var35 > 1.0F ? 5.0F : 0.0F;
         float var44 = var15 - var43;
         float var45 = 22.0F;
         float var46 = var42 ? 20.0F : 0.0F;
         float var47 = 21.0F;
         float var48 = 20.0F;
         float var49 = var44 - var45 - var48 - var47 - (var42 ? var46 + 12.0F : 9.0F);
         int var50 = Math.max(0, (int)Math.floor(this.hubScroll / var33) - 1);
         int var51 = Math.min(var103.size() - 1, (int)Math.ceil((this.hubScroll + var98) / var33) + 1);
         boolean var52 = var4 >= var14 && var4 <= var14 + var44 && var6 >= var16 && var6 <= var96 && !this.hubDragMoved;
         var1.method_44379((int)var14, (int)var16, (int)(var14 + var15), (int)var96);

         try {
            for (int var54 = var50; var54 <= var51; var54++) {
               NativeAudioPlayer.NativeTrack var55 = (NativeAudioPlayer.NativeTrack)var103.get(var54);
               float var56 = var16 + var54 * var33 - this.hubScroll;
               if (!(var56 + var105 < var16 - 4.0F) && !(var56 > var96 + 4.0F)) {
                  boolean var57 = var39 != null && var39.equals(var55.key());
                  float var58 = var14 + var49 + 3.0F;
                  float var59 = var58 + var48 + 3.0F;
                  float var60 = var59 + var47 + 3.0F;
                  float var61 = var42 ? var60 + var46 + 3.0F : var59 + var47 + 3.0F;
                  boolean var62 = var52 && Ui.inside(var4, var6, var14, var56, var49, var105);
                  boolean var63 = var52 && Ui.inside(var4, var6, var58, var56, var48, var105);
                  boolean var64 = var52 && Ui.inside(var4, var6, var59, var56, var47, var105);
                  boolean var65 = var52 && var42 && Ui.inside(var4, var6, var60, var56, var46, var105);
                  boolean var66 = var52 && Ui.inside(var4, var6, var61, var56, var45, var105);
                  ThemeRenderer.drawGlassRowCard(var1, var14, var56, var49, var105, 6.0F, var57, var62, var13, var8);
                  float var67 = 18.0F;
                  float var68 = var14 + 4.0F;
                  float var69 = var56 + (var105 - var67) / 2.0F;
                  boolean var70 = HubThumbCache.drawOrRequest(var1, var55.coverUrl, var68, var69, var67, var8);
                  if (!var70) {
                     if (var12) {
                        Gfx.round(var1, var68, var69, var67, var67, 4.0F, Col.alpha(var13, var8 * 0.45F));
                        Gfx.roundOutline(var1, var68, var69, var67, var67, 4.0F, 0.7F, Col.alpha(ThemeRenderer.getBorder(), var8));
                     } else {
                        Gfx.round(var1, var68, var69, var67, var67, 4.0F, Col.alpha(var13, var8 * 0.9F));
                     }

                     Gfx.textCentered(var1, var41, Ui.FB, var68 + var67 / 2.0F, var69 + (var67 - 5.6F) / 2.0F, 5.6F, Col.alpha(-1, var8));
                  }

                  String var71 = TitleCleaner.normalizeGenreOrDefault(var55.genre);
                  String var72 = TitleCleaner.shortGenreLabel(var71);
                  int var73 = TitleCleaner.genreAccentColor(var71);
                  float var74 = 28.0F;
                  float var75 = 12.0F;
                  float var76 = var14 + var49 - var74 - 4.0F;
                  float var77 = var56 + (var105 - var75) / 2.0F;
                  boolean var78 = var52 && Ui.inside(var4, var6, var76 - 2.0F, var56, var74 + 4.0F, var105);
                  String var79 = var55.durationMs > 0L ? Gfx.formatTime(var55.durationMs) : "";
                  float var80 = var79.isEmpty() ? 0.0F : Gfx.textWidth(var79, Ui.F, 5.8F) + 5.0F;
                  float var81 = Math.max(24.0F, var49 - 28.0F - var74 - var80 - 8.0F);
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var55.title, Ui.FB, 7.0F, var81),
                     Ui.FB,
                     var14 + 26.0F,
                     var56 + 4.5F,
                     7.0F,
                     Col.alpha(var57 ? ThemeRenderer.getAccent() : ThemeRenderer.getTextPrimary(), var8)
                  );
                  Object var53;
                  if (var55.album.isEmpty()) {
                     var53 = var55.artist;
                  } else {
                     var53 = this.subTitleCache.get(var55);
                     if (var53 == null) {
                        if (this.subTitleCache.size() > 160) {
                           this.subTitleCache.clear();
                        }

                        var53 = var55.artist + " • " + var55.album;
                        this.subTitleCache.put(var55, (String)var53);
                     }
                  }

                  Gfx.text(
                     var1,
                     Gfx.ellipsize((String)var53, Ui.F, 5.6F, var81),
                     Ui.F,
                     var14 + 26.0F,
                     var56 + 14.5F,
                     5.6F,
                     Col.alpha(ThemeRenderer.getTextMuted(), var8)
                  );
                  if (!var79.isEmpty()) {
                     Gfx.text(var1, var79, Ui.F, var76 - var80, var56 + (var105 - 5.8F) / 2.0F, 5.8F, Col.alpha(ThemeRenderer.getTextMuted(), var8));
                  }

                  ThemeRenderer.drawGlassActionPill(var1, var76, var77, var74, var75, 4.5F, true, var78, false, var73, var8);
                  Gfx.textCentered(var1, var72, Ui.FB, var76 + var74 / 2.0F, var77 + 3.4F, 4.9F, Col.alpha(-1, var8));
                  ThemeRenderer.drawGlassActionPill(var1, var58, var56, var48, var105, 6.0F, var63, var63, false, var13, var8);
                  Gfx.textCentered(
                     var1,
                     "+Q",
                     Ui.FB,
                     var58 + var48 / 2.0F,
                     var56 + (var105 - 5.8F) / 2.0F,
                     5.8F,
                     Col.alpha(var63 ? (var9 == NativeMusicHub.Channel.LOCAL ? ThemeRenderer.getOnAccentText() : -1) : ThemeRenderer.getTextPrimary(), var8)
                  );
                  ThemeRenderer.drawGlassActionPill(var1, var59, var56, var47, var105, 6.0F, var64, var64, false, var40, var8);
                  Gfx.textCentered(
                     var1,
                     "+PL",
                     Ui.FB,
                     var59 + var47 / 2.0F,
                     var56 + (var105 - 5.6F) / 2.0F,
                     5.6F,
                     Col.alpha(var64 ? ThemeRenderer.getOnAccentText() : (var12 ? ThemeRenderer.getTextPrimary() : var40), var8)
                  );
                  if (var42) {
                     boolean var82 = NebulaDownloader.isDownloading(var55);
                     boolean var83 = NebulaDownloader.isDownloaded(var55);
                     String var84 = var83 ? "OK" : (var82 ? Math.round(NebulaDownloader.progress(var55) * 100.0F) + "%" : "DL");
                     if (var12) {
                        if (var83) {
                           Gfx.roundGradient(var1, var60, var56, var46, var105, 6.0F, Col.alpha(1175501185, var8), Col.alpha(604345961, var8));
                           Gfx.roundOutlineSpecular(
                              var1,
                              var60,
                              var56,
                              var46,
                              var105,
                              6.0F,
                              0.85F,
                              Col.alpha(-1717046320, var8),
                              Col.alpha(1718544311, var8),
                              Col.alpha(674550681, var8),
                              0
                           );
                        } else {
                           ThemeRenderer.drawGlassActionPill(var1, var60, var56, var46, var105, 6.0F, var82 || var65, var65, false, var13, var8);
                        }

                        Gfx.textCentered(
                           var1,
                           var84,
                           Ui.FB,
                           var60 + var46 / 2.0F,
                           var56 + (var105 - 5.6F) / 2.0F,
                           5.6F,
                           Col.alpha(!var83 && !var82 && !var65 ? ThemeRenderer.getTextMuted() : -1, var8)
                        );
                     } else {
                        int var85 = var83
                           ? Col.lerp(ThemeRenderer.getSurfaceAltBg(), -11870592, 0.55F)
                           : (var82 ? Col.lerp(ThemeRenderer.getSurfaceAltBg(), var13, 0.45F) : (var65 ? var13 : ThemeRenderer.getSurfaceBg()));
                        Gfx.round(var1, var60, var56, var46, var105, 6.0F, Col.alpha(var85, var8));
                        Gfx.textCentered(
                           var1,
                           var84,
                           Ui.FB,
                           var60 + var46 / 2.0F,
                           var56 + (var105 - 5.6F) / 2.0F,
                           5.6F,
                           Col.alpha(!var83 && !var82 && !var65 ? ThemeRenderer.getTextMuted() : -1, var8)
                        );
                     }
                  }

                  ThemeRenderer.drawGlassActionPill(var1, var61, var56, var45, var105, 6.0F, false, var66, false, var13, var8);
                  Gfx.textCentered(
                     var1,
                     "App",
                     Ui.FB,
                     var61 + var45 / 2.0F,
                     var56 + (var105 - 5.6F) / 2.0F,
                     5.6F,
                     Col.alpha(var66 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var8)
                  );
               }
            }

            if (var89 || var34) {
               float var112 = var16 + var103.size() * var33 - this.hubScroll;
               if (var112 + 21.0F >= var16 && var112 <= var96) {
                  boolean var111 = var52 && !var34 && Ui.inside(var4, var6, var14, var112, var44, 21.0F);
                  ThemeRenderer.drawGlassActionPill(var1, var14, var112, var44, 21.0F, 6.0F, var34, var111, false, var13, var8);
                  String var110 = var34 ? "Memuat lebih banyak..." : "Muat Lebih Banyak (" + var103.size() + " lagu)";
                  Gfx.textCentered(
                     var1,
                     var110,
                     Ui.FB,
                     var14 + var44 / 2.0F,
                     var112 + 7.2F,
                     6.2F,
                     Col.alpha(var34 ? -1 : (var111 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted()), var8)
                  );
               }
            }
         } finally {
            var1.method_44380();
         }

         this.drawRightScrollbar(var1, var14, var16, var15, var98, this.hubScroll, var35, var13, var8);
      }

      String var106 = null;
      if (!NativeMusicHub.isResolvingPlayback() && NativeMusicHub.lastErrorMessage().isEmpty()) {
         if (NativeAudioPlayer.get().isActive() || NativeAudioPlayer.get().statusMessage().startsWith("Gagal")) {
            var106 = NativeAudioPlayer.get().statusMessage();
         }
      } else {
         var106 = NativeMusicHub.status();
      }

      if (var106 == null || var106.isEmpty()) {
         var106 = NebulaDownloader.statusMessage();
      }

      if (var106 == null || var106.isEmpty()) {
         var106 = PlaylistManager.get().statusNotice();
      }

      if (var106 == null || var106.isEmpty()) {
         var106 = NativeMusicHub.status();
      }

      String var107 = var103.isEmpty() ? "" : (this.hubGenreIdx > 0 ? var103.size() + "/" + var102.size() + " lagu" : "Menampilkan " + var103.size() + " lagu");
      if (var106 == null || var106.isEmpty()) {
         var106 = var107.isEmpty() ? "Ketuk lagu untuk putar, atau badge genre untuk ubah kategori" : var107;
      }

      float var108 = var107.isEmpty() ? 0.0F : Gfx.textWidth(var107, Ui.F, 5.8F) + 8.0F;
      int var109 = var106.startsWith("Gagal") ? -41364 : ThemeRenderer.getAccent();
      Gfx.text(var1, Gfx.ellipsize(var106, Ui.F, 6.0F, Math.max(40.0F, var15 - var108)), Ui.F, var14, this.ly + this.lh - 13.0F, 6.0F, Col.alpha(var109, var8));
      if (!var107.isEmpty() && !var106.contains(var107)) {
         Gfx.text(var1, var107, Ui.F, var14 + var15 - var108 + 8.0F, this.ly + this.lh - 13.0F, 5.8F, Col.alpha(ThemeRenderer.getTextMuted(), var8));
      }
   }

   private void drawQueuePanel(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
      boolean var9 = ThemeRenderer.isGlassTheme();
      int var10 = ThemeRenderer.getAccent();
      float var11 = this.lx + 10.0F;
      float var12 = this.lw - 20.0F;
      float var13 = var2 + 4.0F;
      float var14 = (var12 - 4.0F) / 2.0F;
      float var15 = 16.0F;
      boolean var16 = Ui.inside(var4, var6, var11, var13, var14, var15);
      boolean var17 = Ui.inside(var4, var6, var11 + var14 + 4.0F, var13, var14, var15);
      ThemeRenderer.drawGlassActionPill(var1, var11, var13, var14, var15, 7.0F, false, var16, false, var10, var8);
      Gfx.textCentered(
         var1,
         "Bersihkan Antrean",
         Ui.FB,
         var11 + var14 / 2.0F,
         var13 + 4.5F,
         6.0F,
         Col.alpha(var16 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var8)
      );
      ThemeRenderer.drawGlassActionPill(var1, var11 + var14 + 4.0F, var13, var14, var15, 7.0F, false, var17, true, -2349530, var8);
      Gfx.textCentered(
         var1,
         "Stop Player Native",
         Ui.FB,
         var11 + var14 + 4.0F + var14 / 2.0F,
         var13 + 4.5F,
         6.0F,
         Col.alpha(var9 ? (var17 ? -1 : -219739) : ThemeRenderer.getTextMuted(), var8)
      );
      float var18 = this.rightListBottom();
      float var41;
      float var19 = Math.max(24.0F, var18 - (var41 = var13 + (var15 + 6.0F)));
      List var20 = NativeAudioPlayer.get().queue();
      int var21 = NativeAudioPlayer.get().queueIndex();
      if (var20.isEmpty()) {
         Gfx.textCentered(
            var1,
            "Antrean kosong. Ketuk +Q di Spotify, YT Music, Musik HP, atau Playlist.",
            Ui.F,
            var11 + var12 / 2.0F,
            var41 + var19 / 2.0F - 4.0F,
            6.6F,
            Col.alpha(ThemeRenderer.getTextMuted(), var8)
         );
      } else {
         float var22 = 26.0F;
         float var23 = var22 + 3.0F;
         float var24 = this.getQueueMaxScroll(var19);
         this.queueScroll = Math.max(0.0F, Math.min(var24, this.queueScroll));
         float var25 = var24 > 1.0F ? 5.0F : 0.0F;
         float var26 = var12 - var25;
         float var27 = 22.0F;
         float var28 = var26 - var27 - 3.0F;
         int var29 = Math.max(0, (int)Math.floor(this.queueScroll / var23) - 1);
         int var30 = Math.min(var20.size() - 1, (int)Math.ceil((this.queueScroll + var19) / var23) + 1);
         boolean var31 = var4 >= var11 && var4 <= var11 + var26 && var6 >= var41 && var6 <= var18 && !this.hubDragMoved;
         var1.method_44379((int)var11, (int)var41, (int)(var11 + var12), (int)var18);

         try {
            for (int var32 = var29; var32 <= var30; var32++) {
               NativeAudioPlayer.NativeTrack var33 = (NativeAudioPlayer.NativeTrack)var20.get(var32);
               float var34 = var41 + var32 * var23 - this.queueScroll;
               if (!(var34 + var22 < var41 - 4.0F) && !(var34 > var18 + 4.0F)) {
                  boolean var35 = var32 == var21 && NativeAudioPlayer.get().isActive();
                  boolean var36 = var31 && Ui.inside(var4, var6, var11, var34, var28, var22);
                  boolean var37 = var31 && Ui.inside(var4, var6, var11 + var28 + 3.0F, var34, var27, var22);
                  ThemeRenderer.drawGlassRowCard(var1, var11, var34, var28, var22, 6.0F, var35, var36, var10, var8);
                  Gfx.text(
                     var1,
                     var32 + 1 + ". " + Gfx.ellipsize(var33.title, Ui.FB, 7.2F, var28 - 24.0F),
                     Ui.FB,
                     var11 + 7.0F,
                     var34 + 4.5F,
                     7.2F,
                     Col.alpha(var35 ? var10 : ThemeRenderer.getTextPrimary(), var8)
                  );
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var33.artist + " • " + var33.platform, Ui.F, 5.8F, var28 - 20.0F),
                     Ui.F,
                     var11 + 7.0F,
                     var34 + 14.5F,
                     5.8F,
                     Col.alpha(ThemeRenderer.getTextMuted(), var8)
                  );
                  ThemeRenderer.drawGlassActionPill(var1, var11 + var28 + 3.0F, var34, var27, var22, 6.0F, false, var37, true, -2349530, var8);
                  Gfx.textCentered(
                     var1,
                     "X",
                     Ui.FB,
                     var11 + var28 + 3.0F + var27 / 2.0F,
                     var34 + (var22 - 6.0F) / 2.0F,
                     6.0F,
                     Col.alpha(var9 ? (var37 ? -1 : -219739) : ThemeRenderer.getTextPrimary(), var8)
                  );
               }
            }
         } finally {
            var1.method_44380();
         }

         this.drawRightScrollbar(var1, var11, var41, var12, var19, this.queueScroll, var24, var10, var8);
      }

      String var42 = NativeMusicHub.status();
      Gfx.text(
         var1,
         Gfx.ellipsize(var42 != null && !var42.isEmpty() ? var42 : "Total antrean: " + var20.size() + " lagu", Ui.F, 6.0F, var12),
         Ui.F,
         var11,
         this.ly + this.lh - 13.0F,
         6.0F,
         Col.alpha(var10, var8)
      );
   }

   private void drawSpotifyWebSubPanel(class_332 var1, float var2, float var3, double var4, double var6, float var8) {
      boolean var10 = ThemeRenderer.isGlassTheme();
      int var11 = -14829228;
      float var12 = this.lx + 10.0F;
      float var13 = this.lw - 20.0F;
      float var14 = var2 + 4.0F;
      float var15 = (var13 - 16.0F) / 5.0F;
      float var16 = 15.0F;
      String var17 = SpotifyWeb.activeView();

      for (int var18 = 0; var18 < 5; var18++) {
         float var9 = var12 + var18 * (var15 + 4.0F);
         boolean var19 = var18 > 0 && SP_ACC_KEYS[var18].equals(var17);
         boolean var20 = Ui.inside(var4, var6, var9, var14, var15, var16);
         ThemeRenderer.drawGlassActionPill(var1, var9, var14, var15, var16, 7.0F, var19, var20, false, var11, var8);
         Gfx.textCentered(
            var1,
            SP_ACC_LABELS[var18],
            Ui.FB,
            var9 + var15 / 2.0F,
            var14 + 4.2F,
            5.8F,
            Col.alpha(var19 ? -1 : (var20 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted()), var8)
         );
      }

      var14 += var16 + 3.0F;
      this.drawGenreFilterStrip(var1, var12, var14, var13, 14.0F, this.spotifySubGenreIdx, 5.1F, var11, var4, var6, var8);
      var14 += 20.0F;
      float var53 = this.rightListBottom();
      float var50 = Math.max(24.0F, var53 - var14);
      if (SpotifyWeb.busy()) {
         Gfx.textCentered(
            var1, "Menghubungi Akun Spotify...", Ui.FB, var12 + var13 / 2.0F, var14 + var50 / 2.0F - 4.0F, 8.2F, Col.alpha(ThemeRenderer.getTextMuted(), var8)
         );
      } else if ("devices".equals(var17)) {
         List var54 = SpotifyWeb.devices();
         float var57 = this.getSpotifySubMaxScroll(var50);
         this.spotifySubScroll = Math.max(0.0F, Math.min(var57, this.spotifySubScroll));
         float var21 = var57 > 1.0F ? 5.0F : 0.0F;
         float var22 = var13 - var21;
         float var23 = 24.0F;
         boolean var24 = var4 >= var12 && var4 <= var12 + var22 && var6 >= var14 && var6 <= var53 && !this.hubDragMoved;
         var1.method_44379((int)var12, (int)var14, (int)(var12 + var13), (int)var53);

         try {
            for (int var25 = 0; var25 < var54.size(); var25++) {
               SpotifyWeb.Device var26 = (SpotifyWeb.Device)var54.get(var25);
               float var27 = var14 + var25 * 27.0F - this.spotifySubScroll;
               if (!(var27 + var23 < var14 - 4.0F) && !(var27 > var53 + 4.0F)) {
                  boolean var28 = var24 && Ui.inside(var4, var6, var12, var27, var22, var23);
                  ThemeRenderer.drawGlassRowCard(var1, var12, var27, var22, var23, 6.0F, var26.active, var28, var11, var8);
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var26.name, Ui.FB, 7.2F, var22 - 50.0F),
                     Ui.FB,
                     var12 + 8.0F,
                     var27 + 4.5F,
                     7.2F,
                     Col.alpha(ThemeRenderer.getTextPrimary(), var8)
                  );
                  Gfx.text(var1, var26.type, Ui.F, var12 + 8.0F, var27 + 14.0F, 5.8F, Col.alpha(ThemeRenderer.getTextMuted(), var8));
               }
            }
         } finally {
            var1.method_44380();
         }

         this.drawRightScrollbar(var1, var12, var14, var13, var50, this.spotifySubScroll, var57, var11, var8);
      } else {
         List var55 = this.filteredSpotifySubItems();
         float var58 = this.getSpotifySubMaxScroll(var50);
         this.spotifySubScroll = Math.max(0.0F, Math.min(var58, this.spotifySubScroll));
         float var59 = var58 > 1.0F ? 5.0F : 0.0F;
         float var60 = var13 - var59;
         float var61 = 25.0F;
         float var62 = 28.0F;
         int var63 = Math.max(0, (int)Math.floor(this.spotifySubScroll / var62) - 1);
         int var64 = Math.min(var55.size() - 1, (int)Math.ceil((this.spotifySubScroll + var50) / var62) + 1);
         boolean var65 = var4 >= var12 && var4 <= var12 + var60 && var6 >= var14 && var6 <= var53 && !this.hubDragMoved;
         var1.method_44379((int)var12, (int)var14, (int)(var12 + var13), (int)var53);

         try {
            if (var55.isEmpty() && this.spotifySubGenreIdx > 0) {
               Gfx.textCentered(
                  var1,
                  "Tidak ada item genre " + TitleCleaner.shortGenreLabel(this.currentFilterChip(this.spotifySubGenreIdx)),
                  Ui.F,
                  var12 + var13 / 2.0F,
                  var14 + var50 / 2.0F - 4.0F,
                  6.8F,
                  Col.alpha(ThemeRenderer.getTextMuted(), var8)
               );
            }

            for (int var66 = var63; var66 <= var64; var66++) {
               SpotifyWeb.Item var29 = (SpotifyWeb.Item)var55.get(var66);
               float var30 = var14 + var66 * var62 - this.spotifySubScroll;
               if (!(var30 + var61 < var14 - 4.0F) && !(var30 > var53 + 4.0F)) {
                  float var31 = var29.isContext() ? 0.0F : 24.0F;
                  float var32 = var60 - (var31 > 0.0F ? var31 + 3.0F : 0.0F);
                  boolean var33 = var65 && Ui.inside(var4, var6, var12, var30, var32, var61);
                  String var34 = TitleCleaner.normalizeGenreOrDefault(var29.genre);
                  String var35 = TitleCleaner.shortGenreLabel(var34);
                  int var36 = TitleCleaner.genreAccentColor(var34);
                  float var37 = 28.0F;
                  float var38 = 12.0F;
                  float var39 = var12 + var32 - var37 - 5.0F;
                  float var40 = var30 + (var61 - var38) / 2.0F;
                  boolean var41 = var65 && Ui.inside(var4, var6, var39 - 2.0F, var30, var37 + 5.0F, var61);
                  ThemeRenderer.drawGlassRowCard(var1, var12, var30, var32, var61, 6.0F, false, var33, var11, var8);
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var29.title, Ui.FB, 7.2F, Math.max(28.0F, var32 - var37 - 18.0F)),
                     Ui.FB,
                     var12 + 8.0F,
                     var30 + 4.0F,
                     7.2F,
                     Col.alpha(ThemeRenderer.getTextPrimary(), var8)
                  );
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var29.subtitle, Ui.F, 5.8F, Math.max(28.0F, var32 - var37 - 18.0F)),
                     Ui.F,
                     var12 + 8.0F,
                     var30 + 14.0F,
                     5.8F,
                     Col.alpha(ThemeRenderer.getTextMuted(), var8)
                  );
                  ThemeRenderer.drawGlassActionPill(var1, var39, var40, var37, var38, 4.5F, true, var41, false, var36, var8);
                  Gfx.textCentered(var1, var35, Ui.FB, var39 + var37 / 2.0F, var40 + 3.4F, 4.9F, Col.alpha(-1, var8));
                  if (var31 > 0.0F) {
                     boolean var42 = var65 && Ui.inside(var4, var6, var12 + var60 - var31, var30, var31, var61);
                     ThemeRenderer.drawGlassActionPill(var1, var12 + var60 - var31, var30, var31, var61, 6.0F, false, var42, false, var11, var8);
                     Gfx.textCentered(
                        var1,
                        "+Q",
                        Ui.FB,
                        var12 + var60 - var31 / 2.0F,
                        var30 + (var61 - 6.0F) / 2.0F,
                        6.0F,
                        Col.alpha(var42 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var8)
                     );
                  }
               }
            }
         } finally {
            var1.method_44380();
         }

         this.drawRightScrollbar(var1, var12, var14, var13, var50, this.spotifySubScroll, var58, var11, var8);
      }

      String var56 = SpotifyWeb.uiMessage();
      Gfx.text(
         var1,
         Gfx.ellipsize(var56 != null && !var56.isEmpty() ? var56 : "Akun Spotify Premium API", Ui.F, 6.0F, var13),
         Ui.F,
         var12,
         this.ly + this.lh - 13.0F,
         6.0F,
         Col.alpha(var10 ? ThemeRenderer.getAccent() : var11, var8)
      );
   }

   private void drawLyrics(
      class_332 var1, Lyrics var2, long var3, double var5, double var7, float var9, Themes.Theme var10, float var11, float var12, boolean var13
   ) {
      float var17 = 11.0F;
      float var18 = 7.0F;
      List var19 = var2.lines;
      float var20 = this.lw - 28.0F;
      if (this.cachedWrapLyrics != var2 || Math.abs(this.cachedWrapW - var20) > 0.5F || this.lineY.length != var19.size() + 1) {
         this.cachedWrapLyrics = var2;
         this.cachedWrapW = var20;
         if (this.lineY.length != var19.size() + 1) {
            this.lineY = new float[var19.size() + 1];
         }

         float var16 = 0.0F;
         ArrayList var15 = new ArrayList(var19.size());

         for (int var21 = 0; var21 < var19.size(); var21++) {
            this.lineY[var21] = var16;
            EtherealLyricSync.WordTimeline var22 = var2.timelineAt(var21);
            String var23 = var22 != null && !var22.text.isEmpty() ? var22.text : ((Lyrics.Line)var19.get(var21)).text;
            List var24 = EtherealSweepRenderer.wrapAlignedRows(var23, Ui.FB, var17, var20);
            var15.add(var24);
            var16 += var24.size() * (var17 + 3.0F) + var18;
         }

         this.lineY[var19.size()] = var16;
         this.cachedTotalH = var16;
         this.cachedWrapped = var15;
      }

      float var51 = this.cachedTotalH;
      List var50 = this.cachedWrapped;
      EtherealLyricSync.SyncState var52 = var3 >= 0L ? var2.syncStateAt(var3) : null;
      int var53 = var52 != null ? var52.activeLineIdx() : -1;
      int var54 = var52 != null ? var52.focusLineIdx() : -1;
      boolean var55 = var3 >= 0L && var52 != null && var52.showWaitDots();
      EtherealSweepRenderer.SweepPalette var25 = EtherealSweepRenderer.resolvePalette();
      boolean var26 = ThemeRenderer.isGlassTheme();
      float var27 = 0.0F;
      if (var3 < 0L) {
         var27 = 18.0F;
         float var14 = 0.55F + 0.45F * (float)Math.sin(Anim.seconds() * 5.0);
         if (var26) {
            ThemeRenderer.drawGlassRowCard(var1, this.lx + 10.0F, var11 + 6.0F, this.lw - 20.0F, 14.0F, 6.0F, true, false, ThemeRenderer.getAccent(), var9);
            Gfx.circle(var1, this.lx + 19.0F, var11 + 13.0F, 2.3F, Col.alpha(ThemeRenderer.getAccentSecondary(), var9 * var14));
            Gfx.text(
               var1,
               Gfx.ellipsize("Menyambungkan stream & menunggu audio mulai (> 0ms)...", Ui.F, 6.0F, this.lw - 38.0F),
               Ui.F,
               this.lx + 26.0F,
               var11 + 10.0F,
               6.0F,
               Col.alpha(ThemeRenderer.getTextPrimary(), var9)
            );
         } else {
            Gfx.round(var1, this.lx + 10.0F, var11 + 6.0F, this.lw - 20.0F, 14.0F, 6.0F, Col.alpha(-14670543, var9 * 0.9F));
            Gfx.roundOutline(var1, this.lx + 10.0F, var11 + 6.0F, this.lw - 20.0F, 14.0F, 6.0F, 0.5F, Col.alpha(-10496, var9 * 0.65F));
            Gfx.circle(var1, this.lx + 19.0F, var11 + 13.0F, 2.3F, Col.alpha(-10496, var9 * var14));
            Gfx.text(
               var1,
               Gfx.ellipsize("Menyambungkan stream & menunggu audio mulai (> 0ms)...", Ui.F, 6.0F, this.lw - 38.0F),
               Ui.F,
               this.lx + 26.0F,
               var11 + 10.0F,
               6.0F,
               Col.alpha(-10496, var9)
            );
         }
      } else if (var55) {
         var27 = 18.0F;
         if (var26) {
            ThemeRenderer.drawGlassRowCard(var1, this.lx + 10.0F, var11 + 6.0F, this.lw - 20.0F, 14.0F, 6.0F, true, false, ThemeRenderer.getAccent(), var9);
         } else {
            Gfx.round(var1, this.lx + 10.0F, var11 + 6.0F, this.lw - 20.0F, 14.0F, 6.0F, Col.alpha(-14670543, var9 * 0.88F));
            Gfx.roundOutline(var1, this.lx + 10.0F, var11 + 6.0F, this.lw - 20.0F, 14.0F, 6.0F, 0.5F, Col.alpha(var25.activeArgb(), var9 * 0.5F));
         }

         EtherealSweepRenderer.drawWaitDots2D(var1, this.lx + 26.0F, var11 + 13.0F, 2.1F, 7.2F, var52.waitProgress(var3), var9, var25, ConfigManager.get().glow);
         String var28 = var54 >= 0 && var54 < var19.size() && var54 == 0 ? "Intro" : "Instrumental";
         Gfx.text(var1, var28, Ui.F, this.lx + 44.0F, var11 + 10.0F, 6.0F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      }

      int var56 = var54 >= 0 ? var54 : var53;
      float var48 = var56 < 0 ? 0.0F : this.lineY[var56] - var12 * 0.38F;
      if (Anim.seconds() - this.lastUserScroll < 3.0) {
         var48 = this.userScroll;
      }

      var48 = Math.max(0.0F, Math.min(Math.max(0.0F, var51 - var12 + 20.0F), var48));
      if (this.scroll < 0.0F) {
         this.scroll = var48;
      }

      this.scroll = Anim.approach(this.scroll, var48, 5.0F);
      int var30 = ThemeRenderer.getTextPrimary();
      int var31 = ThemeRenderer.getTextMuted();
      int var32 = var26 ? Col.alpha(var31, 0.72F) : -7567706;
      int var33 = var26 ? Col.alpha(var31, 0.5F) : -11054484;
      int var34 = var54 >= 0 ? var54 : var53;
      boolean var35 = ConfigManager.get().glow && !var13;

      for (int var36 = 0; var36 < var19.size(); var36++) {
         float var37 = var11 + 12.0F + var27 + this.lineY[var36] - this.scroll;
         if (!(var37 > var11 + var12) && !(var37 + (this.lineY[var36 + 1] - this.lineY[var36]) < var11)) {
            boolean var38 = Ui.inside(var5, var7, this.lx, var37 - 2.0F, this.lw, this.lineY[var36 + 1] - this.lineY[var36] - var18 + 4.0F);
            boolean var39 = var36 == var53;
            int var40 = var39 ? (var26 ? var30 : -1) : (var36 < var34 ? var32 : var33);
            if (var38 && !var39) {
               var40 = Col.lerp(var40, var26 ? var30 : -1, var26 ? 0.55F : 0.5F);
            }

            List var41 = (List)var50.get(var36);
            if (var26 && (var39 || var38) && !var13) {
               float var42 = var41.size() * (var17 + 3.0F) - 3.0F;
               ThemeRenderer.drawGlassRowCard(
                  var1,
                  this.lx + 8.0F,
                  var37 - 2.5F,
                  this.lw - 16.0F,
                  var42 + 5.0F,
                  7.0F,
                  var39,
                  var38,
                  ThemeRenderer.getAccent(),
                  var9 * (var39 ? 0.65F : 0.45F)
               );
            }

            EtherealLyricSync.WordTimeline var57 = var39 ? var2.timelineAt(var36) : null;
            int var43 = var57 != null && !var57.text.isEmpty() ? var57.text.length() : Math.max(1, ((Lyrics.Line)var19.get(var36)).text.length());
            boolean var44 = var57 != null && Fonts.isRtl(var57.text);

            for (int var45 = 0; var45 < var41.size(); var45++) {
               float var46 = var37 + var45 * (var17 + 3.0F);
               EtherealSweepRenderer.AlignedRow var47 = (EtherealSweepRenderer.AlignedRow)var41.get(var45);
               if (var39) {
                  EtherealSweepRenderer.drawSweptRow2D(
                     var1, var47.text(), var57, var47.offset(), var43, var3, Ui.FB, this.lx + 14.0F, var46, var17, var25, var9, var35, true, var44
                  );
               } else {
                  Gfx.text(var1, Lyrics.show(var47.text()), Ui.FB, this.lx + 14.0F, var46, var17, Col.alpha(var40, var9));
               }
            }
         }
      }
   }

   private void drawLyricsSyncBar(class_332 var1, MediaManager var2, Track var3, float var4, double var5, double var7, float var9) {
      int var10 = ThemeRenderer.getAccent();
      float var11 = this.lx + 8.0F;
      float var12 = this.lw - 16.0F;
      float var13 = 13.5F;
      float var14 = var4 + 3.0F;
      float var15 = 28.0F;
      float var16 = 30.0F;
      float var17 = 28.0F;
      float var18 = 3.0F;
      float var19 = var11 + var12 - var17;
      float var20 = var19 - var18 - var16;
      float var21 = var20 - var18 - var15;
      int var22 = var2.songLyricOffsetMs();
      boolean var23 = var3 != null && !var3.isEmpty();
      boolean var24 = var22 != 0;
      Gfx.round(var1, var11, var14 - 1.0F, var12, var13 + 2.0F, 6.0F, Col.alpha(ThemeRenderer.getSubPanelBg(), var9 * 0.72F));
      Gfx.roundOutline(
         var1, var11, var14 - 1.0F, var12, var13 + 2.0F, 6.0F, 0.5F, Col.alpha(var24 ? var10 : ThemeRenderer.getBorder(), var9 * (var24 ? 0.55F : 0.45F))
      );
      String var25 = "Sync Lirik";
      float var26 = var11 + 6.0F;
      Gfx.text(var1, var25, Ui.FB, var26, var14 + 3.6F, 5.6F, Col.alpha(ThemeRenderer.getTextMuted(), var9));
      String var27 = var22 == 0 ? "0.0s" : String.format(Locale.ROOT, "%+.1fs", var22 / 1000.0);
      float var28 = var26 + Gfx.textWidth(var25, Ui.FB, 5.6F) + 6.0F;
      float var29 = Math.max(26.0F, Gfx.textWidth(var27, Ui.FB, 5.3F) + 8.0F);
      if (var28 + var29 + 4.0F < var21) {
         ThemeRenderer.drawGlassActionPill(var1, var28, var14 + 0.5F, var29, var13 - 1.0F, 4.5F, var24, false, false, var10, var9);
         int var30 = var24 ? (ThemeRenderer.isGlassTheme() ? ThemeRenderer.getTextPrimary() : -1) : ThemeRenderer.getTextMuted();
         Gfx.textCentered(var1, var27, Ui.FB, var28 + var29 / 2.0F, var14 + 3.6F, 5.3F, Col.alpha(var30, var9));
      }

      boolean var34 = var23 && Ui.inside(var5, var7, var21, var14, var15, var13);
      boolean var31 = var23 && Ui.inside(var5, var7, var20, var14, var16, var13);
      boolean var32 = var23 && Ui.inside(var5, var7, var19, var14, var17, var13);
      ThemeRenderer.drawGlassActionPill(var1, var21, var14, var15, var13, 5.0F, false, var34, false, var10, var9 * (var23 ? 1.0F : 0.45F));
      Gfx.textCentered(
         var1,
         "-0.5s",
         Ui.FB,
         var21 + var15 / 2.0F,
         var14 + 3.6F,
         5.3F,
         Col.alpha(var34 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var9 * (var23 ? 1.0F : 0.45F))
      );
      ThemeRenderer.drawGlassActionPill(var1, var20, var14, var16, var13, 5.0F, var24, var31, false, var10, var9 * (var23 ? 1.0F : 0.45F));
      int var33 = var24
         ? (ThemeRenderer.isGlassTheme() ? ThemeRenderer.getTextPrimary() : -1)
         : (var31 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted());
      Gfx.textCentered(var1, "Reset", Ui.FB, var20 + var16 / 2.0F, var14 + 3.6F, 5.3F, Col.alpha(var33, var9 * (var23 ? 1.0F : 0.45F)));
      ThemeRenderer.drawGlassActionPill(var1, var19, var14, var17, var13, 5.0F, false, var32, false, var10, var9 * (var23 ? 1.0F : 0.45F));
      Gfx.textCentered(
         var1,
         "+0.5s",
         Ui.FB,
         var19 + var17 / 2.0F,
         var14 + 3.6F,
         5.3F,
         Col.alpha(var32 ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), var9 * (var23 ? 1.0F : 0.45F))
      );
   }

   private boolean handleLyricsSyncBarClick(double var1, double var3, MediaManager var5, Track var6) {
      float var7 = this.ly + 26.0F;
      if (!Ui.inside(var1, var3, this.lx, var7, this.lw, 20.0F)) {
         return false;
      }

      if (var6 != null && !var6.isEmpty()) {
         float var8 = this.lx + 8.0F;
         float var9 = this.lw - 16.0F;
         float var10 = 13.5F;
         float var11 = var7 + 3.0F;
         float var12 = 28.0F;
         float var13 = 30.0F;
         float var14 = 28.0F;
         float var15 = 3.0F;
         float var16 = var8 + var9 - var14;
         float var17 = var16 - var15 - var13;
         float var18 = var17 - var15 - var12;
         if (Ui.inside(var1, var3, var18, var11 - 1.0F, var12, var10 + 2.0F)) {
            var5.adjustSongLyricOffsetMs(-500);
            UiSounds.play(UiSounds.CLICK, 0.92F);
            return true;
         } else if (Ui.inside(var1, var3, var17, var11 - 1.0F, var13, var10 + 2.0F)) {
            var5.resetSongLyricOffsetMs();
            UiSounds.play(UiSounds.TOGGLE_OFF, 1.05F);
            return true;
         } else if (Ui.inside(var1, var3, var16, var11 - 1.0F, var14, var10 + 2.0F)) {
            var5.adjustSongLyricOffsetMs(500);
            UiSounds.play(UiSounds.CLICK, 1.15F);
            return true;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private void button(
      class_332 var1, int var2, float var3, float var4, float var5, String var6, boolean var7, double var8, double var10, float var12, boolean var13
   ) {
      boolean var14 = Ui.inside(var8, var10, var3 - var5, var4 - var5, var5 * 2.0F, var5 * 2.0F);
      if (var14 && this.btnHover[var2] < 0.05F) {
         UiSounds.play(UiSounds.HOVER, 1.2F);
      }

      this.btnHover[var2] = Anim.approach(this.btnHover[var2], var14 ? 1.0F : 0.0F, 14.0F);
      this.btnPress[var2] = Anim.approach(this.btnPress[var2], 0.0F, 9.0F);
      float var15 = var5 * (1.0F + this.btnHover[var2] * 0.08F - this.btnPress[var2] * 0.14F);
      if (var7) {
         boolean var16 = ThemeRenderer.isGlassTheme() && ThemeRenderer.isReGlassLight();
         if (!var13) {
            Gfx.glow(
               var1,
               var3 - var15,
               var4 - var15,
               var15 * 2.0F,
               var15 * 2.0F,
               var15,
               5.0F,
               Col.alpha(ThemeRenderer.getAccent(), var12 * (0.3F + 0.3F * this.btnHover[var2]))
            );
         }

         Gfx.circle(var1, var3, var4, var15, Col.alpha(var16 ? ThemeRenderer.getAccent() : -1, var12));
         Icons.draw(
            var1, var6, var3 + (var6.equals("play") ? 1.0F : 0.0F), var4, var15 * 0.95F, Col.alpha(var16 ? ThemeRenderer.getOnAccentText() : -15330529, var12)
         );
      } else {
         Gfx.circle(var1, var3, var4, var15, Col.alpha(Col.lerp(ThemeRenderer.getSurfaceBg(), ThemeRenderer.getSurfaceHoverBg(), this.btnHover[var2]), var12));
         Icons.draw(var1, var6, var3, var4, var15 * 0.95F, Col.alpha(ThemeRenderer.getTextPrimary(), var12));
      }
   }

   private void triggerHubSearch() {
      this.listPage = 0;
      this.hubScroll = 0.0F;
      this.hubDiscoveryQuery = "";
      this.spotifyAccountSubmode = false;
      NativeMusicHub.search(this.channelForTab(), this.searchText, null);
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      double var14 = var1.comp_4798();
      float var10;
      double var12;
      if (Ui.inside(
         var14,
         var12 = var1.comp_4799(),
         this.px + this.pw - (var10 = Gfx.textWidth(ThemeRenderer.getTheme().displayName, Ui.FB, 6.0F) + 23.0F) - 14.0F,
         this.py + this.ph - 14.0F,
         var10,
         12.0F
      )) {
         ConfigManager.get().uiTheme = ThemeRenderer.getTheme().next();
         ThemeRenderer.syncReGlassCache();
         ConfigManager.save();
         UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
         return true;
      }

      MediaManager var16 = MediaManager.get();
      Track var17 = var16.track();
      if (this.editing && !Ui.inside(var14, var12, this.tbX, this.tbY, this.tbW, this.tbH)) {
         this.editing = false;
      }

      this.searchFocused = false;
      this.plNameFocused = false;
      float var18 = 8.0F;
      float var19 = this.ly + 6.0F;
      float var20 = 16.0F;
      float var21 = 50.0F;
      float var22 = this.lw - var18 * 2.0F - var21 - 6.0F;
      float var23 = Math.min(64.0F, (var22 - 12.0F) / 5.0F);

      for (int var24 = 0; var24 < 5; var24++) {
         float var8 = this.lx + var18 + var24 * (var23 + 3.0F);
         if (Ui.inside(var14, var12, var8, var19, var23, var20)) {
            this.panelTab = var24;
            this.listPage = 0;
            this.hubScroll = 0.0F;
            this.queueScroll = 0.0F;
            this.spotifySubScroll = 0.0F;
            this.spotifyAccountSubmode = false;
            UiSounds.play(UiSounds.TAB, 1.05F + var24 * 0.03F);
            if (var24 == 1) {
               this.searchText = NativeMusicHub.lastQuery(NativeMusicHub.Channel.SPOTIFY);
               NativeMusicHub.ensureInitial(NativeMusicHub.Channel.SPOTIFY, null);
               NebulaDownloader.warmIndexAsync();
            } else if (var24 == 2) {
               this.searchText = NativeMusicHub.lastQuery(NativeMusicHub.Channel.YTMUSIC);
               NativeMusicHub.ensureInitial(NativeMusicHub.Channel.YTMUSIC, null);
               NebulaDownloader.warmIndexAsync();
            } else if (var24 == 3) {
               this.searchText = NativeMusicHub.lastQuery(NativeMusicHub.Channel.LOCAL);
               NativeMusicHub.ensureInitial(NativeMusicHub.Channel.LOCAL, null);
            }

            return true;
         }
      }

      float var47 = this.lx + this.lw - var21 - var18;
      if (Ui.inside(var14, var12, var47, var19, var21, var20)) {
         UiSounds.play(UiSounds.CLICK, 1.05F);
         if (NativeAudioPlayer.get().isActive()) {
            NativeAudioPlayer.get().stop();
         } else {
            NativeAudioPlayer.NativeTrack var48 = NativeAudioPlayer.get().activeTrack();
            if (var48 != null) {
               NativeMusicHub.openInExternalApp(var48);
            } else {
               SpotifyWeb.wakeSpotifyApp();
            }
         }

         return true;
      } else if (this.panelTab <= 0 || !Ui.inside(var14, var12, this.lx, this.ly + 26.0F, this.lw, this.lh - 26.0F)) {
         float var46 = this.leftW();
         float var25 = this.px + 10.0F;
         float var26 = this.py + 12.0F;
         float var27 = var46 - 12.0F;
         float var28 = (var27 - 4.0F) / 2.0F;

         for (int var7 = 0; var7 < 2; var7++) {
            float var6 = var25 + var7 * (var28 + 4.0F);
            if (Ui.inside(var14, var12, var6, var26, var28, 15.0F)) {
               if (this.leftTab != var7) {
                  this.leftTab = var7;
                  this.pickPlaylistOpen = false;
                  UiSounds.play(UiSounds.TAB, 1.05F + var7 * 0.05F);
               }

               return true;
            }
         }

         if (this.leftTab == 1 && Ui.inside(var14, var12, var25 - 2.0F, this.py + 30.0F, var27 + 4.0F, this.ph - 47.0F)) {
            return this.handleLeftPlaylistClick(var14, var12, var46);
         }

         if (this.leftTab == 0
            && this.pickPlaylistOpen
            && this.handlePlaylistPickerClick(var14, var12, var25, this.py + 31.0F, var27, Math.max(48.0F, Math.min(var46 - 50.0F, this.ph - 236.0F)) + 24.0F)) {
            return true;
         }

         if (this.leftTab == 0 && var17 != null && !this.pickPlaylistOpen) {
            float var29 = Math.max(48.0F, Math.min(var46 - 50.0F, this.ph - 236.0F));
            float var30 = this.px + (var46 - var29) / 2.0F + 4.0F;
            float var31 = this.py + 31.0F;
            String var32 = TitleCleaner.normalizeGenreOrDefault(var17.genre);
            String var33 = TitleCleaner.shortGenreLabel(var32);
            float var34 = Math.min(var29 - 8.0F, Math.max(22.0F, Gfx.textWidth(var33, Ui.FB, 5.0F) + 9.0F));
            float var35 = 11.5F;
            float var36 = var30 + var29 - var34 - 4.0F;
            float var37 = var31 + var29 - var35 - 4.0F;
            if (Ui.inside(var14, var12, var36, var37, var34, var35)) {
               String var38 = TitleCleaner.nextGenre(var32);
               NativeAudioPlayer.NativeTrack var39 = NativeAudioPlayer.get().activeTrack();
               if (var39 != null && NativeAudioPlayer.get().isActive()) {
                  var39.setGenre(var38);
               }

               MediaManager.get().setTrackGenre(var38);
               PlaylistManager.get().setStatusNotice("Genre lagu aktif: " + var38);
               UiSounds.play(UiSounds.CLICK, 1.12F);
               return true;
            }
         }

         if (this.leftTab == 0) {
            float var42 = this.px + 14.0F;
            float var4 = this.playlistRowY();
            float var49 = var46 - 20.0F;
            float var3 = Math.min(48.0F, var49 * 0.3F);
            float var53 = var49 - var3 - 4.0F;
            if (Ui.inside(var14, var12, var42, var4, var53, 14.5F)) {
               this.pickPlaylistOpen = !this.pickPlaylistOpen;
               UiSounds.play(UiSounds.CLICK, 1.15F);
               return true;
            }

            if (Ui.inside(var14, var12, var42 + var53 + 4.0F, var4, var3, 14.5F)) {
               PlaylistManager.get().addCurrentTrack(PlaylistManager.get().selectedPlaylistId());
               this.pickPlaylistOpen = false;
               UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
               return true;
            }
         }

         if (this.leftTab == 0) {
            if (var17 != null && var17.durationMs > 0L && Ui.inside(var14, var12, this.barX - 4.0F, this.barY - 7.0F, this.barW + 8.0F, 14.0F)) {
               this.seeking = true;
               this.seekFrac = (float)Math.max(0.0, Math.min(1.0, (var14 - this.barX) / this.barW));
               UiSounds.play(UiSounds.CLICK, 1.2F);
               return true;
            }

            if (var17 != null && Ui.inside(var14, var12, this.tbX, this.tbY, this.tbW, this.tbH)) {
               this.editing = true;
               this.timeText = "";
               UiSounds.play(UiSounds.CLICK, 1.2F);
               return true;
            }

            for (int var45 = 0; var45 < 2; var45++) {
               if (var17 != null && Ui.inside(var14, var12, var45 == 0 ? this.mX : this.pX, this.tbY, this.jW, this.tbH)) {
                  long var50 = Math.max(0L, var16.positionRaw() + (var45 == 0 ? -10000 : 10000));
                  if (var17.durationMs > 0L) {
                     var50 = Math.min(var50, var17.durationMs - 500L);
                  }

                  this.jump(var50);
                  UiSounds.play(UiSounds.CLICK, var45 == 0 ? 1.05F : 1.2F);
                  return true;
               }
            }

            if (Ui.inside(var14, var12, this.iconX - 7.0F, this.vY - 7.0F, 14.0F, 14.0F)) {
               AppVolume.toggleMute();
               UiSounds.play(UiSounds.CLICK, 1.1F);
               return true;
            }

            if (this.volShown >= 0.0F && Ui.inside(var14, var12, this.vX - 4.0F, this.vY - 7.0F, this.vW + 34.0F, 14.0F)) {
               this.volDrag = true;
               this.volShown = (float)Math.max(0.0, Math.min(1.0, (var14 - this.vX) / this.vW));
               AppVolume.set(this.volShown);
               UiSounds.play(UiSounds.SLIDER, 1.0F);
               return true;
            }

            float var43 = this.ctlMid;
            float var41 = this.ctlY;
            if (Ui.inside(var14, var12, var43 - 72.0F - 10.0F, var41 - 10.0F, 20.0F, 20.0F)) {
               this.btnPress[4] = 1.0F;
               UiSounds.play(UiSounds.CLICK, 1.15F);
               if (NativeAudioPlayer.get().isActive()) {
                  NativeAudioPlayer.get().toggleShuffle();
               } else {
                  SpotifyWeb.toggleShuffle(null);
               }

               return true;
            }

            if (Ui.inside(var14, var12, var43 + 72.0F - 10.0F, var41 - 10.0F, 20.0F, 20.0F)) {
               this.btnPress[3] = 1.0F;
               UiSounds.play(UiSounds.CLICK, 1.15F);
               var16.cycleRepeat();
               return true;
            }

            this.transportCoords[0][0] = var43 - 40.0F;
            this.transportCoords[1][0] = var43;
            this.transportCoords[2][0] = var43 + 40.0F;

            for (int var51 = 0; var51 < 3; var51++) {
               double var54 = var14 - this.transportCoords[var51][0];
               double var56 = var12 - var41;
               float var57 = this.transportCoords[var51][1] + 2.0F;
               if (!(var54 * var54 + var56 * var56 > var57 * var57)) {
                  this.btnPress[var51] = 1.0F;
                  UiSounds.play(UiSounds.CLICK, var51 == 1 ? 1.0F : 1.15F);
                  if (var51 == 0) {
                     var16.previous();
                  } else if (var51 == 1) {
                     var16.playPause();
                  } else {
                     var16.next();
                  }

                  return true;
               }
            }
         }

         if (this.panelTab == 0) {
            if (this.handleLyricsSyncBarClick(var14, var12, var16, var17)) {
               return true;
            }

            Lyrics var52 = var16.lyrics();
            float var44 = this.ly + 26.0F + 20.0F;
            if (var52 != null && Ui.inside(var14, var12, this.lx, var44, this.lw, this.lh - 26.0F - 20.0F) && this.lineY.length == var52.lines.size() + 1) {
               for (int var55 = 0; var55 < var52.lines.size(); var55++) {
                  float var40 = var44 + 12.0F + this.lineY[var55] - this.scroll;
                  if (!(var12 < var40 - 2.0F) && !(var12 >= var40 + this.lineY[var55 + 1] - this.lineY[var55])) {
                     var16.seek(Math.max(0L, var52.lines.get(var55).start));
                     this.lastUserScroll = -10.0;
                     UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                     return true;
                  }
               }
            }
         }

         return super.method_25402(var1, var2);
      } else if (this.panelTab == 1 && this.spotifyAccountSubmode) {
         return this.handleSpotifySubPanelClick(var14, var12);
      } else {
         return this.panelTab == 4 ? this.handleQueuePanelClick(var14, var12) : this.handleHubPanelClick(var14, var12, this.channelForTab());
      }
   }

   private boolean handlePlaylistPickerClick(double var1, double var3, float var5, float var6, float var7, float var8) {
      if (!Ui.inside(var1, var3, var5, var6, var7, var8)) {
         return false;
      }

      if (Ui.inside(var1, var3, var5 + var7 - 18.0F, var6 + 3.0F, 15.0F, 13.0F)) {
         this.pickPlaylistOpen = false;
         UiSounds.play(UiSounds.CLICK, 0.95F);
         return true;
      }

      float var9 = var6 + var8 - 18.0F;
      if (Ui.inside(var1, var3, var5 + 5.0F, var9, var7 - 10.0F, 14.0F)) {
         PlaylistManager.Playlist var16 = PlaylistManager.get().createPlaylist("");
         PlaylistManager.get().addCurrentTrack(var16.id);
         this.pickPlaylistOpen = false;
         UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
         return true;
      }

      List var10 = PlaylistManager.get().playlists();
      float var11 = var6 + 20.0F;
      float var12 = Math.max(24.0F, var8 - 42.0F);
      float var13 = 16.0F;

      for (int var14 = 0; var14 < var10.size(); var14++) {
         float var15 = var11 + var14 * (var13 + 2.0F) - this.plPickScroll;
         if (!(var15 + var13 < var11) && !(var15 > var11 + var12) && Ui.inside(var1, var3, var5 + 5.0F, var15, var7 - 10.0F, var13)) {
            PlaylistManager.get().addCurrentTrack(((PlaylistManager.Playlist)var10.get(var14)).id);
            this.pickPlaylistOpen = false;
            UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
            return true;
         }
      }

      return true;
   }

   private boolean handleLeftPlaylistClick(double var1, double var3, float var5) {
      float var6 = this.px + 10.0F;
      float var7 = this.py + 31.0F;
      float var8 = var5 - 12.0F;
      float var9 = this.ph - 49.0F;
      PlaylistManager var10 = PlaylistManager.get();
      float var11 = 38.0F;
      float var12 = var8 - var11 - 4.0F;
      if (Ui.inside(var1, var3, var6, var7, var12, 16.0F)) {
         this.plNameFocused = true;
         UiSounds.play(UiSounds.CLICK, 1.15F);
         return true;
      }

      if (Ui.inside(var1, var3, var6 + var12 + 4.0F, var7, var11, 16.0F)) {
         var10.createPlaylist(this.plNewName);
         this.plNewName = "";
         this.plNameFocused = false;
         this.plTrackScroll = 0.0F;
         UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
         return true;
      }

      float var13 = var7 + 18.0F;
      int var14 = this.hitGenreStrip(var1, var3, var6, var13, var8, 13.0F, 4.7F);
      if (var14 >= 0) {
         this.plGenreIdx = var14;
         this.plListScroll = 0.0F;
         this.plTrackScroll = 0.0F;
         UiSounds.play(UiSounds.TAB, 1.08F);
         return true;
      }

      List var15 = this.filteredPlaylists(var10.playlists());
      float var16 = var7 + 33.0F;
      float var17 = 42.0F;
      if (Ui.inside(var1, var3, var6, var16, var8, var17)) {
         float var37 = 15.5F;

         for (int var38 = 0; var38 < var15.size(); var38++) {
            float var39 = var16 + 3.0F + var38 * (var37 + 2.0F) - this.plListScroll;
            if (!(var39 + var37 < var16) && !(var39 > var16 + var17)) {
               float var40 = 14.0F;
               float var41 = var8 - var40 - 8.0F;
               float var42 = 26.0F;
               float var43 = var6 + var41 - var42 - 2.0F;
               if (Ui.inside(var1, var3, var6 + 5.0F + var41, var39, var40, var37)) {
                  var10.deletePlaylist(((PlaylistManager.Playlist)var15.get(var38)).id);
                  this.plTrackScroll = 0.0F;
                  UiSounds.play(UiSounds.CLICK, 0.9F);
                  return true;
               }

               if (Ui.inside(var1, var3, var43, var39 + 1.0F, var42, var37 - 2.0F)) {
                  var10.cyclePlaylistGenre(((PlaylistManager.Playlist)var15.get(var38)).id);
                  UiSounds.play(UiSounds.CLICK, 1.12F);
                  return true;
               }

               if (Ui.inside(var1, var3, var6 + 3.0F, var39, var41, var37)) {
                  var10.selectPlaylist(((PlaylistManager.Playlist)var15.get(var38)).id);
                  this.plTrackScroll = 0.0F;
                  UiSounds.play(UiSounds.TAB, 1.1F);
                  return true;
               }
            }
         }

         return true;
      } else {
         float var18 = var16 + var17 + 3.0F;
         float var19 = 15.5F;
         float var20 = var8 * 0.44F;
         float var21 = 28.0F;
         float var22 = var8 - var20 - var21 - 6.0F;
         PlaylistManager.Playlist var23 = var10.selectedPlaylist();
         if (Ui.inside(var1, var3, var6, var18, var20, var19)) {
            if (var23 != null) {
               var10.playPlaylist(var23.id, 0);
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
            }

            return true;
         } else if (Ui.inside(var1, var3, var6 + var20 + 3.0F, var18, var21, var19)) {
            if (NativeAudioPlayer.get().isActive()) {
               NativeAudioPlayer.get().toggleShuffle();
            } else {
               SpotifyWeb.toggleShuffle(null);
            }

            UiSounds.play(UiSounds.CLICK, 1.15F);
            return true;
         } else {
            if (Ui.inside(var1, var3, var6 + var20 + var21 + 6.0F, var18, var22, var19)) {
               MediaManager.get().cycleRepeat();
               UiSounds.play(UiSounds.CLICK, 1.15F);
               return true;
            }

            float var24 = var18 + var19 + 4.0F;
            if (var23 != null && Ui.inside(var1, var3, var6 + var8 - 30.0F, var24 - 2.0F, 30.0F, 11.0F)) {
               var10.cyclePlaylistGenre(var23.id);
               UiSounds.play(UiSounds.CLICK, 1.12F);
               return true;
            }

            float var25 = var24 + 10.5F;
            float var26 = var7 + var9 - 25.0F;
            float var27 = Math.max(30.0F, var26 - var25 - 3.0F);
            List var28 = var23 != null ? this.filteredPlaylistTrackIndices(var23) : List.of();
            if (var23 != null && Ui.inside(var1, var3, var6, var25, var8, var27)) {
               float var44 = 21.0F;

               for (int var45 = 0; var45 < var28.size(); var45++) {
                  int var46 = (Integer)var28.get(var45);
                  float var32 = var25 + 3.0F + var45 * (var44 + 2.0F) - this.plTrackScroll;
                  if (!(var32 + var44 < var25) && !(var32 > var25 + var27)) {
                     float var33 = 14.0F;
                     float var34 = var8 - var33 - 8.0F;
                     float var35 = 25.0F;
                     float var36 = var6 + 3.0F + var34 - var35 - 2.0F;
                     if (Ui.inside(var1, var3, var6 + 5.0F + var34, var32, var33, var44)) {
                        var10.removeTrack(var23.id, var46);
                        UiSounds.play(UiSounds.CLICK, 0.95F);
                        return true;
                     }

                     if (Ui.inside(var1, var3, var36, var32 + 2.0F, var35, var44 - 4.0F)) {
                        var10.cycleTrackGenre(var23.id, var46);
                        UiSounds.play(UiSounds.CLICK, 1.12F);
                        return true;
                     }

                     if (Ui.inside(var1, var3, var6 + 3.0F, var32, var34, var44)) {
                        var10.playPlaylist(var23.id, var46);
                        UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
                        return true;
                     }
                  }
               }

               return true;
            } else {
               float var29 = (var8 - 9.0F) / 4.0F;

               for (int var30 = 0; var30 < 4; var30++) {
                  float var31 = var6 + var30 * (var29 + 3.0F);
                  if (Ui.inside(var1, var3, var31, var26, var29, 13.5F)) {
                     if (var30 == 0) {
                        MediaManager.get().previous();
                        UiSounds.play(UiSounds.CLICK, 1.05F);
                     } else if (var30 == 1) {
                        MediaManager.get().playPause();
                        UiSounds.play(UiSounds.CLICK, 1.0F);
                     } else if (var30 == 2) {
                        MediaManager.get().next();
                        UiSounds.play(UiSounds.CLICK, 1.15F);
                     } else {
                        var10.addCurrentTrack(var23 != null ? var23.id : null);
                        UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
                     }

                     return true;
                  }
               }

               return true;
            }
         }
      }
   }

   private boolean handleHubPanelClick(double var1, double var3, NativeMusicHub.Channel var5) {
      float var7 = this.lx + 10.0F;
      float var8 = this.ly + 30.0F;
      float var9 = this.lw - 20.0F;
      float var10 = 38.0F;
      float var11 = 44.0F;
      float var12 = Math.max(60.0F, var9 - var10 - var11 - 8.0F);
      float var13 = 19.0F;
      if (Ui.inside(var1, var3, var7, var8, var12, 19.0F)) {
         this.searchFocused = true;
         UiSounds.play(UiSounds.CLICK, 1.15F);
         return true;
      }

      if (Ui.inside(var1, var3, var7 + var12 + 4.0F, var8, var10, var13)) {
         UiSounds.play(UiSounds.CLICK, 1.1F);
         this.triggerHubSearch();
         return true;
      }

      if (Ui.inside(var1, var3, var7 + var12 + var10 + 8.0F, var8, var11, var13)) {
         UiSounds.play(UiSounds.CLICK, 1.1F);
         String var23 = class_310.method_1551().field_1774.method_1460();
         if (var23 != null && !var23.trim().isEmpty()) {
            this.searchText = var23.trim().replaceAll("[\\r\\n]", "");
            this.triggerHubSearch();
         }

         return true;
      } else {
         float var14 = var8 + var13 + 5.0F;
         float var15 = 15.0F;
         if (var5 == NativeMusicHub.Channel.SPOTIFY) {
            int var16 = SpotifyWeb.connected() ? 3 : 2;
            float var6 = (var9 - (var16 - 1) * 4.0F) / var16;

            for (int var17 = 0; var17 < var16; var17++) {
               float var18 = var7 + var17 * (var6 + 4.0F);
               if (Ui.inside(var1, var3, var18, var14, var6, var15)) {
                  UiSounds.play(UiSounds.TAB, 1.05F);
                  if (var17 == 0) {
                     this.searchText = "";
                     this.hubDiscoveryQuery = "";
                     this.hubScroll = 0.0F;
                     NativeMusicHub.search(NativeMusicHub.Channel.SPOTIFY, "", null);
                  } else if (SpotifyWeb.connected() && var17 == 1) {
                     this.spotifyAccountSubmode = true;
                     this.spotifySubScroll = 0.0F;
                     SpotifyWeb.loadLiked(null);
                  } else {
                     SpotifyWeb.wakeSpotifyApp();
                  }

                  return true;
               }
            }
         } else if (var5 == NativeMusicHub.Channel.YTMUSIC) {
            float var24 = (var9 - 4.0F) / 2.0F;
            if (Ui.inside(var1, var3, var7, var14, var24, var15)) {
               UiSounds.play(UiSounds.TAB, 1.05F);
               this.searchText = "";
               this.hubDiscoveryQuery = "";
               this.hubScroll = 0.0F;
               NativeMusicHub.search(NativeMusicHub.Channel.YTMUSIC, "", null);
               return true;
            }

            if (Ui.inside(var1, var3, var7 + var24 + 4.0F, var14, var24, var15)) {
               UiSounds.play(UiSounds.CLICK, 1.05F);
               NativeMusicHub.openInExternalApp(
                  new NativeAudioPlayer.NativeTrack("", "YT Music", this.searchText, "", "", 0L, "", null, "", "https://music.youtube.com", "", "", false)
               );
               return true;
            }
         } else if (Ui.inside(var1, var3, var7, var14, var9, var15)) {
            UiSounds.play(UiSounds.CLICK, 1.1F);
            this.hubScroll = 0.0F;
            NativeMusicHub.search(NativeMusicHub.Channel.LOCAL, this.searchText, null);
            return true;
         }

         float var25 = var14 + var15 + 3.0F;
         int var26 = this.hitGenreStrip(var1, var3, var7, var25, var9, 14.0F, 5.1F);
         if (var26 >= 0) {
            UiSounds.play(UiSounds.TAB, 1.08F);
            this.hubGenreIdx = var26;
            this.hubScroll = 0.0F;
            String var28 = this.currentFilterChip(var26);
            String var19 = this.searchText == null ? "" : this.searchText.trim();
            boolean var20 = !this.hubDiscoveryQuery.isEmpty() && var19.equalsIgnoreCase(this.hubDiscoveryQuery);
            if (var5 != NativeMusicHub.Channel.LOCAL && (var19.isEmpty() || var20)) {
               if (var26 == 0) {
                  this.hubDiscoveryQuery = "";
                  if (var20) {
                     this.searchText = "";
                     NativeMusicHub.search(var5, "", null);
                  }
               } else {
                  String var21 = TitleCleaner.discoveryQueryForGenre(var28);
                  this.hubDiscoveryQuery = var21;
                  this.searchText = var21;
                  NativeMusicHub.search(var5, var21, null);
               }
            }

            return true;
         } else {
            float var27 = this.hubListTop();
            float var22 = this.rightListBottom();
            if (var1 >= var7 && var1 <= var7 + var9 && var3 >= var27 && var3 <= var22) {
               this.hubDragActive = true;
               this.hubDragMoved = false;
               this.hubDragPanel = this.panelTab;
               this.hubDragStartX = var1;
               this.hubDragStartY = var3;
               this.hubDragLastScroll = this.hubScroll;
               return true;
            } else {
               return true;
            }
         }
      }
   }

   private boolean handleHubListTap(double var1, double var3, NativeMusicHub.Channel var5) {
      float var7 = this.lx + 10.0F;
      float var8 = this.lw - 20.0F;
      float var9 = this.hubListTop();
      float var10 = this.rightListBottom();
      if (!(var1 < var7) && !(var1 > var7 + var8) && !(var3 < var9) && !(var3 > var10)) {
         List var11 = this.filteredHubTracks(var5);
         if (var11.isEmpty()) {
            return true;
         }

         float var12 = Math.max(24.0F, var10 - var9);
         float var13 = this.getHubMaxScroll(var5, var12);
         float var14 = var13 > 1.0F ? 5.0F : 0.0F;
         float var15 = var8 - var14;
         float var16 = 26.0F;
         float var17 = 29.0F;
         boolean var18 = var5 != NativeMusicHub.Channel.LOCAL && this.hubGenreIdx == 0 && NativeMusicHub.hasMore(var5);
         boolean var19 = var5 != NativeMusicHub.Channel.LOCAL && this.hubGenreIdx == 0 && NativeMusicHub.loadingMore(var5);
         if (var18 && !var19 && Ui.inside(var1, var3, var7, var9 + var11.size() * var17 - this.hubScroll, var15, 21.0F)) {
            UiSounds.play(UiSounds.CLICK, 1.1F);
            NativeMusicHub.loadMore(var5, null);
            return true;
         }

         int var21 = (int)Math.floor((var3 - var9 + this.hubScroll) / var17);
         if (var21 >= 0 && var21 < var11.size()) {
            float var22 = var9 + var21 * var17 - this.hubScroll;
            if (!(var3 < var22) && !(var3 > var22 + var16)) {
               NativeAudioPlayer.NativeTrack var23 = (NativeAudioPlayer.NativeTrack)var11.get(var21);
               boolean var24 = var5 != NativeMusicHub.Channel.LOCAL;
               float var25 = 22.0F;
               float var26 = var24 ? 20.0F : 0.0F;
               float var27 = 21.0F;
               float var28 = 20.0F;
               float var29 = var15 - var25 - var28 - var27 - (var24 ? var26 + 12.0F : 9.0F);
               float var30 = var7 + var29 + 3.0F;
               float var31 = var30 + var28 + 3.0F;
               float var32 = var31 + var27 + 3.0F;
               float var33 = var24 ? var32 + var26 + 3.0F : var31 + var27 + 3.0F;
               if (Ui.inside(var1, var3, var33, var22, var25, var16)) {
                  UiSounds.play(UiSounds.CLICK, 1.1F);
                  NativeMusicHub.openInExternalApp(var23);
                  return true;
               } else if (var24 && Ui.inside(var1, var3, var32, var22, var26, var16)) {
                  UiSounds.play(UiSounds.CLICK, 1.15F);
                  NebulaDownloader.download(var23);
                  return true;
               } else if (Ui.inside(var1, var3, var31, var22, var27, var16)) {
                  UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
                  PlaylistManager.get().addTrack(PlaylistManager.get().selectedPlaylistId(), var23);
                  return true;
               } else if (Ui.inside(var1, var3, var30, var22, var28, var16)) {
                  UiSounds.play(UiSounds.CLICK, 1.15F);
                  NativeAudioPlayer.get().enqueue(var23);
                  this.lastQCheckMs = 0L;
                  return true;
               } else {
                  float var35 = 28.0F;
                  float var36 = var7 + var29 - var35 - 4.0F;
                  if (Ui.inside(var1, var3, var36 - 2.0F, var22, var35 + 4.0F, var16)) {
                     String var37 = TitleCleaner.nextGenre(var23.genre);
                     var23.setGenre(var37);
                     PlaylistManager.get().setStatusNotice(var23.title + " · Genre: " + var37);
                     UiSounds.play(UiSounds.CLICK, 1.12F);
                     return true;
                  } else if (Ui.inside(var1, var3, var7, var22, var29, var16)) {
                     UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                     NativeMusicHub.play(var23, var5);
                     return true;
                  } else {
                     return true;
                  }
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean handleQueuePanelClick(double var1, double var3) {
      float var5 = this.lx + 10.0F;
      float var6 = this.ly + 30.0F;
      float var7 = this.lw - 20.0F;
      float var8 = (var7 - 4.0F) / 2.0F;
      float var9 = 16.0F;
      if (Ui.inside(var1, var3, var5, var6, var8, var9)) {
         UiSounds.play(UiSounds.CLICK, 1.05F);
         NativeAudioPlayer.get().clearQueue();
         this.lastQCheckMs = 0L;
         this.queueScroll = 0.0F;
         return true;
      } else if (Ui.inside(var1, var3, var5 + var8 + 4.0F, var6, var8, var9)) {
         UiSounds.play(UiSounds.CLICK, 0.95F);
         NativeAudioPlayer.get().stop();
         return true;
      } else {
         float var10 = this.queueListTop();
         float var11 = this.rightListBottom();
         if (var1 >= var5 && var1 <= var5 + var7 && var3 >= var10 && var3 <= var11) {
            this.hubDragActive = true;
            this.hubDragMoved = false;
            this.hubDragPanel = 4;
            this.hubDragStartX = var1;
            this.hubDragStartY = var3;
            this.hubDragLastScroll = this.queueScroll;
            return true;
         } else {
            return true;
         }
      }
   }

   private boolean handleQueueListTap(double var1, double var3) {
      float var5 = this.lx + 10.0F;
      float var6 = this.lw - 20.0F;
      float var7 = this.queueListTop();
      float var8 = this.rightListBottom();
      List var9 = NativeAudioPlayer.get().queue();
      if (!var9.isEmpty() && !(var1 < var5) && !(var1 > var5 + var6) && !(var3 < var7) && !(var3 > var8)) {
         float var10 = Math.max(24.0F, var8 - var7);
         float var11 = this.getQueueMaxScroll(var10);
         float var12 = var6 - (var11 > 1.0F ? 5.0F : 0.0F);
         float var13 = 26.0F;
         float var14 = 29.0F;
         int var15 = (int)Math.floor((var3 - var7 + this.queueScroll) / var14);
         if (var15 >= 0 && var15 < var9.size()) {
            float var16 = var7 + var15 * var14 - this.queueScroll;
            if (!(var3 < var16) && !(var3 > var16 + var13)) {
               float var17 = 22.0F;
               float var18 = var12 - var17 - 3.0F;
               if (Ui.inside(var1, var3, var5 + var18 + 3.0F, var16, var17, var13)) {
                  UiSounds.play(UiSounds.CLICK, 1.0F);
                  NativeAudioPlayer.get().removeQueueIndex(var15);
                  return true;
               } else if (Ui.inside(var1, var3, var5, var16, var18, var13)) {
                  UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                  NativeAudioPlayer.get().playQueueIndex(var15);
                  return true;
               } else {
                  return true;
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private boolean handleSpotifySubPanelClick(double var1, double var3) {
      float var6 = this.lx + 10.0F;
      float var7 = this.lw - 20.0F;
      float var8 = this.ly + 30.0F;
      float var9 = (var7 - 16.0F) / 5.0F;
      float var10 = 15.0F;

      for (int var11 = 0; var11 < 5; var11++) {
         float var5 = var6 + var11 * (var9 + 4.0F);
         if (Ui.inside(var1, var3, var5, var8, var9, var10)) {
            UiSounds.play(UiSounds.TAB, 1.05F);
            this.spotifySubScroll = 0.0F;
            switch (var11) {
               case 0:
                  this.spotifyAccountSubmode = false;
                  break;
               case 1:
                  SpotifyWeb.loadLiked(null);
                  break;
               case 2:
                  SpotifyWeb.loadPlaylists(null);
                  break;
               case 3:
                  SpotifyWeb.loadRecent(null);
                  break;
               case 4:
                  SpotifyWeb.refreshDevices(null);
            }

            return true;
         }
      }

      float var15 = var8 + var10 + 3.0F;
      int var12 = this.hitGenreStrip(var1, var3, var6, var15, var7, 14.0F, 5.1F);
      if (var12 >= 0) {
         this.spotifySubGenreIdx = var12;
         this.spotifySubScroll = 0.0F;
         UiSounds.play(UiSounds.TAB, 1.08F);
         return true;
      } else {
         float var13 = this.spotifySubListTop();
         float var14 = this.rightListBottom();
         if (var1 >= var6 && var1 <= var6 + var7 && var3 >= var13 && var3 <= var14) {
            this.hubDragActive = true;
            this.hubDragMoved = false;
            this.hubDragPanel = 100;
            this.hubDragStartX = var1;
            this.hubDragStartY = var3;
            this.hubDragLastScroll = this.spotifySubScroll;
            return true;
         } else {
            return true;
         }
      }
   }

   private boolean handleSpotifySubListTap(double var1, double var3) {
      float var5 = this.lx + 10.0F;
      float var6 = this.lw - 20.0F;
      float var7 = this.spotifySubListTop();
      float var8 = this.rightListBottom();
      if (!(var1 < var5) && !(var1 > var5 + var6) && !(var3 < var7) && !(var3 > var8)) {
         float var9 = Math.max(24.0F, var8 - var7);
         float var10 = this.getSpotifySubMaxScroll(var9);
         float var11 = var6 - (var10 > 1.0F ? 5.0F : 0.0F);
         String var12 = SpotifyWeb.activeView();
         if ("devices".equals(var12)) {
            List var23 = SpotifyWeb.devices();
            int var24 = (int)Math.floor((var3 - var7 + this.spotifySubScroll) / 27.0);
            if (var24 >= 0 && var24 < var23.size() && Ui.inside(var1, var3, var5, var7 + var24 * 27.0F - this.spotifySubScroll, var11, 24.0F)) {
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
               SpotifyWeb.transferDevice((SpotifyWeb.Device)var23.get(var24), null);
            }

            return true;
         } else {
            List var13 = this.filteredSpotifySubItems();
            if (var13.isEmpty()) {
               return true;
            }

            int var14 = (int)Math.floor((var3 - var7 + this.spotifySubScroll) / 28.0);
            if (var14 >= 0 && var14 < var13.size()) {
               SpotifyWeb.Item var15 = (SpotifyWeb.Item)var13.get(var14);
               float var16 = var7 + var14 * 28.0F - this.spotifySubScroll;
               float var17 = 25.0F;
               if (!(var3 < var16) && !(var3 > var16 + var17)) {
                  float var18 = var15.isContext() ? 0.0F : 24.0F;
                  float var19 = var11 - (var18 > 0.0F ? var18 + 3.0F : 0.0F);
                  if (var18 > 0.0F && Ui.inside(var1, var3, var5 + var11 - var18, var16, var18, var17)) {
                     UiSounds.play(UiSounds.CLICK, 1.15F);
                     SpotifyWeb.queueItem(var15, null);
                     return true;
                  } else {
                     float var20 = 28.0F;
                     float var21 = var5 + var19 - var20 - 5.0F;
                     if (Ui.inside(var1, var3, var21 - 2.0F, var16, var20 + 5.0F, var17)) {
                        String var22 = TitleCleaner.nextGenre(var15.genre);
                        var15.setGenre(var22);
                        PlaylistManager.get().setStatusNotice(var15.title + " · Genre: " + var22);
                        UiSounds.play(UiSounds.CLICK, 1.12F);
                        return true;
                     } else if (Ui.inside(var1, var3, var5, var16, var19, var17)) {
                        UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                        SpotifyWeb.playItem(var15, null);
                        return true;
                     } else {
                        return true;
                     }
                  }
               } else {
                  return true;
               }
            } else {
               return true;
            }
         }
      } else {
         return true;
      }
   }

   private void jump(long var1) {
      Track var3 = MediaManager.get().track();
      if (var3 != null) {
         MediaManager.get().seek(var1);
         if (var3.durationMs > 0L) {
            this.seekFrac = Math.max(0.0F, Math.min(1.0F, (float)var1 / (float)var3.durationMs));
            this.seekSentAt = System.currentTimeMillis();
         }

         this.lastUserScroll = -10.0;
      }
   }

   private static long parseTime(String var0) {
      if ((var0 = var0.trim().replace('.', ':').replace(' ', ':')).isEmpty()) {
         return -1L;
      }

      try {
         String[] var1 = var0.split(":");
         long var2 = 0L;

         for (String var7 : var1) {
            var2 = var2 * 60L + (var7.isEmpty() ? 0L : Long.parseLong(var7));
         }

         return var2 * 1000L;
      } catch (NumberFormatException var8) {
         return -1L;
      }
   }

   public boolean method_25400(class_11905 var1) {
      if (this.plNameFocused) {
         String var4 = var1.method_74226();
         if (!var4.isEmpty() && !Character.isISOControl(var4.charAt(0)) && this.plNewName.length() < 40) {
            this.plNewName = this.plNewName + var4;
         }

         return true;
      } else if (this.searchFocused) {
         String var3 = var1.method_74226();
         if (!var3.isEmpty() && !Character.isISOControl(var3.charAt(0)) && this.searchText.length() < 80) {
            this.searchText = this.searchText + var3;
         }

         return true;
      } else {
         if (!this.editing) {
            return super.method_25400(var1);
         }

         String var2 = var1.method_74226();
         if (var2.length() == 1 && (Character.isDigit(var2.charAt(0)) || var2.charAt(0) == ':' || var2.charAt(0) == '.') && this.timeText.length() < 8) {
            this.timeText = this.timeText + var2;
            UiSounds.play(UiSounds.SLIDER, 1.3F);
         }

         return true;
      }
   }

   private float maxRightScrollForPanel(int var1) {
      float var2 = this.rightListBottom();
      if (var1 == 100) {
         return this.getSpotifySubMaxScroll(Math.max(24.0F, var2 - this.spotifySubListTop()));
      }

      if (var1 == 4) {
         return this.getQueueMaxScroll(Math.max(24.0F, var2 - this.queueListTop()));
      }

      NativeMusicHub.Channel var3 = var1 == 1 ? NativeMusicHub.Channel.SPOTIFY : (var1 == 2 ? NativeMusicHub.Channel.YTMUSIC : NativeMusicHub.Channel.LOCAL);
      return this.getHubMaxScroll(var3, Math.max(24.0F, var2 - this.hubListTop()));
   }

   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (this.volDrag) {
         float var11 = (float)Math.max(0.0, Math.min(1.0, (var1.comp_4798() - this.vX) / this.vW));
         if (Math.abs(var11 - this.volShown) > 0.01F) {
            this.volShown = var11;
            AppVolume.set(var11);
            UiSounds.play(UiSounds.SLIDER, 0.8F + var11 * 0.5F);
         }

         return true;
      } else if (this.seeking) {
         float var10 = (float)Math.max(0.0, Math.min(1.0, (var1.comp_4798() - this.barX) / this.barW));
         if (Math.abs(var10 - this.seekFrac) > 0.004F) {
            UiSounds.play(UiSounds.SLIDER, 0.9F + var10 * 0.4F);
         }

         this.seekFrac = var10;
         return true;
      } else if (this.hubDragActive) {
         double var6 = Math.hypot(var1.comp_4798() - this.hubDragStartX, var1.comp_4799() - this.hubDragStartY);
         if (var6 > 4.0) {
            this.hubDragMoved = true;
         }

         if (this.hubDragMoved) {
            float var8 = this.maxRightScrollForPanel(this.hubDragPanel);
            float var9 = Math.max(0.0F, Math.min(var8, this.hubDragLastScroll - (float)(var1.comp_4799() - this.hubDragStartY)));
            if (this.hubDragPanel == 100) {
               this.spotifySubScroll = var9;
            } else if (this.hubDragPanel == 4) {
               this.queueScroll = var9;
            } else {
               this.hubScroll = var9;
            }
         }

         return true;
      } else {
         return super.method_25403(var1, var2, var4);
      }
   }

   public boolean method_25406(class_11909 var1) {
      if (this.volDrag) {
         this.volDrag = false;
         return true;
      }

      if (this.seeking) {
         this.seeking = false;
         Track var8 = MediaManager.get().track();
         if (var8 != null && var8.durationMs > 0L) {
            MediaManager.get().seek((long)(this.seekFrac * (float)var8.durationMs));
            this.seekSentAt = System.currentTimeMillis();
            this.lastUserScroll = -10.0;
         }

         return true;
      } else if (this.hubDragActive) {
         boolean var2 = this.hubDragMoved;
         int var3 = this.hubDragPanel;
         this.hubDragActive = false;
         this.hubDragMoved = false;
         this.hubDragPanel = -1;
         if (!var2) {
            double var4 = var1.comp_4798();
            double var6 = var1.comp_4799();
            if (var3 == 100) {
               return this.handleSpotifySubListTap(var4, var6);
            } else {
               return var3 == 4 ? this.handleQueueListTap(var4, var6) : this.handleHubListTap(var4, var6, this.channelForTab());
            }
         } else {
            return true;
         }
      } else {
         return super.method_25406(var1);
      }
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (this.leftTab == 0 && this.pickPlaylistOpen && var1 < this.lx) {
         this.plPickScroll = Math.max(0.0F, this.plPickScroll - (float)var7 * 18.0F);
         return true;
      }

      if (this.leftTab == 1 && var1 < this.lx) {
         float var12 = this.py + 64.0F;
         if (var3 >= var12 && var3 <= var12 + 42.0F) {
            this.plListScroll = Math.max(0.0F, this.plListScroll - (float)var7 * 18.0F);
         } else {
            this.plTrackScroll = Math.max(0.0F, this.plTrackScroll - (float)var7 * 20.0F);
         }

         return true;
      } else {
         if (this.panelTab == 0) {
            if (Anim.seconds() - this.lastUserScroll >= 3.0) {
               this.userScroll = this.scroll;
            }

            this.userScroll -= (float)var7 * 30.0F;
            this.lastUserScroll = Anim.seconds();
         } else if (this.panelTab == 1 && this.spotifyAccountSubmode) {
            float var11 = this.maxRightScrollForPanel(100);
            this.spotifySubScroll = Math.max(0.0F, Math.min(var11, this.spotifySubScroll - (float)var7 * 26.0F));
         } else if (this.panelTab == 4) {
            float var9 = this.maxRightScrollForPanel(4);
            this.queueScroll = Math.max(0.0F, Math.min(var9, this.queueScroll - (float)var7 * 26.0F));
         } else {
            float var10 = this.maxRightScrollForPanel(this.panelTab);
            this.hubScroll = Math.max(0.0F, Math.min(var10, this.hubScroll - (float)var7 * 26.0F));
         }

         return true;
      }
   }

   public boolean method_25404(class_11908 var1) {
      if (this.plNameFocused) {
         boolean var8 = (var1.comp_4797() & 10) != 0;
         int var11 = var1.comp_4795();
         if (var11 == 257 || var11 == 335) {
            PlaylistManager.get().createPlaylist(this.plNewName);
            this.plNewName = "";
            this.plNameFocused = false;
            this.plTrackScroll = 0.0F;
            UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
            return true;
         }

         if (var8 && var11 == 86) {
            String var12 = class_310.method_1551().field_1774.method_1460();
            if (var12 != null) {
               this.plNewName = (this.plNewName + var12.trim()).replaceAll("[\\r\\n]", "");
               if (this.plNewName.length() > 40) {
                  this.plNewName = this.plNewName.substring(0, 40);
               }
            }

            return true;
         } else if (var11 == 259) {
            if (var8) {
               this.plNewName = "";
            } else if (!this.plNewName.isEmpty()) {
               this.plNewName = this.plNewName.substring(0, this.plNewName.length() - 1);
            }

            return true;
         } else if (var11 == 256) {
            this.plNameFocused = false;
            return true;
         } else {
            return true;
         }
      } else if (this.searchFocused) {
         boolean var7 = (var1.comp_4797() & 10) != 0;
         int var10 = var1.comp_4795();
         if (var10 == 257 || var10 == 335) {
            this.searchFocused = false;
            this.triggerHubSearch();
            return true;
         }

         if (var7 && var10 == 86) {
            String var4 = class_310.method_1551().field_1774.method_1460();
            if (var4 != null) {
               this.searchText = (this.searchText + var4.trim()).replaceAll("[\\r\\n]", "");
            }

            return true;
         } else if (var10 == 259) {
            if (var7) {
               this.searchText = "";
            } else if (!this.searchText.isEmpty()) {
               this.searchText = this.searchText.substring(0, this.searchText.length() - 1);
            }

            return true;
         } else if (var10 == 256) {
            this.searchFocused = false;
            return true;
         } else {
            return true;
         }
      } else if (this.editing) {
         int var6 = var1.comp_4795();
         if (var6 == 257 || var6 == 335) {
            long var9 = parseTime(this.timeText);
            Track var5 = MediaManager.get().track();
            if (var9 >= 0L && var5 != null) {
               if (var5.durationMs > 0L) {
                  var9 = Math.min(var9, var5.durationMs - 500L);
               }

               this.jump(Math.max(0L, var9));
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
            }

            this.editing = false;
         } else if (var6 == 259) {
            if (!this.timeText.isEmpty()) {
               this.timeText = this.timeText.substring(0, this.timeText.length() - 1);
            }
         } else if (var6 == 256) {
            this.editing = false;
         }

         return true;
      } else {
         int var2 = var1.comp_4795();
         if (var2 != 265 && var2 != 264) {
            if (var2 != 256 && (Keys.openPlayer == null || !Keys.openPlayer.method_1417(var1))) {
               if (var2 == 32) {
                  MediaManager.get().playPause();
                  UiSounds.play(UiSounds.CLICK);
                  return true;
               } else if (var2 == 262) {
                  MediaManager.get().next();
                  return true;
               } else if (var2 == 263) {
                  MediaManager.get().previous();
                  return true;
               } else {
                  return super.method_25404(var1);
               }
            } else {
               this.method_25419();
               return true;
            }
         } else {
            float var3 = AppVolume.get();
            if (var3 >= 0.0F) {
               AppVolume.set(var3 + (var2 == 265 ? 0.05F : -0.05F));
               UiSounds.play(UiSounds.SLIDER, 1.0F);
            }

            return true;
         }
      }
   }

   public void method_25419() {
      if (!this.closing) {
         this.closing = true;
         UiSounds.play(UiSounds.CLOSE, 0.95F);
      }
   }

   public void method_25432() {
      HubThumbCache.clear();
      super.method_25432();
   }

   private void finish() {
      if (this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      }
   }

   public boolean method_25422() {
      return false;
   }
}
