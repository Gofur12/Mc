package dev.nebulamusicmusic.lib.jaad.mp4.api;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.Box;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.HandlerBox;
import dev.nebulamusicmusic.lib.jaad.mp4.boxes.impl.MovieHeaderBox;

public class Movie {
   private final MP4InputStream in;
   private final MovieHeaderBox mvhd;
   private final List<Track> tracks;
   private final MetaData metaData;
   private final List<Protection> protections;

   public Movie(Box moov, MP4InputStream in) {
      this.in = in;
      this.mvhd = (MovieHeaderBox)moov.getChild(1836476516L);
      List<Box> trackBoxes = moov.getChildren(1953653099L);
      this.tracks = new ArrayList<>(trackBoxes.size());

      for (int i = 0; i < trackBoxes.size(); i++) {
         Track track = this.createTrack(trackBoxes.get(i));
         if (track != null) {
            this.tracks.add(track);
         }
      }

      this.metaData = new MetaData();
      if (moov.hasChild(1835365473L)) {
         this.metaData.parse(null, moov.getChild(1835365473L));
      } else if (moov.hasChild(1969517665L)) {
         Box udta = moov.getChild(1969517665L);
         if (udta.hasChild(1835365473L)) {
            this.metaData.parse(udta, udta.getChild(1835365473L));
         }
      }

      this.protections = new ArrayList<>();
      if (moov.hasChild(1768977007L)) {
         Box ipro = moov.getChild(1768977007L);

         for (Box sinf : ipro.getChildren(1936289382L)) {
            this.protections.add(Protection.parse(sinf));
         }
      }
   }

   private Track createTrack(Box trak) {
      HandlerBox hdlr = (HandlerBox)trak.getChild(1835297121L).getChild(1751411826L);
      Track track;
      switch ((int)hdlr.getHandlerType()) {
         case 1936684398:
            track = new AudioTrack(trak, this.in);
            break;
         case 1986618469:
            track = new VideoTrack(trak, this.in);
            break;
         default:
            track = null;
      }

      return track;
   }

   public List<Track> getTracks() {
      return Collections.unmodifiableList(this.tracks);
   }

   public List<Track> getTracks(Type type) {
      List<Track> l = new ArrayList<>();

      for (Track t : this.tracks) {
         if (t.getType().equals(type)) {
            l.add(t);
         }
      }

      return Collections.unmodifiableList(l);
   }

   public List<Track> getTracks(Track.Codec codec) {
      List<Track> l = new ArrayList<>();

      for (Track t : this.tracks) {
         if (t.getCodec().equals(codec)) {
            l.add(t);
         }
      }

      return Collections.unmodifiableList(l);
   }

   public boolean containsMetaData() {
      return this.metaData.containsMetaData();
   }

   public MetaData getMetaData() {
      return this.metaData;
   }

   public List<Protection> getProtections() {
      return Collections.unmodifiableList(this.protections);
   }

   public Date getCreationTime() {
      return Utils.getDate(this.mvhd.getCreationTime());
   }

   public Date getModificationTime() {
      return Utils.getDate(this.mvhd.getModificationTime());
   }

   public double getDuration() {
      return (double)this.mvhd.getDuration() / this.mvhd.getTimeScale();
   }

   public boolean hasMoreFrames() {
      for (Track track : this.tracks) {
         if (track.hasMoreFrames()) {
            return true;
         }
      }

      return false;
   }

   public Frame readNextFrame() throws IOException {
      Track track = null;

      for (Track t : this.tracks) {
         if (t.hasMoreFrames() && (track == null || t.getNextTimeStamp() < track.getNextTimeStamp())) {
            track = t;
         }
      }

      return track == null ? null : track.readNextFrame();
   }
}
