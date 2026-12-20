package es.pyronixstudio.natures_betrayal.common.mixins.mobs.injects;

import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import es.pyronixstudio.natures_betrayal.common.entity.ai.hostility.EnumAttackMode;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//Este mixin es para que los mobs neutrales tipo: lobo, hombre cerdo zombie etc.. ataquen directamente siempre
@Mixin(NeutralMob.class)
public interface NeutralMobMixin {

    @Shadow
    boolean canAttack(LivingEntity livingEntity);

    @Inject(method = "isAngryAt", at = @At(value = "HEAD"), cancellable = true)
    private void naturesbetrayal$isAngryAt(LivingEntity livingEntity, CallbackInfoReturnable<Boolean> cir){
        if (NaturesBetrayalConfig.ATTACK_MODE.get() == EnumAttackMode.ALL && this.canAttack(livingEntity) && livingEntity.getType() == EntityType.PLAYER) {
            cir.setReturnValue(true);
        }
    }

}
