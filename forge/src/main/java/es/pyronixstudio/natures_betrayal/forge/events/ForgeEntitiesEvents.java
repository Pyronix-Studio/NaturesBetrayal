package es.pyronixstudio.natures_betrayal.forge.events;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.events.MobSpawnEvent;
import es.pyronixstudio.natures_betrayal.common.events.PlayerSleepAttemptEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ForgeEntitiesEvents {


    @SubscribeEvent
    public void sleepEvent(PlayerSleepInBedEvent event){
        PlayerSleepAttemptEvent playerSleepAttemptEvent = new PlayerSleepAttemptEvent(event.getEntity(), event.getPos());
        NaturesBetrayal.eventHandler.call(playerSleepAttemptEvent);
        event.setResult(playerSleepAttemptEvent.getBedSleepingProblem());
    }

    @SubscribeEvent
    public void entitySpawnEvent(EntityJoinLevelEvent event){
        Entity entity = event.getEntity();
        if(!(entity instanceof Mob mob))return;
        MobSpawnEvent mobSpawnEvent = new MobSpawnEvent(mob);
        NaturesBetrayal.eventHandler.call(mobSpawnEvent);
    }
}
