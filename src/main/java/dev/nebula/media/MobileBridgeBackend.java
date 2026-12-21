package dev.nebula.media;

import dev.nebula.LyricsNebula;
import dev.nebula.config.ConfigManager;
import dev.nebula.config.NebulaConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class MobileBridgeBackend implements MediaBackend {
   private static final int DEFAULT_PORT = 8765;
   private static final int MAX_BODY_BYTES = 65536;
   private static final int MAX_COVER_BYTES = 4194304;
   private volatile boolean started = false;
   private volatile boolean closed = false;
   private volatile String status = "lyricsnebula.status.searching";
   private volatile String activeSourceApp = "";
   private volatile int httpPort = 8765;
   private volatile long pollIntervalMs = 1000L;
   private volatile List<String> bridgeUrls = new ArrayList<>();
   private volatile List<Path> watchFiles = new ArrayList<>();
   private volatile MobileBridgeBackend.TrackPayload httpPayload = null;
   private volatile MobileBridgeBackend.TrackPayload polledPayload = null;
   private volatile MobileBridgeBackend.TrackPayload filePayload = null;
   private String lastPolledSig = "";
   private final Map<Path, Long> fileMtimes = new HashMap<>();
   private volatile String activeCoverUrl = "";
   private volatile String cachedCoverUrl = "";
   private volatile byte[] cachedCoverBytes = null;
   private ServerSocket serverSocket;
   private Thread httpThread;
   private Thread pollThread;
   private final ConcurrentLinkedQueue<String> pendingCommands = new ConcurrentLinkedQueue<>();

   private synchronized void ensureStarted() {
      if (!this.started && !this.closed) {
         this.started = true;
         this.loadConfig();
         this.startHttpServer();
         if (!this.bridgeUrls.isEmpty()) {
            this.startPoller();
         }

         LyricsNebula.LOG.info("[LyricsNebula] Mobile Bridge ready on 127.0.0.1:{} (Zalith/Android mode)", this.httpPort);
      }
   }

   private Path safeConfigDir() {
      try {
         Path var1 = ConfigManager.dir();
         if (var1 != null) {
            return var1;
         }
      } catch (Throwable var4) {
      }

      Path var5 = Paths.get("config", "lyricsnebula");

      try {
         Files.createDirectories(var5);
      } catch (Throwable var3) {
      }

      return var5;
   }

   private void loadConfig() {
      ArrayList var1 = new ArrayList();
      ArrayList var2 = new ArrayList();
      int var3 = 8765;
      long var4 = 1000L;
      Path var6 = this.safeConfigDir();
      var2.add(var6.resolve("now_playing.json"));
      var2.add(Paths.get("/storage/emulated/0/LyricsNebula/now_playing.json"));
      var2.add(Paths.get("/sdcard/LyricsNebula/now_playing.json"));
      Path var7 = var6.resolve("mobile_bridge.json");
      String var8 = null;

      try {
         if (Files.exists(var7)) {
            var8 = Files.readString(var7, StandardCharsets.UTF_8);
         } else {
            try (InputStream var9 = MobileBridgeBackend.class.getResourceAsStream("/assets/lyricsnebula/mobile_bridge.json")) {
               if (var9 != null) {
                  var8 = new String(var9.readAllBytes(), StandardCharsets.UTF_8);

                  try {
                     Files.writeString(var7, var8, StandardCharsets.UTF_8);
                  } catch (Throwable var16) {
                  }
               }
            }
         }
      } catch (Throwable var19) {
         LyricsNebula.LOG.debug("[LyricsNebula] Could not read mobile_bridge.json", new Object[]{var19});
      }

      if (var8 != null && !var8.isBlank()) {
         try {
            JsonObject var21 = JsonParser.parseString(var8).getAsJsonObject();
            if (var21.has("httpPort") && !var21.get("httpPort").isJsonNull()) {
               int var10 = var21.get("httpPort").getAsInt();
               if (var10 > 1024 && var10 < 65535) {
                  var3 = var10;
               }
            }

            if (var21.has("pollIntervalMs") && !var21.get("pollIntervalMs").isJsonNull()) {
               var4 = Math.max(400L, Math.min(10000L, var21.get("pollIntervalMs").getAsLong()));
            }

            if (var21.has("bridgeUrls") && var21.get("bridgeUrls").isJsonArray()) {
               JsonArray var23 = var21.getAsJsonArray("bridgeUrls");

               for (int var11 = 0; var11 < var23.size(); var11++) {
                  String var12 = var23.get(var11).getAsString();
                  if (var12 != null && !var12.isBlank()) {
                     var1.add(var12.trim());
                  }
               }
            } else if (var21.has("bridgeUrl") && !var21.get("bridgeUrl").isJsonNull()) {
               String var22 = var21.get("bridgeUrl").getAsString();
               if (var22 != null && !var22.isBlank()) {
                  var1.add(var22.trim());
               }
            }

            if (var21.has("watchFiles") && var21.get("watchFiles").isJsonArray()) {
               JsonArray var24 = var21.getAsJsonArray("watchFiles");

               for (int var25 = 0; var25 < var24.size(); var25++) {
                  String var26 = var24.get(var25).getAsString();
                  if (var26 != null && !var26.isBlank()) {
                     Path var13 = Paths.get(var26.trim());
                     if (!var2.contains(var13)) {
                        var2.add(var13);
                     }
                  }
               }
            }
         } catch (Throwable var17) {
            LyricsNebula.LOG.warn("[LyricsNebula] Invalid mobile_bridge.json: {}", var17.toString());
         }
      } else {
         var1.add("http://127.0.0.1:3000/api/bridge/state");

         try {
            String var20 = "{\n  \"_info\": \"LyricsNebula Mobile Bridge for Zalith Launcher / Android\",\n  \"httpPort\": 8765,\n  \"pollIntervalMs\": 1000,\n  \"bridgeUrls\": [\"http://127.0.0.1:3000/api/bridge/state\"]\n}\n";
            Files.writeString(var7, var20, StandardCharsets.UTF_8);
         } catch (Throwable var14) {
         }
      }

      this.httpPort = var3;
      this.pollIntervalMs = var4;
      this.bridgeUrls = var1;
      this.watchFiles = var2;
   }

   private void startHttpServer() {
      try {
         ServerSocket var1 = new ServerSocket();
         var1.setReuseAddress(true);
         var1.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), this.httpPort), 8);
         this.serverSocket = var1;
         this.httpThread = new Thread(this::httpLoop, "LyricsNebula-MobileHTTP");
         this.httpThread.setDaemon(true);
         this.httpThread.start();
      } catch (Throwable var2) {
         LyricsNebula.LOG.warn("[LyricsNebula] Mobile HTTP receiver port " + this.httpPort + " unavailable: {}", var2.toString());
      }
   }

   private void httpLoop() {
      while (!this.closed && this.serverSocket != null && !this.serverSocket.isClosed()) {
         try {
            Socket var1 = this.serverSocket.accept();

            try {
               this.handleClient(var1);
            } finally {
               try {
                  var1.close();
               } catch (Throwable var11) {
               }
            }
         } catch (IOException var13) {
            if (!this.closed) {
               try {
                  Thread.sleep(100L);
               } catch (InterruptedException var10) {
                  return;
               }
            }
         }
      }
   }

   private void handleClient(Socket var1) throws IOException {
      var1.setSoTimeout(3000);
      InputStream var5 = var1.getInputStream();
      String var6 = readLine(var5);
      if (var6 != null && !var6.isEmpty()) {
         String[] var7 = var6.split(" ");
         String var8 = var7.length > 0 ? var7[0].toUpperCase(Locale.ROOT) : "GET";
         String var4;
         String var9 = var4 = var7.length > 1 ? var7[1] : "/";
         String var10 = "";
         int var11 = var4.indexOf(63);
         if (var11 >= 0) {
            var9 = var4.substring(0, var11);
            var10 = var4.substring(var11 + 1);
         }

         int var12 = 0;
         int var13 = 0;

         String var3;
         while ((var3 = readLine(var5)) != null && !var3.isEmpty() && var13++ < 64) {
            int var14 = var3.indexOf(58);
            if (var14 > 0 && "content-length".equals(var3.substring(0, var14).trim().toLowerCase(Locale.ROOT))) {
               try {
                  var12 = Math.min(65536, Math.max(0, Integer.parseInt(var3.substring(var14 + 1).trim())));
               } catch (NumberFormatException var18) {
               }
            }
         }

         if ("OPTIONS".equals(var8)) {
            writeResponse(var1, 204, "text/plain", "");
         } else {
            String var20 = "";
            if (var12 > 0 && ("POST".equals(var8) || "PUT".equals(var8))) {
               byte[] var2 = new byte[var12];
               int var15 = 0;

               int var16;
               while (var15 < var12 && (var16 = var5.read(var2, var15, var12 - var15)) >= 0) {
                  var15 += var16;
               }

               var20 = new String(var2, 0, var15, StandardCharsets.UTF_8);
            }

            if (!"/state".equals(var9) && !"/api/bridge/state".equals(var9)) {
               if ("/update".equals(var9)) {
                  Map<String, String> var23 = parseQuery(var10);
                  String var25 = var23.getOrDefault("action", "").toLowerCase(Locale.ROOT);
                  if (!"stop".equals(var25) && !"clear".equals(var25)) {
                     MobileBridgeBackend.TrackPayload var17 = payloadFromQuery(var23, this.httpPayload);
                     if (var17 != null) {
                        this.httpPayload = var17;
                        writeResponse(
                           var1, 200, "application/json", "{\"ok\":true,\"title\":" + jsonQuote(var17.title) + ",\"artist\":" + jsonQuote(var17.artist) + "}"
                        );
                     } else {
                        writeResponse(var1, 400, "application/json", "{\"ok\":false,\"error\":\"missing_title\"}");
                     }
                  } else {
                     this.httpPayload = null;
                     writeResponse(var1, 200, "application/json", "{\"ok\":true,\"cleared\":true}");
                  }
               } else if ("/command".equals(var9)) {
                  Object var19 = this.pendingCommands.poll();
                  writeResponse(var1, 200, "application/json", "{\"ok\":true,\"command\":" + jsonQuote((String)(var19 == null ? "" : var19)) + "}");
               } else {
                  writeResponse(var1, 200, "application/json", "{\"ok\":true,\"service\":\"LyricsNebula-MobileBridge\",\"port\":" + this.httpPort + "}");
               }
            } else if (!"POST".equals(var8) && !"PUT".equals(var8)) {
               MobileBridgeBackend.TrackPayload var22 = this.bestPayload();
               String var24 = "{\"ok\":true,\"mode\":\"mobile-bridge\",\"port\":"
                  + this.httpPort
                  + ",\"hasTrack\":"
                  + (var22 != null && !var22.title.isEmpty())
                  + ",\"title\":"
                  + jsonQuote(var22 != null ? var22.title : "")
                  + ",\"artist\":"
                  + jsonQuote(var22 != null ? var22.artist : "")
                  + ",\"playing\":"
                  + (var22 != null && var22.playing)
                  + "}";
               writeResponse(var1, 200, "application/json", var24);
            } else {
               MobileBridgeBackend.TrackPayload var21 = parseJsonPayload(var20);
               if (var21 != null) {
                  this.httpPayload = var21;
                  writeResponse(var1, 200, "application/json", "{\"ok\":true,\"mode\":\"mobile-bridge\",\"title\":" + jsonQuote(var21.title) + "}");
               } else {
                  writeResponse(var1, 400, "application/json", "{\"ok\":false,\"error\":\"invalid_payload\"}");
               }
            }
         }
      }
   }

   private void startPoller() {
      this.pollThread = new Thread(() -> {
         byte var1 = 0;

         while (!this.closed) {
            boolean var2 = false;

            for (String var4 : this.bridgeUrls) {
               if (this.closed) {
                  return;
               }

               try {
                  String var6 = httpGet(var4, 5000);
                  if (var6 != null && !var6.isBlank()) {
                     MobileBridgeBackend.TrackPayload var7 = parseJsonPayload(var6);
                     String var5;
                     if (var7 != null && !(var5 = var7.title + "|" + var7.artist + "|" + var7.playing + "|" + var7.updatedAtMs).equals(this.lastPolledSig)) {
                        this.lastPolledSig = var5;
                        this.polledPayload = var7;
                     }

                     var2 = true;
                  }
               } catch (SocketTimeoutException var8) {
               } catch (Throwable var9) {
               }
            }

            var1 = (byte)(var2 ? 0 : Math.min(4, var1 + 1));
            long var11 = this.pollIntervalMs + var1 * 750L;

            try {
               Thread.sleep(var11);
            } catch (InterruptedException var10) {
               return;
            }
         }
      }, "LyricsNebula-MobilePoller");
      this.pollThread.setDaemon(true);
      this.pollThread.start();
   }

   private void checkFiles() {
      for (Path var2 : this.watchFiles) {
         try {
            if (Files.exists(var2)) {
               long var3 = Files.getLastModifiedTime(var2).toMillis();
               Long var5 = this.fileMtimes.get(var2);
               if (var5 == null || var5 != var3) {
                  this.fileMtimes.put(var2, var3);
                  String var6 = Files.readString(var2, StandardCharsets.UTF_8);
                  MobileBridgeBackend.TrackPayload var7 = parseJsonPayload(var6);
                  if (var7 != null) {
                     this.filePayload = var7;
                  }
               }
            }
         } catch (Throwable var8) {
         }
      }
   }

   private MobileBridgeBackend.TrackPayload bestPayload() {
      MobileBridgeBackend.TrackPayload var2 = null;

      for (MobileBridgeBackend.TrackPayload var6 : new MobileBridgeBackend.TrackPayload[]{this.httpPayload, this.filePayload, this.polledPayload}) {
         if (var6 != null && !isIdlePlaceholder(var6) && (var2 == null || var6.receivedMonoNs > var2.receivedMonoNs)) {
            var2 = var6;
         }
      }

      return var2;
   }

   private static boolean isIdlePlaceholder(MobileBridgeBackend.TrackPayload var0) {
      if (var0.title != null && !var0.title.isBlank()) {
         String var2 = var0.title.trim().toLowerCase(Locale.ROOT);
         String var1 = var0.sourceRaw == null ? "" : var0.sourceRaw.trim().toLowerCase(Locale.ROOT);
         return "idle".equals(var1) ? true : "not playing".equals(var2) || "nothing playing".equals(var2) || "no track".equals(var2);
      } else {
         return true;
      }
   }

   @Override
   public boolean available() {
      return !this.closed;
   }

   @Override
   public Track poll(NebulaConfig.Source var1) {
      this.ensureStarted();
      this.checkFiles();
      Track var6 = NativeAudioPlayer.get().toModTrack();
      if (var6 != null && !var6.isEmpty()) {
         this.activeSourceApp = var6.sourceApp;
         this.status = var6.playing ? "lyricsnebula.status.playing" : "lyricsnebula.status.paused";
         return var6;
      }

      MobileBridgeBackend.TrackPayload var7 = this.bestPayload();
      Track var8 = SpotifyWeb.connected() ? SpotifyWeb.nowPlaying() : null;
      boolean var5 = var8 != null && !var8.isEmpty() && (var7 == null || var1 == NebulaConfig.Source.SPOTIFY || isSpotifySource(var7.sourceRaw) || var8.playing);
      if (var5) {
         this.activeSourceApp = "Spotify";
         String var17 = SpotifyWeb.coverUrl();
         if (var17 != null && !var17.isBlank()) {
            this.activeCoverUrl = var17;
         }

         this.status = var8.playing ? "lyricsnebula.status.playing" : "lyricsnebula.status.paused";
         return var8;
      } else {
         if (var7 == null) {
            this.status = "lyricsnebula.status.searching";
            this.activeSourceApp = "";
            return null;
         }

         String var4;
         this.activeSourceApp = var4 = normalizeSourceApp(var7.sourceRaw, var1);
         if (var7.coverUrl != null && !var7.coverUrl.isBlank()) {
            this.activeCoverUrl = var7.coverUrl;
         }

         String var10 = var7.title;
         String var11 = var7.artist;
         if (!"Spotify".equals(var4)
            && (var11.isBlank() || var11.equalsIgnoreCase("YouTube Music") || var11.equalsIgnoreCase("YouTube") || var11.equalsIgnoreCase("Unknown Artist"))) {
            String[] var12 = TitleCleaner.splitYoutube(var10, var11);
            if (!var12[0].isBlank()) {
               var11 = var12[0];
            }

            if (!var12[1].isBlank()) {
               var10 = var12[1];
            }
         }

         long var18 = var7.positionMs;
         if (var7.playing) {
            long var2 = var7.updatedAtMs > 0L ? var7.updatedAtMs : var7.receivedAtMs;
            long var14 = System.currentTimeMillis() - var2;
            if (var14 > 0L && var14 < 21600000L) {
               var18 += var14;
            }
         }

         if (var7.durationMs > 0L) {
            var18 = Math.min(var18, var7.durationMs);
         }

         long var16 = var7.updatedAtMs > 0L ? var7.updatedAtMs : var7.receivedAtMs;
         this.status = var7.playing ? "lyricsnebula.status.playing" : "lyricsnebula.status.paused";
         return new Track(var10, var11, var7.album, var7.durationMs, var18, var7.playing, var4, var7.positionMs, var16, System.nanoTime());
      }
   }

   @Override
   public byte[] cover() {
      byte[] var1;
      if (NativeAudioPlayer.get().isActive() && (var1 = NativeAudioPlayer.get().coverBytes()) != null && var1.length > 0) {
         return var1;
      }

      String var2 = this.activeCoverUrl;
      if (var2 == null || var2.isBlank()) {
         var2 = SpotifyWeb.coverUrl();
      }

      if (var2 == null || var2.isBlank()) {
         return null;
      }

      if (var2.equals(this.cachedCoverUrl) && this.cachedCoverBytes != null) {
         return this.cachedCoverBytes;
      }

      byte[] var3 = null;

      try {
         if (var2.startsWith("data:image/")) {
            int var4 = var2.indexOf(44);
            if (var4 > 0) {
               var3 = Base64.getDecoder().decode(var2.substring(var4 + 1));
            }
         } else if (!var2.startsWith("http://") && !var2.startsWith("https://")) {
            Path var6 = Paths.get(var2);
            if (Files.exists(var6) && Files.size(var6) <= 4194304L) {
               var3 = Files.readAllBytes(var6);
            }
         } else {
            var3 = httpGetBytes(var2, 5000);
         }
      } catch (Throwable var5) {
      }

      if (var3 != null && var3.length > 0 && var3.length <= 4194304) {
         this.cachedCoverUrl = var2;
         this.cachedCoverBytes = var3;
         return var3;
      } else {
         return null;
      }
   }

   @Override
   public void playPause() {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().playPause();
      } else if (SpotifyWeb.connected() && ("Spotify".equals(this.activeSourceApp) || this.activeSourceApp.isEmpty())) {
         SpotifyWeb.command("PUT", SpotifyWeb.isPlaying() ? "pause" : "play");
      } else {
         this.pendingCommands.add("play_pause");
         NativeMusicHub.sendMacroCommand("play_pause", "");
      }
   }

   @Override
   public void next() {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().next();
      } else if (!SpotifyWeb.connected() || !"Spotify".equals(this.activeSourceApp) && !this.activeSourceApp.isEmpty()) {
         this.pendingCommands.add("next");
         NativeMusicHub.sendMacroCommand("next", "");
      } else {
         SpotifyWeb.command("POST", "next");
      }
   }

   @Override
   public void previous() {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().previous();
      } else if (!SpotifyWeb.connected() || !"Spotify".equals(this.activeSourceApp) && !this.activeSourceApp.isEmpty()) {
         this.pendingCommands.add("previous");
         NativeMusicHub.sendMacroCommand("previous", "");
      } else {
         SpotifyWeb.command("POST", "previous");
      }
   }

   @Override
   public int repeatMode() {
      return NativeAudioPlayer.get().isActive() ? NativeAudioPlayer.get().repeatMode() : -1;
   }

   @Override
   public void setRepeat(int var1) {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().setRepeatMode(var1);
      }
   }

   @Override
   public void seek(long var1) {
      if (NativeAudioPlayer.get().isActive()) {
         NativeAudioPlayer.get().seek(var1);
      } else if (!SpotifyWeb.connected() || !"Spotify".equals(this.activeSourceApp) && !this.activeSourceApp.isEmpty()) {
         this.pendingCommands.add("seek:" + Math.max(0L, var1));
      } else {
         SpotifyWeb.command("PUT", "seek?position_ms=" + Math.max(0L, var1));
      }
   }

   @Override
   public String statusKey() {
      return this.status;
   }

   @Override
   public void close() {
      this.closed = true;

      try {
         if (this.serverSocket != null) {
            this.serverSocket.close();
         }
      } catch (Throwable var2) {
      }

      if (this.httpThread != null) {
         this.httpThread.interrupt();
      }

      if (this.pollThread != null) {
         this.pollThread.interrupt();
      }
   }

   private static boolean isSpotifySource(String var0) {
      return var0 != null && var0.toLowerCase(Locale.ROOT).contains("spotify");
   }

   private static String normalizeSourceApp(String var0, NebulaConfig.Source var1) {
      String var2 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT);
      if (var2.contains("spotify")) {
         return "Spotify";
      } else if (var2.contains("youtube-music")
         || var2.contains("youtube_music")
         || var2.contains("ytmusic")
         || var2.contains("yt music")
         || var2.contains("youtube.music")) {
         return "YT Music";
      } else if (var2.contains("youtube") || var2.contains("browser") || var2.contains("chrome")) {
         return "Browser";
      } else if (var1 == NebulaConfig.Source.YTMUSIC) {
         return "YT Music";
      } else {
         return var1 == NebulaConfig.Source.YOUTUBE ? "Browser" : "Spotify";
      }
   }

   private static MobileBridgeBackend.TrackPayload payloadFromQuery(Map<String, String> var0, MobileBridgeBackend.TrackPayload var1) {
      String var4 = sanitizeField(firstNonBlank((String)var0.get("title"), (String)var0.get("track"), (String)var0.get("trackName"), ""));
      if (var4.isBlank()) {
         return null;
      }

      MobileBridgeBackend.TrackPayload var5 = new MobileBridgeBackend.TrackPayload();
      var5.title = var4;
      var5.artist = sanitizeField(firstNonBlank((String)var0.get("artist"), (String)var0.get("artistName"), (String)var0.get("text"), ""));
      var5.album = sanitizeField(firstNonBlank((String)var0.get("album"), (String)var0.get("albumName"), ""));
      var5.sourceRaw = sanitizeField(
         firstNonBlank((String)var0.get("source"), (String)var0.get("sourceApp"), (String)var0.get("app"), (String)var0.get("package"), "mobile")
      );
      var5.coverUrl = sanitizeField(firstNonBlank((String)var0.get("cover"), (String)var0.get("albumArt"), (String)var0.get("coverUrl"), ""));
      var5.durationMs = parseTimeToMs(firstNonBlank((String)var0.get("durationMs"), (String)var0.get("duration"), (String)var0.get("dur"), "0"), false);
      var5.positionMs = parseTimeToMs(firstNonBlank((String)var0.get("positionMs"), (String)var0.get("pos"), (String)var0.get("currentTime"), "0"), false);
      String var6 = firstNonBlank((String)var0.get("playing"), (String)var0.get("isPlaying"), "true").toLowerCase(Locale.ROOT);
      var5.playing = !"false".equals(var6) && !"0".equals(var6) && !"paused".equals(var6);
      long var2;
      var5.updatedAtMs = var2 = System.currentTimeMillis();
      var5.receivedAtMs = var2;
      var5.receivedMonoNs = System.nanoTime();
      if (var1 != null && var5.title.equals(var1.title) && var5.artist.equals(var1.artist) && var5.durationMs == 0L) {
         var5.durationMs = var1.durationMs;
      }

      return var5;
   }

   private static MobileBridgeBackend.TrackPayload parseJsonPayload(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            JsonElement var6 = JsonParser.parseString(var0);
            if (!var6.isJsonObject()) {
               return null;
            }

            JsonObject var7 = var6.getAsJsonObject();
            if (var7.has("state") && var7.get("state").isJsonObject()) {
               var7 = var7.getAsJsonObject("state");
            }

            String var5;
            if ((var5 = sanitizeField(strField(var7, "title", "track", "trackName", "name"))).isBlank()) {
               return null;
            }

            MobileBridgeBackend.TrackPayload var8 = new MobileBridgeBackend.TrackPayload();
            var8.title = var5;
            var8.artist = sanitizeField(strField(var7, "artist", "artistName", "author"));
            var8.album = sanitizeField(strField(var7, "album", "albumName"));
            var8.sourceRaw = sanitizeField(strField(var7, "source", "sourceApp", "app", "package"));
            var8.coverUrl = sanitizeField(strField(var7, "albumArt", "coverUrl", "cover", "artwork"));
            if (var7.has("durationMs") && !var7.get("durationMs").isJsonNull()) {
               var8.durationMs = Math.max(0L, var7.get("durationMs").getAsLong());
            } else if (var7.has("duration") && !var7.get("duration").isJsonNull()) {
               double var3 = var7.get("duration").getAsDouble();
               long var9 = var8.durationMs = var3 > 10000.0 ? Math.round(var3) : Math.round(var3 * 1000.0);
            }

            if (var7.has("positionMs") && !var7.get("positionMs").isJsonNull()) {
               var8.positionMs = Math.max(0L, var7.get("positionMs").getAsLong());
            } else if (var7.has("currentTime") && !var7.get("currentTime").isJsonNull()) {
               double var13 = var7.get("currentTime").getAsDouble();
               var8.positionMs = var13 > 10000.0 ? Math.round(var13) : Math.round(var13 * 1000.0);
            } else if (var7.has("position") && !var7.get("position").isJsonNull()) {
               double var12 = var7.get("position").getAsDouble();
               long var14 = var8.positionMs = var12 > 10000.0 ? Math.round(var12) : Math.round(var12 * 1000.0);
            }

            var8.playing = var7.has("isPlaying") && !var7.get("isPlaying").isJsonNull()
               ? boolVal(var7.get("isPlaying"))
               : (var7.has("playing") && !var7.get("playing").isJsonNull() ? boolVal(var7.get("playing")) : true);
            long var15 = System.currentTimeMillis();
            long var1;
            var8.updatedAtMs = var7.has("updatedAt") && !var7.get("updatedAt").isJsonNull()
               ? ((var1 = var7.get("updatedAt").getAsLong()) > 0L ? var1 : var15)
               : var15;
            var8.receivedAtMs = var15;
            var8.receivedMonoNs = System.nanoTime();
            return var8;
         } catch (Throwable var11) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean boolVal(JsonElement var0) {
      try {
         return var0.getAsBoolean();
      } catch (Throwable var3) {
         String var2 = var0.getAsString().toLowerCase(Locale.ROOT);
         return "true".equals(var2) || "1".equals(var2) || "playing".equals(var2);
      }
   }

   private static String strField(JsonObject var0, String... var1) {
      for (String var5 : var1) {
         if (var0.has(var5) && !var0.get(var5).isJsonNull()) {
            try {
               String var6 = var0.get(var5).getAsString();
               if (var6 != null && !var6.isBlank()) {
                  return var6;
               }
            } catch (Throwable var7) {
            }
         }
      }

      return "";
   }

   private static String sanitizeField(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.trim();
      return (!var1.startsWith("{") || !var1.endsWith("}"))
            && (!var1.startsWith("[") || !var1.endsWith("]") || var1.contains(" "))
            && (!var1.startsWith("%") || var1.length() >= 32 || var1.contains(" "))
         ? var1
         : "";
   }

   private static String firstNonBlank(String... var0) {
      for (String var4 : var0) {
         if (var4 != null && !var4.isBlank()) {
            return var4;
         }
      }

      return "";
   }

   private static long parseTimeToMs(String var0, boolean var1) {
      if (var0 != null && !var0.isBlank()) {
         try {
            double var2 = Double.parseDouble(var0.trim());
            if (var2 <= 0.0) {
               return 0L;
            } else {
               return !var1 && !(var2 > 10000.0) ? Math.round(var2 * 1000.0) : Math.round(var2);
            }
         } catch (NumberFormatException var4) {
            return 0L;
         }
      } else {
         return 0L;
      }
   }

   private static String httpGet(String var0, int var1) throws IOException {
      int var2 = var1 > 0 ? Math.min(5000, Math.max(4000, var1)) : 5000;
      HttpURLConnection var3 = (HttpURLConnection)URI.create(var0).toURL().openConnection();
      var3.setConnectTimeout(4000);
      var3.setReadTimeout(var2);
      var3.setRequestMethod("GET");
      var3.setRequestProperty("Accept", "application/json");

      try {
         int var4 = var3.getResponseCode();
         if (var4 < 200 || var4 >= 300) {
            return null;
         }

         try (InputStream var5 = var3.getInputStream()) {
            return var5 == null ? null : new String(var5.readNBytes(65536), StandardCharsets.UTF_8);
         }
      } catch (SocketTimeoutException var15) {
         return null;
      } finally {
         var3.disconnect();
      }
   }

   private static byte[] httpGetBytes(String var0, int var1) throws IOException {
      if (var0 != null && !var0.isBlank()) {
         int var2 = var1 > 0 ? Math.min(5000, Math.max(4000, var1)) : 5000;
         String var3 = var0;

         for (int var4 = 0; var4 < 5; var4++) {
            HttpURLConnection var5 = (HttpURLConnection)URI.create(var3).toURL().openConnection();
            var5.setInstanceFollowRedirects(false);
            var5.setConnectTimeout(4000);
            var5.setReadTimeout(var2);
            var5.setRequestMethod("GET");
            var5.setRequestProperty("Accept", "image/*,*/*");

            try {
               int var6 = var5.getResponseCode();
               if (var6 < 300 || var6 >= 400) {
                  if (var6 >= 200 && var6 < 300) {
                     long var24 = var5.getContentLengthLong();
                     if (var24 > 4194304L) {
                        return null;
                     }

                     try (InputStream var9 = var5.getInputStream()) {
                        if (var9 == null) {
                           return null;
                        }

                        ByteArrayOutputStream var10 = new ByteArrayOutputStream(16384);
                        byte[] var11 = new byte[8192];
                        int var12 = 0;

                        int var13;
                        while ((var13 = var9.read(var11)) >= 0) {
                           if ((var12 += var13) > 4194304) {
                              return null;
                           }

                           var10.write(var11, 0, var13);
                        }

                        return var10.toByteArray();
                     }
                  }

                  return null;
               }

               String var7 = var5.getHeaderField("Location");
               if (var7 == null || var7.isBlank()) {
                  return null;
               }

               var3 = URI.create(var3).resolve(var7).toString();
            } catch (SocketTimeoutException var22) {
               return null;
            } finally {
               var5.disconnect();
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static String readLine(InputStream var0) throws IOException {
      StringBuilder var2 = new StringBuilder();

      int var1;
      while ((var1 = var0.read()) != -1 && var1 != 10) {
         if (var1 != 13) {
            var2.append((char)var1);
            if (var2.length() < 8192) {
            }
         }
      }

      return var1 == -1 && var2.isEmpty() ? null : var2.toString();
   }

   private static void writeResponse(Socket var0, int var1, String var2, String var3) throws IOException {
      byte[] var4 = var3.getBytes(StandardCharsets.UTF_8);
      String var5 = "HTTP/1.1 "
         + var1
         + " OK\r\nContent-Type: "
         + var2
         + "; charset=utf-8\r\nContent-Length: "
         + var4.length
         + "\r\nAccess-Control-Allow-Origin: *\r\nAccess-Control-Allow-Methods: GET, POST, OPTIONS\r\nAccess-Control-Allow-Headers: Content-Type\r\nConnection: close\r\n\r\n";
      OutputStream var6 = var0.getOutputStream();
      var6.write(var5.getBytes(StandardCharsets.US_ASCII));
      if (var4.length > 0) {
         var6.write(var4);
      }

      var6.flush();
   }

   private static Map<String, String> parseQuery(String var0) {
      HashMap var1 = new HashMap();
      if (var0 != null && !var0.isEmpty()) {
         for (String var5 : var0.split("&")) {
            int var6 = var5.indexOf(61);
            if (var6 > 0) {
               try {
                  String var7 = URLDecoder.decode(var5.substring(0, var6), StandardCharsets.UTF_8);
                  String var8 = URLDecoder.decode(var5.substring(var6 + 1), StandardCharsets.UTF_8);
                  var1.put(var7, var8);
               } catch (IllegalArgumentException var9) {
               }
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static String jsonQuote(String var0) {
      if (var0 == null) {
         return "\"\"";
      }

      StringBuilder var1 = new StringBuilder("\"");

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         switch (var3) {
            case '\t':
               var1.append("\\t");
               break;
            case '\n':
               var1.append("\\n");
               break;
            case '\r':
               var1.append("\\r");
               break;
            case '"':
               var1.append("\\\"");
               break;
            case '\\':
               var1.append("\\\\");
               break;
            default:
               if (var3 < ' ') {
                  var1.append(String.format("\\u%04x", var3));
               } else {
                  var1.append(var3);
               }
         }
      }

      var1.append("\"");
      return var1.toString();
   }

   private static final class TrackPayload {
      String title = "";
      String artist = "";
      String album = "";
      long durationMs = 0L;
      long positionMs = 0L;
      boolean playing = false;
      String sourceRaw = "";
      String coverUrl = "";
      long updatedAtMs = 0L;
      long receivedAtMs = 0L;
      long receivedMonoNs = 0L;
   }
}
