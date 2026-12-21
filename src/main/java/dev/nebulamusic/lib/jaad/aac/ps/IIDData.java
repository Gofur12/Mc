package dev.nebulamusic.lib.jaad.aac.ps;

public class IIDData extends ICData<IIDMode> {
   protected IIDMode mode(int id) {
      return IIDMode.mode(id);
   }
}
