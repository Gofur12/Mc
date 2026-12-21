package dev.nebulamusicmusic.lib.jaad.mp4.api.codec;

import dev.nebulamusicmusic.lib.jaad.mp4.api.DecoderInfo;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.sampleentries.codec.AMRSpecificBox;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.sampleentries.codec.CodecSpecificBox;

public class AMRDecoderInfo extends DecoderInfo {
   private AMRSpecificBox box;

   public AMRDecoderInfo(CodecSpecificBox box) {
      this.box = (AMRSpecificBox)box;
   }

   public int getDecoderVersion() {
      return this.box.getDecoderVersion();
   }

   public long getVendor() {
      return this.box.getVendor();
   }

   public int getModeSet() {
      return this.box.getModeSet();
   }

   public int getModeChangePeriod() {
      return this.box.getModeChangePeriod();
   }

   public int getFramesPerSample() {
      return this.box.getFramesPerSample();
   }
}
