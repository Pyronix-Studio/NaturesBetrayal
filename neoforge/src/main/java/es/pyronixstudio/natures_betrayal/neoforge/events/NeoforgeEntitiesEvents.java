package es.pyronixstudio.natures_betrayal.neoforge.events;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.events.MobSpawnEvent;
import es.pyronixstudio.natures_betrayal.common.events.PlayerSleepAttemptEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;

public class NeoforgeEntitiesEvents {


    @SubscribeEvent
    public void sleepEvent(CanPlayerSleepEvent event){
        PlayerSleepAttemptEvent playerSleepAttemptEvent = new PlayerSleepAttemptEvent(event.getEntity(), event.getPos());
        NaturesBetrayal.eventHandler.call(playerSleepAttemptEvent);
        event.setProblem(playerSleepAttemptEvent.getBedSleepingProblem());
    }

    @SubscribeEvent
    public void entitySpawnEvent(EntityJoinLevelEvent event){
        Entity entity = event.getEntity();
        if(!(entity instanceof Mob mob))return;
        MobSpawnEvent mobSpawnEvent = new MobSpawnEvent(mob);
        NaturesBetrayal.eventHandler.call(mobSpawnEvent);
    }

}
