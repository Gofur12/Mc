package dev.nebulamusicmusic.lib.jaad.aac.syntax;

import java.util.List;
import dev.nebulamusicmusic.lib.jaad.aac.DecoderConfig;
import dev.nebulamusicmusic.lib.jaad.aac.sbr.SBR;

class LFE extends SCE {
   public static final Element.Type TYPE = Element.Type.LFE;
   public static final List<LFE.Tag> TAGS = Element.createTagList(16, LFE.Tag::new);

   LFE(DecoderConfig config, LFE.Tag tag) {
      super(config, tag);
   }

   @Override
   protected SBR openSBR() {
      return null;
   }

   @Override
   public boolean isChannelPair() {
      return false;
   }

   public boolean isLFE() {
      return true;
   }

   static class Tag extends SCE.Tag {
      protected Tag(int id) {
         super(id);
      }

      @Override
      public boolean isChannelPair() {
         return false;
      }

      @Override
      public Element.Type getType() {
         return LFE.TYPE;
      }

      @Override
      public ChannelElement newElement(DecoderConfig config) {
         return new LFE(config, this);
      }
   }
}
