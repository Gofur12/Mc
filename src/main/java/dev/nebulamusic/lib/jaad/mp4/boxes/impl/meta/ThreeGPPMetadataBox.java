package dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.meta;

import java.io.IOException;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.FullBox;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.Utils;

public class ThreeGPPMetadataBox extends FullBox {
   private String languageCode;
   private String data;

   public ThreeGPPMetadataBox(String name) {
      super(name);
   }

   @Override
   public void decode(MP4InputStream in) throws IOException {
      this.decodeCommon(in);
      this.data = in.readUTFString((int)this.getLeft(in));
   }

   protected void decodeCommon(MP4InputStream in) throws IOException {
      super.decode(in);
      this.languageCode = Utils.getLanguageCode(in.readBytes(2));
   }

   public String getLanguageCode() {
      return this.languageCode;
   }

   public String getData() {
      return this.data;
   }
}
