package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.meta;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.FullBox;

public class ThreeGPPRecordingYearBox extends FullBox {
   private int year;

   public ThreeGPPRecordingYearBox() {
      super("3GPP Recording Year Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      super.decode(in);
      this.year = (int)in.readBytes(2);
   }

   public int getYear() {
      return this.year;
   }
}
