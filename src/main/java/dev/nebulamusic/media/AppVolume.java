package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import com.sun.jna.Memory;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.FloatByReference;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public final class AppVolume {
   private static final Set<String> BROWSERS = Set.of(
      "chrome.exe",
      "msedge.exe",
      "firefox.exe",
      "opera.exe",
      "opera_gx.exe",
      "brave.exe",
      "vivaldi.exe",
      "browser.exe",
      "arc.exe",
      "zen.exe",
      "librewolf.exe",
      "waterfox.exe"
   );
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Nebula volume");
      var1.setDaemon(true);
      return var1;
   });
   private static final AtomicBoolean busy = new AtomicBoolean();
   private static volatile float volume = -1.0F;
   private static volatile boolean muted;
   private static volatile long lastRead;
   private static volatile float pendingSet = -1.0F;
   private static boolean inited;
   private static boolean failed;
   private static NativeLibrary ole32;
   private static NativeLibrary kernel32;

   private AppVolume() {
   }

   private static boolean useNativePlayer() {
      return !Platform.isWindows() && NativeAudioPlayer.get().isActive();
   }

   private static boolean useSpotifyRemote() {
      return !Platform.isWindows() && SpotifyWeb.connected();
   }

   public static boolean supported() {
      return Platform.isWindows() && !failed || useNativePlayer() || useSpotifyRemote();
   }

   private static boolean noSong() {
      Track var0 = MediaManager.get().track();
      return var0 == null || var0.isEmpty();
   }

   public static float get() {
      if (useNativePlayer()) {
         return NativeAudioPlayer.get().volume();
      }

      if (useSpotifyRemote()) {
         return SpotifyWeb.volumeFloat();
      }

      if (Platform.isWindows() && !failed && !noSong()) {
         if (System.currentTimeMillis() - lastRead > 1000L && busy.compareAndSet(false, true)) {
            EXEC.execute(() -> {
               try {
                  apply(-1.0F, null);
               } finally {
                  busy.set(false);
               }
            });
         }

         return volume;
      } else {
         return -1.0F;
      }
   }

   public static boolean muted() {
      if (useNativePlayer()) {
         return NativeAudioPlayer.get().muted();
      } else {
         return useSpotifyRemote() ? SpotifyWeb.muted() : muted;
      }
   }

   public static void set(float var0) {
      if (useNativePlayer()) {
         NativeAudioPlayer.get().setVolume(var0);
      } else if (useSpotifyRemote()) {
         SpotifyWeb.setVolumeFloat(var0);
      } else if (Platform.isWindows() && !failed && !noSong()) {
         var0 = Math.max(0.0F, Math.min(1.0F, var0));
         volume = var0;
         pendingSet = var0;
         EXEC.execute(() -> {
            float var0x = pendingSet;
            if (!(var0x < 0.0F)) {
               pendingSet = -1.0F;
               apply(var0x, null);
            }
         });
      }
   }

   public static void toggleMute() {
      if (useNativePlayer()) {
         NativeAudioPlayer.get().toggleMute();
      } else if (useSpotifyRemote()) {
         SpotifyWeb.toggleMute();
      } else if (Platform.isWindows() && !failed && !noSong()) {
         boolean var0 = !muted;
         muted = var0;
         EXEC.execute(() -> apply(-1.0F, var0));
      }
   }

   private static boolean init() {
      if (inited) {
         return !failed;
      }

      inited = true;

      try {
         ole32 = NativeLibrary.getInstance("ole32");
         kernel32 = NativeLibrary.getInstance("kernel32");
         ole32.getFunction("CoInitializeEx").invokeInt(new Object[]{null, 0});
         return true;
      } catch (Throwable var1) {
         Nebula.LOG.warn("App volume unavailable", var1);
         failed = true;
         return false;
      }
   }

   private static boolean wanted(String var0) {
      NebulaConfig.Source var1 = ConfigManager.get().source;
      if (var1 == NebulaConfig.Source.YOUTUBE) {
         return BROWSERS.contains(var0);
      } else {
         return var1 != NebulaConfig.Source.YTMUSIC
            ? var0.equals("spotify.exe")
            : BROWSERS.contains(var0) || var0.contains("youtube music") || var0.contains("youtube-music") || var0.contains("ytmusic");
      }
   }

   private static String exeName(int var0) {
      Pointer var1 = kernel32.getFunction("OpenProcess").invokePointer(new Object[]{4096, 0, var0});
      if (var1 == null) {
         return "";
      }

      try {
         Memory var2 = new Memory(2048L);
         IntByReference var3 = new IntByReference(1024);
         int var4 = kernel32.getFunction("QueryFullProcessImageNameW").invokeInt(new Object[]{var1, 0, var2, var3});
         if (var4 == 0) {
            return "";
         }

         String var5 = var2.getWideString(0L);
         int var6 = Math.max(var5.lastIndexOf(92), var5.lastIndexOf(47));
         return var5.substring(var6 + 1).toLowerCase(Locale.ROOT);
      } finally {
         kernel32.getFunction("CloseHandle").invokeInt(new Object[]{var1});
      }
   }

   private static void apply(float var0, Boolean var1) {
      if (init()) {
         Pointer var2 = null;
         Pointer var3 = null;
         Pointer var4 = null;
         Pointer var5 = null;
         ArrayList<Pointer> var6 = new ArrayList<>();

         try {
            PointerByReference var7 = new PointerByReference();
            int var8 = ole32.getFunction("CoCreateInstance")
               .invokeInt(new Object[]{AppVolume.WinGuids.CLSID_ENUMERATOR, null, 23, AppVolume.WinGuids.IID_ENUMERATOR, var7});
            if (var8 < 0) {
               return;
            }

            var2 = var7.getValue();
            var3 = Com.outPtr(var2, 4, 0, 1);
            if (var3 == null) {
               return;
            }

            var4 = Com.outPtr(var3, 3, AppVolume.WinGuids.IID_SESSION_MANAGER2, 23, null);
            if (var4 == null) {
               return;
            }

            var5 = Com.outPtr(var4, 5);
            if (var5 != null) {
               int var9 = Com.outInt(var5, 3);
               float var10 = -1.0F;
               boolean var11 = false;

               for (int var12 = 0; var12 < var9; var12++) {
                  Pointer var13 = Com.outPtr(var5, 4, var12);
                  if (var13 != null) {
                     var6.add(var13);
                     Pointer var14 = Com.queryInterface(var13, AppVolume.WinGuids.IID_SESSION_CONTROL2);
                     if (var14 != null) {
                        var6.add(var14);
                        int var15 = Com.outInt(var14, 14);
                        if (var15 > 0 && wanted(exeName(var15))) {
                           Pointer var16 = Com.queryInterface(var13, AppVolume.WinGuids.IID_SIMPLE_VOLUME);
                           if (var16 != null) {
                              var6.add(var16);
                              if (var0 >= 0.0F) {
                                 Com.call(var16, 3, var0, null);
                              }

                              if (var1 != null) {
                                 Com.call(var16, 5, var1 ? 1 : 0, null);
                              }

                              FloatByReference var17 = new FloatByReference();
                              if (Com.call(var16, 4, var17) >= 0) {
                                 var10 = Math.max(var10, var17.getValue());
                              }

                              IntByReference var18 = new IntByReference();
                              if (Com.call(var16, 6, var18) >= 0 && var18.getValue() != 0) {
                                 var11 = true;
                              }
                           }
                        }
                     }
                  }
               }

               if (pendingSet < 0.0F) {
                  volume = var10;
               }

               muted = var11;
               lastRead = System.currentTimeMillis();
               return;
            }
         } catch (Throwable var24) {
            Nebula.LOG.debug("App volume failed", var24);
            lastRead = System.currentTimeMillis();
            return;
         } finally {
            for (Pointer var21 : var6) {
               Com.release(var21);
            }

            Com.release(var5);
            Com.release(var4);
            Com.release(var3);
            Com.release(var2);
         }
      }
   }

   private static final class WinGuids {
      static final Memory CLSID_ENUMERATOR = Com.guid("bcde0395-e52f-467c-8e3d-c4579291692e");
      static final Memory IID_ENUMERATOR = Com.guid("a95664d2-9614-4f35-a746-de8db63617e6");
      static final Memory IID_SESSION_MANAGER2 = Com.guid("77aa99a0-1bd6-484f-8bc7-2c654c9a9b6f");
      static final Memory IID_SESSION_CONTROL2 = Com.guid("bfb7ff88-7239-4fc9-8fa2-07c950be9c6d");
      static final Memory IID_SIMPLE_VOLUME = Com.guid("87ce5498-68d6-44e5-9215-6da47ef883d8");
   }
}
