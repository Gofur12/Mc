package net.sourceforge.jaad.aac;

public interface AudioDecoderInfo {
   Profile getProfile();

   SampleFrequency getSampleFrequency();

   ChannelConfiguration getChannelConfiguration();
}
