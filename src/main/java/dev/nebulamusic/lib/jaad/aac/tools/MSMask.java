package dev.nebulamusicmusic.lib.jaad.aac.tools;

import dev.nebulamusicmusic.lib.jaad.aac.AACException;

public enum MSMask {
   TYPE_ALL_0(0),
   TYPE_USED(1),
   TYPE_ALL_1(2),
   TYPE_RESERVED(3);

   private int num;

   public static MSMask forInt(int i) {
      MSMask m;
      switch (i) {
         case 0:
            m = TYPE_ALL_0;
            break;
         case 1:
            m = TYPE_USED;
            break;
         case 2:
            m = TYPE_ALL_1;
            break;
         case 3:
            m = TYPE_RESERVED;
            break;
         default:
            throw new AACException("unknown MS mask type");
      }

      return m;
   }

   MSMask(int num) {
      this.num = num;
   }
}
