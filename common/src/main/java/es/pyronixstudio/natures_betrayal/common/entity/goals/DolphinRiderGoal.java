package es.pyronixstudio.natures_betrayal.common.entity.goals;

import es.pyronixstudio.natures_betrayal.common.entity.EntityExtension;
import es.pyronixstudio.natures_betrayal.common.mixins.mobs.accessor.MobAccessor;
import es.pyronixstudio.natures_betrayal.common.util.GoalPaths;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Dolphin;

public class DolphinRiderGoal extends Goal {

    private final PathfinderMob mob;
    private Dolphin dolphin;
    private LivingEntity target;

    public DolphinRiderGoal(PathfinderMob mob){
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) return false;
        if(mob.distanceToSqr(target) < 10 * 10)return false;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        return dolphin != null && dolphin.isAlive() && (target != null && target.isAlive());
    }

    @Override
    public void start() {
        ServerLevel level = (ServerLevel)mob.level();
        this.target = mob.getTarget();
        this.dolphin = EntityType.DOLPHIN.create(level ,null, new BlockPos(mob.getBlockX(), mob.getBlockY(), mob.getBlockZ()), MobSpawnType.MOB_SUMMONED, false, false);
        MobAccessor mobAccessor = (MobAccessor)dolphin;
        mobAccessor.naturesbetrayal$getGoalSelector().removeAllGoals(g -> !(g instanceof NearestAttackableTargetGoal));
        level.addFreshEntity(dolphin);
        EntityExtension ephemeralEntity = (EntityExtension)dolphin;
        ephemeralEntity.naturesbetrayal$setEphemeral(true);
        this.dolphin.setTarget(target);
        this.mob.startRiding(dolphin, true);
    }

    @Override
    public void tick() {
        if(GoalPaths.isNearTheEndNodePath(dolphin, 2)){
            dolphin.ejectPassengers();
            removeDolphin();
        }
    }

    @Override
    public void stop() {
       removeDolphin();
    }

    private void removeDolphin(){
        if(dolphin != null)
            dolphin.discard();
        dolphin = null;
    }
}
