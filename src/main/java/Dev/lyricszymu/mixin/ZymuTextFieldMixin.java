package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import Dev.lyricszymu.gui.theme.ZymuVanillaThemeRenderer;
import net.minecraft.class_332;
import net.minecraft.class_342;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_342.class)
public abstract class ZymuTextFieldMixin {
   @Shadow
   private boolean field_2095;

   @Invoker("method_20316")
   protected abstract boolean lyricszymu$isEditable();
   private boolean lyricszymu$savedDrawsBg;
   private boolean lyricszymu$overrodeBg;

   @Inject(method = "method_48579", at = @At("HEAD"), require = 0)
   private void lyricszymu$preRenderTextField(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      class_342 var6 = (class_342)(Object)this;
      this.lyricszymu$overrodeBg = false;
      if (var6.field_22764 && ZymuMenuRenderer.shouldStyleTextField(var6)) {
         if (this.field_2095) {
            this.lyricszymu$savedDrawsBg = true;
            this.lyricszymu$overrodeBg = true;
            this.field_2095 = false;
            ZymuVanillaThemeRenderer.renderTextFieldBg(
               var1, var6.method_46426(), var6.method_46427(), var6.method_25368(), var6.method_25364(), var6.method_25370(), ((ZymuTextFieldMixin)(Object)var6).lyricszymu$isEditable()
            );
         }
      }
   }

   @Inject(method = "method_48579", at = @At("RETURN"), require = 0)
   private void lyricszymu$postRenderTextField(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.lyricszymu$overrodeBg) {
         this.field_2095 = this.lyricszymu$savedDrawsBg;
         this.lyricszymu$overrodeBg = false;
      }
   }
}
