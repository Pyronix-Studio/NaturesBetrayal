package es.pyronixstudio.natures_betrayal.common.registries;

import es.pyronixstudio.natures_betrayal.common.entity.ExplosiveArrowRenderer;
import es.pyronixstudio.natures_betrayal.common.entity.custom_phantom.CustomPhantomRenderer;
import es.pyronixstudio.natures_betrayal.common.entity.hugged_skeleton.HuggedSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.function.BiConsumer;

public final class EntityRendererRegistry {

    public final DeferredRegistry<EntityRendererProvider<?>> REGISTRY = new DeferredRegistry<>();

    public EntityRendererRegistry() {
        register("custom_phantom", CustomPhantomRenderer::new);
        register("hugged_skeleton", HuggedSkeletonRenderer::new);
        register("explosive_arrow", ExplosiveArrowRenderer::new);
    }

    private <T extends Entity> void register(String name, EntityRendererProvider<T> renderer) {
        REGISTRY.register(name, () -> renderer);
    }

    @SuppressWarnings("unchecked")
    public <T extends Entity> void forEachEntity(BiConsumer<EntityType<T>, EntityRendererProvider<T>> consumer) {
        REGISTRY.forEach((name, registryObject) -> {
            EntityType<T> type = (EntityType<T>) Registries.ENTITY_TYPES.REGISTRY.get(name).get();
            EntityRendererProvider<T> renderer = (EntityRendererProvider<T>) registryObject.create();
            consumer.accept(type, renderer);
        });
    }
}
