package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.Nebula;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.Bitstream;
import dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.Decoder;
import dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.Header;
import dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.SampleBuffer;
import dev.nebulamusicmusic.lib.jaad.adts.ADTSDemultiplexer;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4Container;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.api.AudioTrack;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Frame;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Movie;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Type;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryUtil;

public final class NativeAudioPlayer {
   private static final NativeAudioPlayer INSTANCE = new NativeAudioPlayer();
   private static final int AL_BUFFER_COUNT = 8;
   private static final int AL_SEC_OFFSET = 4132;
   private final Object lock = new Object();
   private final CopyOnWriteArrayList<NativeAudioPlayer.NativeTrack> queue = new CopyOnWriteArrayList<>();
   private final Random rng = new Random();
   private volatile int queueIndex = -1;
   private volatile NativeAudioPlayer.NativeTrack activeTrack = null;
   private volatile boolean active = false;
   private volatile boolean playing = false;
   private volatile boolean buffering = false;
   private volatile boolean audioStarted = false;
   private volatile boolean resolvingAudio = false;
   private volatile boolean muted = false;
   private volatile float volume = 0.85F;
   private volatile int repeatMode = 0;
   private volatile boolean shuffle = false;
   private volatile String statusMessage = "";
   private volatile long basePositionMs = 0L;
   private volatile long decodedMs = 0L;
   private volatile double playedAlMs = 0.0;
   private volatile long alHardwarePosMs = 0L;
   private volatile boolean secOffsetSupported = true;
   private volatile boolean alCumulativeSecOffset = false;
   private volatile boolean alClockAnomalyLogged = false;
   private volatile boolean decodingFinished = false;
   private volatile double lastQueuedTailMs = 0.0;
   private volatile double smoothedQueuedTailMs = 0.0;
   private volatile long lastLyricPosMs = 0L;
   private final Object clockLock = new Object();
   private volatile long estimatedTotalMs = 0L;
   private volatile long actualDurationMs = 0L;
   private volatile long actualDurationGen = -1L;
   private volatile long pendingSeekMs = -1L;
   private volatile boolean enforceFullDuration = true;
   private static final long MANUAL_SKIP_DEBOUNCE_MS = 400L;
   private static final ExecutorService COVER_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-NativeCover");
      var1.setDaemon(true);
      return var1;
   });
   private static final ExecutorService SFX_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Nebula-StreamSfx");
      var1.setDaemon(true);
      return var1;
   });
   private final AtomicLong trackGenerationId = new AtomicLong(0L);
   private final AtomicLong sfxGenerationId = new AtomicLong(0L);
   private final AtomicLong lastManualSkipMs = new AtomicLong(0L);
   private volatile byte[] activeCover = null;
   private volatile String activeCoverKey = "";
   private volatile String activePlaylistId = "";
   private Thread playerThread;
   private int alSource = 0;
   private int sfxSource = 0;
   private int[] alBuffers = null;
   private final HashMap<Integer, Double> alBufferDurationMs = new HashMap<>();
   private volatile Path activeTempFile = null;
   private ByteBuffer alScratch = null;
   private volatile float liveAmp = 0.0F;
   private volatile float liveBass = 0.0F;
   private float bassLp = 0.0F;

   private NativeAudioPlayer() {
   }

   public static NativeAudioPlayer get() {
      return INSTANCE;
   }

   public boolean isActive() {
      return this.active && this.activeTrack != null;
   }

   public boolean isPlaying() {
      return this.active && this.playing && this.audioStarted && !this.buffering;
   }

   public boolean isBuffering() {
      return this.active && this.buffering;
   }

   public boolean isAudioStarted() {
      return this.active && this.audioStarted;
   }

   public boolean isResolvingAudio() {
      return this.active && this.resolvingAudio;
   }

   public long estimatedTotalMs() {
      return this.estimatedTotalMs;
   }

   public long actualDurationMs() {
      return this.actualDurationMs;
   }

   private void reportActualDurationMs(NativeAudioPlayer.NativeTrack var1, long var2, long var4) {
      if (var2 > 0L && this.trackGenerationId.get() == var4 && this.active) {
         this.estimatedTotalMs = var2;
         this.actualDurationMs = var2;
         if (var1 != null) {
            var1.durationMs = var2;
         }

         if (this.actualDurationGen != var4) {
            this.actualDurationGen = var4;

            try {
               MediaManager.get().onActualDurationKnown(var1, var2, var4);
            } catch (Throwable var7) {
            }
         }
      }
   }

   private void verifyStreamDurationNotTruncated(NativeAudioPlayer.NativeTrack var1, long var2) throws NativeAudioPlayer.TruncatedStreamException {
      if (var1 != null && !var1.preview && this.enforceFullDuration && var2 > 0L) {
         long var4 = var1.initialCatalogDurationMs > 0L ? var1.initialCatalogDurationMs : var1.durationMs;
         if (var4 >= 60000L && var2 < (long)(var4 * 0.72) && var4 - var2 > 20000L) {
            throw new NativeAudioPlayer.TruncatedStreamException(var2, var4);
         }
      }
   }

   public float liveAmplitude() {
      return this.isPlaying() ? this.liveAmp : 0.0F;
   }

   public float liveBass() {
      return this.isPlaying() ? this.liveBass : 0.0F;
   }

   public long currentGenerationId() {
      return this.trackGenerationId.get();
   }

   public boolean isGenerationActive(long var1) {
      return var1 <= 0L || this.active && this.trackGenerationId.get() == var1;
   }

   public NativeAudioPlayer.NativeTrack activeTrack() {
      return this.activeTrack;
   }

   public List<NativeAudioPlayer.NativeTrack> queue() {
      return Collections.unmodifiableList(new ArrayList<>(this.queue));
   }

   public int queueIndex() {
      return this.queueIndex;
   }

   public String activePlaylistId() {
      return this.activePlaylistId;
   }

   public float volume() {
      return this.volume;
   }

   public boolean muted() {
      return this.muted;
   }

   public int repeatMode() {
      return this.repeatMode;
   }

   public boolean shuffle() {
      return this.shuffle;
   }

   public String statusMessage() {
      return this.statusMessage;
   }

   public void setStatusMessage(String var1) {
      this.statusMessage = var1 == null ? "" : var1;
   }

   public byte[] coverBytes() {
      return this.activeCover;
   }

   private void resetPlaybackClockLocked() {
      this.playedAlMs = 0.0;
      this.alHardwarePosMs = 0L;
      this.alCumulativeSecOffset = false;
      this.alClockAnomalyLogged = false;
      this.decodingFinished = false;
      this.lastQueuedTailMs = 0.0;
      this.smoothedQueuedTailMs = 0.0;
      this.lastLyricPosMs = 0L;
   }

   private void resetPlaybackClock() {
      synchronized (this.clockLock) {
         this.resetPlaybackClockLocked();
      }
   }

   public long currentPositionMs() {
      if (!this.active) {
         return 0L;
      }

      if (!this.audioStarted) {
         return Math.max(0L, this.basePositionMs);
      }

      long var1;
      synchronized (this.clockLock) {
         var1 = this.alHardwarePosMs;
      }

      long var10 = this.basePositionMs + var1;
      long var5 = this.basePositionMs + this.decodedMs;
      if (var5 > 0L) {
         var10 = Math.min(var10, var5);
      }

      long var7 = this.estimatedTotalMs > 0L ? this.estimatedTotalMs : (this.activeTrack != null ? this.activeTrack.durationMs : 0L);
      if (var7 > 0L) {
         var10 = Math.min(var7, var10);
      }

      return Math.max(0L, var10);
   }

   public long openAlLyricLatencyMs() {
      if (this.active && this.audioStarted && this.alCumulativeSecOffset) {
         double var1;
         synchronized (this.clockLock) {
            var1 = this.smoothedQueuedTailMs > 0.0 ? this.smoothedQueuedTailMs : this.lastQueuedTailMs;
         }

         if (var1 <= 1.0) {
            return 0L;
         }

         double var8 = var1 * 0.88;
         double var5 = Math.min(500.0, var1);
         return Math.round(Math.min(750.0, Math.max(var5, var8)));
      } else {
         return 0L;
      }
   }

   public long lyricPositionMs() {
      if (!this.active || !this.audioStarted) {
         return Math.max(0L, this.basePositionMs);
      }

      if (!this.buffering && this.playing) {
         long var11 = this.currentPositionMs();
         long var3 = this.openAlLyricLatencyMs();
         long var5 = Math.max(this.basePositionMs, var11 - var3);
         synchronized (this.clockLock) {
            if (var5 < this.lastLyricPosMs && var11 >= this.basePositionMs) {
               var5 = this.lastLyricPosMs;
            } else {
               this.lastLyricPosMs = var5;
            }

            return var5;
         }
      } else {
         synchronized (this.clockLock) {
            return Math.max(this.basePositionMs, this.lastLyricPosMs);
         }
      }
   }

   public Track toModTrack() {
      NativeAudioPlayer.NativeTrack var1 = this.activeTrack;
      if (this.active && var1 != null) {
         long var2 = this.actualDurationMs > 0L ? this.actualDurationMs : (var1.durationMs > 0L ? var1.durationMs : this.estimatedTotalMs);
         long var4 = this.currentPositionMs();
         boolean var6 = this.playing && !this.buffering && this.audioStarted;
         return new Track(var1.title, var1.artist, var1.album, var2, var4, var6, var1.platform, var4, -1L, System.nanoTime(), var1.genre);
      } else {
         return null;
      }
   }

   public void setVolume(float var1) {
      this.volume = Math.max(0.0F, Math.min(1.0F, var1));
      if (this.volume > 0.001F && this.muted) {
         this.muted = false;
      }

      this.applyGain();
   }

   public void toggleMute() {
      this.muted = !this.muted;
      this.applyGain();
   }

   public void setRepeatMode(int var1) {
      this.repeatMode = Math.max(0, Math.min(2, var1));
   }

   public void cycleRepeatMode() {
      this.repeatMode = this.repeatMode == 0 ? 2 : (this.repeatMode == 2 ? 1 : 0);
   }

   public void toggleShuffle() {
      this.shuffle = !this.shuffle;
   }

   private void applyGain() {
      float var1 = this.muted ? 0.0F : this.volume;

      try {
         if (this.alSource != 0 && AL10.alIsSource(this.alSource)) {
            AL10.alSourcef(this.alSource, 4106, var1);
            AL10.alGetError();
         }
      } catch (Throwable var3) {
      }
   }

   public void enqueue(NativeAudioPlayer.NativeTrack var1) {
      if (var1 != null) {
         this.queue.add(var1);
         this.statusMessage = "+ Antrean: " + var1.title;
         if (!this.isActive()) {
            this.playQueueIndex(this.queue.size() - 1);
         }
      }
   }

   public void playTrack(NativeAudioPlayer.NativeTrack var1, List<NativeAudioPlayer.NativeTrack> var2) {
      if (var1 != null) {
         synchronized (this.lock) {
            this.activePlaylistId = "";
            if (var2 != null && !var2.isEmpty()) {
               this.queue.clear();
               this.queue.addAll(var2);
               int var10 = -1;

               for (int var11 = 0; var11 < this.queue.size(); var11++) {
                  if (this.queue.get(var11).key().equals(var1.key())) {
                     var10 = var11;
                     break;
                  }
               }

               if (var10 >= 0) {
                  this.queueIndex = var10;
               } else {
                  this.queue.add(0, var1);
                  this.queueIndex = 0;
               }
            } else {
               int var6 = -1;

               for (int var5 = 0; var5 < this.queue.size(); var5++) {
                  if (this.queue.get(var5).key().equals(var1.key())) {
                     var6 = var5;
                     break;
                  }
               }

               if (var6 >= 0) {
                  this.queueIndex = var6;
               } else {
                  int var9 = Math.max(0, Math.min(this.queue.size(), this.queueIndex + 1));
                  this.queue.add(var9, var1);
                  this.queueIndex = var9;
               }
            }
         }

         this.startTrackInternal(var1);
      }
   }

   public void playPlaylist(String var1, List<NativeAudioPlayer.NativeTrack> var2, int var3) {
      if (var2 != null && !var2.isEmpty()) {
         NativeAudioPlayer.NativeTrack var4;
         synchronized (this.lock) {
            this.queue.clear();
            this.queue.addAll(var2);
            int var7;
            this.queueIndex = var7 = Math.max(0, Math.min(this.queue.size() - 1, var3));
            this.activePlaylistId = var1 == null ? "" : var1;
            var4 = this.queue.get(var7);
         }

         if (var4 != null) {
            this.startTrackInternal(var4);
         }
      }
   }

   public void playQueueIndex(int var1) {
      NativeAudioPlayer.NativeTrack var2 = null;
      synchronized (this.lock) {
         if (var1 >= 0 && var1 < this.queue.size()) {
            this.queueIndex = var1;
            var2 = this.queue.get(var1);
         }
      }

      if (var2 != null) {
         this.startTrackInternal(var2);
      }
   }

   public void removeQueueIndex(int var1) {
      boolean var2 = false;
      NativeAudioPlayer.NativeTrack var3 = null;
      synchronized (this.lock) {
         if (var1 < 0 || var1 >= this.queue.size()) {
            return;
         }

         this.queue.remove(var1);
         if (this.queue.isEmpty()) {
            this.queueIndex = -1;
            this.stop();
            return;
         }

         if (var1 == this.queueIndex) {
            if (this.queueIndex >= this.queue.size()) {
               this.queueIndex = 0;
            }

            var3 = this.queue.get(this.queueIndex);
            var2 = true;
         } else if (var1 < this.queueIndex) {
            this.queueIndex--;
         }
      }

      if (var2 && var3 != null) {
         this.startTrackInternal(var3);
      }
   }

   public void clearQueue() {
      synchronized (this.lock) {
         this.queue.clear();
         this.queueIndex = -1;
         this.activePlaylistId = "";
      }

      this.stop();
   }

   public void playPause() {
      if (!this.isActive()) {
         if (!this.queue.isEmpty()) {
            this.playQueueIndex(Math.max(0, this.queueIndex));
         }
      } else {
         this.playing = !this.playing;
         if (!this.playing) {
            this.liveAmp = 0.0F;
            this.liveBass = 0.0F;
            this.bassLp = 0.0F;
         }

         try {
            if (this.alSource != 0 && AL10.alIsSource(this.alSource)) {
               if (this.playing) {
                  AL10.alSourcePlay(this.alSource);
               } else {
                  AL10.alSourcePause(this.alSource);
               }

               AL10.alGetError();
            }
         } catch (Throwable var2) {
         }
      }
   }

   private boolean tryAcquireManualSkipPermit() {
      long var1 = System.currentTimeMillis();
      long var3 = this.lastManualSkipMs.get();
      return var1 - var3 < 400L ? false : this.lastManualSkipMs.compareAndSet(var3, var1);
   }

   public void next() {
      if (this.tryAcquireManualSkipPermit()) {
         {
            NativeAudioPlayer.NativeTrack var1;
            synchronized (this.lock) {
               if (this.queue.isEmpty()) {
                  return;
               }

               if (this.shuffle && this.queue.size() > 1) {
                  int var4;
                  while ((var4 = this.rng.nextInt(this.queue.size())) == this.queueIndex) {
                  }

                  this.queueIndex = var4;
               } else {
                  this.queueIndex = (this.queueIndex + 1) % this.queue.size();
               }

               var1 = this.queue.get(this.queueIndex);
            }

            this.startTrackInternal(var1);
         }
      }
   }

   public void previous() {
      if (this.tryAcquireManualSkipPermit()) {
         if (this.isActive() && this.currentPositionMs() > 3500L) {
            this.seek(0L);
         } else {
            NativeAudioPlayer.NativeTrack var1;
            synchronized (this.lock) {
               if (this.queue.isEmpty()) {
                  return;
               }

               int var4 = this.queue.size();
               this.queueIndex = (this.queueIndex - 1 + var4) % var4;
               var1 = this.queue.get(this.queueIndex);
            }

            this.startTrackInternal(var1);
         }
      }
   }

   public void seek(long var1) {
      if (this.isActive()) {
         long var3;
         this.pendingSeekMs = var3 = Math.max(0L, var1);
         this.basePositionMs = var3;
         this.decodedMs = 0L;
         this.resetPlaybackClock();
         this.buffering = true;
         this.audioStarted = false;
      }
   }

   private void cleanupTempFile() {
      Path var1 = this.activeTempFile;
      this.activeTempFile = null;
      if (var1 != null) {
         try {
            Files.deleteIfExists(var1);
         } catch (Throwable var3) {
         }
      }
   }

   private void freeAlScratch() {
      ByteBuffer var1 = this.alScratch;
      this.alScratch = null;
      if (var1 != null) {
         try {
            MemoryUtil.memFree(var1);
         } catch (Throwable var3) {
         }
      }
   }

   private void tryStopOpenAlQuietly() {
      try {
         if (this.alSource != 0 && AL10.alIsSource(this.alSource)) {
            AL10.alSourceStop(this.alSource);
            AL10.alGetError();
         }
      } catch (Throwable var2) {
      }
   }

   private void updateQueueForTrackLocked(NativeAudioPlayer.NativeTrack var1, List<NativeAudioPlayer.NativeTrack> var2) {
      this.activePlaylistId = "";
      if (var2 != null && !var2.isEmpty()) {
         this.queue.clear();
         this.queue.addAll(var2);
         int var6 = -1;

         for (int var7 = 0; var7 < this.queue.size(); var7++) {
            if (this.queue.get(var7).key().equals(var1.key())) {
               var6 = var7;
               break;
            }
         }

         if (var6 >= 0) {
            this.queueIndex = var6;
         } else {
            this.queue.add(0, var1);
            this.queueIndex = 0;
         }
      } else {
         int var4 = -1;

         for (int var3 = 0; var3 < this.queue.size(); var3++) {
            if (this.queue.get(var3).key().equals(var1.key())) {
               var4 = var3;
               break;
            }
         }

         if (var4 >= 0) {
            this.queueIndex = var4;
         } else {
            int var5 = Math.max(0, Math.min(this.queue.size(), this.queueIndex + 1));
            this.queue.add(var5, var1);
            this.queueIndex = var5;
         }
      }
   }

   public long beginLoadingTrack(NativeAudioPlayer.NativeTrack var1, List<NativeAudioPlayer.NativeTrack> var2) {
      if (var1 == null) {
         return -1L;
      }

      long var3;
      synchronized (this.lock) {
         this.updateQueueForTrackLocked(var1, var2);
         var3 = this.trackGenerationId.incrementAndGet();
         this.tryStopOpenAlQuietly();
         if (this.playerThread != null) {
            this.playerThread.interrupt();
         }

         this.activeTrack = var1;
         this.active = true;
         this.playing = true;
         this.buffering = true;
         this.audioStarted = false;
         this.resolvingAudio = true;
         this.basePositionMs = 0L;
         this.decodedMs = 0L;
         this.resetPlaybackClock();
         this.liveAmp = 0.0F;
         this.liveBass = 0.0F;
         this.bassLp = 0.0F;
         this.pendingSeekMs = -1L;
         this.estimatedTotalMs = var1.durationMs;
         this.actualDurationMs = 0L;
         this.actualDurationGen = -1L;
         this.statusMessage = "Memuat audio...";
      }

      this.loadCoverAsync(var1);
      return var3;
   }

   public void startResolvedTrackPlayback(NativeAudioPlayer.NativeTrack var1, long var2) {
      if (var1 != null) {
         synchronized (this.lock) {
            if (this.trackGenerationId.get() == var2 && this.active) {
               this.activeTrack = var1;
               this.estimatedTotalMs = var1.durationMs;
               this.resolvingAudio = false;
               this.statusMessage = "Memuat audio...";
               if (this.playerThread != null) {
                  this.playerThread.interrupt();
               }

               this.playerThread = new Thread(() -> this.runPlayback(var1, var2), "Nebula-NativeAudio");
               this.playerThread.setDaemon(true);
               this.playerThread.start();
            }
         }
      }
   }

   public void failLoadingTrack(long var1, String var3) {
      synchronized (this.lock) {
         if (this.trackGenerationId.get() == var1) {
            this.active = false;
            this.activeTrack = null;
            this.playing = false;
            this.buffering = false;
            this.audioStarted = false;
            this.resolvingAudio = false;
            this.liveAmp = 0.0F;
            this.liveBass = 0.0F;
            this.bassLp = 0.0F;
            this.actualDurationMs = 0L;
            this.actualDurationGen = -1L;
            this.statusMessage = var3 != null && !var3.isBlank() ? var3 : "Stream audio tidak tersedia";
            if (this.playerThread != null) {
               this.playerThread.interrupt();
            }
         }
      }
   }

   public void stop() {
      synchronized (this.lock) {
         this.trackGenerationId.incrementAndGet();
         this.tryStopOpenAlQuietly();
         this.active = false;
         this.playing = false;
         this.buffering = false;
         this.audioStarted = false;
         this.resolvingAudio = false;
         this.liveAmp = 0.0F;
         this.liveBass = 0.0F;
         this.bassLp = 0.0F;
         this.activeTrack = null;
         this.activeCover = null;
         this.activeCoverKey = "";
         this.basePositionMs = 0L;
         this.decodedMs = 0L;
         this.actualDurationMs = 0L;
         this.actualDurationGen = -1L;
         this.resetPlaybackClock();
         this.pendingSeekMs = -1L;
         this.statusMessage = "Player native dihentikan";
         if (this.playerThread != null) {
            this.playerThread.interrupt();
         }
      }

      this.cleanupTempFile();
   }

   private void startTrackInternal(NativeAudioPlayer.NativeTrack var1) {
      synchronized (this.lock) {
         long var4 = this.trackGenerationId.incrementAndGet();
         this.tryStopOpenAlQuietly();
         this.activeTrack = var1;
         this.active = true;
         this.playing = true;
         this.buffering = true;
         this.audioStarted = false;
         this.resolvingAudio = true;
         this.basePositionMs = 0L;
         this.decodedMs = 0L;
         this.resetPlaybackClock();
         this.pendingSeekMs = -1L;
         this.estimatedTotalMs = var1.durationMs;
         this.actualDurationMs = 0L;
         this.actualDurationGen = -1L;
         this.statusMessage = "Memuat audio...";
         if (this.playerThread != null) {
            this.playerThread.interrupt();
         }

         this.playerThread = new Thread(() -> this.runPlayback(var1, var4), "Nebula-NativeAudio");
         this.playerThread.setDaemon(true);
         this.playerThread.start();
      }

      this.loadCoverAsync(var1);
   }

   private void loadCoverAsync(NativeAudioPlayer.NativeTrack var1) {
      String var2 = var1.key() + "|" + var1.coverUrl + "|" + (var1.localPath != null ? var1.localPath.toString() : "");
      if (!var2.equals(this.activeCoverKey) || this.activeCover == null) {
         this.activeCoverKey = var2;
         this.activeCover = null;
         COVER_EXEC.submit(() -> {
            try {
               if (!var2.equals(this.activeCoverKey) || !this.active) {
                  return;
               }

               byte[] var3 = null;
               if (var1.localPath != null && Files.exists(var1.localPath)) {
                  var3 = extractMp3CoverArt(var1.localPath);
               }

               if ((var3 == null || var3.length < 64) && !var1.coverUrl.isEmpty()) {
                  var3 = downloadBytes(var1.coverUrl, 524288);
               }

               if (var3 == null || var3.length < 64) {
                  var3 = NativeMusicHub.fetchCoverForQuery(var1.artist + " " + var1.title);
               }

               if (var3 != null && var3.length >= 64 && var2.equals(this.activeCoverKey) && this.active) {
                  this.activeCover = var3;
               }
            } catch (Throwable var4) {
            }
         });
      }
   }

   private boolean isCancelledException(Throwable var1, long var2) {
      if (this.trackGenerationId.get() == var2 && this.active && !Thread.currentThread().isInterrupted()) {
         for (Throwable var4 = var1; var4 != null; var4 = var4.getCause()) {
            if (var4 instanceof InterruptedException) {
               return true;
            }

            if (var4 instanceof IOException && "Unduhan dibatalkan".equals(var4.getMessage())) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private void runPlayback(NativeAudioPlayer.NativeTrack var1, long var2) {
      boolean var4 = false;
      Path var5 = null;
      Path var6 = null;
      String var7 = "";

      try {
         if (var1.localPath != null && Files.exists(var1.localPath)) {
            var6 = var1.localPath;
            var7 = detectFormat(var6);
            this.resolvingAudio = false;
         } else {
            if (var1.streamUrl != null && !var1.streamUrl.isBlank() && NativeMusicHub.isStreamUrlExpired(var1.streamUrl)) {
               Nebula.LOG.info("[Nebula-Music] URL stream '{}' sudah mendekati/melewati expire, hapus cache & cari ID/URL terbaru...", var1.title);
               NativeMusicHub.invalidateFailedStream(var1, var1.streamUrl, var1.activeStreamVideoId);
            }

            if (!var1.streamResolvedByHub && (var1.preview || var1.streamUrl == null || var1.streamUrl.isBlank())) {
               this.statusMessage = "Memuat audio...";
               NativeMusicHub.resolveFullAudioForPlayer(var1, var2);
            }

            if (this.trackGenerationId.get() != var2 || !this.active) {
               return;
            }

            if (var1.localPath != null && Files.exists(var1.localPath)) {
               var6 = var1.localPath;
               var7 = detectFormat(var6);
               this.resolvingAudio = false;
            } else {
               String var8 = var1.streamUrl;
               if (var8 != null && !var8.isBlank() && NativeMusicHub.isStreamUrlExpired(var8)) {
                  NativeMusicHub.invalidateFailedStream(var1, var8, var1.activeStreamVideoId);
                  var8 = NativeMusicHub.recoverStreamForPlayback(var1, var2, "youtube".equals(var1.activeStreamProvider), true, 0);
                  if (var8 != null && !var8.isBlank()) {
                     var1.streamUrl = var8;
                  }
               }

               if ((var8 == null || var8.isBlank())
                  && !var1.ytVideoId.isEmpty()
                  && !var1.failedIds.contains(var1.ytVideoId)
                  && this.trackGenerationId.get() == var2
                  && this.active) {
                  this.statusMessage = "Memuat audio...";
                  String var44 = NativeMusicHub.resolveYoutubeAudioUrl(var1.ytVideoId, var1.artist, var1.title, var1);
                  if (var44 != null && !var44.isBlank()) {
                     var8 = var44;
                     var1.streamUrl = var44;
                  }
               }

               if ((var8 == null || var8.isBlank()) && this.trackGenerationId.get() == var2 && this.active) {
                  this.statusMessage = "Memuat audio...";
                  String var45 = NativeMusicHub.recoverStreamForPlayback(var1, var2, false, false, 0);
                  if (var45 == null || var45.isBlank()) {
                     var45 = NativeMusicHub.resolveFallbackAudioUrl(var1.artist, var1.title, var1);
                  }

                  if (var45 != null && !var45.isBlank()) {
                     var8 = var45;
                     var1.streamUrl = var45;
                  }
               }

               this.resolvingAudio = false;
               if (this.trackGenerationId.get() != var2 || !this.active) {
                  return;
               }

               if (var8 == null || var8.isBlank()) {
                  String var47 = NativeMusicHub.lastFailureSummary();
                  if (var47 == null || var47.isBlank()) {
                     var47 = "Stream tidak tersedia";
                  }

                  String var50 = var47.startsWith("Gagal") ? var47 : "Gagal stream (" + var47 + ")";
                  this.active = false;
                  this.activeTrack = null;
                  this.playing = false;
                  this.buffering = false;
                  this.audioStarted = false;
                  this.statusMessage = var50;
                  NativeMusicHub.reportPlaybackError(var50);
                  Nebula.LOG
                     .warn(
                        "[Nebula-Music] Stream tidak tersedia untuk '{}' (id={}, ytVideoId={}): {}",
                        new Object[]{var1.title, var1.id, var1.ytVideoId, var50}
                     );
                  return;
               }

               if (var1.durationMs > 0L) {
                  this.estimatedTotalMs = var1.durationMs;
               }

               this.enforceFullDuration = !var1.preview;
               this.statusMessage = "Memuat audio...";
               int var46 = 0;
               byte var49 = 5;
               Throwable var11 = null;
               int var12 = 0;

               while (true) {
                  label1100: {
                     if (var12 < var49) {
                        if (this.trackGenerationId.get() != var2 || !this.active) {
                           return;
                        }

                        if (var8 != null && !var8.isBlank()) {
                           if (NativeMusicHub.isStreamUrlExpired(var8)) {
                              Nebula.LOG.warn("[Nebula-Music] URL '{}' kadaluarsa sebelum unduh, mencari ID & URL terbaru...", var1.title);
                              boolean var13 = "youtube".equals(var1.activeStreamProvider) || var8.contains("googlevideo.com") || var8.contains("youtube.com");
                              NativeMusicHub.invalidateFailedStream(var1, var8, var1.activeStreamVideoId);
                              String var14 = NativeMusicHub.recoverStreamForPlayback(var1, var2, var13, true, var46);
                              if (var14 == null || var14.isBlank()) {
                                 throw new NativeAudioPlayer.ExpiredStreamException(var8);
                              }

                              var8 = var14;
                              var1.streamUrl = var14;
                              if (var12 + 1 < var49) {
                                 break label1100;
                              }

                              var11 = new NativeAudioPlayer.ExpiredStreamException(var8);
                           } else {
                              Nebula.LOG
                                 .info(
                                    "[Nebula-Music] Mengunduh stream '{}' [provider={}] -> {}", new Object[]{var1.title, var1.activeStreamProvider, var8}
                                 );

                              try {
                                 NativeAudioPlayer.StreamFile var54 = this.downloadToTempFile(var8, 268435456L, var2, var1.streamUserAgent);
                                 var5 = var54.path();
                                 this.activeTempFile = var5;
                                 var6 = var5;
                                 var7 = var54.format();
                                 var11 = null;
                              } catch (Throwable var40) {
                                 if (this.isCancelledException(var40, var2)) {
                                    Nebula.LOG.info("[Nebula-Music] Unduhan stream '{}' dibatalkan karena perpindahan lagu", var1.title);
                                    return;
                                 }

                                 var11 = var40;
                                 int var56 = var40 instanceof NativeAudioPlayer.StreamHttpException var15 ? var15.statusCode : -1;
                                 boolean var57 = var40 instanceof NativeAudioPlayer.ExpiredStreamException;
                                 boolean var16 = var57 || var56 == 403 || var56 == 404 || var56 == 410;
                                 boolean var17 = var56 == 429 || var56 == 503;
                                 boolean var18 = "youtube".equals(var1.activeStreamProvider)
                                    || var8.contains("googlevideo.com")
                                    || var8.contains("youtube.com");
                                 Nebula.LOG
                                    .warn(
                                       "[Nebula-Music] Stream download gagal untuk '{}' (http={}, wasYt={}, url={}): {}",
                                       new Object[]{var1.title, var56, var18, var8, var40.toString()}
                                    );
                                 if (!var16 && !var17) {
                                    var1.rejectedStreamUrls.add(var8);
                                    var1.streamUrl = "";
                                    var1.streamUserAgent = "";
                                 } else {
                                    NativeMusicHub.invalidateFailedStream(var1, var8, var1.activeStreamVideoId);
                                    if (var18 && !var57 && !var17) {
                                       var46++;
                                    }
                                 }

                                 if (var12 + 1 >= var49 || this.trackGenerationId.get() != var2 || !this.active) {
                                    throw var40;
                                 }

                                 this.statusMessage = "Memuat audio...";
                                 String var19 = NativeMusicHub.recoverStreamForPlayback(var1, var2, var18, var16 || var17, var46);
                                 if (var19 == null || var19.isBlank() || var1.rejectedStreamUrls.contains(var19)) {
                                    throw var40;
                                 }

                                 var1.streamUrl = var19;
                                 var8 = var19;
                                 if (var1.durationMs > 0L) {
                                    this.estimatedTotalMs = var1.durationMs;
                                 }
                                 break label1100;
                              }
                           }
                        }
                     }

                     if (var6 == null && var11 != null) {
                        throw var11;
                     }
                     break;
                  }

                  var12++;
               }
            }
         }

         if (this.trackGenerationId.get() != var2 || !this.active || var6 == null) {
            return;
         }

         if (!this.ensureOpenAlReady()) {
            this.active = false;
            this.activeTrack = null;
            this.playing = false;
            this.buffering = false;
            this.audioStarted = false;
            this.statusMessage = "Gagal stream (OpenAL tidak siap)";
            NativeMusicHub.reportPlaybackError("Gagal stream (OpenAL tidak siap)");
            return;
         }

         this.statusMessage = "Memuat audio...";

         try {
            var4 = this.decodeAndPlay(var1, var6, var7, var2);
         } catch (Throwable var41) {
            label1199: {
               if (this.isCancelledException(var41, var2)) {
                  Nebula.LOG.debug("[Nebula-Music] Decode '{}' dihentikan karena skip/stop", new Object[]{var1.title});
                  return;
               }

               if (var1.localPath == null && this.trackGenerationId.get() == var2 && this.active) {
                  Nebula.LOG
                     .warn("[Nebula-Music] Decode/durasi bermasalah untuk '{}' (url={}): {}", new Object[]{var1.title, var1.streamUrl, var41.toString()});
                  String var48 = var1.streamUrl == null ? "" : var1.streamUrl;
                  boolean var51 = "youtube".equals(var1.activeStreamProvider) || var48.contains("googlevideo.com") || var48.contains("youtube.com");
                  if (!var48.isBlank()) {
                     NativeMusicHub.invalidateFailedStream(var1, var48, var1.activeStreamVideoId);
                  }

                  String var52 = NativeMusicHub.recoverStreamForPlayback(var1, var2, var51, false, 2);
                  if (var52 == null || var52.isBlank()) {
                     var52 = NativeMusicHub.resolveFallbackAudioUrl(var1.artist, var1.title, var1);
                  }

                  if (var52 != null && !var52.isBlank() && !var1.rejectedStreamUrls.contains(var52) && this.trackGenerationId.get() == var2 && this.active) {
                     if (var5 != null) {
                        try {
                           Files.deleteIfExists(var5);
                        } catch (Throwable var39) {
                        }

                        var5 = null;
                     }

                     var1.streamUrl = var52;
                     NativeAudioPlayer.StreamFile var55 = this.downloadToTempFile(var52, 268435456L, var2, var1.streamUserAgent);
                     var5 = var55.path();
                     var7 = var55.format();
                     this.activeTempFile = var5;
                     this.enforceFullDuration = false;
                     this.statusMessage = "Memuat audio...";
                     var4 = this.decodeAndPlay(var1, var5, var7, var2);
                     break label1199;
                  }

                  if (var41 instanceof NativeAudioPlayer.TruncatedStreamException var53
                     && var53.actualMs >= Math.max(55000L, (long)(var53.catalogMs * 0.5))
                     && var5 != null
                     && Files.exists(var5)) {
                     Nebula.LOG
                        .warn(
                           "[Nebula-Music] Tidak ada mirror full lain untuk '{}', memutar stream {}ms/{}ms",
                           new Object[]{var1.title, var53.actualMs, var53.catalogMs}
                        );
                     this.enforceFullDuration = false;
                     this.statusMessage = "Memuat audio...";
                     var4 = this.decodeAndPlay(var1, var5, var7, var2);
                     break label1199;
                  }

                  throw var41;
               }

               throw var41;
            }
         }
      } catch (Throwable var42) {
         if (this.isCancelledException(var42, var2)) {
            Nebula.LOG.debug("[Nebula-Music] Playback '{}' dibatalkan secara normal", new Object[]{var1.title});
         } else if (this.trackGenerationId.get() == var2 && this.active) {
            Nebula.LOG
               .warn("[Nebula-Music] Native playback error for '{}' (url={}): {}", new Object[]{var1.title, var1.streamUrl, var42.toString(), var42});
            String var9 = var42.getMessage() != null && !var42.getMessage().isBlank() ? var42.getMessage() : var42.getClass().getSimpleName();
            String var10 = var9.startsWith("Gagal") ? var9 : "Gagal stream (" + var9 + ")";
            this.active = false;
            this.activeTrack = null;
            this.playing = false;
            this.buffering = false;
            this.audioStarted = false;
            this.statusMessage = var10;
            NativeMusicHub.reportPlaybackError(var10);
         }
      } finally {
         this.resolvingAudio = false;
         if (this.trackGenerationId.get() == var2) {
            this.cleanupOpenAlQueue();
         }

         if (var4 && this.trackGenerationId.get() == var2 && this.active && var1.localPath == null && !var1.preview && var5 != null && Files.exists(var5)) {
            NativeMusicHub.saveTrackToAutoCache(var1, var5, var7);
         }

         if (var5 != null) {
            try {
               Files.deleteIfExists(var5);
            } catch (Throwable var38) {
            }

            if (this.activeTempFile == var5) {
               this.activeTempFile = null;
            }
         }

         if (this.trackGenerationId.get() == var2 && !this.active) {
            this.freeAlScratch();
         }
      }

      if (var4 && this.trackGenerationId.get() == var2 && this.active) {
         this.onTrackCompleted(var1);
      }
   }

   private boolean decodeAndPlay(NativeAudioPlayer.NativeTrack var1, Path var2, String var3, long var4) throws Exception {
      if ("webm".equals(var3)) {
         throw new IOException("Format WebM/Opus tidak didukung decoder native");
      } else if ("mp3".equals(var3)) {
         return this.playMp3(var1, var2, var4);
      } else if ("m4a".equals(var3) || "mp4".equals(var3) || "aac".equals(var3)) {
         return this.playAacOrMp4(var1, var2, var3, var4);
      } else if ("ogg".equals(var3)) {
         return this.playOgg(var2, var4);
      } else {
         return "wav".equals(var3) ? this.playWav(var2, var4) : this.playMp3(var1, var2, var4);
      }
   }

   private void onTrackCompleted(NativeAudioPlayer.NativeTrack var1) {
      if (this.repeatMode == 1) {
         this.startTrackInternal(var1);
      } else {
         NativeAudioPlayer.NativeTrack var2 = null;
         synchronized (this.lock) {
            if (this.queue.isEmpty()) {
               this.playing = false;
               return;
            }

            if (this.shuffle && this.queue.size() > 1) {
               int var5;
               while ((var5 = this.rng.nextInt(this.queue.size())) == this.queueIndex) {
               }

               this.queueIndex = var5;
            } else if (this.queueIndex + 1 < this.queue.size()) {
               this.queueIndex++;
            } else {
               if (this.repeatMode != 2) {
                  this.playing = false;
                  this.statusMessage = "Selesai: " + var1.title;
                  return;
               }

               this.queueIndex = 0;
            }

            if (this.queueIndex >= 0 && this.queueIndex < this.queue.size()) {
               var2 = this.queue.get(this.queueIndex);
            }
         }

         if (var2 != null) {
            this.startTrackInternal(var2);
         }
      }
   }

   private boolean ensureOpenAlReady() {
      try {
         if (this.alSource != 0 && !AL10.alIsSource(this.alSource)) {
            this.alSource = 0;
            this.alBuffers = null;
         }

         if (this.alSource == 0) {
            this.alSource = AL10.alGenSources();
            int var1 = AL10.alGetError();
            if (var1 != 0 || this.alSource == 0) {
               return false;
            }

            AL10.alSourcei(this.alSource, 514, 1);
            this.alBuffers = new int[8];

            for (int var2 = 0; var2 < 8; var2++) {
               this.alBuffers[var2] = AL10.alGenBuffers();
            }
         }

         this.applyGain();
         return true;
      } catch (Throwable var3) {
         return false;
      }
   }

   private void cleanupOpenAlQueue() {
      try {
         this.alBufferDurationMs.clear();
         this.resetPlaybackClock();
         if (this.alSource != 0 && AL10.alIsSource(this.alSource)) {
            AL10.alSourceStop(this.alSource);

            for (int var1 = AL10.alGetSourcei(this.alSource, 4117); var1 > 0; var1--) {
               AL10.alSourceUnqueueBuffers(this.alSource);
            }

            AL10.alGetError();
         }
      } catch (Throwable var2) {
      }
   }

   private void syncAlPosition(List<Integer> var1) {
      try {
         if (this.alSource == 0) {
            return;
         }

         boolean var2 = false;
         double var3 = 0.0;

         for (int var5 = AL10.alGetSourcei(this.alSource, 4118); var5 > 0; var5--) {
            int var6 = AL10.alSourceUnqueueBuffers(this.alSource);
            if (var6 != 0) {
               var2 = true;
               Double var7 = this.alBufferDurationMs.remove(var6);
               if (var7 != null) {
                  var3 += var7;
               }

               if (var1 != null) {
                  var1.add(var6);
               }
            }
         }

         double var21 = 0.0;

         for (Double var8 : this.alBufferDurationMs.values()) {
            if (var8 != null && var8 > 0.0) {
               var21 += var8;
            }
         }

         int var23 = AL10.alGetSourcei(this.alSource, 4112);
         double var24 = -1.0;
         if (this.secOffsetSupported) {
            float var10 = AL10.alGetSourcef(this.alSource, 4132);
            int var11 = AL10.alGetError();
            if (var11 != 0) {
               this.secOffsetSupported = false;
            } else if (var10 >= 0.0F && var10 < 36000.0F) {
               var24 = var10 * 1000.0;
            }
         } else {
            AL10.alGetError();
         }

         boolean var25 = false;
         synchronized (this.clockLock) {
            this.lastQueuedTailMs = Math.max(0.0, var21);
            if (var21 > 0.0) {
               this.smoothedQueuedTailMs = this.smoothedQueuedTailMs <= 0.0 ? var21 : this.smoothedQueuedTailMs * 0.85 + var21 * 0.15;
            } else if (var23 == 4116) {
               this.smoothedQueuedTailMs = 0.0;
            } else if (var23 == 4114) {
               this.smoothedQueuedTailMs *= 0.7;
            }

            if (var3 > 0.0) {
               this.playedAlMs += var3;
            }

            if (!this.audioStarted && this.playing && (var23 == 4114 || var2)) {
               boolean var12 = var24 >= 5.0 && this.secOffsetSupported;
               if (var2 || this.playedAlMs > 0.0 || var12) {
                  this.audioStarted = true;
                  this.buffering = false;
                  var25 = true;
               }
            }

            if (var24 >= 0.0 && !this.alCumulativeSecOffset && var24 > var21 + 150.0) {
               this.alCumulativeSecOffset = true;
               if (!this.alClockAnomalyLogged) {
                  this.alClockAnomalyLogged = true;
                  Nebula.LOG
                     .warn(
                        "[Nebula-Audio] OpenAL driver AL_SEC_OFFSET kumulatif terdeteksi (offset={}ms, queuedTail={}ms); sinkronisasi tetap memakai jam OpenAL murni.",
                        new Object[]{Math.round(var24), Math.round(var21)}
                     );
               }
            }

            if (this.audioStarted && this.playing) {
               if (!this.decodingFinished && var21 <= 0.5 && var23 != 4114) {
                  this.buffering = true;
               } else if (var23 == 4114 && (var21 > 0.5 || this.decodingFinished)) {
                  this.buffering = false;
               }
            }

            if (!this.audioStarted) {
               this.alHardwarePosMs = 0L;
            } else if ((this.playing || var2) && !this.buffering) {
               long var28;
               if (!(var24 >= 0.0) || !this.secOffsetSupported) {
                  var28 = Math.round(this.playedAlMs);
               } else if (this.alCumulativeSecOffset) {
                  double var14 = this.playedAlMs;
                  double var16 = this.playedAlMs + var21;
                  var28 = Math.round(Math.max(var14, Math.min(var16, var24)));
               } else {
                  double var29 = Math.max(0.0, Math.min(var24, var21));
                  var28 = Math.round(this.playedAlMs + var29);
               }

               long var30 = Math.max(0L, Math.min(this.decodedMs, var28));
               if (this.alHardwarePosMs == 0L || var30 >= this.alHardwarePosMs) {
                  this.alHardwarePosMs = var30;
               }
            }
         }

         if (var25) {
            NativeAudioPlayer.NativeTrack var27 = this.activeTrack;
            if (var27 != null) {
               this.statusMessage = var27.platform + (var27.preview ? " (Preview)" : " (Full)") + ": " + var27.title;
            }
         }
      } catch (Throwable var20) {
      }
   }

   private boolean queuePcmChunk(byte[] var1, int var2, int var3, int var4, long var5, List<Integer> var7) throws InterruptedException {
      if (var2 <= 0) {
         return true;
      }

      int var8 = var4 == 1 ? 4353 : 4355;

      while (this.trackGenerationId.get() == var5 && this.active) {
         if (this.pendingSeekMs >= 0L) {
            return false;
         }

         if (!this.playing) {
            try {
               if (AL10.alGetSourcei(this.alSource, 4112) == 4114) {
                  AL10.alSourcePause(this.alSource);
               }
            } catch (Throwable var27) {
            }

            this.syncAlPosition(var7);
            Thread.sleep(40L);
         } else {
            this.syncAlPosition(var7);
            if (!var7.isEmpty()) {
               int var28 = (Integer)var7.remove(0);
               if (this.alScratch == null || this.alScratch.capacity() < var2) {
                  if (this.alScratch != null) {
                     MemoryUtil.memFree(this.alScratch);
                  }

                  this.alScratch = MemoryUtil.memAlloc(Math.max(var2, 65536));
               }

               this.alScratch.clear();
               this.alScratch.put(var1, 0, var2);
               this.alScratch.flip();
               AL10.alBufferData(var28, var8, this.alScratch, var3);
               double var11 = var2 * 1000.0 / Math.max(1, var3 * var4 * 2);
               this.alBufferDurationMs.put(var28, var11);
               AL10.alSourceQueueBuffers(this.alSource, var28);
               int var13 = Math.max(2, var4 * 2);
               int var14 = var2 / var13;
               if (var14 > 0) {
                  int var15 = Math.max(1, var14 / 96);
                  double var16 = 0.0;
                  double var18 = 0.0;
                  float var20 = this.bassLp;
                  int var21 = 0;
                  int var22 = var13 * var15;

                  for (int var23 = 0; var23 + 1 < var2; var23 += var22) {
                     short var24 = (short)(var1[var23] & 0xFF | var1[var23 + 1] << 8);
                     float var25 = var24 / 32768.0F;
                     var20 += 0.14F * (var25 - var20);
                     var16 += var25 * var25;
                     var18 += var20 * var20;
                     var21++;
                  }

                  this.bassLp = var20;
                  if (var21 > 0) {
                     float var30 = (float)Math.sqrt(var16 / var21);
                     float var31 = (float)Math.sqrt(var18 / var21);
                     float var32 = Math.min(1.0F, var30 * 2.6F);
                     float var26 = Math.min(1.0F, var31 * 3.4F);
                     this.liveAmp = this.liveAmp * 0.45F + var32 * 0.55F;
                     this.liveBass = this.liveBass * 0.4F + var26 * 0.6F;
                  }
               }

               int var29 = AL10.alGetSourcei(this.alSource, 4112);
               if (var29 != 4114 && this.playing) {
                  AL10.alSourcePlay(this.alSource);
               }

               this.syncAlPosition(var7);
               return true;
            }

            int var10 = AL10.alGetSourcei(this.alSource, 4112);
            if (var10 != 4114 && this.playing && AL10.alGetSourcei(this.alSource, 4117) > 0) {
               AL10.alSourcePlay(this.alSource);
            }

            this.syncAlPosition(var7);
            Thread.sleep(15L);
         }
      }

      return false;
   }

   private void drainOpenAl(long var1) throws InterruptedException {
      this.decodingFinished = true;
      ArrayList var3 = new ArrayList(8);

      while (this.trackGenerationId.get() == var1 && this.active && this.pendingSeekMs < 0L) {
         if (!this.playing) {
            try {
               if (AL10.alGetSourcei(this.alSource, 4112) == 4114) {
                  AL10.alSourcePause(this.alSource);
               }
            } catch (Throwable var7) {
            }

            Thread.sleep(40L);
         } else {
            this.syncAlPosition(var3);
            int var4 = AL10.alGetSourcei(this.alSource, 4112);
            int var5 = AL10.alGetSourcei(this.alSource, 4117);
            int var6 = AL10.alGetSourcei(this.alSource, 4118);
            if (var5 == 0 || var4 == 4116 && var6 >= var5) {
               break;
            }

            if (var4 != 4114 && this.playing && var5 > var6) {
               AL10.alSourcePlay(this.alSource);
            }

            Thread.sleep(20L);
         }
      }
   }

   private List<Integer> resetBuffersForStream() {
      this.cleanupOpenAlQueue();
      ArrayList var1 = new ArrayList(8);
      if (this.alBuffers != null) {
         for (int var5 : this.alBuffers) {
            var1.add(var5);
         }
      }

      return var1;
   }

   private static long computeMp3ActualDurationMs(Path var0) {
      try (BufferedInputStream var1 = new BufferedInputStream(Files.newInputStream(var0), 32768)) {
         Bitstream var2 = new Bitstream(var1);

         try {
            double var3 = 0.0;

            Header var5;
            while ((var5 = var2.readFrame()) != null) {
               var3 += var5.ms_per_frame();
               var2.closeFrame();
            }

            return Math.round(var3);
         } finally {
            try {
               var2.close();
            } catch (Throwable var18) {
            }
         }
      } catch (Throwable var21) {
         return 0L;
      }
   }

   private static long computeAdtsAacActualDurationMs(Path var0) {
      try (BufferedInputStream var1 = new BufferedInputStream(Files.newInputStream(var0), 16384)) {
         ADTSDemultiplexer var2 = new ADTSDemultiplexer(var1);
         int var3 = var2.getSampleFrequency();
         if (var3 <= 0) {
            var3 = 44100;
         }

         long var4 = 0L;

         while (true) {
            try {
               if (var2.skipNextFrame() <= 0) {
                  break;
               }

               var4++;
            } catch (IOException var9) {
               break;
            }
         }

         return var4 > 0L ? var4 * 1024L * 1000L / Math.max(1, var3) : 0L;
      } catch (Throwable var11) {
         return 0L;
      }
   }

   private boolean playMp3(NativeAudioPlayer.NativeTrack var1, Path var2, long var3) throws Exception {
      long var5 = 0L;
      byte[] var7 = new byte[65536];
      long var8 = Files.size(var2);
      long var10 = computeMp3ActualDurationMs(var2);
      if (var10 > 0L) {
         this.verifyStreamDurationNotTruncated(var1, var10);
         this.reportActualDurationMs(var1, var10, var3);
      }

      while (this.trackGenerationId.get() == var3) {
         if (!this.active) {
            return false;
         }

         List var12 = this.resetBuffersForStream();
         this.pendingSeekMs = -1L;
         this.basePositionMs = var5;
         this.decodedMs = 0L;
         BufferedInputStream var13 = new BufferedInputStream(Files.newInputStream(var2), 32768);

         boolean var58;
         label313: {
            try {
               Bitstream var14 = new Bitstream(var13);

               try {
                  Decoder var15 = new Decoder();
                  double var16 = 0.0;
                  double var18 = 0.0;
                  int var20 = 0;
                  int var21 = 44100;
                  int var22 = 2;
                  boolean var23 = var10 > 0L || this.estimatedTotalMs > 0L;
                  int var24 = 0;
                  int var25 = 0;

                  while (this.trackGenerationId.get() == var3 && this.active) {
                     if (this.pendingSeekMs >= 0L) {
                        var5 = this.pendingSeekMs;
                        break;
                     }

                     Header var28;
                     try {
                        var28 = var14.readFrame();
                     } catch (Throwable var50) {
                        if (var24 > 0) {
                           if (++var25 <= 8) {
                              try {
                                 var14.closeFrame();
                              } catch (Throwable var48) {
                              }
                              continue;
                           }
                        }

                        throw var50;
                     }

                     if (!var23 && var28 != null) {
                        var23 = true;

                        try {
                           int var31 = (int)Math.min(2147483647L, var8);
                           long var29;
                           if (var31 > 0 && (var29 = Math.round(var28.total_ms(var31))) > 0L) {
                              this.estimatedTotalMs = var29;
                              if (var1.durationMs <= 0L) {
                                 var1.durationMs = var29;
                              }
                           }
                        } catch (Throwable var47) {
                        }
                     }

                     if (var28 == null) {
                        if (var24 == 0 && var5 == 0L) {
                           throw new IOException("Stream MP3 tidak memiliki frame audio yang valid");
                        }

                        if (var20 > 0) {
                           this.queuePcmChunk(var7, var20, var21, var22, var3, var12);
                        }

                        if (this.pendingSeekMs >= 0L) {
                           var5 = this.pendingSeekMs;
                           break;
                        }

                        this.drainOpenAl(var3);
                        if (this.pendingSeekMs >= 0L) {
                           var5 = this.pendingSeekMs;
                           break;
                        }

                        boolean var57 = this.trackGenerationId.get() == var3 && this.active;
                        var58 = var57;
                        break label313;
                     }

                     float var56 = var28.ms_per_frame();
                     if (var16 + var56 < var5) {
                        var16 += var56;
                        var14.closeFrame();
                     } else {
                        SampleBuffer var30;
                        try {
                           var30 = (SampleBuffer)var15.decodeFrame(var28, var14);
                           var25 = 0;
                        } catch (Throwable var49) {
                           var14.closeFrame();
                           if (var24 > 0) {
                              if (++var25 <= 8) {
                                 this.decodedMs = Math.round(var18 += var56);
                                 continue;
                              }
                           }

                           throw var49;
                        }

                        var24++;
                        var21 = var15.getOutputFrequency();
                        var22 = Math.max(1, Math.min(2, var15.getOutputChannels()));
                        short[] var59 = var30.getBuffer();
                        int var32 = var30.getBufferLength();
                        if (var20 + var32 * 2 > var7.length) {
                           var7 = Arrays.copyOf(var7, Math.max(var7.length * 2, var20 + var32 * 2));
                        }

                        for (int var27 = 0; var27 < var32; var27++) {
                           short var26 = var59[var27];
                           var7[var20++] = (byte)(var26 & 0xFF);
                           var7[var20++] = (byte)(var26 >>> 8 & 0xFF);
                        }

                        var14.closeFrame();
                        this.decodedMs = Math.round(var18 += var56);
                        int var55 = Math.max(8192, var21 * var22 * 2 / 10);
                        if (var20 >= var55) {
                           short var54 = (short)(this.queuePcmChunk(var7, var20, var21, var22, var3, var12) ? 1 : 0);
                           var20 = 0;
                           if (var54 == 0) {
                              if (this.pendingSeekMs >= 0L) {
                                 var5 = this.pendingSeekMs;
                              }
                              break;
                           }
                        }
                     }
                  }
               } finally {
                  try {
                     var14.close();
                  } catch (Throwable var46) {
                  }
               }
            } catch (Throwable var52) {
               try {
                  var13.close();
               } catch (Throwable var45) {
                  var52.addSuppressed(var45);
               }

               throw var52;
            }

            var13.close();
            if (this.pendingSeekMs >= 0L) {
               var5 = this.pendingSeekMs;
            } else if (this.trackGenerationId.get() == var3 && this.active) {
               return true;
            }
            continue;
         }

         var13.close();
         return var58;
      }

      return false;
   }

   private boolean playAacOrMp4(NativeAudioPlayer.NativeTrack var1, Path var2, String var3, long var4) throws Exception {
      if ("aac".equals(var3) && !looksLikeMp4File(var2)) {
         return this.playAdtsAac(var1, var2, var4);
      }

      if (hasMoofBox(var2)) {
         return this.playFragmentedMp4(var1, var2, var4);
      }

      long var6 = 0L;
      byte[] var8 = new byte[65536];

      while (this.trackGenerationId.get() == var4 && this.active) {
         List var9 = this.resetBuffersForStream();
         this.pendingSeekMs = -1L;
         this.basePositionMs = var6;
         this.decodedMs = 0L;
         boolean var10 = false;
         RandomAccessFile var11 = new RandomAccessFile(var2.toFile(), "r");

         try {
            MP4InputStream var12 = MP4InputStream.open(var11);

            try {
               MP4Container var13 = new MP4Container(var12);
               Movie var14 = var13.getMovie();
               if (var14 == null) {
                  throw new IOException("MP4 tidak memiliki atom movie yang valid");
               }

               List var15 = var14.getTracks(AudioTrack.AudioCodec.AAC);
               if (var15.isEmpty()) {
                  var15 = var14.getTracks(Type.AUDIO);
               }

               if (var15.isEmpty()) {
                  throw new IOException("No AAC audio track in MP4");
               }

               AudioTrack var16 = (AudioTrack)var15.get(0);
               if (!var16.hasMoreFrames()) {
                  throw new IOException("Stream MP4/AAC tidak memiliki frame audio (0 frames)");
               }

               double var17 = var14.getDuration();
               if (var17 > 0.0) {
                  long var19 = Math.round(var17 * 1000.0);
                  this.verifyStreamDurationNotTruncated(var1, var19);
                  this.reportActualDurationMs(var1, var19, var4);
               }

               if (var6 > 0L) {
                  var16.seek(var6 / 1000.0);
               }

               dev.nebulamusicmusic.lib.jaad.aac.Decoder var45 = dev.nebulamusicmusic.lib.jaad.aac.Decoder.create(var16.getDecoderSpecificInfo().getData());
               dev.nebulamusicmusic.lib.jaad.SampleBuffer var20 = new dev.nebulamusicmusic.lib.jaad.SampleBuffer();
               var20.setBigEndian(false);
               int var21 = 0;
               int var22 = Math.max(8000, var16.getSampleRate());
               int var23 = Math.max(1, Math.min(2, var16.getChannelCount()));
               double var24 = 0.0;
               int var26 = 0;
               int var27 = 0;

               while (this.trackGenerationId.get() == var4 && this.active && var16.hasMoreFrames()) {
                  if (this.pendingSeekMs >= 0L) {
                     var6 = this.pendingSeekMs;
                     var10 = true;
                     break;
                  }

                  Frame var29 = var16.readNextFrame();
                  if (var29 == null) {
                     break;
                  }

                  try {
                     var45.decodeFrame(var29.getData(), var20);
                     var27 = 0;
                  } catch (Throwable var42) {
                     if (var26 > 0) {
                        if (++var27 <= 8) {
                           continue;
                        }
                     }

                     throw var42;
                  }

                  byte[] var30 = var20.getData();
                  if (var30 != null && var30.length > 0) {
                     var26++;
                     int var31 = var20.getSampleRate() > 0 ? var20.getSampleRate() : var22;
                     int var32 = var20.getChannels() > 0 ? Math.max(1, Math.min(2, var20.getChannels())) : var23;
                     if (var21 > 0 && (var31 != var22 || var32 != var23)) {
                        boolean var33 = this.queuePcmChunk(var8, var21, var22, var23, var4, var9);
                        var21 = 0;
                        if (!var33) {
                           if (this.pendingSeekMs >= 0L) {
                              var6 = this.pendingSeekMs;
                              var10 = true;
                           }
                           break;
                        }
                     }

                     var22 = var31;
                     var23 = var32;
                     if (var21 + var30.length > var8.length) {
                        var8 = Arrays.copyOf(var8, Math.max(var8.length * 2, var21 + var30.length));
                     }

                     System.arraycopy(var30, 0, var8, var21, var30.length);
                     var21 += var30.length;
                     var24 += var30.length * 1000.0 / Math.max(1, var22 * var23 * 2);
                     this.decodedMs = Math.round(var24);
                  }

                  if (var21 >= Math.max(8192, var22 * var23 * 2 / 10)) {
                     boolean var46 = this.queuePcmChunk(var8, var21, var22, var23, var4, var9);
                     var21 = 0;
                     if (!var46) {
                        if (this.pendingSeekMs >= 0L) {
                           var6 = this.pendingSeekMs;
                           var10 = true;
                        }
                        break;
                     }
                  }
               }

               if (!var10 && this.pendingSeekMs < 0L && this.trackGenerationId.get() == var4 && this.active) {
                  if (var26 == 0 && var6 == 0L) {
                     throw new IOException("Stream MP4/AAC tidak memiliki frame audio (0 frames)");
                  }

                  if (var21 > 0) {
                     this.queuePcmChunk(var8, var21, var22, var23, var4, var9);
                  }

                  if (this.pendingSeekMs >= 0L) {
                     var6 = this.pendingSeekMs;
                  } else {
                     this.drainOpenAl(var4);
                     if (this.pendingSeekMs < 0L) {
                        return this.trackGenerationId.get() == var4 && this.active;
                     }

                     var6 = this.pendingSeekMs;
                  }
                  continue;
               }
            } finally {
               if (var12 != null) {
                  var12.close();
               }
            }
         } finally {
            var11.close();
         }

         if (!var10 && this.pendingSeekMs < 0L) {
            break;
         }

         if (this.pendingSeekMs >= 0L) {
            var6 = this.pendingSeekMs;
         }
      }

      return false;
   }

   private boolean playFragmentedMp4(NativeAudioPlayer.NativeTrack var1, Path var2, long var3) throws Exception {
      NativeAudioPlayer.Fmp4ParseResult var5 = parseFragmentedMp4(var2);
      if (var5.audioSpecificConfig != null && var5.audioSpecificConfig.length >= 2 && !var5.samples.isEmpty()) {
         long var6 = Math.max(1L, var5.timescale);
         long var8 = 0L;

         for (NativeAudioPlayer.Fmp4Sample var11 : var5.samples) {
            var8 += Math.max(1, var11.durationTicks);
         }

         long var42 = var8 * 1000L / var6;
         if (var42 > 0L) {
            this.verifyStreamDurationNotTruncated(var1, var42);
            this.reportActualDurationMs(var1, var42, var3);
         }

         long var12 = 0L;
         byte[] var14 = new byte[65536];

         RandomAccessFile var17;
         int var44;
         label202:
         while (true) {
            label200:
            while (true) {
               label198: {
                  boolean var43;
                  label197: {
                     while (this.trackGenerationId.get() == var3 && this.active) {
                        List var15 = this.resetBuffersForStream();
                        this.pendingSeekMs = -1L;
                        this.basePositionMs = var12;
                        this.decodedMs = 0L;
                        boolean var16 = false;
                        var17 = new RandomAccessFile(var2.toFile(), "r");

                        try {
                           dev.nebulamusicmusic.lib.jaad.aac.Decoder var18 = dev.nebulamusicmusic.lib.jaad.aac.Decoder.create(var5.audioSpecificConfig);
                           dev.nebulamusicmusic.lib.jaad.SampleBuffer var19 = new dev.nebulamusicmusic.lib.jaad.SampleBuffer();
                           var19.setBigEndian(false);
                           int var20 = 0;
                           int var21 = 44100;
                           int var22 = 2;
                           double var23 = 0.0;
                           int var25 = 0;
                           int var26 = 0;
                           long var27 = var12 * var6 / 1000L;
                           long var29 = 0L;

                           for (NativeAudioPlayer.Fmp4Sample var32 : var5.samples) {
                              if (this.trackGenerationId.get() != var3 || !this.active) {
                                 var44 = 0;
                                 break label202;
                              }

                              if (this.pendingSeekMs >= 0L) {
                                 var12 = this.pendingSeekMs;
                                 var16 = true;
                                 break;
                              }

                              var44 = Math.max(1, var32.durationTicks);
                              if (var29 + var44 < var27) {
                                 var29 += var44;
                              } else {
                                 var29 += var44;
                                 if (var32.size > 0 && var32.size <= 1048576) {
                                    byte[] var34 = new byte[var32.size];
                                    var17.seek(var32.fileOffset);
                                    var17.readFully(var34);

                                    try {
                                       var18.decodeFrame(var34, var19);
                                       var26 = 0;
                                    } catch (Throwable var40) {
                                       if (var25 > 0) {
                                          if (++var26 <= 8) {
                                             continue;
                                          }
                                       }

                                       throw var40;
                                    }

                                    byte[] var35 = var19.getData();
                                    if (var35 != null && var35.length > 0) {
                                       var25++;
                                       int var36 = var19.getSampleRate() > 0 ? var19.getSampleRate() : var21;
                                       int var37 = var19.getChannels() > 0 ? Math.max(1, Math.min(2, var19.getChannels())) : var22;
                                       if (var20 > 0 && (var36 != var21 || var37 != var22)) {
                                          boolean var38 = this.queuePcmChunk(var14, var20, var21, var22, var3, var15);
                                          var20 = 0;
                                          if (!var38) {
                                             if (this.pendingSeekMs >= 0L) {
                                                var12 = this.pendingSeekMs;
                                                var16 = true;
                                             }
                                             break;
                                          }
                                       }

                                       var21 = var36;
                                       var22 = var37;
                                       if (var20 + var35.length > var14.length) {
                                          var14 = Arrays.copyOf(var14, Math.max(var14.length * 2, var20 + var35.length));
                                       }

                                       System.arraycopy(var35, 0, var14, var20, var35.length);
                                       var20 += var35.length;
                                       var23 += var35.length * 1000.0 / Math.max(1, var21 * var22 * 2);
                                       this.decodedMs = Math.round(var23);
                                    }

                                    int var45 = Math.max(8192, var21 * var22 * 2 / 10);
                                    if (var20 >= var45) {
                                       boolean var46 = this.queuePcmChunk(var14, var20, var21, var22, var3, var15);
                                       var20 = 0;
                                       if (!var46) {
                                          if (this.pendingSeekMs >= 0L) {
                                             var12 = this.pendingSeekMs;
                                             var16 = true;
                                          }
                                          break;
                                       }
                                    }
                                 }
                              }
                           }

                           if (!var16 && this.pendingSeekMs < 0L && this.trackGenerationId.get() == var3 && this.active) {
                              if (var25 == 0 && var12 == 0L) {
                                 throw new IOException("Stream fMP4/AAC tidak memiliki frame audio yang valid");
                              }

                              if (var20 > 0) {
                                 this.queuePcmChunk(var14, var20, var21, var22, var3, var15);
                              }

                              if (this.pendingSeekMs >= 0L) {
                                 var12 = this.pendingSeekMs;
                                 break label200;
                              }

                              this.drainOpenAl(var3);
                              if (this.pendingSeekMs >= 0L) {
                                 var12 = this.pendingSeekMs;
                                 break label198;
                              }

                              var43 = this.trackGenerationId.get() == var3 && this.active;
                              break label197;
                           }
                        } catch (Throwable var41) {
                           try {
                              var17.close();
                           } catch (Throwable var39) {
                              var41.addSuppressed(var39);
                           }

                           throw var41;
                        }

                        var17.close();
                        if (!var16 && this.pendingSeekMs < 0L) {
                           break;
                        }

                        if (this.pendingSeekMs >= 0L) {
                           var12 = this.pendingSeekMs;
                        }
                     }

                     return false;
                  }

                  var17.close();
                  return var43;
               }

               var17.close();
            }

            var17.close();
         }

         var17.close();
         return var44 != 0;
      } else {
         throw new IOException("Stream fMP4/AAC tidak memiliki konfigurasi atau sample audio");
      }
   }

   private static boolean hasMoofBox(Path var0) {
      try (RandomAccessFile var1 = new RandomAccessFile(var0.toFile(), "r")) {
         long var2 = var1.length();
         long var4 = 0L;
         byte[] var6 = new byte[16];

         while (var4 + 8L <= var2) {
            var1.seek(var4);
            var1.readFully(var6, 0, 8);
            long var7 = (long)(var6[0] & 0xFF) << 24 | (long)(var6[1] & 0xFF) << 16 | (long)(var6[2] & 0xFF) << 8 | var6[3] & 0xFF;
            String var9 = new String(var6, 4, 4, StandardCharsets.ISO_8859_1);
            if (var7 == 1L && var4 + 16L <= var2) {
               var1.readFully(var6, 8, 8);
               var7 = (long)(var6[8] & 0xFF) << 56
                  | (long)(var6[9] & 0xFF) << 48
                  | (long)(var6[10] & 0xFF) << 40
                  | (long)(var6[11] & 0xFF) << 32
                  | (long)(var6[12] & 0xFF) << 24
                  | (long)(var6[13] & 0xFF) << 16
                  | (long)(var6[14] & 0xFF) << 8
                  | var6[15] & 0xFF;
            } else if (var7 == 0L) {
               var7 = var2 - var4;
            }

            if ("moof".equals(var9)) {
               return true;
            }

            if (var7 < 8L || var4 + var7 > var2) {
               break;
            }

            var4 += var7;
         }
      } catch (Throwable var13) {
      }

      return false;
   }

   private static NativeAudioPlayer.Fmp4ParseResult parseFragmentedMp4(Path var0) throws IOException {
      byte[] var1 = null;
      long var2 = 44100L;
      int var4 = 1024;
      int var5 = 0;
      ArrayList var6 = new ArrayList();

      try (RandomAccessFile var7 = new RandomAccessFile(var0.toFile(), "r")) {
         long var8 = var7.length();
         long var10 = 0L;
         byte[] var12 = new byte[16];

         while (var10 + 8L <= var8) {
            var7.seek(var10);
            var7.readFully(var12, 0, 8);
            long var13 = (long)(var12[0] & 0xFF) << 24 | (long)(var12[1] & 0xFF) << 16 | (long)(var12[2] & 0xFF) << 8 | var12[3] & 0xFF;
            byte var15 = 8;
            String var16 = new String(var12, 4, 4, StandardCharsets.ISO_8859_1);
            if (var13 == 1L && var10 + 16L <= var8) {
               var7.readFully(var12, 8, 8);
               var13 = (long)(var12[8] & 0xFF) << 56
                  | (long)(var12[9] & 0xFF) << 48
                  | (long)(var12[10] & 0xFF) << 40
                  | (long)(var12[11] & 0xFF) << 32
                  | (long)(var12[12] & 0xFF) << 24
                  | (long)(var12[13] & 0xFF) << 16
                  | (long)(var12[14] & 0xFF) << 8
                  | var12[15] & 0xFF;
               var15 = 16;
            } else if (var13 == 0L) {
               var13 = var8 - var10;
            }

            if (var13 < var15 || var10 + var13 > var8) {
               break;
            }

            if ("moov".equals(var16) && var13 <= 4194304L) {
               byte[] var21 = new byte[(int)var13];
               var7.seek(var10);
               var7.readFully(var21);
               NativeAudioPlayer.Fmp4MoovInfo var18 = parseMoovInfo(var21, var15, var21.length);
               if (var18.audioSpecificConfig != null) {
                  var1 = var18.audioSpecificConfig;
               }

               if (var18.timescale > 0L) {
                  var2 = var18.timescale;
               }

               if (var18.trexDefaultDur > 0) {
                  var4 = var18.trexDefaultDur;
               }

               if (var18.trexDefaultSize > 0) {
                  var5 = var18.trexDefaultSize;
               }
            } else if ("moof".equals(var16) && var13 <= 4194304L) {
               byte[] var17 = new byte[(int)var13];
               var7.seek(var10);
               var7.readFully(var17);
               parseMoofSamples(var17, var15, var17.length, var10, var10 + var13 + 8L, var4, var5, var6);
            }

            var10 += var13;
         }
      }

      return new NativeAudioPlayer.Fmp4ParseResult(var1, var2, var6);
   }

   private static NativeAudioPlayer.Fmp4MoovInfo parseMoovInfo(byte[] var0, int var1, int var2) {
      NativeAudioPlayer.Fmp4MoovInfo var3 = new NativeAudioPlayer.Fmp4MoovInfo();
      walkMoovBoxes(var0, var1, var2, var3, new long[]{0L});
      return var3;
   }

   private static void walkMoovBoxes(byte[] var0, int var1, int var2, NativeAudioPlayer.Fmp4MoovInfo var3, long[] var4) {
      int var5 = var1;

      while (var5 + 8 <= var2) {
         int var6 = readS32BE(var0, var5);
         if (var6 < 8 || var5 + var6 > var2) {
            break;
         }

         String var7 = new String(var0, var5 + 4, 4, StandardCharsets.ISO_8859_1);
         int var8 = var5 + 8;
         int var9 = var5 + var6;
         if ("trak".equals(var7)) {
            long[] var10 = new long[]{0L};
            walkMoovBoxes(var0, var8, var9, var3, var10);
         } else if (!"mdia".equals(var7) && !"minf".equals(var7) && !"stbl".equals(var7) && !"mvex".equals(var7)) {
            if ("mdhd".equals(var7) && var8 + 20 <= var9) {
               int var16 = var0[var8] & 255;
               int var17 = var16 == 1 ? var8 + 20 : var8 + 12;
               if (var17 + 4 <= var9) {
                  long var12 = readU32BE(var0, var17);
                  if (var12 > 0L) {
                     var4[0] = var12;
                  }
               }
            } else if ("trex".equals(var7) && var8 + 20 <= var9) {
               int var15 = readS32BE(var0, var8 + 12);
               int var11 = readS32BE(var0, var8 + 16);
               if (var15 > 0) {
                  var3.trexDefaultDur = var15;
               }

               if (var11 > 0) {
                  var3.trexDefaultSize = var11;
               }
            } else if ("stsd".equals(var7) && var8 + 8 < var9) {
               walkMoovBoxes(var0, var8 + 8, var9, var3, var4);
            } else if ("mp4a".equals(var7) && var8 + 28 < var9) {
               walkMoovBoxes(var0, var8 + 28, var9, var3, var4);
               if (var3.audioSpecificConfig != null && var4[0] > 0L) {
                  var3.timescale = var4[0];
               }
            } else if ("esds".equals(var7) && var8 + 4 < var9) {
               byte[] var14 = extractEsdsAudioSpecificConfig(var0, var8 + 4, var9);
               if (var14 != null && var14.length >= 2) {
                  var3.audioSpecificConfig = var14;
                  if (var4[0] > 0L) {
                     var3.timescale = var4[0];
                  }
               }
            }
         } else {
            walkMoovBoxes(var0, var8, var9, var3, var4);
         }

         var5 += var6;
      }
   }

   private static byte[] extractEsdsAudioSpecificConfig(byte[] var0, int var1, int var2) {
      int var9 = var1;

      while (var9 + 2 <= var2) {
         int var4 = var0[var9++] & 255;
         int var5 = 0;

         for (int var6 = 0; var6 < 4 && var9 < var2; var6++) {
            int var7 = var0[var9++] & 255;
            var5 = var5 << 7 | var7 & 127;
            if ((var7 & 128) == 0) {
               break;
            }
         }

         if (var5 < 0 || var9 + var5 > var2) {
            break;
         }

         if (var4 == 3) {
            if (var9 + 3 > var2) {
               break;
            }

            var9 += 2;
            int var10 = var0[var9++] & 255;
            if ((var10 & 128) != 0) {
               var9 += 2;
            }

            if ((var10 & 64) != 0 && var9 < var2) {
               var9 += 1 + (var0[var9] & 255);
            }

            if ((var10 & 32) != 0) {
               var9 += 2;
            }
         } else if (var4 == 4) {
            if (var9 + 13 > var2) {
               break;
            }

            var9 += 13;
         } else {
            if (var4 == 5) {
               return Arrays.copyOfRange(var0, var9, var9 + var5);
            }

            var9 += var5;
         }
      }

      return null;
   }

   private static void parseMoofSamples(byte[] var0, int var1, int var2, long var3, long var5, int var7, int var8, List<NativeAudioPlayer.Fmp4Sample> var9) {
      int var10 = var1;

      while (var10 + 8 <= var2) {
         int var11 = readS32BE(var0, var10);
         if (var11 < 8 || var10 + var11 > var2) {
            break;
         }

         String var12 = new String(var0, var10 + 4, 4, StandardCharsets.ISO_8859_1);
         if ("traf".equals(var12)) {
            parseTrafSamples(var0, var10 + 8, var10 + var11, var3, var5, var7, var8, var9);
         }

         var10 += var11;
      }
   }

   private static void parseTrafSamples(byte[] var0, int var1, int var2, long var3, long var5, int var7, int var8, List<NativeAudioPlayer.Fmp4Sample> var9) {
      long var10 = var3;
      boolean var12 = false;
      int var13 = var7;
      int var14 = var8;
      int var15 = var1;
      long var16 = var5;

      while (var15 + 8 <= var2) {
         int var18 = readS32BE(var0, var15);
         if (var18 < 8 || var15 + var18 > var2) {
            break;
         }

         String var19 = new String(var0, var15 + 4, 4, StandardCharsets.ISO_8859_1);
         int var20 = var15 + 8;
         int var21 = var15 + var18;
         if ("tfhd".equals(var19) && var20 + 8 <= var21) {
            int var30 = readU24BE(var0, var20 + 1);
            int var31 = var20 + 8;
            if ((var30 & 1) != 0 && var31 + 8 <= var21) {
               var10 = readS64BE(var0, var31);
               var12 = true;
               var16 = var10;
               var31 += 8;
            } else if ((var30 & 131072) != 0) {
               var10 = var3;
               var12 = true;
               var16 = var10;
            }

            if ((var30 & 2) != 0) {
               var31 += 4;
            }

            if ((var30 & 8) != 0 && var31 + 4 <= var21) {
               var13 = readS32BE(var0, var31);
               var31 += 4;
            }

            if ((var30 & 16) != 0 && var31 + 4 <= var21) {
               var14 = readS32BE(var0, var31);
               var31 += 4;
            }
         } else if ("trun".equals(var19) && var20 + 8 <= var21) {
            int var22 = readU24BE(var0, var20 + 1);
            int var23 = readS32BE(var0, var20 + 4);
            int var24 = var20 + 8;
            long var25 = var16;
            if ((var22 & 1) != 0 && var24 + 4 <= var21) {
               int var27 = readS32BE(var0, var24);
               var25 = (var12 ? var10 : var3) + var27;
               var24 += 4;
            }

            if ((var22 & 4) != 0) {
               var24 += 4;
            }

            for (int var33 = 0; var33 < var23 && var24 <= var21; var33++) {
               int var28 = var13;
               int var29 = var14;
               if ((var22 & 256) != 0 && var24 + 4 <= var21) {
                  var28 = readS32BE(var0, var24);
                  var24 += 4;
               }

               if ((var22 & 512) != 0 && var24 + 4 <= var21) {
                  var29 = readS32BE(var0, var24);
                  var24 += 4;
               }

               if ((var22 & 1024) != 0) {
                  var24 += 4;
               }

               if ((var22 & 2048) != 0) {
                  var24 += 4;
               }

               var9.add(new NativeAudioPlayer.Fmp4Sample(var25, var29, var28));
               var25 += Math.max(0, var29);
            }

            var16 = var25;
         }

         var15 += var18;
      }
   }

   private static int readU24BE(byte[] var0, int var1) {
      return (var0[var1] & 0xFF) << 16 | (var0[var1 + 1] & 0xFF) << 8 | var0[var1 + 2] & 0xFF;
   }

   private static int readS32BE(byte[] var0, int var1) {
      return (var0[var1] & 0xFF) << 24 | (var0[var1 + 1] & 0xFF) << 16 | (var0[var1 + 2] & 0xFF) << 8 | var0[var1 + 3] & 0xFF;
   }

   private static long readU32BE(byte[] var0, int var1) {
      return readS32BE(var0, var1) & 4294967295L;
   }

   private static long readS64BE(byte[] var0, int var1) {
      return (long)(var0[var1] & 0xFF) << 56
         | (long)(var0[var1 + 1] & 0xFF) << 48
         | (long)(var0[var1 + 2] & 0xFF) << 40
         | (long)(var0[var1 + 3] & 0xFF) << 32
         | (long)(var0[var1 + 4] & 0xFF) << 24
         | (long)(var0[var1 + 5] & 0xFF) << 16
         | (long)(var0[var1 + 6] & 0xFF) << 8
         | var0[var1 + 7] & 0xFF;
   }

   private boolean playAdtsAac(NativeAudioPlayer.NativeTrack var1, Path var2, long var3) throws Exception {
      long var5 = computeAdtsAacActualDurationMs(var2);
      if (var5 > 0L) {
         this.verifyStreamDurationNotTruncated(var1, var5);
         this.reportActualDurationMs(var1, var5, var3);
      }

      List var7 = this.resetBuffersForStream();
      this.basePositionMs = 0L;
      this.decodedMs = 0L;
      this.pendingSeekMs = -1L;
      byte[] var8 = new byte[65536];
      int var9 = 0;

      try (BufferedInputStream var10 = new BufferedInputStream(Files.newInputStream(var2), 16384)) {
         ADTSDemultiplexer var11 = new ADTSDemultiplexer(var10);
         dev.nebulamusicmusic.lib.jaad.aac.Decoder var12 = dev.nebulamusicmusic.lib.jaad.aac.Decoder.create(var11.getDecoderInfo());
         dev.nebulamusicmusic.lib.jaad.SampleBuffer var13 = new dev.nebulamusicmusic.lib.jaad.SampleBuffer();
         var13.setBigEndian(false);
         int var14 = 44100;
         int var15 = 2;
         double var16 = 0.0;

         while (this.trackGenerationId.get() == var3 && this.active) {
            byte[] var18;
            try {
               var18 = var11.readNextFrame();
            } catch (IOException var24) {
               break;
            }

            if (var18 == null) {
               break;
            }

            var12.decodeFrame(var18, var13);
            byte[] var19 = var13.getData();
            if (var19 != null && var19.length > 0) {
               int var20 = var13.getSampleRate() > 0 ? var13.getSampleRate() : var14;
               int var21 = var13.getChannels() > 0 ? Math.max(1, Math.min(2, var13.getChannels())) : var15;
               if (var9 > 0 && (var20 != var14 || var21 != var15)) {
                  if (!this.queuePcmChunk(var8, var9, var14, var15, var3, var7)) {
                     return false;
                  }

                  var9 = 0;
               }

               var14 = var20;
               var15 = var21;
               if (var9 + var19.length > var8.length) {
                  var8 = Arrays.copyOf(var8, Math.max(var8.length * 2, var9 + var19.length));
               }

               System.arraycopy(var19, 0, var8, var9, var19.length);
               var9 += var19.length;
               var16 += var19.length * 1000.0 / Math.max(1, var14 * var15 * 2);
               this.decodedMs = Math.round(var16);
            }

            if (var9 >= 16384) {
               boolean var28 = this.queuePcmChunk(var8, var9, var14, var15, var3, var7);
               var9 = 0;
               if (!var28) {
                  return false;
               }
            }
         }

         if (var9 > 0) {
            this.queuePcmChunk(var8, var9, var14, var15, var3, var7);
         }

         this.drainOpenAl(var3);
         return this.trackGenerationId.get() == var3 && this.active;
      }
   }

   private boolean playOgg(Path var1, long var2) throws Exception {
      byte[] var4 = Files.readAllBytes(var1);
      ByteBuffer var5 = MemoryUtil.memAlloc(var4.length);
      IntBuffer var6 = MemoryUtil.memAllocInt(1);
      IntBuffer var7 = MemoryUtil.memAllocInt(1);
      ShortBuffer var8 = null;

      try {
         var5.put(var4);
         var5.flip();
         var8 = STBVorbis.stb_vorbis_decode_memory(var5, var6, var7);
         MemoryUtil.memFree(var5);
         var5 = null;
         if (var8 == null) {
            throw new IOException("STBVorbis decode failed");
         }

         int var9 = Math.max(1, Math.min(2, var6.get(0)));
         int var10 = Math.max(8000, var7.get(0));
         return this.playShortBufferLoop(var8, var10, var9, var2);
      } finally {
         if (var5 != null) {
            MemoryUtil.memFree(var5);
         }

         MemoryUtil.memFree(var6);
         MemoryUtil.memFree(var7);
         if (var8 != null) {
            MemoryUtil.memFree(var8);
         }
      }
   }

   private boolean playShortBufferLoop(ShortBuffer var1, int var2, int var3, long var4) throws Exception {
      int var6 = var1.limit();
      int var7 = var2 * var3 * 2;
      if (var7 > 0) {
         long var8 = var6 * 2L * 1000L / var7;
         this.verifyStreamDurationNotTruncated(this.activeTrack, var8);
         this.reportActualDurationMs(this.activeTrack, var8, var4);
      }

      int var18 = Math.max(4096, var2 * var3 / 10);
      byte[] var9 = new byte[var18 * 2];
      long var10 = 0L;

      while (this.trackGenerationId.get() == var4 && this.active) {
         List var12 = this.resetBuffersForStream();
         this.pendingSeekMs = -1L;
         this.basePositionMs = var10;
         this.decodedMs = 0L;
         int var13 = (int)(var10 * var2 * var3 / 1000L);
         var13 -= var13 % var3;
         int var21;
         int var14 = var21 = Math.max(0, Math.min(var6, var13));

         while (true) {
            if (var21 < var6 && this.trackGenerationId.get() == var4 && this.active) {
               int var15 = Math.min(var18, var6 - var21);

               for (int var16 = 0; var16 < var15; var16++) {
                  short var17 = var1.get(var21 + var16);
                  var9[var16 * 2] = (byte)(var17 & 0xFF);
                  var9[var16 * 2 + 1] = (byte)(var17 >>> 8 & 0xFF);
               }

               if (this.queuePcmChunk(var9, var15 * 2, var2, var3, var4, var12)) {
                  this.decodedMs = ((var21 += var15) - var14) * 1000L / Math.max(1, var2 * var3);
                  continue;
               }

               if (this.pendingSeekMs < 0L) {
                  return false;
               }

               var10 = this.pendingSeekMs;
            }

            if (this.pendingSeekMs >= 0L) {
               var10 = this.pendingSeekMs;
            } else {
               this.drainOpenAl(var4);
               if (this.pendingSeekMs < 0L) {
                  return this.trackGenerationId.get() == var4 && this.active;
               }

               var10 = this.pendingSeekMs;
            }
            break;
         }
      }

      return false;
   }

   private boolean playWav(Path var1, long var2) throws Exception {
      NativeAudioPlayer.PcmAudio var4 = decodeWavToPcm(var1, 0);
      byte[] var5 = var4.pcm16Le();
      int var6 = var4.sampleRate();
      int var7 = var4.channels();
      int var8 = Math.max(1, var6 * var7 * 2);
      if (var8 > 0) {
         long var9 = var5.length * 1000L / var8;
         this.verifyStreamDurationNotTruncated(this.activeTrack, var9);
         this.reportActualDurationMs(this.activeTrack, var9, var2);
      }

      int var19 = Math.max(8192, var8 / 10);
      int var10 = var7 * 2;
      var19 -= var19 % var10;
      if (var19 < var10) {
         var19 = var10;
      }

      long var11 = 0L;

      while (this.trackGenerationId.get() == var2 && this.active) {
         List var13 = this.resetBuffersForStream();
         this.pendingSeekMs = -1L;
         this.basePositionMs = var11;
         this.decodedMs = 0L;
         int var14 = (int)Math.min(var5.length, var11 * var8 / 1000L);
         var14 -= var14 % var10;
         int var15 = Math.max(0, var14);
         int var16 = var15;

         while (true) {
            if (var16 < var5.length && this.trackGenerationId.get() == var2 && this.active) {
               int var17 = Math.min(var19, var5.length - var16);
               byte[] var18 = Arrays.copyOfRange(var5, var16, var16 + var17);
               if (this.queuePcmChunk(var18, var17, var6, var7, var2, var13)) {
                  var16 += var17;
                  this.decodedMs = (var16 - var15) * 1000L / var8;
                  continue;
               }

               if (this.pendingSeekMs < 0L) {
                  return false;
               }

               var11 = this.pendingSeekMs;
            }

            if (this.pendingSeekMs >= 0L) {
               var11 = this.pendingSeekMs;
            } else {
               this.drainOpenAl(var2);
               if (this.pendingSeekMs < 0L) {
                  return this.trackGenerationId.get() == var2 && this.active;
               }

               var11 = this.pendingSeekMs;
            }
            break;
         }
      }

      return false;
   }

   private NativeAudioPlayer.StreamFile downloadToTempFile(String var1, long var2, long var4) throws IOException {
      return this.downloadToTempFile(var1, var2, var4, "");
   }

   private NativeAudioPlayer.StreamFile downloadToTempFile(String var1, long var2, long var4, String var6) throws IOException {
      if (var1 != null && !var1.isBlank()) {
         if (var1.startsWith("file:")) {
            Path var117 = Path.of(URI.create(var1));
            Path var118 = Files.createTempFile("nebula_audio_", ".tmp");

            try {
               Files.copy(var117, var118, StandardCopyOption.REPLACE_EXISTING);
               return new NativeAudioPlayer.StreamFile(var118, detectFormat(var118));
            } catch (Throwable var104) {
               try {
                  Files.deleteIfExists(var118);
               } catch (Throwable var103) {
               }

               if (var104 instanceof IOException) {
                  throw (IOException)var104;
               } else {
                  throw new IOException(var104);
               }
            }
         } else {
            if (NativeMusicHub.isDeprecatedPreviewUrl(var1)) {
               throw new IOException("Stream preview diblokir: " + var1);
            }

            if (NativeMusicHub.isStreamUrlExpired(var1)) {
               throw new NativeAudioPlayer.ExpiredStreamException(var1);
            }

            String var7 = var1.toLowerCase(Locale.ROOT);
            String var8 = var6 != null && !var6.isBlank()
               ? var6
               : (
                  !var7.contains("googlevideo.com") && !var7.contains("youtube.com")
                     ? "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                     : "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; en_US; Quest 3; Build/SQ3A.220605.009.A1) gzip"
               );
            String var9 = var1;
            int var10 = 0;

            while (var10 < 6) {
               if (this.trackGenerationId.get() == var4 && this.active && !Thread.currentThread().isInterrupted()) {
                  if (NativeMusicHub.isDeprecatedPreviewUrl(var9)) {
                     throw new IOException("Stream preview diblokir: " + var9);
                  }

                  if (NativeMusicHub.isStreamUrlExpired(var9)) {
                     throw new NativeAudioPlayer.ExpiredStreamException(var9);
                  }

                  HttpURLConnection var11 = (HttpURLConnection)new URL(var9).openConnection();
                  var11.setInstanceFollowRedirects(false);
                  var11.setConnectTimeout(6000);
                  var11.setReadTimeout(15000);
                  var11.setRequestProperty("User-Agent", var8);
                  var11.setRequestProperty("Accept", "*/*");
                  var11.setRequestProperty("Connection", "keep-alive");

                  int var12;
                  try {
                     var12 = var11.getResponseCode();
                  } catch (SocketTimeoutException var106) {
                     var11.disconnect();
                     Nebula.LOG.warn("[Nebula-Music] Timeout saat koneksi stream url={}", new Object[]{var9, var106});
                     throw new IOException("Timeout", var106);
                  }

                  if (var12 >= 300 && var12 < 400) {
                     String var119 = var11.getHeaderField("Location");
                     var11.disconnect();
                     if (var119 != null && !var119.isBlank()) {
                        var9 = new URL(new URL(var9), var119).toString();
                        var10++;
                        continue;
                     }

                     throw new IOException("Empty redirect");
                  }

                  if (var12 >= 400) {
                     var11.disconnect();
                     Nebula.LOG.warn("[Nebula-Music] HTTP {} saat mengunduh audio url={}", new Object[]{var12, var9});
                     throw new NativeAudioPlayer.StreamHttpException(var12, var9);
                  }

                  long var13 = var11.getContentLengthLong();
                  if (var13 > var2) {
                     var11.disconnect();
                     throw new IOException("Audio stream too large");
                  }

                  String var15 = var11.getContentType();
                  String var16 = var15 == null ? "" : var15.toLowerCase(Locale.ROOT);
                  boolean var17 = var9.toLowerCase(Locale.ROOT).contains(".m3u8") || var16.contains("mpegurl");
                  if (!var17 && var13 > 0L && var13 < 1000000L) {
                     var11.disconnect();
                     throw new IOException("Stream audio preview (< 1MB) ditolak: " + var13 + " B");
                  }

                  if (var17) {
                     String var120;
                     try (InputStream var121 = var11.getInputStream()) {
                        var120 = new String(var121.readNBytes(524288), StandardCharsets.UTF_8);
                     } finally {
                        var11.disconnect();
                     }

                     return this.downloadHlsToTempFile(var9, var120, var2, var4, var8);
                  }

                  Path var18 = Files.createTempFile("nebula_audio_", ".tmp");
                  byte[] var19 = new byte[32];
                  int var20 = 0;
                  long var21 = 0L;
                  boolean var23 = false;

                  try {
                     try (
                        InputStream var24 = var11.getInputStream();
                        BufferedOutputStream var25 = new BufferedOutputStream(Files.newOutputStream(var18), 16384);
                     ) {
                        byte[] var26 = new byte[8192];

                        int var27;
                        while ((var27 = var24.read(var26)) >= 0) {
                           if (this.trackGenerationId.get() != var4 || !this.active || Thread.currentThread().isInterrupted()) {
                              throw new IOException("Unduhan dibatalkan");
                           }

                           if (var27 != 0) {
                              if (!var23) {
                                 var23 = true;
                                 Nebula.LOG
                                    .info(
                                       "[Nebula-Music] Stream terbuka (HTTP {}, expected={}B), menerima byte audio dari {}",
                                       new Object[]{var12, var13, var9}
                                    );
                              }

                              if (var20 < var19.length) {
                                 int var28 = Math.min(var27, var19.length - var20);
                                 System.arraycopy(var26, 0, var19, var20, var28);
                                 var20 += var28;
                              }

                              var21 += var27;
                              if (var21 > var2) {
                                 throw new IOException("Audio stream too large");
                              }

                              var25.write(var26, 0, var27);
                           }
                        }

                        var25.flush();
                     } finally {
                        var11.disconnect();
                     }

                     if (var21 <= 0L) {
                        throw new IOException("Stream audio kosong");
                     }

                     if (var20 >= 7
                        && var19[0] == 35
                        && var19[1] == 69
                        && var19[2] == 88
                        && var19[3] == 84
                        && var19[4] == 77
                        && var19[5] == 51
                        && var19[6] == 85) {
                        String var124 = Files.readString(var18, StandardCharsets.UTF_8);

                        try {
                           Files.deleteIfExists(var18);
                        } catch (Throwable var105) {
                        }

                        return this.downloadHlsToTempFile(var9, var124, var2, var4, var8);
                     }

                     if (var20 < 4 || var19[0] != 60 && (var19[0] != 123 || var19[1] != 34)) {
                        for (int var122 = 0; var13 > 0L && var21 < var13 && var122 < 4; var122++) {
                           if (this.trackGenerationId.get() != var4 || !this.active || Thread.currentThread().isInterrupted()) {
                              throw new IOException("Unduhan dibatalkan");
                           }

                           Nebula.LOG
                              .warn(
                                 "[Nebula-Music] Stream terputus di {}/{} bytes, mencoba Range resume ke-{} untuk {}",
                                 new Object[]{var21, var13, var122 + 1, var9}
                              );
                           HttpURLConnection var126 = (HttpURLConnection)new URL(var9).openConnection();
                           var126.setInstanceFollowRedirects(true);
                           var126.setConnectTimeout(6000);
                           var126.setReadTimeout(15000);
                           var126.setRequestProperty("User-Agent", var8);
                           var126.setRequestProperty("Accept", "*/*");
                           var126.setRequestProperty("Connection", "keep-alive");
                           var126.setRequestProperty("Range", "bytes=" + var21 + "-");

                           try {
                              int var127 = var126.getResponseCode();
                              if (var127 != 206) {
                                 throw new IOException("Stream audio terpotong (" + var21 + "/" + var13 + " bytes, HTTP " + var127 + ")");
                              }

                              String var128 = var126.getHeaderField("Content-Range");
                              if (var128 != null && !var128.isBlank() && !var128.toLowerCase(Locale.ROOT).startsWith("bytes " + var21 + "-")) {
                                 throw new IOException("Content-Range tidak cocok saat resume (" + var128 + ", expected " + var21 + ")");
                              }

                              try (
                                 InputStream var129 = var126.getInputStream();
                                 BufferedOutputStream var29 = new BufferedOutputStream(Files.newOutputStream(var18, StandardOpenOption.APPEND), 16384);
                              ) {
                                 byte[] var30 = new byte[8192];

                                 int var31;
                                 while ((var31 = var129.read(var30)) >= 0) {
                                    if (this.trackGenerationId.get() != var4 || !this.active || Thread.currentThread().isInterrupted()) {
                                       throw new IOException("Unduhan dibatalkan");
                                    }

                                    if (var31 != 0) {
                                       var21 += var31;
                                       if (var21 > var2) {
                                          throw new IOException("Audio stream too large");
                                       }

                                       var29.write(var30, 0, var31);
                                    }
                                 }

                                 var29.flush();
                              }
                           } finally {
                              var126.disconnect();
                           }
                        }

                        if (var13 > 0L && var21 < var13) {
                           throw new IOException("Stream audio terpotong (" + var21 + "/" + var13 + " bytes)");
                        }

                        if (var21 < 1000000L) {
                           throw new IOException("Stream audio preview (< 1MB) ditolak: " + var21 + " B");
                        }

                        String var123 = var9 + (var15 != null ? " " + var15 : "");
                        String var125 = detectFormat(var123, Arrays.copyOf(var19, var20));
                        return new NativeAudioPlayer.StreamFile(var18, var125);
                     }

                     throw new IOException("Server returned non-audio payload");
                  } catch (SocketTimeoutException var115) {
                     try {
                        Files.deleteIfExists(var18);
                     } catch (Throwable var97) {
                     }

                     Nebula.LOG.warn("[Nebula-Music] Read Timeout saat mengunduh audio url={}", new Object[]{var9, var115});
                     throw new IOException("Timeout", var115);
                  } catch (Throwable var116) {
                     try {
                        Files.deleteIfExists(var18);
                     } catch (Throwable var96) {
                     }

                     if (var116 instanceof IOException) {
                        throw (IOException)var116;
                     }

                     throw new IOException(var116);
                  }
               }

               throw new IOException("Unduhan dibatalkan");
            }

            throw new IOException("Too many redirects");
         }
      } else {
         throw new IOException("URL stream kosong");
      }
   }

   private NativeAudioPlayer.StreamFile downloadHlsToTempFile(String var1, String var2, long var3, long var5, String var7) throws IOException {
      String var8 = var1;
      String var9 = var2;
      int var10 = 0;

      label473:
      while (true) {
         if (var10 < 3) {
            if (var9 == null || !var9.contains("#EXTM3U")) {
               throw new IOException("Playlist HLS tidak valid");
            }

            if (var9.contains("#EXT-X-STREAM-INF")) {
               String var58 = null;
               String[] var59 = var9.split("\\r?\\n");

               for (int var60 = 0; var60 < var59.length; var60++) {
                  String var61 = var59[var60].trim();
                  if (var61.startsWith("#EXT-X-STREAM-INF")) {
                     for (int var15 = var60 + 1; var15 < var59.length; var15++) {
                        String var62 = var59[var15].trim();
                        if (!var62.isEmpty() && !var62.startsWith("#")) {
                           var58 = new URL(new URL(var8), var62).toString();
                           break;
                        }
                     }

                     if (var58 != null) {
                        if (var58 == null) {
                           throw new IOException("Master playlist HLS kosong");
                        }

                        var8 = var58;
                        var9 = new String(downloadBytesWithUa(var8, 524288, var7), StandardCharsets.UTF_8);
                        var10++;
                        continue label473;
                     }
                  }
               }
            }
         }

         ArrayList var57 = new ArrayList();
         boolean var11 = false;
         Pattern var12 = Pattern.compile("#EXT-X-MAP:URI=\"([^\"]+)\"(?:.*BYTERANGE=\"(\\d+)(?:@(\\d+))?\")?");
         Pattern var13 = Pattern.compile("#EXT-X-BYTERANGE:(\\d+)(?:@(\\d+))?");
         long var14 = -1L;
         long var16 = -1L;
         long var18 = 0L;

         for (String var23 : var9.split("\\r?\\n")) {
            String var24 = var23.trim();
            if (!var24.isEmpty()) {
               Matcher var25 = var12.matcher(var24);
               if (var25.find()) {
                  var11 = true;
                  String var26 = new URL(new URL(var8), var25.group(1)).toString();
                  long var27 = var25.group(2) != null ? Long.parseLong(var25.group(2)) : -1L;
                  long var29 = var25.group(3) != null ? Long.parseLong(var25.group(3)) : (var27 > 0L ? 0L : -1L);
                  long var31 = var29 >= 0L && var27 > 0L ? var29 + var27 - 1L : -1L;
                  var57.add(new NativeAudioPlayer.HlsSegment(var26, var29, var31));
               } else {
                  Matcher var68 = var13.matcher(var24);
                  if (var68.find()) {
                     var16 = Long.parseLong(var68.group(1));
                     var14 = var68.group(2) != null ? Long.parseLong(var68.group(2)) : var18;
                     var18 = var14 + var16;
                  } else if (!var24.startsWith("#")) {
                     String var70 = new URL(new URL(var8), var24).toString();
                     long var28 = var14;
                     long var30 = var14 >= 0L && var16 > 0L ? var14 + var16 - 1L : -1L;
                     var57.add(new NativeAudioPlayer.HlsSegment(var70, var28, var30));
                     var14 = -1L;
                     var16 = -1L;
                  }
               }
            }
         }

         if (var57.isEmpty()) {
            throw new IOException("Playlist HLS tidak memiliki segmen audio");
         }

         Path var63 = Files.createTempFile("nebula_hls_", ".tmp");
         byte[] var64 = new byte[32];
         int var65 = 0;
         long var66 = 0L;

         try (BufferedOutputStream var67 = new BufferedOutputStream(Files.newOutputStream(var63), 16384)) {
            byte[] var69 = new byte[8192];

            label412:
            for (int var71 = 0; var71 < var57.size(); var71++) {
               NativeAudioPlayer.HlsSegment var73 = (NativeAudioPlayer.HlsSegment)var57.get(var71);
               byte[] var75 = null;
               IOException var76 = null;
               int var77 = 0;

               while (var77 < 3) {
                  label488: {
                     if (this.trackGenerationId.get() != var5 || !this.active || Thread.currentThread().isInterrupted()) {
                        throw new IOException("Unduhan dibatalkan");
                     }

                     HttpURLConnection var32 = (HttpURLConnection)new URL(var73.url).openConnection();
                     var32.setInstanceFollowRedirects(true);
                     var32.setConnectTimeout(6000);
                     var32.setReadTimeout(12000);
                     var32.setRequestProperty("User-Agent", var7);
                     var32.setRequestProperty("Accept", "*/*");
                     if (var73.rangeStart >= 0L && var73.rangeEnd >= var73.rangeStart) {
                        var32.setRequestProperty("Range", "bytes=" + var73.rangeStart + "-" + var73.rangeEnd);
                     }

                     try {
                        int var33 = var32.getResponseCode();
                        if (var33 >= 400) {
                           var76 = new IOException("HTTP " + var33 + " segmen HLS");
                        } else {
                           long var34 = var32.getContentLengthLong();
                           ByteArrayOutputStream var36 = new ByteArrayOutputStream(var34 > 0L && var34 <= 4194304L ? (int)var34 : 16384);

                           int var38;
                           try (InputStream var37 = var32.getInputStream()) {
                              while ((var38 = var37.read(var69)) >= 0) {
                                 if (this.trackGenerationId.get() != var5 || !this.active || Thread.currentThread().isInterrupted()) {
                                    throw new IOException("Unduhan dibatalkan");
                                 }

                                 if (var38 != 0) {
                                    if (var66 + var36.size() + var38 > var3) {
                                       throw new IOException("Audio stream too large");
                                    }

                                    var36.write(var69, 0, var38);
                                 }
                              }
                           }

                           if (var34 <= 0L || var36.size() >= var34) {
                              var75 = var36.toByteArray();
                              break label488;
                           }

                           var76 = new IOException("Segmen HLS terpotong (" + var36.size() + "/" + var34 + ")");
                        }
                     } catch (IOException var53) {
                        var76 = var53;
                     } finally {
                        var32.disconnect();
                     }

                     var77++;
                     continue;
                  }

                  if (var75 == null) {
                     throw var76 != null ? var76 : new IOException("Gagal mengunduh segmen HLS #" + var71);
                  }

                  if (var65 < var64.length) {
                     var77 = Math.min(var75.length, var64.length - var65);
                     System.arraycopy(var75, 0, var64, var65, var77);
                     var65 += var77;
                  }

                  var66 += var75.length;
                  var67.write(var75);
                  continue label412;
               }
               break;
            }

            if (var66 <= 0L) {
               throw new IOException("Segmen audio HLS kosong");
            }

            if (var66 < 1000000L) {
               throw new IOException("Stream HLS preview (< 1MB) ditolak: " + var66 + " B");
            }

            var67.flush();
            String var72 = var11 ? "m4a" : detectFormat(((NativeAudioPlayer.HlsSegment)var57.get(0)).url, Arrays.copyOf(var64, var65));
            Nebula.LOG.info("[Nebula-Music] Selesai unduh HLS ({} segmen, {} bytes, fmt={})", new Object[]{var57.size(), var66, var72});
            return new NativeAudioPlayer.StreamFile(var63, var72);
         } catch (Throwable var56) {
            try {
               Files.deleteIfExists(var63);
            } catch (Throwable var49) {
            }

            if (var56 instanceof IOException) {
               throw (IOException)var56;
            }

            throw new IOException(var56);
         }
      }
   }

   private static byte[] downloadBytesWithUa(String var0, int var1, String var2) throws IOException {
      HttpURLConnection var3 = (HttpURLConnection)new URL(var0).openConnection();
      var3.setInstanceFollowRedirects(true);
      var3.setConnectTimeout(4000);
      var3.setReadTimeout(5000);
      var3.setRequestProperty("User-Agent", var2);
      var3.setRequestProperty("Accept", "*/*");

      try {
         int var4 = var3.getResponseCode();
         if (var4 >= 400) {
            throw new IOException("HTTP " + var4);
         }

         try (InputStream var5 = var3.getInputStream()) {
            return var5.readNBytes(var1);
         }
      } finally {
         var3.disconnect();
      }
   }

   public static byte[] downloadBytes(String var0, int var1) throws IOException {
      if (var0 != null && var0.startsWith("file:")) {
         return Files.readAllBytes(Path.of(URI.create(var0)));
      }

      String var2 = var0;
      int var3 = 0;

      while (var3 < 6) {
         HttpURLConnection var5 = (HttpURLConnection)new URL(var2).openConnection();
         var5.setInstanceFollowRedirects(false);
         var5.setConnectTimeout(4000);
         var5.setReadTimeout(5000);
         var5.setRequestProperty(
            "User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
         );
         var5.setRequestProperty("Accept", "*/*");

         int var6;
         try {
            var6 = var5.getResponseCode();
         } catch (SocketTimeoutException var20) {
            var5.disconnect();
            throw new IOException("Timeout", var20);
         }

         if (var6 >= 300 && var6 < 400) {
            String var24 = var5.getHeaderField("Location");
            var5.disconnect();
            if (var24 != null && !var24.isBlank()) {
               var2 = new URL(new URL(var2), var24).toString();
               var3++;
               continue;
            }

            throw new IOException("Empty redirect");
         }

         if (var6 >= 400) {
            var5.disconnect();
            throw new IOException("HTTP " + var6);
         }

         try {
            InputStream var4 = var5.getInputStream();

            byte[] var7;
            try {
               ByteArrayOutputStream var9 = new ByteArrayOutputStream(Math.min(65536, var1));
               byte[] var10 = new byte[8192];
               int var11 = 0;

               int var8;
               while ((var8 = var4.read(var10)) >= 0) {
                  if ((var11 += var8) > var1) {
                     throw new IOException("Audio stream too large");
                  }

                  var9.write(var10, 0, var8);
               }

               byte[] var12 = var9.toByteArray();
               if (var12.length >= 4 && (var12[0] == 60 || var12[0] == 123 && var12[1] == 34)) {
                  throw new IOException("Server returned non-audio payload");
               }

               var7 = var12;
               if (var4 == null) {
                  return var7;
               }
            } catch (Throwable var21) {
               if (var4 != null) {
                  try {
                     var4.close();
                  } catch (Throwable var19) {
                     var21.addSuppressed(var19);
                  }
               }

               throw var21;
            }

            var4.close();
            return var7;
         } catch (SocketTimeoutException var22) {
            throw new IOException("Timeout", var22);
         } finally {
            var5.disconnect();
         }
      }

      throw new IOException("Too many redirects");
   }

   private static String extensionOf(String var0) {
      int var1 = var0.lastIndexOf(46);
      return var1 >= 0 ? var0.substring(var1 + 1) : "";
   }

   private static String detectFormat(Path var0) {
      int var1 = 0;
      byte[] var2 = new byte[16];

      try (InputStream var3 = Files.newInputStream(var0)) {
         var1 = 0;

         int var4;
         while (var1 < var2.length && (var4 = var3.read(var2, var1, var2.length - var1)) >= 0) {
            var1 += var4;
         }
      } catch (Throwable var8) {
      }

      return detectFormat(var0.getFileName().toString(), var1 == var2.length ? var2 : Arrays.copyOf(var2, var1));
   }

   private static String detectFormat(String var0, byte[] var1) {
      if (var1 != null) {
         if (looksLikeMp4(var1)) {
            return "m4a";
         }

         if (looksLikeOgg(var1)) {
            return "ogg";
         }

         if (var1.length >= 12 && var1[0] == 82 && var1[1] == 73 && var1[2] == 70 && var1[3] == 70) {
            return "wav";
         }

         if (var1.length >= 3 && var1[0] == 73 && var1[1] == 68 && var1[2] == 51) {
            return "mp3";
         }

         if (var1.length >= 2 && (var1[0] & 255) == 255 && (var1[1] & 246) == 240) {
            return "aac";
         }

         if (var1.length >= 4 && (var1[0] & 255) == 26 && var1[1] == 69 && (var1[2] & 255) == 223 && (var1[3] & 255) == 163) {
            return "webm";
         }
      }

      String var2 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT);
      if (var2.contains(".webm") || var2.contains("mime=audio%2fwebm") || var2.contains("mime=audio/webm")) {
         return "webm";
      } else if (var2.contains(".m4a") || var2.contains(".mp4") || var2.contains("mime=audio%2fmp4") || var2.contains("mime=audio/mp4")) {
         return "m4a";
      } else if (var2.contains(".ogg") || var2.contains("mime=audio%2fogg")) {
         return "ogg";
      } else {
         return var2.contains(".wav") ? "wav" : "mp3";
      }
   }

   private static boolean looksLikeMp4File(Path var0) {
      try (InputStream var1 = Files.newInputStream(var0)) {
         byte[] var2 = new byte[12];
         int var3 = var1.readNBytes(var2, 0, 12);
         return var3 >= 12 && looksLikeMp4(var2);
      } catch (Throwable var7) {
         return false;
      }
   }

   private static boolean looksLikeMp4(byte[] var0) {
      return var0.length >= 12 && var0[4] == 102 && var0[5] == 116 && var0[6] == 121 && var0[7] == 112;
   }

   private static boolean looksLikeOgg(byte[] var0) {
      return var0.length >= 4 && var0[0] == 79 && var0[1] == 103 && var0[2] == 103 && var0[3] == 83;
   }

   public static byte[] extractMp3CoverArt(Path var0) {
      try (BufferedInputStream var1 = new BufferedInputStream(Files.newInputStream(var0), 8192)) {
         byte[] var3 = var1.readNBytes(10);
         if (var3.length < 10 || var3[0] != 73 || var3[1] != 68 || var3[2] != 51) {
            return null;
         }

         int var4 = var3[3] & 255;
         int var5 = (var3[6] & 127) << 21 | (var3[7] & 127) << 14 | (var3[8] & 127) << 7 | var3[9] & 127;
         byte[] var6 = var1.readNBytes(Math.min(var5, 524288));
         int var7 = 0;

         while (true) {
            if (var7 + 10 >= var6.length) {
               return null;
            }

            String var2 = new String(var6, var7, 4);
            if (var2.charAt(0) == 0) {
               return null;
            }

            int var8 = var4 == 4
               ? (var6[var7 + 4] & 127) << 21 | (var6[var7 + 5] & 127) << 14 | (var6[var7 + 6] & 127) << 7 | var6[var7 + 7] & 127
               : (var6[var7 + 4] & 255) << 24 | (var6[var7 + 5] & 255) << 16 | (var6[var7 + 6] & 255) << 8 | var6[var7 + 7] & 0xFF;
            if (var8 <= 0) {
               break;
            }

            var7 += 10;
            if (var7 + var8 > var6.length) {
               break;
            }

            if ("APIC".equals(var2)) {
               for (int var9 = var7; var9 + 4 < var7 + var8; var9++) {
                  boolean var11 = (var6[var9] & 255) == 255 && (var6[var9 + 1] & 255) == 216 && (var6[var9 + 2] & 255) == 255;
                  boolean var10 = (var6[var9] & 255) == 137 && var6[var9 + 1] == 80 && var6[var9 + 2] == 78 && var6[var9 + 3] == 71;
                  if (var11 || var10) {
                     int var13 = var7 + var8 - var9;
                     byte[] var14 = new byte[var13];
                     System.arraycopy(var6, var9, var14, 0, var13);
                     return var14;
                  }
               }
            }

            var7 += var8;
         }

         return null;
      } catch (Throwable var19) {
         return null;
      }
   }

   public boolean playNotificationSfx(Path var1) {
      return this.playNotificationSfx(var1, 0.85F);
   }

   public boolean playNotificationSfx(Path var1, float var2) {
      long var3 = this.sfxGenerationId.incrementAndGet();
      float var5 = Float.isNaN(var2) ? 0.85F : Math.max(0.0F, Math.min(1.0F, var2));
      SFX_EXEC.submit(() -> this.playNotificationSfxInternal(var1, var5, var3));
      return true;
   }

   public boolean playDefaultNotificationChime(float var1) {
      long var2 = this.sfxGenerationId.incrementAndGet();
      float var4 = Float.isNaN(var1) ? 0.85F : Math.max(0.0F, Math.min(1.0F, var1));
      SFX_EXEC.submit(() -> this.playNotificationSfxInternal(null, var4, var2));
      return true;
   }

   public static NativeAudioPlayer.PcmAudio generateDefaultChimePcm() {
      byte[] var0 = new byte[24696];

      for (int var1 = 0; var1 < 12348; var1++) {
         double var2 = 0.0;
         if (var1 >= 0 && var1 < 6394) {
            double var4 = var1 - 0;
            double var6 = var4 / 44100.0;
            double var8 = 6394.0;
            double var10 = var4 < 352.8 ? Math.sin(var4 / 352.8 * (Math.PI / 2)) : 1.0;
            double var12 = var4 / var8;
            double var14 = Math.exp(-3.4 * var12) * Math.cos(var12 * Math.PI * 0.5);
            double var16 = Math.max(0.0, var10 * var14);
            double var18 = Math.sin(5529.203070318036 * var6) + 0.14 * Math.sin(11058.406140636072 * var6);
            var2 += 0.44 * var16 * var18;
         }

         if (var1 >= 4630 && var1 < 12348) {
            double var20 = var1 - 4630;
            double var22 = var20 / 44100.0;
            double var24 = 7718.0;
            double var25 = var20 < 352.8 ? Math.sin(var20 / 352.8 * (Math.PI / 2)) : 1.0;
            double var26 = var20 / var24;
            double var27 = Math.exp(-3.2 * var26) * Math.cos(var26 * Math.PI * 0.5);
            double var28 = Math.max(0.0, var25 * var27);
            double var29 = Math.sin(8284.379827516284 * var22) + 0.12 * Math.sin(16568.75965503257 * var22);
            var2 += 0.46 * var28 * var29;
         }

         double var21 = Math.max(-1.0, Math.min(1.0, var2));
         short var23 = (short)Math.round(var21 * 32767.0);
         var0[var1 * 2] = (byte)(var23 & 0xFF);
         var0[var1 * 2 + 1] = (byte)(var23 >>> 8 & 0xFF);
      }

      return new NativeAudioPlayer.PcmAudio(var0, 44100, 1);
   }

   public static NativeAudioPlayer.PcmAudio decodeNotificationFile(Path var0) throws Exception {
      if (var0 != null && Files.isRegularFile(var0)) {
         String var1 = detectFormat(var0);
         if ("ogg".equals(var1)) {
            return decodeOggToPcm(var0, 8);
         } else if ("wav".equals(var1)) {
            return decodeWavToPcm(var0, 8);
         } else {
            return !"m4a".equals(var1) && !"mp4".equals(var1) && !"aac".equals(var1) ? decodeMp3ToPcm(var0, 8) : decodeM4aToPcm(var0, var1, 8);
         }
      } else {
         throw new IOException("File suara tidak ditemukan");
      }
   }

   private static NativeAudioPlayer.PcmAudio decodeOggToPcm(Path var0, int var1) throws Exception {
      byte[] var2 = Files.readAllBytes(var0);
      ByteBuffer var3 = MemoryUtil.memAlloc(var2.length);
      IntBuffer var4 = MemoryUtil.memAllocInt(1);
      IntBuffer var5 = MemoryUtil.memAllocInt(1);
      ShortBuffer var6 = null;

      try {
         var3.put(var2);
         var3.flip();
         var6 = STBVorbis.stb_vorbis_decode_memory(var3, var4, var5);
         if (var6 == null) {
            throw new IOException("STBVorbis gagal decode file OGG");
         }

         int var7 = Math.max(1, Math.min(2, var4.get(0)));
         int var8 = Math.max(8000, var5.get(0));
         int var9 = var6.limit();
         if (var1 > 0) {
            var9 = Math.min(var9, var8 * var7 * var1);
         }

         byte[] var10 = new byte[var9 * 2];

         for (int var11 = 0; var11 < var9; var11++) {
            short var12 = var6.get(var11);
            var10[var11 * 2] = (byte)(var12 & 0xFF);
            var10[var11 * 2 + 1] = (byte)(var12 >>> 8 & 0xFF);
         }

         return new NativeAudioPlayer.PcmAudio(var10, var8, var7);
      } finally {
         MemoryUtil.memFree(var3);
         MemoryUtil.memFree(var4);
         MemoryUtil.memFree(var5);
         if (var6 != null) {
            MemoryUtil.memFree(var6);
         }
      }
   }

   private static NativeAudioPlayer.PcmAudio decodeMp3ToPcm(Path var0, int var1) throws Exception {
      int var2 = 44100;
      int var3 = 2;

      NativeAudioPlayer.PcmAudio var11;
      try (BufferedInputStream var4 = new BufferedInputStream(Files.newInputStream(var0), 16384)) {
         Bitstream var5 = new Bitstream(var4);

         try {
            Decoder var6 = new Decoder();
            ByteArrayOutputStream var7 = new ByteArrayOutputStream(65536);
            int var8 = var1 > 0 ? 192000 * var1 : Integer.MAX_VALUE;

            Header var9;
            while (var7.size() < var8 && (var9 = var5.readFrame()) != null) {
               SampleBuffer var26 = (SampleBuffer)var6.decodeFrame(var9, var5);
               var2 = Math.max(8000, var6.getOutputFrequency());
               var3 = Math.max(1, Math.min(2, var6.getOutputChannels()));
               if (var1 > 0) {
                  var8 = var2 * var3 * 2 * var1;
               }

               short[] var27 = var26.getBuffer();
               int var12 = var26.getBufferLength();

               for (int var13 = 0; var13 < var12 && var7.size() + 2 <= var8; var13++) {
                  short var14 = var27[var13];
                  var7.write(var14 & 255);
                  var7.write(var14 >>> 8 & 0xFF);
               }

               var5.closeFrame();
            }

            byte[] var10 = var7.toByteArray();
            if (var10.length < 4) {
               throw new IOException("Stream MP3 kosong atau tidak memiliki frame audio");
            }

            var11 = new NativeAudioPlayer.PcmAudio(var10, var2, var3);
         } finally {
            try {
               var5.close();
            } catch (Throwable var23) {
            }
         }
      }

      return var11;
   }

   private static NativeAudioPlayer.PcmAudio decodeM4aToPcm(Path var0, String var1, int var2) throws Exception {
      if ("aac".equals(var1) && !looksLikeMp4File(var0)) {
         try (BufferedInputStream var25 = new BufferedInputStream(Files.newInputStream(var0), 16384)) {
            ADTSDemultiplexer var26 = new ADTSDemultiplexer(var25);
            dev.nebulamusicmusic.lib.jaad.aac.Decoder var27 = dev.nebulamusicmusic.lib.jaad.aac.Decoder.create(var26.getDecoderInfo());
            dev.nebulamusicmusic.lib.jaad.SampleBuffer var28 = new dev.nebulamusicmusic.lib.jaad.SampleBuffer();
            var28.setBigEndian(false);
            int var29 = 44100;
            int var30 = 2;
            int var31 = var2 > 0 ? 192000 * var2 : Integer.MAX_VALUE;
            ByteArrayOutputStream var32 = new ByteArrayOutputStream(65536);

            while (var32.size() < var31) {
               byte[] var33;
               try {
                  var33 = var26.readNextFrame();
               } catch (IOException var21) {
                  break;
               }

               if (var33 == null) {
                  break;
               }

               var27.decodeFrame(var33, var28);
               byte[] var35 = var28.getData();
               if (var35 != null && var35.length > 0) {
                  if (var28.getSampleRate() > 0) {
                     var29 = Math.max(8000, var28.getSampleRate());
                  }

                  if (var28.getChannels() > 0) {
                     var30 = Math.max(1, Math.min(2, var28.getChannels()));
                  }

                  if (var2 > 0) {
                     var31 = var29 * var30 * 2 * var2;
                  }

                  int var37 = Math.min(var35.length, var31 - var32.size());
                  if (var37 > 0) {
                     var32.write(var35, 0, var37);
                  }
               }
            }

            byte[] var34 = var32.toByteArray();
            if (var34.length < 4) {
               throw new IOException("Stream AAC kosong");
            } else {
               return new NativeAudioPlayer.PcmAudio(var34, var29, var30);
            }
         }
      } else {
         try (
            RandomAccessFile var3 = new RandomAccessFile(var0.toFile(), "r");
            MP4InputStream var4 = MP4InputStream.open(var3);
         ) {
            MP4Container var5 = new MP4Container(var4);
            Movie var6 = var5.getMovie();
            if (var6 == null) {
               throw new IOException("MP4/M4A tidak memiliki atom movie yang valid");
            }

            List var7 = var6.getTracks(AudioTrack.AudioCodec.AAC);
            if (var7.isEmpty()) {
               var7 = var6.getTracks(Type.AUDIO);
            }

            if (var7.isEmpty()) {
               throw new IOException("Tidak ada track audio AAC pada M4A/MP4");
            }

            AudioTrack var8 = (AudioTrack)var7.get(0);
            dev.nebulamusicmusic.lib.jaad.aac.Decoder var9 = dev.nebulamusicmusic.lib.jaad.aac.Decoder.create(var8.getDecoderSpecificInfo().getData());
            dev.nebulamusicmusic.lib.jaad.SampleBuffer var10 = new dev.nebulamusicmusic.lib.jaad.SampleBuffer();
            var10.setBigEndian(false);
            int var11 = Math.max(8000, var8.getSampleRate());
            int var12 = Math.max(1, Math.min(2, var8.getChannelCount()));
            int var13 = var2 > 0 ? var11 * var12 * 2 * var2 : Integer.MAX_VALUE;
            ByteArrayOutputStream var14 = new ByteArrayOutputStream(65536);

            while (var8.hasMoreFrames() && var14.size() < var13) {
               Frame var15 = var8.readNextFrame();
               if (var15 != null) {
                  var9.decodeFrame(var15.getData(), var10);
                  byte[] var39 = var10.getData();
                  if (var39 != null && var39.length > 0) {
                     if (var10.getSampleRate() > 0) {
                        var11 = Math.max(8000, var10.getSampleRate());
                     }

                     if (var10.getChannels() > 0) {
                        var12 = Math.max(1, Math.min(2, var10.getChannels()));
                     }

                     if (var2 > 0) {
                        var13 = var11 * var12 * 2 * var2;
                     }

                     int var17 = Math.min(var39.length, var13 - var14.size());
                     if (var17 > 0) {
                        var14.write(var39, 0, var17);
                     }
                  }
                  continue;
               }
               break;
            }

            byte[] var38 = var14.toByteArray();
            if (var38.length < 4) {
               throw new IOException("Track M4A tidak menghasilkan frame PCM");
            } else {
               return new NativeAudioPlayer.PcmAudio(var38, var11, var12);
            }
         }
      }
   }

   public static NativeAudioPlayer.PcmAudio decodeWavToPcm(Path var0, int var1) throws IOException {
      byte[] var2 = Files.readAllBytes(var0);
      if (var2.length >= 44
         && var2[0] == 82
         && var2[1] == 73
         && var2[2] == 70
         && var2[3] == 70
         && var2[8] == 87
         && var2[9] == 65
         && var2[10] == 86
         && var2[11] == 69) {
         int var3 = -1;
         int var4 = 0;
         int var5 = 0;
         int var6 = 0;
         int var7 = -1;
         int var8 = 0;
         int var9 = 12;

         while (var9 + 8 <= var2.length) {
            int var10 = var2[var9] & 255;
            int var11 = var2[var9 + 1] & 255;
            int var12 = var2[var9 + 2] & 255;
            int var13 = var2[var9 + 3] & 255;
            long var14 = readU32LE(var2, var9 + 4);
            int var16 = var9 + 8;
            int var17 = (int)Math.min(var2.length - var16, var14);
            if (var17 < 0) {
               break;
            }

            if (var10 == 102 && var11 == 109 && var12 == 116 && var13 == 32 && var17 >= 16) {
               var3 = readU16LE(var2, var16);
               var4 = readU16LE(var2, var16 + 2);
               var5 = (int)readU32LE(var2, var16 + 4);
               var6 = readU16LE(var2, var16 + 14);
               if (var3 == 65534 && var17 >= 26) {
                  var3 = readU16LE(var2, var16 + 24);
               }
            } else if (var10 == 100 && var11 == 97 && var12 == 116 && var13 == 97) {
               var7 = var16;
               var8 = var17;
               break;
            }

            int var18 = var17 + (var17 & 1);
            if (var18 <= 0 && var14 > 0L) {
               break;
            }

            var9 = var16 + var18;
         }

         if (var3 != 1 && var3 != 3) {
            throw new IOException("Format WAV tidak didukung (formatTag=" + var3 + ")");
         }

         if (var4 >= 1 && var4 <= 8 && var5 >= 8000 && var5 <= 192000 && var7 >= 0 && var8 > 0) {
            if (var6 != 8 && var6 != 16 && var6 != 24 && var6 != 32) {
               throw new IOException("Bit depth WAV tidak didukung: " + var6);
            }

            int var22 = var6 / 8;
            int var23 = var4 * var22;
            int var24 = var8 / var23;
            if (var1 > 0) {
               var24 = Math.min(var24, var5 * var1);
            }

            if (var24 <= 0) {
               throw new IOException("Data audio WAV kosong");
            }

            int var25 = var4 == 1 ? 1 : 2;
            byte[] var26 = new byte[var24 * var25 * 2];

            for (int var15 = 0; var15 < var24; var15++) {
               int var27 = var7 + var15 * var23;

               for (int var28 = 0; var28 < var25; var28++) {
                  int var29 = var27 + var28 * var22;
                  short var19;
                  if (var3 == 3 && var6 == 32) {
                     int var30 = var2[var29] & 255 | (var2[var29 + 1] & 255) << 8 | (var2[var29 + 2] & 255) << 16 | (var2[var29 + 3] & 255) << 24;
                     float var21 = Float.intBitsToFloat(var30);
                     if (Float.isNaN(var21)) {
                        var21 = 0.0F;
                     }

                     var21 = Math.max(-1.0F, Math.min(1.0F, var21));
                     var19 = (short)Math.round(var21 * 32767.0F);
                  } else if (var6 == 8) {
                     var19 = (short)((var2[var29] & 255) - 128 << 8);
                  } else if (var6 == 16) {
                     var19 = (short)(var2[var29] & 0xFF | var2[var29 + 1] << 8);
                  } else if (var6 == 24) {
                     int var20 = var2[var29] & 255 | (var2[var29 + 1] & 255) << 8 | var2[var29 + 2] << 16;
                     var19 = (short)(var20 >> 8);
                  } else {
                     var19 = (short)(var2[var29 + 2] & 0xFF | var2[var29 + 3] << 8);
                  }

                  int var31 = (var15 * var25 + var28) * 2;
                  var26[var31] = (byte)(var19 & 0xFF);
                  var26[var31 + 1] = (byte)(var19 >>> 8 & 0xFF);
               }
            }

            return new NativeAudioPlayer.PcmAudio(var26, var5, var25);
         } else {
            throw new IOException("Metadata chunk WAV tidak valid");
         }
      } else {
         throw new IOException("Header RIFF/WAVE tidak valid");
      }
   }

   private static int readU16LE(byte[] var0, int var1) {
      return var0[var1] & 0xFF | (var0[var1 + 1] & 0xFF) << 8;
   }

   private static long readU32LE(byte[] var0, int var1) {
      return var0[var1] & 0xFF | (long)(var0[var1 + 1] & 0xFF) << 8 | (long)(var0[var1 + 2] & 0xFF) << 16 | (long)(var0[var1 + 3] & 0xFF) << 24;
   }

   private void playNotificationSfxInternal(Path var1, float var2, long var3) {
      if (this.sfxGenerationId.get() == var3) {
         NativeAudioPlayer.PcmAudio var5 = null;
         String var6 = "Default Chime";
         if (var1 != null) {
            String var7 = var1.getFileName() != null ? var1.getFileName().toString() : var1.toString();

            try {
               var5 = decodeNotificationFile(var1);
               if (var5 == null || var5.pcm16Le() == null || var5.pcm16Le().length < 32) {
                  throw new IOException("Hasil decode PCM kosong");
               }

               var6 = var7;
               Nebula.LOG
                  .info(
                     "[Nebula-SFX] Memuat suara custom '{}' ({} Hz, {} ch, {} ms)",
                     new Object[]{var7, var5.sampleRate(), var5.channels(), var5.durationMs()}
                  );
            } catch (Throwable var78) {
               Nebula.LOG.warn("[Nebula-SFX] Gagal decode suara notifikasi '{}' ({}), fallback ke Default Chime", new Object[]{var7, var78.toString()});
               var5 = null;
            }
         }

         if (var5 == null) {
            var5 = generateDefaultChimePcm();
            var6 = "Default Chime";
         }

         if (var5.pcm16Le() != null && var5.pcm16Le().length >= 32 && this.sfxGenerationId.get() == var3) {
            int var79 = 0;
            int var8 = 0;
            boolean var9 = false;
            long var10 = 0L;
            long var12 = 0L;
            ByteBuffer var14 = null;

            try {
               long var15 = ALC10.alcGetCurrentContext();
               if (var15 != 0L) {
                  if (this.sfxSource != 0 && !AL10.alIsSource(this.sfxSource)) {
                     this.sfxSource = 0;
                  }

                  if (this.sfxSource == 0) {
                     this.sfxSource = AL10.alGenSources();
                     int var17 = AL10.alGetError();
                     if (var17 != 0 || this.sfxSource == 0) {
                        Nebula.LOG.warn("[Nebula-SFX] Gagal alGenSources untuk SFX (err={})", var17);
                        return;
                     }
                  } else {
                     AL10.alSourceStop(this.sfxSource);

                     for (int var80 = AL10.alGetSourcei(this.sfxSource, 4117); var80 > 0; var80--) {
                        int var18 = AL10.alSourceUnqueueBuffers(this.sfxSource);
                        if (var18 != 0) {
                           AL10.alDeleteBuffers(var18);
                        }
                     }

                     AL10.alGetError();
                  }

                  var8 = this.sfxSource;
               } else {
                  Nebula.LOG.warn("[Nebula-SFX] OpenAL context belum aktif di thread SFX; mencoba membuat context sementara");
                  var10 = ALC10.alcOpenDevice((ByteBuffer)null);
                  if (var10 == 0L) {
                     Nebula.LOG.warn("[Nebula-SFX] Gagal membuka OpenAL device sementara untuk SFX");
                     return;
                  }

                  var12 = ALC10.alcCreateContext(var10, (IntBuffer)null);
                  if (var12 == 0L || !ALC10.alcMakeContextCurrent(var12)) {
                     Nebula.LOG.warn("[Nebula-SFX] Gagal mengikat OpenAL context sementara (ctx={})", var12);
                     return;
                  }

                  var9 = true;
                  var8 = AL10.alGenSources();
                  if (AL10.alGetError() != 0 || var8 == 0) {
                     Nebula.LOG.warn("[Nebula-SFX] Gagal membuat source SFX pada context sementara");
                     return;
                  }
               }

               AL10.alSourcei(var8, 514, 1);
               AL10.alSource3f(var8, 4100, 0.0F, 0.0F, 0.0F);
               AL10.alSourcef(var8, 4129, 0.0F);
               float var81 = Math.max(0.0F, Math.min(1.0F, var2));
               AL10.alSourcef(var8, 4106, var81);
               var79 = AL10.alGenBuffers();
               if (var79 == 0) {
                  Nebula.LOG.warn("[Nebula-SFX] Gagal alGenBuffers untuk SFX");
               } else {
                  int var82 = var5.channels() == 1 ? 4353 : 4355;
                  var14 = MemoryUtil.memAlloc(var5.pcm16Le().length);
                  var14.put(var5.pcm16Le());
                  var14.flip();
                  AL10.alBufferData(var79, var82, var14, var5.sampleRate());
                  int var19 = AL10.alGetError();
                  if (var19 != 0) {
                     Nebula.LOG.warn("[Nebula-SFX] OpenAL alBufferData error={} untuk '{}'", new Object[]{var19, var6});
                  } else {
                     AL10.alSourceQueueBuffers(var8, var79);
                     AL10.alSourcePlay(var8);
                     int var20 = AL10.alGetError();
                     if (var20 != 0) {
                        Nebula.LOG.warn("[Nebula-SFX] OpenAL alSourcePlay error={} untuk '{}'", new Object[]{var20, var6});
                     } else {
                        long var21 = var5.durationMs();
                        Nebula.LOG
                           .info(
                              "[Nebula-SFX] Memutar SFX OpenAL [{}] ({} Hz, {} ch, {} ms, gain={})",
                              new Object[]{var6, var5.sampleRate(), var5.channels(), var21, String.format(Locale.ROOT, "%.2f", var81)}
                           );
                        long var23 = Math.min(8500L, Math.max(300L, var21 + 250L));
                        long var25 = System.currentTimeMillis() + var23;

                        while (System.currentTimeMillis() < var25 && this.sfxGenerationId.get() == var3 && AL10.alGetSourcei(var8, 4112) == 4114) {
                           Thread.sleep(25L);
                        }
                     }
                  }
               }
            } catch (Throwable var76) {
               Nebula.LOG.warn("[Nebula-SFX] Error playback OpenAL untuk '{}': {}", new Object[]{var6, var76.toString()});
            } finally {
               if (var14 != null) {
                  MemoryUtil.memFree(var14);
               }

               try {
                  if (var8 != 0 && AL10.alIsSource(var8)) {
                     if (this.sfxGenerationId.get() != var3) {
                        AL10.alSourceStop(var8);
                     }

                     for (int var28 = AL10.alGetSourcei(var8, 4118); var28 > 0; var28--) {
                        AL10.alSourceUnqueueBuffers(var8);
                     }

                     for (int var83 = AL10.alGetSourcei(var8, 4117); var83 > 0; var83--) {
                        if (AL10.alGetSourcei(var8, 4112) == 4114) {
                           AL10.alSourceStop(var8);
                        }

                        AL10.alSourceUnqueueBuffers(var8);
                     }
                  }

                  if (var79 != 0) {
                     AL10.alDeleteBuffers(var79);
                  }

                  if (var9 && var8 != 0) {
                     AL10.alDeleteSources(var8);
                  }

                  AL10.alGetError();
               } catch (Throwable var75) {
               }

               if (var9) {
                  try {
                     ALC10.alcMakeContextCurrent(0L);
                  } catch (Throwable var74) {
                  }

                  if (var12 != 0L) {
                     try {
                        ALC10.alcDestroyContext(var12);
                     } catch (Throwable var73) {
                     }
                  }

                  if (var10 != 0L) {
                     try {
                        ALC10.alcCloseDevice(var10);
                     } catch (Throwable var72) {
                     }
                  }
               }
            }
         }
      }
   }

   private static final class ExpiredStreamException extends IOException {
      final String url;

      ExpiredStreamException(String var1) {
         super("URL stream kadaluarsa (expire)");
         this.url = var1 == null ? "" : var1;
      }
   }

   private static final class Fmp4MoovInfo {
      byte[] audioSpecificConfig;
      long timescale;
      int trexDefaultDur;
      int trexDefaultSize;
   }

   private record Fmp4ParseResult(byte[] audioSpecificConfig, long timescale, List<NativeAudioPlayer.Fmp4Sample> samples) {
   }

   private record Fmp4Sample(long fileOffset, int size, int durationTicks) {
   }

   private record HlsSegment(String url, long rangeStart, long rangeEnd) {
   }

   public static final class NativeTrack {
      public final String id;
      public final String platform;
      public final String title;
      public final String artist;
      public final String album;
      public final long initialCatalogDurationMs;
      public volatile long durationMs;
      public volatile String streamUrl;
      public volatile Path localPath;
      public final String coverUrl;
      public final String externalUrl;
      public final String spotifyUri;
      public final String ytVideoId;
      public volatile boolean preview;
      public volatile boolean streamResolvedByHub = false;
      public volatile String streamUserAgent = "";
      public volatile String activeStreamVideoId = "";
      public volatile String activeStreamProvider = "";
      public volatile String backupStreamUrl = "";
      public volatile String backupStreamUserAgent = "";
      public volatile String backupStreamProvider = "";
      public volatile String genre;
      public transient volatile String requestQuery = "";
      public final Set<String> rejectedStreamUrls = Collections.synchronizedSet(new HashSet<>());
      public final Set<String> failedIds = Collections.synchronizedSet(new HashSet<>());

      public NativeTrack(
         String var1,
         String var2,
         String var3,
         String var4,
         String var5,
         long var6,
         String var8,
         Path var9,
         String var10,
         String var11,
         String var12,
         String var13,
         boolean var14
      ) {
         this(var1, var2, var3, var4, var5, var6, var8, var9, var10, var11, var12, var13, var14, null);
      }

      public NativeTrack(
         String var1,
         String var2,
         String var3,
         String var4,
         String var5,
         long var6,
         String var8,
         Path var9,
         String var10,
         String var11,
         String var12,
         String var13,
         boolean var14,
         String var15
      ) {
         this.id = var1 == null ? "" : var1;
         this.platform = var2 != null && !var2.isBlank() ? var2 : "Spotify";
         this.title = var3 == null ? "" : var3.trim();
         this.artist = var4 == null ? "" : var4.trim();
         this.album = var5 == null ? "" : var5.trim();
         this.initialCatalogDurationMs = Math.max(0L, var6);
         this.durationMs = this.initialCatalogDurationMs;
         this.streamUrl = var8 == null ? "" : var8;
         this.localPath = var9;
         this.coverUrl = var10 == null ? "" : var10;
         this.externalUrl = var11 == null ? "" : var11;
         this.spotifyUri = var12 == null ? "" : var12;
         this.ytVideoId = var13 == null ? "" : var13;
         this.preview = var14;
         this.genre = var15 != null && !var15.isBlank()
            ? TitleCleaner.normalizeGenreOrDefault(var15)
            : TitleCleaner.inferGenre(this.title, this.artist, this.album);
      }

      public void setGenre(String var1) {
         this.genre = TitleCleaner.normalizeGenreOrDefault(var1);
      }

      public String key() {
         return (this.platform + "|" + this.artist + "|" + this.title).toLowerCase(Locale.ROOT);
      }
   }

   public record PcmAudio(byte[] pcm16Le, int sampleRate, int channels) {
      public long durationMs() {
         int var1 = Math.max(1, this.sampleRate * this.channels * 2);
         return this.pcm16Le.length * 1000L / var1;
      }
   }

   private record StreamFile(Path path, String format) {
   }

   private static final class StreamHttpException extends IOException {
      final int statusCode;
      final String url;

      StreamHttpException(int var1, String var2) {
         super("HTTP " + var1);
         this.statusCode = var1;
         this.url = var2 == null ? "" : var2;
      }
   }

   private static final class TruncatedStreamException extends IOException {
      final long actualMs;
      final long catalogMs;

      TruncatedStreamException(long var1, long var3) {
         super("Stream audio terpotong/preview (" + var1 / 1000L + "d/" + var3 / 1000L + "d)");
         this.actualMs = var1;
         this.catalogMs = var3;
      }
   }
}
