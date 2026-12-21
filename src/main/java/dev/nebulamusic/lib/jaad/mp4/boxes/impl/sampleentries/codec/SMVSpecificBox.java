package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.sampleentries.codec;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;

public class SMVSpecificBox extends CodecSpecificBox {
   private int framesPerSample;

   public SMVSpecificBox() {
      super("SMV Specific Structure");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      this.decodeCommon(in);
      this.framesPerSample = in.readByte();
   }

   public int getFramesPerSample() {
      return this.framesPerSample;
   }
}
