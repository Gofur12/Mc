package dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder;

public interface Control {
   void start();

   void stop();

   boolean isPlaying();

   void pause();

   boolean isRandomAccess();

   double getPosition();

   void setPosition(double var1);
}
