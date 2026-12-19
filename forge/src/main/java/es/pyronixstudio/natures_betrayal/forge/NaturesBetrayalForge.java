package es.pyronixstudio.natures_betrayal.forge;

import es.pyronixstudio.natures_betrayal.common.IModLoader;
import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.forge.events.ForgeEvents;
import es.pyronixstudio.natures_betrayal.forge.registries.RegistriesForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;

@Mod(NaturesBetrayal.MOD_ID)
public class NaturesBetrayalForge implements IModLoader {

    public NaturesBetrayalForge(FMLJavaModLoadingContext context) {
        IEventBus eventBus = context.getModEventBus();
        NaturesBetrayal.initialize(this);
        NaturesBetrayal.onFinishPreInitialization();
        RegistriesForge.register(eventBus);
        new ForgeEvents();
        eventBus.addListener(this::onLoadComplete);
    }

    @SubscribeEvent
    public void onLoadComplete(FMLLoadCompleteEvent event){
        NaturesBetrayal.onFinishLoading();
    }

    @Override
    public Path getConfigBasePath() {
        return FMLPaths.CONFIGDIR.get();
    }
}
