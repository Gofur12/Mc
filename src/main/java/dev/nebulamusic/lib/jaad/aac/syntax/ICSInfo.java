package dev.nebulamusicmusic.lib.jaad.aac.syntax;

import java.util.logging.Level;
import java.util.logging.Logger;
import dev.nebulamusicmusic.lib.jaad.aac.AACException;
import dev.nebulamusicmusic.lib.jaad.aac.DecoderConfig;
import dev.nebulamusicmusic.lib.jaad.aac.Profile;
import dev.nebulamusicmusic.lib.jaad.aac.SampleFrequency;
import dev.nebulamusicmusic.lib.jaad.aac.tools.ICPrediction;
import dev.nebulamusicmusic.lib.jaad.aac.tools.LTPrediction;
import dev.nebulamusicmusic.lib.jaad.util.Utils;

public class ICSInfo implements ScaleFactorBands {
   public static final int MAX_WINDOW_COUNT = 8;
   public static final int MAX_WINDOW_GROUP_COUNT = 8;
   static final Logger LOGGER = Logger.getLogger("jaad.aac.syntax.ICSInfo");
   public static final int WINDOW_SHAPE_SINE = 0;
   public static final int WINDOW_SHAPE_KAISER = 1;
   public static final int PREVIOUS = 0;
   public static final int CURRENT = 1;
   final DecoderConfig config;
   final SampleFrequency sf;
   private final int frameLength;
   private ICSInfo.WindowSequence windowSequence;
   private int[] windowShape;
   private int maxSFB;
   private boolean predictionDataPresent;
   private ICPrediction icPredict;
   LTPrediction ltPredict;
   private int windowCount;
   private int windowGroupCount;
   private int[] windowGroupLength;
   private int swbCount;
   private int[] swbOffsets;

   public ICSInfo(DecoderConfig config) {
      this.config = config;
      this.sf = config.getSampleFrequency().getNominal();
      this.frameLength = config.getFrameLength();
      this.windowShape = new int[2];
      this.windowSequence = ICSInfo.WindowSequence.ONLY_LONG_SEQUENCE;
      this.windowGroupLength = new int[8];
      if (LTPrediction.isLTPProfile(config.getProfile())) {
         this.ltPredict = new LTPrediction(this.frameLength);
      }
   }

   public void decode(BitStream in, boolean commonWindow) {
      in.skipBit();
      this.windowSequence = ICSInfo.WindowSequence.forInt(in.readBits(2));
      this.windowShape[0] = this.windowShape[1];
      this.windowShape[1] = in.readBit();
      this.windowGroupCount = 1;
      this.windowGroupLength[0] = 1;
      if (this.windowSequence.equals(ICSInfo.WindowSequence.EIGHT_SHORT_SEQUENCE)) {
         this.maxSFB = in.readBits(4);

         for (int i = 0; i < 7; i++) {
            if (in.readBool()) {
               this.windowGroupLength[this.windowGroupCount - 1]++;
            } else {
               this.windowGroupCount++;
               this.windowGroupLength[this.windowGroupCount - 1] = 1;
            }
         }

         this.windowCount = 8;
         this.swbOffsets = SWB_OFFSET_SHORT_WINDOW[this.sf.getIndex()];
         this.swbCount = SWB_SHORT_WINDOW_COUNT[this.sf.getIndex()];
         this.predictionDataPresent = false;
      } else {
         this.maxSFB = in.readBits(6);
         this.windowCount = 1;
         this.swbOffsets = SWB_OFFSET_LONG_WINDOW[this.sf.getIndex()];
         this.swbCount = SWB_LONG_WINDOW_COUNT[this.sf.getIndex()];
         this.predictionDataPresent = in.readBool();
         if (this.predictionDataPresent) {
            this.readPredictionData(in, commonWindow);
         }
      }
   }

   private void readPredictionData(BitStream in, boolean commonWindow) {
      LOGGER.fine("prediction present");
      Profile profile = this.config.getProfile();
      switch (profile) {
         case AAC_MAIN:
            if (this.icPredict == null) {
               this.icPredict = new ICPrediction();
            }

            this.icPredict.decode(in, this.maxSFB, this.sf);
            break;
         case AAC_LTP:
         case ER_AAC_LTP:
            this.ltPredict.decode(in, this, profile);
            break;
         default:
            throw new AACException("unexpected profile for LTP: " + profile);
      }
   }

   public int getMaxSFB() {
      return this.maxSFB;
   }

   public int getSFB() {
      return Math.min(this.sf.getMaximalPredictionSFB(), this.maxSFB);
   }

   public int getSWBCount() {
      return this.swbCount;
   }

   public int[] getSWBOffsets() {
      return this.swbOffsets;
   }

   public int getSWBOffsetMax() {
      return this.swbOffsets[this.swbCount];
   }

   public int getWindowCount() {
      return this.windowCount;
   }

   public int getWindowGroupCount() {
      return this.windowGroupCount;
   }

   public int getWindowGroupLength(int g) {
      return this.windowGroupLength[g];
   }

   public ICSInfo.WindowSequence getWindowSequence() {
      return this.windowSequence;
   }

   public boolean isEightShortFrame() {
      return this.windowSequence.equals(ICSInfo.WindowSequence.EIGHT_SHORT_SEQUENCE);
   }

   public int getWindowShape(int index) {
      return this.windowShape[index];
   }

   public void processICP(float[] data) {
      if (this.config.getProfile().equals(Profile.AAC_MAIN) && this.icPredict != null && this.predictionDataPresent) {
         this.icPredict.process(this, data);
      }
   }

   public void setCommonData(BitStream in, ICSInfo info) {
      this.windowSequence = ICSInfo.WindowSequence.valueOf(info.windowSequence.name());
      this.windowShape[0] = this.windowShape[1];
      this.windowShape[1] = info.windowShape[1];
      this.maxSFB = info.maxSFB;
      this.predictionDataPresent = info.predictionDataPresent;
      this.icPredict = null;
      this.windowCount = info.windowCount;
      this.windowGroupCount = info.windowGroupCount;
      this.windowGroupLength = Utils.copyOf(info.windowGroupLength);
      this.swbCount = info.swbCount;
      this.swbOffsets = Utils.copyOf(info.swbOffsets);
      if (this.predictionDataPresent && this.ltPredict != null) {
         this.ltPredict.decode(in, this, this.config.getProfile());
      }
   }

   static {
      if (!Utils.isDebug) {
         LOGGER.setLevel(Level.INFO);
      }
   }

   public enum WindowSequence {
      ONLY_LONG_SEQUENCE,
      LONG_START_SEQUENCE,
      EIGHT_SHORT_SEQUENCE,
      LONG_STOP_SEQUENCE;

      public static ICSInfo.WindowSequence forInt(int i) {
         ICSInfo.WindowSequence w;
         switch (i) {
            case 0:
               w = ONLY_LONG_SEQUENCE;
               break;
            case 1:
               w = LONG_START_SEQUENCE;
               break;
            case 2:
               w = EIGHT_SHORT_SEQUENCE;
               break;
            case 3:
               w = LONG_STOP_SEQUENCE;
               break;
            default:
               throw new AACException("unknown window sequence type");
         }

         return w;
      }
   }
}
