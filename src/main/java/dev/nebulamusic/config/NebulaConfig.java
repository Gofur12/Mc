package dev.nebulamusicmusic.config;

import dev.nebulamusicmusic.gui.theme.UiTheme;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NebulaConfig {
   public int configVersion = 25;
   public boolean enabled = true;
   public boolean uiSounds = true;
   public float uiVolume = 0.6F;
   public int soundStyle = 0;
   public UiTheme uiTheme = UiTheme.RE_GLASS;
   public String reGlassTintHex = "#0F172A";
   public float reGlassAlpha = 0.55F;
   public String reGlassAccentHex = "#38BDF8";
   public float reGlassAccentAlpha = 0.78F;
   public boolean reGlassSyncAccent = true;
   public boolean enableGlobalVanillaTheme = true;
   public NebulaConfig.CodeLyricsBgMode codeLyricsBg = NebulaConfig.CodeLyricsBgMode.AUTO;
   public boolean ambientSplitMode = true;
   public boolean foxTailVisualizer = false;
   public boolean songChime = false;
   public NebulaConfig.Source source = NebulaConfig.Source.SPOTIFY;
   public int syncOffsetMs = 0;
   public int lyricOffsetMs = 0;
   public Map<String, Integer> songOffsets = new HashMap<>();
   public boolean autoCacheAudio = true;
   public int autoCacheMaxMb = 500;
   public boolean showLyrics = true;
   public boolean lyricsOn = true;
   public NebulaConfig.LyricsStyle lyricsStyle = NebulaConfig.LyricsStyle.FLOATING;
   public boolean world3dFollowCamera = true;
   public boolean modernFollowCamera = true;
   public NebulaConfig.WorldLyricLayout world3dLayout = NebulaConfig.WorldLyricLayout.STACKED;
   public NebulaConfig.WorldLyricColorMode world3dColorMode = NebulaConfig.WorldLyricColorMode.THEME_SYNC;
   public NebulaConfig.WorldLyricNeonColor world3dNeonColor = NebulaConfig.WorldLyricNeonColor.CYAN;
   public NebulaConfig.WorldLyricExitMode world3dExitMode = NebulaConfig.WorldLyricExitMode.DEFAULT_FADE;
   public boolean world3dFoxWisps = false;
   public NebulaConfig.KineticDimension kineticDimension = NebulaConfig.KineticDimension.MODE_2D;
   public NebulaConfig.KineticDimension collagePopDimension = NebulaConfig.KineticDimension.MODE_2D;
   public NebulaConfig.KineticDimension stickerPulseDimension = NebulaConfig.KineticDimension.MODE_2D;
   public NebulaConfig.KineticColorMode kineticColorMode = NebulaConfig.KineticColorMode.PASTEL;
   public NebulaConfig.WorldLyricNeonColor kineticNeonColor = NebulaConfig.WorldLyricNeonColor.CYAN;
   public boolean sparkleDriftThemeAccent = false;
   public boolean skyWords = false;
   public int airMode = 0;
   public boolean followView = false;
   public boolean viewLock = false;
   public boolean showUnderground = false;
   public boolean musicNotes = true;
   public boolean randomPosition = true;
   public boolean sentenceMode = false;
   public boolean allCaps = true;
   public boolean skyFollow = true;
   public float floatHeight = 0.0F;
   public float lyricsScale = 0.8F;
   public float lyricsDistance = 1.0F;
   public float skyDistance = 150.0F;
   public int textShadow = 1;
   public int shadowColor = 0;
   public boolean varySizes = true;
   public boolean arcLayout = true;
   public int maxLines = 1;
   public String font = "righteous";
   public NebulaConfig.TextStyle textStyle = NebulaConfig.TextStyle.NEON;
   public String theme = "lavender";
   public boolean customTheme = false;
   public int singleColor = 0;
   public int customMain = -2838729;
   public int customA = -6769;
   public int customB = -7035976;
   public boolean twoColor = true;
   public float twoColorStrength = 0.6F;
   public int twoColorColor = 0;
   public boolean glow = true;
   public float glowIntensity = 0.7F;
   public int glowColor = 0;
   public boolean ultraPerf = false;
   public int quality = 1;
   public int profile = 0;
   public float textOpacity = 1.0F;
   public NebulaConfig.EnterAnim enterAnim = NebulaConfig.EnterAnim.WORD;
   public NebulaConfig.ExitAnim exitAnim = NebulaConfig.ExitAnim.FLOAT_UP;
   public float animSpeed = 1.0F;
   public boolean beatGlow = false;
   public int accentColor = 0;
   public int barColor = 0;
   public boolean showTopBar = true;
   public boolean showTopbarIsland = true;
   public boolean chroma = false;
   public boolean skyAlways = true;
   public int chromaColor = 0;
   public boolean customHotbar = false;
   public int hotbarColor = 0;
   public int hotbarBarColor = 0;
   public boolean hudPlayer = false;
   public boolean hudPlayerLyrics = true;
   public float playerX = -1.0F;
   public float playerY = -1.0F;
   public float playerScale = 1.0F;
   public float extraHudScale = 1.0F;
   public boolean nebulaBadgeEnabled = true;
   public NebulaConfig.NebulaBadgeCorner nebulaBadgeCorner = NebulaConfig.NebulaBadgeCorner.TOP_LEFT;
   public boolean nebulaHubMorphAnim = true;
   public float nebulaBadgeX = -1.0F;
   public float nebulaBadgeY = -1.0F;
   public int hudColorMode = 0;
   public boolean hudRound = true;
   public NebulaConfig.UiFrameTheme extraHubUiFrame = NebulaConfig.UiFrameTheme.DEFAULT;
   public NebulaConfig.TopBarStyle topBarStyle = NebulaConfig.TopBarStyle.KARAOKE;
   public NebulaConfig.TopBarShape topBarShape = NebulaConfig.TopBarShape.ISLAND;
   public boolean clock = false;
   public boolean ping = false;
   public boolean fps = false;
   public String topBarFont = "outfit";
   public float topBarScale = 1.0F;
   public float topBarX = 0.5F;
   public float topBarY = 0.0F;
   public float screenLyricsX = 0.5F;
   public float screenLyricsY = 0.32F;
   public boolean showOnlyWhenPlaying = false;
   public boolean hideWhenStopped = false;
   public boolean dimWhenIdle = true;
   public boolean mediaKeys = true;
   public boolean hideInScreenshots = true;
   public Map<String, String> profiles = new LinkedHashMap<>();

   public boolean lyricsShown() {
      return this.lyricsOn && this.showLyrics;
   }

   public NebulaConfig.UiFrameTheme extraHubFrame() {
      return this.extraHubUiFrame == null ? NebulaConfig.UiFrameTheme.DEFAULT : this.extraHubUiFrame;
   }

   public enum CodeLyricsBgMode {
      AUTO,
      ALWAYS,
      OFF,
      AMBIENT_MUSIC;
   }

   public enum EnterAnim {
      WORD,
      FADE,
      RISE,
      NEON;
   }

   public enum ExitAnim {
      FLOAT_UP,
      DRIFT,
      FADE;
   }

   public enum KineticColorMode {
      PASTEL,
      RAINBOW,
      NEON_BLINK,
      NEON_PULSE,
      TERMINAL;
   }

   public enum KineticDimension {
      MODE_2D,
      MODE_3D;
   }

   public enum LyricsStyle {
      SKY,
      FLOATING,
      SCREEN,
      WALL,
      WORLD_3D,
      KINETIC,
      COLLAGE_POP,
      STICKER_PULSE,
      SPARKLE_DRIFT;
   }

   public enum NebulaBadgeCorner {
      TOP_LEFT,
      TOP_RIGHT,
      BOTTOM_LEFT,
      BOTTOM_RIGHT;
   }

   public enum Source {
      SPOTIFY,
      YOUTUBE,
      ANY,
      YTMUSIC,
      SOUNDCLOUD;
   }

   public enum TextStyle {
      NEON,
      CLEAN;
   }

   public enum TopBarShape {
      ISLAND,
      NOTCH;
   }

   public enum TopBarStyle {
      KARAOKE,
      SIMPLE;
   }

   public enum UiFrameTheme {
      DEFAULT("nebula.frame.default", -7035976),
      AUTO("nebula.frame.auto", -13058568),
      OVERWORLD("nebula.frame.overworld", -11870592),
      NETHER("nebula.frame.nether", -298619),
      END("nebula.frame.end", -4160260);

      public final String langKey;
      public final int dotColor;

      UiFrameTheme(String nullxx, int nullxxx) {
         this.langKey = nullxx;
         this.dotColor = nullxxx;
      }

      public NebulaConfig.UiFrameTheme next() {
         NebulaConfig.UiFrameTheme[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }

      public NebulaConfig.UiFrameTheme prev() {
         NebulaConfig.UiFrameTheme[] var1 = values();
         return var1[(this.ordinal() + var1.length - 1) % var1.length];
      }
   }

   public enum WorldLyricColorMode {
      THEME_SYNC,
      RAINBOW,
      NEON_BLINK,
      NEON_PULSE,
      FOX_AMBER;
   }

   public enum WorldLyricExitMode {
      DEFAULT_FADE,
      CASCADE_FALL;
   }

   public enum WorldLyricLayout {
      STACKED,
      SINGLE_LINE;
   }

   public enum WorldLyricNeonColor {
      CYAN(-16715521),
      MAGENTA(-52276),
      GREEN(-12976364);

      public final int argb;

      WorldLyricNeonColor(int nullxx) {
         this.argb = nullxx;
      }
   }
}
