package es.pyronixstudio.natures_betrayal.fabric;

import es.pyronixstudio.natures_betrayal.common.IModLoader;
import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.fabric.events.FabricEvents;
import es.pyronixstudio.natures_betrayal.fabric.registries.RegistriesFabric;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;


public class NaturesBetrayalFabric implements ModInitializer, IModLoader {

    @Override
    public void onInitialize() {
        NaturesBetrayal.initialize(this);
        NaturesBetrayal.onFinishPreInitialization();
        RegistriesFabric.register();
        FabricEvents.register();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> NaturesBetrayal.onFinishLoading());
    }

    @Override
    public Path getConfigBasePath() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
