package es.pyronixstudio.natures_betrayal.forge.registries;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

public final class RegistriesForge {

    public static void register(IEventBus modBus) {
        modBus.addListener(RegistriesForge::registerGeneral);
        modBus.addListener(RegistriesForge::registerAttributes);
    }

    private static void registerGeneral(RegisterEvent event) {
        event.register(BuiltInRegistries.ENTITY_TYPE.key(), RegistriesForge::registerEntityTypes);
        event.register(BuiltInRegistries.ITEM.key(), RegistriesForge::registerItems);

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


    private RegistriesForge() {}
}
