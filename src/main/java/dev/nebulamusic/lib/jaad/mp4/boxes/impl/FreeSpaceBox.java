package dev.nebulamusic.lib.jaad.mp4.boxes.impl;

import java.io.IOException;
import dev.nebulamusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusic.lib.jaad.mp4.boxes.BoxImpl;

public class FreeSpaceBox extends BoxImpl {
   public FreeSpaceBox() {
      super("Free Space Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
   }
}
