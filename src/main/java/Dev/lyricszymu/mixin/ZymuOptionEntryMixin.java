package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.class_332;
import net.minecraft.class_350.class_351;
import net.minecraft.class_353.class_12143;
import net.minecraft.class_353.class_354;
import net.minecraft.class_459.class_460;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_354.class, class_12143.class, class_460.class})
public abstract class ZymuOptionEntryMixin {
   @Inject(method = "method_25343", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$renderStyledOptionEntry(class_332 var1, int var2, int var3, boolean var4, float var5, CallbackInfo var6) {
      if (ZymuMenuRenderer.shouldStyleCurrentScreen()) {
         ZymuMenuRenderer.renderStyledOptionEntry(var1, (class_351<?>)this, var2, var3, var5);
         var6.cancel();
      }
   }
}
