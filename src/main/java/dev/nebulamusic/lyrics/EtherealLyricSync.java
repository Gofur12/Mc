package dev.nebulamusicmusic.lyrics;

import java.util.ArrayList;
import java.util.List;

public final class EtherealLyricSync {
   public static final long INTERLUDE_DOTS_MIN_GAP_MS = 5200L;
   public static final long UNTIMED_INTERLUDE_MIN_GAP_MS = 10500L;
   public static final long INTRO_DOTS_MIN_MS = 2000L;

   private EtherealLyricSync() {
   }

   public static int indexAt(List<EtherealLyricSync.LyricLine> var0, long var1) {
      if (var0 != null && !var0.isEmpty()) {
         int var3 = 0;
         int var4 = var0.size() - 1;
         int var5 = -1;

         while (var3 <= var4) {
            int var6 = var3 + var4 >>> 1;
            if (((EtherealLyricSync.LyricLine)var0.get(var6)).timeMs() <= var1) {
               var5 = var6;
               var3 = var6 + 1;
            } else {
               var4 = var6 - 1;
            }
         }

         if (var5 < 0) {
            return -1;
         }

         EtherealLyricSync.LyricLine var17 = (EtherealLyricSync.LyricLine)var0.get(var5);
         if (var17.isBlank()) {
            return -1;
         }

         long var7 = var1 - var17.timeMs();
         long var9 = var5 + 1 < var0.size() ? ((EtherealLyricSync.LyricLine)var0.get(var5 + 1)).timeMs() : -1L;
         long var11 = var17.effectiveEndMs();
         if (var9 < 0L) {
            long var13 = var11 > var17.timeMs() ? var11 - var17.timeMs() + 900L : Math.max(5500L, Math.min(9000L, 2800L + var17.text().length() * 95L));
            if (var7 > var13) {
               return -1;
            }
         } else {
            long var18 = var9 - var17.timeMs();
            long var15 = var11 > var17.timeMs() ? var11 - var17.timeMs() + 700L : Math.max(5000L, Math.min(8500L, 2500L + var17.text().length() * 90L));
            if (var18 > 11000L && var7 > var15) {
               return -1;
            }
         }

         return var5;
      } else {
         return -1;
      }
   }

   public static EtherealLyricSync.SyncState resolveSyncState(List<EtherealLyricSync.LyricLine> var0, long var1) {
      if (var0 != null && !var0.isEmpty()) {
         long var3 = Math.max(0L, var1);
         int var5 = indexAt(var0, var3);
         int var6 = -1;
         long var7 = 0L;
         long var9 = -1L;
         boolean var11 = false;
         if (var5 < 0) {
            for (int var12 = 0; var12 < var0.size(); var12++) {
               EtherealLyricSync.LyricLine var13 = (EtherealLyricSync.LyricLine)var0.get(var12);
               if (!var13.isBlank() && var13.timeMs() > var3) {
                  var6 = var12;
                  var9 = var13.timeMs();
                  int var14 = findPrevNonBlank(var0, var12);
                  if (var14 < 0) {
                     var7 = 0L;
                     var11 = var9 >= 2000L;
                  } else {
                     EtherealLyricSync.LyricLine var15 = (EtherealLyricSync.LyricLine)var0.get(var14);
                     long var16 = var15.effectiveEndMs();
                     if (var16 > var15.timeMs()) {
                        long var18 = var9 - var16;
                        var7 = Math.min(var16 + 450L, var9 - 1000L);
                        var11 = var18 >= 5200L && var3 >= var7;
                     } else {
                        long var28 = var9 - var15.timeMs();
                        long var20 = var15.timeMs() + Math.max(4800L, Math.min(8200L, 2600L + var15.text().length() * 95L));
                        var7 = Math.min(var20, var9 - 1200L);
                        var11 = var28 >= 10500L && var3 >= var7;
                     }
                  }
                  break;
               }
            }
         } else {
            int var22 = findNextNonBlank(var0, var5);
            if (var22 >= 0) {
               EtherealLyricSync.LyricLine var24 = (EtherealLyricSync.LyricLine)var0.get(var5);
               EtherealLyricSync.LyricLine var25 = (EtherealLyricSync.LyricLine)var0.get(var22);
               long var26 = var24.effectiveEndMs();
               if (var26 > var24.timeMs()) {
                  long var17 = var25.timeMs() - var26;
                  long var19 = var26 + 450L;
                  if (var17 >= 5200L && var3 >= var19 && var3 < var25.timeMs()) {
                     var11 = true;
                     var6 = var22;
                     var7 = var19;
                     var9 = var25.timeMs();
                     var5 = -1;
                  }
               } else {
                  long var27 = var25.timeMs() - var24.timeMs();
                  long var29 = var24.timeMs() + Math.max(5200L, Math.min(8500L, 2800L + var24.text().length() * 95L));
                  if (var27 >= 10500L && var3 >= var29 + 400L && var3 < var25.timeMs()) {
                     var11 = true;
                     var6 = var22;
                     var7 = var29 + 400L;
                     var9 = var25.timeMs();
                     var5 = -1;
                  }
               }
            }
         }

         int var23 = var5 >= 0 ? var5 : var6;
         return new EtherealLyricSync.SyncState(var5, var23, var11, var6, var7, var9);
      } else {
         return new EtherealLyricSync.SyncState(-1, -1, false, -1, 0L, -1L);
      }
   }

   public static EtherealLyricSync.WordTimeline buildTimeline(EtherealLyricSync.LyricLine var0, long var1) {
      if (var0 != null && !var0.isBlank()) {
         String var3 = normalizeSpaces(var0.text());
         long var4 = var0.endMs() > var0.timeMs() ? var0.endMs() : var1;
         return var0.hasWordTiming() ? fromTimedWords(var0.words(), var3, var4, var1) : estimateWordTimeline(var3, var0.timeMs(), var4);
      } else {
         return new EtherealLyricSync.WordTimeline("", new int[0], new int[0], new long[0], new long[0]);
      }
   }

   private static EtherealLyricSync.WordTimeline fromTimedWords(List<EtherealLyricSync.TimedWord> var0, String var1, long var2, long var4) {
      int var6 = var0.size();
      int[] var7 = new int[var6];
      int[] var8 = new int[var6];
      boolean var10 = false;
      if (var1 != null && !var1.isEmpty()) {
         int var11 = 0;
         var10 = true;

         for (int var12 = 0; var12 < var6; var12++) {
            String var13 = normalizeSpaces(((EtherealLyricSync.TimedWord)var0.get(var12)).text());
            if (var13.isEmpty()) {
               var7[var12] = var11;
               var8[var12] = var11;
            } else {
               int var14 = var1.indexOf(var13, var11);
               if (var14 < 0) {
                  var14 = indexOfIgnoreCase(var1, var13, var11);
               }

               if (var14 < 0) {
                  var10 = false;
                  break;
               }

               var7[var12] = var14;
               var8[var12] = var14 + var13.length();
               var11 = var8[var12];
            }
         }
      }

      String var9;
      if (var10) {
         var9 = var1;
      } else {
         StringBuilder var25 = new StringBuilder();
         boolean var27 = false;

         for (int var29 = 0; var29 < var6; var29++) {
            String var32 = normalizeSpaces(((EtherealLyricSync.TimedWord)var0.get(var29)).text());
            boolean var15 = !var32.isEmpty() && isCjkOrKanaCodePoint(var32.codePointAt(0));
            if (var29 > 0 && (!var27 || !var15)) {
               var25.append(' ');
            }

            var7[var29] = var25.length();
            var25.append(var32);
            var8[var29] = var25.length();
            var27 = !var32.isEmpty() && isCjkOrKanaCodePoint(var32.codePointBefore(var32.length()));
         }

         var9 = var25.toString();
      }

      long[] var26 = new long[var6];
      long[] var28 = new long[var6];

      for (int var30 = 0; var30 < var6; var30++) {
         long var33 = ((EtherealLyricSync.TimedWord)var0.get(var30)).startMs();
         var26[var30] = var30 > 0 && var33 < var26[var30 - 1] ? var26[var30 - 1] : var33;
      }

      long var31 = var2 > var26[var6 - 1] ? var2 : (var4 > var26[var6 - 1] ? var4 - 60L : var26[var6 - 1] + 1400L);
      int var34 = 0;

      while (var34 < var6) {
         int var16 = var34 + 1;

         while (var16 < var6 && var26[var16] == var26[var34]) {
            var16++;
         }

         if (var16 - var34 > 1) {
            long var17 = var16 < var6 ? var26[var16] : Math.max(var31, var26[var34] + (var16 - var34) * 140L);
            long var19 = Math.max((var16 - var34) * 40L, var17 - var26[var34]);

            for (int var21 = var34; var21 < var16; var21++) {
               var26[var21] = var26[var34] + var19 * (var21 - var34) / (var16 - var34);
            }
         }

         var34 = var16;
      }

      for (int var35 = 0; var35 < var6; var35++) {
         long var36 = ((EtherealLyricSync.TimedWord)var0.get(var35)).endMs();
         long var37 = var35 + 1 < var6 ? var26[var35 + 1] : var31;
         long var39;
         if (var36 > var26[var35]) {
            var39 = var35 + 1 < var6 ? Math.min(var36, var37) : var36;
            var39 = Math.min(var39, var26[var35] + 6000L);
         } else {
            var39 = var35 + 1 < var6 ? var37 : Math.min(var31, var26[var35] + 2200L);
            var39 = Math.min(var39, var26[var35] + 3800L);
         }

         if (var35 + 1 < var6) {
            long var23 = Math.min(var37, var26[var35] + 80L);
            var28[var35] = Math.min(var37, Math.max(var23, var39));
         } else {
            var28[var35] = Math.max(var26[var35] + 80L, var39);
         }
      }

      return new EtherealLyricSync.WordTimeline(var9, var7, var8, var26, var28);
   }

   private static EtherealLyricSync.WordTimeline estimateWordTimeline(String var0, long var1, long var3) {
      List var5 = tokenizeLine(var0);
      int var6 = var5.size();
      int[] var7 = new int[var6];
      int[] var8 = new int[var6];
      long[] var9 = new long[var6];
      long[] var10 = new long[var6];
      if (var6 == 0) {
         return new EtherealLyricSync.WordTimeline(var0, var7, var8, var9, var10);
      }

      double var11 = 0.0;
      double[] var13 = new double[var6];

      for (int var14 = 0; var14 < var6; var14++) {
         var7[var14] = ((int[])var5.get(var14))[0];
         var8[var14] = ((int[])var5.get(var14))[1];
         var13[var14] = Math.max(1.0, var8[var14] - var7[var14]);
         var11 += var13[var14];
      }

      long var21;
      if (var3 > var1) {
         var21 = Math.max(400L, Math.min(var3 - var1 - 60L, Math.max(2200L, var0.length() * 95L)));
      } else {
         var21 = Math.max(1800L, Math.min(6000L, var0.length() * 95L));
      }

      double var16 = 0.0;

      for (int var18 = 0; var18 < var6; var18++) {
         var9[var18] = var1 + Math.round(var16 / var11 * var21);
         var16 += var13[var18];
         long var19 = var1 + Math.round(var16 / var11 * var21);
         var10[var18] = Math.max(var9[var18] + 40L, var19);
      }

      return new EtherealLyricSync.WordTimeline(var0, var7, var8, var9, var10);
   }

   public static List<String> splitSyncTokens(String var0, EtherealLyricSync.WordTimeline var1, int var2) {
      ArrayList var3 = new ArrayList();
      if (var0 != null && !var0.isEmpty()) {
         if (!containsCjkOrKana(var0)) {
            int var11 = var0.length();
            int var12 = 0;

            while (var12 < var11) {
               if (Character.isWhitespace(var0.charAt(var12))) {
                  var3.add(var0.substring(var12, var12 + 1));
                  var12++;
               } else {
                  int var14 = var12 + 1;

                  while (var14 < var11 && !Character.isWhitespace(var0.charAt(var14))) {
                     var14++;
                  }

                  var3.add(var0.substring(var12, var14));
                  var12 = var14;
               }
            }

            return var3;
         } else {
            int var4 = var0.length();
            int var5 = var2 + var4;
            if (var1 != null && var1.count > 0) {
               boolean[] var6 = new boolean[var4 + 1];
               var6[0] = true;
               var6[var4] = true;

               for (int var7 = 0; var7 < var1.count; var7++) {
                  int var8 = var1.from[var7];
                  int var9 = var1.to[var7];
                  if (var9 > var2 && var8 < var5) {
                     if (var8 > var2 && var8 < var5) {
                        var6[var8 - var2] = true;
                     }

                     if (var9 > var2 && var9 < var5) {
                        var6[var9 - var2] = true;
                     }
                  }
               }

               for (int var15 = 0; var15 < var4; var15++) {
                  if (Character.isWhitespace(var0.charAt(var15))) {
                     var6[var15] = true;
                     var6[var15 + 1] = true;
                  }
               }

               int var16 = 0;

               for (int var18 = 1; var18 <= var4; var18++) {
                  if (var6[var18]) {
                     var3.add(var0.substring(var16, var18));
                     var16 = var18;
                  }
               }

               if (!var3.isEmpty()) {
                  return var3;
               }
            }

            int var13 = 0;

            while (var13 < var4) {
               int var17 = var0.codePointAt(var13);
               int var19 = Character.charCount(var17);
               if (!Character.isWhitespace(var17) && !isCjkOrKanaCodePoint(var17)) {
                  int var20 = var13;

                  while (var13 < var4) {
                     int var10 = var0.codePointAt(var13);
                     if (Character.isWhitespace(var10) || isCjkOrKanaCodePoint(var10)) {
                        break;
                     }

                     var13 += Character.charCount(var10);
                  }

                  var3.add(var0.substring(var20, var13));
               } else {
                  var3.add(var0.substring(var13, var13 + var19));
                  var13 += var19;
               }
            }

            return var3;
         }
      } else {
         return var3;
      }
   }

   public static float[] computeSequentialProgress(List<String> var0, EtherealLyricSync.WordTimeline var1, int var2, int var3, long var4) {
      float[] var6 = new float[var0.size()];
      computeSequentialProgress(var0, var1, var2, var3, var4, var6);
      return var6;
   }

   public static void computeSequentialProgress(List<String> var0, EtherealLyricSync.WordTimeline var1, int var2, int var3, long var4, float[] var6) {
      float var7 = 1.0F;
      if (var1 != null && var1.count > 0) {
         long var8 = Math.max(300L, var1.lineEnd - var1.lineStart);
         var7 = clamp01((float)(var4 - var1.lineStart) / (float)var8);
      }

      boolean var15 = false;
      int var9 = 0;
      int var10 = 0;
      int var11 = var0.size();

      for (int var12 = 0; var12 < var11; var12++) {
         String var13 = (String)var0.get(var12);
         if (var13 == null || var13.isEmpty()) {
            var6[var12] = 0.0F;
         } else if (var13.isBlank()) {
            var6[var12] = var15 ? 0.0F : 1.0F;
            var9 += var13.length();
         } else {
            if (var15) {
               var6[var12] = 0.0F;
            } else {
               float var14 = tokenProgress(var1, var10, var2 + var9, var13.length(), var3, var4, var7);
               var6[var12] = var14;
               if (var14 < 0.995F) {
                  var15 = true;
               }
            }

            var10++;
            var9 += var13.length();
         }
      }
   }

   public static float tokenProgress(EtherealLyricSync.WordTimeline var0, int var1, int var2, int var3, int var4, long var5, float var7) {
      if (var0 != null && var0.count > 0) {
         int var8 = -1;
         int var9 = var2 + Math.max(0, var3 / 2);

         for (int var10 = 0; var10 < var0.count; var10++) {
            if (var9 < var0.to[var10]) {
               var8 = var10;
               break;
            }
         }

         if (var8 < 0 && var1 >= 0 && var1 < var0.count) {
            var8 = var1;
         }

         if (var8 >= 0) {
            if (var5 >= var0.end[var8]) {
               return 1.0F;
            }

            if (var5 <= var0.start[var8]) {
               return 0.0F;
            }

            long var22 = Math.max(40L, var0.end[var8] - var0.start[var8]);
            float var12 = clamp01((float)(var5 - var0.start[var8]) / (float)var22);
            int var13 = var0.from[var8];
            int var14 = var0.to[var8];
            int var15 = var14 - var13;
            if (var15 > var3 + 1 && var3 > 0) {
               int var16 = Math.max(var13, Math.min(var14 - 1, var2));
               int var17 = Math.max(var16 + 1, Math.min(var14, var2 + var3));
               float var18 = (float)(var16 - var13) / var15;
               float var19 = (float)(var17 - var13) / var15;
               return clamp01((var12 - var18) / Math.max(0.04F, var19 - var18));
            }

            return var12;
         }
      }

      if (var4 <= 0) {
         return 1.0F;
      }

      float var20 = (float)var2 / var4;
      float var21 = Math.min(1.0F, (float)(var2 + Math.max(1, var3)) / var4);
      return clamp01((var7 - var20) / Math.max(0.03F, var21 - var20));
   }

   private static int findPrevNonBlank(List<EtherealLyricSync.LyricLine> var0, int var1) {
      for (int var2 = var1 - 1; var2 >= 0; var2--) {
         if (!((EtherealLyricSync.LyricLine)var0.get(var2)).isBlank()) {
            return var2;
         }
      }

      return -1;
   }

   private static int findNextNonBlank(List<EtherealLyricSync.LyricLine> var0, int var1) {
      for (int var2 = var1 + 1; var2 < var0.size(); var2++) {
         if (!((EtherealLyricSync.LyricLine)var0.get(var2)).isBlank()) {
            return var2;
         }
      }

      return -1;
   }

   private static List<int[]> tokenizeLine(String var0) {
      ArrayList var1 = new ArrayList();
      int var2 = var0.length();
      int var3 = 0;

      while (var3 < var2) {
         int var4 = var0.codePointAt(var3);
         if (Character.isWhitespace(var4)) {
            var3 += Character.charCount(var4);
         } else if (isCjkOrKanaCodePoint(var4)) {
            int var7 = Character.charCount(var4);
            var1.add(new int[]{var3, var3 + var7});
            var3 += var7;
         } else {
            int var5 = var3;

            while (true) {
               if (var3 < var2) {
                  int var6 = var0.codePointAt(var3);
                  if (!Character.isWhitespace(var6) && !isCjkOrKanaCodePoint(var6)) {
                     var3 += Character.charCount(var6);
                     continue;
                  }
               }

               var1.add(new int[]{var5, var3});
               break;
            }
         }
      }

      return var1;
   }

   public static String normalizeSpaces(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         int var1 = var0.length();
         int var2 = 0;

         while (var2 < var1 && Character.isWhitespace(var0.charAt(var2))) {
            var2++;
         }

         if (var2 == var1) {
            return "";
         }

         int var3 = var1;

         while (var3 > var2 && Character.isWhitespace(var0.charAt(var3 - 1))) {
            var3--;
         }

         boolean var4 = false;
         boolean var5 = false;

         for (int var6 = var2; var6 < var3; var6++) {
            char var7 = var0.charAt(var6);
            if (Character.isWhitespace(var7)) {
               if (var5 || var7 != ' ') {
                  var4 = true;
                  break;
               }

               var5 = true;
            } else {
               var5 = false;
            }
         }

         if (var4) {
            StringBuilder var10 = new StringBuilder(var3 - var2);
            var5 = false;

            for (int var11 = var2; var11 < var3; var11++) {
               char var8 = var0.charAt(var11);
               if (Character.isWhitespace(var8)) {
                  if (!var5) {
                     var10.append(' ');
                     var5 = true;
                  }
               } else {
                  var10.append(var8);
                  var5 = false;
               }
            }

            return var10.toString();
         } else {
            return var2 == 0 && var3 == var1 ? var0 : var0.substring(var2, var3);
         }
      } else {
         return "";
      }
   }

   private static int indexOfIgnoreCase(String var0, String var1, int var2) {
      int var3 = var1.length();
      int var4 = var0.length() - var3;

      for (int var5 = Math.max(0, var2); var5 <= var4; var5++) {
         if (var0.regionMatches(true, var5, var1, 0, var3)) {
            return var5;
         }
      }

      return -1;
   }

   private static boolean containsCjkOrKana(String var0) {
      int var1 = 0;

      while (var1 < var0.length()) {
         int var2 = var0.codePointAt(var1);
         if (isCjkOrKanaCodePoint(var2)) {
            return true;
         }

         var1 += Character.charCount(var2);
      }

      return false;
   }

   private static boolean isCjkOrKanaCodePoint(int var0) {
      return var0 >= 12352 && var0 <= 12543
         || var0 >= 13312 && var0 <= 19903
         || var0 >= 19968 && var0 <= 40959
         || var0 >= 44032 && var0 <= 55215
         || var0 == 12293;
   }

   public static float clamp01(float var0) {
      return var0 < 0.0F ? 0.0F : (var0 > 1.0F ? 1.0F : var0);
   }

   public record LyricLine(long timeMs, long endMs, String text, List<EtherealLyricSync.TimedWord> words) {
      public boolean isBlank() {
         return this.text == null || this.text.isBlank();
      }

      public boolean hasWordTiming() {
         return this.words != null && !this.words.isEmpty();
      }

      public long effectiveEndMs() {
         long var1 = this.endMs > this.timeMs ? this.endMs : -1L;
         if (this.words != null && !this.words.isEmpty()) {
            EtherealLyricSync.TimedWord var3 = this.words.get(this.words.size() - 1);
            long var4 = var3.endMs() > var3.startMs() ? var3.endMs() : var3.startMs();
            if (var4 > var1 && var4 > this.timeMs) {
               var1 = var4;
            }
         }

         return var1;
      }
   }

   public record SyncState(int activeLineIdx, int focusLineIdx, boolean showWaitDots, int nextUpcomingLineIdx, long waitStartMs, long waitEndMs) {
      public float waitProgress(long var1) {
         return this.showWaitDots && this.waitEndMs > this.waitStartMs
            ? EtherealLyricSync.clamp01((float)(var1 - this.waitStartMs) / (float)Math.max(600L, this.waitEndMs - this.waitStartMs))
            : 0.0F;
      }
   }

   public record TimedWord(long startMs, long endMs, String text) {
   }

   public static final class WordTimeline {
      public final String text;
      public final int[] from;
      public final int[] to;
      public final long[] start;
      public final long[] end;
      public final int count;
      public final long lineStart;
      public final long lineEnd;

      public WordTimeline(String var1, int[] var2, int[] var3, long[] var4, long[] var5) {
         this.text = var1 == null ? "" : var1;
         this.from = var2;
         this.to = var3;
         this.start = var4;
         this.end = var5;
         this.count = var4.length;
         this.lineStart = this.count > 0 ? var4[0] : 0L;
         this.lineEnd = this.count > 0 ? var5[this.count - 1] : 0L;
      }
   }
}
