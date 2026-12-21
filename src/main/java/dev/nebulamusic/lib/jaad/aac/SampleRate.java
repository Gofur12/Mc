package dev.nebulamusicmusic.lib.jaad.aac;

import dev.nebulamusicmusic.lib.jaad.aac.syntax.BitStream;

public interface SampleRate {
   int getFrequency();

   SampleRate duplicated();

   SampleFrequency getNominal();

   static SampleRate forFrequency(int frequency) {
      SampleFrequency nominalFrequency = SampleFrequency.nominalFrequency(frequency);
      return nominalFrequency.forFrequency(frequency);
   }

   static SampleRate decode(BitStream in) {
      int index = in.readBits(4);
      if (index != 15) {
         return SampleFrequency.TABLE.get(index);
      }

      int frequency = in.readBits(24);
      return forFrequency(frequency);
   }
}
