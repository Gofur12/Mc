package dev.nebulamusicmusic.lib.jaad.aac.sbr;

import java.util.List;
import dev.nebulamusicmusic.lib.jaad.aac.syntax.BitStream;
import dev.nebulamusicmusic.lib.jaad.util.Utils;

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
