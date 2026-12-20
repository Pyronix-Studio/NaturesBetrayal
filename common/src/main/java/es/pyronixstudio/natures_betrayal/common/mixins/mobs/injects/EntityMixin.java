package es.pyronixstudio.natures_betrayal.common.mixins.mobs.injects;

import es.pyronixstudio.natures_betrayal.common.entity.EntityExtension;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin implements EntityExtension {

    @Unique
    private boolean naturesbetrayal$ephemeral = false;


    @Override
    public void naturesbetrayal$setEphemeral(boolean ephemeral) {
        this.naturesbetrayal$ephemeral = ephemeral;
    }

    @Override
    public boolean naturesbetrayal$isEphemeral() {
        return this.naturesbetrayal$ephemeral;
    }

    @Inject(method = "shouldBeSaved", at = @At("HEAD"), cancellable = true)
    private void naturesbetrayal$shouldBeSaved(CallbackInfoReturnable<Boolean> cir) {
        if (this.naturesbetrayal$ephemeral) {
            cir.setReturnValue(false);
        }
    }

}
