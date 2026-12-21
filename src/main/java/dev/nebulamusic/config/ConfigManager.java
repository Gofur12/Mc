package dev.nebulamusicmusic.config;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
   public static boolean moveKeys;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   private static NebulaConfig config = new NebulaConfig();
   private static final Map<String, String[]> GROUPS = new LinkedHashMap<>();
   private static final Set<String> DROP = Set.of("connection", "spotifyClientId", "spotifyRefreshToken", "streamBridgeLicenseKey", "streamBridgeLicenseHash");

   private ConfigManager() {
   }

   public static NebulaConfig get() {
      return config;
   }

   public static Path dir() {
      Path var0 = FabricLoader.getInstance().getConfigDir().resolve("nebula");

      try {
         Files.createDirectories(var0);
      } catch (IOException var2) {
      }

      return var0;
   }

   private static Path file() {
      return dir().resolve("config.json");
   }

   private static boolean isColor(String var0) {
      return var0.endsWith("Color") && !var0.equals("twoColor") && !var0.equals("world3dNeonColor") && !var0.equals("kineticNeonColor")
         || var0.equals("customMain")
         || var0.equals("customA")
         || var0.equals("customB");
   }

   static JsonObject toPretty(NebulaConfig var0) {
      JsonObject var1 = GSON.toJsonTree(var0).getAsJsonObject();
      JsonObject var2 = new JsonObject();
      var2.addProperty("_info", "Lyrics Nebula - Re Glass Edition. Colors: #RRGGBB or \"auto\".");
      var2.add("configVersion", var1.remove("configVersion"));
      HashSet var3 = new HashSet();

      for (Entry var5 : GROUPS.entrySet()) {
         JsonObject var6 = new JsonObject();

         for (String var10 : (String[])var5.getValue()) {
            JsonElement var11 = var1.get(var10);
            if (var11 != null) {
               var3.add(var10);
               if (isColor(var10) && var11.isJsonPrimitive() && var11.getAsJsonPrimitive().isNumber()) {
                  int var12 = var11.getAsInt();
                  var11 = new JsonPrimitive(
                     var12 == 0 ? "auto" : (var12 >>> 24 == 255 ? String.format("#%06X", var12 & 16777215) : String.format("#%08X", var12))
                  );
               }

               var6.add(var10, (JsonElement)var11);
            }
         }

         var2.add((String)var5.getKey(), var6);
      }

      JsonObject var13 = new JsonObject();

      for (Entry var15 : var1.entrySet()) {
         if (!var3.contains(var15.getKey()) && !DROP.contains(var15.getKey()) && !((String)var15.getKey()).equals("profiles")) {
            var13.add((String)var15.getKey(), (JsonElement)var15.getValue());
         }
      }

      if (var13.size() > 0) {
         var2.add("other", var13);
      }

      var2.add("profiles", var1.get("profiles"));
      return var2;
   }

   static JsonObject flatten(JsonObject var0) {
      JsonObject var2 = new JsonObject();

      for (Entry var4 : var0.entrySet()) {
         String var1 = (String)var4.getKey();
         JsonElement var5 = (JsonElement)var4.getValue();
         if (var5.isJsonObject() && !var1.equals("profiles")) {
            for (Entry var7 : var5.getAsJsonObject().entrySet()) {
               var2.add((String)var7.getKey(), (JsonElement)var7.getValue());
            }
         } else if (!var1.startsWith("_")) {
            var2.add(var1, var5);
         }
      }

      String[][] legacyBadgeKeys = new String[][]{
         { "lz" + "CornerBadge", "nebulaBadgeEnabled" },
         { "lz" + "BadgeCorner", "nebulaBadgeCorner" },
         { "lz" + "BadgeX", "nebulaBadgeX" },
         { "lz" + "BadgeY", "nebulaBadgeY" }
      };
      for (String[] alias : legacyBadgeKeys) {
         if (var2.has(alias[0])) {
            if (!var2.has(alias[1])) var2.add(alias[1], var2.get(alias[0]));
            var2.remove(alias[0]);
         }
      }

      for (Entry var12 : new ArrayList<Entry>(var2.entrySet())) {
         if (isColor((String)var12.getKey())
            && ((JsonElement)var12.getValue()).isJsonPrimitive()
            && ((JsonElement)var12.getValue()).getAsJsonPrimitive().isString()) {
            String var9 = ((JsonElement)var12.getValue()).getAsString().trim();
            byte var13 = 0;
            if (var9.startsWith("#")) {
               try {
                  long var14 = Long.parseLong(var9.substring(1), 16);
                  var13 = (byte)(var9.length() <= 7 ? (int)(4278190080L | var14) : (int)var14);
               } catch (NumberFormatException var8) {
               }
            }

            var2.addProperty((String)var12.getKey(), Integer.valueOf(var13));
         }
      }

      if (var2.has("uiTheme") && var2.get("uiTheme").isJsonPrimitive() && var2.get("uiTheme").getAsJsonPrimitive().isString()) {
         String var11 = var2.get("uiTheme").getAsString().trim().replace(' ', '_');
         if ("LIQUID_GLASS".equalsIgnoreCase(var11) || "CLEAR_LIQUID_GLASS".equalsIgnoreCase(var11) || "RE_GLASS".equalsIgnoreCase(var11)) {
            var2.addProperty("uiTheme", "RE_GLASS");
         } else if ("FOX_GLASS".equalsIgnoreCase(var11) || "OZY_FOX".equalsIgnoreCase(var11) || "FOX_GLASS_(OZY)".equalsIgnoreCase(var11)) {
            var2.addProperty("uiTheme", "FOX_GLASS");
         }
      }

      return var2;
   }

   private static void ensureDefaults(NebulaConfig var0) {
      if (var0.lyricsStyle == NebulaConfig.LyricsStyle.SKY) {
         var0.lyricsStyle = NebulaConfig.LyricsStyle.FLOATING;
      }
      if (var0.uiTheme == null) {
         var0.uiTheme = UiTheme.RE_GLASS;
      }

      var0.reGlassTintHex = ThemeRenderer.normalizeHex(var0.reGlassTintHex, "#0F172A");
      var0.reGlassAlpha = Math.max(0.1F, Math.min(0.9F, !Float.isNaN(var0.reGlassAlpha) && !(var0.reGlassAlpha <= 0.0F) ? var0.reGlassAlpha : 0.55F));
      var0.reGlassAccentHex = ThemeRenderer.normalizeHex(var0.reGlassAccentHex, "#38BDF8");
      var0.reGlassAccentAlpha = Math.max(
         0.1F, Math.min(1.0F, !Float.isNaN(var0.reGlassAccentAlpha) && !(var0.reGlassAccentAlpha <= 0.0F) ? var0.reGlassAccentAlpha : 0.78F)
      );
      if (var0.world3dLayout == null) {
         var0.world3dLayout = NebulaConfig.WorldLyricLayout.STACKED;
      }

      if (var0.world3dColorMode == null) {
         var0.world3dColorMode = NebulaConfig.WorldLyricColorMode.THEME_SYNC;
      }

      if (var0.world3dNeonColor == null) {
         var0.world3dNeonColor = NebulaConfig.WorldLyricNeonColor.CYAN;
      }

      if (var0.world3dExitMode == null) {
         var0.world3dExitMode = NebulaConfig.WorldLyricExitMode.DEFAULT_FADE;
      }

      if (var0.kineticDimension == null) {
         var0.kineticDimension = NebulaConfig.KineticDimension.MODE_2D;
      }

      if (var0.kineticColorMode == null) {
         var0.kineticColorMode = NebulaConfig.KineticColorMode.PASTEL;
      }

      if (var0.kineticNeonColor == null) {
         var0.kineticNeonColor = NebulaConfig.WorldLyricNeonColor.CYAN;
      }

      if (var0.topBarShape == null) {
         var0.topBarShape = NebulaConfig.TopBarShape.ISLAND;
      }

      if (var0.codeLyricsBg == null) {
         var0.codeLyricsBg = NebulaConfig.CodeLyricsBgMode.AUTO;
      }

      if (var0.songOffsets == null) {
         var0.songOffsets = new HashMap<>();
      }

      if (var0.autoCacheMaxMb < 50 || var0.autoCacheMaxMb > 2048) {
         var0.autoCacheMaxMb = 500;
      }
   }

   public static void load() {
      Path var0 = file();
      if (Files.exists(var0)) {
         try {
            JsonObject var1 = flatten(JsonParser.parseString(Files.readString(var0, StandardCharsets.UTF_8)).getAsJsonObject());
            NebulaConfig var2 = (NebulaConfig)GSON.fromJson(var1, NebulaConfig.class);
            if (var2 != null) {
               if (var2.profiles == null) {
                  var2.profiles = new LinkedHashMap<>();
               }

               if (var2.source == null || var2.source == NebulaConfig.Source.ANY || var2.source == NebulaConfig.Source.SOUNDCLOUD) {
                  var2.source = NebulaConfig.Source.SPOTIFY;
               }

               int var3 = var1.has("configVersion") ? var1.get("configVersion").getAsInt() : 1;
               if (var3 < 4) {
                  var2.lyricsStyle = NebulaConfig.LyricsStyle.FLOATING;
               }

               if (var3 < 5) {
                  var2.soundStyle = 0;
               }

               if (var3 < 6) {
                  var2.songChime = false;
               }

               if (var3 < 7) {
                  moveKeys = true;
               }

               if (var3 < 9) {
                  var2.beatGlow = false;
               }

               if (var3 < 11) {
                  float var5 = var2.twoColorStrength = var2.twoColor ? 0.6F : 0.0F;
               }

               if (var3 < 10) {
                  var2.customHotbar = false;
               }

               var2.viewLock = false;
               if (var3 < 12) {
                  var2.followView = false;
               }

               var2.randomPosition = true;
               if (var3 < 14) {
                  var2.syncOffsetMs = 0;
               }

               if (var2.lyricsStyle == NebulaConfig.LyricsStyle.SCREEN || var2.lyricsStyle == NebulaConfig.LyricsStyle.WALL || var2.lyricsStyle == null) {
                  var2.lyricsStyle = NebulaConfig.LyricsStyle.FLOATING;
               }

               if (var3 < 15) {
                  var2.font = "poppins";
               }

               if (var3 < 16) {
                  var2.theme = "lavender";
                  var2.customTheme = false;
                  var2.accentColor = 0;
                  var2.barColor = 0;
               }

               if (var3 < 17) {
                  var2.allCaps = true;
                  var2.twoColorStrength = 0.0F;
               }

               if (var3 < 18) {
                  var2.font = "poppins";
                  var2.enterAnim = NebulaConfig.EnterAnim.NEON;
               }

               if (var3 < 19) {
                  var2.enterAnim = NebulaConfig.EnterAnim.WORD;
                  var2.twoColorStrength = 0.6F;
               }

               if (var3 < 20) {
                  if (Set.of("allura", "parisienne", "alexbrush", "sacramento", "greatvibes", "dancing").contains(var2.font)) {
                     var2.font = "poppins";
                  }

                  var2.showLyrics = true;
               }

               if (var3 < 21 && "poppins".equals(var2.font)) {
                  var2.font = "righteous";
               }

               if (var2.uiTheme == null) {
                  var2.uiTheme = UiTheme.RE_GLASS;
               }

               if (var3 < 24) {
                  if (!var1.has("reGlassTintHex")) {
                     var2.reGlassTintHex = "#0F172A";
                  }

                  if (!var1.has("reGlassAlpha")) {
                     var2.reGlassAlpha = 0.55F;
                  }

                  if (!var1.has("reGlassAccentHex")) {
                     var2.reGlassAccentHex = "#38BDF8";
                  }

                  if (!var1.has("reGlassAccentAlpha")) {
                     var2.reGlassAccentAlpha = 0.78F;
                  }

                  if (!var1.has("reGlassSyncAccent")) {
                     var2.reGlassSyncAccent = true;
                  }
               }

               if (!var1.has("enableGlobalVanillaTheme")) {
                  var2.enableGlobalVanillaTheme = true;
               }

               if (var3 < 23) {
                  var2.showTopBar = true;
                  var2.showTopbarIsland = true;
                  var2.showOnlyWhenPlaying = false;
               }

               if (!var1.has("extraHudScale")) {
                  var2.extraHudScale = 1.0F;
               }

               if (!var1.has("nebulaBadgeEnabled")) {
                  var2.nebulaBadgeEnabled = true;
               }

               if (!var1.has("nebulaHubMorphAnim")) {
                  var2.nebulaHubMorphAnim = true;
               }

               if (!var1.has("nebulaBadgeX")) {
                  var2.nebulaBadgeX = -1.0F;
               }

               if (!var1.has("nebulaBadgeY")) {
                  var2.nebulaBadgeY = -1.0F;
               }

               if (!var1.has("extraHubUiFrame") || var2.extraHubUiFrame == null) {
                  var2.extraHubUiFrame = NebulaConfig.UiFrameTheme.DEFAULT;
               }

               if (!var1.has("autoCacheAudio")) {
                  var2.autoCacheAudio = true;
               }

               if (!var1.has("autoCacheMaxMb")) {
                  var2.autoCacheMaxMb = 500;
               }

               ensureDefaults(var2);
               var2.configVersion = 25;
               config = var2;
            }
         } catch (Exception var6) {
            Nebula.LOG.warn("Could not read config, using defaults", var6);
         }
      }

      save();
      ThemeRenderer.syncReGlassCache();
   }

   public static void save() {
      String var0 = GSON.toJson(toPretty(config));

      try {
         Path var1 = file().resolveSibling("config.json.tmp");
         Files.writeString(var1, var0, StandardCharsets.UTF_8);
         Files.move(var1, file(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (Exception var4) {
         try {
            Files.writeString(file(), var0, StandardCharsets.UTF_8);
         } catch (IOException var3) {
         }
      }
   }

   public static String snapshot() {
      JsonObject var0 = GSON.toJsonTree(config).getAsJsonObject();
      var0.remove("profiles");

      for (String var2 : DROP) {
         var0.remove(var2);
      }

      return new Gson().toJson(var0);
   }

   public static String exportCode(String var0) {
      return "LZ1:" + Base64.getEncoder().encodeToString(deflate(var0.getBytes(StandardCharsets.UTF_8)));
   }

   public static String importCode(String var0) {
      if (var0 == null) {
         return null;
      }

      var0 = var0.trim();

      try {
         String var1;
         if (var0.startsWith("LZ1:")) {
            var1 = new String(inflate(Base64.getDecoder().decode(var0.substring(4).replaceAll("\\s", ""))), StandardCharsets.UTF_8);
         } else {
            if (!var0.startsWith("{")) {
               return null;
            }

            var1 = var0;
         }

         JsonObject var2 = flatten(JsonParser.parseString(var1).getAsJsonObject());
         var2.remove("profiles");
         GSON.fromJson(var2, NebulaConfig.class);
         return new Gson().toJson(var2);
      } catch (Exception var3) {
         return null;
      }
   }

   private static byte[] deflate(byte[] var0) {
      Deflater var1 = new Deflater(9);
      var1.setInput(var0);
      var1.finish();
      ByteArrayOutputStream var2 = new ByteArrayOutputStream();
      byte[] var3 = new byte[1024];

      while (!var1.finished()) {
         var2.write(var3, 0, var1.deflate(var3));
      }

      var1.end();
      return var2.toByteArray();
   }

   private static byte[] inflate(byte[] var0) throws DataFormatException {
      Inflater var2 = new Inflater();
      var2.setInput(var0);
      ByteArrayOutputStream var3 = new ByteArrayOutputStream();
      byte[] var4 = new byte[1024];

      int var1;
      while (!var2.finished() && ((var1 = var2.inflate(var4)) != 0 || !var2.needsInput() && !var2.needsDictionary())) {
         var3.write(var4, 0, var1);
      }

      var2.end();
      return var3.toByteArray();
   }

   public static void applySnapshot(String var0) {
      try {
         JsonObject var1 = JsonParser.parseString(var0).getAsJsonObject();
         var1.remove("_sky");

         NebulaConfig var3 = (NebulaConfig)GSON.fromJson(flatten(var1), NebulaConfig.class);
         var3.profiles = config.profiles;
         ensureDefaults(var3);
         var3.configVersion = 25;
         config = var3;
         save();
         ThemeRenderer.syncReGlassCache();
      } catch (Exception var4) {
         Nebula.LOG.warn("Could not apply profile", var4);
      }
   }

   public static void reset() {
      config = new NebulaConfig();
      save();
      ThemeRenderer.syncReGlassCache();
   }

   public static Gson gson() {
      return GSON;
   }

   static {
      GROUPS.put(
         "general",
         new String[]{
            "enabled",
            "uiTheme",
            "enableGlobalVanillaTheme",
            "codeLyricsBg",
            "foxTailVisualizer",
            "uiSounds",
            "uiVolume",
            "soundStyle",
            "songChime",
            "mediaKeys",
            "hideInScreenshots",
            "nebulaBadgeEnabled",
            "nebulaBadgeCorner",
            "nebulaHubMorphAnim"
         }
      );
      GROUPS.put("reGlass", new String[]{"reGlassTintHex", "reGlassAlpha", "reGlassAccentHex", "reGlassAccentAlpha", "reGlassSyncAccent"});
      GROUPS.put("music", new String[]{"source", "syncOffsetMs", "lyricOffsetMs", "songOffsets", "autoCacheAudio", "autoCacheMaxMb"});
      GROUPS.put(
         "lyrics",
         new String[]{
            "lyricsOn",
            "showLyrics",
            "lyricsStyle",
            "world3dFollowCamera",
            "world3dLayout",
            "world3dColorMode",
            "world3dNeonColor",
            "world3dExitMode",
            "world3dFoxWisps",
            "kineticDimension",
            "kineticColorMode",
            "kineticNeonColor",
            "sparkleDriftThemeAccent",
            "sentenceMode",
            "allCaps",
            "floatHeight",
            "skyWords",
            "randomPosition",
            "followView",
            "viewLock",
            "showUnderground",
            "musicNotes",
            "lyricsScale",
            "lyricsDistance",
            "skyDistance",
            "textShadow",
            "shadowColor",
            "textOpacity",
            "maxLines",
            "varySizes",
            "arcLayout",
            "enterAnim",
            "exitAnim",
            "animSpeed"
         }
      );
      GROUPS.put(
         "style",
         new String[]{
            "font",
            "textStyle",
            "theme",
            "customTheme",
            "singleColor",
            "customMain",
            "customA",
            "customB",
            "twoColor",
            "twoColorStrength",
            "twoColorColor",
            "glow",
            "beatGlow",
            "accentColor"
         }
      );
      GROUPS.put(
         "sky",
         new String[]{
            "skyAlways",
            "chroma",
            "chromaColor",
            }
      );
      GROUPS.put(
         "topBar",
         new String[]{
            "showTopBar",
            "showTopbarIsland",
            "topBarShape",
            "customHotbar",
            "hotbarColor",
            "hotbarBarColor",
            "topBarStyle",
            "topBarFont",
            "topBarScale",
            "barColor",
            "clock",
            "ping",
            "fps",
            "showOnlyWhenPlaying",
            "hideWhenStopped",
            "dimWhenIdle"
         }
      );
      GROUPS.put(
         "performance",
         new String[]{
            "ultraPerf", "quality", "profile", }
      );
      GROUPS.put("positions", new String[]{"topBarX", "topBarY", "screenLyricsX", "screenLyricsY"});
      GROUPS.put(
         "extraHud",
         new String[]{
            "extraHudUiFrame",
            "extraHudScale",
            "nebulaBadgeX",
            "nebulaBadgeY"
         }
      );
   }
}
