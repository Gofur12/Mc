package dev.nebulamusicmusic.lib.jaad.spi.javasound;

import javax.sound.sampled.AudioFileFormat.Type;

public class AACAudioFileFormatType {
   public static final Type AAC = new Type("AAC", "aac");
   public static final Type MP4_AAC = new Type("MPEG-4 AAC", "m4a");

   private AACAudioFileFormatType() {
      throw new UnsupportedOperationException();
   }
}
