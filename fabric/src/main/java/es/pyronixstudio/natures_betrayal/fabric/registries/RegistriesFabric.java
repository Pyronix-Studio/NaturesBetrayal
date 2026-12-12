package es.pyronixstudio.natures_betrayal.fabric.registries;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.registries.DeferredRegistry;
import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public final class RegistriesFabric {

    public static void register() {
        Registries.ENTITY_TYPES.REGISTRY.forEach(RegistriesFabric::registerEntityTypes);
        Registries.ENTITY_ATTRIBUTES.forEach(FabricDefaultAttributeRegistry::register);
        Registries.ITEMS.REGISTRY.forEach(RegistriesFabric::registerItem);
    }

    private static void registerEntityTypes(String name, DeferredRegistry.RegistryObject<EntityType<?>> registryObject){
        EntityType<?> type = registryObject.create();
        Registry.register(BuiltInRegistries.ENTITY_TYPE, NaturesBetrayal.resource(name), type);
        registryObject.setRegistered(type);
    }

    private static void registerItem(String name, DeferredRegistry.RegistryObject<Item> registryObject){
        Item item = registryObject.create();
        Registry.register(BuiltInRegistries.ITEM, NaturesBetrayal.resource(name), item);
        registryObject.setRegistered(item);
    }
    private RegistriesFabric() {}
}
