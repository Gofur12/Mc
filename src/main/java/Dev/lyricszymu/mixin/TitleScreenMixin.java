package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuTitleScreenRenderer;
import net.minecraft.class_11909;
import net.minecraft.class_332;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_442.class)
public abstract class TitleScreenMixin {
   @Inject(method = "method_25426", at = @At("TAIL"), require = 0)
   private void lyricszymu$onTitleInit(CallbackInfo var1) {
      ZymuTitleScreenRenderer.onInit((class_442)(Object)this);
   }

   @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$onTitleMouseClicked(class_11909 var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (var1 != null && ZymuTitleScreenRenderer.handleMouseClicked((class_442)(Object)this, var1.comp_4798(), var1.comp_4799(), var1.method_74245(), var1)) {
         var3.setReturnValue(true);
      }
   }

   @Inject(method = "method_25420", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$renderZymuBackground(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (ZymuTitleScreenRenderer.isZymuBackgroundActive()) {
         ZymuTitleScreenRenderer.renderZymuBackground((class_442)(Object)this, var1);
         var5.cancel();
      }
   }

   @Inject(method = "method_25394", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$renderTitleDashboard(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (ZymuTitleScreenRenderer.isZymuBackgroundActive()) {
         ZymuTitleScreenRenderer.renderFullDashboard((class_442)(Object)this, var1, var2, var3, var4);
         var5.cancel();
      }
   }

   @Inject(method = "method_25394", at = @At("TAIL"), require = 0)
   private void lyricszymu$renderPanoramaOverlay(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (!ZymuTitleScreenRenderer.isZymuBackgroundActive()) {
         ZymuTitleScreenRenderer.renderPanoramaOverlay((class_442)(Object)this, var1, var2, var3, var4);
      }
   }
}
