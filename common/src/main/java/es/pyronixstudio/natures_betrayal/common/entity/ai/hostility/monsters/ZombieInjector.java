package es.pyronixstudio.natures_betrayal.common.entity.ai.hostility.monsters;

import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import es.pyronixstudio.natures_betrayal.common.entity.ai.IClassTypeInjector;
import es.pyronixstudio.natures_betrayal.common.entity.custom_phantom.PhantomRiderGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.AvoidEntityGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.BreakBlocksGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.BridgeGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.LaunchTntGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.MobBreakGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.SpawnTntGoal;
import es.pyronixstudio.natures_betrayal.common.util.RegistryUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

public class ZombieInjector implements IClassTypeInjector {

    private static final Class<?>[] TARGETS = new Class<?>[]{Zombie.class};

    @Override
    public Class<?>[] targets() {
        return TARGETS;
    }

    @Override
    public void inject(Mob mob, GoalSelector goalSelector, GoalSelector targetSelector, EntityType<?> entityType, Level level) {
        if(!(mob instanceof PathfinderMob pf))return;
        if(mob instanceof Drowned)return;
        desplazarGoals(2, goalSelector);

        WrappedGoal zombieAttack = cutWrappedGoal(goalSelector, MeleeAttackGoal.class);
        if (zombieAttack != null) {

            int priority =  zombieAttack.getPriority();
            goalSelector.addGoal(priority, new AvoidEntityGoal<>(pf, PrimedTnt.class, 7.0F, 1.15D, 1.20D));
            goalSelector.addGoal(priority, new SpawnTntGoal(pf));
            goalSelector.addGoal(priority, new MobBreakGoal(pf));
            goalSelector.addGoal(priority, new LaunchTntGoal(pf));
            goalSelector.addGoal(priority + 1, new BridgeGoal(pf));
            goalSelector.addGoal(priority + 2, zombieAttack.getGoal());
            goalSelector.addGoal(priority + 3, new PhantomRiderGoal(pf));

            List<String> configBlocks = NaturesBetrayalConfig.BLOCKS_TO_BREAK.get();
            List<Block> blocks = new ArrayList<>();
            RegistryUtil.blocks(configBlocks, blocks);
            BreakBlocksGoal breakBlocksGoal = new BreakBlocksGoal(pf,1.0F, 9, 3, blocks);
            goalSelector.addGoal(priority + 4, breakBlocksGoal);

        }
    }
}
