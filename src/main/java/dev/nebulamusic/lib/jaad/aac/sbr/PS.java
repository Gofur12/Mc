package dev.nebulamusicmusic.lib.jaad.aac.sbr;

import dev.nebulamusicmusic.lib.jaad.aac.syntax.BitStream;

public interface PS {
   boolean isDataAvailable();

   void decode(BitStream var1);

   void process(float[][][] var1, float[][][] var2);
}
