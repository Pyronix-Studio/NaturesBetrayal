package es.pyronixstudio.natures_betrayal.fabric.registries;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public final class RegistriesFabric {

    public static void register() {
        Registries.ENTITY_TYPES.REGISTRY.forEach((name, object) -> {
            EntityType<?> type = object.create();
            Registry.register(BuiltInRegistries.ENTITY_TYPE, NaturesBetrayal.resource(name), type);
            object.setRegistered(type);
        });
        Registries.ENTITY_ATTRIBUTES.forEach(FabricDefaultAttributeRegistry::register);
    }

    private RegistriesFabric() {
    }
}
