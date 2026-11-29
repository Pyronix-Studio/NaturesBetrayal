package es.pyronixstudio.natures_betrayal.common.mixins.mobs.accessor;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.EnderMan;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EnderMan.class)
public interface EndermanAccessor {
   @Invoker("teleportTowards")
    boolean teleport(Entity target);

}
