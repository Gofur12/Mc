package dev.nebulamusicmusic.lib.jaad.aac.ps;

public class ICCData extends ICData<ICCMode> {
   ICCMode mode() {
      return this.mode == null ? this.mode(1) : this.mode;
   }

   protected ICCMode mode(int id) {
      return ICCMode.mode(id);
   }
}
