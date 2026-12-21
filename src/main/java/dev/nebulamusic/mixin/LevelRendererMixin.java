package dev.nebulamusicmusic.mixin;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.render.Chroma;
import dev.nebulamusicmusic.render.Hud;
import dev.nebulamusicmusic.render.WorldLyrics;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.class_11658;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4599;
import net.minecraft.class_761;
import net.minecraft.class_9779;
import net.minecraft.class_9922;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_761.class)
public abstract class LevelRendererMixin {
   @Shadow
   @Final
   private class_4599 field_20951;
   @Shadow
   @Final
   private class_11658 field_61737;

   @Inject(method = "method_22710", at = @At("HEAD"), require = 0)
   private void nebula$matrices(
      class_9922 var1,
      class_9779 var2,
      boolean var3,
      class_4184 var4,
      Matrix4f var5,
      Matrix4f var6,
      Matrix4f var7,
      GpuBufferSlice var8,
      Vector4f var9,
      boolean var10,
      CallbackInfo var11
   ) {
      if (ConfigManager.get().enabled) {
         Chroma.capture(var4, var5, var6, var8);
      }
   }

   @Inject(
      method = "method_62214(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/class_11658;Lnet/minecraft/class_3695;Lorg/joml/Matrix4f;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;ZLnet/minecraft/class_9925;Lnet/minecraft/class_9925;)V",
      slice = @Slice(from = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/class_3695;method_15405(Ljava/lang/String;)V", args = "ldc=submitEntities")),
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4618;method_23285()V", shift = Shift.AFTER, ordinal = 0),
      require = 0
   )
   private void nebula$afterEntities(CallbackInfo var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1687 != null && var2.field_1724 != null) {
         class_4587 var3 = new class_4587();
         class_4598 var4 = this.field_20951 != null ? this.field_20951.method_23000() : var2.method_22940().method_23000();
         class_243 var5 = this.field_61737 != null && this.field_61737.field_63082 != null && this.field_61737.field_63082.field_63078 != null
            ? this.field_61737.field_63082.field_63078
            : var2.field_1773.method_19418().method_71156();
         if (!Chroma.drawsLate() && !WorldLyrics.lateForShaders()) {
            Hud.renderWorldSky(var3, var4);
            WorldLyrics.renderWorld(var3, var4);
         } else {
            Chroma.deferred = true;
         }
      }
   }
}
