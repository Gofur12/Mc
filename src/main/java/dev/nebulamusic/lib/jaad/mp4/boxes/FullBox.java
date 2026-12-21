package dev.nebulamusicmusic.lib.jaad.mp4.boxes;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;

public class FullBox extends BoxImpl {
   protected int version;
   protected int flags;

   public FullBox(String name) {
      super(name);
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      this.version = in.readByte();
      this.flags = (int)in.readBytes(3);
   }
}
