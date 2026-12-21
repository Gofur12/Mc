package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.FullBox;

public class SampleDescriptionBox extends FullBox {
   public SampleDescriptionBox() {
      super("Sample Description Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      super.decode(in);
      int entryCount = (int)in.readBytes(4);
      this.readChildren(in, entryCount);
   }
}
