package dev.nebulamusicmusic.lib.jaad.spi.javasound;

import java.io.BufferedInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.sound.sampled.AudioFormat.Encoding;
import javax.sound.sampled.spi.AudioFileReader;
import dev.nebulamusicmusic.lib.jaad.SampleBuffer;
import dev.nebulamusicmusic.lib.jaad.aac.Decoder;
import dev.nebulamusicmusic.lib.jaad.aac.DecoderConfig;
import dev.nebulamusicmusic.lib.jaad.adts.ADTSDemultiplexer;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4Container;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4Exception;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.api.AudioTrack;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Frame;
import dev.nebulamusicmusic.lib.jaad.mp4.api.MetaData;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Movie;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Track;
import dev.nebulamusicmusic.lib.jaad.util.Utils;

public class AACAudioFileReader extends AudioFileReader {
   private static AACAudioInputStream decodeAACAudioInputStream(InputStream in, Map<String, Object> fileProperties, Map<String, Object> formatProperties) throws IOException {
      return (AACAudioInputStream)decodeAACAudio(in, fileProperties, formatProperties, false);
   }

   private static AudioFileFormat decodeAACAudioFileFormat(InputStream in, Map<String, Object> fileProperties, Map<String, Object> formatProperties) throws IOException {
      return (AudioFileFormat)decodeAACAudio(in, fileProperties, formatProperties, true);
   }

   private static Object decodeAACAudio(InputStream in, Map<String, Object> fileProperties, Map<String, Object> formatProperties, boolean fileFormat) throws IOException {
      ADTSDemultiplexer adts = new ADTSDemultiplexer(in);
      Decoder decoder = Decoder.create(adts.getDecoderInfo());
      SampleBuffer sampleBuffer = new SampleBuffer(decoder.getAudioFormat());
      dumpDecoderConfigProperties(decoder.getConfig(), formatProperties);
      AudioFormat audioFormat = dumpSampleBufferProperties(sampleBuffer, formatProperties);
      if (fileFormat) {
         int frames = 1;

         try {
            while (true) {
               adts.skipNextFrame();
               frames++;
            }
         } catch (EOFException var11) {
            double lengthInSeconds = (double)frames * decoder.getConfig().getSampleLength() / decoder.getConfig().getSampleFrequency().getFrequency();
            fileProperties.put("duration", (long)(lengthInSeconds * 1000000.0));
            return new AudioFileFormat(AACAudioFileFormatType.AAC, audioFormat, -1, fileProperties);
         }
      } else {
         return new AACAudioInputStream(adts, decoder, sampleBuffer, in, audioFormat, -1L);
      }
   }

   private static void dumpDecoderConfigProperties(DecoderConfig config, Map<String, Object> formatProperties) {
      formatProperties.put("aac.samplelength", config.getSampleLength());
      formatProperties.put("aac.framelength", config.getFrameLength());
      formatProperties.put("aac.channelcount", config.getChannelCount());
      formatProperties.put("aac.corecoderdelay", config.getCoreCoderDelay());
      formatProperties.put("aac.dependsoncoreorder", config.isDependsOnCoreCoder());
      formatProperties.put("aac.ps", config.isPSEnabled());
      formatProperties.put("aac.sbr", config.isSBREnabled());
      formatProperties.put("aac.smallframe", config.isSmallFrameUsed());
      formatProperties.put("aac.scalefactorresilience", config.isScalefactorResilienceUsed());
      formatProperties.put("aac.sectiondataresilience", config.isSectionDataResilienceUsed());
      formatProperties.put("aac.spectraldataresilience", config.isSpectralDataResilienceUsed());
   }

   private static AudioFormat dumpSampleBufferProperties(SampleBuffer sampleBuffer, Map<String, Object> formatProperties) {
      double bitrate = sampleBuffer.getBitrate();
      int sampleRate = sampleBuffer.getSampleRate();
      int bitsPerSample = sampleBuffer.getBitsPerSample();
      int channels = sampleBuffer.getChannels();
      boolean bigEndian = sampleBuffer.isBigEndian();
      formatProperties.put("bitrate", bitrate);
      formatProperties.put("samplerate", sampleRate);
      formatProperties.put("samplesizeinbits", bitsPerSample);
      formatProperties.put("channels", channels);
      formatProperties.put("bigendian", bigEndian);
      return new AudioFormat(
         Encoding.PCM_SIGNED, sampleRate, bitsPerSample, channels, frameSize(channels, bitsPerSample), sampleRate, bigEndian, formatProperties
      );
   }

   private static int frameSize(int channels, int sampleSizeInBits) {
      return channels != -1 && sampleSizeInBits != -1 ? (sampleSizeInBits + 7) / 8 * channels : -1;
   }

   private static MP4AudioInputStream decodeMP4AudioInputStream(MP4InputStream in, Map<String, Object> fileProperties, Map<String, Object> formatProperties) throws IOException, UnsupportedAudioFileException {
      return (MP4AudioInputStream)decodeMP4Audio(in, fileProperties, formatProperties, false);
   }

   private static AudioFileFormat decodeMP4AudioFileFormat(MP4InputStream in, Map<String, Object> fileProperties, Map<String, Object> formatProperties) throws IOException, UnsupportedAudioFileException {
      return (AudioFileFormat)decodeMP4Audio(in, fileProperties, formatProperties, true);
   }

   private static Object decodeMP4Audio(MP4InputStream in, Map<String, Object> fileProperties, Map<String, Object> formatProperties, boolean fileFormat) throws IOException, UnsupportedAudioFileException {
      MP4Container mp4;
      try {
         mp4 = new MP4Container(in);
      } catch (MP4Exception e) {
         throw new UnsupportedAudioFileException(e.getMessage());
      }

      Movie movie = mp4.getMovie();
      fileProperties.put("duration", (long)(movie.getDuration() * 1000000.0));
      fileProperties.put("mp4.creationtime", movie.getCreationTime());
      fileProperties.put("mp4.modificationtime", movie.getModificationTime());
      fileProperties.put("mp4.containsmetadata", movie.containsMetaData());
      if (movie.containsMetaData()) {
         MetaData metaData = movie.getMetaData();

         for (Entry<MetaData.Field<?>, Object> entry : metaData.getAll().entrySet()) {
            fileProperties.put(entry.getKey().getName().replaceAll(" ", "").toLowerCase(Locale.ROOT), entry.getValue());
         }
      }

      List<Track> tracks = movie.getTracks(AudioTrack.AudioCodec.AAC);
      if (tracks.isEmpty()) {
         throw new IOException("movie does not contain any AAC track");
      }

      AudioTrack track = (AudioTrack)tracks.get(0);
      Decoder decoder = Decoder.create(track.getDecoderSpecificInfo().getData());
      if (!track.hasMoreFrames()) {
         throw new IOException("no valid frame exists");
      }

      Frame frame = track.readNextFrame();
      if (frame == null) {
         throw new IOException("no valid frame exists");
      }

      SampleBuffer sampleBuffer = new SampleBuffer();
      decoder.decodeFrame(frame.getData(), sampleBuffer);
      dumpDecoderConfigProperties(decoder.getConfig(), formatProperties);
      AudioFormat audioFormat = dumpSampleBufferProperties(sampleBuffer, formatProperties);
      return fileFormat
         ? new AudioFileFormat(AACAudioFileFormatType.MP4_AAC, audioFormat, -1, fileProperties)
         : new MP4AudioInputStream(track, decoder, sampleBuffer, in, audioFormat, -1L);
   }

   @Override
   public AudioFileFormat getAudioFileFormat(InputStream in) throws UnsupportedAudioFileException, IOException {
      if (in instanceof MP4InputStream && ((MP4InputStream)in).seekSupported()) {
         ((MP4InputStream)in).seek(0L);
         if (isMP4(in)) {
            ((MP4InputStream)in).seek(0L);
            return decodeMP4AudioFileFormat((MP4InputStream)in, new HashMap<>(), new HashMap<>());
         }
      }

      in.mark(1000);

      try {
         if (isMP4(in)) {
            in.reset();
            return decodeMP4AudioFileFormat(MP4InputStream.open(in), new HashMap<>(), new HashMap<>());
         }

         try {
            return decodeAACAudioFileFormat(in, new HashMap<>(), new HashMap<>());
         } catch (IOException e) {
            throw new UnsupportedAudioFileException();
         }
      } catch (UnsupportedAudioFileException e) {
         in.reset();
         throw e;
      }
   }

   private static boolean isMP4(InputStream in) throws IOException {
      byte[] head = new byte[12];
      Utils.readNBytes(in, head);
      boolean isMP4;
      if (new String(head, 4, 4).equals("ftyp")) {
         isMP4 = true;
      } else if (head[0] == 82 && head[1] == 73 && head[2] == 70 && head[3] == 70 && head[8] == 87 && head[9] == 65 && head[10] == 86 && head[11] == 69) {
         isMP4 = false;
      } else if (head[0] == 46 && head[1] == 115 && head[2] == 110 && head[3] == 100) {
         isMP4 = false;
      } else if (head[0] == 70 && head[1] == 79 && head[2] == 82 && head[3] == 77 && head[8] == 65 && head[9] == 73 && head[10] == 70 && head[11] == 70) {
         isMP4 = false;
      } else if (head[0] == 77 | head[0] == 109 && head[1] == 65 | head[1] == 97 && head[2] == 67 | head[2] == 99) {
         isMP4 = false;
      } else if (head[0] == 70 | head[0] == 102 && head[1] == 76 | head[1] == 108 && head[2] == 65 | head[2] == 97 && head[3] == 67 | head[3] == 99) {
         isMP4 = false;
      } else if (head[0] == 73 | head[0] == 105 && head[1] == 67 | head[1] == 99 && head[2] == 89 | head[2] == 121) {
         isMP4 = false;
      } else if (head[0] == 79 | head[0] == 111 && head[1] == 71 | head[1] == 103 && head[2] == 71 | head[2] == 103) {
         isMP4 = false;
      } else {
         isMP4 = false;
      }

      return isMP4;
   }

   private AudioFileFormat getAudioFileFormatAndClose(InputStream in) throws UnsupportedAudioFileException, IOException {
      if (!in.markSupported()) {
         in = new BufferedInputStream(in);
      }

      try {
         return this.getAudioFileFormat(in);
      } finally {
         in.close();
      }
   }

   @Override
   public AudioFileFormat getAudioFileFormat(URL url) throws UnsupportedAudioFileException, IOException {
      return this.getAudioFileFormatAndClose(url.openStream());
   }

   @Override
   public AudioFileFormat getAudioFileFormat(File file) throws UnsupportedAudioFileException, IOException {
      return this.getAudioFileFormatAndClose(Files.newInputStream(file.toPath(), StandardOpenOption.READ));
   }

   @Override
   public AudioInputStream getAudioInputStream(InputStream in) throws UnsupportedAudioFileException, IOException, IllegalArgumentException {
      if (!(in instanceof MP4InputStream) && !in.markSupported()) {
         throw new IllegalArgumentException("in.markSupported() == false");
      }

      try {
         if (in instanceof MP4InputStream) {
            ((MP4InputStream)in).seek(0L);
            return decodeMP4AudioInputStream((MP4InputStream)in, new HashMap<>(), new HashMap<>());
         }

         in.mark(1000);

         try {
            if (isMP4(in)) {
               in.reset();
               return decodeMP4AudioInputStream(MP4InputStream.open(in), new HashMap<>(), new HashMap<>());
            }

            try {
               return decodeAACAudioInputStream(in, new HashMap<>(), new HashMap<>());
            } catch (IOException e) {
               throw new UnsupportedAudioFileException();
            }
         } catch (UnsupportedAudioFileException e) {
            in.reset();
            throw e;
         }
      } catch (IOException e) {
         if ("movie does not contain any AAC track".equals(e.getMessage())) {
            throw new UnsupportedAudioFileException("movie does not contain any AAC track");
         } else {
            throw e;
         }
      }
   }

   @Override
   public AudioInputStream getAudioInputStream(URL url) throws UnsupportedAudioFileException, IOException {
      InputStream in = url.openStream();

      try {
         return this.getAudioInputStream(in.markSupported() ? in : new BufferedInputStream(in));
      } catch (UnsupportedAudioFileException | IOException e) {
         in.close();
         throw e;
      }
   }

   @Override
   public AudioInputStream getAudioInputStream(File file) throws UnsupportedAudioFileException, IOException {
      try {
         InputStream in = Files.newInputStream(file.toPath(), StandardOpenOption.READ);
         if (isMP4(in)) {
            in.close();
            return decodeMP4AudioInputStream(MP4InputStream.open(new RandomAccessFile(file, "r")), new HashMap<>(), new HashMap<>());
         }

         try {
            return decodeAACAudioInputStream(in, new HashMap<>(), new HashMap<>());
         } catch (IOException e) {
            throw new UnsupportedAudioFileException();
         }
      } catch (IOException e) {
         if ("movie does not contain any AAC track".equals(e.getMessage())) {
            throw new UnsupportedAudioFileException("movie does not contain any AAC track");
         } else {
            throw e;
         }
      }
   }
}
