package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.theme.ZymuVanillaThemeRenderer;
import net.minecraft.class_332;
import net.minecraft.class_433;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_433.class)
public abstract class GameMenuScreenMixin {
   @Shadow
   private boolean field_19319;

   @Inject(method = "method_25420", at = @At("TAIL"), require = 0)
   private void lyricszymu$renderPauseBackdrop(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.field_19319) {
         class_437 var6 = (class_437)(Object)this;
         ZymuVanillaThemeRenderer.renderGameMenuBackdrop(var1, var6.field_22789, var6.field_22790);
      }
   }
}
