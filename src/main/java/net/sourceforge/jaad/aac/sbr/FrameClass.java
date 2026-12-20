package net.sourceforge.jaad.aac.sbr;

import java.util.List;
import net.sourceforge.jaad.aac.syntax.BitStream;
import net.sourceforge.jaad.util.Utils;

enum FrameClass {
   FIXFIX,
   FIXVAR,
   VARFIX,
   VARVAR;

   public static List<FrameClass> VALUES = Utils.listOf(values());

   static FrameClass read(BitStream is) {
      int bits = is.readBits(2);
      return VALUES.get(bits);
   }
}
