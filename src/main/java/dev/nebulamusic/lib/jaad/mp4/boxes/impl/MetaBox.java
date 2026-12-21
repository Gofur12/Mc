package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.Box;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.BoxFactory;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.FullBox;

public class MetaBox extends FullBox {
   public MetaBox() {
      super("Meta Box");
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      super.decode(in);
      this.readChildren(in);
   }

   @Override
   protected Box parseBox(MP4InputStream in) throws IOException {
      long offset = in.getOffset();
      long size = in.readBytes(4);
      long type = in.readBytes(4);
      if (this.children.isEmpty() && size == 1751411826L) {
         offset -= 4L;
         type = size;
         size = (this.version & 4294967295L) << 24;
         size += this.flags;
         this.version = this.flags = 0;
      }

      return BoxFactory.parseBox(this, offset, size, type, in);
   }
}
