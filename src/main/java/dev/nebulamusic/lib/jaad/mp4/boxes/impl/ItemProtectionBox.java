package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.FullBox;

public class ItemProtectionBox extends FullBox {
   public ItemProtectionBox() {
      super("Item Protection Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      super.decode(in);
      int protectionCount = (int)in.readBytes(2);
      this.readChildren(in, protectionCount);
   }
}
