package net.sourceforge.jaad.aac.sbr;

import net.sourceforge.jaad.aac.syntax.BitStream;

public interface PS {
   boolean isDataAvailable();

   void decode(BitStream var1);

   void process(float[][][] var1, float[][][] var2);
}
