package dev.nebulamusicmusic.lib.jaad.aac.sbr;

import java.util.Arrays;

abstract class SynthesisFilterbank extends Filterbank {
   SynthesisFilterbank(int channels) {
      super(channels);
   }

   @Override
   public void reset() {
      Arrays.fill(this.v, 0.0F);
   }

   abstract void synthesis(int var1, float[][][] var2, float[] var3);
}
