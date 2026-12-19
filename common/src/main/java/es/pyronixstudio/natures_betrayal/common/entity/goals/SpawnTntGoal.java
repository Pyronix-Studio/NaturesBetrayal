package es.pyronixstudio.natures_betrayal.common.entity.goals;

import es.pyronixstudio.natures_betrayal.common.util.GoalPaths;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class SpawnTntGoal extends Goal {

    private final PathfinderMob mob;
    private LivingEntity target;
    private int cooldown;

    public SpawnTntGoal(PathfinderMob mob){
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        if(target == null)return false;
        if(!mob.getMainHandItem().is(Items.TNT)) return false;

        return GoalPaths.isNearTheEndNodePath(mob, 1);
    }

    @Override
    public void start() {
        this.target = mob.getTarget();
        this.cooldown = reducedTickDelay(100);
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public void tick() {
       if(cooldown > 0){
           cooldown--;
           return;
       }
       BlockPos position = mob.blockPosition();
       Level level = mob.level();
       PrimedTnt tnt = new PrimedTnt(level, position.getX(), position.getY() + 0.5, position.getZ(), mob);
       level.addFreshEntity(tnt);
       this.cooldown = reducedTickDelay(100);

    }
}
