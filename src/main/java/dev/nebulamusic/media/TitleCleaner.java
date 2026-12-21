package dev.nebulamusicmusic.media;

import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class TitleCleaner {
   private static final Pattern BRACKETS = Pattern.compile("\\s*[\\(\\[\\{【][^\\)\\]\\}】]*[\\)\\]\\}】]");
   private static final Pattern NOISE = Pattern.compile(
      "(?i)\\b(official\\s*(music\\s*)?(video|audio|mv|lyric(s)?\\s*video|visuali[sz]er)|official\\s*mv|music\\s*video|lyrics?\\s*video|lirik(\\s*lagu)?|terjemahan|sub\\s*indo|color\\s*coded|live\\s*(performance|session|at)?|acoustic\\s*(version)?|karaoke|minus\\s*one|lyrics?|audio|video\\s*clip|clip\\s*officiel|hd|hq|4k|1080p|mv|pv|remaster(ed)?(\\s*\\d{4})?|sped\\s*up|slowed(\\s*\\+?\\s*reverb)?|nightcore|8d\\s*audio|extended|radio\\s*edit|bass\\s*boosted|full\\s*album)\\b"
   );
   private static final Pattern FEAT = Pattern.compile("(?i)\\s*[\\(\\[]?\\s*\\b(feat\\.?|ft\\.?|featuring|with)\\s+[^\\)\\]\\-]*[\\)\\]]?");
   public static final String GENRE_ALL = "All";
   public static final String GENRE_GENERAL = "General";
   public static final String[] GENRES = new String[]{
      "Pop", "Chill / Lofi", "Phonk", "EDM / Electronic", "Anime / OST", "Rock / Indie", "Hip-Hop", "Remix / Sped-Up", "General"
   };
   public static final String[] GENRE_FILTER_CHIPS = new String[]{"All", "Pop", "Chill / Lofi", "Phonk", "EDM", "Anime / OST", "Remix", "General"};
   public static final String[] GENRE_FILTER_SHORT_LABELS = new String[]{"All", "Pop", "Lofi", "Phonk", "EDM", "Anime", "Remix", "General"};
   private static final Pattern GENRE_REMIX_PAT = Pattern.compile(
      "(?i)(\\bsped\\s*[- ]?up\\b|\\bspeed\\s*up\\b|\\bslowed\\b|\\breverb\\b|\\bnightcore\\b|\\bremix\\b|\\bbootleg\\b|\\bvip\\s*mix\\b|\\bmashup\\b|\\b8d\\s*audio\\b|\\bdj\\s+)"
   );
   private static final Pattern GENRE_PHONK_PAT = Pattern.compile(
      "(?i)(\\bphonk\\b|\\bmontagem\\b|\\bautomotivo\\b|\\bkrush\\b|\\bkordhell\\b|\\bdvrst\\b|\\bplayaphonk\\b|\\bdrift\\s*phonk\\b|\\bfunk\\s*(do|de|da|universo)\\b)"
   );
   private static final Pattern GENRE_ANIME_PAT = Pattern.compile(
      "(?i)(\\banime\\b|\\bost\\b|\\bsoundtrack\\b|\\bopening\\b|\\bending\\b|\\bvocaloid\\b|\\bhatsune\\s*miku\\b|\\byoasobi\\b|\\baimer\\b|\\bkenshi\\s*yonezu\\b|\\bmrs\\.?\\s*green\\s*apple\\b|\\bcreepy\\s*nuts\\b|\\bradwimps\\b|\\bchainsaw\\s*man\\b|\\bjujutsu\\b|\\battack\\s*on\\s*titan\\b|\\bdemon\\s*slayer\\b|\\bgenshin\\b|\\bhonkai\\b|\\bnaruto\\b|\\bone\\s*piece\\b)"
   );
   private static final Pattern GENRE_LOFI_PAT = Pattern.compile(
      "(?i)(\\blofi\\b|\\blo-?fi\\b|\\bchill\\b|\\bstudy\\s*beats?\\b|\\bambient\\b|\\bsleep\\b|\\brelax\\b|\\blullaby\\b|\\bbossa\\b|\\bacoustic\\b|\\bjoji\\b|\\blaufey\\b|\\bkeshi\\b|\\bbeabadoobee\\b|\\bclairo\\b|\\bnujabes\\b)"
   );
   private static final Pattern GENRE_EDM_PAT = Pattern.compile(
      "(?i)(\\bedm\\b|\\belectronic\\b|\\belectro\\b|\\bdubstep\\b|\\bfuture\\s*bass\\b|\\bhouse\\b|\\btechno\\b|\\btrance\\b|\\bsynthwave\\b|\\bdrum\\s*and\\s*bass\\b|\\bdnb\\b|\\bncs\\b|\\bmonstercat\\b|\\balan\\s*walker\\b|\\bmarshmello\\b|\\bmartin\\s*garrix\\b|\\bavicii\\b|\\billenium\\b|\\bskrillex\\b|\\bthefatrat\\b)"
   );
   private static final Pattern GENRE_HIPHOP_PAT = Pattern.compile(
      "(?i)(\\bhip\\s*[- ]?hop\\b|\\brap\\b|\\btrap\\b|\\bfreestyle\\b|\\bdrill\\b|\\bcypher\\b|\\bkendrick\\b|\\bdrake\\b|\\btravis\\s*scott\\b|\\bkanye\\b|\\bplayboi\\s*carti\\b|\\bmetro\\s*boomin\\b|\\b21\\s*savage\\b|\\bj\\.?\\s*cole\\b|\\beminem\\b|\\brich\\s*brian\\b)"
   );
   private static final Pattern GENRE_ROCK_PAT = Pattern.compile(
      "(?i)(\\brock\\b|\\bindie\\b|\\bmetal\\b|\\bpunk\\b|\\bgrunge\\b|\\balternative\\b|\\barctic\\s*monkeys\\b|\\bradiohead\\b|\\bnirvana\\b|\\blinkin\\s*park\\b|\\bgreen\\s*day\\b|\\bneighbourhood\\b|\\btame\\s*impala\\b|\\bcoldplay\\b|\\bhindia\\b|\\bsheila\\s*on\\s*7\\b)"
   );
   private static final Pattern GENRE_POP_PAT = Pattern.compile(
      "(?i)(\\bpop\\b|\\bk-?pop\\b|\\bj-?pop\\b|\\btaylor\\s*swift\\b|\\bariana\\s*grande\\b|\\bbillie\\s*eilish\\b|\\bdua\\s*lipa\\b|\\bolivia\\s*rodrigo\\b|\\bbruno\\s*mars\\b|\\bjustin\\s*bieber\\b|\\bsabrina\\s*carpenter\\b|\\bbts\\b|\\bblackpink\\b|\\bnewjeans\\b|\\baespa\\b|\\bstray\\s*kids\\b|\\btwice\\b|\\bthe\\s*weeknd\\b|\\bsza\\b|\\btulus\\b|\\bmahalini\\b|\\btiara\\s*andini\\b|\\blyodra\\b|\\bpamungkas\\b|\\bbernadya\\b)"
   );

   private TitleCleaner() {
   }

   public static String normalizeGenreOrDefault(String var0) {
      if (var0 == null) {
         return "General";
      }

      String var1 = var0.trim();
      if (var1.isEmpty()) {
         return "General";
      }

      String var2 = var1.toLowerCase(Locale.ROOT);

      for (String var6 : GENRES) {
         if (var6.equalsIgnoreCase(var1)) {
            return var6;
         }
      }

      if (var2.equals("all") || var2.equals("general") || var2.equals("other") || var2.equals("misc")) {
         return "General";
      } else if (var2.contains("remix") || var2.contains("sped") || var2.contains("speed") || var2.contains("nightcore") || var2.contains("slowed")) {
         return "Remix / Sped-Up";
      } else if (var2.contains("phonk")) {
         return "Phonk";
      } else if (var2.contains("anime") || var2.contains("ost") || var2.contains("soundtrack")) {
         return "Anime / OST";
      } else if (var2.contains("lofi") || var2.contains("lo-fi") || var2.contains("chill") || var2.contains("ambient")) {
         return "Chill / Lofi";
      } else if (var2.contains("edm")
         || var2.contains("electronic")
         || var2.contains("house")
         || var2.contains("techno")
         || var2.contains("dubstep")
         || var2.contains("trance")) {
         return "EDM / Electronic";
      } else if (var2.contains("hip") || var2.contains("rap") || var2.contains("trap") || var2.contains("r&b")) {
         return "Hip-Hop";
      } else if (var2.contains("rock") || var2.contains("indie") || var2.contains("metal") || var2.contains("punk")) {
         return "Rock / Indie";
      } else {
         return var2.contains("pop") ? "Pop" : "General";
      }
   }

   public static String inferGenre(String var0, String var1, String var2) {
      StringBuilder var3 = new StringBuilder();
      if (var0 != null && !var0.isBlank()) {
         var3.append(var0).append(' ');
      }

      if (var1 != null && !var1.isBlank()) {
         var3.append(var1).append(' ');
      }

      if (var2 != null && !var2.isBlank()) {
         var3.append(var2);
      }

      String var4 = var3.toString().trim();
      if (var4.isEmpty()) {
         return "General";
      } else if (GENRE_PHONK_PAT.matcher(var4).find()) {
         return "Phonk";
      } else if (GENRE_REMIX_PAT.matcher(var4).find()) {
         return "Remix / Sped-Up";
      } else if (GENRE_ANIME_PAT.matcher(var4).find()) {
         return "Anime / OST";
      } else if (GENRE_LOFI_PAT.matcher(var4).find()) {
         return "Chill / Lofi";
      } else if (GENRE_EDM_PAT.matcher(var4).find()) {
         return "EDM / Electronic";
      } else if (GENRE_HIPHOP_PAT.matcher(var4).find()) {
         return "Hip-Hop";
      } else if (GENRE_ROCK_PAT.matcher(var4).find()) {
         return "Rock / Indie";
      } else {
         return GENRE_POP_PAT.matcher(var4).find() ? "Pop" : "General";
      }
   }

   public static boolean matchesGenreFilter(String var0, String var1) {
      if (var1 != null && !var1.isBlank() && !"All".equalsIgnoreCase(var1.trim())) {
         String var2 = normalizeGenreOrDefault(var0);
         String var3 = normalizeGenreOrDefault(var1);
         return var2.equalsIgnoreCase(var3);
      } else {
         return true;
      }
   }

   public static String shortGenreLabel(String var0) {
      String var1 = normalizeGenreOrDefault(var0);

      return switch (var1) {
         case "Chill / Lofi" -> "Lofi";
         case "EDM / Electronic" -> "EDM";
         case "Anime / OST" -> "Anime";
         case "Rock / Indie" -> "Rock";
         case "Remix / Sped-Up" -> "Remix";
         default -> var1;
      };
   }

   public static int genreIndex(String var0) {
      String var1 = normalizeGenreOrDefault(var0);

      for (int var2 = 0; var2 < GENRES.length; var2++) {
         if (GENRES[var2].equalsIgnoreCase(var1)) {
            return var2;
         }
      }

      return GENRES.length - 1;
   }

   public static String nextGenre(String var0) {
      int var1 = genreIndex(var0);
      return GENRES[(var1 + 1) % GENRES.length];
   }

   public static String prevGenre(String var0) {
      int var1 = genreIndex(var0);
      return GENRES[(var1 - 1 + GENRES.length) % GENRES.length];
   }

   public static String discoveryQueryForGenre(String var0) {
      if (var0 != null && !var0.isBlank() && !"All".equalsIgnoreCase(var0.trim())) {
         String var1 = normalizeGenreOrDefault(var0);

         return switch (var1) {
            case "Pop" -> "top pop hits";
            case "Chill / Lofi" -> "lofi chill beats";
            case "Phonk" -> "phonk drift";
            case "EDM / Electronic" -> "edm electronic hits";
            case "Anime / OST" -> "anime opening ost";
            case "Rock / Indie" -> "indie rock hits";
            case "Hip-Hop" -> "hip hop rap hits";
            case "Remix / Sped-Up" -> "sped up remix viral";
            default -> "trending music official audio";
         };
      } else {
         return "top hits official audio";
      }
   }

   public static int genreAccentColor(String var0) {
      String var1 = normalizeGenreOrDefault(var0);

      return switch (var1) {
         case "Pop" -> -13058568;
         case "Chill / Lofi" -> -13315175;
         case "Phonk" -> -770210;
         case "EDM / Electronic" -> -8286984;
         case "Anime / OST" -> -757066;
         case "Rock / Indie" -> -290244;
         case "Hip-Hop" -> -278748;
         case "Remix / Sped-Up" -> -4160260;
         default -> -7035976;
      };
   }

   public static String[] splitYoutube(String var0, String var1) {
      if (var0 == null) {
         return new String[]{var1 == null ? "" : var1.trim(), ""};
      }

      String var2 = var0.replaceFirst("^\\(\\d+\\)\\s*", "").trim();
      var2 = var2.replaceAll("(?i)\\s*[-–—|]\\s*youtube(\\s*music)?\\s*$", "").trim();
      String var3 = var1 == null ? "" : var1;
      var3 = var3.replaceAll("(?i)\\s*-\\s*topic$", "").replaceAll("(?i)vevo$", "").replaceAll("(?i)\\s*official(\\s*channel)?$", "").trim();

      for (String var7 : new String[]{" - ", " – ", " — ", " | "}) {
         int var8 = var2.indexOf(var7);
         if (var8 > 0) {
            String var9 = var2.substring(0, var8).trim();
            String var10 = var2.substring(var8 + var7.length()).trim();
            if (!var10.isEmpty()) {
               if (var7.equals(" | ")) {
                  return new String[]{var3, var9};
               }

               return new String[]{var9, var10};
            }
         }
      }

      return new String[]{var3, var2};
   }

   public static String clean(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = BRACKETS.matcher(var0).replaceAll(" ");
      var1 = NOISE.matcher(var1).replaceAll(" ");
      var1 = var1.replaceAll("\\s*\\|\\s*.*$", "");
      var1 = var1.replaceAll("\\s+[-–—]\\s*$", "");
      String var5;
      return (var5 = var1.replaceAll("\\s{2,}", " ").trim()).isEmpty() ? var0.trim() : var5;
   }

   public static String mainArtist(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.split("(?i)\\s*(,|&|;|\\bx\\b|\\bfeat\\.?|\\bft\\.?|\\bwith\\b|/)\\s*")[0];
      return var1.trim().isEmpty() ? var0.trim() : var1.trim();
   }

   public static String fold(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.toLowerCase(Locale.ROOT).replace('ı', 'i').replace("İ", "i");
      return Normalizer.normalize(var1, Form.NFD).replaceAll("\\p{M}+", "");
   }

   public static List<String[]> variants(String var0, String var1) {
      LinkedHashSet var5 = new LinkedHashSet();
      ArrayList var6 = new ArrayList();
      String var7 = var0 == null ? "" : var0;
      String var8 = var1 == null ? "" : var1;
      ArrayList<String[]> var9 = new ArrayList();
      var9.add(new String[]{var7, var8});
      var9.add(new String[]{var7, FEAT.matcher(var8).replaceAll(" ").trim()});
      var9.add(new String[]{var7, clean(var8)});
      var9.add(new String[]{mainArtist(var7), clean(FEAT.matcher(var8).replaceAll(" "))});
      if (!var8.contains(" - ") && !var8.contains(" – ") && !var8.contains(" — ") && !var8.contains(" | ")) {
         var9.add(new String[]{mainArtist(var7), clean(var8).replaceAll("\\s+-\\s+.*$", "")});
      } else {
         String[] var10 = splitYoutube(var8, var7);
         String var3 = var10[0];
         String var2 = var10[1];
         var9.add(new String[]{var3, var2});
         var9.add(new String[]{var3, clean(var2)});
         var9.add(new String[]{mainArtist(var3), clean(FEAT.matcher(var2).replaceAll(" "))});
      }

      String var4 = clean(FEAT.matcher(var8).replaceAll(" "));
      String var16 = Normalizer.normalize(var4.replace('ı', 'i').replace('İ', 'I'), Form.NFD).replaceAll("\\p{M}+", "");
      String var15 = Normalizer.normalize(mainArtist(var7).replace('ı', 'i').replace('İ', 'I'), Form.NFD).replaceAll("\\p{M}+", "");
      var9.add(new String[]{var15, var16});

      for (String[] var11 : var9) {
         String var13 = var11[0] == null ? "" : var11[0].trim();
         String var14 = var11[1] == null ? "" : var11[1].replaceAll("\\s{2,}", " ").trim();
         if (!var14.isEmpty() && var5.add((var13 + "|" + var14).toLowerCase(Locale.ROOT))) {
            var6.add(new String[]{var13, var14});
         }
      }

      return var6;
   }
}
