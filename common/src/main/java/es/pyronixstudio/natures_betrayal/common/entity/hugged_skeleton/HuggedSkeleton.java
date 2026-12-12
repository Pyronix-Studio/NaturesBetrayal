package es.pyronixstudio.natures_betrayal.common.entity.hugged_skeleton;

import es.pyronixstudio.natures_betrayal.common.util.GoalPaths;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class HuggedSkeleton extends Monster {

    public boolean exploding = false;
    public final AnimationState walkAnimationState = new AnimationState();

    public HuggedSkeleton(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }


    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 1, true));
        this.goalSelector.addGoal(1, new HuggedSkeletonExplodeGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class ,false));
    }

    public void explode(){
        this.exploding = true;
    }

    @Override
    public void tick() {
        super.tick();
        if(this.level().isClientSide){
            this.setupAnimationStates();
        }

        LivingEntity target = getTarget();
        if(target == null)return;
        if(exploding){
            this.dead = true;
            level().explode(this, this.getX(), this.getY(), this.getZ(), 2.0f, Level.ExplosionInteraction.MOB);
            this.discard();
        }
    }

    private void setupAnimationStates() {
        boolean isWalking = walkAnimation.isMoving();
        this.walkAnimationState.animateWhen(isWalking, this.tickCount);
    }

    public static  AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    private static class HuggedSkeletonExplodeGoal extends Goal {

        private final HuggedSkeleton mob;
        @Nullable
        private LivingEntity target;

        public HuggedSkeletonExplodeGoal(HuggedSkeleton mob) {
            this.mob = mob;
            this.setFlags(EnumSet.noneOf(Flag.class));

        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.mob.getTarget();

            return target != null && target.isAlive();
        }

        public void start() {
            this.target = this.mob.getTarget();

        }

        public void stop() {
            this.target = null;
        }

        @Override
        public void tick() {
           if(target == null || !target.isAlive()){
               return;
           }
            if(GoalPaths.isNearTheEndNodePath(mob, 2))
                this.mob.explode();

        }
    }
}
