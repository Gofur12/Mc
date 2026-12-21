package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.sampleentries.codec;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;

public class AMRSpecificBox extends CodecSpecificBox {
   private int modeSet;
   private int modeChangePeriod;
   private int framesPerSample;

   public AMRSpecificBox() {
      super("AMR Specific Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      this.decodeCommon(in);
      this.modeSet = (int)in.readBytes(2);
      this.modeChangePeriod = in.readByte();
      this.framesPerSample = in.readByte();
   }

   public int getModeSet() {
      return this.modeSet;
   }

   public int getModeChangePeriod() {
      return this.modeChangePeriod;
   }

   public int getFramesPerSample() {
      return this.framesPerSample;
   }
}
