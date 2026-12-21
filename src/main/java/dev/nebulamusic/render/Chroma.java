package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.mixin.PostChainAccessor;
import dev.nebulamusicmusic.mixin.PostPassAccessor;
import dev.nebulamusicmusic.util.Anim;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.Map;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_279;
import net.minecraft.class_283;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_9922;
import net.minecraft.class_9960;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.system.MemoryStack;

public final class Chroma {
   public static final String[] COLORS = new String[]{"lilac", "black", "grey", "purple", "pink", "blue", "red", "gold"};
   private static final float[][] LOOK = new float[][]{
      {0.92F, 0.885F, 0.92F, 0.04F, 0.035F, 0.1F, 0.8F},
      {0.28F, 0.28F, 0.31F, 0.0F, 0.0F, 0.0F, 1.0F},
      {1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.85F, 0.62F, 1.15F, 0.0F, 0.0F, 0.0F, 1.0F},
      {1.15F, 0.66F, 0.95F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.62F, 0.82F, 1.18F, 0.0F, 0.0F, 0.0F, 1.0F},
      {1.15F, 0.55F, 0.55F, 0.0F, 0.0F, 0.0F, 1.0F},
      {1.15F, 0.95F, 0.55F, 0.0F, 0.0F, 0.0F, 1.0F}
   };
   private static final float RADIUS = 6.0F;
   private static final float START = 70.0F;
   private static boolean failed;
   private static float radius = 70.0F;
   private static float strength;
   private static boolean wasOn;
   private static GpuBuffer ubo;
   private static class_279 hooked;
   private static final Matrix4f VIEW = new Matrix4f();
   private static final Matrix4f PROJ = new Matrix4f();
   private static final Matrix4f INV = new Matrix4f();
   private static double camX;
   private static double camY;
   private static double camZ;
   private static boolean haveMatrices;
   private static GpuBufferSlice FOG;
   public static boolean deferred;

   private Chroma() {
   }

   public static boolean drawsLate() {
      return strength > 0.0F && !failed;
   }

   public static void drawGhost() {
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 != null && mc.field_1724 != null && haveMatrices) {
         Matrix4fStack mv = RenderSystem.getModelViewStack();
         GpuBufferSlice oldFog = RenderSystem.getShaderFog();
         mv.pushMatrix();
         mv.set(VIEW);

         try {
            if (FOG != null) {
               RenderSystem.setShaderFog(FOG);
            }

            class_4598 buffers = mc.method_22940().method_23000();
            WorldLyrics.renderGhost(new class_4587(), buffers);
            buffers.method_22993();
         } catch (Throwable t) {
            Nebula.LOG.debug("ghost lyrics draw failed", t);
         } finally {
            mv.popMatrix();
            if (oldFog != null) {
               RenderSystem.setShaderFog(oldFog);
            }
         }
      }
   }

   public static void drawLate() {
      deferred = false;
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 != null && mc.field_1724 != null && haveMatrices) {
         Matrix4fStack mv = RenderSystem.getModelViewStack();
         GpuBufferSlice oldFog = RenderSystem.getShaderFog();
         mv.pushMatrix();
         mv.set(VIEW);

         try {
            if (FOG != null) {
               RenderSystem.setShaderFog(FOG);
            }

            class_4598 buffers = mc.method_22940().method_23000();
            Hud.renderWorldSky(new class_4587(), buffers);
            WorldLyrics.renderWorld(new class_4587(), buffers);
            buffers.method_22993();
         } catch (Throwable t) {
            Nebula.LOG.debug("late lyrics draw failed", t);
         } finally {
            mv.popMatrix();
            if (oldFog != null) {
               RenderSystem.setShaderFog(oldFog);
            }
         }
      }
   }

   public static void capture(class_4184 camera, Matrix4f view, Matrix4f projection, GpuBufferSlice fog) {
      FOG = fog;
      if (camera != null && view != null && projection != null) {
         VIEW.set(view);
         PROJ.set(projection);
         class_243 p = camera.method_71156();
         camX = p.field_1352;
         camY = p.field_1351;
         camZ = p.field_1350;
         haveMatrices = true;
      }
   }

   public static void apply(class_9922 pool) {
      NebulaConfig c = ConfigManager.get();
      class_310 mc = class_310.method_1551();
      boolean on = c.enabled && c.chroma && !failed && mc.field_1687 != null && mc.field_1724 != null;
      if (on && !wasOn) {
         radius = 70.0F;
         strength = 1.0F;
      }

      wasOn = on;
      float dt = Anim.dt();
      if (on) {
         radius = radius + (6.0F - radius) * (1.0F - (float)Math.exp(-dt * 2.2F));
         strength = 1.0F;
      } else {
         radius = radius + (70.0F - radius) * (1.0F - (float)Math.exp(-dt * 2.5F));
         if (radius > 68.0F) {
            strength = 0.0F;
         }
      }

      if (!(strength <= 0.0F) && !failed && haveMatrices && mc.field_1687 != null && mc.field_1724 != null) {
         try {
            class_279 chain = mc.method_62887().method_62941(Nebula.id("chroma"), class_9960.field_53902);
            if (chain == null) {
               return;
            }

            if (chain != hooked || ubo == null || ubo.isClosed()) {
               hook(chain);
            }

            if (ubo == null) {
               return;
            }

            writeUniforms(mc, c);
            chain.method_1258(mc.method_1522(), pool);
         } catch (Throwable t) {
            failed = true;
            Nebula.LOG.warn("Chroma effect could not run, turning it off for this session", t);
         }
      }
   }

   private static void hook(class_279 chain) {
      hooked = chain;

      for (class_283 pass : ((PostChainAccessor)chain).nebula$passes()) {
         Map<String, GpuBuffer> map = ((PostPassAccessor)pass).nebula$uniforms();
         if (map.containsKey("ChromaConfig")) {
            ubo = RenderSystem.getDevice().createBuffer(() -> "Nebula Chroma", 136, 256L);
            GpuBuffer old = map.put("ChromaConfig", ubo);
            if (old != null && old != ubo) {
               old.close();
            }
         }
      }
   }

   private static void writeUniforms(class_310 mc, NebulaConfig c) {
      float pt = mc.method_61966().method_60637(false);
      class_1297 e = (class_1297)(mc.method_1560() != null ? mc.method_1560() : mc.field_1724);
      class_243 pp = e.method_30950(pt);
      double bx = Math.floor(camX);
      double by = Math.floor(camY);
      double bz = Math.floor(camZ);
      INV.set(PROJ).mul(VIEW).invert();
      float[] look = LOOK[Math.max(0, Math.min(LOOK.length - 1, c.chromaColor))];
      MemoryStack stack = MemoryStack.stackPush();

      try {
         Std140Builder b = Std140Builder.onStack(stack, 256);
         b.putMat4f(INV);
         b.putVec4((float)(camX - bx), (float)(camY - by), (float)(camZ - bz), 0.0F);
         b.putVec4((float)(pp.field_1352 - bx), (float)(pp.field_1351 - by), (float)(pp.field_1350 - bz), radius);
         b.putVec4(0.5F, look[6], strength, (float)Math.floorMod((long)bx, 256L));
         b.putVec4(look[0], look[1], look[2], (float)Math.floorMod((long)by, 256L));
         b.putVec4(look[3], look[4], look[5], (float)Math.floorMod((long)bz, 256L));
         ByteBuffer data = b.get();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(ubo.slice(0L, data.remaining()), data);
      } catch (Throwable var16) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var15) {
               var16.addSuppressed(var15);
            }
         }

         throw var16;
      }

      if (stack != null) {
         stack.close();
      }
   }
}
