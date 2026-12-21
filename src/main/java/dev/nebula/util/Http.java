package dev.nebula.util;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.TimeoutException;

public final class Http {
   public static final String USER_AGENT = "LyricsNebula/1.0 (Minecraft mod; https://modrinth.com/mod/lyricsnebula)";
   private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(4000L)).followRedirects(Redirect.NORMAL).build();
   public static final ThreadLocal<Long> DEADLINE = new ThreadLocal<>();

   private Http() {
   }

   public static String enc(String var0) {
      return URLEncoder.encode(var0 == null ? "" : var0, StandardCharsets.UTF_8);
   }

   public static String query(Map<String, String> var0) {
      StringJoiner var1 = new StringJoiner("&");
      var0.forEach((var1x, var2) -> {
         if (var2 != null) {
            var1.add(enc(var1x) + "=" + enc(var2));
         }
      });
      return var1.toString();
   }

   public static Http.Response get(String var0, Map<String, String> var1) throws Exception {
      long var2 = 5000L;
      Long var4 = DEADLINE.get();
      if (var4 != null && (var2 = Math.min(var2, var4 - System.currentTimeMillis())) < 300L) {
         throw new TimeoutException("lyrics search time is up");
      }

      Builder var5 = HttpRequest.newBuilder(URI.create(var0))
         .timeout(Duration.ofMillis(var2))
         .GET()
         .header("User-Agent", "LyricsNebula/1.0 (Minecraft mod; https://modrinth.com/mod/lyricsnebula)");
      if (var1 != null) {
         var1.forEach(var5::header);
      }

      HttpResponse var6 = CLIENT.send(var5.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      return new Http.Response(var6.statusCode(), (String)var6.body());
   }

   public static byte[] getBytes(String var0) throws Exception {
      HttpRequest var1 = HttpRequest.newBuilder(URI.create(var0))
         .timeout(Duration.ofMillis(5000L))
         .GET()
         .header("User-Agent", "LyricsNebula/1.0 (Minecraft mod; https://modrinth.com/mod/lyricsnebula)")
         .build();
      HttpResponse var2 = CLIENT.send(var1, BodyHandlers.ofByteArray());
      return var2.statusCode() == 200 ? (byte[])var2.body() : null;
   }

   public static Http.Response send(String var0, String var1, Map<String, String> var2, String var3) throws Exception {
      BodyPublisher var4 = var3 == null ? BodyPublishers.noBody() : BodyPublishers.ofString(var3);
      Builder var5 = HttpRequest.newBuilder(URI.create(var1))
         .timeout(Duration.ofMillis(5000L))
         .method(var0, var4)
         .header("User-Agent", "LyricsNebula/1.0 (Minecraft mod; https://modrinth.com/mod/lyricsnebula)");
      if (var3 != null) {
         var5.header("Content-Type", "application/x-www-form-urlencoded");
      }

      if (var2 != null) {
         var2.forEach(var5::header);
      }

      HttpResponse var6 = CLIENT.send(var5.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      return new Http.Response(var6.statusCode(), (String)var6.body());
   }

   public record Response(int code, String body) {
   }
}
