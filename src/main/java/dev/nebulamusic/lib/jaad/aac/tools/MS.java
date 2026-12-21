package dev.nebulamusicmusic.lib.jaad.aac.tools;

import dev.nebulamusicmusic.lib.jaad.aac.huffman.HCB;
import dev.nebulamusicmusic.lib.jaad.aac.syntax.CPE;
import dev.nebulamusicmusic.lib.jaad.aac.syntax.ICSInfo;
import dev.nebulamusicmusic.lib.jaad.aac.syntax.ICStream;

public final class MS implements HCB {
   private MS() {
   }

   public static void process(CPE cpe, float[] specL, float[] specR) {
      ICStream ics = cpe.getLeftChannel();
      ICSInfo info = ics.getInfo();
      int[] offsets = info.getSWBOffsets();
      int windowGroups = info.getWindowGroupCount();
      int maxSFB = info.getMaxSFB();
      int[] sfbCBl = ics.getSfbCB();
      int[] sfbCBr = cpe.getRightChannel().getSfbCB();
      int g = 0;
      int idx = 0;
      int groupOff = 0;

      while (g < windowGroups) {
         for (int i = 0; i < maxSFB; idx++) {
            if (cpe.isMSUsed(idx) && sfbCBl[idx] < 13 && sfbCBr[idx] < 13) {
               for (int w = 0; w < info.getWindowGroupLength(g); w++) {
                  int off = groupOff + w * 128 + offsets[i];

                  for (int j = 0; j < offsets[i + 1] - offsets[i]; j++) {
                     float t = specL[off + j] - specR[off + j];
                     specL[off + j] = specL[off + j] + specR[off + j];
                     specR[off + j] = t;
                  }
               }
            }

            i++;
         }

         groupOff += info.getWindowGroupLength(g) * 128;
         g++;
      }
   }
}
