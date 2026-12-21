package dev.nebulamusicmusic.lib.jaad.aac;

public interface AudioDecoderInfo {
   Profile getProfile();

   SampleFrequency getSampleFrequency();

   ChannelConfiguration getChannelConfiguration();
}
