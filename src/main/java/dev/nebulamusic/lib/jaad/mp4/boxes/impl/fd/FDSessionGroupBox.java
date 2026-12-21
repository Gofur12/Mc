package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.fd;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.FullBox;

public class FDSessionGroupBox extends FullBox {
   private long[][] groupIDs;
   private long[][] hintTrackIDs;

   public FDSessionGroupBox() {
      super("FD Session Group Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      super.decode(in);
      int sessionGroups = (int)in.readBytes(2);
      this.groupIDs = new long[sessionGroups][];
      this.hintTrackIDs = new long[sessionGroups][];

      for (int i = 0; i < sessionGroups; i++) {
         int entryCount = in.readByte();
         this.groupIDs[i] = new long[entryCount];

         for (int j = 0; j < entryCount; j++) {
            this.groupIDs[i][j] = in.readBytes(4);
         }

         int channelsInSessionGroup = (int)in.readBytes(2);
         this.hintTrackIDs[i] = new long[channelsInSessionGroup];

         for (int j = 0; j < channelsInSessionGroup; j++) {
            this.hintTrackIDs[i][j] = in.readBytes(4);
         }
      }
   }

   public long[][] getGroupIDs() {
      return this.groupIDs;
   }

   public long[][] getHintTrackIDs() {
      return this.hintTrackIDs;
   }
}
