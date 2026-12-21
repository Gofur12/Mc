package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.class_350;
import net.minecraft.class_7528;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_7528.class)
public abstract class ZymuScrollableMixin {
   @Inject(method = "method_65507", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$getScrollbarX(CallbackInfoReturnable<Integer> var1) {
      if ((Object)this instanceof class_350 var2 && ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledScrollbarX(var2));
      }
   }
}
