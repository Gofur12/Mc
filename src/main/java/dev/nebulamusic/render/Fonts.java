package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_5250;
import net.minecraft.class_11719.class_11721;

public final class Fonts {
   public static final float SIZE = 16.0F;
   public static final List<Fonts.LyricFont> LYRICS = List.of(
      new Fonts.LyricFont("righteous", "Righteous"),
      new Fonts.LyricFont("poppins", "Poppins"),
      new Fonts.LyricFont("lobster", "Lobster"),
      new Fonts.LyricFont("caveatbrush", "Caveat Brush"),
      new Fonts.LyricFont("bebas", "Bebas Neue"),
      new Fonts.LyricFont("fredoka", "Fredoka"),
      new Fonts.LyricFont("comfortaa", "Comfortaa"),
      new Fonts.LyricFont("nebula_script", "Lyrics Nebula Script"),
      new Fonts.LyricFont("kaushan", "Kaushan Script"),
      new Fonts.LyricFont("pacifico", "Pacifico"),
      new Fonts.LyricFont("yellowtail", "Yellowtail"),
      new Fonts.LyricFont("damion", "Damion"),
      new Fonts.LyricFont("marck", "Marck Script"),
      new Fonts.LyricFont("courgette", "Courgette"),
      new Fonts.LyricFont("norican", "Norican"),
      new Fonts.LyricFont("grandhotel", "Grand Hotel"),
      new Fonts.LyricFont("yesteryear", "Yesteryear"),
      new Fonts.LyricFont("quicksand", "Quicksand"),
      new Fonts.LyricFont("outfit_bold", "Outfit Bold"),
      new Fonts.LyricFont("minecraft", "Minecraft")
   );
   public static final List<Fonts.LyricFont> UI = List.of(
      new Fonts.LyricFont("outfit", "Outfit"),
      new Fonts.LyricFont("syne", "Syne"),
      new Fonts.LyricFont("quicksand", "Quicksand"),
      new Fonts.LyricFont("minecraft", "Minecraft")
   );
   public static final String UI_REGULAR = "outfit";
   public static final String UI_BOLD = "outfit_bold";
   private static final int MAX_CACHE = 512;
   private static final Map<String, class_2583> STYLE_CACHE = new HashMap<>(32);
   private static final Map<String, Map<String, class_5250>> TEXT_CACHE = new HashMap<>(16);
   private static volatile List<Fonts.LyricFont> ALL_LYRICS_CACHE = null;
   private static volatile int ALL_LYRICS_CUSTOM_COUNT = -1;
   private static final Map<String, Map<String, Float>> WIDTH_CACHE = new HashMap<>(16);
   private static final Map<String, Float> SHIFT = Map.ofEntries(
      Map.entry("alexbrush", 0.35F),
      Map.entry("allura", 0.285F),
      Map.entry("courgette", 0.379F),
      Map.entry("damion", 0.326F),
      Map.entry("dancing", 0.326F),
      Map.entry("grandhotel", 0.348F),
      Map.entry("greatvibes", 0.354F),
      Map.entry("kaushan", 0.367F),
      Map.entry("nebula_script", 0.367F),
      Map.entry("marck", 0.315F),
      Map.entry("norican", 0.35F),
      Map.entry("outfit", 0.357F),
      Map.entry("outfit_bold", 0.36F),
      Map.entry("poppins", 0.378F),
      Map.entry("pacifico", 0.399F),
      Map.entry("parisienne", 0.337F),
      Map.entry("quicksand", 0.37F),
      Map.entry("sacramento", 0.325F),
      Map.entry("syne", 0.349F),
      Map.entry("yellowtail", 0.354F),
      Map.entry("yesteryear", 0.329F)
   );
   private static final Map<String, float[]> CAPX = Map.ofEntries(
      Map.entry("alexbrush", new float[]{0.735F, 0.416F}),
      Map.entry("allura", new float[]{0.589F, 0.301F}),
      Map.entry("courgette", new float[]{0.759F, 0.505F}),
      Map.entry("damion", new float[]{0.705F, 0.35F}),
      Map.entry("dancing", new float[]{0.721F, 0.332F}),
      Map.entry("grandhotel", new float[]{0.75F, 0.393F}),
      Map.entry("greatvibes", new float[]{0.807F, 0.357F}),
      Map.entry("kaushan", new float[]{0.742F, 0.475F}),
      Map.entry("nebula_script", new float[]{0.742F, 0.475F}),
      Map.entry("marck", new float[]{0.637F, 0.372F}),
      Map.entry("norican", new float[]{0.74F, 0.41F}),
      Map.entry("outfit", new float[]{0.7F, 0.48F}),
      Map.entry("outfit_bold", new float[]{0.706F, 0.486F}),
      Map.entry("pacifico", new float[]{0.877F, 0.47F}),
      Map.entry("parisienne", new float[]{0.745F, 0.353F}),
      Map.entry("poppins", new float[]{0.702F, 0.558F}),
      Map.entry("quicksand", new float[]{0.7F, 0.529F}),
      Map.entry("sacramento", new float[]{0.744F, 0.306F}),
      Map.entry("syne", new float[]{0.648F, 0.498F}),
      Map.entry("yellowtail", new float[]{0.721F, 0.444F}),
      Map.entry("yesteryear", new float[]{0.772F, 0.295F}),
      Map.entry("lobster", new float[]{0.75F, 0.557F}),
      Map.entry("caveatbrush", new float[]{0.66F, 0.412F}),
      Map.entry("righteous", new float[]{0.7F, 0.526F}),
      Map.entry("bebas", new float[]{0.7F, 0.7F}),
      Map.entry("fredoka", new float[]{0.69F, 0.499F}),
      Map.entry("comfortaa", new float[]{0.781F, 0.547F})
   );

   public static List<Fonts.LyricFont> lyricsAll() {
      List var0 = CustomFonts.list();
      int var1 = var0.size();
      List var2 = ALL_LYRICS_CACHE;
      if (var2 != null && ALL_LYRICS_CUSTOM_COUNT == var1) {
         return var2;
      }

      ArrayList var3 = new ArrayList(LYRICS.size() + var1);
      var3.addAll(LYRICS);
      var3.addAll(var0);
      List var4 = Collections.unmodifiableList(var3);
      ALL_LYRICS_CACHE = var4;
      ALL_LYRICS_CUSTOM_COUNT = var1;
      return var4;
   }

   private Fonts() {
   }

   public static Fonts.LyricFont lyric(String var0) {
      for (Fonts.LyricFont var2 : lyricsAll()) {
         if (var2.id.equals(var0)) {
            return var2;
         }
      }

      return LYRICS.get(0);
   }

   public static class_2583 style(String var0) {
      if (var0 != null && !var0.equals("minecraft")) {
         synchronized (STYLE_CACHE) {
            class_2583 var2 = STYLE_CACHE.get(var0);
            if (var2 != null) {
               return var2;
            }

            class_2960 var3 = Nebula.id(var0);
            class_2583 var4 = class_2583.field_24360.method_27704(new class_11721(var3));
            STYLE_CACHE.put(var0, var4);
            return var4;
         }
      } else {
         return class_2583.field_24360;
      }
   }

   private static <V> Map<String, V> newLruMap() {
      return new LinkedHashMap<String, V>(128, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, V> var1) {
            return this.size() > 512;
         }
      };
   }

   public static class_5250 text(String var0, String var1) {
      String var2 = var1 == null ? "null" : var1;
      synchronized (TEXT_CACHE) {
         Map var4 = TEXT_CACHE.get(var2);
         if (var4 != null) {
            class_5250 var5 = (class_5250)var4.get(var0);
            if (var5 != null) {
               return var5;
            }
         } else {
            var4 = newLruMap();
            TEXT_CACHE.put(var2, var4);
         }

         class_5250 var8 = class_2561.method_43470(var0).method_27696(style(var1));
         var4.put(var0, var8);
         return var8;
      }
   }

   public static float unitWidth(String var0, String var1, class_327 var2) {
      if (var0 != null && !var0.isEmpty()) {
         String var3 = var1 == null ? "null" : var1;
         synchronized (WIDTH_CACHE) {
            Map var5 = WIDTH_CACHE.get(var3);
            if (var5 != null) {
               Float var6 = (Float)var5.get(var0);
               if (var6 != null) {
                  return var6;
               }
            }
         }

         float var11 = var2.method_27527().method_27488(text(var0, var1)) / height(var1);
         synchronized (WIDTH_CACHE) {
            Map var13 = WIDTH_CACHE.get(var3);
            if (var13 == null) {
               var13 = newLruMap();
               WIDTH_CACHE.put(var3, var13);
            }

            var13.put(var0, var11);
            return var11;
         }
      } else {
         return 0.0F;
      }
   }

   public static void clearCaches() {
      synchronized (STYLE_CACHE) {
         STYLE_CACHE.clear();
      }

      synchronized (TEXT_CACHE) {
         TEXT_CACHE.clear();
      }

      synchronized (WIDTH_CACHE) {
         WIDTH_CACHE.clear();
      }

      ALL_LYRICS_CACHE = null;
      ALL_LYRICS_CUSTOM_COUNT = -1;
   }

   public static boolean isRtl(String var0) {
      if (var0 == null) {
         return false;
      }

      for (int var1 = 0; var1 < var0.length(); var1++) {
         char var2 = var0.charAt(var1);
         if (var2 >= 1424 && var2 <= 2303 || var2 >= 'יִ' && var2 <= '﷿' || var2 >= 'ﹰ' && var2 <= '\ufeff') {
            return true;
         }
      }

      return false;
   }

   public static float yShift(String var0) {
      return yShift(var0, false);
   }

   public static float yShift(String var0, boolean var1) {
      if (var0 != null && !var0.equals("minecraft")) {
         float[] var2 = CAPX.get(var0);
         if (var2 != null) {
            return var1 ? 0.0625F + var2[0] / 2.0F : 0.0625F + (var2[0] + var2[1]) / 4.0F;
         }

         Float var3 = SHIFT.get(var0);
         if (var3 == null) {
            var3 = CustomFonts.shift(var0);
         }

         return var3 == null ? 0.35F : var3;
      } else {
         return 0.0F;
      }
   }

   public static boolean capsOnly(String var0) {
      if (var0 != null && ConfigManager.get().allCaps) {
         for (int var1 = 0; var1 < var0.length(); var1++) {
            if (Character.isLowerCase(var0.charAt(var1))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static float height(String var0) {
      return var0 != null && !var0.equals("minecraft") ? 16.0F : 9.0F;
   }

   public record LyricFont(String id, String name) {
   }
}
