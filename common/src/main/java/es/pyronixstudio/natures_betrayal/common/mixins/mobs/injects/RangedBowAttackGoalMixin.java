package es.pyronixstudio.natures_betrayal.common.mixins.mobs.injects;

import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RangedBowAttackGoal.class)
public abstract class RangedBowAttackGoalMixin{
    @Unique
    private Mob naturesbetrayal$mob;

    @Shadow
    private int strafingTime;

    @Shadow
    private boolean strafingClockwise;

    @Shadow
    private boolean strafingBackwards;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void naturesbetrayal$init(Monster mob, double speedModifier, int attackIntervalMin, float attackRadius, CallbackInfo ci){
        this.naturesbetrayal$mob = mob;
    }

    @Inject(method = "canUse", at = @At("RETURN"), cancellable = true)
    private void naturesbetrayal$canUse(CallbackInfoReturnable<Boolean> cir){
        LivingEntity target = naturesbetrayal$mob.getTarget();
        if(target == null)return;
        if(!naturesbetrayal$mob.hasLineOfSight(target)){
            cir.setReturnValue(false);
            return;
        }
        //Distance to disable de ranged Attack because enter in conflic with bridge goal distance activation
        if(naturesbetrayal$mob.distanceToSqr(target) > 20 * 20){
            cir.setReturnValue(false);
        }
    }
    //Patch to fix the Sliding problem when target lost
    @Inject(method = "stop", at = @At("TAIL"))
    private void naturesbetrayal$stop(CallbackInfo ci){
        if(!NaturesBetrayalConfig.SKELETON_SLIDING_FIX.get())return;
        naturesbetrayal$mob.getNavigation().stop();
        naturesbetrayal$mob.getMoveControl().strafe(0.0F, 0.0F);
        strafingTime = -1;
        strafingClockwise = false;
        strafingBackwards = false;
    }

}
