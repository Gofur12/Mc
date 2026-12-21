package dev.nebulamusicmusic.lib.jaad.aac.ps;

class Filterbank implements PSTables {
   public final int len;
   private final float[][] work;
   private final float[][][] buffer;
   private final float[][][] temp;

   Filterbank(int len) {
      this.len = len;
      this.work = new float[this.len + 12][2];
      this.buffer = new float[5][this.len][2];
      this.temp = new float[this.len][12][2];
   }

   void hybrid_analysis(float[][][] X, float[][][] X_hybrid, FBType fbt) {
      int band = 0;
      int offset = 0;

      while (band < fbt.decay_cutoff) {
         for (int i = 0; i < 12; i++) {
            this.work[i][0] = this.buffer[band][i][0];
            this.work[i][1] = this.buffer[band][i][1];
         }

         for (int n = 0; n < this.len; n++) {
            this.work[12 + n][0] = X[n + 6][band][0];
            this.work[12 + n][1] = X[n + 6][band][1];
         }

         for (int i = 0; i < 12; i++) {
            this.buffer[band][i][0] = this.work[this.len + i][0];
            this.buffer[band][i][1] = this.work[this.len + i][1];
         }

         Filter f = fbt.filters[band];
         int resolution = f.filter(this.len, this.work, this.temp);

         for (int n = 0; n < this.len; n++) {
            for (int k = 0; k < f.resolution(); k++) {
               X_hybrid[n][offset + k][0] = this.temp[n][k][0];
               X_hybrid[n][offset + k][1] = this.temp[n][k][1];
            }
         }

         offset += resolution;
         band++;
      }

      if (fbt != FBType.T34) {
         for (int n = 0; n < this.len; n++) {
            X_hybrid[n][3][0] = X_hybrid[n][3][0] + X_hybrid[n][4][0];
            X_hybrid[n][3][1] = X_hybrid[n][3][1] + X_hybrid[n][4][1];
            X_hybrid[n][4][0] = 0.0F;
            X_hybrid[n][4][1] = 0.0F;
            X_hybrid[n][2][0] = X_hybrid[n][2][0] + X_hybrid[n][5][0];
            X_hybrid[n][2][1] = X_hybrid[n][2][1] + X_hybrid[n][5][1];
            X_hybrid[n][5][0] = 0.0F;
            X_hybrid[n][5][1] = 0.0F;
         }
      }
   }

   void hybrid_synthesis(float[][][] X, float[][][] X_hybrid, FBType fbt) {
      int band = 0;
      int offset = 0;

      while (band < fbt.decay_cutoff) {
         int resolution = fbt.filters[band].resolution();

         for (int n = 0; n < this.len; n++) {
            X[n][band][0] = 0.0F;
            X[n][band][1] = 0.0F;

            for (int k = 0; k < resolution; k++) {
               X[n][band][0] = X[n][band][0] + X_hybrid[n][offset + k][0];
               X[n][band][1] = X[n][band][1] + X_hybrid[n][offset + k][1];
            }
         }

         offset += resolution;
         band++;
      }
   }
}
