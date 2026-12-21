package dev.nebulamusicmusic.lib.jaad.mp4.boxes;

import java.util.logging.Level;
import java.util.logging.Logger;

public final class Utils {
   private static final long UNDETERMINED = 4294967295L;
   static final Logger BoxTypesLOGGER = Logger.getLogger("jaad.mp4.boxes.BoxTypes");

   public static String getLanguageCode(long l) {
      char[] c = new char[]{(char)((l >> 10 & 31L) + 96L), (char)((l >> 5 & 31L) + 96L), (char)((l & 31L) + 96L)};
      return new String(c);
   }

   public static long detectUndetermined(long l) {
      long x;
      if (l == 4294967295L) {
         x = -1L;
      } else {
         x = l;
      }

      return x;
   }

   static {
      if (!dev.nebulamusicmusic.lib.jaad.util.Utils.isDebug) {
         BoxTypesLOGGER.setLevel(Level.WARNING);
      }
   }
}
