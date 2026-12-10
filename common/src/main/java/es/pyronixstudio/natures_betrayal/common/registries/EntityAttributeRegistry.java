package es.pyronixstudio.natures_betrayal.common.registries;

import es.pyronixstudio.natures_betrayal.common.entity.custom_phantom.CustomPhantom;
import es.pyronixstudio.natures_betrayal.common.entity.hugged_skeleton.HuggedSkeleton;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.function.BiConsumer;

public final class EntityAttributeRegistry {

    public final DeferredRegistry<AttributeSupplier.Builder> REGISTRY = new DeferredRegistry<>();

    public EntityAttributeRegistry() {
        REGISTRY.register("custom_phantom", CustomPhantom::createAttributes);
        REGISTRY.register("hugged_skeleton", HuggedSkeleton::createAttributes);
    }

    @SuppressWarnings("unchecked")
    public void forEach(BiConsumer<EntityType<? extends Mob>, AttributeSupplier.Builder> consumer) {
        REGISTRY.forEach((name, registryObject) ->
                consumer.accept((EntityType<? extends Mob>) Registries.ENTITY_TYPES.REGISTRY.get(name).get(), registryObject.create()));
    }
}
