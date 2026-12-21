package dev.nebulamusic.lib.jaad.aac;

public class EOSException extends AACException {
   public EOSException(String message) {
      super(message);
   }

   public EOSException(Throwable cause) {
      super(cause);
   }
}
