package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.FullBox;

public class SampleDependencyTypeBox extends FullBox {
   private int[] sampleDependsOn;
   private int[] sampleIsDependedOn;
   private int[] sampleHasRedundancy;

   public SampleDependencyTypeBox() {
      super("Sample Dependency Type Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      super.decode(in);
      long sampleCount = -1L;
      if (this.parent.hasChild(1937011578L)) {
         sampleCount = ((SampleSizeBox)this.parent.getChild(1937011578L)).getSampleCount();
      }

      this.sampleHasRedundancy = new int[(int)sampleCount];
      this.sampleIsDependedOn = new int[(int)sampleCount];
      this.sampleDependsOn = new int[(int)sampleCount];

      for (int i = 0; i < sampleCount; i++) {
         byte b = (byte)in.readByte();
         this.sampleHasRedundancy[i] = b & 3;
         this.sampleIsDependedOn[i] = b >> 2 & 3;
         this.sampleDependsOn[i] = b >> 4 & 3;
      }
   }

   public int[] getSampleDependsOn() {
      return this.sampleDependsOn;
   }

   public int[] getSampleIsDependedOn() {
      return this.sampleIsDependedOn;
   }

   public int[] getSampleHasRedundancy() {
      return this.sampleHasRedundancy;
   }
}
