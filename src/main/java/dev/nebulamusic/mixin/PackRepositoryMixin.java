package dev.nebulamusicmusic.mixin;

import dev.nebulamusicmusic.render.CustomFonts;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.class_1065;
import net.minecraft.class_3283;
import net.minecraft.class_3285;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_3283.class)
public abstract class PackRepositoryMixin {
   @Shadow
   @Final
   @Mutable
   private Set<class_3285> field_14227;

   @Inject(method = "<init>", at = @At("RETURN"), require = 0)
   private void nebula$addFonts(class_3285[] given, CallbackInfo ci) {
      boolean client = false;

      for (class_3285 s : this.field_14227) {
         if (s instanceof class_1065) {
            client = true;
         }
      }

      if (client) {
         Set<class_3285> set = new LinkedHashSet<>(this.field_14227);
         set.add(CustomFonts.source());
         this.field_14227 = set;
      }
   }
}
