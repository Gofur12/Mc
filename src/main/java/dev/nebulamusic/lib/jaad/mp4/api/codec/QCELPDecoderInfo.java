package dev.nebulamusic.lib.jaad.mp4.api.codec;

import dev.nebulamusic.lib.jaad.mp4.api.DecoderInfo;
import dev.nebulamusic.lib.jaad.mp4.boxes.impl.sampleentries.codec.CodecSpecificBox;
import dev.nebulamusic.lib.jaad.mp4.boxes.impl.sampleentries.codec.QCELPSpecificBox;

public class QCELPDecoderInfo extends DecoderInfo {
   private QCELPSpecificBox box;

   public QCELPDecoderInfo(CodecSpecificBox box) {
      this.box = (QCELPSpecificBox)box;
   }

   public int getDecoderVersion() {
      return this.box.getDecoderVersion();
   }

   public long getVendor() {
      return this.box.getVendor();
   }

   public int getFramesPerSample() {
      return this.box.getFramesPerSample();
   }
}
