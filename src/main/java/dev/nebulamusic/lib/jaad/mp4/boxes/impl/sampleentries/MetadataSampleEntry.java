package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.sampleentries;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;

abstract class MetadataSampleEntry extends SampleEntry {
   private String contentEncoding;

   MetadataSampleEntry(String name) {
      super(name);
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      super.decode(in);
      this.contentEncoding = in.readUTFString((int)this.getLeft(in), "UTF-8");
   }

   public String getContentEncoding() {
      return this.contentEncoding;
   }
}
