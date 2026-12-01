package es.pyronixstudio.natures_betrayal.common.mixins.mobs.injects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RangedBowAttackGoal.class)
public abstract class RangedBowAttackGoalMixin{
    @Unique
    private Mob naturesbetrayal$mob;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void naturesbetrayal$init(Monster mob, double speedModifier, int attackIntervalMin, float attackRadius, CallbackInfo ci){
        this.naturesbetrayal$mob = mob;
    }

    @Inject(method = "canUse", at = @At("RETURN"), cancellable = true)
    private void naturesbetrayal$canUse(CallbackInfoReturnable<Boolean> cir){
        LivingEntity target = naturesbetrayal$mob.getTarget();
        if(target == null)return;
        if(naturesbetrayal$mob.distanceToSqr(target) > 20 * 20){
            cir.setReturnValue(false);
        }
    }

}
