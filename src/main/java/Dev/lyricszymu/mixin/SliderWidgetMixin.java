package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.theme.ZymuVanillaThemeRenderer;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_357;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_357.class)
public abstract class SliderWidgetMixin {
   @Shadow
   protected double field_22753;

   @Inject(method = "method_48579", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$renderZymuSlider(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      class_339 var6 = (class_339)(Object)this;
      if (ZymuVanillaThemeRenderer.shouldStyleWidget(var6)) {
         if (ZymuVanillaThemeRenderer.renderSlider(var1, var6, this.field_22753)) {
            var5.cancel();
         }
      }
   }
}
