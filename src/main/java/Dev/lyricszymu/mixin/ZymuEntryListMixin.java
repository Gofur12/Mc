package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.class_332;
import net.minecraft.class_350;
import net.minecraft.class_8021;
import net.minecraft.class_4267.class_4269;
import net.minecraft.class_4267.class_4270;
import net.minecraft.class_528.class_4272;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_350.class)
public abstract class ZymuEntryListMixin {
   @Inject(method = "method_57715", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$cancelListBackground(class_332 var1, CallbackInfo var2) {
      if (ZymuMenuRenderer.shouldStyleList((class_350<?>)(Object)this)) {
         var2.cancel();
      }
   }

   @Inject(method = "method_57713", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$cancelListSeparators(class_332 var1, CallbackInfo var2) {
      if (ZymuMenuRenderer.shouldStyleList((class_350<?>)(Object)this)) {
         var2.cancel();
      }
   }

   @Inject(method = "method_44398", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$drawSelectionHighlight(class_332 var1, @Coerce class_8021 var2, int var3, CallbackInfo var4) {
      class_350 var5 = (class_350)(Object)this;
      if (ZymuMenuRenderer.shouldStyleList(var5)) {
         ZymuMenuRenderer.drawEntrySelection(var1, var5, var2);
         var4.cancel();
      }
   }

   @Inject(method = "method_44397", at = @At("HEAD"), require = 0)
   private void lyricszymu$prepareEntryRender(class_332 var1, int var2, int var3, float var4, @Coerce class_8021 var5, CallbackInfo var6) {
      class_350 var7 = (class_350)(Object)this;
      if (ZymuMenuRenderer.shouldStyleList(var7) && !(var5 instanceof class_4272) && !(var5 instanceof class_4270) && !(var5 instanceof class_4269)) {
         ZymuMenuRenderer.prepareAndDrawOptionEntry(var1, var7, var5, var2, var3);
      }
   }

   @Inject(method = "method_25322", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$getRowWidth(CallbackInfoReturnable<Integer> var1) {
      class_350 var2 = (class_350)(Object)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledRowWidth(var2));
      }
   }

   @Inject(method = "method_25342", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$getRowLeft(CallbackInfoReturnable<Integer> var1) {
      class_350 var2 = (class_350)(Object)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledRowLeft(var2));
      }
   }

   @Inject(method = "method_65507", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$getScrollbarX(CallbackInfoReturnable<Integer> var1) {
      class_350 var2 = (class_350)(Object)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledScrollbarX(var2));
      }
   }
}
