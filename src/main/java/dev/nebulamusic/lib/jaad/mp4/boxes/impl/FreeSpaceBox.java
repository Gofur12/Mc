package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.BoxImpl;

public class FreeSpaceBox extends BoxImpl {
   public FreeSpaceBox() {
      super("Free Space Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
   }
}
