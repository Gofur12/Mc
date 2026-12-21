package dev.nebulamusicmusic.lib.jaad.spi.javasound;

import java.io.IOException;
import java.io.InputStream;
import javax.sound.sampled.AudioFormat;
import dev.nebulamusicmusic.lib.jaad.SampleBuffer;
import dev.nebulamusicmusic.lib.jaad.aac.Decoder;
import dev.nebulamusicmusic.lib.jaad.mp4.api.AudioTrack;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Frame;

class MP4AudioInputStream extends AsynchronousAudioInputStream {
   private final AudioTrack track;
   private final Decoder decoder;
   private final SampleBuffer sampleBuffer;
   static final String ERROR_MESSAGE_AAC_TRACK_NOT_FOUND = "movie does not contain any AAC track";

   MP4AudioInputStream(AudioTrack track, Decoder decoder, SampleBuffer sampleBuffer, InputStream in, AudioFormat format, long length) throws IOException {
      super(in, format, length);
      this.track = track;
      this.decoder = decoder;
      this.sampleBuffer = sampleBuffer;
   }

   @Override
   public void execute() {
      this.decodeFrame();
      if (this.buffer.isOpen()) {
         this.buffer.write(this.sampleBuffer.getData());
      }
   }

   private void decodeFrame() {
      if (!this.track.hasMoreFrames()) {
         this.buffer.close();
      } else {
         try {
            Frame frame = this.track.readNextFrame();
            if (frame == null) {
               this.buffer.close();
               return;
            }

            this.decoder.decodeFrame(frame.getData(), this.sampleBuffer);
         } catch (IOException e) {
            this.buffer.close();
         }
      }
   }
}
