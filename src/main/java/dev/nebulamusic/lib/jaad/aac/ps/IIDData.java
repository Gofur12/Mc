package dev.nebulamusicmusic.lib.jaad.aac.ps;

public class IIDData extends ICData<IIDMode> {
   protected IIDMode mode(int id) {
      return IIDMode.mode(id);
   }
}
