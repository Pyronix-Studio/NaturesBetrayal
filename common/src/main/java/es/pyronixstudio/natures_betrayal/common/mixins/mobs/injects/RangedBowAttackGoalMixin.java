package es.pyronixstudio.natures_betrayal.common.mixins.mobs.injects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RangedBowAttackGoal.class)
public abstract class RangedBowAttackGoalMixin{
    @Shadow
    @Final
    private Mob mob;

    @Inject(method = "canUse", at = @At("RETURN"), cancellable = true)
    private void naturesbetrayal$canUse(CallbackInfoReturnable<Boolean> cir){
        LivingEntity target = mob.getTarget();
        if(target == null)return;
        if(mob.distanceToSqr(target) > 20 * 20){
            cir.setReturnValue(false);
        }
    }

}
