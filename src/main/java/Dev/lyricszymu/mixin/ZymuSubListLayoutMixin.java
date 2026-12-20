package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.class_350;
import net.minecraft.class_353;
import net.minecraft.class_4267;
import net.minecraft.class_459;
import net.minecraft.class_521;
import net.minecraft.class_528;
import net.minecraft.class_426.class_4195;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_528.class, class_4267.class, class_353.class, class_459.class, class_521.class, class_4195.class})
public abstract class ZymuSubListLayoutMixin {
   @Inject(method = "method_25322", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$subListRowWidth(CallbackInfoReturnable<Integer> var1) {
      class_350 var2 = (class_350)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledRowWidth(var2));
      }
   }

   @Inject(method = "method_25342", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$subListRowLeft(CallbackInfoReturnable<Integer> var1) {
      class_350 var2 = (class_350)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledRowLeft(var2));
      }
   }

   @Inject(method = "method_65507", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$subListScrollbarX(CallbackInfoReturnable<Integer> var1) {
      class_350 var2 = (class_350)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledScrollbarX(var2));
      }
   }
}
