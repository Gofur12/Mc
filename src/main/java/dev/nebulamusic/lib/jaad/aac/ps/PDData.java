package dev.nebulamusicmusic.lib.jaad.aac.ps;

public class PDData extends EnvData<PDMode> {
   private final PDMode[] modes;
   public float[][][] prev = new float[20][2][2];

   PDData(PDMode[] modes) {
      super(17);
      this.modes = modes;
   }

   void setMode(IIDMode mode) {
      this.mode = mode == null ? null : this.mode(mode.id);
   }

   protected PDMode mode(int id) {
      return this.modes[id];
   }
}
