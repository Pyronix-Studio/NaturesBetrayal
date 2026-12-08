package es.pyronixstudio.natures_betrayal.common.registries;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.entity.custom_phantom.CustomPhantomModel;
import es.pyronixstudio.natures_betrayal.common.entity.hugged_skeleton.HuggedSkeletonModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class LayerDefinitionRegistry extends DeferredRegistry<Supplier<LayerDefinition>, ModelLayerLocation> {

    public final RegistryObject<Supplier<LayerDefinition>, ModelLayerLocation> CUSTOM_PHATOM = registerLayer("custom_phatom", CustomPhantomModel::createBaodyLayer);
    public final RegistryObject<Supplier<LayerDefinition>, ModelLayerLocation> HUGGED_SKELETON = registerLayer("hugged_skeleton", HuggedSkeletonModel::createBodyLayer);

    public RegistryObject<Supplier<LayerDefinition>, ModelLayerLocation> registerLayer(String name, Supplier<LayerDefinition> definition) {
        RegistryObject<Supplier<LayerDefinition>, ModelLayerLocation> object = register(name, () -> definition);

        object.setRegistered(new ModelLayerLocation(NaturesBetrayal.resource(name), "main"));

        return object;
    }

    public void forEachLayer(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> consumer) {
        forEach((name, entry) -> consumer.accept(entry.get(), entry.create()));
    }
}