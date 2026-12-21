package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.class_332;
import net.minecraft.class_4267.class_4270;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4270.class)
public abstract class ZymuServerEntryMixin {
   @Inject(method = "method_25343", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$renderServerEntry(class_332 var1, int var2, int var3, boolean var4, float var5, CallbackInfo var6) {
      if (ZymuMenuRenderer.isThreePaneActive()) {
         ZymuMenuRenderer.renderServerEntry(var1, (class_4270)(Object)this, var2, var3, var4);
         var6.cancel();
      }
   }
}
