package dev.nebulamusicmusic.lib.jaad.aac.syntax;

import java.util.List;
import dev.nebulamusicmusic.lib.jaad.aac.DecoderConfig;

class DSE implements Element {
   public static final Element.Type TYPE = Element.Type.DSE;
   public static final List<DSE.Tag> TAGS = Element.createTagList(32, DSE.Tag::new);
   private final DSE.Tag tag;
   private byte[] dataStreamBytes;

   public DSE.Tag getElementInstanceTag() {
      return this.tag;
   }

   public DSE(DecoderConfig config, DSE.Tag tag) {
      this.tag = tag;
   }

   @Override
   public void decode(BitStream in) {
      boolean byteAlign = in.readBool();
      int count = in.readBits(8);
      if (count == 255) {
         count += in.readBits(8);
      }

      if (byteAlign) {
         in.byteAlign();
      }

      this.dataStreamBytes = new byte[count];

      for (int i = 0; i < count; i++) {
         this.dataStreamBytes[i] = (byte)in.readBits(8);
      }
   }

   static class Tag extends Element.InstanceTag {
      protected Tag(int id) {
         super(id);
      }

      @Override
      public Element.Type getType() {
         return DSE.TYPE;
      }

      @Override
      public Element newElement(DecoderConfig config) {
         return new DSE(config, this);
      }
   }
}
