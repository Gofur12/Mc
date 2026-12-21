package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.FullBox;

public class DataEntryUrlBox extends FullBox {
   private boolean inFile;
   private String location;

   public DataEntryUrlBox() {
      super("Data Entry Url Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      super.decode(in);
      this.inFile = (this.flags & 1) == 1;
      if (!this.inFile) {
         this.location = in.readUTFString((int)this.getLeft(in), "UTF-8");
      }
   }

   public boolean isInFile() {
      return this.inFile;
   }

   public String getLocation() {
      return this.location;
   }
}
