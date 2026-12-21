package dev.nebulamusicmusic.gui.theme;

/**
 * Reads the active Nebula Client palette without creating a compile-time dependency.
 * When this module is launched standalone, the existing local palette remains the fallback.
 */
public final class NebulaThemeBridge {
   private static volatile long refreshedAt;
   private static volatile int accent;
   private static volatile int accent2;
   private static volatile int bgTop;
   private static volatile int bgBottom;
   private static volatile int text;
   private static volatile int textDim;

   private NebulaThemeBridge() {
   }

   private static void refresh() {
      long now = System.currentTimeMillis();
      if (now - refreshedAt < 750L) {
         return;
      }
      synchronized (NebulaThemeBridge.class) {
         if (now - refreshedAt < 750L) {
            return;
         }
         try {
            Class<?> manager = Class.forName("dev.nebulamusicmusic.client.theme.ThemeManager");
            Object theme = manager.getMethod("current").invoke(null);
            Class<?> type = theme.getClass();
            accent = color(type.getMethod("accent").invoke(theme));
            accent2 = color(type.getMethod("accent2").invoke(theme));
            bgTop = color(type.getMethod("bgTop").invoke(theme));
            bgBottom = color(type.getMethod("bgBottom").invoke(theme));
            Class<?> themeType = Class.forName("dev.nebulamusicmusic.client.theme.Theme");
            String themeId = String.valueOf(type.getMethod("id").invoke(theme));
            if ("light".equalsIgnoreCase(themeId)) {
               text = 0xFF211A32;
               textDim = 0xFF6C647C;
            } else {
               text = color(themeType.getField("TEXT").get(null));
               textDim = color(themeType.getField("TEXT_DIM").get(null));
            }
         } catch (Throwable ignored) {
            accent = accent2 = bgTop = bgBottom = text = textDim = 0;
         }
         refreshedAt = now;
      }
   }

   private static int color(Object value) {
      return 0xFF000000 | ((Number)value).intValue() & 0x00FFFFFF;
   }

   public static int accent(int fallback) { refresh(); return accent != 0 ? accent : fallback; }
   public static int accent2(int fallback) { refresh(); return accent2 != 0 ? accent2 : fallback; }
   public static int bgTop(int fallback) { refresh(); return bgTop != 0 ? bgTop : fallback; }
   public static int bgBottom(int fallback) { refresh(); return bgBottom != 0 ? bgBottom : fallback; }
   public static int text(int fallback) { refresh(); return text != 0 ? text : fallback; }
   public static int textDim(int fallback) { refresh(); return textDim != 0 ? textDim : fallback; }
}
