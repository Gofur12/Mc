package dev.nebulamusicmusic.lib.jaad.aac.syntax;

import java.util.List;
import java.util.logging.Logger;
import dev.nebulamusicmusic.lib.jaad.aac.AudioDecoderInfo;
import dev.nebulamusicmusic.lib.jaad.aac.ChannelConfiguration;
import dev.nebulamusicmusic.lib.jaad.aac.DecoderConfig;
import dev.nebulamusicmusic.lib.jaad.aac.Profile;
import dev.nebulamusicmusic.lib.jaad.aac.SampleFrequency;

public class PCE implements Element, AudioDecoderInfo {
   static final Logger LOGGER = Logger.getLogger("jaad.aac.syntax.PCE");
   public static final Element.Type TYPE = Element.Type.PCE;
   public static final List<PCE.Tag> TAGS = Element.createTagList(32, PCE.Tag::new);
   private final PCE.Tag tag;
   private static final int MAX_FRONT_CHANNEL_ELEMENTS = 16;
   private static final int MAX_SIDE_CHANNEL_ELEMENTS = 16;
   private static final int MAX_BACK_CHANNEL_ELEMENTS = 16;
   private static final int MAX_LFE_CHANNEL_ELEMENTS = 4;
   private static final int MAX_ASSOC_DATA_ELEMENTS = 8;
   private static final int MAX_VALID_CC_ELEMENTS = 16;
   private Profile profile;
   private SampleFrequency sampleFrequency;
   private int frontChannelElementsCount;
   private int sideChannelElementsCount;
   private int backChannelElementsCount;
   private int lfeChannelElementsCount;
   private int assocDataElementsCount;
   private int validCCElementsCount;
   boolean monoMixdown;
   boolean stereoMixdown;
   boolean matrixMixdownIDXPresent;
   int monoMixdownElementNumber;
   int stereoMixdownElementNumber;
   int matrixMixdownIDX;
   boolean pseudoSurround;
   private final PCE.TaggedElement[] frontElements;
   private final PCE.TaggedElement[] sideElements;
   private final PCE.TaggedElement[] backElements;
   private final int[] lfeElementTags;
   private final int[] assocDataElementTags;
   private final PCE.CCE[] ccElements;
   private byte[] commentFieldData;

   public static PCE read(BitStream in) {
      PCE.Tag tag = TAGS.get(in.readBits(4));
      PCE pce = new PCE(tag);
      pce.decode(in);
      return pce;
   }

   public PCE.Tag getElementInstanceTag() {
      return this.tag;
   }

   protected PCE(PCE.Tag tag) {
      this.tag = tag;
      this.frontElements = new PCE.TaggedElement[16];
      this.sideElements = new PCE.TaggedElement[16];
      this.backElements = new PCE.TaggedElement[16];
      this.lfeElementTags = new int[4];
      this.assocDataElementTags = new int[8];
      this.ccElements = new PCE.CCE[16];
      this.sampleFrequency = SampleFrequency.SF_NONE;
   }

   @Override
   public void decode(BitStream in) {
      this.profile = Profile.forInt(1 + in.readBits(2));
      this.sampleFrequency = SampleFrequency.decode(in);
      this.frontChannelElementsCount = in.readBits(4);
      this.sideChannelElementsCount = in.readBits(4);
      this.backChannelElementsCount = in.readBits(4);
      this.lfeChannelElementsCount = in.readBits(2);
      this.assocDataElementsCount = in.readBits(3);
      this.validCCElementsCount = in.readBits(4);
      if (this.monoMixdown = in.readBool()) {
         LOGGER.warning("mono mixdown present, but not yet supported");
         this.monoMixdownElementNumber = in.readBits(4);
      }

      if (this.stereoMixdown = in.readBool()) {
         LOGGER.warning("stereo mixdown present, but not yet supported");
         this.stereoMixdownElementNumber = in.readBits(4);
      }

      if (this.matrixMixdownIDXPresent = in.readBool()) {
         LOGGER.warning("matrix mixdown present, but not yet supported");
         this.matrixMixdownIDX = in.readBits(2);
         this.pseudoSurround = in.readBool();
      }

      this.readTaggedElementArray(this.frontElements, in, this.frontChannelElementsCount);
      this.readTaggedElementArray(this.sideElements, in, this.sideChannelElementsCount);
      this.readTaggedElementArray(this.backElements, in, this.backChannelElementsCount);

      for (int i = 0; i < this.lfeChannelElementsCount; i++) {
         this.lfeElementTags[i] = in.readBits(4);
      }

      for (int i = 0; i < this.assocDataElementsCount; i++) {
         this.assocDataElementTags[i] = in.readBits(4);
      }

      for (int i = 0; i < this.validCCElementsCount; i++) {
         this.ccElements[i] = new PCE.CCE(in.readBool(), in.readBits(4));
      }

      in.byteAlign();
      int commentFieldBytes = in.readBits(8);
      this.commentFieldData = new byte[commentFieldBytes];

      for (int i = 0; i < commentFieldBytes; i++) {
         this.commentFieldData[i] = (byte)in.readBits(8);
      }
   }

   private void readTaggedElementArray(PCE.TaggedElement[] te, BitStream in, int len) {
      for (int i = 0; i < len; i++) {
         te[i] = new PCE.TaggedElement(in.readBool(), in.readBits(4));
      }
   }

   @Override
   public Profile getProfile() {
      return this.profile;
   }

   @Override
   public SampleFrequency getSampleFrequency() {
      return this.sampleFrequency;
   }

   public int getChannelCount() {
      int count = this.lfeChannelElementsCount;

      for (int n = 0; n < this.frontChannelElementsCount; n++) {
         count += this.frontElements[n].isCPE ? 2 : 1;
      }

      for (int n = 0; n < this.sideChannelElementsCount; n++) {
         count += this.sideElements[n].isCPE ? 2 : 1;
      }

      for (int n = 0; n < this.backChannelElementsCount; n++) {
         count += this.backElements[n].isCPE ? 2 : 1;
      }

      return count;
   }

   @Override
   public ChannelConfiguration getChannelConfiguration() {
      return ChannelConfiguration.forChannelCount(this.getChannelCount());
   }

   public static class CCE {
      private final boolean isIndSW;
      private final int tag;

      public CCE(boolean isIndSW, int tag) {
         this.isIndSW = isIndSW;
         this.tag = tag;
      }

      public boolean isIsIndSW() {
         return this.isIndSW;
      }

      public int getTag() {
         return this.tag;
      }
   }

   static class Tag extends Element.InstanceTag {
      protected Tag(int id) {
         super(id);
      }

      @Override
      public Element.Type getType() {
         return PCE.TYPE;
      }

      @Override
      public Element newElement(DecoderConfig config) {
         return new PCE(this);
      }
   }

   public static class TaggedElement {
      private final boolean isCPE;
      private final int tag;

      public TaggedElement(boolean isCPE, int tag) {
         this.isCPE = isCPE;
         this.tag = tag;
      }

      public boolean isIsCPE() {
         return this.isCPE;
      }

      public int getTag() {
         return this.tag;
      }
   }
}
