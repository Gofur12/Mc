package dev.nebulamusicmusic.media;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SongMatchScorer {
   private static final Pattern BRACKET_FILLER_PATTERN = Pattern.compile("(?i)\\([^)]*(feat|ft|remaster|official|audio|video|lyrics|lirik)[^)]*\\)");
   private static final Pattern DOTTED_ACRONYM_PATTERN = Pattern.compile("(?<![\\p{L}\\p{N}])(?:[\\p{L}\\p{N}]\\.){1,}[\\p{L}\\p{N}]\\.?");
   private static final Pattern APOSTROPHE_PATTERN = Pattern.compile("['’`]");
   private static final Pattern NON_ALNUM_SPACE_PATTERN = Pattern.compile("[^\\p{L}\\p{N}\\s]");
   private static final Pattern MULTI_SPACE_PATTERN = Pattern.compile("\\s+");
   private static final Pattern KEYWORD_SEP_PATTERN = Pattern.compile("[-_/]+");
   private static final Set<String> GENERIC_QUERY_NOISE = Set.of(
      "official", "audio", "video", "mv", "lyrics", "lyric", "lirik", "visualizer", "visualiser", "hd", "hq", "4k", "1080p", "song", "lagu", "full"
   );
   private static final Set<String> STOPWORD_TOKENS = Set.of(
      "the", "a", "an", "of", "in", "on", "to", "for", "and", "or", "by", "feat", "ft", "vs", "dan", "yang", "di", "ke"
   );
   public static final int DERIVATIVE_PENALTY = 1000;
   public static final int EXTRA_VERSION_PENALTY = 350;
   public static final int REQUESTED_VERSION_BONUS = 35;
   private static final SongMatchScorer.KeywordFamily[] DERIVATIVE_FAMILIES = new SongMatchScorer.KeywordFamily[]{
      new SongMatchScorer.KeywordFamily("lullaby", true, "lullaby", "lullabies"),
      new SongMatchScorer.KeywordFamily("acoustic", true, "acustico", "acoustic", "akustik"),
      new SongMatchScorer.KeywordFamily("cover", false, "cover", "covers", "cover by"),
      new SongMatchScorer.KeywordFamily("karaoke", true, "karaoke", "minus one"),
      new SongMatchScorer.KeywordFamily("instrumental", true, "instrumental", "instrumen", "off vocal"),
      new SongMatchScorer.KeywordFamily("music box", true, "music box", "musicbox"),
      new SongMatchScorer.KeywordFamily("8-bit", true, "8-bit", "8 bit", "8bit", "16-bit", "16 bit", "16bit"),
      new SongMatchScorer.KeywordFamily("slowed", true, "slowed", "slow down"),
      new SongMatchScorer.KeywordFamily("reverb", true, "reverb", "reverbed"),
      new SongMatchScorer.KeywordFamily("nightcore", true, "nightcore"),
      new SongMatchScorer.KeywordFamily("speed up", true, "speed up", "sped up", "speedup", "spedup"),
      new SongMatchScorer.KeywordFamily("remix", true, "remix", "remixes", "rmx"),
      new SongMatchScorer.KeywordFamily("live", false, "live"),
      new SongMatchScorer.KeywordFamily("tribute", true, "tribute"),
      new SongMatchScorer.KeywordFamily("piano version", true, "piano version", "piano cover"),
      new SongMatchScorer.KeywordFamily("guitar version", true, "guitar version", "gitar version", "guitar cover"),
      new SongMatchScorer.KeywordFamily("dj", false, "dj"),
      new SongMatchScorer.KeywordFamily("flip", false, "flip"),
      new SongMatchScorer.KeywordFamily("remake", true, "remake", "re make"),
      new SongMatchScorer.KeywordFamily("extended", true, "extended")
   };
   private static final String[] EXTRA_ALT_KEYWORDS = new String[]{
      "ringtone",
      "8d",
      "8 d",
      "432hz",
      "pop punk",
      "rock version",
      "ska version",
      "reggae",
      "amapiano",
      "jersey club",
      "fingerstyle",
      "koplo",
      "dangdut",
      "lofi",
      "lo fi",
      "mashup",
      "bootleg",
      "rework",
      "bass boosted",
      "edit",
      "vip",
      "1 hour",
      "loop"
   };

   private SongMatchScorer() {
   }

   public static String normalizeWords(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = BRACKET_FILLER_PATTERN.matcher(var0).replaceAll(" ");
         var1 = TitleCleaner.fold(var1);
         var1 = collapseDottedAcronyms(var1);
         var1 = APOSTROPHE_PATTERN.matcher(var1).replaceAll("");
         var1 = NON_ALNUM_SPACE_PATTERN.matcher(var1).replaceAll(" ");
         return MULTI_SPACE_PATTERN.matcher(var1).replaceAll(" ").trim();
      } else {
         return "";
      }
   }

   private static String collapseDottedAcronyms(String var0) {
      if (var0 != null && var0.indexOf(46) >= 0) {
         Matcher var1 = DOTTED_ACRONYM_PATTERN.matcher(var0);
         if (!var1.find()) {
            return var0;
         }

         StringBuilder var2 = new StringBuilder(var0.length());
         int var3 = 0;

         do {
            var2.append(var0, var3, var1.start());
            var2.append(var1.group().replace(".", ""));
            var3 = var1.end();
         } while (var1.find());

         var2.append(var0, var3, var0.length());
         return var2.toString();
      } else {
         return var0 == null ? "" : var0;
      }
   }

   public static String normalizeKeywordText(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = TitleCleaner.fold(var0);
         var1 = collapseDottedAcronyms(var1);
         var1 = KEYWORD_SEP_PATTERN.matcher(var1).replaceAll(" ");
         var1 = APOSTROPHE_PATTERN.matcher(var1).replaceAll("");
         return MULTI_SPACE_PATTERN.matcher(var1).replaceAll(" ").trim();
      } else {
         return "";
      }
   }

   public static boolean containsKeywordToken(String var0, String var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null && !var1.isEmpty()) {
         int var2 = 0;
         int var3 = var1.length();
         int var4 = var0.length();

         while ((var2 = var0.indexOf(var1, var2)) >= 0) {
            boolean var5 = var2 == 0 || !Character.isLetterOrDigit(var0.charAt(var2 - 1));
            int var6 = var2 + var3;
            boolean var7 = var6 >= var4 || !Character.isLetterOrDigit(var0.charAt(var6));
            if (var5 && var7) {
               return true;
            }

            var2 += var3;
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean matchesFamily(String var0, SongMatchScorer.KeywordFamily var1) {
      if (var0 != null && !var0.isEmpty()) {
         for (String var5 : var1.aliases) {
            String var6 = normalizeKeywordText(var5);
            if (!var6.isEmpty() && containsKeywordToken(var0, var6)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static String buildAllowedContextText(String var0, String var1, String var2) {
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

      return normalizeKeywordText(var3.toString());
   }

   public static int countUnrequestedDerivativePenalties(String var0, String var1, String var2, String var3, String var4) {
      String var5 = buildAllowedContextText(var0, var1, var2);
      String var6 = normalizeKeywordText(var3);
      String var7 = normalizeKeywordText(var4);
      int var8 = 0;

      for (SongMatchScorer.KeywordFamily var12 : DERIVATIVE_FAMILIES) {
         boolean var13 = matchesFamily(var6, var12);
         boolean var14 = var12.checkArtist && matchesFamily(var7, var12);
         if ((var13 || var14) && !matchesFamily(var5, var12)) {
            var8++;
         }
      }

      return var8;
   }

   public static int countMatchedRequestedDerivatives(String var0, String var1, String var2, String var3, String var4) {
      String var5 = buildAllowedContextText(var0, var1, var2);
      if (var5.isEmpty()) {
         return 0;
      }

      String var6 = normalizeKeywordText((var3 == null ? "" : var3) + " " + (var4 == null ? "" : var4));
      int var7 = 0;

      for (SongMatchScorer.KeywordFamily var11 : DERIVATIVE_FAMILIES) {
         if (matchesFamily(var5, var11) && matchesFamily(var6, var11)) {
            var7++;
         }
      }

      return var7;
   }

   public static boolean hasDisallowedDerivative(String var0, String var1, String var2, String var3, String var4) {
      return countUnrequestedDerivativePenalties(var0, var1, var2, var3, var4) > 0;
   }

   public static boolean hasAnyUnrequestedExtraAlt(String var0, String var1, String var2, String var3, String var4) {
      String var5 = buildAllowedContextText(var0, var1, var2);
      String var6 = normalizeKeywordText(var3);

      for (String var10 : EXTRA_ALT_KEYWORDS) {
         if (containsKeywordToken(var6, var10) && !containsKeywordToken(var5, var10)) {
            return true;
         }
      }

      return false;
   }

   private static List<String> splitTokens(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String[] var1 = var0.split("\\s+");
         ArrayList var2 = new ArrayList(var1.length);

         for (String var6 : var1) {
            if (!var6.isEmpty()) {
               var2.add(var6);
            }
         }

         return var2;
      } else {
         return List.of();
      }
   }

   private static List<String> extractQueryContentTokens(String var0) {
      List<String> var1 = splitTokens(var0);
      if (var1.isEmpty()) {
         return List.of();
      }

      ArrayList var2 = new ArrayList(var1.size());

      for (String var4 : var1) {
         if (!GENERIC_QUERY_NOISE.contains(var4)) {
            var2.add(var4);
         }
      }

      return var2.isEmpty() ? var1 : var2;
   }

   private static Set<String> buildAdjacentPairSet(List<String> var0) {
      HashSet var1 = new HashSet();

      for (int var2 = 0; var2 + 1 < var0.size(); var2++) {
         var1.add((String)var0.get(var2) + (String)var0.get(var2 + 1));
      }

      return var1;
   }

   private static boolean tokenMatchesCandidate(String var0, String var1, List<String> var2, Set<String> var3, Set<String> var4, String var5) {
      if (var3.contains(var0)) {
         return true;
      }

      if (var4.contains(var0)) {
         return true;
      }

      if (var0.length() >= 3 && var5.contains(var0)) {
         return true;
      }

      if (var1 != null && var5.contains(var0 + var1)) {
         return true;
      }

      if (var0.length() >= 5) {
         for (String var7 : var2) {
            if (var7.length() >= 4 && Math.abs(var7.length() - var0.length()) <= 1 && isWithinOneEdit(var0, var7)) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean isWithinOneEdit(String var0, String var1) {
      int var2 = var0.length();
      int var3 = var1.length();
      if (Math.abs(var2 - var3) > 1) {
         return false;
      }

      int var4 = 0;
      int var5 = 0;
      boolean var6 = false;

      while (var4 < var2 && var5 < var3) {
         if (var0.charAt(var4) == var1.charAt(var5)) {
            var4++;
            var5++;
         } else {
            if (var6) {
               return false;
            }

            var6 = true;
            if (var2 > var3) {
               var4++;
            } else if (var3 > var2) {
               var5++;
            } else {
               var4++;
               var5++;
            }
         }
      }

      return true;
   }

   public static boolean passesQueryRelevance(String var0, String var1, String var2) {
      String var3 = normalizeWords(var0);
      if (var3.isEmpty()) {
         return false;
      }

      String var4 = normalizeWords(var1);
      if (var4.isEmpty()) {
         return false;
      }

      String var5 = normalizeWords(var2);
      List var6 = splitTokens(var4);
      List var7 = splitTokens(var5);
      ArrayList var8 = new ArrayList(var6.size() + var7.size());
      var8.addAll(var6);
      var8.addAll(var7);
      HashSet var9 = new HashSet(var6);
      Set var10 = buildAdjacentPairSet(var6);
      String var11 = var4.replace(" ", "");
      HashSet var12 = new HashSet(var8);
      Set var13 = buildAdjacentPairSet(var8);
      String var14 = (var4 + " " + var5).replace(" ", "");
      List var15 = extractQueryContentTokens(var3);
      if (var15.isEmpty()) {
         return false;
      }

      ArrayList var16 = new ArrayList(new LinkedHashSet(var15));
      int var17 = var16.size();
      int var18 = 0;
      int var19 = 0;
      int var20 = 0;
      int var21 = 0;
      int var22 = 0;

      for (int var23 = 0; var23 < var17; var23++) {
         String var24 = (String)var16.get(var23);
         String var25 = var23 + 1 < var17 ? (String)var16.get(var23 + 1) : null;
         boolean var26 = tokenMatchesCandidate(var24, var25, var6, var9, var10, var11);
         boolean var27 = var26 || tokenMatchesCandidate(var24, var25, var8, var12, var13, var14);
         boolean var28 = STOPWORD_TOKENS.contains(var24);
         if (!var28) {
            var20++;
            if (var27) {
               var21++;
            }

            if (var26) {
               var22++;
            }
         }

         if (var27) {
            var18++;
         }

         if (var26) {
            var19++;
         }
      }

      if (var18 == 0) {
         return false;
      }

      if (var20 > 0 && var21 == 0) {
         return false;
      }

      int var34 = var20 > 0 ? var20 : var17;
      int var35 = var20 > 0 ? var21 : var18;
      byte var36 = (byte)(var20 > 0 ? var22 : var19);
      int var37;
      if (var34 == 1) {
         var37 = 1;
      } else if (var34 == 2) {
         var37 = 2;
      } else if (var34 == 3) {
         var37 = 2;
      } else {
         var37 = Math.max(2, (int)Math.ceil(var34 * 0.6));
      }

      if (var35 < var37) {
         return false;
      }

      if (var36 == 0) {
         ArrayList var38 = new ArrayList();
         HashSet var39 = new HashSet(var7);
         Set var29 = buildAdjacentPairSet(var7);
         String var30 = var5.replace(" ", "");

         for (int var31 = 0; var31 < var17; var31++) {
            String var32 = (String)var16.get(var31);
            if (!STOPWORD_TOKENS.contains(var32)) {
               String var33 = var31 + 1 < var17 ? (String)var16.get(var31 + 1) : null;
               if (tokenMatchesCandidate(var32, var33, var7, var39, var29, var30)) {
                  var38.add(var32);
               }
            }
         }

         if (var38.size() < var34) {
            return false;
         }
      }

      return true;
   }

   public static boolean passesProviderRelevance(String var0, String var1, String var2, String var3, String var4) {
      String var5 = normalizeWords(var3);
      if (var5.isEmpty()) {
         return false;
      }

      String var6 = normalizeWords(var4);
      String var7 = normalizeWords(var0);
      String var8 = var1 == null ? "" : var1.replaceAll("(?i)(?:official|vevo|topic|channel)", " ");
      String var9 = normalizeWords(var8);
      if (!var7.isEmpty()) {
         List var10 = extractQueryContentTokens(var7);
         if (!var10.isEmpty()) {
            List var11 = splitTokens(var5);
            HashSet var12 = new HashSet(var11);
            Set var13 = buildAdjacentPairSet(var11);
            String var14 = var5.replace(" ", "");
            int var15 = 0;
            int var16 = 0;

            for (int var17 = 0; var17 < var10.size(); var17++) {
               String var18 = (String)var10.get(var17);
               if (!STOPWORD_TOKENS.contains(var18) || var10.size() <= 1) {
                  var16++;
                  String var19 = var17 + 1 < var10.size() ? (String)var10.get(var17 + 1) : null;
                  if (tokenMatchesCandidate(var18, var19, var11, var12, var13, var14)) {
                     var15++;
                  }
               }
            }

            if (var16 > 0) {
               int var27 = var16 <= 2 ? var16 : Math.max(2, (int)Math.ceil(var16 * 0.6));
               if (var15 < var27 && !var5.contains(var7) && !var7.contains(var5)) {
                  return false;
               }
            }
         }
      } else if (var2 != null && !var2.isBlank()) {
         return passesQueryRelevance(var2, var3, var4);
      }

      if (var2 != null && !var2.isBlank() && var9.isEmpty()) {
         return passesQueryRelevance(var2, var3, var4);
      }

      if (!var9.isEmpty() && !var6.isEmpty()) {
         List var20 = extractQueryContentTokens(var9);
         if (!var20.isEmpty()) {
            List var21 = splitTokens((var6 + " " + var5).trim());
            HashSet var22 = new HashSet(var21);
            Set var23 = buildAdjacentPairSet(var21);
            String var24 = (var6 + " " + var5).replace(" ", "");
            int var25 = 0;

            for (int var26 = 0; var26 < var20.size(); var26++) {
               String var28 = (String)var20.get(var26);
               String var29 = var26 + 1 < var20.size() ? (String)var20.get(var26 + 1) : null;
               if (tokenMatchesCandidate(var28, var29, var21, var22, var23, var24)) {
                  var25++;
               }
            }

            if (var25 == 0 && var7.split("\\s+").length <= 1) {
               return false;
            }
         }
      }

      return true;
   }

   public static int tokenOverlap(String var0, String var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null && !var1.isEmpty()) {
         List var2 = splitTokens(var0);
         List var3 = splitTokens(var1);
         if (!var2.isEmpty() && !var3.isEmpty()) {
            HashSet var4 = new HashSet(var3);
            Set var5 = buildAdjacentPairSet(var3);
            String var6 = var1.replace(" ", "");
            HashSet var7 = new HashSet();
            int var8 = 0;

            for (int var9 = 0; var9 < var2.size(); var9++) {
               String var10 = (String)var2.get(var9);
               if ((var10.length() >= 2 || var2.size() <= 1) && var7.add(var10)) {
                  String var11 = var9 + 1 < var2.size() ? (String)var2.get(var9 + 1) : null;
                  if (tokenMatchesCandidate(var10, var11, var3, var4, var5, var6)) {
                     var8++;
                  }
               }
            }

            return var8;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public static int scoreMatch(String var0, String var1, String var2, String var3, String var4) {
      String var5 = normalizeWords(var0);
      String var6 = normalizeWords(var1);
      String var7 = normalizeWords(var2);
      String var8 = normalizeWords(var3);
      if (var7.isEmpty()) {
         return -1000;
      }

      if (!passesProviderRelevance(var0, var1, var4, var2, var3)) {
         return -1000;
      }

      int var9 = 0;
      if (!var5.isEmpty()) {
         if (var7.equals(var5)) {
            var9 += 65;
         } else if (!var7.contains(var5) && !var5.contains(var7)) {
            int var10 = tokenOverlap(var5, var7);
            if (var10 == 0) {
               return -1000;
            }

            var9 += var10 * 20;
         } else {
            var9 += 42;
         }
      } else if (var4 != null && !var4.isBlank()) {
         String var12 = normalizeWords(var4);
         int var11 = tokenOverlap(var12, (var7 + " " + var8).trim());
         if (var11 == 0) {
            return -1000;
         }

         var9 += var11 * 18;
      }

      if (!var6.isEmpty()) {
         if (var8.equals(var6)) {
            var9 += 50;
         } else if (var8.isEmpty() || !var8.contains(var6) && !var6.contains(var8)) {
            var9 += tokenOverlap(var6, (var8 + " " + var7).trim()) * 20;
         } else {
            var9 += 42;
         }
      }

      int var13 = countUnrequestedDerivativePenalties(var0, var1, var4, var2, var3);
      if (var13 > 0) {
         var9 -= var13 * 1000;
      }

      if (hasAnyUnrequestedExtraAlt(var0, var1, var4, var2, var3)) {
         var9 -= 350;
      }

      int var14 = countMatchedRequestedDerivatives(var0, var1, var4, var2, var3);
      if (var14 > 0) {
         var9 += var14 * 35;
      }

      return var9;
   }

   public static SongMatchScorer.CandidateScore scoreCatalogCandidate(String var0, String var1, String var2, int var3, long var4) {
      if (!passesQueryRelevance(var0, var1, var2)) {
         return new SongMatchScorer.CandidateScore(-1000, 0, 0, false, true);
      }

      String var6 = normalizeWords(var0);
      String var7 = normalizeWords(var1);
      String var8 = normalizeWords(var2);
      String var9 = (var7 + " " + var8).trim();
      ArrayList var10 = new ArrayList<>(new LinkedHashSet<>(extractQueryContentTokens(var6)));
      List var11 = splitTokens(var7);
      HashSet var12 = new HashSet(var11);
      Set var13 = buildAdjacentPairSet(var11);
      String var14 = var7.replace(" ", "");
      List var15 = splitTokens(var9);
      HashSet var16 = new HashSet(var15);
      Set var17 = buildAdjacentPairSet(var15);
      String var18 = var9.replace(" ", "");
      int var19 = 0;
      int var20 = 0;

      for (int var21 = 0; var21 < var10.size(); var21++) {
         String var22 = (String)var10.get(var21);
         String var23 = var21 + 1 < var10.size() ? (String)var10.get(var21 + 1) : null;
         if (tokenMatchesCandidate(var22, var23, var11, var12, var13, var14)) {
            var20++;
            var19++;
         } else if (tokenMatchesCandidate(var22, var23, var15, var16, var17, var18)) {
            var19++;
         }
      }

      int var26 = 40;
      var26 += var19 * 22;
      var26 += var20 * 14;
      if (var7.equals(var6) || var9.equals(var6)) {
         var26 += 65;
      } else if (!var6.isEmpty() && var9.contains(var6)) {
         var26 += 32;
      }

      var26 += var3;
      if (var4 > 0L && var4 < 35000L) {
         var26 -= 45;
      }

      int var30 = countUnrequestedDerivativePenalties(var0, "", var0, var1, var2);
      boolean var31 = hasAnyUnrequestedExtraAlt(var0, "", var0, var1, var2);
      boolean var24 = var30 > 0 || var31;
      if (var30 > 0) {
         var26 -= var30 * 1000;
      }

      if (var31) {
         var26 -= 350;
      }

      int var25 = countMatchedRequestedDerivatives(var0, "", var0, var1, var2);
      if (var25 > 0) {
         var26 += var25 * 35;
      }

      return new SongMatchScorer.CandidateScore(var26, var19, var10.size(), true, var24);
   }

   public static final class CandidateScore {
      public final int score;
      public final int matchedTokens;
      public final int totalTokens;
      public final boolean relevant;
      public final boolean penalized;

      public CandidateScore(int var1, int var2, int var3, boolean var4, boolean var5) {
         this.score = var1;
         this.matchedTokens = var2;
         this.totalTokens = var3;
         this.relevant = var4;
         this.penalized = var5;
      }
   }

   private record KeywordFamily(String canonical, boolean checkArtist, String... aliases) {
   }
}
