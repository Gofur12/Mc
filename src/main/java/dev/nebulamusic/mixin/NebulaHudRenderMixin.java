package dev.nebulamusicmusic.mixin;

import dev.nebulamusicmusic.render.ExtraHud;
import dev.nebulamusicmusic.render.Hud;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public abstract class NebulaHudRenderMixin {
   @Inject(method = "method_1753", at = @At("TAIL"), require = 0)
   private void nebula$renderHudLayers(class_332 var1, class_9779 var2, CallbackInfo var3) {
      class_310 var4 = class_310.method_1551();
      if (var4 != null && (var4.field_1690 == null || !var4.field_1690.field_1842)) {
         Hud.renderWorldLayer(var1, var2);
         Hud.renderTopLayer(var1, var2);
         ExtraHud.render(var1, var2);
      }
   }
}
