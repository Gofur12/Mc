package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.class_4267;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4267.class)
public abstract class ZymuServerListMixin {
   @Inject(method = "method_20131", at = @At("TAIL"), require = 0)
   private void lyricszymu$filterServerEntries(CallbackInfo var1) {
      if (ZymuMenuRenderer.isThreePaneActive()) {
         ZymuMenuRenderer.filterServerEntries((class_4267)(Object)this);
      }
   }
}
