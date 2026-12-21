package dev.nebula.gui;

import dev.nebula.gui.theme.ThemeRenderer;
import dev.nebula.media.MediaManager;
import dev.nebula.media.NativeAudioPlayer;
import dev.nebula.media.NativeMusicHub;
import dev.nebula.media.PlaylistManager;
import dev.nebula.media.SpotifyWeb;
import dev.nebula.media.TitleCleaner;
import dev.nebula.media.Track;
import dev.nebula.render.Gfx;
import dev.nebula.render.Themes;
import dev.nebula.util.Col;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class SpotifyUi {
   private static int page = 0;
   private static final int PAGE_SIZE = 6;
   private static int selectedGenreIdx = 0;
   private static String lastDiscoveryQuery = "";

   private SpotifyUi() {
   }

   public static void addLoginHelpers(Ui.Card var0, Runnable var1) {
      var0.add(
         new Ui.Button(
            "lyricsnebula.opt.spotify_paste_id", "lyricsnebula.opt.spotify_paste_id.desc", () -> Ui.tr("lyricsnebula.button.paste"), "paste", false, () -> {
               String var1x = class_310.method_1551().field_1774.method_1460();
               if (var1x != null && !var1x.trim().isEmpty()) {
                  SpotifyWeb.setClientId(var1x.trim());
                  SpotifyWeb.setUiMessage("Client ID ditempel. Tekan Connect untuk login.");
               } else {
                  SpotifyWeb.setUiMessage("Clipboard kosong. Salin Client ID dari dashboard Spotify dulu.");
               }

               if (var1 != null) {
                  var1.run();
               }
            }
         )
      );
      var0.add(
         new Ui.Button(
            "lyricsnebula.opt.spotify_copy_auth", "lyricsnebula.opt.spotify_copy_auth.desc", () -> Ui.tr("lyricsnebula.button.copy"), "copy", false, () -> {
               String var1x = SpotifyWeb.lastAuthUrl();
               if (var1x != null && !var1x.isEmpty()) {
                  class_310.method_1551().field_1774.method_1455(var1x);
                  SpotifyWeb.setUiMessage("URL Login disalin! Buka di Chrome, login, lalu salin URL redirect 127.0.0.1.");
               } else {
                  SpotifyWeb.login();
                  SpotifyWeb.setUiMessage("Membuka browser login... jika terblokir, tekan Copy lagi setelah 1 detik.");
               }

               if (var1 != null) {
                  var1.run();
               }
            }
         )
      );
      var0.add(
         new Ui.Button(
            "lyricsnebula.opt.spotify_paste_cb", "lyricsnebula.opt.spotify_paste_cb.desc", () -> Ui.tr("lyricsnebula.button.paste"), "check", false, () -> {
               String var1x = class_310.method_1551().field_1774.method_1460();
               SpotifyWeb.completeFromCallbackUrl(var1x, var1);
            }
         )
      );
   }

   public static void addDirectSpotifySection(List<Ui.Widget> var0, class_437 var1, Runnable var2) {
      var0.add(new Ui.Section("lyricsnebula.section.native_player"));
      Ui.Card var3 = new Ui.Card();
      var3.add(
         new Ui.Button(
            "lyricsnebula.opt.open_native_spotify",
            "lyricsnebula.opt.open_native_spotify.desc",
            () -> Ui.tr("lyricsnebula.button.open_player"),
            "music",
            true,
            () -> PlayerScreen.openTab(var1, 1)
         )
      );
      var3.add(
         new Ui.Button(
            "lyricsnebula.opt.open_native_ytm",
            "lyricsnebula.opt.open_native_ytm.desc",
            () -> Ui.tr("lyricsnebula.button.open_player"),
            "play",
            true,
            () -> PlayerScreen.openTab(var1, 2)
         )
      );
      var3.add(
         new Ui.Button(
            "lyricsnebula.opt.open_native_local",
            "lyricsnebula.opt.open_native_local.desc",
            () -> Ui.tr("lyricsnebula.button.open_player"),
            "saved",
            false,
            () -> PlayerScreen.openTab(var1, 3)
         )
      );
      if (NativeAudioPlayer.get().isActive()) {
         var3.add(new Ui.Button("lyricsnebula.opt.stop_native", "lyricsnebula.opt.stop_native.desc", () -> "Stop", "close", false, () -> {
            NativeAudioPlayer.get().stop();
            if (var2 != null) {
               var2.run();
            }
         }));
      }

      var0.add(var3);
      var0.add(
         new Ui.Info(
            () -> {
               NativeAudioPlayer.NativeTrack var0x = NativeAudioPlayer.get().activeTrack();
               return NativeAudioPlayer.get().isActive() && var0x != null
                  ? "Sedang memutar native di Minecraft [" + var0x.platform + "]: " + var0x.title + " - " + var0x.artist
                  : Ui.tr("lyricsnebula.info.native_player");
            }
         )
      );
      var0.add(new Ui.Section("lyricsnebula.section.spotify_direct"));
      Ui.Card var4 = new Ui.Card();
      var4.add(
         new Ui.Custom(
            var0x -> 34.0F,
            (var0x, var1x, var2x, var3x, var4x, var5, var7, var9) -> renderControlStrip(var0x, var1x, var2x, var3x, var4x, var5, var7, var9),
            (var1x, var3x, var5, var6, var7, var8) -> clickControlStrip(var1x, var3x, var5, var6, var7, var8, var2)
         )
      );
      var4.add(
         new Ui.TextField(
            "lyricsnebula.opt.spotify_search",
            "lyricsnebula.opt.spotify_search.desc",
            "lyricsnebula.opt.spotify_search.hint",
            SpotifyWeb::lastQuery,
            SpotifyWeb::setLastQuery
         )
      );
      var4.add(new Ui.Button("lyricsnebula.opt.spotify_search_go", null, () -> Ui.tr("lyricsnebula.button.search"), "music", true, () -> {
         page = 0;
         if (SpotifyWeb.connected()) {
            SpotifyWeb.search(SpotifyWeb.lastQuery(), var2);
         } else {
            NativeMusicHub.search(NativeMusicHub.Channel.SPOTIFY, SpotifyWeb.lastQuery(), var2);
            PlayerScreen.openTab(var1, 1);
         }
      }));
      var4.add(
         new Ui.Button(
            "lyricsnebula.opt.spotify_paste_search", "lyricsnebula.opt.spotify_paste_search.desc", () -> Ui.tr("lyricsnebula.button.paste"), "paste", false, () -> {
               String var3x = class_310.method_1551().field_1774.method_1460();
               String var2x = var3x == null ? "" : var3x.trim();
               if (!var2x.isEmpty()) {
                  page = 0;
                  SpotifyWeb.setLastQuery(var2x);
                  if (SpotifyWeb.connected()) {
                     SpotifyWeb.search(var2x, var2);
                  } else {
                     NativeMusicHub.search(NativeMusicHub.Channel.SPOTIFY, var2x, var2);
                     PlayerScreen.openTab(var1, 1);
                  }
               } else {
                  SpotifyWeb.setUiMessage("Clipboard kosong. Ketik judul lagu di kotak cari di atas.");
               }

               if (var2 != null) {
                  var2.run();
               }
            }
         )
      );
      var4.add(
         new Ui.Chips(
            "lyricsnebula.opt.genre_filter",
            "lyricsnebula.opt.genre_filter.desc",
            TitleCleaner.GENRE_FILTER_CHIPS,
            () -> selectedGenreIdx,
            var1x -> onGenreChipSelected(var1x, var2)
         )
      );
      var4.add(
         new Ui.Picker(
            "lyricsnebula.opt.genre_assign",
            "lyricsnebula.opt.genre_assign.desc",
            SpotifyUi::currentTrackGenreDisplay,
            () -> Ui.FB,
            SpotifyUi::currentTrackGenreColor,
            () -> stepCurrentGenre(-1, var2),
            () -> stepCurrentGenre(1, var2)
         )
      );
      if (SpotifyWeb.connected()) {
         var4.add(
            new Ui.Custom(
               var0x -> 28.0F,
               (var0x, var1x, var2x, var3x, var4x, var5, var7, var9) -> renderFilterTabs(var0x, var1x, var2x, var3x, var4x, var5, var7, var9),
               (var1x, var3x, var5, var6, var7, var8) -> clickFilterTabs(var1x, var3x, var5, var6, var7, var8, var2)
            )
         );
         var4.add(
            new Ui.Custom(
               var0x -> 176.0F,
               (var0x, var1x, var2x, var3x, var4x, var5, var7, var9) -> renderList(var0x, var1x, var2x, var3x, var4x, var5, var7, var9),
               (var1x, var3x, var5, var6, var7, var8) -> clickList(var1x, var3x, var5, var6, var7, var8, var2)
            )
         );
      }

      var0.add(var4);
      var0.add(
         new Ui.Info(
            () -> {
               String var0x = SpotifyWeb.uiMessage();
               if (var0x != null && !var0x.isEmpty()) {
                  return var0x;
               }

               if (!SpotifyWeb.connected()) {
                  return Ui.tr("lyricsnebula.info.spotify_direct_need_login");
               }

               String var1x = SpotifyWeb.activeDeviceName();
               return var1x != null && !var1x.isEmpty()
                  ? "Spotify terhubung (" + var1x + "). Ketuk lagu/playlist untuk memutar."
                  : Ui.tr("lyricsnebula.info.spotify_direct_ready");
            }
         )
      );
   }

   private static void onGenreChipSelected(int var0, Runnable var1) {
      selectedGenreIdx = Math.max(0, Math.min(TitleCleaner.GENRE_FILTER_CHIPS.length - 1, var0));
      page = 0;
      String var2 = TitleCleaner.GENRE_FILTER_CHIPS[selectedGenreIdx];
      String var3 = SpotifyWeb.lastQuery() == null ? "" : SpotifyWeb.lastQuery().trim();
      boolean var4 = var3.isEmpty() || var3.equalsIgnoreCase(lastDiscoveryQuery) || "search".equals(SpotifyWeb.activeView()) && SpotifyWeb.items().isEmpty();
      if (selectedGenreIdx > 0 && var4) {
         String var5 = TitleCleaner.discoveryQueryForGenre(var2);
         lastDiscoveryQuery = var5;
         if (SpotifyWeb.connected()) {
            SpotifyWeb.search(var5, var1);
            return;
         }

         NativeMusicHub.search(NativeMusicHub.Channel.SPOTIFY, var5, var1);
      } else if (selectedGenreIdx == 0 && !lastDiscoveryQuery.isEmpty() && var3.equalsIgnoreCase(lastDiscoveryQuery)) {
         lastDiscoveryQuery = "";
         SpotifyWeb.setLastQuery("");
      }

      if (var1 != null) {
         var1.run();
      }
   }

   private static String currentTrackGenreDisplay() {
      NativeAudioPlayer.NativeTrack var0 = NativeAudioPlayer.get().activeTrack();
      if (var0 != null && NativeAudioPlayer.get().isActive()) {
         return TitleCleaner.normalizeGenreOrDefault(var0.genre);
      }

      Track var1 = MediaManager.get().track();
      if (var1 != null && !var1.isEmpty()) {
         return TitleCleaner.normalizeGenreOrDefault(var1.genre);
      }

      PlaylistManager.Playlist var2 = PlaylistManager.get().selectedPlaylist();
      if (var2 != null) {
         return TitleCleaner.normalizeGenreOrDefault(var2.genre);
      }

      List var3 = filteredItems();
      return !var3.isEmpty() ? TitleCleaner.normalizeGenreOrDefault(((SpotifyWeb.Item)var3.get(0)).genre) : "General";
   }

   private static int currentTrackGenreColor() {
      return TitleCleaner.genreAccentColor(currentTrackGenreDisplay());
   }

   private static void stepCurrentGenre(int var0, Runnable var1) {
      String var2 = currentTrackGenreDisplay();
      String var3 = var0 >= 0 ? TitleCleaner.nextGenre(var2) : TitleCleaner.prevGenre(var2);
      NativeAudioPlayer.NativeTrack var4 = NativeAudioPlayer.get().activeTrack();
      if (var4 != null && NativeAudioPlayer.get().isActive()) {
         var4.setGenre(var3);
         String var10 = NativeAudioPlayer.get().activePlaylistId();
         if (var10 != null && !var10.isEmpty()) {
            label50:
            for (PlaylistManager.Playlist var7 : PlaylistManager.get().playlists()) {
               if (var7 != null && var10.equals(var7.id) && var7.tracks != null) {
                  for (int var8 = 0; var8 < var7.tracks.size(); var8++) {
                     PlaylistManager.PlaylistTrack var9 = var7.tracks.get(var8);
                     if (var9 != null && var4.key().equals(var9.key())) {
                        PlaylistManager.get().setTrackGenre(var7.id, var8, var3);
                        break label50;
                     }
                  }
                  break;
               }
            }
         }

         SpotifyWeb.setUiMessage(var4.title + " · Genre: " + var3);
      } else {
         PlaylistManager.Playlist var5 = PlaylistManager.get().selectedPlaylist();
         if (var5 != null) {
            PlaylistManager.get().setPlaylistGenre(var5.id, var3);
            SpotifyWeb.setUiMessage("Playlist " + var5.name + " · Genre: " + var3);
         } else {
            List var6 = filteredItems();
            if (!var6.isEmpty()) {
               ((SpotifyWeb.Item)var6.get(0)).setGenre(var3);
               SpotifyWeb.setUiMessage(((SpotifyWeb.Item)var6.get(0)).title + " · Genre: " + var3);
            }
         }
      }

      if (var1 != null) {
         var1.run();
      }
   }

   private static List<SpotifyWeb.Item> filteredItems() {
      List<SpotifyWeb.Item> var0 = SpotifyWeb.items();
      if (selectedGenreIdx > 0 && !var0.isEmpty()) {
         String var1 = TitleCleaner.GENRE_FILTER_CHIPS[selectedGenreIdx];
         String var2 = SpotifyWeb.lastQuery() == null ? "" : SpotifyWeb.lastQuery().trim();
         boolean var3 = !lastDiscoveryQuery.isEmpty() && var2.equalsIgnoreCase(lastDiscoveryQuery) && "search".equals(SpotifyWeb.activeView());
         ArrayList var4 = new ArrayList(var0.size());

         for (SpotifyWeb.Item var6 : var0) {
            if (var6 != null && (TitleCleaner.matchesGenreFilter(var6.genre, var1) || var3 && "General".equals(var6.genre))) {
               var4.add(var6);
            }
         }

         return var4;
      } else {
         return var0;
      }
   }

   private static void renderControlStrip(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, float var9) {
      int var10 = Themes.accent();
      float var11 = 24.0F;
      float var12 = var2 + (var4 - var11) / 2.0F;
      String[] var13 = new String[]{"Prev", MediaManager.get().isPlaying() ? "Pause" : "Play", "Next", "Shuf", "Player"};
      String[] var14 = new String[]{"prev", MediaManager.get().isPlaying() ? "pause" : "play", "next", "repeat", "music"};
      int var15 = var13.length;
      float var16 = 5.0F;
      float var17 = (var3 - var16 * (var15 - 1)) / var15;

      for (int var18 = 0; var18 < var15; var18++) {
         float var19 = var1 + var18 * (var17 + var16);
         boolean var20 = Ui.inside(var5, var7, var19, var12, var17, var11);
         boolean var21 = var18 == 3 && (NativeAudioPlayer.get().isActive() ? NativeAudioPlayer.get().shuffle() : SpotifyWeb.shuffle());
         int var22 = var21
            ? Col.lerp(ThemeRenderer.getSurfaceBg(), var10, 0.35F)
            : (var18 == 1 ? var10 : (var20 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()));
         float var23 = ThemeRenderer.radius(7.0F, 2.5F);
         Gfx.round(var0, var19, var12, var17, var11, var23, Col.alpha(var22, var9));
         Gfx.roundOutline(
            var0,
            var19,
            var12,
            var17,
            var11,
            var23,
            0.55F,
            Col.alpha(var21 ? var10 : (ThemeRenderer.isTerminal() ? ThemeRenderer.getBorder() : 419430399), var9)
         );
         float var24 = Gfx.textWidth(var13[var18], Ui.FB, 6.8F);
         float var25 = var19 + (var17 - (var24 + 11.0F)) / 2.0F + 4.0F;
         int var26 = var18 == 1 && ThemeRenderer.isTerminal()
            ? ThemeRenderer.getOnAccentText()
            : (var18 != 1 && !var21 ? ThemeRenderer.getTextMuted() : ThemeRenderer.getTextPrimary());
         Icons.draw(var0, var14[var18], var25, var12 + var11 / 2.0F, 7.5F, Col.alpha(var26, var9));
         Gfx.text(var0, var13[var18], Ui.FB, var25 + 7.5F, var12 + (var11 - 6.8F) / 2.0F, 6.8F, Col.alpha(var26, var9));
      }
   }

   private static boolean clickControlStrip(double var0, double var2, float var4, float var5, float var6, float var7, Runnable var8) {
      float var9 = 24.0F;
      float var10 = var5 + (var7 - var9) / 2.0F;
      byte var11 = 5;
      float var12 = 5.0F;
      float var13 = (var6 - var12 * (var11 - 1)) / var11;

      for (int var14 = 0; var14 < var11; var14++) {
         float var15 = var4 + var14 * (var13 + var12);
         if (Ui.inside(var0, var2, var15, var10, var13, var9)) {
            UiSounds.play(UiSounds.CLICK, var14 == 1 ? 1.0F : 1.1F);
            switch (var14) {
               case 0:
                  MediaManager.get().previous();
                  break;
               case 1:
                  MediaManager.get().playPause();
                  break;
               case 2:
                  MediaManager.get().next();
                  break;
               case 3:
                  if (NativeAudioPlayer.get().isActive()) {
                     NativeAudioPlayer.get().toggleShuffle();
                  } else {
                     SpotifyWeb.toggleShuffle(var8);
                  }
                  break;
               case 4:
                  PlayerScreen.openTab(null, 1);
            }

            if (var8 != null) {
               var8.run();
            }

            return true;
         }
      }

      return false;
   }

   private static void renderFilterTabs(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, float var9) {
      int var10 = Themes.accent();
      String[] var11 = new String[]{"liked", "playlists", "recent", "devices"};
      String[] var12 = new String[]{"Liked", "Playlist", "Recent", "Devices"};
      String var13 = SpotifyWeb.activeView();
      float var14 = 4.0F;
      float var15 = (var3 - var14 * 3.0F) / 4.0F;
      float var16 = 20.0F;
      float var17 = var2 + (var4 - var16) / 2.0F;

      for (int var18 = 0; var18 < 4; var18++) {
         float var19 = var1 + var18 * (var15 + var14);
         boolean var20 = var11[var18].equals(var13);
         boolean var21 = Ui.inside(var5, var7, var19, var17, var15, var16);
         int var22 = var20 ? var10 : (var21 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg());
         float var23 = ThemeRenderer.radius(6.0F, 2.5F);
         Gfx.round(var0, var19, var17, var15, var16, var23, Col.alpha(var22, var9));
         if (ThemeRenderer.isTerminal()) {
            Gfx.roundOutline(var0, var19, var17, var15, var16, var23, 0.55F, Col.alpha(var20 ? var10 : ThemeRenderer.getBorder(), var9));
         }

         Gfx.textCentered(
            var0,
            var12[var18],
            Ui.FB,
            var19 + var15 / 2.0F,
            var17 + (var16 - 6.8F) / 2.0F,
            6.8F,
            Col.alpha(var20 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextMuted(), var9)
         );
      }
   }

   private static boolean clickFilterTabs(double var0, double var2, float var4, float var5, float var6, float var7, Runnable var8) {
      float var9 = 4.0F;
      float var10 = (var6 - var9 * 3.0F) / 4.0F;
      float var11 = 20.0F;
      float var12 = var5 + (var7 - var11) / 2.0F;

      for (int var13 = 0; var13 < 4; var13++) {
         float var14 = var4 + var13 * (var10 + var9);
         if (Ui.inside(var0, var2, var14, var12, var10, var11)) {
            UiSounds.play(UiSounds.TAB, 1.08F);
            page = 0;
            switch (var13) {
               case 0:
                  SpotifyWeb.loadLiked(var8);
                  break;
               case 1:
                  SpotifyWeb.loadPlaylists(var8);
                  break;
               case 2:
                  SpotifyWeb.loadRecent(var8);
                  break;
               case 3:
                  SpotifyWeb.refreshDevices(var8);
            }

            return true;
         }
      }

      return false;
   }

   private static void renderList(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, float var9) {
      int var10 = Themes.accent();
      String var11 = SpotifyWeb.activeView();
      if (SpotifyWeb.busy()) {
         Gfx.textCentered(var0, "Memuat dari Spotify...", Ui.FB, var1 + var3 / 2.0F, var2 + var4 / 2.0F - 4.0F, 8.2F, Col.alpha(-6515020, var9));
      } else if ("devices".equals(var11)) {
         List var33 = SpotifyWeb.devices();
         if (var33.isEmpty()) {
            Gfx.textCentered(var0, "Belum ada perangkat aktif.", Ui.FB, var1 + var3 / 2.0F, var2 + var4 / 2.0F - 10.0F, 8.0F, Col.alpha(-6515020, var9));
         } else {
            float var34 = 25.0F;
            int var35 = Math.min(6, var33.size());

            for (int var36 = 0; var36 < var35; var36++) {
               SpotifyWeb.Device var37 = (SpotifyWeb.Device)var33.get(var36);
               float var39 = var2 + var36 * (var34 + 3.0F);
               boolean var41 = Ui.inside(var5, var7, var1, var39, var3, var34);
               int var42 = var37.active
                  ? Col.lerp(ThemeRenderer.getSurfaceAltBg(), var10, 0.28F)
                  : (var41 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg());
               float var43 = ThemeRenderer.radius(6.0F, 2.5F);
               Gfx.round(var0, var1, var39, var3, var34, var43, Col.alpha(var42, var9));
               if (ThemeRenderer.isTerminal()) {
                  Gfx.roundOutline(var0, var1, var39, var3, var34, var43, 0.55F, Col.alpha(var37.active ? var10 : ThemeRenderer.getBorder(), var9));
               }

               Gfx.text(var0, Gfx.ellipsize(var37.name, Ui.FB, 7.6F, var3 - 70.0F), Ui.FB, var1 + 8.0F, var39 + 4.5F, 7.6F, Col.alpha(-1, var9));
               Gfx.text(var0, var37.type, Ui.F, var1 + 8.0F, var39 + 14.5F, 6.0F, Col.alpha(-6515020, var9));
            }
         }
      } else {
         List var12 = filteredItems();
         if (var12.isEmpty()) {
            if (!SpotifyWeb.items().isEmpty()) {
               Gfx.textCentered(
                  var0,
                  "Tidak ada lagu bergenre " + TitleCleaner.GENRE_FILTER_CHIPS[selectedGenreIdx] + ".",
                  Ui.F,
                  var1 + var3 / 2.0F,
                  var2 + var4 / 2.0F - 4.0F,
                  7.6F,
                  Col.alpha(-6515020, var9)
               );
            }
         } else {
            int var13 = Math.max(1, (var12.size() + 6 - 1) / 6);
            if (page >= var13) {
               page = var13 - 1;
            }

            if (page < 0) {
               page = 0;
            }

            int var14 = page * 6;
            int var15 = Math.min(var12.size(), var14 + 6);
            float var16 = 24.0F;

            for (int var17 = var14; var17 < var15; var17++) {
               SpotifyWeb.Item var18 = (SpotifyWeb.Item)var12.get(var17);
               int var19 = var17 - var14;
               float var20 = var2 + var19 * (var16 + 3.0F);
               float var21 = var18.isContext() ? 0.0F : 24.0F;
               float var22 = 30.0F;
               float var23 = var3 - (var21 > 0.0F ? var21 + 3.0F : 0.0F);
               boolean var24 = Ui.inside(var5, var7, var1, var20, var23 - var22 - 6.0F, var16);
               boolean var25 = Ui.inside(var5, var7, var1 + var23 - var22 - 3.0F, var20 + 5.0F, var22, 14.0F);
               boolean var26 = var21 > 0.0F && Ui.inside(var5, var7, var1 + var3 - var21, var20, var21, var16);
               float var27 = ThemeRenderer.radius(6.0F, 2.5F);
               Gfx.round(var0, var1, var20, var23, var16, var27, Col.alpha(var24 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg(), var9));
               if (ThemeRenderer.isTerminal()) {
                  Gfx.roundOutline(
                     var0, var1, var20, var23, var16, var27, 0.5F, Col.alpha(var24 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getBorder(), var9)
                  );
               }

               Icons.draw(var0, var18.isContext() ? "lyrics" : "play", var1 + 11.0F, var20 + var16 / 2.0F, 8.0F, Col.alpha(var24 ? var10 : -6515020, var9));
               float var28 = var23 - var22 - 30.0F;
               Gfx.text(var0, Gfx.ellipsize(var18.title, Ui.FB, 7.6F, var28), Ui.FB, var1 + 21.0F, var20 + 4.0F, 7.6F, Col.alpha(-856070, var9));
               Gfx.text(var0, Gfx.ellipsize(var18.subtitle, Ui.F, 6.0F, var28), Ui.F, var1 + 21.0F, var20 + 13.8F, 6.0F, Col.alpha(-6515020, var9));
               String var29 = TitleCleaner.shortGenreLabel(var18.genre);
               int var30 = TitleCleaner.genreAccentColor(var18.genre);
               float var31 = var1 + var23 - var22 - 3.0F;
               float var32 = var20 + 5.0F;
               Gfx.round(var0, var31, var32, var22, 14.0F, 4.5F, Col.alpha(Col.lerp(ThemeRenderer.getSurfaceAltBg(), var30, var25 ? 0.45F : 0.22F), var9));
               Gfx.roundOutline(var0, var31, var32, var22, 14.0F, 4.5F, 0.55F, Col.alpha(var30, var9 * (var25 ? 0.9F : 0.55F)));
               Gfx.textCentered(var0, Gfx.ellipsize(var29, Ui.FB, 5.2F, var22 - 4.0F), Ui.FB, var31 + var22 / 2.0F, var32 + 4.2F, 5.2F, Col.alpha(-1, var9));
               if (var21 > 0.0F) {
                  Gfx.round(
                     var0,
                     var1 + var3 - var21,
                     var20,
                     var21,
                     var16,
                     ThemeRenderer.radius(6.0F, 2.5F),
                     Col.alpha(var26 ? var10 : ThemeRenderer.getSurfaceAltBg(), var9)
                  );
                  Gfx.textCentered(var0, "+Q", Ui.FB, var1 + var3 - var21 / 2.0F, var20 + (var16 - 6.8F) / 2.0F, 6.8F, Col.alpha(-1, var9));
               }
            }

            if (var13 > 1) {
               float var38 = var2 + var4 - 14.0F;
               float var40 = 46.0F;
               Gfx.round(var0, var1, var38, var40, 14.0F, ThemeRenderer.radius(5.0F, 2.0F), Col.alpha(ThemeRenderer.getSurfaceBg(), var9));
               Gfx.textCentered(var0, "< Prev", Ui.FB, var1 + var40 / 2.0F, var38 + 3.6F, 6.4F, Col.alpha(page > 0 ? -1 : -9541498, var9));
               Gfx.textCentered(
                  var0,
                  "Hal " + (page + 1) + "/" + var13 + " (" + var12.size() + " lagu)",
                  Ui.F,
                  var1 + var3 / 2.0F,
                  var38 + 3.6F,
                  6.4F,
                  Col.alpha(-6515020, var9)
               );
               Gfx.round(var0, var1 + var3 - var40, var38, var40, 14.0F, ThemeRenderer.radius(5.0F, 2.0F), Col.alpha(ThemeRenderer.getSurfaceBg(), var9));
               Gfx.textCentered(var0, "Next >", Ui.FB, var1 + var3 - var40 / 2.0F, var38 + 3.6F, 6.4F, Col.alpha(page < var13 - 1 ? -1 : -9541498, var9));
            }
         }
      }
   }

   private static boolean clickList(double var0, double var2, float var4, float var5, float var6, float var7, Runnable var8) {
      if (SpotifyWeb.busy()) {
         return false;
      }

      String var9 = SpotifyWeb.activeView();
      if ("devices".equals(var9)) {
         List var24 = SpotifyWeb.devices();
         float var25 = 25.0F;
         int var27 = Math.min(6, var24.size());

         for (int var29 = 0; var29 < var27; var29++) {
            float var30 = var5 + var29 * (var25 + 3.0F);
            if (Ui.inside(var0, var2, var4, var30, var6, var25)) {
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
               SpotifyWeb.transferDevice((SpotifyWeb.Device)var24.get(var29), var8);
               return true;
            }
         }

         return false;
      } else {
         List var10 = filteredItems();
         if (var10.isEmpty()) {
            return false;
         }

         int var11 = Math.max(1, (var10.size() + 6 - 1) / 6);
         if (var11 > 1) {
            float var12 = var5 + var7 - 14.0F;
            float var13 = 46.0F;
            if (page > 0 && Ui.inside(var0, var2, var4, var12, var13, 14.0F)) {
               page--;
               UiSounds.play(UiSounds.CLICK, 1.05F);
               return true;
            }

            if (page < var11 - 1 && Ui.inside(var0, var2, var4 + var6 - var13, var12, var13, 14.0F)) {
               page++;
               UiSounds.play(UiSounds.CLICK, 1.05F);
               return true;
            }
         }

         int var26 = page * 6;
         int var28 = Math.min(var10.size(), var26 + 6);
         float var14 = 24.0F;

         for (int var15 = var26; var15 < var28; var15++) {
            SpotifyWeb.Item var17 = (SpotifyWeb.Item)var10.get(var15);
            int var18 = var15 - var26;
            float var19 = var5 + var18 * (var14 + 3.0F);
            float var16 = var17.isContext() ? 0.0F : 24.0F;
            float var21 = 30.0F;
            float var22 = var6 - (var16 > 0.0F ? var16 + 3.0F : 0.0F);
            if (var16 > 0.0F && Ui.inside(var0, var2, var4 + var6 - var16, var19, var16, var14)) {
               UiSounds.play(UiSounds.CLICK, 1.15F);
               SpotifyWeb.queueItem(var17, var8);
               return true;
            }

            if (Ui.inside(var0, var2, var4 + var22 - var21 - 3.0F, var19 + 5.0F, var21, 14.0F)) {
               String var23 = TitleCleaner.nextGenre(var17.genre);
               var17.setGenre(var23);
               SpotifyWeb.setUiMessage(var17.title + " · Genre: " + var23);
               UiSounds.play(UiSounds.CLICK, 1.1F);
               if (var8 != null) {
                  var8.run();
               }

               return true;
            }

            if (Ui.inside(var0, var2, var4, var19, var22, var14)) {
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
               SpotifyWeb.playItem(var17, var8);
               return true;
            }
         }

         return false;
      }
   }
}
