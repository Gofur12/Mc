package dev.nebulamusicmusic.mixin;

import net.minecraft.class_757;
import net.minecraft.class_758;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_757.class)
public interface GameRendererAccessor {
   @Accessor("field_60793")
   class_758 nebula$fogRenderer();
}
