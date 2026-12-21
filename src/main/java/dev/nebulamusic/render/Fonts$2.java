package dev.nebulamusicmusic.render;

import java.util.LinkedHashMap;
import java.util.Map.Entry;

class Fonts$2 extends LinkedHashMap<String, Float> {
   Fonts$2(int var1, float var2, boolean var3) {
      super(var1, var2, var3);
   }

   @Override
   protected boolean removeEldestEntry(Entry<String, Float> var1) {
      return this.size() > 512;
   }
}
