package Dev.lyricszymu.media;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.util.Http;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.BindException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.class_156;

public final class SpotifyWeb {
   public static final String REDIRECT = "http://127.0.0.1:8789/callback";
   private static final int MAX_SPOTIFY_CONFIG_BYTES = 65536;
   private static final String SCOPES = "user-read-playback-state user-read-currently-playing user-modify-playback-state user-library-read playlist-read-private user-read-recently-played";
   private static final AtomicLong loginGeneration = new AtomicLong();
   private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-SpotifyAction");
      var1.setDaemon(true);
      return var1;
   });
   private static String clientId = "";
   private static String refresh = "";
   private static String access = "";
   private static long accessUntil;
   private static volatile String state = "off";
   private static volatile String error = "";
   private static boolean loaded;
   private static volatile String sTitle = "";
   private static volatile String sArtist = "";
   private static volatile String sAlbum = "";
   private static volatile String sCover = "";
   private static volatile long sPos = -1L;
   private static volatile long sAt;
   private static volatile long sDur;
   private static volatile boolean sPlaying;
   private static volatile boolean sShuffle;
   private static volatile int sVolumePercent = -1;
   private static volatile int sUnmuteVolume = 70;
   private static volatile boolean sMuted;
   private static volatile String sDeviceId = "";
   private static volatile String sDeviceName = "";
   private static volatile String selectedDeviceId = "";
   private static long nextPoll;
   private static int fails;
   private static boolean threadStarted;
   private static volatile String pendingVerifier = "";
   private static volatile String pendingStateTag = "";
   private static volatile String lastAuthUrl = "";
   private static volatile List<SpotifyWeb.Item> items = Collections.emptyList();
   private static volatile List<SpotifyWeb.Device> devices = Collections.emptyList();
   private static volatile boolean busy = false;
   private static volatile String uiMessage = "";
   private static volatile String activeView = "search";
   private static volatile String lastQuery = "";
   private static volatile int pendingVolPct = -1;
   private static volatile long lastVolSentMs = 0L;

   private SpotifyWeb() {
   }

   public static synchronized String clientId() {
      load();
      return clientId;
   }

   public static synchronized void setClientId(String var0) {
      load();
      var0 = var0 == null ? "" : var0.trim();
      if (!var0.equals(clientId)) {
         loginGeneration.incrementAndGet();
         pendingVerifier = "";
         pendingStateTag = "";
         lastAuthUrl = "";
         busy = false;
         clientId = var0;
         refresh = "";
         access = "";
         accessUntil = 0L;
         state = "off";
         save();
      }
   }

   public static boolean connected() {
      load();
      return !refresh.isEmpty();
   }

   public static String state() {
      load();
      return !refresh.isEmpty() && !"error".equals(state) ? "on" : state;
   }

   public static String error() {
      return error;
   }

   public static String lastAuthUrl() {
      return lastAuthUrl;
   }

   public static String uiMessage() {
      return uiMessage;
   }

   public static void setUiMessage(String var0) {
      uiMessage = var0 == null ? "" : var0;
   }

   public static boolean busy() {
      return busy;
   }

   public static String activeView() {
      return activeView;
   }

   public static void setActiveView(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         activeView = var0;
      }
   }

   public static String lastQuery() {
      return lastQuery;
   }

   public static void setLastQuery(String var0) {
      lastQuery = var0 == null ? "" : var0;
   }

   public static List<SpotifyWeb.Item> items() {
      return items;
   }

   public static List<SpotifyWeb.Device> devices() {
      return devices;
   }

   public static boolean shuffle() {
      return sShuffle;
   }

   public static String activeDeviceName() {
      return sDeviceName;
   }

   public static float volumeFloat() {
      if (!connected()) {
         return -1.0F;
      }

      int var0 = sVolumePercent;
      return var0 < 0 ? 0.8F : Math.max(0.0F, Math.min(1.0F, var0 / 100.0F));
   }

   public static boolean muted() {
      return sMuted || sVolumePercent == 0;
   }

   public static void setVolumeFloat(float var0) {
      if (connected()) {
         int var1;
         sVolumePercent = var1 = Math.max(0, Math.min(100, Math.round(var0 * 100.0F)));
         if (var1 > 0) {
            sUnmuteVolume = var1;
            sMuted = false;
         } else {
            sMuted = true;
         }

         pendingVolPct = var1;
         long var2 = System.currentTimeMillis();
         if (var2 - lastVolSentMs >= 180L) {
            lastVolSentMs = var2;
            EXEC.execute(() -> {
               int var0x = pendingVolPct;
               if (var0x >= 0) {
                  pendingVolPct = -1;
                  sendVolumePct(var0x);
               }
            });
         }
      }
   }

   public static void toggleMute() {
      if (connected()) {
         boolean var0 = !muted();
         sMuted = var0;
         int var1 = var0 ? 0 : Math.max(15, sUnmuteVolume);
         sVolumePercent = var1;
         EXEC.execute(() -> sendVolumePct(var1));
      }
   }

   private static void sendVolumePct(int var0) {
      try {
         String var1 = token();
         if (var1 == null) {
            return;
         }

         String var2 = bestDeviceParam();
         String var3 = "https://api.spotify.com/v1/me/player/volume?volume_percent=" + var0 + var2;
         sendJson("PUT", var3, var1, null);
      } catch (Throwable var4) {
      }
   }

   public static synchronized void disconnect() {
      load();
      loginGeneration.incrementAndGet();
      pendingVerifier = "";
      pendingStateTag = "";
      lastAuthUrl = "";
      busy = false;
      refresh = "";
      access = "";
      accessUntil = 0L;
      state = "off";
      error = "";
      sPos = -1L;
      sTitle = "";
      sArtist = "";
      sCover = "";
      sDeviceId = "";
      sDeviceName = "";
      items = Collections.emptyList();
      devices = Collections.emptyList();
      uiMessage = "";
      save();
   }

   private static Path file() {
      return ConfigManager.dir().resolve("spotify.json");
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;

         try {
            Path configFile = file();
            if (!Files.exists(configFile)) {
               return;
            }
            if (!Files.isRegularFile(configFile) || Files.size(configFile) > MAX_SPOTIFY_CONFIG_BYTES) {
               LyricsZymu.LOG.warn("[LyricsZymu] Ignoring oversized or non-regular spotify.json");
               return;
            }

            byte[] configBytes;
            try (InputStream input = Files.newInputStream(configFile)) {
               configBytes = input.readNBytes(MAX_SPOTIFY_CONFIG_BYTES + 1);
            }
            if (configBytes.length > MAX_SPOTIFY_CONFIG_BYTES) {
               LyricsZymu.LOG.warn("[LyricsZymu] Ignoring spotify.json that grew beyond the size limit while reading");
               return;
            }

            JsonObject var0 = JsonParser.parseString(new String(configBytes, StandardCharsets.UTF_8)).getAsJsonObject();
            if (var0.has("clientId")) {
               clientId = var0.get("clientId").getAsString();
            }

            if (var0.has("refreshToken")) {
               refresh = var0.get("refreshToken").getAsString();
            }

            if (!refresh.isEmpty()) {
               state = "on";
            }
         } catch (Throwable var1) {
            LyricsZymu.LOG.warn("[LyricsZymu] Could not read spotify.json: {}", var1.toString());
         }
      }
   }

   private static synchronized void save() {
      Path configFile = file();
      Path temporaryFile = configFile.resolveSibling(configFile.getFileName().toString() + ".tmp");
      try {
         JsonObject var0 = new JsonObject();
         var0.addProperty("_info", "Spotify login of LyricsZymu (used for direct playback, search & sync). Delete this file to log out.");
         var0.addProperty("clientId", clientId);
         var0.addProperty("refreshToken", refresh);
         Files.writeString(temporaryFile, var0.toString(), StandardCharsets.UTF_8);
         try {
            Files.move(temporaryFile, configFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
         } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
            Files.move(temporaryFile, configFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
         }
      } catch (Throwable failure) {
         try {
            Files.deleteIfExists(temporaryFile);
         } catch (Throwable cleanupFailure) {
            failure.addSuppressed(cleanupFailure);
         }
         LyricsZymu.LOG.warn("[LyricsZymu] Could not save spotify.json: {}", failure.toString());
      }
   }

   public static synchronized void login() {
      load();
      if (clientId.isEmpty()) {
         state = "error";
         error = "no_client_id";
         uiMessage = "Isi Client ID Spotify dulu.";
      } else if ("waiting".equals(state)) {
         if (!lastAuthUrl.isEmpty()) {
            openUriInSpotify(lastAuthUrl);
         }
      } else {
         state = "waiting";
         error = "";
         uiMessage = "Menunggu login Spotify di browser...";
         long generation = loginGeneration.incrementAndGet();
         Thread var0 = new Thread(() -> loginFlow(generation), "LyricsZymu Spotify login");
         var0.setDaemon(true);
         var0.start();
      }
   }

   private static void loginFlow(long generation) {
      if (loginGeneration.get() != generation) return;
      byte[] verifierBytes = new byte[48];
      SecureRandom random = new SecureRandom();
      random.nextBytes(verifierBytes);
      String verifier = Base64.getUrlEncoder().withoutPadding().encodeToString(verifierBytes);
      String challenge;
      String stateTag;
      try {
         challenge = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
         byte[] stateBytes = new byte[12];
         random.nextBytes(stateBytes);
         stateTag = Base64.getUrlEncoder().withoutPadding().encodeToString(stateBytes);
      } catch (Throwable failure) {
         if (loginGeneration.get() == generation) {
            state = "error";
            error = "login";
            uiMessage = "Gagal menyiapkan keamanan login Spotify: " + failure.getMessage();
         }
         return;
      }

      String authUrl;
      synchronized (SpotifyWeb.class) {
         if (loginGeneration.get() != generation) return;
         authUrl = "https://accounts.spotify.com/authorize?"
            + Http.query(
               Map.of(
                  "client_id", clientId,
                  "response_type", "code",
                  "redirect_uri", REDIRECT,
                  "scope", SCOPES,
                  "code_challenge_method", "S256",
                  "code_challenge", challenge,
                  "state", stateTag
               )
            );
         pendingVerifier = verifier;
         pendingStateTag = stateTag;
         lastAuthUrl = authUrl;
      }

      try (ServerSocket server = new ServerSocket()) {
         server.setReuseAddress(true);
         server.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 8789), 4);
         server.setSoTimeout(1000);
         class_156.method_668().method_670(authUrl);
         String code = null;
         String callbackError = null;

         while (code == null && callbackError == null) {
            if (loginGeneration.get() != generation) return;
            if ("on".equals(state) && !refresh.isEmpty()) {
               return;
            }

            try (Socket socket = server.accept()) {
               socket.setSoTimeout(5000);
               String requestLine = readLine(socket.getInputStream());
               String[] requestParts = requestLine == null ? new String[0] : requestLine.split(" ");
               String requestTarget = requestParts.length > 1 ? requestParts[1] : "";
               if (!requestTarget.startsWith("/callback")) {
                  reply(socket, 404, "Not found");
                  continue;
               }

               Map callback = parseQuery(requestTarget.contains("?") ? requestTarget.substring(requestTarget.indexOf('?') + 1) : "");
               if (!stateTag.equals(callback.get("state"))) {
                  reply(socket, 400, "Wrong state, try again from the game.");
                  continue;
               }

               if (callback.containsKey("error")) {
                  callbackError = (String)callback.get("error");
               } else {
                  code = (String)callback.get("code");
               }

               reply(
                  socket,
                  200,
                  callbackError == null
                     ? "LyricsZymu is connected to Spotify! Return to Zalith Launcher / Minecraft."
                     : "Spotify login was cancelled (" + callbackError + ")."
               );
            } catch (SocketTimeoutException retry) {
               continue;
            }
         }

         if (loginGeneration.get() != generation) return;
         if (callbackError != null) {
            throw new IllegalStateException(callbackError);
         }
         if (code == null || code.isBlank()) {
            throw new IllegalStateException("Spotify tidak mengirim authorization code.");
         }
         exchangeCode(code, verifier, generation);
      } catch (BindException bindFailure) {
         if (loginGeneration.get() != generation) return;
         state = "error";
         error = "port";
         uiMessage = "Port 8789 sedang dipakai. Browser dibuka; salin URL callback dari address bar lalu gunakan Paste Callback URL.";
         try {
            class_156.method_668().method_670(authUrl);
         } catch (Throwable openFailure) {
            LyricsZymu.LOG.warn("[LyricsZymu] Could not open Spotify authorization URL after callback bind failure: {}", openFailure.toString());
         }
      } catch (SocketTimeoutException timeout) {
         if (loginGeneration.get() == generation && !"on".equals(state)) {
            state = "error";
            error = "timeout";
            uiMessage = "Waktu login habis. Coba lagi atau tempel URL callback dari Chrome.";
         }
      } catch (Throwable failure) {
         if (loginGeneration.get() == generation && !"on".equals(state)) {
            LyricsZymu.LOG.warn("[LyricsZymu] Spotify login failed: {}", failure.toString());
            state = "error";
            error = "login";
            uiMessage = "Login Spotify gagal: " + failure.getMessage();
         }
      }
   }

   public static synchronized void completeFromCallbackUrl(String var0, Runnable var1) {
      load();
      String var3 = var0 == null ? "" : var0.trim();
      if (var3.isEmpty()) {
         uiMessage = "Clipboard kosong. Salin URL callback dari Chrome dulu.";
         if (var1 != null) {
            var1.run();
         }
      } else {
         String var5 = "";

         try {
            if (var3.contains("code=")) {
               String var6 = var3.contains("?") ? var3.substring(var3.indexOf(63) + 1) : var3;
               int var7 = var6.indexOf(35);
               if (var7 >= 0) {
                  var6 = var6.substring(0, var7);
               }

               Map<String, String> var8 = parseQuery(var6);
               String callbackState = var8.getOrDefault("state", "");
               if (pendingStateTag.isEmpty() || !pendingStateTag.equals(callbackState)) {
                  uiMessage = "State callback Spotify tidak cocok. Tekan Connect lalu ulangi login.";
                  if (var1 != null) {
                     var1.run();
                  }
                  return;
               }

               var5 = (String)var8.getOrDefault("code", "");
            } else if (!var3.contains(" ") && var3.length() > 20) {
               var5 = var3;
            }
         } catch (Throwable var9) {
         }

         if (var5.isEmpty()) {
            uiMessage = "Kode auth tidak ditemukan di teks yang ditempel.";
            if (var1 != null) {
               var1.run();
            }
         } else if (pendingVerifier.isEmpty()) {
            uiMessage = "Tekan tombol Connect dulu sebelum menempel Callback URL.";
            if (var1 != null) {
               var1.run();
            }
         } else {
            String var10 = var5;
            String var2 = pendingVerifier;
            long generation = loginGeneration.get();
            busy = true;
            uiMessage = "Menghubungkan akun Spotify...";
            EXEC.execute(() -> finishSpotifyCallbackLogin(var10, (String)var2, generation, var1));
         }
      }
   }

   private static void exchangeCode(String var0, String var1, long generation) throws Exception {
      if (loginGeneration.get() != generation) return;
      Http.Response var2 = Http.send(
         "POST",
         "https://accounts.spotify.com/api/token",
         null,
         Http.query(
            Map.of(
               "grant_type", "authorization_code", "code", var0, "redirect_uri", "http://127.0.0.1:8789/callback", "client_id", clientId, "code_verifier", var1
            )
         )
      );
      if (var2.code() != 200) {
         if (loginGeneration.get() != generation) return;
         throw new IllegalStateException("token " + var2.code() + " " + var2.body());
      }
      synchronized (SpotifyWeb.class) {
         if (loginGeneration.get() != generation) return;
         takeTokens(var2.body());
         state = "on";
         error = "";
         fails = 0;
         nextPoll = 0L;
         uiMessage = "Spotify terhubung!";
         LyricsZymu.LOG.info("[LyricsZymu] Connected to Spotify.");
      }
   }

   private static synchronized void takeTokens(String var0) {
      JsonObject var1 = JsonParser.parseString(var0).getAsJsonObject();
      access = var1.get("access_token").getAsString();
      accessUntil = System.currentTimeMillis() + (var1.has("expires_in") ? var1.get("expires_in").getAsLong() : 3600L) * 1000L - 60000L;
      if (var1.has("refresh_token")) {
         refresh = var1.get("refresh_token").getAsString();
      }

      save();
   }

   private static String token() throws Exception {
      Class<SpotifyWeb> var1 = SpotifyWeb.class;
      Class<SpotifyWeb> var2 = SpotifyWeb.class;
      synchronized (SpotifyWeb.class) {
         if (!access.isEmpty() && System.currentTimeMillis() < accessUntil) {
            return access;
         }

         if (!refresh.isEmpty() && !clientId.isEmpty()) {
            Http.Response var3 = Http.send(
               "POST",
               "https://accounts.spotify.com/api/token",
               null,
               Http.query(Map.of("grant_type", "refresh_token", "refresh_token", refresh, "client_id", clientId))
            );
            if (var3.code() == 400 || var3.code() == 401) {
               refresh = "";
               access = "";
               save();
               state = "error";
               error = "expired";
               return null;
            }

            if (var3.code() != 200) {
               return null;
            }

            takeTokens(var3.body());
            return access;
         } else {
            return null;
         }
      }
   }

   public static synchronized void start() {
      if (!threadStarted) {
         threadStarted = true;
         Thread var0 = new Thread(() -> {
            while (true) {
               try {
                  poll();
               } catch (Throwable var2) {
               }

               try {
                  Thread.sleep(150L);
               } catch (InterruptedException var1) {
                  return;
               }
            }
         }, "LyricsZymu Spotify position");
         var0.setDaemon(true);
         var0.start();
      }
   }

   static boolean setRepeat(int var0) {
      load();
      if (refresh.isEmpty()) {
         return false;
      }

      try {
         String var1 = token();
         if (var1 == null) {
            return false;
         }

         String var2 = var0 == 1 ? "track" : (var0 == 2 ? "context" : "off");
         Http.Response var3 = sendJson("PUT", "https://api.spotify.com/v1/me/player/repeat?state=" + var2 + bestDeviceParam(), var1, null);
         return var3.code() / 100 == 2;
      } catch (Throwable var4) {
         return false;
      }
   }

   public static void toggleShuffle(Runnable var0) {
      load();
      if (!connected()) {
         uiMessage = "Connect Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         boolean var1 = !sShuffle;
         sShuffle = var1;
         EXEC.execute(() -> {
            try {
               String var2 = token();
               if (var2 != null) {
                  Http.Response var3 = sendJson("PUT", "https://api.spotify.com/v1/me/player/shuffle?state=" + var1 + bestDeviceParam(), var2, null);
                  if (var3.code() == 404 && autoSelectDevice(var2)) {
                     var3 = sendJson("PUT", "https://api.spotify.com/v1/me/player/shuffle?state=" + var1 + bestDeviceParam(), var2, null);
                  }

                  if (var3.code() / 100 == 2) {
                     uiMessage = "Shuffle: " + (var1 ? "ON" : "OFF");
                     nextPoll = 0L;
                  } else {
                     sShuffle = !var1;
                     uiMessage = friendlyApiError(var3.code(), var3.body(), "Shuffle");
                  }

                  return;
               }
            } catch (SocketTimeoutException var8) {
               sShuffle = !var1;
               uiMessage = "Timeout koneksi Spotify (5s). Coba lagi.";
               return;
            } catch (Throwable var9) {
               sShuffle = !var1;
               uiMessage = "Shuffle gagal: " + var9.getMessage();
               return;
            } finally {
               if (var0 != null) {
                  var0.run();
               }
            }
         });
      }
   }

   private static String strRaw(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1) && !var0.get(var1).isJsonNull()) {
         try {
            return var0.get(var1).getAsString();
         } catch (Throwable var3) {
            return "";
         }
      } else {
         return "";
      }
   }

   private static void fetchPagedTracks(String var0, String var1, List<SpotifyWeb.Item> var2, boolean var3, int var4) {
      int var5 = 0;
      String var6 = var0;

      while (var6 != null && !var6.isEmpty() && var2.size() < var4 && var5 < 2) {
         var5++;

         try {
            Http.Response var10 = Http.get(var6, Map.of("Authorization", "Bearer " + var1));
            if (var10.code() != 200) {
               break;
            }

            JsonObject var7;
            JsonObject var10000 = (var7 = JsonParser.parseString(var10.body()).getAsJsonObject()).has("tracks") && var7.get("tracks").isJsonObject()
               ? var7.getAsJsonObject("tracks")
               : var7;
            JsonObject var8 = var10000;
            JsonArray var9;
            if ((var9 = var10000.getAsJsonArray("items")) == null || var9.size() == 0) {
               break;
            }

            Iterator var11 = var9.iterator();

            while (true) {
               if (var11.hasNext()) {
                  JsonElement var12 = (JsonElement)var11.next();
                  if (var2.size() < var4) {
                     if (!var12.isJsonObject()) {
                        continue;
                     }

                     JsonObject var13 = var12.getAsJsonObject();
                     SpotifyWeb.Item var14 = var3
                        ? (var13.has("track") && var13.get("track").isJsonObject() ? parseTrackItem(var13.getAsJsonObject("track")) : null)
                        : parseTrackItem(var13);
                     if (var14 != null) {
                        var2.add(var14);
                     }
                     continue;
                  }
               }

               var6 = strRaw(var8, "next");
               break;
            }
         } catch (Throwable var15) {
            break;
         }
      }
   }

   private static void fetchPagedPlaylists(String var0, String var1, List<SpotifyWeb.Item> var2, int var3) {
      int var4 = 0;
      String var5 = var0;

      while (var5 != null && !var5.isEmpty() && var2.size() < var3 && var4 < 2) {
         var4++;

         try {
            Http.Response var8 = Http.get(var5, Map.of("Authorization", "Bearer " + var1));
            JsonObject var6;
            JsonArray var7;
            if (var8.code() != 200
               || (var7 = (var6 = JsonParser.parseString(var8.body()).getAsJsonObject()).getAsJsonArray("items")) == null
               || var7.size() == 0) {
               break;
            }

            Iterator var9 = var7.iterator();

            while (true) {
               if (var9.hasNext()) {
                  JsonElement var10 = (JsonElement)var9.next();
                  if (var2.size() < var3) {
                     SpotifyWeb.Item var11;
                     if (var10.isJsonObject() && (var11 = parsePlaylistItem(var10.getAsJsonObject())) != null) {
                        var2.add(var11);
                     }
                     continue;
                  }
               }

               var5 = strRaw(var6, "next");
               break;
            }
         } catch (Throwable var12) {
            break;
         }
      }
   }

   public static void search(String var0, Runnable var1) {
      load();
      String var2 = var0 == null ? "" : var0.trim();
      lastQuery = var2;
      activeView = "search";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu di bagian Login di bawah.";
         if (var1 != null) {
            var1.run();
         }
      } else if (var2.isEmpty()) {
         uiMessage = "Ketik judul lagu, artis, atau playlist.";
         if (var1 != null) {
            var1.run();
         }
      } else {
         busy = true;
         uiMessage = "Mencari '" + var2 + "'...";
         EXEC.execute(
            () -> {
               try {
                  String var3 = token();
                  if (var3 == null) {
                     uiMessage = "Sesi Spotify habis, silakan Connect ulang.";
                     return;
                  }

                  String var4 = "https://api.spotify.com/v1/search?q=" + Http.enc(var2) + "&type=track,playlist&limit=50";
                  Http.Response var5 = Http.get(var4, Map.of("Authorization", "Bearer " + var3));
                  if (var5.code() == 200) {
                     JsonObject var6 = JsonParser.parseString(var5.body()).getAsJsonObject();
                     ArrayList var7 = new ArrayList();
                     if (var6.has("tracks") && var6.get("tracks").isJsonObject()) {
                        JsonObject var8 = var6.getAsJsonObject("tracks");
                        JsonArray var9 = var8.getAsJsonArray("items");
                        if (var9 != null) {
                           for (JsonElement var11 : var9) {
                              SpotifyWeb.Item var2x;
                              if (var11.isJsonObject() && (var2x = parseTrackItem(var11.getAsJsonObject())) != null) {
                                 var7.add(var2x);
                              }
                           }
                        }

                        String var22 = strRaw(var8, "next");
                        if (!var22.isEmpty() && var7.size() < 92) {
                           fetchPagedTracks(var22, var3, var7, false, 92);
                        }
                     }

                     JsonArray var20;
                     if (var6.has("playlists")
                        && var6.get("playlists").isJsonObject()
                        && (var20 = var6.getAsJsonObject("playlists").getAsJsonArray("items")) != null) {
                        int var21 = 0;

                        for (JsonElement var24 : var20) {
                           SpotifyWeb.Item var19;
                           if (var24.isJsonObject() && var21 < 8 && var7.size() < 100 && (var19 = parsePlaylistItem(var24.getAsJsonObject())) != null) {
                              var7.add(var19);
                              var21++;
                           }
                        }
                     }

                     items = var7;
                     uiMessage = var7.isEmpty()
                        ? "Tidak ditemukan hasil untuk '" + var2 + "'."
                        : "Menampilkan " + var7.size() + " hasil. Ketuk lagu untuk memutar!";
                     return;
                  }

                  uiMessage = friendlyApiError(var5.code(), var5.body(), "Pencarian");
               } catch (SocketTimeoutException var16) {
                  uiMessage = "Pencarian Spotify timeout (5s). Coba lagi.";
                  return;
               } catch (Throwable var17) {
                  uiMessage = "Error mencari: " + var17.getMessage();
                  return;
               } finally {
                  busy = false;
                  if (var1 != null) {
                     var1.run();
                  }
               }
            }
         );
      }
   }

   public static void loadLiked(Runnable var0) {
      load();
      activeView = "liked";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         busy = true;
         uiMessage = "Memuat Liked Songs...";
         EXEC.execute(
            () -> {
               try {
                  String var2 = token();
                  if (var2 == null) {
                     return;
                  }

                  Http.Response var3 = Http.get("https://api.spotify.com/v1/me/tracks?limit=50", Map.of("Authorization", "Bearer " + var2));
                  if (var3.code() == 200) {
                     JsonObject var4 = JsonParser.parseString(var3.body()).getAsJsonObject();
                     JsonArray var5 = var4.getAsJsonArray("items");
                     ArrayList var6 = new ArrayList();
                     if (var5 != null) {
                        for (JsonElement var10 : var5) {
                           SpotifyWeb.Item var8;
                           JsonObject var9;
                           if (var10.isJsonObject()
                              && (var9 = var10.getAsJsonObject()).has("track")
                              && var9.get("track").isJsonObject()
                              && (var8 = parseTrackItem(var9.getAsJsonObject("track"))) != null) {
                              var6.add(var8);
                           }
                        }
                     }

                     String var1;
                     if (!(var1 = strRaw(var4, "next")).isEmpty() && var6.size() < 100) {
                        fetchPagedTracks(var1, var2, var6, true, 100);
                     }

                     items = var6;
                     uiMessage = var6.isEmpty() ? "Liked Songs kosong." : "Liked Songs (" + var6.size() + " lagu) siap diputar.";
                     return;
                  }

                  uiMessage = friendlyApiError(var3.code(), var3.body(), "Liked Songs");
               } catch (SocketTimeoutException var15) {
                  uiMessage = "Liked Songs timeout (5s). Coba lagi.";
                  return;
               } catch (Throwable var16) {
                  uiMessage = "Gagal memuat Liked Songs: " + var16.getMessage();
                  return;
               } finally {
                  busy = false;
                  if (var0 != null) {
                     var0.run();
                  }
               }
            }
         );
      }
   }

   public static void loadPlaylists(Runnable var0) {
      load();
      activeView = "playlists";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         busy = true;
         uiMessage = "Memuat Playlist...";
         EXEC.execute(() -> {
            try {
               loadPlaylistsInternal();
            } finally {
               busy = false;
               if (var0 != null) {
                  var0.run();
               }
            }
         });
      }
   }

   private static void loadPlaylistsInternal() {
      loadPlaylistsInternal(-1L);
   }

   private static void loadPlaylistsInternal(long generation) {
      try {
         if (generation >= 0L && loginGeneration.get() != generation) {
            return;
         }

         String var1 = token();
         if (var1 == null || generation >= 0L && loginGeneration.get() != generation) {
            return;
         }

         Http.Response var2 = Http.get("https://api.spotify.com/v1/me/playlists?limit=50", Map.of("Authorization", "Bearer " + var1));
         if (generation >= 0L && loginGeneration.get() != generation) {
            return;
         }
         if (var2.code() != 200) {
            uiMessage = friendlyApiError(var2.code(), var2.body(), "Playlist");
            return;
         }

         JsonObject var3 = JsonParser.parseString(var2.body()).getAsJsonObject();
         JsonArray var4 = var3.getAsJsonArray("items");
         ArrayList var5 = new ArrayList();
         if (var4 != null) {
            for (JsonElement var8 : var4) {
               SpotifyWeb.Item var7;
               if (var8.isJsonObject() && (var7 = parsePlaylistItem(var8.getAsJsonObject())) != null) {
                  var5.add(var7);
               }
            }
         }

         String var0;
         if (!(var0 = strRaw(var3, "next")).isEmpty() && var5.size() < 100) {
            fetchPagedPlaylists(var0, var1, var5, 100);
         }

         if (generation >= 0L && loginGeneration.get() != generation) {
            return;
         }
         items = var5;
         uiMessage = var5.isEmpty() ? "Belum ada playlist." : "Playlist (" + var5.size() + ") siap diputar.";
      } catch (SocketTimeoutException var9) {
         if (generation < 0L || loginGeneration.get() == generation) {
            uiMessage = "Playlist Spotify timeout (5s). Coba lagi.";
         }
      } catch (Throwable var10) {
         if (generation < 0L || loginGeneration.get() == generation) {
            uiMessage = "Gagal memuat Playlist: " + var10.getMessage();
         }
      }
   }

   public static void loadRecent(Runnable var0) {
      load();
      activeView = "recent";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         busy = true;
         uiMessage = "Memuat lagu terakhir diputar...";
         EXEC.execute(
            () -> {
               try {
                  String var1 = token();
                  if (var1 == null) {
                     return;
                  }

                  Http.Response var2 = Http.get("https://api.spotify.com/v1/me/player/recently-played?limit=50", Map.of("Authorization", "Bearer " + var1));
                  if (var2.code() == 200) {
                     JsonObject var3 = JsonParser.parseString(var2.body()).getAsJsonObject();
                     JsonArray var4 = var3.getAsJsonArray("items");
                     ArrayList var5 = new ArrayList();
                     if (var4 != null) {
                        for (JsonElement var7 : var4) {
                           SpotifyWeb.Item var8;
                           JsonObject var9;
                           if (var7.isJsonObject()
                              && (var9 = var7.getAsJsonObject()).has("track")
                              && var9.get("track").isJsonObject()
                              && (var8 = parseTrackItem(var9.getAsJsonObject("track"))) != null) {
                              var5.add(var8);
                           }
                        }
                     }

                     items = var5;
                     uiMessage = var5.isEmpty() ? "Belum ada riwayat lagu." : "Terakhir diputar (" + var5.size() + " lagu).";
                     return;
                  }

                  uiMessage = friendlyApiError(var2.code(), var2.body(), "Riwayat");
               } catch (SocketTimeoutException var14) {
                  uiMessage = "Riwayat Spotify timeout (5s). Coba lagi.";
                  return;
               } catch (Throwable var15) {
                  uiMessage = "Gagal memuat riwayat: " + var15.getMessage();
                  return;
               } finally {
                  busy = false;
                  if (var0 != null) {
                     var0.run();
                  }
               }
            }
         );
      }
   }

   public static void refreshDevices(Runnable var0) {
      load();
      activeView = "devices";
      if (!connected()) {
         uiMessage = "Connect akun Spotify dulu.";
         if (var0 != null) {
            var0.run();
         }
      } else {
         busy = true;
         uiMessage = "Mencari perangkat Spotify aktif...";
         EXEC.execute(
            () -> {
               try {
                  String var1 = token();
                  if (var1 != null) {
                     List var2 = fetchDevices(var1);
                     devices = var2;
                     uiMessage = var2.isEmpty()
                        ? "Tidak ada perangkat Spotify aktif. Tekan 'Buka Spotify' sekali agar aktif."
                        : "Ditemukan " + var2.size() + " perangkat. Ketuk untuk memindahkan suara.";
                     return;
                  }
               } catch (Throwable var6) {
                  uiMessage = "Gagal cek perangkat: " + var6.getMessage();
                  return;
               } finally {
                  busy = false;
                  if (var0 != null) {
                     var0.run();
                  }
               }
            }
         );
      }
   }

   public static void transferDevice(SpotifyWeb.Device var0, Runnable var1) {
      if (var0 != null && !var0.id.isEmpty()) {
         selectedDeviceId = var0.id;
         sDeviceId = var0.id;
         sDeviceName = var0.name;
         busy = true;
         uiMessage = "Memindahkan ke " + var0.name + "...";
         EXEC.execute(() -> {
            try {
               String var2 = token();
               if (var2 != null) {
                  String var3 = "{\"device_ids\":[" + jsonQuote(var0.id) + "],\"play\":true}";
                  Http.Response var4 = sendJson("PUT", "https://api.spotify.com/v1/me/player", var2, var3);
                  if (var4.code() / 100 == 2) {
                     uiMessage = "Aktif di: " + var0.name;
                     devices = fetchDevices(var2);
                     nextPoll = 0L;
                  } else {
                     uiMessage = friendlyApiError(var4.code(), var4.body(), "Pindah perangkat");
                  }

                  return;
               }
            } catch (SocketTimeoutException var9) {
               uiMessage = "Pindah perangkat timeout (5s).";
               return;
            } catch (Throwable var10) {
               uiMessage = "Gagal pindah perangkat: " + var10.getMessage();
               return;
            } finally {
               busy = false;
               if (var1 != null) {
                  var1.run();
               }
            }
         });
      }
   }

   public static void playItem(SpotifyWeb.Item var0, Runnable var1) {
      if (var0 != null && !var0.uri.isEmpty()) {
         load();
         if (!connected()) {
            openUriInSpotify(var0.uri);
            uiMessage = "Membuka di app Spotify...";
            if (var1 != null) {
               var1.run();
            }
         } else {
            busy = true;
            uiMessage = "Memutar " + var0.title + "...";
            EXEC.execute(
               () -> {
                  try {
                     String var2 = token();
                     if (var2 != null) {
                        String var3 = var0.isContext() ? "{\"context_uri\":" + jsonQuote(var0.uri) + "}" : "{\"uris\":[" + jsonQuote(var0.uri) + "]}";
                        String var4 = bestDeviceParam();
                        Http.Response var5 = sendJson("PUT", "https://api.spotify.com/v1/me/player/play" + var4, var2, var3);
                        if (var5.code() == 404 && autoSelectDevice(var2)) {
                           var5 = sendJson("PUT", "https://api.spotify.com/v1/me/player/play" + bestDeviceParam(), var2, var3);
                        }

                        if (var5.code() / 100 == 2) {
                           uiMessage = "Memutar: " + var0.title;
                           nextPoll = 0L;
                           Thread.sleep(320L);
                           poll();
                           return;
                        }

                        if (var5.code() == 403 && var5.body() != null && var5.body().toUpperCase(Locale.ROOT).contains("PREMIUM")) {
                           uiMessage = "Akun Spotify Free: membuka lagu langsung di Spotify...";
                           openUriInSpotify(var0.uri);
                        } else {
                           uiMessage = var5.code() == 404
                              ? "Spotify belum bangun di HP. Tekan 'Buka Spotify' sekali lalu ketuk lagu ini lagi."
                              : friendlyApiError(var5.code(), var5.body(), "Putar lagu");
                        }

                        return;
                     }

                     uiMessage = "Token Spotify habis. Silakan Connect ulang.";
                  } catch (SocketTimeoutException var10) {
                     uiMessage = "Putar Spotify timeout (5s). Membuka app Spotify...";
                     return;
                  } catch (Throwable var11) {
                     uiMessage = "Gagal memutar: " + var11.getMessage();
                     return;
                  } finally {
                     busy = false;
                     if (var1 != null) {
                        var1.run();
                     }
                  }
               }
            );
         }
      }
   }

   public static void queueItem(SpotifyWeb.Item var0, Runnable var1) {
      if (var0 != null && !var0.uri.isEmpty() && !var0.isContext()) {
         load();
         if (connected()) {
            EXEC.execute(() -> {
               try {
                  String var2 = token();
                  if (var2 != null) {
                     String var3 = bestDeviceParam();
                     String var4 = "https://api.spotify.com/v1/me/player/queue?uri=" + Http.enc(var0.uri) + (var3.isEmpty() ? "" : "&" + var3.substring(1));
                     Http.Response var5 = sendJson("POST", var4, var2, null);
                     if (var5.code() == 404 && autoSelectDevice(var2)) {
                        String var6 = bestDeviceParam();
                        var4 = "https://api.spotify.com/v1/me/player/queue?uri=" + Http.enc(var0.uri) + (var6.isEmpty() ? "" : "&" + var6.substring(1));
                        var5 = sendJson("POST", var4, var2, null);
                     }

                     uiMessage = var5.code() / 100 == 2 ? "Masuk antrean: " + var0.title : friendlyApiError(var5.code(), var5.body(), "Antrean");
                     return;
                  }
               } catch (SocketTimeoutException var11) {
                  uiMessage = "Antrean Spotify timeout (5s).";
                  return;
               } catch (Throwable var12) {
                  uiMessage = "Gagal tambah antrean: " + var12.getMessage();
                  return;
               } finally {
                  if (var1 != null) {
                     var1.run();
                  }
               }
            });
         }
      }
   }

   public static void wakeSpotifyApp() {
      openUriInSpotify("spotify:");
   }

   public static void openUriInSpotify(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            class_156.method_668().method_670(var0);
         } catch (Throwable var2) {
         }

         String var1 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
         if (!var1.contains("win") && var0.startsWith("spotify:")) {
            EXEC.execute(() -> {
               try {
                  new ProcessBuilder("am", "start", "-a", "android.intent.action.VIEW", "-d", var0).start();
               } catch (Throwable var2x) {
               }
            });
         }
      }
   }

   private static String bestDeviceParam() {
      String var0 = !selectedDeviceId.isEmpty() ? selectedDeviceId : sDeviceId;
      return var0 != null && !var0.isEmpty() ? "?device_id=" + Http.enc(var0) : "";
   }

   private static boolean autoSelectDevice(String var0) {
      List<SpotifyWeb.Device> var1 = fetchDevices(var0);
      devices = var1;
      if (var1.isEmpty()) {
         return false;
      }

      SpotifyWeb.Device var2 = (SpotifyWeb.Device)var1.get(0);

      for (SpotifyWeb.Device var4 : var1) {
         if (var4.active) {
            var2 = var4;
            break;
         }

         if ("Smartphone".equalsIgnoreCase(var4.type)) {
            var2 = var4;
         }
      }

      selectedDeviceId = var2.id;
      sDeviceId = var2.id;
      sDeviceName = var2.name;
      return !var2.id.isEmpty();
   }

   private static List<SpotifyWeb.Device> fetchDevices(String var0) {
      ArrayList var1 = new ArrayList();

      try {
         Http.Response var2 = Http.get("https://api.spotify.com/v1/me/player/devices", Map.of("Authorization", "Bearer " + var0));
         if (var2.code() != 200) {
            return var1;
         }

         JsonObject var3 = JsonParser.parseString(var2.body()).getAsJsonObject();
         JsonArray var4 = var3.getAsJsonArray("devices");
         if (var4 != null) {
            for (JsonElement var6 : var4) {
               JsonObject var7;
               if (var6.isJsonObject() && (!(var7 = var6.getAsJsonObject()).has("is_restricted") || !var7.get("is_restricted").getAsBoolean())) {
                  String var8 = str(var7, "id");
                  String var9 = str(var7, "name");
                  String var10 = str(var7, "type");
                  boolean var11 = var7.has("is_active") && !var7.get("is_active").isJsonNull() && var7.get("is_active").getAsBoolean();
                  int var12 = var7.has("volume_percent") && !var7.get("volume_percent").isJsonNull() ? var7.get("volume_percent").getAsInt() : -1;
                  var1.add(new SpotifyWeb.Device(var8, var9, var10, var11, var12));
               }
            }
         }
      } catch (Throwable var13) {
      }

      return var1;
   }

   private static SpotifyWeb.Item parseTrackItem(JsonObject var0) {
      String var1 = str(var0, "uri");
      String var2 = str(var0, "id");
      String var3 = str(var0, "name");
      if (!var3.isEmpty() && !var1.isEmpty()) {
         StringBuilder var4 = new StringBuilder();
         if (var0.has("artists") && var0.get("artists").isJsonArray()) {
            for (JsonElement var6 : var0.getAsJsonArray("artists")) {
               String var7;
               if (var6.isJsonObject() && !(var7 = str(var6.getAsJsonObject(), "name")).isEmpty()) {
                  if (!var4.isEmpty()) {
                     var4.append(", ");
                  }

                  var4.append(var7);
               }
            }
         }

         long var8 = var0.has("duration_ms") && !var0.get("duration_ms").isJsonNull() ? var0.get("duration_ms").getAsLong() : 0L;
         return new SpotifyWeb.Item("track", var1, var2, var3, var4.toString(), var8);
      } else {
         return null;
      }
   }

   private static SpotifyWeb.Item parsePlaylistItem(JsonObject var0) {
      String var1 = str(var0, "uri");
      String var2 = str(var0, "id");
      String var3 = str(var0, "name");
      if (!var3.isEmpty() && !var1.isEmpty()) {
         String var4 = "";
         if (var0.has("owner") && var0.get("owner").isJsonObject()) {
            var4 = str(var0.getAsJsonObject("owner"), "display_name");
         }

         int var5 = 0;
         if (var0.has("tracks") && var0.get("tracks").isJsonObject() && var0.getAsJsonObject("tracks").has("total")) {
            var5 = var0.getAsJsonObject("tracks").get("total").getAsInt();
         }

         String var6 = "Playlist" + (var4.isEmpty() ? "" : " · " + var4) + (var5 > 0 ? " (" + var5 + ")" : "");
         return new SpotifyWeb.Item("playlist", var1, var2, var3, var6, 0L);
      } else {
         return null;
      }
   }

   private static String friendlyApiError(int var0, String var1, String var2) {
      if (var0 == 403) {
         String var3 = var1 == null ? "" : var1.toUpperCase(Locale.ROOT);
         if (var3.contains("SCOPE")) {
            return var2 + ": harap Disconnect lalu Connect ulang agar izin Playlist/Liked aktif.";
         } else {
            return var3.contains("PREMIUM") ? var2 + ": fitur kontrol jarak jauh butuh Spotify Premium." : var2 + " ditolak Spotify (403). Coba Connect ulang.";
         }
      } else if (var0 == 404) {
         return "Spotify belum aktif di perangkat mana pun. Tekan 'Buka Spotify' sekali.";
      } else {
         return var0 == 401 ? "Sesi Spotify kedaluwarsa. Tekan Connect ulang." : var2 + " gagal (HTTP " + var0 + ").";
      }
   }

   private static void poll() {
      load();
      if (!refresh.isEmpty()) {
         long var0 = System.currentTimeMillis();
         if (var0 >= nextPoll) {
            nextPoll = var0 + 1000L;

            try {
               String var4 = token();
               if (var4 == null) {
                  return;
               }

               long var5 = System.nanoTime();
               Http.Response var7 = Http.get("https://api.spotify.com/v1/me/player", Map.of("Authorization", "Bearer " + var4));
               long var8 = System.nanoTime();
               if (var7.code() == 204) {
                  sPos = -1L;
                  sPlaying = false;
                  return;
               }

               if (var7.code() == 429) {
                  nextPoll = var0 + 10000L;
                  return;
               }

               if (var7.code() == 401) {
                  Class<SpotifyWeb> var26 = SpotifyWeb.class;
                  Class<SpotifyWeb> var28 = SpotifyWeb.class;
                  synchronized (SpotifyWeb.class) {
                     access = "";
                     return;
                  }
               }

               if (var7.code() != 200) {
                  nextPoll = var0 + Math.min(30000L, 2000L * ++fails);
                  return;
               }

               fails = 0;
               JsonObject var10 = JsonParser.parseString(var7.body()).getAsJsonObject();
               if (var10.has("shuffle_state") && !var10.get("shuffle_state").isJsonNull()) {
                  sShuffle = var10.get("shuffle_state").getAsBoolean();
               }

               if (var10.has("device") && var10.get("device").isJsonObject()) {
                  JsonObject var3 = var10.getAsJsonObject("device");
                  String var2 = str(var3, "id");
                  String var11 = str(var3, "name");
                  if (!var2.isEmpty()) {
                     sDeviceId = var2;
                  }

                  if (!var11.isEmpty()) {
                     sDeviceName = var11;
                  }

                  if (var3.has("volume_percent") && !var3.get("volume_percent").isJsonNull() && pendingVolPct < 0) {
                     int var12;
                     sVolumePercent = var12 = var3.get("volume_percent").getAsInt();
                     sMuted = var12 == 0;
                     boolean var13 = sMuted;
                     if (var12 > 0) {
                        sUnmuteVolume = var12;
                     }
                  }
               }

               if (!var10.has("item") || var10.get("item").isJsonNull() || !var10.has("progress_ms") || var10.get("progress_ms").isJsonNull()) {
                  sPos = -1L;
                  return;
               }

               JsonObject var23 = var10.getAsJsonObject("item");
               String var22 = "";
               if (var23.has("artists") && var23.get("artists").isJsonArray() && var23.getAsJsonArray("artists").size() > 0) {
                  var22 = var23.getAsJsonArray("artists").get(0).getAsJsonObject().get("name").getAsString();
               } else if (var23.has("show") && var23.get("show").isJsonObject()) {
                  var22 = var23.getAsJsonObject("show").get("name").getAsString();
               }

               boolean var25 = var10.has("is_playing") && !var10.get("is_playing").isJsonNull() && var10.get("is_playing").getAsBoolean();
               long var27 = (var8 - var5) / 1000000L;
               long var14 = var10.get("progress_ms").getAsLong() + (var25 ? var27 / 2L : 0L);
               sTitle = str(var23, "name");
               sArtist = var22;
               String var16 = "";
               String var17 = "";
               if (var23.has("album") && var23.get("album").isJsonObject()) {
                  JsonObject var18 = var23.getAsJsonObject("album");
                  var16 = str(var18, "name");
                  if (var18.has("images") && var18.get("images").isJsonArray() && var18.getAsJsonArray("images").size() > 0) {
                     var17 = str(var18.getAsJsonArray("images").get(0).getAsJsonObject(), "url");
                  }
               }

               sAlbum = var16;
               sCover = var17;
               sDur = var23.has("duration_ms") && !var23.get("duration_ms").isJsonNull() ? var23.get("duration_ms").getAsLong() : 0L;
               sPlaying = var25;
               sAt = var8;
               sPos = var14;
               if (!"on".equals(state)) {
                  state = "on";
                  error = "";
               }
            } catch (SocketTimeoutException var20) {
               nextPoll = var0 + Math.min(12000L, 2000L * ++fails);
            } catch (Throwable var21) {
               nextPoll = var0 + Math.min(30000L, 2000L * ++fails);
            }
         }
      }
   }

   static long positionFor(Track var0) {
      long var1 = sPos;
      if (var1 >= 0L && var0 != null) {
         long var3 = (System.nanoTime() - sAt) / 1000000L;
         if (var3 > 4000L) {
            return -1L;
         } else if (!same(var0.title, sTitle)) {
            return -1L;
         } else if (sDur > 0L && var0.durationMs > 0L && Math.abs(sDur - var0.durationMs) > 3000L) {
            return -1L;
         } else {
            return sPlaying ? var1 + var3 : var1;
         }
      } else {
         return -1L;
      }
   }

   public static Track nowPlaying() {
      start();
      long var0 = sPos;
      if (var0 >= 0L && !sTitle.isEmpty()) {
         long var2 = (System.nanoTime() - sAt) / 1000000L;
         if (var2 > 6000L) {
            return null;
         }

         long var4 = sPlaying ? var0 + var2 : var0;
         return new Track(sTitle, sArtist, sAlbum, sDur, var4, sPlaying, "Spotify", var4);
      } else {
         return null;
      }
   }

   static String coverUrl() {
      return sCover;
   }

   public static void command(String var0, String var1) {
      EXEC.execute(() -> {
         try {
            String var2 = token();
            if (var2 == null) {
               return;
            }

            String var3 = var1.contains("?") ? "&" : "?";
            String var4 = bestDeviceParam();
            String var5 = var4.isEmpty() ? "" : var3 + var4.substring(1);
            Http.Response var6 = sendJson(var0, "https://api.spotify.com/v1/me/player/" + var1 + var5, var2, null);
            if (var6.code() == 404 && autoSelectDevice(var2)) {
               String var7 = bestDeviceParam();
               String var8 = var7.isEmpty() ? "" : var3 + var7.substring(1);
               var6 = sendJson(var0, "https://api.spotify.com/v1/me/player/" + var1 + var8, var2, null);
            }

            if (var6.code() == 404) {
               uiMessage = "Spotify belum aktif. Ketuk 'Buka Spotify' sekali.";
            } else if (var6.code() == 403 && var6.body() != null && var6.body().toUpperCase(Locale.ROOT).contains("PREMIUM")) {
               uiMessage = "Kontrol ini butuh Spotify Premium.";
            }

            nextPoll = 0L;
            Thread.sleep(150L);
            poll();
         } catch (Throwable var9) {
         }
      });
   }

   public static boolean isPlaying() {
      return sPlaying;
   }

   static long sampleAt() {
      return sAt;
   }

   private static Http.Response sendJson(String method, String endpoint, String token, String body) throws Exception {
      HttpURLConnection connection = (HttpURLConnection)new URL(endpoint).openConnection();
      connection.setRequestMethod(method);
      connection.setConnectTimeout(4000);
      connection.setReadTimeout(5000);
      connection.setInstanceFollowRedirects(true);
      connection.setRequestProperty("User-Agent", "LyricsZymu/1.0 (Minecraft mod; https://modrinth.com/mod/lyricszymu)");
      connection.setRequestProperty("Authorization", "Bearer " + token);
      connection.setDoInput(true);
      if (body != null) {
         connection.setDoOutput(true);
         connection.setRequestProperty("Content-Type", "application/json");
         byte[] payload = body.getBytes(StandardCharsets.UTF_8);
         connection.setFixedLengthStreamingMode(payload.length);
         try (OutputStream output = connection.getOutputStream()) {
            output.write(payload);
         }
      }

      try {
         int statusCode = connection.getResponseCode();
         InputStream responseStream = statusCode >= 400 ? connection.getErrorStream() : connection.getInputStream();
         String responseBody = "";
         if (responseStream != null) {
            try (InputStream input = responseStream) {
               byte[] responseBytes = input.readNBytes(2_097_153);
               if (responseBytes.length > 2_097_152) {
                  throw new IllegalStateException("Spotify response exceeds 2 MiB");
               }
               responseBody = new String(responseBytes, StandardCharsets.UTF_8);
            }
         }
         return new Http.Response(statusCode, responseBody);
      } finally {
         connection.disconnect();
      }
   }

   private static String str(JsonObject var0, String var1) {
      if (var0 != null && var0.has(var1) && !var0.get(var1).isJsonNull()) {
         try {
            return var0.get(var1).getAsString();
         } catch (Throwable var3) {
            return "";
         }
      } else {
         return "";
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

   private static boolean same(String var0, String var1) {
      String var2 = norm(var0);
      String var3 = norm(var1);
      return !var2.isEmpty() && (var2.equals(var3) || var2.startsWith(var3) || var3.startsWith(var2));
   }

   private static String norm(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replaceAll("[\\s\\p{Punct}]+", "");
   }

   private static String readLine(InputStream var0) throws Exception {
      StringBuilder var2 = new StringBuilder();

      int var1;
      while ((var1 = var0.read()) != -1 && var1 != 10 && var2.length() < 8192) {
         if (var1 != 13) {
            var2.append((char)var1);
         }
      }

      return var2.toString();
   }

   private static void reply(Socket var0, int var1, String var2) throws Exception {
      String var3 = "<!doctype html><meta charset=utf-8><title>LyricsZymu</title><body style=\"background:#0b1120;color:#e2e8f0;font:16px sans-serif;display:grid;place-items:center;height:90vh;text-align:center;padding:20px\"><p>"
         + var2
         + "</p>";
      byte[] var4 = var3.getBytes(StandardCharsets.UTF_8);
      OutputStream var5 = var0.getOutputStream();
      var5.write(
         ("HTTP/1.1 " + var1 + " OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + var4.length + "\r\nConnection: close\r\n\r\n")
            .getBytes(StandardCharsets.US_ASCII)
      );
      var5.write(var4);
      var5.flush();
   }

   private static Map<String, String> parseQuery(String var0) {
      HashMap var1 = new HashMap();

      for (String var5 : var0.split("&")) {
         int var6 = var5.indexOf(61);
         if (var6 > 0) {
            var1.put(URLDecoder.decode(var5.substring(0, var6), StandardCharsets.UTF_8), URLDecoder.decode(var5.substring(var6 + 1), StandardCharsets.UTF_8));
         }
      }

      return var1;
   }

   private static void finishSpotifyCallbackLogin(String var0, String var1, long generation, Runnable var2) {
      try {
         exchangeCode(var0, var1, generation);
         if (loginGeneration.get() != generation) return;
         uiMessage = "Spotify terhubung! Memuat library...";
         loadPlaylistsInternal(generation);
      } catch (Throwable var7) {
         if (loginGeneration.get() == generation) {
            state = "error";
            error = "login";
            uiMessage = "Gagal tukar token: " + var7.getMessage();
         }
      } finally {
         if (loginGeneration.get() == generation) busy = false;
         if (var2 != null) {
            var2.run();
         }
      }
   }

   public static final class Device {
      public final String id;
      public final String name;
      public final String type;
      public final boolean active;
      public final int volumePercent;

      public Device(String var1, String var2, String var3, boolean var4, int var5) {
         this.id = var1 == null ? "" : var1;
         this.name = var2 == null ? "Unknown" : var2;
         this.type = var3 == null ? "" : var3;
         this.active = var4;
         this.volumePercent = var5;
      }
   }

   public static final class Item {
      public final String type;
      public final String uri;
      public final String id;
      public final String title;
      public final String subtitle;
      public final long durationMs;
      public volatile String genre;

      public Item(String var1, String var2, String var3, String var4, String var5, long var6) {
         this(var1, var2, var3, var4, var5, var6, null);
      }

      public Item(String var1, String var2, String var3, String var4, String var5, long var6, String var8) {
         this.type = var1 == null ? "track" : var1;
         this.uri = var2 == null ? "" : var2;
         this.id = var3 == null ? "" : var3;
         this.title = var4 == null ? "" : var4;
         this.subtitle = var5 == null ? "" : var5;
         this.durationMs = Math.max(0L, var6);
         this.genre = var8 != null && !var8.isBlank() ? TitleCleaner.normalizeGenreOrDefault(var8) : TitleCleaner.inferGenre(this.title, this.subtitle, "");
      }

      public void setGenre(String var1) {
         this.genre = TitleCleaner.normalizeGenreOrDefault(var1);
      }

      public boolean isContext() {
         return "playlist".equals(this.type) || "album".equals(this.type);
      }
   }
}
