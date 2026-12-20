package es.pyronixstudio.natures_betrayal.common.entity.ai.hostility.monsters;

import es.pyronixstudio.natures_betrayal.common.entity.ai.IClassTypeInjector;
import es.pyronixstudio.natures_betrayal.common.entity.goals.DolphinRiderGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.level.Level;

public class DrownedInjector implements IClassTypeInjector {

    private static final Class<?>[] TARGETS = new Class<?>[]{Drowned.class};

    @Override
    public Class<?>[] targets() {
        return TARGETS;
    }

    @Override
    public void inject(Mob mob, GoalSelector goalSelector, GoalSelector targetSelector, EntityType<?> entityType, Level level) {
        if(!(mob instanceof PathfinderMob pf))return;

        goalSelector.addGoal(0, new DolphinRiderGoal(pf));
    }
}