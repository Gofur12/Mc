package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import Dev.lyricszymu.gui.ZymuTitleScreenRenderer;
import net.minecraft.class_11909;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_437.class)
public abstract class ZymuScreenMixin {
   @Inject(method = "method_25426", at = @At("TAIL"), require = 0)
   private void lyricszymu$onScreenInit(CallbackInfo var1) {
      ZymuMenuRenderer.onScreenInit((class_437)(Object)this);
   }

   @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$onScreenMouseClicked(class_11909 var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      class_437 var4 = (class_437)(Object)this;
      if (var4 instanceof class_442
         && var1 != null
         && ZymuTitleScreenRenderer.handleMouseClicked((class_442)var4, var1.comp_4798(), var1.comp_4799(), var1.method_74245(), var1)) {
         var3.setReturnValue(true);
      }
   }

   @Inject(method = "method_41843", at = @At("TAIL"), require = 0)
   private void lyricszymu$onScreenClearAndInit(CallbackInfo var1) {
      ZymuMenuRenderer.onScreenInit((class_437)(Object)this);
   }

   @Inject(method = "method_48640", at = @At("TAIL"), require = 0)
   private void lyricszymu$onScreenRefreshPositions(CallbackInfo var1) {
      ZymuMenuRenderer.onScreenInit((class_437)(Object)this);
   }

   @Inject(method = "method_25420", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$renderZymuScreenBg(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      class_437 var6 = (class_437)(Object)this;
      if (ZymuMenuRenderer.onVanillaRenderBackgroundHead(var6, var1, var2, var3, var4)) {
         var5.cancel();
      }
   }

   @Inject(method = "method_25420", at = @At("TAIL"), require = 0)
   private void lyricszymu$renderZymuPanesOnPanorama(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      ZymuMenuRenderer.onVanillaRenderBackgroundTail((class_437)(Object)this, var1, var2, var3, var4);
   }

   @Inject(method = "method_47413", at = @At("TAIL"), require = 0)
   private void lyricszymu$renderZymuTooltipFallback(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      ZymuMenuRenderer.onVanillaRenderWithTooltipTail((class_437)(Object)this, var1, var2, var3, var4);
   }
}
