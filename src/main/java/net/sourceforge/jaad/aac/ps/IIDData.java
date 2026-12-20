package net.sourceforge.jaad.aac.ps;

public class IIDData extends ICData<IIDMode> {
   protected IIDMode mode(int id) {
      return IIDMode.mode(id);
   }
}
