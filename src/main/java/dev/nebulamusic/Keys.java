package dev.nebulamusicmusic;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.NebulaHubScreen;
import dev.nebulamusicmusic.gui.PlayerScreen;
import dev.nebulamusicmusic.gui.UiSounds;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.Track;
import dev.nebulamusicmusic.render.WorldLyrics;
import java.util.Locale;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_304.class_11900;
import net.minecraft.class_3675.class_307;

public final class Keys {
   public static final class_11900 CATEGORY = class_11900.method_74698(Nebula.id("main"));
   public static class_304 openMenu;
   public static class_304 playPause;
   public static class_304 next;
   public static class_304 previous;
   public static class_304 openPlayer;
   public static class_304 toggle;
   public static class_304 lyricsEarlier;
   public static class_304 lyricsLater;
   private static boolean movedKeys;

   private Keys() {
   }

   public static void register() {
      openMenu = KeyBindingHelper.registerKeyBinding(new class_304("key.nebula.menu", class_307.field_1668, 75, CATEGORY));
      playPause = KeyBindingHelper.registerKeyBinding(new class_304("key.nebula.play_pause", class_307.field_1668, 264, CATEGORY));
      next = KeyBindingHelper.registerKeyBinding(new class_304("key.nebula.next", class_307.field_1668, 262, CATEGORY));
      openPlayer = KeyBindingHelper.registerKeyBinding(new class_304("key.nebula.player", class_307.field_1668, 74, CATEGORY));
      toggle = KeyBindingHelper.registerKeyBinding(new class_304("key.nebula.onoff", class_307.field_1668, 79, CATEGORY));
      previous = KeyBindingHelper.registerKeyBinding(new class_304("key.nebula.previous", class_307.field_1668, 263, CATEGORY));
      lyricsEarlier = KeyBindingHelper.registerKeyBinding(new class_304("key.nebula.earlier", class_307.field_1668, 93, CATEGORY));
      lyricsLater = KeyBindingHelper.registerKeyBinding(new class_304("key.nebula.later", class_307.field_1668, 91, CATEGORY));
   }

   private static void moveOldKeys(class_310 var0) {
      movedKeys = true;
      if (ConfigManager.moveKeys && var0.field_1690 != null) {
         ConfigManager.moveKeys = false;
         boolean var1 = false;
         var1 |= move(openMenu, "key.keyboard.period");
         var1 |= move(openPlayer, "key.keyboard.semicolon");
         if (var1 | move(toggle, "key.keyboard.right.bracket")) {
            class_304.method_1426();
            var0.field_1690.method_1640();
         }

         ConfigManager.save();
      }
   }

   private static boolean move(class_304 var0, String var1) {
      if (!var1.equals(var0.method_1428())) {
         return false;
      }

      var0.method_1422(var0.method_1429());
      return true;
   }

   public static void tick(class_310 var0) {
      if (!movedKeys) {
         moveOldKeys(var0);
      }

      while (openMenu.method_1436()) {
         if (var0.field_1755 == null) {
            var0.method_1507(new NebulaHubScreen());
         }
      }

      while (openPlayer.method_1436()) {
         if (var0.field_1755 == null) {
            var0.method_1507(new PlayerScreen());
         }
      }

      while (toggle.method_1436()) {
         NebulaConfig var1 = ConfigManager.get();
         var1.enabled = !var1.enabled;
         ConfigManager.save();
         if (!var1.enabled) {
            WorldLyrics.clear();
         }

         var0.field_1705
            .method_1758(
               class_2561.method_43470("Lyrics Nebula: ")
                  .method_10852(
                     class_2561.method_43471(var1.enabled ? "nebula.toggle.on" : "nebula.toggle.off")
                        .method_27692(var1.enabled ? class_124.field_1060 : class_124.field_1061)
                  ),
               false
            );
         UiSounds.play(var1.enabled ? UiSounds.TOGGLE_ON : UiSounds.TOGGLE_OFF, 1.0F);
      }

      while (lyricsEarlier.method_1436()) {
         nudge(var0, 100);
      }

      while (lyricsLater.method_1436()) {
         nudge(var0, -100);
      }

      boolean var3 = ConfigManager.get().mediaKeys;

      while (playPause.method_1436()) {
         if (var3) {
            MediaManager.get().playPause();
         }
      }

      while (next.method_1436()) {
         if (var3) {
            MediaManager.get().next();
         }
      }

      while (previous.method_1436()) {
         if (var3) {
            MediaManager.get().previous();
         }
      }
   }

   public static class_304[] all() {
      return new class_304[]{openMenu, openPlayer, toggle, playPause, next, previous};
   }

   private static void nudge(class_310 var0, int var1) {
      Track var2 = MediaManager.get().track();
      if (var2 != null) {
         int var3 = MediaManager.get().adjustSongLyricOffsetMs(var1);
         String var4 = var3 == 0 ? "0 s" : (var3 > 0 ? "+" : "") + String.format(Locale.ROOT, "%.1f s", var3 / 1000.0);
         var0.field_1705
            .method_1758(
               class_2561.method_43470("Lyrics Nebula: ").method_10852(class_2561.method_43469("nebula.toast.song_offset", new Object[]{var4})), false
            );
         UiSounds.play(UiSounds.CLICK, var1 > 0 ? 1.15F : 0.9F);
      }
   }
}
