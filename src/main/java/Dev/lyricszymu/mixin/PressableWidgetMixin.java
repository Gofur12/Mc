package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.theme.ZymuVanillaThemeRenderer;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_4264;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4264.class)
public abstract class PressableWidgetMixin {
   @Inject(method = "method_75794", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$drawZymuButton(class_332 var1, CallbackInfo var2) {
      class_339 var3 = (class_339)(Object)this;
      if (ZymuVanillaThemeRenderer.shouldStyleWidget(var3)) {
         ZymuVanillaThemeRenderer.drawButton(var1, var3);
         var2.cancel();
      }
   }
}
