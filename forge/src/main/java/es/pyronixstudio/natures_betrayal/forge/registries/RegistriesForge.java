package es.pyronixstudio.natures_betrayal.forge.registries;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

public final class RegistriesForge {

    public static void register(IEventBus modBus) {
        modBus.addListener(RegistriesForge::registerEntities);
        modBus.addListener(RegistriesForge::registerAttributes);
    }

    private static void registerEntities(RegisterEvent event) {
        event.register(BuiltInRegistries.ENTITY_TYPE.key(), helper ->
                Registries.ENTITY_TYPES.REGISTRY.forEach((name, object) -> {
                    EntityType<?> type = object.create();
                    helper.register(NaturesBetrayal.resource(name), type);
                    object.setRegistered(type);
                }));
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        Registries.ENTITY_ATTRIBUTES.forEach((type, attributes) -> event.put(type, attributes.build()));
    }

    private RegistriesForge() {
    }
}
