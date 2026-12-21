package dev.nebulamusic.lib.jaad.mp4.boxes.impl.samplegroupentries;

import java.io.IOException;
import dev.nebulamusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusic.lib.jaad.mp4.boxes.BoxImpl;

public abstract class SampleGroupDescriptionEntry extends BoxImpl {
   protected SampleGroupDescriptionEntry(String name) {
      super(name);
   }

   @Override
   public abstract void decode(MP4InputStream var1) throws IOException;
}
