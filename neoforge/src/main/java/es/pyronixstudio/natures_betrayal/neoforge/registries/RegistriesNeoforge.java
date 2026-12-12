package es.pyronixstudio.natures_betrayal.neoforge.registries;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class RegistriesNeoforge {

    public static void register(IEventBus modBus) {
        modBus.addListener(RegistriesNeoforge::registerGeneral);
        modBus.addListener(RegistriesNeoforge::registerAttributes);
    }

    private static void registerGeneral(RegisterEvent event) {
        event.register(BuiltInRegistries.ENTITY_TYPE.key(), RegistriesNeoforge::registerEntityTypes);
        event.register(BuiltInRegistries.ITEM.key(), RegistriesNeoforge::registerItems);

    }

    private static void registerEntityTypes(RegisterEvent.RegisterHelper<EntityType<?>> helper){
        Registries.ENTITY_TYPES.REGISTRY.forEach((name, registryObject) -> {
            EntityType<?> type = registryObject.create();
            helper.register(NaturesBetrayal.resource(name), type);
            registryObject.setRegistered(type);
        });
    }
    private static void registerItems(RegisterEvent.RegisterHelper<Item> helper){
        Registries.ITEMS.REGISTRY.forEach((name, registryObject) -> {
            Item item = registryObject.create();
            helper.register(NaturesBetrayal.resource(name), item);
            registryObject.setRegistered(item);
        });
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        Registries.ENTITY_ATTRIBUTES.forEach((type, attributes) -> event.put(type, attributes.build()));
    }


    private RegistriesNeoforge() {}
}
