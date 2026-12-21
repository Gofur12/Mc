package dev.nebulamusicmusic.lib.jaad.aac.ps;

public abstract class EnvMode {
   final int id;
   final int nr_par;

   public EnvMode(int id, int nr_par) {
      this.id = id;
      this.nr_par = nr_par;
   }

   abstract int stride();

   abstract int clip(int var1);

   abstract EnvTables tables();
}
