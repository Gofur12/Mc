package dev.nebulamusicmusic.lib.jaad.aac.ps;

import java.util.Arrays;
import dev.nebulamusicmusic.lib.jaad.aac.syntax.BitStream;

public abstract class EnvData<Mode extends EnvMode> {
   final int[] first;
   final Envelope[] envs;
   Mode mode = (Mode)null;

   EnvData(int len) {
      this.first = new int[len];
      this.envs = new Envelope[5];
      int[] prev = this.first;

      for (int l = 0; l < this.envs.length; l++) {
         Envelope e = new Envelope(prev);
         this.envs[l] = e;
         prev = e.index;
      }
   }

   Mode mode() {
      return this.mode == null ? this.mode(0) : this.mode;
   }

   protected abstract Mode mode(int var1);

   void readData(BitStream ld, int num_env) {
      if (this.mode != null) {
         for (int n = 0; n < num_env; n++) {
            this.envs[n].read(ld, this.mode.tables(), this.mode.nr_par);
         }
      }
   }

   void decode(int num_env) {
      if (num_env == 0) {
         if (this.mode != null) {
            this.envs[0].restore();
         } else {
            this.envs[0].reset();
         }
      } else {
         for (int env = 0; env < num_env; env++) {
            this.envs[env].decode(this.mode);
         }
      }
   }

   void update(int num_env) {
      if (num_env == 0) {
         Arrays.fill(this.first, 0);
      } else {
         System.arraycopy(this.envs[num_env - 1].index, 0, this.first, 0, this.first.length);
      }
   }

   void restore(int num_env) {
      this.envs[num_env].restore();
   }

   void mapTo34(int num_env) {
      if (this.mode != null && this.mode.id % 3 != 2) {
         for (int env = 0; env < num_env; env++) {
            this.envs[env].map20To34();
         }
      }
   }
}
