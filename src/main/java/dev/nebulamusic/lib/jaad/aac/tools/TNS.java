package dev.nebulamusicmusic.lib.jaad.aac.tools;

import java.util.logging.Level;
import java.util.logging.Logger;
import dev.nebulamusicmusic.lib.jaad.aac.AACException;
import dev.nebulamusicmusic.lib.jaad.aac.SampleRate;
import dev.nebulamusicmusic.lib.jaad.aac.syntax.BitStream;
import dev.nebulamusicmusic.lib.jaad.aac.syntax.ICSInfo;
import dev.nebulamusicmusic.lib.jaad.aac.syntax.ICStream;
import dev.nebulamusicmusic.lib.jaad.util.Utils;

public class TNS implements TNSTables {
   static final Logger LOGGER = Logger.getLogger("jaad.aac.syntax.TNS");
   private static final int TNS_MAX_ORDER = 20;
   private static final int[] SHORT_BITS;
   private static final int[] LONG_BITS;
   private int[] nFilt = new int[8];
   private int[][] length = new int[8][4];
   private int[][] order;
   private boolean[][] direction = new boolean[8][4];
   private float[][][] coef;

   public TNS() {
      this.order = new int[8][4];
      this.coef = new float[8][4][20];
   }

   public void decode(BitStream in, ICSInfo info) {
      int windowCount = info.getWindowCount();
      int[] bits = info.isEightShortFrame() ? SHORT_BITS : LONG_BITS;

      for (int w = 0; w < windowCount; w++) {
         if ((this.nFilt[w] = in.readBits(bits[0])) != 0) {
            int coefRes = in.readBit();

            for (int filt = 0; filt < this.nFilt[w]; filt++) {
               this.length[w][filt] = in.readBits(bits[1]);
               if ((this.order[w][filt] = in.readBits(bits[2])) > 20) {
                  throw new AACException("TNS filter out of range: " + this.order[w][filt]);
               }

               if (this.order[w][filt] != 0) {
                  this.direction[w][filt] = in.readBool();
                  int coefCompress = in.readBit();
                  int coefLen = coefRes + 3 - coefCompress;
                  int tmp = 2 * coefCompress + coefRes;

                  for (int i = 0; i < this.order[w][filt]; i++) {
                     this.coef[w][filt][i] = TNS_TABLES[tmp][in.readBits(coefLen)];
                  }
               }
            }
         }
      }
   }

   public void process(ICStream ics, float[] spec, SampleRate sf, boolean decode) {
      LOGGER.warning("TNS unavailable");
   }

   static {
      if (!Utils.isDebug) {
         LOGGER.setLevel(Level.OFF);
      }

      SHORT_BITS = new int[]{1, 4, 3};
      LONG_BITS = new int[]{2, 6, 5};
   }
}
