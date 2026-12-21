package dev.nebula.render;

import dev.nebula.LyricsNebula;
import dev.nebula.config.ConfigManager;
import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.class_2561;
import net.minecraft.class_3264;
import net.minecraft.class_3285;
import net.minecraft.class_3288;
import net.minecraft.class_5352;
import net.minecraft.class_9224;
import net.minecraft.class_9225;
import net.minecraft.class_3259.class_8619;
import net.minecraft.class_3288.class_3289;

public final class CustomFonts {
   private static final List<Fonts.LyricFont> FONTS = new ArrayList<>();
   private static final Map<String, Float> SHIFT = new HashMap<>();

   private CustomFonts() {
   }

   public static Path folder() {
      Path var0 = ConfigManager.dir().resolve("fonts");

      try {
         Files.createDirectories(var0);
         Path var1 = var0.resolve("README.txt");
         if (!Files.exists(var1)) {
            Files.writeString(
               var1,
               "Put .ttf font files in this folder, then press \"Reload fonts\" in the LyricsNebula menu (Style tab).\nFree fonts: https://fonts.google.com  -  https://www.dafont.com\nOnly TrueType (.ttf) works. Some .otf fonts are TrueType inside: rename them to .ttf to try.\n",
               StandardCharsets.UTF_8
            );
         }
      } catch (IOException var2) {
      }

      return var0;
   }

   private static Path packDir() {
      return ConfigManager.dir().resolve("fontpack");
   }

   public static synchronized List<Fonts.LyricFont> list() {
      return new ArrayList<>(FONTS);
   }

   public static synchronized Float shift(String var0) {
      return SHIFT.get(var0);
   }

   private static String slug(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT).replaceAll("\\.ttf$", "").replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
      return var1.isEmpty() ? "font" : var1;
   }

   public static synchronized void rebuild() {
      FONTS.clear();
      SHIFT.clear();
      Path var0 = folder();
      Path var1 = packDir();

      try {
         deleteTree(var1);
         Path var3 = var1.resolve("assets/lyricsnebula/font");
         Path var4 = var3.resolve("custom");
         Files.createDirectories(var4);
         Files.writeString(
            var1.resolve("pack.mcmeta"),
            "{\"pack\": {\"description\": \"LyricsNebula custom fonts\", \"min_format\": 75, \"max_format\": 999}}\n",
            StandardCharsets.UTF_8
         );

         List var2;
         try (Stream<Path> var5 = Files.list(var0)) {
            var2 = var5.filter(var0x -> var0x.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".ttf"))
               .sorted(Comparator.comparing(var0x -> var0x.getFileName().toString().toLowerCase(Locale.ROOT)))
               .toList();
         }

         Iterator var26 = var2.iterator();

         label68:
         while (true) {
            Path var6;
            String var7;
            float var8;
            String var9;
            while (true) {
               if (!var26.hasNext()) {
                  break label68;
               }

               var6 = (Path)var26.next();
               String var10 = var6.getFileName().toString();
               var9 = "custom_" + slug(var10);
               if (!SHIFT.containsKey(var9)) {
                  var8 = 0.35F;

                  try {
                     Font var11 = Font.createFont(0, var6.toFile()).deriveFont(16.0F);
                     var7 = var11.getFamily(Locale.ROOT);
                     String var12 = var11.getFontName(Locale.ROOT);
                     if (var12 != null && !var12.equals(var7) && var12.length() < 40) {
                        var7 = var12;
                     }

                     FontRenderContext var13 = new FontRenderContext(null, true, true);
                     Rectangle2D var14 = var11.createGlyphVector(var13, "H").getVisualBounds();
                     Rectangle2D var15 = var11.createGlyphVector(var13, "x").getVisualBounds();
                     double var16 = -var14.getY();
                     double var18 = -var15.getY();
                     if (var16 > 1.0 && var18 > 1.0) {
                        double var20 = 7.0 - (var16 + var18) / 4.0;
                        var8 = (float)((8.0 - var20) / 16.0);
                     }
                     break;
                  } catch (Throwable var24) {
                     LyricsNebula.LOG.warn("Skipping font {} (not a TrueType font?)", var10);
                  }
               }
            }

            Files.copy(var6, var4.resolve(var9 + ".ttf"));
            Files.writeString(
               var3.resolve(var9 + ".json"),
               "{\"providers\": [\n  {\"type\": \"ttf\", \"file\": \"lyricsnebula:custom/%s.ttf\", \"size\": 16.0, \"oversample\": 2.0, \"shift\": [0.0, 0.0]},\n  {\"type\": \"reference\", \"id\": \"minecraft:include/default\"},\n  {\"type\": \"reference\", \"id\": \"minecraft:include/unifont\"}\n]}\n"
                  .formatted(var9),
               StandardCharsets.UTF_8
            );
            FONTS.add(new Fonts.LyricFont(var9, var7));
            SHIFT.put(var9, Math.max(0.1F, Math.min(0.6F, var8)));
         }
      } catch (Throwable var25) {
         LyricsNebula.LOG.warn("Could not build the custom font pack", var25);
      }

      Fonts.clearCaches();
   }

   private static void deleteTree(Path var0) throws IOException {
      if (Files.exists(var0)) {
         try (Stream<Path> var1 = Files.walk(var0)) {
            for (Path var3 : var1.sorted(Comparator.reverseOrder()).toList()) {
               Files.deleteIfExists(var3);
            }
         }
      }
   }

   public static class_3285 source() {
      return var0 -> {
         rebuild();
         class_9224 var1 = new class_9224("lyricsnebula_fonts", class_2561.method_43470("LyricsNebula fonts"), class_5352.field_25348, Optional.empty());
         class_3288 var2 = class_3288.method_45275(var1, new class_8619(packDir()), class_3264.field_14188, new class_9225(true, class_3289.field_14280, false));
         if (var2 != null) {
            var0.accept(var2);
         }
      };
   }
}
