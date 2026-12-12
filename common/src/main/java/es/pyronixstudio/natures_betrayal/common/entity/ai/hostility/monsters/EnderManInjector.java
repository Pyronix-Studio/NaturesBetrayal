package es.pyronixstudio.natures_betrayal.common.entity.ai.hostility.monsters;

import es.pyronixstudio.natures_betrayal.common.entity.ai.IClassTypeInjector;
import es.pyronixstudio.natures_betrayal.common.entity.goals.LaunchTntGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.TeleportMobGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.level.Level;

public class EnderManInjector implements IClassTypeInjector {
    private static final Class<?>[] TARGETS = new Class<?>[]{EnderMan.class};

    @Override
    public Class<?>[] targets() {
        return TARGETS;
    }

    @Override
    public void inject(Mob mob, GoalSelector goalSelector, GoalSelector targetSelector, EntityType<?> entityType, Level level) {
        if (!(mob instanceof PathfinderMob pf)) return;
        desplazarGoals(1, goalSelector);
        goalSelector.addGoal(1, new TeleportMobGoal(pf));

    }
}