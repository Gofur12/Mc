package dev.nebulamusicmusic.lib.jaad.mp4.api;

import dev.nebulamusicmusic.lib.jaad.mp4.api.drm.ITunesProtection;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.Box;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.OriginalFormatBox;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.SchemeTypeBox;

public abstract class Protection {
   private final Track.Codec originalFormat;

   static Protection parse(Box sinf) {
      Protection p = null;
      if (sinf.hasChild(1935894637L)) {
         SchemeTypeBox schm = (SchemeTypeBox)sinf.getChild(1935894637L);
         long l = schm.getSchemeType();
         if (l == Protection.Scheme.ITUNES_FAIR_PLAY.type) {
            p = new ITunesProtection(sinf);
         }
      }

      if (p == null) {
         p = new Protection.UnknownProtection(sinf);
      }

      return p;
   }

   protected Protection(Box sinf) {
      long type = ((OriginalFormatBox)sinf.getChild(1718775137L)).getOriginalFormat();
      Track.Codec c;
      if (!(c = AudioTrack.AudioCodec.forType(type)).equals(AudioTrack.AudioCodec.UNKNOWN_AUDIO_CODEC)) {
         this.originalFormat = c;
      } else if (!(c = VideoTrack.VideoCodec.forType(type)).equals(VideoTrack.VideoCodec.UNKNOWN_VIDEO_CODEC)) {
         this.originalFormat = c;
      } else {
         this.originalFormat = null;
      }
   }

   Track.Codec getOriginalFormat() {
      return this.originalFormat;
   }

   public abstract Protection.Scheme getScheme();

   public enum Scheme {
      ITUNES_FAIR_PLAY(1769239918L),
      UNKNOWN(-1L);

      private long type;

      Scheme(long type) {
         this.type = type;
      }
   }

   private static class UnknownProtection extends Protection {
      UnknownProtection(Box sinf) {
         super(sinf);
      }

      @Override
      public Protection.Scheme getScheme() {
         return Protection.Scheme.UNKNOWN;
      }
   }
}
