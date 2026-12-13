package es.pyronixstudio.natures_betrayal.fabric.events;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.events.EntityEvents;
import es.pyronixstudio.natures_betrayal.common.events.MobSpawnEvent;
import es.pyronixstudio.natures_betrayal.common.events.PlayerSleepAttemptEvent;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class FabricEntitiesEvents {


   public static void register(){
      EntitySleepEvents.ALLOW_SLEEPING.register(FabricEntitiesEvents::allowSleeping);
      ServerEntityEvents.ENTITY_LOAD.register(FabricEntitiesEvents::entitySpawn);
   }

   private static Player.@Nullable BedSleepingProblem allowSleeping(Player player, BlockPos blockPos) {

      PlayerSleepAttemptEvent playerSleepAttemptEvent = new PlayerSleepAttemptEvent(player, blockPos);
      NaturesBetrayal.eventHandler.call(playerSleepAttemptEvent);
      return playerSleepAttemptEvent.getBedSleepingProblem();

   }

   private static void entitySpawn(Entity entity, Level level){
      if(!(entity instanceof Mob mob))return;
      MobSpawnEvent mobSpawnEvent = new MobSpawnEvent(mob);
      NaturesBetrayal.eventHandler.call(mobSpawnEvent);
   }


}
