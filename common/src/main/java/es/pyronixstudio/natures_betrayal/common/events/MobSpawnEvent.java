package es.pyronixstudio.natures_betrayal.common.events;

import es.pyronixstudio.util.events.Event;
import net.minecraft.world.entity.Mob;

public class MobSpawnEvent extends Event {

    private final Mob mob;

    public MobSpawnEvent(Mob mob){
        this.mob = mob;
    }

    public Mob mob(){
        return mob;
    }

}
