package dev.nebula;

import net.minecraft.class_2960;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LyricsNebula {
   public static final String MOD_ID = "lyricsnebula";
   public static final String NAME = "Nebula";
   public static final String VERSION_LABEL = "v1.6";
   public static final String CREDIT_DC = "Nebula Client";
   public static final String SERVER_URL = "https://github.com/Gofur12/nebula";
   public static final String CREDIT_SERVER = "Nebula Client";
   public static final Logger LOG = LoggerFactory.getLogger("Nebula");

   private LyricsNebula() {
   }

   public static class_2960 id(String var0) {
      return class_2960.method_60655("lyricsnebula", var0);
   }
}
