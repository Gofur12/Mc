package dev.nebulamusicmusic.mixin;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.render.HotbarStyle;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.class_2960;
import net.minecraft.class_329;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public abstract class GuiHotbarMixin {
   @WrapOperation(
      method = "method_1759",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V")
   )
   private void nebula$hotbar(class_332 var1, RenderPipeline var2, class_2960 var3, int var4, int var5, int var6, int var7, Operation<Void> var8) {
      if (!HotbarStyle.draw(var1, var3, var4, var5, var6, var7)) {
         var8.call(new Object[]{var1, var2, var3, var4, var5, var6, var7});
      }
   }

}
