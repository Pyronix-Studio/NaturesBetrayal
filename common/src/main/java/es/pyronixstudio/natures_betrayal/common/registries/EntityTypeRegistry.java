package es.pyronixstudio.natures_betrayal.common.registries;

import es.pyronixstudio.natures_betrayal.common.entity.ExplosiveArrowEntity;
import es.pyronixstudio.natures_betrayal.common.entity.custom_phantom.CustomPhantom;
import es.pyronixstudio.natures_betrayal.common.entity.hugged_skeleton.HuggedSkeleton;
import es.pyronixstudio.natures_betrayal.common.registries.DeferredRegistry.RegistryObject;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class EntityTypeRegistry {

    public final DeferredRegistry<EntityType<?>> REGISTRY = new DeferredRegistry<>();

    public final RegistryObject<EntityType<CustomPhantom>> CUSTOM_PHANTOM =
            register("custom_phantom", EntityType.Builder.of(CustomPhantom::new, MobCategory.MONSTER)
                    .sized(0.9f, 0.5f)
                    .clientTrackingRange(8));

    public final RegistryObject<EntityType<HuggedSkeleton>> HUGGED_SKELETON =
            register("hugged_skeleton", EntityType.Builder.of(HuggedSkeleton::new, MobCategory.MONSTER)
                    .sized(1.0f, 2.0f)
                    .clientTrackingRange(8));

    public final RegistryObject<EntityType<ExplosiveArrowEntity>> EXPLOSIVE_ARROW =
            register("explosive_arrow", EntityType.Builder.of(ExplosiveArrowEntity::create, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(40)
            );

    @SuppressWarnings("unchecked")
    private <T extends Entity> RegistryObject<EntityType<T>> register(String name, EntityType.Builder<T> builder) {
        return (RegistryObject<EntityType<T>>) (RegistryObject<?>) REGISTRY.register(name, () -> builder.build(name));
    }
}
