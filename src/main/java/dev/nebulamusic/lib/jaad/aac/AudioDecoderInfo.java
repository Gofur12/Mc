package dev.nebulamusic.lib.jaad.aac;

public interface AudioDecoderInfo {
   Profile getProfile();

   SampleFrequency getSampleFrequency();

   ChannelConfiguration getChannelConfiguration();
}
