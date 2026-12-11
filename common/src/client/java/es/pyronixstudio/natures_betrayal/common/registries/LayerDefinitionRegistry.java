package es.pyronixstudio.natures_betrayal.common.registries;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.entity.custom_phantom.CustomPhantomModel;
import es.pyronixstudio.natures_betrayal.common.entity.hugged_skeleton.HuggedSkeletonModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class LayerDefinitionRegistry {

    public final DeferredRegistry<LayerDefinition> REGISTRY = new DeferredRegistry<>();

    public final ModelLayerLocation CUSTOM_PHATOM = location("custom_phatom");
    public final ModelLayerLocation HUGGED_SKELETON = location("hugged_skeleton");

    public LayerDefinitionRegistry() {
        REGISTRY.register("custom_phatom", CustomPhantomModel::createBaodyLayer);
        REGISTRY.register("hugged_skeleton", HuggedSkeletonModel::createBodyLayer);
    }

    public void forEach(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> consumer) {
        REGISTRY.forEach((name, registryObject) -> consumer.accept(location(name), registryObject::create));
    }

    private static ModelLayerLocation location(String name) {
        return new ModelLayerLocation(NaturesBetrayal.resource(name), "main");
    }
}
